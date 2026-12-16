package com.tumugi;

import com.tumugi.block.ItemDuplicatorBlock;
import com.tumugi.block.TrashCanBlock;
import com.tumugi.menu.ItemDuplicatorMenu;
import com.tumugi.menu.TrashCanMenu;
import com.tumugi.network.HyperTweaksPayloads;
import com.tumugi.registry.ModRegistries;
import com.tumugi.server.ServerTweakManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class HyperTweaks implements ModInitializer {

    @Override
    public void onInitialize() {
        CommonClass.init();

        Block duplicatorBlock = Registry.register(
                BuiltInRegistries.BLOCK,
                ModRegistries.ITEM_DUPLICATOR_ID,
                new ItemDuplicatorBlock()
        );
        ModRegistries.setItemDuplicatorBlock(duplicatorBlock);

        Item duplicatorItem = Registry.register(
                BuiltInRegistries.ITEM,
                ModRegistries.ITEM_DUPLICATOR_ID,
                new BlockItem(
                        duplicatorBlock,
                        new Item.Properties().setId(ModRegistries.ITEM_DUPLICATOR_ITEM_KEY).useBlockDescriptionPrefix()
                )
        );
        ModRegistries.setItemDuplicator(duplicatorItem);

        MenuType<ItemDuplicatorMenu> duplicatorMenu = Registry.register(
                BuiltInRegistries.MENU,
                ModRegistries.ITEM_DUPLICATOR_ID,
                new MenuType<>(ItemDuplicatorMenu::new, FeatureFlags.VANILLA_SET)
        );
        ModRegistries.setItemDuplicatorMenuType(duplicatorMenu);

        Block trashCanBlock = Registry.register(
                BuiltInRegistries.BLOCK,
                ModRegistries.TRASH_CAN_ID,
                new TrashCanBlock()
        );
        ModRegistries.setTrashCanBlock(trashCanBlock);

        Item trashCanItem = Registry.register(
                BuiltInRegistries.ITEM,
                ModRegistries.TRASH_CAN_ID,
                new BlockItem(
                        trashCanBlock,
                        new Item.Properties().setId(ModRegistries.TRASH_CAN_ITEM_KEY).useBlockDescriptionPrefix()
                )
        );
        ModRegistries.setTrashCan(trashCanItem);

        MenuType<TrashCanMenu> trashCanMenu = Registry.register(
                BuiltInRegistries.MENU,
                ModRegistries.TRASH_CAN_ID,
                new MenuType<>(TrashCanMenu::new, FeatureFlags.VANILLA_SET)
        );
        ModRegistries.setTrashCanMenuType(trashCanMenu);

        CreativeModeTabEvents.modifyOutputEvent(ModRegistries.FUNCTIONAL_BLOCKS_TAB)
                .register(output -> {
                    output.accept(duplicatorItem);
                    output.accept(trashCanItem);
                });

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
