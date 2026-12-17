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

public class ItemDuplicatorMenu extends AbstractContainerMenu {

    public static final int BUTTON_DUP_ONE = 0;
    public static final int BUTTON_DUP_STACK = 1;
    public static final int BUTTON_DUP_FILL = 2;

    private static final int TEMPLATE_SLOT = 0;
    private static final int OUTPUT_SLOT = 1;
    private static final int INV_START = 2;
    private static final int INV_END = 38;

    private final ContainerLevelAccess access;

    private final SimpleContainer templateContainer = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            updateOutputSlot();
        }
    };

    private final SimpleContainer outputContainer = new SimpleContainer(1);

    public ItemDuplicatorMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public ItemDuplicatorMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(ModRegistries.itemDuplicatorMenuType(), containerId);
        this.access = access;

        this.addSlot(new Slot(this.templateContainer, 0, 44, 32));
        this.addSlot(new Slot(this.outputContainer, 0, 116, 32) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                return canDuplicate(player) && !templateContainer.getItem(0).isEmpty();
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                super.onTake(player, stack);
                updateOutputSlot();
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 102 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 160));
        }
    }

    private void updateOutputSlot() {
        ItemStack template = this.templateContainer.getItem(0);
        if (template.isEmpty()) {
            this.outputContainer.setItem(0, ItemStack.EMPTY);
        } else {
            this.outputContainer.setItem(0, template.copyWithCount(template.getMaxStackSize()));
        }
        this.broadcastChanges();
    }

    private boolean canDuplicate(Player player) {
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.level().getServer() != null) {
            return ServerConfig.canUseItemDuplicator(serverPlayer.level().getServer(), serverPlayer);
        }
        return true;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (!canDuplicate(player)) {
            return false;
        }
        ItemStack template = this.templateContainer.getItem(0);
        if (template.isEmpty()) {
            return false;
        }

        switch (buttonId) {
            case BUTTON_DUP_ONE -> {
                giveCopy(player, template.copyWithCount(1), true);
                return true;
            }
            case BUTTON_DUP_STACK -> {
                giveCopy(player, template.copyWithCount(template.getMaxStackSize()), true);
                return true;
            }
            case BUTTON_DUP_FILL -> {
                int maxStack = template.getMaxStackSize();
                for (int i = 0; i < 36; i++) {
                    ItemStack copy = template.copyWithCount(maxStack);
                    if (!player.getInventory().add(copy)) {
                        break;
                    }
                }
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    private static void giveCopy(Player player, ItemStack stack, boolean dropIfFull) {
        if (!player.getInventory().add(stack) && dropIfFull) {
            player.drop(stack, false);
        }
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

        if (slotIndex == OUTPUT_SLOT) {
            if (!canDuplicate(player)) {
                return ItemStack.EMPTY;
            }
            ItemStack template = this.templateContainer.getItem(0);
            if (!template.isEmpty()) {
                ItemStack copy = template.copyWithCount(template.getMaxStackSize());
                this.moveItemStackTo(copy, INV_START, INV_END, true);
                updateOutputSlot();
            }
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (slotIndex == TEMPLATE_SLOT) {
            if (!this.moveItemStackTo(stack, INV_START, INV_END, true)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            updateOutputSlot();
            return original;
        }

        // Player inventory -> template slot
        if (this.templateContainer.getItem(0).isEmpty()) {
            if (!this.moveItemStackTo(stack, TEMPLATE_SLOT, TEMPLATE_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            updateOutputSlot();
            return original;
        }

        return ItemStack.EMPTY;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.outputContainer.setItem(0, ItemStack.EMPTY);
        this.clearContainer(player, this.templateContainer);
    }

    @Override
    public boolean stillValid(Player player) {
        if (!player.isAlive() || !canDuplicate(player)) {
            return false;
        }
        return stillValid(this.access, player, ModRegistries.itemDuplicatorBlock());
    }
}
