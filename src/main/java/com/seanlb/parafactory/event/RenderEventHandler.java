package com.seanlb.parafactory.event;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.GuiOverlayManager;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = Parafactory.MODID)
public class RenderEventHandler {
    // Ref AppleSkin: https://github.com/squeek502/AppleSkin/blob/1.20.1-forge/java/squeek/appleskin/client/HUDOverlayHandler.java

    public static ResourceLocation FOOD_LEVEL_ELEMENT = ResourceLocation.parse("minecraft:food_level");
    @SubscribeEvent
    public static void onRenderGuiOverlayPre(RenderGuiOverlayEvent.Pre event)
    {
        if (event.getOverlay() != GuiOverlayManager.findOverlay(FOOD_LEVEL_ELEMENT)) return;

        var mc = Minecraft.getInstance();
        var gui = (ForgeGui) mc.gui;
        var isMounted = mc.player.getVehicle() instanceof LivingEntity;
        if (!isMounted && !mc.options.hideGui && gui.shouldDrawSurvivalElements()) event.cancel();
    }

    @SubscribeEvent
    public static void onRenderGuiOverlayPost(RenderGuiOverlayEvent.Post event)
    {
        if (event.getOverlay() != GuiOverlayManager.findOverlay(FOOD_LEVEL_ELEMENT)) return;

        Minecraft mc = Minecraft.getInstance();
        ForgeGui gui = (ForgeGui) mc.gui;
        boolean isMounted = mc.player.getVehicle() instanceof LivingEntity;
        if (!isMounted && !mc.options.hideGui && gui.shouldDrawSurvivalElements()) event.cancel();
    }}