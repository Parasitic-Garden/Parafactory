package com.seanlb.parafactory.external;

import com.arsmeteorites.arsmeteorites.ArsMeteorites;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;

@JeiPlugin
public final class ArsMeteoriteJeiPlugin implements IModPlugin {
    public static final ResourceLocation ID = ResourceLocation.parse("parafactory:ars_meteorite_sync_wtf");
    public Runnable unsubscribe;

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        onRuntimeUnavailable();
        if (ModList.get().isLoaded(ArsMeteorites.MOD_ID)) {
            unsubscribe = ArsMeteoriteJeiIndex.bind(runtime.getRecipeManager());
        }
    }

    @Override
    public void onRuntimeUnavailable() {
        if (unsubscribe != null) unsubscribe.run();
        unsubscribe = null;
    }
}
