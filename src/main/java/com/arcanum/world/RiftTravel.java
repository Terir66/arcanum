package com.arcanum.world;

import com.arcanum.registry.ModBlocks;
import com.arcanum.registry.ModDimensions;
import com.arcanum.registry.ModParticles;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Handles travelling between the Overworld and the Aether Rift and builds a small arrival
 * sanctuary in the rift so the player never spawns in mid-air.
 */
public final class RiftTravel {
    public static final int PLATFORM_Y = 200;
    private static final String RETURN_X = "ArcanumReturnX";
    private static final String RETURN_Y = "ArcanumReturnY";
    private static final String RETURN_Z = "ArcanumReturnZ";

    private RiftTravel() {
    }

    public static boolean teleport(ServerPlayer player) {
        if (player.level().dimension().equals(ModDimensions.AETHER_RIFT)) {
            return leaveRift(player);
        }
        return enterRift(player);
    }

    public static boolean enterRift(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        ServerLevel target = server.getLevel(ModDimensions.AETHER_RIFT);
        if (target == null) {
            player.displayClientMessage(Component.translatable("message.arcanum.rift_missing")
                    .withStyle(ChatFormatting.RED), true);
            return false;
        }
        saveReturnPoint(player);
        buildSanctuary(target);
        player.teleportTo(target, 0.5D, PLATFORM_Y + 1.0D, 3.5D, 180.0F, 0.0F);
        player.resetFallDistance();
        target.sendParticles(ModParticles.VOID_SPARK.get(), 0.5D, PLATFORM_Y + 3.0D, 0.5D, 70, 1.6D, 1.2D, 1.6D, 0.12D);
        target.sendParticles(ModParticles.ARCANE_SPARK.get(), 0.5D, PLATFORM_Y + 3.0D, 0.5D, 40, 1.2D, 1.0D, 1.2D, 0.08D);
        target.playSound(null, 0.5D, PLATFORM_Y + 2.0D, 0.5D, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 0.8F);
        target.playSound(null, 0.5D, PLATFORM_Y + 2.0D, 0.5D, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 0.6F);
        player.displayClientMessage(Component.translatable("message.arcanum.rift_entered")
                .withStyle(ChatFormatting.LIGHT_PURPLE), false);
        return true;
    }

    public static boolean leaveRift(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        ServerLevel overworld = server.overworld();
        BlockPos spawn = overworld.getSharedSpawnPos();
        double x = spawn.getX() + 0.5D;
        double y = spawn.getY() + 0.5D;
        double z = spawn.getZ() + 0.5D;
        CompoundTag root = returnRoot(player, false);
        if (root != null && root.contains(RETURN_X)) {
            x = root.getDouble(RETURN_X);
            y = root.getDouble(RETURN_Y);
            z = root.getDouble(RETURN_Z);
        }
        player.teleportTo(overworld, x, y, z, player.getYRot(), 0.0F);
        player.resetFallDistance();
        overworld.sendParticles(ModParticles.ARCANE_SPARK.get(), x, y + 1.0D, z, 50, 0.8D, 1.0D, 0.8D, 0.1D);
        overworld.sendParticles(ModParticles.FROST_SPARK.get(), x, y + 1.0D, z, 20, 0.6D, 0.8D, 0.6D, 0.08D);
        overworld.playSound(null, x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.2F);
        player.displayClientMessage(Component.translatable("message.arcanum.rift_left")
                .withStyle(ChatFormatting.AQUA), false);
        return true;
    }

    private static void saveReturnPoint(ServerPlayer player) {
        CompoundTag root = returnRoot(player, true);
        root.putDouble(RETURN_X, player.getX());
        root.putDouble(RETURN_Y, player.getY());
        root.putDouble(RETURN_Z, player.getZ());
    }

    private static CompoundTag returnRoot(ServerPlayer player, boolean create) {
        CompoundTag forge = player.getPersistentData();
        if (!forge.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND)) {
            if (!create) {
                return null;
            }
            forge.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        }
        return forge.getCompound(Player.PERSISTED_NBT_TAG);
    }

    /** Creates (or repairs) a small floating sanctuary with a Rift Gateway at its centre. */
    public static void buildSanctuary(ServerLevel level) {
        level.getChunk(0, 0);
        BlockState runic = ModBlocks.RUNIC_STONE.get().defaultBlockState();
        BlockState amethyst = Blocks.AMETHYST_BLOCK.defaultBlockState();
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                BlockState floor = (Math.abs(dx) == 3 || Math.abs(dz) == 3)
                        ? amethyst
                        : (((dx + dz) & 1) == 0 ? runic : calcite);
                level.setBlock(new BlockPos(dx, PLATFORM_Y, dz), floor, 3);
                for (int dy = 1; dy <= 5; dy++) {
                    level.setBlock(new BlockPos(dx, PLATFORM_Y + dy, dz), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
        level.setBlock(new BlockPos(0, PLATFORM_Y + 1, 0), ModBlocks.RIFT_GATEWAY.get().defaultBlockState(), 3);
        // Corner pillars with glowing caps make the sanctuary readable from a distance.
        for (int sx : new int[]{-3, 3}) {
            for (int sz : new int[]{-3, 3}) {
                level.setBlock(new BlockPos(sx, PLATFORM_Y + 1, sz), runic, 3);
                level.setBlock(new BlockPos(sx, PLATFORM_Y + 2, sz), runic, 3);
                level.setBlock(new BlockPos(sx, PLATFORM_Y + 3, sz), amethyst, 3);
            }
        }
    }
}
