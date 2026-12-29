package com.seanlb.parafactory.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "dev.compactmods.machines.room.RoomEventHandler", remap = false)
public abstract class MixinCompactRoomDrops {
    @Shadow
    private static boolean positionInsideRoom(Entity entity, Vec3 position) {
        throw new AssertionError();
    }

    @Inject(method = "entityJoined", cancellable = true, allow = 1,
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/event/entity/EntityJoinLevelEvent;setCanceled(Z)V"))
    private static void parafactory$keepCeilingDrops(EntityJoinLevelEvent event, CallbackInfo ci) {
        if (event.isCanceled() || !(event.getEntity() instanceof ItemEntity drop)) return;
        var machines = ModList.get().getModContainerById("compactmachines");
        if (machines.isEmpty() || !"6.0.3".equals(machines.get().getModInfo().getVersion().toString())) return;

        // 6.0.3 counts the floor as an interior layer, leaving the top layer out.
        // Only rejected drops reach this point. Check one block lower without moving the item.
        if (positionInsideRoom(drop, drop.position().subtract(0, 1, 0))) {
            ci.cancel(); // Skip this handler's veto and preserve the original stack and NBT.
        }
    }
}
