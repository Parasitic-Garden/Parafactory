package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.ability.ParafactoryPacket;
import com.seanlb.parafactory.recipe.HotPlateRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class HotPlateBlockEntity extends BlockEntity implements ISynchronizedParafactoryBlockEntity {
    public HotPlateBlockEntity(BlockPos blockPosition, BlockState blockState) { super(Parafactory.HOT_PLATE_BLOCK_ENTITY.get(), blockPosition, blockState); }

    public final ParafactoryEnergyStorage energyStorage = new ParafactoryEnergyStorage(this, 100_000_000, 1_000_000);
    public final LazyOptional<IEnergyStorage> energyCapability = LazyOptional.of(() -> this.energyStorage);

    public final ParafactoryFluidStorage fluidStorage = new ParafactoryFluidStorage(this, 4000);
    public final LazyOptional<IFluidHandler> fluidCapability = LazyOptional.of(() -> this.fluidStorage);

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, final @Nullable Direction side) {
        if (capability == ForgeCapabilities.ENERGY) return this.energyCapability.cast();
        if (capability == ForgeCapabilities.FLUID_HANDLER) return this.fluidCapability.cast();

        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        this.energyCapability.invalidate();
        this.fluidCapability.invalidate();
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);

        tag.put("parafactory_energy", this.energyStorage.serializeNBT());
        tag.put("parafactory_fluid", this.fluidStorage.serializeNBT());
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);

        this.energyStorage.deserializeNBT(tag.get("parafactory_energy"));
        this.fluidStorage.deserializeNBT(tag.getList("parafactory_fluid", Tag.TAG_COMPOUND));
    }

    @Override
    public void syncData() {
        var level = this.getLevel();
        if (level == null || level.isClientSide()) return;

        var packet = new ParafactoryPacket();
        packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_SynchronizeBlockEntityData_HotPlate;
        packet.hotPlatePosition = this.worldPosition;
        packet.hotPlateFluidStorage = this.fluidStorage.getFluidInTank(0);
        packet.hotPlateStoredEnergy = this.energyStorage.getEnergyStored();
        Parafactory.NETWORK_CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunkAt(this.worldPosition)), packet);
    }



    public int idleUpdateTick = 0;
    public int waitForRecipeTicks = 0;

    public void tick(Level level, BlockPos position, BlockState blockState) {
        if (level.isClientSide()) return;

        idleUpdateTick++;
        if (idleUpdateTick > 100) {
            // @copypasta: from BiomassDissolverBlockEntity. See comments there.
            this.idleUpdateTick = 0;
            this.syncData();
        }

        if (this.waitForRecipeTicks < 20) {
            this.waitForRecipeTicks++; return;
        }

        this.waitForRecipeTicks = 0;

        if (this.energyStorage.getEnergyStored() < this.energyStorage.getMaxEnergyStored()) return;

        var container = new HotPlateRecipe.HotPlateRecipeContainer();
        container.fluid = this.fluidStorage.fluidStacks.get(0);
        var entityCandidates = level.getEntities((Entity) null, new AABB(position.above(2 + 3)).inflate(1, 3, 1), entity -> true);
        container.entities.addAll(entityCandidates);
        container.blockResourceLocation = ForgeRegistries.BLOCKS.getKey(level.getBlockState(position.above()).getBlock());

        var matchedRecipes = level.getRecipeManager().getRecipesFor(HotPlateRecipe.TYPE, container, level);
        if (matchedRecipes.isEmpty()) return;
        var recipe = matchedRecipes.get(0);
        var block = ForgeRegistries.BLOCKS.getValue(recipe.outputBlockId); if (block == null) return;

        for (var it : entityCandidates) {
            if (it.getType().equals(recipe.entity)) {
                it.remove(Entity.RemovalReason.DISCARDED); break;
            }
        }

        this.energyStorage.setEnergy(0);
        this.fluidStorage.drain(recipe.fluid, IFluidHandler.FluidAction.EXECUTE);
        level.setBlock(position.above(), block.defaultBlockState(), Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS);  // @gippity: this bitwise OR is reverse-engineered from the original value 3.
        level.playSound(null, position, SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.BLOCKS);
        this.syncData();
        this.setChanged();
    }
}
