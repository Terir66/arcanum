package com.arcanum.block;

import com.arcanum.Config;
import com.arcanum.event.TutorialHandler;
import com.arcanum.recipe.RitualRecipe;
import com.arcanum.registry.ModBlockEntities;
import com.arcanum.registry.ModBlocks;
import com.arcanum.registry.ModParticles;
import com.arcanum.registry.ModRecipes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;
import java.util.Optional;

/**
 * The Arcane Altar.
 * <ul>
 *     <li>Right-click with an item to place it as an offering.</li>
 *     <li>Right-click with an empty hand to start a ritual (needs crystal blocks around the altar).</li>
 *     <li>Sneak + right-click to take the offering back.</li>
 * </ul>
 */
public class ArcaneAltarBlock extends BaseEntityBlock {
    public static final int CRYSTAL_RADIUS = 5;

    public ArcaneAltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ArcaneAltarBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.ARCANE_ALTAR.get(), ArcaneAltarBlockEntity::serverTick);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (placer instanceof ServerPlayer serverPlayer) {
            TutorialHandler.onAltarPlaced(serverPlayer);
        }
        super.setPlacedBy(level, pos, state, placer, stack);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (!(level.getBlockEntity(pos) instanceof ArcaneAltarBlockEntity altar)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (altar.isCrafting()) {
            player.displayClientMessage(Component.translatable("message.arcanum.ritual_busy").withStyle(ChatFormatting.GOLD), true);
            return InteractionResult.CONSUME;
        }

        ItemStack held = player.getItemInHand(hand);

        if (altar.getStored().isEmpty()) {
            if (held.isEmpty()) {
                return InteractionResult.PASS;
            }
            altar.setStored(held.split(1));
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8F, 1.0F);
            ringParticles(level, pos, 1.4D, ModParticles.ARCANE_SPARK.get());
            return InteractionResult.CONSUME;
        }

        if (player.isShiftKeyDown()) {
            giveBack(level, pos, player, altar);
            return InteractionResult.CONSUME;
        }

        if (!held.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.arcanum.altar_occupied").withStyle(ChatFormatting.GOLD), true);
            return InteractionResult.CONSUME;
        }

        tryRitual(level, pos, player, altar);
        return InteractionResult.CONSUME;
    }

    private void giveBack(Level level, BlockPos pos, Player player, ArcaneAltarBlockEntity altar) {
        ItemStack stack = altar.takeStored();
        if (!player.getInventory().add(stack)) {
            popResource(level, pos.above(), stack);
        }
        level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8F, 1.0F);
    }

    private void tryRitual(Level level, BlockPos pos, Player player, ArcaneAltarBlockEntity altar) {
        if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        Optional<RitualRecipe> match = server.getRecipeManager().getAllRecipesFor(ModRecipes.RITUAL_TYPE.get()).stream()
                .filter(recipe -> recipe.matches(altar.getStored()))
                .findFirst();
        if (match.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.arcanum.no_ritual").withStyle(ChatFormatting.RED), true);
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.BLOCKS, 0.7F, 0.7F);
            return;
        }
        RitualRecipe recipe = match.get();
        int crystals = countCrystals(level, pos);
        if (crystals < recipe.getCrystals()) {
            player.displayClientMessage(Component.translatable("message.arcanum.not_enough_crystals",
                    recipe.getCrystals(), crystals).withStyle(ChatFormatting.GOLD), true);
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.BLOCKS, 0.7F, 0.5F);
            return;
        }

        altar.startRitual(recipe.getResult().copy(), Config.RITUAL_TIME.get());
        TutorialHandler.onRitualStarted(serverPlayer);

        level.playSound(null, pos, SoundEvents.EVOKER_CAST_SPELL, SoundSource.BLOCKS, 1.0F, 1.0F);
        server.sendParticles(ModParticles.ARCANE_SPARK.get(), pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                40, 0.6D, 0.6D, 0.6D, 0.08D);
        server.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D,
                30, 1.2D, 0.6D, 1.2D, 0.4D);
    }

    private static int countCrystals(Level level, BlockPos pos) {
        int count = 0;
        for (BlockPos mutable : BlockPos.betweenClosed(
                pos.offset(-CRYSTAL_RADIUS, -2, -CRYSTAL_RADIUS),
                pos.offset(CRYSTAL_RADIUS, 4, CRYSTAL_RADIUS))) {
            if (level.getBlockState(mutable).is(ModBlocks.ARCANIC_CRYSTAL_BLOCK.get())) {
                count++;
            }
        }
        return count;
    }

    private static void ringParticles(Level level, BlockPos pos, double radius, net.minecraft.core.particles.ParticleOptions particle) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        for (int i = 0; i < 24; i++) {
            double angle = Math.PI * 2.0D / 24.0D * i;
            server.sendParticles(particle,
                    pos.getX() + 0.5D + Math.cos(angle) * radius,
                    pos.getY() + 0.85D,
                    pos.getZ() + 0.5D + Math.sin(angle) * radius,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        // Ambient idle magic: sparks orbiting above the altar and a rare enchant swirl.
        if (random.nextInt(3) == 0) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double radius = 0.5D + random.nextDouble() * 0.38D;
            double x = pos.getX() + 0.5D + Math.cos(angle) * radius;
            double z = pos.getZ() + 0.5D + Math.sin(angle) * radius;
            level.addParticle(ModParticles.ARCANE_SPARK.get(), x, pos.getY() + 0.95D, z, 0.0D, 0.035D, 0.0D);
        }
        if (random.nextInt(9) == 0) {
            level.addParticle(ModParticles.LUMEN_SPARK.get(),
                    pos.getX() + 0.3D + random.nextDouble() * 0.4D, pos.getY() + 0.9D,
                    pos.getZ() + 0.3D + random.nextDouble() * 0.4D, 0.0D, 0.05D, 0.0D);
        }
        if (random.nextInt(16) == 0) {
            level.addParticle(ParticleTypes.ENCHANT, pos.getX() + 0.5D, pos.getY() + 1.15D, pos.getZ() + 0.5D,
                    (random.nextDouble() - 0.5D) * 0.5D, 0.08D, (random.nextDouble() - 0.5D) * 0.5D);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof ArcaneAltarBlockEntity altar) {
                ItemStack stored = altar.takeStored();
                if (!stored.isEmpty()) {
                    popResource(level, pos, stored);
                }
                ItemStack output = altar.getOutputForDrop();
                if (!output.isEmpty()) {
                    popResource(level, pos, output);
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
