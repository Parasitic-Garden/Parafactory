package com.seanlb.parafactory.interop;

import com.seanlb.parafactory.Config;
import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.ability.ParafactoryPacket;
import com.seanlb.parafactory.ability.ParasiteAbilityCapability;
import com.seanlb.parafactory.mixin.StageIBeckonAccessor;
import com.seanlb.parafactory.mixin.StageIIBeckonAccessor;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import org.tdddd.epca.impl.entity.entity.link.StageIBeckon;
import org.tdddd.epca.impl.entity.entity.link.StageIIBeckon;
import org.tdddd.epca.impl.sounds.ModSoundEvents;
import pokefenn.totemic.init.ModItems;

@Mod.EventBusSubscriber(modid = Parafactory.MODID)
public class PlayerInteropEventHandler {
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        var player = event.getEntity();
        var level = player.level();
        if (level.isClientSide()) return;

        var item = event.getItemStack();
        if (!item.is(ModItems.totem_whittling_knife.get())) return;

        var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
        if (capabilityOptional.isEmpty()) return;
        var capability = capabilityOptional.get();

        if (capability.biomass < 20) {
            player.displayClientMessage(Component.translatable("message.parafactory.interop.totemic_knife_cut"), true);
            return;
        }

        capability.biomass -= 20;
        var packet = new ParafactoryPacket();
        packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateBiomass;
        packet.biomass = capability.biomass;
        assert player instanceof ServerPlayer;
        Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer)player), packet);

        level.addFreshEntity(new ItemEntity(level, player.getX(), player.getY(), player.getZ(), new ItemStack(org.tdddd.epca.impl.items.ModItems.INFESTED_FLESH.get())));
        level.playSound(null, player.blockPosition(), ModSoundEvents.INCOMPLETE_FORM_IDLE3.get(), SoundSource.PLAYERS);
    }
}
