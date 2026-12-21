package com.tumugi.client;

import com.tumugi.client.gui.EnvironmentControlScreen;
import com.tumugi.client.gui.HyperTweaksScreen;
import com.tumugi.config.ClientConfig;
import com.tumugi.network.HyperTweaksPayloads;
import com.tumugi.platform.Services;
import com.tumugi.tweak.PlayerTweakData;
import com.tumugi.tweak.TweakId;
import com.tumugi.tweak.TweakUnlockTier;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public final class ClientTweakState {

    private static boolean serverHandshakeReceived = false;
    private static boolean serverAllowed = false;
    private static boolean singleplayer = false;
    private static boolean singleplayerStrict = false;
    private static long allowedMask = 0L;
    private static long unlockedMask = 0L;
    private static int highestPhase = 0;
    private static long missingItemMask = 0L;
    private static boolean envTimeLocked = false;
    private static boolean envWeatherLocked = false;
    private static int envWeatherState = 0;
    private static boolean restoredThisSession = false;
    private static volatile long effectiveMask = 0L;
    private static final PlayerTweakData ACTIVE_DATA = new PlayerTweakData();
    private static final Map<TweakId, TweakUnlockTier> SYNCED_TWEAK_TIERS = new EnumMap<>(TweakId.class);
    private static final Map<TweakUnlockTier, HyperTweaksPayloads.PhaseRequirementInfo> SYNCED_PHASE_REQUIREMENTS =
            new EnumMap<>(TweakUnlockTier.class);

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

    public static boolean isSingleplayerStrict() {
        return serverHandshakeReceived && singleplayerStrict;
    }

    public static int getHighestPhase() {
        return highestPhase;
    }

    public static boolean isMissingItem(TweakId id) {
        return serverHandshakeReceived && (missingItemMask & id.bit()) != 0L;
    }

    public static boolean isEnvTimeLocked() {
        return envTimeLocked;
    }

    public static boolean isEnvWeatherLocked() {
        return envWeatherLocked;
    }

    public static int getEnvWeatherState() {
        return envWeatherState;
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

    public static TweakUnlockTier getEffectiveTier(TweakId id) {
        TweakUnlockTier synced = SYNCED_TWEAK_TIERS.get(id);
        return synced != null ? synced : id.defaultUnlockTier();
    }

    public static boolean requiresUnlock(TweakId id) {
        return getEffectiveTier(id).requiresUnlock();
    }

    public static Component getRequirementText(TweakUnlockTier tier) {
        if (!tier.requiresUnlock()) {
            return Component.empty();
        }
        HyperTweaksPayloads.PhaseRequirementInfo info = SYNCED_PHASE_REQUIREMENTS.get(tier);
        if (info == null) {
            return tier.requirementText();
        }
        if (info.customDescription() != null && !info.customDescription().isBlank()) {
            return Component.literal(info.customDescription());
        }
        if (info.isDefault()) {
            return tier.requirementText();
        }
        List<Component> parts = new ArrayList<>();
        for (String itemStr : info.items()) {
            ResourceLocation itemId = ResourceLocation.tryParse(itemStr);
            if (itemId != null) {
                var itemOpt = BuiltInRegistries.ITEM.getOptional(itemId);
                if (itemOpt.isPresent()) {
                    var item = itemOpt.get();
                    parts.add(item.getName(item.getDefaultInstance()));
                    continue;
                }
            }
            parts.add(Component.literal(itemStr));
        }
        for (String tagStr : info.itemTags()) {
            String normalized = tagStr.startsWith("#") ? tagStr : "#" + tagStr;
            parts.add(Component.literal(normalized));
        }
        for (String advStr : info.advancements()) {
            parts.add(Component.literal(advStr));
        }
        if (info.requireEndReturn()) {
            parts.add(Component.translatable("hypertweaks.unlock.condition.end_return"));
        }
        if (parts.isEmpty()) {
            return Component.translatable("hypertweaks.unlock.custom_admin", tier.phaseLabel());
        }
        MutableComponent joined = Component.empty();
        Component separator = Component.translatable("hypertweaks.unlock.condition.separator");
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                joined.append(separator);
            }
            joined.append(parts.get(i));
        }
        return Component.translatable("hypertweaks.unlock.custom", tier.phaseLabel(), joined);
    }

    public static Component getLockRequirementText(TweakId id) {
        TweakUnlockTier tier = getEffectiveTier(id);
        boolean needsPhase = tier.requiresUnlock() && highestPhase < tier.phaseNumber();
        boolean needsItem = id.hasRequiredItems() && isMissingItem(id);
        if (needsPhase && needsItem) {
            return Component.translatable(
                    "hypertweaks.unlock.phase_and_item",
                    getRequirementText(tier),
                    id.requiredItemRequirementText()
            );
        }
        if (needsItem) {
            return id.requiredItemRequirementText();
        }
        if (tier.requiresUnlock()) {
            return getRequirementText(tier);
        }
        return Component.empty();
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
        singleplayerStrict = payload.singleplayerStrict();
        allowedMask = payload.allowedMask();
        unlockedMask = payload.unlockedMask();
        highestPhase = Math.max(TweakUnlockTier.MIN_PHASE, Math.min(TweakUnlockTier.MAX_PHASE, payload.highestPhase()));
        missingItemMask = payload.missingItemMask();
        envTimeLocked = payload.envTimeLocked();
        envWeatherLocked = payload.envWeatherLocked();
        envWeatherState = payload.envWeatherState();

        long usableMask = allowedMask & unlockedMask;
        ACTIVE_DATA.applyMask(payload.activeMask() & usableMask);
        ACTIVE_DATA.applyValueMap(payload.values());

        SYNCED_TWEAK_TIERS.clear();
        if (payload.tweakPhases() != null) {
            for (TweakId id : TweakId.values()) {
                Integer phase = payload.tweakPhases().get(id.id());
                if (phase != null) {
                    SYNCED_TWEAK_TIERS.put(id, TweakUnlockTier.byPhaseNumberClamped(phase));
                }
            }
        }
        SYNCED_PHASE_REQUIREMENTS.clear();
        if (payload.phaseRequirements() != null) {
            for (Map.Entry<Integer, HyperTweaksPayloads.PhaseRequirementInfo> entry : payload.phaseRequirements().entrySet()) {
                TweakUnlockTier tier = TweakUnlockTier.byPhaseNumber(entry.getKey());
                if (tier.requiresUnlock()) {
                    SYNCED_PHASE_REQUIREMENTS.put(tier, entry.getValue());
                }
            }
        }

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
        if (mc.screen instanceof HyperTweaksScreen screen) {
            screen.refreshFromState();
        } else if (mc.screen instanceof EnvironmentControlScreen envScreen) {
            if (!isSingleplayerStrict() || !isEffectivelyEnabled(TweakId.ENVIRONMENT_CONTROL)) {
                envScreen.onClose();
            } else {
                envScreen.refreshFromState();
            }
        }
    }

    public static void onDisconnect() {
        boolean xrayBefore = isEffectivelyEnabled(TweakId.XRAY);
        serverHandshakeReceived = false;
        serverAllowed = false;
        singleplayer = false;
        singleplayerStrict = false;
        allowedMask = 0L;
        unlockedMask = 0L;
        highestPhase = 0;
        missingItemMask = 0L;
        envTimeLocked = false;
        envWeatherLocked = false;
        envWeatherState = 0;
        restoredThisSession = false;
        ACTIVE_DATA.clearEnabled();
        SYNCED_TWEAK_TIERS.clear();
        SYNCED_PHASE_REQUIREMENTS.clear();
        updateEffectiveMask();
        XRayHighlightRenderer.invalidateCache();
        ChunkBorderRenderer.clear();
        reloadChunksIfXRayChanged(xrayBefore);
    }

    public static void toggleTweak(TweakId id, boolean showOverlay) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (!serverHandshakeReceived) {
            if (showOverlay && player != null) {
                player.displayClientMessage(Component.translatable("hypertweaks.message.locked_no_server").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        if (!serverAllowed) {
            if (showOverlay && player != null) {
                player.displayClientMessage(Component.translatable("hypertweaks.message.locked_no_permission").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        if (!isAllowed(id)) {
            if (showOverlay && player != null) {
                if (id.isSingleplayerOnly() && !singleplayerStrict) {
                    player.displayClientMessage(Component.translatable("hypertweaks.message.locked_singleplayer_only", id.displayName()).withStyle(ChatFormatting.RED), true);
                } else {
                    player.displayClientMessage(Component.translatable("hypertweaks.message.locked_disabled_by_server", id.displayName()).withStyle(ChatFormatting.RED), true);
                }
            }
            return;
        }
        if (!isUnlocked(id)) {
            if (showOverlay && player != null) {
                player.displayClientMessage(Component.translatable(
                        "hypertweaks.message.locked_not_unlocked",
                        id.displayName(),
                        getLockRequirementText(id)
                ).withStyle(ChatFormatting.GOLD), true);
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
            player.displayClientMessage(Component.translatable("hypertweaks.message.toggled", id.displayName(), stateText), true);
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

    public static void openTweakMenu(TweakId id, @Nullable Screen parent, boolean showOverlay) {
        if (!id.hasOpenAction()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (!serverHandshakeReceived) {
            if (showOverlay && player != null) {
                player.displayClientMessage(Component.translatable("hypertweaks.message.locked_no_server").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        if (!serverAllowed) {
            if (showOverlay && player != null) {
                player.displayClientMessage(Component.translatable("hypertweaks.message.locked_no_permission").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        if (!isAllowed(id)) {
            if (showOverlay && player != null) {
                if (id.isSingleplayerOnly() && !singleplayerStrict) {
                    player.displayClientMessage(Component.translatable("hypertweaks.message.locked_singleplayer_only", id.displayName()).withStyle(ChatFormatting.RED), true);
                } else {
                    player.displayClientMessage(Component.translatable("hypertweaks.message.locked_disabled_by_server", id.displayName()).withStyle(ChatFormatting.RED), true);
                }
            }
            return;
        }
        if (!isUnlocked(id)) {
            if (showOverlay && player != null) {
                player.displayClientMessage(Component.translatable(
                        "hypertweaks.message.locked_not_unlocked",
                        id.displayName(),
                        getLockRequirementText(id)
                ).withStyle(ChatFormatting.GOLD), true);
            }
            return;
        }
        if (!isEffectivelyEnabled(id)) {
            if (showOverlay && player != null) {
                player.displayClientMessage(Component.translatable("hypertweaks.message.enable_before_open", id.displayName()).withStyle(ChatFormatting.GOLD), true);
            }
            return;
        }
        if (id == TweakId.ENVIRONMENT_CONTROL) {
            mc.setScreen(new EnvironmentControlScreen(parent));
        } else {
            Services.PLATFORM.sendToServer(new HyperTweaksPayloads.C2SOpenDirectMenuPayload(id.id()));
        }
    }

    public static void triggerTeleport() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (!serverHandshakeReceived) {
            if (player != null) {
                player.displayClientMessage(Component.translatable("hypertweaks.message.locked_no_server").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        if (!serverAllowed) {
            if (player != null) {
                player.displayClientMessage(Component.translatable("hypertweaks.message.locked_no_permission").withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        if (!isAllowed(TweakId.TELEPORT)) {
            if (player != null) {
                player.displayClientMessage(Component.translatable("hypertweaks.message.locked_disabled_by_server", TweakId.TELEPORT.displayName()).withStyle(ChatFormatting.RED), true);
            }
            return;
        }
        if (!isUnlocked(TweakId.TELEPORT)) {
            if (player != null) {
                player.displayClientMessage(Component.translatable(
                        "hypertweaks.message.locked_not_unlocked",
                        TweakId.TELEPORT.displayName(),
                        getLockRequirementText(TweakId.TELEPORT)
                ).withStyle(ChatFormatting.GOLD), true);
            }
            return;
        }
        if (!isEffectivelyEnabled(TweakId.TELEPORT)) {
            if (player != null) {
                player.displayClientMessage(Component.translatable("hypertweaks.message.enable_before_use", TweakId.TELEPORT.displayName()).withStyle(ChatFormatting.GOLD), true);
            }
            return;
        }
        Services.PLATFORM.sendToServer(new HyperTweaksPayloads.C2STeleportPayload());
    }

    public static void sendEnvironmentAction(int action, long value) {
        if (!isSingleplayerStrict() || !isEffectivelyEnabled(TweakId.ENVIRONMENT_CONTROL)) {
            return;
        }
        Services.PLATFORM.sendToServer(new HyperTweaksPayloads.C2SEnvironmentControlPayload(action, value));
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
        if (mc.level != null && mc.levelRenderer != null) {
            mc.execute(() -> {
                if (mc.level != null) {
                    mc.levelRenderer.allChanged();
                }
            });
        }
    }
}
