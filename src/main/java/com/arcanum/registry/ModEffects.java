package com.arcanum.registry;

import com.arcanum.Arcanum;
import com.arcanum.effect.ArcaneShieldEffect;
import com.arcanum.effect.FrostbiteEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Arcanum.MOD_ID);

    public static final RegistryObject<MobEffect> ARCANE_SHIELD = EFFECTS.register("arcane_shield", ArcaneShieldEffect::new);
    public static final RegistryObject<MobEffect> FROSTBITE = EFFECTS.register("frostbite", FrostbiteEffect::new);

    private ModEffects() {
    }
}
