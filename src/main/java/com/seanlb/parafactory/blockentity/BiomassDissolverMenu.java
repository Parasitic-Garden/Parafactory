package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

// @todo: Since we are doing dynamic slot positions, the slots will NOT correctly reposition when the player resize the window with the screen already open.
// We cannot remove the slots in the screen; nor can we edit the positions because the slots xy are fucking FINAL variables.
// Fuck you.
//
// See screen for the number explanation.
public class BiomassDissolverMenu extends AbstractContainerMenu {
    public BiomassDissolverMenu(int windowId, Inventory playerInventory, BiomassDissolverBlockEntity blockEntity) {  // Server constructor
        super(Parafactory.BIOMASS_DISSOLVER_MENU.get(), windowId);

        var guiHeight = 0;
        var guiWidth = 0;
        if (playerInventory.player.level().isClientSide()) {
            var window = Minecraft.getInstance().getWindow();
            guiHeight = (int)(window.getGuiScaledHeight() * 0.8);
            guiWidth = (int)(window.getGuiScaledWidth() * 0.6);
        }

        for (int i = 0; i < 3; i++) for (int j = 0; j < 9; j++)
            this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, guiHeight - 4 * 18 - 4 - 8 + i * 18));
        for (int i = 0; i < 9; i++)
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, guiHeight - 8 - 18));

        this.addSlot(new SlotItemHandler(blockEntity.inventory, 0, guiWidth - (guiWidth - 9 * 18 - 8 - 8) / 2 - 9, 8));
        for (int i = 0; i < 9; i++)
            this.addSlot(new SlotItemHandler(blockEntity.inventory, i + 1, guiWidth - (guiWidth - 9 * 18 - 8 - 8) / 2 - 9 - 18 + (i % 3) * 18, guiHeight - 8 - 3 * 18 + (i / 3) * 18));
    }

    public BiomassDissolverMenu(int windowId, Inventory playerInventory, FriendlyByteBuf buffer) {  // Client constructor
        this(windowId, playerInventory, (BiomassDissolverBlockEntity) playerInventory.player.level().getBlockEntity(buffer.readBlockPos()));
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int slotIndex) { return null; }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }
}
