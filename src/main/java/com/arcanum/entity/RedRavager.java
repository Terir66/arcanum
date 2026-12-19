package com.arcanum.entity;

import com.arcanum.Arcanum;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.level.Level;

/**
 * A red-skinned ravager boss: tougher (150 health instead of 100) and far more dangerous in
 * melee (16 attack damage instead of 12).
 */
public class RedRavager extends Ravager {
    public RedRavager(EntityType<? extends RedRavager> type, Level level) {
        super(type, level);
        this.xpReward = 30;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 150.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                .add(Attributes.ATTACK_DAMAGE, 16.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(Arcanum.MOD_ID, "entities/red_ravager");
    }
}
