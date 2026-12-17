package com.tumugi.mixin;

import com.tumugi.server.ServerTweakManager;
import com.tumugi.tweak.TweakId;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExperienceOrb.class)
public class MixinExperienceOrb {

    @Unique
    private static final ThreadLocal<Double> HYPERTWEAKS_XP_MULTIPLIER = new ThreadLocal<>();

    @Inject(method = "playerTouch", at = @At("HEAD"))
    private void hypertweaks$beforePlayerTouch(Player player, CallbackInfo ci) {
        HYPERTWEAKS_XP_MULTIPLIER.remove();
        if (player instanceof ServerPlayer sp && ServerTweakManager.isXpBoostActive(sp)) {
            HYPERTWEAKS_XP_MULTIPLIER.set(ServerTweakManager.getTweakValue(sp, TweakId.XP_BOOST));
        }
    }

    @Redirect(
            method = "playerTouch",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/entity/ExperienceOrb;value:I",
                    opcode = 180 // Opcodes.GETFIELD
            )
    )
    private int hypertweaks$scaleOrbValue(ExperienceOrb orb) {
        int base = orb.getValue();
        Double mult = HYPERTWEAKS_XP_MULTIPLIER.get();
        if (mult == null || base <= 0) {
            return base;
        }
        long boosted = Math.round(base * mult);
        return (int) Math.max(base, Math.min(Integer.MAX_VALUE, boosted));
    }

    @Inject(method = "playerTouch", at = @At("RETURN"))
    private void hypertweaks$afterPlayerTouch(Player player, CallbackInfo ci) {
        HYPERTWEAKS_XP_MULTIPLIER.remove();
    }
}
