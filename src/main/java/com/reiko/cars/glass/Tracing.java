package com.reiko.cars.glass;

import net.minecraft.util.Mth;

/**
 * The hand work at either bench: a grinding wheel, or a sealant gun, that has to be kept on the edge of the glass all the way round it. The place to
 * be goes along the edge by itself, slower round tight corners. Both sides do it alike, a step every tick, from where the hand was: so the server
 * can tell how it came out.
 */
public final class Tracing {
    /** How long one takes, at least and at most, in ticks, not counting {@link #LEAD}. */
    private static final int QUICKEST = 130;
    private static final int SLOWEST = 300;
    /** How long it waits at the start for somebody to get there. */
    public static final int LEAD = 30;
    public static final int LONGEST = SLOWEST + LEAD + 10;
    /** Where the hand can be: this far past the glass on every side, as a share of its longer one. */
    public static final float ROOM = 0.2F;
    /** What's sent for a tick with nothing held to it. */
    public static final int OFF = 255;
    private static final int FINE = 254;
    /** How far off the line is as good as on it, and how far is no use at all, as shares of its longer side. */
    private static final float FREE = 0.018F;
    private static final float FAR = 0.13F;

    /** The line: x and y, as shares of the longer side, about the middle; how far along each point is, and when it's got to. */
    private final float[][] line;
    private final float[] when;
    private final int takes;
    private int ticks;
    private float good;
    private float off;
    private int held;
    private boolean started;
    /** How good each step was, 0 to 1, or -1 for nothing held to it: to show. */
    private final float[] marks;
    /** How much nearer the line than a piece of glass takes it has to be kept, for what's long and thin: a share of that. */
    private final float strict;

    public Tracing(Outline outline, float aspect) {
        this(about(outline.line(), Math.min(1.0F, aspect), Math.min(1.0F, 1.0F / aspect)), 1.0F);
    }

    private static float[][] about(float[][] raw, float wide, float tall) {
        float[][] out = new float[raw.length][];
        for (int i = 0; i < raw.length; i++) {
            out[i] = new float[] {(raw[i][0] - 0.5F) * wide, (raw[i][1] - 0.5F) * tall};
        }
        return out;
    }

