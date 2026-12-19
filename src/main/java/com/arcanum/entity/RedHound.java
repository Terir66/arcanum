package com.arcanum.entity;

import com.arcanum.Arcanum;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * A crimson hound with black scratches across its belly. Unlike a tamed wolf it cannot be
 * befriended and hunts players on sight.
 */
public class RedHound extends Wolf {
    public RedHound(EntityType<? extends RedHound> type, Level level) {
        super(type, level);
        this.xpReward = 6;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Wolf.createAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 26.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        // Wild and hostile: bones and treats do nothing.
        return InteractionResult.PASS;
    }

    @Override
    public boolean isTame() {
        return false;
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(Arcanum.MOD_ID, "entities/red_hound");
    }
}
