package com.seanlb.parafactory.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.tdddd.epca.impl.effects.ModEffects;
import org.tdddd.epca.impl.entity.ModEntities;
import org.tdddd.epca.impl.entity.entity.infested.InfestedSkeleton;
import org.tdddd.epca.impl.entity.entity.infested.WalkingSkeletonHead;
import org.tdddd.epca.impl.particle.ModParticles;
import org.tdddd.epca.impl.sounds.ModSoundEvents;

import java.util.UUID;

@Mixin(value = InfestedSkeleton.class, remap = false)
public abstract class MixinInfestedSkeleton extends PathfinderMob {
    protected MixinInfestedSkeleton(EntityType<? extends PathfinderMob> p_21683_, Level p_21684_) { super(p_21683_, p_21684_); throw new AssertionError(); }

    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite
    public void tick() {
        // @changed: This mob is also calling .moveTo every fucking tick.
        //           How is this even possible???
        super.tick();
        if (!this.level().isClientSide && this.getShootAnimationTimer() > 0) {
            this.setShootAnimationTimer(this.getShootAnimationTimer() - 1);
        }

        if (!this.level().isClientSide) {
            this.entityData.set(DATA_TARGET_PITCH, this.getTargetPitchDeg());
        }

        if (this.isFakingDeath()) {
            super.tick();
            --this.fakeDeathTimer;
            if (this.fakeDeathTimer <= 0) {
                if (!this.level().isClientSide) {
                    this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSoundEvents.SMALL_EXPLOSION.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
                    Level var12 = this.level();
                    if (var12 instanceof ServerLevel) {
                        ServerLevel serverLevel = (ServerLevel)var12;
                        serverLevel.sendParticles((SimpleParticleType)ModParticles.COTH.get(), this.getX(), this.getY() + (double)0.5F, this.getZ(), 10, 0.3, 0.45, 0.3, (double)0.0F);
                        serverLevel.sendParticles((SimpleParticleType)ModParticles.SPLASHI.get(), this.getX(), this.getY() + (double)0.5F, this.getZ(), 7, 0.4, 0.3, 0.4, 0.2);
                        if (this.deathPosition != null) {
                            BlockPos deathPos = this.deathPosition;
                            long seed = this.random.nextLong();
                            InfestedSkeleton.Variant currentVariant = this.getVariant();
                            serverLevel.getServer().tell(new TickTask(serverLevel.getServer().getTickCount(), () -> {
                                spawnRemainsBlocksAt(serverLevel, deathPos, RandomSource.create(seed));
                                if (RandomSource.create(seed).nextFloat() < 0.5F) {
                                    WalkingSkeletonHead head = (WalkingSkeletonHead)((EntityType)ModEntities.WALKING_SKELETON_HEAD.get()).create(serverLevel);
                                    if (head != null) {
                                        head.setPos((double)deathPos.getX() + (double)0.5F, (double)deathPos.getY() + (double)0.5F, (double)deathPos.getZ() + (double)0.5F);
                                        head.setYRot(RandomSource.create(seed).nextFloat() * 360.0F);
                                        WalkingSkeletonHead.Variant targetVariant = org.tdddd.epca.impl.entity.entity.infested.WalkingSkeletonHead.Variant.valueOf(currentVariant.name());
                                        head.setVariant(targetVariant);
                                        serverLevel.addFreshEntity(head);
                                    }
                                }

                            }));
                            AreaEffectCloud cloud = new AreaEffectCloud(serverLevel, (double)deathPos.getX() + (double)0.5F, (double)deathPos.getY() + (double)0.5F, (double)deathPos.getZ() + (double)0.5F);
                            cloud.setRadius(1.5F);
                            cloud.setDuration(60);
                            cloud.setRadiusPerTick(0.0F);
                            cloud.setWaitTime(0);
                            cloud.addEffect(new MobEffectInstance((MobEffect)ModEffects.COTH.get(), 1200, 1, false, true));
                            cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 0, false, true));
                            serverLevel.addFreshEntity(cloud);
                        }
                    }
                }

                this.discard();
            }
        } else {
            if (!this.level().isClientSide && this.onGround() && this.isMoving()) {
                if (this.stepSoundDelay <= 0) {
                    this.playSound((SoundEvent)ModSoundEvents.INFESTED_SKELETON_STEP.get(), 1.0F, 1.0F);
                    this.stepSoundDelay = 20 + this.random.nextInt(11);
                } else {
                    --this.stepSoundDelay;
                }
            } else if (this.stepSoundDelay > 0) {
                --this.stepSoundDelay;
            }

            if (!this.level().isClientSide) {
                boolean isMoving = this.getDeltaMovement().horizontalDistanceSqr() > 0.001;
                boolean hasTarget = this.getTarget() != null;
                this.setRunning(isMoving && hasTarget);
                this.setWalking(isMoving && !hasTarget);
                if (isMoving && hasTarget) {
                    this.setWalking(false);
                } else if (isMoving && !hasTarget) {
                    this.setRunning(false);
                } else {
                    this.setRunning(false);
                    this.setWalking(false);
                }
            }

            if (!this.level().isClientSide) {
                LivingEntity target = this.getTarget();
                if (target != null && !this.isFakingDeath()) {
                    double distance = (double)this.distanceTo(target);
                    if (this.retreatCooldown > 0) {
                        --this.retreatCooldown;
                    }

                    if (distance < (double)0.0F && this.retreatCooldown <= 0) {
                        this.startRetreating(target);
                        this.retreatCooldown = 100;  // @changed: slowed down. Original is 5.
                    }

                    if (distance > (double)2.0F && !this.isRetreating) {
                        if (this.getNavigation().isDone() || !this.getNavigation().getTargetPos().closerThan(BlockPos.containing(target.position()), (double)1.0F)) {
                            if (this.tickCount % 100 == 0) this.getNavigation().moveTo(target, (double)1.0F);  // :Navigation  // @changed
                        }
                    } else if (distance <= (double)2.0F && !this.isRetreating && this.getNavigation().isInProgress()) {
                        this.getNavigation().stop();
                    }

                    if (this.isRetreating && target != null) {
                        this.updateRetreatMovement(target);  // :Navigation
                        if ((double)this.distanceTo(target) >= (double)0.0F) {  // @note: this is very strange. What is this condition, isn't it always true?
                            this.stopRetreating();
                        }
                    }
                } else if (this.isRetreating) {
                    this.stopRetreating();
                }
            }

            if (!this.level().isClientSide) {
                this.entityData.set(DATA_TARGET_PITCH, this.getTargetPitchDeg());
            }

            AttributeInstance movementAttribute = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (movementAttribute != null) {
                boolean hasTarget = this.getTarget() != null;
                movementAttribute.removeModifier(WANDER_SPEED_ID);
                if (this.isRetreating) {
                    movementAttribute.setBaseValue(this.baseSpeed * 0.9);
                } else if (hasTarget) {
                    movementAttribute.setBaseValue(this.chaseSpeed);
                } else {
                    movementAttribute.setBaseValue(this.baseSpeed);
                    movementAttribute.addTransientModifier(WANDER_SPEED_REDUCTION);
                }

                if (!this.level().isClientSide) {
                    double horizontalMovement = this.getDeltaMovement().horizontalDistance();
                    boolean isActuallyMoving = horizontalMovement > 0.01;
                    if (this.isRetreating) {
                        this.setWalking(true);
                        this.setRunning(false);
                    } else {
                        this.setRunning(isActuallyMoving && hasTarget);
                        this.setWalking(isActuallyMoving && !hasTarget);
                    }

                    if (this.isRunning()) {
                        this.setWalking(false);
                    }
                }
            }

            if (!this.level().isClientSide) {
                if (this.getTarget() == null && --this.ambientSoundTime <= 0) {
                    this.ambientSoundTime = this.random.nextInt(240, 320);
                    this.playAmbientSound();
                }

                this.updateFloating();
            }

        }
    }


    @Shadow @Final private static UUID WANDER_SPEED_ID;
    @Shadow @Final private static AttributeModifier WANDER_SPEED_REDUCTION;
    @Shadow private int ambientSoundTime;
    @Shadow private int stepSoundDelay;
    @Shadow private boolean isRetreating;
    @Shadow private int retreatCooldown;
    @Shadow @Final private static EntityDataAccessor<Float> DATA_TARGET_PITCH;
    @Shadow @Final private static EntityDataAccessor<Integer> DATA_SHOOT_ANIM_TIMER;
    @Shadow private int fakeDeathTimer;
    @Shadow private BlockPos deathPosition;
    @Shadow private double baseSpeed;
    @Shadow private double chaseSpeed;


    @Shadow public int getShootAnimationTimer() { return (Integer)this.entityData.get(DATA_SHOOT_ANIM_TIMER); }
    @Shadow private void setShootAnimationTimer(int timer) { throw new AssertionError(); }
    @Shadow public float getTargetPitchDeg() { throw new AssertionError(); }
    @Shadow public boolean isFakingDeath() { throw new AssertionError(); }
    @Shadow public InfestedSkeleton.Variant getVariant() { throw new AssertionError(); }
    @Shadow private static void spawnRemainsBlocksAt(ServerLevel level, BlockPos deathPos, RandomSource rand) { throw new AssertionError(); }
    @Shadow private boolean isMoving() { throw new AssertionError(); }
    @Shadow private void setRunning(boolean running) { throw new AssertionError(); }
    @Shadow private void setWalking(boolean walking) { throw new AssertionError(); }
    @Shadow private void startRetreating(LivingEntity target) { throw new AssertionError(); }
    @Shadow private void updateRetreatMovement(LivingEntity target) { throw new AssertionError(); }
    @Shadow private void stopRetreating() { throw new AssertionError(); }
    @Shadow public boolean isRunning() { throw new AssertionError(); }
    @Shadow private void updateFloating() { throw new AssertionError(); }
}