package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.ability.ParafactoryPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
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
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BiomassDissolverBlockEntity extends BlockEntity implements MenuProvider, ISynchronizedParafactoryBlockEntity {
    public BiomassDissolverBlockEntity(BlockPos blockPosition, BlockState blockState) { super(Parafactory.BIOMASS_DISSOLVER_BLOCK_ENTITY.get(), blockPosition, blockState); }

    public final ParafactoryEnergyStorage energyStorage = new ParafactoryEnergyStorage(this, 20000000, 10000000);
    public final LazyOptional<IEnergyStorage> energyCapability = LazyOptional.of(() -> this.energyStorage);

    public final ParafactoryItemStorage inventory = new ParafactoryItemStorage(this, 1, 9);
    public final LazyOptional<IItemHandler> inventoryCapability = LazyOptional.of(() -> this.inventory);

    public final ParafactoryFluidStorage fluidStorage = new ParafactoryFluidStorage(this, 4000, 4000, 4000, 4000);
    public final LazyOptional<IFluidHandler> fluidCapability = LazyOptional.of(() -> this.fluidStorage);



    @Override public @NotNull Component getDisplayName() { return Component.translatable("block.parafactory.biomass_dissolver"); }
    @Override public @Nullable AbstractContainerMenu createMenu(int windowId, @NotNull Inventory playerInventory, @NotNull Player player) { return new BiomassDissolverMenu(windowId, playerInventory, this); }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull final Capability<T> capability, final @Nullable Direction side) {
        if (capability == ForgeCapabilities.ENERGY) return this.energyCapability.cast();
        if (capability == ForgeCapabilities.ITEM_HANDLER) return this.inventoryCapability.cast();
        if (capability == ForgeCapabilities.FLUID_HANDLER) return this.fluidCapability.cast();

        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        this.energyCapability.invalidate();
        this.inventoryCapability.invalidate();
        this.fluidCapability.invalidate();
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);

        tag.put("parafactory_energy", this.energyStorage.serializeNBT());
        tag.put("parafactory_inventory", this.inventory.serializeNBT());
        tag.put("parafactory_fluid", this.fluidStorage.serializeNBT());
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);

        this.energyStorage.deserializeNBT(tag.get("parafactory_energy"));
        this.inventory.deserializeNBT(tag.getCompound("parafactory_inventory"));
        this.fluidStorage.deserializeNBT(tag.getList("parafactory_fluid", Tag.TAG_COMPOUND));
    }

    public void syncData() {
        var level = this.getLevel();
        if (level == null || level.isClientSide()) return;

        var packet = new ParafactoryPacket();
        packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_SynchronizeBlockEntityData_BiomassDissolver;
        packet.biomassDissolverPosition = this.worldPosition;
        packet.biomassDissolverFluidStorageFluidStacks = this.fluidStorage.fluidStacks;
        packet.biomassDissolverStoredEnergy = this.energyStorage.getEnergyStored();
        Parafactory.NETWORK_CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunkAt(this.worldPosition)), packet);
    }

    public void tick(Level level, BlockPos position, BlockState blockState) {
        if (level.isClientSide()) return;



        this.setChanged();
    }
}