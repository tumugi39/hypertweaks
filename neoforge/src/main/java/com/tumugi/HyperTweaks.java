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
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Constants.MOD_ID)
public class HyperTweaks {

    public HyperTweaks(IEventBus eventBus) {
        CommonClass.init();

        eventBus.addListener(RegisterEvent.class, this::onRegister);
        eventBus.addListener(BuildCreativeModeTabContentsEvent.class, this::onBuildCreativeTab);
        eventBus.addListener(RegisterPayloadHandlersEvent.class, this::onRegisterPayloads);

        NeoForge.EVENT_BUS.addListener(ServerStartingEvent.class, event -> ServerTweakManager.onServerStarting(event.getServer()));
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, event -> ServerTweakManager.onServerStarted(event.getServer()));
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
        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, event -> HyperTweaksCommands.register(event.getDispatcher()));
    }

    private void onRegister(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> {
            Block block = new ItemDuplicatorBlock();
            ModRegistries.setItemDuplicatorBlock(block);
            helper.register(ModRegistries.ITEM_DUPLICATOR_ID, block);

            Block trashCanBlock = new TrashCanBlock();
            ModRegistries.setTrashCanBlock(trashCanBlock);
            helper.register(ModRegistries.TRASH_CAN_ID, trashCanBlock);

            Block disenchantBlock = new DisenchantingTableBlock();
            ModRegistries.setDisenchantingTableBlock(disenchantBlock);
            helper.register(ModRegistries.DISENCHANTING_TABLE_ID, disenchantBlock);

            Block xpStorageBlock = new XpStorageBlock();
            ModRegistries.setXpStorageBlock(xpStorageBlock);
            helper.register(ModRegistries.XP_STORAGE_ID, xpStorageBlock);

            Block spawnBlockerBlock = new SpawnBlockerBlock();
            ModRegistries.setSpawnBlockerBlock(spawnBlockerBlock);
            helper.register(ModRegistries.SPAWN_BLOCKER_ID, spawnBlockerBlock);

            Block chunkLoaderBlock = new ChunkLoaderBlock();
            ModRegistries.setChunkLoaderBlock(chunkLoaderBlock);
            helper.register(ModRegistries.CHUNK_LOADER_ID, chunkLoaderBlock);
        });
        event.register(Registries.ITEM, helper -> {
            Item item = new BlockItem(
                    ModRegistries.itemDuplicatorBlock(),
                    new Item.Properties().setId(ModRegistries.ITEM_DUPLICATOR_ITEM_KEY).useBlockDescriptionPrefix()
            );
            ModRegistries.setItemDuplicator(item);
            helper.register(ModRegistries.ITEM_DUPLICATOR_ID, item);

            Item trashCanItem = new BlockItem(
                    ModRegistries.trashCanBlock(),
                    new Item.Properties().setId(ModRegistries.TRASH_CAN_ITEM_KEY).useBlockDescriptionPrefix()
            );
            ModRegistries.setTrashCan(trashCanItem);
            helper.register(ModRegistries.TRASH_CAN_ID, trashCanItem);

            Item disenchantItem = new BlockItem(
                    ModRegistries.disenchantingTableBlock(),
                    new Item.Properties().setId(ModRegistries.DISENCHANTING_TABLE_ITEM_KEY).useBlockDescriptionPrefix()
            );
            ModRegistries.setDisenchantingTable(disenchantItem);
            helper.register(ModRegistries.DISENCHANTING_TABLE_ID, disenchantItem);

            Item xpStorageItem = new XpStorageBlockItem(
                    ModRegistries.xpStorageBlock(),
                    new Item.Properties().setId(ModRegistries.XP_STORAGE_ITEM_KEY).useBlockDescriptionPrefix()
            );
            ModRegistries.setXpStorage(xpStorageItem);
            helper.register(ModRegistries.XP_STORAGE_ID, xpStorageItem);

            Item spawnBlockerItem = new ChunkUtilityBlockItem(
                    ModRegistries.spawnBlockerBlock(),
                    new Item.Properties().setId(ModRegistries.SPAWN_BLOCKER_ITEM_KEY).useBlockDescriptionPrefix(),
                    ChunkUtilityBlockItem.Kind.SPAWN_BLOCKER
            );
            ModRegistries.setSpawnBlocker(spawnBlockerItem);
            helper.register(ModRegistries.SPAWN_BLOCKER_ID, spawnBlockerItem);

            Item chunkLoaderItem = new ChunkUtilityBlockItem(
                    ModRegistries.chunkLoaderBlock(),
                    new Item.Properties().setId(ModRegistries.CHUNK_LOADER_ITEM_KEY).useBlockDescriptionPrefix(),
                    ChunkUtilityBlockItem.Kind.CHUNK_LOADER
            );
            ModRegistries.setChunkLoader(chunkLoaderItem);
            helper.register(ModRegistries.CHUNK_LOADER_ID, chunkLoaderItem);
        });
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> {
            BlockEntityType<XpStorageBlockEntity> xpStorageBeType = new BlockEntityType<>(
                    XpStorageBlockEntity::new,
                    Set.of(ModRegistries.xpStorageBlock())
            );
            ModRegistries.setXpStorageBlockEntityType(xpStorageBeType);
            helper.register(ModRegistries.XP_STORAGE_ID, xpStorageBeType);
        });
        event.register(Registries.MENU, helper -> {
            MenuType<ItemDuplicatorMenu> menuType = new MenuType<>(ItemDuplicatorMenu::new, FeatureFlags.VANILLA_SET);
            ModRegistries.setItemDuplicatorMenuType(menuType);
            helper.register(ModRegistries.ITEM_DUPLICATOR_ID, menuType);

            MenuType<TrashCanMenu> trashCanMenuType = new MenuType<>(TrashCanMenu::new, FeatureFlags.VANILLA_SET);
            ModRegistries.setTrashCanMenuType(trashCanMenuType);
            helper.register(ModRegistries.TRASH_CAN_ID, trashCanMenuType);

            MenuType<DisenchantingTableMenu> disenchantMenuType = new MenuType<>(DisenchantingTableMenu::new, FeatureFlags.VANILLA_SET);
            ModRegistries.setDisenchantingTableMenuType(disenchantMenuType);
            helper.register(ModRegistries.DISENCHANTING_TABLE_ID, disenchantMenuType);

            MenuType<XpStorageMenu> xpStorageMenuType = new MenuType<>(XpStorageMenu::new, FeatureFlags.VANILLA_SET);
            ModRegistries.setXpStorageMenuType(xpStorageMenuType);
            helper.register(ModRegistries.XP_STORAGE_ID, xpStorageMenuType);
        });
    }

    private void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(ModRegistries.FUNCTIONAL_BLOCKS_TAB)) {
            if (ModRegistries.itemDuplicator() != null) {
                event.accept(ModRegistries.itemDuplicator());
            }
            if (ModRegistries.trashCan() != null) {
                event.accept(ModRegistries.trashCan());
            }
            if (ModRegistries.disenchantingTable() != null) {
                event.accept(ModRegistries.disenchantingTable());
            }
            if (ModRegistries.xpStorage() != null) {
                event.accept(ModRegistries.xpStorage());
            }
            if (ModRegistries.spawnBlocker() != null) {
                event.accept(ModRegistries.spawnBlocker());
            }
            if (ModRegistries.chunkLoader() != null) {
                event.accept(ModRegistries.chunkLoader());
            }
        }
    }

    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("7").optional();
        registrar.playToClient(
                HyperTweaksPayloads.S2CPermissionSyncPayload.TYPE,
                HyperTweaksPayloads.S2CPermissionSyncPayload.STREAM_CODEC
        );
        registrar.playToClient(
                HyperTweaksPayloads.S2CChunkBorderPayload.TYPE,
                HyperTweaksPayloads.S2CChunkBorderPayload.STREAM_CODEC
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
        registrar.playToServer(
                HyperTweaksPayloads.C2SOpenDirectMenuPayload.TYPE,
                HyperTweaksPayloads.C2SOpenDirectMenuPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player && player.level().getServer() != null) {
                        ServerTweakManager.handleOpenDirectMenu(player.level().getServer(), player, payload);
                    }
                })
        );
        registrar.playToServer(
                HyperTweaksPayloads.C2SEnvironmentControlPayload.TYPE,
                HyperTweaksPayloads.C2SEnvironmentControlPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player && player.level().getServer() != null) {
                        ServerTweakManager.handleEnvironmentControl(player.level().getServer(), player, payload);
                    }
                })
        );
        registrar.playToServer(
                HyperTweaksPayloads.C2STeleportPayload.TYPE,
                HyperTweaksPayloads.C2STeleportPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player && player.level().getServer() != null) {
                        ServerTweakManager.handleTeleport(player.level().getServer(), player);
                    }
                })
        );
    }
}
