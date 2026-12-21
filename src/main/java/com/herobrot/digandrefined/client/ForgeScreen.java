package com.herobrot.digandrefined.client;

import com.herobrot.digandrefined.DigandRefined;
import com.herobrot.digandrefined.block.ForgeMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ForgeScreen extends AbstractContainerScreen<@NotNull ForgeMenu> {
    private static final Identifier BURN_PROGRESS = Identifier.withDefaultNamespace("container/blast_furnace/burn_progress");
    private static final Identifier TEXTURE = DigandRefined.from("textures/gui/container/forge_ui.png");
    private static final Identifier DISABLED_INPUT_SLOT = DigandRefined.from("container/forge/disabled_slot");
    private static final Identifier DISABLED_OUTPUT_SLOT = DigandRefined.from("container/forge/big_disabled_slot");
    private static final int[] LOCKABLE_INPUT_SLOTS = {3, 4};
    private static final int[] LOCKABLE_OUTPUT_SLOTS = {6, 7};

    public ForgeScreen(ForgeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    protected @Nullable SlotWidget getHoveredSlot() {
        SlotWidget widget = super.getHoveredSlot();
        return widget != null && widget.slot().isActive() ? widget : null;
    }

    @Override
    public void extractBackground(@NotNull GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, leftPos, topPos, 0.0F, 0.0F,
                imageWidth, imageHeight, 256, 256);

        int arrowWidth = Mth.ceil(menu.getBurnProgress() * 24.0F);

        graphics.blitSprite(GuiPipeline.TEXTURED, BURN_PROGRESS, 24, 16,
                0, 0, leftPos + 79, topPos + 35, arrowWidth, 16);

        if (!menu.isUnlocked()) {
            drawingLockedSlots(graphics, DISABLED_INPUT_SLOT, LOCKABLE_INPUT_SLOTS,
                    18, 18, -1 ,-1);
            drawingLockedSlots(graphics, DISABLED_OUTPUT_SLOT, LOCKABLE_OUTPUT_SLOTS,
                    20, 20, -2, -2);
        }
    }

    private void drawingLockedSlots(@NotNull GuiGraphicsExtractor graphics, Identifier sprite,
                                    int[] slots, int width, int height, int offsetX, int offsetY) {
        for (int index : slots) {
            Slot slot = menu.getSlot(index);
            graphics.blitSprite(GuiPipeline.TEXTURED, sprite,
                    leftPos + (slot.x + offsetX), topPos + (slot.y + offsetY),
                    width, height);
        }
    }
}