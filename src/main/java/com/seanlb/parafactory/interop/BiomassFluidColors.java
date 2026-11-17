package com.seanlb.parafactory.interop;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.seanlb.parafactory.Parafactory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Mod.EventBusSubscriber(modid = Parafactory.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BiomassFluidColors {
    private static final double TRACK_LUMINANCE = luminance(0x8b8b8b);
    private static final Map<ResourceLocation, Optional<ResourceLocation>> MASKS = new HashMap<>();
    private static final Map<ResourceLocation, Integer> SPRITE_COLORS = new HashMap<>();
    private static final Map<Integer, Integer> PIPE_COLORS = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, Integer> entry) {
            return this.size() > 256;
        }
    };

    private BiomassFluidColors() {}

    static int getColor(FluidStack fluid) {
        try {
            var extension = IClientFluidTypeExtensions.of(fluid.getFluid());
            var still = extension.getStillTexture(fluid);
            if (still == null) return -1;
            int rgb = SPRITE_COLORS.computeIfAbsent(still, BiomassFluidColors::sampleSprite);
            if (rgb < 0) return -1;
            int tint = extension.getTintColor(fluid);
            int tinted = rgb(channel(rgb, 16) * channel(tint, 16) / 255,
                    channel(rgb, 8) * channel(tint, 8) / 255, channel(rgb, 0) * channel(tint, 0) / 255);
            return PIPE_COLORS.computeIfAbsent(tinted, BiomassFluidColors::contrastWithTrack);
        } catch (RuntimeException unavailable) {
            return -1;
        }
    }

    private static int sampleSprite(ResourceLocation still) {
        var sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(still);
        var contents = sprite.contents();
        if (contents.name().equals(MissingTextureAtlasSprite.getLocation())) return -1;
        int frame = contents.getUniqueFrames().findFirst().orElse(0);
        long red = 0, green = 0, blue = 0, weight = 0;
        for (int y = 0; y < contents.height(); y++) {
            for (int x = 0; x < contents.width(); x++) {
                int pixel = sprite.getPixelRGBA(frame, x, y);
                int alpha = channel(pixel, 24);
                red += channel(pixel, 0) * alpha;
                green += channel(pixel, 8) * alpha;
                blue += channel(pixel, 16) * alpha;
                weight += alpha;
            }
        }
        return weight == 0 ? -1 : rgb((int)(red / weight), (int)(green / weight), (int)(blue / weight));
    }

    private static int contrastWithTrack(int color) {
        double fluid = luminance(color) + 0.05;
        double track = TRACK_LUMINANCE + 0.05;
        if (Math.max(fluid, track) / Math.min(fluid, track) >= 3) return color;

        // Darken all channels together so the pipe keeps the fluid's hue.
        int dark = 0, light = 255;
        while (dark + 1 < light) {
            int scale = (dark + light) / 2;
            if (luminance(scaleColor(color, scale)) + 0.05 <= track / 3) dark = scale;
            else light = scale;
        }
        return scaleColor(color, dark);
    }

    private static int scaleColor(int color, int scale) {
        return rgb(channel(color, 16) * scale / 255, channel(color, 8) * scale / 255, channel(color, 0) * scale / 255);
    }

    private static double luminance(int color) {
        return 0.2126 * linear(channel(color, 16)) + 0.7152 * linear(channel(color, 8)) + 0.0722 * linear(channel(color, 0));
    }

    private static double linear(int channel) {
        double value = channel / 255.0;
        return value <= 0.04045 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
    }

    private static int channel(int color, int shift) { return (color >>> shift) & 255; }
    private static int rgb(int red, int green, int blue) { return red << 16 | green << 8 | blue; }

    static boolean draw(GuiGraphics graphics, ResourceLocation source, int x, int y, int u, int v,
                        int width, int height, int color) {
        if (width <= 0 || height <= 0) return true;
        if (color < 0) return false;
        var mask = MASKS.computeIfAbsent(source, BiomassFluidColors::loadMask);
        if (mask.isEmpty()) return false;

        var previous = RenderSystem.getShaderColor().clone();
        try {
            graphics.setColor(channel(color, 16) / 255f, channel(color, 8) / 255f, channel(color, 0) / 255f, previous[3]);
            graphics.blit(mask.get(), x, y, 0, u, v, width, height, 280, 256);
            return true;
        } catch (RuntimeException unavailable) {
            return false;
        } finally {
            RenderSystem.setShaderColor(previous[0], previous[1], previous[2], previous[3]);
        }
    }

    private static Optional<ResourceLocation> loadMask(ResourceLocation source) {
        var minecraft = Minecraft.getInstance();
        NativeImage image = null;
        DynamicTexture texture = null;
        try {
            try (var stream = minecraft.getResourceManager().open(source)) {
                image = NativeImage.read(NativeImage.Format.RGBA, stream);
            }
            // Keep the original alpha and UVs, removing only its baked green color.
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    image.setPixelRGBA(x, y, image.getPixelRGBA(x, y) | 0x00ffffff);
                }
            }
            texture = new DynamicTexture(image);
            return Optional.of(minecraft.getTextureManager().register("parafactory_biomass_injection", texture));
        } catch (IOException | RuntimeException unavailable) {
            if (texture != null) texture.close();
            else if (image != null) image.close();
            return Optional.empty();
        }
    }

    @SubscribeEvent
    public static void registerReloadListener(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> {
            var textures = Minecraft.getInstance().getTextureManager();
            MASKS.values().forEach(mask -> mask.ifPresent(textures::release));
            MASKS.clear();
            SPRITE_COLORS.clear();
            PIPE_COLORS.clear();
        });
    }
}
