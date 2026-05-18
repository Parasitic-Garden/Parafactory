package com.seanlb.parafactory.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BiomassDissolverBlock extends BaseEntityBlock {
    public BiomassDissolverBlock(Properties properties) { super(properties); }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos blockPosition, @NotNull BlockState blockState) {
        return null;
    }
}
