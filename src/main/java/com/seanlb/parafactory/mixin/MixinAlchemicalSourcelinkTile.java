package com.seanlb.parafactory.mixin;

import com.hollingsworth.arsnouveau.common.block.tile.AlchemicalSourcelinkTile;
import com.hollingsworth.arsnouveau.common.block.tile.PotionJarTile;
import com.hollingsworth.arsnouveau.common.block.tile.SourcelinkTile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import java.util.HashSet;
import java.util.Set;

import static com.hollingsworth.arsnouveau.common.block.tile.AlchemicalSourcelinkTile.findNearbyPotion;

@Mixin(value = AlchemicalSourcelinkTile.class, remap = false)
public abstract class MixinAlchemicalSourcelinkTile extends SourcelinkTile {
    public MixinAlchemicalSourcelinkTile(BlockEntityType<?> sourceLinkTile, BlockPos pos, BlockState state) { super(sourceLinkTile, pos, state); throw new AssertionError(); }

    /**
     * @author seanlb
     * @reason bad code
     */
    @Overwrite
    public void tick() {
        super.tick();
        if (this.level instanceof ServerLevel && this.level.getGameTime() % 20L == 0L && this.canAcceptSource()) {
            BlockPos potionPos = findNearbyPotion(this.level, this.worldPosition);
            if (potionPos != null) {
                BlockEntity var3 = this.level.getBlockEntity(potionPos);
                if (var3 instanceof PotionJarTile) {
                    PotionJarTile tile = (PotionJarTile)var3;
                    int source = 75;
                    Set<MobEffect> effectTypes = new HashSet();

                    for(MobEffectInstance e : tile.getData().fullEffects()) {
                        source += e.getDuration() / 20;  // @changed
                        source += e.getAmplifier() * 250;
                        source += 300;  // @changed
                        effectTypes.add(e.getEffect());
                    }

                    if (effectTypes.size() > 1) {
                        source = (int)((double)source * Math.pow(3, (double)effectTypes.size())); // @changed
                    }

                    if (source > 0 && this.canAcceptSource(source) || this.getSource() <= 0) {
                        this.addSource(source);
                        tile.remove(100);
                    }
                }
            }
        }

    }
}
