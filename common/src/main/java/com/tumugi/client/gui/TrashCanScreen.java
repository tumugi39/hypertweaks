package com.tumugi.client.gui;

import com.tumugi.menu.TrashCanMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class TrashCanScreen extends AbstractContainerScreen<TrashCanMenu> {

    public TrashCanScreen(TrashCanMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 198;
        this.titleLabelX = 10;
        this.titleLabelY = 8;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();

        this.addRenderableWidget(Button.builder(
                Component.translatable("hypertweaks.trash_can.btn.clear"),
                btn -> clickServerButton(TrashCanMenu.BUTTON_CLEAR_ALL)
        ).bounds(this.leftPos + 104, this.topPos + 85, 64, 18).build());
    }

    private void clickServerButton(int buttonId) {
        if (this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x88080A10);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        // Main panel
        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xF0151824);
        graphics.renderOutline(x, y, this.imageWidth, this.imageHeight, 0xFF313A54);

        // Header bar
        graphics.fill(x + 1, y + 1, x + this.imageWidth - 1, y + 22, 0xFF1D2234);
        graphics.fill(x + 1, y + 22, x + this.imageWidth - 1, y + 23, 0xFF2E3752);

        // Trash slots (3x9, crimson accent)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 27 + row * 18, 0xFFD9534F);
            }
        }

        // Hint text next to Clear button
        graphics.drawString(
                this.font,
                Component.translatable("hypertweaks.trash_can.hint"),
                x + 10,
                y + 90,
                0xFFE68A7E,
                false
        );

        // Player inventory slots (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 115 + row * 18, 0xFF2B3247);
            }
        }
        // Hotbar slots (1x9)
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 173, 0xFF2B3247);
        }
    }

    private static void drawSlotBox(GuiGraphics graphics, int x, int y, int borderColor) {
        graphics.fill(x, y, x + 18, y + 18, 0xFF0E111A);
        graphics.renderOutline(x, y, 18, 18, borderColor);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFFF2F5FF, false);
        graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFFB5BED4, false);
    }
}
