package com.tumugi.tweak;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.DoubleFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public enum TweakId {
    FLIGHT(
            "flight",
            TweakCategory.MOVEMENT,
            TweakUnlockTier.PHASE_2,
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
            TweakUnlockTier.PHASE_1,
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
            TweakUnlockTier.PHASE_2,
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
            TweakUnlockTier.NONE,
            true,
            1.2,
            1.0,
            3.0,
            0.2,
            v -> String.format(Locale.ROOT, "%.1f blocks", v)
    ),
    TELEPORT(
            "teleport",
            TweakCategory.MOVEMENT,
            TweakUnlockTier.PHASE_3,
            true,
            32.0,
            8.0,
            128.0,
            8.0,
            v -> String.format(Locale.ROOT, "%.0f blocks", v)
    ),
    ATTACK_DAMAGE(
            "attack_damage",
            TweakCategory.COMBAT,
            TweakUnlockTier.PHASE_2,
            true,
            2.0,
            1.5,
            10.0,
            0.5,
            v -> String.format(Locale.ROOT, "x%.1f", v)
    ),
    ATTACK_SPEED(
            "attack_speed",
            TweakCategory.COMBAT,
            TweakUnlockTier.PHASE_3,
            true,
            2.0,
            1.5,
            5.0,
            0.5,
            v -> String.format(Locale.ROOT, "x%.1f", v)
    ),
    FAST_CHARGE(
            "fast_charge",
            TweakCategory.COMBAT,
            TweakUnlockTier.PHASE_2,
            true,
            2.0,
            1.5,
            5.0,
            0.5,
            v -> String.format(Locale.ROOT, "x%.1f", v)
    ),
    XP_BOOST(
            "xp_boost",
            TweakCategory.COMBAT,
            TweakUnlockTier.PHASE_3,
            true,
            2.0,
            2.0,
            10.0,
            1.0,
            v -> String.format(Locale.ROOT, "x%.0f", v)
    ),
    DROP_BOOST(
            "drop_boost",
            TweakCategory.COMBAT,
            TweakUnlockTier.PHASE_3,
            true,
            2.0,
            2.0,
            5.0,
            1.0,
            v -> String.format(Locale.ROOT, "x%.0f", v)
    ),
    MOB_STEALTH(
            "mob_stealth",
            TweakCategory.COMBAT,
            TweakUnlockTier.PHASE_3,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> ""
    ),
    NO_KNOCKBACK(
            "no_knockback",
            TweakCategory.COMBAT,
            TweakUnlockTier.PHASE_2,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> ""
    ),
    GOD_MODE(
            "god_mode",
            TweakCategory.PLAYER,
            TweakUnlockTier.PHASE_4,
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
            TweakUnlockTier.PHASE_2,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> ""
    ),
    KEEP_INVENTORY(
            "keep_inventory",
            TweakCategory.PLAYER,
            TweakUnlockTier.NONE,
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
            TweakUnlockTier.NONE,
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
            TweakUnlockTier.PHASE_1,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> ""
    ),
    CLEAR_VISION(
            "clear_vision",
            TweakCategory.PLAYER,
            TweakUnlockTier.PHASE_2,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> ""
    ),
    UNBREAKABLE(
            "unbreakable",
            TweakCategory.PLAYER,
            TweakUnlockTier.PHASE_4,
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
            TweakUnlockTier.NONE,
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
            TweakUnlockTier.PHASE_2,
            true,
            4.0,
            1.0,
            15.0,
            1.0,
            v -> String.format(Locale.ROOT, "+%.0f blocks", v)
    ),
    FAST_BREAK(
            "fast_break",
            TweakCategory.UTILITY,
            TweakUnlockTier.PHASE_2,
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
            TweakUnlockTier.NONE,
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
            TweakUnlockTier.PHASE_1,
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
            TweakUnlockTier.PHASE_2,
            true,
            3.0,
            3.0,
            7.0,
            2.0,
            v -> {
                int size = (int) Math.round(v);
                return size + "x" + size;
            }
    ),
    RIGHT_CLICK_HARVEST(
            "right_click_harvest",
            TweakCategory.UTILITY,
            TweakUnlockTier.NONE,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> ""
    ),
    AUTO_SMELT(
            "auto_smelt",
            TweakCategory.UTILITY,
            TweakUnlockTier.PHASE_2,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> ""
    ),
    AUTO_REFILL(
            "auto_refill",
            TweakCategory.UTILITY,
            TweakUnlockTier.PHASE_1,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> ""
    ),
    SMELTING_BOOST(
            "smelting_boost",
            TweakCategory.UTILITY,
            TweakUnlockTier.PHASE_2,
            true,
            4.0,
            2.0,
            10.0,
            1.0,
            v -> String.format(Locale.ROOT, "x%.0f", v)
    ),
    GROWTH_BOOST(
            "growth_boost",
            TweakCategory.UTILITY,
            TweakUnlockTier.PHASE_2,
            true,
            4.0,
            2.0,
            10.0,
            1.0,
            v -> String.format(Locale.ROOT, "x%.0f", v)
    ),
    DIRECT_CRAFTING_TABLE(
            "direct_crafting_table",
            TweakCategory.UTILITY,
            TweakUnlockTier.PHASE_1,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> "",
            List.of("minecraft:crafting_table"),
            false,
            true
    ),
    DIRECT_ANVIL(
            "direct_anvil",
            TweakCategory.UTILITY,
            TweakUnlockTier.PHASE_3,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> "",
            List.of("minecraft:anvil", "minecraft:chipped_anvil", "minecraft:damaged_anvil"),
            false,
            true
    ),
    DIRECT_ENDER_CHEST(
            "direct_ender_chest",
            TweakCategory.UTILITY,
            TweakUnlockTier.PHASE_3,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> "",
            List.of("minecraft:ender_chest"),
            false,
            true
    ),
    ENVIRONMENT_CONTROL(
            "environment_control",
            TweakCategory.UTILITY,
            TweakUnlockTier.PHASE_4,
            false,
            0.0,
            0.0,
            0.0,
            0.0,
            v -> "",
            List.of(),
            true,
            true
    );

    private static final Map<String, TweakId> BY_ID = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(TweakId::id, Function.identity()));
    private static final long ALL_MASK;
    private static final long ALWAYS_UNLOCKED_MASK;

    static {
        long all = 0L;
        long always = 0L;
        for (TweakId id : values()) {
            all |= id.bit();
            if (!id.requiresUnlock()) {
                always |= id.bit();
            }
        }
        ALL_MASK = all;
        ALWAYS_UNLOCKED_MASK = always;
    }

    private final String id;
    private final TweakCategory category;
    private final TweakUnlockTier unlockTier;
    private final boolean hasParameter;
    private final double defaultValue;
    private final double minValue;
    private final double maxValue;
    private final double step;
    private final DoubleFunction<String> formatter;
    private final List<String> requiredItemIds;
    private final boolean singleplayerOnly;
    private final boolean hasOpenAction;

    TweakId(
            String id,
            TweakCategory category,
            TweakUnlockTier unlockTier,
            boolean hasParameter,
            double defaultValue,
            double minValue,
            double maxValue,
            double step,
            DoubleFunction<String> formatter
    ) {
        this(id, category, unlockTier, hasParameter, defaultValue, minValue, maxValue, step, formatter, List.of(), false, false);
    }

    TweakId(
            String id,
            TweakCategory category,
            TweakUnlockTier unlockTier,
            boolean hasParameter,
            double defaultValue,
            double minValue,
            double maxValue,
            double step,
            DoubleFunction<String> formatter,
            List<String> requiredItemIds,
            boolean singleplayerOnly,
            boolean hasOpenAction
    ) {
        this.id = id;
        this.category = category;
        this.unlockTier = unlockTier;
        this.hasParameter = hasParameter;
        this.defaultValue = defaultValue;
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.step = step;
        this.formatter = formatter;
        this.requiredItemIds = requiredItemIds;
        this.singleplayerOnly = singleplayerOnly;
        this.hasOpenAction = hasOpenAction;
    }

    public String id() {
        return this.id;
    }

    public TweakCategory category() {
        return this.category;
    }

    public TweakUnlockTier unlockTier() {
        return this.unlockTier;
    }

    public TweakUnlockTier defaultUnlockTier() {
        return this.unlockTier;
    }

    public boolean requiresUnlock() {
        return this.unlockTier.requiresUnlock();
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

    public List<String> requiredItemIds() {
        return this.requiredItemIds;
    }

    public boolean hasRequiredItems() {
        return !this.requiredItemIds.isEmpty();
    }

    public boolean isSingleplayerOnly() {
        return this.singleplayerOnly;
    }

    public boolean hasOpenAction() {
        return this.hasOpenAction;
    }

    public String openKeyMappingName() {
        return "key.hypertweaks.open." + this.id;
    }

    public Component requiredItemRequirementText() {
        return Component.translatable("hypertweaks.unlock.item." + this.id);
    }

    public static @Nullable TweakId byId(String id) {
        return BY_ID.get(id);
    }

    public static long allMask() {
        return ALL_MASK;
    }

    public static long alwaysUnlockedMask() {
        return ALWAYS_UNLOCKED_MASK;
    }

    public static long maskForTier(TweakUnlockTier tier) {
        long mask = 0L;
        for (TweakId id : values()) {
            if (id.unlockTier == tier) {
                mask |= id.bit();
            }
        }
        return mask;
    }

    public static long maskUpToPhase(int maxPhase) {
        if (maxPhase <= 0) {
            return 0L;
        }
        long mask = 0L;
        for (TweakId id : values()) {
            int phase = id.unlockTier.phaseNumber();
            if (phase > 0 && phase <= maxPhase) {
                mask |= id.bit();
            }
        }
        return mask;
    }
}
