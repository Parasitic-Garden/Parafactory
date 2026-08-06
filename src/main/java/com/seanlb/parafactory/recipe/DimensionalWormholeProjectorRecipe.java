package com.seanlb.parafactory.recipe;

import com.google.gson.JsonObject;
import com.seanlb.parafactory.Parafactory;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;

public class DimensionalWormholeProjectorRecipe implements Recipe<DimensionalWormholeProjectorRecipe.DimensionalWormholeProjectorRecipeContainer> {
    public static final DimensionalWormholeProjectorRecipeType TYPE = new DimensionalWormholeProjectorRecipeType();
    public ResourceLocation id;
    public ResourceLocation activatorBlockResourceLocation;
    public ArrayList<ParasiteMemberCandidate> parasiteMemberCandidates = new ArrayList<>();
    public ArrayList<ItemStack> outputs = new ArrayList<>();
    public int durationTicks = 0;

    @Override
    public boolean matches(@NotNull DimensionalWormholeProjectorRecipeContainer container, @NotNull Level level) {
        if (level.isClientSide()) return false;

        if (container.isEmpty()) return false;
        var inputBlockId = container.activatorBlockResourceLocation;
        return this.activatorBlockResourceLocation.equals(inputBlockId);
    }

    @Override public @NotNull ItemStack assemble(@NotNull DimensionalWormholeProjectorRecipeContainer container, @NotNull RegistryAccess registryAccess) { return ItemStack.EMPTY; }
    @Override public boolean canCraftInDimensions(int width, int height) { return false; }
    @Override public @NotNull ItemStack getResultItem(@NotNull RegistryAccess registryAccess) { return ItemStack.EMPTY; }
    @Override public @NotNull ResourceLocation getId() { return this.id; }
    @Override public @NotNull RecipeSerializer<?> getSerializer() { return Parafactory.HOT_PLATE_RECIPE_SERIALIZER.get(); }
    @Override public @NotNull RecipeType<?> getType() { return TYPE; }

    public static class DimensionalWormholeProjectorRecipeType implements RecipeType<DimensionalWormholeProjectorRecipe> { }

    public static class DimensionalWormholeProjectorRecipeSerializer implements RecipeSerializer<DimensionalWormholeProjectorRecipe> {
        @Override
        public @NotNull DimensionalWormholeProjectorRecipe fromJson(@NotNull ResourceLocation id, @NotNull JsonObject jsonObject) {
            var recipe = new DimensionalWormholeProjectorRecipe();
            recipe.id = id;
            recipe.activatorBlockResourceLocation = ResourceLocation.parse(jsonObject.get("activator_block").getAsString());
            for (var it : jsonObject.getAsJsonArray("entities"))
            {
                var parasiteMemberCandidate = new ParasiteMemberCandidate();
                for (var it2 : it.getAsJsonArray())
                    parasiteMemberCandidate.acceptedParasites.add(ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation.parse(it2.getAsString())));
                recipe.parasiteMemberCandidates.add(parasiteMemberCandidate);
            }
            recipe.outputs.addAll(jsonObject.getAsJsonArray("results").asList().stream().map(itemStack -> CraftingHelper.getItemStack(itemStack.getAsJsonObject(), true, true)).toList());
            recipe.durationTicks = jsonObject.get("duration_ticks").getAsInt();

            return recipe;
        }

        @Override
        public @Nullable DimensionalWormholeProjectorRecipe fromNetwork(@NotNull ResourceLocation id, @NotNull FriendlyByteBuf buffer) {
            var recipe = new DimensionalWormholeProjectorRecipe();
            recipe.id = id;
            recipe.activatorBlockResourceLocation = buffer.readResourceLocation();
            var parasiteMemberCandidatesSize = buffer.readInt();
            for (int i = 0; i < parasiteMemberCandidatesSize; i++) {
                var parasiteMemberCandidate = new ParasiteMemberCandidate();
                var candidateSize = buffer.readInt();
                for (int j = 0; j < candidateSize; j++) parasiteMemberCandidate.acceptedParasites.add(ForgeRegistries.ENTITY_TYPES.getValue(buffer.readResourceLocation()));
            }
            var outputsSize = buffer.readInt();
            for (int i = 0; i < outputsSize; i++) recipe.outputs.add(buffer.readItem());
            recipe.durationTicks = buffer.readInt();

            return recipe;
        }

        @Override
        public void toNetwork(@NotNull FriendlyByteBuf buffer, @NotNull DimensionalWormholeProjectorRecipe recipe) {
            buffer.writeResourceLocation(recipe.activatorBlockResourceLocation);
            buffer.writeInt(recipe.parasiteMemberCandidates.size());
            for (var it : recipe.parasiteMemberCandidates) {
                buffer.writeInt(it.acceptedParasites.size());
                for (var it2 : it.acceptedParasites) {
                    var parasiteResourceLocation = ForgeRegistries.ENTITY_TYPES.getKey(it2);
                    assert parasiteResourceLocation != null;
                    buffer.writeResourceLocation(parasiteResourceLocation);
                }
            }
            buffer.writeInt(recipe.outputs.size());
            for (var it : recipe.outputs) buffer.writeItemStack(it, true);
            buffer.writeInt(recipe.durationTicks);
        }
    }

    public static class DimensionalWormholeProjectorRecipeContainer implements Container {
        public ResourceLocation activatorBlockResourceLocation;

        // Stolen from: https://github.com/JDKDigital/productive-bees/blob/dev-1.20.0/src/main/java/cy/jdkdigital/productivebees/util/BeeHelper.java#L660
        @Override public int getContainerSize() { return 1; }
        @Override public boolean isEmpty() { return this.activatorBlockResourceLocation == null; }
        @Nonnull @Override public ItemStack getItem(int i) { return ItemStack.EMPTY; }
        @Nonnull @Override public ItemStack removeItem(int i, int i1) { return ItemStack.EMPTY; }
        @Nonnull @Override public ItemStack removeItemNoUpdate(int i) { return ItemStack.EMPTY; }
        @Override public void setItem(int i, @Nonnull ItemStack itemStack) { }
        @Override public void setChanged() { }
        @Override public boolean stillValid(@Nonnull Player playerEntity) { return false; }
        @Override public void clearContent() { this.activatorBlockResourceLocation = null; }
    }

    public static class ParasiteMemberCandidate {
        public Set<EntityType<?>> acceptedParasites = new HashSet<>();
        @Nullable public Entity enrolledParasite = null;
    }
}
