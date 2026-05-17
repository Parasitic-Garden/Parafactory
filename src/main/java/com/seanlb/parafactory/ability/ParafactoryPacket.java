package com.seanlb.parafactory.ability;

import com.seanlb.parafactory.Config;
import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.mixininterface.IParafactoryEvolutionManager;
import com.seanlb.parafactory.mixininterface.IParasitePlayerFoodData;
import com.seanlb.parafactory.recipe.EntityConsumingRecipe;
import com.seanlb.parafactory.recipe.EntityContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import org.tdddd.epca.impl.data.EvolutionManager;
import org.tdddd.epca.impl.entity.IParasite;
import org.tdddd.epca.impl.sounds.ModSoundEvents;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

// This is the only packet in this mod.
// This is a fat struct (which means that it contains everything even if some fields are not applicable).
//
// Now, we are allocating memory for & sending/receiving everything inside the class whenever a packet is created. This is obviously not necessary.
// If this significantly tanks network latency, we will change ParafactoryPacket::toBytes and Parafactory::fromBytes (<init>)
// to let them send / receive different fields based on the ParafactoryPacket::Type.
public class ParafactoryPacket {
    public ParafactoryPacketType type = ParafactoryPacketType.Undefined;
    public int biomass = -1;
    public int maxBiomass = -1;
    public Map<ResourceLocation, Integer> damageAdaption = new HashMap<>();
    public int adaptionPoints = -1;
    public UUID hivemindTargetEntityUuid = UUID.randomUUID();
    public int maxHivemindTargetRange = -1;
    public UUID consumeEntityTarget = UUID.randomUUID();
    public boolean attractParasiteToggle = false;

    public ParafactoryPacket() {}

    public ParafactoryPacket(FriendlyByteBuf buffer) {
        this.type = buffer.readEnum(ParafactoryPacketType.class);
        this.biomass = buffer.readInt();
        this.maxBiomass = buffer.readInt();
        this.adaptionPoints = buffer.readInt();
        this.hivemindTargetEntityUuid = buffer.readUUID();
        this.maxHivemindTargetRange = buffer.readInt();
        this.consumeEntityTarget = buffer.readUUID();
        this.attractParasiteToggle = buffer.readBoolean();

        var damageAdaptionEntryCount = buffer.readInt();
        for (int i = 0; i < damageAdaptionEntryCount; i++) this.damageAdaption.put(buffer.readResourceLocation(), buffer.readInt());
    }

    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeEnum(this.type);
        buffer.writeInt(this.biomass);
        buffer.writeInt(this.maxBiomass);
        buffer.writeInt(this.adaptionPoints);
        buffer.writeUUID(this.hivemindTargetEntityUuid);
        buffer.writeInt(this.maxHivemindTargetRange);
        buffer.writeUUID(this.consumeEntityTarget);
        buffer.writeBoolean(this.attractParasiteToggle);

