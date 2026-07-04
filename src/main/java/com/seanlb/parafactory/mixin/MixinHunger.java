package com.seanlb.parafactory.mixin;

import com.seanlb.parafactory.ability.ParasiteAbilityCapability;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tfar.classicbar.config.ClassicBarsConfig;
import tfar.classicbar.config.ConfigCache;
import tfar.classicbar.impl.BarOverlayImpl;
import tfar.classicbar.impl.overlays.vanilla.Hunger;
import tfar.classicbar.util.Color;
import tfar.classicbar.util.ModUtils;

@OnlyIn(Dist.CLIENT)
@Mixin(value = Hunger.class, remap = false)
public abstract class MixinHunger extends BarOverlayImpl {
    public MixinHunger() { super("food"); }

    @Unique private static final ResourceLocation BIOMASS_ICON_RESOURCE_LOCATION = ResourceLocation.parse("epca:textures/item/biomass_count_icon.png");

    /**
     * @author seanlb
     * @reason this is a good mod because it has the amount of complexity appropriate to solve the problem.
     *         however, we need to override the hunger and use player biomass. I'm sorry I have to do this.
     *
     *         most of the code are unchanged.
     *         look for @changed for what is changed in this mixin overwrite.
     */
    @Overwrite
    public void renderBar(ForgeGui gui, GuiGraphics matrices, Player player, int screenWidth, int screenHeight, int vOffset) {
        var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();  // @changed: we fetch the capability to begin with.

        var biomass = 0;
        if (capabilityOptional.isPresent()) biomass = capabilityOptional.get().biomass;  // If we have pointers lol
        double hunger = biomass;  // @changed: hunger is now biomass, which is fetched from capability.

        var maxBiomass = 64;
        if (capabilityOptional.isPresent()) maxBiomass = capabilityOptional.get().maxBiomass;
        double maxHunger = maxBiomass;  // @changed: maxHunger is now maxBiomass, which is also fetched from capability.

        // @changed: WTF? you don't use the hunger in this function?????????? Anyway, this is the same for all the code below:
        // we directly unwrap the function.
        double barWidthH = Math.ceil((double)77.0F * hunger / maxHunger);  // @changed: unwrap function

        double currentSat = player.getFoodData().getSaturationLevel();
        double maxSat = maxHunger;
        double barWidthS = Math.ceil((double)77.0F * 0 / maxSat);  // @changed: unwrap function, saturation -> 0
        // @changed: we don't use this variable because we don't draw exhaustion.
//        float exhaustion = player.getFoodData().getExhaustionLevel();

        int xStart = screenWidth / 2 + getHOffset();
        int yStart = screenHeight - vOffset;

        //Bar background
        Color.reset();
        renderFullBarBackground(matrices,xStart,yStart);
        //draw portion of bar based on hunger amount
        double f = xStart + (rightHandSide() ? BarOverlayImpl.WIDTH - barWidthH : 0);

        Color hungerColor = getSecondaryBarColor(0,player);
        // @changed: saturation color is useless.
//        Color satColor = getPrimaryBarColor(0,player);

        hungerColor.color2Gl();
        renderPartialBar(matrices,f + 2, yStart + 2,  barWidthH);
        // @changed: do not draw saturation, it's useless.
//        if (currentSat > 0 && ClassicBarsConfig.showSaturationBar.get()) {
//            //draw saturation
//            satColor.color2Gl();
//            f = xStart + (rightHandSide() ? BarOverlayImpl.WIDTH - barWidthS : 0);
//            renderPartialBar(matrices,f + 2, yStart + 2, barWidthS);
//        }
        //render held hunger overlay
        if (ClassicBarsConfig.showHeldFoodOverlay.get() && player.getMainHandItem().getItem().isEdible()) {  // @changed: removed line break
            ItemStack stack = player.getMainHandItem();
            double time = System.currentTimeMillis()/1000d * ClassicBarsConfig.transitionSpeed.get();
            double foodAlpha = Math.sin(time)/2 + .5;

            FoodProperties food = stack.getItem().getFoodProperties(stack,player);
            if (food == null) return;  // @changed: added a null check.
            double hungerOverlay = food.getNutrition();
            double saturationMultiplier = food.getSaturationModifier();
            double potentialSat = 2 * hungerOverlay * saturationMultiplier;
            hungerOverlay += potentialSat;  // @changed: hungerOverlay is the change in hunger after eating the food.

            //Draw Potential hunger
            double hungerWidth = Math.min(maxHunger - hunger, hungerOverlay);
            //don't render the bar at all if hunger is full
            if (hunger < maxHunger) {
                double w = ModUtils.getWidth(hungerWidth + hunger, maxHunger);

                f = xStart + (rightHandSide() ? BarOverlayImpl.WIDTH - w : 0);
                hungerColor.color2Gla((float)foodAlpha);
                renderPartialBar(matrices,f + 2, yStart + 2, w);
            }

            // @changed: we don't draw saturation. Saturation will be directly converted to biomass.
//            //Draw Potential saturation
//            if (ClassicBarsConfig.showSaturationBar.get()) {
//                //maximum potential saturation cannot combine with current saturation to go over 20
//                double saturationWidth = Math.min(potentialSat, maxSat - currentSat);
//
//                //Potential Saturation cannot go over potential hunger + current hunger combined
//                saturationWidth = Math.min(saturationWidth, hunger + hungerWidth);
//                saturationWidth = Math.min(saturationWidth, hungerOverlay + hunger);
//                if ((potentialSat + currentSat) > (hunger + hungerWidth)) {
//                    double diff = (potentialSat + currentSat) - (hunger + hungerWidth);
//                    saturationWidth = potentialSat - diff;
//                }
//
//                double w = ModUtils.getWidth(saturationWidth + currentSat, maxSat);
//
//                //offset used to decide where to place the bar
//                f = xStart + (rightHandSide() ? BarOverlayImpl.WIDTH - w : 0);
//                satColor.color2Gla((float)foodAlpha);
//                if (true)//currentSat > 0)
//                    renderPartialBar(matrices,f + 2, yStart + 2,w);
//                else ;//drawTexturedModalRect(f, yStart+1, 1, 10, getWidthfloor(saturationWidth,20), 7);
//
//            }
        }

        // @changed: exhaustion is not drawn.
//        if (ClassicBarsConfig.showExhaustionOverlay.get() && Message.presentOnServer) {
//            exhaustion = Math.min(exhaustion, 4);
//            f = xStart + (rightHandSide() ? BarOverlayImpl.WIDTH - ModUtils.getWidth(exhaustion, 4) : 0);
//            //draw exhaustion
//            RenderSystem.setShaderColor(1, 1, 1, .25f);
//            ModUtils.drawTexturedModalRect(matrices,f + 2, yStart + 1, 1, 28, ModUtils.getWidth(exhaustion, 4f), 9);
//            RenderSystem.setShaderColor(1, 1, 1, 1);
//        }
    }

