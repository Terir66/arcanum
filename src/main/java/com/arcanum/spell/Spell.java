package com.arcanum.spell;

import com.arcanum.registry.ModItems;
import com.arcanum.registry.ModParticles;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.RegistryObject;

/**
 * The nine spells of the mod. Every spell has a mana cost, a cooldown (ticks), a signature colour
 * and a particle type used for its visuals.
 */
public enum Spell {
    EMBER_BOLT("ember_bolt", 12, 12, 0xFF7A1A, ModParticles.EMBER_SPARK, ModItems.RUNE_EMBER),
    FROST_NOVA("frost_nova", 30, 70, 0x8FE3FF, ModParticles.FROST_SPARK, ModItems.RUNE_FROST),
    ARCANE_SHIELD("arcane_shield", 25, 140, 0x9B6BFF, ModParticles.ARCANE_SPARK, ModItems.RUNE_ARCANE),
    RIFT_STEP("rift_step", 20, 45, 0xC04DFF, ModParticles.VOID_SPARK, ModItems.RUNE_VOID),
    VERDANT_BLOOM("verdant_bloom", 28, 110, 0x6BFF8E, ModParticles.VERDANT_SPARK, ModItems.RUNE_VERDANT),
    TEMPEST_LANCE("tempest_lance", 45, 150, 0xFFF27A, ModParticles.TEMPEST_SPARK, ModItems.RUNE_TEMPEST),
    LUMEN_LANCE("lumen_lance", 35, 120, 0xFFF2A0, ModParticles.LUMEN_SPARK, ModItems.RUNE_LIGHT),
    UMBRA_GRASP("umbra_grasp", 32, 130, 0x9A4DFF, ModParticles.UMBRA_SPARK, ModItems.RUNE_SHADOW),
    TERRA_SKIN("terra_skin", 26, 160, 0xC89B5A, ModParticles.TERRA_SPARK, ModItems.RUNE_EARTH);

    public final String id;
    public final int manaCost;
    public final int cooldown;
    public final int color;
    public final RegistryObject<SimpleParticleType> particle;
    public final RegistryObject<Item> icon;

    Spell(String id, int manaCost, int cooldown, int color,
          RegistryObject<SimpleParticleType> particle, RegistryObject<Item> icon) {
        this.id = id;
        this.manaCost = manaCost;
        this.cooldown = cooldown;
        this.color = color;
        this.particle = particle;
        this.icon = icon;
    }

    public String translationKey() {
        return "spell.arcanum." + id;
    }

    public String descriptionKey() {
        return "spell.arcanum." + id + ".desc";
    }

    public static Spell byIndex(int index) {
        Spell[] values = values();
        return values[Math.floorMod(index, values.length)];
    }
}
