package com.arcanum.block;

import com.arcanum.registry.ModParticles;
import com.arcanum.world.RiftTravel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A humming crystal gateway. Right-clicking it opens a rift to the Aether Rift (or back home).
 * It is also placed automatically on the arrival sanctuary inside the rift.
 */
public class RiftGatewayBlock extends Block {
    public RiftGatewayBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            return RiftTravel.teleport(serverPlayer) ? InteractionResult.CONSUME : InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 0.5D;
        double cz = pos.getZ() + 0.5D;
        for (int i = 0; i < 2; i++) {
            double ox = (random.nextDouble() - 0.5D) * 1.3D;
            double oy = (random.nextDouble() - 0.5D) * 1.3D;
            double oz = (random.nextDouble() - 0.5D) * 1.3D;
            level.addParticle(random.nextBoolean() ? ModParticles.VOID_SPARK.get() : ModParticles.ARCANE_SPARK.get(),
                    cx + ox, cy + oy, cz + oz, -ox * 0.08D, 0.02D + random.nextDouble() * 0.04D, -oz * 0.08D);
        }
        if (random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.END_ROD, cx + (random.nextDouble() - 0.5D) * 0.9D,
                    cy + (random.nextDouble() - 0.5D) * 0.9D, cz + (random.nextDouble() - 0.5D) * 0.9D,
                    0.0D, 0.03D, 0.0D);
        }
    }
}
