package com.arcanum.world;

import com.arcanum.Config;
import com.arcanum.event.TutorialHandler;
import com.arcanum.network.Network;
import com.arcanum.network.WeatherSyncPacket;
import com.arcanum.registry.ModDimensions;
import com.arcanum.registry.ModParticles;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;

/**
 * Server-side manager for the custom Mana Rain weather. While active, glowing arcane rain falls
 * around every player (rendered on the client from {@link WeatherSyncPacket}), the fog turns
 * violet and mana regenerates faster.
 */
public final class ManaWeather {
    private static final Map<ResourceKey<Level>, Integer> REMAINING = new HashMap<>();
    private static final int SYNC_INTERVAL = 100;

    private ManaWeather() {
    }

    public static boolean isActive(ServerLevel level) {
        return remaining(level) > 0;
    }

    public static int remaining(ServerLevel level) {
        return REMAINING.getOrDefault(level.dimension(), 0);
    }

    public static void start(ServerLevel level, int ticks) {
        int duration = Math.max(20, ticks);
        REMAINING.put(level.dimension(), duration);
        sync(level);
        for (ServerPlayer player : level.players()) {
            player.sendSystemMessage(Component.literal("✦ ").withStyle(ChatFormatting.LIGHT_PURPLE)
                    .append(Component.translatable("message.arcanum.mana_rain.start").withStyle(ChatFormatting.AQUA)));
            player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.AMBIENT, 1.0F, 0.6F);
            TutorialHandler.onManaRain(player);
        }
        level.sendParticles(ModParticles.ARCANE_SPARK.get(), level.players().isEmpty() ? 0.0D : level.players().get(0).getX(),
                level.players().isEmpty() ? 80.0D : level.players().get(0).getY() + 12.0D,
                level.players().isEmpty() ? 0.0D : level.players().get(0).getZ(),
                120, 10.0D, 2.0D, 10.0D, 0.05D);
    }

    public static void stop(ServerLevel level) {
        if (REMAINING.remove(level.dimension()) == null) {
            return;
        }
        sync(level);
        for (ServerPlayer player : level.players()) {
            player.sendSystemMessage(Component.literal("✦ ").withStyle(ChatFormatting.LIGHT_PURPLE)
                    .append(Component.translatable("message.arcanum.mana_rain.end").withStyle(ChatFormatting.GRAY)));
            player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.AMBIENT, 0.6F, 0.4F);
        }
    }

    public static void tick(ServerLevel level) {
        Integer current = REMAINING.get(level.dimension());
        if (current != null) {
            int next = current - 1;
            if (next <= 0) {
                stop(level);
            } else {
                REMAINING.put(level.dimension(), next);
                if (next % SYNC_INTERVAL == 0) {
                    sync(level);
                }
            }
            return;
        }
        // The Aether Rift brews its own mana storms from time to time.
        if (Config.MANA_RAIN_ENABLED.get()
                && level.dimension().equals(ModDimensions.AETHER_RIFT)
                && level.random.nextInt(6000) == 0) {
            start(level, 1200 + level.random.nextInt(1200));
        }
    }

    public static void sync(ServerLevel level) {
        int remaining = remaining(level);
        for (ServerPlayer player : level.players()) {
            send(player, remaining);
        }
    }

    public static void syncTo(ServerPlayer player) {
        send(player, remaining(player.serverLevel()));
    }

    private static void send(ServerPlayer player, int ticks) {
        Network.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new WeatherSyncPacket(ticks));
    }

    public static void reset() {
        REMAINING.clear();
    }
}
