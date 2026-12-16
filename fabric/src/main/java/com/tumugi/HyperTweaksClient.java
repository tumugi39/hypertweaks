package com.tumugi;

import com.tumugi.client.ClientTweakState;
import com.tumugi.client.HyperTweaksKeyMappings;
import com.tumugi.client.gui.DisenchantingTableScreen;
import com.tumugi.client.gui.ItemDuplicatorScreen;
import com.tumugi.client.gui.TrashCanScreen;
import com.tumugi.client.gui.XpStorageScreen;
import com.tumugi.config.ClientConfig;
import com.tumugi.menu.DisenchantingTableMenu;
import com.tumugi.menu.ItemDuplicatorMenu;
import com.tumugi.menu.TrashCanMenu;
import com.tumugi.menu.XpStorageMenu;
import com.tumugi.network.HyperTweaksPayloads;
import com.tumugi.registry.ModRegistries;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Registry;

public class HyperTweaksClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientConfig.load();

        Registry.register(
                BuiltInClientRegistries.MENU_SCREEN,
                ModRegistries.ITEM_DUPLICATOR_ID,
                (MenuScreens.ScreenConstructor<ItemDuplicatorMenu, ItemDuplicatorScreen>) ItemDuplicatorScreen::new
        );
        Registry.register(
                BuiltInClientRegistries.MENU_SCREEN,
                ModRegistries.TRASH_CAN_ID,
                (MenuScreens.ScreenConstructor<TrashCanMenu, TrashCanScreen>) TrashCanScreen::new
        );
        Registry.register(
                BuiltInClientRegistries.MENU_SCREEN,
                ModRegistries.DISENCHANTING_TABLE_ID,
                (MenuScreens.ScreenConstructor<DisenchantingTableMenu, DisenchantingTableScreen>) DisenchantingTableScreen::new
        );
        Registry.register(
                BuiltInClientRegistries.MENU_SCREEN,
                ModRegistries.XP_STORAGE_ID,
                (MenuScreens.ScreenConstructor<XpStorageMenu, XpStorageScreen>) XpStorageScreen::new
        );

        CommonClass.setClientPacketSender(payload -> {
            if (ClientPlayNetworking.canSend(payload.type())) {
                ClientPlayNetworking.send(payload);
            }
        });

        KeyMapping.Category category = KeyMapping.Category.register(HyperTweaksKeyMappings.CATEGORY_ID);
        for (KeyMapping mapping : HyperTweaksKeyMappings.init(category)) {
            KeyMappingHelper.registerKeyMapping(mapping);
        }

        ClientPlayNetworking.registerGlobalReceiver(
                HyperTweaksPayloads.S2CPermissionSyncPayload.TYPE,
                (payload, context) -> context.client().execute(() -> ClientTweakState.onPermissionSync(payload))
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(ClientTweakState::onDisconnect));
        ClientTickEvents.END_CLIENT_TICK.register(HyperTweaksKeyMappings::onClientTick);
    }
}
