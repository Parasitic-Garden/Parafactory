package com.seanlb.parafactory.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.ability.ParafactoryPacket;
import com.seanlb.parafactory.ability.ParasiteAbilityCapability;
import com.seanlb.parafactory.mixininterface.IParafactoryEvolutionManager;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import org.tdddd.epca.impl.overworld.data.EvolutionManager;
import org.tdddd.epca.impl.overworld.registry.ModSoundEvents;

@Mod.EventBusSubscriber(modid = Parafactory.MODID)
public class ParafactoryCommands {
    // It's very obvious that a command is a tree: every node represent an argument, and the command may branch and in the end reaches a leaf node.
    // The leaf node is the "executes" part.
    //
    // Here, every indentation represents one layer deeper into the tree.
    // Functions that are on the same level of indentation is parallel to each other; i.e., they are branches of the tree.
    //
    // This is the most terse and straightforward, smooth-brained code that I can come up with and I don't want a million wrappers around this.
    // Straightforward things are better.
    //
    //
    //
    // The command tree is drawn as follows:
    /*
     * /parafactory
     *              -> adaption_points
     *                                           -> set
     *                                                  -> <points> -> .executes
     *                                                              -> <player> -> .executes
     *                                           -> add
     *                                                  -> <points> -> .executes
     *                                                              -> <player> -> .executes
     *              -> biomass
     *                                           -> set
     *                                                  -> <points> -> .executes
     *                                                              -> <player> -> .executes
     *                                           -> add
     *                                                  -> <points> -> .executes
     *                                                              -> <player> -> .executes
     *              -> max_biomass
     *                                           -> set
     *                                                  -> <points> -> .executes
     *                                                              -> <player> -> .executes
     *                                           -> add
     *                                                  -> <points> -> .executes
     *                                                              -> <player> -> .executes
     *              -> max_hivemind_target_range
     *                                           -> set
     *                                                  -> <points> -> .executes
     *                                                              -> <player> -> .executes
     *                                           -> add
     *                                                  -> <points> -> .executes
     *                                                              -> <player> -> .executes
     *              -> parafactory_stage
     *                                           -> set
     *                                                  -> <points> -> .executes
     */

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("parafactory")
                        .then(Commands.literal("adaption_points")
                                .then(Commands.literal("set")
                                        .then(Commands.argument("points", IntegerArgumentType.integer(0, Integer.MAX_VALUE))
                                                .executes(context -> {
                                                    var player = context.getSource().getPlayer();
                                                    if (player == null) return -1;

                                                    var points = context.getArgument("points", Integer.class);
                                                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                    if (capabilityOptional.resolve().isEmpty()) return 0;

                                                    var capability = capabilityOptional.resolve().get();
                                                    capability.adaptionPoints = points;

                                                    var packet = new ParafactoryPacket();
                                                    packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateAdaptionPoints;
                                                    packet.adaptionPoints = capability.adaptionPoints;
                                                    Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                    return 1;
                                                })
                                                .then(Commands.argument("player", EntityArgument.player())
                                                        .executes(context -> {
                                                            var player = EntityArgument.getPlayer(context, "player");

                                                            var points = context.getArgument("points", Integer.class);  // @copypasta: same as above.
                                                            var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                            if (capabilityOptional.resolve().isEmpty()) return 0;

                                                            var capability = capabilityOptional.resolve().get();
                                                            capability.adaptionPoints = points;

                                                            var packet = new ParafactoryPacket();
                                                            packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateAdaptionPoints;
                                                            packet.adaptionPoints = capability.adaptionPoints;
                                                            Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                            return 1;
                                                        }))
                                        )
                                )
                                .then(Commands.literal("add")  // @copypasta: same as "set", except for += in place of =.
                                        .then(Commands.argument("points", IntegerArgumentType.integer(0, Integer.MAX_VALUE))
                                                .executes(context -> {
                                                    var player = context.getSource().getPlayer();
                                                    if (player == null) return -1;

                                                    var points = context.getArgument("points", Integer.class);
                                                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                    if (capabilityOptional.resolve().isEmpty()) return 0;

                                                    var capability = capabilityOptional.resolve().get();
                                                    capability.adaptionPoints += points;

                                                    var packet = new ParafactoryPacket();
                                                    packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateAdaptionPoints;
                                                    packet.adaptionPoints = capability.adaptionPoints;
                                                    Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                    return 1;
                                                })
                                                .then(Commands.argument("player", EntityArgument.player())
                                                        .executes(context -> {
                                                            var player = EntityArgument.getPlayer(context, "player");

                                                            var points = context.getArgument("points", Integer.class);
                                                            var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                            if (capabilityOptional.resolve().isEmpty()) return 0;

                                                            var capability = capabilityOptional.resolve().get();
                                                            capability.adaptionPoints += points;

                                                            var packet = new ParafactoryPacket();
                                                            packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateAdaptionPoints;
                                                            packet.adaptionPoints = capability.adaptionPoints;
                                                            Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                            return 1;
                                                        }))
                                        )
                                )
                        )

