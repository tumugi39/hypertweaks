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
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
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
        filePath = server.getWorldPath(LevelResource.DATA).resolve(FILE_NAME);
        if (Files.exists(filePath)) {
            try {
                String json = Files.readString(filePath, StandardCharsets.UTF_8);
                StoreData loaded = GSON.fromJson(json, StoreData.class);
                if (loaded != null) {
                    loaded.sanitize();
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

    public static synchronized boolean isAdvancementSuppressed(UUID uuid, Identifier advId) {
        List<String> suppressed = data.suppressedAdvancements.get(uuid.toString());
        return suppressed != null && suppressed.contains(advId.toString());
    }

    public static synchronized boolean isEndReturnSuppressed(UUID uuid) {
        return Boolean.TRUE.equals(data.suppressedEndReturns.get(uuid.toString()));
    }

    public static synchronized void pruneSuppressedAdvancements(UUID uuid, Predicate<Identifier> stillDonePredicate) {
        String key = uuid.toString();
        List<String> suppressed = data.suppressedAdvancements.get(key);
        if (suppressed == null || suppressed.isEmpty()) {
            return;
        }
        boolean changed = false;
        Iterator<String> it = suppressed.iterator();
        while (it.hasNext()) {
            Identifier id = Identifier.tryParse(it.next());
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
        if (removedAdv || removedEnd) {
            dirty = true;
            saveIfDirty();
        }
    }

    public static synchronized void resetPlayer(MinecraftServer server, ServerPlayer player) {
        String key = player.getUUID().toString();
        data.playerUnlocks.remove(key);
        data.highestPhases.remove(key);

        List<String> suppressedAdv = new ArrayList<>();
        for (Identifier advId : ServerConfig.getAllConfiguredAdvancements()) {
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

        private void sanitize() {
            if (this.playerUnlocks == null) {
                this.playerUnlocks = new LinkedHashMap<>();
            } else {
                for (Map.Entry<String, List<String>> entry : this.playerUnlocks.entrySet()) {
                    if (entry.getValue() == null) {
                        entry.setValue(new ArrayList<>());
                    }
                }
            }
            if (this.highestPhases == null) {
                this.highestPhases = new LinkedHashMap<>();
            }
            if (this.suppressedAdvancements == null) {
                this.suppressedAdvancements = new LinkedHashMap<>();
            } else {
                for (Map.Entry<String, List<String>> entry : this.suppressedAdvancements.entrySet()) {
                    if (entry.getValue() == null) {
                        entry.setValue(new ArrayList<>());
                    }
                }
            }
            if (this.suppressedEndReturns == null) {
                this.suppressedEndReturns = new LinkedHashMap<>();
            }
        }
    }
}
