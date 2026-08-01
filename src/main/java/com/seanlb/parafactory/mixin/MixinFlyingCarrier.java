package com.seanlb.parafactory.mixin;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.tdddd.epca.impl.overworld.registry.ModEntities;
import org.tdddd.epca.impl.overworld.registry.ModParticles;
import org.tdddd.epca.impl.overworld.registry.entities.IParasite;
import org.tdddd.epca.impl.overworld.registry.entities.entity.onesent.FlyingCarrier;

import java.util.List;

@Mixin(value = FlyingCarrier.class, remap = false)
public abstract class MixinFlyingCarrier extends PathfinderMob {
    protected MixinFlyingCarrier(EntityType<? extends PathfinderMob> p_21683_, Level p_21684_) { super(p_21683_, p_21684_); throw new AssertionError(); }

    // @copypasta: from MixinReshapeYellowEye
    /**
     * @author seanlb
     * @reason bad code
     */
    // @changed: This mob will take up a lot of tick time purely for pathfinding, so we need to optimize for speed.
    //           Currently, we are doing a very hacky fix to only find a path every 5 seconds. May need to do a different logic.
    @Overwrite
    public void tick() {
        super.tick();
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

            if (this.clientSpawnTimer > 0) {
                --this.clientSpawnTimer;
            }

            if (this.particleTimer <= 0) {
                this.particleTimer = 4;
                int count = 1 + this.random.nextInt(4);

                for(int i = 0; i < count; ++i) {
                    double x = this.getX() + (this.random.nextDouble() - (double)0.5F) * (double)this.getBbWidth();
                    double y = this.getY();
                    double z = this.getZ() + (this.random.nextDouble() - (double)0.5F) * (double)this.getBbWidth();
                    this.level().addParticle((ParticleOptions) ModParticles.BIOMASS.get(), x, y, z, (double)0.0F, (double)-0.25F, (double)0.0F);
                }
            } else {
                --this.particleTimer;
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
        } else {
            if (this.boomAnimationTimer > 0) {
                --this.boomAnimationTimer;
                LivingEntity target = this.getTarget();
                if (target != null && target.isAlive() && !this.level().isClientSide) {
                    if (this.tickCount % 100 == 0) this.getNavigation().moveTo(target, 1.2);  // :Navigation  // @changed
                }

                if (this.boomAnimationTimer <= 0) {
                    this.entityData.set(DATA_IS_BOOMING, false);
                    if (!this.level().isClientSide) {
                        this.triggerExplosionDeath((DamageSource)null);
                    }
                }
            }

            if (!this.level().isClientSide) {
                LivingEntity target = this.getTarget();
                if ((target == null || !target.isAlive()) && this.boomAnimationTimer == 0 && !this.isExploding()) {
                    this.isBoomTriggered = false;
                    this.entityData.set(DATA_IS_BOOMING, false);
                }

                if (target != null && target.isAlive() && !this.isBoomTriggered && this.boomAnimationTimer == 0) {
                    double distance = (double)this.distanceTo(target);
                    boolean healthLow = this.getHealth() / this.getMaxHealth() < 0.25F;
                    boolean tooClose = distance <= (double)5.0F;
                    if (healthLow || tooClose) {
                        this.isBoomTriggered = true;
                        this.boomAnimationTimer = 20;
                        this.entityData.set(DATA_IS_BOOMING, true);
                        this.getNavigation().moveTo(target, 1.2);  // :Navigation
                    }
                }

                if (this.boomAnimationTimer == 0 && !this.isExploding()) {
                    if (this.dodgeCooldown > 0) {
                        --this.dodgeCooldown;
                    } else {
                        this.dodgeCooldown = 5;
                        List<Projectile> projectiles = this.level().getEntitiesOfClass(Projectile.class, this.getBoundingBox().inflate((double)16.0F), (projx) -> {
                            if (projx.isAlive() && !(projx.getDeltaMovement().lengthSqr() < 0.001)) {
                                Entity owner = projx.getOwner();
                                if (IParasite.isParasiteNoLivingByTagOrInterface(owner)) {
                                    return false;
                                } else {
                                    Vec3 toSelf = this.position().subtract(projx.position());
                                    Vec3 motion = projx.getDeltaMovement();
                                    if (toSelf.dot(motion) <= (double)0.0F) {
                                        return false;
                                    } else {
                                        double distance = toSelf.length();
                                        if (distance > (double)16.0F) {
                                            return false;
                                        } else {
                                            double relativeSpeed = motion.length() - this.getDeltaMovement().dot(motion.normalize());
                                            double timeToHit = distance / Math.max(relativeSpeed, 0.1);
                                            return timeToHit < (double)5.0F;
                                        }
                                    }
                                }
                            } else {
                                return false;
                            }
                        });
                        if (projectiles.isEmpty()) {
                            this.isDodging = false;
                        } else {
                            Vec3 dodgeDir = Vec3.ZERO;

                            for(Projectile proj : projectiles) {
                                Vec3 away = this.position().subtract(proj.position()).normalize();
                                dodgeDir = dodgeDir.add(away);
                            }

                            dodgeDir = dodgeDir.normalize();
                            Vec3 dodgeTarget = this.position().add(dodgeDir.scale((double)10.0F));
                            if (this.tickCount % 100 == 0) this.getNavigation().moveTo(dodgeTarget.x, dodgeTarget.y, dodgeTarget.z, (double)1.5F);  // :Navigation  // @changed
                            this.isDodging = true;
                        }
                    }
                } else {
                    this.isDodging = false;
                }

                if (!this.isDodging && this.boomAnimationTimer == 0 && !this.isExploding()) {
                    if (target != null && target.isAlive()) {
                        double distance = (double)this.distanceTo(target);
                        if (this.retreatCooldown > 0) {
                            --this.retreatCooldown;
                        }

                        if (distance < (double)8.0F) {
                            if (this.retreatCooldown <= 0) {
                                this.startRetreating(target);
                                this.retreatCooldown = 5;
                            }

                            if (this.isRetreating) {
                                this.updateRetreatMovement();
                            }

                            if (this.gnatSpawnTimer > 0) {
                                --this.gnatSpawnTimer;
                            }
                        } else {
                            if (this.isRetreating && distance >= (double)11.0F) {
                                this.stopRetreating();  // :Navigation
                            }

                            if (!this.isRetreating) {
                                if (distance > (double)10.0F) {
                                    Vec3 targetPos = new Vec3(this.getX(), target.getY() + (double)5.0F, this.getZ());
                                    if (this.tickCount % 100 == 0) this.getNavigation().moveTo(targetPos.x, targetPos.y, targetPos.z, (double)1.0F);  // :Navigation  // @changed
                                    if (this.gnatSpawnTimer <= 0) {
                                        int gnatCount = 1 + this.random.nextInt(2);

                                        for(int i = 0; i < gnatCount; ++i) {
                                            EntityType<?> gnatType = (EntityType) ModEntities.MOZZIE.get();
                                            Entity gnat = gnatType.create(this.level());
                                            if (gnat != null) {
                                                gnat.setPos(this.getX(), this.getY(), this.getZ());
                                                this.level().addFreshEntity(gnat);
                                            }
                                        }

                                        this.gnatSpawnTimer = 240;
                                    } else {
                                        --this.gnatSpawnTimer;
                                    }
                                } else {
                                    this.getNavigation().moveTo(target, (double)1.0F);  // :Navigation
                                }
                            }
                        }
                    } else {
                        this.stopRetreating();
                    }
                }
            }

        }
    }

    @Shadow @Final private static EntityDataAccessor<Boolean> DATA_IS_BOOMING;
    @Shadow private int explosionTimer;
    @Shadow private int boomAnimationTimer;
    @Shadow private boolean isBoomTriggered;
    @Shadow private int clientBoomTimer;
    @Shadow private int clientSpawnTimer;
    @Shadow private int gnatSpawnTimer;
    @Shadow private int particleTimer;
    @Shadow private int dodgeCooldown;
    @Shadow private boolean isDodging;
    @Shadow private boolean isRetreating;
    @Shadow private int retreatCooldown;

    @Shadow public boolean isExploding() { throw new AssertionError(); }
    @Shadow private void executeExplosionEffects() { throw new AssertionError(); }
    @Shadow private void triggerExplosionDeath(DamageSource source) { throw new AssertionError(); }
    @Shadow private void startRetreating(LivingEntity target) { throw new AssertionError(); }
    @Shadow private void stopRetreating() { throw new AssertionError(); }
    @Shadow private void updateRetreatMovement() { throw new AssertionError(); }
}
