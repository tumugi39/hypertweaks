package com.tumugi.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.tumugi.Constants;
import com.tumugi.config.ServerConfig;
import com.tumugi.tweak.TweakId;
import com.tumugi.tweak.TweakUnlockTier;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.level.storage.LevelResource;

public final class PlayerUnlockStore {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = Constants.MOD_ID + "-unlocks.json";

    private static Path filePath;
    private static StoreData data = new StoreData();
    private static boolean dirty = false;

    private PlayerUnlockStore() {
    }

    public static synchronized void load(MinecraftServer server) {
        data = new StoreData();
        dirty = false;
        filePath = server.getWorldPath(LevelResource.ROOT).resolve("data").resolve(FILE_NAME);
        if (Files.exists(filePath)) {
            try {
                String json = Files.readString(filePath, StandardCharsets.UTF_8);
                StoreData loaded = GSON.fromJson(json, StoreData.class);
                if (loaded != null) {
                    if (loaded.sanitize()) {
                        dirty = true;
                    }
                    data = loaded;
                }
            } catch (Exception e) {
                Constants.LOG.error("Failed to load player unlocks from {}, starting fresh", filePath, e);
                data = new StoreData();
            }
        }
    }

    public static synchronized void clear() {
        data = new StoreData();
        filePath = null;
        dirty = false;
    }

