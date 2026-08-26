package com.seanlb.parafactory.mixin;

import divinerpg.block_entities.furnace.InfiniFurnaceBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = InfiniFurnaceBlockEntity.class, remap = false)
public abstract class MixinInfiniFurnaceBlockEntity {
    @Inject(method = "serverTick", at = @At("HEAD"), cancellable = true)
    private static void parafactory$serverTick(Level level, BlockPos pos, BlockState state, InfiniFurnaceBlockEntity block, CallbackInfo callbackInfo) {
        if (block.getItem(0).isEmpty()) callbackInfo.cancel();
    }
}
