package com.seanlb.parafactory.mixin;

import com.enderio.base.common.capacitor.DefaultCapacitorData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = DefaultCapacitorData.class, remap = false)
public abstract class MixinDefaultCapacitorData {
    @Shadow @Final private float base;

    @Inject(method = "getBase", at = @At("HEAD"), cancellable = true)
    public void parafactory$getBase(CallbackInfoReturnable<Float> callbackInfoReturnable) {
        switch ((int)this.base) {
            case 1: { callbackInfoReturnable.setReturnValue(1.0f); break; }
            case 2: { callbackInfoReturnable.setReturnValue(2.0f); break; }
            case 3: { callbackInfoReturnable.setReturnValue(4.0f); break; }
            default: { break; }
        }
    }
}
