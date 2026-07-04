package com.seanlb.parafactory.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.tdddd.epca.impl.effects.ModEffects;
import org.tdddd.epca.impl.entity.IParasite;
import org.tdddd.epca.impl.entity.entity.reshape.ReshapeYelloweye;

import java.util.List;

@Mixin(value = ReshapeYelloweye.class, remap = false)
public abstract class MixinReshapeYelloweye extends PathfinderMob {
    protected MixinReshapeYelloweye(EntityType<? extends PathfinderMob> p_21683_, Level p_21684_) { super(p_21683_, p_21684_); throw new AssertionError(); }

    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite
    public void tick() {
        // @changed: Most of the things here are changed.
        //           The motivation is that this mob will take up a lot of tick time purely for pathfinding, so we need to optimize for speed.
        //           But since we're cleaning this up, we might as well change the logic around a bit for cleaner code.
        super.tick();
        if (this.blockBreakTimer > 0) {
            --this.blockBreakTimer;
        }

        if (!this.isExploding() && this.blockBreakTimer <= 0) {
            this.handleBlockBreaking();
        }

        if (!this.blocksToDestroy.isEmpty() && this.blockBreakTimer <= 0 && !this.isExploding()) {
            this.destroyNextBlock();
        }

        if (this.level().isClientSide) {
            if ((Boolean)this.entityData.get(DATA_IS_BOOMING)) {
                if (this.clientBoomTimer <= 0) {
                    this.clientBoomTimer = 20;
                }

                if (this.clientBoomTimer > 0) {
                    --this.clientBoomTimer;
                }
            } else {
                this.clientBoomTimer = 0;
            }
        }

        if (this.isExploding()) {
            --this.explosionTimer;
            if (this.explosionTimer <= 0) {
                if (!this.level().isClientSide) {
                    this.executeExplosionEffects();
                }

                this.discard();
            }

        } else if (this.boomAnimationTimer > 0) {
            --this.boomAnimationTimer;
            LivingEntity target = this.getTarget();
            if (target != null && target.isAlive() && !this.level().isClientSide) {
                this.getNavigation().moveTo(target, 1.2);
            }

            if (this.boomAnimationTimer <= 0) {
                this.entityData.set(DATA_IS_BOOMING, false);
                if (!this.level().isClientSide) {
                    this.triggerExplosionDeath((DamageSource)null);
                }
            }

        } else {
            if (!this.level().isClientSide) {
                if (this.touchCooldown > 0) {
                    --this.touchCooldown;
                }

                if (this.touchCooldown == 0) {
                    AABB bottomBox = this.getBoundingBox().contract(0.2, (double)0.0F, 0.2).move((double)0.0F, -0.2, (double)0.0F);
                    List<LivingEntity> entities = this.level().getEntitiesOfClass(LivingEntity.class, bottomBox, (ex) -> ex != this && !IParasite.isParasiteByTagOrInterface(ex) && ex.isAlive());
                    if (!entities.isEmpty()) {
                        for(LivingEntity e : entities) {
                            e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60, 0));
                            e.addEffect(new MobEffectInstance((MobEffect) ModEffects.CORROSIVE.get(), 60, 0));
                        }

                        this.touchCooldown = 10;
                    }
                }

                if (this.shootCooldown > 0) {
                    --this.shootCooldown;
                }

                if (this.shootDelayTimer > 0) {
                    --this.shootDelayTimer;
                    if (this.shootDelayTimer == 0) {
                        LivingEntity target = this.getTarget();
                        if (target != null && target.isAlive() && target.getY() <= this.getY() + (double)0.5F) {
                            this.shootAcidBullet(target);
                        }
                    }
                }

                if (this.gassingCooldown > 0) {
                    --this.gassingCooldown;
                }

                if (!this.isExploding() && this.boomAnimationTimer == 0 && !this.isGassing() && this.gassingCooldown == 0) {
                    LivingEntity target = this.getTarget();
                    if (target != null && target.isAlive()) {
                        double dx = target.getX() - this.getX();
                        double dz = target.getZ() - this.getZ();
                        double distXZ = Math.sqrt(dx * dx + dz * dz);
                        boolean farHorizontal = distXZ >= (double)24.0F;
                        boolean targetAbove = target.getY() > this.getY();
                        if (farHorizontal || targetAbove) {
                            this.startGassing();
                        }
                    }
                }

                if (this.isGassing()) {
                    if (this.gassingTimer > 0) {
                        --this.gassingTimer;
                        this.entityData.set(DATA_GASSING_TIMER, this.gassingTimer);
                        if (!this.hasGassingPush && this.gassingTimer <= 20) {
                            this.applyGassingPush();
                            this.hasGassingPush = true;
                        }

                        Level distance = this.level();
                        if (distance instanceof ServerLevel) {
                            ServerLevel serverLevel = (ServerLevel)distance;
                            if (this.gassingTimer == 20) {
                                this.spawnGassingParticleLine(serverLevel);
                            } else if (this.gassingTimer < 20 && (30 - this.gassingTimer) % 2 == 0) {
                                this.spawnSingleGassingParticle(serverLevel);
                            }
                        }

                        this.applyGassingAreaEffect();
                        if (this.gassingTimer <= 0) {
                            this.stopGassing();
                        }
                    } else {
                        this.stopGassing();
                    }
                }

                this.enforceMaxHeight();
                if (this.isInWater()) {
                    Vec3 mot = this.getDeltaMovement();
                    this.setDeltaMovement(mot.x * (double)0.75F, mot.y, mot.z * (double)0.75F);
                }

                LivingEntity target = this.getTarget();
                if (target != null && target.isAlive()) {
                    double distance = (double)this.distanceTo(target);
                    boolean canShoot = this.shootCooldown == 0 && this.shootDelayTimer == 0 && target.getY() <= this.getY() + (double)0.5F;
                    if (canShoot) {
                        this.entityData.set(DATA_SHOOT_ANIM_TIMER, 10);
                        this.shootDelayTimer = 5;
                        this.shootCooldown = 120;
                    }

                    if (this.retreatCooldown > 0) {
                        --this.retreatCooldown;
                    }

                    double currentSafeDistance = (double)18.0F;
                    boolean isBelow = this.getY() < target.getY();
                    boolean yClose = this.getY() + (double)this.getBbHeight() >= target.getY() - (double)1.0F;
                    if (isBelow && !yClose) {
                        double targetSize = (double)target.getBbWidth();
                        double dynamicDist = Math.max(targetSize * (double)2.0F, (double)3.0F);
                        currentSafeDistance = dynamicDist;
                    }

                    if (distance < currentSafeDistance) {
                        if (this.retreatCooldown <= 0) {
                            this.startRetreating(target);
                            this.retreatCooldown = 5;
                        }

                        if (this.isRetreating) {
                            this.updateRetreatMovement();
                        }
                    } else {
                        if (this.isRetreating && distance >= currentSafeDistance + (double)3.0F) {
                            this.stopRetreating();
                        }

                        if (!this.isRetreating) {
                            double targetY = target.getY() + (double)7.0F;
                            double maxAllowed = this.getFloorY() + (double)48.0F;
                            if (targetY > maxAllowed) {
                                targetY = maxAllowed - (double)1.0F;
                            }

                            if (distance > (double)10.0F) {
                                this.getNavigation().moveTo(target.getX(), targetY, target.getZ(), (double)1.0F);
                            } else {
                                this.getNavigation().moveTo(target, (double)1.0F);
                            }
                        }
                    }
                }
            }

