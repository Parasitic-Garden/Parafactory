package com.seanlb.parafactory.recipe;

import com.seanlb.parafactory.ModItems;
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
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@JeiPlugin
public class ParafactoryJeiPlugin implements IModPlugin {
    public static final ResourceLocation UID = ResourceLocation.parse("parafactory_jei_plugin");
    @Override public ResourceLocation getPluginUid() { return UID; }

    public ParasiteTradingRecipeCategory parasiteTradingRecipeCategory;

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;  // @nocheckin
        assert level.isClientSide;
        var recipeManager = level.getRecipeManager();
        var recipes = recipeManager.getAllRecipesFor(ParasiteTradingRecipe.TYPE);
        registration.addRecipes(ParasiteTradingRecipeCategory.PARASITE_TRADING_TYPE, recipes);
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var jeiHelpers = registration.getJeiHelpers();
        var guiHelper = jeiHelpers.getGuiHelper();
        registration.addRecipeCategories(parasiteTradingRecipeCategory = new ParasiteTradingRecipeCategory(guiHelper));
    }

    public static class ParasiteTradingRecipeCategory implements IRecipeCategory<ParasiteTradingRecipe> {
        public static final RecipeType<ParasiteTradingRecipe> PARASITE_TRADING_TYPE = RecipeType.create(Parafactory.MODID, "parasite_trading", ParasiteTradingRecipe.class);
        public Component title;
        public IDrawable icon;

        public ParasiteTradingRecipeCategory(IGuiHelper guiHelper) {
            this.title = Component.translatable("message.parafactory.jei.parasite_trading");
            this.icon = guiHelper.createDrawableItemLike(ModItems.PARASITE_COMMAND_STICK.get());
        }

        @Override public @NotNull RecipeType<ParasiteTradingRecipe> getRecipeType() { return PARASITE_TRADING_TYPE; }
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
        public void draw(@NotNull ParasiteTradingRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics guiGraphics, double mouseX, double mouseY) {
            var font = Minecraft.getInstance().font;
            var evolutionStageRequirement = Component.translatable("message.parafactory.jei.parasite_trading.evolution_stage_requirement", recipe.evolutionStageRequirement);
            var evolutionStageRequirementWidth = font.width(evolutionStageRequirement);
            guiGraphics.drawString(font, evolutionStageRequirement, 135 - evolutionStageRequirementWidth, 85, 0xFFFFFF);
        }
    }
}
