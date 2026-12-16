package com.tumugi.mixin;

import com.tumugi.server.ServerTweakManager;
import com.tumugi.tweak.TweakId;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {

    @Unique
    private static final ThreadLocal<Boolean> HYPERTWEAKS_DROPPING_EXTRA = ThreadLocal.withInitial(() -> Boolean.FALSE);

    @Shadow
    protected abstract void dropFromLootTable(ServerLevel level, DamageSource damageSource, boolean hitByPlayer);

    @Inject(
            method = "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;Z)V",
            at = @At("TAIL")
    )
    private void hypertweaks$onDropFromLootTable(ServerLevel level, DamageSource damageSource, boolean hitByPlayer, CallbackInfo ci) {
        if (HYPERTWEAKS_DROPPING_EXTRA.get()) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof Player) {
            return;
        }
        ServerPlayer killer = null;
        if (damageSource.getEntity() instanceof ServerPlayer sp) {
            killer = sp;
        } else if (self.getLastHurtByPlayer() instanceof ServerPlayer sp) {
            killer = sp;
        }
        if (killer == null || !ServerTweakManager.isDropBoostActive(killer)) {
            return;
        }
        int extraRolls = Math.max(0, (int) Math.round(ServerTweakManager.getTweakValue(killer, TweakId.DROP_BOOST)) - 1);
        if (extraRolls <= 0) {
            return;
        }
        try {
            HYPERTWEAKS_DROPPING_EXTRA.set(Boolean.TRUE);
            for (int i = 0; i < extraRolls; i++) {
                this.dropFromLootTable(level, damageSource, hitByPlayer);
            }
        } finally {
            HYPERTWEAKS_DROPPING_EXTRA.set(Boolean.FALSE);
        }
    }
}
