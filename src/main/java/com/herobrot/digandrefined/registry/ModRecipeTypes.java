package com.herobrot.digandrefined.registry;

import com.herobrot.digandrefined.DigandRefined;
import com.herobrot.digandrefined.recipe.AlloyingRecipe;
import com.herobrot.digandrefined.recipe.RecyclingRecipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;

public class ModRecipeTypes {
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, DigandRefined.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, DigandRefined.MODID);
    public static final DeferredRegister<RecipeBookCategory> CATEGORIES =
            DeferredRegister.create(Registries.RECIPE_BOOK_CATEGORY, DigandRefined.MODID);

    public static final DeferredHolder<RecipeType<?>, @NotNull RecipeType<@NotNull RecyclingRecipe>> RECYCLING_TYPE =
            TYPES.register("recycling", () -> RecipeType.simple(DigandRefined.from("recycling")));

    public static final DeferredHolder<RecipeSerializer<?>, @NotNull RecipeSerializer<@NotNull RecyclingRecipe>> RECYCLING_SERIALIZER =
            SERIALIZERS.register("recycling",
                    () -> new RecipeSerializer<>(RecyclingRecipe.MAP_CODEC, RecyclingRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeBookCategory, @NotNull RecipeBookCategory> RECYCLING_CATEGORY =
            CATEGORIES.register("recycling", RecipeBookCategory::new);

    public static final DeferredHolder<RecipeType<?>, @NotNull RecipeType<@NotNull AlloyingRecipe>> ALLOYING_TYPE =
            TYPES.register("alloying", () -> RecipeType.simple(DigandRefined.from("alloying")));

    public static final DeferredHolder<RecipeSerializer<?>, @NotNull RecipeSerializer<@NotNull AlloyingRecipe>>
            ALLOYING_SERIALIZER = SERIALIZERS.register("alloying", () ->
            new RecipeSerializer<>(AlloyingRecipe.MAP_CODEC, AlloyingRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeBookCategory, @NotNull RecipeBookCategory> ALLOYING_CATEGORY =
            CATEGORIES.register("alloying", RecipeBookCategory::new);
}