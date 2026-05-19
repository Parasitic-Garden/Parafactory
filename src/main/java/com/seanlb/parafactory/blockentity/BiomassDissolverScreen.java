package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = Parafactory.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class BiomassDissolverScreen extends AbstractContainerScreen<BiomassDissolverMenu> {
    public Inventory playerInventory;

    public int guiWidth = 0;
    public int guiHeight = 0;
    public int guiBeginX = 0;
    public int guiBeginY = 0;
    public int ch = 0;

    public BiomassDissolverScreen(BiomassDissolverMenu menu, Inventory playerInventory, Component displayName) {
        super(menu, playerInventory, displayName);

        this.playerInventory = playerInventory;
    }

    @Override
    public void init() {
        super.init();

        var minecraft = this.minecraft;
        if (minecraft == null) return;

        /* -------- PRECOMPUTE NUMBERS -------- */
        var font = minecraft.font;
        this.ch = font.lineHeight;

        this.guiWidth = (int)(this.width * 0.6);
        this.guiHeight = (int)(this.height * 0.8);
        this.guiBeginX = this.width / 2 - this.guiWidth / 2;
        this.guiBeginY = this.height / 2 - this.guiHeight / 2;

        // For JEI to get out of the way.
        this.imageWidth = this.guiWidth;
        this.imageHeight = this.guiHeight;
        this.leftPos = this.guiBeginX;
        this.topPos = this.guiBeginY;

        this.inventoryLabelY = this.guiHeight - 4 - 8 - 4 * 18 - 8 - this.ch;

        this.updateSlotPositionsAfterWindowResized();
    }

    public void updateSlotPositionsAfterWindowResized() {
        this.menu.slots.clear();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                var newSlot = new Slot(this.playerInventory, j + i * 9 + 9, 8 + 18 * j, this.guiHeight - 4 * 18 - 4 - 8 + 18 * i);
                this.menu.slots.add(newSlot);
            }
        }
        for (int i = 0; i < 9; i++) {
            var newSlot = new Slot(this.playerInventory, i, 8 + 18 * i, this.guiHeight - 8 - 18);
            this.menu.slots.add(newSlot);
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(this.guiBeginX, this.guiBeginY, this.guiBeginX + this.guiWidth, this.guiBeginY + this.guiHeight, 0x99FFFFFF);
        graphics.renderOutline(this.guiBeginX, this.guiBeginY, this.guiWidth, this.guiHeight, 0xFFFFFFFF);  // see AdaptionConfigurationScreen.

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {

    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) { event.enqueueWork(() -> MenuScreens.register(Parafactory.BIOMASS_DISSOLVER_MENU.get(), BiomassDissolverScreen::new)); }
}
