package com.seanlb.parafactory.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.tdddd.epca.impl.overworld.registry.entities.entity.link.StageIIBeckon;

@Mixin(value = StageIIBeckon.class, remap = false)
public interface StageIIBeckonAccessor {
    @Invoker(value = "spawnBiomass")
    void parafactory$spawnBiomass();
}
