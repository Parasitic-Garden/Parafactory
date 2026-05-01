package com.seanlb.parafactory.mixin;

import com.seanlb.parafactory.mixinInterface.IMobEffectInstanceAccessor;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(MobEffectInstance.class)
public abstract class MixinMobEffectInstance implements IMobEffectInstanceAccessor {
    @Shadow
    private boolean visible;

    @Override
    public void parafactory$setVisible(boolean value) { this.visible = value; }
}
