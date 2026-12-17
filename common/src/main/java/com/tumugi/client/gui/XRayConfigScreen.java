package com.tumugi.client.gui;

import com.tumugi.client.XRayBlocks;
import com.tumugi.config.ClientConfig;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class XRayConfigScreen extends Screen {

    private static final int PANEL_MAX_WIDTH = 480;
    private static final int ROW_HEIGHT = 28;
    private static final int ROW_GAP = 4;
    private static final int HEADER_HEIGHT = 36;
    private static final int SEARCH_ROW_HEIGHT = 28;
    private static final int FOOTER_HEIGHT = 32;

    private enum FilterMode {
        PRESET("hypertweaks.xray_config.mode.preset"),
        SELECTED("hypertweaks.xray_config.mode.selected"),
        ALL("hypertweaks.xray_config.mode.all");

        private final String translationKey;

        FilterMode(String translationKey) {
            this.translationKey = translationKey;
        }

        Component label() {
            return Component.translatable(this.translationKey);
        }

        FilterMode next() {
            FilterMode[] all = values();
            return all[(this.ordinal() + 1) % all.length];
        }
    }

    private final Screen parent;
    private FilterMode filterMode = FilterMode.PRESET;
    private String searchQuery = "";
    private double scrollOffset = 0.0;

    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private int listLeft;
    private int listRight;
    private int listTop;
    private int listBottom;

    private EditBox searchBox;
    private Button modeButton;
    private Button outlineButton;
    private final List<BlockRow> rows = new ArrayList<>();

    public XRayConfigScreen(Screen parent) {
        super(Component.translatable("hypertweaks.xray_config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.panelWidth = Math.min(PANEL_MAX_WIDTH, this.width - 24);
        this.panelHeight = Math.max(210, this.height - 28);
        this.panelLeft = (this.width - this.panelWidth) / 2;
        this.panelTop = (this.height - this.panelHeight) / 2;

        this.listLeft = this.panelLeft + 10;
        this.listRight = this.panelLeft + this.panelWidth - 16;
        this.listTop = this.panelTop + HEADER_HEIGHT + SEARCH_ROW_HEIGHT + 6;
        this.listBottom = this.panelTop + this.panelHeight - FOOTER_HEIGHT - 6;

        int searchY = this.panelTop + HEADER_HEIGHT + 4;
        int modeWidth = 104;
        int searchWidth = this.panelWidth - 20 - modeWidth - 6;

        this.searchBox = new EditBox(
                this.font,
                this.panelLeft + 10,
                searchY,
                searchWidth,
                20,
                Component.translatable("hypertweaks.xray_config.search")
        );
        this.searchBox.setValue(this.searchQuery);
        this.searchBox.setHint(Component.translatable("hypertweaks.xray_config.search_hint").withStyle(ChatFormatting.DARK_GRAY));
        this.searchBox.setResponder(text -> {
            this.searchQuery = text;
            this.scrollOffset = 0.0;
            rebuildRows();
        });
        this.addRenderableWidget(this.searchBox);

        this.modeButton = Button.builder(this.filterMode.label(), btn -> {
            this.filterMode = this.filterMode.next();
            this.modeButton.setMessage(this.filterMode.label());
            this.scrollOffset = 0.0;
            rebuildRows();
        }).bounds(this.panelLeft + 10 + searchWidth + 6, searchY, modeWidth, 20).build();
        this.addRenderableWidget(this.modeButton);

        // Footer buttons
        int footerY = this.panelTop + this.panelHeight - FOOTER_HEIGHT + 6;
        int outlineWidth = 122;
        int clearWidth = 74;
        int resetWidth = 74;
        int backWidth = 68;

        this.outlineButton = Button.builder(getOutlineButtonLabel(), btn -> {
            ClientConfig.setXrayHighlightOutlines(!ClientConfig.isXrayHighlightOutlines());
            this.outlineButton.setMessage(getOutlineButtonLabel());
        }).bounds(this.panelLeft + 10, footerY, outlineWidth, 20).build();
        this.addRenderableWidget(this.outlineButton);

        this.addRenderableWidget(Button.builder(
                Component.translatable("hypertweaks.xray_config.clear"),
                btn -> {
                    ClientConfig.clearXrayBlocks();
                    rebuildRows();
                }
        ).bounds(this.panelLeft + 10 + outlineWidth + 4, footerY, clearWidth, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("hypertweaks.xray_config.reset"),
                btn -> {
                    ClientConfig.resetXrayBlocksToDefault();
                    rebuildRows();
                }
        ).bounds(this.panelLeft + 10 + outlineWidth + clearWidth + 8, footerY, resetWidth, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.back"),
                btn -> this.onClose()
        ).bounds(this.panelLeft + this.panelWidth - backWidth - 10, footerY, backWidth, 20).build());

        rebuildRows();
    }

    private Component getOutlineButtonLabel() {
        boolean on = ClientConfig.isXrayHighlightOutlines();
        return Component.translatable(
                "hypertweaks.xray_config.outlines",
                Component.translatable(on ? "hypertweaks.state.on" : "hypertweaks.state.off")
                        .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.GRAY)
        );
    }

    private void rebuildRows() {
        for (BlockRow row : this.rows) {
            this.removeWidget(row.toggleButton());
        }
        this.rows.clear();

        List<Block> candidates = collectCandidateBlocks();
        String query = this.searchQuery == null ? "" : this.searchQuery.trim().toLowerCase(Locale.ROOT);
        int cardWidth = this.listRight - this.listLeft;
        int toggleWidth = 58;

        for (Block block : candidates) {
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
            String idStr = key.toString();
            String displayName = block.getName().getString();
            if (!query.isEmpty()) {
                if (!idStr.toLowerCase(Locale.ROOT).contains(query) && !displayName.toLowerCase(Locale.ROOT).contains(query)) {
                    continue;
                }
            }

            boolean enabled = ClientConfig.isXrayBlockConfigured(idStr);
            Component btnLabel = Component.translatable(enabled ? "hypertweaks.state.on" : "hypertweaks.state.off")
                    .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.GRAY);
            if (enabled) {
                btnLabel = btnLabel.copy().withStyle(ChatFormatting.BOLD);
            }

            Button toggleButton = Button.builder(btnLabel, btn -> {
                boolean next = !ClientConfig.isXrayBlockConfigured(idStr);
                ClientConfig.setXrayBlockEnabled(idStr, next);
                rebuildRows();
            }).bounds(this.listLeft + cardWidth - toggleWidth - 6, 0, toggleWidth, 20).build();
            this.addWidget(toggleButton);

            this.rows.add(new BlockRow(
                    block,
                    idStr,
                    new ItemStack(block),
                    XRayBlocks.getHighlightColor(block),
                    toggleButton
            ));
        }

        clampScroll();
        updateRowPositions();
    }

    private List<Block> collectCandidateBlocks() {
        Set<Block> set = new LinkedHashSet<>();
        switch (this.filterMode) {
            case PRESET -> {
                for (String idStr : XRayBlocks.DEFAULT_BLOCK_IDS) {
                    ResourceLocation id = ResourceLocation.tryParse(idStr);
                    if (id != null) {
                        BuiltInRegistries.BLOCK.getOptional(id).ifPresent(set::add);
                    }
                }
                for (String idStr : ClientConfig.getXrayBlocks()) {
                    ResourceLocation id = ResourceLocation.tryParse(idStr);
                    if (id != null) {
                        BuiltInRegistries.BLOCK.getOptional(id).ifPresent(set::add);
                    }
                }
            }
            case SELECTED -> {
                for (String idStr : ClientConfig.getXrayBlocks()) {
                    ResourceLocation id = ResourceLocation.tryParse(idStr);
                    if (id != null) {
                        BuiltInRegistries.BLOCK.getOptional(id).ifPresent(set::add);
                    }
                }
            }
            case ALL -> {
                List<Block> all = new ArrayList<>();
                for (Block block : BuiltInRegistries.BLOCK) {
                    if (block == Blocks.AIR || block == Blocks.CAVE_AIR || block == Blocks.VOID_AIR) {
                        continue;
                    }
                    all.add(block);
                }
                all.sort(Comparator.comparing(b -> BuiltInRegistries.BLOCK.getKey(b).toString()));
                set.addAll(all);
            }
        }
        return new ArrayList<>(set);
    }

    private int getTotalContentHeight() {
        if (this.rows.isEmpty()) {
            return 0;
        }
        return this.rows.size() * ROW_HEIGHT + (this.rows.size() - 1) * ROW_GAP;
    }

    private int getMaxScroll() {
        int viewportHeight = this.listBottom - this.listTop;
        return Math.max(0, getTotalContentHeight() - viewportHeight);
    }

    private void clampScroll() {
        this.scrollOffset = Math.clamp(this.scrollOffset, 0.0, (double) getMaxScroll());
    }

    private void updateRowPositions() {
        int y = this.listTop - (int) Math.round(this.scrollOffset);
        for (BlockRow row : this.rows) {
            int widgetY = y + (ROW_HEIGHT - 20) / 2;
            boolean widgetVisible = (widgetY + 20) > this.listTop && widgetY < this.listBottom;
            row.toggleButton().setY(widgetY);
            row.toggleButton().visible = widgetVisible;
            row.toggleButton().active = widgetVisible;
            y += ROW_HEIGHT + ROW_GAP;
        }
    }

    private boolean isRowWidget(GuiEventListener listener) {
        for (BlockRow row : this.rows) {
            if (row.toggleButton() == listener) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Optional<GuiEventListener> getChildAt(double x, double y) {
        boolean inList = x >= this.listLeft && x <= this.listRight && y >= this.listTop && y < this.listBottom;
        for (GuiEventListener child : this.children()) {
            if (isRowWidget(child) && !inList) {
                continue;
            }
            if (child.isMouseOver(x, y)) {
                return Optional.of(child);
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (x >= this.panelLeft && x <= this.panelLeft + this.panelWidth && y >= this.listTop && y <= this.listBottom) {
            int maxScroll = getMaxScroll();
            if (maxScroll > 0) {
                this.scrollOffset = Math.clamp(this.scrollOffset - scrollY * 24.0, 0.0, (double) maxScroll);
                updateRowPositions();
                return true;
            }
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x88080A10);

        // Main panel
        graphics.fill(this.panelLeft, this.panelTop, this.panelLeft + this.panelWidth, this.panelTop + this.panelHeight, 0xE8121520);
        graphics.renderOutline(this.panelLeft, this.panelTop, this.panelWidth, this.panelHeight, 0xFF2D354C);

        // Header
        graphics.fill(this.panelLeft + 1, this.panelTop + 1, this.panelLeft + this.panelWidth - 1, this.panelTop + HEADER_HEIGHT, 0xFF191D2C);
        graphics.drawString(this.font, this.title, this.panelLeft + 12, this.panelTop + 13, 0xFFF2F5FF);

        // Selected count badge
        Component countText = Component.translatable("hypertweaks.xray_config.count", ClientConfig.getXrayBlocks().size())
                .withStyle(ChatFormatting.AQUA);
        int countWidth = this.font.width(countText);
        graphics.drawString(this.font, countText, this.panelLeft + this.panelWidth - countWidth - 12, this.panelTop + 13, 0xFFFFFFFF);

        // Separators
        graphics.fill(this.panelLeft + 1, this.listTop - 3, this.panelLeft + this.panelWidth - 1, this.listTop - 2, 0xFF2B3247);
        graphics.fill(this.panelLeft + 1, this.listBottom + 2, this.panelLeft + this.panelWidth - 1, this.listBottom + 3, 0xFF2B3247);

        // Scrollable rows
        graphics.enableScissor(this.listLeft - 2, this.listTop, this.listRight + 2, this.listBottom);
        int y = this.listTop - (int) Math.round(this.scrollOffset);
        int cardWidth = this.listRight - this.listLeft;
        boolean mouseInList = mouseX >= this.listLeft && mouseX <= this.listRight && mouseY >= this.listTop && mouseY < this.listBottom;
        List<Component> hoveredTooltip = null;
        for (BlockRow row : this.rows) {
            if (y + ROW_HEIGHT >= this.listTop && y <= this.listBottom) {
                boolean enabled = ClientConfig.isXrayBlockConfigured(row.id());
                int bgColor = enabled ? 0xFF182834 : 0xFF181C29;
                int borderColor = enabled ? 0xFF34A8C7 : 0xFF2A3145;

                graphics.fill(this.listLeft, y, this.listRight, y + ROW_HEIGHT, bgColor);
                graphics.renderOutline(this.listLeft, y, cardWidth, ROW_HEIGHT, borderColor);

                // Highlight color swatch bar
                graphics.fill(this.listLeft + 1, y + 1, this.listLeft + 5, y + ROW_HEIGHT - 1, row.color());

                // Item icon (if available)
                if (!row.icon().isEmpty()) {
                    graphics.renderItem(row.icon(), this.listLeft + 9, y + 6);
                }

                int textLeft = this.listLeft + 30;
                int maxTextWidth = Math.max(40, cardWidth - 102);
                String fullName = row.block().getName().getString();
                String name = this.font.plainSubstrByWidth(fullName, maxTextWidth);
                String idStr = this.font.plainSubstrByWidth(row.id(), maxTextWidth);

                graphics.drawString(this.font, name, textLeft, y + 5, enabled ? 0xFF8CF0FF : 0xFFE6EAF5);
                graphics.drawString(this.font, idStr, textLeft, y + 16, 0xFF8089A0);

                row.toggleButton().render(graphics, mouseX, mouseY, partialTick);

                if (mouseInList && mouseY >= y && mouseY < y + ROW_HEIGHT && !row.toggleButton().isMouseOver(mouseX, mouseY)) {
                    if (this.font.width(fullName) > maxTextWidth || this.font.width(row.id()) > maxTextWidth) {
                        hoveredTooltip = List.of(
                                row.block().getName(),
                                Component.literal(row.id()).withStyle(ChatFormatting.GRAY)
                        );
                    }
                }
            }
            y += ROW_HEIGHT + ROW_GAP;
        }
        graphics.disableScissor();

        // Scrollbar
        int maxScroll = getMaxScroll();
        if (maxScroll > 0) {
            int trackX = this.listRight + 4;
            int trackHeight = this.listBottom - this.listTop;
            graphics.fill(trackX, this.listTop, trackX + 4, this.listBottom, 0xFF1E2230);
            int thumbHeight = Math.max(20, (int) ((double) trackHeight * trackHeight / getTotalContentHeight()));
            int thumbY = this.listTop + (int) ((trackHeight - thumbHeight) * (this.scrollOffset / maxScroll));
            graphics.fill(trackX, thumbY, trackX + 4, thumbY + thumbHeight, 0xFF5C6A8A);
        }

        super.render(graphics, mouseX, mouseY, partialTick);

        if (hoveredTooltip != null) {
            graphics.renderComponentTooltip(this.font, hoveredTooltip, mouseX, mouseY);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    private record BlockRow(Block block, String id, ItemStack icon, int color, Button toggleButton) {
    }
}
