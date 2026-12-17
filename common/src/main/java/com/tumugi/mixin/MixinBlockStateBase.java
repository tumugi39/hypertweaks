package com.tumugi.mixin;

import com.tumugi.client.XRayBlocks;
import com.tumugi.client.XRayRenderContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class MixinBlockStateBase {

    @Shadow
    protected abstract BlockState asState();

    @Inject(method = "getRenderShape", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$onGetRenderShape(CallbackInfoReturnable<RenderShape> cir) {
        if (XRayRenderContext.shouldHideRenderShape() && !XRayBlocks.isVisible(this.asState())) {
            cir.setReturnValue(RenderShape.INVISIBLE);
        }
    }

    @Inject(method = "isSolidRender", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$onIsSolidRender(BlockGetter level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (XRayRenderContext.shouldOverrideOcclusion() && !XRayBlocks.isVisible(this.asState())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "canOcclude", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$onCanOcclude(CallbackInfoReturnable<Boolean> cir) {
        if (XRayRenderContext.shouldOverrideOcclusion() && !XRayBlocks.isVisible(this.asState())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getFaceOcclusionShape", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$onGetFaceOcclusionShape(BlockGetter level, BlockPos pos, Direction direction, CallbackInfoReturnable<VoxelShape> cir) {
        if (XRayRenderContext.shouldOverrideOcclusion() && !XRayBlocks.isVisible(this.asState())) {
            cir.setReturnValue(Shapes.empty());
        }
    }

    @Inject(method = "getOcclusionShape", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$onGetOcclusionShape(BlockGetter level, BlockPos pos, CallbackInfoReturnable<VoxelShape> cir) {
        if (XRayRenderContext.shouldOverrideOcclusion() && !XRayBlocks.isVisible(this.asState())) {
            cir.setReturnValue(Shapes.empty());
        }
    }

    @Inject(method = "getShadeBrightness", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$onGetShadeBrightness(BlockGetter level, BlockPos pos, CallbackInfoReturnable<Float> cir) {
        if (XRayRenderContext.shouldHideRenderShape()) {
            cir.setReturnValue(1.0F);
        }
    }

    @Inject(method = "getFluidState", at = @At("HEAD"), cancellable = true)
    private void hypertweaks$onGetFluidState(CallbackInfoReturnable<FluidState> cir) {
        if (XRayRenderContext.shouldHideFluidInChunkMesher() && !XRayBlocks.isVisible(this.asState())) {
            cir.setReturnValue(Fluids.EMPTY.defaultFluidState());
        }
    }
}
