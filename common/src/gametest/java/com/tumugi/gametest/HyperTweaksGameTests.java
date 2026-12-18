package com.tumugi.gametest;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.tumugi.Constants;
import com.tumugi.block.entity.XpStorageBlockEntity;
import com.tumugi.config.ServerConfig;
import com.tumugi.platform.Services;
import com.tumugi.registry.ModRegistries;
import com.tumugi.server.ChunkBlockManager;
import com.tumugi.server.ServerTweakManager;
import com.tumugi.tweak.PlayerTweakData;
import com.tumugi.tweak.TweakId;
import com.tumugi.tweak.TweakUnlockTier;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Shared server-side GameTests executed on both Fabric and NeoForge test servers.
 */
public final class HyperTweaksGameTests {

    public static final String NAMESPACE = "hypertweaks_gametest";

    public static final Map<String, Consumer<GameTestHelper>> TESTS;

    private static final List<String> BLOCK_NAMES = List.of(
            "item_duplicator",
            "trash_can",
            "disenchanting_table",
            "xp_storage",
            "spawn_blocker",
            "chunk_loader"
    );

    static {
        Map<String, Consumer<GameTestHelper>> map = new LinkedHashMap<>();
        map.put("block_registration_and_properties", HyperTweaksGameTests::blockRegistrationAndProperties);
        map.put("recipes_loot_tables_and_advancements", HyperTweaksGameTests::recipesLootTablesAndAdvancements);
        map.put("spawn_blocker_blocks_and_cleans_up", HyperTweaksGameTests::spawnBlockerBlocksAndCleansUp);
        map.put("chunk_loader_forces_and_unforces_chunk", HyperTweaksGameTests::chunkLoaderForcesAndUnforcesChunk);
        map.put("xp_storage_block_entity_operations", HyperTweaksGameTests::xpStorageBlockEntityOperations);
        map.put("phase_system_and_clamping", HyperTweaksGameTests::phaseSystemAndClamping);
        map.put("commands_registered_and_phase_range", HyperTweaksGameTests::commandsRegisteredAndPhaseRange);
        TESTS = Collections.unmodifiableMap(map);
    }

    private HyperTweaksGameTests() {
    }

