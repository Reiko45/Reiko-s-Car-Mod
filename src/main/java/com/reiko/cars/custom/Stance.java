package com.reiko.cars.custom;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * How a car on air suspension or hydraulics is sitting: how far its front, its back and its right side are up from where they'd be, and
 * how they're moving, for a driver who raises, drops, leans and bounces it from the wheel. Heights are in model pixels.
 *
 * <p>Where it's been told to sit is all that's kept and sent ({@link #pack}); every client swings the body up to there on its springs
 * for itself. Air fills slowly; oil's pumped in quickly enough to throw the car off the ground, which is a hop. It's the body and
 * the wheels that move: the car, as far as the world's concerned, stays where it is.
 */
public final class Stance {
    /** What there is to move: how far up and down the suspension at one end goes, and whether it's hydraulic. All 0 for one that doesn't. */
    public record End(float reach, float drop, boolean pumped) {
        public static final End FIXED = new End(0.0F, 0.0F, false);

        public boolean moves() {
            return reach > 0.0F;
        }
    }

    /** The ends and sides of a car, to hop by themselves. */
    public static final int FRONT = 1;
    public static final int BACK = 2;
    public static final int LEFT = 4;
    public static final int RIGHT = 8;
    public static final int ALL = 15;

    /** How fast a hop throws it up, in pixels a tick: the first, what each one well timed adds, and the most. */
    public static final float HOP = 4.2F;
    public static final float HARDER = 0.7F;
    public static final float HARDEST = 6.3F;
    private static final float GRAVITY = 1.0F;
    /** How much further than it's set to the suspension stretches, before the wheel leaves the ground. */
    private static final float DROOP = 2.5F;
    /** Ticks after landing in which another hop goes higher. */
    private static final int IN_TIME = 5;

    private End front = End.FIXED;
    private End back = End.FIXED;
    /** Half the distance between the wheels: from front to back, and from side to side. Where the middle is, and the hubs' height. */
    private float halfLength = 20.0F;
    private float halfWidth = 10.0F;
    private float middle;
    private float hub = 5.0F;
    /** How much harder than an ordinary pump what's in its trunk throws it. */
    private float punch = 1.0F;

    /** Where it's been told to be: its front, its back, and how far its right side's over its middle. */
    private float toFront;
    private float toBack;
    private float toRoll;
    /** Where it is, where it was a tick ago, and how fast it's moving. */
    private final float[] at = new float[3];
    private final float[] was = new float[3];
    private final float[] speed = new float[3];
    private boolean settled;
    /** Since it was last in the air, in ticks; and how hard it was last thrown. */
    private int landed = 1000;
    private boolean flying;
    private float thrown;
    private float landing;

    /** How it's moving on whatever springs it has, on a client: how far up, and how far up its nose and its right side are, in radians; and a tick ago. */
    private final float[] sways = new float[3];
    private final float[] swayed = new float[3];

    // ---- what it's on ----

    public void fit(FrameKind frame, End front, End back) {
        fit(frame, front, back, 1.0F);
    }

    /** Fits it to {@code layout}'s frame, with what's at each end, and pumps that throw it {@code punch} times as hard. */
    public void fit(FrameKind frame, End front, End back, float punch) {
        this.punch = punch;
        this.front = front;
        this.back = back;
        halfLength = (frame.rearAxle - frame.frontAxle) / 2.0F;
        middle = (frame.rearAxle + frame.frontAxle) / 2.0F;
        halfWidth = frame.track;
        hub = frame.frontWheel;
        go(toFront, toBack, toRoll);
    }

    public boolean moves() {
        return front.moves() || back.moves();
    }

    /** Whether there's a pump to hop it with. */
    public boolean hops() {
        return front.pumped || back.pumped;
    }

    /** How quickly it's leaned, in pixels a tick with the key held. */
    public float pace() {
        return hops() ? 0.8F : 0.35F;
    }

    // ---- where it's to be ----

    /** Sets where it's to be, as near as the suspension goes. */
    private void go(float toFront, float toBack, float toRoll) {
        float most = front.moves() && back.moves() ? Math.min((front.reach + front.drop) / 2.0F, (back.reach + back.drop) / 2.0F) : 0.0F;
        this.toRoll = Mth.clamp(toRoll, -most, most);
        this.toFront = within(front, toFront);
        this.toBack = within(back, toBack);
    }

    /** As near {@code to} as an end can be, with both its corners off their stops. (A hydraulic one leaned over far enough holds a wheel up.) */
    private float within(End end, float to) {
        float over = Math.abs(toRoll);
        return !end.moves() ? 0.0F : Math.max(over - end.drop, Math.min(end.pumped ? end.reach : end.reach - over, to));
    }

    /** Raises it all by {@code up} pixels. */
    public void raise(float up) {
        go(toFront + up, toBack + up, toRoll);
    }

    /** Leans it: the nose up by {@code nose} pixels and the back down by as much, and the right side up by {@code right}. */
    public void lean(float nose, float right) {
        float front = toFront + nose;
        float back = toBack - nose;
        // At the end of one end's travel, the other goes on.
        go(front, back, toRoll + right);
    }

    public boolean isLevel() {
        return toFront == 0.0F && toBack == 0.0F && toRoll == 0.0F;
    }

    public void level() {
        go(0.0F, 0.0F, 0.0F);
    }

    /** Lets it all the way down. */
    public void drop() {
        go(-100.0F, -100.0F, 0.0F);
    }

    /** How high it's set, on average, in pixels: below 0, it's been let down. */
    public float height() {
        return (toFront + toBack) / 2.0F;
    }

    public float front() {
        return toFront;
    }

    public float back() {
        return toBack;
    }

    public float roll() {
        return toRoll;
    }

    /** Where it's to be, in one number: eighths of a pixel, a byte each. */
    public int pack() {
        return Math.round(toFront * 8.0F) & 255 | (Math.round(toBack * 8.0F) & 255) << 8 | (Math.round(toRoll * 8.0F) & 255) << 16;
    }

    public void unpack(int packed) {
        go((byte) packed / 8.0F, (byte) (packed >> 8) / 8.0F, (byte) (packed >> 16) / 8.0F);
    }

    // ---- hopping ----

    /** Whether it's down on its wheels and can be thrown again. */
    public boolean canHop() {
        return hops() && !flying && landed >= 2;
    }

    /** How hard the next hop throws it: harder each time, if {@code timed} just as it comes down. */
    public float nextHop(boolean timed) {
        return timed && landed <= IN_TIME ? Math.min(hardest(), thrown + HARDER * punch) : HOP * punch;
    }

    /** The hardest its pumps can throw it. */
    public float hardest() {
        return HARDEST * punch;
    }

    /** Throws the ends or the side of it that {@code which} says up. */
    public void hop(int which, float power) {
        power = Mth.clamp(power, 0.0F, hardest());
        thrown = power;
        boolean side = (which & (LEFT | RIGHT)) == LEFT || (which & (LEFT | RIGHT)) == RIGHT;
        boolean end = (which & (FRONT | BACK)) == FRONT || (which & (FRONT | BACK)) == BACK;
        if (front.pumped && (!end || (which & FRONT) != 0)) {
            speed[0] = Math.max(speed[0], 0.0F) + power * (side ? 0.6F : 1.0F);
        }
        if (back.pumped && (!end || (which & BACK) != 0)) {
            speed[1] = Math.max(speed[1], 0.0F) + power * (side ? 0.6F : 1.0F);
        }
        if (side) {
            speed[2] += ((which & RIGHT) != 0 ? 0.5F : -0.5F) * power;
        }
        flying = true;
        settled = false;
    }

    // ---- moving ----

    /** One tick on its springs. */
    public void tick() {
        System.arraycopy(at, 0, was, 0, 3);
        landing = 0.0F;
        if (!settled && landed == 1000 && !flying) {
            // Newly here: it's where it was left.
            at[0] = was[0] = toFront;
            at[1] = was[1] = toBack;
            at[2] = was[2] = toRoll;
            landed = 999;
            settled = true;
            return;
        }
        boolean rests = near(at[0], toFront) && near(at[1], toBack) && near(at[2], toRoll) && Math.abs(speed[0]) + Math.abs(speed[1]) + Math.abs(speed[2]) < 0.02F;
        if (rests) {
            at[0] = toFront;
            at[1] = toBack;
            at[2] = toRoll;
            speed[0] = speed[1] = speed[2] = 0.0F;
        } else {
            boolean up = swing(0, front, toFront) & swing(1, back, toBack);
            float k = hops() ? 0.22F : 0.03F;
            speed[2] += up ? 0.05F * (toRoll - at[2]) - 0.04F * speed[2] : k * (toRoll - at[2]) - 1.7F * Mth.sqrt(k) * speed[2];
            at[2] += speed[2];
        }
        boolean air = at[0] > toFront + DROOP || at[1] > toBack + DROOP;
        if (air) {
            flying = true;
            landed = 0;
        } else if (speed[0] <= 0.01F && speed[1] <= 0.01F || rests) {
            flying = false;
            landed = Math.min(landed + 1, 998);
        }
    }

    private static boolean near(float a, float b) {
        return Math.abs(a - b) < 0.02F;
    }

    /** Moves one end on its spring, or through the air: true if it's in it. */
    private boolean swing(int i, End end, float to) {
        if (!end.moves() && at[i] == 0.0F) {
            speed[i] = 0.0F;
            return true;
        }
        // Thrown up, nothing holds it back but its weight; and it's falling until its springs are under it again.
        boolean up = end.pumped && (flying && (speed[i] > 0.0F || at[i] > to + 1.0F) || at[i] > to + DROOP);
        float k = end.pumped ? 0.25F : 0.03F;
        float before = speed[i];
        speed[i] += up ? -GRAVITY : k * (to - at[i]) - (end.pumped ? 0.5F : 0.33F) * speed[i];
        at[i] += speed[i];
        float stop = -end.drop - 1.0F;
        if (at[i] < stop) {
            at[i] = stop;
            speed[i] *= -0.2F;
        }
        if (!up && before < -2.0F) {
            landing = Math.max(landing, -before);
        }
        return up;
    }

    /** How hard it came down in the last tick, in pixels a tick: 0 if it didn't. */
    public float landing() {
        return landing;
    }

    /** How far off the ground wheel {@code wheel} is, {@code partialTick} of the way through the tick. */
    public float wheelUp(int wheel, float partialTick) {
        End end = wheel < 2 ? front : back;
        int i = wheel < 2 ? 0 : 1;
        float side = wheel % 2 == 0 ? -1.0F : 1.0F;
        float corner = Mth.lerp(partialTick, was[i], at[i]) + side * Mth.lerp(partialTick, was[2], at[2]);
        float to = (i == 0 ? toFront : toBack) + side * toRoll;
        return Math.max(0.0F, corner - (end.moves() ? Math.min(end.reach + 1.0F, to + DROOP) : 1.0F));
    }

    /** What share of its wheels is on the ground. */
    public float footing() {
        int down = 0;
        for (int wheel = 0; wheel < 4; wheel++) {
            down += wheelUp(wheel, 1.0F) < 0.4F ? 1 : 0;
        }
        return down / 4.0F;
    }

    public boolean isFlying() {
        return flying;
    }

    /** Moves its body on its springs, as it's driven: see {@link com.reiko.cars.setup.BodyMotion}. It's only to look at. */
    public void sway(float up, float nose, float side) {
        System.arraycopy(sways, 0, swayed, 0, 3);
        sways[0] = up;
        sways[1] = nose;
        sways[2] = side;
    }

    private float sway(int i, float partialTick) {
        return Mth.lerp(partialTick, swayed[i], sways[i]);
    }

    /** Whether it's sitting exactly where any other car would, so there's nothing to do about it. */
    public boolean isPlain() {
        return sways[0] == 0.0F && sways[1] == 0.0F && sways[2] == 0.0F && swayed[0] == 0.0F && swayed[1] == 0.0F && swayed[2] == 0.0F && at[0] == 0.0F && at[1] == 0.0F && at[2] == 0.0F && was[0] == 0.0F && was[1] == 0.0F && was[2] == 0.0F;
    }

    /** How far its nose is up, and how far its right side is, in radians. */
    public float nose(float partialTick) {
        return (float) Math.atan2(Mth.lerp(partialTick, was[0], at[0]) - Mth.lerp(partialTick, was[1], at[1]), halfLength * 2.0F) + sway(1, partialTick);
    }

    public float side(float partialTick) {
        return (float) Math.atan2(Mth.lerp(partialTick, was[2], at[2]), halfWidth) + sway(2, partialTick);
    }

    /** What moves the body from where the layout has it to where it is, in the layout's pixels; null if that's nowhere. */
    @Nullable
    public Matrix4f body(float partialTick) {
        if (isPlain()) {
            return null;
        }
        float up = (Mth.lerp(partialTick, was[0], at[0]) + Mth.lerp(partialTick, was[1], at[1])) / 2.0F + sway(0, partialTick);
        return new Matrix4f().translate(0.0F, hub + up, middle).rotateX(nose(partialTick)).rotateZ(side(partialTick)).translate(0.0F, -hub, -middle);
    }

    /** Where a point on the body (in the layout's pixels) has got to. */
    public Vec3 move(double x, double y, double z, float partialTick) {
        Matrix4f body = body(partialTick);
        return body == null ? new Vec3(x, y, z) : new Vec3(body.transformPosition(new Vector3f((float) x, (float) y, (float) z)));
    }
}
