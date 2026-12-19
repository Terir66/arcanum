package com.arcanum.registry;

import com.arcanum.Arcanum;
import com.arcanum.world.ThemedHouseFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** World-generation features of the three trial worlds. */
public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, Arcanum.MOD_ID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> SCARLET_HOUSE = FEATURES.register("scarlet_house",
            () -> new ThemedHouseFeature(NoneFeatureConfiguration.CODEC, ThemedHouseFeature.Theme.SCARLET));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> GOLDEN_HOUSE = FEATURES.register("golden_house",
            () -> new ThemedHouseFeature(NoneFeatureConfiguration.CODEC, ThemedHouseFeature.Theme.GOLDEN));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> MAGNET_HOUSE = FEATURES.register("magnet_house",
            () -> new ThemedHouseFeature(NoneFeatureConfiguration.CODEC, ThemedHouseFeature.Theme.MAGNET));

    private ModFeatures() {
    }
}
