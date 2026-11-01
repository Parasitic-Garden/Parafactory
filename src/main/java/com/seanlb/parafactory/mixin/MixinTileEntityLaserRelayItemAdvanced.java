package com.seanlb.parafactory.mixin;

import de.ellpeck.actuallyadditions.mod.tile.FilterSettings;
import de.ellpeck.actuallyadditions.mod.tile.TileEntityLaserRelayItemAdvanced;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileEntityLaserRelayItemAdvanced.class, remap = false)
public abstract class MixinTileEntityLaserRelayItemAdvanced {
    // @hack: In the code responsible for synchronizing the buttons, the client->server packet encode left buttons as 0-3, right buttons as 4-7, and smart buttons as 2-3
    //        However, the serverside handler code is 0-4, 0-4, 2-3. This is very bad, and we have a very dirty way to fix it.
    //        We will now set left four buttons to be 10-13, right four buttons to be 20-23. The smart buttons remain unchanged.
    @Inject(method = "onButtonPressed", at = @At("HEAD"), cancellable = true)
    public void onButtonPressed(int buttonID, Player player, CallbackInfo callbackInfo) {
        this.leftFilter.onButtonPressed(buttonID - 10);   // @changed
        this.rightFilter.onButtonPressed(buttonID - 20);  // @changed
        if (buttonID == 2) {
            this.addWhitelistSmart(false);
        } else if (buttonID == 3) {
            this.addWhitelistSmart(true);
        }

        callbackInfo.cancel();
    }

    @Shadow public FilterSettings leftFilter;
    @Shadow public FilterSettings rightFilter;
    @Shadow protected abstract void addWhitelistSmart(boolean output);
}
