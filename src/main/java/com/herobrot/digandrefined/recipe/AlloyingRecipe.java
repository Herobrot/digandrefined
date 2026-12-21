package com.herobrot.digandrefined.recipe;

import java.util.List;

import com.herobrot.digandrefined.registry.ModRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.RecipeMatcher;
import org.jetbrains.annotations.NotNull;

public record AlloyingRecipe(Recipe.CommonInfo commonInfo, List<Ingredient> ingredients,
                             ItemStackTemplate result, float experience, int cookingTime) implements Recipe<@NotNull AlloyInput> {
    public static final MapCodec<AlloyingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(AlloyingRecipe::commonInfo),
            Ingredient.CODEC.listOf(2, 3).fieldOf("ingredients").forGetter(AlloyingRecipe::ingredients),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(AlloyingRecipe::result),
            Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(AlloyingRecipe::experience),
            Codec.INT.fieldOf("cookingtime").forGetter(AlloyingRecipe::cookingTime)
    ).apply(i, AlloyingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, AlloyingRecipe> STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, AlloyingRecipe::commonInfo,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), AlloyingRecipe::ingredients,
            ItemStackTemplate.STREAM_CODEC, AlloyingRecipe::result,
            ByteBufCodecs.FLOAT, AlloyingRecipe::experience,
            ByteBufCodecs.INT, AlloyingRecipe::cookingTime,
            AlloyingRecipe::new);

    @Override
    public boolean matches(AlloyInput input, @NotNull Level level) {
        return input.size() == ingredients.size() && RecipeMatcher.findMatches(input.stacks(), ingredients) != null;
    }

    @Override
    public @NotNull ItemStack assemble(AlloyInput input) { return result.create(); }

    @Override
    public boolean isSpecial() { return true; }

    @Override
    public boolean showNotification() { return commonInfo.showNotification(); }

    @Override
    public @NotNull String group() { return ""; }

    @Override
    public @NotNull RecipeSerializer<@NotNull AlloyingRecipe> getSerializer() {
        return ModRecipeTypes.ALLOYING_SERIALIZER.get();
    }

    @Override
    public @NotNull RecipeType<@NotNull AlloyingRecipe> getType() {
        return ModRecipeTypes.ALLOYING_TYPE.get();
    }

    @Override
    public @NotNull PlacementInfo placementInfo() { return PlacementInfo.create(ingredients); }

    @Override
    public @NotNull RecipeBookCategory recipeBookCategory() { return ModRecipeTypes.ALLOYING_CATEGORY.get(); }
}