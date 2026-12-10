package com.tumugi.client.gui;

import com.tumugi.client.ClientTweakState;
import com.tumugi.config.ClientConfig;
import com.tumugi.tweak.TweakCategory;
import com.tumugi.tweak.TweakId;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HyperTweaksScreen extends Screen {

    private static final int PANEL_MAX_WIDTH = 440;
    private static final int CARD_HEIGHT = 44;
    private static final int CARD_GAP = 6;
    private static final int HEADER_HEIGHT = 36;
    private static final int TAB_ROW_HEIGHT = 26;
    private static final int FOOTER_HEIGHT = 32;

    private TweakCategory selectedCategory = TweakCategory.ALL;
    private double scrollOffset = 0.0;

    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;
    private int listTop;
    private int listBottom;
    private int listLeft;
    private int listRight;

    private final List<TweakCard> cards = new ArrayList<>();

    public HyperTweaksScreen() {
        super(Component.translatable("hypertweaks.gui.title"));
    }

    @Override
    protected void init() {
        this.panelWidth = Math.min(PANEL_MAX_WIDTH, this.width - 24);
        this.panelHeight = Math.max(200, this.height - 28);
        this.panelLeft = (this.width - this.panelWidth) / 2;
        this.panelTop = (this.height - this.panelHeight) / 2;

        this.listLeft = this.panelLeft + 10;
        this.listRight = this.panelLeft + this.panelWidth - 16;
        this.listTop = this.panelTop + HEADER_HEIGHT + TAB_ROW_HEIGHT + 6;
        this.listBottom = this.panelTop + this.panelHeight - FOOTER_HEIGHT - 6;

        rebuildContent();
    }

    public void refreshFromState() {
        if (this.panelWidth > 0) {
            this.clearWidgets();
            rebuildContent();
        }
    }

    private void rebuildContent() {
        this.cards.clear();

        // Category tabs
        TweakCategory[] categories = TweakCategory.values();
        int tabGap = 4;
        int totalTabWidth = this.panelWidth - 20;
        int tabWidth = (totalTabWidth - tabGap * (categories.length - 1)) / categories.length;
        int tabY = this.panelTop + HEADER_HEIGHT + 2;
        for (int i = 0; i < categories.length; i++) {
            TweakCategory cat = categories[i];
            int tabX = this.panelLeft + 10 + i * (tabWidth + tabGap);
            Component label = cat == this.selectedCategory
                    ? cat.label().copy().withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
                    : cat.label().copy().withStyle(ChatFormatting.GRAY);
            Button tabButton = Button.builder(label, btn -> {
                if (this.selectedCategory != cat) {
                    this.selectedCategory = cat;
                    this.scrollOffset = 0.0;
                    refreshFromState();
                }
            }).bounds(tabX, tabY, tabWidth, 20).build();
            this.addRenderableWidget(tabButton);
        }

        // Tweak cards
        List<TweakId> filtered = getFilteredTweaks();
        int cardWidth = this.listRight - this.listLeft;
        int toggleWidth = 64;
        int sliderWidth = 112;
        int extraButtonWidth = 68;

        for (TweakId id : filtered) {
            boolean allowed = ClientTweakState.isAllowed(id);
            boolean enabled = ClientTweakState.isEffectivelyEnabled(id);

            Component toggleLabel;
            if (!allowed) {
                toggleLabel = Component.translatable("hypertweaks.state.locked").withStyle(ChatFormatting.DARK_GRAY);
            } else if (enabled) {
                toggleLabel = Component.translatable("hypertweaks.state.on").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD);
            } else {
                toggleLabel = Component.translatable("hypertweaks.state.off").withStyle(ChatFormatting.GRAY);
            }

            Button toggleButton = Button.builder(toggleLabel, btn -> {
                ClientTweakState.toggleTweak(id, false);
                refreshFromState();
            }).bounds(this.listLeft + cardWidth - toggleWidth - 8, 0, toggleWidth, 20).build();
            toggleButton.active = allowed;
            this.addRenderableWidget(toggleButton);

            TweakSlider slider = null;
            if (id.hasParameter()) {
                slider = new TweakSlider(
                        this.listLeft + cardWidth - toggleWidth - sliderWidth - 14,
                        0,
                        sliderWidth,
                        20,
                        id,
                        ClientTweakState.getValue(id)
                );
                slider.active = allowed;
                this.addRenderableWidget(slider);
            }

            Button extraButton = null;
            if (id == TweakId.XRAY) {
                extraButton = Button.builder(
                        Component.translatable("hypertweaks.gui.xray_targets"),
                        btn -> this.minecraft.gui.setScreen(new XRayConfigScreen(this))
                ).bounds(this.listLeft + cardWidth - toggleWidth - extraButtonWidth - 14, 0, extraButtonWidth, 20).build();
                this.addRenderableWidget(extraButton);
            }

            this.cards.add(new TweakCard(id, toggleButton, slider, extraButton));
        }

        // Footer buttons
        int footerY = this.panelTop + this.panelHeight - FOOTER_HEIGHT + 6;
        int disableAllWidth = 96;
        int autoRestoreWidth = 148;
        int doneWidth = 76;

        Button disableAllButton = Button.builder(
                Component.translatable("hypertweaks.gui.disable_all"),
                btn -> {
                    ClientTweakState.disableAll();
                    refreshFromState();
                }
        ).bounds(this.panelLeft + 10, footerY, disableAllWidth, 20).build();
        disableAllButton.active = ClientTweakState.isServerAllowed();
        this.addRenderableWidget(disableAllButton);

        boolean autoRestore = ClientConfig.isAutoRestoreOnJoin();
        Component autoRestoreLabel = Component.translatable(
                "hypertweaks.gui.auto_restore",
                Component.translatable(autoRestore ? "hypertweaks.state.on" : "hypertweaks.state.off")
                        .withStyle(autoRestore ? ChatFormatting.GREEN : ChatFormatting.GRAY)
        );
        Button autoRestoreButton = Button.builder(
                autoRestoreLabel,
                btn -> {
                    ClientConfig.setAutoRestoreOnJoin(!ClientConfig.isAutoRestoreOnJoin());
                    refreshFromState();
                }
        ).bounds(this.panelLeft + 10 + disableAllWidth + 6, footerY, autoRestoreWidth, 20).build();
        this.addRenderableWidget(autoRestoreButton);

        Button doneButton = Button.builder(
                Component.translatable("gui.done"),
                btn -> this.onClose()
        ).bounds(this.panelLeft + this.panelWidth - doneWidth - 10, footerY, doneWidth, 20).build();
        this.addRenderableWidget(doneButton);

        clampScroll();
        updateCardWidgetPositions();
    }

    private List<TweakId> getFilteredTweaks() {
        List<TweakId> result = new ArrayList<>();
        for (TweakId id : TweakId.values()) {
            if (this.selectedCategory == TweakCategory.ALL || id.category() == this.selectedCategory) {
                result.add(id);
            }
        }
        return result;
    }

    private int getTotalContentHeight() {
        if (this.cards.isEmpty()) {
            return 0;
        }
        return this.cards.size() * CARD_HEIGHT + (this.cards.size() - 1) * CARD_GAP;
    }

    private int getMaxScroll() {
        int viewportHeight = this.listBottom - this.listTop;
        return Math.max(0, getTotalContentHeight() - viewportHeight);
    }

    private void clampScroll() {
        this.scrollOffset = Math.clamp(this.scrollOffset, 0.0, (double) getMaxScroll());
    }

    private void updateCardWidgetPositions() {
        int y = this.listTop - (int) Math.round(this.scrollOffset);
        for (TweakCard card : this.cards) {
            int widgetY = y + (CARD_HEIGHT - 20) / 2;
            boolean widgetVisible = widgetY >= this.listTop && (widgetY + 20) <= this.listBottom;
            boolean allowed = ClientTweakState.isAllowed(card.id());

            card.toggleButton().setY(widgetY);
            card.toggleButton().setVisible(widgetVisible);
            card.toggleButton().active = widgetVisible && allowed;

            if (card.slider() != null) {
                card.slider().setY(widgetY);
                card.slider().setVisible(widgetVisible);
                card.slider().active = widgetVisible && allowed;
            }

            if (card.extraButton() != null) {
                card.extraButton().setY(widgetY);
                card.extraButton().setVisible(widgetVisible);
                card.extraButton().active = widgetVisible;
            }
            y += CARD_HEIGHT + CARD_GAP;
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (x >= this.panelLeft && x <= this.panelLeft + this.panelWidth && y >= this.listTop && y <= this.listBottom) {
            int maxScroll = getMaxScroll();
            if (maxScroll > 0) {
                this.scrollOffset = Math.clamp(this.scrollOffset - scrollY * 22.0, 0.0, (double) maxScroll);
                updateCardWidgetPositions();
                return true;
            }
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        graphics.fill(0, 0, this.width, this.height, 0x88080A10);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        // Main panel
        graphics.fill(this.panelLeft, this.panelTop, this.panelLeft + this.panelWidth, this.panelTop + this.panelHeight, 0xE0121520);
        graphics.outline(this.panelLeft, this.panelTop, this.panelWidth, this.panelHeight, 0xFF2D354C);

        // Header
        graphics.fill(this.panelLeft + 1, this.panelTop + 1, this.panelLeft + this.panelWidth - 1, this.panelTop + HEADER_HEIGHT, 0xFF191D2C);
        graphics.text(this.font, this.title, this.panelLeft + 12, this.panelTop + 13, 0xFFF2F5FF);

        // Connection / permission status badge
        Component statusText = getStatusBadge();
        int statusWidth = this.font.width(statusText);
        int badgeX = this.panelLeft + this.panelWidth - statusWidth - 18;
        int badgeColor = ClientTweakState.isServerAllowed() ? 0xFF173A2B : 0xFF3E1C22;
        int badgeOutline = ClientTweakState.isServerAllowed() ? 0xFF2ECC71 : 0xFFE74C3C;
        graphics.fill(badgeX - 6, this.panelTop + 9, this.panelLeft + this.panelWidth - 10, this.panelTop + 26, badgeColor);
        graphics.outline(badgeX - 6, this.panelTop + 9, statusWidth + 14, 17, badgeOutline);
        graphics.text(this.font, statusText, badgeX, this.panelTop + 13, 0xFFFFFFFF);

        // Separator lines
        graphics.fill(this.panelLeft + 1, this.listTop - 3, this.panelLeft + this.panelWidth - 1, this.listTop - 2, 0xFF2B3247);
        graphics.fill(this.panelLeft + 1, this.listBottom + 2, this.panelLeft + this.panelWidth - 1, this.listBottom + 3, 0xFF2B3247);

        // Scrollable cards
        graphics.enableScissor(this.listLeft - 2, this.listTop, this.listRight + 2, this.listBottom);
        int y = this.listTop - (int) Math.round(this.scrollOffset);
        int cardWidth = this.listRight - this.listLeft;
        for (TweakCard card : this.cards) {
            if (y + CARD_HEIGHT >= this.listTop && y <= this.listBottom) {
                boolean allowed = ClientTweakState.isAllowed(card.id());
                boolean enabled = ClientTweakState.isEffectivelyEnabled(card.id());
                int bgColor = enabled ? 0xFF182834 : 0xFF181C29;
                int borderColor = enabled ? 0xFF34A8C7 : (allowed ? 0xFF2A3145 : 0xFF232633);

                graphics.fill(this.listLeft, y, this.listRight, y + CARD_HEIGHT, bgColor);
                graphics.outline(this.listLeft, y, cardWidth, CARD_HEIGHT, borderColor);

                // Left accent stripe
                int stripeColor = enabled ? 0xFF38D39F : (allowed ? 0xFF3B445E : 0xFF55333A);
                graphics.fill(this.listLeft + 1, y + 1, this.listLeft + 4, y + CARD_HEIGHT - 1, stripeColor);

                int titleColor = !allowed ? 0xFF7B8194 : (enabled ? 0xFF7CE8FF : 0xFFE8ECF7);
                graphics.text(this.font, card.id().displayName(), this.listLeft + 11, y + 8, titleColor);

                int rightReserved = card.slider() != null ? 204 : (card.extraButton() != null ? 160 : 86);
                int textMaxWidth = cardWidth - rightReserved;
                String desc = this.font.plainSubstrByWidth(card.id().description().getString(), Math.max(40, textMaxWidth));
                graphics.text(this.font, desc, this.listLeft + 11, y + 23, 0xFF9AA3B8);
            }
            y += CARD_HEIGHT + CARD_GAP;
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

        super.extractRenderState(graphics);
    }

    private Component getStatusBadge() {
        if (!ClientTweakState.hasHandshake()) {
            return Component.translatable("hypertweaks.status.no_server").withStyle(ChatFormatting.RED);
        }
        if (!ClientTweakState.isServerAllowed()) {
            return Component.translatable("hypertweaks.status.no_permission").withStyle(ChatFormatting.RED);
        }
        if (ClientTweakState.isSingleplayer()) {
            return Component.translatable("hypertweaks.status.singleplayer").withStyle(ChatFormatting.GREEN);
        }
        return Component.translatable("hypertweaks.status.server_allowed").withStyle(ChatFormatting.GREEN);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(null);
    }

    private record TweakCard(TweakId id, Button toggleButton, TweakSlider slider, Button extraButton) {
    }

    private static final class TweakSlider extends AbstractSliderButton {

        private final TweakId tweakId;
        private double lastAppliedValue;

        TweakSlider(int x, int y, int width, int height, TweakId tweakId, double initialValue) {
            super(x, y, width, height, Component.empty(), toNormalized(tweakId, initialValue));
            this.tweakId = tweakId;
            this.lastAppliedValue = tweakId.clampAndSnap(initialValue);
            this.updateMessage();
        }

        private static double toNormalized(TweakId id, double val) {
            double range = id.maxValue() - id.minValue();
            if (range <= 0.0) {
                return 0.0;
            }
            return Math.clamp((val - id.minValue()) / range, 0.0, 1.0);
        }

        private double currentSnappedValue() {
            double raw = this.tweakId.minValue() + this.value * (this.tweakId.maxValue() - this.tweakId.minValue());
            return this.tweakId.clampAndSnap(raw);
        }

        @Override
        protected void updateMessage() {
            double val = currentSnappedValue();
            this.setMessage(Component.literal(this.tweakId.parameterLabel().getString() + ": " + this.tweakId.formatValue(val)));
        }

        @Override
        protected void applyValue() {
            double snapped = currentSnappedValue();
            if (Math.abs(snapped - this.lastAppliedValue) > 1e-6) {
                this.lastAppliedValue = snapped;
                ClientTweakState.setTweakValue(this.tweakId, snapped);
            }
        }
    }
}
