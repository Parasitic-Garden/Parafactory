package com.seanlb.parafactory.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tdddd.epca.impl.overworld.registry.ModEntities;

import java.util.Objects;
import java.util.function.Supplier;

@Mixin(value = ModEntities.class, remap = false)
public abstract class MixinModEntities {
    @Shadow
    public static <T extends LivingEntity> RegistryObject<EntityType<T>> registerMobWithCustomModel(String name, String modelBase, String texBase, String animBase, float width, float height, EntityType.EntityFactory<T> factory, MobCategory category, int trackingRange, Supplier<AttributeSupplier> attributes) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @Inject(method = "registerMobAttributes", at=@At("HEAD"), cancellable = true)
    private static <T extends LivingEntity> void parafactory$registerMobAttributes(String name,
                                                                                   float width,
                                                                                   float height,
                                                                                   EntityType.EntityFactory<T> factory,
                                                                                   MobCategory category,
                                                                                   int trackingRange,
                                                                                   Supplier<AttributeSupplier> attributes,
                                                                                   CallbackInfoReturnable<RegistryObject<EntityType<T>>> callbackInfoReturnable) {
        if (Objects.equals(name, "infested_player"))
            callbackInfoReturnable.setReturnValue(registerMobWithCustomModel("infested_player", "infested_zombie", "infested_zombie", "infested_zombie", width, height, factory, category, trackingRange, attributes));
    }
}
