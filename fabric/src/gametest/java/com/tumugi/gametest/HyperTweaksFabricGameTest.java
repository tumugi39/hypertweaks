package com.tumugi.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Fabric GameTest entrypoint delegating to shared Hyper Tweaks tests.
 */
public class HyperTweaksFabricGameTest {

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void blockRegistrationAndProperties(GameTestHelper helper) {
        HyperTweaksGameTests.blockRegistrationAndProperties(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void recipesLootTablesAndAdvancements(GameTestHelper helper) {
        HyperTweaksGameTests.recipesLootTablesAndAdvancements(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void spawnBlockerBlocksAndCleansUp(GameTestHelper helper) {
        HyperTweaksGameTests.spawnBlockerBlocksAndCleansUp(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void chunkLoaderForcesAndUnforcesChunk(GameTestHelper helper) {
        HyperTweaksGameTests.chunkLoaderForcesAndUnforcesChunk(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void xpStorageBlockEntityOperations(GameTestHelper helper) {
        HyperTweaksGameTests.xpStorageBlockEntityOperations(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void xpStorageTooltipData(GameTestHelper helper) {
        HyperTweaksGameTests.xpStorageTooltipData(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void trashCanHopperInsertion(GameTestHelper helper) {
        HyperTweaksGameTests.trashCanHopperInsertion(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void disenchantingTableTargetSelection(GameTestHelper helper) {
        HyperTweaksGameTests.disenchantingTableTargetSelection(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void phaseSystemAndClamping(GameTestHelper helper) {
        HyperTweaksGameTests.phaseSystemAndClamping(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public void commandsRegisteredAndPhaseRange(GameTestHelper helper) {
        HyperTweaksGameTests.commandsRegisteredAndPhaseRange(helper);
    }
}
