package com.arcanum.entity;

import com.arcanum.Arcanum;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.level.Level;

/**
 * A snow-white cow with a grey mane and golden horns. Otherwise a perfectly ordinary cow: it can
 * be milked, bred and sheared for leather.
 */
public class WhiteManedCow extends Cow {
    public WhiteManedCow(EntityType<? extends WhiteManedCow> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Cow.createAttributes()
                .add(Attributes.MAX_HEALTH, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D);
    }

    @Override
    public Cow getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return com.arcanum.registry.ModEntities.WHITE_MANED_COW.get().create(level);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(Arcanum.MOD_ID, "entities/white_maned_cow");
    }
}
