package com.seanlb.parafactory.mixin;

import com.buuz135.industrial.block.agriculturehusbandry.tile.PlantGathererTile;
import com.buuz135.industrial.block.tile.IndustrialWorkingTile;
import com.buuz135.industrial.module.ModuleCore;
import com.hrznstudio.titanium.component.fluid.SidedFluidTankComponent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PlantGathererTile.class, remap = false)
public abstract class MixinPlantGathererTile {
    @Shadow
    private SidedFluidTankComponent<PlantGathererTile> tank;

    @Inject(method = "work", at = {
            @At(value = "INVOKE",
                target = "Lcom/hrznstudio/titanium/component/fluid/SidedFluidTankComponent;fillForced(Lnet/minecraftforge/fluids/FluidStack;Lnet/minecraftforge/fluids/capability/IFluidHandler$FluidAction;)I",
                ordinal = 0),
            @At(value = "INVOKE",
                target = "Lcom/hrznstudio/titanium/component/fluid/SidedFluidTankComponent;fillForced(Lnet/minecraftforge/fluids/FluidStack;Lnet/minecraftforge/fluids/capability/IFluidHandler$FluidAction;)I",
                ordinal = 1),
    })
    private void parafactory$afterSludgeTankFillForced(CallbackInfoReturnable<IndustrialWorkingTile.WorkAction> callbackInfoReturnable) {
        this.tank.fillForced(new FluidStack(ModuleCore.SLUDGE.getSourceFluid().get(), 180), IFluidHandler.FluidAction.EXECUTE);
    }
}