    /** Round {@code raw}, which is in shares of its longer side about its middle, with the hand kept {@code strict} times as near to it. */
    public Tracing(float[][] raw, float strict) {
        this.strict = strict;
        int n = raw.length;
        line = new float[n + 1][];
        for (int i = 0; i <= n; i++) {
            line[i] = raw[i % n];
        }
        // Each bit takes as long as it's long, and a bit more for the corner after it.
        when = new float[n + 1];
        for (int i = 0; i < n; i++) {
            float[] a = line[i];
            float[] b = line[i + 1];
            float[] c = line[(i + 2) % n == 0 ? n : (i + 2) % n];
            float turn = Math.abs(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(c[1] - b[1], c[0] - b[0]) - Math.atan2(b[1] - a[1], b[0] - a[0]))));
            when[i + 1] = when[i] + (float) Math.hypot(b[0] - a[0], b[1] - a[1]) + Math.min(90.0F, turn) / 90.0F * 0.12F;
        }
        takes = Math.clamp(Math.round(when[n] * 62.0F), QUICKEST, SLOWEST);
        marks = new float[takes];
    }

    public static Tracing of(GlassDesign design) {
        return new Tracing(design.outline(), design.aspect());
    }

    /** What's to be sent for a hand at ({@code x}, {@code y}), as shares of the longer side about the middle. */
    public static int pack(float x, float y) {
        float room = 0.5F + ROOM;
        return Math.clamp(Math.round((x + room) / (2.0F * room) * FINE), 0, FINE) << 8 | Math.clamp(Math.round((y + room) / (2.0F * room) * FINE), 0, FINE);
    }

    public static final int NOTHING = OFF << 8 | OFF;

    private static float unpack(int at) {
        float room = 0.5F + ROOM;
        return (float) at / FINE * 2.0F * room - room;
    }

    /** Goes on a tick, with the hand where {@code input} has it: a byte across and a byte down, or {@link #NOTHING}. */
    public void step(int input) {
        if (isOver()) {
            return;
        }
        boolean on = (input >> 8 & 255) != OFF;
        if (!started) {
            // (It waits till somebody's at the start of it, but not for ever.)
            ticks++;
            float[] start = line[0];
            if (on && Math.hypot(unpack(input >> 8 & 255) - start[0], unpack(input & 255) - start[1]) < FAR * strict || ticks >= LEAD * 4) {
                started = true;
                ticks = 0;
            }
            return;
        }
        float mark = -1.0F;
        if (on) {
            float away = away(unpack(input >> 8 & 255), unpack(input & 255));
            mark = Math.clamp(1.0F - (away / strict - FREE) / (FAR - FREE), 0.0F, 1.0F);
            held++;
            good += mark;
            off += away;
        }
        marks[ticks++] = mark;
    }

    /** How far off ({@code x}, {@code y}) is from where it should be: a little ahead or behind along the line's all right. */
    private float away(float x, float y) {
        float least = Float.MAX_VALUE;
        for (int back = -2; back <= 4; back++) {
            float[] at = at(progress(ticks - back * 1.5F));
            least = Math.min(least, (float) Math.hypot(x - at[0], y - at[1]) + Math.abs(back) * 0.004F);
        }
        return least;
    }

    private float progress(float tick) {
        return Math.clamp(tick / (takes - 1.0F), 0.0F, 1.0F);
    }

    /** Where the line is when {@code share} of it's done. */
    public float[] at(float share) {
        float now = share * when[when.length - 1];
        int i = 1;
        while (i < when.length - 1 && when[i] < now) {
            i++;
        }
        float t = when[i] - when[i - 1] < 1.0E-6F ? 0.0F : Math.clamp((now - when[i - 1]) / (when[i] - when[i - 1]), 0.0F, 1.0F);
        return new float[] {Mth.lerp(t, line[i - 1][0], line[i][0]), Mth.lerp(t, line[i - 1][1], line[i][1])};
    }

    /** Where to be, {@code partialTick} into the next step. */
    public float[] target(float partialTick) {
        return at(started ? progress(ticks + partialTick) : 0.0F);
    }

    public float[][] line() {
        return line;
    }

    /** How good each step so far was, and how many there'll have been. */
    public float mark(int step) {
        return marks[step];
    }

    public int done() {
        return started ? ticks : 0;
    }

    public int takes() {
        return takes;
    }

    /** Whether it's been begun on: then there's no going back. */
    public boolean isUsed() {
        return started;
    }

    public boolean isOver() {
        return started && ticks >= takes;
    }

    /** How it came out, 0 to 100. */
    public int score() {
        float share = good / takes;
        // (Nobody's hand is that steady: nearly all of it right is as good as it gets.)
        return Math.clamp(Math.round((share - 0.15F) / 0.82F * 100.0F), 0, 100);
    }

    /** What to say about it: the last bit of a translation key. */
    public String verdict() {
        return held < takes * 0.9F ? "gaps" : score() >= 85 ? "good" : off / Math.max(1, held) > FREE * 3.2F * strict ? "off" : "shaky";
    }

    /** The same, done all at once, going by what was sent for it. */
    public static Tracing of(GlassDesign design, byte[] trace, int most) {
        return of(design).after(trace, most);
    }

    /** This, once all of {@code trace} has been done to it, or as many steps as there can have been. */
    public Tracing after(byte[] trace, int most) {
        for (int i = 0; i + 1 < trace.length && i / 2 < most; i += 2) {
            step((trace[i] & 255) << 8 | trace[i + 1] & 255);
        }
        return this;
    }
}
