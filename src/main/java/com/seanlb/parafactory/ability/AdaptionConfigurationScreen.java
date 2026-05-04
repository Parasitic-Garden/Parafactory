package com.seanlb.parafactory.ability;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;

// @todo: Currently I have no idea how to do the search bar without creating buttons in render().
// The current accessibility feature is that we at least sort all the damage types alphabetically.
@OnlyIn(Dist.CLIENT)
public class AdaptionConfigurationScreen extends Screen {
    public ParasiteAbilityCapability capability;

    public int guiWidth = 0;
    public int guiHeight = 0;
    public int guiBeginX = 0;
    public int guiBeginY = 0;
    public int windowWidth = 0;
    public int windowHeight = 0;
    public int ch = 0;
    public int simultaneousAdaptionEntryDrawCount = 0;
    public int damageTypeListAlignX = 0;

    public ArrayList<Component> damageTypeComponents;
    public int scrollOffsetIndex = 0;
    // These two fields are cached values. We don't want to aggregate through the map every single frame.
    public ArrayList<Tuple<ResourceLocation, Integer>> damageAdaptions;  // This is here because the one in capability is a map and we cannot array subscript it.
    public int adaptionPointUsed = 0;
    // @warn: They will be out of sync with this.capability.
    // Use these cached values in render. Data will be sent to this.capability when the screen is closed.

    public int adaptionPointMessageWidth = 0;
    public Component adaptionPointMessage = Component.empty();

//    @Nullable public EditBox searchEditBox;

    public AdaptionConfigurationScreen(Component title) {
        super(title);
    }

