package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.ability.ParafactoryPacket;
import com.seanlb.parafactory.recipe.BiomassDissolverRecipe;
import dev.shadowsoffire.hostilenetworks.item.DataModelItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;

public class BiomassDissolverBlockEntity extends BlockEntity implements MenuProvider, ISynchronizedParafactoryBlockEntity {
    public BiomassDissolverBlockEntity(BlockPos blockPosition, BlockState blockState) { super(Parafactory.BIOMASS_DISSOLVER_BLOCK_ENTITY.get(), blockPosition, blockState); }

    @Override public @NotNull Component getDisplayName() { return Component.translatable("block.parafactory.biomass_dissolver"); }
    @Override public @Nullable AbstractContainerMenu createMenu(int windowId, @NotNull Inventory playerInventory, @NotNull Player player) { return new BiomassDissolverMenu(windowId, playerInventory, this); }



    public final ParafactoryEnergyStorage energyStorage = new ParafactoryEnergyStorage(this, 2_000_000_000, 100_000_000);
    public final LazyOptional<IEnergyStorage> energyCapability = LazyOptional.of(() -> this.energyStorage);

    public final ParafactoryItemStorage inventory = new ParafactoryItemStorage(this, 4, 9);
    public final LazyOptional<IItemHandler> inventoryCapability = LazyOptional.of(() -> this.inventory);

    public final ParafactoryFluidStorage fluidStorage = new ParafactoryFluidStorage(this, 4000, 4000, 4000, 4000);
    // One-based recipe input per physical tank. Zero marks a tank skipped by this batch.
    final int[] inputByTank = new int[fluidStorage.getTanks()];
    public final LazyOptional<IFluidHandler> fluidCapability = LazyOptional.of(() -> this.fluidStorage);

