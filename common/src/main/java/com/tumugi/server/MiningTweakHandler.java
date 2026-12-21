package com.tumugi.server;

import com.tumugi.tweak.TweakId;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class MiningTweakHandler {

    private static final Map<UUID, Direction> LAST_MINED_FACE = new ConcurrentHashMap<>();
    private static final ThreadLocal<Boolean> IS_EXTRA_MINING = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<BlockState> BREAKING_STATE = new ThreadLocal<>();

    private MiningTweakHandler() {
    }

    public static void recordMinedFace(ServerPlayer player, Direction direction) {
        if (direction != null) {
            LAST_MINED_FACE.put(player.getUUID(), direction);
        }
    }

    public static void clearPlayer(UUID uuid) {
        LAST_MINED_FACE.remove(uuid);
    }

    public static void beforeDestroyBlock(ServerLevel level, BlockPos pos) {
        if (!IS_EXTRA_MINING.get()) {
            BREAKING_STATE.set(level.getBlockState(pos));
        }
    }

    public static void afterDestroyBlock(ServerPlayer player, ServerLevel level, BlockPos originPos, boolean destroyed) {
        if (IS_EXTRA_MINING.get()) {
            return;
        }
        BlockState originState = BREAKING_STATE.get();
        BREAKING_STATE.remove();

        if (!destroyed || originState == null || originState.isAir() || player.isSpectator() || player.isShiftKeyDown()) {
            return;
        }

        boolean veinMine = ServerTweakManager.isTweakActive(player, TweakId.VEIN_MINE);
        boolean areaMine = ServerTweakManager.isTweakActive(player, TweakId.AREA_MINE);
        if (!veinMine && !areaMine) {
            return;
        }

        Set<BlockPos> targets = new LinkedHashSet<>();

        if (veinMine) {
            boolean allBlocks = ServerTweakManager.isTweakActive(player, TweakId.VEIN_MINE_ALL);
            if (allBlocks || isDefaultVeinTarget(originState)) {
                int maxExtra = Math.max(0, (int) Math.round(ServerTweakManager.getTweakValue(player, TweakId.VEIN_MINE)) - 1);
                collectVeinTargets(level, originPos, originState.getBlock(), maxExtra, targets);
            }
        }

        if (areaMine) {
            int size = (int) Math.round(ServerTweakManager.getTweakValue(player, TweakId.AREA_MINE));
            int radius = Math.max(1, (size - 1) / 2);
            Direction face = LAST_MINED_FACE.getOrDefault(player.getUUID(), Direction.orderedByNearest(player)[0].getOpposite());
            collectAreaTargets(level, originPos, originState.getBlock(), face, radius, targets);
        }

        if (targets.isEmpty()) {
            return;
        }

        ItemStack initialTool = player.getMainHandItem();
        boolean startedWithDamageableTool = !initialTool.isEmpty() && initialTool.isDamageableItem();

        IS_EXTRA_MINING.set(true);
        try {
            for (BlockPos targetPos : targets) {
                if (startedWithDamageableTool && !player.isCreative() && player.getMainHandItem().isEmpty()) {
                    break;
                }
                BlockState state = level.getBlockState(targetPos);
                if (state.isAir() || !state.getFluidState().isEmpty()) {
                    continue;
                }
                if (state.getDestroySpeed(level, targetPos) < 0.0F) {
                    continue;
                }
                if (!player.isCreative() && state.requiresCorrectToolForDrops() && !player.hasCorrectToolForDrops(state)) {
                    continue;
                }
                player.gameMode.destroyBlock(targetPos);
            }
        } finally {
            IS_EXTRA_MINING.set(false);
        }
    }

    private static boolean isDefaultVeinTarget(BlockState state) {
        return state.is(BlockTags.COAL_ORES)
                || state.is(BlockTags.IRON_ORES)
                || state.is(BlockTags.COPPER_ORES)
                || state.is(BlockTags.GOLD_ORES)
                || state.is(BlockTags.REDSTONE_ORES)
                || state.is(BlockTags.LAPIS_ORES)
                || state.is(BlockTags.DIAMOND_ORES)
                || state.is(BlockTags.EMERALD_ORES)
                || state.is(Blocks.NETHER_QUARTZ_ORE)
                || state.is(BlockTags.LOGS)
                || state.is(Blocks.ANCIENT_DEBRIS)
                || state.is(Blocks.GLOWSTONE)
                || state.is(Blocks.AMETHYST_CLUSTER)
                || state.is(Blocks.RAW_IRON_BLOCK)
                || state.is(Blocks.RAW_GOLD_BLOCK)
                || state.is(Blocks.RAW_COPPER_BLOCK);
    }

    private static void collectVeinTargets(ServerLevel level, BlockPos origin, Block targetBlock, int maxExtra, Set<BlockPos> out) {
        if (maxExtra <= 0) {
            return;
        }
        Deque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        visited.add(origin);
        queue.add(origin);

        int collected = 0;
        while (!queue.isEmpty() && collected < maxExtra) {
            BlockPos current = queue.poll();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        BlockPos next = current.offset(dx, dy, dz);
                        if (!visited.add(next)) {
                            continue;
                        }
                        BlockState nextState = level.getBlockState(next);
                        if (nextState.getBlock() == targetBlock) {
                            out.add(next);
                            queue.add(next);
                            collected++;
                            if (collected >= maxExtra) {
                                return;
                            }
                        }
                    }
                }
            }
        }
    }

    private static void collectAreaTargets(
            ServerLevel level,
            BlockPos origin,
            Block targetBlock,
            Direction face,
            int radius,
            Set<BlockPos> out
    ) {
        Direction.Axis axis = face.getAxis();
        for (int a = -radius; a <= radius; a++) {
            for (int b = -radius; b <= radius; b++) {
                if (a == 0 && b == 0) {
                    continue;
                }
                BlockPos target = switch (axis) {
                    case Y -> origin.offset(a, 0, b);
                    case X -> origin.offset(0, a, b);
                    case Z -> origin.offset(a, b, 0);
                };
                if (level.getBlockState(target).getBlock() == targetBlock) {
                    out.add(target);
                }
            }
        }
    }
}
