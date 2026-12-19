package com.seanlb.parafactory.blockentity;

import com.mojang.blaze3d.systems.RenderSystem;
import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.graphics.FluidSpriteDrawer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;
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
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);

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
    }

    @Override
    public void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        this.renderBackground(graphics);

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
            FluidSpriteDrawer.drawTiledSprite(graphics, this.leftPos + 30 + 24 * i, this.topPos + 89, 16, renderHeight, sprite);
        }
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);



        // Recipe progress
        var recipe = this.menu.blockEntity.currentRecipe;
        if (recipe == null) return;
        var progressProportion = 1.0 * this.menu.blockEntity.recipeProgressTicks / recipe.durationTicks;
        graphics.blit(this.backgroundLocation, this.leftPos + 30, this.topPos + 13, 0, 30, 5, (int)(progressProportion * 160), 6, 280, 256);

        if (!recipe.additionalItemInputs.isEmpty())
            graphics.blit(this.backgroundLocation, this.leftPos + 14, this.topPos + 36 - (int)(progressProportion * 11), 0, 259, 41, 4, (int)(progressProportion * 11), 280, 256);
        if (drawFluidProgress(graphics, progressProportion)) return;

        // A batch saved before tank assignments were recorded has only the original green bars.
        switch (recipe.fluidInputs.size()) {  // Intentional case fallthrough.
            case 4: graphics.blit(this.backgroundLocation, this.leftPos + 119, this.topPos + 20, 0, 160, 208, (int)(progressProportion * 32), 37, 280, 256);
            case 3: graphics.blit(this.backgroundLocation, this.leftPos + 95, this.topPos + 20, 0, 96, 208, (int)(progressProportion * 48), 29, 280, 256);
            case 2: graphics.blit(this.backgroundLocation, this.leftPos + 71, this.topPos + 20, 0, 0, 224, (int)(progressProportion * 64), 21, 280, 256);
            case 1: graphics.blit(this.backgroundLocation, this.leftPos + 47, this.topPos + 20, 0, 0, 208, (int)(progressProportion * 80), 13, 280, 256);
        }
    }

    private boolean drawFluidProgress(GuiGraphics graphics, double progress) {
        var inputs = menu.blockEntity.currentRecipe.fluidInputs;
        boolean mapped = false;
        for (int tank = 0; tank < menu.inputByTank.length; tank++) {
            int index = menu.inputByTank[tank] - 1;
            if (index < 0 || index >= inputs.size()) continue;
            mapped = true;
            drawPipe(graphics, tank, inputs.get(index), progress);
        }
        return mapped;
    }

    private void drawPipe(GuiGraphics graphics, int tank, FluidStack fluid, double progress) {
        var type = IClientFluidTypeExtensions.of(fluid.getFluid());
        var texture = type.getStillTexture(fluid);
        if (texture == null) return;
        var sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
        int tint = type.getTintColor(fluid);
        int x = leftPos + 47 + 24 * tank;
        int bottom = topPos + 33 + 8 * tank;
        int width = 80 - 16 * tank;
        int filled = (int) (progress * width);
        if (filled <= 0) return;
        RenderSystem.setShaderColor(((tint >> 16) & 255) / 255f, ((tint >> 8) & 255) / 255f,
                (tint & 255) / 255f, ((tint >>> 24) & 255) / 255f);
        try {
            // The horizontal run is visible in the six-pixel gaps between adjacent tanks.
            int lastGap = 24 * (menu.inputByTank.length - 1 - tank);
            for (int offset = 0; offset < filled && offset < lastGap; offset += 24)
                FluidSpriteDrawer.drawTiledSprite(graphics, x + offset, bottom, Math.min(6, filled - offset), 4, sprite);
            if (filled > lastGap)
                FluidSpriteDrawer.drawTiledSprite(graphics, x + lastGap, bottom, filled - lastGap, 4, sprite);
            if (filled > width - 4)
                FluidSpriteDrawer.drawTiledSprite(graphics, x + width - 4, bottom - 4, filled - width + 4, 9 + 8 * tank, sprite);
        } finally {
            RenderSystem.setShaderColor(1, 1, 1, 1);
        }
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) { event.enqueueWork(() -> MenuScreens.register(Parafactory.BIOMASS_DISSOLVER_MENU.get(), BiomassDissolverScreen::new)); }
}
