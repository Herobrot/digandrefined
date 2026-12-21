package com.herobrot.digandrefined.block;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

import com.herobrot.digandrefined.registry.ModMenus;
import com.herobrot.digandrefined.registry.ModRecipePropertySets;
import com.herobrot.digandrefined.registry.ModTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipePropertySet;
import org.jetbrains.annotations.NotNull;

public class ForgeMenu extends AbstractContainerMenu {
    private static final int INV_START = ForgeBlockEntity.SLOT_COUNT;
    private static final int HOTBAR_START = INV_START + 27;
    private static final int HOTBAR_END = HOTBAR_START + 9;

    private final Container container;
    private final ContainerData data;
    private final RecipePropertySet acceptedInputs;
    private static final int[] RETURN_ON_CLOSE = {3, 4, 6, 7}; // las dos entradas y salidas parejas y sIX SEVENN1!!!

    public ForgeMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(ForgeBlockEntity.SLOT_COUNT),
                new SimpleContainerData(ForgeBlockEntity.DATA_COUNT));
    }

    @SuppressWarnings("resource")
    public ForgeMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(ModMenus.FORGE.get(), containerId);
        checkContainerSize(container, ForgeBlockEntity.SLOT_COUNT);
        checkContainerDataCount(data, ForgeBlockEntity.DATA_COUNT);
        this.container = container;
        this.data = data;
        this.acceptedInputs = inventory.player.level().recipeAccess().propertySet(ModRecipePropertySets.FORGE_INPUT);

        addSlot(new ForgeSlot(container, 0, 34, 6, Slot.Section.INPUT,
                stack -> isUnlocked() ? unlockedInputOk(stack) : canSmelt(stack)));
        addSlot(new ForgeSlot(container, 1, 20, 52, Slot.Section.FUEL, ForgeBlockEntity::isFuelA));
        addSlot(new ForgeResultSlot(inventory.player, container, 2, 129, 18));
        addSlot(new ForgeSlot(container, 3, 10, 25, Slot.Section.INPUT, this::canSmeltUnlocked, this::isUnlocked));
        addSlot(new ForgeSlot(container, 4, 58, 25, Slot.Section.INPUT, this::canSmeltUnlocked, this::isUnlocked));
        addSlot(new ForgeSlot(container, 5, 48, 52, Slot.Section.FUEL, ForgeBlockEntity::isFuelB));
        addSlot(new ForgeResultSlot(inventory.player, container, 6, 110, 51, this::isUnlocked));
        addSlot(new ForgeResultSlot(inventory.player, container, 7, 148, 51, this::isUnlocked));
        addStandardInventorySlots(inventory, 8, 84);
        addDataSlots(data);
    }

    public boolean isUnlocked() { return data.get(ForgeBlockEntity.DATA_UNLOCKED) == 1; }

    public int toggleMode() { return data.get(ForgeBlockEntity.DATA_TOGGLE); }

    private boolean canSmelt(ItemStack stack) { return acceptedInputs.test(stack); }

    private static boolean isAlloyInput(ItemStack stack) { return stack.is(ModTags.FORGE_ALLOY_INPUTS); }

    private boolean canSmeltUnlocked(ItemStack stack) { return isUnlocked() && unlockedInputOk(stack); }

    private boolean unlockedInputOk(ItemStack stack) {
        return toggleMode() == ForgeBlockEntity.TOGGLE_ALLOY_ONLY ? isAlloyInput(stack) : canSmelt(stack);
    }

    public float getBurnProgress() {
        int current = data.get(ForgeBlockEntity.DATA_COOKING_PROGRESS);
        int total = data.get(ForgeBlockEntity.DATA_COOKING_TOTAL);
        return total != 0 && current != 0 ? Math.clamp((float) current / total, 0.0F, 1.0F) : 0.0F;
    }

    @Override
    public void removed(@NotNull Player player) {
        super.removed(player);
        if (!(player instanceof ServerPlayer serverPlayer) || isUnlocked()) return;
        for (int index : RETURN_ON_CLOSE) {
            ItemStack stack = container.removeItemNoUpdate(index);
            if (stack.isEmpty()) continue;
            if (container instanceof ForgeBlockEntity forge && (index == 6 || index == 7))
                forge.awardUsedRecipesAndPopExperience(serverPlayer, index);

            if (serverPlayer.isRemoved() || serverPlayer.hasDisconnected())
                serverPlayer.drop(stack, false, Prediction.SERVER_ONLY);
            else
                serverPlayer.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
        }
        container.setChanged();
    }

    @Override
    public boolean stillValid(@NotNull Player player) { return container.stillValid(player); }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int slotIndex) {
        ItemStack clicked = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot.hasItem()) {
            if (!slot.mayPickup(player)) return ItemStack.EMPTY;
            ItemStack stack = slot.getItem();
            clicked = stack.copy();
            if (slotIndex < INV_START) {
                if (!moveItemStackTo(stack, INV_START, HOTBAR_END, true)) return ItemStack.EMPTY;
                if (slot instanceof ForgeResultSlot) slot.onQuickCraft(stack, clicked);
            } else if (!moveToForge(stack)) {
                if (slotIndex < HOTBAR_START && (!moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false)))
                    return ItemStack.EMPTY;
                else if (!moveItemStackTo(stack, INV_START, HOTBAR_START, false))
                    return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();

            if (stack.getCount() == clicked.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, stack);
        }
        return clicked;
    }

    private boolean moveToForge(ItemStack stack) {
        if (canSmelt(stack))
            return moveItemStackTo(stack, 0, 1, false)
                    | moveItemStackTo(stack, 3, 5, false);
        if (ForgeBlockEntity.isFuelB(stack))
            return moveItemStackTo(stack, 1, 2, false)
                    | moveItemStackTo(stack, 5, 6, false);
        if (ForgeBlockEntity.isFuelA(stack))
            return moveItemStackTo(stack, 1, 2, false);

        return false;
    }

    private static final class ForgeSlot extends Slot {
        private final Predicate<ItemStack> rule;
        private final BooleanSupplier available;

        ForgeSlot(Container container, int slot, int x, int y, Slot.Section section, Predicate<ItemStack> rule) {
            this(container, slot, x, y, section, rule, () -> true);
        }

        ForgeSlot(Container container, int slot, int x, int y, Slot.Section section,
                  Predicate<ItemStack> rule, BooleanSupplier available) {
            super(container, slot, x, y, section);
            this.rule = rule;
            this.available = available;
        }

        @Override
        public boolean mayPlace(@NotNull ItemStack stack) { return rule.test(stack); }

        @Override
        public boolean mayPickup(@NotNull Player player) { return available.getAsBoolean(); }

        @Override
        public boolean isActive() { return available.getAsBoolean(); }

        @Override
        public int getMaxStackSize(@NotNull ItemStack stack) {
            return rule.test(stack) ? super.getMaxStackSize(stack) : 0;
        }
    }
}