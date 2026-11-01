package com.seanlb.parafactory.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.zeith.hammerlib.net.Network;
import org.zeith.hammerlib.tiles.tooltip.EnumNumberFormat;
import org.zeith.hammerlib.tiles.tooltip.ITooltipConsumer;
import org.zeith.hammerlib.tiles.tooltip.ProgressBar;
import org.zeith.solarflux.block.SolarPanelTile;
import org.zeith.solarflux.net.PacketRequestSolarIntensity;

@Mixin(value = SolarPanelTile.class, remap = false)
public abstract class MixinSolarPanelTile {
    @Inject(method = "addTooltip", at = @At("HEAD"), cancellable = true)
    public void addTooltip(ITooltipConsumer consumer, Player player, CallbackInfo callbackInfo) {
        if (this.level().isClientSide() && (this.refreshTimer <= 0 || this.sunIntensity == 1.0E-30F)) {
            this.refreshTimer = 5;
            Network.sendToServer(new PacketRequestSolarIntensity(this.pos(), 0.0F));
            if (this.sunIntensity == 1.0E-30F) {
                return;
            }
        }

        consumer.addLine(Component.literal(Component.translatable("info.solarflux.sun.intensity", this.sunIntensity).getString().replaceFirst("%,d%%", "")).append(this.sunIntensity * 100 + "%"));  // @changed
        ProgressBar bar = (new ProgressBar(100L)).withStyle(ProgressBar.ProgressBarStyle.FORGE_ENERGY_STYLE).setProgress((long)Math.round(100.0F * this.sunIntensity)).withNumberFormat(EnumNumberFormat.FULL);
        bar.filledMainColor = -1984453;
        bar.filledAlternateColor = -7975160;
        bar.suffix = "%";
        consumer.addBar(bar);

        callbackInfo.cancel();
    }

    @Shadow public abstract Level level();
    @Shadow protected int refreshTimer;
    @Shadow public float sunIntensity;
    @Shadow public abstract BlockPos pos();
}
