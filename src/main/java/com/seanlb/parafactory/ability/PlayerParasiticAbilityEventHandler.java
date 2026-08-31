package com.seanlb.parafactory.ability;

import com.seanlb.parafactory.Config;
import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.item.ParasiteCommandWand;
import com.seanlb.parafactory.mixin.StageIBeckonAccessor;
import com.seanlb.parafactory.mixin.StageIIBeckonAccessor;
import com.seanlb.parafactory.mixininterface.IParafactoryEvolutionManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import org.tdddd.epca.impl.ModConfig;
import org.tdddd.epca.impl.overworld.data.EvolutionManager;
import org.tdddd.epca.impl.overworld.registry.ModEffects;
import org.tdddd.epca.impl.overworld.registry.ModSoundEvents;
import org.tdddd.epca.impl.overworld.registry.entities.IParasite;
import org.tdddd.epca.impl.overworld.registry.entities.ai.ParasiteAttractionManager;
import org.tdddd.epca.impl.overworld.registry.entities.entity.infested.InfestedPlayer;
import org.tdddd.epca.impl.overworld.registry.entities.entity.link.StageIBeckon;
import org.tdddd.epca.impl.overworld.registry.entities.entity.link.StageIIBeckon;
import org.tdddd.epca.impl.overworld.registry.entities.entity.onesent.FlyingCarrier;
import org.tdddd.epca.impl.overworld.registry.entities.entity.onesent.Mozzie;
import org.tdddd.epca.impl.overworld.registry.entities.entity.reshape.ReshapeYelloweye;

// The parasite damage and adaptation is handled in DamageAdaptation::onLivingHurt
// Currently, the player will not be affected because getEntityConfig(entity) will return null.
//
// There are two ways to implement player adaption:
// (a) somehow hack into the epca codebase and use mixin or datapack to make it think player is a parasite that needs adaption.
// (b) implement the adaptation ourselves and put it in PlayerEventHandler::onLivingDamage.
//
// Currently, we are implementing our own adaptation as it is more flexible and controllable (and more creative features).
// Another important reason is that the epca codebase itself is very fucked up. They used C-style singleton AND public static singleton. wtf?
@Mod.EventBusSubscriber(modid = Parafactory.MODID)
public class PlayerParasiticAbilityEventHandler {
    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        var entity = event.getEntity();
        var level = entity.level();
        if (level.isClientSide()) return;

        Player player = null;
        if (entity instanceof InfestedPlayer infestedPlayer) {
            var sourcePlayerOptional = level.players().stream().filter(p -> p.getUUID().equals(infestedPlayer.getSourcePlayerUUID())).findFirst();
            if (sourcePlayerOptional.isEmpty()) return;
            player = sourcePlayerOptional.get();
        }
        else if (entity instanceof Player) player = (Player)entity;

        if (player == null) return;



        var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
        if (capabilityOptional.isEmpty()) return;
        var capability = capabilityOptional.get();

        var damageTypeResourceKeyOptional = event.getSource().typeHolder().unwrapKey();
        if (damageTypeResourceKeyOptional.isEmpty()) return;

        var damageTypeResourceLocation = damageTypeResourceKeyOptional.get().location();

        if (!capability.damageAdaption.containsKey(damageTypeResourceLocation)) return;

        var adaptionReductionRatio = ParasiteAbilityCapability.getAdaptedDamageReductionRatio(capability.damageAdaption.get(damageTypeResourceLocation));
        // @balance: Currently the player can adapt to fire-related damages.
        // This might not be what we want, so I'm leaving this comment here to remind myself.
        // We might change to "cannot adapt to fire-related damages at all".
        // Nevertheless, fire will cause triple damage
        var reducedDamageAmount = (event.getSource().is(DamageTypeTags.IS_FIRE) ? 3 : 1) * event.getAmount() * (1 - adaptionReductionRatio);
        event.setAmount(reducedDamageAmount);

        assert entity instanceof IParasite;
        ((IParasite)entity).handleParasiteDamage(event.getSource(), reducedDamageAmount);  // This is only for rage effect. We may simply copy that function here later.
        // ^ this is not `player` because we don't want the player to get rage effect if the cloned infested player is on fire.
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        var player = event.getEntity();
        var level = player.level();
        if (level.isClientSide()) return;
        var serverLevel = (ServerLevel)level;

        assert player instanceof IParasite;

        var playerAttackTarget = event.getTarget();
        if (!(playerAttackTarget instanceof LivingEntity playerAttackTargetLivingEntity)) return;
        if (playerAttackTargetLivingEntity instanceof IParasite) {
            if (playerAttackTargetLivingEntity.isOnFire()) playerAttackTargetLivingEntity.extinguishFire();
            return;
        }



        playerAttackTarget.getPersistentData().putUUID("parafactory_player_participated_kill", player.getUUID());  // So we can read it later and decide whether the mob should drop loot when it is infested.

