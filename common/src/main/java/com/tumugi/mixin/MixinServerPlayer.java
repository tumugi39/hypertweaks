package com.tumugi.mixin;

import com.tumugi.server.ServerTweakManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public class MixinServerPlayer {

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$onHurtServer(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (ServerTweakManager.isGodModeActive(self)) {
            cir.setReturnValue(false);
            return;
        }
        if (ServerTweakManager.isNoFallActive(self) && source.is(DamageTypeTags.IS_FALL)) {
            cir.setReturnValue(false);
        }
    }
}
