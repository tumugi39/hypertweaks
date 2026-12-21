package com.tumugi.block;

import com.tumugi.block.entity.XpStorageBlockEntity;
import com.tumugi.config.ServerConfig;
import com.tumugi.menu.XpStorageMenu;
import com.tumugi.registry.ModRegistries;
import com.tumugi.util.XpUtils;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class XpStorageBlock extends Block implements EntityBlock {

    private static final Component TITLE = Component.translatable("hypertweaks.xp_storage.title");
    private static final String TAG_STORED_XP = "StoredXp";

    public XpStorageBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.EMERALD)
                .sound(SoundType.METAL)
                .strength(3.0F, 6.0F)
                .lightLevel(state -> 6));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new XpStorageBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer && serverPlayer.level().getServer() != null) {
            if (!ServerConfig.canUseTweaks(serverPlayer.level().getServer(), serverPlayer)) {
                serverPlayer.displayClientMessage(Component.translatable("hypertweaks.message.locked_no_permission").withStyle(ChatFormatting.RED), true);
                return InteractionResult.FAIL;
            }
            if (ServerConfig.isXpStorageDisabled()) {
                serverPlayer.displayClientMessage(Component.translatable("hypertweaks.message.xp_storage_disabled").withStyle(ChatFormatting.RED), true);
                return InteractionResult.FAIL;
            }
            serverPlayer.openMenu(state.getMenuProvider(level, pos));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected @Nullable MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        XpStorageBlockEntity xpBe = be instanceof XpStorageBlockEntity storage ? storage : null;
        return new SimpleMenuProvider(
                (containerId, inventory, p) -> new XpStorageMenu(containerId, inventory, ContainerLevelAccess.create(level, pos), xpBe),
                TITLE
        );
    }

    public static int getStoredXpFromStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null) {
            return 0;
        }
        return Math.max(0, custom.copyTag().getInt(TAG_STORED_XP));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        int stored = getStoredXpFromStack(stack);
        if (stored > 0) {
            tooltipComponents.add(
                    Component.translatable(
                            "hypertweaks.xp_storage.tooltip.stored",
                            String.format(Locale.ROOT, "%,d", stored),
                            XpUtils.levelForTotalXp(stored)
                    ).withStyle(ChatFormatting.GREEN)
            );
        } else {
            tooltipComponents.add(
                    Component.translatable("hypertweaks.xp_storage.tooltip.empty").withStyle(ChatFormatting.GRAY)
            );
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            int stored = getStoredXpFromStack(stack);
            if (stored > 0 && level.getBlockEntity(pos) instanceof XpStorageBlockEntity xpBe) {
                xpBe.setStoredXp(stored);
            }
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> drops = super.getDrops(state, builder);
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof XpStorageBlockEntity xpBe && xpBe.getStoredXp() > 0) {
            int stored = xpBe.getStoredXp();
            for (ItemStack drop : drops) {
                if (drop.is(ModRegistries.xpStorage())) {
                    CustomData.update(DataComponents.CUSTOM_DATA, drop, tag -> tag.putInt(TAG_STORED_XP, stored));
                }
            }
        }
        return drops;
    }
}
