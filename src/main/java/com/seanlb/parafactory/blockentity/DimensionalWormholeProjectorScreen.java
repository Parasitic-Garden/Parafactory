package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.interop.ParafactoryJeiPlugin;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.NotNull;
import org.tdddd.epca.impl.overworld.registry.entities.entity.infested.InfestedSlimeSize0;
import org.tdddd.epca.impl.overworld.registry.entities.entity.infested.InfestedSlimeSize1;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Set;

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
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);

        // idle
        if (this.menu.blockEntity.currentRecipe == null) {
            var splitMessage = this.font.split(Component.translatable("message.parafactory.ui.dimensional_wormhole_projector.machine_state.idle"), 260);
            for (int i = 0; i < splitMessage.size(); i++)
                graphics.drawString(this.font, splitMessage.get(i), this.leftPos + 10, (int)(this.topPos + 26 + i * font.lineHeight * 1.5), 0xFFFFFF);

            return;
        }

        // waiting for parasites
        if (this.menu.blockEntity.parasiteSlotFilledStatus.stream().anyMatch(slot -> !slot)) {  // @cleanup: this is too bad. We need to find a better way to do this.
            var collapsedParasiteRequirements = new LinkedHashMap<Set<EntityType<?>>, Integer>();
            for (int i = 0; i < this.menu.blockEntity.currentRecipe.parasiteMemberCandidates.size(); i++) {
                var requirement = this.menu.blockEntity.currentRecipe.parasiteMemberCandidates.get(i);
                collapsedParasiteRequirements.put(requirement, collapsedParasiteRequirements.getOrDefault(requirement, 0) + 1);
            }

            var collapsedParasiteRequirementsComponent = new ArrayList<Component>();
            var previousRequirementCount = 0;
            for (var it : collapsedParasiteRequirements.entrySet()) {
                var parasites = it.getKey().stream()
                        .map(ParafactoryJeiPlugin::getCachedDrawingEntity)
                        .filter(entity -> !(entity instanceof InfestedSlimeSize0) && !(entity instanceof InfestedSlimeSize1))  // @hack: the infested slime has three sizes, we only keep the largest one.
                        .map(Entity::getName).map(Component::getString).toList();
                var parasiteNames = String.join(Component.translatable("message.parafactory.jei.or").getString(), parasites);
                var enrolledParasiteCount = 0;
                for (int i = 0; i < it.getValue(); i++)
                    enrolledParasiteCount += this.menu.blockEntity.parasiteSlotFilledStatus.get(i + previousRequirementCount) ? 1 : 0;
                previousRequirementCount += it.getValue();
                collapsedParasiteRequirementsComponent.add(Component.translatable("message.parafactory.ui.dimensional_wormhole_projector.current_parasite_member_candidate", enrolledParasiteCount, it.getValue(), parasiteNames));
            }

            graphics.drawString(this.font, Component.translatable("message.parafactory.ui.dimensional_wormhole_projector.machine_state.waiting_for_parasites"), this.leftPos + 10, this.topPos + 26, 0xFFFFFF);
            for (int i = 0; i < collapsedParasiteRequirementsComponent.size(); i++)
                graphics.drawString(this.font, collapsedParasiteRequirementsComponent.get(i), this.leftPos + 10, (int)(this.topPos + 26 + (i + 2) * font.lineHeight * 1.5), 0xFFFFFF);

            return;
        }

        // running
        if (this.menu.blockEntity.energyStorage.getEnergyStored() < 100_000_000)
            graphics.drawString(this.font, Component.translatable("message.parafactory.ui.dimensional_wormhole_projector.machine_state.running.no_power"), this.leftPos + 10, this.topPos + 26, 0xFFFFFF);
        else
            graphics.drawString(this.font, Component.translatable("message.parafactory.ui.dimensional_wormhole_projector.machine_state.running.good"), this.leftPos + 10, this.topPos + 26, 0xFFFFFF);

        graphics.drawString(this.font,
                Component.translatable("message.parafactory.ui.dimensional_wormhole_projector.machine_state.running.progress",
                        String.format("%.02f", 100.0 * this.menu.blockEntity.recipeProgressTicks / this.menu.blockEntity.currentRecipe.durationTicks)),
                this.leftPos + 10, this.topPos + 26 + (int)(1.5 * this.font.lineHeight), 0xFFFFFF);
        graphics.drawString(this.font,
                Component.translatable("message.parafactory.ui.dimensional_wormhole_projector.expected_outputs"),
                this.leftPos + 10, this.topPos + 26 + (int)(3 * 1.5 * this.font.lineHeight), 0xFFFFFF);

        var previousStackItem = Items.AIR;
        var accumulatedCount = 0;
        var itemTypeCount = 0;
        for (var it : this.menu.blockEntity.currentRecipe.outputs) {
            if (it.getItem() == previousStackItem) {
                accumulatedCount += it.getCount(); continue;
            }

            if (previousStackItem != Items.AIR) {  // The first iteration does not have anything to display. Don't display air.
                graphics.drawString(this.font,
                        Component.translatable("message.parafactory.ui.dimensional_wormhole_projector.output_item_entry", accumulatedCount, new ItemStack(previousStackItem).getDisplayName()),
                        this.leftPos + 10, this.topPos + 26 + (int)(1.5 * (itemTypeCount + 4) * font.lineHeight), 0xFFFFFF);
                itemTypeCount++;
            }
            previousStackItem = it.getItem();
            accumulatedCount = it.getCount();
        }
        graphics.drawString(this.font,
                Component.translatable("message.parafactory.ui.dimensional_wormhole_projector.output_item_entry", accumulatedCount, new ItemStack(previousStackItem).getDisplayName()),
                this.leftPos + 10, this.topPos + 26 + (int)(1.5 * (itemTypeCount + 4) * font.lineHeight), 0xFFFFFF);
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
