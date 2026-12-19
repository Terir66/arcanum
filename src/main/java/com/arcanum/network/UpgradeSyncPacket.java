package com.arcanum.network;

import com.arcanum.client.ClientUpgrades;
import com.arcanum.upgrade.UpgradeNode;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server -> client snapshot of the player's upgrade tree: available points, experience towards
 * the next point and the current rank of every branch.
 */
public class UpgradeSyncPacket {
    private final int points;
    private final int masteryXp;
    private final int[] ranks;

    public UpgradeSyncPacket(int points, int masteryXp, int... ranks) {
        this.points = points;
        this.masteryXp = masteryXp;
        this.ranks = ranks;
    }

    public static void encode(UpgradeSyncPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.points);
        buf.writeVarInt(msg.masteryXp);
        for (int i = 0; i < UpgradeNode.values().length; i++) {
            buf.writeVarInt(i < msg.ranks.length ? msg.ranks[i] : 0);
        }
    }

    public static UpgradeSyncPacket decode(FriendlyByteBuf buf) {
        int points = buf.readVarInt();
        int xp = buf.readVarInt();
        int[] ranks = new int[UpgradeNode.values().length];
        for (int i = 0; i < ranks.length; i++) {
            ranks[i] = buf.readVarInt();
        }
        return new UpgradeSyncPacket(points, xp, ranks);
    }

    public static void handle(UpgradeSyncPacket msg, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientUpgrades.update(msg.points, msg.masteryXp, msg.ranks)));
        ctx.setPacketHandled(true);
    }
}
