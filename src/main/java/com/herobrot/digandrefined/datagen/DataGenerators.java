package com.herobrot.digandrefined.datagen;

import com.herobrot.digandrefined.loot.ModForgeLootSubProvider;
import com.herobrot.digandrefined.registry.ModContextIntProviders;
import com.herobrot.digandrefined.loot.ModBlockLootSubProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

public class DataGenerators {
    public static void gatherClientData(GatherDataEvent.Client event) {
        event.addProvider(output -> new ModLanguageProvider(output, "en_us"));
        event.addProvider(output -> new ModLanguageProvider(output, "es_es"));
        event.addProvider(ModModelProvider::new);
    }

    public static void gatherServerData(GatherDataEvent.Server event) {
        event.addProvider(ModItemTagsProvider::new);
        event.addProvider(ModBlockTagsProvider::new);
    }

    public static void gatherRegistries(GatherDataRegistryEntriesEvent event) {
        event.add(Registries.CONTEXT_INT_PROVIDER, ModContextIntProviders::bootstrap)
                .recipe(ModRecipeProvider::new);
        event.gatherFor("minecraft").lootTable(
                new LootTableProvider.SubProviderEntry(ModBlockLootSubProvider::new, LootContextParamSets.BLOCK));
        event.lootTable(
                new LootTableProvider.SubProviderEntry(ModForgeLootSubProvider::new, LootContextParamSets.BLOCK));
    }
}