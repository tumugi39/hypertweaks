package com.tumugi.mixin;

import com.tumugi.client.ClientTweakState;
import com.tumugi.tweak.TweakId;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class MixinFogRenderer {

    @Shadow
    private FogType getFogType(Camera camera) {
        throw new AssertionError();
    }

    @Inject(method = "setupFog", at = @At("RETURN"))
    private void hypertweaks$clearFluidFog(
            Camera camera,
            int renderDistanceInChunks,
            DeltaTracker deltaTracker,
            float darkenWorldAmount,
            ClientLevel level,
            boolean shouldCreateBossFog,
            CallbackInfoReturnable<FogData> cir
    ) {
        if (!ClientTweakState.isEffectivelyEnabled(TweakId.CLEAR_VISION)) {
            return;
        }
        FogType fogType = this.getFogType(camera);
        if (fogType == FogType.WATER || fogType == FogType.LAVA) {
            FogData fog = cir.getReturnValue();
            if (fog != null) {
                float renderDistanceInBlocks = renderDistanceInChunks * 16.0F;
                fog.environmentalStart = Math.max(renderDistanceInBlocks * 0.85F, 64.0F);
                fog.environmentalEnd = Math.max(renderDistanceInBlocks * 1.25F, 128.0F);
                fog.skyEnd = fog.environmentalEnd;
                fog.cloudEnd = fog.environmentalEnd;
            }
        }
    }
}
