package com.arcanum.network;

import com.arcanum.upgrade.UpgradeStore;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client -> server: reset the upgrade tree and refund every spent point. */
public class ResetUpgradesPacket {
    public ResetUpgradesPacket() {
    }

    public static void encode(ResetUpgradesPacket msg, FriendlyByteBuf buf) {
    }

    public static ResetUpgradesPacket decode(FriendlyByteBuf buf) {
        return new ResetUpgradesPacket();
    }

    public static void handle(ResetUpgradesPacket msg, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player != null) {
                UpgradeStore.reset(player);
            }
        });
        ctx.setPacketHandled(true);
    }
}
