package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.ability.ParafactoryPacket;
import com.seanlb.parafactory.recipe.DimensionalWormholeProjectorRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

public class DimensionalWormholeProjectorBlockEntity extends BlockEntity implements MenuProvider, ISynchronizedParafactoryBlockEntity {
    public DimensionalWormholeProjectorBlockEntity(BlockPos blockPosition, BlockState blockState) { super(Parafactory.DIMENSIONAL_WORMHOLE_PROJECTOR_BLOCK_ENTITY.get(), blockPosition, blockState); }

    @Override public @NotNull Component getDisplayName() { return Component.translatable("block.parafactory.dimensional_wormhole_projector"); }
    @Override public @Nullable AbstractContainerMenu createMenu(int windowId, @NotNull Inventory playerInventory, @NotNull Player player) { return new DimensionalWormholeProjectorMenu(windowId, playerInventory, this); }



    public final ParafactoryEnergyStorage energyStorage = new ParafactoryEnergyStorage(this, 2_000_000_000, 100_000_000);
    public final LazyOptional<IEnergyStorage> energyCapability = LazyOptional.of(() -> this.energyStorage);

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull final Capability<T> capability, final @Nullable Direction side) {
        if (capability == ForgeCapabilities.ENERGY) return this.energyCapability.cast();

        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        this.energyCapability.invalidate();
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);

        tag.put("parafactory_energy", this.energyStorage.serializeNBT());

        if (this.currentRecipe != null) {
            tag.putString("parafactory_recipe_id", this.currentRecipe.id.toString());
            tag.putInt("parafactory_recipe_progress", this.recipeProgressTicks);

            var parasiteSlots = new ArrayList<Byte>();
            for (var it : this.parasiteSlotFilledStatus) parasiteSlots.add((byte)(it ? 1 : 0));
            tag.put("parafactory_parasite_slot_status", new ByteArrayTag(parasiteSlots));
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();

        if (this.level == null || this.level.isClientSide()) return;
        if (this.pendingPersistenceTag == null) return;

        this.energyStorage.deserializeNBT(this.pendingPersistenceTag.get("parafactory_energy"));

        if (this.pendingPersistenceTag.contains("parafactory_recipe_id")) {
            this.currentRecipe = (DimensionalWormholeProjectorRecipe)this.level.getRecipeManager().byKey(ResourceLocation.parse(this.pendingPersistenceTag.getString("parafactory_recipe_id"))).orElse(null);
            if (this.currentRecipe == null) {  // This should not happen because the recipe id should be the same; but you know, sometimes Minecraft is weird.
                Parafactory.LOGGER.warn("Dimensional Wormhole Projector failed to load saved recipe with id {}, it does not exist???", this.pendingPersistenceTag.getString("parafactory_recipe_id"));
                this.pendingPersistenceTag = null;
                return;
            }

            var parasiteSlotsTag = this.pendingPersistenceTag.getByteArray("parafactory_parasite_slot_status");
            if (this.currentRecipe.parasiteMemberCandidates.size() != parasiteSlotsTag.length) {
                Parafactory.LOGGER.warn("""
                Dimensional Wormhole Projector failed to load saved recipe with id {}, because the saved parasite list size is not the same???
                Expected length is {}, but the saved data has length {}.
                """, this.pendingPersistenceTag.getString("parafactory_recipe_id"), this.currentRecipe.parasiteMemberCandidates.size(), parasiteSlotsTag.length);
                this.currentRecipe = null;
                this.pendingPersistenceTag = null;
                return;
            }

            this.recipeProgressTicks = this.pendingPersistenceTag.getInt("parafactory_recipe_progress");

            this.parasiteSlotFilledStatus.clear();  // @cleanup: might not be necessary.
            for (byte it : parasiteSlotsTag) this.parasiteSlotFilledStatus.add(it != 0);
        }

        this.pendingPersistenceTag = null;
    }
    public @Nullable CompoundTag pendingPersistenceTag = null;
    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        this.pendingPersistenceTag = tag;
    }

    public void syncData() {
        var level = this.getLevel();
        if (level == null || level.isClientSide()) return;

        var packet = new ParafactoryPacket();
        packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_SynchronizeBlockEntityData_DimensionalWormholeProjector;
        packet.dimensionalWormholeProjectorPosition = this.worldPosition;
        packet.dimensionalWormholeProjectorStoredEnergy = this.energyStorage.getEnergyStored();
        if (this.currentRecipe != null) {
            packet.dimensionalWormholeProjectorCurrentRecipeId = this.currentRecipe.id;
            packet.dimensionalWormholeProjectorRecipeProgressTicks = this.recipeProgressTicks;
            packet.dimensionalWormholeProjectorRecipeParasiteSlots.addAll(this.parasiteSlotFilledStatus);
        }
        Parafactory.NETWORK_CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunkAt(this.worldPosition)), packet);
    }



    public @Nullable DimensionalWormholeProjectorRecipe currentRecipe = null;
    public ArrayList<Boolean> parasiteSlotFilledStatus = new ArrayList<>();
    public int recipeProgressTicks = 0;
    public int waitForRecipeTicks = 0;
    public int parasiteCheckTicks = 0;

    public int idleUpdateTick = 0;

    public void tick(Level level, BlockPos position, BlockState blockState) {
        if (level.isClientSide()) return;

        idleUpdateTick++;
        if (idleUpdateTick > 100) {
            // @cleanup(seanlb): This will take up a lot of network.
            //                   We are doing this only because we want players to update the biomass dissolver content when the first join the server.
            //                   If there is a clever way to do this, we will definitely remove this thing.
            this.idleUpdateTick = 0;
            this.syncData();
        }

        // 1. Waiting for valid recipe
        if (currentRecipe == null) {
            if (this.waitForRecipeTicks < 10) {
                this.waitForRecipeTicks++; return;
            }

            this.waitForRecipeTicks = 0;

            var container = new DimensionalWormholeProjectorRecipe.DimensionalWormholeProjectorRecipeContainer();
            container.activatorBlockResourceLocation = ForgeRegistries.BLOCKS.getKey(level.getBlockState(position.above()).getBlock());

            var matchedRecipes = level.getRecipeManager().getRecipeFor(DimensionalWormholeProjectorRecipe.TYPE, container, level);
            if (matchedRecipes.isEmpty()) return;
            this.currentRecipe = matchedRecipes.get();

            this.parasiteSlotFilledStatus.clear();
            for (var it : this.currentRecipe.parasiteMemberCandidates) this.parasiteSlotFilledStatus.add(false);

            level.setBlock(position, blockState.setValue(DimensionalWormholeProjectorBlock.MACHINE_STATE, 1), Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS);
            level.setBlock(position.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS);
            level.playSound(null, position, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS);

            this.syncData();
            this.setChanged();
            return;
        }

        // 2A. Waiting for parasites
        if (this.parasiteSlotFilledStatus.stream().anyMatch(slot -> !slot)) {
            if (this.parasiteCheckTicks < 10) {
                this.parasiteCheckTicks++; return;
            }

            this.parasiteCheckTicks = 0;
            var entityCandidates = level.getEntities((Entity) null, new AABB(position).inflate(3), entity -> true);
            for (var it : entityCandidates) {
                for (int i = 0; i < this.currentRecipe.parasiteMemberCandidates.size(); i++) {
                    if (this.parasiteSlotFilledStatus.get(i)) continue;

                    var candidates = this.currentRecipe.parasiteMemberCandidates.get(i);
                    if (candidates.stream().anyMatch(candidate -> it.getType() == candidate)) {
                        this.parasiteSlotFilledStatus.set(i, true); it.remove(Entity.RemovalReason.DISCARDED);
                        level.playSound(null, position, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.BLOCKS);
                        break;  // One parasite should not fill in all slots that apply.
                    }
                }
            }

            if (this.parasiteSlotFilledStatus.stream().allMatch(slot -> slot)) {
                level.playSound(null, position, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS);
                level.setBlock(position, blockState.setValue(DimensionalWormholeProjectorBlock.MACHINE_STATE, 2), Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS);
            }

            this.syncData();
            this.setChanged();
            return;
        }

        // 2B. Recipe in progress
        if (this.currentRecipe.durationTicks > this.recipeProgressTicks) {
            if (this.energyStorage.machineUseEnergy(100_000_000)) this.recipeProgressTicks++;
            this.syncData();
            this.setChanged();
            return;
        }

        // 3. Recipe completed
        level.playSound(null, position, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS);
        level.setBlock(position, blockState.setValue(DimensionalWormholeProjectorBlock.MACHINE_STATE, 0), Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS);
        for (var it : this.currentRecipe.outputs)
            level.addFreshEntity(new ItemEntity(level, position.getX(), position.getY() + 3, position.getZ(), it.copy()));
        this.recipeProgressTicks = 0;
        this.waitForRecipeTicks = 114514;  // This allows the machine to continuously run if there is already a valid recipe.
        this.currentRecipe = null;
        this.parasiteSlotFilledStatus.clear();
        this.syncData();
        this.setChanged();
    }
}
