package com.tumugi.client.gui;

import com.tumugi.client.ClientTweakState;
import com.tumugi.config.ClientConfig;
import com.tumugi.tweak.TweakCategory;
import com.tumugi.tweak.TweakId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

public final class HyperTweaksScreen extends Screen {

    private static final int PANEL_MAX_WIDTH = 480;
    private static final int MIN_CARD_HEIGHT = 44;
    private static final int DESC_LINE_HEIGHT = 10;
    private static final int CARD_GAP = 6;
    private static final int HEADER_HEIGHT = 36;
    private static final int TAB_ROW_HEIGHT = 26;
    private static final int FOOTER_HEIGHT = 32;

    private final @Nullable Screen parent;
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
        this(null);
    }

    public HyperTweaksScreen(@Nullable Screen parent) {
        super(Component.translatable("hypertweaks.gui.title"));
        this.parent = parent;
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

        // Category tabs & unlocked filter toggle
        TweakCategory[] categories = TweakCategory.values();
        int tabGap = 4;
        int filterGap = 6;
        int totalTabWidth = this.panelWidth - 20;
        int filterWidth = Math.min(112, Math.max(84, totalTabWidth / 4));
        int categoryAreaWidth = totalTabWidth - filterWidth - filterGap;
        int tabWidth = (categoryAreaWidth - tabGap * (categories.length - 1)) / categories.length;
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

        boolean unlockedOnly = ClientConfig.isShowUnlockedOnly();
        int filterX = this.panelLeft + this.panelWidth - 10 - filterWidth;
        Component filterLabel = Component.translatable(
                "hypertweaks.gui.filter_unlocked",
                Component.translatable(unlockedOnly ? "hypertweaks.state.on" : "hypertweaks.state.off")
                        .withStyle(unlockedOnly ? ChatFormatting.GREEN : ChatFormatting.GRAY)
        );
        Button unlockedFilterButton = Button.builder(filterLabel, btn -> {
            ClientConfig.setShowUnlockedOnly(!ClientConfig.isShowUnlockedOnly());
            this.scrollOffset = 0.0;
            refreshFromState();
        }).bounds(filterX, tabY, filterWidth, 20).build();
        this.addRenderableWidget(unlockedFilterButton);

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

        // Tweak cards
        List<TweakId> filtered = getFilteredTweaks();
        int cardWidth = this.listRight - this.listLeft;
        int toggleWidth = 72;
        int sliderWidth = 112;
        int extraButtonWidth = 68;

        for (TweakId id : filtered) {
            LockReason lockReason = resolveLockReason(id);
            boolean usable = lockReason == LockReason.NONE;
            boolean enabled = ClientTweakState.isEffectivelyEnabled(id);

            Component toggleLabel = switch (lockReason) {
                case NONE -> enabled
                        ? Component.translatable("hypertweaks.state.on").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)
                        : Component.translatable("hypertweaks.state.off").withStyle(ChatFormatting.GRAY);
                case PROGRESSION -> Component.translatable("hypertweaks.state.not_unlocked").withStyle(ChatFormatting.GOLD);
                case DISABLED_BY_SERVER -> Component.translatable("hypertweaks.state.disabled").withStyle(ChatFormatting.RED);
                case NOT_IN_WORLD -> Component.translatable("hypertweaks.state.locked").withStyle(ChatFormatting.GRAY);
                case NO_SERVER, NO_PERMISSION, SINGLEPLAYER_ONLY ->
                        Component.translatable("hypertweaks.state.locked").withStyle(ChatFormatting.DARK_GRAY);
            };

            int toggleX = this.listLeft + cardWidth - toggleWidth - 8;
            int controlsLeft = toggleX;

            Button toggleButton = Button.builder(toggleLabel, btn -> {
                ClientTweakState.toggleTweak(id, false);
                refreshFromState();
            }).bounds(toggleX, 0, toggleWidth, 20).build();
            toggleButton.active = usable;
            this.addWidget(toggleButton);

            TweakSlider slider = null;
            if (id.hasParameter()) {
                int sliderX = this.listLeft + cardWidth - toggleWidth - sliderWidth - 14;
                controlsLeft = sliderX;
                slider = new TweakSlider(
                        sliderX,
                        0,
                        sliderWidth,
                        20,
                        id,
                        ClientTweakState.getValue(id)
                );
                slider.active = usable;
                this.addWidget(slider);
            }

            Button extraButton = null;
            if (id == TweakId.XRAY) {
                int extraX = this.listLeft + cardWidth - toggleWidth - extraButtonWidth - 14;
                controlsLeft = Math.min(controlsLeft, extraX);
                extraButton = Button.builder(
                        Component.translatable("hypertweaks.gui.xray_targets"),
                        btn -> {
                            if (ClientTweakState.isUsable(TweakId.XRAY)) {
                                this.minecraft.setScreen(new XRayConfigScreen(this));
                            }
                        }
                ).bounds(extraX, 0, extraButtonWidth, 20).build();
                extraButton.active = usable;
                this.addWidget(extraButton);
            } else if (id.hasOpenAction()) {
                int extraX = this.listLeft + cardWidth - toggleWidth - extraButtonWidth - 14;
                controlsLeft = Math.min(controlsLeft, extraX);
                extraButton = Button.builder(
                        Component.translatable("hypertweaks.gui.open"),
                        btn -> ClientTweakState.openTweakMenu(id, this, false)
                ).bounds(extraX, 0, extraButtonWidth, 20).build();
                extraButton.active = usable && enabled;
                this.addWidget(extraButton);
            }

            int textMaxWidth = Math.max(60, controlsLeft - (this.listLeft + 11) - 8);
            List<FormattedCharSequence> descLines = this.font.split(id.description(), textMaxWidth);
            Component lockMessage = getLockReasonMessage(id, lockReason);
            List<FormattedCharSequence> unlockLines = lockMessage != null
                    ? this.font.split(lockMessage, textMaxWidth)
                    : List.of();
            int totalLines = descLines.size() + unlockLines.size();
            int descTopOffset = totalLines <= 1 ? 23 : 20;
            int extraGap = unlockLines.isEmpty() ? 0 : 2;
            int cardHeight = Math.max(MIN_CARD_HEIGHT, descTopOffset + totalLines * DESC_LINE_HEIGHT + extraGap + 6);

            this.cards.add(new TweakCard(id, toggleButton, slider, extraButton, descLines, unlockLines, cardHeight));
        }

        clampScroll();
        updateCardWidgetPositions();
    }

    private List<TweakId> getFilteredTweaks() {
        boolean unlockedOnly = ClientConfig.isShowUnlockedOnly();
        List<TweakId> result = new ArrayList<>();
        for (TweakId id : TweakId.values()) {
            if (this.selectedCategory != TweakCategory.ALL && id.category() != this.selectedCategory) {
                continue;
            }
            if (unlockedOnly && !ClientTweakState.isUnlocked(id)) {
                continue;
            }
            result.add(id);
        }
        return result;
    }

    private int getTotalContentHeight() {
        if (this.cards.isEmpty()) {
            return 0;
        }
        int total = (this.cards.size() - 1) * CARD_GAP;
        for (TweakCard card : this.cards) {
            total += card.height();
        }
        return total;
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
            int widgetY = y + (card.height() - 20) / 2;
            boolean widgetVisible = (widgetY + 20) > this.listTop && widgetY < this.listBottom;
            boolean usable = ClientTweakState.isUsable(card.id());

            card.toggleButton().setY(widgetY);
            card.toggleButton().visible = widgetVisible;
            card.toggleButton().active = widgetVisible && usable;

            if (card.slider() != null) {
                card.slider().setY(widgetY);
                card.slider().visible = widgetVisible;
                card.slider().active = widgetVisible && usable;
            }

            if (card.extraButton() != null) {
                card.extraButton().setY(widgetY);
                card.extraButton().visible = widgetVisible;
                boolean extraActive = card.id().hasOpenAction()
                        ? (usable && ClientTweakState.isEffectivelyEnabled(card.id()))
                        : usable;
                card.extraButton().active = widgetVisible && extraActive;
            }
            y += card.height() + CARD_GAP;
        }
    }

    private boolean isCardWidget(GuiEventListener listener) {
        for (TweakCard card : this.cards) {
            if (card.toggleButton() == listener || card.slider() == listener || card.extraButton() == listener) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Optional<GuiEventListener> getChildAt(double x, double y) {
        boolean inList = x >= this.listLeft && x <= this.listRight && y >= this.listTop && y < this.listBottom;
        for (GuiEventListener child : this.children()) {
            if (isCardWidget(child) && !inList) {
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
                this.scrollOffset = Math.clamp(this.scrollOffset - scrollY * 22.0, 0.0, (double) maxScroll);
                updateCardWidgetPositions();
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
        graphics.fill(this.panelLeft, this.panelTop, this.panelLeft + this.panelWidth, this.panelTop + this.panelHeight, 0xE0121520);
        graphics.renderOutline(this.panelLeft, this.panelTop, this.panelWidth, this.panelHeight, 0xFF2D354C);

        // Header
        graphics.fill(this.panelLeft + 1, this.panelTop + 1, this.panelLeft + this.panelWidth - 1, this.panelTop + HEADER_HEIGHT, 0xFF191D2C);
        graphics.drawString(this.font, this.title, this.panelLeft + 12, this.panelTop + 13, 0xFFF2F5FF);

        // Connection / permission status badge
        boolean inWorld = this.minecraft != null && this.minecraft.level != null;
        Component statusText = getStatusBadge();
        int statusWidth = this.font.width(statusText);
        int badgeX = this.panelLeft + this.panelWidth - statusWidth - 18;
        int badgeColor = !inWorld ? 0xFF232838 : (ClientTweakState.isServerAllowed() ? 0xFF173A2B : 0xFF3E1C22);
        int badgeOutline = !inWorld ? 0xFF6B7894 : (ClientTweakState.isServerAllowed() ? 0xFF2ECC71 : 0xFFE74C3C);
        graphics.fill(badgeX - 6, this.panelTop + 9, this.panelLeft + this.panelWidth - 10, this.panelTop + 26, badgeColor);
        graphics.renderOutline(badgeX - 6, this.panelTop + 9, statusWidth + 14, 17, badgeOutline);
        graphics.drawString(this.font, statusText, badgeX, this.panelTop + 13, 0xFFFFFFFF);

        // Separator lines
        graphics.fill(this.panelLeft + 1, this.listTop - 3, this.panelLeft + this.panelWidth - 1, this.listTop - 2, 0xFF2B3247);
        graphics.fill(this.panelLeft + 1, this.listBottom + 2, this.panelLeft + this.panelWidth - 1, this.listBottom + 3, 0xFF2B3247);

        // Scrollable cards
        graphics.enableScissor(this.listLeft - 2, this.listTop, this.listRight + 2, this.listBottom);
        if (this.cards.isEmpty()) {
            Component emptyMessage = Component.translatable(
                    !inWorld ? "hypertweaks.gui.locked_not_in_world" : "hypertweaks.gui.empty_unlocked"
            );
            int msgWidth = this.font.width(emptyMessage);
            int msgX = this.listLeft + (this.listRight - this.listLeft - msgWidth) / 2;
            int msgY = (this.listTop + this.listBottom) / 2 - 4;
            graphics.drawString(this.font, emptyMessage, msgX, msgY, 0xFF8E97AE);
        }
        int y = this.listTop - (int) Math.round(this.scrollOffset);
        int cardWidth = this.listRight - this.listLeft;
        for (TweakCard card : this.cards) {
            int cardHeight = card.height();
            if (y + cardHeight >= this.listTop && y <= this.listBottom) {
                LockReason lockReason = resolveLockReason(card.id());
                boolean allowed = ClientTweakState.isAllowed(card.id());
                boolean lockedByProgression = lockReason == LockReason.PROGRESSION;
                boolean lockedMuted = lockReason == LockReason.NOT_IN_WORLD;
                boolean enabled = ClientTweakState.isEffectivelyEnabled(card.id());
                int bgColor = enabled ? 0xFF182834 : 0xFF181C29;
                int borderColor = enabled ? 0xFF34A8C7 : (lockedByProgression ? 0xFF5A4626 : (allowed ? 0xFF2A3145 : 0xFF232633));

                graphics.fill(this.listLeft, y, this.listRight, y + cardHeight, bgColor);
                graphics.renderOutline(this.listLeft, y, cardWidth, cardHeight, borderColor);

                // Left accent stripe
                int stripeColor = enabled ? 0xFF38D39F : (lockedByProgression ? 0xFFD49B35 : (lockedMuted ? 0xFF49526B : (allowed ? 0xFF3B445E : 0xFF55333A)));
                graphics.fill(this.listLeft + 1, y + 1, this.listLeft + 4, y + cardHeight - 1, stripeColor);

                int titleColor = !allowed ? 0xFF7B8194 : (lockedByProgression ? 0xFFB8A98C : (enabled ? 0xFF7CE8FF : 0xFFE8ECF7));
                int totalLines = card.descLines().size() + card.unlockLines().size();
                int titleY = y + (totalLines <= 1 ? 8 : 7);
                graphics.drawString(this.font, card.id().displayName(), this.listLeft + 11, titleY, titleColor);

                int descY = y + (totalLines <= 1 ? 23 : 20);
                for (FormattedCharSequence line : card.descLines()) {
                    graphics.drawString(this.font, line, this.listLeft + 11, descY, 0xFF9AA3B8);
                    descY += DESC_LINE_HEIGHT;
                }
                if (!card.unlockLines().isEmpty()) {
                    descY += 2;
                    int lockColor = switch (lockReason) {
                        case PROGRESSION -> 0xFFE6B450;
                        case NOT_IN_WORLD -> 0xFF8E97AE;
                        default -> 0xFFE57373;
                    };
                    for (FormattedCharSequence line : card.unlockLines()) {
                        graphics.drawString(this.font, line, this.listLeft + 11, descY, lockColor);
                        descY += DESC_LINE_HEIGHT;
                    }
                }

                card.toggleButton().render(graphics, mouseX, mouseY, partialTick);
                if (card.slider() != null) {
                    card.slider().render(graphics, mouseX, mouseY, partialTick);
                }
                if (card.extraButton() != null) {
                    card.extraButton().render(graphics, mouseX, mouseY, partialTick);
                }
            }
            y += cardHeight + CARD_GAP;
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
    }

    private LockReason resolveLockReason(TweakId id) {
        if (this.minecraft == null || this.minecraft.level == null) {
            return LockReason.NOT_IN_WORLD;
        }
        if (!ClientTweakState.hasHandshake()) {
            return LockReason.NO_SERVER;
        }
        if (!ClientTweakState.isServerAllowed()) {
            return LockReason.NO_PERMISSION;
        }
        if (!ClientTweakState.isAllowed(id)) {
            if (id.isSingleplayerOnly() && !ClientTweakState.isSingleplayerStrict()) {
                return LockReason.SINGLEPLAYER_ONLY;
            }
            return LockReason.DISABLED_BY_SERVER;
        }
        if (!ClientTweakState.isUnlocked(id)) {
            return LockReason.PROGRESSION;
        }
        return LockReason.NONE;
    }

    private static Component getLockReasonMessage(TweakId id, LockReason reason) {
        return switch (reason) {
            case NONE -> null;
            case NOT_IN_WORLD -> Component.translatable("hypertweaks.gui.locked_not_in_world");
            case NO_SERVER -> Component.translatable("hypertweaks.gui.locked_no_server");
            case NO_PERMISSION -> Component.translatable("hypertweaks.gui.locked_no_permission");
            case SINGLEPLAYER_ONLY -> Component.translatable("hypertweaks.gui.locked_singleplayer_only");
            case DISABLED_BY_SERVER -> Component.translatable("hypertweaks.gui.locked_disabled_by_server");
            case PROGRESSION -> Component.translatable(
                    "hypertweaks.gui.unlock_requirement",
                    ClientTweakState.getLockRequirementText(id)
            );
        };
    }

    private enum LockReason {
        NONE,
        NOT_IN_WORLD,
        NO_SERVER,
        NO_PERMISSION,
        SINGLEPLAYER_ONLY,
        DISABLED_BY_SERVER,
        PROGRESSION
    }

    private Component getStatusBadge() {
        if (this.minecraft == null || this.minecraft.level == null) {
            return Component.translatable("hypertweaks.status.title_screen").withStyle(ChatFormatting.GRAY);
        }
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
        return this.parent != null && this.parent.isPauseScreen();
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    private record TweakCard(
            TweakId id,
            Button toggleButton,
            TweakSlider slider,
            Button extraButton,
            List<FormattedCharSequence> descLines,
            List<FormattedCharSequence> unlockLines,
            int height
    ) {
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
