package com.reiko.cars.client.wiring;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.wiring.Device;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** The light that comes off what's wired up: a beacon's two beams going round, a spotlight's, and the glare of strobes going off. */
public final class GadgetGlare {
    private static final double FAR = 72.0;
    /** How far a beacon turns in a tick, in radians. */
    private static final float TURNS = 0.42F;
    /** As lightning's drawn, but without hiding what's behind it: smoke would end in a straight line where a beam crosses it. */
    private static final RenderType GLOW = RenderType.create("reikocars_gadget_glow", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536, false, false,
            RenderType.CompositeState.builder().setShaderState(RenderStateShard.RENDERTYPE_LIGHTNING_SHADER).setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE).createCompositeState(false));

    private GadgetGlare() {
    }

    /** Whether the lamp of {@code part} at ({@code x}, {@code z}) on {@code car} is on right now: strobes go off two and two, twice each. */
    public static boolean isLit(CustomCar car, CustomPart part, float x, float z) {
        if (!car.isPowered(Device.LIGHTS)) {
            return false;
        }
        if (!part.is("glight_strobe")) {
            return true;
        }
        int beat = (int) (car.level().getGameTime() % 14L);
        return x < 0.0F == z < 0.0F ? beat == 0 || beat == 3 : beat == 7 || beat == 10;
    }

    /** Draws it, in the pose the model's in: the car's nose toward -z, its foot at zero. */
    public static void draw(CustomCar car, float partialTick, PoseStack pose, MultiBufferSource buffers, double distance) {
        if (distance > FAR || !car.isPowered(Device.LIGHTS)) {
            return;
        }
        CustomPart part = car.build().part(PartSlot.GADGET_LIGHTS);
        if (part.is("glight_rock")) {
            return; // (that's on the ground: see Underglow)
        }
        // By day there's little of it to see.
        float dark = 1.0F - 0.8F * car.daylight();
        Layout layout = car.layout();
        pose.pushPose();
        PanelView.toLayout(car, partialTick, pose);
        VertexConsumer consumer = buffers.getBuffer(GLOW);
        float time = car.level().getGameTime() % 24000L + partialTick;
        for (Layout.Piece piece : layout.pieces) {
            if (piece.slot != PartSlot.GADGET_LIGHTS) {
                continue;
            }
            switch (part.id()) {
                case "glight_beacon" -> {
                    Vector3f lamp = new Vector3f(layout.point(piece, 0.0F, 1.7F, 0.0F));
                    for (int side = 0; side < 2; side++) {
                        float turned = time * TURNS + side * Mth.PI;
                        beam(pose.last(), consumer, lamp, new Vector3f(Mth.cos(turned), 0.0F, Mth.sin(turned)), 1.1F, 34.0F, 8.5F, 0xFFA428, 0.62F * dark);
                    }
                    flare(pose.last(), consumer, lamp, 4.6F, 0xFFA428, 0.22F * dark);
                }
                case "glight_search" -> beam(pose.last(), consumer, new Vector3f(layout.point(piece, 0.0F, 2.1F, -2.4F)), new Vector3f(0.0F, -0.035F, -1.0F).normalize(),
                        1.4F, 150.0F, 26.0F, 0xF4F1E2, 0.42F * dark);
                default -> {
                    if (isLit(car, part, piece.isMirrored() ? 0.0F : layout.point(piece, 0.0F, 0.0F, 0.0F)[0], layout.point(piece, 0.0F, 0.0F, 0.0F)[2])) {
                        flare(pose.last(), consumer, new Vector3f(layout.point(piece, 0.0F, 0.0F, -0.6F)), 9.0F, 0xE8F0FF, 0.2F + 0.35F * dark);
                    }
                }
            }
        }
        pose.popPose();
    }

    /**
     * A beam of light, {@code r0} round where it starts and {@code r1} at the end of {@code length}, where it's faded away. It's a flat one that
     * always faces whoever's looking, brightest down the middle, since the sides of a cone would show.
     */
    private static void beam(PoseStack.Pose pose, VertexConsumer consumer, Vector3f from, Vector3f way, float r0, float length, float r1, int color, float alpha) {
        Vector3f eye = pose.pose().invert(new Matrix4f()).transformPosition(new Vector3f());
        Vector3f side = new Vector3f(way).cross(eye.sub(from));
        if (side.lengthSquared() < 1.0E-4F) {
            return; // (looking right down it)
        }
        side.normalize();
        for (int i = 0; i < ALONG; i++) {
            float near = (float) (i * i) / (ALONG * ALONG);
            float far = (float) ((i + 1) * (i + 1)) / (ALONG * ALONG);
            for (int k = -ACROSS; k < ACROSS; k++) {
                Vector3f[] at = {along(from, way, side, length, r0, r1, near, k), along(from, way, side, length, r0, r1, near, k + 1),
                        along(from, way, side, length, r0, r1, far, k + 1), along(from, way, side, length, r0, r1, far, k)};
                float[] bright = {bright(near, k), bright(near, k + 1), bright(far, k + 1), bright(far, k)};
                for (int c = 0; c < 8; c++) {
                    int corner = c < 4 ? c : 7 - c;
                    point(pose, consumer, at[corner], color, bright[corner] * alpha);
                }
            }
        }
    }

    private static final int ALONG = 6;
    private static final int ACROSS = 4;

    private static Vector3f along(Vector3f from, Vector3f way, Vector3f side, float length, float r0, float r1, float far, int across) {
        return new Vector3f(from).add(new Vector3f(way).mul(length * far)).add(new Vector3f(side).mul(Mth.lerp(far, r0, r1) * across / ACROSS));
    }

    /** How bright a beam is that {@code far} along it, 0 to 1, and that far off its middle. */
    private static float bright(float far, int across) {
        float off = 1.0F - (float) (across * across) / (ACROSS * ACROSS);
        return off * off * (1.0F - far) * (1.0F - far);
    }

    private static Vector3f rim(Vector3f side, Vector3f up, int i, int sides) {
        float round = i * Mth.TWO_PI / sides;
        return new Vector3f(side).mul(Mth.cos(round)).add(new Vector3f(up).mul(Mth.sin(round)));
    }

    /** A soft ball of light round a lamp: three discs through each other. */
    private static void flare(PoseStack.Pose pose, VertexConsumer consumer, Vector3f at, float r, int color, float alpha) {
        int sides = 12;
        for (int plane = 0; plane < 3; plane++) {
            Vector3f side = plane == 0 ? new Vector3f(1, 0, 0) : plane == 1 ? new Vector3f(0, 1, 0) : new Vector3f(0, 0, 1);
            Vector3f up = plane == 0 ? new Vector3f(0, 1, 0) : plane == 1 ? new Vector3f(0, 0, 1) : new Vector3f(1, 0, 0);
            for (int i = 0; i < sides; i++) {
                Vector3f a = new Vector3f(at).add(rim(side, up, i, sides).mul(r));
                Vector3f b = new Vector3f(at).add(rim(side, up, i + 1, sides).mul(r));
                for (Vector3f[] face : new Vector3f[][] {{at, a, b, b}, {at, b, a, a}}) {
                    for (Vector3f corner : face) {
                        point(pose, consumer, corner, color, corner == at ? alpha : 0.0F);
                    }
                }
            }
        }
    }

    private static void point(PoseStack.Pose pose, VertexConsumer consumer, Vector3f at, int color, float alpha) {
        consumer.addVertex(pose, at.x, at.y, at.z).setColor((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, alpha);
    }
}
