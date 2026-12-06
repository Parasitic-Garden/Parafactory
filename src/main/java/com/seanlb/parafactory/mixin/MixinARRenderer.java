package com.seanlb.parafactory.mixin;

import com.kito1z.cc_ar.client.elements.ARRenderer;
import com.kito1z.cc_ar.registry.CCARItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.CuriosApi;

@OnlyIn(Dist.CLIENT)
@Mixin(value = ARRenderer.class, remap = false)
public abstract class MixinARRenderer {
    @Inject(method = "isArAvailable", at = @At("HEAD"), cancellable = true)
    private static void parafactory$isArAvailable(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            callbackInfoReturnable.setReturnValue(false); return;
        }  // @changed: unwrapped else after return

        for (ItemStack stack : player.getArmorSlots()) {
            if (stack.getItem() == CCARItems.AR_GOGGLES.get()) {
                callbackInfoReturnable.setReturnValue(true); return;
            }
        }

        var curiosOptional = CuriosApi.getCuriosInventory(player).resolve();
        if (curiosOptional.isEmpty()) { return; }

        var curios = curiosOptional.get();
        for (var it : curios.findCurios("head")) {
            if (it.stack().is(CCARItems.AR_GOGGLES.get())) {
                callbackInfoReturnable.setReturnValue(true); return;
            }
        }

        callbackInfoReturnable.setReturnValue(false);
    }
}
