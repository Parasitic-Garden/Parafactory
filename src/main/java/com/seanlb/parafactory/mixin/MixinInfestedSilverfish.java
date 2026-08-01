package com.seanlb.parafactory.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.tdddd.epca.impl.overworld.registry.blocks.InfestedBlockInterface;
import org.tdddd.epca.impl.overworld.registry.entities.entity.infested.InfestedSilverfish;

@Mixin(value = InfestedSilverfish.class, remap = false)
public abstract class MixinInfestedSilverfish extends PathfinderMob {
    protected MixinInfestedSilverfish(EntityType<? extends PathfinderMob> p_21683_, Level p_21684_) { super(p_21683_, p_21684_); throw new AssertionError(); }

    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            if (this.getTarget() == null && --this.ambientSoundTime <= 0) {
                this.ambientSoundTime = this.random.nextInt(100, 160);
                this.playAmbientSound();
            }

            LivingEntity target = this.getTarget();
            BlockPos footPos = this.blockPosition();
            boolean inInfestedBlock = this.level().getBlockState(footPos).getBlock() instanceof InfestedBlockInterface;
            boolean shouldHaveNoGravity = false;
            if (target == null) {
                BlockState footState = this.level().getBlockState(footPos);
                BlockState belowState = this.level().getBlockState(footPos.below());
                shouldHaveNoGravity = footState.getBlock() instanceof InfestedBlockInterface || belowState.getBlock() instanceof InfestedBlockInterface;
            } else {
                double dy = target.getY() - this.getY();
                double horizontalDistSq = this.distanceToSqr(target.getX(), this.getY(), target.getZ());
                if (dy > (double)0.5F && inInfestedBlock) {
                    shouldHaveNoGravity = true;
                    Vec3 motion = this.getDeltaMovement();
                    if (motion.y < 0.2) {
                        this.setDeltaMovement(motion.x, Math.min(motion.y + 0.05, 0.2), motion.z);
                    }
                } else {
                    shouldHaveNoGravity = false;
                    if (Math.abs(dy) < (double)1.5F && horizontalDistSq < (double)4.0F) {
                        Vec3 motion = this.getDeltaMovement();
                        if (motion.y < (double)0.0F) {
                            this.setDeltaMovement(motion.x, (double)0.0F, motion.z);
                        }
                    }
                }

                if (this.navigation.isDone() && /*this.random.nextInt(20) == 0*/ this.tickCount % 100 == 0) {  // @changed
                    this.navigation.moveTo(target, (double)1.0F);  // :Navigation
                }
            }

            if (this.isNoGravity() != shouldHaveNoGravity) {
                this.setNoGravity(shouldHaveNoGravity);
                if (shouldHaveNoGravity && this.getDeltaMovement().y < (double)0.0F) {
                    this.setDeltaMovement(this.getDeltaMovement().multiply((double)1.0F, (double)0.0F, (double)1.0F));
                }
            }

            this.updateFloating();
        }

    }

    @Shadow private void updateFloating() { throw new AssertionError(); }
}
