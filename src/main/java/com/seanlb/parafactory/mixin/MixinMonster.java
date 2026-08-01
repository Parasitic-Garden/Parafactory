package com.seanlb.parafactory.mixin;

import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tdddd.epca.impl.overworld.registry.entities.IParasite;

@Mixin(Monster.class)
public abstract class MixinMonster {
    @Inject(method = "isPreventingPlayerRest", at = @At("HEAD"), cancellable = true)
    public void parafactory$isPreventingPlayerRest(Player player, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (this instanceof IParasite) callbackInfoReturnable.setReturnValue(false);
    }
}
