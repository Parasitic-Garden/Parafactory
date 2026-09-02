package com.seanlb.parafactory.mixin;

import com.seanlb.parafactory.Parafactory;
import com.telepathicgrunt.the_bumblezone.utils.UnsafeBulkSectionAccess;
import com.telepathicgrunt.the_bumblezone.worldgen.features.HoneycombCaves;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = HoneycombCaves.class, remap = false)
public abstract class MixinHoneycombCaves {
    @Inject(method = "carveAtBlock", at = @At("HEAD"), cancellable = true)
    private static void parafactory$carveAtBlock(WorldGenLevel world,
                                                 UnsafeBulkSectionAccess bulkSectionAccess,
                                                 ChunkGenerator generator,
                                                 RandomSource random,
                                                 BlockPos blockPos,
                                                 BlockPos.MutableBlockPos mutable,
                                                 BlockState blockState,
                                                 int posResult,
                                                 CallbackInfo callbackInfo) {
        var blockNamespace = ForgeRegistries.BLOCKS.getKey(blockState.getBlock());
        if (blockNamespace == null || blockNamespace.getNamespace().equals("ae2")) {
            Parafactory.LOGGER.warn("""
                    We have successfully prevented a game crash.
                    \t\t-> null pointer dereference encountered when The Bumblezone is trying to carveAtBlock [{}].
                    \t\t-> The Bumblezone wants to know the collision box of AE2 components before this.level() is ready, but AE2 components need this.level() to be non-null so it knows its size.""", blockNamespace);
            callbackInfo.cancel();  // We want to add AE2 components to the bumblezone, but for some reason this causes null pointer.
        }
    }
}
