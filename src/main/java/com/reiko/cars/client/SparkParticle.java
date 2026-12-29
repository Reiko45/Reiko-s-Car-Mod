package com.reiko.cars.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** A bit of hot metal: a streak along the way it's going, white hot, then yellow, then a dull red, bouncing where it lands. */
public final class SparkParticle extends TextureSheetParticle {
    private static final float WIDE = 0.011F;
    /** How many ticks of its way the streak is long. */
    private static final float LONG = 0.75F;

    private SparkParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
        super(level, x, y, z);
        xd = vx;
        yd = vy;
        zd = vz;
        gravity = 0.55F;
        friction = 0.95F;
        lifetime = 9 + random.nextInt(14);
        setSize(0.02F, 0.02F);
    }

    @Override
    public void tick() {
        double fell = yd;
        super.tick();
        if (onGround && fell < -0.05) {
            yd = -fell * (0.25 + 0.2 * random.nextDouble());
            xd *= 0.7;
            zd *= 0.7;
            onGround = false;
        }
        float t = age / (float) lifetime;
        rCol = 1.0F;
        gCol = Mth.clamp(1.15F - t * 0.95F, 0.0F, 1.0F);
        bCol = Mth.clamp(0.9F - t * 1.9F, 0.0F, 1.0F);
        alpha = Mth.clamp(2.4F * (1.0F - t), 0.0F, 1.0F);
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        Vec3 eye = camera.getPosition();
        Vector3f head = new Vector3f((float) (Mth.lerp(partialTick, xo, x) - eye.x), (float) (Mth.lerp(partialTick, yo, y) - eye.y), (float) (Mth.lerp(partialTick, zo, z) - eye.z));
        Vector3f way = new Vector3f((float) (x - xo), (float) (y - yo), (float) (z - zo)).mul(LONG);
        if (way.lengthSquared() < 1.0E-4F) {
            way.set(0.0F, 0.012F, 0.0F);
        }
        Vector3f side = new Vector3f(way).cross(head);
        if (side.lengthSquared() < 1.0E-10F) {
            return;
        }
        side.normalize(WIDE * (1.0F + head.length() * 0.12F));
        Vector3f tail = new Vector3f(head).sub(way);
        // (This way round, it looks at whoever's looking at it.)
        corner(buffer, head, side, -1.0F, getU0(), getV0());
        corner(buffer, head, side, 1.0F, getU1(), getV0());
        corner(buffer, tail, side, 1.0F, getU1(), getV1());
        corner(buffer, tail, side, -1.0F, getU0(), getV1());
    }

    private void corner(VertexConsumer buffer, Vector3f at, Vector3f side, float by, float u, float v) {
        buffer.addVertex(at.x + side.x * by, at.y + side.y * by, at.z + side.z * by).setUv(u, v).setColor(rCol, gCol, bCol, alpha).setLight(LightTexture.FULL_BRIGHT);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            SparkParticle spark = new SparkParticle(level, x, y, z, vx, vy, vz);
            spark.pickSprite(sprites);
            return spark;
        }
    }
}
