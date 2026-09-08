package com.seanlb.parafactory.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tdddd.epca.impl.overworld.registry.entities.entity.base.AbstractEpcaEntity;
import org.tdddd.epca.impl.overworld.registry.entities.entity.infested.*;
import org.tdddd.epca.impl.overworld.registry.entities.entity.onesent.*;
import org.tdddd.epca.impl.overworld.registry.entities.entity.poverty.*;

// For some reason, epca devs decided that parasites cannot ride a boat or a minecart. But we don't want that!
// They should enjoy the rides just like players do.
// We don't want them to wander everywhere when we need to trade with them.

// We have to do this massive array of mixin because the two overridden Entity::startRiding and Entity::canRide functions
// are literally copy-pasted within each parasite entity class, even though there is a AbstractEpcaEntity class that is
// supposed to be the common parent class of all parasites.
//
// This is very stupid and is made even worse by the fact that some classes are indeed derived from AbstractEpcaEntity class.
// WTF???
@Mixin(value = {
        AbstractEpcaEntity.class,

        InfestedBat.class,
        InfestedChicken.class,
        InfestedCow.class,
        InfestedDrowned.class,
        InfestedEnderman.class,
        InfestedEndermite.class,
        InfestedFox.class,
        InfestedHusk.class,
        InfestedPig.class,
        InfestedPillager.class,
//        InfestedPlayer.class,       // neither contains the copy-paste code nor a derived class of AbstractEpcaEntity
//        InfestedPumpkinHead.class,  // neither contains the copy-paste code nor a derived class of AbstractEpcaEntity
        InfestedSheep.class,
        InfestedSilverfish.class,
//        InfestedSkeleton.class,     // is a derived class of AbstractEpcaEntity
        InfestedSlimeSize0.class,
        InfestedSlimeSize1.class,
        InfestedSlimeSize3.class,
        InfestedVillager.class,
        InfestedVindicator.class,
        InfestedWolf.class,
//        InfestedZombie.class,       // is a derived class of AbstractEpcaEntity
        InfestedZombieVillager.class,
        WalkingChickenHead.class,
        WalkingCowHead.class,
        WalkingDrownedHead.class,
        WalkingEndermanHead.class,
        WalkingFoxHead.class,
        WalkingHuskHead.class,
        WalkingPigHead.class,
        WalkingPillagerHead.class,
        WalkingSheepHead.class,
        WalkingSkeletonHead.class,
        WalkingVillagerHead.class,
        WalkingVindicatorHead.class,
        WalkingWolfHead.class,
//        WalkingZombieHead.class,    // is a derived class of AbstractEpcaEntity
        WalkingZombieVillagerHead.class,
//        Curbug.class,               // is a derived class of AbstractEpcaEntity
        Fins.class,
        FlyingCarrier.class,
        LightCarrier.class,
        Mozzie.class,
        Ripper.class,
        LargeIncompleteForm.class,
        MediumIncompleteForm.class,
        SmallIncompleteForm.class,
//        LivingFleshSize0.class,     // neither contains the copy-paste code nor a derived class of AbstractEpcaEntity
//        LivingFleshSize1.class,     // neither contains the copy-paste code nor a derived class of AbstractEpcaEntity
//        LivingFleshSize2.class,     // neither contains the copy-paste code nor a derived class of AbstractEpcaEntity
//        LivingFleshSize3.class,     // neither contains the copy-paste code nor a derived class of AbstractEpcaEntity
//        LivingFleshSize4.class,     // neither contains the copy-paste code nor a derived class of AbstractEpcaEntity
})  // Intentional remap = true. See MixinCothEffect.
public abstract class MixinParasiteRiding extends Entity {
    public MixinParasiteRiding(EntityType<?> p_19870_, Level p_19871_) { super(p_19870_, p_19871_); throw new AssertionError(); }

    @Inject(method = "startRiding", at = @At("HEAD"), cancellable = true)
    public void parafactory$startRiding(Entity vehicle, boolean force, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue(super.startRiding(vehicle, force));
    }

    @Inject(method = "canRide", at = @At("HEAD"), cancellable = true)
    protected void parafactory$canRide(Entity entity, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue(super.canRide(entity));
    }
}
