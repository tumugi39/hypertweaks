package com.tumugi.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Registers shared Hyper Tweaks GameTests on NeoForge.
 */
@Mod(HyperTweaksGameTests.NAMESPACE)
public class HyperTweaksNeoForgeGameTest {

    public HyperTweaksNeoForgeGameTest(IEventBus eventBus) {
        eventBus.addListener(RegisterEvent.class, event ->
                event.register(Registries.TEST_FUNCTION, helper ->
                        HyperTweaksGameTests.TESTS.forEach((name, fn) ->
                                helper.register(Identifier.fromNamespaceAndPath(HyperTweaksGameTests.NAMESPACE, name), fn)
                        )
                )
        );
    }
}
