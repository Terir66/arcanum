package com.arcanum.registry;

import com.arcanum.Arcanum;
import com.arcanum.recipe.RitualRecipe;
import com.arcanum.recipe.RitualRecipeSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, Arcanum.MOD_ID);

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Arcanum.MOD_ID);

    public static final RegistryObject<RecipeType<RitualRecipe>> RITUAL_TYPE = RECIPE_TYPES.register("ritual",
            () -> new RecipeType<RitualRecipe>() {
                @Override
                public String toString() {
                    return Arcanum.MOD_ID + ":ritual";
                }
            });

    public static final RegistryObject<RecipeSerializer<RitualRecipe>> RITUAL_SERIALIZER = RECIPE_SERIALIZERS.register(
            "ritual", RitualRecipeSerializer::new);

    private ModRecipes() {
    }
}
