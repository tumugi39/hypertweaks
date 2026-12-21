package com.tumugi.block;

import com.tumugi.config.ServerConfig;
import com.tumugi.network.HyperTweaksPayloads;
import com.tumugi.platform.Services;
import com.tumugi.registry.ModRegistries;
import com.tumugi.server.ChunkBlockManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * Force-loads its containing chunk while placed and cleans up immediately upon removal.
 */
public class ChunkLoaderBlock extends Block {

    public ChunkLoaderBlock() {
        super(BlockBehaviour.Properties.of()
                .setId(ModRegistries.CHUNK_LOADER_BLOCK_KEY)
                .mapColor(MapColor.COLOR_PURPLE)
                .sound(BlockSoundSets.METAL)
                .strength(3.0F, 6.0F)
                .lightLevel(state -> 8)
                .pushReaction(PushReaction.IMMOVEABLE));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level instanceof ServerLevel serverLevel && !oldState.is(this)) {
            ChunkBlockManager.registerChunkLoader(serverLevel, pos, null);
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level instanceof ServerLevel serverLevel && placer instanceof ServerPlayer serverPlayer) {
            ChunkBlockManager.registerChunkLoader(serverLevel, pos, serverPlayer.getUUID());
            int count = ChunkBlockManager.getChunkLoaderCount(serverPlayer.getUUID());
            int max = ServerConfig.getMaxChunkLoadersPerPlayer();
            if (max < 0) {
                serverPlayer.sendSystemMessage(
                        Component.translatable("hypertweaks.message.chunk_loader_placed_unlimited", count)
                                .withStyle(ChatFormatting.GREEN)
                );
            } else {
                serverPlayer.sendSystemMessage(
                        Component.translatable("hypertweaks.message.chunk_loader_placed", count, max)
                                .withStyle(ChatFormatting.GREEN)
                );
            }
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if (!level.getBlockState(pos).is(this)) {
            ChunkBlockManager.unregisterChunkLoader(level, pos);
        }
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer serverPlayer && level instanceof ServerLevel) {
            if (ServerConfig.isChunkLoaderDisabled()) {
                serverPlayer.sendSystemMessage(
                        Component.translatable("hypertweaks.message.chunk_loader_disabled").withStyle(ChatFormatting.RED)
                );
            } else {
                int chunkX = SectionPos.blockToSectionCoord(pos.getX());
                int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());
                Services.PLATFORM.sendToPlayer(
                        serverPlayer,
                        new HyperTweaksPayloads.S2CChunkBorderPayload(chunkX, chunkZ, pos.getY(), 0xFFC77DFF, 160)
                );
                int count = ChunkBlockManager.getChunkLoaderCount(serverPlayer.getUUID());
                int max = ServerConfig.getMaxChunkLoadersPerPlayer();
                if (max < 0) {
                    serverPlayer.sendSystemMessage(
                            Component.translatable("hypertweaks.chunk_loader.status_active_unlimited", chunkX, chunkZ, count)
                                    .withStyle(ChatFormatting.LIGHT_PURPLE)
                    );
                } else {
                    serverPlayer.sendSystemMessage(
                            Component.translatable("hypertweaks.chunk_loader.status_active", chunkX, chunkZ, count, max)
                                    .withStyle(ChatFormatting.LIGHT_PURPLE)
                    );
                }
            }
        }
        return InteractionResult.SUCCESS;
    }
}
