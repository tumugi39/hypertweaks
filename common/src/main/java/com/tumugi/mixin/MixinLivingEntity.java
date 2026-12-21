package com.tumugi.mixin;

import com.tumugi.CommonClass;
import com.tumugi.server.InteractionTweakHandler;
import com.tumugi.server.ServerTweakManager;
import com.tumugi.tweak.TweakId;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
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

    @Unique
    private double hypertweaks$chargeAccum = 0.0;

    @Unique
    private ItemStack hypertweaks$completeRefillSample = ItemStack.EMPTY;

    @Unique
    private InteractionHand hypertweaks$completeRefillHand = null;

    @Unique
    private ItemStack hypertweaks$releaseRefillSample = ItemStack.EMPTY;

    @Unique
    private InteractionHand hypertweaks$releaseRefillHand = null;

    @Shadow
    protected ItemStack useItem;

    @Shadow
    protected int useItemRemaining;

    @Shadow
    public abstract InteractionHand getUsedItemHand();

    @Shadow
    protected abstract void dropFromLootTable(ServerLevel level, DamageSource damageSource, boolean hitByPlayer);

    @Inject(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$onKnockback(double power, double xd, double zd, DamageSource source, float damage, boolean comesFromEffect, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer sp && ServerTweakManager.isNoKnockbackActive(sp)) {
            ci.cancel();
        }
    }

    @Inject(method = "startUsingItem", at = @At("HEAD"))
    private void hypertweaks$onStartUsingItem(InteractionHand hand, CallbackInfo ci) {
        this.hypertweaks$chargeAccum = 0.0;
    }

    @Inject(method = "stopUsingItem", at = @At("HEAD"))
    private void hypertweaks$onStopUsingItem(CallbackInfo ci) {
        this.hypertweaks$chargeAccum = 0.0;
    }

    @Inject(method = "updateUsingItem", at = @At("TAIL"))
    private void hypertweaks$onUpdateUsingItem(ItemStack usingItem, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof Player player) || this.useItemRemaining <= 1) {
            return;
        }
        Item item = usingItem.getItem();
        boolean isChargeableRanged = item instanceof BowItem
                || item instanceof TridentItem
                || (item instanceof CrossbowItem && !CrossbowItem.isCharged(usingItem));
        if (!isChargeableRanged) {
            return;
        }

        double mult = player instanceof ServerPlayer sp
                ? (ServerTweakManager.isFastChargeActive(sp) ? ServerTweakManager.getTweakValue(sp, TweakId.FAST_CHARGE) : 1.0)
                : CommonClass.getClientFastChargeMultiplier(player);
        if (mult <= 1.0) {
            return;
        }

        this.hypertweaks$chargeAccum += (mult - 1.0);
        int extra = (int) Math.floor(this.hypertweaks$chargeAccum);
        if (extra <= 0) {
            return;
        }
        this.hypertweaks$chargeAccum -= extra;
        for (int i = 0; i < extra && this.useItemRemaining > 1; i++) {
            usingItem.onUseTick(self.level(), self, this.useItemRemaining);
            this.useItemRemaining--;
        }
    }

    @Inject(method = "completeUsingItem", at = @At("HEAD"))
    private void hypertweaks$beforeCompleteUsingItem(CallbackInfo ci) {
        this.hypertweaks$completeRefillSample = ItemStack.EMPTY;
        this.hypertweaks$completeRefillHand = null;
        if ((Object) this instanceof ServerPlayer sp
                && !sp.isCreative()
                && ServerTweakManager.isAutoRefillActive(sp)
                && !this.useItem.isEmpty()) {
            this.hypertweaks$completeRefillSample = this.useItem.copyWithCount(1);
            this.hypertweaks$completeRefillHand = this.getUsedItemHand();
        }
    }

    @Inject(method = "completeUsingItem", at = @At("TAIL"))
    private void hypertweaks$afterCompleteUsingItem(CallbackInfo ci) {
        try {
            if ((Object) this instanceof ServerPlayer sp
                    && this.hypertweaks$completeRefillHand != null
                    && !this.hypertweaks$completeRefillSample.isEmpty()
                    && sp.getItemInHand(this.hypertweaks$completeRefillHand).isEmpty()) {
                InteractionTweakHandler.tryAutoRefill(sp, this.hypertweaks$completeRefillHand, this.hypertweaks$completeRefillSample);
            }
        } finally {
            this.hypertweaks$completeRefillSample = ItemStack.EMPTY;
            this.hypertweaks$completeRefillHand = null;
        }
    }

    @Inject(method = "releaseUsingItem", at = @At("HEAD"))
    private void hypertweaks$beforeReleaseUsingItem(CallbackInfo ci) {
        this.hypertweaks$releaseRefillSample = ItemStack.EMPTY;
        this.hypertweaks$releaseRefillHand = null;
        if ((Object) this instanceof ServerPlayer sp
                && !sp.isCreative()
                && ServerTweakManager.isAutoRefillActive(sp)
                && !this.useItem.isEmpty()) {
            this.hypertweaks$releaseRefillSample = this.useItem.copyWithCount(1);
            this.hypertweaks$releaseRefillHand = this.getUsedItemHand();
        }
    }

    @Inject(method = "releaseUsingItem", at = @At("TAIL"))
    private void hypertweaks$afterReleaseUsingItem(CallbackInfo ci) {
        try {
            if ((Object) this instanceof ServerPlayer sp
                    && this.hypertweaks$releaseRefillHand != null
                    && !this.hypertweaks$releaseRefillSample.isEmpty()
                    && sp.getItemInHand(this.hypertweaks$releaseRefillHand).isEmpty()) {
                InteractionTweakHandler.tryAutoRefill(sp, this.hypertweaks$releaseRefillHand, this.hypertweaks$releaseRefillSample);
            }
        } finally {
            this.hypertweaks$releaseRefillSample = ItemStack.EMPTY;
            this.hypertweaks$releaseRefillHand = null;
        }
    }

    @Inject(method = "onEquippedItemBroken", at = @At("TAIL"))
    private void hypertweaks$onEquippedItemBroken(ItemStack brokenItem, EquipmentSlot inSlot, CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayer sp)
                || sp.isCreative()
                || !ServerTweakManager.isAutoRefillActive(sp)
                || brokenItem.isEmpty()) {
            return;
        }
        ItemStack sample = brokenItem.copyWithCount(1);
        if (inSlot == EquipmentSlot.MAINHAND) {
            InteractionTweakHandler.tryAutoRefill(sp, InteractionHand.MAIN_HAND, sample);
        } else if (inSlot == EquipmentSlot.OFFHAND) {
            InteractionTweakHandler.tryAutoRefill(sp, InteractionHand.OFF_HAND, sample);
        }
    }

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
