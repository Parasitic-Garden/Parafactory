package com.seanlb.parafactory.mixin;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Pseudo
@Mixin(targets = "net.stirdrem.overgeared.screen.AbstractSmithingAnvilMenu", remap = false)
public interface SmithingAnvilMenuAccessor {
    @Invoker("getInputSlots")
    List<Integer> parafactory$getInputSlots();

    @Invoker("getResultSlot")
    Slot parafactory$getResultSlot();
}
