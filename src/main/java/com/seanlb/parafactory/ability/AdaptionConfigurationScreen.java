package com.seanlb.parafactory.ability;

import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.keybind.KeybindRegisterHandler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;

// @cleanup: this works but this is ugly.
@OnlyIn(Dist.CLIENT)
public class AdaptionConfigurationScreen extends Screen {
    public ParasiteAbilityCapability capability;

    public int guiWidth = 0;
    public int guiHeight = 0;
    public int guiBeginX = 0;
    public int guiBeginY = 0;
    public int ch = 0;
    public int maxSimultaneousItemCount = 0;
    public int damageTypeListAlignX = 0;

    // These two fields are cached values. We don't want to aggregate through the map every single frame.
    public int adaptionPointUsedCache = 0;
    // @warn: They will be out of sync with this.capability.
    //        Use these cached values in render. Data will be sent to this.capability when the screen is closed.

    public int adaptionPointMessageWidth = 0;
    public Component adaptionPointMessage = Component.empty();


    /* ---- SEARCH FUNCTION IMPL ---- */
    @Nullable public EditBox searchEditBox;
    public String searchString = "";
    public ArrayList<PlainTextButton> buttons = new ArrayList<>();
    // How we do the search function:
    // The buttons that increases or decreases the points assigned is not bound to any of the damage type itself.
    // The displayed items are tracked by the array of DamageTypeDisplayItem.

    // If the search bar has changed, this array will get changed.
    public ArrayList<DamageTypeDisplayItem> displayedAdaptionItems = new ArrayList<>();
    public static class DamageTypeDisplayItem {
        public ResourceLocation damageType;
        public int assignedPoints;
        public Component component;
        public int componentWidth;
    }
    public int displayedItemCount = 0;
    public int scrollOffsetIndex = 0;
    // If the search yields less than this.simultaneousAdaptionEntryDrawCount, we will hide the buttons that go over this count.
    /* ---- SEARCH FUNCTION IMPL ---- */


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

        this.adaptionPointMessage = Component.translatable("message.parafactory.adaption_configuration_screen.available_points", this.capability.adaptionPoints - this.adaptionPointUsedCache);
        this.adaptionPointMessageWidth = this.font.width(this.adaptionPointMessage);

        /* -------- PRECOMPUTE NUMBERS -------- */
        var font = minecraft.font;
        this.ch = font.lineHeight;

        this.guiWidth = (int)(this.width * 0.8);
        this.guiHeight = (int)(this.height * 0.8);
        this.guiBeginX = this.width / 2 - this.guiWidth / 2;
        this.guiBeginY = this.height / 2 - this.guiHeight / 2;
        this.damageTypeListAlignX = this.guiBeginX + this.guiWidth * 2 / 3;;

        this.maxSimultaneousItemCount = this.guiHeight / this.ch / 2 - 4;
        if (this.maxSimultaneousItemCount > this.capability.damageAdaption.size()) this.maxSimultaneousItemCount = this.capability.damageAdaption.size();

        /* -------- DYNAMIC ELEMENTS -------- */
        this.searchEditBox = new EditBox(this.font, this.guiBeginX + 2 * this.ch, this.guiBeginY + 2 * this.ch, this.guiWidth - 4 * this.ch, 2 * this.ch, Component.empty());
        this.addRenderableWidget(this.searchEditBox);

        this.buttons.clear();
        for (int i = 0; i < this.maxSimultaneousItemCount; i++) {
            final var ii = i;
            var buttonIncrease = new PlainTextButton(this.guiBeginX + this.guiWidth - this.ch * 2, this.guiBeginY + 5 * this.ch + 2 * this.ch * i, this.ch, this.ch, Component.literal("+"), button -> this.onClickNthButton(2 * ii), this.font);
            var buttonDecrease = new PlainTextButton(this.guiBeginX + this.guiWidth - this.ch * 6, this.guiBeginY + 5 * this.ch + 2 * this.ch * i, this.ch, this.ch, Component.literal("-"), button -> this.onClickNthButton(2 * ii + 1), this.font);
            this.addRenderableWidget(buttonIncrease);
            this.addRenderableWidget(buttonDecrease);
            this.buttons.add(buttonIncrease);
            this.buttons.add(buttonDecrease);
        }

