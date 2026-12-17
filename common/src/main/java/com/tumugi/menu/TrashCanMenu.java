package com.tumugi.menu;

import com.tumugi.config.ServerConfig;
import com.tumugi.registry.ModRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class TrashCanMenu extends AbstractContainerMenu {

    public static final int BUTTON_CLEAR_ALL = 0;

    private static final int TRASH_SLOTS = 27;
    private static final int INV_START = 27;
    private static final int INV_END = 63;

    private final ContainerLevelAccess access;
    private final SimpleContainer trashContainer = new SimpleContainer(TRASH_SLOTS);

    public TrashCanMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public TrashCanMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(ModRegistries.trashCanMenuType(), containerId);
        this.access = access;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int index = row * 9 + col;
                this.addSlot(new Slot(this.trashContainer, index, 8 + col * 18, 28 + row * 18));
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 116 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 174));
        }
    }

    private boolean canUseTrashCan(Player player) {
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.level().getServer() != null) {
            return ServerConfig.canUseTrashCan(serverPlayer.level().getServer(), serverPlayer);
        }
        return true;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (!canUseTrashCan(player)) {
            return false;
        }
        if (buttonId == BUTTON_CLEAR_ALL) {
            this.trashContainer.clearContent();
            this.broadcastChanges();
            return true;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        if (slotIndex < 0 || slotIndex >= this.slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = this.slots.get(slotIndex);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (slotIndex < TRASH_SLOTS) {
            if (!this.moveItemStackTo(stack, INV_START, INV_END, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!this.moveItemStackTo(stack, 0, TRASH_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        // Immediately destroy all trashed items when closing the UI
        this.trashContainer.clearContent();
    }

    @Override
    public boolean stillValid(Player player) {
        if (!player.isAlive() || !canUseTrashCan(player)) {
            return false;
        }
        return stillValid(this.access, player, ModRegistries.trashCanBlock());
    }
}
