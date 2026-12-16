package com.tumugi.tweak;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

public enum TweakUnlockTier {
    NONE("none", null),
    STONE("stone", Identifier.withDefaultNamespace("story/mine_stone")),
    IRON("iron", Identifier.withDefaultNamespace("story/smelt_iron")),
    DIAMOND("diamond", Identifier.withDefaultNamespace("story/mine_diamond"));

    private final String id;
    private final @Nullable Identifier advancementId;

    TweakUnlockTier(String id, @Nullable Identifier advancementId) {
        this.id = id;
        this.advancementId = advancementId;
    }

    public String id() {
        return this.id;
    }

    public boolean requiresUnlock() {
        return this != NONE;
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
            case STONE -> player.getInventory().contains(
                    stack -> stack.is(ItemTags.STONE_TOOL_MATERIALS)
                            || stack.is(ItemTags.STONE_CRAFTING_MATERIALS)
                            || stack.is(Items.STONE)
            );
            case IRON -> player.getInventory().contains(stack -> stack.is(Items.IRON_INGOT));
            case DIAMOND -> player.getInventory().contains(stack -> stack.is(Items.DIAMOND));
        };
    }
}
