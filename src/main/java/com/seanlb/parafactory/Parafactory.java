package com.seanlb.parafactory;

import com.mojang.logging.LogUtils;
import com.seanlb.parafactory.ability.ParafactoryPacket;
import com.seanlb.parafactory.blockentity.ParafactoryBlockEntities;
import com.seanlb.parafactory.item.ParafactoryItems;
import com.seanlb.parafactory.recipe.BeckonBlockConversionRecipe;
import com.seanlb.parafactory.recipe.EntityConsumingRecipe;
import com.seanlb.parafactory.recipe.ParasiteTradingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(Parafactory.MODID)
public class Parafactory
{
    public static final String MODID = "parafactory";

    public static final Logger LOGGER = LogUtils.getLogger();
    public static final DeferredRegister<Item>                ITEMS              = DeferredRegister.create(ForgeRegistries.ITEMS,              MODID);
    public static final DeferredRegister<Block>               BLOCKS             = DeferredRegister.create(Registries.BLOCK,                   MODID);
    public static final DeferredRegister<BlockEntityType<?>>  BLOCK_ENTITIES     = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);
    public static final DeferredRegister<CreativeModeTab>     CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB,       MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER,       MODID);

    public static final RegistryObject<ParasiteTradingRecipe.ParasiteTradingRecipeSerializer> PARASITE_TRADING_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("parasite_trading", ParasiteTradingRecipe.ParasiteTradingRecipeSerializer::new);
    public static final RegistryObject<EntityConsumingRecipe.EntityConsumingRecipeSerializer> ENTITY_CONSUMING_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("entity_consuming", EntityConsumingRecipe.EntityConsumingRecipeSerializer::new);
    public static final RegistryObject<BeckonBlockConversionRecipe.BeckonBlockConversionRecipeSerializer> BECKON_BLOCK_CONVERSION_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("beckon_block_conversion", BeckonBlockConversionRecipe.BeckonBlockConversionRecipeSerializer::new);

    public static final RegistryObject<CreativeModeTab> PARAFACTORY_TAB = CREATIVE_MODE_TABS.register("parafactory", () -> CreativeModeTab.builder()
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(ParafactoryItems.DEBUG_PROBE.get()::getDefaultInstance)
            .displayItems((parameters, output) -> {
                for (var it : ITEMS.getEntries()) output.accept(it.get());
            })
            .title(Component.literal("Parafactory"))
            .build());

    public static final SimpleChannel NETWORK_CHANNEL = NetworkRegistry.newSimpleChannel(ResourceLocation.parse("parafactory:networking"), () -> "1", "1"::equals, "1"::equals);

    public Parafactory(FMLJavaModLoadingContext context)
    {
        IEventBus modEventBus = context.getModEventBus();
        ITEMS.register(modEventBus);
        BLOCKS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);

        NETWORK_CHANNEL.registerMessage(0, ParafactoryPacket.class, ParafactoryPacket::toBytes, ParafactoryPacket::new, ParafactoryPacket::handle);

        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}