package com.reiko.cars.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * A particle you can see through, drawn as water and stained glass are rather than as other particles: those lose whatever's thinner than a
 * tenth, and hide what's behind them, which leaves smoke in hard-edged scraps.
 */
public abstract class SoftParticle extends TextureSheetParticle {
    private static final ParticleRenderType SOFT = new ParticleRenderType() {
        @Override
        public BufferBuilder begin(Tesselator tesselator, TextureManager textures) {
            RenderSystem.depthMask(false);
            RenderSystem.setShader(GameRenderer::getRendertypeTranslucentShader);
            RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
            RenderSystem.enableBlend();
            // How much is covered has to add up too, not just the color: with Fabulous graphics particles are drawn on a layer of their own, and there the
            // clear corner of one puff would wipe out the puffs behind it.
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                    GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            return tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
        }

        @Override
        public String toString() {
            return "REIKOCARS_SOFT";
        }
    };

    protected SoftParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return SOFT;
    }

    @Override
    protected void renderRotatedQuad(VertexConsumer buffer, Quaternionf rotation, float x, float y, float z, float partialTick) {
        float size = getQuadSize(partialTick);
        int light = getLightColor(partialTick);
        corner(buffer, rotation, x, y, z, 1.0F, -1.0F, size, getU1(), getV1(), light);
        corner(buffer, rotation, x, y, z, 1.0F, 1.0F, size, getU1(), getV0(), light);
        corner(buffer, rotation, x, y, z, -1.0F, 1.0F, size, getU0(), getV0(), light);
        corner(buffer, rotation, x, y, z, -1.0F, -1.0F, size, getU0(), getV1(), light);
    }

    private void corner(VertexConsumer buffer, Quaternionf rotation, float x, float y, float z, float right, float up, float size, float u, float v, int light) {
        Vector3f at = new Vector3f(right, up, 0.0F).rotate(rotation).mul(size).add(x, y, z);
        buffer.addVertex(at.x, at.y, at.z).setColor(rCol, gCol, bCol, alpha).setUv(u, v).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
    }
}
