"""Generates all JSON data/assets for Arcanum (models, recipes, loot, worldgen, advancements)."""
import json
import os

ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources"))
TOOLS = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(ROOT, "assets", "arcanum")
DATA = os.path.join(ROOT, "data")


def write_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")


def simple_item_model(name):
    write_json(os.path.join(ASSETS, "models", "item", name + ".json"), {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": f"arcanum:item/{name}"}
    })


# ----------------------------------------------------------------------------- models
BLOCKS = ["arcanic_ore", "arcanic_crystal_block", "runic_stone", "arcane_altar",
          "aether_ore", "rift_gateway",
          "scarlet_striped_block", "prism_dotted_block", "split_red_blue_block", "iron_magnet_block"]

CUBE_ALL_BLOCKS = ["arcanic_ore", "arcanic_crystal_block", "runic_stone", "aether_ore", "rift_gateway",
                   "scarlet_striped_block", "prism_dotted_block", "split_red_blue_block", "iron_magnet_block"]

TRIAL_BLOCKS = ["scarlet_striped_block", "prism_dotted_block", "split_red_blue_block", "iron_magnet_block"]

SIMPLE_ITEMS = [
    "arcanic_crystal", "crystal_shard", "aether_shard", "rune_blank", "rune_ember", "rune_frost",
    "rune_arcane", "rune_void", "rune_verdant", "rune_tempest", "rune_light", "rune_shadow", "rune_earth",
    "apprentice_wand", "archmage_staff",
    "staff_ember", "staff_frost", "staff_arcane", "staff_void", "staff_verdant", "staff_tempest",
    "staff_light", "staff_shadow", "staff_earth", "astral_staff",
    "arclight_blade", "crystal_hammer", "voidfang_dagger", "verdant_scythe",
    "rift_key", "key_scarlet", "key_golden", "key_magnet", "mana_totem", "grimoire", "arcane_elixir",
]

MOB_EGGS = ["mana_wisp", "crystal_golem", "void_stalker",
            "white_maned_cow", "red_hound", "pink_head_fox", "red_evoker", "dotted_creeper", "giant_spider",
            "three_headed_dragon", "red_ravager", "two_form_ghast"]


def gen_models():
    for name in BLOCKS:
        write_json(os.path.join(ASSETS, "blockstates", name + ".json"),
                   {"variants": {"": {"model": f"arcanum:block/{name}"}}})
        write_json(os.path.join(ASSETS, "models", "item", name + ".json"),
                   {"parent": f"arcanum:block/{name}"})

    for name in CUBE_ALL_BLOCKS:
        write_json(os.path.join(ASSETS, "models", "block", name + ".json"), {
            "parent": "minecraft:block/cube_all",
            "textures": {"all": f"arcanum:block/{name}"}
        })

    write_json(os.path.join(ASSETS, "models", "block", "arcane_altar.json"), {
        "parent": "minecraft:block/cube_bottom_top",
        "textures": {
            "top": "arcanum:block/altar_top",
            "side": "arcanum:block/altar_side",
            "bottom": "arcanum:block/altar_bottom"
        }
    })

    for name in SIMPLE_ITEMS:
        simple_item_model(name)

    for name in MOB_EGGS:
        write_json(os.path.join(ASSETS, "models", "item", name + "_spawn_egg.json"),
                   {"parent": "minecraft:item/template_spawn_egg"})


# ----------------------------------------------------------------------------- particles
PARTICLES = ["ember_spark", "frost_spark", "arcane_spark", "void_spark", "verdant_spark",
             "tempest_spark", "lumen_spark", "umbra_spark", "terra_spark"]


def gen_particles():
    for name in PARTICLES:
        write_json(os.path.join(ASSETS, "particles", name + ".json"),
                   {"textures": ["arcanum:glow_0", "arcanum:glow_1", "arcanum:glow_2"]})


# ----------------------------------------------------------------------------- loot & tags
def ore_loot(block_name, drop):
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{
                "type": "minecraft:alternatives",
                "children": [
                    {
                        "type": "minecraft:item",
                        "name": f"arcanum:{block_name}",
                        "conditions": [{
                            "condition": "minecraft:match_tool",
                            "predicate": {"enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}
                        }]
                    },
                    {
                        "type": "minecraft:item",
                        "name": f"arcanum:{drop}",
                        "functions": [
                            {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
                            {"function": "minecraft:explosion_decay"}
                        ]
                    }
                ]
            }],
            "conditions": [{"condition": "minecraft:survives_explosion"}]
        }]
    }


