package com.seanlb.parafactory.mixin;

import com.sakurain.enderio_evolution.util.item.CapacitorDef;
import com.sakurain.enderio_evolution.util.item.ItemReEndergyCapacitor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ItemReEndergyCapacitor.class, remap = false)
public abstract class MixinItemReEndergyCapacitor {
    @Shadow @Final @Mutable private ItemReEndergyCapacitor.ReEndergyCapacitorData data;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void parafactory$init(CapacitorDef def, CallbackInfo callbackInfo) {
        var buffedModifier = 1.0f;
        switch (def.name) {
            case "capacitor_grainy": { buffedModifier = 0.5f; break; }
            case "capacitor_silver": { buffedModifier = 1.0f; break; }
            case "capacitor_energetic_silver": { buffedModifier = 2.0f; break; }
            case "capacitor_vivid": { buffedModifier = 4.0f; break; }
            case "capacitor_crystalline": { buffedModifier = 5.0f; break; }
            case "capacitor_melodic": { buffedModifier = 10.0f; break; }
            case "capacitor_stellar": { buffedModifier = 20.0f; break; }
        }
        this.data = new ItemReEndergyCapacitor.ReEndergyCapacitorData(buffedModifier);
    }
}
