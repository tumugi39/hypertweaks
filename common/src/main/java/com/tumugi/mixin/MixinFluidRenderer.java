package com.tumugi.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tumugi.client.ClientTweakState;
import com.tumugi.client.XRayBlocks;
import com.tumugi.tweak.TweakId;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LiquidBlockRenderer.class)
public class MixinFluidRenderer {

    @Inject(method = "tesselate", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$onTesselateFluid(
            BlockAndTintGetter level,
            BlockPos pos,
            VertexConsumer vertexConsumer,
            BlockState blockState,
            FluidState fluidState,
            CallbackInfo ci
    ) {
        if (ClientTweakState.isEffectivelyEnabled(TweakId.XRAY) && !XRayBlocks.isVisible(blockState)) {
            ci.cancel();
        }
    }
}
