package com.arcanum.upgrade;

import com.arcanum.mana.ManaStore;
import com.arcanum.network.Network;
import com.arcanum.network.UpgradeSyncPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.PacketDistributor;

/**
 * Per-player progress of the "Arcanum Upgrade Tree" (persisted in the Forge player NBT).
 * <ul>
 *     <li>Every successfully cast spell grants {@link #XP_PER_CAST} mastery experience.</li>
 *     <li>Each {@link #XP_PER_POINT} experience grants one upgrade point.</li>
 *     <li>One point buys the next rank of one of the five {@link UpgradeNode} branches.</li>
 * </ul>
 */
public final class UpgradeStore {
    public static final int XP_PER_POINT = 100;
    public static final int XP_PER_CAST = 20;

    private static final String ROOT = Player.PERSISTED_NBT_TAG;
    private static final String RANK_PREFIX = "UpgRank_";
    private static final String POINTS = "UpgPoints";
    private static final String XP = "UpgMasteryXp";
    private static final String TOTAL_XP = "UpgMasteryTotal";

    // Cumulative bonuses per rank (index = rank 0..3).
    private static final int[] MANA_BONUS = {0, 15, 40, 80};
    private static final double[] REGEN_BONUS = {0.0D, 0.5D, 1.25D, 2.25D};
    private static final double[] POWER_BONUS = {0.0D, 0.08D, 0.16D, 0.28D};
    private static final double[] MASTERY_REDUCTION = {0.0D, 0.08D, 0.16D, 0.24D};

    private UpgradeStore() {
    }

    private static CompoundTag root(Player player) {
        CompoundTag forge = player.getPersistentData();
        if (!forge.contains(ROOT, Tag.TAG_COMPOUND)) {
            forge.put(ROOT, new CompoundTag());
        }
        return forge.getCompound(ROOT);
    }

    // ------------------------------------------------------------------ queries

    public static int rank(Player player, UpgradeNode node) {
        int value = root(player).getInt(RANK_PREFIX + node.id);
        return Math.max(0, Math.min(value, node.maxRank));
    }

    public static int getPoints(Player player) {
        return Math.max(0, root(player).getInt(POINTS));
    }

    /** Experience towards the next point (0..99). */
    public static int getMasteryXp(Player player) {
        return Math.max(0, Math.min(XP_PER_POINT - 1, root(player).getInt(XP)));
    }

    /** Total mastery experience earned since the beginning. */
    public static int getMasteryTotal(Player player) {
        return Math.max(0, root(player).getInt(TOTAL_XP));
    }

    // ------------------------------------------------------------------ bonuses

    public static int bonusMaxMana(Player player) {
        return MANA_BONUS[rank(player, UpgradeNode.MANA)];
    }

    public static double regenBonus(Player player) {
        return REGEN_BONUS[rank(player, UpgradeNode.REGEN)];
    }

    /** Extra spell power multiplier add-on: 0.0 .. 0.28. */
    public static double powerBonus(Player player) {
        return POWER_BONUS[rank(player, UpgradeNode.POWER)];
    }

    /** Fraction subtracted from mana costs: 0.0 .. 0.24. */
    public static double costReduction(Player player) {
        return MASTERY_REDUCTION[rank(player, UpgradeNode.MASTERY)];
    }

    /** Fraction subtracted from spell cooldowns: 0.0 .. 0.24. */
    public static double cooldownReduction(Player player) {
        return MASTERY_REDUCTION[rank(player, UpgradeNode.MASTERY)];
    }

    // ------------------------------------------------------------------ mutations

    public static boolean canBuy(Player player, UpgradeNode node) {
        return rank(player, node) < node.maxRank && getPoints(player) > 0;
    }

    public static boolean buy(ServerPlayer player, UpgradeNode node) {
        if (!canBuy(player, node)) {
            player.displayClientMessage(Component.translatable("message.arcanum.upgrade.cant")
                    .withStyle(ChatFormatting.RED), true);
            player.playNotifySound(SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 0.6F, 0.6F);
            return false;
        }
        CompoundTag tag = root(player);
        int newRank = rank(player, node) + 1;
        tag.putInt(RANK_PREFIX + node.id, newRank);
        tag.putInt(POINTS, Math.max(0, getPoints(player) - 1));
        // A higher mana vessel raises the cap; a refund can lower it, so clamp the current mana.
        ManaStore.setMana(player, ManaStore.getMana(player));
        ManaStore.sync(player);
        sync(player);
        player.displayClientMessage(Component.translatable("message.arcanum.upgrade.bought",
                Component.translatable(node.nameKey(newRank)).withStyle(ChatFormatting.GOLD))
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
        player.playNotifySound(SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.7F, 1.3F);
        return true;
    }

    /** Resets every branch and refunds all spent points. */
    public static boolean reset(ServerPlayer player) {
        CompoundTag tag = root(player);
        int refund = 0;
        for (UpgradeNode node : UpgradeNode.values()) {
            refund += rank(player, node);
            tag.remove(RANK_PREFIX + node.id);
        }
        tag.putInt(POINTS, getPoints(player) + refund);
        ManaStore.setMana(player, ManaStore.getMana(player));
        ManaStore.sync(player);
        sync(player);
        player.displayClientMessage(Component.translatable("message.arcanum.upgrade.reset")
                .withStyle(ChatFormatting.LIGHT_PURPLE), false);
        player.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.8F, 0.9F);
        return true;
    }

    /** Adds mastery experience; every 100 points turns into one upgrade point. */
    public static void addMasteryXp(ServerPlayer player, int xp) {
        if (xp <= 0) {
            return;
        }
        CompoundTag tag = root(player);
        int current = Math.max(0, tag.getInt(XP)) + xp;
        int gained = 0;
        while (current >= XP_PER_POINT) {
            current -= XP_PER_POINT;
            gained++;
        }
        tag.putInt(XP, current);
        tag.putInt(TOTAL_XP, Math.max(0, tag.getInt(TOTAL_XP)) + xp);
        if (gained > 0) {
            tag.putInt(POINTS, getPoints(player) + gained);
            player.displayClientMessage(Component.translatable("message.arcanum.mastery.point", gained)
                    .withStyle(ChatFormatting.GOLD), true);
            player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6F, 1.5F);
        }
        sync(player);
    }

    /** Operator command helper: directly set the number of available points. */
    public static void setPoints(ServerPlayer player, int value) {
        root(player).putInt(POINTS, Math.max(0, Math.min(value, 100000)));
        sync(player);
    }

    // ------------------------------------------------------------------ network

    public static void sync(ServerPlayer player) {
        Network.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new UpgradeSyncPacket(
                getPoints(player), getMasteryXp(player),
                rank(player, UpgradeNode.MANA), rank(player, UpgradeNode.REGEN), rank(player, UpgradeNode.POWER),
                rank(player, UpgradeNode.MASTERY), rank(player, UpgradeNode.VISUAL)));
    }
}
