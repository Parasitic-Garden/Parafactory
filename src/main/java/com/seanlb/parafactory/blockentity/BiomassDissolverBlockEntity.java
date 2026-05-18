package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BiomassDissolverBlockEntity extends BlockEntity {
    public BiomassDissolverBlockEntity(BlockPos blockPosition, BlockState blockState) {
        super(Parafactory.BIOMASS_DISSOLVER_BLOCK_ENTITY.get(), blockPosition, blockState);
    }
}
