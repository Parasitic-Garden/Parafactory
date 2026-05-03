package com.seanlb.parafactory.ability;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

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
    public Map<ResourceLocation, Float> damageAdaption = new HashMap<ResourceLocation, Float>();
    public int adaptionPoints = 4;  // @todo: gate this ability in some way.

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

            var adaptionTag = new CompoundTag();
            for (var it : capability.damageAdaption.entrySet()) adaptionTag.putFloat(it.getKey().toString(), it.getValue());
            tag.put("parafactory_adaption", adaptionTag);

            tag.putInt("parafactory_adaption_points", capability.maxBiomass);

            return tag;
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            this.capability.biomass = nbt.getInt("parafactory_biomass");
            this.capability.maxBiomass = nbt.getInt("parafactory_max_biomass");

            var adaptionTag = nbt.getCompound("parafactory_adaption");
            for (var it : adaptionTag.getAllKeys()) {
                this.capability.damageAdaption.put(ResourceLocation.parse(it), adaptionTag.getFloat(it));
            }

            this.capability.adaptionPoints = nbt.getInt("parafactory_adaption_points");
        }
    }
}