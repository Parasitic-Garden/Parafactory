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
import org.tdddd.epca.impl.overworld.data.EntityKillCountManager;
import org.tdddd.epca.impl.overworld.data.EvolutionManager;
import org.tdddd.epca.impl.overworld.registry.blocks.BlockConversionManager;
import org.tdddd.epca.impl.overworld.registry.blocks.InfestedBlockInterface;
import org.tdddd.epca.impl.overworld.registry.entities.entity.link.StageIIBeckon;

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

                // @copypasta: from MixinStageIBeckon

                // @update(0.3.5j): We are completely removing the beckon core from the game.
                //                  It both causes lag and has nothing good to do with the modpack. The spawn eggs are cheap as fuck.

                // @update(0.3.5j): Changelog description of this curious piece of code:
                //
                //     Beckon Stage I can accumulate 3 biomass points within 15 seconds, while Beckon Stage II does so in 7 seconds.
                //     Summoning a Small Biomass requires 1 biomass point, and summoning a Medium Biomass requires 3 biomass points.
                //     The maximum biomass capacity for Beckon Stage I is 64, and for Beckon Stage II is 128.
                //
                //     When the biomass points of Beckon Stage I and II are full and there is a target to attack, they will enter Overload Mode.
                //     In Overload Mode, the cooldown for summoning biomass is reduced to 3 seconds.
                //     Overload Mode lasts for 5 summoning cycles, after which the normal summoning cooldown resumes.
                //
                // However, wtf is this piece of shit???
                // Any competent programmer should not come up with this thing.
                if ((configurationData & 0b10) == 0) {  // @changed: we are adding this player beckon configuration check.
                    if (this.hasTargets && this.attackCooldown <= 0) {
                        if (this.attackCount < 2) {
                            this.spawnBiomass();
                            ++this.attackCount;
                        } else {
                            this.attackCount = 0;
                            int currentKills = EntityKillCountManager.getCurrentKillCount(this);
                            boolean isFull = currentKills >= 128;
                            if (isFull && this.fastAttackCounter < 10) {
                                this.attackCooldown = 60;
                                ++this.fastAttackCounter;
                            } else {
                                this.attackCooldown = 300;
                                if (!isFull) {
                                    this.fastAttackCounter = 0;
                                }
                            }
                        }
                    } else if (!this.hasTargets) {
                        this.attackCount = 0;
                    }
                }

                // @update(0.3.5j): This is now a thing.
                //                  The original call is outside the .isClientSide check, that means it happens both on client side and server side,
                //                  which is so hilarious given that this mod is already a giant pile of inconsistent mess.
                //
                //                  I'm putting the call inside the check because it's so obvious that the original author made a mistake.
                if (--this.autoGrowthTimer <= 0) {
                    this.autoGrowthTimer = 300;
                    int current = EntityKillCountManager.getCurrentKillCount(this);
                    if (current < 128) {
                        int newKills = Math.min(current + 7, 128);
                        EntityKillCountManager.setKillCount(this, newKills);
                    }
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
    private void convertOneBlockByContact() {  // See MixinStageIBeckon comment.
        Level var2 = this.level();
        if (var2 instanceof ServerLevel serverLevel) {
            BlockPos var17 = this.blockPosition();
            byte radius = 32;  // @changed: radius buff.
            RandomSource random = this.random;
            byte attempts = 20;

            // @copypasta: from MixinStageIBeckon::convertOneBlockByContact.
            for(int i = 0; i < 6; ++i) {
                int dx = random.nextInt(5) - 2;
                int dy = random.nextInt(5) - 2;
                int dz = random.nextInt(5) - 2;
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
                        boolean converted = this.conversionManager.convertBlockUsingStageIIConfig(serverLevel, targetPos, serverLevel.getBlockState(targetPos));
                        if (converted) {
                            this.conversionManager.convertPlantsInRangeForStageI(serverLevel, targetPos);
                        }
                    }
                }
            }

        }
//        if (!(this.level() instanceof ServerLevel serverLevel)) return;
//
//        var convertedBlockPosition = this.blockPosition().below();
//        var isTowardsXPositive = this.random.nextBoolean();
//        var isTowardsYPositive = this.random.nextBoolean();
//        var isTowardsZPositive = this.random.nextBoolean();
//        for (int i = 0; i < 32; i++) {
//            convertedBlockPosition = convertedBlockPosition.offset(
//                    new Vec3i(
//                            isTowardsXPositive ? random.nextInt(0, 3) : random.nextInt(-2, 1),
//                            isTowardsYPositive ? random.nextInt(0, 3) : random.nextInt(-2, 1),
//                            isTowardsZPositive ? random.nextInt(0, 3) : random.nextInt(-2, 1)));
//            var currentTargetedBlockState = serverLevel.getBlockState(convertedBlockPosition);
//            if (!(currentTargetedBlockState.getBlock() instanceof InfestedBlockInterface)) {
//                if (this.conversionManager.convertBlockUsingStageIIConfig(serverLevel, convertedBlockPosition, currentTargetedBlockState))
//                    this.conversionManager.convertPlantsInRangeForStageII(serverLevel, convertedBlockPosition);
//                break;
//            }
//        }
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
    @Shadow private int autoGrowthTimer;
    @Shadow private int fastAttackCounter;

    @Shadow private void handleRiseAnimation() { throw new AssertionError(); }
    @Shadow private boolean hasValidTargets() { throw new AssertionError(); }
    @Shadow private void updateAnimationState() { throw new AssertionError(); }
    @Shadow private void spawnIdleOpenParticles(int currentTick) { throw new AssertionError(); }
    @Shadow private void convertGroundBlock() { throw new AssertionError(); }
    @Shadow private void destroyBlocksAround(BlockPos center) { throw new AssertionError(); }
    @Shadow private void spawnBiomass() { throw new AssertionError(); }
    @Shadow private void spawnRandomUpwardParticles() { throw new AssertionError(); }
}
