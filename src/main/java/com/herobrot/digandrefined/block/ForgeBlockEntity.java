package com.herobrot.digandrefined.block;

import com.herobrot.digandrefined.registry.ModBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class ForgeBlockEntity extends AbstractFurnaceBlockEntity {
    public static final int SLOT_COUNT = 8;
    private static final Component DEFAULT_NAME = Component.translatable("container.digandrefined.forge");

    public ForgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FORGE.get(), pos, state, RecipeType.BLASTING);
        this.items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    }

    @Override
    protected @NotNull Component getDefaultName() {
        return DEFAULT_NAME;
    }

    @Override
    protected @NotNull AbstractContainerMenu createMenu(int containerId, @NotNull Inventory inventory) {
        return null;
    }
}