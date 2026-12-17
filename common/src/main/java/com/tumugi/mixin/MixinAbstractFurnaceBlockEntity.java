package com.tumugi.mixin;

import com.tumugi.server.ServerTweakManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractFurnaceBlockEntity.class)
public class MixinAbstractFurnaceBlockEntity {

    @Unique
    private static final ThreadLocal<Boolean> HYPERTWEAKS_BOOSTING = ThreadLocal.withInitial(() -> false);

    @Inject(
            method = "serverTick(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;)V",
            at = @At("TAIL")
    )
    private static void hypertweaks$onServerTick(
            Level level,
            BlockPos pos,
            BlockState state,
            AbstractFurnaceBlockEntity entity,
            CallbackInfo ci
    ) {
        if (HYPERTWEAKS_BOOSTING.get()
                || !(level instanceof ServerLevel serverLevel)
                || entity.isRemoved()
                || entity.getItem(0).isEmpty()
                || !(state.getBlock() instanceof AbstractFurnaceBlock)) {
            return;
        }

        int multiplier = ServerTweakManager.getNearbySmeltingBoostMultiplier(serverLevel, pos);
        if (multiplier <= 1) {
            return;
        }

        HYPERTWEAKS_BOOSTING.set(true);
        try {
            for (int i = 1; i < multiplier; i++) {
                BlockState currentState = serverLevel.getBlockState(pos);
                if (entity.isRemoved()
                        || entity.getItem(0).isEmpty()
                        || !(currentState.getBlock() instanceof AbstractFurnaceBlock)) {
                    break;
                }
                AbstractFurnaceBlockEntity.serverTick(serverLevel, pos, currentState, entity);
            }
        } finally {
            HYPERTWEAKS_BOOSTING.set(false);
        }
    }
}
