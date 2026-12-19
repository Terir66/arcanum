package com.arcanum.mana;

import com.arcanum.Config;
import com.arcanum.network.ManaSyncPacket;
import com.arcanum.network.Network;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.PacketDistributor;

/**
 * All per-player magic state lives in the Forge persisted NBT compound so that it is saved
 * with the player and survives respawns.
 */
public final class ManaStore {
    private static final String ROOT = Player.PERSISTED_NBT_TAG;
    private static final String MANA = "Mana";
    private static final String MAX_MANA = "MaxMana";
    private static final String SELECTED = "SelectedSpell";
    private static final String COOLDOWN = "SpellCooldown";
    private static final String TUTORIAL = "TutorialStage";
    private static final String CAST_MASK = "SpellCastMask";
    private static final String FLAG_PREFIX = "Flag_";
    private static final String REGEN_FRAC = "ManaRegenFrac";

    private ManaStore() {
    }

    private static CompoundTag root(Player player) {
        CompoundTag forge = player.getPersistentData();
        if (!forge.contains(ROOT, Tag.TAG_COMPOUND)) {
            forge.put(ROOT, new CompoundTag());
        }
        return forge.getCompound(ROOT);
    }

    public static int getMaxMana(Player player) {
        CompoundTag tag = root(player);
        int configured = Config.MAX_MANA.get();
        if (!tag.contains(MAX_MANA)) {
            tag.putInt(MAX_MANA, configured);
            tag.putInt(MANA, configured);
        }
        // The upgrade-tree "mana vessel" bonus is added on top of the base maximum, so
        // /arcanum mana max and the config keep working as the base value.
        return Math.max(1, tag.getInt(MAX_MANA) + com.arcanum.upgrade.UpgradeStore.bonusMaxMana(player));
    }

    /** Sets the base maximum mana (without the upgrade-tree bonus). */
    public static void setMaxMana(Player player, int value) {
        int clamped = Math.max(1, Math.min(value, 100000));
        root(player).putInt(MAX_MANA, clamped);
        setMana(player, getMana(player));
    }

    /** Fractional mana regeneration carry-over so that +0.5/s bonuses are not lost to rounding. */
    public static double getRegenFraction(Player player) {
        return root(player).getDouble(REGEN_FRAC);
    }

    public static void setRegenFraction(Player player, double value) {
        root(player).putDouble(REGEN_FRAC, Math.max(0.0D, Math.min(0.999999D, value)));
    }

    public static int getMana(Player player) {
        CompoundTag tag = root(player);
        if (!tag.contains(MANA)) {
            tag.putInt(MANA, Config.MAX_MANA.get());
        }
        return Math.max(0, Math.min(tag.getInt(MANA), getMaxMana(player)));
    }

    public static void setMana(Player player, int value) {
        root(player).putInt(MANA, Math.max(0, Math.min(value, getMaxMana(player))));
    }

    public static void addMana(Player player, int amount) {
        setMana(player, getMana(player) + amount);
    }

    public static boolean consumeMana(Player player, int amount) {
        int current = getMana(player);
        if (current < amount) {
            return false;
        }
        setMana(player, current - amount);
        return true;
    }

    public static int getSelected(Player player) {
        CompoundTag tag = root(player);
        return Math.floorMod(tag.getInt(SELECTED), com.arcanum.spell.Spell.values().length);
    }

    public static void setSelected(Player player, int index) {
        int size = com.arcanum.spell.Spell.values().length;
        root(player).putInt(SELECTED, Math.floorMod(index, size));
    }

    public static int getCooldown(Player player) {
        return Math.max(0, root(player).getInt(COOLDOWN));
    }

    public static void setCooldown(Player player, int ticks) {
        root(player).putInt(COOLDOWN, Math.max(0, ticks));
    }

    public static int getCastMask(Player player) {
        return root(player).getInt(CAST_MASK);
    }

    public static void markSpellCast(Player player, int spellIndex) {
        CompoundTag tag = root(player);
        tag.putInt(CAST_MASK, tag.getInt(CAST_MASK) | (1 << spellIndex));
    }

    public static int getTutorialStage(Player player) {
        return root(player).getInt(TUTORIAL);
    }

    public static void setTutorialStage(Player player, int stage) {
        root(player).putInt(TUTORIAL, stage);
    }

    public static boolean hasFlag(Player player, String flag) {
        return root(player).getBoolean(FLAG_PREFIX + flag);
    }

    public static void setFlag(Player player, String flag) {
        root(player).putBoolean(FLAG_PREFIX + flag, true);
    }

    public static void clearFlag(Player player, String flag) {
        root(player).remove(FLAG_PREFIX + flag);
    }

    /** Sends the full mana/spell state to the owning client. */
    public static void sync(ServerPlayer player) {
        Network.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ManaSyncPacket(
                getMana(player), getMaxMana(player), getSelected(player), getCooldown(player)));
    }
}
