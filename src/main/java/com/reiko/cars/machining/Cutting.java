package com.reiko.cars.machining;

import com.reiko.cars.custom.Grade;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * How metal comes off, and how close to size it's come out. The same sums on both sides: a player's own computer shows the cut as it
 * happens, and the server works out the same from how long the feed was on, or from where the cutter went.
 *
 * <p>Sizes are in thousandths of an inch, "thou". Everything's scored out of 100.
 */
public final class Cutting {
    /** How many cuts there are to get to size in. */
    public static final int CUTS = 3;
    /** The longest a cut can go on, in milliseconds: well past size, however slow the feed. */
    public static final int LONGEST = 6000;

    /** How fast the feed goes as it starts, how much faster every second, and at most, in thou a second. */
    private static final double SLOW = 3.0;
    private static final double GAIN = 30.0;
    private static final double FAST = 44.0;

    /** Where a line's followed: this many places along it, one end to the other. */
    public static final int POINTS = 65;
    /** What one of a line's units is, in thou: it wanders about one of them either side of the middle. */
    public static final float THOU = 40.0F;
    /** How long the table takes to go from one end to the other, in seconds. */
    private static final float TRAVEL = 7.5F;

    private Cutting() {
    }

    // ---- how fast it goes ----

    /** How fast a machine's fed: better metal is quicker to get away from you, and a practiced hand slower to let it. */
    public static float pace(Grade grade, Rank rank) {
        return rank.pace * switch (grade) {
            case SPORT -> 1.1F;
            case RACE -> 1.2F;
            default -> 1.0F;
        };
    }

    /** How near to size counts for anything at all, in thou: better parts have less room in them. */
    private static float room(Grade grade) {
        return switch (grade) {
            case SPORT -> 7.0F;
            case RACE -> 6.0F;
            default -> 8.5F;
        };
    }

    // ---- cutting to size ----

    /** How much there is to come off, in thou. */
    public static float oversize(long seed) {
        return 56.0F + 26.0F * RandomSource.create(seed).nextFloat();
    }

    /** How much comes off with the feed on for {@code millis}, in thou. */
    public static float depth(int millis, float pace) {
        double seconds = Mth.clamp(millis, 0, LONGEST) / 1000.0;
        double ramp = Math.min(seconds, (FAST - SLOW) / GAIN);
        return (float) (pace * (SLOW * ramp + GAIN * ramp * ramp / 2.0 + FAST * (seconds - ramp)));
    }

    /** How long the feed has to be on for {@code thou} to come off, in milliseconds. */
    public static int time(float thou, float pace) {
        int low = 0;
        int high = LONGEST;
        while (high - low > 1) {
            int middle = (low + high) / 2;
            if (depth(middle, pace) < thou) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return high;
    }

    /** What it scores with {@code left} thou still to come off, or that much too much gone, if it's less than nothing: that's worse. */
    public static int sizeScore(float left, Grade grade) {
        return score(left < 0.0F ? -left * 1.6F : left, 0.15F, room(grade));
    }

    private static int score(float off, float free, float room) {
        return Math.round(100.0F * Mth.clamp(1.0F - (off - free) / room, 0.0F, 1.0F));
    }

    // ---- following a line ----

    /** The line there is to follow, {@link #POINTS} places along it, from -1 to 1. */
    public static float[] line(long seed, Operation.Look look) {
        RandomSource random = RandomSource.create(seed);
        float[] line = new float[POINTS];
        switch (look) {
            case TEETH -> {
                // Up a flank, along the top, down the other: steeper than it's comfortable to follow.
                int teeth = 4 + random.nextInt(2);
                float high = 0.42F + 0.16F * random.nextFloat();
                boolean up = random.nextBoolean();
                for (int i = 0; i < POINTS; i++) {
                    float at = (float) i / (POINTS - 1) * teeth;
                    float wave = Mth.clamp(3.2F * (Math.abs((at % 1.0F) * 2.0F - 1.0F) - 0.5F), -1.0F, 1.0F);
                    line[i] = (up ? wave : -wave) * high;
                }
            }
            case SLOT -> {
                float level = (random.nextFloat() - 0.5F) * 0.8F;
                int next = 12 + random.nextInt(5);
                float to = level;
                for (int i = 0; i < POINTS; i++) {
                    if (i == next && i < POINTS - 10) {
                        to = Mth.clamp(level + (level > 0.0F ? -1.0F : 1.0F) * (0.45F + 0.5F * random.nextFloat()), -0.8F, 0.8F);
                        next += 13 + random.nextInt(6);
                    }
                    level = Mth.approach(level, to, 0.13F);
                    line[i] = level;
                }
            }
            case CURVE -> {
                // An arc one way, a corner, and an arc the other way.
                float corner = 0.35F + 0.3F * random.nextFloat();
                float way = random.nextBoolean() ? 1.0F : -1.0F;
                float first = 0.75F + 0.35F * random.nextFloat();
                float second = 0.75F + 0.35F * random.nextFloat();
                for (int i = 0; i < POINTS; i++) {
                    float at = (float) i / (POINTS - 1);
                    line[i] = way * (at < corner ? first * Mth.sin(at / corner * Mth.PI) - 0.25F : -second * Mth.sin((at - corner) / (1.0F - corner) * Mth.PI) * 0.9F - 0.25F)
                            * 0.8F;
                }
            }
            default -> {
                float a = random.nextFloat() * Mth.TWO_PI;
                float b = random.nextFloat() * Mth.TWO_PI;
                float slow = 1.0F + 0.5F * random.nextFloat();
                float quick = 2.2F + 0.8F * random.nextFloat();
                for (int i = 0; i < POINTS; i++) {
                    float at = (float) i / (POINTS - 1) * Mth.TWO_PI;
                    line[i] = 0.48F * Mth.sin(at * slow + a) + 0.3F * Mth.sin(at * quick + b);
                }
            }
        }
        return line;
    }

    /** Where the line is {@code along} of the way from one end to the other. */
    public static float at(float[] line, float along) {
        float at = Mth.clamp(along, 0.0F, 1.0F) * (POINTS - 1);
        int from = Math.min((int) at, POINTS - 2);
        return Mth.lerp(at - from, line[from], line[from + 1]);
    }

    /** How long the table takes over it, in seconds. */
    public static float travel(float pace) {
        return TRAVEL / pace;
    }

    /** How one place the cutter's been is sent. */
    public static byte pack(float at) {
        return (byte) Math.round(Mth.clamp(at, -1.27F, 1.27F) * 100.0F);
    }

    /** How far off the line the cutter was, on average, in thou. What it never got to is as far off as it gets. */
    public static float strayed(float[] line, byte[] cut) {
        float sum = 0.0F;
        for (int i = 0; i < POINTS; i++) {
            sum += i < cut.length ? Math.abs(cut[i] / 100.0F - line[i]) : 1.0F;
        }
        return sum / POINTS * THOU;
    }

    public static int lineScore(float[] line, byte[] cut, Grade grade) {
        return score(strayed(line, cut), 0.8F, room(grade));
    }
}
