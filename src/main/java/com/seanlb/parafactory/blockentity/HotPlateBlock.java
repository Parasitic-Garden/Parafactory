package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class HotPlateBlock extends BaseEntityBlock {
    public HotPlateBlock(Properties properties) { super(properties); }

    @Override public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos position, @NotNull BlockState blockState) { return new HotPlateBlockEntity(position, blockState); }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState blockState, @NotNull BlockEntityType<T> blockEntityType) {
        if (level.isClientSide()) return null;
        return BaseEntityBlock.createTickerHelper(blockEntityType, Parafactory.HOT_PLATE_BLOCK_ENTITY.get(), (a, b, c, blockEntity) -> blockEntity.tick(a, b, c));
    }
}
