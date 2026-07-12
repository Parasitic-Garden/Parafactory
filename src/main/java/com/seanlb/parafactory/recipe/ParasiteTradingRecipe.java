package com.seanlb.parafactory.recipe;

import com.google.gson.JsonObject;
import com.seanlb.parafactory.Parafactory;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.tdddd.epca.impl.data.EvolutionManager;
import org.tdddd.epca.impl.entity.IParasite;

import javax.annotation.Nonnull;

@Mod.EventBusSubscriber(modid = Parafactory.MODID)
public class ParasiteTradingRecipe implements Recipe<ParasiteTradingRecipe.ParasiteTradingRecipeContainer> {
    public static final ParasiteTradingRecipeType TYPE = new ParasiteTradingRecipeType();
    public ResourceLocation id;
    public ItemStack output;
    public ItemStack input;
    public int evolutionStageRequirement;
    public EntityType<?> entity;

    @SubscribeEvent
    public static void onPlayerEntityInteract(PlayerInteractEvent.EntityInteract event) {
        var level = event.getLevel();
        if (level.isClientSide()) return;

        var itemInHand = event.getItemStack();
        if (itemInHand.isEmpty()) return;

        var container = new ParasiteTradingRecipeContainer();
        container.item = itemInHand.copy();
        var target = event.getTarget();
        if (!(target instanceof IParasite)) return;  // We might not want to inform the player when the interaction happens to a non-parasite.
        container.entity = target;
        var optionalRecipe = level.getRecipeManager().getRecipeFor(ParasiteTradingRecipe.TYPE, container, level);

        if (optionalRecipe.isEmpty()) return;
        var recipe = optionalRecipe.get();

        var player = event.getEntity();
        var currentEvolutionStage = EvolutionManager.forDimension((ServerLevel) level).getStage();
        if (currentEvolutionStage < recipe.evolutionStageRequirement) {
            player.displayClientMessage(Component.translatable(
                            "message.parafactory.parasite_trading.insufficient_evolution_stage",
                            recipe.input.getDisplayName(), recipe.output.getDisplayName(), recipe.evolutionStageRequirement, currentEvolutionStage),
                    true);
            return;
        }

        assert itemInHand.getCount() >= recipe.input.getCount();
        itemInHand.shrink(recipe.input.getCount());
        level.addFreshEntity(new ItemEntity(level, target.getX(), target.getY(), target.getZ(), recipe.output.copy()));
    }



    @Override
    public boolean matches(@NotNull ParasiteTradingRecipeContainer container, @NotNull Level level) {
        if (level.isClientSide()) return false;

        if (container.entity == null) return false;
        if (!container.entity.getType().equals(this.entity)) return false;

        if (container.getContainerSize() == 0) return false;
        var inputStack = container.getItem(0);
        // @warn: before you actually perform the trade, additional check on evolution stage & target parasite type is necessary.
        return inputStack.is(this.input.getItem()) && inputStack.getCount() >= this.input.getCount();
    }

    @Override public @NotNull ItemStack assemble(@NotNull ParasiteTradingRecipeContainer container, @NotNull RegistryAccess registryAccess) { return this.output.copy(); }
    @Override public boolean canCraftInDimensions(int width, int height) { return false; }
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

    public static class ParasiteTradingRecipeContainer implements Container {
        public ItemStack item = ItemStack.EMPTY;
        @Nullable public Entity entity = null;

        // Stolen from: https://github.com/JDKDigital/productive-bees/blob/dev-1.20.0/src/main/java/cy/jdkdigital/productivebees/util/BeeHelper.java#L660
        @Override public int getContainerSize() { return 1; }
        @Override public boolean isEmpty() { return this.entity == null; }
        @Nonnull
        @Override public ItemStack getItem(int i) { return ItemStack.EMPTY; }
        @Nonnull @Override public ItemStack removeItem(int i, int i1) { return ItemStack.EMPTY; }
        @Nonnull @Override public ItemStack removeItemNoUpdate(int i) { return ItemStack.EMPTY; }
        @Override public void setItem(int i, @Nonnull ItemStack itemStack) { }
        @Override public void setChanged() { }
        @Override public boolean stillValid(@Nonnull Player playerEntity) { return false; }
        @Override public void clearContent() { this.entity = null; }
    }
}
