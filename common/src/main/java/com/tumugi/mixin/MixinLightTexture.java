package com.tumugi.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import com.tumugi.client.ClientTweakState;
import com.tumugi.tweak.TweakId;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightTexture.class)
public class MixinLightTexture {

    @Shadow
    @Final
    private NativeImage lightPixels;

    @Inject(
            method = "updateLightTexture",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/texture/DynamicTexture;upload()V"
            )
    )
    private void hypertweaks$applyFullbright(float partialTicks, CallbackInfo ci) {
        if (ClientTweakState.isEffectivelyEnabled(TweakId.FULLBRIGHT)
                || ClientTweakState.isEffectivelyEnabled(TweakId.XRAY)) {
            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    this.lightPixels.setPixelRGBA(x, y, 0xFFFFFFFF);
                }
            }
        }
    }
}
