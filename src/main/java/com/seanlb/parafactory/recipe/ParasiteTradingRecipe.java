package com.seanlb.parafactory.recipe;

import com.google.gson.JsonObject;
import com.seanlb.parafactory.Parafactory;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.tdddd.epca.impl.data.EvolutionManager;

// @todo: actual trading logic lmfao, we only have jei interop now.
public class ParasiteTradingRecipe implements Recipe<SimpleContainer> {
    public static final ParasiteTradingRecipeType TYPE = new ParasiteTradingRecipeType();
    public ResourceLocation id;
    public ItemStack output;
    public ItemStack input;
    public int evolutionStageRequirement;
    public EntityType<?> entity;

    @Override
    public boolean matches(@NotNull SimpleContainer container, @NotNull Level level) {
        if (level.isClientSide()) return false;

        var inputStack = container.getItem(0);
        assert container.getContainerSize() > 0;
        assert level instanceof ServerLevel;
        // @note: before you actually perform the trade, additional check on evolution stage & target parasite type is necessary.
        return inputStack.is(input.getItem()) && inputStack.getCount() >= input.getCount();
    }

    @Override public @NotNull ItemStack assemble(@NotNull SimpleContainer container, @NotNull RegistryAccess registryAccess) { return this.output.copy(); }
    @Override public boolean canCraftInDimensions(int width, int height) { return true; }
    @Override public @NotNull ItemStack getResultItem(@NotNull RegistryAccess registryAccess) { return this.output; }
    @Override public @NotNull ResourceLocation getId() { return this.id; }
    @Override public @NotNull RecipeSerializer<?> getSerializer() { return Parafactory.PARASITE_TRADING_RECIPE_SERIALIZER.get(); }
    @Override public @NotNull RecipeType<?> getType() { return TYPE; }

    public static class ParasiteTradingRecipeType implements RecipeType<ParasiteTradingRecipe> { }

    public static class ParasiteTradingRecipeSerializer implements RecipeSerializer<ParasiteTradingRecipe> {

        @Override
        public @NotNull ParasiteTradingRecipe fromJson(@NotNull ResourceLocation id, @NotNull JsonObject jsonObject) {
            var recipe = new ParasiteTradingRecipe();
            recipe.id = id;
            recipe.input = CraftingHelper.getItemStack(jsonObject.getAsJsonObject("input"), true, true);
            recipe.output = CraftingHelper.getItemStack(jsonObject.getAsJsonObject("output"), true, true);
            recipe.evolutionStageRequirement = jsonObject.get("stage").getAsInt();
            recipe.entity = ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation.parse(jsonObject.get("entity").getAsString()));
            return recipe;
        }

        @Override
        public @Nullable ParasiteTradingRecipe fromNetwork(@NotNull ResourceLocation id, @NotNull FriendlyByteBuf buffer) {
            var recipe = new ParasiteTradingRecipe();
            recipe.id = buffer.readResourceLocation();
            recipe.input = buffer.readItem();
            recipe.output = buffer.readItem();
            recipe.evolutionStageRequirement = buffer.readInt();
            recipe.entity = ForgeRegistries.ENTITY_TYPES.getValue(buffer.readResourceLocation());
            assert recipe.entity != null;
            return recipe;
        }

        @Override
        public void toNetwork(@NotNull FriendlyByteBuf buffer, @NotNull ParasiteTradingRecipe recipe) {
            buffer.writeResourceLocation(recipe.id);
            buffer.writeItemStack(recipe.input, true);
            buffer.writeItemStack(recipe.output, true);
            buffer.writeInt(recipe.evolutionStageRequirement);
            var entityResourceLocation = ForgeRegistries.ENTITY_TYPES.getKey(recipe.entity);
            assert entityResourceLocation != null;
            buffer.writeResourceLocation(entityResourceLocation);
        }
    }
}
