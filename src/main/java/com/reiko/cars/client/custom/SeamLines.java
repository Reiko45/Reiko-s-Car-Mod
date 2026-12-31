package com.reiko.cars.client.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.client.custom.SeamFit.Laid;
import com.reiko.cars.client.custom.SeamFit.Step;
import com.reiko.cars.chassis.TrailerTest;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartPicker.Spot;
import com.reiko.cars.registry.ModParticles;
import com.reiko.cars.welding.GrinderItem;
import com.reiko.cars.welding.Seams;
import com.reiko.cars.welding.Seams.Aim;
import com.reiko.cars.welding.Seams.Cell;
import com.reiko.cars.welding.Torch;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * A custom car's seams as they look: chalked where a grinder in hand could go, a dark slit where one's been, and a weld where that's been
 * closed, neat or not, until it's ground flat; glowing for a while after. And the sparks and the light where someone's at work on one.
 */
public final class SeamLines {
    private static final ResourceLocation WHITE = ReikoCars.id("textures/misc/white.png");
    private static final RenderType GLOW = RenderType.entityTranslucentEmissive(ReikoCars.id("textures/misc/glow.png"));
    /** How far away they're drawn, and the chalk lines, in blocks. */
    private static final double SEEN = 40.0;
    private static final double CHALKED = 9.0;
    /** How far they stand off the metal, and how high one bead of a weld is, in pixels. */
    private static final float OFF = 0.12F;
    private static final float HIGH = 0.34F;
    /** How long a fresh weld glows, in ticks. */
    private static final float GLOWS = 90.0F;

    /** What a car's seams were when they were last drawn, and when each bit was last welded. */
    private static final class Seen {
        Metalwork work;
        final Map<Integer, Long> hot = new java.util.HashMap<>();

        /** What's changed since the last time was welded {@code now}. */
        void see(Metalwork work, long now) {
            if (this.work != null && this.work.equals(work)) {
                return;
            }
            for (Metalwork.Seam seam : Metalwork.Seam.values()) {
                for (int i = 0; this.work != null && i < (seam == Metalwork.Seam.JOINTS ? work.joints().length() : Metalwork.Seam.CELLS); i++) {
                    int is = work.cell(seam, i);
                    if (is >= Metalwork.POOR && !work.isSmooth(seam, i) && is != this.work.cell(seam, i)) {
                        hot.put(seam.ordinal() * Metalwork.Seam.MOST + i, now);
                    }
                }
            }
            this.work = work;
        }

        /** How hot the {@code i}th joint of a frame still is: 1 when it's just been welded, and 0 or less once it's cold. */
        float joint(int i, float now) {
            return 1.0F - (now - hot.getOrDefault(Metalwork.Seam.JOINTS.ordinal() * Metalwork.Seam.MOST + i, -1000L)) / GLOWS;
        }
    }

    private static final Map<Entity, Seen> SEEN_AT = new WeakHashMap<>();

    private SeamLines() {
    }

