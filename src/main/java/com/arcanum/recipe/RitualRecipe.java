package com.arcanum.recipe;

import com.arcanum.registry.ModItems;
import com.arcanum.registry.ModRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * Data-driven altar ritual: one offering item plus a number of Arcanic Crystal Blocks placed near
 * the altar. Crystals are catalysts and are not consumed.
 */
public class RitualRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final Ingredient input;
    private final int crystals;
    private final ItemStack result;

    public RitualRecipe(ResourceLocation id, Ingredient input, int crystals, ItemStack result) {
        this.id = id;
        this.input = input;
        this.crystals = crystals;
        this.result = result;
    }

    public Ingredient getInput() {
        return input;
    }

    public int getCrystals() {
        return crystals;
    }

    public ItemStack getResult() {
        return result;
    }

    public boolean matches(ItemStack stack) {
        return !stack.isEmpty() && input.test(stack);
    }

    @Override
    public boolean matches(Container container, Level level) {
        return matches(container.getItem(0));
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return result.copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, input);
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModItems.ARCANE_ALTAR.get());
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.RITUAL_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.RITUAL_TYPE.get();
    }
}
