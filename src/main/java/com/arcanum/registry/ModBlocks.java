package com.arcanum.registry;

import com.arcanum.Arcanum;
import com.arcanum.block.ArcaneAltarBlock;
import com.arcanum.block.IronMagnetBlock;
import com.arcanum.block.RiftGatewayBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Arcanum.MOD_ID);

    public static final RegistryObject<Block> ARCANIC_ORE = BLOCKS.register("arcanic_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.5F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> AETHER_ORE = BLOCKS.register("aether_ore",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(4.5F, 4.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)) {
                @Override
                public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
                    // Tiny cyan and violet motes drifting up from the exposed crystals.
                    if (random.nextInt(5) == 0) {
                        double x = pos.getX() + 0.15D + random.nextDouble() * 0.7D;
                        double y = pos.getY() + 0.2D + random.nextDouble() * 0.8D;
                        double z = pos.getZ() + 0.15D + random.nextDouble() * 0.7D;
                        level.addParticle(random.nextBoolean() ? ModParticles.LUMEN_SPARK.get() : ModParticles.ARCANE_SPARK.get(),
                                x, y, z, 0.0D, 0.025D + random.nextDouble() * 0.025D, 0.0D);
                    }
                }
            });

    public static final RegistryObject<Block> ARCANIC_CRYSTAL_BLOCK = BLOCKS.register("arcanic_crystal_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(4.0F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)) {
                @Override
                public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
                    // Rising arcane sparks that make the crystal block feel alive.
                    if (random.nextInt(4) == 0) {
                        double x = pos.getX() + 0.1D + random.nextDouble() * 0.8D;
                        double y = pos.getY() + 0.15D + random.nextDouble() * 0.8D;
                        double z = pos.getZ() + 0.1D + random.nextDouble() * 0.8D;
                        level.addParticle(random.nextInt(4) == 0 ? ModParticles.FROST_SPARK.get() : ModParticles.ARCANE_SPARK.get(),
                                x, y, z, 0.0D, 0.02D + random.nextDouble() * 0.03D, 0.0D);
                    }
                }
            });

    public static final RegistryObject<Block> RUNIC_STONE = BLOCKS.register("runic_stone",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(2.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE)));

    public static final RegistryObject<Block> ARCANE_ALTAR = BLOCKS.register("arcane_altar",
            () -> new ArcaneAltarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .strength(3.5F, 12.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE)
                    .lightLevel(state -> 7)
                    .noOcclusion()));

    public static final RegistryObject<Block> RIFT_GATEWAY = BLOCKS.register("rift_gateway",
            () -> new RiftGatewayBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(5.0F, 1200.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 11)));

    // --- Trial world blocks (3.0.0)
    public static final RegistryObject<Block> SCARLET_STRIPED_BLOCK = BLOCKS.register("scarlet_striped_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> PRISM_DOTTED_BLOCK = BLOCKS.register("prism_dotted_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.CALCITE)));

    public static final RegistryObject<Block> SPLIT_RED_BLUE_BLOCK = BLOCKS.register("split_red_blue_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(3.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.STONE)));

    public static final RegistryObject<Block> IRON_MAGNET_BLOCK = BLOCKS.register("iron_magnet_block",
            () -> new IronMagnetBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(4.0F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 7)));

    private ModBlocks() {
    }
}
