package com.arcanum.registry;

import com.arcanum.Arcanum;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, Arcanum.MOD_ID);

    public static final RegistryObject<SimpleParticleType> EMBER_SPARK = PARTICLES.register("ember_spark", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> FROST_SPARK = PARTICLES.register("frost_spark", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> ARCANE_SPARK = PARTICLES.register("arcane_spark", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> VOID_SPARK = PARTICLES.register("void_spark", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> VERDANT_SPARK = PARTICLES.register("verdant_spark", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> TEMPEST_SPARK = PARTICLES.register("tempest_spark", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> LUMEN_SPARK = PARTICLES.register("lumen_spark", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> UMBRA_SPARK = PARTICLES.register("umbra_spark", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> TERRA_SPARK = PARTICLES.register("terra_spark", () -> new SimpleParticleType(true));

    private ModParticles() {
    }
}
