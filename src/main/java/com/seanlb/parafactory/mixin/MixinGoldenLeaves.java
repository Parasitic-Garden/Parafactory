package com.seanlb.parafactory.mixin;

import de.ellpeck.naturesaura.blocks.BlockGoldenLeaves;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BlockGoldenLeaves.class, remap = false)
public abstract class MixinGoldenLeaves {
    @Inject(method = "convert", at = @At("HEAD"), cancellable = true)
    private static void parafactory$convert(Level level, BlockPos pos, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue(false);
    }
}
