package com.seanlb.parafactory;

import com.mojang.logging.LogUtils;
import com.seanlb.parafactory.ability.ParafactoryPacket;
import com.seanlb.parafactory.blockentity.*;
import com.seanlb.parafactory.external.ArsMeteoriteRecipeSync;
import com.seanlb.parafactory.item.DebugProbeItem;
import com.seanlb.parafactory.item.ParasiteCommandWand;
import com.seanlb.parafactory.recipe.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.extensions.IForgeMenuType;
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
    public static final DeferredRegister<MenuType<?>>         MENUS              = DeferredRegister.create(Registries.MENU,                    MODID);
    public static final DeferredRegister<CreativeModeTab>     CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB,       MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER,       MODID);

    public static final RegistryObject<ParasiteTradingRecipe.ParasiteTradingRecipeSerializer> PARASITE_TRADING_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("parasite_trading", ParasiteTradingRecipe.ParasiteTradingRecipeSerializer::new);
    public static final RegistryObject<EntityConsumingRecipe.EntityConsumingRecipeSerializer> ENTITY_CONSUMING_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("entity_consuming", EntityConsumingRecipe.EntityConsumingRecipeSerializer::new);
    public static final RegistryObject<BeckonBlockConversionRecipe.BeckonBlockConversionRecipeSerializer> BECKON_BLOCK_CONVERSION_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("beckon_block_conversion", BeckonBlockConversionRecipe.BeckonBlockConversionRecipeSerializer::new);
    public static final RegistryObject<BiomassDissolverRecipe.BiomassDissolverRecipeSerializer> BIOMASS_DISSOLVER_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("biomass_dissolver", BiomassDissolverRecipe.BiomassDissolverRecipeSerializer::new);
    public static final RegistryObject<HotPlateRecipe.HotPlateRecipeSerializer> HOT_PLATE_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("hot_plate", HotPlateRecipe.HotPlateRecipeSerializer::new);
    public static final RegistryObject<DimensionalWormholeProjectorRecipe.DimensionalWormholeProjectorRecipeSerializer> DIMENSIONAL_WORMHOLE_PROJECTOR_RECIPE_SERIALIZER = RECIPE_SERIALIZERS.register("dimensional_wormhole_projector", DimensionalWormholeProjectorRecipe.DimensionalWormholeProjectorRecipeSerializer::new);

    /* -------- ITEMS -------- */
    public static final RegistryObject<Item> DEBUG_PROBE = ITEMS.register("debug_probe", () -> new DebugProbeItem(new Item.Properties()));
    public static final RegistryObject<Item> PARASITE_COMMAND_STICK = ITEMS.register("parasite_command_wand", () -> new ParasiteCommandWand(new Item.Properties()));
    /* -------- ITEMS -------- */

    /* -------- BLOCKS AND BLOCK ENTITIES -------- */
    public static final RegistryObject<Block> BIOMASS_DISSOLVER_BLOCK =
            Parafactory.BLOCKS.register("biomass_dissolver", () -> new BiomassDissolverBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).noOcclusion()));
    public static final RegistryObject<Item> BIOMASS_DISSOLVER_BLOCK_ITEM =
            Parafactory.ITEMS.register("biomass_dissolver", () -> new BlockItem(BIOMASS_DISSOLVER_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<BiomassDissolverBlockEntity>> BIOMASS_DISSOLVER_BLOCK_ENTITY =
            Parafactory.BLOCK_ENTITIES.register("biomass_dissolver", () -> BlockEntityType.Builder.of(BiomassDissolverBlockEntity::new, BIOMASS_DISSOLVER_BLOCK.get()).build(null));
    public static final RegistryObject<MenuType<BiomassDissolverMenu>> BIOMASS_DISSOLVER_MENU =
            Parafactory.MENUS.register("biomass_dissolver", () -> IForgeMenuType.create(BiomassDissolverMenu::new));

    public static final RegistryObject<Block> HOT_PLATE_BLOCK =
            Parafactory.BLOCKS.register("hot_plate", () -> new HotPlateBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));
    public static final RegistryObject<Item> HOT_PLATE_BLOCK_ITEM =
            Parafactory.ITEMS.register("hot_plate", () -> new BlockItem(HOT_PLATE_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<HotPlateBlockEntity>> HOT_PLATE_BLOCK_ENTITY =
            Parafactory.BLOCK_ENTITIES.register("hot_plate", () -> BlockEntityType.Builder.of(HotPlateBlockEntity::new, HOT_PLATE_BLOCK.get()).build(null));

    public static final RegistryObject<Block> DIMENSIONAL_WORMHOLE_PROJECTOR_BLOCK =
            Parafactory.BLOCKS.register("dimensional_wormhole_projector", () -> new DimensionalWormholeProjectorBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));
    public static final RegistryObject<Item> DIMENSIONAL_WORMHOLE_PROJECTOR_BLOCK_ITEM =
            Parafactory.ITEMS.register("dimensional_wormhole_projector", () -> new BlockItem(DIMENSIONAL_WORMHOLE_PROJECTOR_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<DimensionalWormholeProjectorBlockEntity>> DIMENSIONAL_WORMHOLE_PROJECTOR_BLOCK_ENTITY =
            Parafactory.BLOCK_ENTITIES.register("dimensional_wormhole_projector", () -> BlockEntityType.Builder.of(DimensionalWormholeProjectorBlockEntity::new, DIMENSIONAL_WORMHOLE_PROJECTOR_BLOCK.get()).build(null));
    public static final RegistryObject<MenuType<DimensionalWormholeProjectorMenu>> DIMENSIONAL_WORMHOLE_PROJECTOR_MENU =
            Parafactory.MENUS.register("dimensional_wormhole_projector", () -> IForgeMenuType.create(DimensionalWormholeProjectorMenu::new));
    /* -------- BLOCKS AND BLOCK ENTITIES -------- */

    public static final RegistryObject<CreativeModeTab> PARAFACTORY_TAB = CREATIVE_MODE_TABS.register("parafactory", () -> CreativeModeTab.builder()
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(DEBUG_PROBE.get()::getDefaultInstance)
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
        MENUS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);

        NETWORK_CHANNEL.registerMessage(0, ParafactoryPacket.class, ParafactoryPacket::toBytes, ParafactoryPacket::new, ParafactoryPacket::handle);

        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);



        // See the class for more info.
        ArsMeteoriteRecipeSync.register();
    }
}