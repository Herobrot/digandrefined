package com.herobrot.digandrefined;

import com.herobrot.digandrefined.datagen.DataGenerators;
import com.herobrot.digandrefined.registry.*;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(DigandRefined.MODID)
public class DigandRefined {
    public static final String MODID = "digandrefined";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DigandRefined(IEventBus modEventBus, ModContainer modContainer) {
        ModItems.ITEMS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModRecipeTypes.TYPES.register(modEventBus);
        ModRecipeTypes.SERIALIZERS.register(modEventBus);
        ModRecipeTypes.CATEGORIES.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);
        ModLootFunctions.FUNCTIONS.register(modEventBus);
        modEventBus.addListener(ModRecipePropertySets::register);
        modEventBus.addListener(DataGenerators::gatherClientData);
        modEventBus.addListener(DataGenerators::gatherServerData);
        modEventBus.addListener(DataGenerators::gatherRegistries);
        modEventBus.addListener(ModCapabilities::register);
    }

    public static Identifier from(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