def self_drop(block_name):
    return {
        "type": "minecraft:block",
        "pools": [{
            "rolls": 1.0,
            "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": f"arcanum:{block_name}"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}]
        }]
    }


def entity_loot(pools):
    return {"type": "minecraft:entity", "pools": pools}


def item_entry(item, min_count=1, max_count=1, chance=None):
    entry = {
        "type": "minecraft:item",
        "name": item,
        "functions": [{
            "function": "minecraft:set_count",
            "count": {"type": "minecraft:uniform", "min": float(min_count), "max": float(max_count)}
        }]
    }
    if chance is not None:
        entry["conditions"] = [{"condition": "minecraft:random_chance", "chance": chance}]
    return entry


def gen_loot_and_tags():
    loot = os.path.join(DATA, "arcanum", "loot_tables", "blocks")
    write_json(os.path.join(loot, "arcanic_ore.json"), ore_loot("arcanic_ore", "crystal_shard"))
    write_json(os.path.join(loot, "aether_ore.json"), ore_loot("aether_ore", "aether_shard"))
    for name in ["arcanic_crystal_block", "runic_stone", "arcane_altar", "rift_gateway"] + TRIAL_BLOCKS:
        write_json(os.path.join(loot, name + ".json"), self_drop(name))

    entity_loot_dir = os.path.join(DATA, "arcanum", "loot_tables", "entities")
    write_json(os.path.join(entity_loot_dir, "mana_wisp.json"), entity_loot([
        {"rolls": 1.0, "bonus_rolls": 0.0,
         "entries": [item_entry("arcanum:crystal_shard", 1, 2)]},
        {"rolls": 1.0, "bonus_rolls": 0.0,
         "entries": [item_entry("arcanum:aether_shard", 1, 1, chance=0.2)]},
        {"rolls": 1.0, "bonus_rolls": 0.0,
         "entries": [item_entry("minecraft:glowstone_dust", 1, 2, chance=0.5)]},
    ]))
    write_json(os.path.join(entity_loot_dir, "crystal_golem.json"), entity_loot([
        {"rolls": 1.0, "bonus_rolls": 0.0,
         "entries": [item_entry("arcanum:arcanic_crystal", 1, 2)]},
        {"rolls": 1.0, "bonus_rolls": 0.0,
         "entries": [item_entry("arcanum:crystal_shard", 2, 4)]},
        {"rolls": 1.0, "bonus_rolls": 0.0,
         "entries": [item_entry("arcanum:aether_shard", 1, 2, chance=0.55)]},
    ]))
    write_json(os.path.join(entity_loot_dir, "void_stalker.json"), entity_loot([
        {"rolls": 1.0, "bonus_rolls": 0.0,
         "entries": [item_entry("arcanum:aether_shard", 1, 2)]},
        {"rolls": 1.0, "bonus_rolls": 0.0,
         "entries": [item_entry("minecraft:ender_pearl", 1, 1, chance=0.5)]},
        {"rolls": 1.0, "bonus_rolls": 0.0,
         "entries": [item_entry("arcanum:arcanic_crystal", 1, 1, chance=0.35)]},
    ]))

    # --- Trial world mobs & bosses (3.0.0)
    def single(item, lo, hi, chance=None):
        return {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [item_entry(item, lo, hi, chance=chance)]}

    write_json(os.path.join(entity_loot_dir, "white_maned_cow.json"), entity_loot([
        single("minecraft:leather", 1, 3),
        single("minecraft:beef", 1, 3),
    ]))
    write_json(os.path.join(entity_loot_dir, "red_hound.json"), entity_loot([
        single("minecraft:bone", 1, 2, chance=0.6),
        single("minecraft:rotten_flesh", 1, 2, chance=0.4),
    ]))
    write_json(os.path.join(entity_loot_dir, "pink_head_fox.json"), entity_loot([
        single("minecraft:sweet_berries", 1, 2, chance=0.5),
        single("arcanum:crystal_shard", 1, 1, chance=0.3),
    ]))
    write_json(os.path.join(entity_loot_dir, "red_evoker.json"), entity_loot([
        single("minecraft:emerald", 1, 1),
        single("arcanum:arcanic_crystal", 1, 1, chance=0.5),
        single("arcanum:rune_shadow", 1, 1, chance=0.2),
    ]))
    write_json(os.path.join(entity_loot_dir, "dotted_creeper.json"), entity_loot([
        single("minecraft:gunpowder", 1, 3),
        single("minecraft:redstone", 1, 2, chance=0.4),
    ]))
    write_json(os.path.join(entity_loot_dir, "giant_spider.json"), entity_loot([
        single("minecraft:string", 1, 3),
        single("minecraft:spider_eye", 1, 2, chance=0.5),
    ]))
    write_json(os.path.join(entity_loot_dir, "red_ravager.json"), entity_loot([
        single("minecraft:saddle", 1, 1),
        single("minecraft:emerald", 4, 8),
        single("arcanum:aether_shard", 2, 4),
    ]))
    write_json(os.path.join(entity_loot_dir, "two_form_ghast.json"), entity_loot([
        single("minecraft:ghast_tear", 2, 4),
        single("minecraft:gunpowder", 3, 6),
        single("arcanum:aether_shard", 2, 4),
        single("arcanum:arcanic_crystal", 1, 2, chance=0.6),
    ]))
    # three_headed_dragon drops nothing (like the Ender Dragon); the fight is its own reward.

    block_tags = os.path.join(DATA, "minecraft", "tags", "blocks")
    write_json(os.path.join(block_tags, "mineable", "pickaxe.json"), {
        "replace": False,
        "values": [f"arcanum:{b}" for b in BLOCKS]
    })
    write_json(os.path.join(block_tags, "needs_stone_tool.json"), {
        "replace": False,
        "values": ["arcanum:runic_stone", "arcanum:arcane_altar"]
    })
    write_json(os.path.join(block_tags, "needs_iron_tool.json"), {
        "replace": False,
        "values": ["arcanum:arcanic_ore", "arcanum:arcanic_crystal_block",
                   "arcanum:aether_ore", "arcanum:rift_gateway"] + [f"arcanum:{b}" for b in TRIAL_BLOCKS]
    })

    item_tags = os.path.join(DATA, "arcanum", "tags", "items")
    write_json(os.path.join(item_tags, "runes.json"), {
        "replace": False,
        "values": [
            "arcanum:rune_blank", "arcanum:rune_ember", "arcanum:rune_frost",
            "arcanum:rune_arcane", "arcanum:rune_void", "arcanum:rune_verdant", "arcanum:rune_tempest",
            "arcanum:rune_light", "arcanum:rune_shadow", "arcanum:rune_earth"
        ]
    })


