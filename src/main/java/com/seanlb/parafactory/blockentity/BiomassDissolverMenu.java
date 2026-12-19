package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import dev.shadowsoffire.hostilenetworks.Hostile;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class BiomassDissolverMenu extends AbstractContainerMenu {
    public BiomassDissolverBlockEntity blockEntity;
    final int[] inputByTank;

    public BiomassDissolverMenu(int windowId, Inventory playerInventory, BiomassDissolverBlockEntity blockEntity) {
        super(Parafactory.BIOMASS_DISSOLVER_MENU.get(), windowId);
        this.blockEntity = blockEntity;
        // Only players viewing this menu need tank assignments, and only when they change.
        this.inputByTank = playerInventory.player.level().isClientSide()
                ? new int[blockEntity.inputByTank.length] : blockEntity.inputByTank;
        for (int tank = 0; tank < inputByTank.length; tank++)
            addDataSlot(DataSlot.shared(inputByTank, tank));

        for (int i = 0; i < 9; i++) this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 160));
        for (int i = 0; i < 3; i++) for (int j = 0; j < 9; j++) this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 102 + i * 18));

        // Input slot
        this.addSlot(new SlotItemHandler(blockEntity.inventory, 0, 8, 8) {
            @Override public boolean mayPickup(Player playerIn) { return !((ParafactoryItemStorage)this.getItemHandler()).extractItemWithoutIoRestriction(0, 1, true).isEmpty(); }
            @Override public @NotNull ItemStack remove(int amount) { return ((ParafactoryItemStorage)this.getItemHandler()).extractItemWithoutIoRestriction(0, amount, false); }
        });
        // Additional input slots
        for (int i = 0; i < 3; i++) {
            int slotIndex = i + 1;
            this.addSlot(new SlotItemHandler(blockEntity.inventory, slotIndex, 8, 37 + i * 18) {
                @Override public boolean mayPickup(Player playerIn) { return !((ParafactoryItemStorage)this.getItemHandler()).extractItemWithoutIoRestriction(slotIndex, 1, true).isEmpty(); }
                @Override public @NotNull ItemStack remove(int amount) { return ((ParafactoryItemStorage)this.getItemHandler()).extractItemWithoutIoRestriction(slotIndex, amount, false); }
            });
        }
        // Mob model slot
        this.addSlot(new SlotItemHandler(blockEntity.mobModelSlot, 0, 216, 160) {
            @Override public boolean mayPickup(Player playerIn) { return !((ParafactoryItemStorage)this.getItemHandler()).extractItemWithoutIoRestriction(0, 1, true).isEmpty(); }
            @Override public @NotNull ItemStack remove(int amount) { return ((ParafactoryItemStorage)this.getItemHandler()).extractItemWithoutIoRestriction(0, amount, false); }
        });
        // Output slot
        for (int i = 0; i < 9; i++)
            this.addSlot(new SlotItemHandler(blockEntity.inventory, i + 4, 196 + (i % 3) * 18, 8 + i / 3 * 18));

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
        if (slotIndex <= 35) {                                                        // player (0-35) -> input (36-39) + mob model (40)
            if (slot.getItem().is(Hostile.Items.DATA_MODEL.get())) successfullyMoved = this.moveItemStackTo(slot.getItem(), 40, 41, false);
            else successfullyMoved = this.moveItemStackTo(slot.getItem(), 36, 40, false);
        }
        else successfullyMoved = this.moveItemStackTo(slot.getItem(), 0, 36, false);  // input (36-39) + mob model (40) + output (41-49) -> player (0-35)

        if (!successfullyMoved) return ItemStack.EMPTY;

        slot.setChanged();
        return originalStack;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }
}