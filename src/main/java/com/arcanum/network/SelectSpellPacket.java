package com.arcanum.network;

import com.arcanum.mana.ManaStore;
import com.arcanum.spell.Spell;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Client -> server: cycle the selected spell (direction +1 or -1).
 */
public class SelectSpellPacket {
    private final int direction;

    public SelectSpellPacket(int direction) {
        this.direction = direction;
    }

    public static void encode(SelectSpellPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.direction);
    }

    public static SelectSpellPacket decode(FriendlyByteBuf buf) {
        return new SelectSpellPacket(buf.readVarInt());
    }

    public static void handle(SelectSpellPacket msg, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) {
                return;
            }
            ManaStore.setSelected(player, ManaStore.getSelected(player) + msg.direction);
            ManaStore.sync(player);
            Spell spell = Spell.byIndex(ManaStore.getSelected(player));
            player.displayClientMessage(Component.translatable("message.arcanum.selected",
                    Component.translatable(spell.translationKey()).withStyle(ChatFormatting.LIGHT_PURPLE),
                    spell.manaCost), true);
            player.playNotifySound(SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 0.5F, 1.7F);
        });
        ctx.setPacketHandled(true);
    }
}
