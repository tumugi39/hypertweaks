package com.tumugi.client.gui;

import com.tumugi.client.ClientTweakState;
import com.tumugi.network.HyperTweaksPayloads;
import com.tumugi.tweak.TweakId;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.clock.WorldClocks;
import org.jspecify.annotations.Nullable;

public final class EnvironmentControlScreen extends Screen {

    private static final int PANEL_WIDTH = 340;
    private static final int PANEL_HEIGHT = 236;
    private static final int HEADER_HEIGHT = 34;

    private final @Nullable Screen parent;
    private int panelLeft;
    private int panelTop;

    public EnvironmentControlScreen(@Nullable Screen parent) {
        super(Component.translatable("hypertweaks.env.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.panelLeft = (this.width - PANEL_WIDTH) / 2;
        this.panelTop = (this.height - PANEL_HEIGHT) / 2;
        rebuildContent();
    }

    public void refreshFromState() {
        if (this.width > 0) {
            this.clearWidgets();
            rebuildContent();
        }
    }

    private void rebuildContent() {
        int contentLeft = this.panelLeft + 14;
        int contentWidth = PANEL_WIDTH - 28;

        // Time Presets (5 buttons)
        int presetY = this.panelTop + 68;
        int presetGap = 4;
        int presetWidth = (contentWidth - presetGap * 4) / 5;
        String[] presetKeys = {
                "hypertweaks.env.time.day",
                "hypertweaks.env.time.noon",
                "hypertweaks.env.time.sunset",
                "hypertweaks.env.time.night",
                "hypertweaks.env.time.midnight"
        };
        long[] presetTicks = {1000L, 6000L, 12000L, 13000L, 18000L};
        for (int i = 0; i < presetKeys.length; i++) {
            long ticks = presetTicks[i];
            int bx = contentLeft + i * (presetWidth + presetGap);
            this.addRenderableWidget(Button.builder(
                    Component.translatable(presetKeys[i]),
                    btn -> ClientTweakState.sendEnvironmentAction(
                            HyperTweaksPayloads.C2SEnvironmentControlPayload.ACTION_SET_TIME,
                            ticks
                    )
            ).bounds(bx, presetY, presetWidth, 20).build());
        }

        // Time Slider + Time Lock
        int timeRowY = presetY + 26;
        int lockWidth = 112;
        int sliderWidth = contentWidth - lockWidth - 6;
        long currentTimeOfDay = Math.floorMod(getOverworldTotalTicks(), 24000L);
        this.addRenderableWidget(new TimeSlider(contentLeft, timeRowY, sliderWidth, 20, currentTimeOfDay));

        boolean timeLocked = ClientTweakState.isEnvTimeLocked();
        Component timeLockLabel = Component.translatable(
                "hypertweaks.env.time.lock",
                Component.translatable(timeLocked ? "hypertweaks.state.on" : "hypertweaks.state.off")
                        .withStyle(timeLocked ? ChatFormatting.GREEN : ChatFormatting.GRAY)
        );
        this.addRenderableWidget(Button.builder(
                timeLockLabel,
                btn -> ClientTweakState.sendEnvironmentAction(
                        HyperTweaksPayloads.C2SEnvironmentControlPayload.ACTION_TOGGLE_TIME_LOCK,
                        timeLocked ? 0L : 1L
                )
        ).bounds(contentLeft + sliderWidth + 6, timeRowY, lockWidth, 20).build());

        // Weather section
        int weatherY = this.panelTop + 146;
        int weatherGap = 4;
        int weatherBtnWidth = (contentWidth - lockWidth - 6 - weatherGap * 2) / 3;
        int currentWeather = ClientTweakState.getEnvWeatherState();
        String[] weatherKeys = {
                "hypertweaks.env.weather.clear",
                "hypertweaks.env.weather.rain",
                "hypertweaks.env.weather.thunder"
        };
        for (int i = 0; i < weatherKeys.length; i++) {
            int mode = i;
            int bx = contentLeft + i * (weatherBtnWidth + weatherGap);
            Component label = mode == currentWeather
                    ? Component.translatable(weatherKeys[i]).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)
                    : Component.translatable(weatherKeys[i]);
            this.addRenderableWidget(Button.builder(
                    label,
                    btn -> ClientTweakState.sendEnvironmentAction(
                            HyperTweaksPayloads.C2SEnvironmentControlPayload.ACTION_SET_WEATHER,
                            mode
                    )
            ).bounds(bx, weatherY, weatherBtnWidth, 20).build());
        }

        boolean weatherLocked = ClientTweakState.isEnvWeatherLocked();
        Component weatherLockLabel = Component.translatable(
                "hypertweaks.env.weather.lock",
                Component.translatable(weatherLocked ? "hypertweaks.state.on" : "hypertweaks.state.off")
                        .withStyle(weatherLocked ? ChatFormatting.GREEN : ChatFormatting.GRAY)
        );
        this.addRenderableWidget(Button.builder(
                weatherLockLabel,
                btn -> ClientTweakState.sendEnvironmentAction(
                        HyperTweaksPayloads.C2SEnvironmentControlPayload.ACTION_TOGGLE_WEATHER_LOCK,
                        weatherLocked ? 0L : 1L
                )
        ).bounds(contentLeft + contentWidth - lockWidth, weatherY, lockWidth, 20).build());

        // Back / Done button
        int doneWidth = 96;
        this.addRenderableWidget(Button.builder(
                Component.translatable(this.parent != null ? "gui.back" : "gui.done"),
                btn -> this.onClose()
        ).bounds(this.panelLeft + (PANEL_WIDTH - doneWidth) / 2, this.panelTop + PANEL_HEIGHT - 30, doneWidth, 20).build());
    }

    private long getOverworldTotalTicks() {
        if (this.minecraft == null || this.minecraft.level == null) {
            return 0L;
        }
        return this.minecraft.level.registryAccess()
                .lookup(Registries.WORLD_CLOCK)
                .flatMap(reg -> reg.get(WorldClocks.OVERWORLD))
                .map(clock -> this.minecraft.level.clockManager().getInstance(clock).totalTicks())
                .orElse(0L);
    }

    @Override
    public void tick() {
        super.tick();
        if (!ClientTweakState.isSingleplayerStrict() || !ClientTweakState.isEffectivelyEnabled(TweakId.ENVIRONMENT_CONTROL)) {
            this.onClose();
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        graphics.fill(0, 0, this.width, this.height, 0x88080A10);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        graphics.fill(this.panelLeft, this.panelTop, this.panelLeft + PANEL_WIDTH, this.panelTop + PANEL_HEIGHT, 0xE8121520);
        graphics.outline(this.panelLeft, this.panelTop, PANEL_WIDTH, PANEL_HEIGHT, 0xFF2D354C);

        // Header
        graphics.fill(this.panelLeft + 1, this.panelTop + 1, this.panelLeft + PANEL_WIDTH - 1, this.panelTop + HEADER_HEIGHT, 0xFF191D2C);
        graphics.text(this.font, this.title, this.panelLeft + 14, this.panelTop + 12, 0xFFF2F5FF);

        Component badge = Component.translatable("hypertweaks.env.badge").withStyle(ChatFormatting.GREEN);
        int badgeW = this.font.width(badge);
        graphics.text(this.font, badge, this.panelLeft + PANEL_WIDTH - badgeW - 14, this.panelTop + 12, 0xFFFFFFFF);

        // Time section label & live readout
        int contentLeft = this.panelLeft + 14;
        graphics.text(this.font, Component.translatable("hypertweaks.env.section.time"), contentLeft, this.panelTop + 44, 0xFF7CE8FF);
        long totalTicks = getOverworldTotalTicks();
        long day = Math.floorDiv(totalTicks, 24000L);
        long timeOfDay = Math.floorMod(totalTicks, 24000L);
        int hours = (int) ((timeOfDay / 1000L + 6L) % 24L);
        int minutes = (int) ((timeOfDay % 1000L) * 60L / 1000L);
        String clockStr = String.format(Locale.ROOT, "Day %d - %02d:%02d (%d)", day, hours, minutes, timeOfDay);
        Component timeInfo = Component.translatable("hypertweaks.env.time.current", clockStr).withStyle(ChatFormatting.GRAY);
        int timeInfoW = this.font.width(timeInfo);
        graphics.text(this.font, timeInfo, this.panelLeft + PANEL_WIDTH - timeInfoW - 14, this.panelTop + 44, 0xFFFFFFFF);

        // Divider
        graphics.fill(contentLeft, this.panelTop + 122, this.panelLeft + PANEL_WIDTH - 14, this.panelTop + 123, 0xFF2B3247);

        // Weather section label
        graphics.text(this.font, Component.translatable("hypertweaks.env.section.weather"), contentLeft, this.panelTop + 132, 0xFF7CE8FF);

        // Singleplayer note
        Component note = Component.translatable("hypertweaks.env.singleplayer_note").withStyle(ChatFormatting.DARK_GRAY);
        int noteW = this.font.width(note);
        graphics.text(this.font, note, this.panelLeft + (PANEL_WIDTH - noteW) / 2, this.panelTop + PANEL_HEIGHT - 46, 0xFFFFFFFF);

        super.extractRenderState(graphics);
    }

    @Override
    public boolean isPauseScreen() {
        return this.parent != null && this.parent.isPauseScreen();
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    private static final class TimeSlider extends AbstractSliderButton {

        private static final long MAX_TICK = 23500L;
        private static final long STEP = 500L;
        private long lastAppliedTick;

        TimeSlider(int x, int y, int width, int height, long initialTimeOfDay) {
            super(x, y, width, height, Component.empty(), Math.clamp((double) initialTimeOfDay / MAX_TICK, 0.0, 1.0));
            this.lastAppliedTick = snap(initialTimeOfDay);
            this.updateMessage();
        }

        private static long snap(long raw) {
            long clamped = Math.max(0L, Math.min(MAX_TICK, raw));
            return Math.round((double) clamped / STEP) * STEP;
        }

        private long currentSnappedTick() {
            return snap(Math.round(this.value * MAX_TICK));
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Component.translatable("hypertweaks.env.time.slider", currentSnappedTick()));
        }

        @Override
        protected void applyValue() {
            long snapped = currentSnappedTick();
            if (snapped != this.lastAppliedTick) {
                this.lastAppliedTick = snapped;
                ClientTweakState.sendEnvironmentAction(
                        HyperTweaksPayloads.C2SEnvironmentControlPayload.ACTION_SET_TIME,
                        snapped
                );
            }
        }
    }
}
