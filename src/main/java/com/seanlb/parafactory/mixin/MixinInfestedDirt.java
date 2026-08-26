package com.seanlb.parafactory.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tdddd.epca.impl.overworld.registry.blocks.block.InfestedDirt;

@Mixin(value = InfestedDirt.class)  // Intentional remap = true. See MixinCothEffect.
public abstract class MixinInfestedDirt {
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    public void parafactory$randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo callbackInfo) { callbackInfo.cancel(); }
}
