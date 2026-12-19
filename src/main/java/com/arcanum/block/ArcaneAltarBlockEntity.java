package com.arcanum.block;

import com.arcanum.registry.ModBlockEntities;
import com.arcanum.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Holds the offering item, drives the ritual animation and pops the result out when the ritual ends.
 */
public class ArcaneAltarBlockEntity extends BlockEntity {
    private ItemStack stored = ItemStack.EMPTY;
    private ItemStack output = ItemStack.EMPTY;
    private int craftTicks;
    private int craftTotal;
    private int particleTick;

    public ArcaneAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARCANE_ALTAR.get(), pos, state);
    }

    public ItemStack getStored() {
        return stored;
    }

    public void setStored(ItemStack stack) {
        this.stored = stack;
        setChanged();
    }

    public ItemStack takeStored() {
        ItemStack result = stored;
        stored = ItemStack.EMPTY;
        setChanged();
        return result;
    }

    public ItemStack getOutputForDrop() {
        ItemStack result = output;
        output = ItemStack.EMPTY;
        return result;
    }

    public boolean isCrafting() {
        return craftTicks > 0;
    }

    public int getCraftTicks() {
        return craftTicks;
    }

    public int getCraftTotal() {
        return craftTotal;
    }

    public void startRitual(ItemStack result, int ticks) {
        this.stored = ItemStack.EMPTY;
        this.output = result.copy();
        this.craftTicks = ticks;
        this.craftTotal = ticks;
        this.particleTick = 0;
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ArcaneAltarBlockEntity altar) {
        if (altar.craftTicks <= 0) {
            return;
        }
        altar.craftTicks--;
        altar.particleTick++;
        ServerLevel server = level instanceof ServerLevel sl ? sl : null;
        if (server != null) {
            double progress = 1.0D - (double) altar.craftTicks / Math.max(1, altar.craftTotal);
            double radius = 1.9D * (1.0D - progress * 0.65D);
            for (int i = 0; i < 3; i++) {
                double angle = altar.particleTick * 0.35D + i * (Math.PI * 2.0D / 3.0D);
                double x = pos.getX() + 0.5D + Math.cos(angle) * radius;
                double z = pos.getZ() + 0.5D + Math.sin(angle) * radius;
                double y = pos.getY() + 0.7D + progress * 1.5D;
                server.sendParticles(ModParticles.ARCANE_SPARK.get(), x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                if (i == 0) {
                    server.sendParticles(ParticleTypes.ENCHANT, x, y, z, 1, 0.0D, 0.3D, 0.0D, 0.1D);
                }
            }
            if (altar.particleTick % 20 == 0) {
                server.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D,
                        4, 0.2D, 0.3D, 0.2D, 0.01D);
            }
        }
        if (altar.craftTicks == 0) {
            ItemStack result = altar.output;
            altar.output = ItemStack.EMPTY;
            if (server != null) {
                if (!result.isEmpty()) {
                    ItemEntity item = new ItemEntity(server, pos.getX() + 0.5D, pos.getY() + 1.25D, pos.getZ() + 0.5D, result.copy());
                    item.setDefaultPickUpDelay();
                    server.addFreshEntity(item);
                }
                server.sendParticles(ModParticles.ARCANE_SPARK.get(), pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D,
                        60, 0.6D, 0.5D, 0.6D, 0.1D);
                server.sendParticles(ParticleTypes.FLASH, pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D,
                        2, 0.0D, 0.0D, 0.0D, 0.0D);
                server.playSound(null, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                        SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.7F, 1.2F);
                server.playSound(null, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D,
                        SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.BLOCKS, 1.0F, 0.7F);
            }
            altar.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!stored.isEmpty()) {
            tag.put("Stored", stored.save(new CompoundTag()));
        }
        if (!output.isEmpty()) {
            tag.put("Output", output.save(new CompoundTag()));
        }
        tag.putInt("CraftTicks", craftTicks);
        tag.putInt("CraftTotal", craftTotal);
        tag.putInt("ParticleTick", particleTick);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        stored = tag.contains("Stored") ? ItemStack.of(tag.getCompound("Stored")) : ItemStack.EMPTY;
        output = tag.contains("Output") ? ItemStack.of(tag.getCompound("Output")) : ItemStack.EMPTY;
        craftTicks = tag.getInt("CraftTicks");
        craftTotal = tag.getInt("CraftTotal");
        particleTick = tag.getInt("ParticleTick");
    }
}