# ----------------------------------------------------------------------------- recipes
def shaped(name, pattern, key, result, count=1):
    entry = {"item": result} if count == 1 else {"item": result, "count": count}
    write_json(os.path.join(DATA, "arcanum", "recipes", name + ".json"), {
        "type": "minecraft:crafting_shaped",
        "pattern": pattern,
        "key": {k: {"item": v} for k, v in key.items()},
        "result": entry
    })


def shapeless(name, ingredients, result, count=1):
    entry = {"item": result} if count == 1 else {"item": result, "count": count}
    write_json(os.path.join(DATA, "arcanum", "recipes", name + ".json"), {
        "type": "minecraft:crafting_shapeless",
        "ingredients": ingredients,
        "result": entry
    })


def ritual(name, item, crystals, result, count=1):
    entry = {"item": result} if count == 1 else {"item": result, "count": count}
    write_json(os.path.join(DATA, "arcanum", "recipes", "ritual", name + ".json"), {
        "type": "arcanum:ritual",
        "input": {"item": item},
        "crystals": crystals,
        "result": entry
    })


STAFF_ELEMENTS = ["ember", "frost", "arcane", "void", "verdant", "tempest", "light", "shadow", "earth"]


def gen_recipes():
    shaped("arcanic_crystal", ["SS", "SS"], {"S": "arcanum:crystal_shard"}, "arcanum:arcanic_crystal")
    shaped("arcanic_crystal_block", ["CCC", "CCC", "CCC"], {"C": "arcanum:arcanic_crystal"}, "arcanum:arcanic_crystal_block")
    shapeless("arcanic_crystal_from_block", [{"item": "arcanum:arcanic_crystal_block"}], "arcanum:arcanic_crystal", 9)
    shapeless("runic_stone", [{"item": "minecraft:stone"}, {"item": "minecraft:stone"},
                              {"item": "minecraft:stone"}, {"item": "minecraft:stone"},
                              {"item": "arcanum:crystal_shard"}], "arcanum:runic_stone", 2)
    shaped("arcane_altar", [" R ", "RCR", " R "], {"R": "arcanum:runic_stone", "C": "arcanum:arcanic_crystal"}, "arcanum:arcane_altar")
    shaped("apprentice_wand", ["  C", " S ", "S  "], {"C": "arcanum:arcanic_crystal", "S": "minecraft:stick"}, "arcanum:apprentice_wand")
    shapeless("grimoire", [{"item": "minecraft:book"}, {"item": "arcanum:arcanic_crystal"}], "arcanum:grimoire")
    shapeless("rune_blank", [{"item": "minecraft:stone"}, {"item": "arcanum:crystal_shard"}], "arcanum:rune_blank", 2)
    shapeless("rune_ember", [{"item": "arcanum:rune_blank"}, {"item": "minecraft:blaze_powder"}], "arcanum:rune_ember")
    shapeless("rune_frost", [{"item": "arcanum:rune_blank"}, {"item": "minecraft:snowball"}], "arcanum:rune_frost")
    shapeless("rune_arcane", [{"item": "arcanum:rune_blank"}, {"item": "minecraft:amethyst_shard"}], "arcanum:rune_arcane")
    shapeless("rune_void", [{"item": "arcanum:rune_blank"}, {"item": "minecraft:ender_pearl"}], "arcanum:rune_void")
    shapeless("rune_verdant", [{"item": "arcanum:rune_blank"}, {"item": "minecraft:bone_meal"}], "arcanum:rune_verdant")
    shapeless("rune_tempest", [{"item": "arcanum:rune_blank"}, {"item": "minecraft:lightning_rod"}], "arcanum:rune_tempest")
    shapeless("rune_light", [{"item": "arcanum:rune_blank"}, {"item": "minecraft:glowstone_dust"}], "arcanum:rune_light")
    shapeless("rune_shadow", [{"item": "arcanum:rune_blank"}, {"item": "minecraft:ink_sac"}], "arcanum:rune_shadow")
    shapeless("rune_earth", [{"item": "arcanum:rune_blank"}, {"item": "minecraft:iron_ingot"}], "arcanum:rune_earth")
    shapeless("arcane_elixir", [{"item": "minecraft:glass_bottle"}, {"item": "arcanum:crystal_shard"},
                                {"tag": "arcanum:runes"}], "arcanum:arcane_elixir")

    ritual("archmage_staff", "arcanum:apprentice_wand", 4, "arcanum:archmage_staff")
    ritual("astral_staff", "arcanum:archmage_staff", 8, "arcanum:astral_staff")
    ritual("arcane_elixir_infusion", "arcanum:arcane_elixir", 2, "arcanum:arcane_elixir", 3)
    ritual("crystal_transmutation", "arcanum:crystal_shard", 1, "arcanum:arcanic_crystal", 2)

    # Elemental staffs: a rune atop a runic shaft.
    for element in STAFF_ELEMENTS:
        shaped("staff_" + element, ["  R", " S ", "S  "],
               {"R": f"arcanum:rune_{element}", "S": "arcanum:runic_stone"}, f"arcanum:staff_{element}")

    # Runic weapons.
    shaped("arclight_blade", ["  A", " A ", "S  "], {"A": "arcanum:aether_shard", "S": "arcanum:runic_stone"}, "arcanum:arclight_blade")
    shaped("crystal_hammer", ["CCC", "CSC", " S "], {"C": "arcanum:arcanic_crystal", "S": "arcanum:runic_stone"}, "arcanum:crystal_hammer")
    shaped("voidfang_dagger", ["  A", "  S", " S "], {"A": "arcanum:aether_shard", "S": "arcanum:runic_stone"}, "arcanum:voidfang_dagger")
    shaped("verdant_scythe", ["CCC", "  C", " S "], {"C": "arcanum:arcanic_crystal", "S": "arcanum:runic_stone"}, "arcanum:verdant_scythe")

    # Rift travel and weather.
    shaped("rift_gateway", [" A ", "ACA", " A "], {"A": "arcanum:aether_shard", "C": "arcanum:arcanic_crystal_block"}, "arcanum:rift_gateway")
    shaped("rift_key", ["  A", " G ", "E  "], {"A": "arcanum:aether_shard", "G": "minecraft:gold_ingot", "E": "minecraft:ender_pearl"}, "arcanum:rift_key")
    shaped("mana_totem", [" C ", "CAC", " C "], {"C": "arcanum:arcanic_crystal", "A": "arcanum:aether_shard"}, "arcanum:mana_totem")

    # Trial world keys and the iron magnet block (3.0.0).
    shaped("key_scarlet", [" S ", "AGA", " S "],
           {"S": "arcanum:scarlet_striped_block", "A": "arcanum:aether_shard", "G": "minecraft:gold_ingot"}, "arcanum:key_scarlet")
    shaped("key_golden", [" S ", "AGA", " S "],
           {"S": "arcanum:prism_dotted_block", "A": "arcanum:aether_shard", "G": "minecraft:gold_ingot"}, "arcanum:key_golden")
    shaped("key_magnet", [" S ", "AGA", " S "],
           {"S": "arcanum:split_red_blue_block", "A": "arcanum:aether_shard", "G": "minecraft:iron_ingot"}, "arcanum:key_magnet")
    shaped("iron_magnet_block", ["III", "RCR", "III"],
           {"I": "minecraft:iron_ingot", "R": "minecraft:redstone", "C": "arcanum:arcanic_crystal"}, "arcanum:iron_magnet_block")


