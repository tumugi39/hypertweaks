package com.tumugi.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.tumugi.Constants;
import com.tumugi.client.ClientTweakState;
import com.tumugi.client.XRayBlocks;
import com.tumugi.client.XRayHighlightRenderer;
import com.tumugi.platform.Services;
import com.tumugi.tweak.TweakId;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ClientConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = Constants.MOD_ID + "-client.json";

    private static Data data = new Data();

    private ClientConfig() {
    }

    public static void load() {
        Path path = Services.PLATFORM.getConfigDir().resolve(FILE_NAME);
        if (Files.exists(path)) {
            try {
                String json = Files.readString(path, StandardCharsets.UTF_8);
                Data loaded = GSON.fromJson(json, Data.class);
                if (loaded != null) {
                    loaded.sanitize();
                    data = loaded;
                    XRayBlocks.reloadFromConfig();
                    return;
                }
            } catch (Exception e) {
                Constants.LOG.error("Failed to load client config from {}, using defaults", path, e);
            }
        }
        data = new Data();
        data.sanitize();
        XRayBlocks.reloadFromConfig();
        save();
    }

    public static void save() {
        Path path = Services.PLATFORM.getConfigDir().resolve(FILE_NAME);
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (IOException e) {
            Constants.LOG.error("Failed to save client config to {}", path, e);
        }
    }

    public static boolean isAutoRestoreOnJoin() {
        return data.autoRestoreOnJoin;
    }

    public static void setAutoRestoreOnJoin(boolean value) {
        data.autoRestoreOnJoin = value;
        save();
    }

    public static boolean isShowUnlockedOnly() {
        return data.showUnlockedOnly;
    }

    public static void setShowUnlockedOnly(boolean value) {
        data.showUnlockedOnly = value;
        save();
    }

    public static boolean isSavedEnabled(TweakId id) {
        return Boolean.TRUE.equals(data.enabledTweaks.get(id.id()));
    }

    public static void setSavedEnabled(TweakId id, boolean enabled) {
        data.enabledTweaks.put(id.id(), enabled);
        save();
    }

    public static void clearAllSavedEnabled() {
        for (TweakId id : TweakId.values()) {
            data.enabledTweaks.put(id.id(), false);
        }
        save();
    }

    public static double getSavedValue(TweakId id) {
        if (!id.hasParameter()) {
            return 0.0;
        }
        Double v = data.tweakValues.get(id.id());
        return v == null ? id.defaultValue() : id.clampAndSnap(v);
    }

    public static void setSavedValue(TweakId id, double value) {
        if (id.hasParameter()) {
            data.tweakValues.put(id.id(), id.clampAndSnap(value));
            save();
        }
    }

    public static long getSavedEnabledMask() {
        long mask = 0L;
        for (TweakId id : TweakId.values()) {
            if (isSavedEnabled(id)) {
                mask |= id.bit();
            }
        }
        return mask;
    }

    public static Map<String, Double> getSavedValueMap() {
        Map<String, Double> map = new LinkedHashMap<>();
        for (TweakId id : TweakId.values()) {
            if (id.hasParameter()) {
                map.put(id.id(), getSavedValue(id));
            }
        }
        return map;
    }

    public static List<String> getXrayBlocks() {
        return Collections.unmodifiableList(data.xrayBlocks);
    }

    public static boolean isXrayHighlightOutlines() {
        return data.xrayHighlightOutlines;
    }

    public static void setXrayHighlightOutlines(boolean enabled) {
        data.xrayHighlightOutlines = enabled;
        save();
        XRayHighlightRenderer.invalidateCache();
    }

    public static boolean isXrayBlockConfigured(String blockId) {
        return data.xrayBlocks.contains(blockId);
    }

    public static void setXrayBlockEnabled(String blockId, boolean enabled) {
        if (enabled) {
            if (!data.xrayBlocks.contains(blockId)) {
                data.xrayBlocks.add(blockId);
            }
        } else {
            data.xrayBlocks.remove(blockId);
        }
        applyXrayConfigChange();
    }

    public static void clearXrayBlocks() {
        data.xrayBlocks.clear();
        applyXrayConfigChange();
    }

    public static void resetXrayBlocksToDefault() {
        data.xrayBlocks = new ArrayList<>(XRayBlocks.DEFAULT_BLOCK_IDS);
        applyXrayConfigChange();
    }

    private static void applyXrayConfigChange() {
        save();
        XRayBlocks.reloadFromConfig();
        XRayHighlightRenderer.invalidateCache();
        ClientTweakState.reloadChunksIfXRayActive();
    }

    public static final class Data {
        public boolean autoRestoreOnJoin = true;
        public boolean showUnlockedOnly = false;
        public boolean xrayHighlightOutlines = true;
        public Map<String, Boolean> enabledTweaks = new LinkedHashMap<>();
        public Map<String, Double> tweakValues = new LinkedHashMap<>();
        public List<String> xrayBlocks = new ArrayList<>(XRayBlocks.DEFAULT_BLOCK_IDS);

        private void sanitize() {
            if (this.enabledTweaks == null) {
                this.enabledTweaks = new LinkedHashMap<>();
            }
            if (this.tweakValues == null) {
                this.tweakValues = new LinkedHashMap<>();
            }
            if (this.xrayBlocks == null) {
                this.xrayBlocks = new ArrayList<>(XRayBlocks.DEFAULT_BLOCK_IDS);
            }
            for (TweakId id : TweakId.values()) {
                this.enabledTweaks.putIfAbsent(id.id(), false);
                if (id.hasParameter()) {
                    double current = this.tweakValues.getOrDefault(id.id(), id.defaultValue());
                    this.tweakValues.put(id.id(), id.clampAndSnap(current));
                }
            }
        }
    }
}
