package com.tumugi;

import com.tumugi.block.ChunkLoaderBlock;
import com.tumugi.block.DisenchantingTableBlock;
import com.tumugi.block.ItemDuplicatorBlock;
import com.tumugi.block.SpawnBlockerBlock;
import com.tumugi.block.TrashCanBlock;
import com.tumugi.block.XpStorageBlock;
import com.tumugi.block.entity.XpStorageBlockEntity;
import com.tumugi.item.ChunkUtilityBlockItem;
import com.tumugi.item.XpStorageBlockItem;
import com.tumugi.menu.DisenchantingTableMenu;
import com.tumugi.menu.ItemDuplicatorMenu;
import com.tumugi.menu.TrashCanMenu;
import com.tumugi.menu.XpStorageMenu;
import com.tumugi.network.HyperTweaksPayloads;
import com.tumugi.registry.ModRegistries;
import com.tumugi.server.HyperTweaksCommands;
import com.tumugi.server.ServerTweakManager;
import java.util.Set;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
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
import net.minecraft.world.level.block.entity.BlockEntityType;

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

        Block disenchantBlock = Registry.register(
                BuiltInRegistries.BLOCK,
                ModRegistries.DISENCHANTING_TABLE_ID,
                new DisenchantingTableBlock()
        );
        ModRegistries.setDisenchantingTableBlock(disenchantBlock);

        Item disenchantItem = Registry.register(
                BuiltInRegistries.ITEM,
                ModRegistries.DISENCHANTING_TABLE_ID,
                new BlockItem(
                        disenchantBlock,
                        new Item.Properties().setId(ModRegistries.DISENCHANTING_TABLE_ITEM_KEY).useBlockDescriptionPrefix()
                )
        );
        ModRegistries.setDisenchantingTable(disenchantItem);

        MenuType<DisenchantingTableMenu> disenchantMenu = Registry.register(
                BuiltInRegistries.MENU,
                ModRegistries.DISENCHANTING_TABLE_ID,
                new MenuType<>(DisenchantingTableMenu::new, FeatureFlags.VANILLA_SET)
        );
        ModRegistries.setDisenchantingTableMenuType(disenchantMenu);

        Block xpStorageBlock = Registry.register(
                BuiltInRegistries.BLOCK,
                ModRegistries.XP_STORAGE_ID,
                new XpStorageBlock()
        );
        ModRegistries.setXpStorageBlock(xpStorageBlock);

        Item xpStorageItem = Registry.register(
                BuiltInRegistries.ITEM,
                ModRegistries.XP_STORAGE_ID,
                new XpStorageBlockItem(
                        xpStorageBlock,
                        new Item.Properties().setId(ModRegistries.XP_STORAGE_ITEM_KEY).useBlockDescriptionPrefix()
                )
        );
        ModRegistries.setXpStorage(xpStorageItem);

        BlockEntityType<XpStorageBlockEntity> xpStorageBeType = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                ModRegistries.XP_STORAGE_ID,
                new BlockEntityType<>(XpStorageBlockEntity::new, Set.of(xpStorageBlock))
        );
        ModRegistries.setXpStorageBlockEntityType(xpStorageBeType);

        MenuType<XpStorageMenu> xpStorageMenu = Registry.register(
                BuiltInRegistries.MENU,
                ModRegistries.XP_STORAGE_ID,
                new MenuType<>(XpStorageMenu::new, FeatureFlags.VANILLA_SET)
        );
        ModRegistries.setXpStorageMenuType(xpStorageMenu);

        Block spawnBlockerBlock = Registry.register(
                BuiltInRegistries.BLOCK,
                ModRegistries.SPAWN_BLOCKER_ID,
                new SpawnBlockerBlock()
        );
        ModRegistries.setSpawnBlockerBlock(spawnBlockerBlock);

        Item spawnBlockerItem = Registry.register(
                BuiltInRegistries.ITEM,
                ModRegistries.SPAWN_BLOCKER_ID,
                new ChunkUtilityBlockItem(
                        spawnBlockerBlock,
                        new Item.Properties().setId(ModRegistries.SPAWN_BLOCKER_ITEM_KEY).useBlockDescriptionPrefix(),
                        ChunkUtilityBlockItem.Kind.SPAWN_BLOCKER
                )
        );
        ModRegistries.setSpawnBlocker(spawnBlockerItem);

        Block chunkLoaderBlock = Registry.register(
                BuiltInRegistries.BLOCK,
                ModRegistries.CHUNK_LOADER_ID,
                new ChunkLoaderBlock()
        );
        ModRegistries.setChunkLoaderBlock(chunkLoaderBlock);

        Item chunkLoaderItem = Registry.register(
                BuiltInRegistries.ITEM,
                ModRegistries.CHUNK_LOADER_ID,
                new ChunkUtilityBlockItem(
                        chunkLoaderBlock,
                        new Item.Properties().setId(ModRegistries.CHUNK_LOADER_ITEM_KEY).useBlockDescriptionPrefix(),
                        ChunkUtilityBlockItem.Kind.CHUNK_LOADER
                )
        );
        ModRegistries.setChunkLoader(chunkLoaderItem);

        CreativeModeTabEvents.modifyOutputEvent(ModRegistries.FUNCTIONAL_BLOCKS_TAB)
                .register(output -> {
                    output.accept(duplicatorItem);
                    output.accept(trashCanItem);
                    output.accept(disenchantItem);
                    output.accept(xpStorageItem);
                    output.accept(spawnBlockerItem);
                    output.accept(chunkLoaderItem);
                });

        PayloadTypeRegistry.clientboundPlay().register(
                HyperTweaksPayloads.S2CPermissionSyncPayload.TYPE,
                HyperTweaksPayloads.S2CPermissionSyncPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.clientboundPlay().register(
                HyperTweaksPayloads.S2CChunkBorderPayload.TYPE,
                HyperTweaksPayloads.S2CChunkBorderPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.serverboundPlay().register(
                HyperTweaksPayloads.C2STweakUpdatePayload.TYPE,
                HyperTweaksPayloads.C2STweakUpdatePayload.STREAM_CODEC
        );
        PayloadTypeRegistry.serverboundPlay().register(
                HyperTweaksPayloads.C2SBatchSyncPayload.TYPE,
                HyperTweaksPayloads.C2SBatchSyncPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.serverboundPlay().register(
                HyperTweaksPayloads.C2SOpenDirectMenuPayload.TYPE,
                HyperTweaksPayloads.C2SOpenDirectMenuPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.serverboundPlay().register(
                HyperTweaksPayloads.C2SEnvironmentControlPayload.TYPE,
                HyperTweaksPayloads.C2SEnvironmentControlPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.serverboundPlay().register(
                HyperTweaksPayloads.C2STeleportPayload.TYPE,
                HyperTweaksPayloads.C2STeleportPayload.STREAM_CODEC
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
        ServerPlayNetworking.registerGlobalReceiver(
                HyperTweaksPayloads.C2SOpenDirectMenuPayload.TYPE,
                (payload, context) -> context.server().execute(
                        () -> ServerTweakManager.handleOpenDirectMenu(context.server(), context.player(), payload)
                )
        );
        ServerPlayNetworking.registerGlobalReceiver(
                HyperTweaksPayloads.C2SEnvironmentControlPayload.TYPE,
                (payload, context) -> context.server().execute(
                        () -> ServerTweakManager.handleEnvironmentControl(context.server(), context.player(), payload)
                )
        );
        ServerPlayNetworking.registerGlobalReceiver(
                HyperTweaksPayloads.C2STeleportPayload.TYPE,
                (payload, context) -> context.server().execute(
                        () -> ServerTweakManager.handleTeleport(context.server(), context.player())
                )
        );

        ServerLifecycleEvents.SERVER_STARTING.register(ServerTweakManager::onServerStarting);
        ServerLifecycleEvents.SERVER_STARTED.register(ServerTweakManager::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(ServerTweakManager::onServerStopping);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> HyperTweaksCommands.register(dispatcher));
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
