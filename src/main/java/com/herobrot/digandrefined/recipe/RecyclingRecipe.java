package com.herobrot.digandrefined.recipe;

import com.herobrot.digandrefined.registry.ModItems;
import com.herobrot.digandrefined.registry.ModRecipeTypes;
import com.mojang.serialization.MapCodec;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import org.jetbrains.annotations.NotNull;

public class RecyclingRecipe extends AbstractCookingRecipe {
    public static final MapCodec<RecyclingRecipe> MAP_CODEC = cookingMapCodec(RecyclingRecipe::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, RecyclingRecipe> STREAM_CODEC =
            cookingStreamCodec(RecyclingRecipe::new);

    public RecyclingRecipe(Recipe.CommonInfo commonInfo, AbstractCookingRecipe.CookingBookInfo bookInfo,
                           Ingredient ingredient, ItemStackTemplate result, float experience, int cookingTime) {
        super(commonInfo, bookInfo, ingredient, result, experience, cookingTime);
    }

    @Override
    protected @NotNull Item furnaceIcon() { return ModItems.FORGE.get(); }

    @Override
    public @NotNull RecipeSerializer<@NotNull RecyclingRecipe> getSerializer() {
        return ModRecipeTypes.RECYCLING_SERIALIZER.get();
    }

    @Override
    public @NotNull RecipeType<@NotNull RecyclingRecipe> getType() {
        return ModRecipeTypes.RECYCLING_TYPE.get();
    }

    @Override
    public @NotNull RecipeBookCategory recipeBookCategory() {
        return ModRecipeTypes.RECYCLING_CATEGORY.get();
    }
}