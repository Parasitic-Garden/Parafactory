package com.seanlb.parafactory.biomass;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BiomassCapability {
    public static final ResourceLocation ID = ResourceLocation.parse("parafactory:capability_biomass");
    public static final Capability<BiomassCapability> TYPE = CapabilityManager.get(new CapabilityToken<BiomassCapability>() {});

    public int biomass = 0;

    public static class BiomassCapabilityProvider implements ICapabilitySerializable<CompoundTag> {
        public final BiomassCapability capability = new BiomassCapability();
        public final LazyOptional<BiomassCapability> optional = LazyOptional.of(() -> this.capability);

        public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            if (cap == BiomassCapability.TYPE) return this.optional.cast();
            return LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT() {
            var tag = new CompoundTag();
            tag.putInt("parafactory_biomass", capability.biomass);
            return tag;
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            this.capability.biomass = nbt.getInt("parafactory_biomass");
        }
    }
}