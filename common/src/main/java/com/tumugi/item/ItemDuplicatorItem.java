package com.tumugi.item;

import com.tumugi.config.ServerConfig;
import com.tumugi.menu.ItemDuplicatorMenu;
import com.tumugi.registry.ModRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class ItemDuplicatorItem extends Item {

    public ItemDuplicatorItem() {
        super(new Item.Properties().setId(ModRegistries.ITEM_DUPLICATOR_KEY).stacksTo(1));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer && serverPlayer.level().getServer() != null) {
            if (!ServerConfig.canUseTweaks(serverPlayer.level().getServer(), serverPlayer)) {
                serverPlayer.sendOverlayMessage(Component.translatable("hypertweaks.message.locked_no_permission").withStyle(ChatFormatting.RED));
                return InteractionResult.FAIL;
            }
            if (ServerConfig.isItemDuplicatorDisabled()) {
                serverPlayer.sendOverlayMessage(Component.translatable("hypertweaks.message.duplicator_disabled").withStyle(ChatFormatting.RED));
                return InteractionResult.FAIL;
            }
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (containerId, inventory, p) -> new ItemDuplicatorMenu(containerId, inventory),
                    Component.translatable("hypertweaks.duplicator.title")
            ));
        }
        return InteractionResult.SUCCESS;
    }
}
