package com.tumugi.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.tumugi.Constants;
import com.tumugi.network.HyperTweaksPayloads;
import com.tumugi.platform.Services;
import com.tumugi.server.PlayerUnlockStore;
import com.tumugi.tweak.TweakId;
import com.tumugi.tweak.TweakUnlockTier;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;

public final class ServerConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = Constants.MOD_ID + "-server.json";

    private static volatile Data data = createDefaultData();

    private ServerConfig() {
    }

    private static Data createDefaultData() {
        Data defaults = new Data();
        defaults.sanitize();
        return defaults;
    }

    public static void load() {
        Path path = Services.PLATFORM.getConfigDir().resolve(FILE_NAME);
        if (Files.exists(path)) {
            try {
                String json = Files.readString(path, StandardCharsets.UTF_8);
                Data loaded = GSON.fromJson(json, Data.class);
                if (loaded != null) {
                    boolean migrated = loaded.sanitize();
                    data = loaded;
                    if (migrated) {
                        save();
                    }
                    return;
                }
            } catch (Exception e) {
                Constants.LOG.error("Failed to load server config from {}, using defaults", path, e);
                data = createDefaultData();
                return;
            }
        }
        data = createDefaultData();
        save();
    }

    public static ReloadResult reload() {
        Path path = Services.PLATFORM.getConfigDir().resolve(FILE_NAME);
        if (!Files.exists(path)) {
            data = createDefaultData();
            save();
            return new ReloadResult(true, null);
        }
        try {
            String json = Files.readString(path, StandardCharsets.UTF_8);
            Data loaded = GSON.fromJson(json, Data.class);
            if (loaded == null) {
                return new ReloadResult(false, "Config file is empty or invalid JSON");
            }
            boolean migrated = loaded.sanitize();
            data = loaded;
            if (migrated) {
                save();
            }
            return new ReloadResult(true, null);
        } catch (Exception e) {
            Constants.LOG.error("Failed to reload server config from {}", path, e);
            String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            return new ReloadResult(false, msg);
        }
    }

    public static ReloadResult resetPhasesToDefaults() {
        Data current = data;
        Data updated = new Data();
        updated.allowSingleplayerOwner = current.allowSingleplayerOwner;
        updated.requireUnlockInSurvival = current.requireUnlockInSurvival;
        updated.allowCurseDisenchantInSurvival = current.allowCurseDisenchantInSurvival;
        updated.requiredPermissionLevel = current.requiredPermissionLevel;
        updated.maxChunkLoadersPerPlayer = current.maxChunkLoadersPerPlayer;
        updated.allowedPlayers = current.allowedPlayers != null ? new ArrayList<>(current.allowedPlayers) : new ArrayList<>();
        updated.disabledTweaks = current.disabledTweaks != null ? new ArrayList<>(current.disabledTweaks) : new ArrayList<>();
        updated.tweakPhases = new LinkedHashMap<>();
        updated.phaseConditions = new LinkedHashMap<>();
        updated.sanitize();

        Path path = Services.PLATFORM.getConfigDir().resolve(FILE_NAME);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.writeString(path, GSON.toJson(updated), StandardCharsets.UTF_8);
            data = updated;
            return new ReloadResult(true, null);
        } catch (IOException e) {
            Constants.LOG.error("Failed to save server config to {}", path, e);
            String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            return new ReloadResult(false, msg);
        }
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
        Data current = data;
        if (server.isSingleplayer() && current.allowSingleplayerOwner && server.isSingleplayerOwner(player.nameAndId())) {
            return true;
        }
        if (current.requiredPermissionLevel <= 0) {
            return true;
        }
        int clampedLevel = Math.max(0, Math.min(4, current.requiredPermissionLevel));
        Permission required = new Permission.HasCommandLevel(PermissionLevel.byId(clampedLevel));
        if (player.permissions().hasPermission(required)) {
            return true;
        }
        String uuid = player.getStringUUID();
        String name = player.getScoreboardName();
        for (String allowed : current.allowedPlayers) {
            if (allowed != null && (allowed.equalsIgnoreCase(uuid) || allowed.equalsIgnoreCase(name))) {
                return true;
            }
        }
        return false;
    }

    public static boolean isStrictSingleplayer(MinecraftServer server) {
        return server.isSingleplayer() && !server.isPublished();
    }

    public static long getAllowedMask(MinecraftServer server, ServerPlayer player) {
        if (!canUseTweaks(server, player)) {
            return 0L;
        }
        boolean strictSingleplayer = isStrictSingleplayer(server);
        Set<String> disabled = new HashSet<>();
        for (String entry : data.disabledTweaks) {
            if (entry != null) {
                disabled.add(entry.toLowerCase(Locale.ROOT));
            }
        }
        long mask = 0L;
        for (TweakId id : TweakId.values()) {
            if (id.isSingleplayerOnly() && !strictSingleplayer) {
                continue;
            }
            if (!disabled.contains(id.id())) {
                mask |= id.bit();
            }
        }
        return mask;
    }

    public static boolean isItemDuplicatorDisabled() {
        return isFeatureDisabled("item_duplicator");
    }

    public static boolean canUseItemDuplicator(MinecraftServer server, ServerPlayer player) {
        return canUseTweaks(server, player) && !isItemDuplicatorDisabled();
    }

    public static boolean isTrashCanDisabled() {
        return isFeatureDisabled("trash_can");
    }

    public static boolean canUseTrashCan(MinecraftServer server, ServerPlayer player) {
        return canUseTweaks(server, player) && !isTrashCanDisabled();
    }

    public static boolean isDisenchantingTableDisabled() {
        return isFeatureDisabled("disenchanting_table");
    }

    public static boolean canUseDisenchantingTable(MinecraftServer server, ServerPlayer player) {
        return canUseTweaks(server, player) && !isDisenchantingTableDisabled();
    }

    public static boolean isXpStorageDisabled() {
        return isFeatureDisabled("xp_storage");
    }

    public static boolean canUseXpStorage(MinecraftServer server, ServerPlayer player) {
        return canUseTweaks(server, player) && !isXpStorageDisabled();
    }

    public static boolean isSpawnBlockerDisabled() {
        return isFeatureDisabled("spawn_blocker");
    }

    public static boolean canUseSpawnBlocker(MinecraftServer server, ServerPlayer player) {
        return canUseTweaks(server, player) && !isSpawnBlockerDisabled();
    }

    public static boolean isChunkLoaderDisabled() {
        return isFeatureDisabled("chunk_loader");
    }

    public static boolean canUseChunkLoader(MinecraftServer server, ServerPlayer player) {
        return canUseTweaks(server, player) && !isChunkLoaderDisabled();
    }

    public static int getMaxChunkLoadersPerPlayer() {
        return data.maxChunkLoadersPerPlayer == null ? 4 : data.maxChunkLoadersPerPlayer;
    }

    public static boolean isTweakDisabled(TweakId id) {
        return isFeatureDisabled(id.id());
    }

    private static boolean isFeatureDisabled(String featureId) {
        for (String entry : data.disabledTweaks) {
            if (entry != null && entry.equalsIgnoreCase(featureId)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isRequireUnlockInSurvival() {
        return data.requireUnlockInSurvival;
    }

    public static boolean isAllowCurseDisenchantInSurvival() {
        return data.allowCurseDisenchantInSurvival;
    }

    public static int getTweakPhase(TweakId id) {
        Integer configured = data.tweakPhases.get(id.id());
        if (configured == null) {
            return id.defaultUnlockTier().phaseNumber();
        }
        return Math.max(TweakUnlockTier.MIN_PHASE, Math.min(TweakUnlockTier.MAX_PHASE, configured));
    }

    public static TweakUnlockTier getTweakTier(TweakId id) {
        return TweakUnlockTier.byPhaseNumberClamped(getTweakPhase(id));
    }

    public static boolean requiresUnlock(TweakId id) {
        return getTweakPhase(id) > 0;
    }

    public static long getAlwaysUnlockedMask() {
        long mask = 0L;
        for (TweakId id : TweakId.values()) {
            if (!requiresUnlock(id)) {
                mask |= id.bit();
            }
        }
        return mask;
    }

    public static long getMaskUpToPhase(int maxPhase) {
        if (maxPhase <= 0) {
            return 0L;
        }
        long mask = 0L;
        for (TweakId id : TweakId.values()) {
            int phase = getTweakPhase(id);
            if (phase > 0 && phase <= maxPhase) {
                mask |= id.bit();
            }
        }
        return mask;
    }

    public static Map<String, Integer> getTweakPhaseMap() {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (TweakId id : TweakId.values()) {
            map.put(id.id(), getTweakPhase(id));
        }
        return map;
    }

    public static PhaseCondition getPhaseCondition(TweakUnlockTier tier) {
        if (!tier.requiresUnlock()) {
            return new PhaseCondition();
        }
        PhaseCondition condition = data.phaseConditions.get(tier.id());
        if (condition == null) {
            PhaseCondition fallback = PhaseCondition.defaultFor(tier);
            fallback.sanitizeAndCompile();
            return fallback;
        }
        return condition;
    }

    public static List<Identifier> getAllConfiguredAdvancements() {
        List<Identifier> result = new ArrayList<>();
        for (TweakUnlockTier tier : TweakUnlockTier.values()) {
            if (!tier.requiresUnlock()) {
                continue;
            }
            for (Identifier advId : getPhaseCondition(tier).compiledAdvancements()) {
                if (!result.contains(advId)) {
                    result.add(advId);
                }
            }
        }
        return result;
    }

    public static boolean matchesPhaseCondition(MinecraftServer server, ServerPlayer player, TweakUnlockTier tier) {
        if (!tier.requiresUnlock()) {
            return true;
        }
        PhaseCondition condition = getPhaseCondition(tier);
        if (condition.matchesInventory(player)) {
            return true;
        }
        for (Identifier advId : condition.compiledAdvancements()) {
            if (PlayerUnlockStore.isAdvancementSuppressed(player.getUUID(), advId)) {
                continue;
            }
            AdvancementHolder holder = server.getAdvancements().get(advId);
            if (holder != null && player.getAdvancements().getOrStartProgress(holder).isDone()) {
                return true;
            }
        }
        if (condition.requireEndReturn && player.seenCredits && !PlayerUnlockStore.isEndReturnSuppressed(player.getUUID())) {
            return true;
        }
        return false;
    }

    public static Map<Integer, HyperTweaksPayloads.PhaseRequirementInfo> getPhaseRequirementSyncMap() {
        Map<Integer, HyperTweaksPayloads.PhaseRequirementInfo> map = new LinkedHashMap<>();
        for (TweakUnlockTier tier : TweakUnlockTier.values()) {
            if (!tier.requiresUnlock()) {
                continue;
            }
            PhaseCondition condition = getPhaseCondition(tier);
            map.put(tier.phaseNumber(), new HyperTweaksPayloads.PhaseRequirementInfo(
                    condition.matchesDefault(tier),
                    condition.description == null ? "" : condition.description.trim(),
                    List.copyOf(condition.items),
                    List.copyOf(condition.itemTags),
                    List.copyOf(condition.advancements),
                    condition.requireEndReturn
            ));
        }
        return map;
    }

    public record ReloadResult(boolean success, @Nullable String errorMessage) {
    }

    public static final class PhaseCondition {
        public List<String> items = new ArrayList<>();
        public List<String> itemTags = new ArrayList<>();
        public List<String> advancements = new ArrayList<>();
        public boolean requireEndReturn = false;
        public String description = "";

        private transient List<Identifier> compiledItems = List.of();
        private transient List<TagKey<Item>> compiledItemTags = List.of();
        private transient List<Identifier> compiledAdvancements = List.of();

        public static PhaseCondition defaultFor(TweakUnlockTier tier) {
            PhaseCondition condition = new PhaseCondition();
            condition.items = new ArrayList<>(tier.defaultItems());
            condition.itemTags = new ArrayList<>(tier.defaultItemTags());
            condition.advancements = new ArrayList<>(tier.defaultAdvancements());
            condition.requireEndReturn = tier.defaultRequireEndReturn();
            condition.description = "";
            condition.sanitizeAndCompile();
            return condition;
        }

        private boolean sanitizeAndCompile() {
            boolean modified = false;
            if (this.items == null) {
                this.items = new ArrayList<>();
                modified = true;
            }
            if (this.itemTags == null) {
                this.itemTags = new ArrayList<>();
                modified = true;
            }
            if (this.advancements == null) {
                this.advancements = new ArrayList<>();
                modified = true;
            }
            if (this.description == null) {
                this.description = "";
                modified = true;
            }

            List<Identifier> parsedItems = new ArrayList<>();
            List<String> cleanedItems = new ArrayList<>();
            for (String raw : this.items) {
                if (raw == null || raw.isBlank()) {
                    modified = true;
                    continue;
                }
                String trimmed = raw.trim();
                Identifier id = Identifier.tryParse(trimmed);
                if (id != null) {
                    cleanedItems.add(id.toString());
                    if (!id.toString().equals(raw)) {
                        modified = true;
                    }
                    parsedItems.add(id);
                } else {
                    Constants.LOG.warn("Ignoring invalid item ID in server phaseConditions: '{}'", raw);
                    cleanedItems.add(trimmed);
                }
            }
            this.items = cleanedItems;
            this.compiledItems = List.copyOf(parsedItems);

            List<TagKey<Item>> parsedTags = new ArrayList<>();
            List<String> cleanedTags = new ArrayList<>();
            for (String raw : this.itemTags) {
                if (raw == null || raw.isBlank()) {
                    modified = true;
                    continue;
                }
                String trimmed = raw.trim();
                String normalized = trimmed.startsWith("#") ? trimmed.substring(1).trim() : trimmed;
                Identifier id = Identifier.tryParse(normalized);
                if (id != null) {
                    cleanedTags.add(id.toString());
                    if (!id.toString().equals(raw)) {
                        modified = true;
                    }
                    parsedTags.add(TagKey.create(Registries.ITEM, id));
                } else {
                    Constants.LOG.warn("Ignoring invalid item tag in server phaseConditions: '{}'", raw);
                    cleanedTags.add(trimmed);
                }
            }
            this.itemTags = cleanedTags;
            this.compiledItemTags = List.copyOf(parsedTags);

            List<Identifier> parsedAdvancements = new ArrayList<>();
            List<String> cleanedAdvancements = new ArrayList<>();
            for (String raw : this.advancements) {
                if (raw == null || raw.isBlank()) {
                    modified = true;
                    continue;
                }
                String trimmed = raw.trim();
                Identifier id = Identifier.tryParse(trimmed);
                if (id != null) {
                    cleanedAdvancements.add(id.toString());
                    if (!id.toString().equals(raw)) {
                        modified = true;
                    }
                    parsedAdvancements.add(id);
                } else {
                    Constants.LOG.warn("Ignoring invalid advancement ID in server phaseConditions: '{}'", raw);
                    cleanedAdvancements.add(trimmed);
                }
            }
            this.advancements = cleanedAdvancements;
            this.compiledAdvancements = List.copyOf(parsedAdvancements);

            return modified;
        }

        public List<Identifier> compiledItems() {
            return this.compiledItems;
        }

        public List<TagKey<Item>> compiledItemTags() {
            return this.compiledItemTags;
        }

        public List<Identifier> compiledAdvancements() {
            return this.compiledAdvancements;
        }

        public boolean matchesInventory(ServerPlayer player) {
            for (Identifier itemId : this.compiledItems) {
                var itemOpt = BuiltInRegistries.ITEM.getOptional(itemId);
                if (itemOpt.isPresent()) {
                    Item targetItem = itemOpt.get();
                    if (player.getInventory().contains(stack -> stack.is(targetItem))) {
                        return true;
                    }
                }
            }
            for (TagKey<Item> tag : this.compiledItemTags) {
                if (player.getInventory().contains(stack -> stack.is(tag))) {
                    return true;
                }
            }
            return false;
        }

        public boolean matchesDefault(TweakUnlockTier tier) {
            return this.items.equals(tier.defaultItems())
                    && this.itemTags.equals(tier.defaultItemTags())
                    && this.advancements.equals(tier.defaultAdvancements())
                    && this.requireEndReturn == tier.defaultRequireEndReturn();
        }
    }

    public static final class Data {
        public boolean allowSingleplayerOwner = true;
        public boolean requireUnlockInSurvival = true;
        public boolean allowCurseDisenchantInSurvival = false;
        public int requiredPermissionLevel = 2;
        public Integer maxChunkLoadersPerPlayer = 4;
        public List<String> allowedPlayers = new ArrayList<>();
        public List<String> disabledTweaks = new ArrayList<>();
        public Map<String, Integer> tweakPhases = new LinkedHashMap<>();
        public Map<String, PhaseCondition> phaseConditions = new LinkedHashMap<>();

        private boolean sanitize() {
            boolean modified = false;
            if (this.requiredPermissionLevel < 0) {
                this.requiredPermissionLevel = 0;
                modified = true;
            } else if (this.requiredPermissionLevel > 4) {
                this.requiredPermissionLevel = 4;
                modified = true;
            }
            if (this.maxChunkLoadersPerPlayer == null) {
                this.maxChunkLoadersPerPlayer = 4;
                modified = true;
            } else if (this.maxChunkLoadersPerPlayer < -1) {
                this.maxChunkLoadersPerPlayer = -1;
                modified = true;
            }
            if (this.allowedPlayers == null) {
                this.allowedPlayers = new ArrayList<>();
                modified = true;
            }
            if (this.disabledTweaks == null) {
                this.disabledTweaks = new ArrayList<>();
                modified = true;
            }

            if (this.tweakPhases == null) {
                this.tweakPhases = new LinkedHashMap<>();
                modified = true;
            }
            Map<String, Integer> normalizedTweakPhases = new LinkedHashMap<>();
            for (Map.Entry<String, Integer> entry : this.tweakPhases.entrySet()) {
                if (entry.getKey() == null || entry.getValue() == null) {
                    modified = true;
                    continue;
                }
                String key = entry.getKey().trim().toLowerCase(Locale.ROOT);
                if (!key.equals(entry.getKey())) {
                    modified = true;
                }
                int clamped = Math.max(TweakUnlockTier.MIN_PHASE, Math.min(TweakUnlockTier.MAX_PHASE, entry.getValue()));
                if (clamped != entry.getValue()) {
                    modified = true;
                }
                normalizedTweakPhases.put(key, clamped);
            }
            for (TweakId id : TweakId.values()) {
                if (!normalizedTweakPhases.containsKey(id.id())) {
                    normalizedTweakPhases.put(id.id(), id.defaultUnlockTier().phaseNumber());
                    modified = true;
                }
            }
            this.tweakPhases = normalizedTweakPhases;

            if (this.phaseConditions == null) {
                this.phaseConditions = new LinkedHashMap<>();
                modified = true;
            }
            Map<String, PhaseCondition> rawConditions = new LinkedHashMap<>();
            for (Map.Entry<String, PhaseCondition> entry : this.phaseConditions.entrySet()) {
                if (entry.getKey() == null || entry.getValue() == null) {
                    modified = true;
                    continue;
                }
                String key = entry.getKey().trim().toLowerCase(Locale.ROOT);
                if (key.length() == 1 && Character.isDigit(key.charAt(0))) {
                    key = "phase_" + key;
                    modified = true;
                } else if (!key.equals(entry.getKey())) {
                    modified = true;
                }
                rawConditions.put(key, entry.getValue());
            }

            Map<String, PhaseCondition> normalizedConditions = new LinkedHashMap<>();
            for (TweakUnlockTier tier : TweakUnlockTier.values()) {
                if (!tier.requiresUnlock()) {
                    continue;
                }
                PhaseCondition condition = rawConditions.get(tier.id());
                if (condition == null) {
                    condition = PhaseCondition.defaultFor(tier);
                    modified = true;
                } else if (condition.sanitizeAndCompile()) {
                    modified = true;
                }
                normalizedConditions.put(tier.id(), condition);
            }
            if (!normalizedConditions.keySet().equals(rawConditions.keySet())) {
                modified = true;
            }
            this.phaseConditions = normalizedConditions;
            return modified;
        }
    }
}