    @Override
    protected void init() {
        super.init();

        var minecraft = this.minecraft;
        if (minecraft == null) return;
        var level = minecraft.level;
        if (level == null) return;
        var player = minecraft.player;
        if (player == null) return;

        // Most of these are unnecessary, but since we'll cache some things here, we might as well cache all of those.

        /* -------- CAPABILITY -------- */
        var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
        if (capabilityOptional.isEmpty()) return;
        this.capability = capabilityOptional.get();

        /* -------- NUMBERS -------- */
        var font = minecraft.font;
        var window = this.minecraft.getWindow();
        this.ch = font.lineHeight;

        this.windowWidth = window.getGuiScaledWidth();
        this.windowHeight = window.getGuiScaledHeight();

        this.guiWidth = (int)(this.windowWidth * 0.8);
        this.guiHeight = (int)(this.windowHeight * 0.8);
        this.guiBeginX = this.windowWidth / 2 - this.guiWidth / 2;
        this.guiBeginY = this.windowHeight / 2 - this.guiHeight / 2;
        this.damageTypeListAlignX = this.guiBeginX + this.guiWidth * 2 / 3;;

        /* -------- DAMAGE TYPES -------- */
        this.damageTypeComponents = new ArrayList<>();
        this.damageAdaptions = new ArrayList<>();
        this.adaptionPointUsed = 0;
        for (var it : this.capability.damageAdaption.entrySet()) {
            this.damageTypeComponents.add(Component.translatable("message.parafactory.adaption_configuration_screen.damage_type." + it.getKey().getNamespace() + "." + it.getKey().getPath()));
            this.damageAdaptions.add(new Tuple<>(it.getKey(), it.getValue()));
            this.adaptionPointUsed += it.getValue();
        }
        this.damageAdaptions.sort(Comparator.comparing(p -> p.getA().getNamespace() + "." + p.getA().getPath()));
        this.damageTypeComponents.sort(Comparator.comparing(Component::getString));

        this.simultaneousAdaptionEntryDrawCount = this.guiHeight / this.ch / 2 - 4;
        if (this.simultaneousAdaptionEntryDrawCount > this.damageAdaptions.size()) this.simultaneousAdaptionEntryDrawCount = this.damageAdaptions.size();  // If the player wants a UI for ants.

        /* -------- STRINGS -------- */
        this.adaptionPointMessage = Component.translatable("message.parafactory.adaption_configuration_screen.available_points", this.capability.adaptionPoints - this.adaptionPointUsed);
        this.adaptionPointMessageWidth = this.font.width(this.adaptionPointMessage);

        /* -------- BUTTONS -------- */
        for (int i = 0; i < this.simultaneousAdaptionEntryDrawCount; i++) {
            final var ii = i;
            this.addRenderableWidget(
                    new PlainTextButton(this.guiBeginX + this.guiWidth - this.ch * 2, this.guiBeginY + 4 * this.ch + 2 * this.ch * i, this.ch, this.ch, Component.literal("+"), button -> {
                        if (this.adaptionPointUsed >= this.capability.adaptionPoints) {
                            player.displayClientMessage(Component.translatable("message.parafactory.adaption_configuration_screen.not_enough_points"), false);
                            return;
                        }

                        var pair = this.damageAdaptions.get(ii + this.scrollOffsetIndex);  // This has to be inside the function because this.scrollOffsetIndex can change.
                        if (pair.getB() >= ParasiteAbilityCapability.MAX_ADAPTION_POINTS_PER_DAMAGE_TYPE) {
                            player.displayClientMessage(Component.translatable("message.parafactory.adaption_configuration_screen.point_limit_reached", ParasiteAbilityCapability.MAX_ADAPTION_POINTS_PER_DAMAGE_TYPE), false);
                            return;
                        }

                        // The available adaption point has been changed and needs to be recalculated. Same as decrease button.
                        // This value is purely client-side and is only displayed for better accessibility because you don't need to manually add up all the values.
                        // So, there is no point in making a function for this.
                        this.adaptionPointUsed++;
                        this.adaptionPointMessage = Component.translatable("message.parafactory.adaption_configuration_screen.available_points", this.capability.adaptionPoints - this.adaptionPointUsed);
                        this.adaptionPointMessageWidth = this.font.width(this.adaptionPointMessage);
                        pair.setB(pair.getB() + 1);
                    }, this.font));
            this.addRenderableWidget(
                    new PlainTextButton(this.guiBeginX + this.guiWidth - this.ch * 6, this.guiBeginY + 4 * this.ch + 2 * this.ch * i, this.ch, this.ch, Component.literal("-"), button -> {
                        var pair = this.damageAdaptions.get(ii + this.scrollOffsetIndex);  // @copypasta
                        if (pair.getB() <= 0) {
                            player.displayClientMessage(Component.translatable("message.parafactory.adaption_configuration_screen.already_zero"), false);
                            return;
                        }
                        // @copypasta
                        this.adaptionPointUsed--;
                        this.adaptionPointMessage = Component.translatable("message.parafactory.adaption_configuration_screen.available_points", this.capability.adaptionPoints - this.adaptionPointUsed);
                        this.adaptionPointMessageWidth = this.font.width(this.adaptionPointMessage);
                        pair.setB(pair.getB() - 1);
                    }, this.font));

            /* -------- SEARCH BAR -------- */
//            this.searchEditBox = new EditBox(this.font, this.guiBeginX + 2 * this.ch, this.guiBeginY + 2 * this.ch, this.guiWidth - 4 * this.ch, this.ch, Component.empty());
//            this.addRenderableWidget(this.searchEditBox);



            super.init();
        }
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

        if (this.scrollOffsetIndex + this.simultaneousAdaptionEntryDrawCount > this.capability.damageAdaption.size())
            this.scrollOffsetIndex = this.capability.damageAdaption.size() - this.simultaneousAdaptionEntryDrawCount;
        if (this.scrollOffsetIndex < 0) this.scrollOffsetIndex = 0;

        return super.mouseScrolled(mouseX, mouseY, deltaScroll);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (this.minecraft == null) return;

        /* -------- BACKGROUND -------- */
        graphics.fill(this.guiBeginX, this.guiBeginY, this.guiBeginX + this.guiWidth, this.guiBeginY + this.guiHeight, 0xBB150003);
        graphics.renderOutline(this.guiBeginX, this.guiBeginY, this.guiWidth, this.guiHeight, 0xFF000000);  // Fuck you. RenderOutline is (x, y, w, h)

        /* -------- AVAILABLE ADAPTIONS -------- */
        assert this.capability.damageAdaption.size() == this.damageTypeComponents.size();
        for (int i = 0; i < this.simultaneousAdaptionEntryDrawCount; i++) {
            var arrayIndex = i + this.scrollOffsetIndex;
            var damageTypeComponent = this.damageTypeComponents.get(arrayIndex);
            var damageAdaptionTuple = this.damageAdaptions.get(arrayIndex);
            var damageTypeComponentWidth = this.font.width(damageTypeComponent);

            var drawY = this.guiBeginY + 4 * this.ch + 2 * this.ch * i;

            graphics.drawString(this.font, Component.literal(String.format("%.0f%%", 100 * ParasiteAbilityCapability.getAdaptionProbabilityFromPoints(damageAdaptionTuple.getB()))), this.damageTypeListAlignX + this.ch * 2, drawY, 0xFFFFFFFF);
            graphics.drawString(this.font, Component.literal(damageAdaptionTuple.getB().toString()), this.guiBeginX + this.guiWidth - this.ch * 4, drawY, 0xFFFFFFFF);
            graphics.drawString(this.font, damageTypeComponent, this.damageTypeListAlignX - damageTypeComponentWidth, drawY, 0xFFFFFFFF);
        }

        /* -------- ADAPTION POINTS -------- */
        graphics.drawString(this.font, this.adaptionPointMessage, this.guiBeginX + this.guiWidth - 2 * this.ch - this.adaptionPointMessageWidth, this.guiBeginY + this.guiHeight - 2 * this.ch, 0xFFFFAAAA);

        /* -------- CURSOR MESSAGE -------- */
        var shouldDisplayCursorMessage = false;
        Component cursorMessage = Component.empty();
        if (mouseX > this.damageTypeListAlignX && mouseX < this.damageTypeListAlignX + 4 * this.ch && mouseY > this.guiBeginY + 4 * this.ch && mouseY < this.guiBeginY + this.height) {
            shouldDisplayCursorMessage = true;
            cursorMessage = Component.translatable("message.parafactory.adaption_configuration_screen.adaption_probability");
        }

        if (shouldDisplayCursorMessage) {
            var cursorMessageWidth = this.font.width(cursorMessage);
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 114);
            graphics.fill(mouseX, mouseY, mouseX + cursorMessageWidth + 2 * this.ch, mouseY + 2 * this.ch, 0x99000000);
            graphics.renderOutline(mouseX, mouseY, cursorMessageWidth + 2 * this.ch, 2 * this.ch, 0xFFFFFFFF);
            graphics.drawString(this.font, cursorMessage, mouseX + this.ch, mouseY + this.ch / 2, 0xFFFFFFFF);
            graphics.pose().popPose();
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        var packet = new ParafactoryPacket();
        packet.type = ParafactoryPacket.ParafactoryPacketType.ClientToServer_ConfigureAdaption;
        for (var it : this.damageAdaptions)
        {
            packet.damageAdaption.put(it.getA(), it.getB());
            this.capability.damageAdaption.put(it.getA(), it.getB());
        }

        Parafactory.NETWORK_CHANNEL.sendToServer(packet);

        super.onClose();
    }
}
