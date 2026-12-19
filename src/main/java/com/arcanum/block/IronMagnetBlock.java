package com.arcanum.block;

import com.arcanum.registry.ModBlockEntities;
import com.arcanum.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * The Iron Magnet: a magnetic block that pulls every loose piece of iron (ingots, nuggets, tools,
 * armour, anvils, rails, buckets, ...) lying within {@link #RANGE} blocks towards itself.
 */
public class IronMagnetBlock extends BaseEntityBlock {
    public static final int RANGE = 6;

    public IronMagnetBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IronMagnetBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.IRON_MAGNET.get(), IronMagnetBlockEntity::serverTick);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        // Blue and red sparks drifting towards the centre sell the magnetic pull.
        if (random.nextInt(3) == 0) {
            Vec3 center = Vec3.atCenterOf(pos);
            double angle = random.nextDouble() * Math.PI * 2.49D;
            double radius = 0.9D + random.nextDouble() * 0.5D;
            double x = center.x + Math.cos(angle) * radius;
            double y = center.y - 0.3D + random.nextDouble() * 0.6D;
            double z = center.z + Math.sin(angle) * radius;
            level.addParticle(random.nextBoolean() ? ModParticles.FROST_SPARK.get() : ModParticles.EMBER_SPARK.get(),
                    x, y, z, (center.x - x) * 0.14D, (center.y - y) * 0.14D, (center.z - z) * 0.14D);
        }
        if (random.nextInt(10) == 0) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.2D + random.nextDouble() * 0.6D,
                    pos.getY() + 1.02D, pos.getZ() + 0.2D + random.nextDouble() * 0.6D, 0.0D, 0.02D, 0.0D);
        }
    }
}
