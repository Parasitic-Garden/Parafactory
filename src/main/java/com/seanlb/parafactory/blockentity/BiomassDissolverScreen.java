package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.NotNull;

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
                    Component.translatable("message.parafactory.biomass_dissolver_screen.energy", this.menu.blockEntity.energy.getEnergyStored(), this.menu.blockEntity.energy.getMaxEnergyStored()),
                    mouseX, mouseY
            );

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(this.backgroundLocation, this.leftPos, this.topPos, 0, 0, 16, 256, 184, 280, 256);

        var energyPercentage = 1.0 * this.menu.blockEntity.energy.getEnergyStored() / this.menu.blockEntity.energy.getMaxEnergyStored();
        var energyDrawHeight = (int)(74.0 * energyPercentage);
        graphics.blit(this.backgroundLocation, this.leftPos + 238, this.topPos + 176 - energyDrawHeight, 0, 259, 118, 10, energyDrawHeight, 280, 256);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) { event.enqueueWork(() -> MenuScreens.register(Parafactory.BIOMASS_DISSOLVER_MENU.get(), BiomassDissolverScreen::new)); }
}