# ----------------------------------------------------------------------------- advancements
ADVANCEMENTS = [
    ("root", None, "arcanum:arcanic_crystal", "task", True),
    ("arcanic_crystal", "root", "arcanum:arcanic_crystal", "task", False),
    ("apprentice_wand", "arcanic_crystal", "arcanum:apprentice_wand", "task", False),
    ("arcane_altar", "apprentice_wand", "arcanum:arcane_altar", "goal", False),
    ("first_ritual", "arcane_altar", "arcanum:archmage_staff", "goal", False),
    ("first_spell", "apprentice_wand", "arcanum:rune_ember", "goal", False),
    ("archmage", "first_ritual", "arcanum:archmage_staff", "challenge", False),
    ("master_of_six", "first_spell", "arcanum:rune_light", "challenge", False),
    ("aether_rift", "first_spell", "arcanum:rift_key", "goal", False),
    ("aether_forged", "aether_rift", "arcanum:astral_staff", "goal", False),
    ("storm_caller", "aether_rift", "arcanum:mana_totem", "challenge", False),
]


def gen_advancements():
    base = os.path.join(DATA, "arcanum", "advancements")
    for name, parent, icon, frame, is_root in ADVANCEMENTS:
        display = {
            "icon": {"item": icon},
            "title": {"translate": f"advancements.arcanum.{name}.title"},
            "description": {"translate": f"advancements.arcanum.{name}.description"},
            "frame": frame,
            "show_toast": True,
            "announce_to_chat": True,
            "hidden": False
        }
        if is_root:
            display["background"] = "minecraft:textures/gui/advancements/backgrounds/stone.png"
        obj = {
            "display": display,
            "criteria": {"code": {"trigger": "minecraft:impossible"}}
        }
        if parent:
            obj["parent"] = f"arcanum:{parent}"
        write_json(os.path.join(base, name + ".json"), obj)


