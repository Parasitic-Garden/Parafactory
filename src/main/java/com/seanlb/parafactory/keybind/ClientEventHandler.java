package com.seanlb.parafactory.keybind;

import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.ability.AdaptionConfigurationScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = Parafactory.MODID, value = Dist.CLIENT)
public class ClientEventHandler {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) { // Only call code once as the tick event is called twice every tick
            while (ClientDistEventHandler.KEYMAPPING_OPEN_ADAPTION_CONFIGURATION.get().consumeClick()) {  // This is copied from Forge documentation. Why don't I use if here? https://docs.minecraftforge.net/en/latest/misc/keymappings/#within-the-game
                Minecraft.getInstance().setScreen(new AdaptionConfigurationScreen(Component.translatable("message.parafactory.adaption_configuration_screen.title")));
            }
        }
    }
}
