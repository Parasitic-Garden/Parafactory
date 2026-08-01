package com.seanlb.parafactory.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tdddd.epca.impl.overworld.difficulty.DifficultyEvents;
import org.tdddd.epca.impl.overworld.registry.entities.IParasite;

@Mixin(value = DifficultyEvents.class, remap = false)
public abstract class MixinDifficultyEvents {
    @Inject(method = "onLivingDrops", at = @At("HEAD"), cancellable = true)
    private static void onLivingDrops(LivingDropsEvent event, CallbackInfo callbackInfo) {
        if (!(event.getEntity() instanceof Player) && event.getEntity() instanceof IParasite) event.cancel();  // @balance
        callbackInfo.cancel();
    }
}
