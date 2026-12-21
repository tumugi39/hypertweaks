package com.tumugi.mixin;

import com.tumugi.server.InteractionTweakHandler;
import com.tumugi.server.MiningTweakHandler;
import com.tumugi.server.ServerTweakManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
public class MixinServerPlayerGameMode {

    @Shadow
    @Final
    protected ServerPlayer player;

    @Shadow
    protected ServerLevel level;

    @Unique
    private ItemStack hypertweaks$refillSample = ItemStack.EMPTY;

    @Unique
    private InteractionHand hypertweaks$refillHand = null;

    @Unique
    private ItemStack hypertweaks$useItemRefillSample = ItemStack.EMPTY;

    @Unique
    private InteractionHand hypertweaks$useItemRefillHand = null;

    @Inject(method = "handleBlockBreakAction", at = @At("HEAD"))
    private void hypertweaks$onHandleBlockBreakAction(
            BlockPos pos,
            ServerboundPlayerActionPacket.Action action,
            Direction direction,
            int maxY,
            int sequence,
            CallbackInfo ci
    ) {
        MiningTweakHandler.recordMinedFace(this.player, direction);
    }

    @Inject(method = "destroyBlock", at = @At("HEAD"))
    private void hypertweaks$beforeDestroyBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        MiningTweakHandler.beforeDestroyBlock(this.level, pos);
    }

    @Inject(method = "destroyBlock", at = @At("RETURN"))
    private void hypertweaks$afterDestroyBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        MiningTweakHandler.afterDestroyBlock(this.player, this.level, pos, cir.getReturnValue());
    }

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$beforeUseItemOn(
            ServerPlayer player,
            Level level,
            ItemStack stack,
            InteractionHand hand,
            BlockHitResult hitResult,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        this.hypertweaks$refillSample = ItemStack.EMPTY;
        this.hypertweaks$refillHand = null;

        if (hand == InteractionHand.MAIN_HAND
                && level instanceof ServerLevel serverLevel
                && InteractionTweakHandler.tryRightClickHarvest(player, serverLevel, hitResult.getBlockPos(), stack)) {
            cir.setReturnValue(InteractionResult.SUCCESS);
            return;
        }

        if (!player.isCreative()
                && ServerTweakManager.isAutoRefillActive(player)
                && !stack.isEmpty()) {
            this.hypertweaks$refillSample = stack.copyWithCount(1);
            this.hypertweaks$refillHand = hand;
        }
    }

    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void hypertweaks$afterUseItemOn(
            ServerPlayer player,
            Level level,
            ItemStack stack,
            InteractionHand hand,
            BlockHitResult hitResult,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        try {
            if (this.hypertweaks$refillHand != null
                    && !this.hypertweaks$refillSample.isEmpty()
                    && cir.getReturnValue() != null
                    && cir.getReturnValue().consumesAction()) {
                InteractionTweakHandler.tryAutoRefill(player, this.hypertweaks$refillHand, this.hypertweaks$refillSample);
            }
        } finally {
            this.hypertweaks$refillSample = ItemStack.EMPTY;
            this.hypertweaks$refillHand = null;
        }
    }

    @Inject(method = "useItem", at = @At("HEAD"))
    private void hypertweaks$beforeUseItem(
            ServerPlayer player,
            Level level,
            ItemStack itemStack,
            InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        this.hypertweaks$useItemRefillSample = ItemStack.EMPTY;
        this.hypertweaks$useItemRefillHand = null;
        if (!player.isCreative()
                && ServerTweakManager.isAutoRefillActive(player)
                && !itemStack.isEmpty()) {
            this.hypertweaks$useItemRefillSample = itemStack.copyWithCount(1);
            this.hypertweaks$useItemRefillHand = hand;
        }
    }

    @Inject(method = "useItem", at = @At("RETURN"))
    private void hypertweaks$afterUseItem(
            ServerPlayer player,
            Level level,
            ItemStack itemStack,
            InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        try {
            if (this.hypertweaks$useItemRefillHand != null
                    && !this.hypertweaks$useItemRefillSample.isEmpty()
                    && cir.getReturnValue() != null
                    && cir.getReturnValue().consumesAction()) {
                InteractionTweakHandler.tryAutoRefill(player, this.hypertweaks$useItemRefillHand, this.hypertweaks$useItemRefillSample);
            }
        } finally {
            this.hypertweaks$useItemRefillSample = ItemStack.EMPTY;
            this.hypertweaks$useItemRefillHand = null;
        }
    }
}
