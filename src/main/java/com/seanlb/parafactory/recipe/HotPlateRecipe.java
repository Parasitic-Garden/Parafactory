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
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Objects;

public class HotPlateRecipe implements Recipe<HotPlateRecipe.HotPlateRecipeContainer> {
    public static final HotPlateRecipeType TYPE = new HotPlateRecipeType();
    public ResourceLocation id;
    public int evolutionStageRequirement;
    public ResourceLocation inputBlockId;
    public ResourceLocation outputBlockId;
    public EntityType<?> entity;
    public FluidStack fluid;

    @Override
    public boolean matches(@NotNull HotPlateRecipeContainer container, @NotNull Level level) {
        if (level.isClientSide()) return false;

        if (container.isEmpty()) return false;
        var inputBlockId = container.blockResourceLocation;
        if (!this.inputBlockId.equals(inputBlockId)) return false;

        if (container.entities.isEmpty()) return false;
        var targetEntity = container.entities.get(0);
        assert level instanceof ServerLevel;
        if (!targetEntity.getType().equals(this.entity)) return false;

        // @warn: before you actually perform the trade, additional check on evolution stage & target parasite type is necessary.
        return container.fluid.getFluid().isSame(this.fluid.getFluid()) && container.fluid.getAmount() >= this.fluid.getAmount();
    }

    @Override public @NotNull ItemStack assemble(@NotNull HotPlateRecipeContainer container, @NotNull RegistryAccess registryAccess) { return ItemStack.EMPTY; }
    @Override public boolean canCraftInDimensions(int width, int height) { return false; }
    @Override public @NotNull ItemStack getResultItem(@NotNull RegistryAccess registryAccess) { return ItemStack.EMPTY; }
    @Override public @NotNull ResourceLocation getId() { return this.id; }
    @Override public @NotNull RecipeSerializer<?> getSerializer() { return Parafactory.HOT_PLATE_RECIPE_SERIALIZER.get(); }
    @Override public @NotNull RecipeType<?> getType() { return TYPE; }

    public static class HotPlateRecipeType implements RecipeType<HotPlateRecipe> { }

    public static class HotPlateRecipeSerializer implements RecipeSerializer<HotPlateRecipe> {
        @Override
        public @NotNull HotPlateRecipe fromJson(@NotNull ResourceLocation id, @NotNull JsonObject jsonObject) {
            var recipe = new HotPlateRecipe();
            recipe.id = id;
            recipe.evolutionStageRequirement = jsonObject.get("stage").getAsInt();
            recipe.inputBlockId = ResourceLocation.parse(jsonObject.get("inputBlockId").getAsString());
            recipe.outputBlockId = ResourceLocation.parse(jsonObject.get("outputBlockId").getAsString());
            recipe.entity = ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation.parse(jsonObject.get("entity").getAsString()));

            var fluidObject = jsonObject.get("fluid").getAsJsonObject();
            recipe.fluid = new FluidStack(Objects.requireNonNullElse(ForgeRegistries.FLUIDS.getValue(ResourceLocation.parse(fluidObject.get("fluid").getAsString())), FluidStack.EMPTY.getFluid()),
                    fluidObject.get("amount").getAsInt());

            return recipe;
        }

        @Override
        public @Nullable HotPlateRecipe fromNetwork(@NotNull ResourceLocation id, @NotNull FriendlyByteBuf buffer) {
            var recipe = new HotPlateRecipe();
            recipe.id = id;
            recipe.evolutionStageRequirement = buffer.readInt();
            recipe.inputBlockId = buffer.readResourceLocation();
            recipe.outputBlockId = buffer.readResourceLocation();
            recipe.entity = ForgeRegistries.ENTITY_TYPES.getValue(buffer.readResourceLocation());
            assert recipe.entity != null;
            recipe.fluid = buffer.readFluidStack();

            return recipe;
        }

        @Override
        public void toNetwork(@NotNull FriendlyByteBuf buffer, @NotNull HotPlateRecipe recipe) {
            buffer.writeInt(recipe.evolutionStageRequirement);
            buffer.writeResourceLocation(recipe.inputBlockId);
            buffer.writeResourceLocation(recipe.outputBlockId);
            var entityResourceLocation = ForgeRegistries.ENTITY_TYPES.getKey(recipe.entity);
            assert entityResourceLocation != null;
            buffer.writeResourceLocation(entityResourceLocation);
            buffer.writeFluidStack(recipe.fluid);
        }
    }

    public static class HotPlateRecipeContainer implements Container {
        @Nullable public ResourceLocation blockResourceLocation;
        public FluidStack fluid = FluidStack.EMPTY;
        public ArrayList<Entity> entities = new ArrayList<>();

        // Stolen from: https://github.com/JDKDigital/productive-bees/blob/dev-1.20.0/src/main/java/cy/jdkdigital/productivebees/util/BeeHelper.java#L660
        @Override public int getContainerSize() { return 1; }
        @Override public boolean isEmpty() { return this.blockResourceLocation == null; }
        @Nonnull @Override public ItemStack getItem(int i) { return ItemStack.EMPTY; }
        @Nonnull @Override public ItemStack removeItem(int i, int i1) { return ItemStack.EMPTY; }
        @Nonnull @Override public ItemStack removeItemNoUpdate(int i) { return ItemStack.EMPTY; }
        @Override public void setItem(int i, @Nonnull ItemStack itemStack) { }
        @Override public void setChanged() { }
        @Override public boolean stillValid(@Nonnull Player playerEntity) { return false; }
        @Override public void clearContent() { this.blockResourceLocation = null; }
    }
}
