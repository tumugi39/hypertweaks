package com.tumugi.registry;

import com.tumugi.Constants;
import com.tumugi.menu.ItemDuplicatorMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModRegistries {

    public static final Identifier ITEM_DUPLICATOR_ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "item_duplicator");
    public static final ResourceKey<Block> ITEM_DUPLICATOR_BLOCK_KEY = ResourceKey.create(Registries.BLOCK, ITEM_DUPLICATOR_ID);
    public static final ResourceKey<Item> ITEM_DUPLICATOR_ITEM_KEY = ResourceKey.create(Registries.ITEM, ITEM_DUPLICATOR_ID);
    public static final ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS_TAB = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.withDefaultNamespace("functional_blocks")
    );

    private static Block itemDuplicatorBlock;
    private static Item itemDuplicator;
    private static MenuType<ItemDuplicatorMenu> itemDuplicatorMenuType;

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
}
