package com.tumugi.menu;

import com.tumugi.block.entity.XpStorageBlockEntity;
import com.tumugi.config.ServerConfig;
import com.tumugi.registry.ModRegistries;
import com.tumugi.util.XpUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class XpStorageMenu extends AbstractContainerMenu {

    public static final int BUTTON_DEPOSIT_100 = 0;
    public static final int BUTTON_DEPOSIT_1000 = 1;
    public static final int BUTTON_DEPOSIT_1LV = 2;
    public static final int BUTTON_DEPOSIT_ALL = 3;

    public static final int BUTTON_WITHDRAW_100 = 4;
    public static final int BUTTON_WITHDRAW_1000 = 5;
    public static final int BUTTON_WITHDRAW_1LV = 6;
    public static final int BUTTON_WITHDRAW_ALL = 7;

    private final ContainerLevelAccess access;
    private final @Nullable XpStorageBlockEntity blockEntity;
    private int clientStoredXp = 0;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            int value = blockEntity != null ? blockEntity.getStoredXp() : clientStoredXp;
            return switch (index) {
                case 0 -> value & 0xFFFF;
                case 1 -> (value >>> 16) & 0xFFFF;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                clientStoredXp = (clientStoredXp & 0xFFFF0000) | (value & 0xFFFF);
            } else if (index == 1) {
                clientStoredXp = (clientStoredXp & 0x0000FFFF) | ((value & 0xFFFF) << 16);
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public XpStorageMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL, null);
    }

    public XpStorageMenu(
            int containerId,
            Inventory playerInventory,
            ContainerLevelAccess access,
            @Nullable XpStorageBlockEntity blockEntity
    ) {
        super(ModRegistries.xpStorageMenuType(), containerId);
        this.access = access;
        this.blockEntity = blockEntity;
        this.addDataSlots(this.data);
    }

    public int getStoredXp() {
        return (this.data.get(0) & 0xFFFF) | ((this.data.get(1) & 0xFFFF) << 16);
    }

    private boolean canUseStorage(Player player) {
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.level().getServer() != null) {
            return ServerConfig.canUseXpStorage(serverPlayer.level().getServer(), serverPlayer);
        }
        return true;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (!canUseStorage(player) || !(player instanceof ServerPlayer serverPlayer) || this.blockEntity == null) {
            return false;
        }
        int playerXp = XpUtils.getPlayerTotalXp(serverPlayer);
        int storedXp = this.blockEntity.getStoredXp();
        boolean changed = false;

        switch (buttonId) {
            case BUTTON_DEPOSIT_100 -> changed = deposit(serverPlayer, playerXp, 100);
            case BUTTON_DEPOSIT_1000 -> changed = deposit(serverPlayer, playerXp, 1000);
            case BUTTON_DEPOSIT_1LV -> {
                int lvAmount = serverPlayer.experienceLevel > 0
                        ? XpUtils.xpNeededForLevel(serverPlayer.experienceLevel - 1)
                        : playerXp;
                changed = deposit(serverPlayer, playerXp, Math.max(1, lvAmount));
            }
            case BUTTON_DEPOSIT_ALL -> changed = deposit(serverPlayer, playerXp, playerXp);
            case BUTTON_WITHDRAW_100 -> changed = withdraw(serverPlayer, playerXp, storedXp, 100);
            case BUTTON_WITHDRAW_1000 -> changed = withdraw(serverPlayer, playerXp, storedXp, 1000);
            case BUTTON_WITHDRAW_1LV -> {
                int nextLvTotal = XpUtils.xpForLevel(serverPlayer.experienceLevel + 1);
                int needed = Math.max(1, nextLvTotal - playerXp);
                changed = withdraw(serverPlayer, playerXp, storedXp, needed);
            }
            case BUTTON_WITHDRAW_ALL -> changed = withdraw(serverPlayer, playerXp, storedXp, storedXp);
            default -> {
                return false;
            }
        }

        if (changed) {
            serverPlayer.level().playSound(
                    null,
                    serverPlayer.getX(),
                    serverPlayer.getY(),
                    serverPlayer.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.PLAYERS,
                    0.35F,
                    1.0F
            );
            this.broadcastChanges();
        }
        return changed;
    }

    private boolean deposit(ServerPlayer player, int playerXp, int wanted) {
        if (this.blockEntity == null || playerXp <= 0 || wanted <= 0) {
            return false;
        }
        int room = Integer.MAX_VALUE - this.blockEntity.getStoredXp();
        int amount = Math.min(wanted, Math.min(playerXp, room));
        if (amount <= 0) {
            return false;
        }
        int added = this.blockEntity.addXp(amount);
        if (added <= 0) {
            return false;
        }
        XpUtils.setPlayerTotalXp(player, playerXp - added);
        return true;
    }

    private boolean withdraw(ServerPlayer player, int playerXp, int storedXp, int wanted) {
        if (this.blockEntity == null || storedXp <= 0 || wanted <= 0) {
            return false;
        }
        int room = Integer.MAX_VALUE - playerXp;
        int amount = Math.min(wanted, Math.min(storedXp, room));
        if (amount <= 0) {
            return false;
        }
        int taken = this.blockEntity.takeXp(amount);
        if (taken <= 0) {
            return false;
        }
        XpUtils.setPlayerTotalXp(player, playerXp + taken);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        if (!player.isAlive() || !canUseStorage(player)) {
            return false;
        }
        return stillValid(this.access, player, ModRegistries.xpStorageBlock());
    }
}
