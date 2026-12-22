package com.herobrot.digandrefined.item;

import com.herobrot.digandrefined.DigandRefined;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum PickMaterial {
    WOODEN("wooden", Items.WOODEN_PICKAXE, 0, false),
    STONE("stone", Items.STONE_PICKAXE, 1, false),
    COPPER("copper", Items.COPPER_PICKAXE, 1, true),
    GOLD("gold", Items.GOLDEN_PICKAXE, 0, true),
    IRON("iron", Items.IRON_PICKAXE, 2, true),
    DIAMOND("diamond", Items.DIAMOND_PICKAXE, 3, true),
    NETHERITE("netherite", Items.NETHERITE_PICKAXE, 4, false),;

    private final String id;
    private final int level;
    private final boolean graded;
    private final TagKey<Item> tag;
    private final ResourceKey<Item> vanillaPickaxeKey;

    PickMaterial(String id, Item vanillaPickaxe, int level, boolean graded) {
        this.id = id;
        this.level = level;
        this.graded = graded;
        this.tag = TagKey.create(Registries.ITEM, DigandRefined.from("pickaxe_material/" + id));
        this.vanillaPickaxeKey = BuiltInRegistries.ITEM.getResourceKey(vanillaPickaxe).orElseThrow();
    }

    public String id() { return id; }

    public int level() { return level; }

    public boolean graded() { return graded; }

    public boolean hasPureTier() { return graded && this != COPPER; }

    public String impureKey() { return this == COPPER ? "rough" : "impure"; }

    public String pureKey() { return this == NETHERITE ? "refined" : "pure"; }

    public TagKey<Item> tag() { return tag; }

    public ResourceKey<Item> vanillaPickaxeKey() { return vanillaPickaxeKey; }
}
