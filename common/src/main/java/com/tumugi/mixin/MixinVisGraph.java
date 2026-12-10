package com.tumugi.mixin;

import com.tumugi.client.ClientTweakState;
import com.tumugi.tweak.TweakId;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VisGraph.class)
public class MixinVisGraph {

    @Inject(method = "setOpaque", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$onSetOpaque(BlockPos pos, CallbackInfo ci) {
        if (ClientTweakState.isEffectivelyEnabled(TweakId.XRAY)) {
            ci.cancel();
        }
    }
}
