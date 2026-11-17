package com.seanlb.parafactory.interop;

import blusunrize.immersiveengineering.api.crafting.IERecipeTypes;
import blusunrize.immersiveengineering.api.excavator.MineralMix;
import blusunrize.immersiveengineering.common.register.IEBlocks;
import blusunrize.immersiveengineering.common.register.IEItems;
import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.blockentity.BiomassDissolverScreen;
import com.seanlb.parafactory.blockentity.DimensionalWormholeProjectorScreen;
import com.seanlb.parafactory.recipe.*;
import dev.shadowsoffire.hostilenetworks.Hostile;
import dev.shadowsoffire.hostilenetworks.data.DataModelRegistry;
import dev.shadowsoffire.hostilenetworks.item.DataModelItem;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.ForgeRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.tdddd.epca.impl.overworld.registry.ModItems;
import org.tdddd.epca.impl.overworld.registry.entities.entity.infested.InfestedSlimeSize0;
import org.tdddd.epca.impl.overworld.registry.entities.entity.infested.InfestedSlimeSize1;

import java.util.*;

@JeiPlugin
public class ParafactoryJeiPlugin implements IModPlugin {
    public static final ResourceLocation UID = ResourceLocation.parse("parafactory:jei_plugin");
    @Override public @NotNull ResourceLocation getPluginUid() { return UID; }

    public static final Map<EntityType<?>, Entity> ENTITY_CACHE_MAP = new HashMap<>();
    public static @NotNull Entity getCachedDrawingEntity(EntityType<?> type) {
        var entity = ParafactoryJeiPlugin.ENTITY_CACHE_MAP.get(type);
        if (entity == null) {
            var level = Minecraft.getInstance().level; assert level != null;
            entity = type.create(level); assert entity != null;
            ParafactoryJeiPlugin.ENTITY_CACHE_MAP.put(type, entity);
        }
        return entity;
    }

    public ParasiteTradingRecipeCategory parasiteTradingRecipeCategory;
    public EntityConsumingRecipeCategory entityConsumingRecipeCategory;
    public BeckonBlockConversionRecipeCategory beckonBlockConversionRecipeCategory;
    public BiomassDissolverRecipeCategory biomassDissolverRecipeCategory;
    public HotPlateRecipeCategory hotPlateRecipeCategory;
    public DimensionalWormholeProjectorRecipeCategory dimensionalWormholeProjectorRecipeCategory;

    public ImmersiveEngineeringExcavatorOreVeinCategory immersiveEngineeringExcavatorOreVeinCategory;

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        assert level.isClientSide;
        var recipeManager = level.getRecipeManager();

        registration.addRecipes(ParasiteTradingRecipeCategory.TYPE, recipeManager.getAllRecipesFor(ParasiteTradingRecipe.TYPE));
        registration.addRecipes(EntityConsumingRecipeCategory.TYPE, recipeManager.getAllRecipesFor(EntityConsumingRecipe.TYPE));
        registration.addRecipes(BeckonBlockConversionRecipeCategory.TYPE, recipeManager.getAllRecipesFor(BeckonBlockConversionRecipe.TYPE));
        registration.addRecipes(BiomassDissolverRecipeCategory.TYPE, recipeManager.getAllRecipesFor(BiomassDissolverRecipe.TYPE));
        registration.addRecipes(HotPlateRecipeCategory.TYPE, recipeManager.getAllRecipesFor(HotPlateRecipe.TYPE));
        registration.addRecipes(DimensionalWormholeProjectorRecipeCategory.TYPE, recipeManager.getAllRecipesFor(DimensionalWormholeProjectorRecipe.TYPE));

