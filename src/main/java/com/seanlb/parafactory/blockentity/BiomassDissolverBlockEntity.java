package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BiomassDissolverBlockEntity extends BlockEntity implements MenuProvider {
    public BiomassDissolverBlockEntity(BlockPos blockPosition, BlockState blockState) {
        super(Parafactory.BIOMASS_DISSOLVER_BLOCK_ENTITY.get(), blockPosition, blockState);
    }

    @Override
    public @NotNull Component getDisplayName() { return Component.translatable("block.parafactory.biomass_dissolver"); }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int windowId, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new BiomassDissolverMenu(windowId, playerInventory);
    }
}
