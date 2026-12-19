package com.arcanum.effect;

import com.arcanum.registry.ModParticles;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * While active the shield periodically refreshes resistance and emits arcane sparks around its bearer.
 */
public class ArcaneShieldEffect extends MobEffect {
    public ArcaneShieldEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x8B5CFF);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) {
            return;
        }
        if (entity.tickCount % 20 == 0) {
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, amplifier, true, false, false));
        }
        if (entity.tickCount % 5 == 0 && entity.level() instanceof ServerLevel level) {
            level.sendParticles(ModParticles.ARCANE_SPARK.get(),
                    entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(),
                    4, 0.5D, 0.7D, 0.5D, 0.01D);
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
