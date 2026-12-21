package com.herobrot.digandrefined.block;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;

import java.util.function.BooleanSupplier;

public class ForgeResultSlot extends Slot {
    private final Player player;
    private int removeCount;
    private final int containerSlot;
    private final BooleanSupplier available;

    public ForgeResultSlot(Player player, Container container, int slot, int x, int y) {
        this(player, container, slot, x, y, () -> true);
    }

    public ForgeResultSlot(Player player, Container container, int slot, int x, int y, BooleanSupplier available) {
        super(container, slot, x, y, Slot.Section.RESULT);
        this.player = player;
        this.containerSlot = slot;
        this.available = available;
    }

    @Override
    public boolean mayPickup(@NotNull Player player) { return available.getAsBoolean(); }

    @Override
    public boolean isActive() { return available.getAsBoolean(); }

    @Override
    public boolean mayPlace(@NotNull ItemStack itemStack) { return false; }

    @Override
    public Component getNarrationName() { return Component.translatable("narration.slot.name.result"); }

    @Override
    public @NotNull ItemStack remove(int amount) {
        if (this.hasItem()) this.removeCount += Math.min(amount, this.getItem().getCount());
        return super.remove(amount);
    }

    @Override
    public void onTake(@NotNull Player player, @NotNull ItemStack carried) {
        this.checkTakeAchievements(carried);
        super.onTake(player, carried);
    }

    @Override
    protected void onQuickCraft(@NotNull ItemStack picked, int count) {
        this.removeCount += count;
        this.checkTakeAchievements(picked);
    }

    @Override
    protected void checkTakeAchievements(ItemStack carried) {
        carried.onCraftedBy(this.player, this.removeCount);
        if (this.player instanceof ServerPlayer serverPlayer && this.container instanceof ForgeBlockEntity forge)
            forge.awardUsedRecipesAndPopExperience(serverPlayer, containerSlot);

        if (this.removeCount != 0) EventHooks.firePlayerSmeltedEvent(this.player, carried, this.removeCount);
        this.removeCount = 0;
    }
}