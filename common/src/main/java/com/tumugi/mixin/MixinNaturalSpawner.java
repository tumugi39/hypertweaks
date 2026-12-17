package com.tumugi.mixin;

import com.tumugi.server.ChunkBlockManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NaturalSpawner.class)
public abstract class MixinNaturalSpawner {

    @Inject(method = "spawnCategoryForChunk", at = @At("HEAD"), cancellable = true)
    private static void hypertweaks$blockChunkSpawns(
            MobCategory mobCategory,
            ServerLevel level,
            LevelChunk chunk,
            NaturalSpawner.SpawnPredicate extraTest,
            NaturalSpawner.AfterSpawnCallback spawnCallback,
            CallbackInfo ci
    ) {
        if (mobCategory == MobCategory.MONSTER
                && ChunkBlockManager.isSpawnBlockedChunk(level, chunk.getPos())) {
            ci.cancel();
        }
    }

    @Inject(method = "isValidSpawnPostitionForType", at = @At("HEAD"), cancellable = true)
    private static void hypertweaks$blockCrossChunkPackSpawns(
            ServerLevel level,
            MobCategory mobCategory,
            StructureManager structureManager,
            ChunkGenerator generator,
            MobSpawnSettings.SpawnerData currentSpawnData,
            BlockPos.MutableBlockPos pos,
            double nearestPlayerDistanceSqr,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if ((mobCategory == MobCategory.MONSTER || currentSpawnData.type().getCategory() == MobCategory.MONSTER)
                && ChunkBlockManager.isSpawnBlocked(level, pos)) {
            cir.setReturnValue(false);
        }
    }
}
