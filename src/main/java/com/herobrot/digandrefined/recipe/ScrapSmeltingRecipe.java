package com.herobrot.digandrefined.recipe;

import java.util.List;

import com.herobrot.digandrefined.registry.ModItems;
import com.herobrot.digandrefined.registry.ModRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import org.jetbrains.annotations.NotNull;

public class ScrapSmeltingRecipe extends AbstractCookingRecipe {
    public static final List<Float> DEFAULT_PURE_CHANCES = List.of(0.5f, 0.7f, 0.9f); // carbón | carbon y puro | puro
    private final ItemStackTemplate pureResult;
    private final List<Float> pureChances;

    public static final MapCodec<ScrapSmeltingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(o -> o.commonInfo),
            AbstractCookingRecipe.CookingBookInfo.MAP_CODEC.forGetter(o -> o.bookInfo),
            Ingredient.CODEC.fieldOf("ingredient").forGetter(SingleItemRecipe::input),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(o -> o.result()),
            Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(AbstractCookingRecipe::experience),
            Codec.INT.fieldOf("cookingtime").forGetter(AbstractCookingRecipe::cookingTime),
            ItemStackTemplate.CODEC.fieldOf("pure_result").forGetter(o -> o.pureResult),
            Codec.floatRange(0.0F, 1.0F).listOf(3, 3).optionalFieldOf("pure_chances", DEFAULT_PURE_CHANCES)
                    .forGetter(o -> o.pureChances)
    ).apply(i, ScrapSmeltingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ScrapSmeltingRecipe> STREAM_CODEC = cookingStreamCodec(ScrapSmeltingRecipe::new);

    public ScrapSmeltingRecipe(Recipe.CommonInfo commonInfo, AbstractCookingRecipe.CookingBookInfo bookInfo, Ingredient ingredient, ItemStackTemplate result, float experience, int cookingTime) {
        this(commonInfo, bookInfo, ingredient, result, experience, cookingTime, new ItemStackTemplate(ModItems.PURE_NETHERITE_SCRAP.get()), DEFAULT_PURE_CHANCES);
    }

    public ScrapSmeltingRecipe(Recipe.CommonInfo commonInfo, AbstractCookingRecipe.CookingBookInfo bookInfo, Ingredient ingredient, ItemStackTemplate result, float experience, int cookingTime, ItemStackTemplate pureResult, List<Float> pureChances) {
        super(commonInfo, bookInfo, ingredient, result, experience, cookingTime);
        this.pureResult = pureResult;
        this.pureChances = pureChances;
    }

    public ItemStack pureResultStack() { return pureResult.create(); }

    public ItemStack roll(RandomSource random, int pureCoals) {
        float chance = pureChances.get(Math.clamp(pureCoals, 0, 2));
        return (random.nextFloat() < chance ? pureResult : result()).create();
    }

    @Override
    protected @NotNull Item furnaceIcon() { return ModItems.FORGE.get(); }

    @Override
    public @NotNull RecipeSerializer<@NotNull ScrapSmeltingRecipe> getSerializer() {
        return ModRecipeTypes.SCRAP_SERIALIZER.get();
    }

    @Override
    public @NotNull RecipeType<@NotNull ScrapSmeltingRecipe> getType() { return ModRecipeTypes.SCRAP_TYPE.get(); }

    @Override
    public @NotNull RecipeBookCategory recipeBookCategory() { return ModRecipeTypes.SCRAP_CATEGORY.get(); }
}