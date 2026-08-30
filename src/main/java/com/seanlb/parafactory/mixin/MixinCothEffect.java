package com.seanlb.parafactory.mixin;

import com.hollingsworth.arsnouveau.api.source.SourcelinkEventQueue;
import com.hollingsworth.arsnouveau.common.block.tile.VitalicSourcelinkTile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tdddd.epca.impl.ModConfig;
import org.tdddd.epca.impl.overworld.data.EntityConversionManager;
import org.tdddd.epca.impl.overworld.registry.ModEffects;
import org.tdddd.epca.impl.overworld.registry.effects.debuff.CothEffect;

import static org.tdddd.epca.impl.overworld.registry.effects.debuff.CothEffect.tryConvertEntity;

@Mixin(CothEffect.class)  // @note: This is intentionally remap = true! The method `applyEffectTick` is inherited from Minecraft, so it needs remap. This is different from rest of the mixins!!!
public abstract class MixinCothEffect {
    @Inject(method = "applyEffectTick", at = @At("HEAD"), cancellable = true)
    public void parafactory$applyEffectTick(@NotNull LivingEntity entity, int amplifier, CallbackInfo callbackInfo) {
        callbackInfo.cancel();

        var level = entity.level();
        if (level.isClientSide && !(entity instanceof Player) && level.getGameTime() % 10L == 0L) {  // @changed: this is the only place where logic changes. Other places are cleanups.
            this.spawnCothParticles(entity);
        }
        if (level.isClientSide()) return;

        if (ModConfig.isParasitePeaceful() && !ModConfig.isInTargetWhitelist(entity)) return;  // @cleanup: isn't this supposed to be a whitelist for coth effect? Currently, it is using the attack target whitelist.

        var effect = entity.getEffect(ModEffects.COTH.get());
        if (effect == null) return;

        if (entity instanceof Player) return;
        int duration = effect.getDuration();
        if (duration <= 1) this.handleUpgrade(entity, amplifier);
        else {
            if (amplifier >= 1 && duration % 10 == 0) {
                this.spreadEffect(entity, amplifier);
            }

            if (amplifier >= 3) {
                CompoundTag tag = entity.getPersistentData();
                String key = "CothLevel4Triggered";
                if (!tag.getBoolean(key)) {
                    tag.putBoolean(key, true);
                    double x = entity.getX();
                    double y = entity.getY();
                    double z = entity.getZ();
                    if ((double)entity.getBbWidth() < 1.984 || (double)entity.getBbHeight() < 1.984) {
                        tryConvertEntity(entity, amplifier, false);
                    }

                    this.applyEffectInArea(entity.level(), x, y, z, 7.0F, 1200, 0);
                }
            }

            if (amplifier > 0) {
                tryConvertEntity(entity, amplifier, false);
            }
        }
    }

    @Inject(method = "performConversion(Lnet/minecraft/world/entity/LivingEntity;Lorg/tdddd/epca/impl/overworld/data/EntityConversionManager$EntityConversionRule;Lnet/minecraft/nbt/CompoundTag;ZZ)V", at = @At("HEAD"), remap = false)
    private static void parafactory$performConversion(LivingEntity entity, EntityConversionManager.EntityConversionRule rule, CompoundTag nbt, boolean isSmallEntity, boolean isLargeEntity, CallbackInfo callbackInfo) {
        var persistentData = entity.getPersistentData();
        if (persistentData.contains("parafactory_player_participated_kill")) {
            var player = entity.level().getPlayerByUUID(persistentData.getUUID("parafactory_player_participated_kill"));
            if (player != null) entity.hurt(player.damageSources().playerAttack(player), 114514);  // so it actually dies.
        }

        SourcelinkEventQueue.addManaEvent(entity.level(), VitalicSourcelinkTile.class, (isLargeEntity ? 10000 : (isSmallEntity ? 1500 : 4000)), null, entity.blockPosition());
    }

    @Shadow(remap = false)
    private void spawnCothParticles(LivingEntity entity) {}
    @Shadow(remap = false)
    private void handleUpgrade(LivingEntity entity, int currentAmplifier) {}
    @Shadow(remap = false)
    private void spreadEffect(LivingEntity source, int amplifier) {}
    @Shadow(remap = false)
    private void applyEffectInArea(Level level, double x, double y, double z, double radius, int duration, int amplifier) {}
}
