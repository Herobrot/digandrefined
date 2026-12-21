package com.herobrot.digandrefined.registry;

import com.herobrot.digandrefined.DigandRefined;
import com.herobrot.digandrefined.block.ForgeMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, DigandRefined.MODID);

    public static final DeferredHolder<MenuType<?>, @NotNull MenuType<@NotNull ForgeMenu>> FORGE =
            MENUS.register("forge", () -> new MenuType<>(ForgeMenu::new, FeatureFlags.VANILLA_SET));
}