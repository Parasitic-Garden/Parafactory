package com.seanlb.parafactory.external;

import com.seanlb.parafactory.mixin.SmithingAnvilMenuAccessor;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferInfo;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

import java.util.List;
import java.util.Optional;

public record AnvilTransferInfo<C extends AbstractContainerMenu, R>(
        Class<? extends C> menuClass, MenuType<C> menuType, RecipeType<R> recipeType)
        implements IRecipeTransferInfo<C, R> {
    @Override public Class<? extends C> getContainerClass() { return menuClass; }
    @Override public Optional<MenuType<C>> getMenuType() { return Optional.ofNullable(menuType); }
    @Override public RecipeType<R> getRecipeType() { return recipeType; }

    @Override
    public boolean canHandle(C menu, R recipe) {
        if (!(menu instanceof SmithingAnvilMenuAccessor anvil)) return false;
        // Hammer, optional blueprint, 3x3 grid, result, then 36 player slots.
        int result = anvil.parafactory$getResultSlot().index;
        List<Integer> inputs = anvil.parafactory$getInputSlots();
        return (result == 10 || result == 11) && menu.slots.size() == result + 1 + 36
                && inputs.size() == 9 && inputs.stream().distinct().count() == 9
                && inputs.stream().allMatch(i -> i >= result - 9 && i < result);
    }

    @Override
    public List<Slot> getRecipeSlots(C menu, R recipe) {
        var anvil = (SmithingAnvilMenuAccessor) menu;
        return anvil.parafactory$getInputSlots().stream().map(menu::getSlot).toList();
    }

    @Override
    public List<Slot> getInventorySlots(C menu, R recipe) {
        int start = ((SmithingAnvilMenuAccessor) menu).parafactory$getResultSlot().index + 1;
        return List.copyOf(menu.slots.subList(start, menu.slots.size()));
    }
}
