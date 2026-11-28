package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Parafactory.MODID)
public abstract class WrenchDismantleMachine {
    public static final TagKey<Item> FORGE_WRENCHES       = ItemTags.create(ResourceLocation.parse("forge:wrenches"));
    public static final TagKey<Item> FORGE_TOOLS_WRENCHES = ItemTags.create(ResourceLocation.parse("forge:tools/wrench"));

    public static boolean isWrench(ItemStack itemStack) {
        return !itemStack.isEmpty() && (itemStack.is(FORGE_WRENCHES) || itemStack.is(FORGE_TOOLS_WRENCHES));
    }

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getSide().isServer()) return;

        var player = event.getEntity();
        var level = event.getLevel();
        assert level instanceof ServerLevel;

        if (player.isShiftKeyDown() && WrenchDismantleMachine.isWrench(event.getItemStack())) {
            var block = level.getBlockState(event.getPos()).getBlock();
            var isParafactoryMachine = block instanceof BiomassDissolverBlock || block instanceof DimensionalWormholeProjectorBlock;
            if (!isParafactoryMachine) return;

            level.destroyBlock(event.getPos(), true, player);
        }
    }
}
