package com.arcanum.entity;

import com.arcanum.Arcanum;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * An illager spellcaster in a crimson robe with the original gold clasp and a grey hat. Keeps the
 * evoker's fang and vex magic.
 */
public class RedEvoker extends Evoker {
    public RedEvoker(EntityType<? extends RedEvoker> type, Level level) {
        super(type, level);
        this.xpReward = 12;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.5D)
                .add(Attributes.FOLLOW_RANGE, 18.0D)
                .add(Attributes.MAX_HEALTH, 28.0D);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(Arcanum.MOD_ID, "entities/red_evoker");
    }
}
