package com.tumugi.client.gui;

import com.tumugi.menu.ItemDuplicatorMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ItemDuplicatorScreen extends AbstractContainerScreen<ItemDuplicatorMenu> {

    public ItemDuplicatorScreen(ItemDuplicatorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 184);
        this.titleLabelX = 10;
        this.titleLabelY = 8;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();

        int buttonY = this.topPos + 62;
        int x1 = this.leftPos + 10;
        int w1 = 44;
        int w2 = 60;
        int w3 = 44;
        int gap = 4;

        this.addRenderableWidget(Button.builder(
                Component.translatable("hypertweaks.duplicator.btn.one"),
                btn -> clickServerButton(ItemDuplicatorMenu.BUTTON_DUP_ONE)
        ).bounds(x1, buttonY, w1, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("hypertweaks.duplicator.btn.stack"),
                btn -> clickServerButton(ItemDuplicatorMenu.BUTTON_DUP_STACK)
        ).bounds(x1 + w1 + gap, buttonY, w2, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("hypertweaks.duplicator.btn.fill"),
                btn -> clickServerButton(ItemDuplicatorMenu.BUTTON_DUP_FILL)
        ).bounds(x1 + w1 + gap + w2 + gap, buttonY, w3, 20).build());
    }

    private void clickServerButton(int buttonId) {
        if (this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        graphics.fill(0, 0, this.width, this.height, 0x88080A10);

        int x = this.leftPos;
        int y = this.topPos;

        // Main panel
        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xF0151824);
        graphics.outline(x, y, this.imageWidth, this.imageHeight, 0xFF313A54);

        // Header bar
        graphics.fill(x + 1, y + 1, x + this.imageWidth - 1, y + 22, 0xFF1D2234);
        graphics.fill(x + 1, y + 22, x + this.imageWidth - 1, y + 23, 0xFF2E3752);

        // Template slot frame (cyan accent)
        drawSlotBox(graphics, x + 43, y + 31, 0xFF34A8C7);
        // Output infinite slot frame (emerald accent)
        drawSlotBox(graphics, x + 115, y + 31, 0xFF38D39F);

        // Center arrow
        graphics.centeredText(this.font, ">>>", x + 88, y + 36, 0xFF7CE8FF);

        // Player inventory slots (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 101 + row * 18, 0xFF2B3247);
            }
        }
        // Hotbar slots (1x9)
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 159, 0xFF2B3247);
        }
    }

    private static void drawSlotBox(GuiGraphicsExtractor graphics, int x, int y, int borderColor) {
        graphics.fill(x, y, x + 18, y + 18, 0xFF0E111A);
        graphics.outline(x, y, 18, 18, borderColor);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFFF2F5FF, false);
        graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFFB5BED4, false);
    }
}
