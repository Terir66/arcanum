package com.arcanum.network;

import com.arcanum.Arcanum;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class Network {
    private static final String PROTOCOL_VERSION = "2";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Arcanum.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    private static int nextId = 0;

    private Network() {
    }

    public static void register() {
        CHANNEL.registerMessage(nextId++, SelectSpellPacket.class,
                SelectSpellPacket::encode, SelectSpellPacket::decode, SelectSpellPacket::handle);
        CHANNEL.registerMessage(nextId++, ManaSyncPacket.class,
                ManaSyncPacket::encode, ManaSyncPacket::decode, ManaSyncPacket::handle);
        CHANNEL.registerMessage(nextId++, WeatherSyncPacket.class,
                WeatherSyncPacket::encode, WeatherSyncPacket::decode, WeatherSyncPacket::handle);
        CHANNEL.registerMessage(nextId++, UpgradeSyncPacket.class,
                UpgradeSyncPacket::encode, UpgradeSyncPacket::decode, UpgradeSyncPacket::handle);
        CHANNEL.registerMessage(nextId++, BuyUpgradePacket.class,
                BuyUpgradePacket::encode, BuyUpgradePacket::decode, BuyUpgradePacket::handle);
        CHANNEL.registerMessage(nextId++, ResetUpgradesPacket.class,
                ResetUpgradesPacket::encode, ResetUpgradesPacket::decode, ResetUpgradesPacket::handle);
    }
}
