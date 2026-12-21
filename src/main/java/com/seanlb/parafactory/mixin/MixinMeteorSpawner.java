package com.seanlb.parafactory.mixin;

import it.mralxart.exolith.events.MeteorShowerManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = MeteorShowerManager.MeteoriteSpawner.class, remap = false)
public abstract class MixinMeteorSpawner {
    // The index is 3 because this is a static method so no *this passed.
    @ModifyVariable(method = "generateCrater", at = @At("HEAD"), argsOnly = true, index = 3)
    private static boolean parafactory$generateCraterForceNonStarfall(boolean starfall) {
        return false;
    }
}
