package com.tumugi.mixin;

import com.tumugi.server.ServerTweakManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Mob.class)
public class MixinMob {

    @ModifyVariable(method = "setTarget", at = @At("HEAD"), argsOnly = true)
    private LivingEntity hypertweaks$onSetTarget(LivingEntity target) {
        if (target instanceof ServerPlayer sp && ServerTweakManager.isMobStealthActive(sp)) {
            return null;
        }
        return target;
    }
}
