package com.tumugi.mixin;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tumugi.client.ClientTweakState;
import com.tumugi.tweak.TweakId;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class MixinFogRenderer {

    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void hypertweaks$clearFluidFog(
            Camera camera,
            FogRenderer.FogMode fogMode,
            float farPlaneDistance,
            boolean shouldCreateFog,
            float partialTick,
            CallbackInfo ci
    ) {
        if (!ClientTweakState.isEffectivelyEnabled(TweakId.CLEAR_VISION)) {
            return;
        }
        FogType fogType = camera.getFluidInCamera();
        if (fogType == FogType.WATER || fogType == FogType.LAVA) {
            RenderSystem.setShaderFogStart(Math.max(farPlaneDistance * 0.85F, 64.0F));
            RenderSystem.setShaderFogEnd(Math.max(farPlaneDistance * 1.25F, 128.0F));
            RenderSystem.setShaderFogShape(FogShape.CYLINDER);
        }
    }
}
