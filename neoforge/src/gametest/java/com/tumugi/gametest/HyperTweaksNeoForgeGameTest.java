package com.tumugi.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Registers shared Hyper Tweaks GameTests on NeoForge.
 */
@Mod(HyperTweaksGameTests.NAMESPACE)
@GameTestHolder(HyperTweaksGameTests.NAMESPACE)
@PrefixGameTestTemplate(false)
public class HyperTweaksNeoForgeGameTest {

    @GameTest(template = "empty")
    public static void blockRegistrationAndProperties(GameTestHelper helper) {
        HyperTweaksGameTests.blockRegistrationAndProperties(helper);
    }

    @GameTest(template = "empty")
    public static void recipesLootTablesAndAdvancements(GameTestHelper helper) {
        HyperTweaksGameTests.recipesLootTablesAndAdvancements(helper);
    }

    @GameTest(template = "empty")
    public static void spawnBlockerBlocksAndCleansUp(GameTestHelper helper) {
        HyperTweaksGameTests.spawnBlockerBlocksAndCleansUp(helper);
    }

    @GameTest(template = "empty")
    public static void chunkLoaderForcesAndUnforcesChunk(GameTestHelper helper) {
        HyperTweaksGameTests.chunkLoaderForcesAndUnforcesChunk(helper);
    }

    @GameTest(template = "empty")
    public static void xpStorageBlockEntityOperations(GameTestHelper helper) {
        HyperTweaksGameTests.xpStorageBlockEntityOperations(helper);
    }

    @GameTest(template = "empty")
    public static void xpStorageTooltipData(GameTestHelper helper) {
        HyperTweaksGameTests.xpStorageTooltipData(helper);
    }

    @GameTest(template = "empty")
    public static void trashCanHopperInsertion(GameTestHelper helper) {
        HyperTweaksGameTests.trashCanHopperInsertion(helper);
    }

    @GameTest(template = "empty")
    public static void disenchantingTableTargetSelection(GameTestHelper helper) {
        HyperTweaksGameTests.disenchantingTableTargetSelection(helper);
    }

    @GameTest(template = "empty")
    public static void phaseSystemAndClamping(GameTestHelper helper) {
        HyperTweaksGameTests.phaseSystemAndClamping(helper);
    }

    @GameTest(template = "empty")
    public static void commandsRegisteredAndPhaseRange(GameTestHelper helper) {
        HyperTweaksGameTests.commandsRegisteredAndPhaseRange(helper);
    }
}
