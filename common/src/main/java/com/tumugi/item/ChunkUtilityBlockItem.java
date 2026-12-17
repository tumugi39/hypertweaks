package com.tumugi.item;

import com.tumugi.config.ServerConfig;
import com.tumugi.server.ChunkBlockManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

/**
 * BlockItem for chunk-scoped utility blocks that enforces server permissions, disabled tweaks, and per-player limits.
 */
public class ChunkUtilityBlockItem extends BlockItem {

    public enum Kind {
        SPAWN_BLOCKER,
        CHUNK_LOADER
    }

    private final Kind kind;

    public ChunkUtilityBlockItem(Block block, Properties properties, Kind kind) {
        super(block, properties);
        this.kind = kind;
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        if (context.getLevel() instanceof ServerLevel serverLevel
                && context.getPlayer() instanceof ServerPlayer player) {
            if (this.kind == Kind.SPAWN_BLOCKER) {
                if (ServerConfig.isSpawnBlockerDisabled()) {
                    player.sendSystemMessage(
                            Component.translatable("hypertweaks.message.spawn_blocker_disabled").withStyle(ChatFormatting.RED)
                    );
                    return InteractionResult.FAIL;
                }
                if (!ServerConfig.canUseSpawnBlocker(serverLevel.getServer(), player)) {
                    player.sendSystemMessage(
                            Component.translatable("hypertweaks.message.locked_no_permission").withStyle(ChatFormatting.RED)
                    );
                    return InteractionResult.FAIL;
                }
            } else {
                if (ServerConfig.isChunkLoaderDisabled()) {
                    player.sendSystemMessage(
                            Component.translatable("hypertweaks.message.chunk_loader_disabled").withStyle(ChatFormatting.RED)
                    );
                    return InteractionResult.FAIL;
                }
                if (!ServerConfig.canUseChunkLoader(serverLevel.getServer(), player)) {
                    player.sendSystemMessage(
                            Component.translatable("hypertweaks.message.locked_no_permission").withStyle(ChatFormatting.RED)
                    );
                    return InteractionResult.FAIL;
                }
                int max = ServerConfig.getMaxChunkLoadersPerPlayer();
                if (max >= 0) {
                    int current = ChunkBlockManager.getChunkLoaderCount(player.getUUID());
                    if (current >= max) {
                        player.sendSystemMessage(
                                Component.translatable("hypertweaks.message.chunk_loader_limit", current, max)
                                        .withStyle(ChatFormatting.RED)
                        );
                        return InteractionResult.FAIL;
                    }
                }
            }
        }
        return super.place(context);
    }
}
