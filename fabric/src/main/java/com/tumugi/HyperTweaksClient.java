package com.tumugi;

import com.tumugi.client.ClientTweakState;
import com.tumugi.client.HyperTweaksKeyMappings;
import com.tumugi.client.gui.DisenchantingTableScreen;
import com.tumugi.client.gui.ItemDuplicatorScreen;
import com.tumugi.client.gui.TrashCanScreen;
import com.tumugi.client.gui.XpStorageScreen;
import com.tumugi.config.ClientConfig;
import com.tumugi.network.HyperTweaksPayloads;
import com.tumugi.registry.ModRegistries;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;

public class HyperTweaksClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientConfig.load();

        MenuScreens.register(ModRegistries.itemDuplicatorMenuType(), ItemDuplicatorScreen::new);
        MenuScreens.register(ModRegistries.trashCanMenuType(), TrashCanScreen::new);
        MenuScreens.register(ModRegistries.disenchantingTableMenuType(), DisenchantingTableScreen::new);
        MenuScreens.register(ModRegistries.xpStorageMenuType(), XpStorageScreen::new);

        CommonClass.setClientPacketSender(payload -> {
            if (ClientPlayNetworking.canSend(payload.type())) {
                ClientPlayNetworking.send(payload);
            }
        });

        for (KeyMapping mapping : HyperTweaksKeyMappings.init()) {
            KeyBindingHelper.registerKeyBinding(mapping);
        }

        ClientPlayNetworking.registerGlobalReceiver(
                HyperTweaksPayloads.S2CPermissionSyncPayload.TYPE,
                (payload, context) -> context.client().execute(() -> ClientTweakState.onPermissionSync(payload))
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(ClientTweakState::onDisconnect));
        ClientTickEvents.END_CLIENT_TICK.register(HyperTweaksKeyMappings::onClientTick);
    }
}
