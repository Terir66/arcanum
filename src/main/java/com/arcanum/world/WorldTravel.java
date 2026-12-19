package com.arcanum.world;

import com.arcanum.registry.ModBlocks;
import com.arcanum.registry.ModDimensions;
import com.arcanum.registry.ModParticles;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.function.Supplier;

/**
 * Handles travelling between the Overworld (or any other dimension) and the three trial worlds
 * added in 3.0.0. Entering a trial world remembers where the player came from; using a key again
 * inside the same world brings them back. Every world has a small arrival pad at (0, 0) made of
 * its own themed block so nobody lands in mid-air or in the ocean.
 */
public final class WorldTravel {
    private static final String RETURN_DIM = "ArcanumReturnDim";
    private static final String RETURN_X = "ArcanumReturnX";
    private static final String RETURN_Y = "ArcanumReturnY";
    private static final String RETURN_Z = "ArcanumReturnZ";

    public enum TrialWorld {
        SCARLET("scarlet", ModDimensions.SCARLET_WORLD, () -> ModBlocks.SCARLET_STRIPED_BLOCK.get()),
        GOLDEN("golden", ModDimensions.GOLDEN_WORLD, () -> ModBlocks.PRISM_DOTTED_BLOCK.get()),
        MAGNET("magnet", ModDimensions.MAGNET_WORLD, () -> ModBlocks.SPLIT_RED_BLUE_BLOCK.get());

        public final String id;
        public final ResourceKey<Level> dimension;
        private final Supplier<Block> padBlock;

        TrialWorld(String id, ResourceKey<Level> dimension, Supplier<Block> padBlock) {
            this.id = id;
            this.dimension = dimension;
            this.padBlock = padBlock;
        }

        public Block padBlock() {
            return padBlock.get();
        }

        public static TrialWorld byId(String id) {
            for (TrialWorld world : values()) {
                if (world.id.equals(id)) {
                    return world;
                }
            }
            return null;
        }
    }

    private WorldTravel() {
    }

    public static boolean isTrialWorld(ResourceKey<Level> dimension) {
        return dimension.equals(ModDimensions.SCARLET_WORLD)
                || dimension.equals(ModDimensions.GOLDEN_WORLD)
                || dimension.equals(ModDimensions.MAGNET_WORLD);
    }

    /** Sends the player to {@code world.world}, or back home if they are already there. */
    public static boolean teleport(ServerPlayer player, TrialWorld world) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        if (player.level().dimension().equals(world.dimension)) {
            return returnHome(player, server);
        }
        ServerLevel target = server.getLevel(world.dimension);
        if (target == null) {
            player.displayClientMessage(Component.translatable("message.arcanum.trial_missing")
                    .withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (!isTrialWorld(player.level().dimension())) {
            saveReturnPoint(player);
        }
        arrive(player, target, world);
        return true;
    }

    private static void arrive(ServerPlayer player, ServerLevel target, TrialWorld world) {
        BlockState pad = world.padBlock().defaultBlockState();
        target.getChunk(0, 0);
        int surface = target.getHeight(Heightmap.Types.WORLD_SURFACE, 0, 0);
        int floorY = Math.max(surface - 1, target.getSeaLevel());
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                target.setBlock(new BlockPos(dx, floorY, dz), pad, 3);
                for (int dy = 1; dy <= 3; dy++) {
                    target.setBlock(new BlockPos(dx, floorY + dy, dz), air, 3);
                }
            }
        }
        target.setBlock(new BlockPos(2, floorY + 1, 2), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        target.setBlock(new BlockPos(-2, floorY + 1, -2), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        player.teleportTo(target, 0.5D, floorY + 1.0D, 0.5D, player.getYRot(), 0.0F);
        player.resetFallDistance();
        target.sendParticles(ModParticles.ARCANE_SPARK.get(), 0.5D, floorY + 2.0D, 0.5D,
                60, 1.2D, 0.8D, 1.2D, 0.1D);
        target.playSound(null, 0.5D, floorY + 1.5D, 0.5D, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 0.8F);
        target.playSound(null, 0.5D, floorY + 1.5D, 0.5D, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 0.6F);
        player.displayClientMessage(Component.translatable("message.arcanum.trial." + world.id + ".enter")
                .withStyle(ChatFormatting.LIGHT_PURPLE), false);
    }

    private static boolean returnHome(ServerPlayer player, MinecraftServer server) {
        CompoundTag root = returnRoot(player, false);
        ServerLevel dest = server.overworld();
        BlockPos spawn = dest.getSharedSpawnPos();
        double x = spawn.getX() + 0.5D;
        double y = spawn.getY() + 0.5D;
        double z = spawn.getZ() + 0.5D;
        if (root != null && root.contains(RETURN_DIM)) {
            ResourceLocation dimId = ResourceLocation.tryParse(root.getString(RETURN_DIM));
            if (dimId != null) {
                ServerLevel saved = server.getLevel(ResourceKey.create(Registries.DIMENSION, dimId));
                if (saved != null) {
                    dest = saved;
                }
            }
            x = root.getDouble(RETURN_X);
            y = root.getDouble(RETURN_Y);
            z = root.getDouble(RETURN_Z);
        }
        player.teleportTo(dest, x, y, z, player.getYRot(), 0.0F);
        player.resetFallDistance();
        dest.sendParticles(ModParticles.ARCANE_SPARK.get(), x, y + 1.0D, z, 50, 0.8D, 1.0D, 0.8D, 0.1D);
        dest.playSound(null, x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.2F);
        player.displayClientMessage(Component.translatable("message.arcanum.trial.left")
                .withStyle(ChatFormatting.AQUA), false);
        return true;
    }

    private static void saveReturnPoint(ServerPlayer player) {
        CompoundTag root = returnRoot(player, true);
        root.putString(RETURN_DIM, player.level().dimension().location().toString());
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
}
