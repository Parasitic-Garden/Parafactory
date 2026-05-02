package com.seanlb.parafactory.mixin;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.tdddd.epca.impl.ModConfig;
import org.tdddd.epca.impl.effects.ModEffects;
import org.tdddd.epca.impl.effects.debuff.CothEffect;

import static org.tdddd.epca.impl.effects.debuff.CothEffect.tryConvertEntity;

@Mixin(value = CothEffect.class, remap = false)
public abstract class MixinCothEffect {
    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite
    public void applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
        var level = entity.level();
        if (level.isClientSide && !(entity instanceof Player) && level.getGameTime() % 10L == 0L) {  // @note: this is the only place where logic changes. Other places are cleanups.
            this.spawnCothParticles(entity);
        }
        if (level.isClientSide()) return;

        if (ModConfig.isParasitePeaceful() && !ModConfig.isInTargetWhitelist(entity)) return;  // @note: useless in the modpack, but I'll leave it here.

        var effect = entity.getEffect(ModEffects.COTH.get());
        if (effect == null) return;

        if (entity instanceof Player) {
            // @todo: There should be a toggle for spreading the coth effect (earlygame & puzzling) and not (when doing mob-related automations)
        }
        else {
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
    }

    @Shadow
    private void spawnCothParticles(LivingEntity entity) {}
    @Shadow
    private void handleUpgrade(LivingEntity entity, int currentAmplifier) {}
    @Shadow
    private void spreadEffect(LivingEntity source, int amplifier) {}
    @Shadow
    private void applyEffectInArea(Level level, double x, double y, double z, double radius, int duration, int amplifier) {}
}
