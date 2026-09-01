package com.seanlb.parafactory.mixin;

import divinerpg.entities.base.EntityDivineMerchant;
import divinerpg.entities.vethea.EntityTheHunger;
import divinerpg.registries.BlockRegistry;
import divinerpg.registries.ItemRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityTheHunger.class)  // Intentional remap = true. See MixinCothEffect.
public abstract class MixinEntityTheHunger extends EntityDivineMerchant {
    public MixinEntityTheHunger(EntityType<? extends EntityDivineMerchant> type, Level level) { super(type, level); throw new AssertionError(); }

    @Inject(method = "updateTrades", at = @At("HEAD"), cancellable = true)
    protected void parafactory$updateTrades(CallbackInfo callbackInfo) {
        MerchantOffers merchantoffers = this.getOffers();
        EntityDivineMerchant.DivineTrades[] tradetrades = new EntityDivineMerchant.DivineTrades[]{
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 1), new ItemStack(ItemRegistry.dream_carrot.get(), 2), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 3), new ItemStack(ItemRegistry.dream_melon.get(), 4), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 5), new ItemStack(ItemRegistry.dream_pie.get(), 5), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 10), new ItemStack(ItemRegistry.dream_cake.get(), 8), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 10), new ItemStack(ItemRegistry.dream_shovel.get(), 1), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 10), new ItemStack(ItemRegistry.dream_pickaxe.get(), 1), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 10), new ItemStack(ItemRegistry.dream_axe.get(), 1), this.random.nextInt(7), 0),

            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 5), new ItemStack(BlockRegistry.barredDoor.get(), 1), this.random.nextInt(7), 0),

            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 3), new ItemStack(ItemRegistry.disk_template.get(), 1), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 5), new ItemStack(ItemRegistry.dissipator_template.get(), 1), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 3), new ItemStack(ItemRegistry.cannon_template.get(), 1), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 3), new ItemStack(ItemRegistry.backsword_template.get(), 1), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 3), new ItemStack(ItemRegistry.hammer_template.get(), 1), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 3), new ItemStack(ItemRegistry.bow_template.get(), 1), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 3), new ItemStack(ItemRegistry.staff_template.get(), 1), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 3), new ItemStack(ItemRegistry.claw_template.get(), 1), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 5), new ItemStack(ItemRegistry.degraded_template.get(), 1), this.random.nextInt(7), 0),

            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 1), new ItemStack(BlockRegistry.lightDreamBricks.get(), 16), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 1), new ItemStack(BlockRegistry.darkDreamBricks.get(), 16), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 1), new ItemStack(BlockRegistry.redDreamBricks.get(), 16), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 2), new ItemStack(BlockRegistry.dreamDirt.get(), 64), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 1), new ItemStack(BlockRegistry.smoothGlass.get(), 16), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 4), new ItemStack(BlockRegistry.firelight.get(), 1), this.random.nextInt(7), 0),

            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 4), new ItemStack(Blocks.CHEST, 1), this.random.nextInt(7), 0),

            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 2), new ItemStack(ItemRegistry.teaker_arrow.get(), 32), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.dirty_pearls.get(), 25), new ItemStack(BlockRegistry.mortumBlock.get(), 4), this.random.nextInt(5), 1),

            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.clean_pearls.get(), 1), new ItemStack(ItemRegistry.dream_sweets.get(), 4), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.clean_pearls.get(), 5), new ItemStack(ItemRegistry.finished_template.get(), 1), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.clean_pearls.get(), 2), new ItemStack(ItemRegistry.darven_arrow.get(), 32), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.clean_pearls.get(), 4), new ItemStack(ItemRegistry.pardimal_arrow.get(), 32), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.clean_pearls.get(), 6), new ItemStack(ItemRegistry.karos_arrow.get(), 32), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.clean_pearls.get(), 15), new ItemStack(ItemRegistry.miners_amulet.get(), 1), this.random.nextInt(7), 0),

            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.polished_pearls.get(), 20), new ItemStack(ItemRegistry.dream_flint.get(), 1), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.polished_pearls.get(), 5), new ItemStack(ItemRegistry.glistening_template.get(), 1), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.polished_pearls.get(), 5), new ItemStack(ItemRegistry.demonized_template.get(), 1), this.random.nextInt(7), 0),

            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.shiny_pearls.get(), 40), new ItemStack(ItemRegistry.moon_clock.get(), 1), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.shiny_pearls.get(), 25), new ItemStack(ItemRegistry.band_of_lheiva_hunting.get(), 1), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.shiny_pearls.get(), 1), new ItemStack(ItemRegistry.dream_sours.get(), 4), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.shiny_pearls.get(), 4), new ItemStack(ItemRegistry.ever_arrow.get(), 32), this.random.nextInt(7), 0),
            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.shiny_pearls.get(), 5), new ItemStack(ItemRegistry.tormented_template.get(), 1), this.random.nextInt(7), 0),

            new EntityDivineMerchant.DivineTrades(new ItemStack(ItemRegistry.rock_chunks.get(), 25), new ItemStack(ItemRegistry.karos_rockmaul.get(), 1), this.random.nextInt(7), 0)
        };
        this.addOffersFromItemListings(merchantoffers, tradetrades, tradetrades.length);  // @changed
        callbackInfo.cancel();
    }

    @Shadow(remap = false) public String[] getChatMessages() { throw new AssertionError(); }
    @Shadow protected void updateTrades() { throw new AssertionError(); }
}
