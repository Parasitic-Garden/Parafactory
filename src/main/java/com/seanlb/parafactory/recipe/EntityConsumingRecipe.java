package com.seanlb.parafactory.recipe;

import com.google.gson.JsonObject;
import com.seanlb.parafactory.Parafactory;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.ArrayList;

public class EntityConsumingRecipe implements Recipe<EntityConsumingRecipe.EntityConsumingRecipeContainer> {
    public static final EntityConsumingRecipeType TYPE = new EntityConsumingRecipeType();
    public ResourceLocation id;
    public int evolutionStageRequirement;
    public EntityType<?> entity;
    public int biomass;

    @Override
    public boolean matches(@NotNull EntityConsumingRecipeContainer container, @NotNull Level level) {
        if (level.isClientSide()) return false;

        if (container.entities.isEmpty()) return false;
        var targetEntity = container.entities.get(0);

        assert level instanceof ServerLevel;
        // @warn: before you actually perform the trade, additional check on evolution stage & target parasite type is necessary.
        return targetEntity.getType().equals(this.entity);
    }

    @Override public @NotNull ItemStack assemble(@NotNull EntityConsumingRecipeContainer container, @NotNull RegistryAccess registryAccess) { return ItemStack.EMPTY; }
    @Override public boolean canCraftInDimensions(int width, int height) { return false; }
    @Override public @NotNull ItemStack getResultItem(@NotNull RegistryAccess registryAccess) { return ItemStack.EMPTY; }
    @Override public @NotNull ResourceLocation getId() { return this.id; }
    @Override public @NotNull RecipeSerializer<?> getSerializer() { return Parafactory.ENTITY_CONSUMING_RECIPE_SERIALIZER.get(); }
    @Override public @NotNull RecipeType<?> getType() { return TYPE; }

    public static class EntityConsumingRecipeType implements RecipeType<EntityConsumingRecipe> { }

    public static class EntityConsumingRecipeSerializer implements RecipeSerializer<EntityConsumingRecipe> {
        @Override
        public @NotNull EntityConsumingRecipe fromJson(@NotNull ResourceLocation id, @NotNull JsonObject jsonObject) {
            var recipe = new EntityConsumingRecipe();
            recipe.id = id;
            recipe.evolutionStageRequirement = jsonObject.get("stage").getAsInt();
            recipe.entity = ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation.parse(jsonObject.get("entity").getAsString()));
            recipe.biomass = jsonObject.get("biomass").getAsInt();
            return recipe;
        }

        @Override
        public @Nullable EntityConsumingRecipe fromNetwork(@NotNull ResourceLocation id, FriendlyByteBuf buffer) {
            var recipe = new EntityConsumingRecipe();
            recipe.id = buffer.readResourceLocation();
            recipe.evolutionStageRequirement = buffer.readInt();
            recipe.biomass = buffer.readInt();
            recipe.entity = ForgeRegistries.ENTITY_TYPES.getValue(buffer.readResourceLocation());
            assert recipe.entity != null;
            return recipe;
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, EntityConsumingRecipe recipe) {
            buffer.writeResourceLocation(recipe.id);
            buffer.writeInt(recipe.evolutionStageRequirement);
            buffer.writeInt(recipe.biomass);
            var entityResourceLocation = ForgeRegistries.ENTITY_TYPES.getKey(recipe.entity);
            assert entityResourceLocation != null;
            buffer.writeResourceLocation(entityResourceLocation);
        }
    }

    public static class EntityConsumingRecipeContainer implements Container {
        public ArrayList<Entity> entities = new ArrayList<>();

        // Stolen from: https://github.com/JDKDigital/productive-bees/blob/dev-1.20.0/src/main/java/cy/jdkdigital/productivebees/util/BeeHelper.java#L660
        @Override public int getContainerSize() { return 1; }
        @Override public boolean isEmpty() { return this.entities.isEmpty(); }
        @Nonnull @Override public ItemStack getItem(int i) { return ItemStack.EMPTY; }
        @Nonnull @Override public ItemStack removeItem(int i, int i1) { return ItemStack.EMPTY; }
        @Nonnull @Override public ItemStack removeItemNoUpdate(int i) { return ItemStack.EMPTY; }
        @Override public void setItem(int i, @Nonnull ItemStack itemStack) { }
        @Override public void setChanged() { }
        @Override public boolean stillValid(@Nonnull Player playerEntity) { return false; }
        @Override public void clearContent() { this.entities.clear(); }
    }
}