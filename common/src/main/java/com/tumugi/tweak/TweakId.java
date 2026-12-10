package com.tumugi.tweak;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.function.DoubleFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public enum TweakId {
    FLIGHT(
            "flight",
            TweakCategory.MOVEMENT,
            true,
            0.05,
            0.05,
            0.30,
            0.01,
            v -> String.format(Locale.ROOT, "x%.1f", v / 0.05)
    ),
    SPEED_BOOST(
            "speed_boost",
            TweakCategory.MOVEMENT,
            true,
            1.5,
            1.0,
            4.0,
            0.1,
            v -> String.format(Locale.ROOT, "x%.1f", v)
    ),
    NO_FALL(
            "no_fall",
            TweakCategory.MOVEMENT,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> ""
    ),
    STEP_ASSIST(
            "step_assist",
            TweakCategory.MOVEMENT,
            true,
            1.2,
            1.0,
            3.0,
            0.2,
            v -> String.format(Locale.ROOT, "%.1f blocks", v)
    ),
    GOD_MODE(
            "god_mode",
            TweakCategory.PLAYER,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> ""
    ),
    NO_HUNGER(
            "no_hunger",
            TweakCategory.PLAYER,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> ""
    ),
    FULLBRIGHT(
            "fullbright",
            TweakCategory.PLAYER,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> ""
    ),
    XRAY(
            "xray",
            TweakCategory.PLAYER,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> ""
    ),
    ITEM_MAGNET(
            "item_magnet",
            TweakCategory.UTILITY,
            true,
            10.0,
            4.0,
            24.0,
            1.0,
            v -> String.format(Locale.ROOT, "%.0f blocks", v)
    ),
    EXTENDED_REACH(
            "extended_reach",
            TweakCategory.UTILITY,
            true,
            4.0,
            1.0,
            16.0,
            1.0,
            v -> String.format(Locale.ROOT, "+%.0f blocks", v)
    ),
    FAST_BREAK(
            "fast_break",
            TweakCategory.UTILITY,
            true,
            3.0,
            1.5,
            10.0,
            0.5,
            v -> String.format(Locale.ROOT, "x%.1f", v)
    ),
    VEIN_MINE(
            "vein_mine",
            TweakCategory.UTILITY,
            true,
            64.0,
            8.0,
            128.0,
            8.0,
            v -> String.format(Locale.ROOT, "%.0f blocks", v)
    ),
    VEIN_MINE_ALL(
            "vein_mine_all",
            TweakCategory.UTILITY,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> ""
    ),
    AREA_MINE(
            "area_mine",
            TweakCategory.UTILITY,
            true,
            3.0,
            3.0,
            7.0,
            2.0,
            v -> {
                int size = (int) Math.round(v);
                return size + "x" + size;
            }
    );

    private static final Map<String, TweakId> BY_ID = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(TweakId::id, Function.identity()));

    private final String id;
    private final TweakCategory category;
    private final boolean hasParameter;
    private final double defaultValue;
    private final double minValue;
    private final double maxValue;
    private final double step;
    private final DoubleFunction<String> formatter;

    TweakId(
            String id,
            TweakCategory category,
            boolean hasParameter,
            double defaultValue,
            double minValue,
            double maxValue,
            double step,
            DoubleFunction<String> formatter
    ) {
        this.id = id;
        this.category = category;
        this.hasParameter = hasParameter;
        this.defaultValue = defaultValue;
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.step = step;
        this.formatter = formatter;
    }

    public String id() {
        return this.id;
    }

    public TweakCategory category() {
        return this.category;
    }

    public boolean hasParameter() {
        return this.hasParameter;
    }

    public double defaultValue() {
        return this.defaultValue;
    }

    public double minValue() {
        return this.minValue;
    }

    public double maxValue() {
        return this.maxValue;
    }

    public double step() {
        return this.step;
    }

    public double clampAndSnap(double value) {
        if (!this.hasParameter) {
            return 0.0;
        }
        double clamped = Math.max(this.minValue, Math.min(this.maxValue, value));
        if (this.step > 0.0) {
            double steps = Math.round((clamped - this.minValue) / this.step);
            clamped = this.minValue + steps * this.step;
            clamped = Math.max(this.minValue, Math.min(this.maxValue, clamped));
            // Clean floating point noise
            clamped = Math.round(clamped * 1000.0) / 1000.0;
        }
        return clamped;
    }

    public String formatValue(double value) {
        return this.formatter.apply(this.clampAndSnap(value));
    }

    public long bit() {
        return 1L << this.ordinal();
    }

    public Component displayName() {
        return Component.translatable("hypertweaks.tweak." + this.id);
    }

    public Component description() {
        return Component.translatable("hypertweaks.tweak." + this.id + ".desc");
    }

    public Component parameterLabel() {
        return Component.translatable("hypertweaks.param." + this.id);
    }

    public String keyMappingName() {
        return "key.hypertweaks.toggle." + this.id;
    }

    public static @Nullable TweakId byId(String id) {
        return BY_ID.get(id);
    }
}