                        .then(Commands.literal("biomass")  // @copypasta: same as adaption_points.
                                .then(Commands.literal("set")
                                        .then(Commands.argument("biomass", IntegerArgumentType.integer(0, Integer.MAX_VALUE))
                                                .executes(context -> {
                                                    var player = context.getSource().getPlayer();
                                                    if (player == null) return -1;

                                                    var biomass = context.getArgument("biomass", Integer.class);
                                                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                    if (capabilityOptional.resolve().isEmpty()) return 0;

                                                    var capability = capabilityOptional.resolve().get();
                                                    capability.biomass = biomass;

                                                    var packet = new ParafactoryPacket();
                                                    packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateBiomass;
                                                    packet.biomass = capability.biomass;
                                                    Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                    return 1;
                                                })
                                                .then(Commands.argument("player", EntityArgument.player())
                                                        .executes(context -> {
                                                            var player = EntityArgument.getPlayer(context, "player");

                                                            var biomass = context.getArgument("biomass", Integer.class);
                                                            var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                            if (capabilityOptional.resolve().isEmpty()) return 0;

                                                            var capability = capabilityOptional.resolve().get();
                                                            capability.biomass = biomass;

                                                            var packet = new ParafactoryPacket();
                                                            packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateBiomass;
                                                            packet.biomass = capability.biomass;
                                                            Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                            return 1;
                                                        }))
                                        )
                                )
                                .then(Commands.literal("add")
                                        .then(Commands.argument("biomass", IntegerArgumentType.integer(0, Integer.MAX_VALUE))
                                                .executes(context -> {
                                                    var player = context.getSource().getPlayer();
                                                    if (player == null) return -1;

                                                    var biomass = context.getArgument("biomass", Integer.class);
                                                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                    if (capabilityOptional.resolve().isEmpty()) return 0;

                                                    var capability = capabilityOptional.resolve().get();
                                                    capability.biomass += biomass;

                                                    var packet = new ParafactoryPacket();
                                                    packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateBiomass;
                                                    packet.biomass = capability.biomass;
                                                    Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                    return 1;
                                                })
                                                .then(Commands.argument("player", EntityArgument.player())
                                                        .executes(context -> {
                                                            var player = EntityArgument.getPlayer(context, "player");

                                                            var biomass = context.getArgument("biomass", Integer.class);
                                                            var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                            if (capabilityOptional.resolve().isEmpty()) return 0;

                                                            var capability = capabilityOptional.resolve().get();
                                                            capability.biomass += biomass;

                                                            var packet = new ParafactoryPacket();
                                                            packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateBiomass;
                                                            packet.biomass = capability.biomass;
                                                            Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                            return 1;
                                                        }))
                                        )
                                )
                        )

