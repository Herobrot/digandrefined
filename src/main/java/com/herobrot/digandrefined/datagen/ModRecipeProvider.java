package com.herobrot.digandrefined.datagen;

import com.herobrot.digandrefined.DigandRefined;
import com.herobrot.digandrefined.item.*;
import com.herobrot.digandrefined.recipe.RecyclingRecipe;
import com.herobrot.digandrefined.recipe.ScrapSmeltingRecipe;
import com.herobrot.digandrefined.registry.ModItems;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.*;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ModRecipeProvider extends RecipeProvider {
    private static final float IMPURE_XP = 0.75f;
    private static final float PURE_XP = 1.5f;
    private static final int SMELTING_TIME = 200;
    private static final int[] TOOL_INGOTS = {2, 2, 1, 1, 1, 1}; // pico | hacha | pala | azada | espada lanza
    private static final boolean[] TOOL_DEGRADES = {false, false, true, false, false, true}; // lo de arriba
    private static final int[] ARMOR_INGOTS = {3, 5, 4, 2}; // casco | pechera | grebas | botas

    private static final Map<GradedMetal, Item[]> VANILLA_TOOLS = new EnumMap<>(GradedMetal.class);
    private static final Map<GradedMetal, Item[]> VANILLA_ARMOR = new EnumMap<>(GradedMetal.class);

    private record AlloyMetal(String name, ItemLike impureRaw, ItemLike normalRaw, ItemLike pureRaw,
                              ItemLike normalIngot, ItemLike pureIngot, float baseXp) {}

    public ModRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput, DigandRefined.MODID);
    }

    @Override
    protected void buildRecipes() {
        cook(ModItems.IMPURE_RAW_IRON, ModItems.IMPURE_IRON_INGOT, 0.7f * IMPURE_XP);
        cook(ModItems.PURE_RAW_IRON, ModItems.PURE_IRON_INGOT, 0.7f * PURE_XP);

        cook(ModItems.ROUGH_COPPER, ModItems.ROUGH_COPPER_INGOT, 0.7f * IMPURE_XP);
        cook(ModItems.PURE_RAW_COPPER, ModItems.PURE_COPPER_INGOT, 0.7f * PURE_XP);

        cook(ModItems.IMPURE_RAW_GOLD, ModItems.IMPURE_GOLD_INGOT, IMPURE_XP);
        cook(ModItems.PURE_RAW_GOLD, ModItems.PURE_GOLD_INGOT, PURE_XP);

        for (GradedMetal metal : GradedMetal.values()) {
            if (!metal.craftable()) continue;
            for (Grade grade : metal.grades()) {
                TagKey<Item> material = metal.repairTag(grade);
                toolSet(material, ModItems.tools(metal, grade));
                armorSet(material, ModItems.armor(metal, grade));
            }
        }
        
        recyclingRecipes();
        scrapSmelting();
        alloyingRecipes();
        netheriteRecipes();
    }

    private void cook(ItemLike raw, ItemLike ingot, float xp) {
        String name = getItemName(ingot);

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(raw), RecipeCategory.MISC, CookingBookCategory.MISC,
                        ingot, xp, SMELTING_TIME)
                .unlockedBy(getHasName(raw), has(raw))
                .save(output, name + "_from_smelting");

        SimpleCookingRecipeBuilder.blasting(Ingredient.of(raw), RecipeCategory.MISC, CookingBookCategory.MISC,
                        ingot, xp, SMELTING_TIME)
                .unlockedBy(getHasName(raw), has(raw))
                .save(output, name + "_from_blasting");
    }

    private void toolSet(TagKey<Item> material, ToolSet set) {
        shapedGear(RecipeCategory.TOOLS, set.pickaxe(), material, "MMM", " # ", " # ");
        shapedGear(RecipeCategory.TOOLS, set.axe(), material, "MM", "M#", " #");
        shapedGear(RecipeCategory.TOOLS, set.shovel(), material, "M", "#", "#");
        shapedGear(RecipeCategory.TOOLS, set.hoe(), material, "MM", " #", " #");
        shapedGear(RecipeCategory.COMBAT, set.sword(), material, "M", "M", "#");
        shapedGear(RecipeCategory.COMBAT, set.spear(), material, "  M", " # ", "#  ");
    }

    private void armorSet(TagKey<Item> material, ArmorSet set) {
        shapedGear(RecipeCategory.COMBAT, set.helmet(), material, "MMM", "M M");
        shapedGear(RecipeCategory.COMBAT, set.chestplate(), material, "M M", "MMM", "MMM");
        shapedGear(RecipeCategory.COMBAT, set.leggings(), material, "MMM", "M M", "M M");
        shapedGear(RecipeCategory.COMBAT, set.boots(), material, "M M", "M M");
    }

    private void shapedGear(RecipeCategory category, ItemLike result, TagKey<Item> material, String... pattern) {
        ShapedRecipeBuilder builder = shaped(category, result).define('M', material);
        if (String.join("", pattern).contains("#")) builder.define('#', Items.STICK);
        for (String row : pattern) builder.pattern(row);
        builder.unlockedBy("has_material", has(material)).save(output);
    }

    private void recyclingRecipes() {
        for (GradedMetal metal : GradedMetal.values()) {
            if (!metal.recyclable()) continue;
            Item[] tools = VANILLA_TOOLS.get(metal);
            Item[] armor = VANILLA_ARMOR.get(metal);

            for (GearType type : GearType.values()) {
                int i = type.ordinal();
                recycle(tools[i], metal, 0, TOOL_INGOTS[i], TOOL_DEGRADES[i]);
                for (Grade grade : metal.grades())
                    recycle(type.item(ModItems.tools(metal, grade)), metal, level(grade), TOOL_INGOTS[i], TOOL_DEGRADES[i]);
            }

            for (ArmorPiece piece : ArmorPiece.values()) {
                int i = piece.ordinal();
                recycle(armor[i], metal, 0, ARMOR_INGOTS[i], false);
                for (Grade grade : metal.grades())
                    recycle(piece.item(ModItems.armor(metal, grade)), metal, level(grade), ARMOR_INGOTS[i], false);
            }
        }
    }

    private void scrapSmelting() {
        SimpleCookingRecipeBuilder.generic(Ingredient.of(Items.ANCIENT_DEBRIS), RecipeCategory.MISC,
                        CookingBookCategory.MISC, Items.NETHERITE_SCRAP, 2.0f, 200,
                        ScrapSmeltingRecipe::new)
                .unlockedBy(getHasName(Items.ANCIENT_DEBRIS), has(Items.ANCIENT_DEBRIS))
                .save(output, "netherite_scrap_smelting");
    }

    private void alloyingRecipes() {
        for (AlloyMetal m : List.of(
                new AlloyMetal("iron", ModItems.IMPURE_RAW_IRON, Items.RAW_IRON, ModItems.PURE_RAW_IRON,
                        Items.IRON_INGOT, ModItems.PURE_IRON_INGOT, 0.7f),
                new AlloyMetal("copper", ModItems.ROUGH_COPPER, Items.RAW_COPPER, ModItems.PURE_RAW_COPPER,
                        Items.COPPER_INGOT, ModItems.PURE_COPPER_INGOT, 0.7f),
                new AlloyMetal("gold", ModItems.IMPURE_RAW_GOLD, Items.RAW_GOLD, ModItems.PURE_RAW_GOLD,
                        Items.GOLD_INGOT, ModItems.PURE_GOLD_INGOT, 1.0f))) {

            DigandRefinedRecipeBuilder.alloying(m.normalIngot(), 1, 3 * m.baseXp() * IMPURE_XP * IMPURE_XP, 300)
                    .requires(m.impureRaw(), 3)
                    .save(output, m.name() + "_alloy_3_impure");

            DigandRefinedRecipeBuilder.alloying(m.pureIngot(), 1, 2 * m.baseXp(), 250)
                    .requires(m.normalRaw(), 2)
                    .save(output, m.name() + "_alloy_2_normal");

            DigandRefinedRecipeBuilder.alloying(m.pureIngot(), 2, m.baseXp() * PURE_XP + 2 * m.baseXp(), 225)
                    .requires(m.pureRaw(), 1)
                    .requires(m.normalRaw(), 2)
                    .save(output, m.name() + "_alloy_pure_2_normal");
        }
    }

    private void netheriteRecipes() {
        shapeless(RecipeCategory.MISC, ModItems.REFINED_NETHERITE_INGOT)
                .requires(ModItems.PURE_NETHERITE_SCRAP, 4)
                .requires(ModItems.PURE_GOLD_INGOT, 4)
                .group("refined_netherite_ingot")
                .unlockedBy("has_pure_netherite_scrap", hasItem(ModItems.PURE_NETHERITE_SCRAP))
                .save(output);

        for (GearType type : GearType.values())
            refinedUpgrade(type.item(ModItems.tools(GradedMetal.DIAMOND, Grade.PURE)),
                    type.item(ModItems.tools(GradedMetal.NETHERITE, Grade.PURE)),
                    type == GearType.SWORD || type == GearType.SPEAR ? RecipeCategory.COMBAT : RecipeCategory.TOOLS);
        for (ArmorPiece piece : ArmorPiece.values())
            refinedUpgrade(piece.item(ModItems.armor(GradedMetal.DIAMOND, Grade.PURE)),
                    piece.item(ModItems.armor(GradedMetal.NETHERITE, Grade.PURE)), RecipeCategory.COMBAT);
    }

    private void refinedUpgrade(ItemLike base, ItemLike result, RecipeCategory category) {
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                        Ingredient.of(base), ingredientOf(ModItems.REFINED_NETHERITE_INGOT), category, result.asItem())
                .unlocks("has_refined_netherite_ingot", hasItem(ModItems.REFINED_NETHERITE_INGOT))
                .save(output, ResourceKey.create(Registries.RECIPE, DigandRefined.from(getItemName(result) + "_smithing")));
    }

    private Criterion<InventoryChangeTrigger.@NotNull TriggerInstance> hasItem(ItemLike item) { return has(item); }

    private static Ingredient ingredientOf(ItemLike item) { return Ingredient.of(item); }

    private static int level(Grade grade) { return grade == Grade.IMPURE ? -1 : 1; }

    private void recycle(ItemLike piece, GradedMetal metal, int level, int count, boolean degrades) {
        int out = level;
        if (degrades) {
            out += metal == GradedMetal.COPPER ? 1 : -1;
            if (out < -1 || out > 1) return;
        }
        ItemLike ingot = ingot(metal, out);
        SimpleCookingRecipeBuilder.generic(Ingredient.of(piece), RecipeCategory.MISC, CookingBookCategory.MISC,
                        new ItemStackTemplate(ingot.asItem(), count), 0.0f, SMELTING_TIME, RecyclingRecipe::new)
                .unlockedBy(getHasName(piece), has(piece))
                .save(output, getItemName(piece) + "_recycling");
    }

    private static ItemLike ingot(GradedMetal metal, int level) {
        return switch (metal) {
            case IRON -> pick(level, ModItems.IMPURE_IRON_INGOT, Items.IRON_INGOT, ModItems.PURE_IRON_INGOT);
            case GOLD -> pick(level, ModItems.IMPURE_GOLD_INGOT, Items.GOLD_INGOT, ModItems.PURE_GOLD_INGOT);
            case DIAMOND -> pick(level, ModItems.IMPURE_DIAMOND, Items.DIAMOND, ModItems.PURE_DIAMOND);
            case COPPER -> pick(level, ModItems.ROUGH_COPPER_INGOT, Items.COPPER_INGOT, ModItems.PURE_COPPER_INGOT);
            case NETHERITE -> throw new IllegalArgumentException("La netherita no se recicla");
        };
    }

    private static ItemLike pick(int level, ItemLike low, ItemLike mid, ItemLike high) {
        return level < 0 ? low : level > 0 ? high : mid;
    }

    static {
        VANILLA_TOOLS.put(GradedMetal.COPPER, new Item[]{Items.COPPER_PICKAXE, Items.COPPER_AXE,
                Items.COPPER_SHOVEL, Items.COPPER_HOE, Items.COPPER_SWORD, Items.COPPER_SPEAR});
        VANILLA_TOOLS.put(GradedMetal.IRON, new Item[]{Items.IRON_PICKAXE, Items.IRON_AXE,
                Items.IRON_SHOVEL, Items.IRON_HOE, Items.IRON_SWORD, Items.IRON_SPEAR});
        VANILLA_TOOLS.put(GradedMetal.GOLD, new Item[]{Items.GOLDEN_PICKAXE, Items.GOLDEN_AXE,
                Items.GOLDEN_SHOVEL, Items.GOLDEN_HOE, Items.GOLDEN_SWORD, Items.GOLDEN_SPEAR});
        VANILLA_TOOLS.put(GradedMetal.DIAMOND, new Item[]{Items.DIAMOND_PICKAXE, Items.DIAMOND_AXE,
                Items.DIAMOND_SHOVEL, Items.DIAMOND_HOE, Items.DIAMOND_SWORD, Items.DIAMOND_SPEAR});

        VANILLA_ARMOR.put(GradedMetal.COPPER, new Item[]{Items.COPPER_HELMET, Items.COPPER_CHESTPLATE,
                Items.COPPER_LEGGINGS, Items.COPPER_BOOTS});
        VANILLA_ARMOR.put(GradedMetal.IRON, new Item[]{Items.IRON_HELMET, Items.IRON_CHESTPLATE,
                Items.IRON_LEGGINGS, Items.IRON_BOOTS});
        VANILLA_ARMOR.put(GradedMetal.GOLD, new Item[]{Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE,
                Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS});
        VANILLA_ARMOR.put(GradedMetal.DIAMOND, new Item[]{Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE,
                Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS});
    }
}