        this.refreshDisplayItems();
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.minecraft == null) return super.keyPressed(keyCode, scanCode, modifiers);
        assert this.searchEditBox != null;
        if (!this.searchEditBox.isFocused() &&
                (this.minecraft.options.keyInventory.matches(keyCode, scanCode) || KeybindRegisterHandler.KEYMAPPING_OPEN_ADAPTION_CONFIGURATION.get().matches(keyCode, scanCode))) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaScroll) {
        if (this.minecraft == null) return super.mouseScrolled(mouseX, mouseY, deltaScroll);

        if (this.displayedItemCount < this.maxSimultaneousItemCount) return super.mouseScrolled(mouseX, mouseY, deltaScroll);

        if (deltaScroll > 0) {
            this.scrollOffsetIndex--;
            if (this.scrollOffsetIndex < 0) this.scrollOffsetIndex = 0;
        }
        else {
            this.scrollOffsetIndex++;
            if (this.scrollOffsetIndex + this.maxSimultaneousItemCount > this.displayedAdaptionItems.size())
                this.scrollOffsetIndex = this.displayedAdaptionItems.size() - this.maxSimultaneousItemCount;
        }

        return super.mouseScrolled(mouseX, mouseY, deltaScroll);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int key) {
        var isClickedOnEditBox = mouseX > this.guiBeginX + 2 * this.ch && mouseX <= this.guiBeginX + this.guiWidth - 2 * this.ch
                && mouseY > this.guiBeginY + 2 * this.ch && mouseY < this.guiBeginY + 4 * this.ch;
        assert this.searchEditBox != null;
        if (!isClickedOnEditBox) this.searchEditBox.setFocused(false);

        return super.mouseClicked(mouseX, mouseY, key);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (this.minecraft == null) return;

        assert this.searchEditBox != null;
        if (!this.searchString.equals(this.searchEditBox.getValue())) {
            this.searchString = this.searchEditBox.getValue();
            this.refreshDisplayItems();
        }

        /* -------- BACKGROUND -------- */
        graphics.fill(this.guiBeginX, this.guiBeginY, this.guiBeginX + this.guiWidth, this.guiBeginY + this.guiHeight, 0xBB150003);
        graphics.renderOutline(this.guiBeginX, this.guiBeginY, this.guiWidth, this.guiHeight, 0xFF000000);  // Fuck you. RenderOutline is (x, y, w, h)

        /* -------- AVAILABLE ADAPTIONS -------- */
        if (this.displayedItemCount > 0 && this.displayedItemCount + this.scrollOffsetIndex > this.displayedAdaptionItems.size())
            return;  // @cleanup: this should not be here. I suppose some multithreading happened and fucked things up.

        for (int i = 0; i < this.displayedItemCount; i++) {
            var itemIndex = i + this.scrollOffsetIndex;
            var item = this.displayedAdaptionItems.get(itemIndex);

            var drawY = this.guiBeginY + 5 * this.ch + 2 * this.ch * i;

            graphics.drawString(this.font, Component.literal(String.format("%.0f%%", 100 * ParasiteAbilityCapability.getAdaptedDamageReductionRatio(item.assignedPoints))), this.damageTypeListAlignX + this.ch * 2, drawY, 0xFFFFFFFF);
            graphics.drawString(this.font, Component.literal(String.valueOf(item.assignedPoints)), this.guiBeginX + this.guiWidth - this.ch * 4, drawY, 0xFFFFFFFF);
            graphics.drawString(this.font, item.component, this.damageTypeListAlignX - item.componentWidth, drawY, 0xFFFFFFFF);
        }

        /* -------- ADAPTION POINTS -------- */
        graphics.drawString(this.font, this.adaptionPointMessage, this.guiBeginX + this.guiWidth - 2 * this.ch - this.adaptionPointMessageWidth, this.guiBeginY + this.guiHeight - 2 * this.ch, 0xFFFFAAAA);

        /* -------- CURSOR MESSAGE -------- */
        var shouldDisplayCursorMessage = false;
        Component cursorMessage = Component.empty();
        if (mouseX > this.damageTypeListAlignX && mouseX < this.damageTypeListAlignX + 4 * this.ch
                && mouseY > this.guiBeginY + 4 * this.ch && mouseY < this.guiBeginY + 4 * this.ch + 2 * this.displayedItemCount * this.ch) {
            shouldDisplayCursorMessage = true;
            cursorMessage = Component.translatable("message.parafactory.adaption_configuration_screen.adapted_damage_reduction_ratio");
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

    public void onClickNthButton(int i) {
        var minecraft = this.minecraft;
        if (minecraft == null) return;
        var player = minecraft.player;
        if (player == null) return;

        if (i % 2 == 0) {  // This is the + button.
            if (this.adaptionPointUsedCache >= this.capability.adaptionPoints) {
                player.displayClientMessage(Component.translatable("message.parafactory.adaption_configuration_screen.not_enough_points"), false);
                return;
            }

            var item = this.displayedAdaptionItems.get(i / 2 + this.scrollOffsetIndex);
            if (item.assignedPoints >= ParasiteAbilityCapability.MAX_ADAPTION_POINTS_PER_DAMAGE_TYPE) {
                player.displayClientMessage(Component.translatable("message.parafactory.adaption_configuration_screen.point_limit_reached", ParasiteAbilityCapability.MAX_ADAPTION_POINTS_PER_DAMAGE_TYPE), false);
                return;
            }

            item.assignedPoints++;
            this.capability.damageAdaption.put(item.damageType, item.assignedPoints);
        }
        else {             // This is the - button.
            var item = this.displayedAdaptionItems.get(i / 2 + this.scrollOffsetIndex);
            if (item.assignedPoints <= 0) {
                player.displayClientMessage(Component.translatable("message.parafactory.adaption_configuration_screen.already_zero"), false);
                return;
            }

            item.assignedPoints--;
            this.capability.damageAdaption.put(item.damageType, item.assignedPoints);
        }



        // We only need to refresh the assigned points. Other things can remain as is.
        this.adaptionPointUsedCache = 0;
        for (var it : this.capability.damageAdaption.entrySet()) this.adaptionPointUsedCache += it.getValue();

        this.adaptionPointMessage = Component.translatable("message.parafactory.adaption_configuration_screen.available_points",
                this.capability.adaptionPoints - this.adaptionPointUsedCache, this.capability.adaptionPoints);
        this.adaptionPointMessageWidth = this.font.width(this.adaptionPointMessage);
    }

    public void refreshDisplayItems() {
        this.displayedAdaptionItems.clear();
        this.scrollOffsetIndex = 0;
        this.adaptionPointUsedCache = 0;
        for (var it : this.capability.damageAdaption
                .entrySet().stream()
                .sorted(Comparator.comparingInt((Map.Entry<ResourceLocation, Integer> item) -> -item.getValue()).thenComparing(item -> item.getKey().toString()))
                .toList()) {
            this.adaptionPointUsedCache += it.getValue();  // we need to calculate this point usage even if the player didn't search for it.


            var adaptionTypeHintTranslationKey = "message.parafactory.adaption_configuration_screen.damage_type." + it.getKey().getNamespace() + "." + it.getKey().getPath();

            Component displayedAdaptionTypeComponent;
            if (Language.getInstance().has(adaptionTypeHintTranslationKey))
                displayedAdaptionTypeComponent = Component.translatable(
                        "message.parafactory.adaption_configuration_screen.damage_type.hint_found_template",
                        Component.literal(it.getKey().toString()),
                        Component.translatable(adaptionTypeHintTranslationKey)
                );
            else
                displayedAdaptionTypeComponent = Component.translatable(
                        "message.parafactory.adaption_configuration_screen.damage_type.hint_not_found_template",
                        Component.literal(it.getKey().toString())
                );




            if (!displayedAdaptionTypeComponent.getString().toLowerCase().contains(this.searchString.toLowerCase())) continue;

            var item = new DamageTypeDisplayItem();
            item.damageType = it.getKey();
            item.assignedPoints = it.getValue();
            item.component = displayedAdaptionTypeComponent;
            item.componentWidth = this.font.width(displayedAdaptionTypeComponent);
            this.displayedAdaptionItems.add(item);
        }

        this.adaptionPointMessage = Component.translatable("message.parafactory.adaption_configuration_screen.available_points",
                this.capability.adaptionPoints - this.adaptionPointUsedCache, this.capability.adaptionPoints);
        this.adaptionPointMessageWidth = this.font.width(this.adaptionPointMessage);

        this.buttons.forEach(button -> button.visible = true);
        if (this.displayedAdaptionItems.size() < this.maxSimultaneousItemCount) {
            this.displayedItemCount = this.displayedAdaptionItems.size();
            for (int i = this.maxSimultaneousItemCount - 1; i >= this.displayedItemCount; i--) {
                this.buttons.get(i * 2).visible = false;
                this.buttons.get(i * 2 + 1).visible = false;
            }
        }
        else this.displayedItemCount = this.maxSimultaneousItemCount;
    }

    @Override
    public void onClose() {
        var packet = new ParafactoryPacket();
        packet.type = ParafactoryPacket.ParafactoryPacketType.ClientToServer_ConfigureAdaption;
        packet.damageAdaption.putAll(this.capability.damageAdaption);

        Parafactory.NETWORK_CHANNEL.sendToServer(packet);

        super.onClose();
    }
}
