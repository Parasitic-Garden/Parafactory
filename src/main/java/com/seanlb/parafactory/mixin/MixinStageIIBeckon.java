package com.seanlb.parafactory.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.tdddd.epca.impl.data.EvolutionManager;
import org.tdddd.epca.impl.entity.entity.link.StageIIBeckon;

@Mixin(value = StageIIBeckon.class, remap = false)
public abstract class MixinStageIIBeckon extends PathfinderMob {
    protected MixinStageIIBeckon(EntityType<? extends PathfinderMob> p_21683_, Level p_21684_) { super(p_21683_, p_21684_); }

    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite
    public void tick() {
        int currentTick = (Integer)this.entityData.get(TICK_COUNT);
        this.entityData.set(TICK_COUNT, currentTick + 1);
        if ((Boolean)this.entityData.get(IS_RISING)) {
            this.handleRiseAnimation();
            super.tick();
        } else {
            if (this.viralBombCooldown > 0) {
                --this.viralBombCooldown;
            }

            super.tick();
            this.hasTargets = this.hasValidTargets();
            this.updateAnimationState();
            if (this.level().isClientSide) {
                if (!this.spawnedByItem && !this.hasSpawnedRandomParticles) {
                    this.spawnRandomUpwardParticles();
                    this.hasSpawnedRandomParticles = true;
                }

                if ((Integer)this.entityData.get(ANIMATION_STATE) == 2) {
                    this.spawnIdleOpenParticles(currentTick);
                }
            }

            if (!this.level().isClientSide) {
                int stage = EvolutionManager.getStageForDimension(this.level());
                if (stage >= -2 && stage <= 2) {
                    this.kill();
                    return;
                }

                if (this.groundConversionTimer <= 0) {
                    var configurationData = this.getPersistentData().contains("parafactory_beckon_configuration") ? this.getPersistentData().getInt("parafactory_beckon_configuration") : 0;
                    if ((configurationData & 0b01) == 0) {
                        this.groundConversionTimer = 10;  // @changed(seanlb): stage II buff (20 -> 10)
                        this.convertGroundBlock();
                    }
                } else {
                    --this.groundConversionTimer;
                }

                // @changed(seanlb): we don't care about leaves.
//                if (this.leavesConversionTimer <= 0) {
//                    this.leavesConversionTimer = 10;
//                    this.convertLeavesAround();
//                } else {
//                    --this.leavesConversionTimer;
//                }

                if (this.attackCooldown > 0) {
                    --this.attackCooldown;
                }

                if (this.isAlive()) {
                    if (this.suffocationCooldown > 0) {
                        --this.suffocationCooldown;
                    }

                    BlockPos headPos = BlockPos.containing(this.getX(), this.getEyeY(), this.getZ());
                    if ((this.isInWall() || !this.level().getFluidState(headPos).is(Fluids.EMPTY) && !this.level().getBlockState(headPos).isAir()) && this.suffocationCooldown <= 0) {
                        this.suffocationCooldown = 20;
                        this.destroyBlocksAround(headPos);
                    }
                }

                if (this.hasTargets && this.attackCooldown <= 0) {
                    if (this.attackCount < 2) {
                        var configurationData = this.getPersistentData().contains("parafactory_beckon_configuration") ? this.getPersistentData().getInt("parafactory_beckon_configuration") : 0;
                        if ((configurationData & 0b10) == 0) {
                            this.spawnBiomass();
                            ++this.attackCount;
                        }
                    } else {
                        this.attackCount = 0;
                        this.attackCooldown = 300;
                    }
                } else if (!this.hasTargets) {
                    this.attackCount = 0;
                }
            }

            this.wasTargeting = this.hasTargets;
        }
    }


    @Shadow @Final private static final EntityDataAccessor<Integer> TICK_COUNT = null;
    @Shadow @Final private static final EntityDataAccessor<Integer> ANIMATION_STATE = null;
    @Shadow @Final private static final EntityDataAccessor<Boolean> IS_RISING = null;
    @Shadow private int groundConversionTimer = 0;
    @Shadow private int suffocationCooldown = 0;
    @Shadow private int attackCooldown = 0;
    @Shadow private int attackCount = 0;
    @Shadow private boolean hasTargets = false;
    @Shadow private boolean wasTargeting = false;
    @Shadow private int viralBombCooldown = 0;
    @Shadow private boolean spawnedByItem = false;
    @Shadow private boolean hasSpawnedRandomParticles = false;

    @Shadow private void handleRiseAnimation() { throw new AssertionError(); }
    @Shadow private boolean hasValidTargets() { throw new AssertionError(); }
    @Shadow private void updateAnimationState() { throw new AssertionError(); }
    @Shadow private void spawnIdleOpenParticles(int currentTick) { throw new AssertionError(); }
    @Shadow private void convertGroundBlock() { throw new AssertionError(); }
    @Shadow private void destroyBlocksAround(BlockPos center) { throw new AssertionError(); }
    @Shadow private void spawnBiomass() { throw new AssertionError(); }
    @Shadow private void spawnRandomUpwardParticles() { throw new AssertionError(); }
}
