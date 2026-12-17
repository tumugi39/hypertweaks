package com.tumugi.mixin;

import com.tumugi.server.ServerTweakManager;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public class MixinBlockDrops {

    @Inject(
            method = "dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void hypertweaks$onDropResources(
            BlockState state,
            Level level,
            BlockPos pos,
            @Nullable BlockEntity blockEntity,
            @Nullable Entity entity,
            ItemStack tool,
            CallbackInfo ci
    ) {
        if (!(level instanceof ServerLevel serverLevel)
                || !(entity instanceof ServerPlayer sp)
                || !ServerTweakManager.isAutoSmeltActive(sp)
                || !isAutoSmeltTarget(state)) {
            return;
        }

        Optional<Holder.Reference<Enchantment>> silkOpt = serverLevel.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .get(Enchantments.SILK_TOUCH);
        if (silkOpt.isPresent() && EnchantmentHelper.getItemEnchantmentLevel(silkOpt.get(), tool) > 0) {
            return;
        }

        List<ItemStack> drops = Block.getDrops(state, serverLevel, pos, blockEntity, entity, tool);
        if (drops.isEmpty()) {
            return;
        }

        float totalXp = 0.0F;
        for (ItemStack drop : drops) {
            if (drop.isEmpty()) {
                continue;
            }
            SingleRecipeInput input = new SingleRecipeInput(drop);
            Optional<RecipeHolder<SmeltingRecipe>> recipeOpt = serverLevel.getRecipeManager()
                    .getRecipeFor(RecipeType.SMELTING, input, serverLevel);
            if (recipeOpt.isPresent()) {
                SmeltingRecipe recipe = recipeOpt.get().value();
                ItemStack smelted = recipe.assemble(input, serverLevel.registryAccess());
                if (!smelted.isEmpty()) {
                    int totalCount = smelted.getCount() * drop.getCount();
                    popSplit(serverLevel, pos, smelted, totalCount);
                    totalXp += recipe.getExperience() * drop.getCount();
                    continue;
                }
            }
            Block.popResource(serverLevel, pos, drop);
        }

        if (totalXp > 0.0F) {
            int xpPoints = (int) Math.floor(totalXp);
            if (serverLevel.getRandom().nextFloat() < (totalXp - xpPoints)) {
                xpPoints++;
            }
            if (xpPoints > 0) {
                ExperienceOrb.award(serverLevel, Vec3.atCenterOf(pos), xpPoints);
            }
        }

        state.spawnAfterBreak(serverLevel, pos, tool, true);
        ci.cancel();
    }

    private static boolean isAutoSmeltTarget(BlockState state) {
        return state.is(Blocks.COPPER_ORE)
                || state.is(Blocks.DEEPSLATE_COPPER_ORE)
                || state.is(Blocks.IRON_ORE)
                || state.is(Blocks.DEEPSLATE_IRON_ORE)
                || state.is(Blocks.GOLD_ORE)
                || state.is(Blocks.DEEPSLATE_GOLD_ORE)
                || state.is(Blocks.ANCIENT_DEBRIS);
    }

    private static void popSplit(ServerLevel level, BlockPos pos, ItemStack template, int totalCount) {
        int remaining = totalCount;
        int maxStack = Math.max(1, template.getMaxStackSize());
        while (remaining > 0) {
            int count = Math.min(remaining, maxStack);
            Block.popResource(level, pos, template.copyWithCount(count));
            remaining -= count;
        }
    }
}