        registration.addRecipes(ImmersiveEngineeringExcavatorOreVeinCategory.TYPE, recipeManager.getAllRecipesFor(IERecipeTypes.MINERAL_MIX.get()));
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var jeiHelpers = registration.getJeiHelpers();
        var guiHelper = jeiHelpers.getGuiHelper();
        registration.addRecipeCategories(this.parasiteTradingRecipeCategory = new ParasiteTradingRecipeCategory(guiHelper));
        registration.addRecipeCategories(this.entityConsumingRecipeCategory = new EntityConsumingRecipeCategory(guiHelper));
        registration.addRecipeCategories(this.beckonBlockConversionRecipeCategory = new BeckonBlockConversionRecipeCategory(guiHelper));
        registration.addRecipeCategories(this.biomassDissolverRecipeCategory = new BiomassDissolverRecipeCategory(guiHelper));
        registration.addRecipeCategories(this.hotPlateRecipeCategory = new HotPlateRecipeCategory(guiHelper));
        registration.addRecipeCategories(this.dimensionalWormholeProjectorRecipeCategory = new DimensionalWormholeProjectorRecipeCategory(guiHelper));

        registration.addRecipeCategories(this.immersiveEngineeringExcavatorOreVeinCategory = new ImmersiveEngineeringExcavatorOreVeinCategory(guiHelper));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(Parafactory.PARASITE_COMMAND_STICK.get()), ParasiteTradingRecipeCategory.TYPE, EntityConsumingRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(Parafactory.BIOMASS_DISSOLVER_BLOCK.get()), BiomassDissolverRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.STAGE_I_BECKON_SPAWN_EGG.get()), BeckonBlockConversionRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.STAGE_II_BECKON_SPAWN_EGG.get()), BeckonBlockConversionRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(Parafactory.HOT_PLATE_BLOCK.get()), HotPlateRecipeCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(Parafactory.DIMENSIONAL_WORMHOLE_PROJECTOR_BLOCK.get()), DimensionalWormholeProjectorRecipeCategory.TYPE);

        registration.addRecipeCatalyst(new ItemStack(IEItems.Misc.CORESAMPLE), ImmersiveEngineeringExcavatorOreVeinCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(IEBlocks.MetalDevices.SAMPLE_DRILL), ImmersiveEngineeringExcavatorOreVeinCategory.TYPE);
        var bucketWheelItem = ForgeRegistries.ITEMS.getValue(ResourceLocation.parse("immersiveengineering:bucket_wheel"));
        if (bucketWheelItem != null) registration.addRecipeCatalyst(bucketWheelItem, ImmersiveEngineeringExcavatorOreVeinCategory.TYPE);
        var excavatorItem = ForgeRegistries.ITEMS.getValue(ResourceLocation.parse("immersiveengineering:excavator"));
        if (excavatorItem != null) registration.addRecipeCatalyst(excavatorItem, ImmersiveEngineeringExcavatorOreVeinCategory.TYPE);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(BiomassDissolverScreen.class, 30, 13, 160, 6, BiomassDissolverRecipeCategory.TYPE);
        registration.addRecipeClickArea(DimensionalWormholeProjectorScreen.class, 4, 0, 172, 16, DimensionalWormholeProjectorRecipeCategory.TYPE);
    }

    public static class ParasiteTradingRecipeCategory implements IRecipeCategory<ParasiteTradingRecipe> {
        public static final RecipeType<ParasiteTradingRecipe> TYPE = RecipeType.create(Parafactory.MODID, "parasite_trading", ParasiteTradingRecipe.class);
        public Component title;
        public IDrawable icon;
        public Font font;

        public ParasiteTradingRecipeCategory(IGuiHelper guiHelper) {
            this.title = Component.translatable("message.parafactory.jei.parasite_trading");
            this.icon = guiHelper.createDrawableItemLike(Parafactory.PARASITE_COMMAND_STICK.get());
            this.font = Minecraft.getInstance().font;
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


            var parasiteEntityKey = ForgeRegistries.ENTITY_TYPES.getKey(recipe.entity);
            if (parasiteEntityKey == null) return;
            var parasiteSpawnEgg = ForgeRegistries.ITEMS.getValue(ResourceLocation.parse(parasiteEntityKey.toString()
                    .replace("_size0", "").replace("_size1", "").replace("_size2", "").replace("_size3", "").replace("_size4", "") + "_spawn_egg"));  // Slimes and living flesh have different sizes.
            if (parasiteSpawnEgg == null) return;
            builder.addSlot(RecipeIngredientRole.CATALYST, 135 - 16, 5).addItemStack(new ItemStack(parasiteSpawnEgg));
        }

        @Override
        public void draw(@NotNull ParasiteTradingRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
            var entity = ParafactoryJeiPlugin.getCachedDrawingEntity(recipe.entity);
            if (!(entity instanceof LivingEntity)) return;
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, 100, 70, (int)(40 / entity.getBbHeight()), (float)(100 - mouseX), (float)(70 - mouseY), (LivingEntity) entity);

            var evolutionStageRequirement = Component.translatable("message.parafactory.jei.evolution_stage_requirement", recipe.evolutionStageRequirement);
            var evolutionStageRequirementWidth = this.font.width(evolutionStageRequirement);
            graphics.drawString(this.font, evolutionStageRequirement, 135 - evolutionStageRequirementWidth, 85, 0xFFFFFF);

            var entityName = entity.getName();
            var entityNameWidth = this.font.width(entityName);
            graphics.drawString(this.font, entityName, 135 - 16 - entityNameWidth, 5, 0xFFFFFF);
        }
    }

    public static class EntityConsumingRecipeCategory implements IRecipeCategory<EntityConsumingRecipe> {
        public static final RecipeType<EntityConsumingRecipe> TYPE = RecipeType.create(Parafactory.MODID, "entity_consuming", EntityConsumingRecipe.class);
        public Component title;
        public IDrawable icon;
        public Font font;

        public EntityConsumingRecipeCategory(IGuiHelper guiHelper) {
            this.title = Component.translatable("message.parafactory.jei.entity_consuming");
            this.icon = guiHelper.createDrawableItemLike(ModItems.BIOMASS_COUNT_ICON.get());
            this.font = Minecraft.getInstance().font;
        }

        @Override public @NotNull RecipeType<EntityConsumingRecipe> getRecipeType() { return TYPE; }
        @Override public @NotNull Component getTitle() { return this.title; }
        @Override public @Nullable IDrawable getIcon() { return this.icon; }
        @Override public int getWidth() { return 140; }
        @Override public int getHeight() { return 60; }

        @Override public void setRecipe(@NotNull IRecipeLayoutBuilder iRecipeLayoutBuilder, @NotNull EntityConsumingRecipe entityConsumingRecipe, @NotNull IFocusGroup iFocusGroup) { }

        @Override
        public void draw(@NotNull EntityConsumingRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
            var entity = ParafactoryJeiPlugin.getCachedDrawingEntity(recipe.entity);
            if (!(entity instanceof LivingEntity)) return;
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, 25, 40, (int)(25 / entity.getBbHeight()), (float)(25 - mouseX), (float)(40 - mouseY), (LivingEntity) entity);

            var evolutionStageRequirement = Component.translatable("message.parafactory.jei.evolution_stage_requirement", recipe.evolutionStageRequirement);
            var evolutionStageRequirementWidth = this.font.width(evolutionStageRequirement);
            graphics.drawString(this.font, evolutionStageRequirement, 135 - evolutionStageRequirementWidth, 50, 0xFFFFFF);

            var entityName = entity.getName();
            var entityNameWidth = this.font.width(entityName);
            graphics.drawString(this.font, entityName, 135 - entityNameWidth, 5, 0xFFFFFF);

            var biomassGain = Component.translatable("message.parafactory.jei.entity_consuming.biomass_gain", recipe.biomass);
            var biomassGainWidth = this.font.width(biomassGain);
            graphics.drawString(this.font, biomassGain, 134 - biomassGainWidth, 20, 0xFFFFFF);
        }
    }

    public static class BeckonBlockConversionRecipeCategory implements IRecipeCategory<BeckonBlockConversionRecipe> {
        public static final RecipeType<BeckonBlockConversionRecipe> TYPE = RecipeType.create(Parafactory.MODID, "beckon_block_conversion", BeckonBlockConversionRecipe.class);
        public Component title;
        public IDrawable icon;
        public Font font;

        public BeckonBlockConversionRecipeCategory(IGuiHelper guiHelper) {
            this.title = Component.translatable("message.parafactory.jei.beckon_block_conversion");
            this.icon = guiHelper.createDrawableItemLike(Parafactory.PARASITE_COMMAND_STICK.get());
            this.font = Minecraft.getInstance().font;
        }

        @Override public @NotNull RecipeType<BeckonBlockConversionRecipe> getRecipeType() { return TYPE; }
        @Override public @NotNull Component getTitle() { return this.title; }
        @Override public @Nullable IDrawable getIcon() { return this.icon; }
        @Override public int getWidth() { return 140; }
        @Override public int getHeight() { return 35; }

        @Override
        public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull BeckonBlockConversionRecipe recipe, @NotNull IFocusGroup focuses) {
            var inputBlock = ForgeRegistries.BLOCKS.getValue(recipe.inputBlockId); if (inputBlock == null) return;
            var outputBlock = ForgeRegistries.BLOCKS.getValue(recipe.outputBlockId); if (outputBlock == null) return;

            builder.addInputSlot(5, 5).addItemStack(new ItemStack(inputBlock.asItem()));
            builder.addOutputSlot(115, 5).addItemStack(new ItemStack(outputBlock.asItem()));
        }

        @Override
        public void draw(@NotNull BeckonBlockConversionRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
            var evolutionStageRequirement = Component.translatable("message.parafactory.jei.evolution_stage_requirement", recipe.evolutionStageRequirement);
            var evolutionStageRequirementWidth = font.width(evolutionStageRequirement);
            graphics.drawString(font, evolutionStageRequirement, 135 - evolutionStageRequirementWidth, 25, 0xFFFFFF);
        }
    }

    public static class BiomassDissolverRecipeCategory implements IRecipeCategory<BiomassDissolverRecipe> {
        public static final RecipeType<BiomassDissolverRecipe> TYPE = RecipeType.create(Parafactory.MODID, "biomass_dissolver", BiomassDissolverRecipe.class);
        public Component title;
        public IDrawable icon;
        public Font font;
        public IDrawableAnimated progressBar;
        public IDrawableAnimated additionalItemBar;
        public ArrayList<IDrawableAnimated> fluidInjectAnimation = new ArrayList<>();
        private int fluidInjectColor = -1;

        public ResourceLocation backgroundLocation = ResourceLocation.parse("parafactory:textures/gui/biomass_dissolver_jei.png");

        public BiomassDissolverRecipeCategory(IGuiHelper guiHelper) {
            this.title = Component.translatable("message.parafactory.jei.biomass_dissolver");
            this.icon = guiHelper.createDrawableItemLike(Parafactory.BIOMASS_DISSOLVER_BLOCK.get());
            this.font = Minecraft.getInstance().font;

            this.progressBar = guiHelper.createAnimatedDrawable(
                    guiHelper.drawableBuilder(this.backgroundLocation, 30, 5, 160, 6).setTextureSize(280, 256).build(),
                    40, IDrawableAnimated.StartDirection.LEFT, false);

            this.addFluidInjectAnimation(guiHelper, 0, 208, 80, 13);
            this.addFluidInjectAnimation(guiHelper, 0, 224, 64, 21);
            this.addFluidInjectAnimation(guiHelper, 96, 208, 48, 29);
            this.addFluidInjectAnimation(guiHelper, 160, 208, 32, 37);

            this.additionalItemBar = guiHelper.createAnimatedDrawable(
                    guiHelper.drawableBuilder(this.backgroundLocation, 259, 41, 4, 11).setTextureSize(280, 256).build(),
                    40, IDrawableAnimated.StartDirection.BOTTOM, false);
        }

        private void addFluidInjectAnimation(IGuiHelper guiHelper, int u, int v, int width, int height) {
            var texture = this.backgroundLocation;
            var original = guiHelper.drawableBuilder(texture, u, v, width, height).setTextureSize(280, 256).build();
            this.fluidInjectAnimation.add(guiHelper.createAnimatedDrawable(new IDrawableStatic() {
                @Override public int getWidth() { return width; }
                @Override public int getHeight() { return height; }

                @Override
                public void draw(GuiGraphics graphics, int x, int y) {
                    this.draw(graphics, x, y, 0, 0, 0, 0);
                }

                @Override
                public void draw(GuiGraphics graphics, int x, int y, int top, int bottom, int left, int right) {
                    if (!BiomassFluidColors.draw(graphics, texture, x + left, y + top, u + left, v + top,
                            width - left - right, height - top - bottom, fluidInjectColor))
                        original.draw(graphics, x, y, top, bottom, left, right);
                }
            }, 40, IDrawableAnimated.StartDirection.LEFT, false));
        }

        @Override public @NotNull RecipeType<BiomassDissolverRecipe> getRecipeType() { return TYPE; }
        @Override public @NotNull Component getTitle() { return this.title; }
        @Override public @Nullable IDrawable getIcon() { return this.icon; }
        @Override public int getWidth() { return 256; }
        @Override public int getHeight() { return 184; }

        @Override
        public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull BiomassDissolverRecipe recipe, @NotNull IFocusGroup focuses) {
            builder.addInputSlot(8, 8).addItemStack(recipe.itemInput);
            for (int i = 0; i < recipe.additionalItemInputs.size(); i++)
                builder.addInputSlot(8, 37 + 18 * i)
                        .addItemStack(recipe.additionalItemInputs.get(i));


            for (int i = 0; i < recipe.fluidInputs.size(); i++) {
                var fluid = recipe.fluidInputs.get(i);
                builder.addInputSlot(30 + 24 * i, 25)
                        .setFluidRenderer(4000, true, 16, 64)
                        .addFluidStack(fluid.getFluid(), fluid.getAmount());
            }

            for (int i = 0; i < recipe.chanceOutputs.size(); i++)
            {
                var chanceOutput = recipe.chanceOutputs.get(i);
                builder.addOutputSlot(196 + (i % 3) * 18, 8 + i / 3 * 18)
                        .addItemStack(chanceOutput.getB())
                        .addRichTooltipCallback((recipeSlotView, tooltip) -> tooltip.add(Component.translatable("message.parafactory.jei.chance_output", chanceOutput.getA() * 100)));
            }

            if (recipe.dataModelMobId != null) {
                var dataModel = new ItemStack(Hostile.Items.DATA_MODEL.get());
                DataModelItem.setStoredModel(dataModel, DataModelRegistry.INSTANCE.getValue(recipe.dataModelMobId));
                builder.addInputSlot(216, 160)
                        .addItemStack(dataModel);
            }
        }

        @Override
        public void draw(@NotNull BiomassDissolverRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
            graphics.blit(this.backgroundLocation, 0, 0, 0, 0, 16, 256, 184, 280, 256);
            graphics.blit(this.backgroundLocation, 238, 102, 0, 259, 118, 10, 74, 280, 256);

            this.progressBar.draw(graphics, 30, 13);
            if (!recipe.additionalItemInputs.isEmpty()) this.additionalItemBar.draw(graphics, 14, 25);
            int previousColor = this.fluidInjectColor;
            try {
                for (int i = 0; i < Math.min(recipe.fluidInputs.size(), this.fluidInjectAnimation.size()); i++) {
                    this.fluidInjectColor = BiomassFluidColors.getColor(recipe.fluidInputs.get(i));
                    this.fluidInjectAnimation.get(i).draw(graphics, 47 + 24 * i, 20);
                }
            } finally {
                this.fluidInjectColor = previousColor;
            }

            if (mouseX >= 238 && mouseX <= 247 && mouseY >= 102 && mouseY <= 175)
                graphics.renderTooltip(this.font,
                        Component.translatable("message.parafactory.jei.energy_requirement", recipe.energyPerTick),
                        (int)mouseX, (int)mouseY);
            else if (mouseX >= 30 && mouseX <= 189 && mouseY >= 13 && mouseY <= 18)
                graphics.renderTooltip(this.font,
                        Component.translatable("message.parafactory.jei.time_requirement", recipe.durationTicks / 20.0),
                        (int)mouseX, (int)mouseY);
        }
    }

    public static class HotPlateRecipeCategory implements IRecipeCategory<HotPlateRecipe> {
        public static final RecipeType<HotPlateRecipe> TYPE = RecipeType.create(Parafactory.MODID, "hot_plate", HotPlateRecipe.class);
        public Component title;
        public IDrawable icon;
        public Font font;

        public ResourceLocation backgroundLocation = ResourceLocation.parse("parafactory:textures/gui/hot_plate_jei.png");

        public HotPlateRecipeCategory(IGuiHelper guiHelper) {
            this.title = Component.translatable("message.parafactory.jei.hot_plate");
            this.icon = guiHelper.createDrawableItemLike(Parafactory.HOT_PLATE_BLOCK.get());
            this.font = Minecraft.getInstance().font;
        }

        @Override public @NotNull RecipeType<HotPlateRecipe> getRecipeType() { return TYPE; }
        @Override public @NotNull Component getTitle() { return this.title; }
        @Override public @Nullable IDrawable getIcon() { return this.icon; }
        @Override public int getWidth() { return 140; }
        @Override public int getHeight() { return 80; }

        @Override
        public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull HotPlateRecipe recipe, @NotNull IFocusGroup focuses) {
            var inputBlock = ForgeRegistries.BLOCKS.getValue(recipe.inputBlockId); if (inputBlock == null) return;
            var outputBlock = ForgeRegistries.BLOCKS.getValue(recipe.outputBlockId); if (outputBlock == null) return;

            builder.addInputSlot(5, 30).addItemStack(new ItemStack(inputBlock.asItem()));
            builder.addSlot(RecipeIngredientRole.CATALYST).setPosition(5, 46).addItemStack(new ItemStack(Parafactory.HOT_PLATE_BLOCK.get()));

            builder.addInputSlot(24, 30).setFluidRenderer(4000, true, 16, 32).addFluidStack(recipe.fluid.getFluid(), recipe.fluid.getAmount());

            builder.addOutputSlot(118, 6).addItemStack(new ItemStack(outputBlock.asItem()));
        }

        @Override
        public void draw(@NotNull HotPlateRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
            graphics.blit(this.backgroundLocation, 0, 0, 0, 0, 0, 140, 80, 280, 256);

            var entity = ParafactoryJeiPlugin.getCachedDrawingEntity(recipe.entity);
            if (!(entity instanceof LivingEntity)) return;
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, 13, 28, (int)(20 / entity.getBbHeight()), (float)(13 - mouseX), (float)(28 - mouseY), (LivingEntity) entity);

            graphics.drawString(this.font, entity.getName(), 24, 6, 0xFFFFFF);

            var evolutionStageRequirement = Component.translatable("message.parafactory.jei.evolution_stage_requirement", recipe.evolutionStageRequirement);
            var evolutionStageRequirementWidth = font.width(evolutionStageRequirement);
            graphics.drawString(font, evolutionStageRequirement, 135 - evolutionStageRequirementWidth, 50, 0xFFFFFF);
        }
    }

    public static class DimensionalWormholeProjectorRecipeCategory implements IRecipeCategory<DimensionalWormholeProjectorRecipe> {
        public static final RecipeType<DimensionalWormholeProjectorRecipe> TYPE = RecipeType.create(Parafactory.MODID, "dimensional_wormhole_projector", DimensionalWormholeProjectorRecipe.class);
        public Component title;
        public IDrawable icon;
        public Font font;

        public ResourceLocation backgroundLocation = ResourceLocation.parse("parafactory:textures/gui/dimensional_wormhole_projector_jei.png");

        public IDrawableAnimated progressBarAnimation;

        public DimensionalWormholeProjectorRecipeCategory(IGuiHelper guiHelper) {
            this.title = Component.translatable("message.parafactory.jei.dimensional_wormhole_projector");
            this.icon = guiHelper.createDrawableItemLike(Parafactory.DIMENSIONAL_WORMHOLE_PROJECTOR_BLOCK.get());
            this.font = Minecraft.getInstance().font;

            this.progressBarAnimation = guiHelper.createAnimatedDrawable(
                    guiHelper.drawableBuilder(this.backgroundLocation, 30, 192, 160, 6).setTextureSize(280, 256).build(),
                    100, IDrawableAnimated.StartDirection.LEFT, false);
        }

        @Override public @NotNull RecipeType<DimensionalWormholeProjectorRecipe> getRecipeType() { return TYPE; }
        @Override public @NotNull Component getTitle() { return this.title; }
        @Override public @Nullable IDrawable getIcon() { return this.icon; }
        @Override public int getWidth() { return 256; }
        @Override public int getHeight() { return 184; }

        @Override
        public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull DimensionalWormholeProjectorRecipe recipe, @NotNull IFocusGroup focuses) {
            var activatorBlock = ForgeRegistries.BLOCKS.getValue(recipe.activatorBlockResourceLocation);
            assert activatorBlock != null;
            builder.addInputSlot(8, 8).addItemStack(new ItemStack(activatorBlock));

            for (int i = 0; i < recipe.outputs.size(); i++) builder.addOutputSlot(196 + (i % 3) * 18, 8 + (i / 3) * 18).addItemStack(recipe.outputs.get(i));
        }

        @Override
        public void draw(@NotNull DimensionalWormholeProjectorRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
            graphics.blit(this.backgroundLocation, 0, 0, 0, 0, 0, 256, 184, 280, 256);
            this.progressBarAnimation.draw(graphics, 30, 13);

            var collapsedParasiteRequirements = new HashMap<Set<EntityType<?>>, Integer>();
            for (var it : recipe.parasiteMemberCandidates) collapsedParasiteRequirements.put(it, collapsedParasiteRequirements.getOrDefault(it, 0) + 1);

            var collapsedParasiteRequirementsComponent = new ArrayList<Component>();
            collapsedParasiteRequirementsComponent.add(Component.translatable("message.parafactory.jei.dimensional_wormhole_projector.mission_description.time", recipe.durationTicks / 20));
            collapsedParasiteRequirementsComponent.add(Component.empty());
            collapsedParasiteRequirementsComponent.add(Component.translatable("message.parafactory.jei.dimensional_wormhole_projector.mission_description.parasites"));

            for (var it : collapsedParasiteRequirements.entrySet()) {
                var parasites = it.getKey().stream()
                        .map(ParafactoryJeiPlugin::getCachedDrawingEntity)
                        .filter(entity -> !(entity instanceof InfestedSlimeSize0) && !(entity instanceof InfestedSlimeSize1))  // @hack: the infested slime has three sizes, we only keep the largest one.
                        .map(Entity::getName).map(Component::getString).toList();
                var parasiteNames = String.join(Component.translatable("message.parafactory.jei.or").getString(), parasites);
                collapsedParasiteRequirementsComponent.add(Component.translatable("message.parafactory.jei.dimensional_wormhole_projector.parasite_member_candidate", it.getValue(), parasiteNames));
            }

            if (mouseX >= 30 && mouseX <= 189 && mouseY >= 13 && mouseY <= 18)
                graphics.renderTooltip(this.font,
                        Component.translatable("message.parafactory.jei.time_requirement", recipe.durationTicks / 20.0),
                        (int)mouseX, (int)mouseY);

            for (int i = 0; i < collapsedParasiteRequirementsComponent.size(); i++)
                graphics.drawString(this.font, collapsedParasiteRequirementsComponent.get(i), 10, (int)(28 + i * this.font.lineHeight * 1.5), 0xFFFFFF);
        }
    }



    // INTEROP WITH OTHER MODS
    public static class ImmersiveEngineeringExcavatorOreVeinCategory implements IRecipeCategory<MineralMix> {
        public static final RecipeType<MineralMix> TYPE = RecipeType.create(Parafactory.MODID, "immersive_engineering_excavator_ore_vein", MineralMix.class);
        public Component title;
        public IDrawable icon;
        public Font font;

        public ResourceLocation backgroundLocation = ResourceLocation.parse("parafactory:textures/gui/immersive_engineering_ore_vein_jei.png");

        public ImmersiveEngineeringExcavatorOreVeinCategory(IGuiHelper guiHelper) {
            this.title = Component.translatable("message.parafactory.jei.immersive_engineering_excavator_ore_vein");
            this.icon = guiHelper.createDrawableItemLike(IEItems.Misc.CORESAMPLE);
            this.font = Minecraft.getInstance().font;
        }

        @Override public @NotNull RecipeType<MineralMix> getRecipeType() { return TYPE; }
        @Override public @NotNull Component getTitle() { return this.title; }
        @Override public @Nullable IDrawable getIcon() { return this.icon; }
        @Override public int getWidth() { return 256; }
        @Override public int getHeight() { return 80; }

        // To visualize IE ore vein, we have decided to use a long line to represent all possible ores (100%),
        // Then, we use dynamic calculation to put the ores according to their chances.
        //
        // The entire bar is 256 - 2 * 7 = 242 pixels long.
        public static final int BAR_COLOR_LEFTMOST  = 0x2299DD;
        public static final int BAR_COLOR_RIGHTMOST = 0x55FFAA;

        @Override
        public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull MineralMix recipe, @NotNull IFocusGroup focuses) {
            var accumulatedChance = 0f;
            for (int i = 0; i < recipe.outputs.length; i++) {
                var it = recipe.outputs[i];
                builder.addOutputSlot(8 + (int)(accumulatedChance * 242), 45).addItemStack(it.stack().get());

                accumulatedChance += it.chance();
            }
        }

        @Override
        public void draw(@NotNull MineralMix recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
            graphics.blit(this.backgroundLocation, 0, 0, 0, 0, 0, 256, 80, 280, 256);

            // @hack: The segmented displays are achieved by drawing multiple overlapping rectangles on top of each other.
            //        For example, the first ore in the pool draws from 0% to 100%, then the second draws from 50% to 100%, etc.
            //        To know what tooltip to display, we test if the mouse is over the drawn segment, and store the delegate (`Runnable`) as we draw if it is.
            //        This way, as we draw all the segments from left to right, the FINAL drawn segment is always the one we want.
            //        (If you are confused, launch the game and see what happens.)
            Runnable renderTooltip = () -> { };
            var accumulatedChance = 0f;
            for (int i = 0; i < recipe.outputs.length; i++) {
                var it = recipe.outputs[i];
                var barStartX = (int)(242 * accumulatedChance);

                graphics.fill(7 + barStartX, 64, 249, 73,
                          (((BAR_COLOR_LEFTMOST & 0x0000FF) * (recipe.outputs.length - i - 1) + (BAR_COLOR_RIGHTMOST & 0x0000FF) * i) / (recipe.outputs.length - 1) & 0x0000FF)
                        + (((BAR_COLOR_LEFTMOST & 0x00FF00) * (recipe.outputs.length - i - 1) + (BAR_COLOR_RIGHTMOST & 0x00FF00) * i) / (recipe.outputs.length - 1) & 0x00FF00)
                        + (((BAR_COLOR_LEFTMOST & 0xFF0000) * (recipe.outputs.length - i - 1) + (BAR_COLOR_RIGHTMOST & 0xFF0000) * i) / (recipe.outputs.length - 1) & 0xFF0000)
                        + 0xFF000000
                );
                graphics.drawString(this.font, it.stack().get().getItem().getDescription(), 8 + barStartX, 45 - this.font.lineHeight, 0xFFFFFFFF);

                if (mouseX >= 7 + barStartX && mouseY >= 64 && mouseX <= 249 && mouseY <= 73)
                    renderTooltip = () -> { graphics.renderTooltip(this.font, Component.translatable("message.parafactory.jei.chance_output", String.format("%.1f", it.chance() * 100)), (int)mouseX, (int)mouseY); };

                accumulatedChance += it.chance();
            }

            graphics.drawString(this.font, Component.translatable(recipe.getTranslationKey()), 6, 6, 0xFFFFFF);
            var spawnWeightComponent = Component.translatable("message.parafactory.jei.immersive_engineering_excavator_ore_vein.spawn_weight", recipe.weight);
            graphics.drawString(this.font, spawnWeightComponent, 249 - this.font.width(spawnWeightComponent), 6, 0xFFFFFF);
            var validDimensionOptional = recipe.dimensions.stream().findFirst();
            validDimensionOptional.ifPresent(levelResourceKey ->
                    graphics.drawString(this.font, Component.translatable("message.parafactory.jei.dim." + levelResourceKey.location().getPath()), 6, (int)(this.font.lineHeight * 1.5 + 6), 0x99EEFF));

            renderTooltip.run();
        }
    }
}
