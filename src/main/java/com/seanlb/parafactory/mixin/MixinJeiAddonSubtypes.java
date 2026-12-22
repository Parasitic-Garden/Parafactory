package com.seanlb.parafactory.mixin;

import com.buuz135.industrial.item.addon.AddonItem;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.ArrayList;

@Pseudo
@Mixin(targets = "mezz.jei.library.load.registration.SubtypeRegistration", remap = false)
public abstract class MixinJeiAddonSubtypes implements ISubtypeRegistration {
    @ModifyVariable(method = "useNbtForSubtypes([Lnet/minecraft/world/item/Item;)V", at = @At("HEAD"), argsOnly = true)
    private Item[] parafactory$registerAddonSubtypes(Item[] items) {
        if (!ModList.get().isLoaded("industrialforegoing")) return items;

        var remaining = new ArrayList<Item>(items.length);
        for (Item item : items) {
            if (!(item instanceof AddonItem)) {
                remaining.add(item);
                continue;
            }
            // Each IF addon tier has its own item. Titanium reads plain chamber inputs,
            // but crafted stacks carry TitaniumAugment. Keep full NBT outside recipe lookup.
            registerSubtypeInterpreter(item, (stack, context) -> {
                if (context == UidContext.Recipe) return IIngredientSubtypeInterpreter.NONE;
                var tag = stack.getTag();
                return tag == null || tag.isEmpty() ? IIngredientSubtypeInterpreter.NONE : tag.toString();
            });
        }
        return remaining.size() == items.length ? items : remaining.toArray(Item[]::new);
    }
}
