package com.seanlb.parafactory.graphics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.seanlb.parafactory.blockentity.BiomassDissolverBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class BiomassDissolverRenderer implements BlockEntityRenderer<BiomassDissolverBlockEntity> {
    public BiomassDissolverRenderer(BlockEntityRendererProvider.Context context) { }

    @Override
    public void render(@NotNull BiomassDissolverBlockEntity blockEntity, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {

    }
}
