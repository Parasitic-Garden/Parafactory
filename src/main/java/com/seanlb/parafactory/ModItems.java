package com.seanlb.parafactory;

import com.seanlb.parafactory.item.DebugProbeItem;
import com.seanlb.parafactory.item.ParasiteCommandStick;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Parafactory.MODID);
    public static final RegistryObject<Item> DEBUG_PROBE = ITEMS.register("debug_probe", () -> new DebugProbeItem(new Item.Properties()));
    public static final RegistryObject<Item> PARASITE_COMMAND_STICK = ITEMS.register("parasite_command_stick", () -> new ParasiteCommandStick(new Item.Properties()));
}