    public final ParafactoryItemStorage mobModelSlot = new ParafactoryItemStorage(this, 1, 0);

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull final Capability<T> capability, final @Nullable Direction side) {
        if (capability == ForgeCapabilities.ENERGY) return this.energyCapability.cast();
        if (capability == ForgeCapabilities.ITEM_HANDLER) return this.inventoryCapability.cast();
        if (capability == ForgeCapabilities.FLUID_HANDLER) return this.fluidCapability.cast();

        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        this.energyCapability.invalidate();
        this.inventoryCapability.invalidate();
        this.fluidCapability.invalidate();
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);

        tag.put("parafactory_energy", this.energyStorage.serializeNBT());
        tag.put("parafactory_inventory", this.inventory.serializeNBT());
        tag.put("parafactory_fluid", this.fluidStorage.serializeNBT());
        tag.put("parafactory_model", this.mobModelSlot.serializeNBT());

        if (this.currentRecipe != null) {
            tag.putString("parafactory_recipe_id", this.currentRecipe.id.toString());
            tag.putInt("parafactory_recipe_progress", this.recipeProgressTicks);
            tag.putIntArray("parafactory_input_by_tank", inputByTank);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();

        if (this.level == null || this.level.isClientSide()) return;
        if (this.pendingPersistenceTag == null) return;

        this.energyStorage.deserializeNBT(this.pendingPersistenceTag.get("parafactory_energy"));
        this.inventory.deserializeNBT(this.pendingPersistenceTag.getCompound("parafactory_inventory"));
        this.fluidStorage.deserializeNBT(this.pendingPersistenceTag.getList("parafactory_fluid", Tag.TAG_COMPOUND));
        this.mobModelSlot.deserializeNBT(this.pendingPersistenceTag.getCompound("parafactory_model"));

        if (this.pendingPersistenceTag.contains("parafactory_recipe_id")) {
            this.currentRecipe = (BiomassDissolverRecipe)this.level.getRecipeManager().byKey(ResourceLocation.parse(this.pendingPersistenceTag.getString("parafactory_recipe_id"))).orElse(null);
            this.recipeProgressTicks = this.pendingPersistenceTag.getInt("parafactory_recipe_progress");
            var savedInputs = this.pendingPersistenceTag.getIntArray("parafactory_input_by_tank");
            if (savedInputs.length == inputByTank.length)
                System.arraycopy(savedInputs, 0, inputByTank, 0, inputByTank.length);
        }

        this.pendingPersistenceTag = null;
    }
    public @Nullable CompoundTag pendingPersistenceTag = null;
    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        this.pendingPersistenceTag = tag;
    }

    public void syncData() {
        var level = this.getLevel();
        if (level == null || level.isClientSide()) return;

        var packet = new ParafactoryPacket();
        packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_SynchronizeBlockEntityData_BiomassDissolver;
        packet.biomassDissolverPosition = this.worldPosition;
        packet.biomassDissolverFluidStorageFluidStacks = this.fluidStorage.fluidStacks;
        packet.biomassDissolverStoredEnergy = this.energyStorage.getEnergyStored();
        packet.biomassDissolverMobModel = this.mobModelSlot.getStackInSlot(0);
        if (this.currentRecipe != null) {
            packet.biomassDissolverCurrentRecipeId = this.currentRecipe.id;
            packet.biomassDissolverRecipeProgressTicks = this.recipeProgressTicks;
        }
        Parafactory.NETWORK_CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunkAt(this.worldPosition)), packet);
    }



    public BiomassDissolverRecipe currentRecipe = null;
    public int recipeProgressTicks = 0;
    public int waitForRecipeTicks = 0;

    public int idleUpdateTick = 0;

    public void tick(Level level, BlockPos position, BlockState blockState) {
        if (level.isClientSide()) return;

        idleUpdateTick++;
        if (idleUpdateTick > 100) {
            // @cleanup(seanlb): This will take up a lot of network.
            //                   We are doing this only because we want players to update the biomass dissolver content when the first join the server.
            //                   If there is a clever way to do this, we will definitely remove this thing.
            this.idleUpdateTick = 0;
            this.syncData();
        }

        // 1. Waiting for valid recipe
        if (currentRecipe == null) {
            if (this.waitForRecipeTicks < 10) {
                this.waitForRecipeTicks++; return;
            }

            this.waitForRecipeTicks = 0;

            if (this.inventory.getItemStacks().get(0).isEmpty()) return;
            if (this.inventory.getItemStacks().subList(4, 13).stream().noneMatch(ItemStack::isEmpty)) return;

            var container = new BiomassDissolverRecipe.BiomassDissolverRecipeContainer();
            container.itemInput = this.inventory.getStackInSlot(0);
            container.additionalItemInputs.add(this.inventory.getStackInSlot(1));
            container.additionalItemInputs.add(this.inventory.getStackInSlot(2));
            container.additionalItemInputs.add(this.inventory.getStackInSlot(3));
            container.fluidInputs.addAll(this.fluidStorage.fluidStacks);

            var modelSlot = this.mobModelSlot.getStackInSlot(0);
            if (!modelSlot.isEmpty())
                container.dataModelMobId = DataModelItem.getStoredModel(modelSlot).getId();

            var matchedRecipes = level.getRecipeManager().getRecipesFor(BiomassDissolverRecipe.TYPE, container, level);
            if (matchedRecipes.isEmpty()) return;
            var recipe = matchedRecipes.get(0);
            for (var it : matchedRecipes) if (it.dataModelMobId != null) recipe = it;  // Prioritize recipes with model.


            var emptyOutputSlotCount = 0;
            for (var it : this.inventory.getItemStacks()) if (it.isEmpty()) emptyOutputSlotCount++;  // The input is not empty, so we don't need to care about it.
            if (emptyOutputSlotCount < recipe.chanceOutputs.size()) return;

            this.currentRecipe = recipe;
            this.inventory.getItemStacks().get(0).shrink(this.currentRecipe.itemInput.getCount());
            for (var it : this.currentRecipe.additionalItemInputs) {
                for (int i = 0; i < 3; i++) {
                    var currentAdditionalInputSlot = this.inventory.getStackInSlot(i + 1);
                    if (ItemStack.isSameItem(currentAdditionalInputSlot, it) && currentAdditionalInputSlot.getCount() >= it.getCount())
                        currentAdditionalInputSlot.shrink(it.getCount());
                }
            }
            // Draining may empty a tank immediately, and automation may refill it mid-cycle.
            for (int i = 0; i < recipe.fluidInputs.size(); i++) {
                var input = recipe.fluidInputs.get(i);
                int tank = fluidStorage.findTank(input);
                var drained = fluidStorage.drain(input, IFluidHandler.FluidAction.EXECUTE);
                if (!drained.isEmpty()) inputByTank[tank] = i + 1;
            }
            this.syncData();
            this.setChanged();
            return;
        }

        // 2. Recipe in progress
        if (this.currentRecipe.durationTicks > this.recipeProgressTicks) {
            if (this.energyStorage.machineUseEnergy(this.currentRecipe.energyPerTick)) this.recipeProgressTicks++;
            else this.recipeProgressTicks = Math.max(this.recipeProgressTicks - 1, 0);
            this.syncData();
            this.setChanged();
            return;
        }

        // 3. Recipe completed
        var outputItemStacks = new ArrayList<ItemStack>();
        for (var it : this.currentRecipe.chanceOutputs)
            if (level.random.nextDouble() < it.getA()) outputItemStacks.add(it.getB().copy());

        for (var it : outputItemStacks) {
            var remainingStackToInsert = it.copy();
            for (int i = 0; i < this.inventory.outputSize; i++) {
                remainingStackToInsert = this.inventory.insertItemWithoutIoRestriction(i + 4, remainingStackToInsert, false);
                if (remainingStackToInsert.isEmpty()) break;
            }
        }

        if (this.currentRecipe.dataModelMobId != null) {
            var modelSlot = this.mobModelSlot.getStackInSlot(0);
            if (!modelSlot.isEmpty())
                DataModelItem.setData(modelSlot, DataModelItem.getData(modelSlot) + 1);
        }

        this.recipeProgressTicks = 0;
        this.waitForRecipeTicks = 114514;  // This allows the machine to continuously run if there is already a valid recipe.
        this.currentRecipe = null;
        Arrays.fill(inputByTank, 0);
        this.syncData();
        this.setChanged();
    }
}