package com.seanlb.parafactory.interop;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.tdddd.epca.impl.overworld.registry.entities.entity.link.StageIBeckon;
import org.tdddd.epca.impl.overworld.registry.entities.entity.link.StageIIBeckon;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;

@WailaPlugin
public class ParafactoryJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerEntityDataProvider(BeckonConfigurationComponentProvider.INSTANCE, StageIBeckon.class);
        registration.registerEntityDataProvider(BeckonConfigurationComponentProvider.INSTANCE, StageIIBeckon.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(BeckonConfigurationComponentProvider.INSTANCE, StageIBeckon.class);
        registration.registerEntityComponent(BeckonConfigurationComponentProvider.INSTANCE, StageIIBeckon.class);
    }


    public enum BeckonConfigurationComponentProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip iTooltip, EntityAccessor entityAccessor, IPluginConfig iPluginConfig) {
            var entity = entityAccessor.getEntity();
            if (!(entity instanceof StageIBeckon || entity instanceof StageIIBeckon)) return;

            if (entityAccessor.getServerData().contains("beckon"))
                iTooltip.add(Component.translatable("message.parafactory.interop.beckon_configuration_" + entityAccessor.getServerData().getInt("beckon")));
        }

        @Override
        public ResourceLocation getUid() {
            return ResourceLocation.parse("parafactory:beckon_configuration");
        }

        @Override
        public void appendServerData(CompoundTag compoundTag, EntityAccessor entityAccessor) {
            var entity = entityAccessor.getEntity();
            if (!(entity instanceof StageIBeckon || entity instanceof StageIIBeckon)) return;

            var configurationData = entity.getPersistentData().contains("parafactory_beckon_configuration") ? entity.getPersistentData().getInt("parafactory_beckon_configuration") : 0;
            compoundTag.putInt("beckon", configurationData);
        }
    }
}
