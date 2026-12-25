package com.herobrot.digandrefined.registry;

import java.util.Optional;

import com.herobrot.digandrefined.DigandRefined;
import com.herobrot.digandrefined.block.ForgeRecipes;
import com.herobrot.digandrefined.recipe.RecyclingRecipe;
import com.herobrot.digandrefined.recipe.ScrapSmeltingRecipe;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.neoforged.neoforge.event.RegisterRecipePropertiesEvent;

public class ModRecipePropertySets {
    public static final ResourceKey<RecipePropertySet> FORGE_INPUT =
            ResourceKey.create(RecipePropertySet.TYPE_KEY, DigandRefined.from("forge_input"));

    public static void register(RegisterRecipePropertiesEvent event) {
        event.register(FORGE_INPUT, recipe -> switch (recipe) {
            case BlastingRecipe blasting when ForgeRecipes.isAllowed(blasting, true) -> Optional.of(blasting.input());
            case RecyclingRecipe recycling -> Optional.of(recycling.input());
            case ScrapSmeltingRecipe scrap -> Optional.of(scrap.input());
            default -> Optional.empty();
        });
    }
}