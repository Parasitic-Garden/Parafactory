package com.seanlb.parafactory.ability;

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

// We handle biomass on a per-player basis, and we don't want to tie the player's biomass storage cap to the evolution stage.
// This is because evolution stage is dimension-specific, which will cause very big trouble when the player hops between them.
//
// @todo: we might rename this to parasite player capability or whatever the fuck
public class BiomassCapability {
    public static final ResourceLocation ID = ResourceLocation.parse("parafactory:capability_biomass");
    public static final Capability<BiomassCapability> TYPE = CapabilityManager.get(new CapabilityToken<BiomassCapability>() {});

    public int biomass = 0;
    public int maxBiomass = 64;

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
            tag.putInt("parafactory_max_biomass", capability.maxBiomass);
            return tag;
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            this.capability.biomass = nbt.getInt("parafactory_biomass");
            this.capability.maxBiomass = nbt.getInt("parafactory_max_biomass");
        }
    }
}