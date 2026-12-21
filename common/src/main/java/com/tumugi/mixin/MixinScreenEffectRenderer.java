package com.tumugi.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tumugi.client.ClientTweakState;
import com.tumugi.tweak.TweakId;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.tags.FluidTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class MixinScreenEffectRenderer {

    @Inject(method = "renderWater", at = @At("HEAD"), cancellable = true)
    private static void hypertweaks$onRenderWater(Minecraft minecraft, PoseStack poseStack, CallbackInfo ci) {
        if (ClientTweakState.isEffectivelyEnabled(TweakId.CLEAR_VISION)) {
            ci.cancel();
        }
    }

    @Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
    private static void hypertweaks$onRenderFire(Minecraft minecraft, PoseStack poseStack, CallbackInfo ci) {
        if (ClientTweakState.isEffectivelyEnabled(TweakId.CLEAR_VISION)
                && minecraft.player != null
                && minecraft.player.isEyeInFluid(FluidTags.LAVA)) {
            ci.cancel();
        }
    }
}
