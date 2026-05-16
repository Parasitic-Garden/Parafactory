package com.seanlb.parafactory.event;

import com.seanlb.parafactory.Config;
import com.seanlb.parafactory.item.ParafactoryItems;
import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.ability.ParasiteAbilityCapability;
import com.seanlb.parafactory.ability.ParafactoryPacket;
import com.seanlb.parafactory.item.ParasiteCommandWand;
import com.seanlb.parafactory.mixininterface.IParafactoryEvolutionManager;
import com.seanlb.parafactory.recipe.ParasiteTradingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FollowMobGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import org.tdddd.epca.impl.data.EvolutionManager;
import org.tdddd.epca.impl.effects.ModEffects;
import org.tdddd.epca.impl.entity.IParasite;
import org.tdddd.epca.impl.sounds.ModSoundEvents;
import pokefenn.totemic.init.ModItems;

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
public class PlayerEventHandler {
    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        var level = player.level();
        if (level.isClientSide()) return;
        if (!(player instanceof IParasite parasite)) return;  // Look at the end of this function.

        var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
        if (capabilityOptional.isEmpty()) return;
        var capability = capabilityOptional.get();

        var damageTypeRegistryOptional = level.registryAccess().lookup(Registries.DAMAGE_TYPE);
        if (damageTypeRegistryOptional.isEmpty()) return;

        var damageTypeResourceKeyOptional = event.getSource().typeHolder().unwrapKey();
        if (damageTypeResourceKeyOptional.isEmpty()) return;

        var damageTypeResourceLocation = damageTypeResourceKeyOptional.get().location();

        if (!capability.damageAdaption.containsKey(damageTypeResourceLocation)) return;

        var damageAdaptionProbability = ParasiteAbilityCapability.getAdaptionProbabilityFromPoints(capability.damageAdaption.get(damageTypeResourceLocation));
        if (level.random.nextFloat() < damageAdaptionProbability) event.cancel();
        else {
            parasite.handleParasiteDamage(event.getSource(), event.getAmount());  // This is only for rage effect. We may simply copy that function here later.

            // @balance: Currently the player can adapt to fire-related damages.
            // This might not be what we want, so I'm leaving this comment here to remind myself.
            // We might change to "cannot adapt to fire-related damages at all".
            // Nevertheless, fire will cause triple damage
            if (damageTypeResourceLocation == DamageTypes.ON_FIRE.location()  // @todo: add more types here. We might even extract this to a json for modpack impl.
                    || damageTypeResourceLocation == DamageTypes.IN_FIRE.location()
                    || damageTypeResourceLocation == DamageTypes.LAVA.location())
                event.setAmount(event.getAmount() * 3);
        }
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        var player = event.getEntity();
        var level = player.level();
        if (level.isClientSide()) return;
        var serverLevel = (ServerLevel)level;

        var playerAttackTarget = event.getTarget();
        if (!(playerAttackTarget instanceof LivingEntity playerAttackTargetLivingEntity)) return;
        if (playerAttackTarget instanceof IParasite) return;  // see MixinPlayer comment.
        assert player instanceof IParasite;

