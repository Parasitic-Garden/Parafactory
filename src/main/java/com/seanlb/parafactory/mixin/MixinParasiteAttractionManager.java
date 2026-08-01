package com.seanlb.parafactory.mixin;

import com.seanlb.parafactory.Config;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.*;
import org.tdddd.epca.impl.overworld.data.EvolutionManager;
import org.tdddd.epca.impl.overworld.registry.entities.IParasite;
import org.tdddd.epca.impl.overworld.registry.entities.ai.ParasiteAttractionManager;

import java.lang.reflect.Constructor;
import java.util.*;

// The following code is ugly as fuck because the inner class/record a private one.
// There is nothing we can do to unfuck the mess.
@Mixin(value = ParasiteAttractionManager.class, remap = false)
public abstract class MixinParasiteAttractionManager {
    @Shadow @Final
    private static Map<UUID, Object> ATTRACTION_MAP;
    @Unique
    private static Object parafactory$createAttractionData(long time) {
        try {
            Class<?> dynamic = Class.forName("org.tdddd.epca.impl.overworld.registry.entities.ai.ParasiteAttractionManager$AttractionData");
            Constructor<?> ctor = dynamic.getDeclaredConstructor(long.class);
            ctor.setAccessible(true);
            return ctor.newInstance(time);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite
    public static void onParasiteAttacked(LivingEntity parasite, LivingEntity attacker) {
        if (parasite.level().isClientSide()) return;
        if (attacker instanceof IParasite) return;
        if (!(parasite instanceof IParasite)) return;
        var serverLevel = (ServerLevel)parasite.level();

        var evolutionManager = EvolutionManager.forDimension(serverLevel);
        var stage = evolutionManager.getStage();
        if (stage < Config.parasiteMutualHelpEvolutionStage) return;

        var attackerId = attacker.getUUID();
        var attractionData = (AttractionDataAccessor)ATTRACTION_MAP.computeIfAbsent(
                attackerId,
                key -> parafactory$createAttractionData(attacker.level().getGameTime())
        );
        attractionData.setStartTime(serverLevel.getGameTime());

        var radius = parasite instanceof Player ? Config.parasiteHelpPlayerRadius : evolutionManager.getAttractionRadius();

        // @copypasta: There are two places where this function gets copypasta.
        // ParafactoryPacket->ServerToClient_HivemindTarget & PlayerEventHandler::onAttackEntity.
        var area = new AABB(attacker.blockPosition()).inflate(radius);
        var parasitesInRange = serverLevel.getEntitiesOfClass(Mob.class, area, (entity) -> entity instanceof IParasite && entity.isAlive());  // Player is never Mob. No need to check it.
        for (var it : parasitesInRange) {
            if (it instanceof IParasite && !attractionData.getAttractedParasites().contains(it.getUUID())) {
                // Players are special and should be prioritized.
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