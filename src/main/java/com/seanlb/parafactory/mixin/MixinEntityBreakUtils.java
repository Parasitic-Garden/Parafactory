package com.seanlb.parafactory.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tdddd.epca.impl.utils.entity.EntityBreakUtils;

@Mixin(value = EntityBreakUtils.class, remap = false)
public abstract class MixinEntityBreakUtils {
    @Inject(method = "tryBreakLightSources", at = @At("HEAD"), cancellable = true)
    private static void parafactory$tryBreakLightSources(LivingEntity entity, int currentCooldown, CallbackInfoReturnable<Integer> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue(114514);  // FUCK YOU. Why don't you use IInfested::tryBreakLightSources??????
    }
}
