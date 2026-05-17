package com.seanlb.parafactory.recipe;

import com.google.gson.JsonObject;
import com.seanlb.parafactory.Parafactory;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BeckonBlockConversionRecipe implements Recipe<ResourceLocationContainer> {
    public static final BeckonBlockConversionRecipeType TYPE = new BeckonBlockConversionRecipeType();
    public ResourceLocation id;
    public int evolutionStageRequirement;
    public ResourceLocation inputBlockId;
    public ResourceLocation outputBlockId;

    @Override public boolean matches(@NotNull ResourceLocationContainer container, @NotNull Level level) {
        if (level.isClientSide()) return false;

        if (container.isEmpty()) return false;
        var inputBlockId = container.resourceLocation;
        // @warn: before you actually perform the trade, additional check on evolution stage & target parasite type is necessary.
        return this.inputBlockId.equals(inputBlockId);
    }

    @Override public @NotNull ItemStack assemble(@NotNull ResourceLocationContainer container, @NotNull RegistryAccess registryAccess) { return ItemStack.EMPTY; }
    @Override public boolean canCraftInDimensions(int width, int height) { return false; }
    @Override public @NotNull ItemStack getResultItem(@NotNull RegistryAccess registryAccess) { return ItemStack.EMPTY; }
    @Override public @NotNull ResourceLocation getId() { return this.id; }
    @Override public @NotNull RecipeSerializer<?> getSerializer() { return Parafactory.BECKON_BLOCK_CONVERSION_RECIPE_SERIALIZER.get(); }
    @Override public @NotNull RecipeType<?> getType() { return TYPE; }

    public static class BeckonBlockConversionRecipeType implements RecipeType<BeckonBlockConversionRecipe> {}

    public static class BeckonBlockConversionRecipeSerializer implements RecipeSerializer<BeckonBlockConversionRecipe> {

        @Override
        public @NotNull BeckonBlockConversionRecipe fromJson(@NotNull ResourceLocation id, @NotNull JsonObject jsonObject) {
            var recipe = new BeckonBlockConversionRecipe();
            recipe.id = id;
            recipe.evolutionStageRequirement = jsonObject.get("stage").getAsInt();
            recipe.inputBlockId = ResourceLocation.parse(jsonObject.get("inputBlockId").getAsString());
            recipe.outputBlockId = ResourceLocation.parse(jsonObject.get("outputBlockId").getAsString());

            return recipe;
        }

        @Override
        public @Nullable BeckonBlockConversionRecipe fromNetwork(@NotNull ResourceLocation id, @NotNull FriendlyByteBuf buffer) {
            var recipe = new BeckonBlockConversionRecipe();
            recipe.id = id;
            recipe.evolutionStageRequirement = buffer.readInt();
            recipe.inputBlockId = buffer.readResourceLocation();
            recipe.outputBlockId = buffer.readResourceLocation();

            return recipe;
        }

        @Override
        public void toNetwork(@NotNull FriendlyByteBuf buffer, @NotNull BeckonBlockConversionRecipe recipe) {
            buffer.writeInt(recipe.evolutionStageRequirement);
            buffer.writeResourceLocation(recipe.inputBlockId);
            buffer.writeResourceLocation(recipe.outputBlockId);
        }
    }
}
