package com.herobrot.digandrefined.block;

import java.util.List;
import java.util.Optional;

import com.herobrot.digandrefined.recipe.AlloyInput;
import com.herobrot.digandrefined.recipe.AlloyingRecipe;
import com.herobrot.digandrefined.registry.ModRecipeTypes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import org.jetbrains.annotations.NotNull;

public final class ForgeRecipes {
    private ForgeRecipes() {}

    public static boolean givesNonNugget(BlastingRecipe recipe) {
        return !recipe.assemble(new SingleRecipeInput(ItemStack.EMPTY)).is(ItemTags.METAL_NUGGETS);
    }

    public static Optional<RecipeHolder<? extends AbstractCookingRecipe>> find(ServerLevel level, SingleRecipeInput input) {
        RecipeMap map = level.recipeAccess().recipeMap();

        Optional<RecipeHolder<? extends AbstractCookingRecipe>> blasting = map
                .getRecipesFor(RecipeType.BLASTING, input, level)
                .filter(holder -> givesNonNugget(holder.value()))
                .<RecipeHolder<? extends AbstractCookingRecipe>>map(holder -> holder)
                .findFirst();
        if (blasting.isPresent()) return blasting;

        return map.getRecipesFor(ModRecipeTypes.RECYCLING_TYPE.get(), input, level)
                .<RecipeHolder<? extends AbstractCookingRecipe>>map(holder -> holder)
                .findFirst();
    }

    public static Optional<RecipeHolder<@NotNull AlloyingRecipe>> findAlloy(ServerLevel level, List<ItemStack> stacks) {
        return level.recipeAccess().recipeMap()
                .getRecipesFor(ModRecipeTypes.ALLOYING_TYPE.get(), new AlloyInput(stacks), level)
                .findFirst();
    }
}