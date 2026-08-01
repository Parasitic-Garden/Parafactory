package com.seanlb.parafactory.mixin;

import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tdddd.epca.impl.overworld.difficulty.DifficultyEffects;

@Mixin(value = DifficultyEffects.class, remap = false)
public abstract class MixinDifficultyEffects {
    @Inject(method = "getParasiteStatMultiplier", at = @At("HEAD"), cancellable = true)
    private static void getParasiteStatMultiplier(Level level, CallbackInfoReturnable<Float> callbackInfoReturnable) { callbackInfoReturnable.setReturnValue(2.0f); }  // @balance
}
