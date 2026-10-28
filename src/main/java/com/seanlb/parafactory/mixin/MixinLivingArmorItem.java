package com.seanlb.parafactory.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tdddd.epca.impl.overworld.registry.items.item.LivingArmorItem;

@Mixin(value = LivingArmorItem.class, remap = false)
public abstract class MixinLivingArmorItem {
    @Inject(method = "onEntityItemUpdate", at = @At("HEAD"), cancellable = true)
    public void parafactory$onEntityItemUpdate(ItemStack stack, ItemEntity entity, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        // @note: Actually, the living armor set is like Blood Magic's sentinel set (or demonic one, i don't remember): you need an armor box to summon the pieces,
        //        and the pieces would go away as you close the box. The armor has a lot of nice features, but since the player already can adapt to damages by themselves,
        //        the armor set as a whole does not really make that much sense.
        //
        //        Considering this, in the modpack, we allow players to create individual armor pieces and let them enchant the pieces.
        //        They are parasites so they have more control over the living armor! Perfectly logical.
        callbackInfoReturnable.cancel();
    }
}
