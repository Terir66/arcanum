package com.arcanum.item;

import com.arcanum.mana.ManaStore;
import com.arcanum.registry.ModParticles;
import com.arcanum.registry.ModTiers;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;

/**
 * A craftable magic weapon. Besides regular melee damage every weapon carries an elemental
 * on-hit effect with its own particles and sound.
 */
public class RunicWeaponItem extends SwordItem {
    public enum Effect {
        LIGHTNING,
        LIFESTEAL,
        VOID,
        QUAKE
    }

    private final Effect effect;

    public RunicWeaponItem(Tier tier, int attackDamage, float attackSpeed, Properties properties, Effect effect) {
        super(tier, attackDamage, attackSpeed, properties);
        this.effect = effect;
    }

    public Effect getEffect() {
        return effect;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        // Runic weapons shimmer with an enchantment-like glint.
        return true;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        if (!result || !(attacker.level() instanceof ServerLevel server)) {
            return result;
        }

        switch (effect) {
            case LIGHTNING -> {
                target.hurt(server.damageSources().magic(), 3.0F);
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY() + 1.0D, target.getZ(),
                        22, 0.35D, 0.55D, 0.35D, 0.12D);
                server.sendParticles(ModParticles.TEMPEST_SPARK.get(), target.getX(), target.getY() + 1.0D, target.getZ(),
                        14, 0.3D, 0.5D, 0.3D, 0.06D);
                server.playSound(null, target.getX(), target.getY(), target.getZ(),
                        SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.45F, 1.5F);
            }
            case LIFESTEAL -> {
                attacker.heal(2.5F);
                server.sendParticles(ParticleTypes.HEART, attacker.getX(), attacker.getY() + 1.6D, attacker.getZ(),
                        5, 0.35D, 0.35D, 0.35D, 0.0D);
                server.sendParticles(ModParticles.VERDANT_SPARK.get(), target.getX(), target.getY() + 0.9D, target.getZ(),
                        14, 0.3D, 0.4D, 0.3D, 0.04D);
                server.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, 1.6F);
            }
            case VOID -> {
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0, false, true, true));
                attacker.heal(1.5F);
                server.sendParticles(ModParticles.VOID_SPARK.get(), target.getX(), target.getY() + 0.9D, target.getZ(),
                        18, 0.3D, 0.4D, 0.3D, 0.05D);
                server.sendParticles(ParticleTypes.REVERSE_PORTAL, target.getX(), target.getY() + 0.9D, target.getZ(),
                        10, 0.25D, 0.4D, 0.25D, 0.02D);
                server.playSound(null, target.getX(), target.getY(), target.getZ(),
                        SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6F, 0.7F);
            }
            case QUAKE -> {
                AABB area = target.getBoundingBox().inflate(2.6D, 1.4D, 2.6D);
                for (LivingEntity living : server.getEntitiesOfClass(LivingEntity.class, area, e ->
                        e != attacker && e != target && e.isAlive()
                                && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
                    living.hurt(server.damageSources().mobAttack(attacker), 3.0F);
                    living.knockback(0.9D, target.getX() - living.getX(), target.getZ() - living.getZ());
                }
                server.sendParticles(ModParticles.TERRA_SPARK.get(), target.getX(), target.getY() + 0.2D, target.getZ(),
                        30, 1.4D, 0.15D, 1.4D, 0.04D);
                server.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY() + 0.4D, target.getZ(),
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
                server.playSound(null, target.getX(), target.getY(), target.getZ(),
                        SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.7F, 0.6F);
            }
        }
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("item.arcanum.weapon.effect." + effect.name().toLowerCase(Locale.ROOT))
                .withStyle(ChatFormatting.GOLD));
    }
}