    public static void blockRegistrationAndProperties(GameTestHelper helper) {
        for (String name : BLOCK_NAMES) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name);
            Block block = BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
            helper.assertTrue(block != null, "Missing registered block: " + id);
            helper.assertTrue(BuiltInRegistries.ITEM.getOptional(id).isPresent(), "Missing registered item: " + id);
            helper.assertTrue(
                    block.defaultBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE),
                    "Block missing minecraft:mineable/pickaxe tag: " + id
            );
        }

        helper.assertTrue(
                ModRegistries.spawnBlockerBlock().defaultBlockState().getPistonPushReaction() == PushReaction.BLOCK,
                "Spawn Blocker must be piston-immoveable"
        );
        helper.assertTrue(
                ModRegistries.chunkLoaderBlock().defaultBlockState().getPistonPushReaction() == PushReaction.BLOCK,
                "Chunk Loader must be piston-immoveable"
        );
        helper.succeed();
    }

    public static void recipesLootTablesAndAdvancements(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        for (String name : BLOCK_NAMES) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, name);

            boolean hasRecipe = server.getRecipeManager()
                    .byKey(id)
                    .isPresent();
            helper.assertTrue(hasRecipe, "Missing recipe: " + id);

            LootTable lootTable = server.reloadableRegistries()
                    .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id.withPrefix("blocks/")));
            helper.assertTrue(lootTable != LootTable.EMPTY, "Missing or empty block loot table for: " + id);

            ResourceLocation advId = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "recipe/" + name);
            helper.assertTrue(server.getAdvancements().get(advId) != null, "Missing recipe advancement: " + advId);
        }
        helper.succeed();
    }

    public static void spawnBlockerBlocksAndCleansUp(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos rel = new BlockPos(0, 0, 0);
        BlockPos abs = helper.absolutePos(rel);
        try {
            helper.setBlock(rel, ModRegistries.spawnBlockerBlock());
            helper.assertTrue(
                    ChunkBlockManager.isSpawnBlocked(level, abs),
                    "Spawn Blocker should mark block pos chunk as blocked"
            );
            helper.assertTrue(
                    ChunkBlockManager.isSpawnBlockedChunk(level, new ChunkPos(abs)),
                    "Spawn Blocker should mark ChunkPos as blocked"
            );

            helper.setBlock(rel, Blocks.AIR);
            helper.assertFalse(
                    ChunkBlockManager.isSpawnBlocked(level, abs),
                    "Spawn Blocker removal should immediately clear spawn block"
            );
            helper.assertFalse(
                    ChunkBlockManager.isSpawnBlockedChunk(level, new ChunkPos(abs)),
                    "Spawn Blocker removal should immediately clear ChunkPos spawn block"
            );
        } finally {
            helper.setBlock(rel, Blocks.AIR);
        }
        helper.succeed();
    }

    public static void chunkLoaderForcesAndUnforcesChunk(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // Use a chunk well outside the GameTest structure's own force-loaded area
        BlockPos abs1 = helper.absolutePos(new BlockPos(256, 64, 256));
        BlockPos abs2 = abs1.above();
        long chunkKey = ChunkPos.asLong(abs1);

        try {
            helper.assertFalse(
                    level.getForcedChunks().contains(chunkKey),
                    "Target chunk must not be force-loaded before placing Chunk Loader"
            );

            level.setBlockAndUpdate(abs1, ModRegistries.chunkLoaderBlock().defaultBlockState());
            helper.assertTrue(
                    ChunkBlockManager.isChunkLoaderRegisteredAt(level, abs1),
                    "Chunk Loader should be registered in ChunkBlockManager"
            );
            helper.assertTrue(
                    level.getForcedChunks().contains(chunkKey),
                    "Placing Chunk Loader should force-load its chunk"
            );

            // Second Chunk Loader in the same chunk keeps refcount > 0 when first is removed
            level.setBlockAndUpdate(abs2, ModRegistries.chunkLoaderBlock().defaultBlockState());
            level.setBlockAndUpdate(abs1, Blocks.AIR.defaultBlockState());
            helper.assertTrue(
                    level.getForcedChunks().contains(chunkKey),
                    "Removing one of two Chunk Loaders should keep chunk force-loaded"
            );

            level.setBlockAndUpdate(abs2, Blocks.AIR.defaultBlockState());
            helper.assertFalse(
                    level.getForcedChunks().contains(chunkKey),
                    "Removing final Chunk Loader should immediately unforce chunk"
            );
        } finally {
            level.setBlockAndUpdate(abs1, Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(abs2, Blocks.AIR.defaultBlockState());
        }
        helper.succeed();
    }

    public static void xpStorageBlockEntityOperations(GameTestHelper helper) {
        BlockPos rel = new BlockPos(0, 0, 0);
        try {
            helper.setBlock(rel, ModRegistries.xpStorageBlock());
            BlockEntity rawBe = helper.getBlockEntity(rel);
            helper.assertTrue(rawBe instanceof XpStorageBlockEntity, "Expected XpStorageBlockEntity");
            XpStorageBlockEntity be = (XpStorageBlockEntity) rawBe;
            helper.assertValueEqual(be.getStoredXp(), 0, "initial storedXp");

            int added = be.addXp(1500);
            helper.assertValueEqual(added, 1500, "added XP");
            helper.assertValueEqual(be.getStoredXp(), 1500, "storedXp after deposit");

            int taken1 = be.takeXp(400);
            helper.assertValueEqual(taken1, 400, "first withdrawn XP");
            helper.assertValueEqual(be.getStoredXp(), 1100, "storedXp after partial withdraw");

            int taken2 = be.takeXp(5000);
            helper.assertValueEqual(taken2, 1100, "clamped remaining withdrawn XP");
            helper.assertValueEqual(be.getStoredXp(), 0, "storedXp after full drain");
        } finally {
            helper.setBlock(rel, Blocks.AIR);
        }
        helper.succeed();
    }

    public static void phaseSystemAndClamping(GameTestHelper helper) {
        helper.assertValueEqual(TweakUnlockTier.MAX_PHASE, 4, "MAX_PHASE");
        helper.assertValueEqual(TweakUnlockTier.values().length, 5, "TweakUnlockTier enum count (NONE + Phase 1..4)");
        helper.assertValueEqual(TweakUnlockTier.byPhaseNumberClamped(5), TweakUnlockTier.PHASE_4, "clamped legacy Phase 5");

        helper.assertValueEqual(TweakId.VEIN_MINE_ALL.defaultUnlockTier(), TweakUnlockTier.PHASE_1, "vein_mine_all phase");
        helper.assertValueEqual(TweakId.AREA_MINE.defaultUnlockTier(), TweakUnlockTier.PHASE_2, "area_mine phase");
        helper.assertValueEqual(TweakId.EXTENDED_REACH.defaultUnlockTier(), TweakUnlockTier.PHASE_2, "extended_reach phase");
        helper.assertValueEqual(TweakId.DIRECT_ENDER_CHEST.defaultUnlockTier(), TweakUnlockTier.PHASE_3, "direct_ender_chest phase");
        helper.assertValueEqual(TweakId.ENVIRONMENT_CONTROL.defaultUnlockTier(), TweakUnlockTier.PHASE_4, "environment_control phase");
        helper.assertValueEqual(TweakId.GOD_MODE.defaultUnlockTier(), TweakUnlockTier.PHASE_4, "god_mode phase");
        helper.assertValueEqual(TweakId.KEEP_INVENTORY.defaultUnlockTier(), TweakUnlockTier.NONE, "keep_inventory phase");

        PlayerTweakData data = new PlayerTweakData();
        data.setValue(TweakId.EXTENDED_REACH, 16.0);
        helper.assertValueEqual(data.getValue(TweakId.EXTENDED_REACH), 15.0, "extended_reach clamped max");

        data.setEnabled(TweakId.FLIGHT, true);
        long mask = data.toMask();
        data.clearEnabled();
        data.applyMask(mask);
        helper.assertTrue(data.isEnabled(TweakId.FLIGHT), "PlayerTweakData mask round-trip");
        helper.succeed();
    }

    public static void commandsRegisteredAndPhaseRange(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        CommandDispatcher<CommandSourceStack> dispatcher = server.getCommands().getDispatcher();
        CommandSourceStack source = server.createCommandSourceStack();

        ParseResults<CommandSourceStack> phase4 = dispatcher.parse("hypertweaks unlock @a phase 4", source);
        helper.assertTrue(
                !phase4.getReader().canRead() && phase4.getExceptions().isEmpty(),
                "Command '/hypertweaks unlock @a phase 4' must be registered and valid"
        );
        ParseResults<CommandSourceStack> reload = dispatcher.parse("hypertweaks reload", source);
        helper.assertTrue(
                !reload.getReader().canRead() && reload.getExceptions().isEmpty(),
                "Command '/hypertweaks reload' must be registered and valid"
        );
        ParseResults<CommandSourceStack> status = dispatcher.parse("hypertweaks status", source);
        helper.assertTrue(
                !status.getReader().canRead() && status.getExceptions().isEmpty(),
                "Command '/hypertweaks status' must be registered and valid"
        );
        ParseResults<CommandSourceStack> phaseList = dispatcher.parse("hypertweaks phase list", source);
        helper.assertTrue(
                !phaseList.getReader().canRead() && phaseList.getExceptions().isEmpty(),
                "Command '/hypertweaks phase list' must be registered and valid"
        );
        ParseResults<CommandSourceStack> phaseReset = dispatcher.parse("hypertweaks phase reset", source);
        helper.assertTrue(
                !phaseReset.getReader().canRead() && phaseReset.getExceptions().isEmpty(),
                "Command '/hypertweaks phase reset' must be registered and valid"
        );

        ParseResults<CommandSourceStack> phase5 = dispatcher.parse("hypertweaks unlock @a phase 5", source);
        helper.assertTrue(
                phase5.getReader().canRead() || !phase5.getExceptions().isEmpty(),
                "Command '/hypertweaks unlock @a phase 5' must fail range validation"
        );

        Path configPath = Services.PLATFORM.getConfigDir().resolve(Constants.MOD_ID + "-server.json");
        byte[] originalConfigBytes = null;
        boolean hadConfigFile = false;
        try {
            if (Files.exists(configPath)) {
                hadConfigFile = true;
                originalConfigBytes = Files.readAllBytes(configPath);
            }
            if (configPath.getParent() != null) {
                Files.createDirectories(configPath.getParent());
            }
            String customJson = """
                    {
                      "allowSingleplayerOwner": true,
                      "requireUnlockInSurvival": true,
                      "allowCurseDisenchantInSurvival": false,
                      "requiredPermissionLevel": 2,
                      "maxChunkLoadersPerPlayer": 7,
                      "allowedPlayers": [],
                      "disabledTweaks": ["chunk_loader", "god_mode"],
                      "tweakPhases": {
                        "flight": 0,
                        "vein_mine_all": 4
                      },
                      "phaseConditions": {
                        "phase_1": {
                          "items": ["minecraft:dirt"],
                          "itemTags": [],
                          "advancements": [],
                          "requireEndReturn": false,
                          "description": "custom"
                        },
                        "phase_2": {
                          "items": ["minecraft:gold_ingot"],
                          "itemTags": ["minecraft:planks"],
                          "advancements": ["minecraft:story/mine_stone"],
                          "requireEndReturn": true,
                          "description": ""
                        }
                      }
                    }
                    """;
            Files.writeString(configPath, customJson, StandardCharsets.UTF_8);

            ServerConfig.ReloadResult loadedCustom = ServerConfig.reload();
            helper.assertTrue(loadedCustom.success(), "Custom config reload must succeed");
            helper.assertValueEqual(ServerConfig.getTweakPhase(TweakId.FLIGHT), 0, "custom flight phase before reset");
            helper.assertValueEqual(ServerConfig.getTweakPhase(TweakId.VEIN_MINE_ALL), 4, "custom vein_mine_all phase before reset");
            helper.assertValueEqual(ServerConfig.getMaxChunkLoadersPerPlayer(), 7, "custom maxChunkLoadersPerPlayer before reset");
            helper.assertTrue(ServerConfig.isChunkLoaderDisabled(), "custom disabledTweaks before reset");
            helper.assertTrue(ServerConfig.isTweakDisabled(TweakId.GOD_MODE), "custom disabled god_mode before reset");
            helper.assertFalse(
                    ServerConfig.getPhaseCondition(TweakUnlockTier.PHASE_1).matchesDefault(TweakUnlockTier.PHASE_1),
                    "custom phase_1 condition before reset"
            );

            int listCustomResult = dispatcher.execute("hypertweaks phase list", source);
            helper.assertValueEqual(listCustomResult, 1, "Command '/hypertweaks phase list' on custom config");

            ServerConfig.ReloadResult resetResult = ServerTweakManager.resetPhaseConfigToDefaults(server);
            helper.assertTrue(resetResult.success(), "resetPhaseConfigToDefaults must succeed");

            helper.assertValueEqual(
                    ServerConfig.getTweakPhase(TweakId.FLIGHT),
                    TweakId.FLIGHT.defaultUnlockTier().phaseNumber(),
                    "reset flight phase"
            );
            helper.assertValueEqual(
                    ServerConfig.getTweakPhase(TweakId.VEIN_MINE_ALL),
                    TweakId.VEIN_MINE_ALL.defaultUnlockTier().phaseNumber(),
                    "reset vein_mine_all phase"
            );
            helper.assertTrue(
                    ServerConfig.getPhaseCondition(TweakUnlockTier.PHASE_1).matchesDefault(TweakUnlockTier.PHASE_1),
                    "reset phase_1 condition matches default"
            );
            helper.assertTrue(
                    ServerConfig.getPhaseCondition(TweakUnlockTier.PHASE_1).description.isEmpty(),
                    "reset phase_1 description cleared"
            );
            helper.assertValueEqual(ServerConfig.getMaxChunkLoadersPerPlayer(), 7, "non-phase maxChunkLoadersPerPlayer preserved");
            helper.assertTrue(ServerConfig.isChunkLoaderDisabled(), "non-phase disabledTweaks preserved");

            ServerConfig.ReloadResult reloadedAfterReset = ServerConfig.reload();
            helper.assertTrue(reloadedAfterReset.success(), "Reload after phase reset must succeed");
            helper.assertValueEqual(
                    ServerConfig.getTweakPhase(TweakId.FLIGHT),
                    TweakId.FLIGHT.defaultUnlockTier().phaseNumber(),
                    "persisted flight phase after reload"
            );
            helper.assertValueEqual(
                    ServerConfig.getTweakPhase(TweakId.VEIN_MINE_ALL),
                    TweakId.VEIN_MINE_ALL.defaultUnlockTier().phaseNumber(),
                    "persisted vein_mine_all phase after reload"
            );
            helper.assertTrue(
                    ServerConfig.getPhaseCondition(TweakUnlockTier.PHASE_1).matchesDefault(TweakUnlockTier.PHASE_1),
                    "persisted phase_1 condition matches default after reload"
            );
            helper.assertTrue(
                    ServerConfig.getPhaseCondition(TweakUnlockTier.PHASE_1).description.isEmpty(),
                    "persisted phase_1 description cleared after reload"
            );
            helper.assertValueEqual(ServerConfig.getMaxChunkLoadersPerPlayer(), 7, "persisted maxChunkLoadersPerPlayer after reload");
            helper.assertTrue(ServerConfig.isChunkLoaderDisabled(), "persisted disabledTweaks after reload");
            helper.assertTrue(ServerConfig.isTweakDisabled(TweakId.GOD_MODE), "persisted disabled god_mode after reload");

            int listDefaultResult = dispatcher.execute("hypertweaks phase list", source);
            helper.assertValueEqual(listDefaultResult, 1, "Command '/hypertweaks phase list' on default config");
        } catch (IOException | CommandSyntaxException e) {
            throw new IllegalStateException("Failed to test /hypertweaks phase commands", e);
        } finally {
            try {
                if (hadConfigFile) {
                    Files.write(configPath, originalConfigBytes);
                } else {
                    Files.deleteIfExists(configPath);
                }
            } catch (IOException ignored) {
            }
            ServerConfig.load();
        }

        helper.succeed();
    }
}
