package com.seanlb.parafactory.blockentity;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.RegistryObject;

public class ParafactoryBlockEntities {
    public static final RegistryObject<Block> BIOMASS_DISSOLVER_BLOCK =
            Parafactory.BLOCKS.register("biomass_dissolver", () -> new BiomassDissolverBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)));

    public static final RegistryObject<BlockEntityType<BiomassDissolverBlockEntity>> BIOMASS_DISSOLVER_BLOCK_ENTITY =
            Parafactory.BLOCK_ENTITIES.register("biomass_dissolver_block_entity", () -> BlockEntityType.Builder.of(BiomassDissolverBlockEntity::new, BIOMASS_DISSOLVER_BLOCK.get()).build(null));
}
