package com.tumugi.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.tumugi.Constants;
import com.tumugi.config.ServerConfig;
import com.tumugi.registry.ModRegistries;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.Nullable;

/**
 * Tracks placed Spawn Blocker and Chunk Loader blocks per dimension and persists them with world data.
 */
public final class ChunkBlockManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = Constants.MOD_ID + "-chunk-blocks.json";
    private static final int VERIFY_INTERVAL_TICKS = 200;

    private static Path filePath;
    private static boolean dirty = false;
    private static boolean serverStarted = false;
    private static boolean chunkLoadersApplied = false;
    private static int verifyTickCounter = 0;

    private static final Map<String, Set<Long>> SPAWN_BLOCKERS_BY_DIM = new LinkedHashMap<>();
    private static final Map<String, Map<Long, Integer>> BLOCKED_CHUNKS_BY_DIM = new HashMap<>();

    private static final Map<String, Map<Long, LoaderEntry>> CHUNK_LOADERS_BY_DIM = new LinkedHashMap<>();
    private static final Map<String, Map<Long, Integer>> FORCED_CHUNKS_BY_DIM = new HashMap<>();

    private ChunkBlockManager() {
    }

    public static synchronized void onServerStarting(MinecraftServer server) {
        clearState();
        filePath = server.getWorldPath(LevelResource.ROOT).resolve("data").resolve(FILE_NAME);
        if (Files.exists(filePath)) {
            try {
                String json = Files.readString(filePath, StandardCharsets.UTF_8);
                StoreData loaded = GSON.fromJson(json, StoreData.class);
                if (loaded != null) {
                    loadFromData(loaded);
                }
            } catch (Exception e) {
                Constants.LOG.error("Failed to load chunk block data from {}, starting fresh", filePath, e);
                clearInMemoryMaps();
            }
        }
    }

    public static synchronized void onServerStarted(MinecraftServer server) {
        serverStarted = true;
        applyAndVerifyOnStart(server);
        saveIfDirty();
    }

    public static synchronized void onServerStopping(MinecraftServer server) {
        saveIfDirty();
        clearState();
    }

    public static synchronized void onServerTick(MinecraftServer server) {
        if (!serverStarted) {
            return;
        }
        verifyTickCounter++;
        if (verifyTickCounter < VERIFY_INTERVAL_TICKS) {
            return;
        }
        verifyTickCounter = 0;
        verifyLoadedBlocks(server);
        saveIfDirty();
    }

    public static synchronized void syncConfig(MinecraftServer server) {
        if (!serverStarted || server == null) {
            return;
        }
        boolean shouldEnableLoaders = !ServerConfig.isChunkLoaderDisabled();
        if (shouldEnableLoaders && !chunkLoadersApplied) {
            applyChunkLoaders(server);
            verifyLoadedBlocks(server);
        } else if (!shouldEnableLoaders && chunkLoadersApplied) {
            releaseAllForcedChunks(server);
        }
        saveIfDirty();
    }

    public static synchronized boolean isSpawnBlocked(ServerLevel level, BlockPos pos) {
        if (ServerConfig.isSpawnBlockerDisabled() || level == null || pos == null) {
            return false;
        }
        return isSpawnBlockedChunkCoord(
                level,
                SectionPos.blockToSectionCoord(pos.getX()),
                SectionPos.blockToSectionCoord(pos.getZ())
        );
    }

    public static synchronized boolean isSpawnBlockedChunk(ServerLevel level, ChunkPos chunkPos) {
        if (ServerConfig.isSpawnBlockerDisabled() || level == null || chunkPos == null) {
            return false;
        }
        return isSpawnBlockedChunkCoord(level, chunkPos.x, chunkPos.z);
    }

    private static boolean isSpawnBlockedChunkCoord(ServerLevel level, int chunkX, int chunkZ) {
        String dim = dimensionId(level);
        Map<Long, Integer> chunks = BLOCKED_CHUNKS_BY_DIM.get(dim);
        if (chunks == null || chunks.isEmpty()) {
            return false;
        }
        return chunks.getOrDefault(packChunkCoord(chunkX, chunkZ), 0) > 0;
    }

    public static synchronized void registerSpawnBlocker(ServerLevel level, BlockPos pos) {
        String dim = dimensionId(level);
        long posLong = pos.asLong();
        Set<Long> positions = SPAWN_BLOCKERS_BY_DIM.computeIfAbsent(dim, ignored -> new LinkedHashSet<>());
        if (positions.add(posLong)) {
            incrementChunkCount(BLOCKED_CHUNKS_BY_DIM, dim, packChunk(pos));
            dirty = true;
            saveIfDirty();
        }
    }

    public static synchronized void unregisterSpawnBlocker(ServerLevel level, BlockPos pos) {
        String dim = dimensionId(level);
        long posLong = pos.asLong();
        Set<Long> positions = SPAWN_BLOCKERS_BY_DIM.get(dim);
        if (positions != null && positions.remove(posLong)) {
            if (positions.isEmpty()) {
                SPAWN_BLOCKERS_BY_DIM.remove(dim);
            }
            decrementChunkCount(BLOCKED_CHUNKS_BY_DIM, dim, packChunk(pos));
            dirty = true;
            saveIfDirty();
        }
    }

    public static synchronized int getChunkLoaderCount(UUID ownerUuid) {
        if (ownerUuid == null) {
            return 0;
        }
        String ownerStr = ownerUuid.toString();
        int count = 0;
        for (Map<Long, LoaderEntry> dimMap : CHUNK_LOADERS_BY_DIM.values()) {
            for (LoaderEntry entry : dimMap.values()) {
                if (ownerStr.equals(entry.ownerUuid())) {
                    count++;
                }
            }
        }
        return count;
    }

    public static synchronized boolean isChunkLoaderRegisteredAt(ServerLevel level, BlockPos pos) {
        String dim = dimensionId(level);
        Map<Long, LoaderEntry> dimMap = CHUNK_LOADERS_BY_DIM.get(dim);
        return dimMap != null && dimMap.containsKey(pos.asLong());
    }

    public static synchronized void registerChunkLoader(ServerLevel level, BlockPos pos, @Nullable UUID ownerUuid) {
        String dim = dimensionId(level);
        long posLong = pos.asLong();
        Map<Long, LoaderEntry> dimMap = CHUNK_LOADERS_BY_DIM.computeIfAbsent(dim, ignored -> new LinkedHashMap<>());
        LoaderEntry existing = dimMap.get(posLong);
        String ownerStr = ownerUuid == null ? (existing != null ? existing.ownerUuid() : "") : ownerUuid.toString();

        if (existing == null) {
            dimMap.put(posLong, new LoaderEntry(pos.getX(), pos.getY(), pos.getZ(), ownerStr));
            if (serverStarted && chunkLoadersApplied && !ServerConfig.isChunkLoaderDisabled()) {
                long chunkKey = packChunk(pos);
                int newCount = incrementChunkCount(FORCED_CHUNKS_BY_DIM, dim, chunkKey);
                if (newCount == 1) {
                    setChunkForced(level, pos, true);
                }
            }
            dirty = true;
            saveIfDirty();
        } else if (!ownerStr.equals(existing.ownerUuid())) {
            dimMap.put(posLong, new LoaderEntry(pos.getX(), pos.getY(), pos.getZ(), ownerStr));
            dirty = true;
            saveIfDirty();
        }
    }

    public static synchronized void unregisterChunkLoader(ServerLevel level, BlockPos pos) {
        String dim = dimensionId(level);
        long posLong = pos.asLong();
        Map<Long, LoaderEntry> dimMap = CHUNK_LOADERS_BY_DIM.get(dim);
        if (dimMap != null && dimMap.remove(posLong) != null) {
            if (dimMap.isEmpty()) {
                CHUNK_LOADERS_BY_DIM.remove(dim);
            }
            long chunkKey = packChunk(pos);
            int remaining = decrementChunkCount(FORCED_CHUNKS_BY_DIM, dim, chunkKey);
            if (remaining <= 0) {
                setChunkForced(level, pos, false);
            }
            dirty = true;
            saveIfDirty();
        } else if (FORCED_CHUNKS_BY_DIM.getOrDefault(dim, Map.of()).getOrDefault(packChunk(pos), 0) <= 0) {
            setChunkForced(level, pos, false);
        }
    }

    private static void applyAndVerifyOnStart(MinecraftServer server) {
        verifyLoadedSpawnBlockers(server);

        if (!ServerConfig.isChunkLoaderDisabled()) {
            applyChunkLoaders(server);
            // Newly forced chunks are now loaded; verify block existence so ghost entries cannot persist.
            verifyAllChunkLoadersWithForceLoad(server);
        } else {
            releaseAllForcedChunks(server);
        }
    }

    private static void applyChunkLoaders(MinecraftServer server) {
        FORCED_CHUNKS_BY_DIM.clear();
        for (Map.Entry<String, Map<Long, LoaderEntry>> dimEntry : CHUNK_LOADERS_BY_DIM.entrySet()) {
            String dim = dimEntry.getKey();
            ServerLevel level = resolveLevel(server, dim);
            if (level == null) {
                continue;
            }
            for (LoaderEntry entry : dimEntry.getValue().values()) {
                BlockPos pos = new BlockPos(entry.x(), entry.y(), entry.z());
                long chunkKey = packChunk(pos);
                int count = incrementChunkCount(FORCED_CHUNKS_BY_DIM, dim, chunkKey);
                if (count == 1) {
                    setChunkForced(level, pos, true);
                }
            }
        }
        chunkLoadersApplied = true;
    }

    private static void releaseAllForcedChunks(MinecraftServer server) {
        for (Map.Entry<String, Map<Long, Integer>> dimEntry : FORCED_CHUNKS_BY_DIM.entrySet()) {
            ServerLevel level = resolveLevel(server, dimEntry.getKey());
            if (level == null) {
                continue;
            }
            for (long chunkKey : dimEntry.getValue().keySet()) {
                setChunkForced(level, unpackChunkX(chunkKey), unpackChunkZ(chunkKey), false);
            }
        }
        // Also ensure any recorded loader chunks aren't left forced from a previous session's level data.
        for (Map.Entry<String, Map<Long, LoaderEntry>> dimEntry : CHUNK_LOADERS_BY_DIM.entrySet()) {
            ServerLevel level = resolveLevel(server, dimEntry.getKey());
            if (level == null) {
                continue;
            }
            Set<Long> seenChunks = new HashSet<>();
            for (LoaderEntry entry : dimEntry.getValue().values()) {
                long chunkKey = packChunk(entry.x(), entry.z());
                if (seenChunks.add(chunkKey)) {
                    setChunkForced(level, unpackChunkX(chunkKey), unpackChunkZ(chunkKey), false);
                }
            }
        }
        FORCED_CHUNKS_BY_DIM.clear();
        chunkLoadersApplied = false;
    }

    private static void verifyLoadedBlocks(MinecraftServer server) {
        verifyLoadedSpawnBlockers(server);
        if (chunkLoadersApplied && !ServerConfig.isChunkLoaderDisabled()) {
            verifyLoadedChunkLoaders(server);
        }
    }

    private static void verifyLoadedSpawnBlockers(MinecraftServer server) {
        Iterator<Map.Entry<String, Set<Long>>> dimIt = SPAWN_BLOCKERS_BY_DIM.entrySet().iterator();
        while (dimIt.hasNext()) {
            Map.Entry<String, Set<Long>> dimEntry = dimIt.next();
            String dim = dimEntry.getKey();
            ServerLevel level = resolveLevel(server, dim);
            if (level == null) {
                continue;
            }
            Iterator<Long> posIt = dimEntry.getValue().iterator();
            while (posIt.hasNext()) {
                long posLong = posIt.next();
                BlockPos pos = BlockPos.of(posLong);
                if (level.isLoaded(pos) && !level.getBlockState(pos).is(ModRegistries.spawnBlockerBlock())) {
                    posIt.remove();
                    decrementChunkCount(BLOCKED_CHUNKS_BY_DIM, dim, packChunk(pos));
                    dirty = true;
                }
            }
            if (dimEntry.getValue().isEmpty()) {
                dimIt.remove();
            }
        }
    }

    private static void verifyAllChunkLoadersWithForceLoad(MinecraftServer server) {
        Iterator<Map.Entry<String, Map<Long, LoaderEntry>>> dimIt = CHUNK_LOADERS_BY_DIM.entrySet().iterator();
        while (dimIt.hasNext()) {
            Map.Entry<String, Map<Long, LoaderEntry>> dimEntry = dimIt.next();
            String dim = dimEntry.getKey();
            ServerLevel level = resolveLevel(server, dim);
            if (level == null) {
                continue;
            }
            Iterator<Map.Entry<Long, LoaderEntry>> posIt = dimEntry.getValue().entrySet().iterator();
            while (posIt.hasNext()) {
                LoaderEntry entry = posIt.next().getValue();
                BlockPos pos = new BlockPos(entry.x(), entry.y(), entry.z());
                if (!level.getBlockState(pos).is(ModRegistries.chunkLoaderBlock())) {
                    posIt.remove();
                    long chunkKey = packChunk(pos);
                    if (decrementChunkCount(FORCED_CHUNKS_BY_DIM, dim, chunkKey) <= 0) {
                        setChunkForced(level, pos, false);
                    }
                    dirty = true;
                }
            }
            if (dimEntry.getValue().isEmpty()) {
                dimIt.remove();
            }
        }
    }

    private static void verifyLoadedChunkLoaders(MinecraftServer server) {
        Iterator<Map.Entry<String, Map<Long, LoaderEntry>>> dimIt = CHUNK_LOADERS_BY_DIM.entrySet().iterator();
        while (dimIt.hasNext()) {
            Map.Entry<String, Map<Long, LoaderEntry>> dimEntry = dimIt.next();
            String dim = dimEntry.getKey();
            ServerLevel level = resolveLevel(server, dim);
            if (level == null) {
                continue;
            }
            Iterator<Map.Entry<Long, LoaderEntry>> posIt = dimEntry.getValue().entrySet().iterator();
            while (posIt.hasNext()) {
                LoaderEntry entry = posIt.next().getValue();
                BlockPos pos = new BlockPos(entry.x(), entry.y(), entry.z());
                if (level.isLoaded(pos) && !level.getBlockState(pos).is(ModRegistries.chunkLoaderBlock())) {
                    posIt.remove();
                    long chunkKey = packChunk(pos);
                    if (decrementChunkCount(FORCED_CHUNKS_BY_DIM, dim, chunkKey) <= 0) {
                        setChunkForced(level, pos, false);
                    }
                    dirty = true;
                }
            }
            if (dimEntry.getValue().isEmpty()) {
                dimIt.remove();
            }
        }
    }

    private static void setChunkForced(ServerLevel level, BlockPos pos, boolean forced) {
        setChunkForced(level, SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()), forced);
    }

    private static void setChunkForced(ServerLevel level, int chunkX, int chunkZ, boolean forced) {
        level.setChunkForced(chunkX, chunkZ, forced);
    }

    private static @Nullable ServerLevel resolveLevel(MinecraftServer server, String dimId) {
        ResourceLocation id = ResourceLocation.tryParse(dimId);
        if (id == null) {
            return null;
        }
        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, id);
        return server.getLevel(key);
    }

    private static String dimensionId(ServerLevel level) {
        return level.dimension().location().toString();
    }

    private static long packChunk(BlockPos pos) {
        return packChunk(pos.getX(), pos.getZ());
    }

    private static long packChunk(int blockX, int blockZ) {
        return packChunkCoord(SectionPos.blockToSectionCoord(blockX), SectionPos.blockToSectionCoord(blockZ));
    }

    private static long packChunkCoord(int chunkX, int chunkZ) {
        return ((long) chunkX & 0xFFFFFFFFL) | (((long) chunkZ & 0xFFFFFFFFL) << 32);
    }

    private static int unpackChunkX(long chunkKey) {
        return (int) (chunkKey & 0xFFFFFFFFL);
    }

    private static int unpackChunkZ(long chunkKey) {
        return (int) (chunkKey >>> 32);
    }

    private static int incrementChunkCount(Map<String, Map<Long, Integer>> map, String dim, long chunkKey) {
        Map<Long, Integer> chunkMap = map.computeIfAbsent(dim, ignored -> new HashMap<>());
        int next = chunkMap.getOrDefault(chunkKey, 0) + 1;
        chunkMap.put(chunkKey, next);
        return next;
    }

    private static int decrementChunkCount(Map<String, Map<Long, Integer>> map, String dim, long chunkKey) {
        Map<Long, Integer> chunkMap = map.get(dim);
        if (chunkMap == null) {
            return 0;
        }
        int current = chunkMap.getOrDefault(chunkKey, 0);
        int next = current - 1;
        if (next <= 0) {
            chunkMap.remove(chunkKey);
            if (chunkMap.isEmpty()) {
                map.remove(dim);
            }
            return 0;
        }
        chunkMap.put(chunkKey, next);
        return next;
    }

    private static void clearState() {
        clearInMemoryMaps();
        filePath = null;
        dirty = false;
        serverStarted = false;
        chunkLoadersApplied = false;
        verifyTickCounter = 0;
    }

    private static void clearInMemoryMaps() {
        SPAWN_BLOCKERS_BY_DIM.clear();
        BLOCKED_CHUNKS_BY_DIM.clear();
        CHUNK_LOADERS_BY_DIM.clear();
        FORCED_CHUNKS_BY_DIM.clear();
    }

    private static void loadFromData(StoreData loaded) {
        clearInMemoryMaps();
        if (loaded.spawnBlockers != null) {
            for (BlockCoordRecord rec : loaded.spawnBlockers) {
                if (rec == null || rec.dimension == null || rec.dimension.isBlank()) {
                    dirty = true;
                    continue;
                }
                BlockPos pos = new BlockPos(rec.x, rec.y, rec.z);
                long posLong = pos.asLong();
                Set<Long> positions = SPAWN_BLOCKERS_BY_DIM.computeIfAbsent(rec.dimension, ignored -> new LinkedHashSet<>());
                if (positions.add(posLong)) {
                    incrementChunkCount(BLOCKED_CHUNKS_BY_DIM, rec.dimension, packChunk(pos));
                } else {
                    dirty = true;
                }
            }
        }
        if (loaded.chunkLoaders != null) {
            for (ChunkLoaderRecord rec : loaded.chunkLoaders) {
                if (rec == null || rec.dimension == null || rec.dimension.isBlank()) {
                    dirty = true;
                    continue;
                }
                BlockPos pos = new BlockPos(rec.x, rec.y, rec.z);
                long posLong = pos.asLong();
                Map<Long, LoaderEntry> dimMap = CHUNK_LOADERS_BY_DIM.computeIfAbsent(rec.dimension, ignored -> new LinkedHashMap<>());
                String owner = rec.ownerUuid == null ? "" : rec.ownerUuid;
                if (!dimMap.containsKey(posLong)) {
                    dimMap.put(posLong, new LoaderEntry(rec.x, rec.y, rec.z, owner));
                } else {
                    dirty = true;
                }
            }
        }
    }

    public static synchronized void saveIfDirty() {
        if (!dirty || filePath == null) {
            return;
        }
        StoreData out = new StoreData();
        for (Map.Entry<String, Set<Long>> dimEntry : SPAWN_BLOCKERS_BY_DIM.entrySet()) {
            String dim = dimEntry.getKey();
            for (long posLong : dimEntry.getValue()) {
                BlockPos pos = BlockPos.of(posLong);
                out.spawnBlockers.add(new BlockCoordRecord(dim, pos.getX(), pos.getY(), pos.getZ()));
            }
        }
        for (Map.Entry<String, Map<Long, LoaderEntry>> dimEntry : CHUNK_LOADERS_BY_DIM.entrySet()) {
            String dim = dimEntry.getKey();
            for (LoaderEntry entry : dimEntry.getValue().values()) {
                out.chunkLoaders.add(new ChunkLoaderRecord(dim, entry.x(), entry.y(), entry.z(), entry.ownerUuid()));
            }
        }
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
            Files.writeString(filePath, GSON.toJson(out), StandardCharsets.UTF_8);
            dirty = false;
        } catch (IOException e) {
            Constants.LOG.error("Failed to save chunk block data to {}", filePath, e);
        }
    }

    private record LoaderEntry(int x, int y, int z, String ownerUuid) {
    }

    private static final class StoreData {
        List<BlockCoordRecord> spawnBlockers = new ArrayList<>();
        List<ChunkLoaderRecord> chunkLoaders = new ArrayList<>();
    }

    private static final class BlockCoordRecord {
        String dimension;
        int x;
        int y;
        int z;

        BlockCoordRecord() {
        }

        BlockCoordRecord(String dimension, int x, int y, int z) {
            this.dimension = dimension;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private static final class ChunkLoaderRecord {
        String dimension;
        int x;
        int y;
        int z;
        String ownerUuid;

        ChunkLoaderRecord() {
        }

        ChunkLoaderRecord(String dimension, int x, int y, int z, String ownerUuid) {
            this.dimension = dimension;
            this.x = x;
            this.y = y;
            this.z = z;
            this.ownerUuid = ownerUuid;
        }
    }
}
