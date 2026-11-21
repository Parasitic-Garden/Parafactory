package com.seanlb.parafactory.mixin;


import com.direwolf20.justdirethings.common.blocks.resources.TimeCrystalBuddingBlock;
import com.direwolf20.justdirethings.common.blocks.resources.TimeCrystalCluster;
import com.direwolf20.justdirethings.setup.Config;
import com.direwolf20.justdirethings.setup.Registration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.direwolf20.justdirethings.common.blocks.resources.TimeCrystalBuddingBlock.STAGE;
import static net.minecraft.world.level.block.BuddingAmethystBlock.canClusterGrowAtState;

@Mixin(value = TimeCrystalBuddingBlock.class)  // Intentional remap = true. See MixinCothEffect.
public abstract class MixinTimeCrystalBuddingBlock {
    // @note: the old implementation allows the time crystal to grow every random tick with 20% chance. This is too bad.
    //        let's buff it by 50x.
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo callbackInfo) {
        int stage = (Integer)state.getValue(STAGE);
        int advanceTo = (Boolean) Config.TIME_CRYSTAL_CUSTOM_DIMENSIONS.get() ? this.canAdvanceToCustom(level, state) : this.canAdvanceTo(level, state);
        if (advanceTo != -1) {
            this.advance(level, state, pos, advanceTo);
        }

        if (stage == 3) {
            for (int i = 0; i < 10; i ++) {  // @changed
                Direction direction = DIRECTIONS[random.nextInt(DIRECTIONS.length)];
                BlockPos blockpos = pos.relative(direction);
                BlockState blockstate = level.getBlockState(blockpos);
                Block block = null;
                if (canClusterGrowAtState(blockstate)) {
                    block = (Block) Registration.TimeCrystalCluster_Small.get();
                } else if (blockstate.is((Block)Registration.TimeCrystalCluster_Small.get()) && blockstate.getValue(AmethystClusterBlock.FACING) == direction) {
                    block = (Block) Registration.TimeCrystalCluster_Medium.get();
                } else if (blockstate.is((Block)Registration.TimeCrystalCluster_Medium.get()) && blockstate.getValue(AmethystClusterBlock.FACING) == direction) {
                    block = (Block) Registration.TimeCrystalCluster_Large.get();
                } else if (blockstate.is((Block)Registration.TimeCrystalCluster_Large.get()) && blockstate.getValue(AmethystClusterBlock.FACING) == direction) {
                    block = (Block) Registration.TimeCrystalCluster.get();
                }

                if (block != null) {
                    BlockState blockstate1 = (BlockState)((BlockState)block.defaultBlockState().setValue(TimeCrystalCluster.FACING, direction)).setValue(TimeCrystalCluster.WATERLOGGED, blockstate.getFluidState().getType() == Fluids.WATER);
                    level.setBlockAndUpdate(blockpos, blockstate1);
                    if ((Integer)state.getValue(STAGE) == 3 && level.random.nextFloat() < 0.05F) {
                        level.setBlockAndUpdate(pos, (BlockState)state.setValue(STAGE, 0));
                        level.playSound((Player)null, pos, (SoundEvent) SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.BLOCKS, 1.0F, 0.25F);

                        break;  // @changed
                    }
                }
            }
        }

        callbackInfo.cancel();
    }

    @Shadow public abstract int canAdvanceToCustom(Level level, BlockState state);
    @Shadow public abstract int canAdvanceTo(Level level, BlockState state);
    @Shadow public abstract void advance(Level level, BlockState state, BlockPos pos, int advanceTo);
    @Shadow @Final private static Direction[] DIRECTIONS;
}
