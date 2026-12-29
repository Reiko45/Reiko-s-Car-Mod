package com.reiko.cars.client.custom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.wild.JetRun;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

/**
 * What comes out of a jet: a hot glow down the pipe while it's lit, and with the throttle open a long flame, blue where it leaves and
 * orange where it's burning out, with a row of bright knots down the middle of it from an afterburner.
 */
final class JetFlame {
    private static final int ROUND = 14;
    private static final int ALONG = 22;

    private JetFlame() {
    }

    /** Draws it, in the pose the model's in, in the world's blocks: the car's nose toward -z, its foot at zero. */
    static void draw(CustomCar car, float partialTick, PoseStack pose, MultiBufferSource buffers) {
        CustomPart part = car.build().part(PartSlot.JET);
        float spool = part == null ? 0.0F : car.jet().spool(partialTick);
        if (spool <= 0.02F) {
            return;
        }
        float push = car.jet().push(partialTick);
        boolean after = part.stat("after") > 0.0F;
        boolean pulse = part.is("jet_pulse");
        float time = car.tickCount + partialTick;
        // (Never the same length twice; a pulse jet's goes off like a machine gun.)
        float flicker = 1.0F + 0.06F * Mth.sin(time * 2.9F) + 0.05F * Mth.sin(time * 7.3F + 1.0F) + (pulse ? 0.16F * Mth.sin(time * 5.1F) : 0.0F);
        VertexConsumer consumer = buffers.getBuffer(RenderType.lightning());
        for (float[] nozzle : JetRun.nozzles(car.layout())) {
            float x = nozzle[0] / 16.0F;
            float y = nozzle[1] / 16.0F;
            float z = nozzle[2] / 16.0F;
            float r = nozzle[3] / 16.0F;
            pose.pushPose();
            pose.translate(x, y, z);
            // The pipe, red hot inside.
            disc(pose, consumer, r * 0.92F, -0.06F, after ? 0xFFB070 : 0xFF8A3C, 0.75F * spool);
            if (push > 0.03F) {
                float length = (part.stat("blast") * 0.34F + r * 5.0F) * (0.25F + 0.75F * push) * flicker;
                int hot = after ? 0x8FB4FF : pulse ? 0xFFC27A : 0xA9C6FF;
                int cool = after ? 0xFF7A2E : 0xFF6A1E;
                flame(pose, consumer, r * 1.05F, length, hot, cool, 0.34F * push, 0.0F, time);
                flame(pose, consumer, r * 0.74F, length * 0.78F, hot, cool, 0.45F * push, 0.0F, time + 9.0F);
                flame(pose, consumer, r * 0.42F, length * 0.55F, 0xF2F6FF, after ? 0xC59BFF : 0xFFD9A0, 0.75F * push, after ? 0.55F : 0.0F, time + 4.0F);
            }
            pose.popPose();
        }
    }

    /** One skin of the flame: a tube that swells a little and then tapers off to nothing, {@code knots} of it pinched and let go again. */
    private static void flame(PoseStack pose, VertexConsumer consumer, float radius, float length, int hot, int cool, float alpha, float knots, float time) {
        PoseStack.Pose last = pose.last();
        float gap = radius * 5.2F;
        for (int i = 0; i < ALONG; i++) {
            float a = i / (float) ALONG;
            float b = (i + 1) / (float) ALONG;
            for (int j = 0; j < ROUND; j++) {
                float from = j * Mth.TWO_PI / ROUND;
                float to = (j + 1) * Mth.TWO_PI / ROUND;
                point(last, consumer, radius, length, a, from, hot, cool, alpha, knots, gap, time);
                point(last, consumer, radius, length, a, to, hot, cool, alpha, knots, gap, time);
                point(last, consumer, radius, length, b, to, hot, cool, alpha, knots, gap, time);
                point(last, consumer, radius, length, b, from, hot, cool, alpha, knots, gap, time);
            }
        }
    }

    private static void point(PoseStack.Pose pose, VertexConsumer consumer, float radius, float length, float along, float round, int hot, int cool, float alpha, float knots,
            float gap, float time) {
        float z = along * length;
        float wide = (1.0F + 0.55F * along) * (float) Math.pow(1.0F - along, 0.62) * (1.0F + 0.05F * Mth.sin(z * 9.0F - time * 1.9F + round * 2.0F));
        float bright = 1.0F - along;
        if (knots > 0.0F) {
            float knot = Mth.cos(z / gap * Mth.TWO_PI) * (1.0F - along);
            wide *= 1.0F - knots * 0.5F * knot;
            bright *= 1.0F + knots * knot;
        }
        float mix = Mth.clamp(along * 1.7F, 0.0F, 1.0F);
        int color = mix(hot, cool, mix);
        float shown = Mth.clamp(alpha * bright, 0.0F, 1.0F);
        consumer.addVertex(pose, Mth.cos(round) * radius * wide, Mth.sin(round) * radius * wide, z).setColor((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F,
                (color & 255) / 255.0F, shown);
    }

    private static void disc(PoseStack pose, VertexConsumer consumer, float radius, float z, int color, float alpha) {
        PoseStack.Pose last = pose.last();
        float red = (color >> 16 & 255) / 255.0F;
        float green = (color >> 8 & 255) / 255.0F;
        float blue = (color & 255) / 255.0F;
        for (int j = 0; j < ROUND; j += 2) {
            float a = j * Mth.TWO_PI / ROUND;
            float b = (j + 1) * Mth.TWO_PI / ROUND;
            float c = (j + 2) * Mth.TWO_PI / ROUND;
            consumer.addVertex(last, 0.0F, 0.0F, z).setColor(1.0F, 0.95F, 0.8F, alpha);
            for (float at : new float[] {a, b, c}) {
                consumer.addVertex(last, Mth.cos(at) * radius, Mth.sin(at) * radius, z).setColor(red, green, blue, alpha * 0.7F);
            }
        }
    }

    private static int mix(int from, int to, float share) {
        int r = (int) Mth.lerp(share, from >> 16 & 255, to >> 16 & 255);
        int g = (int) Mth.lerp(share, from >> 8 & 255, to >> 8 & 255);
        int b = (int) Mth.lerp(share, from & 255, to & 255);
        return r << 16 | g << 8 | b;
    }
}
