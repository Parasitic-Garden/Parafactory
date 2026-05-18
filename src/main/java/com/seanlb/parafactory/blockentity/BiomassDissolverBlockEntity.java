package com.seanlb.parafactory.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BiomassDissolverBlockEntity extends BlockEntity {
    public BiomassDissolverBlockEntity(BlockPos blockPosition, BlockState blockState) {
        super(ParafactoryBlockEntities.BIOMASS_DISSOLVER_BLOCK_ENTITY.get(), blockPosition, blockState);
    }
}
