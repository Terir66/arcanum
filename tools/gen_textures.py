"""Generates all pixel-art textures for the Arcanum mod.

Run:  python tools/gen_textures.py
Outputs PNG files into src/main/resources/assets/arcanum/textures/.
No third-party libraries are required.
"""
import math
import os
import random
import struct
import zlib

ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources"))
TEX = os.path.join(ROOT, "assets", "arcanum", "textures")


# ----------------------------------------------------------------------------- png helpers
def write_png(path, pixels):
    height = len(pixels)
    width = len(pixels[0])
    raw = b""
    for row in pixels:
        raw += b"\x00" + b"".join(bytes(px) for px in row)

    def chunk(tag, data):
        return struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n"
    png += chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw, 9))
    png += chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(png)


def H(hex_value, alpha=255):
    hex_value = hex_value.lstrip("#")
    return (int(hex_value[0:2], 16), int(hex_value[2:4], 16), int(hex_value[4:6], 16), alpha)


def write_meta(path, frametime=4, interpolate=False):
    """Writes an .mcmeta file that animates a vertically stacked texture atlas."""
    text = '{"animation": {"frametime": %d, "interpolate": %s}}\n' % (
        frametime, "true" if interpolate else "false")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(text)


def save_animated(category, name, frames, frametime=4, interpolate=False):
    """Stacks several same-sized Canvas frames into one animated PNG plus its .mcmeta."""
    px = []
    for frame in frames:
        px.extend(frame.px)
    path = os.path.join(TEX, category, name + ".png")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    write_png(path, px)
    write_meta(path + ".mcmeta", frametime, interpolate)
    print("animated:", f"{category}/{name}.png", f"{len(frames)} frames {frames[0].width}x{len(px)}")


class Canvas:
    def __init__(self, width=16, height=16):
        self.width = width
        self.height = height
        self.px = [[(0, 0, 0, 0) for _ in range(width)] for _ in range(height)]

    def set(self, x, y, color):
        if 0 <= x < self.width and 0 <= y < self.height:
            self.px[y][x] = color

    def get(self, x, y):
        if 0 <= x < self.width and 0 <= y < self.height:
            return self.px[y][x]
        return (0, 0, 0, 0)

    def rect(self, x, y, w, h, color):
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                self.set(xx, yy, color)

    def draw_map(self, rows, palette, offset_x=0):
        assert len(rows) <= self.height, f"too many rows: {len(rows)}"
        for y, row in enumerate(rows):
            assert len(row) <= self.width, f"row {y} too long ({len(row)}): {row!r}"
            for x, ch in enumerate(row):
                color = palette.get(ch)
                if color is not None:
                    self.set(x + offset_x, y, color)

    def save(self, category, name):
        write_png(os.path.join(TEX, category, name + ".png"), self.px)


def layer_noise(canvas, seed, base, variance):
    rnd = random.Random(seed)
    r, g, b = base
    for y in range(canvas.height):
        for x in range(canvas.width):
            n = rnd.randint(-variance, variance)
            canvas.set(x, y, (max(0, min(255, r + n)), max(0, min(255, g + n)), max(0, min(255, b + n)), 255))


# ----------------------------------------------------------------------------- crystals
CRYSTAL_PALETTE = {
    "d": H("3a1c6e"),
    "p": H("7a3cff"),
    "P": H("5a28d2"),
    "l": H("b98cff"),
    "W": H("f0e6ff"),
    "C": H("5ae6ff"),
    "c": H("32aae6"),
    "g": H("fff7ff"),
}

CRYSTAL_MAP = [
    ".......dd.......",
    "......dWCd......",
    ".....dWCCpd.....",
    "....dWCCppd.....",
    "...dWCpplPpd....",
    "...dWCpllPpd....",
    "..dWCpllWppPd...",
    "..dWCpllWPpPd...",
    "..dWpllWppPPd...",
    "...dpllWpPPd....",
    "...dplWPpPd.....",
    "....dpWPpd......",
    ".....dpPd.......",
    "......dd........",
    "................",
    "................",
]

SHARD_MAP = [
    "................",
    ".......dd.......",
    "......dWCd......",
    ".....dWCcpd.....",
    "....dWCpppd.....",
    "....dWCpllPd....",
    "...dWpplWWpPd...",
    "...dpplWppPPd...",
    "...dppWPpPPd....",
    "....dppWPPd.....",
    "....dpWPPd......",
    ".....dPPd.......",
    "......dd........",
    "................",
    "................",
    "................",
]


AETHER_PALETTE = {
    "d": H("14284a"),
    "P": H("2f9be0"),
    "p": H("6be6ff"),
    "l": H("c8f6ff"),
    "C": H("e6b44a"),
    "c": H("b98428"),
    "W": H("fff6dc"),
    "g": H("ffd76a"),
}

AETHER_SHARD_MAP = [
    "................",
    ".......dd.......",
    "......dWCd......",
    ".....dWccCd.....",
    "....dWCcgCd.....",
    "....dWCpppd.....",
    "...dWppllPpd....",
    "...dppllWWpPd...",
    "...dpplWppPPd...",
    "....dppWPPd.....",
    "....dpWPPd......",
    ".....dPPd.......",
    "......dd........",
    "................",
    "................",
    "................",
]


def gen_crystals():
    c = Canvas()
    c.draw_map(CRYSTAL_MAP, CRYSTAL_PALETTE)
    c.save("item", "arcanic_crystal")
    c = Canvas()
    c.draw_map(SHARD_MAP, CRYSTAL_PALETTE)
    c.save("item", "crystal_shard")
    c = Canvas()
    c.draw_map(AETHER_SHARD_MAP, AETHER_PALETTE)
    c.save("item", "aether_shard")


# ----------------------------------------------------------------------------- runes
RUNE_GLYPHS = {
    "ember": [
        "....##..",
        "...###..",
        "..###.#.",
        "..#####.",
        ".######.",
        ".######.",
        "..####..",
        "...#....",
    ],
    "frost": [
        "#..#..#.",
        ".#.#.#..",
        "..###...",
        "##.#.##.",
        "..###...",
        ".#.#.#..",
        "#..#..#.",
        "........",
    ],
    "arcane": [
        "...##...",
        "...##...",
        ".######.",
        "########",
        "########",
        ".######.",
        "...##...",
        "...##...",
    ],
    "void": [
        "..####..",
        ".#....#.",
        "#..##..#",
        "#.##...#",
        "#.##...#",
        "#..##..#",
        ".#....#.",
        "..####..",
    ],
    "verdant": [
        ".....##.",
        "...####.",
        "..#####.",
        ".#####..",
        "#####...",
        "####....",
        ".##.....",
        "........",
    ],
    "tempest": [
        "....###.",
        "...###..",
        "..###...",
        ".######.",
        "...###..",
        "..###...",
        ".###....",
        ".##.....",
    ],
    "light": [
        "...#....",
        ".#.#.#..",
        "..###...",
        "#######.",
        "..###...",
        ".#.#.#..",
        "...#....",
        "........",
    ],
    "shadow": [
        "...####.",
        "..####..",
        ".####...",
        ".####...",
        ".####...",
        ".####...",
        "..####..",
        "...####.",
    ],
    "earth": [
        "........",
        "...#....",
        "..###...",
        ".##.##..",
        "###.###.",
        "#######.",
        ".#####..",
        "..###...",
    ],
    "blank": [
        "........",
        "..####..",
        ".#....#.",
        "#..##..#",
        "#..##..#",
        ".#....#.",
        "..####..",
        "........",
    ],
}

RUNE_COLORS = {
    "blank": (H("3e3758"), H("5a527a")),
    "ember": (H("ff8c28"), H("ffd27a")),
    "frost": (H("82dcff"), H("d8f4ff")),
    "arcane": (H("b478ff"), H("e8d4ff")),
    "void": (H("c850ff"), H("f0b0ff")),
    "verdant": (H("6eff8c"), H("d0ffd8")),
    "tempest": (H("fff078"), H("fffbd0")),
    "light": (H("ffe27a"), H("ffffff")),
    "shadow": (H("8a3be0"), H("d0a8ff")),
    "earth": (H("c89b5a"), H("f2d9a0")),
}


