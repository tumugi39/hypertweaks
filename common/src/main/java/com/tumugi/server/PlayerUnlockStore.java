package com.tumugi.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.tumugi.Constants;
import com.tumugi.tweak.TweakId;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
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
        long mask = TweakId.alwaysUnlockedMask();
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
            if (id.requiresUnlock() && (newlyUnlocked & id.bit()) != 0L && !unlockedIds.contains(id.id())) {
                unlockedIds.add(id.id());
            }
        }
        dirty = true;
        saveIfDirty();
        return newlyUnlocked;
    }

    private static final class StoreData {
        public Map<String, List<String>> playerUnlocks = new LinkedHashMap<>();

        private void sanitize() {
            if (this.playerUnlocks == null) {
                this.playerUnlocks = new LinkedHashMap<>();
                return;
            }
            for (Map.Entry<String, List<String>> entry : this.playerUnlocks.entrySet()) {
                if (entry.getValue() == null) {
                    entry.setValue(new ArrayList<>());
                }
            }
        }
    }
}
