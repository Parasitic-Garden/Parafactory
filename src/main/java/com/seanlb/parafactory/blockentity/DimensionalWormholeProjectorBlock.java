package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DimensionalWormholeProjectorBlock extends BaseEntityBlock {
    public DimensionalWormholeProjectorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(FACING, Direction.NORTH).setValue(MACHINE_STATE, 0));
    }
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty MACHINE_STATE = IntegerProperty.create("machine_state", 0, 2);  // 0: idle, 1: waiting for parasites, 2: running
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) { return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()); }
    @Override protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder) { builder.add(FACING); builder.add(MACHINE_STATE); }

    @Override public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos position, @NotNull BlockState blockState) { return new DimensionalWormholeProjectorBlockEntity(position, blockState); }



    @Override public @NotNull RenderShape getRenderShape(@NotNull BlockState blockState) { return RenderShape.MODEL; }


    @SuppressWarnings("deprecation")
    @Override
    public int getAnalogOutputSignal(@NotNull BlockState blockState, @NotNull Level level, @NotNull BlockPos position) {
        if (level.isClientSide()) return 0;

        var blockEntity = level.getBlockEntity(position);
        if (!(blockEntity instanceof DimensionalWormholeProjectorBlockEntity dimensionalWormholeProjectorBlockEntity)) return 0;

        //    0: idle
        // 1-14: boarding
        //   15: running
        if (dimensionalWormholeProjectorBlockEntity.currentRecipe == null) return 0;

        var slotFillStatus = dimensionalWormholeProjectorBlockEntity.parasiteSlotFilledStatus;

        // output 1-15 according to the number of boarded parasites.
        //
        // output = 1 + (14 * current / expected) = (expected + 14 * current) / expected.
        // ^ this prevents integer division things.
        return (slotFillStatus.size() + 14 * (int)slotFillStatus.stream().filter(b -> b).count()) / slotFillStatus.size();
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean hasAnalogOutputSignal(@NotNull BlockState blockState) { return true; }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull InteractionResult use(@NotNull BlockState blockState, Level level, @NotNull BlockPos position,
                                          @NotNull Player player, @NotNull InteractionHand interactionHand, @NotNull BlockHitResult blockHitResult) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        var blockEntity = level.getBlockEntity(position);
        if (!(blockEntity instanceof DimensionalWormholeProjectorBlockEntity dimensionalWormholeProjectorBlockEntity)) return InteractionResult.PASS;

        assert player instanceof ServerPlayer;
        NetworkHooks.openScreen((ServerPlayer)player, dimensionalWormholeProjectorBlockEntity, position);
        return InteractionResult.CONSUME;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState blockState, @NotNull BlockEntityType<T> blockEntityType) {
        if (level.isClientSide()) return null;
        return BaseEntityBlock.createTickerHelper(blockEntityType, Parafactory.DIMENSIONAL_WORMHOLE_PROJECTOR_BLOCK_ENTITY.get(), (a, b, c, blockEntity) -> blockEntity.tick(a, b, c));
    }
}
