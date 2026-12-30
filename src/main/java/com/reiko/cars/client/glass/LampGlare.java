package com.reiko.cars.client.glass;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.client.wiring.GadgetGlare;
import com.reiko.cars.client.wiring.PanelView;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.glass.LampCells;
import com.reiko.cars.glass.LampDesign;
import com.reiko.cars.glass.LampShapes;
import com.reiko.cars.glass.LampState;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Vector3f;

/** The glow round the lights people have built themselves, in the dark: as bright as they are, in the color they are. */
public final class LampGlare {
    private static final double FAR = 64.0;

    private LampGlare() {
    }

    /** Draws it, in the pose the model's in: the car's nose toward -z, its foot at zero. */
    public static void draw(CustomCar car, float partialTick, PoseStack pose, MultiBufferSource buffers, double distance) {
        float dark = 1.0F - car.daylight();
        if (distance > FAR || dark < 0.1F || !own(car, PartSlot.HEADLIGHTS) && !own(car, PartSlot.TAILLIGHTS)) {
            return;
        }
        LampState now = LampClock.of(car, partialTick);
        Layout layout = car.layout();
        pose.pushPose();
        PanelView.toLayout(car, partialTick, pose);
        VertexConsumer consumer = buffers.getBuffer(GadgetGlare.GLOW);
        for (Layout.Piece piece : layout.pieces) {
            if (piece.fitted == null || !(piece.fitted.part().design() instanceof LampDesign design)) {
                continue;
            }
            for (LampShapes.Spot spot : LampShapes.spots(design, piece.mesh.model)) {
                int damaged = design.rear ? spot.right() ? com.reiko.cars.car.CarDamage.REAR_RIGHT : com.reiko.cars.car.CarDamage.REAR_LEFT
                        : spot.right() ? com.reiko.cars.car.CarDamage.FRONT_RIGHT : com.reiko.cars.car.CarDamage.FRONT_LEFT;
                if (car.condition().damage().lightBroken(damaged)) {
                    continue;
                }
                float[] sum = new float[4];
                add(design, spot.right(), now, sum);
                if (sum[3] > 0.02F) {
                    int color = Math.round(sum[0] / sum[3]) << 16 | Math.round(sum[1] / sum[3]) << 8 | Math.round(sum[2] / sum[3]);
                    float bright = Math.min(1.0F, sum[3]);
                    float[] at = piece.fitted(spot.x(), spot.y(), spot.z());
                    GadgetGlare.flare(pose.last(), consumer, new Vector3f(layout.point(piece, at[0], at[1], at[2])), spot.size() * (design.beam() > 0.0F ? 1.5F : 1.05F), color,
                            (design.rear ? 0.2F : 0.3F) * bright * dark);
                }
            }
        }
        pose.popPose();
    }

    private static boolean own(CustomCar car, PartSlot slot) {
        return car.build().part(slot) != null && car.build().part(slot).design() instanceof LampDesign;
    }

    /** What all of one lens's light comes to: red, green and blue, and how much of it there is, which is 1 for a board that's lit all over. */
    private static void add(LampDesign design, boolean right, LampState now, float[] sum) {
        // (Every third lamp will do, to go by.)
        int cols = design.fit.cols;
        int rows = design.fit.rows;
        for (int y = 1; y < rows; y += 2) {
            for (int x = y / 2 % 2; x < cols; x += 2) {
                if (design.cells.kind(x, y) == LampCells.Kind.NONE || !design.outline.holds((x + 0.5F) / cols, (y + 0.5F) / rows)) {
                    continue;
                }
                int tag = design.tag(x, y, 0, right);
                float bright = design.lit(tag, now) * 6.0F / (cols * rows);
                int rgb = design.shine(tag, now);
                sum[0] += (rgb >> 16 & 255) * bright;
                sum[1] += (rgb >> 8 & 255) * bright;
                sum[2] += (rgb & 255) * bright;
                sum[3] += bright;
            }
        }
    }
}
