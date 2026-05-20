package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

// @todo: Since we are doing dynamic slot positions, the slots will NOT correctly reposition when the player resize the window with the screen already open.
// We cannot remove the slots in the screen; nor can we edit the positions because the slots xy are fucking FINAL variables.
// Fuck you.
public class BiomassDissolverMenu extends AbstractContainerMenu {
    public BiomassDissolverMenu(int windowId, Inventory playerInventory) {
        super(Parafactory.BIOMASS_DISSOLVER_MENU.get(), windowId);

        // For this part refer to AbstractFurnaceMenu.
        // Also, some are @copypasta from BiomassDissolverScreen.

        // The main idea is that the server gives zero fuck about the slot positions;
        // but the client needs it.
        var guiHeight = 0;
        if (playerInventory.player.level().isClientSide())
            guiHeight = (int)(Minecraft.getInstance().getWindow().getGuiScaledHeight() * 0.8);

        // See screen for the number explanation.
        for (int i = 0; i < 3; i++) for (int j = 0; j < 9; j++)
            this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + 18 * j, guiHeight - 4 * 18 - 4 - 8 + 18 * i));
        for (int i = 0; i < 9; i++)
            this.addSlot(new Slot(playerInventory, i, 8 + 18 * i, guiHeight - 8 - 18));
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int slotIndex) { return null; }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }
}
