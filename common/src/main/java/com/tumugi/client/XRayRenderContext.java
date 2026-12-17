package com.tumugi.client;

import com.tumugi.server.ServerTweakManager;
import com.tumugi.tweak.TweakId;

/**
 * Classifies active threads when X-Ray is enabled so Sodium/Iris chunk meshers hide non-target blocks
 * without disturbing the integrated server, world generation, or client movement/physics.
 */
public final class XRayRenderContext {

    private enum ThreadRole {
        SERVER,
        SODIUM_CHUNK_WORKER,
        CLIENT_RENDER,
        OTHER
    }

    private static final ThreadLocal<ThreadRole> THREAD_ROLE = ThreadLocal.withInitial(XRayRenderContext::detectThreadRole);

    private XRayRenderContext() {
    }

    private static ThreadRole detectThreadRole() {
        if (ServerTweakManager.isServerThread()) {
            return ThreadRole.SERVER;
        }
        String name = Thread.currentThread().getName();
        if ("Server thread".equals(name)) {
            return ThreadRole.SERVER;
        }
        if (name.startsWith("Chunk Render Task Executor")
                || name.contains("Chunk Builder")
                || name.contains("Sodium")) {
            return ThreadRole.SODIUM_CHUNK_WORKER;
        }
        if ("Render thread".equals(name)) {
            return ThreadRole.CLIENT_RENDER;
        }
        return ThreadRole.OTHER;
    }

    public static boolean shouldHideRenderShape() {
        if (!ClientTweakState.isEffectivelyEnabled(TweakId.XRAY) || ServerTweakManager.isServerThread()) {
            return false;
        }
        return THREAD_ROLE.get() != ThreadRole.SERVER;
    }

    public static boolean shouldOverrideOcclusion() {
        if (!ClientTweakState.isEffectivelyEnabled(TweakId.XRAY) || ServerTweakManager.isServerThread()) {
            return false;
        }
        ThreadRole role = THREAD_ROLE.get();
        return role == ThreadRole.SODIUM_CHUNK_WORKER || role == ThreadRole.CLIENT_RENDER;
    }

    public static boolean shouldHideFluidInChunkMesher() {
        if (!ClientTweakState.isEffectivelyEnabled(TweakId.XRAY) || ServerTweakManager.isServerThread()) {
            return false;
        }
        return THREAD_ROLE.get() == ThreadRole.SODIUM_CHUNK_WORKER;
    }
}
