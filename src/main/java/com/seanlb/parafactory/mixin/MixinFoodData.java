package com.seanlb.parafactory.mixin;

import com.seanlb.parafactory.mixinInterface.IParasitePlayerFoodData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// @note: FoodData seems to be only used in Player, so it should be fine to directly mixin into this class without breaking anything.
// If other mods uses this, then they will always eat things lol.
//
// This mixin exists because it's impossible to access Player instance from FoodData. Thank you OOP.
//
// This has a very subtle problem, where player can still eat things even if they are full on biomass.
// There is nothing I can do about it because again, you cannot access Player from here, which contains the biomass capability we need.
//
// Also look at MixinPlayer::parafactory$tick.
@Mixin(FoodData.class)
public abstract class MixinFoodData implements IParasitePlayerFoodData {
    @Inject(method = "tick", at = @At("RETURN"))
    public void parafactory$tick(Player player, CallbackInfo callbackInfo) { this.foodLevel = 19; }

    @Inject(method = "eat(IF)V", at = @At("HEAD"), cancellable = true)
    public void parafactory$eat(int nutrition, float saturationModifier, CallbackInfo callbackInfo) {
        this.parafactory$setBiomassGain(this.parafactory$getBiomassGain() + (int)(nutrition + nutrition * saturationModifier * 2));
        callbackInfo.cancel();
    }

    @Shadow private int foodLevel;

    // This is only because Java doesn't support public field interfaces (which, as a result, bloats code)
    @Unique
    private int parafactory$biomassGain = 0;
    @Override
    public int parafactory$getBiomassGain() {
        return parafactory$biomassGain;
    }
    @Override
    public void parafactory$setBiomassGain(int biomassGain) {
        this.parafactory$biomassGain = biomassGain;
    }
}