        var handItem = player.getItemInHand(InteractionHand.MAIN_HAND);
        // If the player is holding a command wand and hitting a mob, then we use the parasites bound to the wand.
        // Otherwise, we search for every parasite in range and call for help.
        if (handItem.is(Parafactory.PARASITE_COMMAND_STICK.get())) {
            var tag = handItem.getTag();
            if (tag == null || !tag.contains(ParasiteCommandWand.TAG_BOUND_PARASITES_LIST, Tag.TAG_LIST)) return;

            var boundParasiteUuidTagList = tag.getList(ParasiteCommandWand.TAG_BOUND_PARASITES_LIST, Tag.TAG_COMPOUND);
            var parasiteGatherCount = 0;
            for (var it : boundParasiteUuidTagList) {
                var compoundTag = (CompoundTag)it;
                if (compoundTag == null) continue;
                var parasite = serverLevel.getEntity(compoundTag.getUUID(ParasiteCommandWand.TAG_BOUND_PARASITES_LIST_IT));
                if (parasite == null) continue;
                assert parasite instanceof IParasite;
                assert parasite instanceof Mob;
                var parasiteMob = (Mob)parasite;
                // @hack: this does not go through the ParasiteAttractionManager, which may be problematic? But we'll leave it here for now.
                parasiteMob.getNavigation().moveTo(playerAttackTarget.position().x(), playerAttackTarget.position().y(), playerAttackTarget.position().z(), Config.parasiteHelpPlayerMoveSpeed);
                parasiteMob.setTarget(playerAttackTargetLivingEntity);
                parasiteGatherCount++;
            }
            if (parasiteGatherCount == 0) player.displayClientMessage(Component.translatable("message.parafactory.parasite_command_stick.gather_failure"), true);
            else player.displayClientMessage(Component.translatable("message.parafactory.parasite_command_stick.gather_success", parasiteGatherCount), true);

            level.playSound(null, player.blockPosition(), ModSoundEvents.INFESTED_ENDERMAN_SCREAM.get(), SoundSource.PLAYERS);

            event.cancel();
        }
        else {
            assert level instanceof ServerLevel;
            if (ModConfig.isInConversionModImmunityWhitelist(playerAttackTargetLivingEntity) || ModConfig.isInTargetWhitelist(playerAttackTargetLivingEntity)) return;

            var evolutionStageManager = EvolutionManager.forDimension((ServerLevel)level);
            var stage = ((IParafactoryEvolutionManager)evolutionStageManager).parafactory$getParafactoryStage();

            // we will spread the effect if the player is hitting with bare hands. Otherwise, don't spread. (Similar to Changed mod.)
            if (stage >= Config.playerCothSpreadEvolutionStage && handItem.isEmpty())
                playerAttackTargetLivingEntity.addEffect(new MobEffectInstance(ModEffects.COTH.get(), 20 * 30, 2, false, false, true));

            var parasitePlayer = (IParasite)player;
            if (!parasitePlayer.isFriendlyParasite(playerAttackTargetLivingEntity)) ParasiteAttractionManager.onParasiteAttacked(player, playerAttackTargetLivingEntity);
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;

        var player = event.getEntity();
        var level = player.level();
        if (level.isClientSide()) return;

        var item = event.getItemStack();
        if (!item.isEmpty()) return;

        var target = event.getTarget();

        if (target instanceof Mozzie || target instanceof FlyingCarrier || target instanceof ReshapeYelloweye) {
            if (target.getPassengers().isEmpty()) player.startRiding(target, true);
        }
        else if (target instanceof StageIBeckon || target instanceof StageIIBeckon) {
            if (player.isShiftKeyDown()) {  // Biomass sharing to beckon
                var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
                if (capabilityOptional.isEmpty()) return;
                var capability = capabilityOptional.get();

                if (capability.biomass < Config.beckonBiomassShare) {
                    player.displayClientMessage(Component.translatable("message.parafactory.beckon_share_biomass.not_enough", Config.beckonBiomassShare), true);
                    return;
                }
                capability.biomass -= Config.beckonBiomassShare;

                var packet = new ParafactoryPacket();
                packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateBiomass;
                packet.biomass = capability.biomass;
                assert player instanceof ServerPlayer;
                Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer) player), packet);

                if (target instanceof StageIBeckon stageIBeckon) ((StageIBeckonAccessor) stageIBeckon).parafactory$spawnBiomass();
                else if (target instanceof StageIIBeckon stageIIBeckon) ((StageIIBeckonAccessor) stageIIBeckon).parafactory$spawnBiomass();

