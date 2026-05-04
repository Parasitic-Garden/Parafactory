package com.seanlb.parafactory.mixin;

import com.seanlb.parafactory.mixininterface.IMobEffectInstanceAccessor;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(MobEffectInstance.class)
public abstract class MixinMobEffectInstance implements IMobEffectInstanceAccessor {
    @Shadow
    private boolean visible;
    @Shadow
    private boolean showIcon;
    @Shadow
    private int duration;

    @Override
    public void parafactory$setVisible(boolean value) { this.visible = value; }
    @Override
    public void parafactory$setShowIcon(boolean value) { this.showIcon = value; }
    @Override
    public void parafactory$setDuration(int value) { this.duration = value; }
}
