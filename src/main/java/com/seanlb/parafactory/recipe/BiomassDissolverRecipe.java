package com.seanlb.parafactory.recipe;

import com.google.gson.JsonObject;
import com.seanlb.parafactory.Parafactory;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.Tuple;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Objects;

public class BiomassDissolverRecipe implements Recipe<BiomassDissolverRecipe.BiomassDissolverRecipeContainer> {
    public static final BiomassDissolverRecipeType TYPE = new BiomassDissolverRecipeType();
    public ResourceLocation id;
    public ItemStack itemInput;
    public ArrayList<ItemStack> additionalItemInputs = new ArrayList<>();
    public ArrayList<FluidStack> fluidInputs = new ArrayList<>();
    public ArrayList<Tuple<Double, ItemStack>> chanceOutputs = new ArrayList<>();
    public @Nullable ResourceLocation dataModelMobId = null;
    public int energyPerTick;
    public int durationTicks;

    @Override public boolean matches(@NotNull BiomassDissolverRecipeContainer container, Level level) {
        if (level.isClientSide()) return false;

        if (this.dataModelMobId != null && !this.dataModelMobId.equals(container.dataModelMobId)) return false;

        if (container.getContainerSize() < fluidInputs.size() + 1) return false;
        var containerItemInput = container.itemInput;
        var containerAdditionalItemInputs = container.additionalItemInputs;
        var containerFluidInputs = container.fluidInputs;

        assert level instanceof ServerLevel;
        var itemMatch = ItemStack.isSameItem(containerItemInput, this.itemInput) && containerItemInput.getCount() >= this.itemInput.getCount();
        if (!itemMatch) return false;

        var additionalItemMatch = true;
        for (var it : this.additionalItemInputs) {
            if (containerAdditionalItemInputs.stream().noneMatch(providedItem -> ItemStack.isSameItemSameTags(providedItem, it) && providedItem.getCount() >= it.getCount())) {
                additionalItemMatch = false;
                break;
            }
        }
        if (!additionalItemMatch) return false;

        var fluidMatch = true;
        for (var it : this.fluidInputs) {
            if (containerFluidInputs.stream().noneMatch(providedFluid -> providedFluid.getFluid().isSame(it.getFluid()) && providedFluid.getAmount() >= it.getAmount())) {
                fluidMatch = false;
                break;
            }
        }
        return fluidMatch;
    }

    @Override public @NotNull ItemStack assemble(@NotNull BiomassDissolverRecipeContainer container, @NotNull RegistryAccess registryAccess) { return ItemStack.EMPTY; }
    @Override public boolean canCraftInDimensions(int width, int height) { return false; }
    @Override public @NotNull ItemStack getResultItem(@NotNull RegistryAccess registryAccess) { return ItemStack.EMPTY; }
    @Override public @NotNull ResourceLocation getId() { return this.id; }
    @Override public @NotNull RecipeSerializer<?> getSerializer() { return Parafactory.BIOMASS_DISSOLVER_RECIPE_SERIALIZER.get(); }
    @Override public @NotNull RecipeType<?> getType() { return TYPE; }

    public static class BiomassDissolverRecipeType implements RecipeType<BiomassDissolverRecipe> {}

    public static class BiomassDissolverRecipeSerializer implements RecipeSerializer<BiomassDissolverRecipe> {
        @Override
        public @NotNull BiomassDissolverRecipe fromJson(@NotNull ResourceLocation id, @NotNull JsonObject jsonObject) {
            var recipe = new BiomassDissolverRecipe();
            recipe.id = id;

            recipe.itemInput = CraftingHelper.getItemStack(jsonObject.getAsJsonObject("item_input"), true, true);
            for (var it : jsonObject.getAsJsonArray("additional_item_inputs"))
                recipe.additionalItemInputs.add(CraftingHelper.getItemStack(it.getAsJsonObject(), true, true));
            for (var it : jsonObject.getAsJsonArray("fluid_inputs"))
                recipe.fluidInputs.add(new FluidStack(
                        Objects.requireNonNullElse(ForgeRegistries.FLUIDS.getValue(ResourceLocation.parse(it.getAsJsonObject().get("fluid").getAsString())), FluidStack.EMPTY.getFluid()),
                        it.getAsJsonObject().get("amount").getAsInt()
                ));

            for (var it : jsonObject.getAsJsonArray("chance_outputs"))
                recipe.chanceOutputs.add(new Tuple<>(
                        it.getAsJsonObject().get("chance").getAsDouble(),
                        CraftingHelper.getItemStack(it.getAsJsonObject().get("item").getAsJsonObject(), true, true)
                ));

            recipe.energyPerTick = jsonObject.get("energy_per_tick").getAsInt();
            recipe.durationTicks = jsonObject.get("duration_ticks").getAsInt();

            recipe.dataModelMobId = jsonObject.has("model") ? ResourceLocation.parse(jsonObject.get("model").getAsString()) : null;

            return recipe;
        }

