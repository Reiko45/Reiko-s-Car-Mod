package com.reiko.cars.client.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.client.wiring.GadgetGlare;
import com.reiko.cars.client.wiring.PanelView;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import java.util.List;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** The light that comes off lamps that flash: its glare, the beams of the ones that turn, and what it does to the road at night. */
final class FlasherGlare {
    private static final ResourceLocation WHITE = ReikoCars.id("textures/misc/white.png");
    private static final double FAR = 192.0;
    private static final double BEAMS_FAR = 96.0;
    private static final double GROUND_FAR = 40.0;
    /** How far from the car it lights up the ground, in blocks, and how many tiles there are to a block. */
    private static final int REACH = 6;
    private static final int PIECES = 2;

    private FlasherGlare() {
    }

    /** Draws the glare, in the pose the model's in: the car's nose toward -z, its foot at zero. */
    static void draw(CustomCar car, List<Flashers.Lamp> lamps, float partialTick, PoseStack pose, MultiBufferSource buffers, double distance) {
        if (lamps.isEmpty() || distance > FAR || !car.duty().isFlashing()) {
            return;
        }
        Flashers flashers = Flashers.of(car, partialTick);
        float dark = 1.0F - 0.75F * car.daylight();
        pose.pushPose();
        PanelView.toLayout(car, partialTick, pose);
        VertexConsumer consumer = buffers.getBuffer(GadgetGlare.GLOW);
        Vector3f eye = pose.last().pose().invert(new Matrix4f()).transformPosition(new Vector3f());
        float grown = 1.0F + (float) distance / 40.0F; // (a lamp that's flashing carries: from far off it's all there is to see)
        for (Flashers.Lamp lamp : lamps) {
            Vector3f at = new Vector3f(lamp.x(), lamp.y(), lamp.z());
            int color = flashers.color(lamp.slot(), lamp.x());
            float bright;
            if (flashers.isBar(lamp.slot()) && flashers.turns()) {
                float turned = flashers.turned(lamp.x());
                Vector3f way = new Vector3f(Mth.sin(turned), 0.0F, -Mth.cos(turned));
                Vector3f to = new Vector3f(eye).sub(at).normalize();
                float faces = Math.max(0.0F, to.dot(way));
                bright = 0.25F + 1.1F * faces * faces * faces * faces * faces * faces;
                if (distance < BEAMS_FAR) {
                    boolean pod = flashers.beat() == Flashers.PODS;
                    GadgetGlare.beam(pose.last(), consumer, at, way, pod ? 0.8F : 1.4F, pod ? 34.0F : 62.0F, pod ? 7.0F : 13.0F, color, (pod ? 0.30F : 0.48F) * dark);
                }
            } else {
                bright = flashers.bright(lamp.slot(), lamp.x(), lamp.nx(), lamp.nz());
                // (One that looks the other way isn't seen, but for what comes round the edges.)
                Vector3f to = new Vector3f(eye).sub(at).normalize();
                float faces = lamp.nx() * lamp.nx() + lamp.nz() * lamp.nz() < 0.1F ? 1.0F : to.x * lamp.nx() + to.z * lamp.nz();
                bright *= Mth.clamp(0.45F + faces, 0.12F, 1.0F);
            }
            if (bright > 0.02F) {
                GadgetGlare.flare(pose.last(), consumer, at, lamp.size() * grown, color, Math.min(0.85F, bright * (0.14F + 0.42F * dark)));
                GadgetGlare.flare(pose.last(), consumer, at, lamp.size() * 0.4F * grown, 0xFFFFFF, Math.min(0.5F, bright * 0.22F));
            }
        }
        pose.popPose();
    }

