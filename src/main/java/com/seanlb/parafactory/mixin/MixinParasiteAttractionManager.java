package com.seanlb.parafactory.mixin;

import com.seanlb.parafactory.Config;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tdddd.epca.impl.data.EvolutionManager;
import org.tdddd.epca.impl.entity.IParasite;
import org.tdddd.epca.impl.entity.ai.ParasiteAttractionManager;

import java.lang.reflect.Constructor;
import java.util.*;

// @cleanup: The following code is ugly as fuck because the inner class/record a private one.
@Mixin(value = ParasiteAttractionManager.class, remap = false)
public abstract class MixinParasiteAttractionManager {
    @Shadow @Final
    private static Map<UUID, Object> ATTRACTION_MAP;
    @Unique
    private static Object parafactory$createAttractionData(long time) {
        try {
            Class<?> dynamic = Class.forName("org.tdddd.epca.impl.entity.ai.ParasiteAttractionManager$AttractionData");
            Constructor<?> ctor = dynamic.getDeclaredConstructor(long.class);
            ctor.setAccessible(true);
            return ctor.newInstance(time);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // @note: the following thing will affect all parasite mutual help, but we might want to prioritize helping the player.
    // Currently this method is hard-embedded in the onParasiteAttacked function.

//    @Inject(method = "attractParasite", at = @At("HEAD"))
//    private static void onAttractParasite(Mob parasite, LivingEntity target, String type, CallbackInfo callbackInfo) {
//        parasite.getNavigation().moveTo(target.position().x(), target.position().y(), target.position().z(), Config.parasiteHelpPlayerMoveSpeed);
//    }

    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite
    public static void onParasiteAttacked(LivingEntity parasite, LivingEntity attacker) {
        if (!(parasite instanceof IParasite)) return;
        if (parasite.level().isClientSide()) return;
        var serverLevel = (ServerLevel)parasite.level();

        var evolutionManager = EvolutionManager.forDimension(serverLevel);
        var stage = evolutionManager.getStage();
        if (stage < Config.parasiteHelpPlayerEvolutionTier) return;

        var attackerId = attacker.getUUID();
        var attractionData = (AttractionDataAccessor)ATTRACTION_MAP.computeIfAbsent(
                attackerId,
                key -> parafactory$createAttractionData(attacker.level().getGameTime())
        );
        attractionData.setStartTime(serverLevel.getGameTime());

        // @note: this might not be very good, and we might gate this ability later on in the modpack.
        int radius = parasite instanceof Player ? Config.parasiteHelpPlayerRadius : evolutionManager.getAttractionRadius();
        var area = new AABB(attacker.blockPosition()).inflate(radius);
        var parasitesInRange = serverLevel.getEntitiesOfClass(Mob.class, area, (entity) -> entity instanceof IParasite && entity.isAlive());  // @note: Player is never Mob. No need to check it.
        for (var it : parasitesInRange) {
            if (it instanceof IParasite && !attractionData.getAttractedParasites().contains(it.getUUID())) {
                if (parasite instanceof Player) it.getNavigation().moveTo(attacker.position().x(), attacker.position().y(), attacker.position().z(), Config.parasiteHelpPlayerMoveSpeed);
                attractParasite(it, attacker, getParasiteType(it));
                attractionData.getAttractedParasites().add(it.getUUID());
            }
        }
    }

    @Shadow
    private static void attractParasite(Mob parasite, LivingEntity target, String type) { throw new AssertionError(); }
    @Shadow
    private static String getParasiteType(Mob parasite) { throw new AssertionError(); }
}