# ----------------------------------------------------------------------------- worldgen
def gen_worldgen():
    wg = os.path.join(DATA, "arcanum", "worldgen")

    # --- Arcanic Ore (Overworld)
    write_json(os.path.join(wg, "configured_feature", "arcanic_ore.json"), {
        "type": "minecraft:ore",
        "config": {
            "discard_chance_on_air_exposure": 0.0,
            "size": 5,
            "targets": [
                {
                    "target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"},
                    "state": {"Name": "arcanum:arcanic_ore"}
                },
                {
                    "target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:deepslate_ore_replaceables"},
                    "state": {"Name": "arcanum:arcanic_ore"}
                }
            ]
        }
    })
    write_json(os.path.join(wg, "placed_feature", "arcanic_ore.json"), {
        "feature": "arcanum:arcanic_ore",
        "placement": [
            {"type": "minecraft:count", "count": 4},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:height_range", "height": {
                "type": "minecraft:uniform",
                "min_inclusive": {"absolute": -64},
                "max_inclusive": {"absolute": 16}
            }},
            {"type": "minecraft:biome"}
        ]
    })
    write_json(os.path.join(DATA, "arcanum", "forge", "biome_modifier", "arcanic_ore.json"), {
        "type": "forge:add_features",
        "biomes": "#minecraft:is_overworld",
        "features": "arcanum:arcanic_ore",
        "step": "underground_ores"
    })

    # --- Aether Ore (Aether Rift)
    write_json(os.path.join(wg, "configured_feature", "aether_ore.json"), {
        "type": "minecraft:ore",
        "config": {
            "discard_chance_on_air_exposure": 0.0,
            "size": 7,
            "targets": [
                {
                    "target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:stone_ore_replaceables"},
                    "state": {"Name": "arcanum:aether_ore"}
                }
            ]
        }
    })
    write_json(os.path.join(wg, "placed_feature", "aether_ore.json"), {
        "feature": "arcanum:aether_ore",
        "placement": [
            {"type": "minecraft:count", "count": 10},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:height_range", "height": {
                "type": "minecraft:uniform",
                "min_inclusive": {"absolute": 8},
                "max_inclusive": {"absolute": 216}
            }},
            {"type": "minecraft:biome"}
        ]
    })

    # --- Aether Rift biome
    write_json(os.path.join(wg, "biome", "aether_rift.json"), {
        "has_precipitation": True,
        "temperature": 0.6,
        "downfall": 0.7,
        "effects": {
            "sky_color": 4862632,
            "fog_color": 7225548,
            "water_color": 3651304,
            "water_fog_color": 2037344,
            "mood_sound": {
                "sound": "minecraft:ambient.cave",
                "tick_delay": 5000,
                "block_search_extent": 8,
                "offset": 2.0
            },
            "particle": {
                "options": {"type": "arcanum:arcane_spark"},
                "probability": 0.02
            }
        },
        "carvers": {"air": []},
        "features": [
            [], [], [], [], [], [], ["arcanum:aether_ore"], [], [], [], []
        ],
        "spawners": {
            "monster": [
                {"type": "arcanum:mana_wisp", "weight": 40, "minCount": 1, "maxCount": 3},
                {"type": "arcanum:void_stalker", "weight": 20, "minCount": 1, "maxCount": 2},
                {"type": "arcanum:crystal_golem", "weight": 6, "minCount": 1, "maxCount": 1}
            ],
            "creature": [],
            "ambient": [],
            "axolotls": [],
            "underground_water_creature": [],
            "water_creature": [],
            "water_ambient": [],
            "misc": []
        },
        "spawn_costs": {}
    })

    # --- Aether Rift noise settings (vanilla floating islands terrain, custom crystal surface)
    with open(os.path.join(TOOLS, "vanilla_floating_islands.json"), "r", encoding="utf-8") as f:
        noise = json.load(f)
    noise["surface_rule"] = {
        "type": "minecraft:sequence",
        "sequence": [
            {
                "type": "minecraft:condition",
                "if_true": {
                    "type": "minecraft:stone_depth",
                    "offset": 0,
                    "surface_type": "floor",
                    "add_surface_depth": False,
                    "secondary_depth_range": 0
                },
                "then_run": {
                    "type": "minecraft:sequence",
                    "sequence": [
                        {
                            "type": "minecraft:condition",
                            "if_true": {
                                "type": "minecraft:noise_threshold",
                                "noise": "minecraft:surface",
                                "min_threshold": -0.12,
                                "max_threshold": 0.12
                            },
                            "then_run": {
                                "type": "minecraft:block",
                                "result_state": {"Name": "minecraft:calcite"}
                            }
                        },
                        {
                            "type": "minecraft:block",
                            "result_state": {"Name": "minecraft:amethyst_block"}
                        }
                    ]
                }
            },
            {
                "type": "minecraft:condition",
                "if_true": {
                    "type": "minecraft:stone_depth",
                    "offset": 0,
                    "surface_type": "floor",
                    "add_surface_depth": True,
                    "secondary_depth_range": 3
                },
                "then_run": {
                    "type": "minecraft:block",
                    "result_state": {"Name": "minecraft:calcite"}
                }
            }
        ]
    }
    write_json(os.path.join(wg, "noise_settings", "aether_rift.json"), noise)

    # --- Dimension type + dimension
    write_json(os.path.join(DATA, "arcanum", "dimension_type", "aether_rift.json"), {
        "ambient_light": 0.0,
        "bed_works": False,
        "coordinate_scale": 1.0,
        "effects": "minecraft:overworld",
        "has_ceiling": False,
        "has_raids": False,
        "has_skylight": True,
        "height": 256,
        "infiniburn": "#minecraft:infiniburn_overworld",
        "logical_height": 256,
        "min_y": 0,
        "monster_spawn_block_light_limit": 0,
        "monster_spawn_light_level": {
            "type": "minecraft:uniform",
            "value": {"max_inclusive": 15, "min_inclusive": 0}
        },
        "natural": True,
        "piglin_safe": False,
        "respawn_anchor_works": False,
        "ultrawarm": False
    })
    write_json(os.path.join(DATA, "arcanum", "dimension", "aether_rift.json"), {
        "type": "arcanum:aether_rift",
        "generator": {
            "type": "minecraft:noise",
            "biome_source": {
                "type": "minecraft:fixed",
                "biome": "arcanum:aether_rift"
            },
            "settings": "arcanum:aether_rift"
        }
    })


