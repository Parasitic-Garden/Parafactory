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
    public static final Capability<ParasiteAbilityCapability> TYPE = CapabilityManager.get(new CapabilityToken<>() {});

    public static final int MAX_ADAPTION_POINTS_PER_DAMAGE_TYPE = 12;

    // Remember to update PlayerEventHandler::onClone.
    public int biomass = 0;
    public int maxBiomass = 64;
    public Map<ResourceLocation, Integer> damageAdaption = new HashMap<>();  // The value is how many adaption points assigned.
    public int adaptionPoints = 0;
    public int maxHivemindTargetRange = 16;
    public boolean attractParasitesToggle = false;

    public static float getAdaptionProbabilityFromPoints(int points) {
        return switch (points) {
            case 0 -> 0F;
            case 1 -> 0.1F;
            case 2 -> 0.2F;
            case 3 -> 0.3F;
            case 4 -> 0.4F;
            case 5 -> 0.5F;
            case 6 -> 0.6F;
            case 7 -> 0.7F;
            case 8 -> 0.8F;
            case 9 -> 0.9F;
            case 10 -> 0.95F;
            case 11 -> 0.98F;
            case 12 -> 1F;
            default -> 0;
        };
    }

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
            for (var it : capability.damageAdaption.entrySet()) adaptionTag.putInt(it.getKey().toString(), it.getValue());
            tag.put("parafactory_adaption", adaptionTag);

            tag.putInt("parafactory_adaption_points", capability.adaptionPoints);
            tag.putInt("parafactory_max_hivemind_target_range", capability.maxHivemindTargetRange);
            tag.putBoolean("parafactory_attract_parasites_toggle", capability.attractParasitesToggle);

            return tag;
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            this.capability.biomass = nbt.getInt("parafactory_biomass");
            this.capability.maxBiomass = nbt.getInt("parafactory_max_biomass");

            var adaptionTag = nbt.getCompound("parafactory_adaption");
            for (var it : adaptionTag.getAllKeys()) {
                this.capability.damageAdaption.put(ResourceLocation.parse(it), adaptionTag.getInt(it));
            }

            this.capability.adaptionPoints = nbt.getInt("parafactory_adaption_points");
            this.capability.maxHivemindTargetRange = nbt.getInt("parafactory_max_hivemind_target_range");
            this.capability.attractParasitesToggle = nbt.getBoolean("parafactory_attract_parasites_toggle");
        }
    }
}