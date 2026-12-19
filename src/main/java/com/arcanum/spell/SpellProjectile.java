package com.arcanum.spell;

import com.arcanum.registry.ModEntities;
import com.arcanum.registry.ModItems;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A glowing magical orb. Used by the Ember Bolt spell; leaves a bright particle trail and
 * bursts on impact.
 */
public class SpellProjectile extends ThrowableProjectile implements ItemSupplier {
    private int spellId;
    private float damage = 6.0F;

    public SpellProjectile(EntityType<? extends SpellProjectile> type, Level level) {
        super(type, level);
    }

    public SpellProjectile(Level level, LivingEntity owner, int spellId, float damage) {
        super(ModEntities.SPELL_PROJECTILE.get(), owner, level);
        this.spellId = spellId;
        this.damage = damage;
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(ModItems.ARCANIC_CRYSTAL.get());
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel server) {
            Spell spell = Spell.byIndex(spellId);
            ParticleOptions particle = spell.particle.get();
            server.sendParticles(particle, getX(), getY(), getZ(), 3, 0.08D, 0.08D, 0.08D, 0.01D);
            if (getOwner() instanceof net.minecraft.world.entity.player.Player owner
                    && com.arcanum.upgrade.UpgradeStore.rank(owner, com.arcanum.upgrade.UpgradeNode.VISUAL) >= 2) {
                // "Trail" upgrade (Visual rank II): a longer, brighter ribbon behind the orb.
                server.sendParticles(particle, getX(), getY(), getZ(), 6, 0.12D, 0.12D, 0.12D, 0.02D);
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, getX(), getY(), getZ(), 1, 0.02D, 0.02D, 0.02D, 0.0D);
            }
            if (tickCount > 100) {
                burst(server, spell);
                discard();
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        if (target instanceof LivingEntity living && living != getOwner()) {
            if (getOwner() instanceof LivingEntity owner) {
                living.hurt(living.damageSources().indirectMagic(this, owner), damage);
            } else {
                living.hurt(living.damageSources().magic(), damage);
            }
            if (spellId == Spell.EMBER_BOLT.ordinal()) {
                living.setSecondsOnFire(4);
            }
        }
        finishHit();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        finishHit();
    }

    private void finishHit() {
        if (level() instanceof ServerLevel server) {
            burst(server, Spell.byIndex(spellId));
        }
        discard();
    }

    private void burst(ServerLevel server, Spell spell) {
        server.sendParticles(spell.particle.get(), getX(), getY(), getZ(), 24, 0.35D, 0.35D, 0.35D, 0.06D);
        if (spell == Spell.EMBER_BOLT) {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, getX(), getY(), getZ(), 12, 0.25D, 0.25D, 0.25D, 0.03D);
        } else {
            server.sendParticles(net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL, getX(), getY(), getZ(), 8, 0.25D, 0.25D, 0.25D, 0.02D);
        }
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SpellId", spellId);
        tag.putFloat("Damage", damage);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        spellId = tag.getInt("SpellId");
        damage = tag.getFloat("Damage");
    }

    @Override
    public Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this);
    }
}
