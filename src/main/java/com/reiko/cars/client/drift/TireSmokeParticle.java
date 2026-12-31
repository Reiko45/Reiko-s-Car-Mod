package com.reiko.cars.client.drift;

import com.reiko.cars.client.SoftParticle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

/** A puff of tire smoke: thick and small as it comes off the tire, then slower, wider and thinner until it's gone. Or of any other smoke: see {@link #like}. */
public final class TireSmokeParticle extends SoftParticle {
    private float small = 0.14F;
    private float full;
    private float thick;
    private float turning;
    private double floor;
    private boolean lit;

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

    /**
     * Makes it some other kind of smoke: how big it is to start with and in the end, how thick, how many ticks it lasts, how fast it rises (or,
     * below 0, sinks), and how far below here the ground is, which it doesn't go through.
     */
    public TireSmokeParticle like(float small, float full, float thick, int lasts, float rises, double floor) {
        this.small = small;
        this.full = full * (0.8F + random.nextFloat() * 0.4F);
        this.thick = thick * (0.8F + random.nextFloat() * 0.4F);
        this.lifetime = (int) (lasts * (0.7F + random.nextFloat() * 0.6F));
        this.gravity = -rises;
        this.floor = y - floor;
        return this;
    }

    /** With a light in it, so it's as bright at night. */
    public TireSmokeParticle lit() {
        lit = true;
        return this;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return lit ? LightTexture.FULL_BRIGHT : super.getLightColor(partialTick);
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
        return Mth.lerp((float) Math.sqrt(through), small, full);
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            return new TireSmokeParticle(level, x, y, z, dx, dy, dz, sprites);
        }
    }
}
