"""Builds a preview sheet of entity textures and mob-effect icons (for manual visual checks)."""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_textures as g  # noqa: E402

tex = g.TEX


def load(cat, name):
    return g.read_png(os.path.join(tex, cat, name))


sheet_w, sheet_h = 560, 520
sheet = [[(22, 18, 34, 255) for _ in range(sheet_w)] for _ in range(sheet_h)]


def blit(px, ox, oy, scale):
    h = len(px)
    w = len(px[0])
    for y in range(h):
        for x in range(w):
            r, gg, b, a = px[y][x]
            if a == 0:
                continue
            for sy in range(scale):
                for sx in range(scale):
                    yy = oy + y * scale + sy
                    xx = ox + x * scale + sx
                    if 0 <= yy < sheet_h and 0 <= xx < sheet_w:
                        # additive-ish blend over the dark sheet so alpha shows
                        sr, sg, sb, _ = sheet[yy][xx]
                        f = a / 255.0
                        sheet[yy][xx] = (int(r * f + sr * (1 - f)), int(gg * f + sg * (1 - f)),
                                         int(b * f + sb * (1 - f)), 255)


px, w, h = load("entity", "crystal_golem.png")
blit(px, 6, 6, 2)
px, w, h = load("entity", "void_stalker.png")
blit(px, 6, 270, 4)
px, w, h = load("entity", "void_stalker_eyes.png")
blit(px, 150, 270, 4)
px, w, h = load("entity", "mana_wisp.png")
blit(px, 420, 6, 3)
px, w, h = load("mob_effect", "arcane_shield.png")
blit(px, 420, 130, 6)
px, w, h = load("mob_effect", "frostbite.png")
blit(px, 420, 250, 6)

g.write_png(os.path.join(os.path.dirname(os.path.abspath(__file__)), "preview_entities.png"), sheet)
print("ok")
