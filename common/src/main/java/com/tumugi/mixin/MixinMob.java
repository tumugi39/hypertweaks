package com.tumugi.mixin;

import com.tumugi.server.ServerTweakManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public class MixinMob {

    @Inject(method = "asValidTarget", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$onAsValidTarget(LivingEntity target, CallbackInfoReturnable<LivingEntity> cir) {
        if (target instanceof ServerPlayer sp && ServerTweakManager.isMobStealthActive(sp)) {
            cir.setReturnValue(null);
        }
    }
}
