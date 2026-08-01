package com.seanlb.parafactory.mixin;

import com.hollingsworth.arsnouveau.common.block.tile.SourcelinkTile;
import com.hollingsworth.arsnouveau.common.block.tile.VitalicSourcelinkTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(value = VitalicSourcelinkTile.class, remap = false)
public abstract class MixinVitalicSourcelinkTile extends SourcelinkTile {
    public MixinVitalicSourcelinkTile(BlockEntityType<?> sourceLinkTile, BlockPos pos, BlockState state) { super(sourceLinkTile, pos, state); throw new AssertionError(); }
    /**
     * @author seanlb
     * @reason why would you not?
     */
    @Overwrite public int getMaxSource() { return 20000; }

    @Override public int getTransferRate() { return 10000; }
}
