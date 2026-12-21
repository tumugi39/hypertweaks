package com.tumugi.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tumugi.client.ClientTweakState;
import com.tumugi.tweak.TweakId;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.tags.FluidTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class MixinScreenEffectRenderer {

    @Inject(method = "submitWater", at = @At("HEAD"), cancellable = true)
    private static void hypertweaks$onSubmitWater(
            PlayerRenderState.WaterOverlay waterOverlay,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            CallbackInfo ci
    ) {
        if (ClientTweakState.isEffectivelyEnabled(TweakId.CLEAR_VISION)) {
            ci.cancel();
        }
    }

    @Inject(method = "submitFire", at = @At("HEAD"), cancellable = true)
    private static void hypertweaks$onSubmitFire(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            TextureAtlasSprite sprite,
            CallbackInfo ci
    ) {
        Minecraft mc = Minecraft.getInstance();
        if (ClientTweakState.isEffectivelyEnabled(TweakId.CLEAR_VISION)
                && mc.player != null
                && mc.player.isEyeInFluid(FluidTags.LAVA)) {
            ci.cancel();
        }
    }
}