    public static synchronized void saveIfDirty() {
        if (!dirty || filePath == null) {
            return;
        }
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            Files.writeString(filePath, GSON.toJson(data), StandardCharsets.UTF_8);
            dirty = false;
        } catch (IOException e) {
            Constants.LOG.error("Failed to save player unlocks to {}", filePath, e);
        }
    }

    public static synchronized long getPersistedUnlockedMask(UUID uuid) {
        long mask = ServerConfig.getAlwaysUnlockedMask();
        List<String> unlockedIds = data.playerUnlocks.get(uuid.toString());
        if (unlockedIds == null) {
            return mask;
        }
        for (String idStr : unlockedIds) {
            if (idStr == null) {
                continue;
            }
            TweakId id = TweakId.byId(idStr);
            if (id != null) {
                mask |= id.bit();
            }
        }
        return mask;
    }

    public static synchronized long grantUnlocks(UUID uuid, long candidateMask) {
        long existing = getPersistedUnlockedMask(uuid);
        long newlyUnlocked = candidateMask & ~existing;
        if (newlyUnlocked == 0L) {
            return 0L;
        }
        List<String> unlockedIds = data.playerUnlocks.computeIfAbsent(uuid.toString(), ignored -> new ArrayList<>());
        for (TweakId id : TweakId.values()) {
            if (ServerConfig.requiresUnlock(id) && (newlyUnlocked & id.bit()) != 0L && !unlockedIds.contains(id.id())) {
                unlockedIds.add(id.id());
            }
        }
        dirty = true;
        saveIfDirty();
        return newlyUnlocked;
    }

    public static synchronized int getHighestPhase(UUID uuid) {
        Integer stored = data.highestPhases.get(uuid.toString());
        int highest = stored == null ? 0 : Math.max(0, Math.min(TweakUnlockTier.MAX_PHASE, stored));
        List<String> unlockedIds = data.playerUnlocks.get(uuid.toString());
        if (unlockedIds != null) {
            for (String idStr : unlockedIds) {
                if (idStr == null) {
                    continue;
                }
                TweakId id = TweakId.byId(idStr);
                if (id != null) {
                    int phase = ServerConfig.getTweakPhase(id);
                    if (phase > highest) {
                        highest = phase;
                    }
                }
            }
        }
        return highest;
    }

    public static synchronized boolean recordPhaseReached(UUID uuid, int phaseNumber) {
        int clamped = Math.max(0, Math.min(TweakUnlockTier.MAX_PHASE, phaseNumber));
        if (clamped <= 0) {
            return false;
        }
        String key = uuid.toString();
        int current = data.highestPhases.getOrDefault(key, 0);
        if (clamped <= current) {
            return false;
        }
        data.highestPhases.put(key, clamped);
        dirty = true;
        saveIfDirty();
        return true;
    }

    public static synchronized boolean isAdvancementSuppressed(UUID uuid, ResourceLocation advId) {
        List<String> suppressed = data.suppressedAdvancements.get(uuid.toString());
        return suppressed != null && suppressed.contains(advId.toString());
    }

    public static synchronized boolean isEndReturnSuppressed(UUID uuid) {
        return Boolean.TRUE.equals(data.suppressedEndReturns.get(uuid.toString()));
    }

    public static synchronized boolean hasObtainedItem(UUID uuid, String itemId) {
        List<String> obtained = data.obtainedItems.get(uuid.toString());
        return obtained != null && obtained.contains(itemId);
    }

    public static synchronized boolean hasObtainedAnyItem(UUID uuid, List<String> itemIds) {
        if (itemIds == null || itemIds.isEmpty()) {
            return true;
        }
        List<String> obtained = data.obtainedItems.get(uuid.toString());
        if (obtained == null || obtained.isEmpty()) {
            return false;
        }
        for (String itemId : itemIds) {
            if (obtained.contains(itemId)) {
                return true;
            }
        }
        return false;
    }

    public static synchronized boolean recordObtainedItem(UUID uuid, String itemId) {
        if (itemId == null || itemId.isBlank()) {
            return false;
        }
        List<String> obtained = data.obtainedItems.computeIfAbsent(uuid.toString(), ignored -> new ArrayList<>());
        if (obtained.contains(itemId)) {
            return false;
        }
        obtained.add(itemId);
        dirty = true;
        saveIfDirty();
        return true;
    }

    public static synchronized boolean isItemStatSuppressed(UUID uuid, String itemId) {
        List<String> suppressed = data.suppressedItemStats.get(uuid.toString());
        return suppressed != null && suppressed.contains(itemId);
    }

    public static synchronized boolean isEnvTimeLocked() {
        return data.envTimeLocked;
    }

    public static synchronized void setEnvTimeLocked(boolean locked) {
        if (data.envTimeLocked != locked) {
            data.envTimeLocked = locked;
            dirty = true;
            saveIfDirty();
        }
    }

    public static synchronized boolean isEnvWeatherLocked() {
        return data.envWeatherLocked;
    }

    public static synchronized void setEnvWeatherLocked(boolean locked) {
        if (data.envWeatherLocked != locked) {
            data.envWeatherLocked = locked;
            dirty = true;
            saveIfDirty();
        }
    }

    public static synchronized void pruneSuppressedAdvancements(UUID uuid, Predicate<ResourceLocation> stillDonePredicate) {
        String key = uuid.toString();
        List<String> suppressed = data.suppressedAdvancements.get(key);
        if (suppressed == null || suppressed.isEmpty()) {
            return;
        }
        boolean changed = false;
        Iterator<String> it = suppressed.iterator();
        while (it.hasNext()) {
            ResourceLocation id = ResourceLocation.tryParse(it.next());
            if (id == null || !stillDonePredicate.test(id)) {
                it.remove();
                changed = true;
            }
        }
        if (suppressed.isEmpty()) {
            data.suppressedAdvancements.remove(key);
            changed = true;
        }
        if (changed) {
            dirty = true;
            saveIfDirty();
        }
    }

    public static synchronized void clearSuppressions(UUID uuid) {
        String key = uuid.toString();
        boolean removedAdv = data.suppressedAdvancements.remove(key) != null;
        boolean removedEnd = data.suppressedEndReturns.remove(key) != null;
        boolean removedItems = data.suppressedItemStats.remove(key) != null;
        if (removedAdv || removedEnd || removedItems) {
            dirty = true;
            saveIfDirty();
        }
    }

    public static synchronized void resetPlayer(MinecraftServer server, ServerPlayer player) {
        String key = player.getUUID().toString();
        data.playerUnlocks.remove(key);
        data.highestPhases.remove(key);
        data.obtainedItems.remove(key);

        List<String> suppressedAdv = new ArrayList<>();
        for (ResourceLocation advId : ServerConfig.getAllConfiguredAdvancements()) {
            AdvancementHolder holder = server.getAdvancements().get(advId);
            if (holder != null && player.getAdvancements().getOrStartProgress(holder).isDone()) {
                suppressedAdv.add(advId.toString());
            }
        }
        if (suppressedAdv.isEmpty()) {
            data.suppressedAdvancements.remove(key);
        } else {
            data.suppressedAdvancements.put(key, suppressedAdv);
        }

        List<String> suppressedItems = new ArrayList<>();
        for (TweakId id : TweakId.values()) {
            if (!id.hasRequiredItems()) {
                continue;
            }
            for (String itemIdStr : id.requiredItemIds()) {
                ResourceLocation itemId = ResourceLocation.tryParse(itemIdStr);
                if (itemId == null) {
                    continue;
                }
                var itemOpt = BuiltInRegistries.ITEM.getOptional(itemId);
                if (itemOpt.isPresent()) {
                    var item = itemOpt.get();
                    if (player.getStats().getValue(Stats.ITEM_CRAFTED.get(item)) > 0
                            || player.getStats().getValue(Stats.ITEM_PICKED_UP.get(item)) > 0
                            || player.getStats().getValue(Stats.ITEM_USED.get(item)) > 0) {
                        if (!suppressedItems.contains(itemIdStr)) {
                            suppressedItems.add(itemIdStr);
                        }
                    }
                }
            }
        }
        if (suppressedItems.isEmpty()) {
            data.suppressedItemStats.remove(key);
        } else {
            data.suppressedItemStats.put(key, suppressedItems);
        }

        if (player.seenCredits) {
            data.suppressedEndReturns.put(key, true);
        } else {
            data.suppressedEndReturns.remove(key);
        }

        dirty = true;
        saveIfDirty();
    }

    private static final class StoreData {
        public Map<String, List<String>> playerUnlocks = new LinkedHashMap<>();
        public Map<String, Integer> highestPhases = new LinkedHashMap<>();
        public Map<String, List<String>> suppressedAdvancements = new LinkedHashMap<>();
        public Map<String, Boolean> suppressedEndReturns = new LinkedHashMap<>();
        public Map<String, List<String>> obtainedItems = new LinkedHashMap<>();
        public Map<String, List<String>> suppressedItemStats = new LinkedHashMap<>();
        public boolean envTimeLocked = false;
        public boolean envWeatherLocked = false;

        private boolean sanitize() {
            boolean modified = false;
            if (this.playerUnlocks == null) {
                this.playerUnlocks = new LinkedHashMap<>();
                modified = true;
            } else {
                for (Map.Entry<String, List<String>> entry : this.playerUnlocks.entrySet()) {
                    if (entry.getValue() == null) {
                        entry.setValue(new ArrayList<>());
                        modified = true;
                    }
                }
            }
            if (this.highestPhases == null) {
                this.highestPhases = new LinkedHashMap<>();
                modified = true;
            } else {
                Map<String, Integer> normalizedPhases = new LinkedHashMap<>();
                for (Map.Entry<String, Integer> entry : this.highestPhases.entrySet()) {
                    if (entry.getKey() == null || entry.getValue() == null) {
                        modified = true;
                        continue;
                    }
                    int raw = entry.getValue();
                    int clamped = Math.max(TweakUnlockTier.MIN_PHASE, Math.min(TweakUnlockTier.MAX_PHASE, raw));
                    if (clamped != raw) {
                        modified = true;
                    }
                    normalizedPhases.put(entry.getKey(), clamped);
                }
                this.highestPhases = normalizedPhases;
            }
            if (this.suppressedAdvancements == null) {
                this.suppressedAdvancements = new LinkedHashMap<>();
                modified = true;
            } else {
                for (Map.Entry<String, List<String>> entry : this.suppressedAdvancements.entrySet()) {
                    if (entry.getValue() == null) {
                        entry.setValue(new ArrayList<>());
                        modified = true;
                    }
                }
            }
            if (this.suppressedEndReturns == null) {
                this.suppressedEndReturns = new LinkedHashMap<>();
                modified = true;
            }
            if (this.obtainedItems == null) {
                this.obtainedItems = new LinkedHashMap<>();
                modified = true;
            } else {
                for (Map.Entry<String, List<String>> entry : this.obtainedItems.entrySet()) {
                    if (entry.getValue() == null) {
                        entry.setValue(new ArrayList<>());
                        modified = true;
                    }
                }
            }
            if (this.suppressedItemStats == null) {
                this.suppressedItemStats = new LinkedHashMap<>();
                modified = true;
            } else {
                for (Map.Entry<String, List<String>> entry : this.suppressedItemStats.entrySet()) {
                    if (entry.getValue() == null) {
                        entry.setValue(new ArrayList<>());
                        modified = true;
                    }
                }
            }
            return modified;
        }
    }
}
