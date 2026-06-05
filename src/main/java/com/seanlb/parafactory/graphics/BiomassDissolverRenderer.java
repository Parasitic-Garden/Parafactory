package com.seanlb.parafactory.graphics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.seanlb.parafactory.blockentity.BiomassDissolverBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class BiomassDissolverRenderer implements BlockEntityRenderer<BiomassDissolverBlockEntity> {
    public BlockRenderDispatcher fluidRenderer;
    public ItemRenderer itemRenderer;
    public Minecraft minecraft;

    public BiomassDissolverRenderer(BlockEntityRendererProvider.Context context) {
        this.fluidRenderer = Minecraft.getInstance().getBlockRenderer();
        this.itemRenderer = Minecraft.getInstance().getItemRenderer();
        this.minecraft = Minecraft.getInstance();
    }

    @Override
    public void render(@NotNull BiomassDissolverBlockEntity blockEntity, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        /* -------- RECIPE ITEM RENDER -------- */
        if (blockEntity.currentRecipe != null) {
            var recipe = blockEntity.currentRecipe;
            var recipeProgressProportion = 1f * blockEntity.recipeProgressTicks / recipe.durationTicks;

            var inputItemStack = recipe.itemInput;
            poseStack.pushPose();
            poseStack.translate(0.5f, 12f/16, 0.5f);
            poseStack.rotateAround(Axis.YP.rotationDegrees(720 * recipeProgressProportion), 0, 0, 0);
            poseStack.rotateAround(Axis.XP.rotationDegrees(480 * recipeProgressProportion), 0, 0, 0);
            poseStack.rotateAround(Axis.ZP.rotationDegrees(-360 * recipeProgressProportion), 0, 0, 0);
            itemRenderer.renderStatic(inputItemStack, ItemDisplayContext.GROUND, packedLight, packedOverlay, poseStack, bufferSource, blockEntity.getLevel(), 0);
            poseStack.popPose();

            var chanceOutputs = recipe.chanceOutputs;
            for (var it : chanceOutputs) {
                poseStack.pushPose();
                poseStack.translate(0.5f, 12f/16 + 14f/16 * recipeProgressProportion * it.getA(), 0.5f);
                poseStack.rotateAround(Axis.YP.rotationDegrees((float)(360 * recipeProgressProportion / it.getA())), 0, 0, 0);
                poseStack.rotateAround(Axis.XP.rotationDegrees((float)(-180 * recipeProgressProportion / it.getA())), 0, 0, 0);
                poseStack.rotateAround(Axis.ZP.rotationDegrees((float)(480 * recipeProgressProportion / it.getA())), 0, 0, 0);
                itemRenderer.renderStatic(it.getB(), ItemDisplayContext.GROUND, packedLight, packedOverlay, poseStack, bufferSource, blockEntity.getLevel(), 0);
                poseStack.popPose();
            }
        }

        /* -------- FLUID RENDER -------- */
        var fluidStacks = blockEntity.fluidStorage.fluidStacks.stream().filter(fluidStack -> !fluidStack.isEmpty()).toList();
        poseStack.pushPose();

        poseStack.translate(0, 8.01f/16, 0);  // Base height is 8/16. We start drawing in the glass section. Add an epsilon so there's no fighting.
        var vertexConsumer = bufferSource.getBuffer(Sheets.translucentCullBlockSheet());
        for (var it : fluidStacks) {
            var fluidType = IClientFluidTypeExtensions.of(it.getFluid());
            var argbTintColor = fluidType.getTintColor();
            var stillFluidSprite = this.minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(fluidType.getStillTexture());
            var flowingFluidSprite = this.minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(fluidType.getFlowingTexture());
            var renderHeight = 5.5f / 16 * it.getAmount() / 4000;  // @hack: The capacity of each fluid is always 4000 mB. The total tank height is 22/16.

            // We use only a part of UV. Let's say U is fully used u(0-1) in world(0-12f/16), then V must scale proportionally.
            // Also, the parameter of getV is 0-16. wtf?
            var proportionalTextureV = flowingFluidSprite.getV(renderHeight / (12f/16) * 8);  // The flowing texture is 2x of still texture. Cut half off.

            poseStack.pushPose();
            for (int rotation = 0; rotation < 4; rotation++) {
                var pose = poseStack.last();
                vertexConsumer.vertex(pose.pose(), 2f/16, 0, 2f/16)
                        .color(argbTintColor)
                        .uv(flowingFluidSprite.getU0(), proportionalTextureV)
                        .overlayCoords(packedOverlay)
                        .uv2(packedLight)
                        .normal(pose.normal(), -1, 0, 0)
                        .endVertex();
                vertexConsumer.vertex(pose.pose(), 2f/16, 0, 14f/16)
                        .color(argbTintColor)
                        .uv(flowingFluidSprite.getU(8), proportionalTextureV)  // The flowing texture is 2x of still texture. Cut half off.
                        .overlayCoords(packedOverlay)
                        .uv2(packedLight)
                        .normal(pose.normal(), -1, 0, 0)
                        .endVertex();
                vertexConsumer.vertex(pose.pose(), 2f/16, renderHeight, 14f/16)
                        .color(argbTintColor)
                        .uv(flowingFluidSprite.getU(8), flowingFluidSprite.getV0())
                        .overlayCoords(packedOverlay)
                        .uv2(packedLight)
                        .normal(pose.normal(), -1, 0, 0)
                        .endVertex();
                vertexConsumer.vertex(pose.pose(), 2f/16, renderHeight, 2f/16)
                        .color(argbTintColor)
                        .uv(flowingFluidSprite.getU0(), flowingFluidSprite.getV0())
                        .overlayCoords(packedOverlay)
                        .uv2(packedLight)
                        .normal(pose.normal(), -1, 0, 0)
                        .endVertex();
                poseStack.rotateAround(Axis.YP.rotationDegrees(90), 0.5f, 0, 0.5f);
            }
            poseStack.popPose();  // Avoid floating point precision problems.

            poseStack.translate(0, renderHeight, 0);
            var pose = poseStack.last();
            vertexConsumer.vertex(pose.pose(), 2f/16, 0, 2f/16).color(argbTintColor).uv(stillFluidSprite.getU0(), stillFluidSprite.getV0()).overlayCoords(packedOverlay).uv2(packedLight).normal(pose.normal(), 0, 1, 0).endVertex();
            vertexConsumer.vertex(pose.pose(), 2f/16, 0, 14f/16).color(argbTintColor).uv(stillFluidSprite.getU1(), stillFluidSprite.getV0()).overlayCoords(packedOverlay).uv2(packedLight).normal(pose.normal(), 0, 1, 0).endVertex();
            vertexConsumer.vertex(pose.pose(), 14f/16, 0, 14f/16).color(argbTintColor).uv(stillFluidSprite.getU1(), stillFluidSprite.getV1()).overlayCoords(packedOverlay).uv2(packedLight).normal(pose.normal(), 0, 1, 0).endVertex();
            vertexConsumer.vertex(pose.pose(), 14f/16, 0, 2f/16).color(argbTintColor).uv(stillFluidSprite.getU0(), stillFluidSprite.getV1()).overlayCoords(packedOverlay).uv2(packedLight).normal(pose.normal(), 0, 1, 0).endVertex();
        }
        poseStack.popPose();

        /* -------- DATA MODEL RENDER -------- */
        var dataModelSlot = blockEntity.mobModelSlot.getStackInSlot(0);
        if (!dataModelSlot.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(8f/16, 2, 8f/16);
            poseStack.scale(2, 2, 2);
            itemRenderer.renderStatic(dataModelSlot, ItemDisplayContext.GROUND, packedLight, packedOverlay, poseStack, bufferSource, blockEntity.getLevel(), 0);
            poseStack.popPose();
        }
    }
}
