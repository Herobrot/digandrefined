package com.herobrot.digandrefined;

import com.herobrot.digandrefined.client.ModClientScreens;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(value = DigandRefined.MODID, dist = Dist.CLIENT)
public class DigandRefinedClient {
    public DigandRefinedClient(IEventBus modEventBus) { ModClientScreens.register(modEventBus); }
}