package com.seanlb.parafactory.mixin;

import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.ability.ParasiteAbilityCapability;
import com.seanlb.parafactory.ability.ParafactoryPacket;
import com.seanlb.parafactory.mixininterface.IMobEffectInstanceAccessor;
import com.seanlb.parafactory.mixininterface.IParasitePlayerFoodData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tdddd.epca.impl.overworld.registry.ModEffects;
import org.tdddd.epca.impl.overworld.registry.effects.debuff.*;
import org.tdddd.epca.impl.overworld.registry.entities.IParasite;

// @hack: We are directly modifying the player to be IParasite.
// This might not be the best way because other classes might extend Player
// especially automation mods' fake players (mob masher especially).
//
// Currently, we do "instanceof FakePlayer" check wherever possible to early out, preventing FakePlayer causing some unnecessary parasite adaption / attractions.
// However, this will be problematic if some mods decide to be assholes and implement their own fake player classes.
//
// Update: We completely disable any way to spawn parasites. This poses some very interesting automation challenges.
//         Industrial Foregoing things can still kill parasites. You may refer to the modpack for more design details.
@Mixin(Player.class)
public abstract class MixinPlayer extends LivingEntity implements IParasite {
    @Shadow public abstract FoodData getFoodData();

    protected MixinPlayer(EntityType<? extends LivingEntity> entity, Level level) {
        super(entity, level);
    }

    @Override
    public boolean canAttack(@NotNull LivingEntity target) {
        if (this.level().isClientSide()) return false;

        if (target instanceof IParasite) return false;
        return super.canAttack(target);
    }

    @Inject(method = "hurt", at = @At("HEAD"))
    public void parafactory$hurt(@NotNull DamageSource damageSource, float amount, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (this.level().isClientSide()) return;

        var attacker = damageSource.getEntity();
        if (attacker instanceof LivingEntity livingEntityAttacker) {
            if (attacker instanceof IParasite) return;  // see MixinPlayer comment.
            this.onAttacked(livingEntityAttacker);
        }
    }

    // @todo: We might want to be immune to some other effects. This can be postponed until playtest.
    @Override
    public boolean addEffect(@NotNull MobEffectInstance mobEffectInstance, @Nullable Entity sourceEntity) {
        if (this.level().isClientSide()) return false;

        var effect = mobEffectInstance.getEffect();
        if (effect instanceof BleedingEffect  // This is in order with ModEffects of epca.
                || effect instanceof CorrosiveEffect
                || effect instanceof ContemptInorganicEffect
                || effect instanceof EnderErosionEffect
                || effect instanceof FearEffect
                || effect instanceof NeedlerEffect
                || effect instanceof SolidifyEffect
                || effect instanceof ViralEffect
                || effect.equals(MobEffects.POISON)
                || effect.equals(MobEffects.WEAKNESS)
                || effect.equals(MobEffects.BLINDNESS)
                || effect.equals(MobEffects.CONFUSION)
                || effect.equals(MobEffects.DARKNESS)
                || effect.equals(MobEffects.WITHER)
                || effect.equals(MobEffects.MOVEMENT_SLOWDOWN)
                || effect.equals(MobEffects.DIG_SLOWDOWN)
                || effect.equals(MobEffects.HUNGER)) return false;

        // I don't want to see the particles even though I'm a parasite. Guys, I'm trying to play DJ3 here.
        // You can't passive 20-layer machine casings when you have 275 bubbles floating around.
        if (effect instanceof CothEffect) {
            var accessor = ((IMobEffectInstanceAccessor)mobEffectInstance);
            accessor.parafactory$setVisible(false);
            accessor.parafactory$setShowIcon(false);
        }

        return super.addEffect(mobEffectInstance, sourceEntity);
    }

    @Unique
    public int parafactory$lastBiomassBurnTick = 0;
    @Inject(method = "tick", at = @At("HEAD"))
    public void parafactory$tick(CallbackInfo callbackInfo) {
        if (this.level().isClientSide()) return;
        assert this.getClass().isInstance(ServerPlayer.class);

        /* -------- PLAYER EFFECTS -------- */
        var cothEffect = ModEffects.COTH.get();
        var cothEffectInstance = this.getEffect(cothEffect);
        if (cothEffectInstance == null) this.addEffect(new MobEffectInstance(cothEffect, Integer.MAX_VALUE, 3, false, false, false));
        else ((IMobEffectInstanceAccessor)cothEffectInstance).parafactory$setDuration(Integer.MAX_VALUE);

        var biomassCapabilityOptional = this.getCapability(ParasiteAbilityCapability.TYPE).resolve();
        if (biomassCapabilityOptional.isEmpty()) return;
        var biomassCapability = biomassCapabilityOptional.get();

        /* -------- BIOMASS -------- */
        var shouldSendBiomassPacket = false;
        // Biomass burning
        if (this.isOnFire() && biomassCapability.biomass != 0 && this.getEffect(MobEffects.FIRE_RESISTANCE) == null) {  // != is enough here because if it's negative by accident, we will catch it.
            if (this.parafactory$lastBiomassBurnTick >= 5) {
                this.parafactory$lastBiomassBurnTick = 0;
                biomassCapability.biomass -= 5;
                if (biomassCapability.biomass < 0) biomassCapability.biomass = 0;
                shouldSendBiomassPacket = true;
            }
            else this.parafactory$lastBiomassBurnTick++;
        }
        else if (this.parafactory$lastBiomassBurnTick > 0) this.parafactory$lastBiomassBurnTick = 0;

        // Biomass gain by eating
        var foodData = this.getFoodData();
        assert foodData instanceof IParasitePlayerFoodData;
        var parasiteFoodData = (IParasitePlayerFoodData)foodData;
        var biomassGain = parasiteFoodData.parafactory$getBiomassGain();
        if (biomassGain > 0) {
            parasiteFoodData.parafactory$setBiomassGain(0);
            shouldSendBiomassPacket = true;
        }

        if (shouldSendBiomassPacket) {
            var packet = new ParafactoryPacket();
            packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateBiomass;
            biomassCapability.biomass += biomassGain;
            if (biomassCapability.biomass > biomassCapability.maxBiomass) biomassCapability.biomass = biomassCapability.maxBiomass;
            packet.biomass = biomassCapability.biomass;

            assert (Object)this instanceof ServerPlayer;
            Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer)(Object)this), packet);
        }
    }
}
