package com.seanlb.parafactory.mixin;

import com.buuz135.industrial.block.agriculturehusbandry.tile.SlaughterFactoryTile;
import com.buuz135.industrial.block.tile.IndustrialAreaWorkingTile;
import com.buuz135.industrial.block.tile.IndustrialWorkingTile;
import com.buuz135.industrial.block.tile.RangeManager;
import com.buuz135.industrial.module.ModuleCore;
import com.hrznstudio.titanium.component.fluid.SidedFluidTankComponent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.registries.RegistryObject;
import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.tdddd.epca.impl.overworld.registry.entities.IParasite;

@Mixin(value = SlaughterFactoryTile.class, remap = false)
public abstract class MixinSlaughterFactoryTile extends IndustrialAreaWorkingTile<SlaughterFactoryTile> {
    public MixinSlaughterFactoryTile(Pair<RegistryObject<Block>, RegistryObject<BlockEntityType<?>>> basicTileBlock, RangeManager.RangeType type, boolean acceptsRangeUpgrades, int estimatedPower, BlockPos blockPos, BlockState blockState) {
        super(basicTileBlock, type, acceptsRangeUpgrades, estimatedPower, blockPos, blockState);
    }

    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite
    public IndustrialWorkingTile<SlaughterFactoryTile>.WorkAction work() {  // @changed: slight changes around code. Also added IParasite restraint.
        if (this.hasEnergy(this.powerPerOperation)) {
            var mobs = this.level.getEntitiesOfClass(Mob.class, this.getWorkingArea().bounds()).stream()
                    .filter(entity -> entity.isAlive() && entity instanceof IParasite && !entity.isInvulnerable());
            var firstMob = mobs.findFirst();
            if (firstMob.isPresent()) {
                Mob entity = firstMob.get();
                float currentHealth = entity.getHealth();
                entity.remove(Entity.RemovalReason.KILLED);
                if (!entity.isAlive()) {
                    this.meat.fillForced(new FluidStack(ModuleCore.MEAT.getSourceFluid().get(), (int)currentHealth * 20), IFluidHandler.FluidAction.EXECUTE);
                    this.pinkSlime.fillForced(new FluidStack(ModuleCore.PINK_SLIME.getSourceFluid().get(), (int)(currentHealth * 5)), IFluidHandler.FluidAction.EXECUTE);
                    return new IndustrialWorkingTile.WorkAction(0.2F, this.powerPerOperation);
                }
            }
        }

        return new IndustrialWorkingTile.WorkAction(1.0F, 0);
    }

    @Shadow private int powerPerOperation;
    @Shadow private SidedFluidTankComponent<SlaughterFactoryTile> meat;
    @Shadow private SidedFluidTankComponent<SlaughterFactoryTile> pinkSlime;
}
