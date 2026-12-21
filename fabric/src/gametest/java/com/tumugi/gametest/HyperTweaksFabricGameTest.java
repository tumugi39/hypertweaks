package com.tumugi.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entrypoint delegating to shared Hyper Tweaks tests.
 */
public class HyperTweaksFabricGameTest {

    @GameTest
    public void blockRegistrationAndProperties(GameTestHelper helper) {
        HyperTweaksGameTests.blockRegistrationAndProperties(helper);
    }

    @GameTest
    public void recipesLootTablesAndAdvancements(GameTestHelper helper) {
        HyperTweaksGameTests.recipesLootTablesAndAdvancements(helper);
    }

    @GameTest
    public void spawnBlockerBlocksAndCleansUp(GameTestHelper helper) {
        HyperTweaksGameTests.spawnBlockerBlocksAndCleansUp(helper);
    }

    @GameTest
    public void chunkLoaderForcesAndUnforcesChunk(GameTestHelper helper) {
        HyperTweaksGameTests.chunkLoaderForcesAndUnforcesChunk(helper);
    }

    @GameTest
    public void xpStorageBlockEntityOperations(GameTestHelper helper) {
        HyperTweaksGameTests.xpStorageBlockEntityOperations(helper);
    }

    @GameTest
    public void xpStorageTooltipData(GameTestHelper helper) {
        HyperTweaksGameTests.xpStorageTooltipData(helper);
    }

    @GameTest
    public void trashCanHopperInsertion(GameTestHelper helper) {
        HyperTweaksGameTests.trashCanHopperInsertion(helper);
    }

    @GameTest
    public void disenchantingTableTargetSelection(GameTestHelper helper) {
        HyperTweaksGameTests.disenchantingTableTargetSelection(helper);
    }

    @GameTest
    public void phaseSystemAndClamping(GameTestHelper helper) {
        HyperTweaksGameTests.phaseSystemAndClamping(helper);
    }

    @GameTest
    public void commandsRegisteredAndPhaseRange(GameTestHelper helper) {
        HyperTweaksGameTests.commandsRegisteredAndPhaseRange(helper);
    }
}
