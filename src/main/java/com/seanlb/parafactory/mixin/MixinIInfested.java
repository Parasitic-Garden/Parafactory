package com.seanlb.parafactory.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tdddd.epca.impl.entity.IInfested;

@Mixin(value = IInfested.class, remap = false)
public interface MixinIInfested {
    @Inject(method = "isIncompleteLightSource", at = @At("HEAD"), cancellable = true)
    default void parafactory$isIncompleteLightSource(BlockState state, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue(false);
    }

    @Inject(method = "tryBreakLightSources", at = @At("HEAD"), cancellable = true)
    default void parafactory$tryBreakLightSources(Mob mob, int currentCooldown, CallbackInfoReturnable<Integer> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue(114514);
    }
}
