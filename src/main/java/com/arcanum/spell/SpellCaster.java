package com.arcanum.spell;

import com.arcanum.Config;
import com.arcanum.effect.FrostbiteEffect;
import com.arcanum.event.TutorialHandler;
import com.arcanum.item.WandItem;
import com.arcanum.mana.ManaStore;
import com.arcanum.registry.ModEffects;
import com.arcanum.registry.ModParticles;
import com.arcanum.upgrade.UpgradeNode;
import com.arcanum.upgrade.UpgradeStore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Server-side spell execution: validates mana/cooldown, runs the spell effect and produces
 * all the particles and sounds that make casting feel alive.
 */
public final class SpellCaster {
    private SpellCaster() {
    }

    public static boolean cast(ServerPlayer player) {
        int index = ManaStore.getSelected(player);
        Spell spell = Spell.byIndex(index);

        int remainingCooldown = ManaStore.getCooldown(player);
        if (remainingCooldown > 0) {
            player.displayClientMessage(Component.translatable("message.arcanum.cooldown",
                    String.format("%.1f", remainingCooldown / 20.0F)), true);
            player.playNotifySound(SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 0.6F, 0.6F);
            return false;
        }

        ItemStack heldStack = player.getMainHandItem();
        double costMultiplier = 1.0D;
        double cooldownMultiplier = 1.0D;
        float bonusPower = 0.0F;
        if (heldStack.getItem() instanceof WandItem wand) {
            costMultiplier = wand.getCostMultiplier();
            cooldownMultiplier = wand.getCooldownMultiplier();
            bonusPower = wand.getBonusPower();
            if (wand.getAffinity() == spell) {
                costMultiplier *= 0.8D;
                cooldownMultiplier *= 0.75D;
                bonusPower += 1.0F;
            }
        }

        // Upgrade tree "Mastery" branch: every rank makes spells 8% cheaper and faster to recharge.
        int cost = (int) Math.max(1L, Math.round(spell.manaCost * costMultiplier * (1.0D - UpgradeStore.costReduction(player))));
        if (ManaStore.getMana(player) < cost) {
            player.displayClientMessage(Component.translatable("message.arcanum.no_mana"), true);
            player.playNotifySound(SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 0.6F, 0.5F);
            return false;
        }

        ServerLevel level = player.serverLevel();
        // Upgrade tree "Power" branch: +8% / +16% / +28% spell power on top of the wand bonus.
        float power = (float) ((Config.SPELL_POWER.get().doubleValue() + bonusPower) * (1.0D + UpgradeStore.powerBonus(player)));
        boolean success = execute(player, level, spell, power);
        if (!success) {
            return false;
        }

        ManaStore.setMana(player, ManaStore.getMana(player) - cost);
        double cooldownFactor = cooldownMultiplier * (1.0D - UpgradeStore.cooldownReduction(player));
        ManaStore.setCooldown(player, (int) Math.max(1L, Math.round(spell.cooldown * cooldownFactor)));
        ManaStore.markSpellCast(player, index);
        TutorialHandler.onSpellCast(player, index);
        spawnVisualFlourish(player, level, spell);
        UpgradeStore.addMasteryXp(player, UpgradeStore.XP_PER_CAST);
        ManaStore.sync(player);
        return true;
    }

