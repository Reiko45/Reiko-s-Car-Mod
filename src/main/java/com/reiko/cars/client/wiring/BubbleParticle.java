package com.reiko.cars.client.wiring;

import com.reiko.cars.client.SoftParticle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

/** A soap bubble: it wobbles along on whatever air there is, up and down and round about, and pops. The last sprite is it popping. */
public final class BubbleParticle extends SoftParticle {
    private static final int POPS = 3;

    private final SpriteSet sprites;
    private final float phase;
    private final float full;
    private boolean stopped;

    private BubbleParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        setSprite(sprites.get(0, 1));
        xd = dx;
        yd = dy;
        zd = dz;
        friction = 0.95F;
        gravity = 0.0F;
        hasPhysics = true;
        setSize(0.05F, 0.05F);
        lifetime = 60 + random.nextInt(110);
        phase = random.nextFloat() * Mth.TWO_PI;
        full = 0.05F + random.nextFloat() * random.nextFloat() * 0.13F;
        // Each has a color of its own to it, as they do.
        float hue = random.nextFloat();
        int tint = Mth.hsvToRgb(hue, 0.28F, 1.0F);
        setColor((tint >> 16 & 255) / 255.0F, (tint >> 8 & 255) / 255.0F, (tint & 255) / 255.0F);
        alpha = 0.95F;
    }

    @Override
    public void tick() {
        // (The big ones sink sooner than the small ones rise.)
        yd += 0.0016 - full * 0.012 + Mth.sin(phase + age * 0.11F) * 0.0012;
        xd += Mth.sin(phase * 3.0F + age * 0.07F) * 0.0016;
        zd += Mth.cos(phase * 2.0F + age * 0.08F) * 0.0016;
        super.tick();
        if ((onGround || stopped) && age < lifetime - POPS) {
            age = lifetime - POPS;
        }
        if (age >= lifetime - POPS) {
            setSprite(sprites.get(1, 1));
        }
    }

    @Override
    public void move(double x, double y, double z) {
        double wasX = this.x;
        double wasY = this.y;
        double wasZ = this.z;
        super.move(x, y, z);
        stopped = Math.abs(this.x - wasX - x) + Math.abs(this.y - wasY - y) + Math.abs(this.z - wasZ - z) > 1.0E-4;
    }

    @Override
    public float getQuadSize(float partialTick) {
        float now = age + partialTick;
        float grown = Math.min(1.0F, 0.35F + now / 8.0F);
        return full * grown * (age >= lifetime - POPS ? 1.3F : 1.0F);
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            return new BubbleParticle(level, x, y, z, dx, dy, dz, sprites);
        }
    }
}
