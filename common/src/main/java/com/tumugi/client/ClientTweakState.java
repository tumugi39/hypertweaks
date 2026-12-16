package com.tumugi.client;

import com.tumugi.client.gui.HyperTweaksScreen;
import com.tumugi.config.ClientConfig;
import com.tumugi.network.HyperTweaksPayloads;
import com.tumugi.platform.Services;
import com.tumugi.tweak.PlayerTweakData;
import com.tumugi.tweak.TweakId;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

public final class ClientTweakState {

    private static boolean serverHandshakeReceived = false;
    private static boolean serverAllowed = false;
    private static boolean singleplayer = false;
    private static long allowedMask = 0L;
    private static long unlockedMask = 0L;
    private static boolean restoredThisSession = false;
    private static volatile long effectiveMask = 0L;
    private static final PlayerTweakData ACTIVE_DATA = new PlayerTweakData();

    private ClientTweakState() {
    }

    public static boolean hasHandshake() {
        return serverHandshakeReceived;
    }

    public static boolean isServerAllowed() {
        return serverHandshakeReceived && serverAllowed;
    }

    public static boolean isSingleplayer() {
        return singleplayer;
    }

    public static boolean isAllowed(TweakId id) {
        return serverHandshakeReceived && serverAllowed && (allowedMask & id.bit()) != 0L;
    }

    public static boolean isUnlocked(TweakId id) {
        return serverHandshakeReceived && (unlockedMask & id.bit()) != 0L;
    }

    public static boolean isUsable(TweakId id) {
        return isAllowed(id) && isUnlocked(id);
    }

    public static boolean isEffectivelyEnabled(TweakId id) {
        return (effectiveMask & id.bit()) != 0L;
    }

    private static void updateEffectiveMask() {
        effectiveMask = (serverHandshakeReceived && serverAllowed) ? (ACTIVE_DATA.toMask() & allowedMask & unlockedMask) : 0L;
    }

    public static double getValue(TweakId id) {
        if (!id.hasParameter()) {
            return 0.0;
        }
        return serverHandshakeReceived ? ACTIVE_DATA.getValue(id) : ClientConfig.getSavedValue(id);
    }

