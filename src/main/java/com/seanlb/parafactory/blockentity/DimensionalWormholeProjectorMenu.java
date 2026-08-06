package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class DimensionalWormholeProjectorMenu extends AbstractContainerMenu {
    public DimensionalWormholeProjectorBlockEntity blockEntity;

    public DimensionalWormholeProjectorMenu(int windowId, Inventory playerInventory, DimensionalWormholeProjectorBlockEntity blockEntity) {
        super(Parafactory.DIMENSIONAL_WORMHOLE_PROJECTOR_MENU.get(), windowId);
        this.blockEntity = blockEntity;

        this.blockEntity.syncData();
    }

    public DimensionalWormholeProjectorMenu(int windowId, Inventory playerInventory, FriendlyByteBuf buffer) {  // Client constructor
        this(windowId, playerInventory, (DimensionalWormholeProjectorBlockEntity) playerInventory.player.level().getBlockEntity(buffer.readBlockPos()));
    }



    // These are not relevant because this machine does not take item inputs. Hooray!
    @Override public @NotNull ItemStack quickMoveStack(@NotNull Player player, int p_38942_) { return ItemStack.EMPTY; }
    @Override public boolean stillValid(@NotNull Player player) { return true; }
}
