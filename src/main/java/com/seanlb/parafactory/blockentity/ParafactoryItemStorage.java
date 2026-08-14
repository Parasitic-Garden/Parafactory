package com.seanlb.parafactory.blockentity;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.List;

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

    public NonNullList<ItemStack> getItemStacks() { return this.stacks; }

    public @NotNull ItemStack insertItemWithoutIoRestriction(int slot, @NotNull ItemStack stack, boolean simulate) {
        var remainingStack = super.insertItem(slot, stack, simulate);
        if (!simulate && remainingStack.getCount() != stack.getCount()) this.blockEntity.setChanged();
        return remainingStack;
    }
    public @NotNull ItemStack extractItemWithoutIoRestriction(int slot, int amount, boolean simulate) {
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

    @Override
    public void setStackInSlot(int slot, @NotNull ItemStack stack) {
        super.setStackInSlot(slot, stack);
        this.blockEntity.setChanged();  // @speed: We may need better logic, but this is fine for now.
    }
}
