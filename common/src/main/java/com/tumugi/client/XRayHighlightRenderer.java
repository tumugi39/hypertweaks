package com.tumugi.client;

import com.tumugi.config.ClientConfig;
import com.tumugi.tweak.TweakId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class XRayHighlightRenderer {

    private static final int SCAN_RADIUS = 24;
    private static final int MAX_HIGHLIGHTS = 600;
    private static final long SCAN_INTERVAL_TICKS = 10L;

    private static List<HighlightedBlock> cachedHighlights = List.of();
    private static long lastScanTick = Long.MIN_VALUE;
    private static BlockPos lastScanPos = null;
    private static ClientLevel lastScanLevel = null;
    private static boolean dirty = true;

    private XRayHighlightRenderer() {
    }

    public static void invalidateCache() {
        dirty = true;
        cachedHighlights = List.of();
        lastScanTick = Long.MIN_VALUE;
        lastScanPos = null;
        lastScanLevel = null;
    }

    public static void submitGizmos() {
        if (!ClientTweakState.isEffectivelyEnabled(TweakId.XRAY) || !ClientConfig.isXrayHighlightOutlines()) {
            if (!cachedHighlights.isEmpty()) {
                invalidateCache();
            }
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        Player player = mc.player;
        if (level == null || player == null) {
            return;
        }

        BlockPos playerPos = player.blockPosition();
        long gameTime = level.getGameTime();
        if (dirty
                || level != lastScanLevel
                || lastScanPos == null
                || Math.abs(gameTime - lastScanTick) >= SCAN_INTERVAL_TICKS
                || lastScanPos.distSqr(playerPos) >= 16.0) {
            rescan(level, playerPos, gameTime);
        }

        for (HighlightedBlock entry : cachedHighlights) {
            Gizmos.cuboid(entry.pos(), GizmoStyle.stroke(entry.color(), 2.5F)).setAlwaysOnTop();
        }
    }

    private static void rescan(ClientLevel level, BlockPos center, long gameTime) {
        int minY = Math.max(level.getMinY(), center.getY() - SCAN_RADIUS);
        int maxY = Math.min(level.getMaxY() - 1, center.getY() + SCAN_RADIUS);
        int minX = center.getX() - SCAN_RADIUS;
        int maxX = center.getX() + SCAN_RADIUS;
        int minZ = center.getZ() - SCAN_RADIUS;
        int maxZ = center.getZ() + SCAN_RADIUS;

        List<HighlightedBlock> found = new ArrayList<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    cursor.set(x, y, z);
                    BlockState state = level.getBlockState(cursor);
                    if (state.isAir() || state.is(Blocks.LAVA)) {
                        continue;
                    }
                    if (XRayBlocks.isVisible(state)) {
                        double distSq = cursor.distSqr(center);
                        found.add(new HighlightedBlock(cursor.immutable(), XRayBlocks.getHighlightColor(state.getBlock()), distSq));
                    }
                }
            }
        }

        if (found.size() > MAX_HIGHLIGHTS) {
            found.sort(Comparator.comparingDouble(HighlightedBlock::distSq));
            found = new ArrayList<>(found.subList(0, MAX_HIGHLIGHTS));
        }

        cachedHighlights = found;
        lastScanTick = gameTime;
        lastScanPos = center;
        lastScanLevel = level;
        dirty = false;
    }

    private record HighlightedBlock(BlockPos pos, int color, double distSq) {
    }
}
