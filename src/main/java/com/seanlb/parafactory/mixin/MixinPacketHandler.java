package com.seanlb.parafactory.mixin;

import de.ellpeck.actuallyadditions.mod.inventory.ContainerLaserRelayItemWhitelist;
import de.ellpeck.actuallyadditions.mod.network.IDataHandler;
import de.ellpeck.actuallyadditions.mod.network.PacketHandler;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PacketHandler.class, remap = false)
public abstract class MixinPacketHandler {
    @Shadow @Final @Mutable public static IDataHandler GUI_BUTTON_TO_CONTAINER_HANDLER;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void replaceHandler(CallbackInfo callbackInfo) {
        GUI_BUTTON_TO_CONTAINER_HANDLER = (compound, context) -> {
            Level world = context.getSender().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(compound.getString("WorldID"))));
            Entity entity = world.getEntity(compound.getInt("PlayerID"));
            if (entity instanceof Player p) {
                AbstractContainerMenu container = p.containerMenu;
                if (container instanceof ContainerLaserRelayItemWhitelist reactorContainer) {  // @changed
                    reactorContainer.tile.onButtonPressed(compound.getInt("ButtonID"), (Player)entity);
                }
            }
        };
    }
}
