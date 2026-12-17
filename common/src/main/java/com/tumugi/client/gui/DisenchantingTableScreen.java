package com.tumugi.client.gui;

import com.tumugi.menu.DisenchantingTableMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class DisenchantingTableScreen extends AbstractContainerScreen<DisenchantingTableMenu> {

    private Button modeButton;

    public DisenchantingTableScreen(DisenchantingTableMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 192;
        this.titleLabelX = 10;
        this.titleLabelY = 8;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        this.modeButton = Button.builder(
                getModeLabel(),
                btn -> clickServerButton(DisenchantingTableMenu.BUTTON_TOGGLE_MODE)
        ).bounds(this.leftPos + 28, this.topPos + 64, 120, 20).build();
        this.addRenderableWidget(this.modeButton);
    }

    private Component getModeLabel() {
        return Component.translatable(
                this.menu.isExtractAllMode()
                        ? "hypertweaks.disenchanting_table.mode.all"
                        : "hypertweaks.disenchanting_table.mode.one"
        );
    }

    private void clickServerButton(int buttonId) {
        if (this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
        }
    }

    @Override
    public void containerTick() {
        super.containerTick();
        if (this.modeButton != null) {
            this.modeButton.setMessage(getModeLabel());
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

        // Item slot (violet accent)
        drawSlotBox(graphics, x + 33, y + 35, 0xFFA45EE5);
        // Book slot (blue accent)
        drawSlotBox(graphics, x + 67, y + 35, 0xFF4A90E2);
        // Output slot (bright magenta/violet accent)
        drawSlotBox(graphics, x + 127, y + 35, 0xFFC77DFF);

        graphics.drawCenteredString(this.font, "+", x + 59, y + 40, 0xFFB5BED4);
        graphics.drawCenteredString(this.font, ">>>", x + 105, y + 40, 0xFFD29BFF);

        if (this.menu.getStatusCode() == DisenchantingTableMenu.STATUS_CURSE_BLOCKED) {
            graphics.drawCenteredString(
                    this.font,
                    Component.translatable("hypertweaks.disenchanting_table.curse_blocked"),
                    x + this.imageWidth / 2,
                    y + 88,
                    0xFFE74C3C
            );
        } else if (this.menu.getStatusCode() == DisenchantingTableMenu.STATUS_READY && this.menu.getPreviewMinXp() > 0) {
            graphics.drawCenteredString(
                    this.font,
                    Component.translatable(
                            "hypertweaks.disenchanting_table.xp_refund",
                            this.menu.getPreviewMinXp(),
                            this.menu.getPreviewMaxXp()
                    ),
                    x + this.imageWidth / 2,
                    y + 88,
                    0xFF6CF2B8
            );
        }

        // Player inventory slots (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 109 + row * 18, 0xFF2B3247);
            }
        }
        // Hotbar slots (1x9)
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 167, 0xFF2B3247);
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
