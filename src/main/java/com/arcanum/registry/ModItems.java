package com.arcanum.registry;

import com.arcanum.Arcanum;
import com.arcanum.item.ArcaneElixirItem;
import com.arcanum.item.GrimoireItem;
import com.arcanum.item.LoreItem;
import com.arcanum.item.ManaStormTotemItem;
import com.arcanum.item.RiftKeyItem;
import com.arcanum.item.RunicWeaponItem;
import com.arcanum.item.WandItem;
import com.arcanum.item.WorldKeyItem;
import com.arcanum.spell.Spell;
import com.arcanum.world.WorldTravel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Arcanum.MOD_ID);

    /** Every item that belongs to the Arcanum creative tab, in display order. */
    public static final List<RegistryObject<Item>> TAB_ITEMS = new ArrayList<>();

    public static final RegistryObject<Item> ARCANIC_ORE = block("arcanic_ore", ModBlocks.ARCANIC_ORE, new Item.Properties());
    public static final RegistryObject<Item> AETHER_ORE = block("aether_ore", ModBlocks.AETHER_ORE, new Item.Properties());
    public static final RegistryObject<Item> ARCANIC_CRYSTAL_BLOCK = block("arcanic_crystal_block", ModBlocks.ARCANIC_CRYSTAL_BLOCK, new Item.Properties());
    public static final RegistryObject<Item> RUNIC_STONE = block("runic_stone", ModBlocks.RUNIC_STONE, new Item.Properties());
    public static final RegistryObject<Item> ARCANE_ALTAR = block("arcane_altar", ModBlocks.ARCANE_ALTAR, new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final RegistryObject<Item> RIFT_GATEWAY = block("rift_gateway", ModBlocks.RIFT_GATEWAY, new Item.Properties().rarity(Rarity.RARE));
    public static final RegistryObject<Item> SCARLET_STRIPED_BLOCK = block("scarlet_striped_block", ModBlocks.SCARLET_STRIPED_BLOCK, new Item.Properties());
    public static final RegistryObject<Item> PRISM_DOTTED_BLOCK = block("prism_dotted_block", ModBlocks.PRISM_DOTTED_BLOCK, new Item.Properties());
    public static final RegistryObject<Item> SPLIT_RED_BLUE_BLOCK = block("split_red_blue_block", ModBlocks.SPLIT_RED_BLUE_BLOCK, new Item.Properties());
    public static final RegistryObject<Item> IRON_MAGNET_BLOCK = block("iron_magnet_block", ModBlocks.IRON_MAGNET_BLOCK, new Item.Properties().rarity(Rarity.UNCOMMON));

    public static final RegistryObject<Item> ARCANIC_CRYSTAL = lore("arcanic_crystal", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final RegistryObject<Item> CRYSTAL_SHARD = lore("crystal_shard", new Item.Properties());
    public static final RegistryObject<Item> AETHER_SHARD = lore("aether_shard", new Item.Properties().rarity(Rarity.RARE));
    public static final RegistryObject<Item> RUNE_BLANK = lore("rune_blank", new Item.Properties());
    public static final RegistryObject<Item> RUNE_EMBER = lore("rune_ember", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final RegistryObject<Item> RUNE_FROST = lore("rune_frost", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final RegistryObject<Item> RUNE_ARCANE = lore("rune_arcane", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final RegistryObject<Item> RUNE_VOID = lore("rune_void", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final RegistryObject<Item> RUNE_VERDANT = lore("rune_verdant", new Item.Properties().rarity(Rarity.UNCOMMON));
    public static final RegistryObject<Item> RUNE_TEMPEST = lore("rune_tempest", new Item.Properties().rarity(Rarity.RARE));
    public static final RegistryObject<Item> RUNE_LIGHT = lore("rune_light", new Item.Properties().rarity(Rarity.RARE));
    public static final RegistryObject<Item> RUNE_SHADOW = lore("rune_shadow", new Item.Properties().rarity(Rarity.RARE));
    public static final RegistryObject<Item> RUNE_EARTH = lore("rune_earth", new Item.Properties().rarity(Rarity.RARE));

    public static final RegistryObject<Item> APPRENTICE_WAND = ITEMS.register("apprentice_wand",
            () -> new WandItem(new Item.Properties().stacksTo(1), 1.0D, 1.0D, 0.0F));
    public static final RegistryObject<Item> ARCHMAGE_STAFF = ITEMS.register("archmage_staff",
            () -> new WandItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 0.7D, 0.6D, 2.0F));

    public static final RegistryObject<Item> STAFF_EMBER = staff("staff_ember", Spell.EMBER_BOLT, Rarity.RARE);
    public static final RegistryObject<Item> STAFF_FROST = staff("staff_frost", Spell.FROST_NOVA, Rarity.RARE);
    public static final RegistryObject<Item> STAFF_ARCANE = staff("staff_arcane", Spell.ARCANE_SHIELD, Rarity.RARE);
    public static final RegistryObject<Item> STAFF_VOID = staff("staff_void", Spell.RIFT_STEP, Rarity.RARE);
    public static final RegistryObject<Item> STAFF_VERDANT = staff("staff_verdant", Spell.VERDANT_BLOOM, Rarity.RARE);
    public static final RegistryObject<Item> STAFF_TEMPEST = staff("staff_tempest", Spell.TEMPEST_LANCE, Rarity.RARE);
    public static final RegistryObject<Item> STAFF_LIGHT = staff("staff_light", Spell.LUMEN_LANCE, Rarity.RARE);
    public static final RegistryObject<Item> STAFF_SHADOW = staff("staff_shadow", Spell.UMBRA_GRASP, Rarity.RARE);
    public static final RegistryObject<Item> STAFF_EARTH = staff("staff_earth", Spell.TERRA_SKIN, Rarity.RARE);
    public static final RegistryObject<Item> ASTRAL_STAFF = ITEMS.register("astral_staff",
            () -> new WandItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC), 0.55D, 0.45D, 2.5F));

    public static final RegistryObject<Item> ARCLIGHT_BLADE = ITEMS.register("arclight_blade",
            () -> new RunicWeaponItem(ModTiers.AETHER, 3, -2.4F,
                    new Item.Properties().rarity(Rarity.RARE), RunicWeaponItem.Effect.LIGHTNING));
    public static final RegistryObject<Item> CRYSTAL_HAMMER = ITEMS.register("crystal_hammer",
            () -> new RunicWeaponItem(ModTiers.CRYSTAL, 5, -3.4F,
                    new Item.Properties().rarity(Rarity.RARE), RunicWeaponItem.Effect.QUAKE));
    public static final RegistryObject<Item> VOIDFANG_DAGGER = ITEMS.register("voidfang_dagger",
            () -> new RunicWeaponItem(ModTiers.VOID, 1, -1.8F,
                    new Item.Properties().rarity(Rarity.RARE), RunicWeaponItem.Effect.VOID));
    public static final RegistryObject<Item> VERDANT_SCYTHE = ITEMS.register("verdant_scythe",
            () -> new RunicWeaponItem(ModTiers.CRYSTAL, 4, -2.8F,
                    new Item.Properties().rarity(Rarity.RARE), RunicWeaponItem.Effect.LIFESTEAL));

    public static final RegistryObject<Item> RIFT_KEY = ITEMS.register("rift_key",
            () -> new RiftKeyItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> MANA_TOTEM = ITEMS.register("mana_totem",
            () -> new ManaStormTotemItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> KEY_SCARLET = ITEMS.register("key_scarlet",
            () -> new WorldKeyItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), WorldTravel.TrialWorld.SCARLET));
    public static final RegistryObject<Item> KEY_GOLDEN = ITEMS.register("key_golden",
            () -> new WorldKeyItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), WorldTravel.TrialWorld.GOLDEN));
    public static final RegistryObject<Item> KEY_MAGNET = ITEMS.register("key_magnet",
            () -> new WorldKeyItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), WorldTravel.TrialWorld.MAGNET));

    public static final RegistryObject<Item> GRIMOIRE = ITEMS.register("grimoire",
            () -> new GrimoireItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> ARCANE_ELIXIR = ITEMS.register("arcane_elixir",
            () -> new ArcaneElixirItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> MANA_WISP_SPAWN_EGG = ITEMS.register("mana_wisp_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.MANA_WISP, 0x3B1E6E, 0x6BE6FF, new Item.Properties()));
    public static final RegistryObject<Item> CRYSTAL_GOLEM_SPAWN_EGG = ITEMS.register("crystal_golem_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CRYSTAL_GOLEM, 0x4A2A8A, 0xE6C4FF, new Item.Properties()));
    public static final RegistryObject<Item> VOID_STALKER_SPAWN_EGG = ITEMS.register("void_stalker_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.VOID_STALKER, 0x120A1E, 0xB44DFF, new Item.Properties()));

    // --- Trial world mobs & bosses (3.0.0)
    public static final RegistryObject<Item> WHITE_MANED_COW_SPAWN_EGG = ITEMS.register("white_maned_cow_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.WHITE_MANED_COW, 0xF2F2F2, 0xFFD23A, new Item.Properties()));
    public static final RegistryObject<Item> RED_HOUND_SPAWN_EGG = ITEMS.register("red_hound_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.RED_HOUND, 0x9A1A1A, 0x2A0A0A, new Item.Properties()));
    public static final RegistryObject<Item> PINK_HEAD_FOX_SPAWN_EGG = ITEMS.register("pink_head_fox_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.PINK_HEAD_FOX, 0xFF8FC8, 0xF07A1A, new Item.Properties()));
    public static final RegistryObject<Item> RED_EVOKER_SPAWN_EGG = ITEMS.register("red_evoker_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.RED_EVOKER, 0xA81818, 0x9AA0A6, new Item.Properties()));
    public static final RegistryObject<Item> DOTTED_CREEPER_SPAWN_EGG = ITEMS.register("dotted_creeper_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.DOTTED_CREEPER, 0x4C9A2A, 0xE02828, new Item.Properties()));
    public static final RegistryObject<Item> GIANT_SPIDER_SPAWN_EGG = ITEMS.register("giant_spider_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GIANT_SPIDER, 0x2E2438, 0xA02626, new Item.Properties()));
    public static final RegistryObject<Item> THREE_HEADED_DRAGON_SPAWN_EGG = ITEMS.register("three_headed_dragon_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.THREE_HEADED_DRAGON, 0xB01818, 0x2A5CE0, new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> RED_RAVAGER_SPAWN_EGG = ITEMS.register("red_ravager_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.RED_RAVAGER, 0xA01818, 0x5A1A1A, new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> TWO_FORM_GHAST_SPAWN_EGG = ITEMS.register("two_form_ghast_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.TWO_FORM_GHAST, 0x4CA832, 0xE02020, new Item.Properties().rarity(Rarity.EPIC)));

    static {
        // Build the creative tab order (blocks first, then items as registered above).
        TAB_ITEMS.clear();
        TAB_ITEMS.addAll(List.of(
                ARCANIC_ORE, AETHER_ORE, ARCANIC_CRYSTAL_BLOCK, RUNIC_STONE, ARCANE_ALTAR, RIFT_GATEWAY,
                SCARLET_STRIPED_BLOCK, PRISM_DOTTED_BLOCK, SPLIT_RED_BLUE_BLOCK, IRON_MAGNET_BLOCK,
                ARCANIC_CRYSTAL, CRYSTAL_SHARD, AETHER_SHARD, RUNE_BLANK,
                RUNE_EMBER, RUNE_FROST, RUNE_ARCANE, RUNE_VOID, RUNE_VERDANT, RUNE_TEMPEST,
                RUNE_LIGHT, RUNE_SHADOW, RUNE_EARTH,
                APPRENTICE_WAND, ARCHMAGE_STAFF, STAFF_EMBER, STAFF_FROST, STAFF_ARCANE, STAFF_VOID,
                STAFF_VERDANT, STAFF_TEMPEST, STAFF_LIGHT, STAFF_SHADOW, STAFF_EARTH, ASTRAL_STAFF,
                ARCLIGHT_BLADE, CRYSTAL_HAMMER, VOIDFANG_DAGGER, VERDANT_SCYTHE,
                RIFT_KEY, KEY_SCARLET, KEY_GOLDEN, KEY_MAGNET, MANA_TOTEM, GRIMOIRE, ARCANE_ELIXIR,
                MANA_WISP_SPAWN_EGG, CRYSTAL_GOLEM_SPAWN_EGG, VOID_STALKER_SPAWN_EGG,
                WHITE_MANED_COW_SPAWN_EGG, RED_HOUND_SPAWN_EGG, PINK_HEAD_FOX_SPAWN_EGG,
                RED_EVOKER_SPAWN_EGG, DOTTED_CREEPER_SPAWN_EGG, GIANT_SPIDER_SPAWN_EGG,
                THREE_HEADED_DRAGON_SPAWN_EGG, RED_RAVAGER_SPAWN_EGG, TWO_FORM_GHAST_SPAWN_EGG
        ));
    }

    private static RegistryObject<Item> staff(String name, Spell affinity, Rarity rarity) {
        return ITEMS.register(name, () -> new WandItem(new Item.Properties().stacksTo(1).rarity(rarity),
                0.85D, 0.8D, 0.5F, affinity));
    }

    private static RegistryObject<Item> block(String name, RegistryObject<? extends net.minecraft.world.level.block.Block> block, Item.Properties props) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), props));
    }

    private static RegistryObject<Item> lore(String name, Item.Properties props) {
        return ITEMS.register(name, () -> new LoreItem(props));
    }

    private ModItems() {
    }
}
