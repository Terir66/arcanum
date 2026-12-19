package com.arcanum.network;

import com.arcanum.upgrade.UpgradeNode;
import com.arcanum.upgrade.UpgradeStore;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client -> server: request to buy the next rank of one upgrade branch. */
public class BuyUpgradePacket {
    private final int node;

    public BuyUpgradePacket(int node) {
        this.node = node;
    }

    public static void encode(BuyUpgradePacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.node);
    }

    public static BuyUpgradePacket decode(FriendlyByteBuf buf) {
        return new BuyUpgradePacket(buf.readVarInt());
    }

    public static void handle(BuyUpgradePacket msg, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) {
                return;
            }
            UpgradeNode node = UpgradeNode.byOrdinal(msg.node);
            if (node != null) {
                UpgradeStore.buy(player, node);
            }
        });
        ctx.setPacketHandled(true);
    }
}
