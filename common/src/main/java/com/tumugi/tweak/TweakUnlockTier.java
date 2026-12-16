package com.tumugi.tweak;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public enum TweakUnlockTier {
    NONE(0, "none", List.of(), List.of(), List.of(), false),
    PHASE_1(
            1,
            "phase_1",
            List.of("minecraft:stone"),
            List.of("minecraft:stone_tool_materials", "minecraft:stone_crafting_materials"),
            List.of("minecraft:story/mine_stone"),
            false
    ),
    PHASE_2(
            2,
            "phase_2",
            List.of("minecraft:iron_ingot"),
            List.of(),
            List.of("minecraft:story/smelt_iron"),
            false
    ),
    PHASE_3(
            3,
            "phase_3",
            List.of("minecraft:diamond"),
            List.of(),
            List.of("minecraft:story/mine_diamond"),
            false
    ),
    PHASE_4(
            4,
            "phase_4",
            List.of("minecraft:netherite_ingot"),
            List.of(),
            List.of(),
            true
    ),
    PHASE_5(
            5,
            "phase_5",
            List.of("minecraft:elytra"),
            List.of(),
            List.of("minecraft:end/elytra"),
            false
    );

    public static final int MIN_PHASE = 0;
    public static final int MAX_PHASE = 5;

    private static final Map<String, TweakUnlockTier> BY_ID = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(TweakUnlockTier::id, Function.identity()));

    private final int phaseNumber;
    private final String id;
    private final List<String> defaultItems;
    private final List<String> defaultItemTags;
    private final List<String> defaultAdvancements;
    private final boolean defaultRequireEndReturn;

    TweakUnlockTier(
            int phaseNumber,
            String id,
            List<String> defaultItems,
            List<String> defaultItemTags,
            List<String> defaultAdvancements,
            boolean defaultRequireEndReturn
    ) {
        this.phaseNumber = phaseNumber;
        this.id = id;
        this.defaultItems = defaultItems;
        this.defaultItemTags = defaultItemTags;
        this.defaultAdvancements = defaultAdvancements;
        this.defaultRequireEndReturn = defaultRequireEndReturn;
    }

    public int phaseNumber() {
        return this.phaseNumber;
    }

    public String id() {
        return this.id;
    }

    public List<String> defaultItems() {
        return this.defaultItems;
    }

    public List<String> defaultItemTags() {
        return this.defaultItemTags;
    }

    public List<String> defaultAdvancements() {
        return this.defaultAdvancements;
    }

    public boolean defaultRequireEndReturn() {
        return this.defaultRequireEndReturn;
    }

    public boolean requiresUnlock() {
        return this.phaseNumber > 0;
    }

    public Component phaseLabel() {
        return this == NONE
                ? Component.empty()
                : Component.translatable("hypertweaks.phase." + this.id);
    }

    public Component requirementText() {
        return this == NONE
                ? Component.empty()
                : Component.translatable("hypertweaks.unlock." + this.id);
    }

    public static @Nullable TweakUnlockTier byId(String id) {
        return BY_ID.get(id);
    }

    public static TweakUnlockTier byPhaseNumber(int phaseNumber) {
        for (TweakUnlockTier tier : values()) {
            if (tier.phaseNumber == phaseNumber) {
                return tier;
            }
        }
        return NONE;
    }

    public static TweakUnlockTier byPhaseNumberClamped(int phaseNumber) {
        int clamped = Math.max(MIN_PHASE, Math.min(MAX_PHASE, phaseNumber));
        return byPhaseNumber(clamped);
    }
}
