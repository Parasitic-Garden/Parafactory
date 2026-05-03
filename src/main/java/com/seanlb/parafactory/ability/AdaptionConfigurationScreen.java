package com.seanlb.parafactory.ability;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class AdaptionConfigurationScreen extends Screen {
    public static final ResourceLocation BACKGROUND_IMAGE_RESOURCE_LOCATION = ResourceLocation.parse("parafactory:textures/gui/adaption_configuration.png");

    public AdaptionConfigurationScreen(Component title) {
        super(title);
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.minecraft != null && this.minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (this.minecraft == null) return;
        var font = minecraft.font;
        var ch = font.lineHeight;
        var window = this.minecraft.getWindow();
        var windowWidth = window.getGuiScaledWidth();
        var windowHeight = window.getGuiScaledHeight();

        var guiWidth = (int)(windowWidth * 0.8);
        var guiHeight = (int)(windowHeight * 0.8);

        graphics.fill(windowWidth / 2 - guiWidth / 2, windowHeight / 2 - guiHeight / 2, windowWidth / 2 + guiWidth / 2, windowHeight / 2 + guiHeight / 2, 0xBB150003);
        graphics.renderOutline(windowWidth / 2 - guiWidth / 2, windowHeight / 2 - guiHeight / 2, guiWidth, guiHeight, 0xFF000000);  // Fuck you. RenderOutline is (x, y, w, h)

        if (mouseX < windowWidth / 2 - guiWidth / 2 || mouseY < windowHeight / 2 - guiHeight / 2
            || mouseX > windowWidth / 2 + guiWidth / 2 || mouseY > windowHeight / 2 + guiHeight / 2) return;

        var cursorMessage = Component.translatable("message.parafactory.adaption_configuration_screen.assign.single");
        var cursorMessageWidth = font.width(cursorMessage);
        graphics.fill(mouseX, mouseY, mouseX + cursorMessageWidth + 2 * ch, mouseY + 2 * ch, 0x99000000);
        graphics.renderOutline(mouseX, mouseY, cursorMessageWidth + 2 * ch, 2 * ch, 0xFFFFFFFF);
        graphics.drawString(font, cursorMessage, mouseX + ch, mouseY + ch / 2, 0xFFFFFFFF);

        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