def rune_tablet(tint):
    """Builds the 16x16 stone tablet with a rune-tinted inner panel."""
    c = Canvas()
    tr, tg, tb = tint
    stone_light = (150 + tr // 12, 144 + tg // 12, 176 + tb // 12, 255)
    stone = (112 + tr // 16, 104 + tg // 16, 140 + tb // 16, 255)
    stone_dark = (72 + tr // 20, 64 + tg // 20, 98 + tb // 20, 255)
    outline = (30, 24, 46, 255)
    rnd = random.Random(tr * 131 + tg * 17 + tb)
    # rounded tablet body: x 2..13, y 1..14
    for y in range(1, 15):
        for x in range(2, 14):
            corner = (x in (2, 13)) and (y in (1, 14))
            if corner:
                continue
            edge = x in (2, 13) or y in (1, 14)
            n = rnd.randint(-8, 8)
            if edge:
                color = outline
            else:
                # gradient from top-left light to bottom-right dark
                t = (x + y - 3) / 24.0
                base = [int(stone_light[i] * (1 - t) + stone_dark[i] * t) for i in range(3)]
                # light bevel on top/left, shadow on bottom/right
                if y == 2 or x == 3:
                    base = [min(255, v + 28) for v in base]
                if y == 13 or x == 12:
                    base = [max(0, v - 18) for v in base]
                color = (max(0, base[0] + n), max(0, base[1] + n), max(0, base[2] + n), 255)
            c.set(x, y, color)
    # inner carved panel
    for y in range(3, 13):
        for x in range(4, 12):
            if (x in (4, 11)) and (y in (3, 12)):
                continue
            n = rnd.randint(-6, 6)
            c.set(x, y, (max(0, 42 + tr // 14 + n), max(0, 38 + tg // 14 + n), max(0, 62 + tb // 14 + n), 255))
    return c


def gen_runes():
    for name, glyph in RUNE_GLYPHS.items():
        main, bright = RUNE_COLORS[name]
        tint = main[:3] if name != "blank" else (90, 80, 140)
        c = rune_tablet(tint)
        # shadow pass for engraved look
        for gy, row in enumerate(glyph):
            for gx, ch in enumerate(row):
                if ch == "#":
                    c.set(4 + gx, 5 + gy, (20, 14, 34, 255))
        for gy, row in enumerate(glyph):
            for gx, ch in enumerate(row):
                if ch == "#":
                    color = bright if (gx + gy) % 3 == 0 else main
                    c.set(4 + gx, 4 + gy, color)
        if name == "blank":
            c.save("item", "rune_blank")
        else:
            c.save("item", "rune_" + name)


# ----------------------------------------------------------------------------- wands
def gen_wands():
    wood = {
        "d": H("3c2514"),
        "w": H("8a5a2c"),
        "l": H("b47c42"),
    }
    gem = {
        "d": H("2a1458"),
        "p": H("7a3cff"),
        "P": H("5a28d2"),
        "W": H("f0e6ff"),
        "C": H("5ae6ff"),
        "c": H("32aae6"),
    }
    pal = {**wood, **gem}
    app_map = [
        "................",
        "...........dd...",
        "..........dWCd..",
        ".........dWCCpd.",
        ".........dWCppd.",
        "........ddppdd..",
        ".......dlwdPd...",
        "......dlwwdd....",
        ".....dlwwd......",
        "....dlwwd.......",
        "...dlwwd........",
        "..dlwwd.........",
        "..dwwd..........",
        "..ddd...........",
        "................",
        "................",
    ]
    c = Canvas()
    c.draw_map(app_map, pal)
    c.save("item", "apprentice_wand")

    staff = {
        "D": H("1e1630"),
        "S": H("4a3670"),
        "s": H("7a62b0"),
        "G": H("e6be5a"),
        "g": H("a67a32"),
        "d": H("2a1458"),
        "p": H("7a3cff"),
        "P": H("5a28d2"),
        "W": H("f0e6ff"),
        "C": H("5ae6ff"),
    }
    staff_map = [
        ".......dGGd.....",
        "......dGWCWgd...",
        ".....dGWCpPWGd..",
        ".....dWpWppWpd..",
        "......dWpPpWd...",
        ".......dGPGd....",
        ".......dSSd.....",
        "......dSsSd.....",
        "......dSSd......",
        ".....dSsSd......",
        ".....dSSd.......",
        "....dSsSd.......",
        "....dSSd........",
        "...dSsSd........",
        "...dddd.........",
        "................",
    ]
    c = Canvas()
    c.draw_map(staff_map, staff)
    c.save("item", "archmage_staff")

    # Elemental staffs: a shared runic shaft with a unique gem finial per element.
    golden_shaft = {
        "D": H("1e1630"), "S": H("4a3670"), "s": H("7a62b0"),
        "G": H("e6be5a"), "g": H("a67a32"),
    }
    astral_shaft = {
        "D": H("10122a"), "S": H("2a3a6e"), "s": H("5a7ac0"),
        "G": H("c8f2ff"), "g": H("5a9ad0"),
    }
    collar = ".......dGgd....."
    shaft_tail = [
        ".......dSSd.....",
        "......dSsSd.....",
        "......dSSd......",
        ".....dSsSd......",
        ".....dSSd.......",
        "....dSsSd.......",
        "....dSSd........",
        "...dSsSd........",
        "...dddd.........",
    ]
    for element, orb in STAFF_ORBS.items():
        shaft = astral_shaft if element == "astral" else golden_shaft
        c = Canvas()
        c.draw_map(STAFF_HEADS[element] + [collar] + shaft_tail, {**shaft, **orb})
        c.save("item", "staff_" + element if element != "astral" else "astral_staff")


# Each head is 6 rows of 16 columns (rows 0-5); the collar and shaft are shared.
STAFF_HEADS = {
    # flame tongue with a white-hot core
    "ember": [
        "........ll......",
        ".......lWWl.....",
        "......lpWWpl....",
        ".....dppWWppd...",
        "....dPppWWppPd..",
        ".....dPPppPPd...",
    ],
    # faceted ice crystal with side sparkles
    "frost": [
        ".......dWWd.....",
        "......dlWWpd....",
        ".....dlWppWpd...",
        "..l..dWpWWpWd.l.",
        ".....dpWWppd....",
        "......dPPPPd....",
    ],
    # violet gem with a bright rune core
    "arcane": [
        "......dllld.....",
        ".....dlWWWld....",
        "....dlWpppWld...",
        "....dlWpWpWld...",
        ".....dlpppld....",
        "......dPPPPd....",
    ],
    # eclipse orb: violet halo around a dark core with a white spark
    "void": [
        ".....dplllpd....",
        "....dplllllpd...",
        "...dpldddddlpd..",
        "...dplddWdddlpd.",
        "....dplllllpd...",
        ".....dPPPPPd....",
    ],
    # upright leaf with a pale vein
    "verdant": [
        ".......dppd.....",
        "......dpllpd....",
        ".....dplWWlpd...",
        "....dplWppWlpd..",
        "....dPpWppWpPd..",
        ".....dPppppPd...",
    ],
    # forked trident crackling with lightning
    "tempest": [
        "..l.....pp.....l",
        "..pl...lpWl...lp",
        "...pl..pWWp..lp.",
        "....plpWWWWplp..",
        ".....dpWWWWpd...",
        "......dPppPd....",
    ],
    # radiant sun orb with sparkle rays
    "light": [
        ".......dWWd.....",
        ".l....dWWWWd..l.",
        "....dpWWWWWWpd..",
        "....dpWWWWWWpd..",
        ".....dpWWWWpd...",
        "..l....dWWd...l.",
    ],
    # crescent moon with a silver sparkle
    "shadow": [
        ".......lpp......",
        "......pppl......",
        "......ppl..W....",
        "......ppl.......",
        "......pppl......",
        ".......ppl......",
    ],
    # faceted amber boulder
    "earth": [
        "......dppppd....",
        ".....dpWWpppd...",
        "....dpWppppppPd.",
        "....dppPpppPPd..",
        ".....dpppPPd....",
        "......dPPPPd....",
    ],
    # four-point star of the Astral Staff
    "astral": [
        "........ll......",
        ".......lWWl.....",
        "..ll..lWWWWl..ll",
        "....plWWWWWWlp..",
        ".....plWWWWlp...",
        "......dpPPPPd...",
    ],
}


STAFF_ORBS = {
    "ember": {"d": H("3a1208"), "p": H("ff7a1a"), "P": H("d84a10"), "l": H("ffb04a"), "W": H("fff2c8")},
    "frost": {"d": H("12365e"), "p": H("8fe3ff"), "P": H("3aa8e6"), "l": H("d8f4ff"), "W": H("ffffff")},
    "arcane": {"d": H("2a1458"), "p": H("9b6bff"), "P": H("6a3cd8"), "l": H("d9c2ff"), "W": H("f5edff")},
    "void": {"d": H("260a3e"), "p": H("c04dff"), "P": H("7a1fd0"), "l": H("e08cff"), "W": H("f6d6ff")},
    "verdant": {"d": H("0c2e18"), "p": H("6bff8e"), "P": H("2fb85a"), "l": H("a8ffbe"), "W": H("eafff0")},
    "tempest": {"d": H("3a3410"), "p": H("fff27a"), "P": H("d9b83a"), "l": H("fffbb0"), "W": H("fffff0")},
    "light": {"d": H("4a3c18"), "p": H("ffe27a"), "P": H("e6b84a"), "l": H("fff4c0"), "W": H("ffffff")},
    "shadow": {"d": H("140a26"), "p": H("8a3be0"), "P": H("4a1a8a"), "l": H("b47dff"), "W": H("d9baff")},
    "earth": {"d": H("2c2014"), "p": H("c89b5a"), "P": H("8a6a3a"), "l": H("e0c488"), "W": H("f7e6bd")},
    "astral": {"d": H("101a3a"), "p": H("6be6ff"), "P": H("7a4dff"), "l": H("b8f2ff"), "W": H("ffffff")},
}


# ----------------------------------------------------------------------------- grimoire & elixir
def gen_misc_items():
    book = {
        "D": H("190f2e"),
        "B": H("5a30a0"),
        "b": H("7040be"),
        "d": H("3e2072"),
        "G": H("ebc25f"),
        "P": H("8a4dff"),
        "W": H("e8d4ff"),
        "E": H("efe4c8"),
        "e": H("c4b696"),
    }
    book_map = [
        "................",
        "....DDDDDDDDD...",
        "...DBbbbbbbbdD..",
        "...DBbbbbbbbdED.",
        "...DBbGGGGGbdED.",
        "...DBbGPPPGbDED.",
        "...DBbGPWPgbdED.",
        "...DBbGPPPGbdED.",
        "...DBbGGGGGbdED.",
        "...DBbbbbbbbdED.",
        "...DBddddddbdD..",
        "....DDDDDDDDD...",
        "................",
        "................",
        "................",
        "................",
    ]
    c = Canvas()
    c.draw_map(book_map, book)
    c.save("item", "grimoire")

    elixir = {
        "D": H("1a1428"),
        "G": H("b9cde6"),
        "g": H("7a8cb0"),
        "L": H("a04dff"),
        "l": H("6a2bc4"),
        "H": H("e6d2ff"),
        "K": H("b07a46"),
        "k": H("7a4e28"),
        "W": H("ffffff"),
    }
    elixir_map = [
        "................",
        ".......KK.......",
        ".......kK.......",
        "......DGGD......",
        "......DGgD......",
        "......DGgD......",
        ".....DGGggD.....",
        "....DGgHDggD....",
        "...DGgHHLLlgD...",
        "...DGgHLLLLgD...",
        "...DGgLWLLLgD...",
        "...DGgLLLLlgD...",
        "....DGgLLlgD....",
        ".....DDggDD.....",
        "................",
        "................",
    ]
    c = Canvas()
    c.draw_map(elixir_map, elixir)
    c.save("item", "arcane_elixir")


# ----------------------------------------------------------------------------- blocks
def stone_base(seed, base, variance, highlight=None, shadow=None):
    c = Canvas(16, 16)
    layer_noise(c, seed, base, variance)
    rnd = random.Random(seed + 7)
    for _ in range(10):
        x, y = rnd.randint(0, 15), rnd.randint(0, 15)
        c.set(x, y, (max(0, base[0] - variance - 12), max(0, base[1] - variance - 12), max(0, base[2] - variance - 12), 255))
    for _ in range(8):
        x, y = rnd.randint(0, 15), rnd.randint(0, 15)
        c.set(x, y, (min(255, base[0] + variance + 12), min(255, base[1] + variance + 12), min(255, base[2] + variance + 12), 255))
    return c


def crystal_cluster(c, cx, cy, size=1):
    pts = {
        "d": [(0, 1), (2, 0), (2, 3), (0, 3)],
        "P": [(0, 0), (1, 2), (2, 2), (1, 3)],
        "p": [(1, 0), (1, 1), (2, 1)],
        "l": [(0, 2)],
        "C": [(0, 1), (2, 0)],
        "W": [(1, 1)],
    }
    for ch, coords in pts.items():
        color = CRYSTAL_PALETTE[ch]
        for dx, dy in coords:
            x, y = cx + dx * size, cy + dy * size
            if 0 <= x < 16 and 0 <= y < 16:
                c.set(x, y, color)


def gen_blocks():
    # --- arcanic ore
    c = stone_base(11, (124, 122, 128), 9)
    for cx, cy in [(2, 2), (9, 1), (5, 8), (11, 9), (3, 12)]:
        crystal_cluster(c, cx, cy)
    # small sparkles
    for x, y in [(6, 4), (13, 5), (8, 12), (14, 14), (1, 7)]:
        c.set(x, y, H("c8a2ff"))
    c.save("block", "arcanic_ore")

    # --- arcanic crystal block (8-frame breathing glow)
    def crystal_block_frame(phase):
        c = Canvas(16, 16)
        rnd = random.Random(31)
        pulse = 0.5 + 0.5 * math.sin(phase / 8.0 * math.pi * 2.0)
        p = 0.84 + 0.24 * pulse
        for y in range(16):
            for x in range(16):
                n = rnd.randint(-7, 7)
                c.set(x, y, (max(0, min(255, int(38 * p) + n)), max(0, min(255, int(22 * p) + n)),
                             max(0, min(255, int(84 * p) + n)), 255))
        for y in range(16):
            for x in range(16):
                dx, dy = x - 7.5, y - 7.5
                dist = abs(dx) + abs(dy)
                if dist <= 7.2:
                    t = (dx + dy + 14) / 28.0  # top-left 0 .. bottom-right 1
                    r = int((120 * (1 - t) + 62 * t) * p)
                    g = int((62 * (1 - t) + 30 * t) * p)
                    bl = int((255 * (1 - t) + 180 * t) * p)
                    if dist > 6.4:
                        r, g, bl = 42, 22, 96  # dark outline
                    elif dy < 0 and dx < 1.5:
                        r, g, bl = r + 55, g + 70, bl + 10
                    elif dy > 1.5 and dx > 0:
                        r, g, bl = r - 35, g - 20, bl - 30
                    c.set(x, y, (max(0, min(255, r)), max(0, min(255, g)), max(0, min(255, bl)), 255))
                elif dist <= 9.4 and abs(dx) < 3.4 and abs(dy) < 3.4:
                    c.set(x, y, (int(88 * p), int(48 * p), int(180 * p), 255))
        # inner facet and highlight; the core swells and shrinks with the pulse
        core = 2.3 + 0.75 * pulse
        for y in range(16):
            for x in range(16):
                dx, dy = x - 7, y - 7
                if abs(dx) + abs(dy) <= core:
                    c.set(x, y, H("b98cff"))
                if abs(dx) + abs(dy) <= max(0.7, core - 1.5):
                    c.set(x, y, H("f0e6ff"))
        glint = ("7fe9ff", "a8f2ff") if phase % 2 == 0 else ("c8f6ff", "ffffff")
        for (x, y), col in zip([(5, 4), (4, 5), (6, 3), (10, 6), (9, 7), (11, 5)],
                               [glint[0], glint[0], glint[1], glint[1], glint[0], glint[1]]):
            c.set(x, y, H(col))
        # corner gems
        for cx, cy in [(0, 0), (13, 0), (0, 13), (13, 13)]:
            crystal_cluster(c, cx, cy, 1)
        return c

    save_animated("block", "arcanic_crystal_block",
                  [crystal_block_frame(f) for f in range(8)], frametime=4)

    # --- runic stone
    c = stone_base(53, (66, 62, 82), 7)
    dark = (36, 32, 48, 255)
    # carved rune: vertical stem with branches, glowing violet
    glow = H("a678ff")
    bright = H("e0ceff")
    lines = [(7, 3), (8, 3), (7, 4), (8, 4), (7, 5), (8, 5), (7, 6), (8, 6), (7, 7), (8, 7),
             (7, 8), (8, 8), (7, 9), (8, 9), (7, 10), (8, 10), (7, 11), (8, 11), (7, 12), (8, 12),
             (5, 4), (6, 4), (4, 5), (5, 5), (9, 5), (10, 5), (10, 6), (11, 6),
             (5, 9), (6, 9), (4, 10), (5, 10), (9, 9), (10, 9), (10, 8), (11, 8),
             (6, 13), (9, 13)]
    for x, y in lines:
        c.set(x, y, glow)
    for x, y in [(7, 3), (8, 3), (7, 7), (8, 7), (7, 12), (8, 12), (4, 5), (11, 6), (11, 8), (4, 10)]:
        c.set(x, y, bright)
    for x, y in [(6, 4), (9, 4), (6, 9), (9, 9)]:
        c.set(x, y, dark)
    # faint corner accents
    for x, y in [(2, 2), (13, 2), (2, 13), (13, 13)]:
        c.set(x, y, H("7b52d6"))
    c.save("block", "runic_stone")

    # --- altar top: dark slate with a glowing summoning circle
    c = stone_base(71, (34, 28, 52), 6)
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r = math.hypot(dx, dy)
            if 5.4 <= r <= 6.6:
                c.set(x, y, H("b478ff") if int(math.degrees(math.atan2(dy, dx)) / 20) % 2 == 0 else H("5ae6ff"))
            elif 2.6 <= r <= 3.4:
                c.set(x, y, H("e6be5a"))
            elif r <= 1.2:
                c.set(x, y, H("fff3c4"))
            if abs(abs(dx) - abs(dy)) < 0.45 and r < 4.6:
                c.set(x, y, H("d9b45a"))
    for x, y in [(2, 2), (13, 2), (2, 13), (13, 13), (7, 0), (8, 15), (0, 7), (15, 8)]:
        c.set(x, y, H("f0e6ff"))
    c.save("block", "altar_top")

    # --- altar side & bottom: dark bricks with glowing slit
    def bricks(seed, glow_slit):
        b = Canvas(16, 16)
        rnd = random.Random(seed)
        for y in range(16):
            mortar = y % 4 == 0
            for x in range(16):
                row = y // 4
                offset = 4 if row % 2 == 0 else 0
                vertical_mortar = (x + offset) % 8 == 0
                if mortar or vertical_mortar:
                    b.set(x, y, (20, 16, 34, 255))
                else:
                    n = rnd.randint(-9, 9)
                    base = (50, 43, 72)
                    if y % 4 == 1:
                        n += 14
                    b.set(x, y, (max(0, base[0] + n), max(0, base[1] + n), max(0, base[2] + n), 255))
        if glow_slit:
            for y in range(3, 13):
                t = 1 - abs(y - 7.5) / 5.0
                r = int(90 + 90 * t)
                g = int(50 + 70 * t)
                bl = int(200 + 55 * t)
                b.set(7, y, (r, g, bl, 255))
                b.set(8, y, (int(r * 0.65), int(g * 0.65), int(bl * 0.8), 255))
                if y in (5, 6, 8, 9):
                    b.set(7, y, H("f0d6ff"))
            b.set(7, 2, H("e6be5a"))
            b.set(8, 2, H("a67a32"))
            b.set(7, 13, H("e6be5a"))
            b.set(8, 13, H("a67a32"))
            b.set(6, 7, H("5ae6ff"))
            b.set(9, 7, H("5ae6ff"))
        return b

    bricks(97, True).save("block", "altar_side")
    bricks(97, False).save("block", "altar_bottom")

    # --- aether ore (8-frame shimmering cyan & gold crystals in violet stone)
    def aether_ore_frame(phase):
        c = stone_base(131, (84, 76, 120), 8)
        pulse = 0.5 + 0.5 * math.sin(phase / 8.0 * math.pi * 2.0)
        p = 0.86 + 0.26 * pulse
        scaled = {}
        for k, (r, g, b, a) in AETHER_PALETTE.items():
            if k == "d":
                scaled[k] = (r, g, b, a)
            else:
                scaled[k] = (min(255, int(r * p)), min(255, int(g * p)), min(255, int(b * p)), a)
        for cx, cy in [(2, 2), (9, 1), (5, 8), (11, 9), (3, 12)]:
            aether_cluster(c, cx, cy, scaled)
        # twinkling sparkles travel across the crystal clusters
        sparkles = [(6, 4, "c8f6ff"), (13, 5, "ffd76a"), (8, 12, "c8f6ff"), (14, 14, "ffd76a"),
                    (1, 7, "c8f6ff"), (10, 6, "ffd76a"), (7, 14, "c8f6ff"), (2, 10, "ffd76a")]
        for i, (x, y, col) in enumerate(sparkles):
            dist_phase = (i + phase) % 8
            if dist_phase in (0, 1):
                c.set(x, y, H("ffffff"))
            elif dist_phase in (2, 7):
                c.set(x, y, H(col))
        return c

    save_animated("block", "aether_ore", [aether_ore_frame(f) for f in range(8)], frametime=5)

    # --- rift gateway (16-frame rotating arcane vortex inside a rune-carved frame)
    def gateway_frame(phase):
        c = Canvas(16, 16)
        rnd = random.Random(909)
        theta = phase / 16.0 * math.pi * 2.0
        pulse = 0.5 + 0.5 * math.sin(theta)
        for y in range(16):
            for x in range(16):
                dx, dy = x - 7.5, y - 7.5
                r = math.hypot(dx, dy)
                ang = math.atan2(dy, dx)
                n = rnd.randint(-7, 7)
                if r > 7.05:
                    # frame stones: dark outer rim, lighter inner bevel
                    edge = x in (0, 15) or y in (0, 15)
                    if edge:
                        base = (26, 16, 48)
                    elif r < 7.9:
                        base = (78, 56, 130)
                    else:
                        base = (52, 36, 92)
                    c.set(x, y, (max(0, min(255, base[0] + n)), max(0, min(255, base[1] + n)),
                                 max(0, min(255, base[2] + n)), 255))
                elif r > 5.9:
                    # rotating rune ring: violet and cyan bands chasing a golden seam
                    wave = math.sin(ang * 4.0 + theta * 2.0)
                    if wave > 0.72:
                        col = H("c79aff")
                    elif wave > 0.25:
                        col = H("8a4dff")
                    elif wave < -0.75:
                        col = H("a8f2ff")
                    elif wave < -0.35:
                        col = H("4fd2ff")
                    else:
                        col = H("e6be5a") if wave > 0.0 else H("5a3aa6")
                    c.set(x, y, col)
                else:
                    # two-arm vortex spiralling around a pulsing white core
                    swirl = math.sin(ang * 2.0 - theta * 2.0 + r * 0.95)
                    if r < 1.5 + 0.3 * pulse:
                        c.set(x, y, H("ffffff") if r < 0.9 else H("f4e8ff"))
                    elif swirl > 0.38:
                        c.set(x, y, H("d9b8ff") if r < 3.0 else (H("a56bff") if r < 4.6 else H("7a3ee0")))
                    elif swirl < -0.38:
                        c.set(x, y, H("a8f2ff") if r < 3.0 else (H("5ad2ff") if r < 4.6 else H("2f9be0")))
                    else:
                        c.set(x, y, H("241258") if r > 2.4 else H("4a22a0"))
        # golden corner rivets and softly pulsing compass points
        for x, y in [(0, 0), (15, 0), (0, 15), (15, 15)]:
            c.set(x, y, H("e6be5a"))
        for x, y in [(7, 0), (8, 0), (7, 15), (8, 15), (0, 7), (0, 8), (15, 7), (15, 8)]:
            c.set(x, y, H("e6d4ff") if pulse > 0.5 else H("a98bff"))
        return c

    save_animated("block", "rift_gateway", [gateway_frame(f) for f in range(16)], frametime=3)


def aether_cluster(c, cx, cy, palette=None):
    """Small 3x4 cyan/gold crystal cluster drawn at (cx, cy)."""
    palette = palette or AETHER_PALETTE
    pts = {
        "d": [(0, 1), (2, 0), (2, 3), (0, 3)],
        "P": [(0, 0), (1, 2), (2, 2), (1, 3)],
        "p": [(1, 0), (1, 1), (2, 1)],
        "l": [(0, 2)],
        "C": [(0, 1)],
        "W": [(1, 1)],
        "g": [(1, 1)],
    }
    for ch, coords in pts.items():
        for dx, dy in coords:
            x, y = cx + dx, cy + dy
            if 0 <= x < 16 and 0 <= y < 16:
                c.set(x, y, palette[ch])


# ----------------------------------------------------------------------------- weapons & relics
NEW_ITEMS = {
    "arclight_blade": (
        [
            ".............dd.",
            "............dWpd",
            "...........dWCCd",
            "..........dWCcpd",
            ".........dWCcpd.",
            "........dWCcpd..",
            ".......dWCcpd...",
            "......dWCcpd....",
            ".....dWCCpd.....",
            "....dWCCpd......",
            "...gGGGpd.......",
            "..gGGgd.........",
            ".dGsGGd.........",
            "..d.dGgd........",
            ".....dgd........",
            "......d.........",
        ],
        {
            "d": H("141a36"), "W": H("f0fbff"), "C": H("96ecff"), "c": H("5abef0"),
            "p": H("fff27a"), "g": H("d6a444"), "G": H("ffe082"), "s": H("5a3c96"),
        },
    ),
    "crystal_hammer": (
        [
            "................",
            "..dddddddddddd..",
            ".dWWCCCCCCCCCCd.",
            "dWWCCpPPppPPpCCd",
            "dWCCpPWPppPWPpCd",
            "dWCcpPPppPPpcCcd",
            ".dccCCCCCCCCccd.",
            "..dddddddddddd..",
            "......dGGGGd....",
            ".......dSSd.....",
            "......dSsSd.....",
            "......dSSd......",
            ".....dSsSd......",
            ".....dSSd.......",
            "....dSsSd.......",
            "....dddd........",
        ],
        {
            "d": H("1c0e3c"), "W": H("f0e6ff"), "C": H("c8a0ff"), "c": H("7846dc"),
            "p": H("aa78ff"), "P": H("6e3cd2"), "g": H("a67a32"), "G": H("e6be5a"),
            "S": H("4a3670"), "s": H("7a62b0"),
        },
    ),
    "voidfang_dagger": (
        [
            "................",
            "............ddd.",
            "...........dWWcd",
            "..........dWWCpd",
            ".........dWWCcpd",
            "........dWWCcpd.",
            ".......dWWCcpd..",
            "......dWWCcpd...",
            ".....dWWCcpd....",
            "....dWWCcpd.....",
            "...gGGGppd......",
            "..dGGGGgd.......",
            ".dGsGGd.........",
            "..d.dGgd........",
            "....dGgd........",
            ".....dd.........",
        ],
        {
            "d": H("100622"), "W": H("e2c2ff"), "C": H("b06cff"), "c": H("7a36d6"),
            "p": H("cf5cff"), "g": H("6e5aa0"), "G": H("beb0e6"), "s": H("3c1e64"),
        },
    ),
    "verdant_scythe": (
        [
            "....ddddddd.....",
            "..ddCCCCccCCdd..",
            ".dCCcccWWccCCd..",
            "dCCc........dCd.",
            "dCc........dCcd.",
            "dc..........dcd.",
            "d..........dGGd.",
            "..........dGsGd.",
            ".........dGsGd..",
            "........dGsGd...",
            ".......dGsGd....",
            "......dGsGd.....",
            ".....dGsGd......",
            "....dGsGd.......",
            "....dGd.........",
            "...dd...........",
        ],
        {
            "d": H("0c2214"), "C": H("a0ffb4"), "c": H("4fd072"), "W": H("eafff0"),
            "G": H("e6be5a"), "g": H("a67a32"), "s": H("8a6a3a"),
        },
    ),
    "rift_key": (
        [
            "................",
            "....dddddddd....",
            "...dGGGGGGGGd...",
            "..dGGdPPPPdGGd..",
            "..dGdPWppWPdGd..",
            "..dGGdPPPPdGGd..",
            "....dGGGGGGd....",
            "......dGgd......",
            "......dGGd......",
            "......dGgd......",
            "......dGGdGGd...",
            "......dGgddd....",
            "......dGGdGGd...",
            "......dGgddd....",
            "......dGGd......",
            "......dddd......",
        ],
        {
            "d": H("281c14"), "G": H("e6be5a"), "g": H("b98a32"), "P": H("9a46ff"),
            "p": H("6a2bd0"), "W": H("f6e8ff"),
        },
    ),
    "mana_totem": (
        [
            "......dddd......",
            ".....dWWPPd.....",
            "....dWPPPPPd....",
            "....dWPCcCpd....",
            "....dWPCcCpd....",
            "....dWPPPPPd....",
            ".....dPPPPd.....",
            "......dGGd......",
            ".....dGddGd.....",
            "....dGdCCdGd....",
            "....dGdCcdGd....",
            "....dGdCCdGd....",
            "....dGddddGd....",
            ".....dGddGd.....",
            "......dddd......",
            "................",
        ],
        {
            "d": H("140e28"), "G": H("e6be5a"), "W": H("e6faff"), "P": H("6edcff"),
            "C": H("3caaf0"), "c": H("fff27a"), "p": H("a8ecff"),
        },
    ),
}


def gen_new_items():
    for name, (mapping, palette) in NEW_ITEMS.items():
        c = Canvas()
        c.draw_map(mapping, palette)
        c.save("item", name)


# ----------------------------------------------------------------------------- particles
def gen_particles():
    """16x16 soft glow sprites: 0 = round halo, 1 = four-point star, 2 = tight spark."""
    size = 16
    for variant in range(3):
        c = Canvas(size, size)
        for y in range(size):
            for x in range(size):
                dx, dy = x - 7.5, y - 7.5
                dist = math.hypot(dx, dy)
                if variant == 0:
                    halo = max(0.0, 1.0 - dist / 7.6) ** 2.1
                    core = max(0.0, 1.0 - dist / 2.3) ** 1.5
                    a = min(1.0, halo * 0.8 + core * 0.75)
                elif variant == 1:
                    halo = max(0.0, 1.0 - dist / 6.2) ** 1.9
                    ray = (max(0.0, 1.0 - min(abs(dx), abs(dy)) / 0.95)
                           * max(0.0, 1.0 - max(abs(dx), abs(dy)) / 7.4))
                    diag = (max(0.0, 1.0 - abs(abs(dx) - abs(dy)) / 1.25)
                            * max(0.0, 1.0 - dist / 5.0) * 0.5)
                    a = min(1.0, halo * 0.7 + ray * 0.9 + diag)
                else:
                    a = max(0.0, 1.0 - dist / 5.2) ** 1.15
                    if 3.0 <= dist <= 4.9:
                        a = min(1.0, a + 0.32)
                alpha = int(max(0.0, min(1.0, a)) * 255)
                if alpha > 0:
                    c.set(x, y, (255, 255, 255, alpha))
        c.save("particle", f"glow_{variant}")


# ----------------------------------------------------------------------------- mob effect icons
def gen_mob_effect_icons():
    """18x18 HUD icons for the custom potion effects."""
    # --- Arcane Shield: violet heater shield with a gold rim and cyan gem
    c = Canvas(18, 18)
    for y in range(2, 16):
        hw = 6.2 if y <= 9 else 6.2 * (1.0 - ((y - 9) / 7.0) ** 1.7)
        for x in range(18):
            ad = abs(x - 8.5)
            if ad > hw + 0.9:
                continue
            if ad > hw - 0.4 or y in (2, 15):
                c.set(x, y, (26, 14, 52, 255))
            elif ad > hw - 1.5:
                c.set(x, y, (217, 180, 90, 255))
            else:
                t = (y - 2) / 13.0
                r = int(156 * (1 - t) + 78 * t)
                g = int(100 * (1 - t) + 42 * t)
                b = int(255 * (1 - t) + 196 * t)
                c.set(x, y, (r, g, b, 255))
    for y in range(18):
        for x in range(18):
            d = abs(x - 8.5) + abs(y - 8.5)
            if d <= 3.7:
                c.set(x, y, (24, 14, 56, 255))
            if d <= 2.6:
                c.set(x, y, (110, 230, 255, 255))
            if d <= 1.2:
                c.set(x, y, (255, 255, 255, 255))
    c.save("mob_effect", "arcane_shield")

    # --- Frostbite: six-armed snowflake in icy blue with a bright core
    c = Canvas(18, 18)
    cx = cy = 8.5

    def plot(px, py, col):
        ix, iy = int(round(px)), int(round(py))
        c.set(ix + 1, iy + 1, (24, 74, 128, 255))
        c.set(ix, iy, col)

    for k in range(6):
        ang = k * math.pi / 3.0 + math.pi / 6.0
        for r in (1.6, 2.6, 3.6, 4.6, 5.6, 6.4):
            plot(cx + math.cos(ang) * r, cy + math.sin(ang) * r, (204, 244, 255, 255))
        for br, blen in ((3.3, 2.1), (4.9, 1.6)):
            bx, by = cx + math.cos(ang) * br, cy + math.sin(ang) * br
            for side in (-1, 1):
                a2 = ang + side * math.pi / 3.0
                for r in (1.0, 1.9):
                    plot(bx + math.cos(a2) * r, by + math.sin(a2) * r, (130, 214, 255, 255))
    # re-draw the arms crisply on top of the drop shadows, then the core
    for k in range(6):
        ang = k * math.pi / 3.0 + math.pi / 6.0
        for r in (1.6, 2.6, 3.6, 4.6, 5.6, 6.4):
            c.set(int(round(cx + math.cos(ang) * r)), int(round(cy + math.sin(ang) * r)), (230, 250, 255, 255))
    for y in range(18):
        for x in range(18):
            d = math.hypot(x - cx, y - cy)
            if d <= 2.6:
                c.set(x, y, (86, 178, 240, 255))
            if d <= 1.7:
                c.set(x, y, (255, 255, 255, 255))
    c.save("mob_effect", "frostbite")


# ----------------------------------------------------------------------------- grimoire GUI background
def blend(canvas, x, y, r, g, b, alpha):
    if not (0 <= x < canvas.width and 0 <= y < canvas.height):
        return
    br, bg, bb, ba = canvas.get(x, y)
    na = alpha + ba * (1.0 - alpha)
    if na <= 0.0:
        return
    nr = (r * alpha + br * ba * (1.0 - alpha)) / na
    ng = (g * alpha + bg * ba * (1.0 - alpha)) / na
    nb = (b * alpha + bb * ba * (1.0 - alpha)) / na
    canvas.set(x, y, (max(0, min(255, int(nr))), max(0, min(255, int(ng))),
                      max(0, min(255, int(nb))), max(0, min(255, int(na * 255)))))


def star4(c, cx, cy, arm, color, alpha=1.0):
    """Draws a small four-point sparkle (diamond with tapered rays)."""
    r, g, b = color
    for dy in range(-arm, arm + 1):
        for dx in range(-arm, arm + 1):
            d = abs(dx) + abs(dy)
            if d <= arm:
                f = 1.0 - d / float(arm + 0.5)
                blend(c, cx + dx, cy + dy, r, g, b, min(1.0, alpha * (0.25 + 0.9 * f * f)))


def gen_gui():
    """Painted 380x236 background for the Grimoire screen."""
    W, H = 380, 236
    c = Canvas(W, H)
    rnd = random.Random(4242)
    radius = 12.0
    half_w, half_h = (W - 1) / 2.0, (H - 1) / 2.0
    for y in range(H):
        for x in range(W):
            qx = abs(x - half_w) - (half_w - radius)
            qy = abs(y - half_h) - (half_h - radius)
            sd = math.hypot(max(qx, 0.0), max(qy, 0.0)) + min(max(qx, qy), 0.0) - radius
            if sd > -0.5:
                continue
            inset = -sd - 0.5
            n = rnd.randint(-2, 2)
            if inset < 2.0:
                # outer violet glow rim
                f = 0.82 + 0.18 * (1.0 - inset / 2.0)
                base = (int(142 * f), int(107 * f), int(255 * f))
            elif inset < 3.0:
                base = (217, 180, 90)
            elif inset < 4.2:
                base = (12, 7, 26)
            elif inset < 5.2:
                base = (84, 54, 158)
            else:
                # leather base: vertical gradient + violet glow in the top right
                t = y / float(H - 1)
                r = 34 * (1 - t) + 15 * t
                g = 22 * (1 - t) + 9 * t
                b = 66 * (1 - t) + 34 * t
                d = math.hypot(x - 330.0, y - 6.0) / 250.0
                if d < 1.0:
                    glow = (1.0 - d) ** 2.0
                    r += 38 * glow
                    g += 22 * glow
                    b += 78 * glow
                d2 = math.hypot(x - 40.0, y - 230.0) / 240.0
                if d2 < 1.0:
                    glow = (1.0 - d2) ** 2.2
                    r += 16 * glow
                    g += 8 * glow
                    b += 40 * glow
                base = (int(r), int(g), int(b))
            c.set(x, y, (max(0, min(255, base[0] + n)), max(0, min(255, base[1] + n)),
                         max(0, min(255, base[2] + n)), 255))

    # --- leather spine on the left
    for y in range(6, H - 6):
        for x in range(6, 46):
            t = (x - 6) / 39.0
            r = int(46 * (1 - t) + 22 * t)
            g = int(28 * (1 - t) + 13 * t)
            b = int(90 * (1 - t) + 46 * t)
            n = rnd.randint(-3, 3)
            if x == 6:
                r, g, b = 110, 80, 205
            elif x == 45:
                r, g, b = 217, 180, 90
            elif x == 46:
                r, g, b = 12, 7, 26
            elif x == 44:
                r, g, b = 120, 92, 52
            c.set(x, y, (max(0, min(255, r + n)), max(0, min(255, g + n)), max(0, min(255, b + n)), 255))
    # stitches along the spine edge
    for y in range(18, H - 18, 8):
        c.set(11, y, (150, 118, 70, 255))
        c.set(11, y + 1, (84, 62, 40, 255))
    # carved dim diamonds where the animated runes glow
    for cy0 in range(34, 206, 24):
        pts = [(0, -3), (-1, -2), (0, -2), (1, -2), (-2, -1), (-1, -1), (0, -1), (1, -1), (2, -1),
               (-2, 0), (-1, 0), (0, 0), (1, 0), (2, 0), (-2, 1), (-1, 1), (0, 1), (1, 1), (2, 1),
               (-1, 2), (0, 2), (1, 2), (0, 3)]
        for dx, dy in pts:
            d = abs(dx) + abs(dy)
            col = (150, 114, 236, 255) if d <= 0 else ((98, 70, 172, 255) if d <= 2 else (62, 42, 118, 255))
            c.set(37 + dx, cy0 + dy, col)

    # --- recessed reading panel
    x0, y0, x1, y1 = 56, 38, 364, 180
    for y in range(y0, y1):
        for x in range(x0, x1):
            if x in (x0, x1 - 1) or y in (y0, y1 - 1):
                c.set(x, y, (72, 48, 128, 255))
            else:
                r, g, b, a = c.get(x, y)
                c.set(x, y, (min(255, r + 8), min(255, g + 6), min(255, b + 12), a))
    # soft inner shadow at the top of the panel
    for y in range(y0 + 1, y0 + 9):
        for x in range(x0 + 1, x1 - 1):
            blend(c, x, y, 6, 3, 14, 0.05 * (9 - (y - y0)))

    # --- fading divider between the reading panel and the item strip
    for x in range(60, 364):
        f = max(0.0, 1.0 - (x - 60) / 300.0)
        blend(c, x, 183, 217, 180, 90, 0.9 * f)

    # --- corner ornaments on the reading panel
    for (sx, sy, arm) in [(x0 + 8, y0 + 8, 5), (x1 - 9, y0 + 8, 5), (x0 + 8, y1 - 9, 4), (x1 - 9, y1 - 9, 4)]:
        star4(c, sx, sy, arm, (230, 196, 110), 0.95)
    # tiny star dots scattered over the leather
    for _ in range(46):
        sx, sy = rnd.randint(62, W - 14), rnd.randint(10, H - 14)
        if 56 <= sx <= 364 and 38 <= sy <= 180:
            continue
        blend(c, sx, sy, 190, 170, 255, 0.35)
    # bottom corner flourishes
    for (sx, sy) in [(18, H - 14), (22, 16), (W - 20, H - 14), (W - 24, 16)]:
        star4(c, sx, sy, 3, (230, 196, 110), 0.8)

    c.save("gui", "grimoire")
    print("gui: grimoire.png")


# ----------------------------------------------------------------------------- entity textures
def read_png(path):
    """Minimal 8-bit non-interlaced PNG decoder supporting colour types 0, 2, 3, 4 and 6."""
    data = open(path, "rb").read()
    pos = 8
    idat = b""
    plte = b""
    trns = b""
    w = h = ctype = 0
    while pos < len(data):
        length = struct.unpack(">I", data[pos:pos + 4])[0]
        tag = data[pos + 4:pos + 8]
        payload = data[pos + 8:pos + 8 + length]
        pos += 12 + length
        if tag == b"IHDR":
            w, h, depth, ctype, _comp, _flt, interlace = struct.unpack(">IIBBBBB", payload)
            assert depth == 8 and interlace == 0, f"unsupported PNG {path}: depth={depth} interlace={interlace}"
        elif tag == b"IDAT":
            idat += payload
        elif tag == b"PLTE":
            plte = payload
        elif tag == b"tRNS":
            trns = payload
    channels = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}[ctype]
    raw = zlib.decompress(idat)
    stride = w * channels
    rows = []
    prev = bytearray(stride)
    p = 0
    for _y in range(h):
        ftype = raw[p]
        p += 1
        line = bytearray(raw[p:p + stride])
        p += stride
        if ftype == 1:
            for i in range(channels, stride):
                line[i] = (line[i] + line[i - channels]) & 255
        elif ftype == 2:
            for i in range(stride):
                line[i] = (line[i] + prev[i]) & 255
        elif ftype == 3:
            for i in range(stride):
                a = line[i - channels] if i >= channels else 0
                line[i] = (line[i] + ((a + prev[i]) >> 1)) & 255
        elif ftype == 4:
            for i in range(stride):
                a = line[i - channels] if i >= channels else 0
                b = prev[i]
                c = prev[i - channels] if i >= channels else 0
                pp = a + b - c
                pa, pb, pc = abs(pp - a), abs(pp - b), abs(pp - c)
                pr = a if (pa <= pb and pa <= pc) else (b if pb <= pc else c)
                line[i] = (line[i] + pr) & 255
        prev = line
        row = []
        for x in range(w):
            if ctype == 6:
                px = (line[x * 4], line[x * 4 + 1], line[x * 4 + 2], line[x * 4 + 3])
            elif ctype == 2:
                px = (line[x * 3], line[x * 3 + 1], line[x * 3 + 2], 255)
            elif ctype == 3:
                idx = line[x]
                r, g, b = plte[idx * 3:idx * 3 + 3]
                a = trns[idx] if idx < len(trns) else 255
                px = (r, g, b, a)
            elif ctype == 0:
                v = line[x]
                px = (v, v, v, 255)
            else:
                v = line[x * 2]
                px = (v, v, v, line[x * 2 + 1])
            row.append(px)
        rows.append(row)
    return rows, w, h


def tint_entity(src_name, dst_name, stops, gamma=0.85, lum_range=(0.05, 0.67)):
    """Recolours a vanilla mob texture: luminance is mapped across a dark -> mid -> bright gradient.

    lum_range controls which part of the source luminance range is stretched over the gradient,
    so textures with different exposures (black Enderman vs pale Iron Golem) both come out vivid.
    """
    base = os.path.dirname(os.path.abspath(__file__))
    rows, w, h = read_png(os.path.join(base, "vanilla", src_name))
    lo, hi = lum_range
    out = []
    for y in range(h):
        row = []
        for x in range(w):
            r, g, b, a = rows[y][x]
            if a == 0:
                row.append((0, 0, 0, 0))
                continue
            lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
            t = max(0.0, min(1.0, (lum - lo) / max(1e-6, hi - lo))) ** gamma
            col = stops[-1][1]
            for i in range(len(stops) - 1):
                p0, c0 = stops[i]
                p1, c1 = stops[i + 1]
                if p0 <= t <= p1:
                    f = (t - p0) / max(1e-6, p1 - p0)
                    col = tuple(int(c0[k] + (c1[k] - c0[k]) * f) for k in range(3))
                    break
            row.append((col[0], col[1], col[2], 255))
        out.append(row)
    os.makedirs(os.path.join(TEX, "entity"), exist_ok=True)
    write_png(os.path.join(TEX, "entity", dst_name), out)
    print("entity texture:", dst_name, f"{w}x{h}")


def gen_entity_textures():
    # Mana Wisp: deep indigo shadows fading into bright cyan-white highlights
    tint_entity("vex.png", "mana_wisp.png",
                [(0.0, (22, 12, 64)), (0.4, (72, 56, 206)), (0.75, (86, 190, 244)), (1.0, (196, 250, 255))],
                gamma=0.85, lum_range=(0.34, 0.92))
    # Crystal Golem: amethyst body with pale lavender highlights
    tint_entity("iron_golem.png", "crystal_golem.png",
                [(0.0, (30, 16, 68)), (0.45, (116, 62, 206)), (0.8, (176, 124, 248)), (1.0, (236, 208, 255))],
                gamma=0.9, lum_range=(0.34, 0.90))
    # Void Stalker: near-black body with violet highlights
    tint_entity("enderman.png", "void_stalker.png",
                [(0.0, (8, 3, 18)), (0.5, (60, 26, 116)), (1.0, (132, 62, 224))],
                gamma=1.0, lum_range=(0.0, 0.10))
    # Void Stalker eyes layer: only the glowing eye pixels of the vanilla eyes texture
    tint_entity("enderman_eyes.png", "void_stalker_eyes.png",
                [(0.0, (206, 140, 255)), (1.0, (255, 250, 255))], gamma=0.6)


# ----------------------------------------------------------------------------- trial worlds (3.0.0)
def gen_trial_blocks():
    """Four blocks of the trial worlds: scarlet striped, prism dotted, split red/blue and the iron magnet."""
    # --- scarlet_striped_block: grey riveted stone plate with one bold red stripe
    c = Canvas(16, 16)
    rnd = random.Random(3001)
    for y in range(16):
        for x in range(16):
            n = rnd.randint(-6, 6)
            base = (128, 128, 136)
            if x in (0, 15) or y in (0, 15):
                base = (84, 84, 94)
            elif x == 1 or y == 1:
                base = (156, 156, 164)
            elif x == 14 or y == 14:
                base = (104, 104, 112)
            c.set(x, y, (max(0, min(255, base[0] + n)), max(0, min(255, base[1] + n)), max(0, min(255, base[2] + n)), 255))
    for x in range(2, 14):
        c.set(x, 6, H("7a1014"))
        c.set(x, 7, H("e03a34"))
        c.set(x, 8, H("c82226"))
        c.set(x, 9, H("8e1418"))
    c.set(2, 7, H("ff8a72"))
    c.set(3, 7, H("ff6250"))
    c.set(2, 6, H("a01a1c"))
    for x, y in [(2, 2), (13, 2), (2, 13), (13, 13)]:
        c.set(x, y, H("e2dce8"))
        c.set(x, y + 1, H("6a6470"))
    c.save("block", "scarlet_striped_block")

    # --- prism_dotted_block: bright yellow block with red, blue and green spots
    c = Canvas(16, 16)
    rnd = random.Random(3002)
    for y in range(16):
        for x in range(16):
            n = rnd.randint(-6, 6)
            base = (238, 198, 54)
            if x in (0, 15) or y in (0, 15):
                base = (170, 130, 22)
            elif x == 1 or y == 1:
                base = (255, 230, 116)
            elif x == 14 or y == 14:
                base = (208, 164, 34)
            c.set(x, y, (max(0, min(255, base[0] + n)), max(0, min(255, base[1] + n)), max(0, min(255, base[2] + n)), 255))
    dots = [
        (3, 3, "R"), (8, 2, "B"), (12, 4, "G"),
        (2, 8, "G"), (6, 7, "R"), (11, 8, "B"),
        (4, 12, "B"), (9, 12, "G"), (13, 12, "R"),
    ]
    pal = {"R": (H("b81414"), H("ff5a4a")), "B": (H("1636c0"), H("5a8cff")), "G": (H("148a2c"), H("6aee7a"))}
    for dx, dy, k in dots:
        dark, light = pal[k]
        for ox in range(3):
            for oy in range(3):
                c.set(dx - 1 + ox, dy - 1 + oy, dark)
        c.set(dx - 1, dy - 1, light)
        c.set(dx, dy - 1, light)
        c.set(dx - 1, dy, light)
    c.save("block", "prism_dotted_block")

    # --- split_red_blue_block: top half crimson, bottom half blue, dark seam between them
    c = Canvas(16, 16)
    rnd = random.Random(3003)
    for y in range(16):
        for x in range(16):
            n = rnd.randint(-6, 6)
            if y < 8:
                base = (200, 34, 34)
                if y == 0:
                    base = (126, 16, 20)
                elif y == 1:
                    base = (244, 92, 74)
                elif y == 6:
                    base = (230, 62, 50)
                elif y == 7:
                    base = (112, 12, 16)
            else:
                base = (34, 70, 204)
                if y == 8:
                    base = (14, 30, 104)
                elif y == 9:
                    base = (90, 138, 255)
                elif y == 14:
                    base = (58, 106, 236)
                elif y == 15:
                    base = (16, 32, 112)
            if x in (0, 15):
                base = (int(base[0] * 0.62), int(base[1] * 0.62), int(base[2] * 0.62))
            c.set(x, y, (max(0, min(255, base[0] + n)), max(0, min(255, base[1] + n)), max(0, min(255, base[2] + n)), 255))
    c.save("block", "split_red_blue_block")

    # --- iron_magnet_block: brushed iron plate with rivets and a red/blue horseshoe magnet
    c = Canvas(16, 16)
    rnd = random.Random(3004)
    for y in range(16):
        for x in range(16):
            n = rnd.randint(-5, 5) + (4 if (y % 2 == 0) else -2)
            base = (176, 182, 192)
            if x in (0, 15) or y in (0, 15):
                base = (90, 96, 108)
            elif x == 1 or y == 1:
                base = (228, 234, 242)
            elif x == 14 or y == 14:
                base = (124, 130, 144)
            c.set(x, y, (max(0, min(255, base[0] + n)), max(0, min(255, base[1] + n)), max(0, min(255, base[2] + n)), 255))
    for rx, ry in [(2, 2), (12, 2), (2, 12), (12, 12)]:
        c.set(rx, ry, H("565c68"))
        c.set(rx + 1, ry, H("e8ecf2"))
    shape = set()
    for x in range(4, 12):
        for y in (3, 4, 5):
            shape.add((x, y))
    for y in range(6, 13):
        for x in (4, 5, 6, 9, 10, 11):
            shape.add((x, y))
    outline = H("14161c")
    for (sx, sy) in list(shape):
        for ox in (-1, 0, 1):
            for oy in (-1, 0, 1):
                p = (sx + ox, sy + oy)
                if p not in shape and 1 <= p[0] <= 14 and 1 <= p[1] <= 14:
                    c.set(p[0], p[1], outline)
    for (sx, sy) in shape:
        n = rnd.randint(-5, 5)
        if sy <= 5:
            col = H("f4f6fa") if sy == 3 else (H("c8ccd4") if sy == 4 else H("8a909c"))
        elif sy >= 11:
            col = H("c8ccd4") if sy == 11 else H("7a808c")
        elif sx <= 6:
            col = H("ff6a5a") if sx == 4 else (H("d82626") if sx == 5 else H("8a1414"))
        else:
            col = H("6a94ff") if sx == 11 else (H("2a52d8") if sx == 10 else H("14287a"))
        c.set(sx, sy, (max(0, min(255, col[0] + n)), max(0, min(255, col[1] + n)), max(0, min(255, col[2] + n)), 255))
    # arcane spark jumping between the two poles
    c.set(7, 9, H("fff27a"))
    c.set(8, 8, H("ffd23a"))
    c.set(8, 9, H("ffffff"))
    c.set(7, 8, H("ffd23a"))
    c.save("block", "iron_magnet_block")


def key_map(gem_rows):
    """16-row key silhouette around three gem rows (4, 6 and 4 characters wide)."""
    return [
        "................",
        "....dddddddd....",
        "...dGGGGGGGGd...",
        "..dGGd" + gem_rows[0] + "dGGd..",
        "..dGd" + gem_rows[1] + "dGd..",
        "..dGGd" + gem_rows[2] + "dGGd..",
        "....dGGGGGGd....",
        "......dGgd......",
        "......dGGd......",
        "......dGgd......",
        "......dGGdGGd...",
        "......dGgddd....",
        "......dGGdGGd...",
        "......dGgddd....",
        "......dGGd......",
        "......dddd......",
    ]


def gen_trial_keys():
    # key_scarlet: steel key with a red gem
    c = Canvas()
    c.draw_map(key_map(["PPPP", "PWppWP", "PPPP"]), {
        "d": H("281c14"), "G": H("c8ccd4"), "g": H("8a909c"),
        "P": H("d82626"), "p": H("8a1414"), "W": H("ffd6d0")})
    c.save("item", "key_scarlet")

    # key_golden: gold key with a gem dotted red, blue and green
    c = Canvas()
    c.draw_map(key_map(["RBGR", "RWbGWg", "GRBG"]), {
        "d": H("281c14"), "G": H("e6be5a"), "g": H("b98a32"),
        "R": H("d82626"), "r": H("ff6a5a"), "B": H("2a52d8"), "b": H("6a94ff"),
        "G": H("1a9a34"), "g": H("6aee7a"), "W": H("ffffff")})
    c.save("item", "key_golden")

    # key_magnet: steel key with a gem split into red (left) and blue (right)
    c = Canvas()
    rows = key_map(["PPPP", "PWppWP", "PPPP"])
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch == ".":
                continue
            if ch == "d":
                col = H("281c14")
            elif ch == "G":
                col = H("c8ccd4")
            elif ch == "g":
                col = H("8a909c")
            else:
                if x < 8:
                    col = {"P": H("d82626"), "p": H("8a1414"), "W": H("ffd6d0")}[ch]
                else:
                    col = {"P": H("2a52d8"), "p": H("14287a"), "W": H("d6e4ff")}[ch]
            c.set(x, y, col)
    c.save("item", "key_magnet")


def build_texture(src_name, pixel_fn, out_w=None, out_h=None):
    """Loads tools/vanilla/<src_name>; pixel_fn(x, y, (r,g,b,a)) returns a replacement RGBA tuple or None."""
    base = os.path.dirname(os.path.abspath(__file__))
    rows, w, h = read_png(os.path.join(base, "vanilla", src_name))
    out = []
    for y in range(h):
        row = []
        for x in range(w):
            px = rows[y][x]
            res = pixel_fn(x, y, px)
            row.append(px if res is None else res)
        out.append(row)
    if out_w and out_h and (out_w != w or out_h != h):
        sheet = [[(0, 0, 0, 0) for _ in range(out_w)] for _ in range(out_h)]
        for y in range(min(h, out_h)):
            for x in range(min(w, out_w)):
                sheet[y][x] = out[y][x]
        out = sheet
        w, h = out_w, out_h
    return out, w, h


def save_entity(sheet, dst_name):
    os.makedirs(os.path.join(TEX, "entity"), exist_ok=True)
    write_png(os.path.join(TEX, "entity", dst_name), sheet)
    print("entity texture:", dst_name, f"{len(sheet[0])}x{len(sheet)}")


def modify_texture(src_name, dst_name, pixel_fn, out_w=None, out_h=None):
    out, _w, _h = build_texture(src_name, pixel_fn, out_w, out_h)
    save_entity(out, dst_name)
    return out


def grad_col(stops, t):
    t = max(0.0, min(1.0, t))
    col = stops[-1][1]
    for i in range(len(stops) - 1):
        p0, c0 = stops[i]
        p1, c1 = stops[i + 1]
        if p0 <= t <= p1:
            f = (t - p0) / max(1e-6, p1 - p0)
            col = tuple(int(c0[k] + (c1[k] - c0[k]) * f) for k in range(3))
            break
    return col


def lum_of(r, g, b):
    return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0


def gen_trial_mobs():
    # --- White Maned Cow: white coat, golden horns (custom UV at 0,48) and grey mane (texOffs 0,32 / 20,32)
    def cow_px(x, y, px):
        r, g, b, a = px
        if a == 0:
            return None
        t = max(0.0, (lum_of(r, g, b) - 0.10) / 0.62) ** 0.9
        return grad_col([(0.0, (168, 168, 182)), (0.5, (224, 224, 232)), (1.0, (252, 252, 254))], t) + (255,)

    cow = modify_texture("cow.png", "white_maned_cow.png", cow_px, 64, 64)

    def paint_cow_part(sheet, x0, y0, w, h, fn):
        for yy in range(h):
            for xx in range(w):
                sheet[y0 + yy][x0 + xx] = fn(xx, yy, w, h)

    def horn_px(xx, yy, w, h):
        # 4x5 horn UV block: bright gold with a pale top edge
        t = 1.0 - yy / max(1.0, h - 1.0)
        col = grad_col([(0.0, (176, 122, 16)), (0.55, (240, 190, 48)), (1.0, (255, 236, 132))], t)
        if yy == 0 and xx in (1, 2):
            col = (255, 248, 190)
        return col + (255,)

    def mane_px(xx, yy, w, h):
        # vertical hair strands, lighter towards the tips (top)
        t = 1.0 - yy / max(1.0, h - 1.0)
        base = int(150 + 80 * t) + (12 if xx % 3 == 0 else (-14 if xx % 3 == 1 else 0))
        base = max(0, min(255, base))
        return (base, base, min(255, base + 10), 255)

    paint_cow_part(cow, 0, 48, 4, 5, horn_px)
    paint_cow_part(cow, 0, 32, 16, 15, mane_px)
    paint_cow_part(cow, 20, 32, 10, 9, mane_px)
    write_png(os.path.join(TEX, "entity", "white_maned_cow.png"), cow)

    # --- Red Hound: crimson wolf with black scratches across the belly
    def hound_px(x, y, px):
        r, g, b, a = px
        if a == 0:
            return None
        t = ((lum_of(r, g, b) - 0.48) / 0.40) ** 1.0
        return grad_col([(0.0, (74, 8, 10)), (0.45, (150, 20, 20)), (0.8, (196, 32, 30)), (1.0, (244, 88, 72))], t) + (255,)

    hound = modify_texture("wolf.png", "red_hound.png", hound_px)
    scratches = [
        [(30, 23), (31, 24), (32, 25), (33, 26), (34, 27), (35, 28)],
        [(37, 22), (38, 23), (39, 24), (40, 25), (41, 26), (42, 27), (43, 28)],
        [(46, 23), (47, 24), (48, 25), (49, 26), (50, 27), (51, 28), (52, 29)],
        [(54, 24), (55, 25), (56, 26), (57, 27), (58, 28)],
        [(33, 27), (34, 27), (35, 26), (36, 25)],
        [(44, 28), (45, 27), (46, 26), (47, 25)],
    ]
    for line in scratches:
        for (sx, sy) in line:
            if 0 <= sy < len(hound) and 0 <= sx < len(hound[0]) and hound[sy][sx][3] > 0:
                hound[sy][sx] = (16, 8, 10, 255)
    write_png(os.path.join(TEX, "entity", "red_hound.png"), hound)

    # --- Pink Head Fox: vanilla fox sheet with only the head block (texOffs 1,5 -> 28x12) repainted pink
    def fox_px(x, y, px):
        r, g, b, a = px
        if a == 0:
            return None
        if 1 <= x <= 28 and 5 <= y <= 16:
            t = (lum_of(r, g, b) - 0.33) / 0.50
            return grad_col([(0.0, (150, 34, 96)), (0.45, (226, 88, 162)), (0.8, (255, 140, 200)), (1.0, (255, 214, 236))], t) + (255,)
        return None  # ears, nose and legs keep the original fox colours

    modify_texture("fox.png", "pink_head_fox.png", fox_px)

    # --- Red Evoker: robe turns crimson, gold clasp stays, hat and skin become neutral grey
    def evoker_px(x, y, px):
        r, g, b, a = px
        if a == 0:
            return None
        lum = lum_of(r, g, b)
        if g > r + 18 and g > b + 18:
            return None  # green eyes stay
        if r > 140 and g > 100 and b < 120 and r - b > 45:
            return None  # golden clasp
        if lum < 0.33:
            t = (lum - 0.08) / 0.28
            return grad_col([(0.0, (74, 10, 12)), (0.5, (158, 22, 22)), (1.0, (222, 46, 40))], t) + (255,)
        # hat / skin: neutral grey, slightly darker hat on the very top rows
        grey = int(max(0, min(255, 96 + lum * 170)))
        if y < 9:
            grey = int(grey * 0.82)
        return (grey, grey, min(255, grey + 4), 255)

    modify_texture("evoker.png", "red_evoker.png", evoker_px)

    # --- Dotted Creeper: stays green, its dark speckles and face alternate blue and red
    def creeper_px(x, y, px):
        r, g, b, a = px
        if a == 0:
            return None
        lum = lum_of(r, g, b)
        if lum < 0.34:
            if ((x // 2 + y // 2) % 2) == 0:
                return (255, 96, 78, 255) if lum > 0.22 else (222, 40, 36, 255)
            return (104, 148, 255, 255) if lum > 0.22 else (36, 80, 225, 255)
        t = (lum - 0.30) / 0.45
        return grad_col([(0.0, (44, 112, 34)), (0.5, (98, 190, 66)), (1.0, (176, 238, 122))], t) + (255,)

    modify_texture("creeper.png", "dotted_creeper.png", creeper_px)

    # --- Giant Spider: deep plum carapace, glowing crimson eyes layer
    def spider_px(x, y, px):
        r, g, b, a = px
        if a == 0:
            return None
        t = ((lum_of(r, g, b) - 0.12) / 0.18) ** 1.0
        return grad_col([(0.0, (24, 14, 34)), (0.5, (64, 38, 88)), (1.0, (128, 92, 164))], t) + (255,)

    modify_texture("spider.png", "giant_spider.png", spider_px)

    def spider_eyes_px(x, y, px):
        r, g, b, a = px
        if a == 0:
            return None
        return (255, 70, 60, 255)

    modify_texture("spider_eyes.png", "giant_spider_eyes.png", spider_eyes_px)

    # --- Red Ravager: crimson skin
    def ravager_px(x, y, px):
        r, g, b, a = px
        if a == 0:
            return None
        t = ((lum_of(r, g, b) - 0.24) / 0.44) ** 1.0
        return grad_col([(0.0, (58, 6, 8)), (0.45, (150, 20, 20)), (0.8, (212, 42, 34)), (1.0, (250, 100, 80))], t) + (255,)

    modify_texture("ravager.png", "red_ravager.png", ravager_px)

    # --- Two-Form Ghast: polka-dot ghast in two colour schemes
    def ghast_px(stops, dot_a, dot_b, dot_a_hi, dot_b_hi):
        def fn(x, y, px):
            r, g, b, a = px
            if a == 0:
                return None
            t = ((lum_of(r, g, b) - 0.40) / 0.58) ** 1.0
            return grad_col(stops, t) + (255,)
        sheet, _w, _h = build_texture("ghast.png", fn)
        dots = [(cx, cy) for cy in range(2, 32, 6) for cx in range((cy // 6 % 2) * 3 + 2, 64, 6)]
        for i, (cx, cy) in enumerate(dots):
            main, hi = (dot_a, dot_a_hi) if i % 2 == 0 else (dot_b, dot_b_hi)
            for ox in range(2):
                for oy in range(2):
                    px = cx + ox, cy + oy
                    if px[1] < len(sheet) and px[0] < len(sheet[0]) and sheet[px[1]][px[0]][3] > 0:
                        sheet[px[1]][px[0]] = main
            tip = (cx, cy)
            if sheet[tip[1]][tip[0]][3] > 0:
                sheet[tip[1]][tip[0]] = hi
        return sheet

    # form 1: green body with red and blue dots
    sheet1 = ghast_px([(0.0, (26, 78, 28)), (0.5, (70, 162, 62)), (1.0, (164, 240, 138))],
                      (226, 44, 38, 255), (44, 86, 236, 255), (255, 120, 100, 255), (124, 164, 255, 255))
    save_entity(sheet1, "two_form_ghast_form1.png")
    # form 2: red body with blue and green dots
    sheet2 = ghast_px([(0.0, (92, 12, 14)), (0.5, (188, 34, 30)), (1.0, (255, 112, 86))],
                      (48, 92, 240, 255), (40, 196, 72, 255), (132, 168, 255, 255), (130, 248, 140, 255))
    save_entity(sheet2, "two_form_ghast_form2.png")

    # --- Three-Headed Dragon: crimson dragon with blue stripes across the whole body
    def dragon_striped(stops, stripe_dark, stripe_main, stripe_light):
        def px_fn(x, y, px):
            r, g, b, a = px
            if a == 0:
                return None
            t = max(0.0, (lum_of(r, g, b) - 0.05) / 0.46) ** 0.9
            col = grad_col(stops, t)
            # thin vertical stripes every 12 pixels in UV space, with a darker blue edge
            phase = x % 12
            if phase == 0:
                col = stripe_dark
            elif phase == 1:
                col = stripe_main
            return col + (255,)
        return px_fn

    modify_texture("dragon.png", "three_headed_dragon.png",
                   dragon_striped([(0.0, (78, 8, 10)), (0.5, (168, 22, 22)), (1.0, (242, 84, 66))],
                                  (14, 30, 110), (38, 86, 232), (112, 158, 255)))

    def dragon_eyes_px(x, y, px):
        r, g, b, a = px
        if a == 0:
            return None
        return (150, 220, 255, 255) if lum_of(r, g, b) < 0.5 else (240, 250, 255, 255)

    modify_texture("dragon_eyes.png", "three_headed_dragon_eyes.png", dragon_eyes_px)

    def dragon_exploding_px(x, y, px):
        r, g, b, a = px
        if a == 0:
            return None
        t = (lum_of(r, g, b) - 0.6) / 0.4
        return grad_col([(0.0, (220, 70, 40)), (0.6, (255, 150, 80)), (1.0, (255, 236, 200))], t) + (a,)

    modify_texture("dragon_exploding.png", "three_headed_dragon_exploding.png", dragon_exploding_px)


# ----------------------------------------------------------------------------- mod logo
def gen_logo():
    """128x128 mod-list logo: glowing crystal emblem on a dark violet rounded tile."""
    size = 128
    c = Canvas(size, size)
    rnd = random.Random(777)
    scale = 6
    ox = (size - 16 * scale) // 2
    oy = (size - 16 * scale) // 2

    # Collect crystal pixels and build a soft additive halo around them.
    halo = [[0.0] * size for _ in range(size)]
    crystal = []
    for gy, row in enumerate(CRYSTAL_MAP):
        for gx, ch in enumerate(row):
            rgba = CRYSTAL_PALETTE.get(ch)
            if rgba is None:
                continue
            crystal.append((gx, gy, rgba))
            px = ox + gx * scale
            py = oy + gy * scale
            for yy in range(max(0, py - 11), min(size, py + scale + 11)):
                for xx in range(max(0, px - 11), min(size, px + scale + 11)):
                    ddx = xx - (px + scale / 2 - 0.5)
                    ddy = yy - (py + scale / 2 - 0.5)
                    dist = math.hypot(ddx, ddy)
                    if dist < 13.0:
                        f = (1.0 - dist / 13.0) ** 2.4
                        halo[yy][xx] += f * 0.55

    for y in range(size):
        for x in range(size):
            dx = abs(x - 63.5)
            dy = abs(y - 63.5)
            qx = max(dx - (64 - 22), 0.0)
            qy = max(dy - (64 - 22), 0.0)
            dist_out = math.hypot(qx, qy) - 22
            if dist_out > 0.0:
                continue
            r = math.hypot(dx, dy)
            glow = max(0.0, 1.0 - r / 78.0)
            n = rnd.randint(-2, 2)
            red = 16 + 30 * glow * glow + (10 if y < 64 else 0)
            grn = 8 + 14 * glow * glow
            blu = 34 + 62 * glow * glow + (8 if y > 64 else 0)
            hv = min(1.0, halo[y][x])
            red += 150 * hv
            grn += 95 * hv
            blu += 230 * hv
            if dist_out > -2.2:
                red, grn, blu = 186, 138, 255
            elif dist_out > -4.0:
                red, grn, blu = red * 0.6 + 60, grn * 0.6 + 25, blu * 0.6 + 90
            c.set(x, y, (max(0, min(255, int(red + n))), max(0, min(255, int(grn + n))),
                         max(0, min(255, int(blu + n))), 255))

    # Dashed golden orbit ring.
    for y in range(size):
        for x in range(size):
            dd = math.hypot(x - 63.5, y - 63.5)
            if 56.2 <= dd <= 58.2:
                ang = math.degrees(math.atan2(y - 63.5, x - 63.5))
                if int((ang + 180.0) / 12.0) % 2 == 0:
                    c.set(x, y, H("e6be5a") if 57.0 <= dd <= 57.6 else H("a67a32"))

    # Crystal emblem (scaled pixel-art) on top.
    for gx, gy, rgba in crystal:
        for sy in range(scale):
            for sx in range(scale):
                x = ox + gx * scale + sx
                y = oy + gy * scale + sy
                # subtle inner shading: darken the bottom-right of each pixel block
                r, g, b, a = rgba
                if sx == scale - 1 and sy == scale - 1 and (gx + gy) % 2 == 0:
                    r, g, b = int(r * 0.88), int(g * 0.88), int(b * 0.88)
                c.set(x, y, (r, g, b, a))

    # Sparkles.
    for sx, sy, col in [(24, 30, "ffffff"), (104, 40, "f0e6ff"), (96, 100, "7fe9ff"),
                        (30, 98, "f0e6ff"), (63, 15, "fff7ff"), (16, 64, "ffd27a")]:
        c.set(sx, sy, H(col))
        for ddx, ddy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            if 0 <= sx + ddx < size and 0 <= sy + ddy < size:
                c.set(sx + ddx, sy + ddy, H(col, 120))

    write_png(os.path.join(ROOT, "logo.png"), c.px)


# ----------------------------------------------------------------------------- preview sheet
def build_preview():
    """Creates a scaled contact sheet for a quick visual check."""
    names = [
        ("item", "arcanic_crystal"), ("item", "crystal_shard"), ("item", "rune_blank"),
        ("item", "rune_ember"), ("item", "rune_frost"), ("item", "rune_arcane"),
        ("item", "rune_void"), ("item", "rune_verdant"), ("item", "rune_tempest"),
        ("item", "rune_light"), ("item", "rune_shadow"), ("item", "rune_earth"),
        ("item", "apprentice_wand"), ("item", "archmage_staff"), ("item", "grimoire"),
        ("item", "arcane_elixir"),
        ("item", "staff_ember"), ("item", "staff_frost"), ("item", "staff_arcane"),
        ("item", "staff_void"), ("item", "staff_verdant"), ("item", "staff_tempest"),
        ("item", "staff_light"), ("item", "staff_shadow"), ("item", "staff_earth"),
        ("item", "astral_staff"),
        ("item", "arclight_blade"), ("item", "crystal_hammer"), ("item", "voidfang_dagger"),
        ("item", "verdant_scythe"), ("item", "rift_key"), ("item", "mana_totem"),
        ("item", "aether_shard"),
        ("block", "arcanic_ore"), ("block", "arcanic_crystal_block"),
        ("block", "runic_stone"), ("block", "altar_top"), ("block", "altar_side"),
        ("block", "altar_bottom"), ("block", "aether_ore"), ("block", "rift_gateway"),
        ("block", "scarlet_striped_block"), ("block", "prism_dotted_block"),
        ("block", "split_red_blue_block"), ("block", "iron_magnet_block"),
        ("item", "key_scarlet"), ("item", "key_golden"), ("item", "key_magnet"),
    ]
    scale = 6
    cols = 7
    rows = (len(names) + cols - 1) // cols
    sheet = [[(24, 20, 36, 255) for _ in range(cols * (16 * scale + 4) + 4)] for _ in range(rows * (16 * scale + 4) + 4)]

    def load(path):
        # minimal PNG decoder for our own RGBA non-interlaced files
        data = open(path, "rb").read()
        pos = 8
        idat = b""
        w = h = 0
        while pos < len(data):
            length = struct.unpack(">I", data[pos:pos + 4])[0]
            tag = data[pos + 4:pos + 8]
            payload = data[pos + 8:pos + 8 + length]
            pos += 12 + length
            if tag == b"IHDR":
                w, h = struct.unpack(">II", payload[:8])
            elif tag == b"IDAT":
                idat += payload
        raw = zlib.decompress(idat)
        px = []
        stride = w * 4 + 1
        for y in range(h):
            row = raw[y * stride + 1:(y + 1) * stride]
            px.append([tuple(row[x * 4:x * 4 + 4]) for x in range(w)])
        return px

    for idx, (category, name) in enumerate(names):
        path = os.path.join(TEX, category, name + ".png")
        if not os.path.exists(path):
            continue
        px = load(path)
        cx = 4 + (idx % cols) * (16 * scale + 4)
        cy = 4 + (idx // cols) * (16 * scale + 4)
        for y in range(16):
            for x in range(16):
                r, g, b, a = px[y][x]
                if a == 0:
                    continue
                for sy in range(scale):
                    for sx in range(scale):
                        sheet[cy + y * scale + sy][cx + x * scale + sx] = (r, g, b, 255)
    out = os.path.join(os.path.dirname(os.path.abspath(__file__)), "preview_textures.png")
    write_png(out, sheet)
    print("preview:", out)


if __name__ == "__main__":
    gen_crystals()
    gen_runes()
    gen_wands()
    gen_misc_items()
    gen_blocks()
    gen_new_items()
    gen_particles()
    gen_mob_effect_icons()
    gen_gui()
    gen_entity_textures()
    gen_trial_blocks()
    gen_trial_keys()
    gen_trial_mobs()
    gen_logo()
    build_preview()
    print("textures written to", TEX)
