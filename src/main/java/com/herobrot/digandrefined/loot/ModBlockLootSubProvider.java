package com.herobrot.digandrefined.loot;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.herobrot.digandrefined.item.PickMaterial;
import com.herobrot.digandrefined.registry.ModItems;

import net.minecraft.core.Holder;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import org.jetbrains.annotations.NotNull;

public class ModBlockLootSubProvider extends BlockLootSubProvider {
    private static final PickMaterial[] FROM_IRON = {
            PickMaterial.IRON, PickMaterial.DIAMOND, PickMaterial.NETHERITE
    };

    private static final PickMaterial[] FROM_STONE = {
            PickMaterial.STONE, PickMaterial.COPPER, PickMaterial.IRON,
            PickMaterial.DIAMOND, PickMaterial.NETHERITE
    };

    public ModBlockLootSubProvider(LootTableSubProvider.Context output) {
        super(Set.of(), FeatureFlags.VANILLA_SET, output);
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {
        return List.of(
                Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE,
                Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE,
                Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE,
                Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE,
                Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE);
    }

    @Override
    protected void generate() {
        for (Block ore : List.of(Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE))
            add(ore, gradedOre(ore, Items.RAW_IRON, ModItems.IMPURE_RAW_IRON, ModItems.PURE_RAW_IRON,
                    Optional.of(ContextIntProviders.between(1, 3)), false, false, FROM_STONE));
        for (Block ore : List.of(Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE))
            add(ore, gradedOre(ore, Items.RAW_COPPER, ModItems.ROUGH_COPPER, ModItems.PURE_RAW_COPPER,
                    Optional.empty(), false, true, FROM_STONE));
        for (Block ore : List.of(Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE))
            add(ore, gradedOre(ore, Items.RAW_GOLD, ModItems.IMPURE_RAW_GOLD, ModItems.PURE_RAW_GOLD,
                    Optional.of(ContextIntProviders.between(1,3)), false, false, FROM_IRON));
        for (Block ore : List.of(Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE))
            add(ore, gradedOre(ore, Items.COAL, ModItems.IMPURE_COAL, ModItems.PURE_COAL,
                    Optional.of(ContextIntProviders.between(1, 2)), false, false, PickMaterial.values()));
        for (Block ore : List.of(Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE))
            add(ore, gradedOre(ore, Items.DIAMOND, ModItems.IMPURE_DIAMOND, ModItems.PURE_DIAMOND,
                    Optional.empty(), true, false, FROM_IRON));
    }

    @SuppressWarnings({"rawtypes", "unchecked", "OptionalUsedAsFieldOrParameterType"})
    private LootTable.Builder gradedOre(Block ore, Item normal, Holder<Item> impure, Holder<Item> pure,
                                        Optional<Holder<ContextIntProvider>> impureCount, boolean noPureWithImpurePick,
                                        boolean vanillaCount, PickMaterial... rows) {
        UniformContainerBase.Builder entry = LootItem.lootTableItem(normal);
        entry = (UniformContainerBase.Builder) entry.apply(GradedDropFunction.builder(
                impure, pure, impureCount, PickWeights.table(noPureWithImpurePick, rows)));

        if (vanillaCount) entry = (UniformContainerBase.Builder) entry.apply(
                SetItemCountFunction.setCount(ContextIntProviders.between(2, 5)));

        entry = (UniformContainerBase.Builder) entry.apply(
                ApplyBonusCount.addOreBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE)));

        return createSilkTouchDispatchTable(
                ore, (LootPoolEntryContainer.Builder) applyExplosionDecay(ore, entry));
    }
}