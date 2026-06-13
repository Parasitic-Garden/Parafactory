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

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;

        var player = event.getEntity();
        var level = player.level();
        if (level.isClientSide()) return;

        var item = event.getItemStack();
        if (!item.isEmpty()) return;

        var target = event.getTarget();
        if (player.isShiftKeyDown()) {  // Biomass sharing
            var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
            if (capabilityOptional.isEmpty()) return;
            var capability = capabilityOptional.get();

            if (capability.biomass < Config.beckonBiomassShare) {
                player.displayClientMessage(Component.translatable("message.parafactory.interop.beckon_share_biomass.not_enough", Config.beckonBiomassShare), true);
                return;
            }
            capability.biomass -= Config.beckonBiomassShare;

            var packet = new ParafactoryPacket();
            packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateBiomass;
            packet.biomass = capability.biomass;
            assert player instanceof ServerPlayer;
            Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer)player), packet);

            if (target instanceof StageIBeckon stageIBeckon) ((StageIBeckonAccessor) stageIBeckon).parafactory$spawnBiomass();
            else if (target instanceof StageIIBeckon stageIIBeckon) ((StageIIBeckonAccessor) stageIIBeckon).parafactory$spawnBiomass();

            level.playSound(null, player.blockPosition(), ModSoundEvents.INCOMPLETE_FORM_IDLE3.get(), SoundSource.PLAYERS);
            player.displayClientMessage(Component.translatable("message.parafactory.interop.beckon_share_biomass.success", Config.beckonBiomassShare), true);
        }
        else {                          // Beckon mode configuration
            if (!(target instanceof StageIBeckon || target instanceof StageIIBeckon)) return;

            // This is a 2-bit data. Default is 0b00.
            // value & 0b10 == 0 -> parasite spawning.
            // value & 0b01 == 0 -> block conversion.
            var configurationData = target.getPersistentData().contains("parafactory_beckon_configuration") ? target.getPersistentData().getInt("parafactory_beckon_configuration") : 0;
            configurationData++; configurationData %= 0b100;
            target.getPersistentData().putInt("parafactory_beckon_configuration", configurationData);

            player.displayClientMessage(Component.translatable("message.parafactory.interop.beckon_configuration_" + configurationData), true);
        }
    }
}
