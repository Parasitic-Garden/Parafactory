package com.seanlb.parafactory.recipe;

import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;
import java.util.ArrayList;

public class EntityContainer implements Container {
    public ArrayList<Entity> entities = new ArrayList<>();

    // Stolen from: https://github.com/JDKDigital/productive-bees/blob/dev-1.20.0/src/main/java/cy/jdkdigital/productivebees/util/BeeHelper.java#L660
    @Override public int getContainerSize() { return 1; }
    @Override public boolean isEmpty() { return this.entities.isEmpty(); }
    @Nonnull @Override public ItemStack getItem(int i) { return ItemStack.EMPTY; }
    @Nonnull @Override public ItemStack removeItem(int i, int i1) { return ItemStack.EMPTY; }
    @Nonnull @Override public ItemStack removeItemNoUpdate(int i) { return ItemStack.EMPTY; }
    @Override public void setItem(int i, @Nonnull ItemStack itemStack) { }
    @Override public void setChanged() { }
    @Override public boolean stillValid(@Nonnull Player playerEntity) { return false; }
    @Override public void clearContent() { this.entities.clear(); }
}
