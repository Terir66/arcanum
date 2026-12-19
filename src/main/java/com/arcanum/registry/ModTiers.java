package com.arcanum.registry;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;

/**
 * Tool tiers for the Arcanum weapons. Repair materials are resolved lazily so the class can be
 * referenced while the item registry is still being populated.
 */
public final class ModTiers {
    public static final Tier CRYSTAL = new ForgeTier(3, 1400, 8.5F, 2.5F, 16, BlockTags.NEEDS_IRON_TOOL,
            () -> Ingredient.of(ModItems.ARCANIC_CRYSTAL.get()));

    public static final Tier AETHER = new ForgeTier(4, 2000, 10.0F, 3.5F, 22, BlockTags.NEEDS_DIAMOND_TOOL,
            () -> Ingredient.of(ModItems.AETHER_SHARD.get()));

    public static final Tier VOID = new ForgeTier(4, 1800, 11.0F, 3.0F, 24, BlockTags.NEEDS_DIAMOND_TOOL,
            () -> Ingredient.of(ModItems.AETHER_SHARD.get()));

    private ModTiers() {
    }
}
