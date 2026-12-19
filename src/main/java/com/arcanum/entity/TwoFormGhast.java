package com.arcanum.entity;

import com.arcanum.Arcanum;
import com.arcanum.registry.ModParticles;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * A two-phase ghast boss. Form 1 is green with red and blue dots (30 health). When a hit would
 * kill it, it refuses to die: an explosion of sparks reveals form 2 - red with blue and green
 * dots - which has twice the health (60) and fires fireballs with twice the explosion power.
 * Only in form 2 can it actually be killed.
 */
public class TwoFormGhast extends Ghast {
    public static final double FORM1_HEALTH = 30.0D;
    public static final double FORM2_HEALTH = 60.0D;

    private static final EntityDataAccessor<Integer> DATA_FORM =
            SynchedEntityData.defineId(TwoFormGhast.class, EntityDataSerializers.INT);

    public TwoFormGhast(EntityType<? extends TwoFormGhast> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        // The attribute maximum (60) is reserved for the second form; the green first form starts with 30.
        this.setHealth((float) FORM1_HEALTH);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, FORM2_HEALTH)
                .add(Attributes.FOLLOW_RANGE, 100.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_FORM, 0);
    }

    /** 0 = green first form, 1 = red second form. */
    public int getForm() {
        return this.entityData.get(DATA_FORM);
    }

    public boolean isSecondForm() {
        return this.getForm() == 1;
    }

    /** The fireball explosion power: 1 in form 1, 2 in form 2. */
    @Override
    public int getExplosionPower() {
        return this.isSecondForm() ? 2 : 1;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        if (!this.isSecondForm() && amount > 0.0F && this.getHealth() - amount <= 0.0F) {
            boolean result = super.hurt(source, Math.max(0.0F, this.getHealth() - 1.0F));
            if (!this.isRemoved() && this.isAlive() && this.getHealth() <= 1.0F) {
                this.transform();
            }
            return result || this.isAlive();
        }
        return super.hurt(source, amount);
    }

    private void transform() {
        this.entityData.set(DATA_FORM, 1);
        this.setHealth(this.getMaxHealth());
        this.hurtTime = 0;
        this.invulnerableTime = 0;
        this.deathTime = 0;
        if (this.level() instanceof ServerLevel server) {
            double cx = this.getX();
            double cy = this.getY() + this.getBbHeight() * 0.5D;
            double cz = this.getZ();
            server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, cx, cy, cz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            server.sendParticles(ModParticles.EMBER_SPARK.get(), cx, cy, cz, 90, 2.6D, 2.2D, 2.6D, 0.15D);
            server.sendParticles(ModParticles.VOID_SPARK.get(), cx, cy, cz, 60, 2.2D, 1.8D, 2.2D, 0.12D);
            server.sendParticles(ParticleTypes.FLAME, cx, cy, cz, 40, 2.0D, 1.6D, 2.0D, 0.06D);
            server.playSound(null, cx, cy, cz, SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.7F);
            server.playSound(null, cx, cy, cz, SoundEvents.GHAST_SCREAM, SoundSource.HOSTILE, 1.6F, 0.6F);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ArcanumForm", this.getForm());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_FORM, tag.getInt("ArcanumForm"));
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(Arcanum.MOD_ID, "entities/two_form_ghast");
    }
}
