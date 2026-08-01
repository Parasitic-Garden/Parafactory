package com.seanlb.parafactory.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.tdddd.epca.impl.overworld.registry.entities.entity.link.StageIBeckon;

@Mixin(value = StageIBeckon.class, remap = false)
public interface StageIBeckonAccessor {
    @Invoker(value = "spawnBiomass")
    void parafactory$spawnBiomass();
}

