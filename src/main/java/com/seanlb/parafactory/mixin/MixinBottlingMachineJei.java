package com.seanlb.parafactory.mixin;

import blusunrize.immersiveengineering.api.crafting.FluidTagInput;
import blusunrize.immersiveengineering.api.crafting.IngredientWithSize;
import blusunrize.immersiveengineering.common.util.compat.jei.JEIHelper;
import com.mojang.datafixers.util.Either;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.Lazy;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;

@Mixin(value = JEIHelper.class, remap = false)
public abstract class MixinBottlingMachineJei {
    @ModifyArg(method = "getFluidBucketRecipes", index = 3, at = @At(value = "INVOKE", target =
            "Lblusunrize/immersiveengineering/api/crafting/BottlingMachineRecipe;<init>(" +
            "Lnet/minecraft/resources/ResourceLocation;Ljava/util/List;" +
            "Lblusunrize/immersiveengineering/api/crafting/IngredientWithSize;" +
            "Lblusunrize/immersiveengineering/api/crafting/FluidTagInput;)V"))
    private FluidTagInput parafactory$matchBucketFluid(ResourceLocation id, List<Lazy<ItemStack>> outputs,
                                                      IngredientWithSize input, FluidTagInput tagged) {
        // IE generates these JEI examples from a shared tag. Actual bucket filling
        // uses the fluid in the tank, so honey cannot produce a royal jelly bucket.
        var bucket = outputs.get(0).get().getItem();
        var sources = tagged.getMatchingFluidStacks().stream()
                .map(FluidStack::getFluid)
                .filter(fluid -> fluid.getBucket() == bucket && fluid.defaultFluidState().isSource())
                .map(ForgeRegistries.FLUIDS::getKey)
                .toList();
        return sources.isEmpty() ? tagged : new FluidTagInput(Either.right(sources), tagged.getAmount(), null);
    }
}
