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

// This is the only capability in the mod.
// It handles everything necessary to store player abilities as a parasite.
//
// We handle biomass on a per-player basis, and we don't want to tie the player's biomass storage cap to the evolution stage.
// This is because evolution stage is dimension-specific, which will cause very big trouble when the player hops between them.
public class ParasiteAbilityCapability {
    public static final ResourceLocation ID = ResourceLocation.parse("parafactory:capability");
    public static final Capability<ParasiteAbilityCapability> TYPE = CapabilityManager.get(new CapabilityToken<ParasiteAbilityCapability>() {});

    public int biomass = 0;
    public int maxBiomass = 64;  // @todo: how to adjust max biomass? A command or consumable items?

    public static class ParasiteAbilityCapabilityProvider implements ICapabilitySerializable<CompoundTag> {
        public final ParasiteAbilityCapability capability = new ParasiteAbilityCapability();
        public final LazyOptional<ParasiteAbilityCapability> optional = LazyOptional.of(() -> this.capability);

        public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            if (cap == ParasiteAbilityCapability.TYPE) return this.optional.cast();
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