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
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.EmptyFluidHandler;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BiomassDissolverBlockEntity extends BlockEntity implements MenuProvider {
    public BiomassDissolverBlockEntity(BlockPos blockPosition, BlockState blockState) { super(Parafactory.BIOMASS_DISSOLVER_BLOCK_ENTITY.get(), blockPosition, blockState); }

    public final ParafactoryEnergyStorage energy = new ParafactoryEnergyStorage(20000000, 10000000, this);
    public final LazyOptional<IEnergyStorage> energyCapability = LazyOptional.of(() -> this.energy);

    public final ParafactoryItemStorage inventory = new ParafactoryItemStorage(1, 9, this);
    public final LazyOptional<IItemHandler> inventoryCapability = LazyOptional.of(() -> this.inventory);

    public final IFluidHandler fluidStorage = new EmptyFluidHandler();

    public final ContainerData integerData = new ContainerData() {
        @Override
        public int get(int index) {
            var currentEnergy = BiomassDissolverBlockEntity.this.energy.getEnergyStored();
            return switch (index) {
                case 0 -> (currentEnergy >> 16) & 0x0000FFFF;
                case 1 -> currentEnergy & 0x0000FFFF;
                default -> 0;
            };
        }
        @Override
        public void set(int index, int value) {
            var currentEnergy = BiomassDissolverBlockEntity.this.energy.getEnergyStored();
            switch (index) {
                case 0: { BiomassDissolverBlockEntity.this.energy.setEnergy((currentEnergy & 0x0000FFFF) + (value << 16)); break; }
                case 1: { BiomassDissolverBlockEntity.this.energy.setEnergy((currentEnergy & 0xFFFF0000) + value); break; }
                default: break;
            }
        }
        @Override public int getCount() { return 2; }
    };

    @Override public @NotNull Component getDisplayName() { return Component.translatable("block.parafactory.biomass_dissolver"); }
    @Override public @Nullable AbstractContainerMenu createMenu(int windowId, @NotNull Inventory playerInventory, @NotNull Player player) { return new BiomassDissolverMenu(windowId, playerInventory, this); }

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



    public void tick(Level level, BlockPos position, BlockState blockState) {
        if (level.isClientSide()) return;



        this.setChanged();
    }
}