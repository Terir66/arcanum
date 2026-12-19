package com.arcanum.item;

import com.arcanum.mana.ManaStore;
import com.arcanum.registry.ModParticles;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * A drinkable elixir that restores a large chunk of mana and grants brief regeneration.
 */
public class ArcaneElixirItem extends Item {
    public ArcaneElixirItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer serverPlayer) {
            ManaStore.addMana(serverPlayer, 60);
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1, true, true, true));
            ManaStore.sync(serverPlayer);
            if (level instanceof ServerLevel server) {
                server.sendParticles(ModParticles.ARCANE_SPARK.get(),
                        entity.getX(), entity.getY() + 1.2D, entity.getZ(), 24, 0.4D, 0.5D, 0.4D, 0.04D);
            }
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 1.0F, 1.2F);
            if (!serverPlayer.getAbilities().instabuild) {
                stack.shrink(1);
                if (stack.isEmpty() && !serverPlayer.getInventory().add(new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE))) {
                    serverPlayer.drop(new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE), false);
                }
            }
        }
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.arcanum.arcane_elixir.tooltip").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }
}