# ----------------------------------------------------------------------------- trial worlds (3.0.0)
TRIAL_WORLDS = {
    "scarlet": {
        "block": "arcanum:scarlet_striped_block", "boss": "arcanum:three_headed_dragon",
        "sky": 0x8E3B3B, "fog": 0xA87676, "water": 0x5A7AA8, "water_fog": 0x2E2A3A,
        "rune": "ember", "temp": 0.7, "downfall": 0.4,
    },
    "golden": {
        "block": "arcanum:prism_dotted_block", "boss": "arcanum:red_ravager",
        "sky": 0xE8B83A, "fog": 0xF0D27A, "water": 0x3AB8D8, "water_fog": 0x7A6A2A,
        "rune": "light", "temp": 0.9, "downfall": 0.3,
    },
    "magnet": {
        "block": "arcanum:split_red_blue_block", "boss": "arcanum:two_form_ghast",
        "sky": 0x4A3FC8, "fog": 0x8A6AE0, "water": 0x3A8AD8, "water_fog": 0x1E1E6A,
        "rune": "earth", "temp": 0.5, "downfall": 0.6,
    },
}


def gen_trial_worlds():
    """Generates the three trial worlds: dimension types, dimensions, noise settings, biomes,
    themed house features and their chest loot tables."""
    with open(os.path.join(TOOLS, "vanilla_overworld.json"), "r", encoding="utf-8") as f:
        overworld_noise = json.load(f)
    wg = os.path.join(DATA, "arcanum", "worldgen")

    for key, world in TRIAL_WORLDS.items():
        dim_id = f"{key}_world"

        # --- noise settings: overworld terrain generator, but every stone/surface block is the themed block
        noise = json.loads(json.dumps(overworld_noise))
        noise["default_block"] = {"Name": world["block"]}
        noise["surface_rule"] = {"type": "minecraft:block", "result_state": {"Name": world["block"]}}
        write_json(os.path.join(wg, "noise_settings", dim_id + ".json"), noise)

        # --- biome: the world's sky colours, all six mobs (hostile + passive) and the world boss (rare)
        spawners = {
            "monster": [
                {"type": "arcanum:red_hound", "weight": 20, "minCount": 1, "maxCount": 3},
                {"type": "arcanum:red_evoker", "weight": 10, "minCount": 1, "maxCount": 1},
                {"type": "arcanum:dotted_creeper", "weight": 18, "minCount": 1, "maxCount": 2},
                {"type": "arcanum:giant_spider", "weight": 16, "minCount": 1, "maxCount": 2},
                {"type": world["boss"], "weight": 1, "minCount": 1, "maxCount": 1},
            ],
            "creature": [
                {"type": "arcanum:white_maned_cow", "weight": 10, "minCount": 2, "maxCount": 4},
                {"type": "arcanum:pink_head_fox", "weight": 8, "minCount": 1, "maxCount": 3},
            ],
            "ambient": [], "axolotls": [], "underground_water_creature": [],
            "water_creature": [], "water_ambient": [], "misc": [],
        }
        features = [[] for _ in range(11)]
        features[4] = [f"arcanum:{key}_house"]  # surface_structures step: themed houses
        write_json(os.path.join(wg, "biome", dim_id + ".json"), {
            "has_precipitation": True,
            "temperature": world["temp"],
            "downfall": world["downfall"],
            "effects": {
                "sky_color": world["sky"],
                "fog_color": world["fog"],
                "water_color": world["water"],
                "water_fog_color": world["water_fog"],
                "mood_sound": {"sound": "minecraft:ambient.cave", "tick_delay": 6000,
                               "block_search_extent": 8, "offset": 2.0},
            },
            "carvers": {"air": []},
            "features": features,
            "spawners": spawners,
            "spawn_costs": {},
        })

        # --- dimension type: overworld-like, 384 blocks tall, beds work, no raids
        write_json(os.path.join(DATA, "arcanum", "dimension_type", dim_id + ".json"), {
            "ambient_light": 0.0,
            "bed_works": True,
            "coordinate_scale": 1.0,
            "effects": "minecraft:overworld",
            "has_ceiling": False,
            "has_raids": False,
            "has_skylight": True,
            "height": 384,
            "infiniburn": "#minecraft:infiniburn_overworld",
            "logical_height": 384,
            "min_y": -64,
            "monster_spawn_block_light_limit": 0,
            "monster_spawn_light_level": {"type": "minecraft:uniform", "value": {"max_inclusive": 7, "min_inclusive": 0}},
            "natural": True,
            "piglin_safe": False,
            "respawn_anchor_works": False,
            "ultrawarm": False,
        })

        # --- dimension: overworld noise generator, fixed biome, themed noise settings
        write_json(os.path.join(DATA, "arcanum", "dimension", dim_id + ".json"), {
            "type": f"arcanum:{dim_id}",
            "generator": {
                "type": "minecraft:noise",
                "biome_source": {"type": "minecraft:fixed", "biome": f"arcanum:{dim_id}"},
                "settings": f"arcanum:{dim_id}",
            },
        })

        # --- themed house: configured + placed feature
        write_json(os.path.join(wg, "configured_feature", f"{key}_house.json"), {
            "type": f"arcanum:{key}_house",
            "config": {},
        })
        write_json(os.path.join(wg, "placed_feature", f"{key}_house.json"), {
            "feature": f"arcanum:{key}_house",
            "placement": [
                {"type": "minecraft:rarity_filter", "chance": 42},
                {"type": "minecraft:in_square"},
                {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
                {"type": "minecraft:biome"},
            ],
        })

        # --- chest loot table for the generated house
        write_json(os.path.join(DATA, "arcanum", "loot_tables", "chests", f"{key}_house.json"), {
            "type": "minecraft:chest",
            "pools": [{
                "rolls": {"type": "minecraft:uniform", "min": 4.0, "max": 7.0},
                "bonus_rolls": 0.0,
                "entries": [
                    {"type": "minecraft:item", "name": "minecraft:bread", "weight": 10,
                     "functions": [{"function": "minecraft:set_count",
                                    "count": {"type": "minecraft:uniform", "min": 2.0, "max": 4.0}}]},
                    {"type": "minecraft:item", "name": "minecraft:iron_ingot", "weight": 8,
                     "functions": [{"function": "minecraft:set_count",
                                    "count": {"type": "minecraft:uniform", "min": 2.0, "max": 5.0}}]},
                    {"type": "minecraft:item", "name": "minecraft:apple", "weight": 7,
                     "functions": [{"function": "minecraft:set_count",
                                    "count": {"type": "minecraft:uniform", "min": 2.0, "max": 4.0}}]},
                    {"type": "minecraft:item", "name": "arcanum:crystal_shard", "weight": 9,
                     "functions": [{"function": "minecraft:set_count",
                                    "count": {"type": "minecraft:uniform", "min": 1.0, "max": 4.0}}]},
                    {"type": "minecraft:item", "name": "arcanum:arcane_elixir", "weight": 3},
                    {"type": "minecraft:item", "name": "arcanum:aether_shard", "weight": 3},
                    {"type": "minecraft:item", "name": "arcanum:rune_" + world["rune"], "weight": 4},
                    {"type": "minecraft:item", "name": "minecraft:golden_apple", "weight": 1},
                ],
            }],
        })


if __name__ == "__main__":
    gen_models()
    gen_particles()
    gen_loot_and_tags()
    gen_recipes()
    gen_advancements()
    gen_worldgen()
    gen_trial_worlds()
    print("assets generated in", ROOT)
