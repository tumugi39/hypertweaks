package com.tumugi.client;

import com.tumugi.network.HyperTweaksPayloads;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Renders temporary chunk perimeter and corner borders using Gizmos when inspecting chunk-scoped utility blocks.
 */
public final class ChunkBorderRenderer {

    private static final float FADE_OUT_TICKS = 30.0F;
    private static final Map<Long, ActiveBorder> ACTIVE_BORDERS = new LinkedHashMap<>();

    private ChunkBorderRenderer() {
    }

    public static void showChunkBorder(HyperTweaksPayloads.S2CChunkBorderPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || payload == null) {
            return;
        }
        long key = ChunkPos.pack(payload.chunkX(), payload.chunkZ());
        long duration = Math.max(20, payload.durationTicks());
        long expireAt = level.getGameTime() + duration;
        ACTIVE_BORDERS.put(key, new ActiveBorder(
                payload.chunkX(),
                payload.chunkZ(),
                payload.blockY(),
                payload.colorArgb(),
                level.dimension(),
                expireAt
        ));
    }

    public static void clear() {
        ACTIVE_BORDERS.clear();
    }

    public static void submitGizmos() {
        if (ACTIVE_BORDERS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            ACTIVE_BORDERS.clear();
            return;
        }

        long gameTime = level.getGameTime();
        ResourceKey<Level> currentDim = level.dimension();
        Iterator<ActiveBorder> it = ACTIVE_BORDERS.values().iterator();
        while (it.hasNext()) {
            ActiveBorder border = it.next();
            if (!border.dimension().equals(currentDim) || gameTime >= border.expireGameTime()) {
                it.remove();
            }
        }
        if (ACTIVE_BORDERS.isEmpty()) {
            return;
        }

        int worldMinY = level.getMinY();
        int worldMaxY = level.getMaxY();

        for (ActiveBorder border : ACTIVE_BORDERS.values()) {
            float remaining = (float) (border.expireGameTime() - gameTime);
            float alphaScale = Math.min(1.0F, Math.max(0.0F, remaining / FADE_OUT_TICKS));
            int cornerColor = scaleAlpha(border.colorArgb(), alphaScale);
            int ringColor = scaleAlpha(border.colorArgb(), 0.65F * alphaScale);
            int gridColor = scaleAlpha(border.colorArgb(), 0.45F * alphaScale);

            double minX = border.chunkX() * 16.0;
            double maxX = minX + 16.0;
            double minZ = border.chunkZ() * 16.0;
            double maxZ = minZ + 16.0;
            int originY = border.originY();

            // 4 full-height corner pillars
            drawLine(minX, worldMinY, minZ, minX, worldMaxY, minZ, cornerColor);
            drawLine(maxX, worldMinY, minZ, maxX, worldMaxY, minZ, cornerColor);
            drawLine(minX, worldMinY, maxZ, minX, worldMaxY, maxZ, cornerColor);
            drawLine(maxX, worldMinY, maxZ, maxX, worldMaxY, maxZ, cornerColor);

            // Bright perimeter rings at the block's floor and ceiling
            drawPerimeterRing(minX, maxX, minZ, maxZ, originY, cornerColor);
            drawPerimeterRing(minX, maxX, minZ, maxZ, originY + 1.0, cornerColor);

            // Horizontal perimeter rings every 4 blocks near the block
            int nearMinY = Math.max(worldMinY, originY - 16);
            int nearMaxY = Math.min(worldMaxY, originY + 32);
            int startNearY = Math.floorDiv(nearMinY, 4) * 4;
            for (int y = startNearY; y <= nearMaxY; y += 4) {
                if (y < worldMinY || y == originY) {
                    continue;
                }
                drawPerimeterRing(minX, maxX, minZ, maxZ, y, ringColor);
            }

            // Horizontal rings every 16 blocks across the whole chunk height
            int startWorldY = Math.floorDiv(worldMinY, 16) * 16;
            for (int y = startWorldY; y <= worldMaxY; y += 16) {
                if (y < worldMinY || (y >= nearMinY && y <= nearMaxY && y % 4 == 0)) {
                    continue;
                }
                drawPerimeterRing(minX, maxX, minZ, maxZ, y, ringColor);
            }

            // Outer-wall vertical gridlines every 4 blocks around the block height
            int gridMinY = Math.max(worldMinY, originY - 8);
            int gridMaxY = Math.min(worldMaxY, originY + 16);
            for (int offset = 4; offset <= 12; offset += 4) {
                drawLine(minX + offset, gridMinY, minZ, minX + offset, gridMaxY, minZ, gridColor);
                drawLine(minX + offset, gridMinY, maxZ, minX + offset, gridMaxY, maxZ, gridColor);
                drawLine(minX, gridMinY, minZ + offset, minX, gridMaxY, minZ + offset, gridColor);
                drawLine(maxX, gridMinY, minZ + offset, maxX, gridMaxY, minZ + offset, gridColor);
            }
        }
    }

    private static void drawPerimeterRing(double minX, double maxX, double minZ, double maxZ, double y, int argb) {
        drawLine(minX, y, minZ, maxX, y, minZ, argb);
        drawLine(maxX, y, minZ, maxX, y, maxZ, argb);
        drawLine(maxX, y, maxZ, minX, y, maxZ, argb);
        drawLine(minX, y, maxZ, minX, y, minZ, argb);
    }

    private static void drawLine(double x1, double y1, double z1, double x2, double y2, double z2, int argb) {
        Gizmos.line(new Vec3(x1, y1, z1), new Vec3(x2, y2, z2), argb, 2.5F);
    }

    private static int scaleAlpha(int argb, float scale) {
        int baseA = (argb >>> 24) & 0xFF;
        if (baseA == 0) {
            baseA = 255;
        }
        int a = Math.clamp(Math.round(baseA * scale), 0, 255);
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    private record ActiveBorder(
            int chunkX,
            int chunkZ,
            int originY,
            int colorArgb,
            ResourceKey<Level> dimension,
            long expireGameTime
    ) {
    }
}
