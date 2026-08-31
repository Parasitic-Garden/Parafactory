package com.seanlb.parafactory.mixin;

import de.ellpeck.naturesaura.InternalHooks;
import de.ellpeck.naturesaura.api.multiblock.IMultiblock;
import de.ellpeck.naturesaura.api.multiblock.Matcher;
import de.ellpeck.naturesaura.blocks.ModBlocks;
import de.ellpeck.naturesaura.blocks.multi.Multiblock;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = InternalHooks.class, remap = false)
public abstract class MixinInternalHooks {
    @Inject(method = "createMultiblock", at = @At("HEAD"), cancellable = true)
    public void parafactory$createMultiblock(ResourceLocation name, String[][] pattern, Object[] rawMatchers, CallbackInfoReturnable<IMultiblock> callbackInfoReturnable) {
        if (name.equals(ResourceLocation.parse("naturesaura:animal_spawner"))) {
            callbackInfoReturnable.setReturnValue(new Multiblock(name, pattern,
                    'H', divinerpg.registries.BlockRegistry.fireCrystal.get(),
                    'R', com.sammy.malum.registry.common.block.BlockRegistry.RUNEWOOD_PLANKS.get(),
                    'W', com.hollingsworth.arsnouveau.setup.registry.BlockRegistry.SOURCE_GEM_BLOCK.get(),
                    '0', ModBlocks.ANIMAL_SPAWNER,
                    ' ', Matcher.any()));
        }
    }
}
