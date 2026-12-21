package com.tumugi.mixin;

import com.tumugi.server.ServerTweakManager;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public class MixinItemStack {

    @Inject(
            method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void hypertweaks$onHurtAndBreak(
            int damage,
            ServerLevel level,
            @Nullable ServerPlayer player,
            Consumer<Item> onBreak,
            CallbackInfo ci
    ) {
        if (player != null && damage > 0 && ServerTweakManager.isUnbreakableActive(player)) {
            ci.cancel();
        }
    }
}
