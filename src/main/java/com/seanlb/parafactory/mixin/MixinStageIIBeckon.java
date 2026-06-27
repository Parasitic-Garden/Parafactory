package com.seanlb.parafactory.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.tdddd.epca.impl.blocks.BlockConversionManager;
import org.tdddd.epca.impl.blocks.InfestedBlockInterface;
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
        int currentTick = this.entityData.get(TICK_COUNT);
        this.entityData.set(TICK_COUNT, currentTick + 1);
        if (this.entityData.get(IS_RISING)) {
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

                if (this.entityData.get(ANIMATION_STATE) == 2) {
                    this.spawnIdleOpenParticles(currentTick);
                }
            }

            if (!this.level().isClientSide) {
                int stage = EvolutionManager.getStageForDimension(this.level());
                if (stage >= -2 && stage <= 2) {
                    this.kill();
                    return;
                }

                var configurationData = this.getPersistentData().contains("parafactory_beckon_configuration") ? this.getPersistentData().getInt("parafactory_beckon_configuration") : 0;
                if ((configurationData & 0b01) == 0) {
                    if (this.groundConversionTimer <= 0) {
                        this.groundConversionTimer = 20;
                        this.convertGroundBlock();
                    } else {
                        --this.groundConversionTimer;
                    }

                    // @copypasta: MixinStageIBeckon.class
                    // @update(0.3.5h): In previous versions, infested block spread is handled in a more OOP approach; where infested blocks try to spread.
                    // However, the dev decided to make this process more "functional" because now it's the beckon that handles the block spread.
                    // Note that this might tank performance because it is trying to perform 20 rolls every single tick.
                    this.convertOneBlockByContact();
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

    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite
    private void convertOneBlockByContact() {
        Level var2 = this.level();
        if (var2 instanceof ServerLevel serverLevel) {
            BlockPos var17 = this.blockPosition();
            byte radius = 32;  // @changed: radius buff.
            RandomSource random = this.random;
            byte attempts = 20;

            for(int i = 0; i < attempts; ++i) {
                int dx = random.nextInt(2 * radius + 1) - radius;
                int dy = random.nextInt(2 * radius + 1) - radius;
                int dz = random.nextInt(2 * radius + 1) - radius;
                BlockPos targetPos = var17.offset(dx, dy, dz);
                if (!(serverLevel.getBlockState(targetPos).getBlock() instanceof InfestedBlockInterface)) {
                    boolean hasInfestedNeighbor = false;

                    for(Direction dir : Direction.values()) {
                        BlockPos neighbor = targetPos.relative(dir);
                        if (serverLevel.getBlockState(neighbor).getBlock() instanceof InfestedBlockInterface) {
                            hasInfestedNeighbor = true;
                            break;
                        }
                    }

                    if (hasInfestedNeighbor) {
                        boolean converted = this.conversionManager.convertBlockUsingStageIConfig(serverLevel, targetPos, serverLevel.getBlockState(targetPos));
                        if (converted) {
                            this.conversionManager.convertPlantsInRangeForStageI(serverLevel, targetPos);
                        }
                    }
                }
            }

        }
    }


    @Shadow @Final private static EntityDataAccessor<Integer> TICK_COUNT;
    @Shadow @Final private static EntityDataAccessor<Integer> ANIMATION_STATE;
    @Shadow @Final private static EntityDataAccessor<Boolean> IS_RISING;
    @Shadow @Final private BlockConversionManager conversionManager;
    @Shadow private int groundConversionTimer;
    @Shadow private int suffocationCooldown;
    @Shadow private int attackCooldown;
    @Shadow private int attackCount;
    @Shadow private boolean hasTargets;
    @Shadow private boolean wasTargeting;
    @Shadow private int viralBombCooldown;
    @Shadow private boolean spawnedByItem;
    @Shadow private boolean hasSpawnedRandomParticles;

    @Shadow private void handleRiseAnimation() { throw new AssertionError(); }
    @Shadow private boolean hasValidTargets() { throw new AssertionError(); }
    @Shadow private void updateAnimationState() { throw new AssertionError(); }
    @Shadow private void spawnIdleOpenParticles(int currentTick) { throw new AssertionError(); }
    @Shadow private void convertGroundBlock() { throw new AssertionError(); }
    @Shadow private void destroyBlocksAround(BlockPos center) { throw new AssertionError(); }
    @Shadow private void spawnBiomass() { throw new AssertionError(); }
    @Shadow private void spawnRandomUpwardParticles() { throw new AssertionError(); }
}
