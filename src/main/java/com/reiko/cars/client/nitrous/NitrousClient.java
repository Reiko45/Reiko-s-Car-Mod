package com.reiko.cars.client.nitrous;

import com.reiko.cars.client.drift.TireSmokeParticle;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.NitrousShapes;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.nitrous.NitrousSpec;
import com.reiko.cars.registry.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** The white cloud that stands over a car when somebody clears its nitrous lines: out of every purge pipe there is, from every car around. */
public final class NitrousClient {
    /** How far off it's still worth making. */
    private static final double FAR = 96.0;
    /** About as white as frost, for a purge that's got no light in it. */
    private static final int FROST = 0xF4F8FC;

    private NitrousClient() {
    }

    public static void tick(Minecraft minecraft) {
        if (minecraft.level == null || minecraft.player == null || minecraft.isPaused() || minecraft.options.particles().get() == ParticleStatus.MINIMAL) {
            return;
        }
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof CustomCar car && car.spraying().isPurging() && car.build().has(PartSlot.PURGE)) {
                double away = Math.sqrt(car.distanceToSqr(minecraft.gameRenderer.getMainCamera().getPosition()));
                if (away < FAR) {
                    // (Farther off, there's as much of it in fewer puffs.)
                    double share = (minecraft.options.particles().get() == ParticleStatus.ALL ? 1.0 : 0.4) * Math.min(1.0, 24.0 / Math.max(1.0, away));
                    cloud(minecraft, car, 5.0 * share);
                }
            }
        }
    }

    /** One tick's worth of it: it's out like a shot, and stops short a car's height up, where it hangs a moment and is gone. */
    private static void cloud(Minecraft minecraft, CustomCar car, double some) {
        RandomSource random = minecraft.level.random;
        Fitted purge = car.build().get(PartSlot.PURGE);
        float[][] nozzle = NitrousShapes.nozzle(purge.part());
        boolean lit = purge.part().stat("lit") > 0.0F;
        int color = lit ? purge.color() : FROST;
        double hard = Math.clamp(NitrousSpec.strong(car.spraying().psi()), 0.5, 1.4);
        Vec3 way = car.position().subtract(car.xo, car.yo, car.zo);
        for (Layout.Piece piece : car.layout().pieces) {
            if (piece.slot != PartSlot.PURGE) {
                continue;
            }
            Vec3 at = car.spot().toWorld(car.layout().point(piece, nozzle[0][0], nozzle[0][1], nozzle[0][2]));
            Vec3 to = car.spot().toWorld(car.layout().point(piece, nozzle[0][0] + nozzle[1][0] * 4.0F, nozzle[0][1] + nozzle[1][1] * 4.0F, nozzle[0][2] + nozzle[1][2] * 4.0F));
            Vec3 blows = to.subtract(at).normalize();
            int count = (int) some + (random.nextDouble() < some % 1.0 ? 1 : 0);
            for (int i = 0; i < count; i++) {
                double ago = random.nextDouble();
                double speed = (0.24 + random.nextDouble() * 0.10) * hard;
                Vec3 from = at.add(blows.scale(ago * speed)).subtract(way.scale(ago));
                Vec3 out = blows.scale(speed).add(way.scale(0.4)).add(random.nextGaussian() * 0.012, random.nextGaussian() * 0.012, random.nextGaussian() * 0.012);
                if (minecraft.particleEngine.createParticle(ModParticles.TIRE_SMOKE.get(), from.x, from.y, from.z, out.x, out.y, out.z) instanceof TireSmokeParticle puff) {
                    float shade = 0.86F + random.nextFloat() * 0.14F; // (or a cloud of it would be one flat patch)
                    puff.like(0.05F, 0.62F, 0.62F, 17, -0.004F, 8.0).setColor((color >> 16 & 255) / 255.0F * shade, (color >> 8 & 255) / 255.0F * shade, (color & 255) / 255.0F * shade);
                    if (lit) {
                        puff.lit();
                    }
                }
            }
        }
    }
}
