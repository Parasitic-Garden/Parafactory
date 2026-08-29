package com.seanlb.parafactory.mixin;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tdddd.epca.impl.overworld.registry.entities.IParasite;

import javax.annotation.Nullable;

// Code is partially stolen from EPCA riding addon.
// Since we are only riding parasites that can fly, the method has been sheared down to only the necessary parts.
@Mixin(value = LivingEntity.class)
public abstract class MixinParasiteTravel extends Entity {
    protected MixinParasiteTravel(EntityType<? extends LivingEntity> p_20966_, Level p_20967_) { super(p_20966_, p_20967_); throw new AssertionError(); }

    @Unique public Vec3 parafactory$previousParasiteMovement;

    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void onTravel(Vec3 travelVector, CallbackInfo callbackInfo) {
        if (this.level().isClientSide()) return;
        if (!(this instanceof IParasite)) return;

        for (var passenger : this.getPassengers()) {
            if (!(passenger instanceof Player player)) continue;

            this.setYRot(player.getYRot()); this.setXRot(player.getXRot() * 0.5F); this.yRotO = this.getYRot(); this.xRotO = this.getXRot();  // For visuals.

            var movementSpeedAttribute = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (movementSpeedAttribute == null) return;  // Since we cannot get the speed, there is no need to try another passenger.
            var speed = movementSpeedAttribute.getValue();



            var forward = player.zza; var strafe = player.xxa;

            var forwardDirectionUnit = player.getViewVector(1.0F);
            var strafeDirectionUnit = forwardDirectionUnit.yRot((float)(Math.PI / 2));

            var parasiteMovement = forwardDirectionUnit.scale(forward).add(strafeDirectionUnit.scale(strafe));
            if (parasiteMovement.lengthSqr() > 0.0) parasiteMovement = parasiteMovement.normalize().scale(speed);

            if (this.parafactory$previousParasiteMovement == null) this.parafactory$previousParasiteMovement = Vec3.ZERO;  // Apparently I cannot initialize the field using the normal way.
            parasiteMovement = parasiteMovement.lerp(this.parafactory$previousParasiteMovement, 0.75);
            this.setDeltaMovement(parasiteMovement);
            this.move(MoverType.SELF, parasiteMovement);
            this.parafactory$previousParasiteMovement = parasiteMovement;

            callbackInfo.cancel(); return;
        }
    }

    @Shadow @Nullable public abstract AttributeInstance getAttribute(Attribute p_21052_);
}
