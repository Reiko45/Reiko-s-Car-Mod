package com.reiko.cars.chassis;

import com.reiko.cars.custom.BikeShell;
import com.reiko.cars.custom.BikeStance;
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
        FRONT_SPRING(8.0F, true), REAR_SPRING(8.0F, true), FRONT_ARM(7.0F, true), REAR_ARM(7.0F, true), ENGINE(8.0F, true), SEAT(9.0F, true), RADIATOR(9.0F, false),
        /** On a motorcycle: the bottom and the top of its steering head, its engine's two ends, the seat's two ends, and either the back axle, or what the swingarm turns on and the top of its springs. */
        HEAD_LOW(2.4F, true), HEAD_TOP(2.4F, true), ENGINE_FRONT(4.6F, true), ENGINE_BACK(4.6F, true), SADDLE_FRONT(3.4F, true), SADDLE_BACK(3.8F, true), AXLE(2.4F, true), PIVOT(3.0F, true),
        SHOCK(3.6F, true),
        /** On a big rig: what a trailer's pin drops into. */
        FIFTH_WHEEL(8.0F, true);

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
        if (frame.bikeShell != null) {
            return ofBike(frame.bikeShell);
        }
        float[] front = top(frame, "front_suspension", frame.track);
        float[] rear = top(frame, "rear_suspension", frame.rearTrack);
        out.add(new Mount(What.FRONT_SPRING, front[0], front[1], frame.frontAxle));
        out.add(new Mount(What.REAR_SPRING, rear[0], rear[1], frame.rearAxle));
        out.add(new Mount(What.FRONT_ARM, 4.2F, frame.radius - 0.4F, frame.frontAxle));
        out.add(new Mount(What.REAR_ARM, 4.2F, frame.radius - 0.4F, frame.rearAxle));
        boolean heavy = frame.type.isHeavyFrame();
        if (heavy) { // (it may have two axles back there: each has springs of its own)
            List<FrameKind.Place> axles = frame.places("rear_suspension");
            out.set(1, new Mount(What.REAR_SPRING, rear[0], rear[1], axles.getFirst().z()));
            out.set(3, new Mount(What.REAR_ARM, 4.2F, frame.radius - 0.4F, axles.getFirst().z()));
            for (FrameKind.Place axle : axles.subList(1, axles.size())) {
                out.add(new Mount(What.REAR_SPRING, rear[0], rear[1], axle.z()));
                out.add(new Mount(What.REAR_ARM, 4.2F, frame.radius - 0.4F, axle.z()));
            }
            if (frame.rearType.isRigFrame()) {
                out.add(new Mount(What.FIFTH_WHEEL, 5.0F, frame.radius + 7.0F, frame.places("fifth_wheel").getFirst().z()));
            }
        }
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

    private static List<Mount> ofBike(BikeShell shell) {
        BikeStance is = shell.stance;
        List<Mount> out = new ArrayList<>();
        float[][] head = is.head();
        out.add(new Mount(What.HEAD_LOW, 0.0F, head[0][0], head[0][1]));
        out.add(new Mount(What.HEAD_TOP, 0.0F, head[1][0], head[1][1]));
        out.add(new Mount(What.ENGINE_FRONT, 1.9F, is.gy + 0.5F, is.down + 0.3F));
        out.add(new Mount(What.ENGINE_BACK, 1.9F, is.gy + 0.4F, is.pivotZ - 1.4F));
        out.add(new Mount(What.SADDLE_FRONT, 1.5F, is.pan(is.seatFrom + 1.0F) - 0.5F, is.seatFrom + 1.0F));
        float back = is.seatTo - Math.min(1.6F, (is.seatTo - is.seatFrom) * 0.2F);
        out.add(new Mount(What.SADDLE_BACK, 1.5F, is.pan(back) - 0.5F, back));
        if (is.hard) {
            out.add(new Mount(What.AXLE, is.rear.width() / 2.0F + 0.85F, is.rear.radius(), is.rearAxle));
        } else {
            out.add(new Mount(What.PIVOT, 2.6F, is.pivotY, is.pivotZ));
            float[] twin = shell.springTop(true);
            out.add(new Mount(What.SHOCK, twin[0], twin[1], twin[2]));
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
