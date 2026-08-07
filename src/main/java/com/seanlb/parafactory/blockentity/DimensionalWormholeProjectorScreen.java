package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = Parafactory.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DimensionalWormholeProjectorScreen extends AbstractContainerScreen<DimensionalWormholeProjectorMenu> {
    public DimensionalWormholeProjectorScreen(DimensionalWormholeProjectorMenu menu, Inventory playerInventory, Component displayName) {
        super(menu, playerInventory, displayName);
    }

    public ResourceLocation backgroundLocation = ResourceLocation.parse("parafactory:textures/gui/dimensional_wormhole_projector.png");


    @Override
    protected void init() {
        var minecraft = this.minecraft;
        if (minecraft == null) return;

        this.imageWidth = 280;
        this.imageHeight = 200;

        this.titleLabelY = 114514;
        this.inventoryLabelY = 114514;

        super.init();
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        var mouseXInGui = mouseX - this.getGuiLeft();
        var mouseYInGui = mouseY - this.getGuiTop();

        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);

        if (this.menu.blockEntity.currentRecipe == null) {
            var splitMessage = font.split(Component.translatable("message.parafactory.ui.dimensional_wormhole_projector.machine_state.idle"), 260);
            for (int i = 0; i < splitMessage.size(); i++)
                graphics.drawString(this.font, splitMessage.get(i), this.leftPos + 10, (int)(this.topPos + 26 + i * font.lineHeight * 1.5), 0xFFFFFF);

            return;
        }
    }

    @Override
    public void renderBg(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        this.renderBackground(graphics);
        graphics.blit(this.backgroundLocation, this.leftPos, this.topPos, 0, 0, 0, 280, 200, 280, 256);
        graphics.drawString(this.font, Component.translatable("block.parafactory.dimensional_wormhole_projector"), this.leftPos + 10, this.topPos + 6, 0xFFFFFF);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) { event.enqueueWork(() -> MenuScreens.register(Parafactory.DIMENSIONAL_WORMHOLE_PROJECTOR_MENU.get(), DimensionalWormholeProjectorScreen::new)); }
}
