package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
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

    public Inventory playerInventory;

    public int guiWidth = 0;
    public int guiHeight = 0;
    public int guiBeginX = 0;
    public int guiBeginY = 0;
    public int ch = 0;

    public int inventoryBeginY = 0;
    public int outputSlotsBeginX = 0;
    public int outputSlotsBeginY = 0;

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

        this.inventoryBeginY = this.guiBeginY + this.guiHeight - 8 - 18 - 4 - 3 * 18 - 8 - this.ch - 8;
        this.outputSlotsBeginX = this.guiBeginX + this.guiWidth - (this.guiWidth - 9 * 18 - 8 - 8) / 2 - 9 - 18;
        this.outputSlotsBeginY = this.guiBeginY + this.guiHeight - 8 - 3 * 18;

        // For JEI to get out of the way.
        this.imageWidth = this.guiWidth;
        this.imageHeight = this.guiHeight;
        this.leftPos = this.guiBeginX;
        this.topPos = this.guiBeginY;

        this.inventoryLabelY = 114514;
        this.titleLabelY = 114514;
    }

    /* Each slot of the inventory takes 18 px.
     * There is a 4 px gap between backpack and the hotbar.
     *
     *
     *  8 +------------
     * ch | Inventory Title
     *  8 |
     * 18 | 9-17
     * 18 | 18-26
     * 18 | 27-35
     *  4 |
     * 18 | 0-8
     *  8 +------------     < this.guiBeginY + this.guiHeight
     *
     * Margin of the inventory (8 px) also applies horizontally.
     */
    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(this.guiBeginX, this.guiBeginY, this.guiBeginX + this.guiWidth, this.guiBeginY + this.guiHeight, 0x99000000);
        graphics.renderOutline(this.guiBeginX, this.guiBeginY, this.guiWidth, this.guiHeight, 0xFF000000);
        graphics.fill(this.guiBeginX, this.inventoryBeginY, this.guiBeginX + 2 * 8 + 9 * 18, this.guiBeginY + this.guiHeight, 0x33FFFFFF);
        graphics.renderOutline(this.guiBeginX, this.inventoryBeginY, 2 * 8 + 9 * 18, this.guiBeginY + this.guiHeight - this.inventoryBeginY, 0xFF000000);

        graphics.fill(this.outputSlotsBeginX, this.outputSlotsBeginY, this.outputSlotsBeginX + 3 * 18, this.outputSlotsBeginY + 3 * 18, 0x33FFFFFF);
        graphics.renderOutline(this.outputSlotsBeginX, this.outputSlotsBeginY, 3 * 18, 3 * 18, 0xFFFFFFFF);
        //this.addSlot(new SlotItemHandler(blockEntity.inventory, i + 1, , guiHeight - 8 - 3 * 18 + (i / 3) * 18));


        graphics.drawString(this.font, this.playerInventoryTitle, this.guiBeginX + 8, this.inventoryBeginY + 8, 0xFFFFFF);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) { event.enqueueWork(() -> MenuScreens.register(Parafactory.BIOMASS_DISSOLVER_MENU.get(), BiomassDissolverScreen::new)); }
}
