package com.arcanum.network;

import com.arcanum.client.ClientMana;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server -> client snapshot of the player's mana, selected spell and cooldown.
 */
public class ManaSyncPacket {
    private final int mana;
    private final int maxMana;
    private final int selected;
    private final int cooldown;

    public ManaSyncPacket(int mana, int maxMana, int selected, int cooldown) {
        this.mana = mana;
        this.maxMana = maxMana;
        this.selected = selected;
        this.cooldown = cooldown;
    }

    public static void encode(ManaSyncPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.mana);
        buf.writeVarInt(msg.maxMana);
        buf.writeVarInt(msg.selected);
        buf.writeVarInt(msg.cooldown);
    }

    public static ManaSyncPacket decode(FriendlyByteBuf buf) {
        return new ManaSyncPacket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(ManaSyncPacket msg, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientMana.update(msg.mana, msg.maxMana, msg.selected, msg.cooldown)));
        ctx.setPacketHandled(true);
    }
}
