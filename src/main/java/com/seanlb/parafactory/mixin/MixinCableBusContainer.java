package com.seanlb.parafactory.mixin;

import appeng.parts.CableBusContainer;
import com.seanlb.parafactory.Parafactory;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CableBusContainer.class, remap = false)
public abstract class MixinCableBusContainer {
    @Shadow
    public abstract BlockEntity getBlockEntity();

    @Inject(method = "getCollisionShape", at = @At("HEAD"), cancellable = true)
    public void parafactory$getCollisionShape(CollisionContext context, CallbackInfoReturnable<VoxelShape> callbackInfoReturnable) {
        if (this.getBlockEntity().getLevel() == null) {
            Parafactory.LOGGER.warn("""
                    We have successfully prevented a game crash.
                    \t\t-> null pointer dereference encountered when The Bumblezone is trying to carveAtBlock [{}].
                    \t\t-> The Bumblezone wants to know the collision box of AE2 components before this.level() is ready, but AE2 components need this.level() to be non-null so it knows its size.""", this.getBlockEntity().toString());
            callbackInfoReturnable.setReturnValue(Shapes.block());
        }
    }
}
