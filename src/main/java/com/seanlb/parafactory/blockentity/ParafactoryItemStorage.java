package com.seanlb.parafactory.blockentity;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class ParafactoryItemStorage extends ItemStackHandler {
    public int inputSize;
    public int outputSize;
    public BlockEntity blockEntity;

    public ParafactoryItemStorage(BlockEntity blockEntity, int inputSize, int outputSize) {
        super(inputSize + outputSize);
        this.inputSize = inputSize;
        this.outputSize = outputSize;
        this.blockEntity = blockEntity;
    }

    public @NotNull ItemStack extractItemFromMenu(int slot, int amount, boolean simulate) {
        var extractedStack = super.extractItem(slot, amount, simulate);
        if (!simulate && !extractedStack.isEmpty()) this.blockEntity.setChanged();
        return extractedStack;
    }

    @Override
    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (slot < inputSize) return ItemStack.EMPTY;

        var extractedStack = super.extractItem(slot, amount, simulate);
        if (!simulate && !extractedStack.isEmpty()) this.blockEntity.setChanged();
        return extractedStack;
    }

    @Override
    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        if (slot >= inputSize) return stack;

        var remainingStack = super.insertItem(slot, stack, simulate);
        if (!simulate && remainingStack.getCount() != stack.getCount()) this.blockEntity.setChanged();
        return remainingStack;
    }
}
