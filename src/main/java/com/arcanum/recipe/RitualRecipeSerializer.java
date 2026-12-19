package com.arcanum.recipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

public class RitualRecipeSerializer implements RecipeSerializer<RitualRecipe> {
    @Override
    public RitualRecipe fromJson(ResourceLocation id, JsonObject json) {
        Ingredient input = Ingredient.fromJson(GsonHelper.getAsJsonObject(json, "input"));
        int crystals = GsonHelper.getAsInt(json, "crystals", 0);
        JsonObject resultJson = GsonHelper.getAsJsonObject(json, "result");
        ResourceLocation itemId = new ResourceLocation(GsonHelper.getAsString(resultJson, "item"));
        Item item = ForgeRegistries.ITEMS.getValue(itemId);
        if (item == null) {
            throw new JsonSyntaxException("Unknown ritual result item: " + itemId);
        }
        int count = GsonHelper.getAsInt(resultJson, "count", 1);
        ItemStack result = new ItemStack(item, count);
        return new RitualRecipe(id, input, crystals, result);
    }

    @Nullable
    @Override
    public RitualRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        Ingredient input = Ingredient.fromNetwork(buffer);
        int crystals = buffer.readVarInt();
        ItemStack result = buffer.readItem();
        return new RitualRecipe(id, input, crystals, result);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, RitualRecipe recipe) {
        recipe.getInput().toNetwork(buffer);
        buffer.writeVarInt(recipe.getCrystals());
        buffer.writeItem(recipe.getResult());
    }
}