    /** Extra sparkle granted by the Visual branch of the upgrade tree (purely cosmetic). */
    private static void spawnVisualFlourish(ServerPlayer player, ServerLevel level, Spell spell) {
        int visual = UpgradeStore.rank(player, UpgradeNode.VISUAL);
        if (visual <= 0) {
            return;
        }
        Vec3 at = player.position();
        // Rank I "Bright Enchantments": a bright halo of spell sparks around the caster.
        level.sendParticles(spell.particle.get(), player.getX(), player.getY() + 1.0D, player.getZ(), 24, 0.7D, 0.9D, 0.7D, 0.06D);
        if (visual >= 2) {
            // Rank II "Trail": a lingering ring of sparks and end rods around the feet.
            for (int i = 0; i < 28; i++) {
                double angle = Math.PI * 2.0D * i / 28.0D;
                double x = at.x + Math.cos(angle) * 1.6D;
                double z = at.z + Math.sin(angle) * 1.6D;
                level.sendParticles(spell.particle.get(), x, at.y + 0.25D, z, 1, 0.0D, 0.02D, 0.0D, 0.0D);
                if (i % 4 == 0) {
                    level.sendParticles(ParticleTypes.END_ROD, x, at.y + 0.35D, z, 1, 0.0D, 0.04D, 0.0D, 0.0D);
                }
            }
        }
        if (visual >= 3) {
            // Rank III "Aura": a rising helix of spell sparks.
            for (int i = 0; i < 36; i++) {
                double t = i / 36.0D;
                double angle = t * Math.PI * 4.0D;
                level.sendParticles(spell.particle.get(), at.x + Math.cos(angle) * 0.75D, at.y + t * 2.4D,
                        at.z + Math.sin(angle) * 0.75D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    /** Horizontal-ish unit vector perpendicular to {@code dir}, used for the beam trail spirals. */
    private static Vec3 perpendicular(Vec3 dir) {
        Vec3 side = dir.cross(new Vec3(0.0D, 1.0D, 0.0D));
        if (side.lengthSqr() < 1.0E-4D) {
            return new Vec3(1.0D, 0.0D, 0.0D);
        }
        return side.normalize();
    }

    private static boolean execute(ServerPlayer player, ServerLevel level, Spell spell, float power) {
        return switch (spell) {
            case EMBER_BOLT -> castEmberBolt(player, level, power);
            case FROST_NOVA -> castFrostNova(player, level, power);
            case ARCANE_SHIELD -> castArcaneShield(player, level);
            case RIFT_STEP -> castRiftStep(player, level);
            case VERDANT_BLOOM -> castVerdantBloom(player, level, power);
            case TEMPEST_LANCE -> castTempestLance(player, level, power);
            case LUMEN_LANCE -> castLumenLance(player, level, power);
            case UMBRA_GRASP -> castUmbraGrasp(player, level, power);
            case TERRA_SKIN -> castTerraSkin(player, level);
        };
    }

    private static boolean castEmberBolt(ServerPlayer player, ServerLevel level, float power) {
        SpellProjectile projectile = new SpellProjectile(level, player, Spell.EMBER_BOLT.ordinal(), 6.0F * power);
        projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.8F, 0.4F);
        level.addFreshEntity(projectile);

        Vec3 eye = player.getEyePosition();
        level.sendParticles(ModParticles.EMBER_SPARK.get(), eye.x, eye.y, eye.z, 14, 0.15D, 0.15D, 0.15D, 0.08D);
        level.sendParticles(ParticleTypes.FLAME, eye.x, eye.y, eye.z, 6, 0.1D, 0.1D, 0.1D, 0.02D);
        playSound(level, player, SoundEvents.BLAZE_SHOOT, 0.9F, 1.3F);
        return true;
    }

    private static boolean castFrostNova(ServerPlayer player, ServerLevel level, float power) {
        double radius = 6.0D;
        AABB area = player.getBoundingBox().inflate(radius, 3.0D, radius);
        for (Entity entity : level.getEntities(player, area, e -> e instanceof LivingEntity)) {
            if (!(entity instanceof LivingEntity living) || living == player) {
                continue;
            }
            if (living instanceof Player other && (other.isCreative() || other.isSpectator())) {
                continue;
            }
            if (living.distanceToSqr(player) > radius * radius) {
                continue;
            }
            living.hurt(level.damageSources().indirectMagic(player, player), 3.0F * power);
            living.addEffect(new MobEffectInstance(ModEffects.FROSTBITE.get(), 200, 0, false, true, true));
            living.setRemainingFireTicks(0);
        }

        Vec3 center = player.position();
        for (int ring = 0; ring < 3; ring++) {
            double r = radius - ring * 1.4D;
            double y = center.y + 0.25D + ring * 0.35D;
            int points = 48;
            for (int i = 0; i < points; i++) {
                double angle = (Math.PI * 2.0D / points) * i + ring * 0.2D;
                double x = center.x + Math.cos(angle) * r;
                double z = center.z + Math.sin(angle) * r;
                level.sendParticles(ModParticles.FROST_SPARK.get(), x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                if (i % 4 == 0) {
                    level.sendParticles(ParticleTypes.SNOWFLAKE, x, y + 0.4D, z, 1, 0.0D, 0.02D, 0.0D, 0.0D);
                }
            }
        }
        level.sendParticles(ModParticles.FROST_SPARK.get(), center.x, center.y + 1.0D, center.z, 40, 2.5D, 1.0D, 2.5D, 0.05D);
        playSound(level, player, SoundEvents.GLASS_BREAK, 0.9F, 1.4F);
        playSound(level, player, SoundEvents.PLAYER_HURT_FREEZE, 0.7F, 1.2F);
        return true;
    }

    private static boolean castArcaneShield(ServerPlayer player, ServerLevel level) {
        player.addEffect(new MobEffectInstance(ModEffects.ARCANE_SHIELD.get(), 300, 0, false, true, true));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 320, 0, true, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0, true, false, true));
        player.setAbsorptionAmount(Math.min(20.0F, player.getAbsorptionAmount() + 8.0F));

        level.sendParticles(ModParticles.ARCANE_SPARK.get(), player.getX(), player.getY() + 1.0D, player.getZ(), 50, 0.7D, 1.0D, 0.7D, 0.08D);
        playSound(level, player, SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 0.8F);
        return true;
    }

    private static boolean castRiftStep(ServerPlayer player, ServerLevel level) {
        Vec3 start = player.position();
        Vec3 direction = player.getLookAngle();
        Vec3 best = start;
        double maxDistance = 24.0D;
        for (double d = 1.0D; d <= maxDistance; d += 0.5D) {
            Vec3 candidate = start.add(direction.scale(d));
            if (!level.noCollision(player, player.getBoundingBox().move(candidate.subtract(start)))) {
                break;
            }
            best = candidate;
        }
        if (best.distanceToSqr(start) < 2.25D) {
            player.displayClientMessage(Component.translatable("message.arcanum.rift_blocked"), true);
            return false;
        }

        for (int i = 0; i < 30; i++) {
            double t = i / 30.0D;
            Vec3 point = start.add(best.subtract(start).scale(t)).add(0.0D, 0.9D, 0.0D);
            level.sendParticles(ModParticles.VOID_SPARK.get(), point.x, point.y, point.z, 1, 0.12D, 0.12D, 0.12D, 0.01D);
        }
        level.sendParticles(ModParticles.VOID_SPARK.get(), start.x, start.y + 0.9D, start.z, 30, 0.4D, 0.6D, 0.4D, 0.06D);

        player.teleportTo(level, best.x, best.y, best.z, player.getYRot(), player.getXRot());
        player.resetFallDistance();

        level.sendParticles(ModParticles.VOID_SPARK.get(), best.x, best.y + 0.9D, best.z, 30, 0.4D, 0.6D, 0.4D, 0.06D);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, best.x, best.y + 0.9D, best.z, 20, 0.3D, 0.5D, 0.3D, 0.02D);
        playSound(level, player, SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.2F);
        return true;
    }

    private static boolean castVerdantBloom(ServerPlayer player, ServerLevel level, float power) {
        player.heal(6.0F * power);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0, true, false, true));

