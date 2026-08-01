package com.seanlb.parafactory.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tdddd.epca.impl.overworld.registry.entities.ai.GoToBeckonCoreGoal;

@Mixin(value = GoToBeckonCoreGoal.class)  // Intentional remap = true. See MixinCothEffect.
public abstract class MixinGoToBeckonCoreGoal {
    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    public void parafactory$canUse(CallbackInfoReturnable<Boolean> callbackInfoReturnable) { callbackInfoReturnable.setReturnValue(false); }

    @Inject(method = "canContinueToUse", at = @At("HEAD"), cancellable = true)
    public void parafactory$canContinueToUse(CallbackInfoReturnable<Boolean> callbackInfoReturnable) { callbackInfoReturnable.setReturnValue(false); }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    public void tick(CallbackInfo callbackInfo) { callbackInfo.cancel(); }
}
