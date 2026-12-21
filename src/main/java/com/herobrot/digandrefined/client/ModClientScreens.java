package com.herobrot.digandrefined.client;

import com.herobrot.digandrefined.DigandRefined;
import com.herobrot.digandrefined.registry.ModMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

public class ModClientScreens {
    public static final DependentDeferredRegister.MenuScreen MENU_SCREENS =
            DependentDeferredRegister.createMenuScreens(DigandRefined.MODID);

    public static void register(IEventBus modEventBus) {
        MENU_SCREENS.registerScreen(ModMenus.FORGE, ForgeScreen::new);
        MENU_SCREENS.register(modEventBus);
    }
}