        var handItem = player.getItemInHand(InteractionHand.MAIN_HAND);
        // If the player is holding a command wand and hitting a mob, then we use the parasites bound to the wand.
        // Otherwise, we search for every parasite in range and call for help.
        if (handItem.is(ParafactoryItems.PARASITE_COMMAND_STICK.get())) {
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
            var evolutionStageManager = EvolutionManager.forDimension((ServerLevel)level);
            var stage = ((IParafactoryEvolutionManager)evolutionStageManager).parafactory$getParafactoryStage();

            // we will spread the effect if the player is hitting with bare hands. Otherwise, don't spread. (Similar to Changed mod.)
            if (stage >= Config.playerCothSpreadEvolutionStage && handItem.isEmpty() && playerAttackTarget instanceof LivingEntity livingEntityTarget)
                livingEntityTarget.addEffect(new MobEffectInstance(ModEffects.COTH.get(), 1200, 0, false, false, true));

            ((IParasite) player).onAttacked(playerAttackTargetLivingEntity);  // @hack: The player isn't really attacked, but this will go to the AttractionManager.
        }
    }

    @SubscribeEvent
    public static void onPlayerEntityInteract(PlayerInteractEvent.EntityInteract event) {
        var level = event.getLevel();
        if (level.isClientSide()) return;

        // Parasite Trading recipes
        var itemInHand = event.getItemStack();
        if (itemInHand.isEmpty()) return;

        var container = new SimpleContainer(1);
        container.addItem(itemInHand);
        var optionalRecipe = level.getRecipeManager().getRecipeFor(ParasiteTradingRecipe.TYPE, container, level);

        if (optionalRecipe.isEmpty()) return;
        var recipe = optionalRecipe.get();

        var target = event.getTarget();
        if (!(target instanceof IParasite)) return;  // We might not want to inform the player when the interaction happens to a non-parasite.

        var player = event.getEntity();
        if (target.getType() != recipe.entity) {
            player.displayClientMessage(Component.translatable(
                    "message.parafactory.parasite_trading.incorrect_parasite",
                    recipe.input.getDisplayName(), recipe.output.getDisplayName(), recipe.entity.getDescription(), target.getType().getDescription()),
                true);
            return;
        }
        var currentEvolutionStage = EvolutionManager.forDimension((ServerLevel) level).getStage();
        if (currentEvolutionStage < recipe.evolutionStageRequirement) {
            player.displayClientMessage(Component.translatable(
                    "message.parafactory.parasite_trading.insufficient_evolution_stage",
                    recipe.input.getDisplayName(), recipe.output.getDisplayName(), recipe.evolutionStageRequirement, currentEvolutionStage),
                true);
            return;
        }

        assert itemInHand.getCount() >= recipe.input.getCount();
        itemInHand.shrink(recipe.input.getCount());
        level.addFreshEntity(new ItemEntity(level, target.getX(), target.getY(), target.getZ(), recipe.output.copy()));
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        var player = event.getEntity();
        var level = player.level();
        if (level.isClientSide()) return;
        assert player instanceof ServerPlayer;

        ParafactoryPacket.sendInitPacketToPlayer(player);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;  // Returning from end will not annihilate the player's capability. No need to copy. https://docs.minecraftforge.net/en/1.21.x/datastorage/capabilities/#persisting-across-player-deaths

        var original = event.getOriginal();
        var clone = event.getEntity();
        original.reviveCaps();  // WTF?

        var originalCapabilityOptional = original.getCapability(ParasiteAbilityCapability.TYPE).resolve();
        if (originalCapabilityOptional.isEmpty()) return;
        var cloneCapabilityOptional = clone.getCapability(ParasiteAbilityCapability.TYPE).resolve();
        if (cloneCapabilityOptional.isEmpty()) return;

        var oldCapability = originalCapabilityOptional.get();
        var newCapability = cloneCapabilityOptional.get();
        // We are not copying over the biomass intentionally. Might copy over if (keepInventory)?
        newCapability.maxBiomass = oldCapability.maxBiomass;
        newCapability.damageAdaption.putAll(oldCapability.damageAdaption);
        newCapability.adaptionPoints = oldCapability.adaptionPoints;
        newCapability.maxHivemindTargetRange = oldCapability.maxHivemindTargetRange;

        original.invalidateCaps();  // WTF?
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        var player = event.getEntity();
        if (player.level().isClientSide()) return;

        ParafactoryPacket.sendInitPacketToPlayer(player);
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        var item = event.getItemStack();
        if (!item.is(ModItems.totem_whittling_knife.get())) return;

        var player = event.getEntity();
        var level = player.level();
        if (level.isClientSide()) return;

        var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
        if (capabilityOptional.isEmpty()) return;
        var capability = capabilityOptional.get();

        if (capability.biomass < 20) {
            player.displayClientMessage(Component.translatable("message.parafactory.interop.totemic_knife_cut"), true);
            return;
        }

        capability.biomass -= 20;
        var packet = new ParafactoryPacket();
        packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateBiomass;
        packet.biomass = capability.biomass;
        assert player instanceof ServerPlayer;
        Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer)player), packet);

        level.addFreshEntity(new ItemEntity(level, player.getX(), player.getY(), player.getZ(), new ItemStack(org.tdddd.epca.impl.items.ModItems.INFESTED_FLESH.get())));
        level.playSound(null, player.blockPosition(), ModSoundEvents.INCOMPLETE_FORM_IDLE3.get(), SoundSource.PLAYERS);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        var player = event.player;
        var level = player.level();
        if (level.isClientSide()) return;

        if (player.tickCount % 40 != 0) return;  // Performance optimization. Do this every 2 seconds.

        var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
        if (capabilityOptional.isEmpty()) return;
        var capability = capabilityOptional.get();

        var range = new AABB(player.blockPosition()).inflate(24);
        var parasites = level.getEntities(player, range, entity -> entity instanceof IParasite && entity instanceof PathfinderMob);
        if (capability.attractParasitesToggle) {
            for (var it : parasites) {
                var pathfinderMob = (PathfinderMob)it;
                if (pathfinderMob.goalSelector.getAvailableGoals().stream().anyMatch(goal -> goal.getGoal() instanceof ParasiteFollowPlayerGoal)) continue;
                // @note: 4 is just lower than important things (2: MeleeAttackGoal) and higher than other useless things (5: RandomLookAroundGoal). We might change it to be configurable.
                pathfinderMob.goalSelector.addGoal(4, new ParasiteFollowPlayerGoal(player, 1.3, pathfinderMob));
            }
        }
        else {
            for (var it : parasites) {
                var pathfinderMob = (PathfinderMob)it;
                pathfinderMob.goalSelector.removeAllGoals(goal -> goal instanceof ParasiteFollowPlayerGoal);
            }
        }
    }

    public static class ParasiteFollowPlayerGoal extends Goal {  // @gippity: partially generated by gpt, but with modification to remove garbage
        private final double speed;
        private final Player player;
        private final PathfinderMob parasite;  // Guess why this is here? OOP! The encapsulation boundary is real!

        public ParasiteFollowPlayerGoal(Player player, double speed, PathfinderMob parasite) {
            this.player = player;
            this.speed = speed;
            this.parasite = parasite;
        }

        @Override
        public boolean canUse() {
            if (parasite.getTarget() != null || parasite.distanceToSqr(this.player) < 10.0d) return false;  // This should be bigger than the number in ::tick() because you need to leave room for collision

            var capabilityOptional = this.player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
            if (capabilityOptional.isEmpty()) return false;
            var capability = capabilityOptional.get();
            return capability.attractParasitesToggle;
        }

        @Override
        public boolean canContinueToUse() {
            if (parasite.getTarget() != null || parasite.distanceToSqr(this.player) < 10.0d) return false;  // This should be bigger than the number in ::tick() because you need to leave room for collision

            var capabilityOptional = this.player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
            if (capabilityOptional.isEmpty()) return false;
            var capability = capabilityOptional.get();
            return capability.attractParasitesToggle;
        }

        @Override
        public void tick() {
            // The key is to not cram everything into the player's position. We want parasites to be at the back of players.
            var playerPosition = this.player.position();
            var playerBackDirection = this.player.getDirection().getOpposite();
            var idealParasitePosition = playerPosition.add(Vec3.atLowerCornerOf(playerBackDirection.getNormal().multiply(5)));
            parasite.getNavigation().moveTo(idealParasitePosition.x(), idealParasitePosition.y(), idealParasitePosition.z(), speed);
        }
    }
}