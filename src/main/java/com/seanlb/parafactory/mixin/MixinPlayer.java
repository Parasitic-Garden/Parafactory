package com.seanlb.parafactory.mixin;

import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.mixinInterface.IMobEffectInstanceAccessor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tdddd.epca.impl.ModConfig;
import org.tdddd.epca.impl.effects.ModEffects;
import org.tdddd.epca.impl.effects.debuff.CothEffect;
import org.tdddd.epca.impl.entity.IParasite;

@Mixin(Player.class)
public abstract class MixinPlayer extends LivingEntity implements IParasite {
    protected MixinPlayer(EntityType<? extends LivingEntity> entity, Level level) {
        super(entity, level);
    }

    @Override
    public boolean canAttack(@NotNull LivingEntity target) {
        if (target instanceof IParasite) return false;
        return super.canAttack(target);
    }

    @Inject(method = "hurt", at = @At("HEAD"))
    public void parafactory$hurt(@NotNull DamageSource damageSource, float amount, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        var attacker = damageSource.getEntity();
        if (attacker instanceof LivingEntity livingEntityAttacker) {
            if (attacker instanceof IParasite) Parafactory.LOGGER.warn("WTF? The player has been attacked by a parasite???");
            this.onAttacked(livingEntityAttacker);
        }
    }

    @Override
    public boolean addEffect(@NotNull MobEffectInstance mobEffectInstance, @Nullable Entity sourceEntity) {
        // @todo: I'm not 100% certain what each effect does, so currently I'll leave it here. If we need to do anything in the future, just add it here.

        // @note: I don't want to see the particles even though I'm a parasite. Guys, I'm trying to play DJ3 here. You can't passive things when you have 275 bubbles floating around.
        if (mobEffectInstance.getEffect() instanceof CothEffect) {
            var accessor = ((IMobEffectInstanceAccessor)mobEffectInstance);
            accessor.parafactory$setVisible(false);
            accessor.parafactory$setShowIcon(false);
        }

        return super.addEffect(mobEffectInstance, sourceEntity);
    }

    @Override
    public void tick() {
        super.tick();

        // @todo: this will spawn a creature when the player dies, which might not be something desired for the modpack. Might change later.
        var cothEffect = ModEffects.COTH.get();
        var cothEffectInstance = this.getEffect(cothEffect);
        if (cothEffectInstance == null) this.addEffect(new MobEffectInstance(cothEffect, Integer.MAX_VALUE, ModConfig.isCothLevel4Allowed() ? 3 : 2, false, false, false));
        else ((IMobEffectInstanceAccessor)cothEffectInstance).parafactory$setDuration(Integer.MAX_VALUE);
    }
}