    /** In the pose the car's renderer was given: its position, not yet turned. */
    static void draw(CustomCar car, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, double distance) {
        Metalwork work = car.build().work();
        Player player = Minecraft.getInstance().player;
        boolean chalk = player != null && distance < CHALKED && player.getMainHandItem().getItem() instanceof GrinderItem && !player.isPassenger()
                && Seams.isWhole(car) && !Minecraft.getInstance().options.hideGui;
        if (distance > SEEN || !chalk && work.roof() == 0L && work.middle() == 0L && work.joints().isEmpty() || car.frame().bike && car.frame().design() == null || car.frame().isHalf()) {
            return;
        }
        long now = car.level().getGameTime();
        Seen seen = SEEN_AT.computeIfAbsent(car, key -> new Seen());
        seen.see(work, now);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        float tow = car.towPitch(partialTick);
        if (tow != 0.0F) {
            pose.mulPose(Axis.XP.rotationDegrees(tow));
        }
        Strips strips = new Strips(new Spot(Vec3.ZERO, 180.0F, 1.0 / 16.0, 0.0F, 0.0F, car.stance().body(partialTick)), pose.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE)), light);
        Aim aim = chalk ? WeldingHud.aimed() : null;
        if (car.frame().test() != null && !work.joints().isEmpty()) {
            boolean welder = player != null && distance < CHALKED && player.getMainHandItem().getItem() instanceof com.reiko.cars.welding.WelderItem && !player.isPassenger()
                    && !Minecraft.getInstance().options.hideGui;
            Aim at = welder ? WeldingHud.aimed() : null;
            for (int i = 0; i < work.joints().length(); i++) {
                float hot = seen.joint(i, now + partialTick);
                boolean on = at != null && at.on() == car && at.cell().seam() == Metalwork.Seam.JOINTS && at.cell().index() == i;
                if (hot > 0.0F || welder && work.cell(Metalwork.Seam.JOINTS, i) == Metalwork.CUT) {
                    strips.joint(car.frame().test(), i, color(hot, on), hot > 0.0F ? 0.03F : on ? 0.16F : 0.08F, hot > 0.0F && hot < 0.15F ? light : LightTexture.FULL_BRIGHT, car.layout());
                }
            }
        }
        for (Laid laid : SeamFit.of(car.layout())) {
            Cell cell = laid.cell();
            int is = work.cell(cell.seam(), cell.index());
            boolean on = aim != null && aim.on() == car && aim.cell().seam() == cell.seam() && aim.cell().index() == cell.index();
            float hot = Math.max(0.0F, 1.0F - (now + partialTick - seen.hot.getOrDefault(cell.seam().ordinal() * Metalwork.Seam.MOST + cell.index(), -1000L)) / GLOWS);
            int seed = cell.seam().ordinal() * 31 + cell.index() * 7;
            for (int i = 0; i < laid.steps().size(); i++) {
                Step step = laid.steps().get(i);
                if (is == Metalwork.CUT) {
                    strips.strip(step, 0.0F, 0.42F, OFF * 0.6F, 0x9AA0A8, light);
                    strips.strip(step, 0.0F, 0.24F, OFF, 0x08090B, light);
                } else if (is >= Metalwork.POOR && !work.isSmooth(cell.seam(), cell.index())) {
                    strips.bead(step, i, is, hot, seed);
                } else if (chalk && (laid.steps().size() < 6 || i % 3 != 2)) {
                    strips.strip(step, 0.0F, on ? 0.22F : 0.13F, OFF, on ? 0xFFD24A : 0xE9F1F4, on ? LightTexture.FULL_BRIGHT : light);
                }
            }
        }
        pose.popPose();
    }

    /** What color a frame's joint is marked in: glowing for as long as it's {@code hot}, and otherwise yellow if somebody's pointing at it. */
    private static int color(float hot, boolean on) {
        return hot > 0.0F ? Strips.mix(0x6A6E76, hot > 0.6F ? 0xFFE7A8 : 0xFF6A1E, Math.min(1.0F, hot * 1.6F)) : on ? 0xFFD24A : 0xF07A28;
    }

    /** The same for a trailer on a frame of somebody's own, in a pose that's as its model is: what there is still to weld on it, and what's just been. */
    static void draw(CustomTrailer trailer, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, double distance) {
        TrailerTest test = trailer.frame().test();
        if (test == null || distance > SEEN) {
            return;
        }
        Metalwork work = trailer.build().work();
        Player player = Minecraft.getInstance().player;
        boolean welder = player != null && distance < CHALKED && player.getMainHandItem().getItem() instanceof com.reiko.cars.welding.WelderItem && !player.isPassenger()
                && !Minecraft.getInstance().options.hideGui;
        long now = trailer.level().getGameTime();
        Seen seen = SEEN_AT.computeIfAbsent(trailer, key -> new Seen());
        seen.see(work, now);
        Aim at = welder ? WeldingHud.aimed() : null;
        VertexConsumer buffer = null;
        for (int i = 0; i < Math.min(test.welds.size(), work.joints().length()); i++) {
            float hot = seen.joint(i, now + partialTick);
            boolean on = at != null && at.on() == trailer && at.cell().index() == i;
            if (hot <= 0.0F && (!welder || work.cell(Metalwork.Seam.JOINTS, i) != Metalwork.CUT)) {
                continue;
            }
            buffer = buffer == null ? buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE)) : buffer;
            TrailerTest.Weld weld = test.welds.get(i);
            float off = hot > 0.0F ? 0.5F : on ? 0.44F : 0.32F; // (over the bead, once there is one)
            int color = 0xFF000000 | color(hot, on);
            int lit = hot > 0.0F && hot < 0.15F ? light : LightTexture.FULL_BRIGHT;
            for (int side = weld.twice() ? -1 : 1; side <= 1; side += 2) {
                for (int edge = weld.round() ? 0 : 1; edge < 4; edge += weld.round() ? 1 : 2) {
                    float[] a = weld.corner(edge, 0.0F, 0.0F, side);
                    float[] b = weld.corner((edge + 1) % 4, 0.0F, 0.0F, side);
                    // Two strips at right angles, that stand up from it as a bead does.
                    float[][] ups = {weld.corner(edge, 0.04F, off, side), weld.corner((edge + 1) % 4, 0.04F, off, side), weld.corner(edge, 0.04F, -off, side), weld.corner((edge + 1) % 4, 0.04F, -off, side)};
                    float[][] outs = {weld.corner(edge, off, 0.0F, side), weld.corner((edge + 1) % 4, off, 0.0F, side)};
                    float nx = (a[0] + b[0]) / 2.0F - weld.at()[0] * side;
                    float ny = (a[1] + b[1]) / 2.0F - weld.at()[1];
                    float nz = (a[2] + b[2]) / 2.0F - weld.at()[2];
                    float length = Math.max(0.01F, (float) Math.sqrt(nx * nx + ny * ny + nz * nz));
                    for (float[][] quad : new float[][][] {{ups[0], ups[1], outs[1], outs[0]}, {outs[0], outs[1], ups[3], ups[2]}}) {
                        for (float[] corner : quad) {
                            buffer.addVertex(pose.last(), -corner[0] / 16.0F, 1.5F - corner[1] / 16.0F, corner[2] / 16.0F).setColor(color).setUv(0.5F, 0.5F)
                                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(lit).setNormal(pose.last(), -nx / length, -ny / length, nz / length);
                        }
                    }
                }
            }
        }
    }

    /** Draws flat strips along a seam. */
    private record Strips(Spot spot, PoseStack.Pose pose, VertexConsumer buffer, int light) {
        /** All along {@code step}: {@code half} as wide to either side of a line {@code aside} of it, {@code off} the metal. */
        void strip(Step step, float aside, float half, float off, int color, int light) {
            quad(step, aside - half, off, aside + half, off, color, light, 0.0F);
        }

        /** Rings right round every weld at one of a frame's joints, on both sides, {@code off} the metal. */
        void joint(com.reiko.cars.chassis.FrameTest test, int joint, int color, float off, int light, com.reiko.cars.custom.Layout layout) {
            for (int side = test.design.joints.get(joint).isMiddle() ? 1 : -1; side <= 1; side += 2) {
                for (com.reiko.cars.chassis.FrameShape.Ring ring : com.reiko.cars.chassis.FrameShape.rings(test, joint, side)) {
                    float up = layout.rise(ring.at()[2]);
                    for (int i = 0; i < ring.corners(); i++) {
                        float[][] at = {ring.point(i, -0.03F, 0.24F + off), ring.point(i + 1, -0.03F, 0.24F + off), ring.point(i + 1, 0.26F, 0.04F + off), ring.point(i, 0.26F, 0.04F + off)};
                        float[] out = ring.round()[i];
                        Vec3 normal = spot.turned(out[0], out[1], out[2]).normalize();
                        for (float[] corner : at) {
                            Vec3 to = spot.toWorld(new float[] {corner[0], corner[1] + up, corner[2]});
                            buffer.addVertex(pose, (float) to.x, (float) to.y, (float) to.z).setColor(0xFF000000 | color).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                                    .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
                        }
                    }
                }
            }
        }

        /** One bead of a weld, the {@code i}th: like the last if whoever laid them was any good. */
        void bead(Step step, int i, int quality, float hot, int seed) {
            float rough = quality == Metalwork.PERFECT ? 0.0F : quality == Metalwork.GOOD ? 0.12F : quality == Metalwork.FAIR ? 0.32F : 0.62F;
            if (quality == Metalwork.POOR && noise(seed, i, 4) > 0.72F) {
                strip(step, 0.0F, 0.22F, OFF * 0.6F, 0x0B0C0E, light); // a hole in it
                return;
            }
            float wide = 0.46F * (1.0F + rough * noise(seed, i, 1));
            float high = HIGH * (1.0F + rough * noise(seed, i, 2));
            float aside = rough * 0.45F * noise(seed, i, 3);
            // Neat, it's bright, with blue or straw beside it where the heat went; a bad one is only gray and brown.
            int metal = quality >= Metalwork.GOOD ? i % 2 == 0 ? 0xC3C7CD : 0x969BA4 : i % 2 == 0 ? 0x9A958E : 0x6B6660;
            int color = mix(metal, hot > 0.6F ? 0xFFE7A8 : 0xFF6A1E, Math.min(1.0F, hot * 1.6F));
            int lit = hot > 0.15F ? LightTexture.FULL_BRIGHT : light;
            quad(step, aside - wide, OFF * 0.3F, aside, OFF + high, color, lit, -0.6F);
            quad(step, aside, OFF + high, aside + wide, OFF * 0.3F, color, lit, 0.6F);
            if (quality >= Metalwork.GOOD) {
                strip(step, aside, wide + 0.3F, OFF * 0.25F, quality == Metalwork.PERFECT ? 0x7F8FB4 : 0xA99A78, light);
            }
        }

        private static float noise(int seed, int i, int what) {
            int n = (seed * 73856093 ^ i * 19349663 ^ what * 83492791) * 1103515245 + 12345;
            return (n >>> 16 & 255) / 127.5F - 1.0F;
        }

        private static int mix(int a, int b, float t) {
            int out = 0;
            for (int shift = 0; shift <= 16; shift += 8) {
                out |= Math.round(Mth.lerp(t, a >> shift & 255, b >> shift & 255)) << shift;
            }
            return out;
        }

        private void quad(Step step, float leftAside, float leftOff, float rightAside, float rightOff, int color, int light, float leans) {
            float[] a = step.a();
            float[] b = step.b();
            float dx = b[0] - a[0];
            float dy = b[1] - a[1];
            float dz = b[2] - a[2];
            float length = Math.max(0.01F, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
            // Across it: at right angles to it and to the way the metal looks.
            float wx = step.ny() * dz / length;
            float wy = -step.nx() * dz / length;
            float wz = (step.nx() * dy - step.ny() * dx) / length;
            Vec3 normal = spot.turned(step.nx() + wx * leans, step.ny() + wy * leans, wz * leans).normalize();
            corner(a, wx, wy, wz, leftAside, step, leftOff, color, light, normal);
            corner(a, wx, wy, wz, rightAside, step, rightOff, color, light, normal);
            corner(b, wx, wy, wz, rightAside, step, rightOff, color, light, normal);
            corner(b, wx, wy, wz, leftAside, step, leftOff, color, light, normal);
        }

        private void corner(float[] at, float wx, float wy, float wz, float aside, Step step, float off, int color, int light, Vec3 normal) {
            Vec3 to = spot.toWorld(new float[] {at[0] + wx * aside + step.nx() * off, at[1] + wy * aside + step.ny() * off, at[2] + wz * aside});
            buffer.addVertex(pose, (float) to.x, (float) to.y, (float) to.z).setColor(0xFF000000 | color).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                    .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
        }
    }

    // ---------------------------------------------------------------- someone at work

    /** Sparks and smoke where anyone near is cutting or welding. */
    public static void tick(Minecraft minecraft) {
        RandomSource random = minecraft.level.random;
        for (Player player : minecraft.level.players()) {
            Torch torch = working(player);
            Aim aim = torch == null ? null : torch.touching();
            if (aim == null || player.distanceToSqr(minecraft.player) > 32.0 * 32.0) {
                continue;
            }
            Vec3 out = aim.out();
            Vec3 at = aim.inWorld().add(out.scale(0.03));
            boolean welds = torch.does() == Torch.Does.WELD || torch.does() == Torch.Does.MEND;
            // A grinder throws them all one way, off the edge of its disk; an arc spits them about.
            Vec3 side = player.getLookAngle().cross(new Vec3(0.0, 1.0, 0.0)).normalize();
            Vec3 thrown = side.scale(0.24).add(0.0, 0.05, 0.0).add(out.scale(0.1));
            for (int i = welds ? 3 : torch.does() == Torch.Does.SMOOTH ? 5 : 8; i > 0; i--) {
                double spread = welds ? 0.12 : 0.07;
                Vec3 way = (welds ? out.scale(0.09).add(0.0, 0.07, 0.0) : thrown.scale(0.6 + random.nextDouble() * 0.8))
                        .add((random.nextDouble() - 0.5) * 2.0 * spread, (random.nextDouble() - 0.5) * 2.0 * spread, (random.nextDouble() - 0.5) * 2.0 * spread);
                minecraft.level.addParticle(ModParticles.METAL_SPARK.get(), at.x, at.y, at.z, way.x, way.y, way.z);
            }
            if (random.nextInt(welds ? 3 : 7) == 0) {
                minecraft.level.addParticle(ParticleTypes.SMOKE, at.x, at.y + 0.03, at.z, out.x * 0.01, 0.02, out.z * 0.01);
            }
        }
    }

    @org.jetbrains.annotations.Nullable
    private static Torch working(Player player) {
        return player.isAlive() && player.isUsingItem() && player.getUseItem().getItem() instanceof com.reiko.cars.welding.HeldToolItem ? Torch.of(player) : null;
    }

    /** The light of every arc that's burning. */
    public static void drawArcs(RenderLevelStageEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || minecraft.level == null) {
            return;
        }
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        boolean any = false;
        for (Player player : minecraft.level.players()) {
            Torch torch = working(player);
            Aim aim = torch == null ? null : torch.touching();
            if (aim == null || torch.does() != Torch.Does.WELD && torch.does() != Torch.Does.MEND) {
                continue;
            }
            Vec3 to = aim.inWorld().add(aim.out().scale(0.07)).subtract(event.getCamera().getPosition());
            // (It flickers a little; never on and off, which some people can't take.)
            float size = 0.5F + 0.05F * Mth.sin((player.tickCount + event.getPartialTick().getGameTimeDeltaPartialTick(false)) * 1.7F);
            PoseStack pose = event.getPoseStack();
            pose.pushPose();
            pose.translate(to.x, to.y, to.z);
            pose.mulPose(event.getCamera().rotation());
            VertexConsumer buffer = buffers.getBuffer(GLOW);
            for (float half : new float[] {size, size * 0.35F}) {
                int color = half == size ? 0x90A8D0FF : 0xF0F4FAFF;
                for (int i = 0; i < 4; i++) {
                    float x = i == 0 || i == 3 ? -1.0F : 1.0F;
                    float y = i < 2 ? -1.0F : 1.0F;
                    buffer.addVertex(pose.last(), x * half, y * half, 0.0F).setColor(color).setUv((x + 1.0F) / 2.0F, (1.0F - y) / 2.0F).setOverlay(OverlayTexture.NO_OVERLAY)
                            .setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(), 0.0F, 1.0F, 0.0F);
                }
            }
            pose.popPose();
            any = true;
        }
        if (any) {
            buffers.endBatch(GLOW);
        }
    }
}
