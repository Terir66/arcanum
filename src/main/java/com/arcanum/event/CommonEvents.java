package com.arcanum.event;

import com.arcanum.Arcanum;
import com.arcanum.Config;
import com.arcanum.command.ArcanumCommand;
import com.arcanum.mana.ManaStore;
import com.arcanum.world.ManaWeather;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Arcanum.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CommonEvents {
    private CommonEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide()
                || !(event.player instanceof ServerPlayer player)) {
            return;
        }

        int cooldown = ManaStore.getCooldown(player);
        if (cooldown > 0) {
            ManaStore.setCooldown(player, cooldown - 1);
        }

        if (player.tickCount % 20 == 0) {
            double regen = Config.MANA_REGEN.get();
            if (ManaWeather.isActive(player.serverLevel())) {
                regen += Config.MANA_RAIN_REGEN_BONUS.get();
            }
            regen += com.arcanum.upgrade.UpgradeStore.regenBonus(player);
            if (regen > 0.0D) {
                double total = regen + ManaStore.getRegenFraction(player);
                int amount = (int) Math.floor(total);
                ManaStore.setRegenFraction(player, total - amount);
                if (amount > 0) {
                    ManaStore.addMana(player, amount);
                }
            }
            TutorialHandler.tick(player);
        }

        if (player.tickCount % 5 == 0) {
            ManaStore.sync(player);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel serverLevel) {
            ManaWeather.tick(serverLevel);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ManaStore.getMaxMana(player);
            TutorialHandler.onLogin(player);
            ManaStore.sync(player);
            ManaWeather.syncTo(player);
            com.arcanum.upgrade.UpgradeStore.sync(player);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ManaStore.sync(player);
            ManaWeather.syncTo(player);
            com.arcanum.upgrade.UpgradeStore.sync(player);
        }
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ManaStore.sync(player);
            ManaWeather.syncTo(player);
            com.arcanum.upgrade.UpgradeStore.sync(player);
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        ArcanumCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ManaWeather.reset();
    }
}
