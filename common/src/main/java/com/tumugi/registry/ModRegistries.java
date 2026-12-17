package com.tumugi.registry;

import com.tumugi.Constants;
import com.tumugi.block.entity.XpStorageBlockEntity;
import com.tumugi.menu.DisenchantingTableMenu;
import com.tumugi.menu.ItemDuplicatorMenu;
import com.tumugi.menu.TrashCanMenu;
import com.tumugi.menu.XpStorageMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModRegistries {

    public static final ResourceLocation ITEM_DUPLICATOR_ID = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "item_duplicator");
    public static final ResourceKey<Block> ITEM_DUPLICATOR_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, ITEM_DUPLICATOR_ID);
    public static final ResourceKey<Item> ITEM_DUPLICATOR_ITEM_KEY = ResourceKey.create(Registries.ITEM, ITEM_DUPLICATOR_ID);
    public static final ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS_TAB = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            ResourceLocation.withDefaultNamespace("functional_blocks")
    );

    public static final ResourceLocation TRASH_CAN_ID = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "trash_can");
    public static final ResourceKey<Block> TRASH_CAN_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, TRASH_CAN_ID);
    public static final ResourceKey<Item> TRASH_CAN_ITEM_KEY = ResourceKey.create(Registries.ITEM, TRASH_CAN_ID);

    public static final ResourceLocation DISENCHANTING_TABLE_ID = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "disenchanting_table");
    public static final ResourceKey<Block> DISENCHANTING_TABLE_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, DISENCHANTING_TABLE_ID);
    public static final ResourceKey<Item> DISENCHANTING_TABLE_ITEM_KEY = ResourceKey.create(Registries.ITEM, DISENCHANTING_TABLE_ID);

    public static final ResourceLocation XP_STORAGE_ID = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "xp_storage");
    public static final ResourceKey<Block> XP_STORAGE_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, XP_STORAGE_ID);
    public static final ResourceKey<Item> XP_STORAGE_ITEM_KEY = ResourceKey.create(Registries.ITEM, XP_STORAGE_ID);

    public static final ResourceLocation SPAWN_BLOCKER_ID = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "spawn_blocker");
    public static final ResourceKey<Block> SPAWN_BLOCKER_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, SPAWN_BLOCKER_ID);
    public static final ResourceKey<Item> SPAWN_BLOCKER_ITEM_KEY = ResourceKey.create(Registries.ITEM, SPAWN_BLOCKER_ID);

    public static final ResourceLocation CHUNK_LOADER_ID = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "chunk_loader");
    public static final ResourceKey<Block> CHUNK_LOADER_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, CHUNK_LOADER_ID);
    public static final ResourceKey<Item> CHUNK_LOADER_ITEM_KEY = ResourceKey.create(Registries.ITEM, CHUNK_LOADER_ID);

    private static Block itemDuplicatorBlock;
    private static Item itemDuplicator;
    private static MenuType<ItemDuplicatorMenu> itemDuplicatorMenuType;

    private static Block trashCanBlock;
    private static Item trashCan;
    private static MenuType<TrashCanMenu> trashCanMenuType;

    private static Block disenchantingTableBlock;
    private static Item disenchantingTable;
    private static MenuType<DisenchantingTableMenu> disenchantingTableMenuType;

    private static Block xpStorageBlock;
    private static Item xpStorage;
    private static BlockEntityType<XpStorageBlockEntity> xpStorageBlockEntityType;
    private static MenuType<XpStorageMenu> xpStorageMenuType;
    private static Block spawnBlockerBlock;
    private static Item spawnBlocker;
    private static Block chunkLoaderBlock;
    private static Item chunkLoader;

    private ModRegistries() {
    }

    public static Block itemDuplicatorBlock() {
        return itemDuplicatorBlock;
    }

    public static void setItemDuplicatorBlock(Block block) {
        itemDuplicatorBlock = block;
    }

    public static Item itemDuplicator() {
        return itemDuplicator;
    }

    public static void setItemDuplicator(Item item) {
        itemDuplicator = item;
    }

    public static MenuType<ItemDuplicatorMenu> itemDuplicatorMenuType() {
        return itemDuplicatorMenuType;
    }

    public static void setItemDuplicatorMenuType(MenuType<ItemDuplicatorMenu> menuType) {
        itemDuplicatorMenuType = menuType;
    }

    public static Block trashCanBlock() {
        return trashCanBlock;
    }

    public static void setTrashCanBlock(Block block) {
        trashCanBlock = block;
    }

    public static Item trashCan() {
        return trashCan;
    }

    public static void setTrashCan(Item item) {
        trashCan = item;
    }

    public static MenuType<TrashCanMenu> trashCanMenuType() {
        return trashCanMenuType;
    }

    public static void setTrashCanMenuType(MenuType<TrashCanMenu> menuType) {
        trashCanMenuType = menuType;
    }

    public static Block disenchantingTableBlock() {
        return disenchantingTableBlock;
    }

    public static void setDisenchantingTableBlock(Block block) {
        disenchantingTableBlock = block;
    }

    public static Item disenchantingTable() {
        return disenchantingTable;
    }

    public static void setDisenchantingTable(Item item) {
        disenchantingTable = item;
    }

    public static MenuType<DisenchantingTableMenu> disenchantingTableMenuType() {
        return disenchantingTableMenuType;
    }

    public static void setDisenchantingTableMenuType(MenuType<DisenchantingTableMenu> menuType) {
        disenchantingTableMenuType = menuType;
    }

    public static Block xpStorageBlock() {
        return xpStorageBlock;
    }

    public static void setXpStorageBlock(Block block) {
        xpStorageBlock = block;
    }

    public static Item xpStorage() {
        return xpStorage;
    }

    public static void setXpStorage(Item item) {
        xpStorage = item;
    }

    public static BlockEntityType<XpStorageBlockEntity> xpStorageBlockEntityType() {
        return xpStorageBlockEntityType;
    }

    public static void setXpStorageBlockEntityType(BlockEntityType<XpStorageBlockEntity> blockEntityType) {
        xpStorageBlockEntityType = blockEntityType;
    }

    public static MenuType<XpStorageMenu> xpStorageMenuType() {
        return xpStorageMenuType;
    }

    public static void setXpStorageMenuType(MenuType<XpStorageMenu> menuType) {
        xpStorageMenuType = menuType;
    }

    public static Block spawnBlockerBlock() {
        return spawnBlockerBlock;
    }

    public static void setSpawnBlockerBlock(Block block) {
        spawnBlockerBlock = block;
    }

    public static Item spawnBlocker() {
        return spawnBlocker;
    }

    public static void setSpawnBlocker(Item item) {
        spawnBlocker = item;
    }

    public static Block chunkLoaderBlock() {
        return chunkLoaderBlock;
    }

    public static void setChunkLoaderBlock(Block block) {
        chunkLoaderBlock = block;
    }

    public static Item chunkLoader() {
        return chunkLoader;
    }

    public static void setChunkLoader(Item item) {
        chunkLoader = item;
    }
}
