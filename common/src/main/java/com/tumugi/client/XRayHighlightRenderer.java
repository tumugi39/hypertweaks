package com.tumugi.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.tumugi.config.ClientConfig;
import com.tumugi.tweak.TweakId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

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

    public static void renderOutlines(Camera camera) {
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

        if (cachedHighlights.isEmpty()) {
            return;
        }

        Vec3 camPos = camera.getPosition();
        PoseStack poseStack = new PoseStack();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getRendertypeLinesShader);
        RenderSystem.lineWidth(2.5F);
        try {
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR_NORMAL);
            for (HighlightedBlock entry : cachedHighlights) {
                int color = entry.color();
                float a = ((color >>> 24) & 0xFF) / 255.0F;
                float r = ((color >>> 16) & 0xFF) / 255.0F;
                float g = ((color >>> 8) & 0xFF) / 255.0F;
                float b = (color & 0xFF) / 255.0F;
                BlockPos pos = entry.pos();
                LevelRenderer.renderLineBox(
                        poseStack,
                        buffer,
                        pos.getX(),
                        pos.getY(),
                        pos.getZ(),
                        pos.getX() + 1.0,
                        pos.getY() + 1.0,
                        pos.getZ() + 1.0,
                        r,
                        g,
                        b,
                        a
                );
            }
            MeshData meshData = buffer.build();
            if (meshData != null) {
                BufferUploader.drawWithShader(meshData);
            }
        } finally {
            RenderSystem.lineWidth(1.0F);
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
        }
    }

    private static void rescan(ClientLevel level, BlockPos center, long gameTime) {
        int minY = Math.max(level.getMinBuildHeight(), center.getY() - SCAN_RADIUS);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, center.getY() + SCAN_RADIUS);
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
