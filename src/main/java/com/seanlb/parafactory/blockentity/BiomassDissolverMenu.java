package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class BiomassDissolverMenu extends AbstractContainerMenu {
    public BiomassDissolverMenu(int windowId, Inventory playerInventory) { super(Parafactory.BIOMASS_DISSOLVER_MENU.get(), windowId); }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int slotIndex) { return null; }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }
}