    @Inject(method = "getSecondaryBarColor", at = @At("HEAD"), cancellable = true)
    public void parafactory$getSecondaryBarColor(int index, Player player, CallbackInfoReturnable<Color> callbackInfoReturnable) {
        if (player.isOnFire()) callbackInfoReturnable.setReturnValue(ConfigCache.hunger);
        else callbackInfoReturnable.setReturnValue(ConfigCache.hungerDebuff);
    }

    /**
     * @author seanlb
     * @reason wtf???
     */
    @Overwrite
    public void renderText(GuiGraphics graphics, Player player, int width, int height, int vOffset) {
        int xStart = width / 2 + this.getIconOffset();
        int yStart = height - vOffset;

        var capabilityOptional = player.getCapability(ParasiteAbilityCapability.TYPE).resolve();  // @changed: ditto.

        var biomass = 0;
        if (capabilityOptional.isPresent()) biomass = capabilityOptional.get().biomass;
        double hunger = biomass;

        int c = this.getSecondaryBarColor(0, player).colorToText();
        this.textHelper(graphics, xStart, yStart, hunger, c);
    }

    /**
     * @author seanlb
     * @reason lazy
     */
    @Overwrite
    public void renderIcon(GuiGraphics graphics, Player player, int width, int height, int vOffset) {
        int xStart = width / 2 + this.getIconOffset();
        int yStart = height - vOffset;

        graphics.setColor(1, 1, 1, 1);
        graphics.blit(BIOMASS_ICON_RESOURCE_LOCATION, xStart, yStart, 0, 0, 0, 9, 9, 9, 9);
    }
}
