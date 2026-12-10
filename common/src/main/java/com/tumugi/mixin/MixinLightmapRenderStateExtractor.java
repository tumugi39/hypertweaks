package com.tumugi.mixin;

import com.tumugi.client.ClientTweakState;
import com.tumugi.tweak.TweakId;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public class MixinLightmapRenderStateExtractor {

    @Inject(method = "extract", at = @At("TAIL"))
    private void hypertweaks$applyFullbright(LightmapRenderState renderState, float partialTicks, CallbackInfo ci) {
        if (renderState.needsUpdate
                && (ClientTweakState.isEffectivelyEnabled(TweakId.FULLBRIGHT)
                || ClientTweakState.isEffectivelyEnabled(TweakId.XRAY))) {
            renderState.ambientColor = LightmapRenderStateExtractor.WHITE;
            renderState.darknessEffectScale = 0.0F;
            renderState.bossOverlayWorldDarkening = 0.0F;
        }
    }
}
