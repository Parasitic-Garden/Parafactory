package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BiomassDissolverBlock extends BaseEntityBlock {
    public BiomassDissolverBlock(Properties properties) { super(properties); }

    @Override public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos position, @NotNull BlockState blockState) { return new BiomassDissolverBlockEntity(position, blockState); }



    public static final VoxelShape VOXEL_SHAPE = Block.box(0, 0, 0, 16, 32, 16);
    @SuppressWarnings("deprecation") @Override public @NotNull VoxelShape getShape(@NotNull BlockState blockState, @NotNull BlockGetter level, @NotNull BlockPos position, @NotNull CollisionContext collisionContext) { return VOXEL_SHAPE; }
    @Override public @NotNull RenderShape getRenderShape(@NotNull BlockState blockState) { return RenderShape.MODEL; }



    @SuppressWarnings("deprecation")
    @Override
    public @NotNull InteractionResult use(@NotNull BlockState blockState, Level level, @NotNull BlockPos position,
                                          @NotNull Player player, @NotNull InteractionHand interactionHand, @NotNull BlockHitResult blockHitResult) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        var blockEntity = level.getBlockEntity(position);
        if (!(blockEntity instanceof BiomassDissolverBlockEntity biomassDissolverBlockEntity)) return InteractionResult.PASS;

        assert player instanceof ServerPlayer;
        NetworkHooks.openScreen((ServerPlayer)player, biomassDissolverBlockEntity, position);
        return InteractionResult.CONSUME;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onRemove(@NotNull BlockState oldState, Level level, @NotNull BlockPos position, @NotNull BlockState newState, boolean isMoving) {
        if (level.isClientSide()) return;

        if (oldState.getBlock() != newState.getBlock()) {
            var blockEntity = level.getBlockEntity(position);
            if (blockEntity instanceof BiomassDissolverBlockEntity biomassDissolverBlockEntity) {
                level.addFreshEntity(new ItemEntity(level, position.getX(), position.getY(), position.getZ(), biomassDissolverBlockEntity.mobModelSlot.getStackInSlot(0).copy()));
                for (int i = 0; i < biomassDissolverBlockEntity.inventory.getSlots(); i++)
                    level.addFreshEntity(new ItemEntity(level, position.getX(), position.getY(), position.getZ(), biomassDissolverBlockEntity.inventory.getStackInSlot(i).copy()));
            }
        }

        super.onRemove(oldState, level, position, newState, isMoving);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState blockState, @NotNull BlockEntityType<T> blockEntityType) {
        if (level.isClientSide()) return null;
        return BaseEntityBlock.createTickerHelper(blockEntityType, Parafactory.BIOMASS_DISSOLVER_BLOCK_ENTITY.get(), (a, b, c, blockEntity) -> blockEntity.tick(a, b, c));
    }
}
