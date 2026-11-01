package com.seanlb.parafactory.graphics;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.seanlb.parafactory.Parafactory;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = Parafactory.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientGraphicsRegister {
    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Parafactory.BIOMASS_DISSOLVER_BLOCK_ENTITY.get(), BiomassDissolverRenderer::new);
        event.registerBlockEntityRenderer(Parafactory.DIMENSIONAL_WORMHOLE_PROJECTOR_BLOCK_ENTITY.get(), DimensionalWormholeProjectorRenderer::new);
    }



    public static @Nullable ShaderInstance DIMENSIONAL_WORMHOLE_PROJECTOR_CUBE_SHADER = null;

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) {
        Parafactory.LOGGER.info("Loading shaders for Parafactory.");
        try {
            var instance = new ShaderInstance(event.getResourceProvider(), ResourceLocation.parse("parafactory:dimensional_wormhole_projector_cube"), DefaultVertexFormat.POSITION_COLOR_TEX);
            event.registerShader(instance, i -> DIMENSIONAL_WORMHOLE_PROJECTOR_CUBE_SHADER = i);
        } catch (Exception e) {
            Parafactory.LOGGER.warn("Cannot load shader for dimensional wormhole projector cube shader.");
        }
    }
}
