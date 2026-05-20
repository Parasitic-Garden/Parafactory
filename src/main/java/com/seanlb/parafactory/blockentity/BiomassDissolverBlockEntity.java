package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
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
        return new BiomassDissolverMenu(windowId, playerInventory);
    }

    private final EnergyStorage energy = new EnergyStorage(2000000, 1000000, 0);
    private final LazyOptional<IEnergyStorage> energyCap = LazyOptional.of(() -> energy);

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull final Capability<T> capability, final @Nullable Direction side) {
        if (capability == ForgeCapabilities.ENERGY) return this.energyCap.cast();

        return super.getCapability(capability, side);
    }
}
