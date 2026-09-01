package com.seanlb.parafactory.mixin;

import com.sammy.malum.registry.common.item.ArmorTiers;
import net.minecraft.world.item.ArmorItem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ArmorTiers.ArmorTierEnum.class)  // Intentional remap = true. See MixinCothEffect.
public abstract class MixinArmorTierEnum {
    @Inject(method = "getDurabilityForType", at = @At("HEAD"), cancellable = true)
    public void parafactory$getDurabilityForType(ArmorItem.Type slot, CallbackInfoReturnable<Integer> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue(this.durabilityMultiplier * MAX_DAMAGE_ARRAY[slot.getSlot().getIndex()] * 6);
    }

    @Inject(method = "getDefenseForType", at = @At("HEAD"), cancellable = true)
    public void parafactory$getDefenseForType(ArmorItem.Type slot, CallbackInfoReturnable<Integer> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue((int)(this.damageReduction[slot.getSlot().getIndex()] * 2.5));
    }

    @Inject(method = "getToughness", at = @At("HEAD"), cancellable = true)
    public void parafactory$getToughness(CallbackInfoReturnable<Float> callbackInfoReturnable) {
        switch (this.name) {
            case "malum:spirit_hunter": { callbackInfoReturnable.setReturnValue(6f); break; }
            case "malum:soul_stained_steel": { callbackInfoReturnable.setReturnValue(8f); break; }
            case "malum:malignant_alloy": { callbackInfoReturnable.setReturnValue(10f); break; }
        }
    }

    @Inject(method = "getKnockbackResistance", at = @At("HEAD"), cancellable = true)
    public void parafactory$getKnockbackResistance(CallbackInfoReturnable<Float> callbackInfoReturnable) {
        switch (this.name) {
            case "malum:spirit_hunter": { callbackInfoReturnable.setReturnValue(0.1f); break; }
            case "malum:soul_stained_steel": { callbackInfoReturnable.setReturnValue(0.15f); break; }
            case "malum:malignant_alloy": { callbackInfoReturnable.setReturnValue(0.25f); break; }
        }
    }

    @Shadow(remap = false) @Final private int durabilityMultiplier;
    @Shadow(remap = false) @Final private static int[] MAX_DAMAGE_ARRAY;
    @Shadow(remap = false) @Final private int[] damageReduction;
    @Shadow(remap = false) @Final private String name;
}