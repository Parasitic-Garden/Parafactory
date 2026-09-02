package com.seanlb.parafactory.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.seanlb.parafactory.Parafactory;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

// @hack: This is a purely preventive measure because somehow infested enderman render can crash the game because "this.animatable is null"???
@Mixin(value = GeoEntityRenderer.class, remap = false)
public abstract class MixinGeoEntityRenderer<T extends Entity & GeoAnimatable> extends EntityRenderer<T> {
    @Shadow protected T animatable;

    protected MixinGeoEntityRenderer(EntityRendererProvider.Context p_174008_) { super(p_174008_); throw new AssertionError(); }

    @Inject(method = "renderRecursively(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/Entity;Lsoftware/bernie/geckolib/cache/object/GeoBone;Lnet/minecraft/client/renderer/RenderType;Lnet/minecraft/client/renderer/MultiBufferSource;Lcom/mojang/blaze3d/vertex/VertexConsumer;ZFIIFFFF)V", at = @At("HEAD"), cancellable = true)
    public void parafactory$renderRecursively(PoseStack poseStack, T animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha, CallbackInfo callbackInfo) {
        if (this.animatable == null && bone.isTrackingMatrices()) {
            Parafactory.LOGGER.warn("""
                    We have successfully prevented a game crash.
                    \t\t-> null pointer dereference encountered when rendering [{}].
                    \t\t-> bone.isTrackingMatrices is true, but this.animatable is null, so we can't access this.animatable.position().""", animatable);
            callbackInfo.cancel();
        }
    }
}
