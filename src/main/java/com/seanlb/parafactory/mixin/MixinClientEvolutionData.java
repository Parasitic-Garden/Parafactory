package com.seanlb.parafactory.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tdddd.epca.impl.client.ClientEvolutionData;

import java.util.Map;

@OnlyIn(Dist.CLIENT)
@Mixin(value = ClientEvolutionData.class, remap = false)
public abstract class MixinClientEvolutionData {
    @Inject(method = "getStageForDimension", at = @At("HEAD"), cancellable = true)
    private static void parafactory$getStageForDimension(Level level, CallbackInfoReturnable<Integer> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue(DIMENSION_STAGES.get(ResourceLocation.parse("minecraft:overworld")));  // I don't know why but this works.
    }

    @Shadow @Final private static Map<ResourceLocation, Integer> DIMENSION_STAGES;
}
