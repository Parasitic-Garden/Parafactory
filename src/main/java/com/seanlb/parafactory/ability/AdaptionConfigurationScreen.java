package com.seanlb.parafactory.ability;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public class AdaptionConfigurationScreen extends Screen {
    public ArrayList<ResourceKey<DamageType>> damageTypes;
    public ArrayList<Component> damageTypeComponents;
    public int scrollOffsetIndex = 0;
    public int adaptionPoints = 0;

    public AdaptionConfigurationScreen(Component title) {
        super(title);
    }

    @Override
    protected void init() {
        var minecraft = this.minecraft;
        if (minecraft == null) return;
        var level = minecraft.level;
        if (level == null) return;

        this.damageTypes = new ArrayList<>(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).registryKeySet());
        this.damageTypeComponents = new ArrayList<>();
        for (var it : this.damageTypes)
            this.damageTypeComponents.add(Component.translatable("message.parafactory.adaption_configuration_screen.damage_type." + it.location().getNamespace() + "." + it.location().getPath()));
        super.init();

        var player = minecraft.player;
        if (player == null) return;
        var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE);
        capabilityOptional.ifPresent(capability -> this.adaptionPoints = capability.adaptionPoints);
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.minecraft == null) return super.keyPressed(keyCode, scanCode, modifiers);
        if (this.minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaScroll) {
        if (this.minecraft == null) return super.mouseScrolled(mouseX, mouseY, deltaScroll);
        if (deltaScroll > 0) this.scrollOffsetIndex--;
        else this.scrollOffsetIndex++;

        return super.mouseScrolled(mouseX, mouseY, deltaScroll);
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
        var guiBeginX = windowWidth / 2 - guiWidth / 2;
        var guiBeginY = windowHeight / 2 - guiHeight / 2;

        var simultaneousAdaptionEntryDrawCount = guiHeight / ch / 2 - 2;
        if (this.scrollOffsetIndex + simultaneousAdaptionEntryDrawCount > this.damageTypes.size())  this.scrollOffsetIndex = this.damageTypes.size() - simultaneousAdaptionEntryDrawCount;
        if (this.scrollOffsetIndex < 0) this.scrollOffsetIndex = 0;

        /* -------- BACKGROUND -------- */
        graphics.fill(guiBeginX, guiBeginY, guiBeginX + guiWidth, guiBeginY + guiHeight, 0xBB150003);
        graphics.renderOutline(guiBeginX, guiBeginY, guiWidth, guiHeight, 0xFF000000);  // Fuck you. RenderOutline is (x, y, w, h)

        /* -------- AVAILABLE ADAPTIONS -------- */
        assert this.damageTypes.size() == this.damageTypeComponents.size();
        var damageTypeListAlignX = guiBeginX + guiWidth * 2 / 3;
        for (int i = 0; i < Math.min(simultaneousAdaptionEntryDrawCount, this.damageTypes.size() - this.scrollOffsetIndex); i++) {
            var damageTypeComponent = this.damageTypeComponents.get(i + this.scrollOffsetIndex);
            var damageTypeComponentWidth = font.width(damageTypeComponent);

            graphics.drawString(font, damageTypeComponent, damageTypeListAlignX - damageTypeComponentWidth, guiBeginY + 2 * ch + 2 * ch * i, 0xFFFFFFFF);
        }

        /* -------- ADAPTION POINTS -------- */
        var adaptionPointComponent = Component.translatable("message.parafactory.adaption_configuration_screen.available_points", this.adaptionPoints);
        var adaptionPointWidth = font.width(adaptionPointComponent);
        graphics.drawString(font, adaptionPointComponent, guiBeginX + guiWidth - 2 * ch - adaptionPointWidth, guiBeginY + guiHeight - 2 * ch, 0xFFFFAAAA);


        /* -------- CURSOR MESSAGE -------- */
        if (mouseX < guiBeginX || mouseY < guiBeginY || mouseX > guiBeginX + guiWidth || mouseY > guiBeginY + guiHeight) return;
        var cursorMessage = Component.translatable("message.parafactory.adaption_configuration_screen.assign.single");
        var cursorMessageWidth = font.width(cursorMessage);
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 114);
        graphics.fill(mouseX, mouseY, mouseX + cursorMessageWidth + 2 * ch, mouseY + 2 * ch, 0x99000000);
        graphics.renderOutline(mouseX, mouseY, cursorMessageWidth + 2 * ch, 2 * ch, 0xFFFFFFFF);
        graphics.drawString(font, cursorMessage, mouseX + ch, mouseY + ch / 2, 0xFFFFFFFF);
        graphics.pose().popPose();

        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
