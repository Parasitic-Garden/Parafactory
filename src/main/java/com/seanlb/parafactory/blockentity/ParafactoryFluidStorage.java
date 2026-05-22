package com.seanlb.parafactory.blockentity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Objects;

public class ParafactoryFluidStorage implements IFluidHandler, INBTSerializable<ListTag> {
    public ArrayList<FluidStack> fluidStacks = new ArrayList<>();
    public ArrayList<Integer> fluidMaxAmounts = new ArrayList<>();
    public BlockEntity blockEntity;

    public ParafactoryFluidStorage(BlockEntity blockEntity, int... maxAmounts) {
        this.blockEntity = blockEntity;
        for (var it : maxAmounts) {
            this.fluidStacks.add(FluidStack.EMPTY);
            this.fluidMaxAmounts.add(it);
        }
    }

    @Override public int getTanks() { return this.fluidStacks.size(); }
    @NotNull @Override public FluidStack getFluidInTank(int tank) {
        if (tank >= this.fluidStacks.size()) return FluidStack.EMPTY;
        return this.fluidStacks.get(tank).copy();
    }
    @Override public int getTankCapacity(int tank) {
        if (tank >= this.fluidStacks.size()) return 0;
        return this.fluidMaxAmounts.get(tank);
    }
    @Override public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
        if (tank >= this.fluidStacks.size()) return false;
        var targetFluidStack = this.fluidStacks.get(tank);
        return targetFluidStack.isEmpty() || targetFluidStack.isFluidEqual(stack);
    }
    @Override public int fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty()) return 0;

        int alreadyExistingSameFluidTypeIndex = -1;
        for (int i = 0; i < this.fluidStacks.size(); i++) {
            var fluidStack = this.fluidStacks.get(i);
            if (!fluidStack.isEmpty() && fluidStack.isFluidEqual(resource)) {
                alreadyExistingSameFluidTypeIndex = i; break;
            }
        }
        if (alreadyExistingSameFluidTypeIndex >= 0) {
            var targetFluidStack = this.fluidStacks.get(alreadyExistingSameFluidTypeIndex);

            var fillAmount = Math.min(resource.getAmount(), this.fluidMaxAmounts.get(alreadyExistingSameFluidTypeIndex) - targetFluidStack.getAmount());
            if (action.execute()) {
                targetFluidStack.setAmount(targetFluidStack.getAmount() + fillAmount);
                this.blockEntity.setChanged();
                ((ISynchronizedParafactoryBlockEntity)this.blockEntity).syncData();
            }
            return fillAmount;
        }

        int targetFluidStackIndex = -1;
        for (int i = 0; i < this.fluidStacks.size(); i++) {
            if (this.fluidStacks.get(i).isEmpty()) {
                targetFluidStackIndex = i; break;
            }
        }
        if (targetFluidStackIndex < 0) return 0;

        var fillAmount = Math.min(resource.getAmount(), this.fluidMaxAmounts.get(targetFluidStackIndex));
        if (action.execute()) {
            this.fluidStacks.set(targetFluidStackIndex, resource.copy());
            this.fluidStacks.get(targetFluidStackIndex).setAmount(fillAmount);
            this.blockEntity.setChanged();
            ((ISynchronizedParafactoryBlockEntity)this.blockEntity).syncData();
        }
        return fillAmount;
    }
    @NotNull @Override public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty()) return FluidStack.EMPTY;

        int targetFluidStackIndex = -1;
        for (int i = 0; i < this.fluidStacks.size(); i++) {
            var fluidStack = this.fluidStacks.get(i);
            if (!fluidStack.isEmpty() && fluidStack.isFluidEqual(resource)) {
                targetFluidStackIndex = i;
                break;
            }
        }

        if (targetFluidStackIndex < 0) return FluidStack.EMPTY;
        var targetFluidStack = this.fluidStacks.get(targetFluidStackIndex);

        var drainAmount = Math.min(resource.getAmount(), targetFluidStack.getAmount());
        if (action.execute()) {
            targetFluidStack.setAmount(targetFluidStack.getAmount() - drainAmount);
            if (targetFluidStack.isEmpty()) this.fluidStacks.set(targetFluidStackIndex, FluidStack.EMPTY);
            this.blockEntity.setChanged();
            ((ISynchronizedParafactoryBlockEntity)this.blockEntity).syncData();
        }
        var drainedFluidStack = resource.copy();
        drainedFluidStack.setAmount(drainAmount);
        return drainedFluidStack;
    }
    @NotNull @Override public FluidStack drain(int maxDrain, FluidAction action) {
        if (maxDrain <= 0) return FluidStack.EMPTY;

        int targetFluidStackIndex = -1;
        for (int i = 0; i < this.fluidStacks.size(); i++) {
            var fluidStack = this.fluidStacks.get(i);
            if (!fluidStack.isEmpty()) {
                targetFluidStackIndex = i;
                break;
            }
        }

        if (targetFluidStackIndex < 0) return FluidStack.EMPTY;
        var targetFluidStack = this.fluidStacks.get(targetFluidStackIndex);

        var drainAmount = Math.min(maxDrain, targetFluidStack.getAmount());
        if (action.execute()) {
            targetFluidStack.setAmount(targetFluidStack.getAmount() - drainAmount);
            if (targetFluidStack.isEmpty()) this.fluidStacks.set(targetFluidStackIndex, FluidStack.EMPTY);
            this.blockEntity.setChanged();
            ((ISynchronizedParafactoryBlockEntity)this.blockEntity).syncData();
        }
        var drainedFluidStack = targetFluidStack.copy();
        drainedFluidStack.setAmount(drainAmount);
        return drainedFluidStack;
    }

    @Override
    public ListTag serializeNBT() {
        var tag = new ListTag();
        for (int i = 0; i < this.fluidStacks.size(); i++) {
            var tagItem = new CompoundTag();
            var fluidStackTag = new CompoundTag();
            this.fluidStacks.get(i).writeToNBT(fluidStackTag);
            tagItem.put("fluid", fluidStackTag);
            tagItem.putInt("max_amount", this.fluidMaxAmounts.get(i));
            tag.add(tagItem);
        }
        return tag;
    }

    @Override
    public void deserializeNBT(ListTag tag) {
        if (this.fluidStacks.size() != tag.size()) {  // @cleanup: Don't know whether this is necessary.
            this.fluidStacks.clear(); this.fluidMaxAmounts.clear();
            for (int i = 0; i < tag.size(); i++) {
                this.fluidStacks.add(FluidStack.EMPTY); this.fluidMaxAmounts.add(0);
            }
        }
        for (int i = 0; i < tag.size(); i++) {
            var it = tag.getCompound(i);
            this.fluidStacks.set(i, Objects.requireNonNullElse(FluidStack.loadFluidStackFromNBT(it.getCompound("fluid")), FluidStack.EMPTY));
            this.fluidMaxAmounts.set(i, it.getInt("max_amount"));
        }
    }
}
