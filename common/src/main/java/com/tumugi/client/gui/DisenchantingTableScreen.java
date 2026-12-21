package com.tumugi.client.gui;

import com.tumugi.menu.DisenchantingTableMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class DisenchantingTableScreen extends AbstractContainerScreen<DisenchantingTableMenu> {

    private static final int TARGET_BOX_X = 28;
    private static final int TARGET_BOX_Y = 84;
    private static final int TARGET_BOX_W = 120;
    private static final int TARGET_BOX_H = 20;

    private Button modeButton;
    private Button prevEnchantButton;
    private Button nextEnchantButton;

    public DisenchantingTableScreen(DisenchantingTableMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 218;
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
        ).bounds(this.leftPos + 28, this.topPos + 60, 120, 20).build();
        this.addRenderableWidget(this.modeButton);

        this.prevEnchantButton = Button.builder(
                Component.literal("<"),
                btn -> clickServerButton(DisenchantingTableMenu.BUTTON_PREV_ENCHANT)
        ).bounds(this.leftPos + 8, this.topPos + TARGET_BOX_Y, 18, TARGET_BOX_H).build();
        this.addRenderableWidget(this.prevEnchantButton);

        this.nextEnchantButton = Button.builder(
                Component.literal(">"),
                btn -> clickServerButton(DisenchantingTableMenu.BUTTON_NEXT_ENCHANT)
        ).bounds(this.leftPos + 150, this.topPos + TARGET_BOX_Y, 18, TARGET_BOX_H).build();
        this.addRenderableWidget(this.nextEnchantButton);

        updateButtons();
    }

    private Component getModeLabel() {
        return Component.translatable(
                this.menu.isExtractAllMode()
                        ? "hypertweaks.disenchanting_table.mode.all"
                        : "hypertweaks.disenchanting_table.mode.one"
        );
    }

    private void updateButtons() {
        if (this.modeButton != null) {
            this.modeButton.setMessage(getModeLabel());
        }
        boolean canCycle = !this.menu.isExtractAllMode() && this.menu.getRemovableEntriesForDisplay().size() > 1;
        if (this.prevEnchantButton != null) {
            this.prevEnchantButton.active = canCycle;
        }
        if (this.nextEnchantButton != null) {
            this.nextEnchantButton.active = canCycle;
        }
    }

    private void clickServerButton(int buttonId) {
        if (this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
        }
    }

    @Override
    public void containerTick() {
        super.containerTick();
        updateButtons();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTargetTooltip(graphics, mouseX, mouseY);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    private void renderTargetTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        int bx = this.leftPos + TARGET_BOX_X;
        int by = this.topPos + TARGET_BOX_Y;
        if (mouseX < bx || mouseX >= bx + TARGET_BOX_W || mouseY < by || mouseY >= by + TARGET_BOX_H) {
            return;
        }
        var removable = this.menu.getRemovableEntriesForDisplay();
        if (removable.isEmpty() || this.menu.isExtractAllMode()) {
            return;
        }
        int idx = Math.max(0, Math.min(this.menu.getSelectedIndex(), removable.size() - 1));
        Component fullLabel = this.menu.getSelectedEnchantmentLabel();
        Component tooltip = Component.translatable(
                "hypertweaks.disenchanting_table.target_index",
                fullLabel,
                idx + 1,
                removable.size()
        );
        graphics.renderTooltip(this.font, tooltip, mouseX, mouseY);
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

        // Target selector box
        int bx = x + TARGET_BOX_X;
        int by = y + TARGET_BOX_Y;
        graphics.fill(bx, by, bx + TARGET_BOX_W, by + TARGET_BOX_H, 0xFF0E111A);
        graphics.renderOutline(bx, by, TARGET_BOX_W, TARGET_BOX_H, 0xFF7B4EC9);

        var removable = this.menu.getRemovableEntriesForDisplay();
        Component targetText;
        int targetColor;
        if (removable.isEmpty()) {
            targetText = Component.translatable("hypertweaks.disenchanting_table.target_none");
            targetColor = 0xFF7B8194;
        } else if (this.menu.isExtractAllMode()) {
            targetText = Component.translatable("hypertweaks.disenchanting_table.target_all", removable.size());
            targetColor = 0xFFD29BFF;
        } else {
            int idx = Math.max(0, Math.min(this.menu.getSelectedIndex(), removable.size() - 1));
            Component selectedName = this.menu.getSelectedEnchantmentLabel();
            String indexSuffix = " (" + (idx + 1) + "/" + removable.size() + ")";
            int maxNameWidth = Math.max(20, TARGET_BOX_W - 8 - this.font.width(indexSuffix));
            String clipped = this.font.plainSubstrByWidth(selectedName.getString(), maxNameWidth);
            if (!clipped.equals(selectedName.getString()) && maxNameWidth > this.font.width("..")) {
                clipped = this.font.plainSubstrByWidth(selectedName.getString(), maxNameWidth - this.font.width("..")) + "..";
            }
            targetText = Component.literal(clipped + indexSuffix);
            targetColor = 0xFFE8D8FF;
        }
        graphics.drawCenteredString(this.font, targetText, bx + TARGET_BOX_W / 2, by + 6, targetColor);

        if (this.menu.getStatusCode() == DisenchantingTableMenu.STATUS_CURSE_BLOCKED) {
            graphics.drawCenteredString(
                    this.font,
                    Component.translatable("hypertweaks.disenchanting_table.curse_blocked"),
                    x + this.imageWidth / 2,
                    y + 109,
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
                    y + 109,
                    0xFF6CF2B8
            );
        }

        // Player inventory slots (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(graphics, x + 7 + col * 18, y + 135 + row * 18, 0xFF2B3247);
            }
        }
        // Hotbar slots (1x9)
        for (int col = 0; col < 9; col++) {
            drawSlotBox(graphics, x + 7 + col * 18, y + 193, 0xFF2B3247);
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
