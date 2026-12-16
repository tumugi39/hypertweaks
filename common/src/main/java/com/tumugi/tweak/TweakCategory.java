package com.tumugi.tweak;

import net.minecraft.network.chat.Component;

public enum TweakCategory {
    ALL("all"),
    MOVEMENT("movement"),
    COMBAT("combat"),
    PLAYER("player"),
    UTILITY("utility");

    private final String id;

    TweakCategory(String id) {
        this.id = id;
    }

    public String id() {
        return this.id;
    }

    public Component label() {
        return Component.translatable("hypertweaks.category." + this.id);
    }
}