                        .then(Commands.literal("max_biomass")  // @copypasta: same as adaption_points.
                                .then(Commands.literal("set")
                                        .then(Commands.argument("max_biomass", IntegerArgumentType.integer(0, Integer.MAX_VALUE))
                                                .executes(context -> {
                                                    var player = context.getSource().getPlayer();
                                                    if (player == null) return -1;

                                                    var maxBiomass = context.getArgument("max_biomass", Integer.class);
                                                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                    if (capabilityOptional.resolve().isEmpty()) return 0;

                                                    var capability = capabilityOptional.resolve().get();
                                                    capability.maxBiomass = maxBiomass;

                                                    var packet = new ParafactoryPacket();
                                                    packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateMaxBiomass;
                                                    packet.maxBiomass = capability.maxBiomass;
                                                    Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                    return 1;
                                                })
                                                .then(Commands.argument("player", EntityArgument.player())
                                                        .executes(context -> {
                                                            var player = EntityArgument.getPlayer(context, "player");

                                                            var maxBiomass = context.getArgument("max_biomass", Integer.class);
                                                            var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                            if (capabilityOptional.resolve().isEmpty()) return 0;

                                                            var capability = capabilityOptional.resolve().get();
                                                            capability.maxBiomass = maxBiomass;

                                                            var packet = new ParafactoryPacket();
                                                            packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateMaxBiomass;
                                                            packet.maxBiomass = capability.maxBiomass;
                                                            Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                            return 1;
                                                        }))
                                        )
                                )
                                .then(Commands.literal("add")
                                        .then(Commands.argument("max_biomass", IntegerArgumentType.integer(0, Integer.MAX_VALUE))
                                                .executes(context -> {
                                                    var player = context.getSource().getPlayer();
                                                    if (player == null) return -1;

                                                    var maxBiomass = context.getArgument("max_biomass", Integer.class);
                                                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                    if (capabilityOptional.resolve().isEmpty()) return 0;

                                                    var capability = capabilityOptional.resolve().get();
                                                    capability.maxBiomass += maxBiomass;

                                                    var packet = new ParafactoryPacket();
                                                    packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateMaxBiomass;
                                                    packet.maxBiomass = capability.maxBiomass;
                                                    Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                    return 1;
                                                })
                                                .then(Commands.argument("player", EntityArgument.player())
                                                        .executes(context -> {
                                                            var player = EntityArgument.getPlayer(context, "player");

                                                            var maxBiomass = context.getArgument("max_biomass", Integer.class);
                                                            var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                            if (capabilityOptional.resolve().isEmpty()) return 0;

                                                            var capability = capabilityOptional.resolve().get();
                                                            capability.maxBiomass += maxBiomass;

                                                            var packet = new ParafactoryPacket();
                                                            packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateMaxBiomass;
                                                            packet.maxBiomass = capability.maxBiomass;
                                                            Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                            return 1;
                                                        }))
                                        )
                                )
                        )

                        .then(Commands.literal("max_hivemind_target_range")  // @copypasta: same as adaption_points.
                                .then(Commands.literal("set")
                                        .then(Commands.argument("max_hivemind_target_range", IntegerArgumentType.integer(0, Integer.MAX_VALUE))
                                                .executes(context -> {
                                                    var player = context.getSource().getPlayer();
                                                    if (player == null) return -1;

                                                    var maxHivemindTargetRange = context.getArgument("max_hivemind_target_range", Integer.class);
                                                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                    if (capabilityOptional.resolve().isEmpty()) return 0;

                                                    var capability = capabilityOptional.resolve().get();
                                                    capability.maxHivemindTargetRange = maxHivemindTargetRange;

                                                    var packet = new ParafactoryPacket();
                                                    packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateMaxHivemindTargetRange;
                                                    packet.maxHivemindTargetRange = capability.maxHivemindTargetRange;
                                                    Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                    return 1;
                                                })
                                                .then(Commands.argument("player", EntityArgument.player())
                                                        .executes(context -> {
                                                            var player = EntityArgument.getPlayer(context, "player");

                                                            var maxHivemindTargetRange = context.getArgument("max_hivemind_target_range", Integer.class);
                                                            var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                            if (capabilityOptional.resolve().isEmpty()) return 0;

                                                            var capability = capabilityOptional.resolve().get();
                                                            capability.maxHivemindTargetRange = maxHivemindTargetRange;

                                                            var packet = new ParafactoryPacket();
                                                            packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateMaxHivemindTargetRange;
                                                            packet.maxHivemindTargetRange = capability.maxHivemindTargetRange;
                                                            Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                            return 1;
                                                        }))
                                        )
                                )
                                .then(Commands.literal("add")
                                        .then(Commands.argument("max_hivemind_target_range", IntegerArgumentType.integer(0, Integer.MAX_VALUE))
                                                .executes(context -> {
                                                    var player = context.getSource().getPlayer();
                                                    if (player == null) return -1;

                                                    var maxHivemindTargetRange = context.getArgument("max_hivemind_target_range", Integer.class);
                                                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                    if (capabilityOptional.resolve().isEmpty()) return 0;

                                                    var capability = capabilityOptional.resolve().get();
                                                    capability.maxHivemindTargetRange += maxHivemindTargetRange;

                                                    var packet = new ParafactoryPacket();
                                                    packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateMaxHivemindTargetRange;
                                                    packet.maxHivemindTargetRange = capability.maxHivemindTargetRange;
                                                    Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                    return 1;
                                                })
                                                .then(Commands.argument("player", EntityArgument.player())
                                                        .executes(context -> {
                                                            var player = EntityArgument.getPlayer(context, "player");

                                                            var maxHivemindTargetRange = context.getArgument("max_hivemind_target_range", Integer.class);
                                                            var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                            if (capabilityOptional.resolve().isEmpty()) return 0;

                                                            var capability = capabilityOptional.resolve().get();
                                                            capability.maxHivemindTargetRange += maxHivemindTargetRange;

                                                            var packet = new ParafactoryPacket();
                                                            packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateMaxHivemindTargetRange;
                                                            packet.maxHivemindTargetRange = capability.maxHivemindTargetRange;
                                                            Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                            return 1;
                                                        }))
                                        )
                                )
                        )

