package com.seanlb.parafactory.mixin;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.tdddd.epca.impl.overworld.registry.entities.IParasite;
import tschipp.carryon.Constants;
import tschipp.carryon.common.carry.CarryOnData;
import tschipp.carryon.common.carry.CarryOnDataManager;
import tschipp.carryon.common.carry.PickupHandler;
import tschipp.carryon.common.config.ListHandler;
import tschipp.carryon.common.pickupcondition.PickupCondition;
import tschipp.carryon.common.pickupcondition.PickupConditionHandler;
import tschipp.carryon.common.scripting.CarryOnScript;
import tschipp.carryon.common.scripting.ScriptManager;
import tschipp.carryon.networking.clientbound.ClientboundStartRidingPacket;
import tschipp.carryon.platform.Services;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import static tschipp.carryon.common.carry.PickupHandler.canCarryGeneral;

@Mixin(value = PickupHandler.class, remap = false)
public abstract class MixinPickupHandler {
    /**
     * @author seanlb
     * @reason I don't know how to overwrite nop
     */
    @Overwrite
    public static boolean tryPickupEntity(ServerPlayer player, Entity entity, @Nullable Function<Entity, Boolean> pickupCallback) {
        if (!canCarryGeneral(player, entity.position())) {
            return false;
        } else if (entity.invulnerableTime != 0) {
            return false;
        } else if (entity.isRemoved()) {
            return false;
        } else {
            if (entity instanceof TamableAnimal) {
                TamableAnimal tame = (TamableAnimal) entity;
                UUID owner = tame.getOwnerUUID();
                UUID playerID = player.getGameProfile().getId();
                if (owner != null && !owner.equals(playerID)) {
                    return false;
                }
            }

            if (!ListHandler.isPermitted(entity)) {
                if (!(entity instanceof AgeableMob)) {
                    return false;
                }

                AgeableMob ageableMob = (AgeableMob) entity;
                if (!Constants.COMMON_CONFIG.settings.allowBabies || ageableMob.getAge() >= 0 && !ageableMob.isBaby()) {
                    return false;
                }
            }

            if (!player.isCreative()) {
                // @changed
                if (!(entity instanceof IParasite) && !Constants.COMMON_CONFIG.settings.pickupHostileMobs && entity.getType().getCategory() == MobCategory.MONSTER) {
                    return false;
                }

                // @changed
                if (!(entity instanceof IParasite) && Constants.COMMON_CONFIG.settings.maxEntityHeight < (double) entity.getBbHeight() || Constants.COMMON_CONFIG.settings.maxEntityWidth < (double) entity.getBbWidth()) {
                    return false;
                }
            }

            Optional<PickupCondition> cond = PickupConditionHandler.getPickupCondition(entity);
            if (cond.isPresent() && !((PickupCondition) cond.get()).isFulfilled(player)) {
                return false;
            } else {
                boolean doPickup = pickupCallback == null ? true : (Boolean) pickupCallback.apply(entity);
                if (!doPickup) {
                    return false;
                } else {
                    CarryOnData carry = CarryOnDataManager.getCarryData(player);
                    Optional<CarryOnScript> result = ScriptManager.inspectEntity(entity);
                    if (result.isPresent()) {
                        CarryOnScript script = (CarryOnScript) result.get();
                        if (!script.fulfillsConditions(player)) {
                            return false;
                        }

                        carry.setActiveScript(script);
                    }

                    if (entity instanceof Player) {
                        Player otherPlayer = (Player) entity;
                        if (!Constants.COMMON_CONFIG.settings.pickupPlayers) {
                            return false;
                        } else if (!player.isCreative() && otherPlayer.isCreative()) {
                            return false;
                        } else {
                            otherPlayer.ejectPassengers();
                            otherPlayer.stopRiding();
                            if (result.isPresent()) {
                                String cmd = ((CarryOnScript) result.get()).scriptEffects().commandInit();
                                if (!cmd.isEmpty()) {
                                    Commands var16 = player.getServer().getCommands();
                                    CommandSourceStack var17 = player.getServer().createCommandSourceStack();
                                    String var18 = player.getGameProfile().getName();
                                    var16.performPrefixedCommand(var17, "/execute as " + var18 + " run " + cmd);
                                }
                            }

                            otherPlayer.startRiding(player);
                            Services.PLATFORM.sendPacketToPlayer(Constants.PACKET_ID_START_RIDING, new ClientboundStartRidingPacket(otherPlayer.getId(), true), player);
                            carry.setCarryingPlayer();
                            player.swing(InteractionHand.MAIN_HAND, true);
                            player.level().playSound((Player) null, player.getOnPos(), SoundEvents.ARMOR_EQUIP_GENERIC, SoundSource.AMBIENT, 1.0F, 0.5F);
                            CarryOnDataManager.setCarryData(player, carry);
                            return true;
                        }
                    } else {
                        entity.ejectPassengers();
                        entity.stopRiding();
                        if (entity instanceof Animal) {
                            Animal animal = (Animal) entity;
                            animal.dropLeash(true, true);
                        }

                        if (result.isPresent()) {
                            String cmd = ((CarryOnScript) result.get()).scriptEffects().commandInit();
                            if (!cmd.isEmpty()) {
                                Commands var10000 = player.getServer().getCommands();
                                CommandSourceStack var10001 = player.getServer().createCommandSourceStack();
                                String var10002 = player.getGameProfile().getName();
                                var10000.performPrefixedCommand(var10001, "/execute as " + var10002 + " run " + cmd);
                            }
                        }

                        carry.setEntity(entity);
                        entity.remove(Entity.RemovalReason.UNLOADED_WITH_PLAYER);
                        player.level().playSound((Player) null, player.getOnPos(), SoundEvents.ARMOR_EQUIP_GENERIC, SoundSource.AMBIENT, 1.0F, 0.5F);
                        CarryOnDataManager.setCarryData(player, carry);
                        player.swing(InteractionHand.MAIN_HAND, true);
                        return true;
                    }
                }
            }
        }
    }
}
