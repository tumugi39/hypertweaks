package com.tumugi.menu;

import com.tumugi.server.ServerTweakManager;
import com.tumugi.tweak.TweakId;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class DirectMenuHandler {

    private static final Component CRAFTING_TITLE = Component.translatable("container.crafting");
    private static final Component ANVIL_TITLE = Component.translatable("container.repair");
    private static final Component ENDER_CHEST_TITLE = Component.translatable("container.enderchest");

    private DirectMenuHandler() {
    }

    public static void openDirectMenu(ServerPlayer player, TweakId id) {
        if (player.isSpectator() || !ServerTweakManager.isTweakActive(player, id)) {
            return;
        }
        switch (id) {
            case DIRECT_CRAFTING_TABLE -> {
                player.openMenu(new SimpleMenuProvider(
                        (containerId, inventory, p) -> new RemoteCraftingMenu(
                                containerId,
                                inventory,
                                ContainerLevelAccess.create(player.level(), player.blockPosition())
                        ),
                        CRAFTING_TITLE
                ));
                player.awardStat(Stats.INTERACT_WITH_CRAFTING_TABLE);
            }
            case DIRECT_ANVIL -> {
                player.openMenu(new SimpleMenuProvider(
                        (containerId, inventory, p) -> new RemoteAnvilMenu(containerId, inventory),
                        ANVIL_TITLE
                ));
                player.awardStat(Stats.INTERACT_WITH_ANVIL);
            }
            case DIRECT_ENDER_CHEST -> {
                PlayerEnderChestContainer container = player.getEnderChestInventory();
                container.setActiveChest(null);
                player.openMenu(new SimpleMenuProvider(
                        (containerId, inventory, p) -> new RemoteEnderChestMenu(containerId, inventory, container),
                        ENDER_CHEST_TITLE
                ));
                player.awardStat(Stats.OPEN_ENDERCHEST);
                player.level().playSound(
                        null,
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        SoundEvents.ENDER_CHEST_OPEN,
                        SoundSource.BLOCKS,
                        0.5F,
                        player.level().getRandom().nextFloat() * 0.1F + 0.9F
                );
            }
            default -> {
            }
        }
    }

    private static final class RemoteCraftingMenu extends CraftingMenu {
        private RemoteCraftingMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
            super(containerId, inventory, access);
        }

        @Override
        public boolean stillValid(Player player) {
            return player instanceof ServerPlayer sp
                    && ServerTweakManager.isTweakActive(sp, TweakId.DIRECT_CRAFTING_TABLE);
        }
    }

    private static final class RemoteAnvilMenu extends AnvilMenu {
        private RemoteAnvilMenu(int containerId, Inventory inventory) {
            super(containerId, inventory, ContainerLevelAccess.NULL);
        }

        @Override
        protected boolean isValidBlock(BlockState state) {
            return true;
        }

        @Override
        public boolean stillValid(Player player) {
            return player instanceof ServerPlayer sp
                    && ServerTweakManager.isTweakActive(sp, TweakId.DIRECT_ANVIL);
        }

        @Override
        protected void onTake(Player player, ItemStack carried) {
            super.onTake(player, carried);
            if (player instanceof ServerPlayer sp) {
                sp.level().levelEvent(1030, sp.blockPosition(), 0);
            }
        }

        @Override
        public void removed(Player player) {
            super.removed(player);
            this.clearContainer(player, this.inputSlots);
        }
    }

    private static final class RemoteEnderChestMenu extends ChestMenu {
        private RemoteEnderChestMenu(int containerId, Inventory inventory, PlayerEnderChestContainer container) {
            super(MenuType.GENERIC_9x3, containerId, inventory, container, 3);
        }

        @Override
        public boolean stillValid(Player player) {
            return player instanceof ServerPlayer sp
                    && ServerTweakManager.isTweakActive(sp, TweakId.DIRECT_ENDER_CHEST)
                    && super.stillValid(player);
        }
    }
}
