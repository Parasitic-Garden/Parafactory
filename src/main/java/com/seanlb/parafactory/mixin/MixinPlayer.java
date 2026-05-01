package com.seanlb.parafactory.mixin;

import com.seanlb.parafactory.Parafactory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.tdddd.epca.impl.entity.IParasite;

@Mixin(Player.class)
public abstract class MixinPlayer extends LivingEntity implements IParasite {
    protected MixinPlayer(EntityType<? extends LivingEntity> p_20966_, Level p_20967_) {
        super(p_20966_, p_20967_);
        Parafactory.LOGGER.info("Successfully hijacked Player::new");
    }

    @Override
    public boolean canAttack(LivingEntity p_21171_) {
        if (p_21171_ instanceof IParasite) return false;
        return super.canAttack(p_21171_);
    }

    @Override
    public void onAttacked(LivingEntity attacker) {
        if (attacker == null) return;
        if (attacker instanceof IParasite) { Parafactory.LOGGER.warn("WTF? The player has been attacked by a parasite???"); return; }

        IParasite.super.onAttacked(attacker);
    }
}
