package com.seanlb.parafactory.mixin;

import io.github.chakyl.splendidslimes.entity.SlimeEntityBase;
import io.github.chakyl.splendidslimes.entity.SplendidSlime;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SplendidSlime.class, remap = false)
public abstract class MixinSplendidSlime extends SlimeEntityBase {

    public MixinSplendidSlime(EntityType<? extends Slime> entityType, Level level) { super(entityType, level); throw new AssertionError(); }

    @Inject(method = "tick", at = @At("HEAD"), remap = true)  // Intentional remap = true. See MixinCothEffect.
    public void parafactory$tick(CallbackInfo callbackInfo) {
        if (!this.level().isClientSide() && this.tickCount % 20 == 0 && this.getHunger() > SLIME_HUNGRY_THRESHOLD && this.isOwnerOnline())
            this.setHunger(this.getHunger() - 400);  // @cleanup: this may be a little bit too brute-force.
    }

    @Shadow public boolean isOwnerOnline() { throw new AssertionError(); }
    @Shadow public void setHunger(int data) { throw new AssertionError(); }
    @Shadow public int getHunger() { throw new AssertionError(); }
    @Shadow @Final public static int SLIME_HUNGRY_THRESHOLD;
}
