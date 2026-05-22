package com.seanlb.parafactory.blockentity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.seanlb.parafactory.Parafactory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = Parafactory.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class BiomassDissolverScreen extends AbstractContainerScreen<BiomassDissolverMenu> {
    public BiomassDissolverScreen(BiomassDissolverMenu menu, Inventory playerInventory, Component displayName) {
        super(menu, playerInventory, displayName);
        this.playerInventory = playerInventory;
    }

    public ResourceLocation backgroundLocation = ResourceLocation.parse("parafactory:textures/gui/biomass_dissolver.png");

    public Inventory playerInventory;

    @Override
    public void init() {
        var minecraft = this.minecraft;
        if (minecraft == null) return;

        this.imageWidth = 256;
        this.imageHeight = 184;

        this.titleLabelY = 114514;
        this.inventoryLabelY = 114514;

        super.init();
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        var mouseXInGui = mouseX - this.getGuiLeft();
        var mouseYInGui = mouseY - this.getGuiTop();

        if (mouseXInGui >= 238 && mouseXInGui <= 247 && mouseYInGui >= 102 && mouseYInGui <= 175)
            graphics.renderTooltip(this.font,
                    Component.translatable("message.parafactory.screen.energy", this.menu.blockEntity.energyStorage.getEnergyStored(), this.menu.blockEntity.energyStorage.getMaxEnergyStored()),
                    mouseX, mouseY
            );

        if (mouseYInGui >= 25 && mouseYInGui <= 89) {
            var fluidStorage = this.menu.blockEntity.fluidStorage;
            for (int i = 0; i < fluidStorage.fluidStacks.size(); i++) {
                var fluidStack = fluidStorage.fluidStacks.get(i);
                if (mouseXInGui >= 30 + 24 * i && mouseXInGui <= 46 + 24 * i) {
                    graphics.renderTooltip(this.font,
                            List.of(fluidStack.getDisplayName(), Component.translatable("message.parafactory.screen.fluid", fluidStack.getAmount(), fluidStorage.fluidMaxAmounts.get(i))),
                            Optional.empty(), mouseX, mouseY);
                    break;
                }
            }
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(this.backgroundLocation, this.leftPos, this.topPos, 0, 0, 16, 256, 184, 280, 256);

        var energyPercentage = 1.0 * this.menu.blockEntity.energyStorage.getEnergyStored() / this.menu.blockEntity.energyStorage.getMaxEnergyStored();
        var energyDrawHeight = (int)(74.0 * energyPercentage);
        graphics.blit(this.backgroundLocation, this.leftPos + 238, this.topPos + 176 - energyDrawHeight, 0, 259, 118, 10, energyDrawHeight, 280, 256);

        var fluidStorage = this.menu.blockEntity.fluidStorage;
        for (int i = 0; i < fluidStorage.fluidStacks.size(); i++) {
            var fluidStack = fluidStorage.fluidStacks.get(i);
            var fluidType = IClientFluidTypeExtensions.of(fluidStack.getFluid());
            var fluidTextureResourceLocation = fluidType.getStillTexture();
            if (fluidTextureResourceLocation == null) continue;

            // @gippity: generated but edited in some places.
            var sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(fluidTextureResourceLocation);
            var color = fluidType.getTintColor(fluidStack);
            var fillRatio = 1.0 * fluidStack.getAmount() / this.menu.blockEntity.fluidStorage.fluidMaxAmounts.get(i);
            var renderHeight = (int)(fillRatio * 64);
            RenderSystem.setShaderColor(
                    ((color >> 16) & 0xFF) / 255f,
                    ((color >> 8) & 0xFF) / 255f,
                    (color & 0xFF) / 255f,
                    ((color >> 24) & 0xFF) / 255f
            );
            for (int yOffset = 0; yOffset < renderHeight; yOffset += 16)
                graphics.blit(this.leftPos + 30 + 24 * i, this.topPos + 25 + 64 - renderHeight + yOffset, 0, 16, Math.min(16, renderHeight - yOffset), sprite);
        }
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) { event.enqueueWork(() -> MenuScreens.register(Parafactory.BIOMASS_DISSOLVER_MENU.get(), BiomassDissolverScreen::new)); }
}
