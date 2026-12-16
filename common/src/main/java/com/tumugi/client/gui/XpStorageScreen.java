package com.tumugi.client.gui;

import com.tumugi.menu.XpStorageMenu;
import com.tumugi.util.XpUtils;
import java.text.NumberFormat;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class XpStorageScreen extends AbstractContainerScreen<XpStorageMenu> {

    private final Inventory playerInventory;

    public XpStorageScreen(XpStorageMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 232, 166);
        this.playerInventory = playerInventory;
        this.titleLabelX = 10;
        this.titleLabelY = 8;
    }

    @Override
    protected void init() {
        super.init();

        int left = this.leftPos + 10;
        int btnW = 50;
        int gap = 4;

        int depositY = this.topPos + 96;
        this.addRenderableWidget(Button.builder(
                Component.translatable("hypertweaks.xp_storage.btn.plus_100"),
                btn -> clickServerButton(XpStorageMenu.BUTTON_DEPOSIT_100)
        ).bounds(left, depositY, btnW, 20).build());
        this.addRenderableWidget(Button.builder(
                Component.translatable("hypertweaks.xp_storage.btn.plus_1000"),
                btn -> clickServerButton(XpStorageMenu.BUTTON_DEPOSIT_1000)
        ).bounds(left + (btnW + gap), depositY, btnW, 20).build());
        this.addRenderableWidget(Button.builder(
                Component.translatable("hypertweaks.xp_storage.btn.deposit_1lv"),
                btn -> clickServerButton(XpStorageMenu.BUTTON_DEPOSIT_1LV)
        ).bounds(left + (btnW + gap) * 2, depositY, btnW, 20).build());
        this.addRenderableWidget(Button.builder(
                Component.translatable("hypertweaks.xp_storage.btn.deposit_all"),
                btn -> clickServerButton(XpStorageMenu.BUTTON_DEPOSIT_ALL)
        ).bounds(left + (btnW + gap) * 3, depositY, btnW, 20).build());

        int withdrawY = this.topPos + 134;
        this.addRenderableWidget(Button.builder(
                Component.translatable("hypertweaks.xp_storage.btn.minus_100"),
                btn -> clickServerButton(XpStorageMenu.BUTTON_WITHDRAW_100)
        ).bounds(left, withdrawY, btnW, 20).build());
        this.addRenderableWidget(Button.builder(
                Component.translatable("hypertweaks.xp_storage.btn.minus_1000"),
                btn -> clickServerButton(XpStorageMenu.BUTTON_WITHDRAW_1000)
        ).bounds(left + (btnW + gap), withdrawY, btnW, 20).build());
        this.addRenderableWidget(Button.builder(
                Component.translatable("hypertweaks.xp_storage.btn.withdraw_1lv"),
                btn -> clickServerButton(XpStorageMenu.BUTTON_WITHDRAW_1LV)
        ).bounds(left + (btnW + gap) * 2, withdrawY, btnW, 20).build());
        this.addRenderableWidget(Button.builder(
                Component.translatable("hypertweaks.xp_storage.btn.withdraw_all"),
                btn -> clickServerButton(XpStorageMenu.BUTTON_WITHDRAW_ALL)
        ).bounds(left + (btnW + gap) * 3, withdrawY, btnW, 20).build());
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

        // Stored XP box
        int stored = this.menu.getStoredXp();
        int storedLv = XpUtils.levelForTotalXp(stored);
        NumberFormat fmt = NumberFormat.getIntegerInstance();

        graphics.fill(x + 10, y + 28, x + this.imageWidth - 10, y + 54, 0xFF10261D);
        graphics.outline(x + 10, y + 28, this.imageWidth - 20, 26, 0xFF38D39F);
        graphics.text(this.font, Component.translatable("hypertweaks.xp_storage.stored_label"), x + 16, y + 32, 0xFF9AA3B8, false);
        Component storedText = Component.translatable("hypertweaks.xp_storage.stored_value", fmt.format(stored), storedLv);
        graphics.text(this.font, storedText, x + 16, y + 43, 0xFF6CF2B8, false);

        // Player XP box
        int playerXp = XpUtils.getPlayerTotalXp(this.playerInventory.player);
        int playerLv = this.playerInventory.player.experienceLevel;

        graphics.fill(x + 10, y + 58, x + this.imageWidth - 10, y + 80, 0xFF161B2A);
        graphics.outline(x + 10, y + 58, this.imageWidth - 20, 22, 0xFF2B3247);
        Component playerText = Component.translatable("hypertweaks.xp_storage.player_value", fmt.format(playerXp), playerLv);
        graphics.text(this.font, playerText, x + 16, y + 65, 0xFFD0E6FF, false);

        // Row labels
        graphics.text(this.font, Component.translatable("hypertweaks.xp_storage.deposit_label"), x + 10, y + 85, 0xFF9AA3B8, false);
        graphics.text(this.font, Component.translatable("hypertweaks.xp_storage.withdraw_label"), x + 10, y + 123, 0xFF9AA3B8, false);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFFF2F5FF, false);
    }
}
