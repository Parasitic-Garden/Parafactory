package com.seanlb.parafactory.mixin;

import com.hollingsworth.arsnouveau.common.block.tile.VitalicSourcelinkTile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(value = VitalicSourcelinkTile.class, remap = false)
public abstract class MixinVitalicSourcelinkTile {
    /**
     * @author seanlb
     * @reason why would you not?
     */
    @Overwrite public int getMaxSource() { return 4000; }
}