    /** Lights up the ground round {@code car}. {@code pose} is at the car's place, not turned. */
    static void drawOnGround(CustomCar car, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, double distance) {
        if (distance > GROUND_FAR || !car.duty().isFlashing()) {
            return;
        }
        Level level = car.level();
        float light = Math.max(car.daylight(), 0.7F * level.getBrightness(LightLayer.BLOCK, car.blockPosition().above()) / 15.0F);
        float strength = 0.55F * (1.0F - light) * (float) Math.min(1.0, (GROUND_FAR - distance) / 8.0);
        if (strength < 0.02F) {
            return;
        }
        Flashers flashers = Flashers.of(car, partialTick);
        PartSlot from = flashers.isBar(PartSlot.LIGHT_BAR) ? PartSlot.LIGHT_BAR : car.build().slots().stream()
                .filter(slot -> car.build().part(slot).stat("emergency") > 0.0F).findFirst().orElse(PartSlot.LIGHT_BAR);
        float[][] sides = new float[2][]; // what each side's lamps give out just now
        float half = car.frame().width * 0.7F;
        for (int side = 0; side < 2; side++) {
            float x = side == 0 ? -half : half;
            int color = flashers.color(from, x);
            sides[side] = new float[] {(color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, flashers.bright(from, x, 0.0F, -1.0F),
                    flashers.turned(x)};
        }
        boolean turns = flashers.isBar(from) && flashers.turns();
        double cx = Mth.lerp(partialTick, car.xOld, car.getX());
        double cy = Mth.lerp(partialTick, car.yOld, car.getY());
        double cz = Mth.lerp(partialTick, car.zOld, car.getZ());
        float sin = Mth.sin(yaw * Mth.DEG_TO_RAD);
        float cos = Mth.cos(yaw * Mth.DEG_TO_RAD);
        VertexConsumer consumer = buffers.getBuffer(RenderType.eyes(WHITE));
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int[] colors = new int[4];
        for (int bx = Mth.floor(cx) - REACH; bx <= Mth.floor(cx) + REACH; bx++) {
            for (int bz = Mth.floor(cz) - REACH; bz <= Mth.floor(cz) + REACH; bz++) {
                double ground = Underglow.ground(level, at.set(bx, 0, bz), cy);
                if (Double.isNaN(ground)) {
                    continue;
                }
                for (int piece = 0; piece < PIECES * PIECES; piece++) {
                    double x = bx - cx + (double) (piece % PIECES) / PIECES;
                    double z = bz - cz + (double) (piece / PIECES) / PIECES;
                    boolean any = false;
                    for (int i = 0; i < 4; i++) {
                        double dx = x + (i >= 2 ? 1.0 / PIECES : 0.0);
                        double dz = z + (i == 1 || i == 2 ? 1.0 / PIECES : 0.0);
                        colors[i] = shone(sides, turns, (float) (-dx * cos - dz * sin), (float) (dx * sin - dz * cos), strength);
                        any |= colors[i] != 0;
                    }
                    for (int i = 0; any && i < 4; i++) {
                        consumer.addVertex(pose.last(), (float) (x + (i >= 2 ? 1.0 / PIECES : 0.0)), (float) (ground - cy + 0.014), (float) (z + (i == 1 || i == 2 ? 1.0 / PIECES : 0.0)))
                                .setColor(0xFF000000 | colors[i]).setUv(0.5F, 0.5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                                .setNormal(pose.last(), 0.0F, 1.0F, 0.0F);
                    }
                }
            }
        }
    }

    /** What color the ground is ({@code x}, {@code z}) blocks from the car's middle, to its right and behind it. */
    private static int shone(float[][] sides, boolean turns, float x, float z, float strength) {
        float away = Mth.sqrt(x * x + z * z);
        float fall = Math.max(0.0F, 1.0F - away / (REACH - 0.5F));
        float r = 0.0F;
        float g = 0.0F;
        float b = 0.0F;
        for (float[] side : sides) {
            boolean left = side == sides[0];
            float k;
            if (turns) {
                float faces = away < 0.1F ? 0.0F : Math.max(0.0F, (x * Mth.sin(side[4]) - z * Mth.cos(side[4])) / away);
                k = faces * faces * faces * faces;
            } else {
                k = side[3] * Mth.clamp(0.5F + (left ? -x : x) * 0.35F, 0.0F, 1.0F);
            }
            k *= fall * fall * strength;
            r += side[0] * k;
            g += side[1] * k;
            b += side[2] * k;
        }
        return (int) (Math.min(1.0F, r) * 255.0F) << 16 | (int) (Math.min(1.0F, g) * 255.0F) << 8 | (int) (Math.min(1.0F, b) * 255.0F);
    }
}
