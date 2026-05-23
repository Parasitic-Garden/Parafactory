package com.seanlb.parafactory.graphics;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class ParafactoryGraphics {
    // Stolen from https://github.com/mekanism/Mekanism/blob/release/1.20.x/src/main/java/mekanism/client/gui/GuiUtils.java#L99. With changes.
    public static void drawTiledSprite(GuiGraphics guiGraphics, int leftX, int bottomY, int desiredWidth, int desiredHeight, TextureAtlasSprite sprite) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, sprite.atlasLocation());
        int xTileCount = desiredWidth / 16;
        int xRemainder = desiredWidth - (xTileCount * 16);
        int yTileCount = desiredHeight / 16;
        int yRemainder = desiredHeight - (yTileCount * 16);
        float uMin = sprite.getU0();
        float uMax = sprite.getU1();
        float vMin = sprite.getV0();
        float vMax = sprite.getV1();
        float uDif = uMax - uMin;
        float vDif = vMax - vMin;

        BufferBuilder vertexBuffer = Tesselator.getInstance().getBuilder();
        vertexBuffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        Matrix4f matrix4f = guiGraphics.pose().last().pose();
        for (int xTile = 0; xTile <= xTileCount; xTile++) {
            int width = (xTile == xTileCount) ? xRemainder : 16;
            if (width == 0) {
                break;
            }
            int x = leftX + (xTile * 16);
            int maskRight = 16 - width;
            int shiftedX = x + 16 - maskRight;
            float uLocalDif = uDif * maskRight / 16;
            float uLocalMin;
            float uLocalMax;
            uLocalMin = uMin;
            uLocalMax = uMax - uLocalDif;
            for (int yTile = 0; yTile <= yTileCount; yTile++) {
                int height = (yTile == yTileCount) ? yRemainder : 16;
                if (height == 0) {
                    break;
                }
                int y = bottomY  - ((yTile + 1) * 16);
                int maskTop = 16 - height;
                float vLocalDif = vDif * maskTop / 16;
                float vLocalMin;
                float vLocalMax;
                vLocalMin = vMin + vLocalDif;
                vLocalMax = vMax;
                vertexBuffer.vertex(matrix4f, x, y + 16, 0).uv(uLocalMin, vLocalMax).endVertex();
                vertexBuffer.vertex(matrix4f, shiftedX, y + 16, 0).uv(uLocalMax, vLocalMax).endVertex();
                vertexBuffer.vertex(matrix4f, shiftedX, y + maskTop, 0).uv(uLocalMax, vLocalMin).endVertex();
                vertexBuffer.vertex(matrix4f, x, y + maskTop, 0).uv(uLocalMin, vLocalMin).endVertex();
            }
        }
        BufferUploader.drawWithShader(vertexBuffer.end());
    }
}