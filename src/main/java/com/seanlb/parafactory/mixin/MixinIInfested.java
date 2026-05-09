package com.seanlb.parafactory.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tdddd.epca.impl.entity.IInfested;

@Mixin(value = IInfested.class, remap = false)
public interface MixinIInfested {
    /**
     * @author seanlb
     * @reason mixin in interfaces is not supported
     */
    @Overwrite
    default boolean isIncompleteLightSource(BlockState state) {
        return false;
    }

    /**
     * @author seanlb
     * @reason mixin in interfaces is not supported
     */
    @Overwrite
    default int tryBreakLightSources(Mob mob, int currentCooldown) {
        return 114514;
    }
}
