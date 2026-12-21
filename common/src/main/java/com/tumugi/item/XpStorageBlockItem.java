package com.tumugi.item;

import com.tumugi.block.XpStorageBlock;
import com.tumugi.util.XpUtils;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

/**
 * BlockItem for XP Storage that displays stored experience points in the item tooltip.
 */
public class XpStorageBlockItem extends BlockItem {

    public XpStorageBlockItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> builder,
            TooltipFlag tooltipFlag
    ) {
        super.appendHoverText(stack, context, display, builder, tooltipFlag);
        int stored = XpStorageBlock.getStoredXpFromStack(stack);
        if (stored > 0) {
            builder.accept(
                    Component.translatable(
                            "hypertweaks.xp_storage.tooltip.stored",
                            String.format(Locale.ROOT, "%,d", stored),
                            XpUtils.levelForTotalXp(stored)
                    ).withStyle(ChatFormatting.GREEN)
            );
        } else {
            builder.accept(
                    Component.translatable("hypertweaks.xp_storage.tooltip.empty").withStyle(ChatFormatting.GRAY)
            );
        }
    }
}
