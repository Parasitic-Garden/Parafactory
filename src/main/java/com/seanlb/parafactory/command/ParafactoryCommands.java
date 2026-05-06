package com.seanlb.parafactory.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.ability.ParafactoryPacket;
import com.seanlb.parafactory.ability.ParasiteAbilityCapability;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber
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
     *                                                     -> <points> -> .executes
     *                                                                 -> <player> -> .executes
     *              -> biomass
     *                                           -> set
     *                                                  -> <points> -> .executes
     *                                                              -> <player> -> .executes
     *                                           -> add
     *                                                     -> <points> -> .executes
     *                                                                 -> <player> -> .executes
     *              -> max_biomass
     *                                           -> set
     *                                                  -> <points> -> .executes
     *                                                              -> <player> -> .executes
     *                                           -> add
     *                                                     -> <points> -> .executes
     *                                                                 -> <player> -> .executes
     *              -> max_hivemind_target_range
     *                                           -> set
     *                                                  -> <points> -> .executes
     *                                                              -> <player> -> .executes
     *                                           -> add
     *                                                     -> <points> -> .executes
     *                                                                 -> <player> -> .executes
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
                                                            var player = context.getArgument("player", ServerPlayer.class);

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
                                                            var player = context.getArgument("player", ServerPlayer.class);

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
                                                            var player = context.getArgument("player", ServerPlayer.class);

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
                                                            var player = context.getArgument("player", ServerPlayer.class);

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

                                                    var max_biomass = context.getArgument("max_biomass", Integer.class);
                                                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                    if (capabilityOptional.resolve().isEmpty()) return 0;

                                                    var capability = capabilityOptional.resolve().get();
                                                    capability.maxBiomass = max_biomass;

                                                    var packet = new ParafactoryPacket();
                                                    packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateMaxBiomass;
                                                    packet.maxBiomass = capability.maxBiomass;
                                                    Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                    return 1;
                                                })
                                                .then(Commands.argument("player", EntityArgument.player())
                                                        .executes(context -> {
                                                            var player = context.getArgument("player", ServerPlayer.class);

                                                            var max_biomass = context.getArgument("max_biomass", Integer.class);
                                                            var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                            if (capabilityOptional.resolve().isEmpty()) return 0;

                                                            var capability = capabilityOptional.resolve().get();
                                                            capability.maxBiomass = max_biomass;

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

                                                    var max_biomass = context.getArgument("max_biomass", Integer.class);
                                                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                    if (capabilityOptional.resolve().isEmpty()) return 0;

                                                    var capability = capabilityOptional.resolve().get();
                                                    capability.maxBiomass += max_biomass;

                                                    var packet = new ParafactoryPacket();
                                                    packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateMaxBiomass;
                                                    packet.maxBiomass = capability.maxBiomass;
                                                    Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                                                    return 1;
                                                })
                                                .then(Commands.argument("player", EntityArgument.player())
                                                        .executes(context -> {
                                                            var player = context.getArgument("player", ServerPlayer.class);

                                                            var max_biomass = context.getArgument("max_biomass", Integer.class);
                                                            var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                                                            if (capabilityOptional.resolve().isEmpty()) return 0;

                                                            var capability = capabilityOptional.resolve().get();
                                                            capability.maxBiomass += max_biomass;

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
                                                            var player = context.getArgument("player", ServerPlayer.class);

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
                                                            var player = context.getArgument("player", ServerPlayer.class);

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
        );
    }
}
