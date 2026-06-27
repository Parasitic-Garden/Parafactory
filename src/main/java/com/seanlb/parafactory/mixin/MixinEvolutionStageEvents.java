package com.seanlb.parafactory.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.tdddd.epca.impl.data.EvolutionManager;
import org.tdddd.epca.impl.entity.IParasite;
import org.tdddd.epca.impl.entity.ModEntities;
import org.tdddd.epca.impl.entity.entity.onesent.Fins;
import org.tdddd.epca.impl.events.EvolutionStageEvents;

import java.util.Random;

@Mixin(value = EvolutionStageEvents.class, remap = false)
public abstract class MixinEvolutionStageEvents {
    // @cleanup: this function updates the evolution stage cache EVERY SINGLE TICK
    // which will probably tank the performance. But computers are fast, and the impact (for now) seems relatively small.
    // Therefore, we will not optimize the shit code. I'm putting this Inject method here just to remind myself that this is something we can optimize.
    // In the future, if the modpack becomes very laggy, we might want to destroy this per-tick-updated cache function,
    // and switch to a manual cache when the stage has been changed because we now have that in MixinEvolutionManager::parafactoryStage.
//    @Inject(method = "onWorldTick", at = @At("HEAD"))
//    private static void onWorldTick(TickEvent.LevelTickEvent event, CallbackInfo callbackInfo) { }

    @Inject(method = "onEntitySpawn", at = @At("HEAD"), cancellable = true)
    private static void parafactory$onEntitySpawn(EntityJoinLevelEvent event, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Inject(method = "onLivingDrops", at = @At("HEAD"), cancellable = true)
    private static void parafactory$onLivingDrops(LivingDropsEvent event, CallbackInfo callbackInfo) {
        callbackInfo.cancel();  // @balance
    }

    /**
     * @author seanlb
     * @reason bad code
     */
    @SubscribeEvent
    @Overwrite
    public static void onItemFished(ItemFishedEvent event) {
        var player = event.getEntity();
        var level = player.level();
        if (level.isClientSide) return;

        int stage = EvolutionManager.getStageForDimension(level);
        if (stage < 1) return;

        if (RANDOM.nextDouble() < 0.1) {
            event.setCanceled(true);
            event.damageRodBy(1);
            var fishHook = event.getHookEntity();
            var fins = new Fins(ModEntities.FINS.get(), level);
            fins.setPos(fishHook.getX(), fishHook.getY(), fishHook.getZ());
            level.addFreshEntity(fins);
            LivingEntity target = findNearestTarget(fins, 12.0F);
            if (target == null) return;

            fins.setTarget(target);

            fins.startSprint();
            // WTF is this original impl???
//            try {
//                Method startSprintMethod = Fins.class.getDeclaredMethod("startSprint");
//                startSprintMethod.setAccessible(true);
//                startSprintMethod.invoke(fins);
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
        }
        else if (RANDOM.nextDouble() < 0.05) {
            event.setCanceled(true);
            event.damageRodBy(1);
            var fishHook = event.getHookEntity();
            Fins fins = new Fins(ModEntities.INFESTED_DROWNED.get(), level);
            fins.setPos(fishHook.getX(), fishHook.getY(), fishHook.getZ());
            level.addFreshEntity(fins);
        }

        // @balance
//        if (stage >= 4) {
//            event.setCanceled(true);
//            event.damageRodBy(1);
//        }
//
    }

    @Shadow @Final private static Random RANDOM;
    @Shadow private static LivingEntity findNearestTarget(Fins fins, double radius) { throw new AssertionError(); }
}
