package com.tumugi.mixin;

import com.tumugi.server.MiningTweakHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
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
}
