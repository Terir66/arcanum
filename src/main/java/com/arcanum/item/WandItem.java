package com.arcanum.item;

import com.arcanum.spell.Spell;
import com.arcanum.spell.SpellCaster;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * A magic wand or staff. Right-clicking casts the currently selected spell.
 * Elemental staffs resonate with one spell (cheaper, faster and stronger); the Archmage and
 * Astral staffs are general-purpose upgrades.
 */
public class WandItem extends Item {
    private final double costMultiplier;
    private final double cooldownMultiplier;
    private final float bonusPower;
    @Nullable
    private final Spell affinity;

    public WandItem(Properties properties, double costMultiplier, double cooldownMultiplier, float bonusPower) {
        this(properties, costMultiplier, cooldownMultiplier, bonusPower, null);
    }

    public WandItem(Properties properties, double costMultiplier, double cooldownMultiplier, float bonusPower,
                    @Nullable Spell affinity) {
        super(properties);
        this.costMultiplier = costMultiplier;
        this.cooldownMultiplier = cooldownMultiplier;
        this.bonusPower = bonusPower;
        this.affinity = affinity;
    }

    public double getCostMultiplier() {
        return costMultiplier;
    }

    public double getCooldownMultiplier() {
        return cooldownMultiplier;
    }

    public float getBonusPower() {
        return bonusPower;
    }

    @Nullable
    public Spell getAffinity() {
        return affinity;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (player instanceof ServerPlayer serverPlayer && SpellCaster.cast(serverPlayer)) {
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.fail(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.arcanum.wand.tooltip").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.arcanum.wand.stats",
                        Math.round(costMultiplier * 100.0D) + "%",
                        Math.round(cooldownMultiplier * 100.0D) + "%",
                        "+" + Math.round(bonusPower * 100.0F) + "%")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        if (affinity != null) {
            tooltip.add(Component.translatable("item.arcanum.wand.affinity",
                            Component.translatable(affinity.translationKey()))
                    .withStyle(ChatFormatting.GOLD));
        }
    }
}
