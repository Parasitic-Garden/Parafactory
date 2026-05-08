package com.seanlb.parafactory.mixin;

import net.minecraftforge.event.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tdddd.epca.impl.events.EvolutionStageEvents;

@Mixin(EvolutionStageEvents.class)
public abstract class MixinEvolutionStageEvents {
    // @cleanup: this function updates the evolution stage cache EVERY SINGLE TICK
    // which will probably tank the performance. But computers are fast, and the impact (for now) seems relatively small.
    // Therefore, we will not optimize the shit code. I'm putting this Inject method here just to remind myself that this is something we can optimize.
    // In the future, if the modpack becomes very laggy, we might want to destroy this per-tick-updated cache function,
    // and switch to a manual cache when the stage has been changed because we now have that in MixinEvolutionManager::parafactoryStage.
//    @Inject(method = "onWorldTick", at = @At("HEAD"))
//    private static void onWorldTick(TickEvent.LevelTickEvent event, CallbackInfo callbackInfo) { }
}
