package com.seanlb.parafactory.event;

import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.biomass.BiomassCapability;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Parafactory.MODID)
public class CapabilityEventHandler {
    @SubscribeEvent
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.register(BiomassCapability.class);
    }

    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        var object = event.getObject();
        if (!(object instanceof Player)) return;

        event.addCapability(BiomassCapability.ID, new BiomassCapability.BiomassCapabilityProvider());
    }
}