    public static void onPermissionSync(HyperTweaksPayloads.S2CPermissionSyncPayload payload) {
        boolean xrayBefore = isEffectivelyEnabled(TweakId.XRAY);
        boolean firstHandshake = !serverHandshakeReceived;
        serverHandshakeReceived = true;
        serverAllowed = payload.serverAllowed();
        singleplayer = payload.singleplayer();
        allowedMask = payload.allowedMask();
        unlockedMask = payload.unlockedMask();

        long usableMask = allowedMask & unlockedMask;
        ACTIVE_DATA.applyMask(payload.activeMask() & usableMask);
        ACTIVE_DATA.applyValueMap(payload.values());
        updateEffectiveMask();

        if (firstHandshake && serverAllowed && ClientConfig.isAutoRestoreOnJoin() && !restoredThisSession) {
            restoredThisSession = true;
            long desiredMask = ClientConfig.getSavedEnabledMask() & usableMask;
            if (desiredMask != 0L || !ClientConfig.getSavedValueMap().isEmpty()) {
                Services.PLATFORM.sendToServer(new HyperTweaksPayloads.C2SBatchSyncPayload(
                        desiredMask,
                        ClientConfig.getSavedValueMap()
                ));
            }
        }

        reloadChunksIfXRayChanged(xrayBefore);

        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.screen() instanceof HyperTweaksScreen screen) {
            screen.refreshFromState();
        }
    }

    public static void onDisconnect() {
        boolean xrayBefore = isEffectivelyEnabled(TweakId.XRAY);
        serverHandshakeReceived = false;
        serverAllowed = false;
        singleplayer = false;
        allowedMask = 0L;
        unlockedMask = 0L;
        restoredThisSession = false;
        ACTIVE_DATA.clearEnabled();
        updateEffectiveMask();
        XRayHighlightRenderer.invalidateCache();
        reloadChunksIfXRayChanged(xrayBefore);
    }

    public static void toggleTweak(TweakId id, boolean showOverlay) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (!serverHandshakeReceived) {
            if (showOverlay && player != null) {
                player.sendOverlayMessage(Component.translatable("hypertweaks.message.locked_no_server").withStyle(ChatFormatting.RED));
            }
            return;
        }
        if (!serverAllowed) {
            if (showOverlay && player != null) {
                player.sendOverlayMessage(Component.translatable("hypertweaks.message.locked_no_permission").withStyle(ChatFormatting.RED));
            }
            return;
        }
        if (!isAllowed(id)) {
            if (showOverlay && player != null) {
                player.sendOverlayMessage(Component.translatable("hypertweaks.message.locked_disabled_by_server", id.displayName()).withStyle(ChatFormatting.RED));
            }
            return;
        }
        if (!isUnlocked(id)) {
            if (showOverlay && player != null) {
                player.sendOverlayMessage(Component.translatable(
                        "hypertweaks.message.locked_not_unlocked",
                        id.displayName(),
                        id.unlockTier().requirementText()
                ).withStyle(ChatFormatting.GOLD));
            }
            return;
        }

        boolean xrayBefore = isEffectivelyEnabled(TweakId.XRAY);
        boolean newState = !ACTIVE_DATA.isEnabled(id);
        double value = id.hasParameter() ? ClientConfig.getSavedValue(id) : 0.0;
        ACTIVE_DATA.setEnabled(id, newState);
        if (id.hasParameter()) {
            ACTIVE_DATA.setValue(id, value);
        }
        ClientConfig.setSavedEnabled(id, newState);
        updateEffectiveMask();
        Services.PLATFORM.sendToServer(new HyperTweaksPayloads.C2STweakUpdatePayload(id.id(), newState, value));
        reloadChunksIfXRayChanged(xrayBefore);

        if (showOverlay && player != null) {
            Component stateText = Component.translatable(newState ? "hypertweaks.state.on" : "hypertweaks.state.off")
                    .withStyle(newState ? ChatFormatting.GREEN : ChatFormatting.GRAY);
            player.sendOverlayMessage(Component.translatable("hypertweaks.message.toggled", id.displayName(), stateText));
        }
    }

    public static void setTweakValue(TweakId id, double rawValue) {
        if (!id.hasParameter()) {
            return;
        }
        double snapped = id.clampAndSnap(rawValue);
        ClientConfig.setSavedValue(id, snapped);
        if (!isUsable(id)) {
            return;
        }
        ACTIVE_DATA.setValue(id, snapped);
        Services.PLATFORM.sendToServer(new HyperTweaksPayloads.C2STweakUpdatePayload(
                id.id(),
                ACTIVE_DATA.isEnabled(id),
                snapped
        ));
    }

    public static void disableAll() {
        boolean xrayBefore = isEffectivelyEnabled(TweakId.XRAY);
        ClientConfig.clearAllSavedEnabled();
        if (!isServerAllowed()) {
            return;
        }
        ACTIVE_DATA.clearEnabled();
        updateEffectiveMask();
        Services.PLATFORM.sendToServer(new HyperTweaksPayloads.C2SBatchSyncPayload(
                0L,
                ClientConfig.getSavedValueMap()
        ));
        reloadChunksIfXRayChanged(xrayBefore);
    }

    public static void reloadChunksIfXRayActive() {
        if (!isEffectivelyEnabled(TweakId.XRAY)) {
            return;
        }
        triggerChunkReload();
    }

    private static void reloadChunksIfXRayChanged(boolean xrayBefore) {
        if (xrayBefore == isEffectivelyEnabled(TweakId.XRAY)) {
            return;
        }
        XRayHighlightRenderer.invalidateCache();
        triggerChunkReload();
    }

    private static void triggerChunkReload() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.levelExtractor != null) {
            mc.execute(() -> {
                if (mc.level != null) {
                    mc.levelExtractor.allChanged();
                }
            });
        }
    }
}
