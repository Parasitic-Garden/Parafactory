package com.seanlb.parafactory.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tdddd.epca.impl.overworld.difficulty.DifficultyApplier;

@Mixin(value = DifficultyApplier.class, remap = false)
public abstract class MixinDifficultyApplier {
    @Inject(method = "onEntityJoin", at = @At("HEAD"), cancellable = true)
    private static void onEntityJoin(EntityJoinLevelEvent event, CallbackInfo callbackInfo) {
        if (event.getEntity() instanceof Player) callbackInfo.cancel();  // This is not event.cancel(), we are just cancelling the parasite health buff given to the player.
    }
}
