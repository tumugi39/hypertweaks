package com.tumugi.tweak;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

public enum TweakUnlockTier {
    NONE(0, "none", null),
    PHASE_1(1, "phase_1", Identifier.withDefaultNamespace("story/mine_stone")),
    PHASE_2(2, "phase_2", Identifier.withDefaultNamespace("story/smelt_iron")),
    PHASE_3(3, "phase_3", Identifier.withDefaultNamespace("story/mine_diamond"));

    private static final Map<String, TweakUnlockTier> BY_ID = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(TweakUnlockTier::id, Function.identity()));

    private final int phaseNumber;
    private final String id;
    private final @Nullable Identifier advancementId;

    TweakUnlockTier(int phaseNumber, String id, @Nullable Identifier advancementId) {
        this.phaseNumber = phaseNumber;
        this.id = id;
        this.advancementId = advancementId;
    }

    public int phaseNumber() {
        return this.phaseNumber;
    }

    public String id() {
        return this.id;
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

    public boolean matchesAdvancement(MinecraftServer server, ServerPlayer player) {
        if (this.advancementId == null) {
            return true;
        }
        AdvancementHolder holder = server.getAdvancements().get(this.advancementId);
        return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    public boolean matchesInventory(ServerPlayer player) {
        return switch (this) {
            case NONE -> true;
            case PHASE_1 -> player.getInventory().contains(
                    stack -> stack.is(ItemTags.STONE_TOOL_MATERIALS)
                            || stack.is(ItemTags.STONE_CRAFTING_MATERIALS)
                            || stack.is(Items.STONE)
            );
            case PHASE_2 -> player.getInventory().contains(stack -> stack.is(Items.IRON_INGOT));
            case PHASE_3 -> player.getInventory().contains(stack -> stack.is(Items.DIAMOND));
        };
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
}
