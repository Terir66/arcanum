package com.arcanum.effect;

import com.arcanum.registry.ModParticles;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Chilling cold: slows the victim and deals a small amount of freeze damage every second.
 */
public class FrostbiteEffect extends MobEffect {
    private static final String SPEED_UUID = "6f0c3e8a-2e8e-4c7a-9f3f-1b5b2f7a9d10";

    public FrostbiteEffect() {
        super(MobEffectCategory.HARMFUL, 0x7FD8FF);
        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, SPEED_UUID, -0.35D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) {
            return;
        }
        if (entity.tickCount % 20 == 0) {
            entity.hurt(entity.damageSources().freeze(), 1.0F + amplifier);
            if (entity.level() instanceof ServerLevel level) {
                level.sendParticles(ModParticles.FROST_SPARK.get(),
                        entity.getX(), entity.getY() + entity.getBbHeight() * 0.6D, entity.getZ(),
                        6, 0.3D, 0.4D, 0.3D, 0.01D);
            }
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
