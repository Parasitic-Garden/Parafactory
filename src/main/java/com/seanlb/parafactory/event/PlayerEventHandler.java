package com.seanlb.parafactory.event;

import com.seanlb.parafactory.Config;
import com.seanlb.parafactory.ModItems;
import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.item.ParasiteCommandWand;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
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

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        var player = event.getEntity();
        var level = player.level();
        if (level.isClientSide()) return;
        var serverLevel = (ServerLevel)level;

        var playerAttackTarget = event.getTarget();
        if (!(playerAttackTarget instanceof LivingEntity playerAttackTargetLivingEntity)) return;
        assert player instanceof IParasite;
        assert !(playerAttackTarget instanceof IParasite);

        var handItem = player.getItemInHand(InteractionHand.MAIN_HAND);
        // If the player is holding a command wand and hitting a mob, then we use the parasites bound to the wand.
        // Otherwise, we search for every parasite in range and call for help.
        if (handItem.is(ModItems.PARASITE_COMMAND_STICK.get())) {
            var tag = handItem.getTag();
            if (tag == null || !tag.contains(ParasiteCommandWand.TAG_BOUND_PARASITES_LIST, Tag.TAG_LIST)) return;

            var boundParasiteUuidTagList = tag.getList(ParasiteCommandWand.TAG_BOUND_PARASITES_LIST, Tag.TAG_COMPOUND);
            var parasiteGatherCount = 0;
            for (var it : boundParasiteUuidTagList) {
                var compoundTag = (CompoundTag)it;
                if (compoundTag == null) continue;
                var parasite = serverLevel.getEntity(compoundTag.getUUID(ParasiteCommandWand.TAG_BOUND_PARASITES_LIST_IT));
                if (parasite == null) continue;
                assert parasite instanceof IParasite;
                assert parasite instanceof Mob;
                var parasiteMob = (Mob)parasite;
                // @cleanup: this does not go through the ParasiteAttractionManager, which may be problematic? But we'll leave it here for now.
                parasiteMob.getNavigation().moveTo(playerAttackTarget.position().x(), playerAttackTarget.position().y(), playerAttackTarget.position().z(), Config.parasiteHelpPlayerMoveSpeed);
                parasiteMob.setTarget(playerAttackTargetLivingEntity);
                parasiteGatherCount++;
            }
            if (parasiteGatherCount == 0) player.displayClientMessage(Component.translatable("message.parafactory.parasite_command_stick.gather_failure"), true);
            else player.displayClientMessage(Component.translatable("message.parafactory.parasite_command_stick.gather_success", parasiteGatherCount), true);

            event.cancel();
        }
        else {
            ((IParasite) player).onAttacked(playerAttackTargetLivingEntity);
        }
    }
}
