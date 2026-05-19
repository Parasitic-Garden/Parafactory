package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class BiomassDissolverMenu extends AbstractContainerMenu {
    public BiomassDissolverMenu(int windowId, Inventory playerInventory) {
        super(Parafactory.BIOMASS_DISSOLVER_MENU.get(), windowId);

        // For this part refer to AbstractFurnaceMenu.
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 9; j++)
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 0, 0));
        for (int i = 0; i < 9; i++)
            this.addSlot(new Slot(playerInventory, i, 0, 0));
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int slotIndex) { return null; }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }
}
