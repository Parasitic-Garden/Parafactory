package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BiomassDissolverBlockEntity extends BlockEntity implements MenuProvider {
    public BiomassDissolverBlockEntity(BlockPos blockPosition, BlockState blockState) {
        super(Parafactory.BIOMASS_DISSOLVER_BLOCK_ENTITY.get(), blockPosition, blockState);
    }

    @Override
    public @NotNull Component getDisplayName() { return Component.translatable("block.parafactory.biomass_dissolver"); }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int windowId, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new BiomassDissolverMenu(windowId, playerInventory, this);
    }

    public final EnergyStorage energy = new EnergyStorage(20000000, 10000000, 0);
    public final LazyOptional<IEnergyStorage> energyCapability = LazyOptional.of(() -> this.energy);
    public final ItemStackHandler inventory = new ItemStackHandler(10) {
        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            if (slot != 0) return stack;
            return super.insertItem(slot, stack, simulate);
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot == 0) return ItemStack.EMPTY;
            return super.extractItem(slot, amount, simulate);
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot == 0;
        }
    };
    public final LazyOptional<IItemHandler> inventoryCapability = LazyOptional.of(() -> this.inventory);

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull final Capability<T> capability, final @Nullable Direction side) {
        if (capability == ForgeCapabilities.ENERGY) return this.energyCapability.cast();
        if (capability == ForgeCapabilities.ITEM_HANDLER) return this.inventoryCapability.cast();

        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        this.energyCapability.invalidate();
        this.inventoryCapability.invalidate();
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);

        tag.put("parafactory_energy", this.energy.serializeNBT());
        tag.put("parafactory_inventory", this.inventory.serializeNBT());
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);

        this.energy.deserializeNBT(tag.get("parafactory_energy"));
        this.inventory.deserializeNBT(tag.getCompound("parafactory_inventory"));
    }
}
