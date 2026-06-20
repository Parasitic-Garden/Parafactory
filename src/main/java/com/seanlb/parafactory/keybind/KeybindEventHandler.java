package com.seanlb.parafactory.keybind;

import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.ability.AdaptionConfigurationScreen;
import com.seanlb.parafactory.ability.ParafactoryPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = Parafactory.MODID, value = Dist.CLIENT)
public class KeybindEventHandler {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            // This is copied from Forge documentation. Why don't I use if here? https://docs.minecraftforge.net/en/latest/misc/keymappings/#within-the-game
            while (KeybindRegisterHandler.KEYMAPPING_OPEN_ADAPTION_CONFIGURATION.get().consumeClick())
                Minecraft.getInstance().setScreen(new AdaptionConfigurationScreen(Component.translatable("message.parafactory.adaption_configuration_screen.title")));

            while (KeybindRegisterHandler.KEYMAPPING_HIVEMIND_TARGET.get().consumeClick()) {
                var hitResult = Minecraft.getInstance().hitResult;
                if (!(hitResult instanceof EntityHitResult entityHitResult)) break;
                var targetEntity = entityHitResult.getEntity();

                // Technically, we can check for whether the target is a parasite and early exit, but since we'll send it to the server, we don't check it.
                // If the performance is bad, then we might implement the check before we send the packet.
                var packet = new ParafactoryPacket();
                packet.type = ParafactoryPacket.ParafactoryPacketType.ClientToServer_HivemindTarget;
                packet.hivemindTargetEntityUuid = targetEntity.getUUID();
                Parafactory.NETWORK_CHANNEL.sendToServer(packet);
            }

            while (KeybindRegisterHandler.KEYMAPPING_ATTRACT_PARASITES.get().consumeClick()) {
                var packet = new ParafactoryPacket();
                packet.type = ParafactoryPacket.ParafactoryPacketType.ClientToServer_SetAttractParasitesToggle;
                Parafactory.NETWORK_CHANNEL.sendToServer(packet);
            }

            while (KeybindRegisterHandler.KEYMAPPING_CONSUME_ENTITY.get().consumeClick()) {
                var hitResult = Minecraft.getInstance().hitResult;  // @copypasta: from above
                if (!(hitResult instanceof EntityHitResult entityHitResult)) break;
                var targetEntity = entityHitResult.getEntity();

                var packet = new ParafactoryPacket();
                packet.type = ParafactoryPacket.ParafactoryPacketType.ClientToServer_ConsumeEntity;
                packet.consumeEntityTarget = targetEntity.getUUID();
                Parafactory.NETWORK_CHANNEL.sendToServer(packet);
            }

            while (KeybindRegisterHandler.KEYMAPPING_CLONE_INFESTED_SELF.get().consumeClick()) {
                var packet = new ParafactoryPacket();
                packet.type = ParafactoryPacket.ParafactoryPacketType.ClientToServer_CloneInfestedSelf;
                Parafactory.NETWORK_CHANNEL.sendToServer(packet);
            }
        }
    }
}
