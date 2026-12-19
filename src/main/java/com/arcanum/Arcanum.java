package com.arcanum;

import com.arcanum.network.Network;
import com.arcanum.registry.ModBlockEntities;
import com.arcanum.registry.ModBlocks;
import com.arcanum.registry.ModEffects;
import com.arcanum.registry.ModEntities;
import com.arcanum.registry.ModFeatures;
import com.arcanum.registry.ModItems;
import com.arcanum.registry.ModParticles;
import com.arcanum.registry.ModRecipes;
import com.arcanum.registry.ModTabs;
import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Arcanum — a magic mod for Minecraft 1.20.1 (Forge).
 * <p>
 * Features: mana system, nine elemental spells, twelve staffs and wands, four magic weapons,
 * nine runes, an Arcane Altar with data-driven rituals, the floating Aether Rift dimension,
 * three custom mobs, the Mana Rain weather, world-generated ores, custom glowing particles,
 * a compact HUD, an illustrated in-game Grimoire and a full chat-driven tutorial.
 */
@Mod(Arcanum.MOD_ID)
public class Arcanum {
    public static final String MOD_ID = "arcanum";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Arcanum() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModFeatures.FEATURES.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModParticles.PARTICLES.register(modBus);
        ModEffects.EFFECTS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModTabs.TABS.register(modBus);
        ModRecipes.RECIPE_TYPES.register(modBus);
        ModRecipes.RECIPE_SERIALIZERS.register(modBus);

        modBus.addListener(this::commonSetup);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        Network.register();
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("Arcanum is weaving the weave... magic is ready.");
    }
}
