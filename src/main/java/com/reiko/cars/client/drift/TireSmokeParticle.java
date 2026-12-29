package com.reiko.cars.client.drift;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A puff of tire smoke: thick and small as it comes off the tire, then slower, wider and thinner until it's gone. */
public final class TireSmokeParticle extends TextureSheetParticle {
    /**
     * Drawn as water and stained glass are, not as other particles: those lose whatever's thinner than a tenth, and hide what's behind them, which
     * leaves smoke in hard-edged scraps.
     */
    private static final ParticleRenderType SMOKE = new ParticleRenderType() {
        @Override
        public BufferBuilder begin(Tesselator tesselator, TextureManager textures) {
            RenderSystem.depthMask(false);
            RenderSystem.setShader(GameRenderer::getRendertypeTranslucentShader);
            RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            return tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
        }

        @Override
        public String toString() {
            return "REIKOCARS_TIRE_SMOKE";
        }
    };

    private final float full;
    private final float thick;
    private final float turning;
    private final double floor;

    private TireSmokeParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites) {
        super(level, x, y, z);
        pickSprite(sprites);
        xd = dx;
        yd = dy;
        zd = dz;
        friction = 0.93F;
        gravity = -0.012F; // it's hot: it goes on rising
        hasPhysics = false;
        lifetime = 40 + random.nextInt(45);
        full = 1.0F + random.nextFloat() * 0.9F;
        thick = 0.30F + random.nextFloat() * 0.18F;
        floor = y - 0.1;
        quadSize = 0.16F;
        alpha = thick;
        roll = oRoll = random.nextFloat() * Mth.TWO_PI;
        turning = (random.nextFloat() - 0.5F) * 0.05F;
        float grey = 0.84F + random.nextFloat() * 0.14F;
        setColor(grey, grey, grey * 1.01F > 1.0F ? 1.0F : grey * 1.01F);
    }

    @Override
    public void tick() {
        super.tick();
        // It fills out upward: the ground would cut it off flat below.
        y = Math.max(y, floor + getQuadSize(0.0F) * 0.62F);
        oRoll = roll;
        roll += turning;
        float through = (float) age / lifetime;
        alpha = thick * Math.min(1.0F, age / 2.0F) * (1.0F - through) * (1.0F - 0.35F * through);
    }

    @Override
    public float getQuadSize(float partialTick) {
        float through = Mth.clamp((age + partialTick) / lifetime, 0.0F, 1.0F);
        return Mth.lerp((float) Math.sqrt(through), 0.14F, full);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return SMOKE;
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

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            return new TireSmokeParticle(level, x, y, z, dx, dy, dz, sprites);
        }
    }
}
