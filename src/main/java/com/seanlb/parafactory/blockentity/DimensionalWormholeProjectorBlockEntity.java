package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.ability.ParafactoryPacket;
import com.seanlb.parafactory.recipe.DimensionalWormholeProjectorRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.network.PacketDistributor;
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
            for (var it : this.currentRecipe.parasiteMemberCandidates) parasiteSlots.add((byte)(it.isSlotFilled ? 1 : 0));
            tag.put("parafactory_parasite_slot_status", new ByteArrayTag(parasiteSlots));
        }
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);

        this.energyStorage.deserializeNBT(tag.get("parafactory_energy"));

        if (this.level != null && tag.contains("parafactory_recipe_id")) {
            this.currentRecipe = (DimensionalWormholeProjectorRecipe)this.level.getRecipeManager().byKey(ResourceLocation.parse(tag.getString("parafactory_recipe_id"))).orElse(null);
            if (this.currentRecipe == null) return;

            this.recipeProgressTicks = tag.getInt("parafactory_recipe_progress");
            var parasiteSlotsTag = tag.getByteArray("parafactory_parasite_slot_status");
            if (this.currentRecipe.parasiteMemberCandidates.size() != parasiteSlotsTag.length) return;
            for (int i = 0; i < parasiteSlotsTag.length; i++) this.currentRecipe.parasiteMemberCandidates.get(i).isSlotFilled = (parasiteSlotsTag[i] != 0);
        }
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
            for (var it : this.currentRecipe.parasiteMemberCandidates) packet.dimensionalWormholeProjectorRecipeParasiteSlots.add(it.isSlotFilled);
        }
        Parafactory.NETWORK_CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunkAt(this.worldPosition)), packet);
    }



    public @Nullable DimensionalWormholeProjectorRecipe currentRecipe = null;
    public int recipeProgressTicks = 0;
    public void tick(Level level, BlockPos position, BlockState blockState) {

    }
}
