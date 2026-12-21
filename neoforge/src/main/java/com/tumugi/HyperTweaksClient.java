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
import com.tumugi.registry.ModRegistries;
import com.tumugi.tweak.TweakId;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class HyperTweaksClient {

    public HyperTweaksClient(IEventBus eventBus, ModContainer modContainer) {
        ClientConfig.load();

        modContainer.registerExtensionPoint(
                IConfigScreenFactory.class,
                (IConfigScreenFactory) (container, modListScreen) -> new HyperTweaksScreen(modListScreen)
        );

        CommonClass.setClientPermissionSyncHandler(ClientTweakState::onPermissionSync);
        CommonClass.setClientChunkBorderHandler(ChunkBorderRenderer::showChunkBorder);
        CommonClass.setClientFastChargeProvider(player ->
                player == Minecraft.getInstance().player && ClientTweakState.isEffectivelyEnabled(TweakId.FAST_CHARGE)
                        ? ClientTweakState.getValue(TweakId.FAST_CHARGE)
                        : 1.0
        );

        CommonClass.setClientPacketSender(payload -> {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if (connection != null && connection.hasChannel(payload.type())) {
                PacketDistributor.sendToServer(payload);
            }
        });

        eventBus.addListener(RegisterMenuScreensEvent.class, this::onRegisterMenuScreens);
        eventBus.addListener(RegisterKeyMappingsEvent.class, this::onRegisterKeyMappings);

        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> HyperTweaksKeyMappings.onClientTick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> ClientTweakState.onDisconnect());
    }

    private void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModRegistries.itemDuplicatorMenuType(), ItemDuplicatorScreen::new);
        event.register(ModRegistries.trashCanMenuType(), TrashCanScreen::new);
        event.register(ModRegistries.disenchantingTableMenuType(), DisenchantingTableScreen::new);
        event.register(ModRegistries.xpStorageMenuType(), XpStorageScreen::new);
    }

    private void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        for (KeyMapping mapping : HyperTweaksKeyMappings.init()) {
            event.register(mapping);
        }
    }
}
