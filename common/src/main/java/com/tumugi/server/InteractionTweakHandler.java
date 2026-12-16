package com.tumugi.server;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class InteractionTweakHandler {

    private InteractionTweakHandler() {
    }

    public static boolean tryRightClickHarvest(ServerPlayer player, ServerLevel level, BlockPos pos, ItemStack heldTool) {
        if (!ServerTweakManager.isRightClickHarvestActive(player) || player.isShiftKeyDown()) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        BlockState replantState = getReplantState(block, state);
        if (replantState == null) {
            return false;
        }

        List<ItemStack> drops = Block.getDrops(state, level, pos, null, player, heldTool);
        Item seedItem = resolveSeedItem(block);
        boolean consumedSeed = false;
        for (ItemStack drop : drops) {
            if (!consumedSeed && seedItem != Items.AIR && drop.is(seedItem) && drop.getCount() > 0) {
                drop.shrink(1);
                consumedSeed = true;
            }
            if (!drop.isEmpty()) {
                Block.popResource(level, pos, drop);
            }
        }

        level.setBlock(pos, replantState, Block.UPDATE_ALL);
        state.getSounds(level).breakSound().ifPresent(sound -> level.playSound(
                null,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                sound,
                SoundSource.BLOCKS,
                0.8F,
                1.0F
        ));
        return true;
    }

    private static BlockState getReplantState(Block block, BlockState state) {
        if (block instanceof CropBlock crop) {
            return crop.isMaxAge(state) ? crop.getStateForAge(0) : null;
        }
        if (block instanceof NetherWartBlock) {
            return state.getValue(NetherWartBlock.AGE) >= NetherWartBlock.MAX_AGE
                    ? state.setValue(NetherWartBlock.AGE, 0)
                    : null;
        }
        if (block instanceof CocoaBlock) {
            return state.getValue(CocoaBlock.AGE) >= CocoaBlock.MAX_AGE
                    ? state.setValue(CocoaBlock.AGE, 0)
                    : null;
        }
        return null;
    }

    private static Item resolveSeedItem(Block block) {
        if (block == Blocks.WHEAT) {
            return Items.WHEAT_SEEDS;
        }
        if (block == Blocks.BEETROOTS) {
            return Items.BEETROOT_SEEDS;
        }
        if (block == Blocks.CARROTS) {
            return Items.CARROT;
        }
        if (block == Blocks.POTATOES) {
            return Items.POTATO;
        }
        if (block == Blocks.NETHER_WART) {
            return Items.NETHER_WART;
        }
        if (block == Blocks.COCOA) {
            return Items.COCOA_BEANS;
        }
        return block.asItem();
    }

    public static void tryAutoRefill(ServerPlayer player, InteractionHand hand, ItemStack placedSample) {
        if (player.isCreative() || !ServerTweakManager.isAutoRefillActive(player)) {
            return;
        }
        if (placedSample.isEmpty() || !player.getItemInHand(hand).isEmpty()) {
            return;
        }
        Inventory inv = player.getInventory();
        int skipSlot = hand == InteractionHand.MAIN_HAND ? inv.getSelectedSlot() : -1;

        int foundSlot = findMatchingSlot(inv, skipSlot, placedSample, true);
        if (foundSlot < 0) {
            foundSlot = findMatchingSlot(inv, skipSlot, placedSample, false);
        }
        if (foundSlot < 0) {
            return;
        }

        ItemStack replacement = inv.getItem(foundSlot);
        player.setItemInHand(hand, replacement);
        inv.setItem(foundSlot, ItemStack.EMPTY);
        player.inventoryMenu.broadcastChanges();
    }

    private static int findMatchingSlot(Inventory inv, int skipSlot, ItemStack sample, boolean strictComponents) {
        // Search main inventory (9..35) first, then hotbar (0..8)
        for (int i = 9; i < 36; i++) {
            if (matchesSlot(inv, i, skipSlot, sample, strictComponents)) {
                return i;
            }
        }
        for (int i = 0; i < 9; i++) {
            if (matchesSlot(inv, i, skipSlot, sample, strictComponents)) {
                return i;
            }
        }
        return -1;
    }

    private static boolean matchesSlot(Inventory inv, int index, int skipSlot, ItemStack sample, boolean strictComponents) {
        if (index == skipSlot) {
            return false;
        }
        ItemStack stack = inv.getItem(index);
        if (stack.isEmpty()) {
            return false;
        }
        return strictComponents
                ? ItemStack.isSameItemSameComponents(stack, sample)
                : stack.is(sample.getItem());
    }
}
