package com.seanlb.parafactory.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.tdddd.epca.impl.events.NaturalSpawnProtection;

import java.util.List;

import static org.tdddd.epca.impl.events.NaturalSpawnProtection.calculateAdjustedThreshold;
import static org.tdddd.epca.impl.events.NaturalSpawnProtection.getMobCategory;

@Mixin(value = NaturalSpawnProtection.class, remap = false)
public abstract class MixinNaturalSpawnProtection {

    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite
    public static boolean canBeNaturallyDespawned(Mob mob) {
        Level var2 = mob.level();
        if (var2 instanceof ServerLevel serverLevel) {
            Class<?> category = getMobCategory(mob);
            if (category == null) {
                return true;
            } else {
                List<ServerPlayer> players = serverLevel.getServer().getPlayerList().getPlayers();
                ServerPlayer nearestPlayer = findNearestPlayerInDimension(mob, players, serverLevel);
                if (nearestPlayer == null) {
                    return true;
                } else {
                    double distanceSq = mob.distanceToSqr(nearestPlayer);
                    if (distanceSq > 512. * 512.) {  // @changed: radius changed from 256 to 512
                        return true;
                    } else {
                        int threshold = 16;  // @changed: changed parasite despawn threshold to a constant value of 16
                        int countInRadius = countMobsInRadius(serverLevel, nearestPlayer, category, 32);  // @changed: area shrunk from 256 to 32.
                        return countInRadius > threshold;
                    }
                }
            }
        } else {
            return true;
        }
    }

    @Shadow private static ServerPlayer findNearestPlayerInDimension(Mob mob, List<ServerPlayer> players, ServerLevel level) { throw new AssertionError(); }
    @Shadow private static int countMobsInRadius(ServerLevel level, ServerPlayer player, Class<?> category, int radius) { throw new AssertionError(); }
}
