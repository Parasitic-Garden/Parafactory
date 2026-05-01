package com.seanlb.parafactory.event;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.tdddd.epca.impl.entity.IParasite;

@Mod.EventBusSubscriber(modid = Parafactory.MODID)
public class PlayerEventHandler {
    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        if (!(player instanceof IParasite parasite)) return;

        parasite.handleParasiteDamage(event.getSource(), event.getAmount());
    }
}
