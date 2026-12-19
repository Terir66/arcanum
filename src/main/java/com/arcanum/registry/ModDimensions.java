package com.arcanum.registry;

import com.arcanum.Arcanum;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/**
 * Dimensions added by Arcanum. Safe to load on both the client and the dedicated server.
 */
public final class ModDimensions {
    public static final ResourceKey<Level> AETHER_RIFT =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation(Arcanum.MOD_ID, "aether_rift"));

    /** World 1: grey blocks with a red stripe. Home of the three-headed dragon. */
    public static final ResourceKey<Level> SCARLET_WORLD =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation(Arcanum.MOD_ID, "scarlet_world"));
    /** World 2: yellow blocks with red, blue and green dots. Home of the red ravager. */
    public static final ResourceKey<Level> GOLDEN_WORLD =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation(Arcanum.MOD_ID, "golden_world"));
    /** World 3: red/blue split blocks and the iron magnet block. Home of the two-form ghast. */
    public static final ResourceKey<Level> MAGNET_WORLD =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation(Arcanum.MOD_ID, "magnet_world"));

    private ModDimensions() {
    }
}
