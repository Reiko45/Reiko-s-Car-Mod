package com.reiko.cars.grips;

import net.minecraft.util.Mth;

/**
 * How big everything on a steering wheel or a gear lever of somebody's own is, in the model's pixels (one's six and a quarter centimeters). A wheel's measured in
 * its own plane, as whoever's driving sees it: x to the right, y up and z towards them, with the middle of its rim at zero. Which way round is in degrees, clockwise from the top.
 */
public final class GripForm {
    /** Model pixels to the centimeter. */
    private static final float FINE = 1.0F / 6.25F;
    /** How far it is from one place that the rim's shape is set at to the next, and between spokes. */
    public static final float STEP = 180.0F / (Choice.OUTS - 1);
    public static final float SPOKE_STEP = 180.0F / (Choice.SPOKE_PLACES - 1);
    /** Where each part of the rim that's covered separately ends. */
    private static final float[] ZONE_ENDS = {26.0F, 64.0F, 116.0F, 154.0F, 180.0F};
    /** How far behind the wheel paddles are. */
    static final float PADDLE_BACK = 0.62F;

    private GripForm() {
    }

    public static int centimeters(int size) {
        return 26 + size * 2;
    }

    /** How thick the rim is, all the way through. */
    public static int millimeters(int thick) {
        return 20 + thick * 2;
    }

    static int centimeters(GripDesign design) {
        return centimeters(design.get(Choice.SIZE));
    }

    /** How far out the rim is that way, as a share of how far it'd be if it were round. */
    public static float share(int out) {
        return 0.56F + out * 0.02F;
    }

    public static int out(float share) {
        return Mth.clamp(Math.round((share - 0.56F) / 0.02F), 0, Choice.OUT_0.most);
    }

    /** The radius of the biggest circle there could be in it. */
    public static float radius(GripDesign design) {
        return centimeters(design) / 2.0F * FINE;
    }

    /** How far out the middle of the rim is, {@code degrees} round from the top. */
    public static float radius(GripDesign design, float degrees) {
        float at = Math.abs(Mth.wrapDegrees(degrees)) / STEP;
        int i = Math.min(Choice.OUTS - 2, (int) at);
        float t = at - i;
        // (Smoothly from one to the next; and it goes over the top and the bottom as if into a mirror.)
        float a = share(design, i - 1);
        float b = share(design, i);
        float c = share(design, i + 1);
        float d = share(design, i + 2);
        float smooth = 0.5F * (2.0F * b + (c - a) * t + (2.0F * a - 5.0F * b + 4.0F * c - d) * t * t + (3.0F * b - a - 3.0F * c + d) * t * t * t);
        return radius(design) * smooth;
    }

    private static float share(GripDesign design, int which) {
        int i = which < 0 ? -which : which > Choice.OUTS - 1 ? 2 * (Choice.OUTS - 1) - which : which;
        return share(design.get(Choice.out(i)));
    }

    /** Half as thick as the bare rim is. (It's a bit thicker than it says, or there'd be nothing to see of it from the back seat.) */
    static float tube(GripDesign design) {
        return millimeters(design.get(Choice.THICK)) / 20.0F * FINE * 1.18F;
    }

    /** How much of it's left out at the top, in degrees each way from there; and at the bottom. */
    public static float openTop(GripDesign design) {
        return design.get(Choice.OPEN_TOP) * 15.0F + (design.get(Choice.OPEN_TOP) > 0 ? 5.0F : 0.0F);
    }

    public static float openBottom(GripDesign design) {
        return design.get(Choice.OPEN_BOTTOM) * 15.0F + (design.get(Choice.OPEN_BOTTOM) > 0 ? 5.0F : 0.0F);
    }

    /** Whether there's any rim {@code degrees} round from the top. */
    public static boolean isThere(GripDesign design, float degrees) {
        float at = Math.abs(Mth.wrapDegrees(degrees));
        return at >= openTop(design) && at <= 180.0F - openBottom(design);
    }

    /** Which of its parts that's in, from 0 at the top. */
    public static int zone(float degrees) {
        float at = Math.abs(Mth.wrapDegrees(degrees));
        for (int i = 0; i < ZONE_ENDS.length; i++) {
            if (at < ZONE_ENDS[i]) {
                return i;
            }
        }
        return ZONE_ENDS.length - 1;
    }

    /** Where part {@code zone} starts and ends. */
    public static float zoneStart(int zone) {
        return zone == 0 ? 0.0F : ZONE_ENDS[zone - 1];
    }

    public static float zoneEnd(int zone) {
        return ZONE_ENDS[zone];
    }

    /** Which part of a knob that's in, {@code up} of the way from its foot to the top, or for one that lies across, from its middle to its ends. */
    public static int knobZone(float up) {
        return Mth.clamp((int) (up * Choice.KNOB_ZONES), 0, Choice.KNOB_ZONES - 1);
    }

