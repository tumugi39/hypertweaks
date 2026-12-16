package com.tumugi.block;

import com.tumugi.config.ServerConfig;
import com.tumugi.menu.DisenchantingTableMenu;
import com.tumugi.registry.ModRegistries;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DisenchantingTableBlock extends Block {

    private static final Component TITLE = Component.translatable("hypertweaks.disenchanting_table.title");
    private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0);

    public DisenchantingTableBlock() {
        super(BlockBehaviour.Properties.of()
                .setId(ModRegistries.DISENCHANTING_TABLE_BLOCK_KEY)
                .mapColor(MapColor.COLOR_PURPLE)
                .sound(BlockSoundSets.STONE)
                .strength(4.0F, 1200.0F)
                .lightLevel(state -> 5));
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer && serverPlayer.level().getServer() != null) {
            if (!ServerConfig.canUseTweaks(serverPlayer.level().getServer(), serverPlayer)) {
                serverPlayer.sendOverlayMessage(Component.translatable("hypertweaks.message.locked_no_permission").withStyle(ChatFormatting.RED));
                return InteractionResult.FAIL;
            }
            if (ServerConfig.isDisenchantingTableDisabled()) {
                serverPlayer.sendOverlayMessage(Component.translatable("hypertweaks.message.disenchanting_table_disabled").withStyle(ChatFormatting.RED));
                return InteractionResult.FAIL;
            }
            serverPlayer.openMenu(state.getMenuProvider(level, pos));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider(
                (containerId, inventory, p) -> new DisenchantingTableMenu(containerId, inventory, ContainerLevelAccess.create(level, pos)),
                TITLE
        );
    }
}
