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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Disables natural hostile mob spawning in the chunk where it is placed.
 */
public class SpawnBlockerBlock extends Block {

    public SpawnBlockerBlock() {
        super(BlockBehaviour.Properties.of()
                .setId(ModRegistries.SPAWN_BLOCKER_BLOCK_KEY)
                .mapColor(MapColor.COLOR_BLUE)
                .sound(BlockSoundSets.METAL)
                .strength(3.0F, 6.0F)
                .lightLevel(state -> 4)
                .pushReaction(PushReaction.IMMOVEABLE));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level instanceof ServerLevel serverLevel && !oldState.is(this)) {
            ChunkBlockManager.registerSpawnBlocker(serverLevel, pos);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if (!level.getBlockState(pos).is(this)) {
            ChunkBlockManager.unregisterSpawnBlocker(level, pos);
        }
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer serverPlayer && level instanceof ServerLevel) {
            if (ServerConfig.isSpawnBlockerDisabled()) {
                serverPlayer.sendSystemMessage(
                        Component.translatable("hypertweaks.message.spawn_blocker_disabled").withStyle(ChatFormatting.RED)
                );
            } else {
                int chunkX = SectionPos.blockToSectionCoord(pos.getX());
                int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());
                Services.PLATFORM.sendToPlayer(
                        serverPlayer,
                        new HyperTweaksPayloads.S2CChunkBorderPayload(chunkX, chunkZ, pos.getY(), 0xFF38D9FF, 160)
                );
                serverPlayer.sendSystemMessage(
                        Component.translatable("hypertweaks.spawn_blocker.status_active", chunkX, chunkZ)
                                .withStyle(ChatFormatting.AQUA)
                );
            }
        }
        return InteractionResult.SUCCESS;
    }
}
