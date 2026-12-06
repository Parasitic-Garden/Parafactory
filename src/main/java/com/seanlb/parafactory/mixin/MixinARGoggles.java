package com.seanlb.parafactory.mixin;

import com.kito1z.cc_ar.items.ARGoggles;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

@Mixin(value = ARGoggles.class, remap = false)
public abstract class MixinARGoggles implements ICurioItem {
    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        if (!(slotContext.entity() instanceof Player player)) return;

        this.onArmorTick(stack, player.level(), player);
    }

    @Shadow public abstract void onArmorTick(ItemStack stack, Level level, Player player);
}
