package com.seanlb.parafactory.mixin;

import com.seanlb.parafactory.mixininterface.IParafactoryEvolutionManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.tdddd.epca.impl.overworld.data.EvolutionDataStorage;
import org.tdddd.epca.impl.overworld.data.EvolutionManager;

// To completely disable the vanilla evolution mechanics, we have quite a bit of workaround.
// (a) the stage is universal across all dimensions. This is accomplished by returning the data for overworld regardless of the parameter.
// (b) the points and the stage have been completely overwritten with custom values. For validation (and meme), >> point = stage * 114514 <<
//
// IMPORTANT: calling epca setters will not work correctly. If you want to set the stage, use this::setParafactoryStage.
@Mixin(value = EvolutionManager.class, remap = false)
public abstract class MixinEvolutionManager implements IParafactoryEvolutionManager {
    @Unique public int parafactory$parafactoryStage = 0;
    public void parafactory$setParafactoryStage(int stage) {
        this.parafactory$parafactoryStage = stage;
        var points = stage * 114514;  // :meme:
        this.evolutionPoints = points;
        this.dataStorage.setPointsForDimension(this.level.dimension(), points);
    }
    public int parafactory$getParafactoryStage() { return this.parafactory$parafactoryStage; }



    @Inject(method = "<init>", at = @At("RETURN"))
    public void parafactory$EvolutionManager(ServerLevel level, int initialPoints, CallbackInfo callbackInfo) {
        assert this.evolutionPoints % 114514 == 0;
        this.parafactory$parafactoryStage = this.evolutionPoints / 114514;
        this.lastStage = this.parafactory$parafactoryStage;  // Don't know whether this is necessary because we have already hijacked the "getter".
    }

    @Inject(method = "getPoints", at = @At("HEAD"), cancellable = true)
    public void parafactory$getPoints(CallbackInfoReturnable<Integer> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue(0);  // This is not used to provide critical functionality, and we can just leave it as 0.
    }

    @Inject(method = "getStage", at = @At("HEAD"), cancellable = true)
    public void parafactory$getStage(CallbackInfoReturnable<Integer> callbackInfoReturnable) {  // This is synonymous with this::getParafactoryStage.
        callbackInfoReturnable.setReturnValue(this.parafactory$parafactoryStage);
    }

    @Inject(method = "addPoints", at = @At("HEAD"), cancellable = true)
    public void parafactory$addPoints(int amount, CallbackInfo callbackInfo) { callbackInfo.cancel(); }
    // @update(0.3.5d): This function is now gone.
//    @Inject(method = "addPointsByParasite", at = @At("HEAD"), cancellable = true)
//    public void parafactory$addPointsByParasite(int amount, CallbackInfo callbackInfo) { callbackInfo.cancel(); }
    @Inject(method = "setPoints", at = @At("HEAD"), cancellable = true)
    public void parafactory$setPoints(int points, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Inject(method = "checkForStageChange", at = @At("HEAD"), cancellable = true)
    public void parafactory$checkForStageChange(int oldStage, CallbackInfo callbackInfo) { callbackInfo.cancel(); }

    @Inject(method = "calculateStage", at = @At("HEAD"), cancellable = true)
    public void parafactory$calculateStage(CallbackInfoReturnable<Integer> callbackInfoReturnable) { callbackInfoReturnable.setReturnValue(this.parafactory$parafactoryStage); }

    /**
     * @author seanlb
     * @reason in java, you need to call 275 functions to actually do the thing.
     */
    @Overwrite
    public static EvolutionManager forDimension(ServerLevel level) { return forOverworld(level); }
    /**
     * @author seanlb
     * @reason in java, you need to call 275 functions to actually do the thing.
     */
    @Overwrite
    public static int getStageForDimension(Level level) { if (level instanceof ServerLevel serverLevel) return forOverworld(serverLevel).getStage(); else return 0; }
    /**
     * @author seanlb
     * @reason in java, you need to call 275 functions to actually do the thing.
     */
    @Overwrite
    public static int getPointsForDimension(Level level) { if (level instanceof ServerLevel serverLevel) return forOverworld(serverLevel).getPoints(); else return 0; }

    @Inject(method = "getAttractionRadius", at = @At("HEAD"), cancellable = true)
    public void parafactory$getAttractionRadius(CallbackInfoReturnable<Integer> callbackInfoReturnable) {
        int stage = this.getStage();
        var radius = 0;
        switch (stage) {  // @changed: nerfed the radius so perf might be better? Also we don't want to fight for priority with players.
            case 6 : { radius = 8; break; }
            case 7 : { radius = 12; break; }
            case 8 : { radius = 16; break; }
            case 9 : { radius = 20; break; }
            case 10 : { radius = 24; break; }
            default : { }
        };
        callbackInfoReturnable.setReturnValue(radius);
    }

    @Inject(method = "getParasiteDamageMultiplier", at = @At("HEAD"), cancellable = true)
    public void parafactory$getParasiteDamageMultiplier(CallbackInfoReturnable<Double> callbackInfoReturnable) {  // @balance
        int stage = this.getStage();
        switch (stage) {
            case 5: { callbackInfoReturnable.setReturnValue(2.0); return; }
            case 6: { callbackInfoReturnable.setReturnValue(3.0); return; }
            case 7: { callbackInfoReturnable.setReturnValue(4.0); return; }
            case 8: { callbackInfoReturnable.setReturnValue(5.0); return; }
            case 9, 10: { callbackInfoReturnable.setReturnValue(5.0); return; }  // @warn: stage 9 and 10 are not in the modpack.
            default: { callbackInfoReturnable.setReturnValue(1.0); return; }
        }
    }

    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite
    public static EvolutionManager forOverworld(ServerLevel level) {
        return new EvolutionManager(level.getServer().overworld(), 0);
    }

    @Shadow public int getStage() { throw new AssertionError(); }
    @Shadow @Final private EvolutionDataStorage dataStorage;
    @Shadow @Final private ServerLevel level;
    @Shadow private int evolutionPoints;
    @Shadow private int lastStage;
}