    /** How far round it is once along the middle of the rim, without what's left out. */
    static float length(GripDesign design) {
        float sum = 0.0F;
        float[] before = null;
        for (int i = 0; i <= 90; i++) {
            float degrees = i * 2.0F;
            float r = radius(design, degrees);
            float[] at = {r * Mth.sin(degrees * Mth.DEG_TO_RAD), r * Mth.cos(degrees * Mth.DEG_TO_RAD)};
            if (before != null && isThere(design, degrees - 1.0F)) {
                sum += Mth.sqrt((at[0] - before[0]) * (at[0] - before[0]) + (at[1] - before[1]) * (at[1] - before[1]));
            }
            before = at;
        }
        return sum * 2.0F;
    }

    /** How far the middle's sunk in. */
    public static float dish(GripDesign design) {
        return 0.12F + design.get(Choice.DISH) * 0.28F;
    }

    /** How big round what's in the middle is. */
    public static float hub(GripDesign design) {
        float least = Float.MAX_VALUE;
        for (int i = 0; i < Choice.OUTS; i++) {
            if (isThere(design, i * STEP)) {
                least = Math.min(least, share(design, i));
            }
        }
        float room = radius(design) * least - tube(design);
        float wants = design.get(Choice.HUB) == Choice.PAD ? 1.22F : 0.86F;
        return Math.min(wants, room * 0.62F);
    }

    /** Where the button numbered {@code which} is, and how big half of it is: x, y, z and that. None's there unless {@link #hasButton}. */
    public static float[] button(GripDesign design, int which) {
        boolean two = design.get(Choice.BUTTONS) == 2;
        float x = hub(design) + 0.36F;
        return new float[] {which % 2 == 0 ? -x : x, !two ? 0.0F : which < 2 ? 0.2F : -0.2F, -dish(design) + 0.24F, 0.145F};
    }

    public static boolean hasButton(GripDesign design, int which) {
        return which < design.get(Choice.BUTTONS) * 2;
    }

    // ---- a gear lever's ----

    /** How thick a knob is there, half of it: {@code up} is from its foot to its top, 0 to 1. */
    public static float round(GripDesign design, float up) {
        float at = Mth.clamp(up, 0.0F, 1.0F) * (Choice.ROUNDS - 1);
        int i = Math.min(Choice.ROUNDS - 2, (int) at);
        float t = at - i;
        float a = round(design.get(Choice.round(Math.max(0, i - 1))));
        float b = round(design.get(Choice.round(i)));
        float c = round(design.get(Choice.round(i + 1)));
        float d = round(design.get(Choice.round(Math.min(Choice.ROUNDS - 1, i + 2))));
        return Math.max(0.1F, 0.5F * (2.0F * b + (c - a) * t + (2.0F * a - 5.0F * b + 4.0F * c - d) * t * t + (3.0F * b - a - 3.0F * c + d) * t * t * t));
    }

    public static float round(int value) {
        return 0.2F + value * 0.072F;
    }

    public static int rounded(float radius) {
        return Mth.clamp(Math.round((radius - 0.2F) / 0.072F), 0, Choice.ROUND_0.most);
    }

    /** How high a knob is, or for one that lies across, how far it is from its middle to one end. */
    public static float tall(GripDesign design) {
        float tall = 1.0F + design.get(Choice.TALL) * 0.25F;
        return design.is(Choice.ACROSS) ? tall * 0.62F : tall;
    }

    /** How high what it all stands on is. */
    static float base(GripDesign design) {
        return switch (design.get(Choice.BASE)) {
            case Choice.PLATE -> 0.4F;
            case Choice.TOWER -> 2.0F;
            default -> 1.1F;
        };
    }

    /** Where the knob's foot is on top of the lever, y and z; and how far it's tipped back from there, in degrees. */
    public static float[] top(GripDesign design) {
        float up = 2.3F + design.get(Choice.LEVER) * 0.42F;
        float back = design.get(Choice.LEAN) * (0.35F + 0.05F * design.get(Choice.LEVER));
        return new float[] {base(design) + up, back, design.get(Choice.LEAN) * 9.0F};
    }

    /** How big a knob really is, in cubic centimeters. (What's in the car's a good deal bigger than life, so there's something to see.) */
    static float knobVolume(GripDesign design) {
        float sum = 0.0F;
        int n = 16;
        for (int i = 0; i < n; i++) {
            float r = round(design, (i + 0.5F) / n);
            sum += Mth.PI * r * r * tall(design) / n;
        }
        return sum * 244.0F * 0.07F * (design.is(Choice.ACROSS) ? 2.0F : 1.0F);
    }
}
