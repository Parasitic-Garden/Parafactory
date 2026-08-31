package com.seanlb.parafactory.mixin;

import net.minecraftforge.event.entity.living.LivingDeathEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tdddd.epca.impl.events.PlayerDeathEventHandler;

@Mixin(value = PlayerDeathEventHandler.class, remap = false)
public abstract class MixinEpcaPlayerDeathEventHandler {
    @Inject(method = "onPlayerDeath", at = @At("HEAD"), cancellable = true)
    private static void parafactory$onPlayerDeath(LivingDeathEvent event, CallbackInfo callbackInfo) {
        callbackInfo.cancel();
    }
}
