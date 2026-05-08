package com.seanlb.parafactory.mixin;

import com.seanlb.parafactory.Parafactory;
import com.seanlb.parafactory.ability.ParasiteAbilityCapability;
import com.seanlb.parafactory.ability.ParafactoryPacket;
import com.seanlb.parafactory.mixininterface.IParasitePlayerFoodData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// @note: FoodData seems to be only used in Player, so it should be fine to directly mixin into this class without breaking anything.
// If other mods uses this, then they will always eat things lol.
//
// This mixin exists because it's impossible to access Player instance from FoodData. Thank you OOP.
//
// This has a very subtle problem, where player can still eat things even if they are full on biomass.
// There is nothing I can do about it because again, you cannot access Player from here, which contains the biomass capability we need.
//
// Also look at MixinPlayer::parafactory$tick.
@Mixin(FoodData.class)
public abstract class MixinFoodData implements IParasitePlayerFoodData {
    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite
    public void tick(Player player) {
        var level = player.level();
        if (level.isClientSide()) return;  // @changed: we might want to early out for client side.
        assert player instanceof ServerPlayer;

        this.foodLevel = 19;  // lol why did we lose this line
        this.lastFoodLevel = this.foodLevel;
        // @changed: we don't even need to do exhaustion.

        boolean flag = level.getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION);
        if (flag && player.isHurt()) {  // @changed: condition has been simplified
            this.tickTimer++;
            if (this.tickTimer < 40) return;  /* @changed: 1 hp when biomass is available every 2 seconds. */

            var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();
            if (capabilityOptional.isEmpty()) return;
            var capability = capabilityOptional.get();

            if (capability.biomass < 5) return;

            player.heal(1.0F);
            capability.biomass -= 5;

            var packet = new ParafactoryPacket();
            packet.type = ParafactoryPacket.ParafactoryPacketType.ServerToClient_UpdateBiomass;
            packet.biomass = capability.biomass;
            Parafactory.NETWORK_CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer)player), packet);
        }
        this.tickTimer = 0;
    }

    @Inject(method = "eat(IF)V", at = @At("HEAD"), cancellable = true)
    public void parafactory$eat(int nutrition, float saturationModifier, CallbackInfo callbackInfo) {
        this.parafactory$addBiomassGain(this.parafactory$getBiomassGain() + (int)(nutrition + nutrition * saturationModifier * 2));
        callbackInfo.cancel();
    }

    @Shadow private int foodLevel;
    @Shadow private int lastFoodLevel;
    @Shadow private int tickTimer;

    // This is only because Java doesn't support public field interfaces (which, as a result, bloats code)
    @Unique
    private int parafactory$biomassGain = 0;
    @Override
    public int parafactory$getBiomassGain() {
        return parafactory$biomassGain;
    }
    @Override public void parafactory$setBiomassGain(int biomassGain) { this.parafactory$biomassGain = biomassGain; }
    @Override public void parafactory$addBiomassGain(int biomassGain) { this.parafactory$biomassGain += biomassGain; }
}
