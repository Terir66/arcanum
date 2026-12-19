package com.arcanum.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;

/**
 * A red three-headed cousin of the Ender Dragon with blue stripes along its whole body.
 * It is a little weaker than the original (170 health instead of 200) and is rendered by
 * {@code ThreeHeadedDragonRenderer}.
 */
public class ThreeHeadedDragon extends EnderDragon {
    public static final double MAX_HEALTH = 170.0D;

    public ThreeHeadedDragon(EntityType<? extends ThreeHeadedDragon> type, Level level) {
        super(type, level);
        // EnderDragon's constructor always uses the vanilla ENDER_DRAGON attributes (200 health),
        // so apply our own, slightly weaker maximum here.
        var health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            health.setBaseValue(MAX_HEALTH);
        }
        this.setHealth((float) MAX_HEALTH);
    }

    /**
     * The vanilla {@link EnderDragon} constructor ignores the passed entity type and always
     * registers itself as {@code minecraft:ender_dragon}. Reporting our own type keeps selectors,
     * the custom renderer, networking and saving/loading working for this entity.
     */
    @Override
    public EntityType<?> getType() {
        return com.arcanum.registry.ModEntities.THREE_HEADED_DRAGON.get();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, MAX_HEALTH);
    }
}
