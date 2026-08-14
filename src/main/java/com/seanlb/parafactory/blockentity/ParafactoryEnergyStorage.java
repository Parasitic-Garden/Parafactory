package com.seanlb.parafactory.blockentity;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.energy.EnergyStorage;

public class ParafactoryEnergyStorage extends EnergyStorage {
    public BlockEntity blockEntity;

    public ParafactoryEnergyStorage(BlockEntity blockEntity, int capacity, int maxReceive) {
        super(capacity, maxReceive, Integer.MAX_VALUE);
        this.blockEntity = blockEntity;
    }

    public void setEnergy(int value) { this.energy = value; }

    public boolean machineUseEnergy(int amount) {
        if (super.extractEnergy(amount, true) == amount) {
            super.extractEnergy(amount, false);
            this.blockEntity.setChanged();
            ((ISynchronizedParafactoryBlockEntity)this.blockEntity).syncData();
            return true;
        }
        return false;
    }
    @Override public int extractEnergy(int maxExtract, boolean simulate) { return 0; }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        var receivedEnergyAmount = super.receiveEnergy(maxReceive, simulate);
        if (!simulate && receivedEnergyAmount > 0) {
            this.blockEntity.setChanged();
            ((ISynchronizedParafactoryBlockEntity)this.blockEntity).syncData();
        }
        return receivedEnergyAmount;
    }
}
