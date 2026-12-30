package com.reiko.cars.chassis;

import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartMesh;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/**
 * What a frame has to hold up, and where: each on the car's right (and on its left as well), in the car's pixels. Short legs run from each
 * to the nearest tubes, if any are near enough.
 */
public record Mount(What what, float x, float y, float z) {
    public enum What {
        FRONT_SPRING(8.0F, true), REAR_SPRING(8.0F, true), FRONT_ARM(7.0F, true), REAR_ARM(7.0F, true), ENGINE(8.0F, true), SEAT(9.0F, true), RADIATOR(9.0F, false);

        /** How long its legs can be, in pixels, and whether a car's no good without them. */
        public final float reach;
        public final boolean needed;

        What(float reach, boolean needed) {
            this.reach = reach;
            this.needed = needed;
        }

        public Component displayName() {
            return Component.translatable("chassis.reikocars.mount." + name().toLowerCase(Locale.ROOT));
        }
    }

    /** Everything there is to hold up on {@code frame}. */
    public static List<Mount> of(FrameKind frame) {
        List<Mount> out = new ArrayList<>();
        float[] front = top(frame, "front_suspension", frame.track);
        float[] rear = top(frame, "rear_suspension", frame.rearTrack);
        out.add(new Mount(What.FRONT_SPRING, front[0], front[1], frame.frontAxle));
        out.add(new Mount(What.REAR_SPRING, rear[0], rear[1], frame.rearAxle));
        out.add(new Mount(What.FRONT_ARM, 4.2F, frame.radius - 0.4F, frame.frontAxle));
        out.add(new Mount(What.REAR_ARM, 4.2F, frame.radius - 0.4F, frame.rearAxle));
        FrameKind.Place engine = frame.places("engine").getFirst();
        out.add(new Mount(What.ENGINE, 3.9F, engine.y() + 1.9F, engine.z()));
        for (float[] hips : frame.seats) {
            if (hips[0] > 0.0F) {
                out.add(new Mount(What.SEAT, hips[0], frame.floor - 0.4F, hips[2]));
            }
        }
        if (!frame.places("radiator").isEmpty()) {
            FrameKind.Place radiator = frame.places("radiator").getFirst();
            out.add(new Mount(What.RADIATOR, 5.4F, radiator.y() + 0.6F, radiator.z()));
        }
        return out;
    }

    /** Where the top of a spring is on an axle whose wheels are {@code track} out: how far out, and how high. */
    private static float[] top(FrameKind frame, String place, float track) {
        FrameKind.Place at = frame.places(place).getFirst();
        PartMesh mesh = PartMesh.of("suspension_stock", at.model());
        double sum = 0.0;
        int count = 0;
        for (int i = 0; i < mesh.corners.length; i += 3) {
            if (mesh.corners[i + 1] > mesh.max[1] - 0.5F) {
                sum += Math.abs(mesh.corners[i]);
                count++;
            }
        }
        float x = (float) (sum / Math.max(1, count));
        // (As far in from the wheel as it was.)
        return new float[] {Math.max(3.0F, x + (track - mesh.max[0] - 0.6F) * 0.7F), at.y() + mesh.max[1] + 0.3F};
    }
}