        @Override
        public @Nullable BiomassDissolverRecipe fromNetwork(@NotNull ResourceLocation id, @NotNull FriendlyByteBuf buffer) {
            var recipe = new BiomassDissolverRecipe();
            recipe.id = id;
            recipe.itemInput = buffer.readItem();
            
            var additionInputCount = buffer.readInt();
            for (int i = 0; i < additionInputCount; i++) recipe.additionalItemInputs.add((buffer.readItem()));
            
            var fluidInputCount = buffer.readInt();
            for (int i = 0; i < fluidInputCount; i++) recipe.fluidInputs.add(buffer.readFluidStack());

            var chanceOutputCount = buffer.readInt();
            for (int i = 0; i < chanceOutputCount; i++) recipe.chanceOutputs.add(new Tuple<>(buffer.readDouble(), buffer.readItem()));

            recipe.energyPerTick = buffer.readInt();
            recipe.durationTicks = buffer.readInt();

            if (buffer.readBoolean()) recipe.dataModelMobId = buffer.readResourceLocation();

            return recipe;
        }

        @Override
        public void toNetwork(@NotNull FriendlyByteBuf buffer, @NotNull BiomassDissolverRecipe recipe) {
            buffer.writeItemStack(recipe.itemInput, true);

            buffer.writeInt(recipe.additionalItemInputs.size());
            for (var it : recipe.additionalItemInputs) buffer.writeItemStack(it, true);

            buffer.writeInt(recipe.fluidInputs.size());
            for (var it : recipe.fluidInputs) buffer.writeFluidStack(it);

            buffer.writeInt(recipe.chanceOutputs.size());
            for (var it : recipe.chanceOutputs) {
                buffer.writeDouble(it.getA());
                buffer.writeItemStack(it.getB(), true);
            }

            buffer.writeInt(recipe.energyPerTick);
            buffer.writeInt(recipe.durationTicks);

            if (recipe.dataModelMobId == null) buffer.writeBoolean(false);
            else {
                buffer.writeBoolean(true); buffer.writeResourceLocation(recipe.dataModelMobId);
            }
        }
    }

    public static class BiomassDissolverRecipeContainer implements Container {
        public ArrayList<FluidStack> fluidInputs = new ArrayList<>();
        public ArrayList<ItemStack> additionalItemInputs = new ArrayList<>();
        public ItemStack itemInput = ItemStack.EMPTY;
        public @Nullable ResourceLocation dataModelMobId;

        // Stolen from: https://github.com/JDKDigital/productive-bees/blob/dev-1.20.0/src/main/java/cy/jdkdigital/productivebees/util/BeeHelper.java#L660
        @Override public int getContainerSize() { return fluidInputs.size() + 1; }
        @Override public boolean isEmpty() { return this.itemInput.isEmpty(); }
        @Nonnull @Override public ItemStack getItem(int i) { return ItemStack.EMPTY; }
        @Nonnull @Override public ItemStack removeItem(int i, int i1) { return ItemStack.EMPTY; }
        @Nonnull @Override public ItemStack removeItemNoUpdate(int i) { return ItemStack.EMPTY; }
        @Override public void setItem(int i, @Nonnull ItemStack itemStack) { }
        @Override public void setChanged() { }
        @Override public boolean stillValid(@Nonnull Player playerEntity) { return false; }
        @Override public void clearContent() { this.itemInput = ItemStack.EMPTY; this.fluidInputs.clear(); }
    }
}