                        .then(Commands.literal("parafactory_stage")  // @copypasta: slightly different.
                                .then(Commands.literal("set")
                                        .then(Commands.argument("parafactory_stage", IntegerArgumentType.integer(-2, 10))
                                                .executes(context -> {
                                                    var level = context.getSource().getLevel();

                                                    var parafactoryStage = context.getArgument("parafactory_stage", Integer.class);
                                                    var evolutionManager = EvolutionManager.forDimension(level);
                                                    // stage is purely server-side, so we don't need to send any packets.

                                                    // On multiplayer servers, we don't want latecomers to decrease the stage. This is the least bad solution I can think of.
                                                    if (((IParafactoryEvolutionManager)evolutionManager).parafactory$getParafactoryStage() >= parafactoryStage) return 0;

                                                    ((IParafactoryEvolutionManager)evolutionManager).parafactory$setParafactoryStage(parafactoryStage);

                                                    for (var it : level.players()) {  // @copypasta: from EvolutionManager::notifyStageChange
                                                        it.sendSystemMessage(Component.translatable("epca.stage." + parafactoryStage), false);

                                                        switch (parafactoryStage) {
                                                            case 0: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE0.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 1: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE1.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 2: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE2.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 3: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE3.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 4: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE4.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 5: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE5.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 6: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE6.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 7: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE7.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 8: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE8.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 9: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE9.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 10: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE10.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            default: {}
                                                        }
                                                    }

                                                    return 1;
                                                })
                                        )
                                )
                                .then(Commands.literal("set_allowing_regression")
                                        .then(Commands.argument("parafactory_stage", IntegerArgumentType.integer(-2, 10))
                                                .executes(context -> {
                                                    var level = context.getSource().getLevel();

                                                    var parafactoryStage = context.getArgument("parafactory_stage", Integer.class);
                                                    var evolutionManager = EvolutionManager.forDimension(level);

                                                    ((IParafactoryEvolutionManager)evolutionManager).parafactory$setParafactoryStage(parafactoryStage);

                                                    for (var it : level.players()) {
                                                        it.sendSystemMessage(Component.translatable("epca.stage." + parafactoryStage), false);

                                                        switch (parafactoryStage) {
                                                            case 0: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE0.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 1: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE1.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 2: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE2.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 3: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE3.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 4: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE4.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 5: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE5.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 6: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE6.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 7: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE7.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 8: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE8.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 9: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE9.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            case 10: { level.playSound(null, it.getX(), it.getY(), it.getZ(), ModSoundEvents.PHASE10.get(), SoundSource.VOICE, 1.0F, 1.0F); break; }
                                                            default: {}
                                                        }
                                                    }

                                                    return 1;
                                                })
                                        )
                                )
                        )
        );
    }
}