        buffer.writeInt(this.damageAdaption.size());
        for (var it : this.damageAdaption.entrySet()) {
            buffer.writeResourceLocation(it.getKey());
            buffer.writeInt(it.getValue());
        }
    }

    public static void sendInitPacketToPlayer(Player player) {
        var level = player.level();
        if (level.isClientSide()) return;

        var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
        if (capabilityOptional.isEmpty()) return;
        var capability = capabilityOptional.get();

        var packet = new ParafactoryPacket();
        packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_Initialize;
        packet.biomass = capability.biomass;
        packet.maxBiomass = capability.maxBiomass;
        packet.adaptionPoints = capability.adaptionPoints;
        packet.maxHivemindTargetRange = capability.maxHivemindTargetRange;
        packet.attractParasiteToggle = capability.attractParasitesToggle;
        // if the map is empty, initialize it.
        for (var it : level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).registryKeySet()) {
            var location = it.location();
            if (!capability.damageAdaption.containsKey(location)) capability.damageAdaption.put(location, 0);
        }
        packet.damageAdaption = capability.damageAdaption;

        Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer) player), packet);
    }

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        contextSupplier.get().enqueueWork(() -> {
            var context = contextSupplier.get();
            var direction = context.getDirection();
            var isDirectionServerToClient = direction.getReceptionSide().isClient();

            // most of these should have some form of data validation, but considering that this mod is specially made for the modpack, it's not very necessary.
            // @warn: For future programmers who want to separate out some functions out of this mod, please remember to add data validation.
            switch (this.type) {
                case ServerToClient_Initialize: {  // remember to edit PlayerEventHandler::onPlayerLoggedIn.
                    assert isDirectionServerToClient;
                    var player = Minecraft.getInstance().player;
                    assert player != null;
                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
                    if (capabilityOptional.isEmpty()) break;
                    var capability = capabilityOptional.get();

                    capability.biomass = this.biomass;
                    capability.maxBiomass = this.maxBiomass;
                    capability.damageAdaption.putAll(this.damageAdaption);
                    capability.adaptionPoints = this.adaptionPoints;
                    capability.maxHivemindTargetRange = this.maxHivemindTargetRange;
                    break;
                }

                case ServerToClient_UpdateBiomass: {
                    assert isDirectionServerToClient;
                    var player = Minecraft.getInstance().player;
                    assert player != null;
                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                    capabilityOptional.ifPresent(capability -> capability.biomass = this.biomass);
                    break;
                }

                case ServerToClient_UpdateMaxBiomass: {
                    assert isDirectionServerToClient;
                    var player = Minecraft.getInstance().player;
                    assert player != null;
                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                    capabilityOptional.ifPresent(capability -> capability.maxBiomass = this.maxBiomass);
                    break;
                }

                case ServerToClient_UpdateAdaptionPoints: {
                    assert isDirectionServerToClient;
                    var player = Minecraft.getInstance().player;
                    assert player != null;
                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                    capabilityOptional.ifPresent(capability -> capability.adaptionPoints = this.adaptionPoints);
                    break;
                }

                case ServerToClient_UpdateMaxHivemindTargetRange: {
                    assert isDirectionServerToClient;
                    var player = Minecraft.getInstance().player;
                    assert player != null;
                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                    capabilityOptional.ifPresent(capability -> capability.maxHivemindTargetRange = this.maxHivemindTargetRange);
                    break;
                }

                case ServerToClient_UpdateAttractParasitesToggle: {
                    assert isDirectionServerToClient;
                    var player = Minecraft.getInstance().player;
                    assert player != null;
                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                    capabilityOptional.ifPresent(capability -> capability.attractParasitesToggle = this.attractParasiteToggle);
                    break;
                }



                case ClientToServer_ConfigureAdaption: {
                    assert !isDirectionServerToClient;
                    var player = context.getSender();
                    assert player != null;
                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
                    capabilityOptional.ifPresent(capability -> capability.damageAdaption.putAll(this.damageAdaption));
                    break;
                }

                case ClientToServer_HivemindTarget: {
                    assert !isDirectionServerToClient;
                    var player = context.getSender();
                    assert player != null;
                    var level = player.level();
                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
                    if (capabilityOptional.isEmpty()) break;
                    var capability = capabilityOptional.get();

                    var targetSearchArea = new AABB(player.blockPosition()).inflate(capability.maxHivemindTargetRange);
                    var matchedEntities = level.getEntities(player, targetSearchArea, entity -> entity.getUUID().equals(this.hivemindTargetEntityUuid));
                    if (matchedEntities.isEmpty()) {
                        player.displayClientMessage(Component.translatable("message.parafactory.hivemind_target.out_of_range", capability.maxHivemindTargetRange), true);
                        break;
                    }
                    var targetEntity = matchedEntities.get(0);
                    if (!(targetEntity instanceof LivingEntity targetLivingEntity)) {
                        player.displayClientMessage(Component.translatable("message.parafactory.hivemind_target.cannot_target"), true);
                        break;
                    }

                    // @copypasta: from MixinParasiteAttractionManager.
                    var radius = Config.parasiteHelpPlayerRadius;
                    var area = new AABB(player.blockPosition()).inflate(radius);
                    var parasitesInRange = level.getEntitiesOfClass(Mob.class, area, (entity) -> entity instanceof IParasite && entity.isAlive());
                    var gatherCount = 0;
                    for (var it : parasitesInRange) {
                        if (!(it instanceof IParasite)) continue;

                        it.getNavigation().moveTo(targetEntity.getX(), targetEntity.getY(), targetEntity.getZ(), Config.parasiteHelpPlayerMoveSpeed);
                        it.setTarget(targetLivingEntity);
                        gatherCount++;
                    }
                    player.displayClientMessage(Component.translatable("message.parafactory.hivemind_target.gather_success", gatherCount, targetEntity.getDisplayName()), true);

                    level.playSound(null, player.blockPosition(), ModSoundEvents.INFESTED_ENDERMAN_SCREAM.get(), SoundSource.PLAYERS);

                    break;
                }

                case ClientToServer_SetAttractParasitesToggle: {
                    assert !isDirectionServerToClient;
                    var player = context.getSender();
                    assert player != null;
                    var level = player.level();

                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
                    if (capabilityOptional.isEmpty()) break;
                    var capability = capabilityOptional.get();

                    assert level instanceof ServerLevel;
                    var evolutionManager = EvolutionManager.forDimension((ServerLevel)level);

                    var newToggleValue = capability.attractParasitesToggle;
                    // We are not doing an early out here because we want to send the sync packet with player REGARDLESS OF whether the player can toggle.
                    // This will ensure that the server and the client will 100% agree upon the state of toggle.
                    if (((IParafactoryEvolutionManager)evolutionManager).parafactory$getParafactoryStage() < Config.attractParasitesEvolutionStage)
                        player.displayClientMessage(Component.translatable("message.parafactory.attract_parasites.insufficient_evolution_stage", Config.attractParasitesEvolutionStage), true);
                    else {
                        newToggleValue = !newToggleValue;
                        if (newToggleValue) {
                            player.displayClientMessage(Component.translatable("message.parafactory.attract_parasites.enabled"), true);
                            level.playSound(null, player.blockPosition(), ModSoundEvents.INFESTED_ENDERMAN_SCREAM.get(), SoundSource.PLAYERS);
                        } else
                            player.displayClientMessage(Component.translatable("message.parafactory.attract_parasites.disabled"), true);
                    }

                    capability.attractParasitesToggle = newToggleValue;

                    var packet = new ParafactoryPacket();
                    packet.type = ParafactoryPacketType.ServerToClient_UpdateAttractParasitesToggle;
                    packet.attractParasiteToggle = newToggleValue;
                    Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);

                    break;
                }

                case ClientToServer_ConsumeEntity: {
                    assert !isDirectionServerToClient;
                    var player = context.getSender();
                    assert player != null;
                    var level = player.level();
//                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
//                    if (capabilityOptional.isEmpty()) break;
//                    var capability = capabilityOptional.get();

                    // lol this place doesn't even use capability
                    var targetSearchArea = new AABB(player.blockPosition()).inflate(3);
                    var matchedEntities = level.getEntities(player, targetSearchArea, entity -> entity.getUUID().equals(this.consumeEntityTarget));
                    if (matchedEntities.isEmpty()) break;  // Technically this should not happen.
                    var targetEntity = matchedEntities.get(0);

                    var entityContainer = new EntityContainer();
                    entityContainer.entities.add(targetEntity);
                    var recipeOptional = level.getRecipeManager().getRecipeFor(EntityConsumingRecipe.TYPE, entityContainer, level);
                    if (recipeOptional.isEmpty()) {
                        player.displayClientMessage(Component.translatable("message.parafactory.entity_consuming.recipe_not_found", targetEntity.getDisplayName()), true);
                        break;
                    }
                    var recipe = recipeOptional.get();

                    assert level instanceof ServerLevel;
                    var evolutionManager = EvolutionManager.forDimension((ServerLevel)level);
                    if (evolutionManager.getStage() < recipe.evolutionStageRequirement) {
                        player.displayClientMessage(Component.translatable("message.parafactory.entity_consuming.insufficient_evolution_stage", targetEntity.getDisplayName(), recipe.evolutionStageRequirement), true);
                        break;
                    }

                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
                    if (capabilityOptional.isEmpty()) break;
                    var capability = capabilityOptional.get();
                    if (capability.maxBiomass < capability.biomass + recipe.biomass) {
                        player.displayClientMessage(Component.translatable("message.parafactory.entity_consuming.biomass_full"), true);
                        break;
                    }

                    var foodData = player.getFoodData();
                    assert foodData instanceof IParasitePlayerFoodData;
                    ((IParasitePlayerFoodData)foodData).parafactory$addBiomassGain(recipe.biomass);  // No need to send packet. It will be handled in Player::tick.
                    targetEntity.discard();

                    level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS);
                    break;
                }

                case Undefined: default: { assert false; }
            }
        });
        contextSupplier.get().setPacketHandled(true);
    }

    public enum ParafactoryPacketType {
        Undefined,

        ServerToClient_Initialize,  // @note: We don't really need this? Can't we spam small packets?

        ServerToClient_UpdateBiomass,
        ServerToClient_UpdateMaxBiomass,
        ServerToClient_UpdateAdaptionPoints,
        ServerToClient_UpdateMaxHivemindTargetRange,
        ServerToClient_UpdateAttractParasitesToggle,

        ClientToServer_ConfigureAdaption,
        ClientToServer_HivemindTarget,
        ClientToServer_SetAttractParasitesToggle,
        ClientToServer_ConsumeEntity,
    }
}
