package com.tumugi.mixin;

import com.tumugi.server.ServerTweakManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class MixinPlayer {

    @Inject(method = "dropEquipment", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$onDropEquipment(ServerLevel level, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer sp && ServerTweakManager.isKeepInventoryActive(sp)) {
            ci.cancel();
        }
    }

    @Inject(method = "getBaseExperienceReward", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$onGetBaseExperienceReward(ServerLevel level, CallbackInfoReturnable<Integer> cir) {
        if ((Object) this instanceof ServerPlayer sp && ServerTweakManager.isKeepInventoryActive(sp)) {
            cir.setReturnValue(0);
        }
    }

    @Inject(method = "canBeSeenAsEnemy", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$onCanBeSeenAsEnemy(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerPlayer sp && ServerTweakManager.isMobStealthActive(sp)) {
            cir.setReturnValue(false);
        }
    }
}
