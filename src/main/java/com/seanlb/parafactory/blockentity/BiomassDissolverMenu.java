package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class BiomassDissolverMenu extends AbstractContainerMenu {
    public BiomassDissolverBlockEntity blockEntity;

    public BiomassDissolverMenu(int windowId, Inventory playerInventory, BiomassDissolverBlockEntity blockEntity) {
        super(Parafactory.BIOMASS_DISSOLVER_MENU.get(), windowId);
        this.blockEntity = blockEntity;

        for (int i = 0; i < 9; i++) this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 160));
        for (int i = 0; i < 3; i++) for (int j = 0; j < 9; j++) this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 102 + i * 18));
        this.addSlot(new SlotItemHandler(blockEntity.inventory, 0, 8, 8) {
            @Override public boolean mayPickup(Player playerIn) { return !((ParafactoryItemStorage)this.getItemHandler()).extractItemWithoutIoRestriction(0, 1, true).isEmpty(); }
            @Override public @NotNull ItemStack remove(int amount) { return ((ParafactoryItemStorage)this.getItemHandler()).extractItemWithoutIoRestriction(0, amount, false); }
        });
        for (int i = 0; i < 9; i++)
            this.addSlot(new SlotItemHandler(blockEntity.inventory, i + 1, 196 + (i % 3) * 18, 8 + i / 3 * 18));

        this.blockEntity.syncData();
    }

    public BiomassDissolverMenu(int windowId, Inventory playerInventory, FriendlyByteBuf buffer) {  // Client constructor
        this(windowId, playerInventory, (BiomassDissolverBlockEntity) playerInventory.player.level().getBlockEntity(buffer.readBlockPos()));
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int slotIndex) {
        if (player.level().isClientSide()) return ItemStack.EMPTY;

        Slot slot = this.slots.get(slotIndex);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack originalStack = slot.getItem().copy();

        boolean successfullyMoved = false;
        if (slotIndex <= 35) successfullyMoved = this.moveItemStackTo(slot.getItem(), 36, 37, false);  // player (0-35) -> input (36)
        else successfullyMoved = this.moveItemStackTo(slot.getItem(), 0, 36, false);                   // input/output (36-45) -> player (0-35)

        if (!successfullyMoved) return ItemStack.EMPTY;

        slot.setChanged();
        return originalStack;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }
}