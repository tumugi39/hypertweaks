package com.tumugi.block;

import com.tumugi.config.ServerConfig;
import com.tumugi.menu.TrashCanMenu;
import com.tumugi.registry.ModRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public class TrashCanBlock extends Block implements WorldlyContainerHolder {

    private static final Component TITLE = Component.translatable("hypertweaks.trash_can.title");
    private static final TrashVoidContainer VOID_CONTAINER = new TrashVoidContainer();
    private static final int[] INPUT_SLOTS = new int[]{0};
    private static final int[] NO_SLOTS = new int[0];

    public TrashCanBlock() {
        super(BlockBehaviour.Properties.of()
                .setId(ModRegistries.TRASH_CAN_BLOCK_KEY)
                .mapColor(MapColor.METAL)
                .sound(BlockSoundSets.METAL)
                .strength(2.5F, 6.0F));
    }

    @Override
    public WorldlyContainer getContainer(BlockState state, LevelAccessor level, BlockPos pos) {
        return VOID_CONTAINER;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer && serverPlayer.level().getServer() != null) {
            if (!ServerConfig.canUseTweaks(serverPlayer.level().getServer(), serverPlayer)) {
                serverPlayer.sendOverlayMessage(Component.translatable("hypertweaks.message.locked_no_permission").withStyle(ChatFormatting.RED));
                return InteractionResult.FAIL;
            }
            if (ServerConfig.isTrashCanDisabled()) {
                serverPlayer.sendOverlayMessage(Component.translatable("hypertweaks.message.trash_can_disabled").withStyle(ChatFormatting.RED));
                return InteractionResult.FAIL;
            }
            serverPlayer.openMenu(state.getMenuProvider(level, pos));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider(
                (containerId, inventory, p) -> new TrashCanMenu(containerId, inventory, ContainerLevelAccess.create(level, pos)),
                TITLE
        );
    }

    private static final class TrashVoidContainer implements WorldlyContainer {

        @Override
        public int[] getSlotsForFace(Direction side) {
            return ServerConfig.isTrashCanDisabled() ? NO_SLOTS : INPUT_SLOTS;
        }

        @Override
        public boolean canPlaceItemThroughFace(int index, ItemStack itemStack, @Nullable Direction direction) {
            return index == 0 && !ServerConfig.isTrashCanDisabled() && !itemStack.isEmpty();
        }

        @Override
        public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
            return false;
        }

        @Override
        public int getContainerSize() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            // Immediately void any inserted item
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean stillValid(Player player) {
            return false;
        }

        @Override
        public boolean canPlaceItem(int index, ItemStack stack) {
            return index == 0 && !ServerConfig.isTrashCanDisabled() && !stack.isEmpty();
        }

        @Override
        public void clearContent() {
        }
    }
}