        BlockPos origin = player.blockPosition();
        for (BlockPos mutable : BlockPos.betweenClosed(origin.offset(-5, -3, -5), origin.offset(5, 3, 5))) {
            if (level.random.nextInt(4) != 0) {
                continue;
            }
            BlockPos pos = mutable.immutable();
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof BonemealableBlock bonemeal
                    && bonemeal.isValidBonemealTarget(level, pos, state, false)
                    && bonemeal.isBonemealSuccess(level, level.random, pos, state)) {
                bonemeal.performBonemeal(level, level.random, pos, state);
            }
        }

        level.sendParticles(ModParticles.VERDANT_SPARK.get(), player.getX(), player.getY() + 0.8D, player.getZ(), 70, 3.2D, 1.2D, 3.2D, 0.05D);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 0.8D, player.getZ(), 25, 2.5D, 1.0D, 2.5D, 0.0D);
        playSound(level, player, SoundEvents.BONE_MEAL_USE, 1.0F, 1.2F);
        playSound(level, player, SoundEvents.EXPERIENCE_ORB_PICKUP, 0.6F, 1.6F);
        return true;
    }

    private static boolean castTempestLance(ServerPlayer player, ServerLevel level, float power) {
        Vec3 eye = player.getEyePosition();
        Vec3 reach = eye.add(player.getLookAngle().scale(28.0D));
        BlockHitResult blockHit = level.clip(new ClipContext(eye, reach, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 end = blockHit.getLocation();

        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(player, eye, end,
                new AABB(eye, end).inflate(1.0D),
                e -> e instanceof LivingEntity && e != player && e.isPickable(), 28.0D * 28.0D);
        if (entityHit != null && entityHit.getEntity() instanceof LivingEntity living) {
            end = entityHit.getLocation();
            living.hurt(level.damageSources().indirectMagic(player, player), 11.0F * power);
            living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0, false, true, true));
            level.sendParticles(ModParticles.TEMPEST_SPARK.get(), end.x, end.y, end.z, 30, 0.3D, 0.3D, 0.3D, 0.08D);
        }

        Vec3 delta = end.subtract(eye);
        double length = delta.length();
        if (length > 0.5D) {
            Vec3 step = delta.scale(1.0D / length);
            // "Trail" upgrade (Visual rank II): a second, waving stream of sparks hugging the beam.
            boolean trail = UpgradeStore.rank(player, UpgradeNode.VISUAL) >= 2;
            Vec3 side = perpendicular(step);
            for (double d = 0.4D; d < length; d += 0.2D) {
                Vec3 point = eye.add(step.scale(d));
                level.sendParticles(ModParticles.TEMPEST_SPARK.get(), point.x, point.y, point.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                if (((int) (d * 5.0D)) % 4 == 0) {
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, point.x, point.y, point.z, 1, 0.12D, 0.12D, 0.12D, 0.02D);
                }
                if (trail) {
                    Vec3 wave = side.scale(Math.sin(d * 1.5D) * 0.2D);
                    level.sendParticles(ModParticles.TEMPEST_SPARK.get(), point.x + wave.x,
                            point.y + Math.cos(d * 1.7D) * 0.12D, point.z + wave.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    if (((int) (d * 5.0D)) % 3 == 0) {
                        level.sendParticles(ParticleTypes.END_ROD, point.x + wave.x, point.y, point.z + wave.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    }
                }
            }
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y, end.z, 18, 0.35D, 0.35D, 0.35D, 0.1D);
        playSound(level, player, SoundEvents.TRIDENT_THUNDER, 0.55F, 1.6F);
        playSound(level, player, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.5F, 1.4F);
        return true;
    }

    private static boolean castLumenLance(ServerPlayer player, ServerLevel level, float power) {
        Vec3 eye = player.getEyePosition();
        Vec3 reach = eye.add(player.getLookAngle().scale(30.0D));
        BlockHitResult blockHit = level.clip(new ClipContext(eye, reach, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 end = blockHit.getLocation();

        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(player, eye, end,
                new AABB(eye, end).inflate(1.0D),
                e -> e instanceof LivingEntity && e != player && e.isPickable(), 30.0D * 30.0D);
        if (entityHit != null && entityHit.getEntity() instanceof LivingEntity living) {
            end = entityHit.getLocation();
            float damage = 10.0F * power;
            if (living.getMobType() == net.minecraft.world.entity.MobType.UNDEAD) {
                damage *= 1.6F;
                living.setSecondsOnFire(4);
            }
            living.hurt(level.damageSources().indirectMagic(player, player), damage);
            living.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0, false, true, true));
            level.sendParticles(ModParticles.LUMEN_SPARK.get(), end.x, end.y, end.z, 36, 0.35D, 0.35D, 0.35D, 0.09D);
        }

        player.heal(3.0F * power);
        Vec3 delta = end.subtract(eye);
        double length = delta.length();
        if (length > 0.5D) {
            Vec3 step = delta.scale(1.0D / length);
            // "Trail" upgrade (Visual rank II): a waving ribbon of light around the beam.
            boolean trail = UpgradeStore.rank(player, UpgradeNode.VISUAL) >= 2;
            Vec3 side = perpendicular(step);
            for (double d = 0.4D; d < length; d += 0.2D) {
                Vec3 point = eye.add(step.scale(d));
                level.sendParticles(ModParticles.LUMEN_SPARK.get(), point.x, point.y, point.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                if (((int) (d * 5.0D)) % 5 == 0) {
                    level.sendParticles(ParticleTypes.END_ROD, point.x, point.y, point.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
                }
                if (trail) {
                    Vec3 wave = side.scale(Math.sin(d * 1.4D) * 0.22D);
                    level.sendParticles(ModParticles.LUMEN_SPARK.get(), point.x + wave.x,
                            point.y + Math.cos(d * 1.6D) * 0.12D, point.z + wave.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    if (((int) (d * 5.0D)) % 3 == 0) {
                        level.sendParticles(ParticleTypes.END_ROD, point.x + wave.x, point.y, point.z + wave.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    }
                }
            }
        }
        level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.8D, player.getZ(), 4, 0.35D, 0.25D, 0.35D, 0.0D);
        playSound(level, player, SoundEvents.AMETHYST_BLOCK_CHIME, 0.9F, 1.5F);
        playSound(level, player, SoundEvents.EVOKER_CAST_SPELL, 0.8F, 1.3F);
        return true;
    }

    private static boolean castUmbraGrasp(ServerPlayer player, ServerLevel level, float power) {
        double radius = 5.5D;
        AABB area = player.getBoundingBox().inflate(radius, 3.0D, radius);
        int hits = 0;
        for (Entity entity : level.getEntities(player, area, e -> e instanceof LivingEntity)) {
            if (!(entity instanceof LivingEntity living) || living == player) {
                continue;
            }
            if (living instanceof Player other && (other.isCreative() || other.isSpectator())) {
                continue;
            }
            if (living.distanceToSqr(player) > radius * radius) {
                continue;
            }
            living.hurt(level.damageSources().indirectMagic(player, player), 5.0F * power);
            living.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1, false, true, true));
            living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0, false, false, true));
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 1, false, true, true));
            level.sendParticles(ModParticles.UMBRA_SPARK.get(), living.getX(), living.getY() + 1.0D, living.getZ(),
                    18, 0.3D, 0.5D, 0.3D, 0.06D);
            hits++;
        }
        if (hits > 0) {
            player.heal(Math.min(8.0F, hits * 2.0F * power));
        }

        Vec3 center = player.position();
        for (int ring = 0; ring < 2; ring++) {
            double r = radius - ring * 1.6D;
            double y = center.y + 0.25D + ring * 0.5D;
            int points = 44;
            for (int i = 0; i < points; i++) {
                double angle = (Math.PI * 2.0D / points) * i + ring * 0.25D;
                double x = center.x + Math.cos(angle) * r;
                double z = center.z + Math.sin(angle) * r;
                level.sendParticles(ModParticles.UMBRA_SPARK.get(), x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        level.sendParticles(ModParticles.UMBRA_SPARK.get(), center.x, center.y + 1.0D, center.z, 50, 2.5D, 1.0D, 2.5D, 0.06D);
        level.sendParticles(ParticleTypes.SCULK_SOUL, center.x, center.y + 0.8D, center.z, 16, 2.2D, 0.6D, 2.2D, 0.04D);
        playSound(level, player, SoundEvents.SOUL_ESCAPE, 1.0F, 0.7F);
        playSound(level, player, SoundEvents.EVOKER_CAST_SPELL, 0.9F, 0.8F);
        return true;
    }

    private static boolean castTerraSkin(ServerPlayer player, ServerLevel level) {
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 240, 1, false, true, true));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 300, 1, false, true, true));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 240, 0, false, true, true));

        Vec3 center = player.position();
        for (int ring = 0; ring < 2; ring++) {
            double r = 2.2D - ring * 0.9D;
            int points = 28;
            for (int i = 0; i < points; i++) {
                double angle = (Math.PI * 2.0D / points) * i + ring * 0.3D;
                double x = center.x + Math.cos(angle) * r;
                double z = center.z + Math.sin(angle) * r;
                level.sendParticles(ModParticles.TERRA_SPARK.get(), x, center.y + 0.15D + ring * 0.2D, z, 1, 0.0D, 0.02D, 0.0D, 0.0D);
            }
        }
        level.sendParticles(ModParticles.TERRA_SPARK.get(), center.x, center.y + 0.9D, center.z, 45, 1.2D, 0.6D, 1.2D, 0.05D);
        level.sendParticles(ParticleTypes.CRIT, center.x, center.y + 0.9D, center.z, 20, 0.9D, 0.5D, 0.9D, 0.1D);
        playSound(level, player, SoundEvents.ANVIL_LAND, 0.55F, 1.5F);
        playSound(level, player, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.0F, 0.6F);
        return true;
    }

    private static void playSound(ServerLevel level, ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
    }
}
