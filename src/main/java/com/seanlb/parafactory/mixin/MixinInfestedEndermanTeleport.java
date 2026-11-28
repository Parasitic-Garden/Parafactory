package com.seanlb.parafactory.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tdddd.epca.impl.overworld.registry.entities.entity.infested.InfestedEnderman;
import org.tdddd.epca.impl.overworld.registry.entities.entity.infested.WalkingEndermanHead;

@Mixin(value = {
        InfestedEnderman.class,
        WalkingEndermanHead.class
})  // Intentional remap = true. See MixinCothEffect.
public abstract class MixinInfestedEndermanTeleport extends PathfinderMob {
    protected MixinInfestedEndermanTeleport(EntityType<? extends PathfinderMob> entityType, Level p_21684_) { super(entityType, p_21684_); throw new AssertionError(); }

    @Inject(method = "randomTeleport", at = @At("HEAD"), cancellable = true)
    public void parafactory$randomTeleport(double x, double y, double z, boolean particleEffects, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        EntityTeleportEvent event = new EntityTeleportEvent(this, x, y, z);
        if (MinecraftForge.EVENT_BUS.post(event)) callbackInfoReturnable.cancel();  // @note: seems like a true from EVENT_BUS.post means it is canceled.
    }
}
