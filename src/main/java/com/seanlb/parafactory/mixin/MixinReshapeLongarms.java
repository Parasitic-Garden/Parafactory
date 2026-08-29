package com.seanlb.parafactory.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tdddd.epca.impl.overworld.registry.entities.entity.reshape.ReshapeLongarms;

@Mixin(value = ReshapeLongarms.class, remap = false)
public abstract class MixinReshapeLongarms {
    @Inject(method = "handleCeilingBreaking", at = @At("HEAD"), cancellable = true)
    private void parafactory$handleCeilingBreaking(LivingEntity target, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Inject(method = "breakCeilingBlock", at = @At("HEAD"), cancellable = true)
    private void breakCeilingBlock(BlockPos pos, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Inject(method = "handleBlockBreaking", at = @At("HEAD"), cancellable = true)
    private void handleBlockBreaking(CallbackInfo callbackInfo) { callbackInfo.cancel(); }
}
