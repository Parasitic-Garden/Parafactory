package com.seanlb.parafactory.mixin;


import com.seanlb.parafactory.recipe.BeckonBlockConversionRecipe;
import com.seanlb.parafactory.recipe.ResourceLocationContainer;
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

// We have to mixin into the block conversion manager because the devs literally made it impossible to override their own conversion data.
// I'm sorry, but modpack has to be made competently.
// Also, this is what people call "compatability".
@Mixin(value = BlockConversionManager.class, remap = false)
public abstract class MixinBlockConversionManager {
    @Inject(method = "loadConversionConfig", at = @At("HEAD"), cancellable = true)
    public void parafactory$loadConversionConfig(CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Inject(method = "convertBlockUsingConfig", at = @At("HEAD"), cancellable = true)
    public void parafactory$convertBlockUsingConfig(ServerLevel level, BlockPos pos, BlockState originalState, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        var originalBlock = originalState.getBlock();
        var blockId = ForgeRegistries.BLOCKS.getKey(originalBlock);
        if (blockId == null) { callbackInfoReturnable.setReturnValue(false); return; }

        var container = new ResourceLocationContainer();
        container.resourceLocation = blockId;
        var recipeOptional = level.getRecipeManager().getRecipeFor(BeckonBlockConversionRecipe.TYPE, container, level);
        if (recipeOptional.isEmpty()) { callbackInfoReturnable.setReturnValue(false); return; }

        var recipe = recipeOptional.get();
        var convertToBlock = ForgeRegistries.BLOCKS.getValue(recipe.outputBlockId);
        if (convertToBlock == null) { callbackInfoReturnable.setReturnValue(false); return; }

        var evolutionStage = EvolutionManager.getStageForDimension(level);
        if (evolutionStage < recipe.evolutionStageRequirement) { callbackInfoReturnable.setReturnValue(false); return; }

           BlockState newState = convertToBlock.defaultBlockState();
        newState = this.copyCommonBlockProperties(originalState, newState);
        level.setBlock(pos, newState, Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS);  // @gippity: this bitwise OR is reverse-engineered from the original value 3.
        callbackInfoReturnable.setReturnValue(true);
    }

    @Inject(method = "convertPlantsInRange", at = @At("HEAD"), cancellable = true)
    public void parafactory$convertPlantsInRange(ServerLevel level, BlockPos centerPos, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Inject(method = "convertPlantAtPosition", at = @At("HEAD"), cancellable = true)
    public void parafactory$convertPlantAtPosition(ServerLevel level, BlockPos pos, BlockState state, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Inject(method = "convertVineToInfested", at = @At("HEAD"), cancellable = true)
    public void parafactory$convertVineToInfested(Level level, BlockPos pos, BlockState vineState, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Inject(method = "scheduleLeavesConversion", at = @At("HEAD"), cancellable = true)
    public void scheduleLeavesConversion(ServerLevel level, BlockPos pos, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Inject(method = "processLeavesConversion", at = @At("HEAD"), cancellable = true)
    public void parafactory$processLeavesConversion(ServerLevel level, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Inject(method = "convertNearbyLeaves", at = @At("HEAD"), cancellable = true)
    public void parafactory$convertNearbyLeaves(ServerLevel level, BlockPos center, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Inject(method = "isConvertibleLeaves", at = @At("HEAD"), cancellable = true)
    public void parafactory$isConvertibleLeaves(BlockState state, CallbackInfoReturnable<Boolean> callbackInfoReturnable) { callbackInfoReturnable.setReturnValue(false); }

    @Inject(method = "removeFromQueue", at = @At("HEAD"), cancellable = true)
    public void parafactory$removeFromQueue(BlockPos pos, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Shadow private BlockState copyCommonBlockProperties(BlockState source, BlockState target) { throw new AssertionError(); }
}
