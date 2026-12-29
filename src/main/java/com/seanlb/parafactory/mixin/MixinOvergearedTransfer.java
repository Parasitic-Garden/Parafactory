package com.seanlb.parafactory.mixin;

import com.seanlb.parafactory.external.AnvilTransferInfo;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "mezz.jei.library.load.registration.RecipeTransferRegistration", remap = false)
public abstract class MixinOvergearedTransfer implements IRecipeTransferRegistration {
    @Inject(method = "addRecipeTransferHandler(Ljava/lang/Class;Lnet/minecraft/world/inventory/MenuType;"
            + "Lmezz/jei/api/recipe/RecipeType;IIII)V", at = @At("HEAD"), cancellable = true)
    private <C extends AbstractContainerMenu, R> void parafactory$registerAnvil(
            Class<? extends C> menu, MenuType<C> type, RecipeType<R> recipe,
            int gridStart, int gridSize, int inventoryStart, int inventorySize, CallbackInfo ci) {
        // Replace only Overgeared's fixed ranges. The fletching station uses its own layout.
        if (!"overgeared:forging".equals(recipe.getUid().toString())
                || !SmithingAnvilMenuAccessor.class.isAssignableFrom(menu)) return;

        addRecipeTransferHandler(new AnvilTransferInfo<>(menu, type, recipe));
        ci.cancel();
    }
}
