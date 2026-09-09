package com.seanlb.parafactory.mixin;

import it.mralxart.exolith.events.CommonEvents;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CommonEvents.class, remap = false)
public abstract class MixinCommonEvents {
    @Inject(method = "onLevelTick", at = @At("HEAD"), cancellable = true)
    private static void parafactory$onLevelTick(TickEvent.LevelTickEvent event, CallbackInfo callbackInfo) {
        callbackInfo.cancel();
    }

    @Inject(method = "onJoin", at = @At("HEAD"), cancellable = true)
    private static void parafactory$onJoin(PlayerEvent.PlayerLoggedInEvent event, CallbackInfo callbackInfo) {
        callbackInfo.cancel();
    }
}
