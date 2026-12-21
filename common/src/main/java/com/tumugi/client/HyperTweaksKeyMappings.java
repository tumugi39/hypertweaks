package com.tumugi.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.tumugi.client.gui.HyperTweaksScreen;
import com.tumugi.tweak.TweakId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public final class HyperTweaksKeyMappings {

    public static final String CATEGORY = "key.category.hypertweaks.general";

    private static KeyMapping openGuiKey;
    private static KeyMapping teleportUseKey;
    private static final Map<TweakId, KeyMapping> TOGGLE_KEYS = new EnumMap<>(TweakId.class);
    private static final Map<TweakId, KeyMapping> OPEN_KEYS = new EnumMap<>(TweakId.class);
    private static final List<KeyMapping> ALL_KEYS = new ArrayList<>();

    private HyperTweaksKeyMappings() {
    }

    public static List<KeyMapping> init() {
        if (!ALL_KEYS.isEmpty()) {
            return Collections.unmodifiableList(ALL_KEYS);
        }
        openGuiKey = new KeyMapping(
                "key.hypertweaks.open_gui",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_H,
                CATEGORY
        );
        ALL_KEYS.add(openGuiKey);

        teleportUseKey = new KeyMapping(
                "key.hypertweaks.use.teleport",
                InputConstants.Type.KEYSYM,
                InputConstants.UNKNOWN.getValue(),
                CATEGORY
        );
        ALL_KEYS.add(teleportUseKey);

        for (TweakId id : TweakId.values()) {
            KeyMapping key = new KeyMapping(
                    id.keyMappingName(),
                    InputConstants.Type.KEYSYM,
                    InputConstants.UNKNOWN.getValue(),
                    CATEGORY
            );
            TOGGLE_KEYS.put(id, key);
            ALL_KEYS.add(key);

            if (id.hasOpenAction()) {
                KeyMapping openKey = new KeyMapping(
                        id.openKeyMappingName(),
                        InputConstants.Type.KEYSYM,
                        InputConstants.UNKNOWN.getValue(),
                        CATEGORY
                );
                OPEN_KEYS.put(id, openKey);
                ALL_KEYS.add(openKey);
            }
        }
        return Collections.unmodifiableList(ALL_KEYS);
    }

    public static void onClientTick(Minecraft minecraft) {
        if (openGuiKey == null || minecraft.player == null) {
            return;
        }
        if (minecraft.screen != null) {
            return;
        }
        while (openGuiKey.consumeClick()) {
            minecraft.setScreen(new HyperTweaksScreen());
        }
        if (teleportUseKey != null) {
            while (teleportUseKey.consumeClick()) {
                ClientTweakState.triggerTeleport();
            }
        }
        for (Map.Entry<TweakId, KeyMapping> entry : TOGGLE_KEYS.entrySet()) {
            while (entry.getValue().consumeClick()) {
                ClientTweakState.toggleTweak(entry.getKey(), true);
            }
        }
        for (Map.Entry<TweakId, KeyMapping> entry : OPEN_KEYS.entrySet()) {
            while (entry.getValue().consumeClick()) {
                ClientTweakState.openTweakMenu(entry.getKey(), null, true);
            }
        }
    }
}
