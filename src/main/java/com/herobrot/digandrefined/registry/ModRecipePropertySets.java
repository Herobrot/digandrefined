package com.herobrot.digandrefined.registry;

import java.util.Optional;

import com.herobrot.digandrefined.DigandRefined;
import com.herobrot.digandrefined.block.ForgeRecipes;
import com.herobrot.digandrefined.recipe.RecyclingRecipe;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.neoforged.neoforge.event.RegisterRecipePropertiesEvent;

public class ModRecipePropertySets {
    public static final ResourceKey<RecipePropertySet> FORGE_INPUT =
            ResourceKey.create(RecipePropertySet.TYPE_KEY, DigandRefined.from("forge_input"));

    public static void register(RegisterRecipePropertiesEvent event) {
        event.register(FORGE_INPUT, recipe -> {
            if (recipe instanceof BlastingRecipe blasting && ForgeRecipes.givesNonNugget(blasting))
                return Optional.of(blasting.input());
            if (recipe instanceof RecyclingRecipe recycling) return Optional.of(recycling.input());
            return Optional.empty();
        });
    }
}