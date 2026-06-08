package com.seanlb.parafactory.mixin;

import com.buuz135.industrial.block.agriculturehusbandry.tile.MobDuplicatorTile;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tdddd.epca.impl.entity.IParasite;

@Mixin(value = MobDuplicatorTile.class, remap = false)
public abstract class MixinMobDuplicatorTile {
    @Inject(method = "canEntitySpawn", at = @At("HEAD"), cancellable = true)
    public void parafactory$canEntitySpawn(LivingEntity living, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (living instanceof IParasite) callbackInfoReturnable.setReturnValue(false);
    }
}
