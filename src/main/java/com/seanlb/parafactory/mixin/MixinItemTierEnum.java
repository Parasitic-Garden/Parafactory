package com.seanlb.parafactory.mixin;

import com.sammy.malum.registry.common.item.ItemTiers;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemTiers.ItemTierEnum.class)  // Intentional remap = true. See MixinCothEffect.
public abstract class MixinItemTierEnum {
    @Inject(method = "getUses", at = @At("HEAD"), cancellable = true)
    public void parafactory$getUses(CallbackInfoReturnable<Integer> callbackInfoReturnable) {
        switch (this.maxUses) {  // @hack: 1250 is soul stained steel tier; 1500 is tyrving; 2500 is malignant pewter tier.
            case 1250: { callbackInfoReturnable.setReturnValue(2000); break; }
            case 1500: { callbackInfoReturnable.setReturnValue(2500); break; }
            case 2500: { callbackInfoReturnable.setReturnValue(4000); break; }
        }
    }

    @Inject(method = "getAttackDamageBonus", at = @At("HEAD"), cancellable = true)
    public void parafactory$getAttackDamageBonus(CallbackInfoReturnable<Float> callbackInfoReturnable) {
        switch (this.maxUses) {
            case 1250: { callbackInfoReturnable.setReturnValue(40f); break; }
            case 1500: { callbackInfoReturnable.setReturnValue(30f); break; }
            case 2500: { callbackInfoReturnable.setReturnValue(60f); break; }
        }
    }

    @Shadow(remap = false) @Final private int maxUses;
}