            if (this.level().isClientSide) {
                int anim = (Integer)this.entityData.get(DATA_SHOOT_ANIM_TIMER);
                if (anim > 0) {
                    this.entityData.set(DATA_SHOOT_ANIM_TIMER, anim - 1);
                }
            }

        }
    }

    @Shadow @Final private static EntityDataAccessor<Boolean> DATA_IS_BOOMING;
    @Shadow @Final public static EntityDataAccessor<Integer> DATA_SHOOT_ANIM_TIMER;
    @Shadow @Final public static EntityDataAccessor<Integer> DATA_GASSING_TIMER;
    @Shadow private int explosionTimer;
    @Shadow private int boomAnimationTimer;
    @Shadow private int shootCooldown;
    @Shadow private int shootDelayTimer;
    @Shadow private boolean isRetreating;
    @Shadow private int retreatCooldown;
    @Shadow private int touchCooldown;
    @Shadow private int gassingTimer;
    @Shadow private int gassingCooldown;
    @Shadow private boolean hasGassingPush;
    @Shadow private List<BlockPos> blocksToDestroy;
    @Shadow private int blockBreakTimer;
    @Shadow private int clientBoomTimer;

    @Shadow public boolean isExploding() { throw new AssertionError(); }
    @Shadow private void handleBlockBreaking() { throw new AssertionError(); }
    @Shadow private void destroyNextBlock() { throw new AssertionError(); }
    @Shadow private void executeExplosionEffects() { throw new AssertionError(); }
    @Shadow private void triggerExplosionDeath(DamageSource source) { throw new AssertionError(); }
    @Shadow private void shootAcidBullet(LivingEntity target) { throw new AssertionError(); }
    @Shadow public boolean isGassing() { throw new AssertionError(); }
    @Shadow private void startGassing() { throw new AssertionError(); }
    @Shadow private void stopGassing() { throw new AssertionError(); }
    @Shadow private void applyGassingPush() { throw new AssertionError(); }
    @Shadow private void startRetreating(LivingEntity target) { throw new AssertionError(); }
    @Shadow private void stopRetreating() { throw new AssertionError(); }
    @Shadow private void spawnGassingParticleLine(ServerLevel level) { throw new AssertionError(); }
    @Shadow private void spawnSingleGassingParticle(ServerLevel level) { throw new AssertionError(); }
    @Shadow private double getFloorY() { throw new AssertionError(); }
    @Shadow private void applyGassingAreaEffect() { throw new AssertionError(); }
    @Shadow private void updateRetreatMovement() { throw new AssertionError(); }
    @Shadow private void enforceMaxHeight() { throw new AssertionError(); }
}
