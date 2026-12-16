package com.tumugi.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.tumugi.Constants;
import com.tumugi.platform.Services;
import com.tumugi.tweak.TweakId;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;

public final class ServerConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = Constants.MOD_ID + "-server.json";

    private static Data data = new Data();

    private ServerConfig() {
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
                    return;
                }
            } catch (Exception e) {
                Constants.LOG.error("Failed to load server config from {}, using defaults", path, e);
            }
        }
        data = new Data();
        save();
    }

    public static void save() {
        Path path = Services.PLATFORM.getConfigDir().resolve(FILE_NAME);
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(data), StandardCharsets.UTF_8);
        } catch (IOException e) {
            Constants.LOG.error("Failed to save server config to {}", path, e);
        }
    }

    public static boolean canUseTweaks(MinecraftServer server, ServerPlayer player) {
        if (server.isSingleplayer() && data.allowSingleplayerOwner && server.isSingleplayerOwner(player.nameAndId())) {
            return true;
        }
        if (data.requiredPermissionLevel <= 0) {
            return true;
        }
        int clampedLevel = Math.max(0, Math.min(4, data.requiredPermissionLevel));
        Permission required = new Permission.HasCommandLevel(PermissionLevel.byId(clampedLevel));
        if (player.permissions().hasPermission(required)) {
            return true;
        }
        String uuid = player.getStringUUID();
        String name = player.getScoreboardName();
        for (String allowed : data.allowedPlayers) {
            if (allowed != null && (allowed.equalsIgnoreCase(uuid) || allowed.equalsIgnoreCase(name))) {
                return true;
            }
        }
        return false;
    }

    public static long getAllowedMask(MinecraftServer server, ServerPlayer player) {
        if (!canUseTweaks(server, player)) {
            return 0L;
        }
        Set<String> disabled = new HashSet<>();
        for (String entry : data.disabledTweaks) {
            if (entry != null) {
                disabled.add(entry.toLowerCase(Locale.ROOT));
            }
        }
        long mask = 0L;
        for (TweakId id : TweakId.values()) {
            if (!disabled.contains(id.id())) {
                mask |= id.bit();
            }
        }
        return mask;
    }

    public static boolean isItemDuplicatorDisabled() {
        for (String entry : data.disabledTweaks) {
            if (entry != null && entry.equalsIgnoreCase("item_duplicator")) {
                return true;
            }
        }
        return false;
    }

    public static boolean canUseItemDuplicator(MinecraftServer server, ServerPlayer player) {
        return canUseTweaks(server, player) && !isItemDuplicatorDisabled();
    }

    public static boolean isTrashCanDisabled() {
        for (String entry : data.disabledTweaks) {
            if (entry != null && entry.equalsIgnoreCase("trash_can")) {
                return true;
            }
        }
        return false;
    }

    public static boolean canUseTrashCan(MinecraftServer server, ServerPlayer player) {
        return canUseTweaks(server, player) && !isTrashCanDisabled();
    }

    public static boolean isDisenchantingTableDisabled() {
        for (String entry : data.disabledTweaks) {
            if (entry != null && entry.equalsIgnoreCase("disenchanting_table")) {
                return true;
            }
        }
        return false;
    }

    public static boolean canUseDisenchantingTable(MinecraftServer server, ServerPlayer player) {
        return canUseTweaks(server, player) && !isDisenchantingTableDisabled();
    }

    public static boolean isXpStorageDisabled() {
        for (String entry : data.disabledTweaks) {
            if (entry != null && entry.equalsIgnoreCase("xp_storage")) {
                return true;
            }
        }
        return false;
    }

    public static boolean canUseXpStorage(MinecraftServer server, ServerPlayer player) {
        return canUseTweaks(server, player) && !isXpStorageDisabled();
    }

    public static boolean isRequireUnlockInSurvival() {
        return data.requireUnlockInSurvival;
    }

    public static boolean isAllowCurseDisenchantInSurvival() {
        return data.allowCurseDisenchantInSurvival;
    }

    public static final class Data {
        public boolean allowSingleplayerOwner = true;
        public boolean requireUnlockInSurvival = true;
        public boolean allowCurseDisenchantInSurvival = false;
        public int requiredPermissionLevel = 2;
        public List<String> allowedPlayers = new ArrayList<>();
        public List<String> disabledTweaks = new ArrayList<>();

        private void sanitize() {
            if (this.requiredPermissionLevel < 0) {
                this.requiredPermissionLevel = 0;
            } else if (this.requiredPermissionLevel > 4) {
                this.requiredPermissionLevel = 4;
            }
            if (this.allowedPlayers == null) {
                this.allowedPlayers = new ArrayList<>();
            }
            if (this.disabledTweaks == null) {
                this.disabledTweaks = new ArrayList<>();
            }
        }
    }
}
