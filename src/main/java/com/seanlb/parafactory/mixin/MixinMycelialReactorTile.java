package com.seanlb.parafactory.mixin;

import com.buuz135.industrial.block.generator.tile.MycelialReactorTile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(value = MycelialReactorTile.class, remap = false)
public abstract class MixinMycelialReactorTile {
    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite public int getEnergyProducedEveryTick() { return Integer.MAX_VALUE; }  // buffed.
    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite public int getEnergyCapacity() { return Integer.MAX_VALUE; }  // buffed.
}
