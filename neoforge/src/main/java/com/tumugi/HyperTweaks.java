package com.tumugi;

import com.tumugi.network.HyperTweaksPayloads;
import com.tumugi.server.ServerTweakManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(Constants.MOD_ID)
public class HyperTweaks {

    public HyperTweaks(IEventBus eventBus) {
        CommonClass.init();

        eventBus.addListener(RegisterPayloadHandlersEvent.class, this::onRegisterPayloads);

        NeoForge.EVENT_BUS.addListener(ServerStartingEvent.class, event -> ServerTweakManager.onServerStarting(event.getServer()));
        NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, event -> ServerTweakManager.onServerStopping(event.getServer()));
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player && player.level().getServer() != null) {
                ServerTweakManager.onPlayerJoin(player.level().getServer(), player);
            }
        });
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                ServerTweakManager.onPlayerLeave(player);
            }
        });
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerRespawnEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player && player.level().getServer() != null) {
                ServerTweakManager.onPlayerRespawn(player.level().getServer(), player);
            }
        });
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> ServerTweakManager.onServerTick(event.getServer()));
    }

    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1").optional();
        registrar.playToClient(
                HyperTweaksPayloads.S2CPermissionSyncPayload.TYPE,
                HyperTweaksPayloads.S2CPermissionSyncPayload.STREAM_CODEC
        );
        registrar.playToServer(
                HyperTweaksPayloads.C2STweakUpdatePayload.TYPE,
                HyperTweaksPayloads.C2STweakUpdatePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player && player.level().getServer() != null) {
                        ServerTweakManager.handleUpdate(player.level().getServer(), player, payload);
                    }
                })
        );
        registrar.playToServer(
                HyperTweaksPayloads.C2SBatchSyncPayload.TYPE,
                HyperTweaksPayloads.C2SBatchSyncPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player && player.level().getServer() != null) {
                        ServerTweakManager.handleBatchSync(player.level().getServer(), player, payload);
                    }
                })
        );
    }
}
