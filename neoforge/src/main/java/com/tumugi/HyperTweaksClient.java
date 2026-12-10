package com.tumugi;

import com.tumugi.client.ClientTweakState;
import com.tumugi.client.HyperTweaksKeyMappings;
import com.tumugi.config.ClientConfig;
import com.tumugi.network.HyperTweaksPayloads;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class HyperTweaksClient {

    public HyperTweaksClient(IEventBus eventBus) {
        ClientConfig.load();

        CommonClass.setClientPacketSender(payload -> {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if (connection != null && connection.hasChannel(payload.type())) {
                ClientPacketDistributor.sendToServer(payload);
            }
        });

        eventBus.addListener(RegisterKeyMappingsEvent.class, this::onRegisterKeyMappings);
        eventBus.addListener(RegisterClientPayloadHandlersEvent.class, this::onRegisterClientPayloads);

        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> HyperTweaksKeyMappings.onClientTick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> ClientTweakState.onDisconnect());
    }

    private void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        KeyMapping.Category category = new KeyMapping.Category(HyperTweaksKeyMappings.CATEGORY_ID);
        event.registerCategory(category);
        for (KeyMapping mapping : HyperTweaksKeyMappings.init(category)) {
            event.register(mapping);
        }
    }

    private void onRegisterClientPayloads(RegisterClientPayloadHandlersEvent event) {
        event.register(
                HyperTweaksPayloads.S2CPermissionSyncPayload.TYPE,
                (payload, context) -> context.enqueueWork(() -> ClientTweakState.onPermissionSync(payload))
        );
    }
}
