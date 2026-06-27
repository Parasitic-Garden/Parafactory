package com.seanlb.parafactory.mixin;


import com.seanlb.parafactory.recipe.BeckonBlockConversionRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tdddd.epca.impl.blocks.BlockConversionManager;
import org.tdddd.epca.impl.data.EvolutionManager;

import java.util.Map;

// We have to mixin into the block conversion manager because the devs literally made it impossible to override their own conversion data.
// I'm sorry, but modpack has to be made competently.
// Also, this is what people call "compatability".
//
// @update(0.3.5d): The developers of epca decided that they should use a singleton variable to handle all the conversions.
// This does not affect our things, though, because we are overriding everything anyway.
// This class has officially become funny because it is object-oriented and functional at the same time.
// (For those who don't know what that means, you don't; you simply can know that this is not good. The code is twice as long while the functionality is approximately the same.)
@Mixin(value = BlockConversionManager.class, remap = false)
public abstract class MixinBlockConversionManager {
    @Inject(method = "loadStageIConfig", at = @At("HEAD"), cancellable = true)
    public void parafactory$loadStageIConfig(CallbackInfo callbackInfo) { callbackInfo.cancel(); }
    @Inject(method = "loadStageIIConfig", at = @At("HEAD"), cancellable = true)
    public void parafactory$loadStageIIConfig(CallbackInfo callbackInfo) { callbackInfo.cancel(); }
    @Inject(method = "loadGeneralConfig", at = @At("HEAD"), cancellable = true)
    public void parafactory$loadGeneralConfig(CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    // @changed: removed the original rules and completely override to the recipe implementation.
    @Inject(method = "convertBlockUsingMap", at = @At("HEAD"), cancellable = true)
    public void parafactory$convertBlockUsingMap(ServerLevel level, BlockPos pos, BlockState state, Map<String, String> map, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        var originalBlock = state.getBlock();
        var blockId = ForgeRegistries.BLOCKS.getKey(originalBlock);
        if (blockId == null) { callbackInfoReturnable.setReturnValue(false); return; }

        var container = new BeckonBlockConversionRecipe.BeckonBlockConversionRecipeContainer();
        container.resourceLocation = blockId;
        var recipeOptional = level.getRecipeManager().getRecipeFor(BeckonBlockConversionRecipe.TYPE, container, level);
        if (recipeOptional.isEmpty()) { callbackInfoReturnable.setReturnValue(false); return; }

        var recipe = recipeOptional.get();
        var convertToBlock = ForgeRegistries.BLOCKS.getValue(recipe.outputBlockId);
        if (convertToBlock == null) { callbackInfoReturnable.setReturnValue(false); return; }

        var evolutionStage = EvolutionManager.getStageForDimension(level);
        if (evolutionStage < recipe.evolutionStageRequirement) { callbackInfoReturnable.setReturnValue(false); return; }

        BlockState newState = convertToBlock.defaultBlockState();
        newState = this.copyCommonBlockProperties(state, newState);
        level.setBlock(pos, newState, Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS);  // @gippity: this bitwise OR is reverse-engineered from the original value 3.
        callbackInfoReturnable.setReturnValue(true);
    }

//    @Inject(method = "convertPlantsInRange", at = @At("HEAD"), cancellable = true)
//    public void parafactory$convertPlantsInRange(ServerLevel level, BlockPos centerPos, int radius, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

//    @Inject(method = "convertPlantAtPosition", at = @At("HEAD"), cancellable = true)
//    public void parafactory$convertPlantAtPosition(ServerLevel level, BlockPos pos, BlockState state, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

//    @Inject(method = "convertVineToInfested", at = @At("HEAD"), cancellable = true)
//    public void parafactory$convertVineToInfested(Level level, BlockPos pos, BlockState vineState, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Inject(method = "scheduleLeavesConversion", at = @At("HEAD"), cancellable = true)
    public void scheduleLeavesConversion(ServerLevel level, BlockPos pos, int interval, int radius, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    // @update(0.3.5d): the leaves conversion is now a queue??? But I could not find where the queue is actually used.
//    @Inject(method = "processLeavesConversion", at = @At("HEAD"), cancellable = true)
//    public void parafactory$processLeavesConversion(ServerLevel level, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Inject(method = "convertNearbyLeaves", at = @At("HEAD"), cancellable = true)
    public void parafactory$convertNearbyLeaves(ServerLevel level, BlockPos center, int radius, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Inject(method = "isConvertibleLeaves", at = @At("HEAD"), cancellable = true)
    public void parafactory$isConvertibleLeaves(BlockState state, CallbackInfoReturnable<Boolean> callbackInfoReturnable) { callbackInfoReturnable.setReturnValue(false); }

    @Inject(method = "removeFromQueue", at = @At("HEAD"), cancellable = true)
    public void parafactory$removeFromQueue(BlockPos pos, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Shadow private BlockState copyCommonBlockProperties(BlockState source, BlockState target) { throw new AssertionError(); }
}