                level.playSound(null, player.blockPosition(), ModSoundEvents.INCOMPLETE_FORM_IDLE.get(), SoundSource.PLAYERS);
                player.displayClientMessage(Component.translatable("message.parafactory.beckon_share_biomass.success", Config.beckonBiomassShare), true);
            } else {                          // Beckon mode configuration
                // This is a 2-bit data. Default is 0b00.
                // value & 0b10 == 0 -> parasite spawning.
                // value & 0b01 == 0 -> block conversion.
                var configurationData = target.getPersistentData().contains("parafactory_beckon_configuration") ? target.getPersistentData().getInt("parafactory_beckon_configuration") : 0;
                configurationData++;
                configurationData %= 0b100;
                target.getPersistentData().putInt("parafactory_beckon_configuration", configurationData);

                player.displayClientMessage(Component.translatable("message.parafactory.beckon_configuration_" + configurationData), true);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        var player = event.player;
        var level = player.level();
        if (level.isClientSide()) return;

        if (player.tickCount % 20 != 0) return;  // Performance optimization. Do this every second instead of every tick.

        var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
        if (capabilityOptional.isEmpty()) return;
        var capability = capabilityOptional.get();

        var attractParasiteRange = new AABB(player.blockPosition()).inflate(48);
        var attractedParasites = level.getEntities(player, attractParasiteRange, entity -> entity instanceof IParasite && entity instanceof PathfinderMob);
        if (capability.attractParasitesToggle) {
            for (var it : attractedParasites) {
                var pathfinderMob = (PathfinderMob)it;
                if (pathfinderMob.goalSelector.getAvailableGoals().stream().anyMatch(goal -> goal.getGoal() instanceof ParasiteFollowPlayerGoal)) continue;
                // @note: Reference. 1: MeleeAttackGoal, 5: RandomLookAroundGoal. We might change it to be configurable.
                pathfinderMob.goalSelector.addGoal(0, new ParasiteFollowPlayerGoal(player, 1.75, pathfinderMob));
            }
        }
        else {
            for (var it : attractedParasites) {
                var pathfinderMob = (PathfinderMob)it;
                pathfinderMob.goalSelector.removeAllGoals(goal -> goal instanceof ParasiteFollowPlayerGoal);
            }
        }

        // @note: we heal nearby parasites by 1 per second. This is because we execute this entire function every 1 second.
        // Remember this hack when the function execution rate changes!
        var evolutionManager = EvolutionManager.forDimension((ServerLevel)level);
        if (((IParafactoryEvolutionManager)evolutionManager).parafactory$getParafactoryStage() < Config.playerHealParasitesEvolutionStage) return;
        var healParasiteRange = new AABB(player.blockPosition()).inflate(6);
        var healedParasites = level.getEntities(player, healParasiteRange, entity -> entity instanceof IParasite && entity instanceof LivingEntity && !(entity instanceof Player));
        healedParasites.forEach(it -> ((LivingEntity)it).heal(1F));
    }

    public static class ParasiteFollowPlayerGoal extends Goal {  // @gippity: partially generated by gpt, but with modification to remove garbage
        public final double speed;
        public final Player player;
        public final PathfinderMob parasite;  // Guess why this is here? OOP! The encapsulation boundary is real!

        // @todo: this needs rework to listen to hivemind packets.

        public ParasiteFollowPlayerGoal(Player player, double speed, PathfinderMob parasite) {
            this.player = player;
            this.speed = speed;
            this.parasite = parasite;
        }

        @Override
        public boolean canUse() {
            if (this.player == null) return false;  // Player can leave the server!
            if (parasite.getTarget() != null && parasite.distanceToSqr(this.player) < 16.0d) return false;

            var capabilityOptional = this.player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
            if (capabilityOptional.isEmpty()) return false;
            var capability = capabilityOptional.get();
            return capability.attractParasitesToggle;
        }

        @Override
        public boolean canContinueToUse() {
            if (this.player == null) return false;  // Player can leave the server!
            if (parasite.getTarget() != null && parasite.distanceToSqr(this.player) < 16.0d) return false;  // This should be bigger than the number in ::tick() because you need to leave room for collision

            var capabilityOptional = this.player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
            if (capabilityOptional.isEmpty()) return false;
            var capability = capabilityOptional.get();
            return capability.attractParasitesToggle;
        }

        public int lastNavigationTickCount = 0;
        @Override
        public void tick() {
            if (this.player == null) return;  // Player can leave the server!

            lastNavigationTickCount++; if (lastNavigationTickCount < 20) return;
            lastNavigationTickCount = 0;
            // The key is to not cram everything into the player's position. We want parasites to be at the back of players.
            var playerPosition = this.player.position(); var parasitePosition = this.parasite.position();
            var playerParasiteDistance = playerPosition.distanceTo(parasitePosition);
            if (playerParasiteDistance < 5.0) return;

            var normalizedDisplacementDirection = playerPosition.subtract(parasitePosition).normalize();
            var idealParasitePosition = playerPosition.subtract(normalizedDisplacementDirection.scale(2.5));
            parasite.getNavigation().moveTo(idealParasitePosition.x(), idealParasitePosition.y(), idealParasitePosition.z(), speed);
        }
    }
}