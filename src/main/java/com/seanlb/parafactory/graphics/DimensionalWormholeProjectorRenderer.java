package com.seanlb.parafactory.graphics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.seanlb.parafactory.blockentity.DimensionalWormholeProjectorBlock;
import com.seanlb.parafactory.blockentity.DimensionalWormholeProjectorBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class DimensionalWormholeProjectorRenderer implements BlockEntityRenderer<DimensionalWormholeProjectorBlockEntity> {
    public BlockRenderDispatcher fluidRenderer;
    public ItemRenderer itemRenderer;
    public Minecraft minecraft;

    public DimensionalWormholeProjectorRenderer(BlockEntityRendererProvider.Context context) {
        this.fluidRenderer = Minecraft.getInstance().getBlockRenderer();
        this.itemRenderer = Minecraft.getInstance().getItemRenderer();
        this.minecraft = Minecraft.getInstance();
    }

    @Override
    public void render(@NotNull DimensionalWormholeProjectorBlockEntity blockEntity, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (blockEntity.getLevel() == null) return;
        if (blockEntity.currentRecipe == null) return;

        poseStack.pushPose();
        var buffer = bufferSource.getBuffer(RenderType.debugQuads());


        // @todo

        var cubeColor = blockEntity.getBlockState().getValue(DimensionalWormholeProjectorBlock.MACHINE_STATE) == 2 ? 0xFF799DE2 : 0xFFFFFFFF;

        // Central cube
        poseStack.pushPose();
        poseStack.translate(0.5, 3.5, 0.5);
        poseStack.rotateAround(Axis.YP.rotationDegrees(2.33f * (blockEntity.getLevel().getGameTime() + this.minecraft.getPartialTick())), 0, 0, 0);
        poseStack.rotateAround(Axis.ZP.rotationDegrees(0.57f * (blockEntity.getLevel().getGameTime() + this.minecraft.getPartialTick())), 0, 0, 0);
        poseStack.rotateAround(Axis.XP.rotationDegrees(1.25f * (blockEntity.getLevel().getGameTime() + this.minecraft.getPartialTick())), 0, 0, 0);
        for (int i = 0; i < 6; i++) {
            var pose = poseStack.last();
            buffer.vertex(pose.pose(), 1.0f, 1.0f, 1.0f).color(cubeColor).overlayCoords(packedOverlay).uv2(packedLight).normal(pose.normal(), 0, 1, 0).endVertex();
            buffer.vertex(pose.pose(), -1.0f, 1.0f, 1.0f).color(cubeColor).overlayCoords(packedOverlay).uv2(packedLight).normal(pose.normal(), 0, 1, 0).endVertex();
            buffer.vertex(pose.pose(), -1.0f, 1.0f, -1.0f).color(cubeColor).overlayCoords(packedOverlay).uv2(packedLight).normal(pose.normal(), 0, 1, 0).endVertex();
            buffer.vertex(pose.pose(), 1.0f, 1.0f, -1.0f).color(cubeColor).overlayCoords(packedOverlay).uv2(packedLight).normal(pose.normal(), 0, 1, 0).endVertex();
            switch (i) {
                case 0: { poseStack.rotateAround(Axis.XP.rotationDegrees(90), 0, 0, 0); break; }
                case 1, 2, 3: { poseStack.rotateAround(Axis.ZP.rotationDegrees(90), 0, 0, 0); break; }
                case 4: { poseStack.rotateAround(Axis.ZP.rotationDegrees(90), 0, 0, 0); poseStack.rotateAround(Axis.XP.rotationDegrees(90), 0, 0, 0); break; }
            }
        }
        poseStack.popPose();



        poseStack.popPose();
    }
}
