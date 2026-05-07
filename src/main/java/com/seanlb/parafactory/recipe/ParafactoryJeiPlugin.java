package com.seanlb.parafactory.recipe;

import com.seanlb.parafactory.item.ParafactoryItems;
import com.seanlb.parafactory.Parafactory;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

@JeiPlugin
public class ParafactoryJeiPlugin implements IModPlugin {
    public static final ResourceLocation UID = ResourceLocation.parse("parafactory:jei_plugin");
    @Override public ResourceLocation getPluginUid() { return UID; }

    public static final Map<EntityType<?>, Entity> ENTITY_CACHE_MAP = new HashMap<>();

    public ParasiteTradingRecipeCategory parasiteTradingRecipeCategory;
    public EntityConsumingRecipeCategory entityConsumingRecipeCategory;

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        assert level.isClientSide;
        var recipeManager = level.getRecipeManager();

        registration.addRecipes(ParasiteTradingRecipeCategory.TYPE, recipeManager.getAllRecipesFor(ParasiteTradingRecipe.TYPE));
        registration.addRecipes(EntityConsumingRecipeCategory.TYPE, recipeManager.getAllRecipesFor(EntityConsumingRecipe.TYPE));
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var jeiHelpers = registration.getJeiHelpers();
        var guiHelper = jeiHelpers.getGuiHelper();
        registration.addRecipeCategories(this.parasiteTradingRecipeCategory = new ParasiteTradingRecipeCategory(guiHelper));
        registration.addRecipeCategories(this.entityConsumingRecipeCategory = new EntityConsumingRecipeCategory(guiHelper));
    }

    public static class ParasiteTradingRecipeCategory implements IRecipeCategory<ParasiteTradingRecipe> {
        public static final RecipeType<ParasiteTradingRecipe> TYPE = RecipeType.create(Parafactory.MODID, "parasite_trading", ParasiteTradingRecipe.class);
        public Component title;
        public IDrawable icon;

        public ParasiteTradingRecipeCategory(IGuiHelper guiHelper) {
            this.title = Component.translatable("message.parafactory.jei.parasite_trading");
            this.icon = guiHelper.createDrawableItemLike(ParafactoryItems.PARASITE_COMMAND_STICK.get());
        }

        @Override public @NotNull RecipeType<ParasiteTradingRecipe> getRecipeType() { return TYPE; }
        @Override public @NotNull Component getTitle() { return this.title; }
        @Override public @Nullable IDrawable getIcon() { return this.icon; }
        @Override public int getWidth() { return 140; }
        @Override public int getHeight() { return 100; }

        @Override
        public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull ParasiteTradingRecipe recipe, @NotNull IFocusGroup focuses) {
            builder.addInputSlot(5, 5).addItemStack(recipe.input);
            builder.addOutputSlot(5, 80).addItemStack(recipe.output);
        }

        @Override
        public void draw(@NotNull ParasiteTradingRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
            var entity = ParafactoryJeiPlugin.ENTITY_CACHE_MAP.get(recipe.entity);
            if (entity == null) {
                var level = Minecraft.getInstance().level;
                assert level != null;
                entity = recipe.entity.create(level);
                assert entity != null;
                ParafactoryJeiPlugin.ENTITY_CACHE_MAP.put(recipe.entity, entity);
            }

            if (!(entity instanceof LivingEntity)) return;
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, 100, 70, (int)(40 / entity.getBbHeight()), (float)(100 - mouseX), (float)(70 - mouseY), (LivingEntity) entity);

            var font = Minecraft.getInstance().font;
            var evolutionStageRequirement = Component.translatable("message.parafactory.jei.evolution_stage_requirement", recipe.evolutionStageRequirement);
            var evolutionStageRequirementWidth = font.width(evolutionStageRequirement);
            graphics.drawString(font, evolutionStageRequirement, 135 - evolutionStageRequirementWidth, 85, 0xFFFFFF);

            var entityName = entity.getName();
            var entityNameWidth = font.width(entityName);
            graphics.drawString(font, entityName, 135 - entityNameWidth, 5, 0xFFFFFF);
        }
    }

    public static class EntityConsumingRecipeCategory implements IRecipeCategory<EntityConsumingRecipe> {
        public static final RecipeType<EntityConsumingRecipe> TYPE = RecipeType.create(Parafactory.MODID, "entity_consuming", EntityConsumingRecipe.class);
        public Component title;
        public IDrawable icon;

        public EntityConsumingRecipeCategory(IGuiHelper guiHelper) {
            this.title = Component.translatable("message.parafactory.jei.entity_consuming");
            this.icon = guiHelper.createDrawableItemLike(ParafactoryItems.PARASITE_COMMAND_STICK.get());
        }

        @Override public @NotNull RecipeType<EntityConsumingRecipe> getRecipeType() { return TYPE; }
        @Override public @NotNull Component getTitle() { return this.title; }
        @Override public @Nullable IDrawable getIcon() { return this.icon; }
        @Override public int getWidth() { return 140; }
        @Override public int getHeight() { return 60; }

        // @todo: add a placeholder biomass item? (That item can also go into alloy smelters lol)
        @Override public void setRecipe(@NotNull IRecipeLayoutBuilder iRecipeLayoutBuilder, @NotNull EntityConsumingRecipe entityConsumingRecipe, @NotNull IFocusGroup iFocusGroup) { }

        @Override
        public void draw(@NotNull EntityConsumingRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
            var entity = ParafactoryJeiPlugin.ENTITY_CACHE_MAP.get(recipe.entity);
            if (entity == null) {
                var level = Minecraft.getInstance().level;
                assert level != null;
                entity = recipe.entity.create(level);
                assert entity != null;
                ParafactoryJeiPlugin.ENTITY_CACHE_MAP.put(recipe.entity, entity);
            }

            if (!(entity instanceof LivingEntity)) return;
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, 25, 40, (int)(25 / entity.getBbHeight()), (float)(25 - mouseX), (float)(40 - mouseY), (LivingEntity) entity);

            var font = Minecraft.getInstance().font;
            var evolutionStageRequirement = Component.translatable("message.parafactory.jei.evolution_stage_requirement", recipe.evolutionStageRequirement);
            var evolutionStageRequirementWidth = font.width(evolutionStageRequirement);
            graphics.drawString(font, evolutionStageRequirement, 135 - evolutionStageRequirementWidth, 50, 0xFFFFFF);

            var entityName = entity.getName();
            var entityNameWidth = font.width(entityName);
            graphics.drawString(font, entityName, 135 - entityNameWidth, 5, 0xFFFFFF);

            var biomassGain = Component.translatable("message.parafactory.jei.entity_consuming.biomass_gain", recipe.biomass);
            var biomassGainWidth = font.width(biomassGain);
            graphics.drawString(font, biomassGain, 135 - biomassGainWidth, 20, 0xFFFFFF);
        }
    }
}
