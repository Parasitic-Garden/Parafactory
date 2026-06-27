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
    @Overwrite public int getEnergyProducedEveryTick() { return 200000000; }  // buffed.
    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite public int getEnergyCapacity() {         return 2000000000; }  // buffed.
}
