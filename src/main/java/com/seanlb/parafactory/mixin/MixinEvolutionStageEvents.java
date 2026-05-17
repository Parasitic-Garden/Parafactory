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

    @Inject(method = "onLivingDrops", at = @At("HEAD"), cancellable = true)
    private static void onLivingDrops(LivingDropsEvent event, CallbackInfo callbackInfo) {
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
        if (stage < 1 || stage > 5) return;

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

    /**
     * @author seanlb
     * @reason bad code
     */
    @SubscribeEvent
    @Overwrite
    public static void onEntitySpawn(EntityJoinLevelEvent event) {
        var entity = event.getEntity();
        if (!(entity instanceof LivingEntity livingEntity)) return;
        var level = event.getLevel();
        if (level.isClientSide()) return;

        if (isSpawnerSpawn(livingEntity) && livingEntity instanceof IParasite) event.setCanceled(true);
        // @balance: The original function also add cofh to entities. I'm not sure whether this will work out in the design.
    }

    @Inject(method = "onCropGrow", at = @At("HEAD"), cancellable = true)
    private static void onCropGrow(BlockEvent.CropGrowEvent.Pre event, CallbackInfo callbackInfo) {
        // @balance: this might force players to change to simulated machines, which might be good in design.
        // But for now we're just going to disable this funny mechanic.
        callbackInfo.cancel();
    }

    @Inject(method = "onLivingExperienceDrop", at = @At("HEAD"), cancellable = true)
    private static void onLivingExperienceDrop(LivingExperienceDropEvent event, CallbackInfo callbackInfo) {
        callbackInfo.cancel();  // @balance
    }


    /**
     * @author seanlb
     * @reason bad code
     */
    @SubscribeEvent
    @Overwrite
    public static void onLivingHeal(LivingHealEvent event) {
        var entity = event.getEntity();
        var level = entity.level();
        int stage = EvolutionManager.getStageForDimension(level);

        // @balance
        if (stage >= 7 && !(entity instanceof IParasite)) event.setAmount(event.getAmount() * 0.5F);
    }

    @Shadow @Final private static Random RANDOM;
    @Shadow private static LivingEntity findNearestTarget(Fins fins, double radius) { throw new AssertionError(); }
    @Shadow private static boolean isSpawnerSpawn(LivingEntity entity) { throw new AssertionError(); }  // @note: I doubt this method will work properly.
}
