package com.seanlb.parafactory.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;
import java.util.UUID;

// This accessor is only here to access the inner class.
//
// This is a very weird method to bypass the restriction of mixin.
// This is also one of the many reasons I now don't like people who passionately advocate OOP and encapsulation.
// Why would you want something to be private???
@Mixin(targets = "org.tdddd.epca.impl.overworld.registry.entities.ai.ParasiteAttractionManager$AttractionData", remap = false)
public interface AttractionDataAccessor {
    @Accessor
    void setStartTime(long time);

    @Accessor
    Set<UUID> getAttractedParasites();
}
