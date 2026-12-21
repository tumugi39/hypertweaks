package com.tumugi.mixin;

import com.tumugi.server.ServerTweakManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayer {

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$onHurt(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (ServerTweakManager.isGodModeActive(self)) {
            cir.setReturnValue(false);
            return;
        }
        if (ServerTweakManager.isFallDamageProtected(self) && source.is(DamageTypeTags.IS_FALL)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void hypertweaks$onRestoreFrom(ServerPlayer oldPlayer, boolean alive, CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (!alive
                && !self.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)
                && !oldPlayer.isSpectator()
                && ServerTweakManager.isKeepInventoryActive(oldPlayer)) {
            self.getInventory().replaceWith(oldPlayer.getInventory());
            self.experienceLevel = oldPlayer.experienceLevel;
            self.totalExperience = oldPlayer.totalExperience;
            self.experienceProgress = oldPlayer.experienceProgress;
            self.setScore(oldPlayer.getScore());
        }
    }
}
