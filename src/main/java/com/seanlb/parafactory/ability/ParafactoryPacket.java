package com.seanlb.parafactory.ability;

import com.seanlb.parafactory.Config;
import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.blockentity.BiomassDissolverBlockEntity;
import com.seanlb.parafactory.blockentity.DimensionalWormholeProjectorBlockEntity;
import com.seanlb.parafactory.blockentity.HotPlateBlockEntity;
import com.seanlb.parafactory.mixininterface.IParafactoryEvolutionManager;
import com.seanlb.parafactory.mixininterface.IParasitePlayerFoodData;
import com.seanlb.parafactory.recipe.BiomassDissolverRecipe;
import com.seanlb.parafactory.recipe.DimensionalWormholeProjectorRecipe;
import com.seanlb.parafactory.recipe.EntityConsumingRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import org.tdddd.epca.impl.overworld.data.EvolutionManager;
import org.tdddd.epca.impl.overworld.registry.ModEntities;
import org.tdddd.epca.impl.overworld.registry.ModSoundEvents;
import org.tdddd.epca.impl.overworld.registry.entities.IParasite;

import java.util.ArrayList;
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
    public int adaptionPoints = -1;
    public int maxHivemindTargetRange = -1;
    public UUID consumeEntityTarget = UUID.randomUUID();
    public boolean attractParasiteToggle = false;

    public BlockPos biomassDissolverPosition = BlockPos.ZERO;
    public ArrayList<FluidStack> biomassDissolverFluidStorageFluidStacks = new ArrayList<>();
    public int biomassDissolverStoredEnergy = 0;
    public ItemStack biomassDissolverMobModel = ItemStack.EMPTY;
    public ResourceLocation biomassDissolverCurrentRecipeId = null;
    public int biomassDissolverRecipeProgressTicks = 0;

    public BlockPos hotPlatePosition = BlockPos.ZERO;
    public FluidStack hotPlateFluidStorage = FluidStack.EMPTY;
    public int hotPlateStoredEnergy = 0;

    public BlockPos dimensionalWormholeProjectorPosition = BlockPos.ZERO;
    public int dimensionalWormholeProjectorStoredEnergy = 0;
    public ResourceLocation dimensionalWormholeProjectorCurrentRecipeId = null;
    public ArrayList<Boolean> dimensionalWormholeProjectorRecipeParasiteSlots = new ArrayList<>();
    public int dimensionalWormholeProjectorRecipeProgressTicks = 0;

    public Map<ResourceLocation, Integer> damageAdaption = new HashMap<>();



    public ParafactoryPacket() {}
    public ParafactoryPacket(FriendlyByteBuf buffer) {
        this.type = buffer.readEnum(ParafactoryPacketType.class);

        switch (this.type) {
            case ServerToClient_Initialize: {
                this.biomass = buffer.readInt();
                this.maxBiomass = buffer.readInt();
                this.adaptionPoints = buffer.readInt();
                this.maxHivemindTargetRange = buffer.readInt();
                this.attractParasiteToggle = buffer.readBoolean();

                int count = buffer.readInt();
                for (int i = 0; i < count; i++)
                    this.damageAdaption.put(buffer.readResourceLocation(), buffer.readInt());

                break;
            }

            case ServerToClient_UpdateBiomass: {
                this.biomass = buffer.readInt();
                break;
            }

            case ServerToClient_UpdateMaxBiomass: {
                this.maxBiomass = buffer.readInt();
                break;
            }

            case ServerToClient_UpdateAdaptionPoints: {
                this.adaptionPoints = buffer.readInt();
                break;
            }

            case ServerToClient_UpdateMaxHivemindTargetRange: {
                this.maxHivemindTargetRange = buffer.readInt();
                break;
            }

            case ServerToClient_UpdateAttractParasitesToggle: {
                this.attractParasiteToggle = buffer.readBoolean();
                break;
            }

            case ServerToClient_SynchronizeBlockEntityData_BiomassDissolver: {
                this.biomassDissolverPosition = buffer.readBlockPos();

                int count = buffer.readInt();
                for (int i = 0; i < count; i++)
                    this.biomassDissolverFluidStorageFluidStacks.add(buffer.readFluidStack());

                this.biomassDissolverMobModel = buffer.readItem();
                this.biomassDissolverStoredEnergy = buffer.readInt();
                this.biomassDissolverRecipeProgressTicks = buffer.readInt();

                if (buffer.readBoolean())
                    this.biomassDissolverCurrentRecipeId = buffer.readResourceLocation();

                break;
            }

            case ServerToClient_SynchronizeBlockEntityData_HotPlate: {
                this.hotPlatePosition = buffer.readBlockPos();
                this.hotPlateFluidStorage = buffer.readFluidStack();
                this.hotPlateStoredEnergy = buffer.readInt();

                break;
            }

            case ServerToClient_SynchronizeBlockEntityData_DimensionalWormholeProjector: {
                this.dimensionalWormholeProjectorPosition = buffer.readBlockPos();
                this.dimensionalWormholeProjectorStoredEnergy = buffer.readInt();
                this.dimensionalWormholeProjectorRecipeProgressTicks = buffer.readInt();

                if (buffer.readBoolean()) {
                    this.dimensionalWormholeProjectorCurrentRecipeId = buffer.readResourceLocation();

                    int count = buffer.readInt();
                    for (int i = 0; i < count; i++)
                        this.dimensionalWormholeProjectorRecipeParasiteSlots.add(buffer.readBoolean());
                }

                break;
            }

            case ClientToServer_ConfigureAdaption: {
                int count = buffer.readInt();
                for (int i = 0; i < count; i++)
                    this.damageAdaption.put(buffer.readResourceLocation(), buffer.readInt());

                break;
            }

            case ClientToServer_ConsumeEntity: {
                this.consumeEntityTarget = buffer.readUUID();
                break;
            }

            case ClientToServer_HivemindTarget:
            case ClientToServer_SetAttractParasitesToggle:
            case ClientToServer_CloneInfestedSelf:
            case Undefined: {
                break;
            }

            default: { throw new AssertionError(); }
        }
    }



    public void toBytes(FriendlyByteBuf buffer) {
        if (this.type == null || this.type == ParafactoryPacketType.Undefined) {
            Parafactory.LOGGER.error("Someone is trying to serialize a ParafactoryPacket with .Undefined type. WTF?");
            buffer.writeEnum(ParafactoryPacketType.Undefined);
            return;
        }

        buffer.writeEnum(this.type);

        switch (this.type) {
            case ServerToClient_Initialize: {
                buffer.writeInt(this.biomass);
                buffer.writeInt(this.maxBiomass);
                buffer.writeInt(this.adaptionPoints);
                buffer.writeInt(this.maxHivemindTargetRange);
                buffer.writeBoolean(this.attractParasiteToggle);

                buffer.writeInt(this.damageAdaption.size());
                for (var entry : this.damageAdaption.entrySet()) {
                    buffer.writeResourceLocation(entry.getKey());
                    buffer.writeInt(entry.getValue());
                }

                break;
            }

            case ServerToClient_UpdateBiomass: {
                buffer.writeInt(this.biomass);
                break;
            }

            case ServerToClient_UpdateMaxBiomass: {
                buffer.writeInt(this.maxBiomass);
                break;
            }

            case ServerToClient_UpdateAdaptionPoints: {
                buffer.writeInt(this.adaptionPoints);
                break;
            }

            case ServerToClient_UpdateMaxHivemindTargetRange: {
                buffer.writeInt(this.maxHivemindTargetRange);
                break;
            }

            case ServerToClient_UpdateAttractParasitesToggle: {
                buffer.writeBoolean(this.attractParasiteToggle);
                break;
            }

            case ServerToClient_SynchronizeBlockEntityData_BiomassDissolver: {
                buffer.writeBlockPos(this.biomassDissolverPosition);

                buffer.writeInt(this.biomassDissolverFluidStorageFluidStacks.size());
                for (var stack : this.biomassDissolverFluidStorageFluidStacks)
                    buffer.writeFluidStack(stack);

                buffer.writeItemStack(this.biomassDissolverMobModel, true);
                buffer.writeInt(this.biomassDissolverStoredEnergy);
                buffer.writeInt(this.biomassDissolverRecipeProgressTicks);

                buffer.writeBoolean(this.biomassDissolverCurrentRecipeId != null);
                if (this.biomassDissolverCurrentRecipeId != null)
                    buffer.writeResourceLocation(this.biomassDissolverCurrentRecipeId);

                break;
            }

            case ServerToClient_SynchronizeBlockEntityData_HotPlate: {
                buffer.writeBlockPos(this.hotPlatePosition);
                buffer.writeFluidStack(this.hotPlateFluidStorage);
                buffer.writeInt(this.hotPlateStoredEnergy);

                break;
            }

            case ServerToClient_SynchronizeBlockEntityData_DimensionalWormholeProjector: {
                buffer.writeBlockPos(this.dimensionalWormholeProjectorPosition);
                buffer.writeInt(this.dimensionalWormholeProjectorStoredEnergy);
                buffer.writeInt(this.dimensionalWormholeProjectorRecipeProgressTicks);

                buffer.writeBoolean(this.dimensionalWormholeProjectorCurrentRecipeId != null);
                if (this.dimensionalWormholeProjectorCurrentRecipeId != null) {
                    buffer.writeResourceLocation(this.dimensionalWormholeProjectorCurrentRecipeId);

                    buffer.writeInt(this.dimensionalWormholeProjectorRecipeParasiteSlots.size());
                    for (var slot : this.dimensionalWormholeProjectorRecipeParasiteSlots)
                        buffer.writeBoolean(slot);
                }

                break;
            }

            case ClientToServer_ConfigureAdaption: {
                buffer.writeInt(this.damageAdaption.size());
                for (var entry : this.damageAdaption.entrySet()) {
                    buffer.writeResourceLocation(entry.getKey());
                    buffer.writeInt(entry.getValue());
                }

                break;
            }

            case ClientToServer_ConsumeEntity: {
                buffer.writeUUID(this.consumeEntityTarget);
                break;
            }

            case ClientToServer_HivemindTarget:
            case ClientToServer_SetAttractParasitesToggle:
            case ClientToServer_CloneInfestedSelf:
            case Undefined: {
                break;
            }

            default: { throw new AssertionError(); }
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
                case ServerToClient_Initialize: {  // remember to edit PlayerParasiticAbilityEventHandler::onPlayerLoggedIn.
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
                    capability.attractParasitesToggle = this.attractParasiteToggle;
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



                case ServerToClient_SynchronizeBlockEntityData_BiomassDissolver: {
                    assert isDirectionServerToClient;
                    var level = Minecraft.getInstance().level;
                    assert level != null;
                    var biomassDissolverBlockEntity = (BiomassDissolverBlockEntity)level.getBlockEntity(this.biomassDissolverPosition);
                    if (biomassDissolverBlockEntity == null) break;

                    biomassDissolverBlockEntity.energyStorage.setEnergy(this.biomassDissolverStoredEnergy);
                    for (int i = 0; i < this.biomassDissolverFluidStorageFluidStacks.size(); i++)
                        biomassDissolverBlockEntity.fluidStorage.fluidStacks.set(i, this.biomassDissolverFluidStorageFluidStacks.get(i));

                    biomassDissolverBlockEntity.mobModelSlot.setStackInSlot(0, this.biomassDissolverMobModel);
                    biomassDissolverBlockEntity.recipeProgressTicks = this.biomassDissolverRecipeProgressTicks;
                    biomassDissolverBlockEntity.currentRecipe = (BiomassDissolverRecipe)level.getRecipeManager().byKey(this.biomassDissolverCurrentRecipeId).orElse(null);

                    break;
                }

                case ServerToClient_SynchronizeBlockEntityData_HotPlate: {
                    assert isDirectionServerToClient;
                    var level = Minecraft.getInstance().level;
                    assert level != null;
                    var hotPlateBlockEntity = (HotPlateBlockEntity)level.getBlockEntity(this.hotPlatePosition);
                    if (hotPlateBlockEntity == null) break;

                    hotPlateBlockEntity.energyStorage.setEnergy(this.hotPlateStoredEnergy);
                    hotPlateBlockEntity.fluidStorage.fluidStacks.set(0, this.hotPlateFluidStorage);

                    break;
                }

                case ServerToClient_SynchronizeBlockEntityData_DimensionalWormholeProjector: {
                    assert isDirectionServerToClient;
                    var level = Minecraft.getInstance().level;
                    assert level != null;
                    var dimensionalWormholeProjectorBlockEntity = (DimensionalWormholeProjectorBlockEntity)level.getBlockEntity(this.dimensionalWormholeProjectorPosition);
                    if (dimensionalWormholeProjectorBlockEntity == null) break;

                    dimensionalWormholeProjectorBlockEntity.energyStorage.setEnergy(this.dimensionalWormholeProjectorStoredEnergy);
                    dimensionalWormholeProjectorBlockEntity.recipeProgressTicks = this.dimensionalWormholeProjectorRecipeProgressTicks;
                    dimensionalWormholeProjectorBlockEntity.currentRecipe = (DimensionalWormholeProjectorRecipe)level.getRecipeManager().byKey(this.dimensionalWormholeProjectorCurrentRecipeId).orElse(null);

                    if (dimensionalWormholeProjectorBlockEntity.currentRecipe == null) break;
                    if (dimensionalWormholeProjectorBlockEntity.currentRecipe.parasiteMemberCandidates.size() != this.dimensionalWormholeProjectorRecipeParasiteSlots.size()) break;
                    dimensionalWormholeProjectorBlockEntity.parasiteSlotFilledStatus.clear();
                    dimensionalWormholeProjectorBlockEntity.parasiteSlotFilledStatus.addAll(this.dimensionalWormholeProjectorRecipeParasiteSlots);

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

                   var lineDeltaVector   = player.getViewVector(1).scale(capability.maxHivemindTargetRange);
                    var lineStartPosition = player.getEyePosition(1);
                    var lineEndPosition   = lineStartPosition.add(lineDeltaVector);
                    var pruningArea       = player.getBoundingBox().expandTowards(lineDeltaVector).inflate(1);
                    var hitResult = ProjectileUtil.getEntityHitResult(player, lineStartPosition, lineEndPosition, pruningArea,
                            (entity) -> entity instanceof LivingEntity livingEntity && !IParasite.isParasiteByTagOrInterface(livingEntity),
                            capability.maxHivemindTargetRange * capability.maxHivemindTargetRange);
                    if (hitResult == null) break;

                    var targetEntity = hitResult.getEntity();  // @cleanup: technically we don't need this because the predicate in ProjectileUtil::getEntityHitResult is already covering this case.
                    if (!(targetEntity instanceof LivingEntity targetLivingEntity) || targetEntity instanceof IParasite) {
                        player.displayClientMessage(Component.translatable("message.parafactory.hivemind_target.cannot_target"), true);
                        break;
                    }

                    targetLivingEntity.getPersistentData().putUUID("parafactory_player_participated_kill", player.getUUID());  // So we can read it later and decide whether the mob should drop loot when it is infested.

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

                    var targetSearchArea = new AABB(player.blockPosition()).inflate(3);
                    var matchedEntities = level.getEntities(player, targetSearchArea, entity -> entity.getUUID().equals(this.consumeEntityTarget));
                    if (matchedEntities.isEmpty()) break;  // Technically this should not happen.
                    var targetEntity = matchedEntities.get(0);

                    var entityContainer = new EntityConsumingRecipe.EntityConsumingRecipeContainer();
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

                    // @note: we are allowing you to consume any amount you want.

                    var foodData = player.getFoodData();
                    assert foodData instanceof IParasitePlayerFoodData;
                    ((IParasitePlayerFoodData)foodData).parafactory$addBiomassGain(recipe.biomass);  // No need to send packet. It will be handled in Player::tick.
                    targetEntity.discard();

                    level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS);
                    break;
                }

                case ClientToServer_CloneInfestedSelf: {
                    assert !isDirectionServerToClient;
                    var player = context.getSender();
                    assert player != null;

                    var level = player.level();
                    assert level instanceof ServerLevel;

                    var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
                    if (capabilityOptional.isEmpty()) break;
                    var capability = capabilityOptional.get();
                    if (capability.biomass < Config.cloneInfestedSelfBiomassCost) {
                        player.displayClientMessage(Component.translatable("message.parafactory.clone_infested_self.insufficient_biomass", Config.cloneInfestedSelfBiomassCost), true);
                        break;
                    }

                    capability.biomass -= Config.cloneInfestedSelfBiomassCost;
                    level.playSound(null, player.blockPosition(), ModSoundEvents.SMALL_EXPLOSION.get(), SoundSource.PLAYERS);

                    var infestedPlayerClone = ModEntities.INFESTED_PLAYER.get().create(level);
                    if (infestedPlayerClone == null) break;
                    infestedPlayerClone.copyFromPlayer(player);
                    infestedPlayerClone.setPos(player.position());
                    level.addFreshEntity(infestedPlayerClone);

                    var packet = new ParafactoryPacket();
                    packet.type = ParafactoryPacketType.ServerToClient_UpdateBiomass;
                    packet.biomass = capability.biomass;
                    Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
                }

                case Undefined: {
                    Parafactory.LOGGER.error("Received a ParafactoryPacket with ParafactoryPacketType.Undefined. That is, there is a failure with discriminated union. This should not happen, and you should consider reporting this issue.");
                    break;
                }
                default: { throw new AssertionError(); }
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

        ServerToClient_SynchronizeBlockEntityData_BiomassDissolver,
        ServerToClient_SynchronizeBlockEntityData_HotPlate,
        ServerToClient_SynchronizeBlockEntityData_DimensionalWormholeProjector,

        ClientToServer_ConfigureAdaption,
        ClientToServer_HivemindTarget,
        ClientToServer_SetAttractParasitesToggle,
        ClientToServer_ConsumeEntity,
        ClientToServer_CloneInfestedSelf,
    }
}
