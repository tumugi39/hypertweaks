package com.tumugi;

import com.tumugi.network.HyperTweaksPayloads;
import com.tumugi.server.ServerTweakManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class HyperTweaks implements ModInitializer {

    @Override
    public void onInitialize() {
        CommonClass.init();

        PayloadTypeRegistry.clientboundPlay().register(
                HyperTweaksPayloads.S2CPermissionSyncPayload.TYPE,
                HyperTweaksPayloads.S2CPermissionSyncPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.serverboundPlay().register(
                HyperTweaksPayloads.C2STweakUpdatePayload.TYPE,
                HyperTweaksPayloads.C2STweakUpdatePayload.STREAM_CODEC
        );
        PayloadTypeRegistry.serverboundPlay().register(
                HyperTweaksPayloads.C2SBatchSyncPayload.TYPE,
                HyperTweaksPayloads.C2SBatchSyncPayload.STREAM_CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
                HyperTweaksPayloads.C2STweakUpdatePayload.TYPE,
                (payload, context) -> context.server().execute(
                        () -> ServerTweakManager.handleUpdate(context.server(), context.player(), payload)
                )
        );
        ServerPlayNetworking.registerGlobalReceiver(
                HyperTweaksPayloads.C2SBatchSyncPayload.TYPE,
                (payload, context) -> context.server().execute(
                        () -> ServerTweakManager.handleBatchSync(context.server(), context.player(), payload)
                )
        );

        ServerLifecycleEvents.SERVER_STARTING.register(ServerTweakManager::onServerStarting);
        ServerLifecycleEvents.SERVER_STOPPING.register(ServerTweakManager::onServerStopping);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> ServerTweakManager.onPlayerJoin(server, handler.getPlayer()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> ServerTweakManager.onPlayerLeave(handler.getPlayer()));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (newPlayer.level().getServer() != null) {
                ServerTweakManager.onPlayerRespawn(newPlayer.level().getServer(), newPlayer);
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(ServerTweakManager::onServerTick);
    }
}
