package com.herobrot.digandrefined.datagen;

import java.util.ArrayList;
import java.util.List;

import com.herobrot.digandrefined.recipe.AlloyingRecipe;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

public class DigandRefinedRecipeBuilder implements RecipeBuilder {
    private final List<Ingredient> ingredients = new ArrayList<>();
    private final ItemStackTemplate result;
    private final float experience;
    private final int cookingTime;

    private DigandRefinedRecipeBuilder(ItemStackTemplate result, float experience, int cookingTime) {
        this.result = result;
        this.experience = experience;
        this.cookingTime = cookingTime;
    }

    public static DigandRefinedRecipeBuilder alloying(ItemLike result, int count, float experience, int cookingTime) {
        return new DigandRefinedRecipeBuilder(new ItemStackTemplate(result.asItem(), count), experience, cookingTime);
    }

    public DigandRefinedRecipeBuilder requires(ItemLike item, int count) {
        for (int i = 0; i < count; i++) ingredients.add(Ingredient.of(item));
        return this;
    }

    @Override
    public @NotNull DigandRefinedRecipeBuilder unlockedBy(@NotNull String name, @NotNull Criterion<?> criterion) { return this; }

    @Override
    public @NotNull DigandRefinedRecipeBuilder group(@Nullable String group) { return this; }

    @Override
    public @Nullable ResourceKey<Recipe<?>> defaultId() { return null; }

    @Override
    public void save(RecipeOutput output, @NotNull ResourceKey<Recipe<?>> id) {
        AlloyingRecipe recipe = new AlloyingRecipe(RecipeBuilder.createCraftingCommonInfo(false),
                List.copyOf(ingredients), result, experience, cookingTime);
        output.accept(id, recipe, null);
    }
}