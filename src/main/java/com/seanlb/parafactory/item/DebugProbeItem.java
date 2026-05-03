package com.seanlb.parafactory.item;

import com.seanlb.parafactory.Config;
import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.ability.AdaptionConfigurationScreen;
import com.seanlb.parafactory.mixinInterface.IParasitePlayerFoodData;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.tdddd.epca.impl.entity.IParasite;

public class DebugProbeItem extends Item {
    public DebugProbeItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext useOnContext) {
        var level = useOnContext.getLevel();
        if (level.isClientSide())
        {
            Minecraft.getInstance().setScreen(new AdaptionConfigurationScreen(Component.translatable("message.parafactory.adaption_configuration_screen.title")));
            return InteractionResult.SUCCESS;
        }

        var player = useOnContext.getPlayer();
        if (player instanceof IParasite) player.sendSystemMessage(Component.literal("You have succeeded in the Mixin industry."));
        else if (player != null) player.sendSystemMessage(Component.literal("Failed to mixin."));
        else return InteractionResult.PASS;

        // @copypasta from ParasiteCommandStick.
        var position = useOnContext.getClickedPos();
        var area = new AABB(position).inflate(0.5);
        var mobs = level.getEntitiesOfClass(Mob.class, area, entity -> true);
        for (var it : mobs) {
            player.sendSystemMessage(Component.literal("There is a " + it.getName()));
        }
        player.sendSystemMessage(Component.literal("Position: " + position));

        return InteractionResult.SUCCESS;
    }
}
