package com.tumugi;

import com.tumugi.client.ChunkBorderRenderer;
import com.tumugi.client.ClientTweakState;
import com.tumugi.client.HyperTweaksKeyMappings;
import com.tumugi.client.gui.DisenchantingTableScreen;
import com.tumugi.client.gui.HyperTweaksScreen;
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
import com.tumugi.tweak.TweakId;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class HyperTweaksClient {

    public HyperTweaksClient(IEventBus eventBus, ModContainer modContainer) {
        ClientConfig.load();

        modContainer.registerExtensionPoint(
                IConfigScreenFactory.class,
                (IConfigScreenFactory) (container, modListScreen) -> new HyperTweaksScreen(modListScreen)
        );

        CommonClass.setClientPacketSender(payload -> {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if (connection != null && connection.hasChannel(payload.type())) {
                ClientPacketDistributor.sendToServer(payload);
            }
        });
        CommonClass.setClientFastChargeProvider(player ->
                player == Minecraft.getInstance().player && ClientTweakState.isEffectivelyEnabled(TweakId.FAST_CHARGE)
                        ? ClientTweakState.getValue(TweakId.FAST_CHARGE)
                        : 1.0
        );

        eventBus.addListener(RegisterEvent.class, this::onRegisterClient);
        eventBus.addListener(RegisterKeyMappingsEvent.class, this::onRegisterKeyMappings);
        eventBus.addListener(RegisterClientPayloadHandlersEvent.class, this::onRegisterClientPayloads);

        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> HyperTweaksKeyMappings.onClientTick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> ClientTweakState.onDisconnect());
    }

    private void onRegisterClient(RegisterEvent event) {
        event.register(ClientRegistries.MENU_SCREEN, helper -> {
            helper.register(
                    ModRegistries.ITEM_DUPLICATOR_ID,
                    (MenuScreens.ScreenConstructor<ItemDuplicatorMenu, ItemDuplicatorScreen>) ItemDuplicatorScreen::new
            );
            helper.register(
                    ModRegistries.TRASH_CAN_ID,
                    (MenuScreens.ScreenConstructor<TrashCanMenu, TrashCanScreen>) TrashCanScreen::new
            );
            helper.register(
                    ModRegistries.DISENCHANTING_TABLE_ID,
                    (MenuScreens.ScreenConstructor<DisenchantingTableMenu, DisenchantingTableScreen>) DisenchantingTableScreen::new
            );
            helper.register(
                    ModRegistries.XP_STORAGE_ID,
                    (MenuScreens.ScreenConstructor<XpStorageMenu, XpStorageScreen>) XpStorageScreen::new
            );
        });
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
        event.register(
                HyperTweaksPayloads.S2CChunkBorderPayload.TYPE,
                (payload, context) -> context.enqueueWork(() -> ChunkBorderRenderer.showChunkBorder(payload))
        );
    }
}
