package com.arcanum.world;

import com.arcanum.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.Locale;

/**
 * Generates a small 7x7 themed house on the surface of one of the trial worlds: walls from the
 * world's own block, a stepped roof, glass windows, an oak door, a hanging light and a chest with
 * themed loot. The house only spawns on solid, dry ground with enough free space above it.
 */
public class ThemedHouseFeature extends Feature<NoneFeatureConfiguration> {
    public enum Theme {
        SCARLET,
        GOLDEN,
        MAGNET
    }

    private final Theme theme;

    public ThemedHouseFeature(Codec<NoneFeatureConfiguration> codec, Theme theme) {
        super(codec);
        this.theme = theme;
    }

    private BlockState wall() {
        return switch (theme) {
            case SCARLET -> ModBlocks.SCARLET_STRIPED_BLOCK.get().defaultBlockState();
            case GOLDEN -> ModBlocks.PRISM_DOTTED_BLOCK.get().defaultBlockState();
            case MAGNET -> ModBlocks.SPLIT_RED_BLUE_BLOCK.get().defaultBlockState();
        };
    }

    private BlockState floor() {
        return wall();
    }

    private BlockState roof() {
        return switch (theme) {
            case SCARLET -> Blocks.DEEPSLATE_TILES.defaultBlockState();
            case GOLDEN -> Blocks.GOLD_BLOCK.defaultBlockState();
            case MAGNET -> Blocks.IRON_BLOCK.defaultBlockState();
        };
    }

    private BlockState pillar() {
        return switch (theme) {
            case SCARLET -> Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
            case GOLDEN -> Blocks.YELLOW_TERRACOTTA.defaultBlockState();
            case MAGNET -> Blocks.SMOOTH_QUARTZ.defaultBlockState();
        };
    }

    private BlockState light() {
        return switch (theme) {
            case SCARLET -> Blocks.SHROOMLIGHT.defaultBlockState();
            case GOLDEN -> Blocks.GLOWSTONE.defaultBlockState();
            case MAGNET -> Blocks.SEA_LANTERN.defaultBlockState();
        };
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        int x0 = origin.getX();
        int y0 = origin.getY();
        int z0 = origin.getZ();
        if (y0 < level.getMinBuildHeight() + 12 || y0 > level.getMaxBuildHeight() - 16) {
            return false;
        }
        BlockPos below = origin.below();
        BlockState ground = level.getBlockState(below);
        if (ground.isAir() || !ground.getFluidState().isEmpty() || !ground.isSolidRender(level, below)
                || ground.getBlock() instanceof LeavesBlock) {
            return false;
        }
        // The lower storeys of the house must stand in free air (no cliffs, no giant trees).
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dy = 1; dy <= 2; dy++) {
                    BlockPos check = origin.offset(dx, dy, dz);
                    BlockState state = level.getBlockState(check);
                    if (!state.getFluidState().isEmpty()) {
                        return false;
                    }
                    if (!state.isAir() && !state.canBeReplaced() && state.isSolidRender(level, check)) {
                        return false;
                    }
                }
            }
        }

        BlockState wall = wall();
        BlockState floor = floor();
        BlockState roof = roof();
        BlockState pillar = pillar();
        BlockState light = light();
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState glass = Blocks.GLASS.defaultBlockState();
        BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);

        // Foundation, floor, walls and a cleared interior.
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                boolean corner = Math.abs(dx) == 3 && Math.abs(dz) == 3;
                BlockPos col = new BlockPos(x0 + dx, y0, z0 + dz);
                for (int k = 1; k <= 4; k++) {
                    BlockPos lower = col.below(k);
                    BlockState state = level.getBlockState(lower);
                    if (state.isSolidRender(level, lower) && state.getFluidState().isEmpty()) {
                        break;
                    }
                    setBlock(level, lower, wall);
                }
                setBlock(level, col, floor);
                for (int dy = 1; dy <= 4; dy++) {
                    BlockPos p = col.above(dy);
                    setBlock(level, p, edge ? (corner ? pillar : wall) : air);
                }
            }
        }

        // Windows: two in the back wall and one in each side wall.
        setBlock(level, new BlockPos(x0 - 1, y0 + 2, z0 - 3), glass);
        setBlock(level, new BlockPos(x0 + 1, y0 + 2, z0 - 3), glass);
        setBlock(level, new BlockPos(x0 - 3, y0 + 2, z0), glass);
        setBlock(level, new BlockPos(x0 + 3, y0 + 2, z0), glass);

        // Oak door in the front (south) wall.
        BlockPos doorLower = new BlockPos(x0, y0 + 1, z0 + 3);
        setBlock(level, doorLower, Blocks.OAK_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.NORTH).setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        setBlock(level, doorLower.above(), Blocks.OAK_DOOR.defaultBlockState()
                .setValue(DoorBlock.FACING, Direction.NORTH).setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));

        // Ceiling light and the loot chest.
        setBlock(level, new BlockPos(x0, y0 + 4, z0), light);
        BlockPos chestPos = new BlockPos(x0 - 2, y0 + 1, z0 - 2);
        setBlock(level, chestPos, chest);
        if (level.getBlockEntity(chestPos) instanceof RandomizableContainerBlockEntity container) {
            container.setLootTable(new ResourceLocation("arcanum", "chests/" + theme.name().toLowerCase(Locale.ROOT) + "_house"),
                    random.nextLong());
        }

        // Stepped pyramid roof: 7x7, 5x5, 3x3, then a glowing cap and a small porch in front of the door.
        for (int dy = 0; dy <= 2; dy++) {
            int radius = 3 - dy;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    setBlock(level, new BlockPos(x0 + dx, y0 + 5 + dy, z0 + dz), roof);
                }
            }
        }
        setBlock(level, new BlockPos(x0, y0 + 8, z0), light);
        for (int dx = -1; dx <= 1; dx++) {
            setBlock(level, new BlockPos(x0 + dx, y0, z0 + 4), floor);
        }
        return true;
    }
}
