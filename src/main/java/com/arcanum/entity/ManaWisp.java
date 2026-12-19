package com.arcanum.entity;

import com.arcanum.Arcanum;
import com.arcanum.registry.ModParticles;
import com.arcanum.spell.Spell;
import com.arcanum.spell.SpellProjectile;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A floating spirit of raw mana. It drifts toward players and hurls slow arcane orbs from afar.
 */
public class ManaWisp extends Vex {
    private int shootCooldown;

    public ManaWisp(EntityType<? extends ManaWisp> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 16.0D)
                .add(Attributes.FLYING_SPEED, 0.55D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.FOLLOW_RANGE, 26.0D);
    }

    @Override
    protected ResourceLocation getDefaultLootTable() {
        return new ResourceLocation(Arcanum.MOD_ID, "entities/mana_wisp");
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        if (shootCooldown > 0) {
            shootCooldown--;
        }
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) {
            Player nearest = findNearestPlayer(server);
            if (nearest != null) {
                setTarget(nearest);
                target = nearest;
            }
        }
        if (target != null && target.isAlive()) {
            if (tickCount % 10 == 0) {
                getMoveControl().setWantedPosition(target.getX(), target.getY() + 1.6D, target.getZ(), 0.55D);
            }
            if (shootCooldown <= 0 && distanceToSqr(target) < 22.0D * 22.0D) {
                shootAt(target, server);
                shootCooldown = 48 + random.nextInt(24);
            }
        }
        if (tickCount % 8 == 0) {
            server.sendParticles(ModParticles.ARCANE_SPARK.get(), getX(), getY() + 0.2D, getZ(),
                    2, 0.18D, 0.18D, 0.18D, 0.01D);
        }
    }

    private Player findNearestPlayer(ServerLevel server) {
        Player best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Player player : server.getEntitiesOfClass(Player.class, getBoundingBox().inflate(20.0D),
                p -> p.isAlive() && !p.isSpectator() && !p.isCreative())) {
            double distance = distanceToSqr(player);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = player;
            }
        }
        return best;
    }

    private void shootAt(LivingEntity target, ServerLevel server) {
        SpellProjectile projectile = new SpellProjectile(server, this, Spell.UMBRA_GRASP.ordinal(), 3.0F);
        Vec3 start = new Vec3(getX(), getEyeY() - 0.1D, getZ());
        Vec3 delta = target.getEyePosition().subtract(start);
        projectile.setPos(start.x, start.y, start.z);
        projectile.shoot(delta.x, delta.y, delta.z, 1.25F, 1.0F);
        server.addFreshEntity(projectile);
        server.playSound(null, getX(), getY(), getZ(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.HOSTILE, 0.5F, 1.7F);
    }
}
