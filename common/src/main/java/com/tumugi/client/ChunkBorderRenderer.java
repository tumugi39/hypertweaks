package com.tumugi.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.tumugi.network.HyperTweaksPayloads;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Renders temporary chunk perimeter and corner borders when inspecting chunk-scoped utility blocks.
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
        long key = ChunkPos.asLong(payload.chunkX(), payload.chunkZ());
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

    public static void renderBorders(Camera camera) {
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

        Vec3 camPos = camera.getPosition();
        PoseStack poseStack = new PoseStack();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        PoseStack.Pose pose = poseStack.last();

        int worldMinY = level.getMinBuildHeight();
        int worldMaxY = level.getMaxBuildHeight();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getRendertypeLinesShader);
        RenderSystem.lineWidth(2.5F);
        try {
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL);

            for (ActiveBorder border : ACTIVE_BORDERS.values()) {
                float remaining = (float) (border.expireGameTime() - gameTime);
                float alphaScale = Math.min(1.0F, Math.max(0.0F, remaining / FADE_OUT_TICKS));
                int color = border.colorArgb();
                float baseA = ((color >>> 24) & 0xFF) / 255.0F;
                if (baseA <= 0.0F) {
                    baseA = 1.0F;
                }
                float r = ((color >>> 16) & 0xFF) / 255.0F;
                float g = ((color >>> 8) & 0xFF) / 255.0F;
                float b = (color & 0xFF) / 255.0F;

                float minX = border.chunkX() * 16.0F;
                float maxX = minX + 16.0F;
                float minZ = border.chunkZ() * 16.0F;
                float maxZ = minZ + 16.0F;
                int originY = border.originY();

                // 4 full-height corner pillars
                float cornerAlpha = baseA * alphaScale;
                drawLine(buffer, pose, minX, worldMinY, minZ, minX, worldMaxY, minZ, r, g, b, cornerAlpha);
                drawLine(buffer, pose, maxX, worldMinY, minZ, maxX, worldMaxY, minZ, r, g, b, cornerAlpha);
                drawLine(buffer, pose, minX, worldMinY, maxZ, minX, worldMaxY, maxZ, r, g, b, cornerAlpha);
                drawLine(buffer, pose, maxX, worldMinY, maxZ, maxX, worldMaxY, maxZ, r, g, b, cornerAlpha);

                // Bright perimeter rings at the block's floor and ceiling
                drawPerimeterRing(buffer, pose, minX, maxX, minZ, maxZ, originY, r, g, b, cornerAlpha);
                drawPerimeterRing(buffer, pose, minX, maxX, minZ, maxZ, originY + 1.0F, r, g, b, cornerAlpha);

                // Horizontal perimeter rings every 4 blocks near the block
                float ringAlpha = baseA * 0.65F * alphaScale;
                int nearMinY = Math.max(worldMinY, originY - 16);
                int nearMaxY = Math.min(worldMaxY, originY + 32);
                int startNearY = Math.floorDiv(nearMinY, 4) * 4;
                for (int y = startNearY; y <= nearMaxY; y += 4) {
                    if (y < worldMinY || y == originY) {
                        continue;
                    }
                    drawPerimeterRing(buffer, pose, minX, maxX, minZ, maxZ, y, r, g, b, ringAlpha);
                }

                // Horizontal rings every 16 blocks across the whole chunk height
                int startWorldY = Math.floorDiv(worldMinY, 16) * 16;
                for (int y = startWorldY; y <= worldMaxY; y += 16) {
                    if (y < worldMinY || (y >= nearMinY && y <= nearMaxY && y % 4 == 0)) {
                        continue;
                    }
                    drawPerimeterRing(buffer, pose, minX, maxX, minZ, maxZ, y, r, g, b, ringAlpha);
                }

                // Outer-wall vertical gridlines every 4 blocks around the block height
                float gridAlpha = baseA * 0.45F * alphaScale;
                float gridMinY = Math.max(worldMinY, originY - 8);
                float gridMaxY = Math.min(worldMaxY, originY + 16);
                for (int offset = 4; offset <= 12; offset += 4) {
                    drawLine(buffer, pose, minX + offset, gridMinY, minZ, minX + offset, gridMaxY, minZ, r, g, b, gridAlpha);
                    drawLine(buffer, pose, minX + offset, gridMinY, maxZ, minX + offset, gridMaxY, maxZ, r, g, b, gridAlpha);
                    drawLine(buffer, pose, minX, gridMinY, minZ + offset, minX, gridMaxY, minZ + offset, r, g, b, gridAlpha);
                    drawLine(buffer, pose, maxX, gridMinY, minZ + offset, maxX, gridMaxY, minZ + offset, r, g, b, gridAlpha);
                }
            }

            MeshData meshData = buffer.build();
            if (meshData != null) {
                BufferUploader.drawWithShader(meshData);
            }
        } finally {
            RenderSystem.lineWidth(1.0F);
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
        }
    }

    private static void drawPerimeterRing(
            VertexConsumer consumer,
            PoseStack.Pose pose,
            float minX,
            float maxX,
            float minZ,
            float maxZ,
            float y,
            float r,
            float g,
            float b,
            float a
    ) {
        drawLine(consumer, pose, minX, y, minZ, maxX, y, minZ, r, g, b, a);
        drawLine(consumer, pose, maxX, y, minZ, maxX, y, maxZ, r, g, b, a);
        drawLine(consumer, pose, maxX, y, maxZ, minX, y, maxZ, r, g, b, a);
        drawLine(consumer, pose, minX, y, maxZ, minX, y, minZ, r, g, b, a);
    }

    private static void drawLine(
            VertexConsumer consumer,
            PoseStack.Pose pose,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            float r,
            float g,
            float b,
            float a
    ) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-5F) {
            return;
        }
        float nx = dx / len;
        float ny = dy / len;
        float nz = dz / len;
        consumer.addVertex(pose, x1, y1, z1).setColor(r, g, b, a).setNormal(pose, nx, ny, nz);
        consumer.addVertex(pose, x2, y2, z2).setColor(r, g, b, a).setNormal(pose, nx, ny, nz);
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
