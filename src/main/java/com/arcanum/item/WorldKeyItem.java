package com.arcanum.item;

import com.arcanum.world.WorldTravel;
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
 * A key bound to one of the three trial worlds. Right-clicking travels to that world; using the
 * key again while inside it brings the player back to where they came from.
 */
public class WorldKeyItem extends Item {
    private final WorldTravel.TrialWorld world;

    public WorldKeyItem(Properties properties, WorldTravel.TrialWorld world) {
        super(properties);
        this.world = world;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (player instanceof ServerPlayer serverPlayer && WorldTravel.teleport(serverPlayer, world)) {
            player.getCooldowns().addCooldown(this, 80);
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
        tooltip.add(Component.translatable("item.arcanum.key." + world.id + ".tooltip").withStyle(ChatFormatting.GRAY));
    }
}
