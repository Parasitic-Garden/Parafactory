package com.seanlb.parafactory.mixin;

import dev.shadowsoffire.hostilenetworks.data.DataModel;
import dev.shadowsoffire.hostilenetworks.data.DataModelRegistry;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(value = DataModelRegistry.class, remap = false)
public abstract class MixinDataModelRegistry {
    @Inject(method = "getForEntity", at = @At("HEAD"), cancellable = true)
    public void parafactory$getForEntity(EntityType<?> type, CallbackInfoReturnable<DataModel> callbackInfoReturnable) {
        var primaryOption = modelsByType.get(type);
        if (primaryOption != null) {
            callbackInfoReturnable.setReturnValue(primaryOption);
            return;
        }

        for (var it : this.modelsByType.values()) {
            for (var variant : it.subtypes()) {
                if (type.equals(variant)) {
                    callbackInfoReturnable.setReturnValue(it);
                    return;
                }
            }
        }

        callbackInfoReturnable.setReturnValue(null);
    }

    @Shadow private Map<EntityType<?>, DataModel> modelsByType;
}
