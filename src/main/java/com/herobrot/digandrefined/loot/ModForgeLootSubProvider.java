package com.herobrot.digandrefined.loot;

import java.util.List;
import java.util.Set;

import com.herobrot.digandrefined.registry.ModBlocks;

import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public class ModForgeLootSubProvider extends BlockLootSubProvider {
    public ModForgeLootSubProvider(LootTableSubProvider.Context output) {
        super(Set.of(), FeatureFlags.VANILLA_SET, output);
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() { return List.of(ModBlocks.FORGE.get()); }

    @Override
    protected void generate() { add(ModBlocks.FORGE.get(), this::createNameableBlockEntityTable); }
}