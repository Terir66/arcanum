package com.arcanum.network;

import com.arcanum.client.ClientWeather;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server -> client: remaining duration (ticks) of Mana Rain in the player's current dimension.
 * A value of zero clears the weather effect.
 */
public class WeatherSyncPacket {
    private final int ticks;

    public WeatherSyncPacket(int ticks) {
        this.ticks = ticks;
    }

    public static void encode(WeatherSyncPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(Math.max(0, msg.ticks));
    }

    public static WeatherSyncPacket decode(FriendlyByteBuf buf) {
        return new WeatherSyncPacket(buf.readVarInt());
    }

    public static void handle(WeatherSyncPacket msg, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientWeather.set(msg.ticks)));
        ctx.setPacketHandled(true);
    }
}
