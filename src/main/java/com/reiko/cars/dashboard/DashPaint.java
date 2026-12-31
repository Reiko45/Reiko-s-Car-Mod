package com.reiko.cars.dashboard;

import static com.reiko.cars.glass.ShapeMaker.hash;
import static com.reiko.cars.glass.ShapeMaker.mix;
import static com.reiko.cars.glass.ShapeMaker.shade;

import com.reiko.cars.wheels.WheelLetters;

/** What everything on a dashboard of somebody's own is painted with, a texel at a time: leather's grain, timber's, the faces of dials. */
public final class DashPaint {
    /** What the car's own paint goes over. */
    private static final int PRIMED = 0xF0F0F2;

    private DashPaint() {
    }

    /** The same number for the same place, 0 to 1, going smoothly from one to the next. */
    private static float smooth(float x, float y, int seed) {
        int i = (int) Math.floor(x);
        int j = (int) Math.floor(y);
        float u = DashFace.smooth(x - i);
        float v = DashFace.smooth(y - j);
        float a = hash(i, j, seed) * (1 - u) + hash(i + 1, j, seed) * u;
        float b = hash(i, j + 1, seed) * (1 - u) + hash(i + 1, j + 1, seed) * u;
        return a * (1 - v) + b * v;
    }

    /** {@code finish} in {@code color} at a place on the board, {@code light} times as light as it is: no color but the car's own shows through what's painted. */
    public static int finish(Finish finish, DashColor color, float x, float y, float light) {
        int rgb = finish == Finish.PAINTED ? PRIMED : color.rgb;
        int i = (int) Math.floor(x * 2.0F);
        int j = (int) Math.floor(y * 2.0F);
        return switch (finish) {
            case VINYL -> shade(rgb, light * (0.93F + 0.11F * hash(i, j, 3) + 0.05F * smooth(x / 5.0F, y / 5.0F, 4)));
            case LEATHER -> {
                // Creases round little cells.
                float cell = smooth(x * 1.1F, y * 1.1F, 7);
                float crease = 1.0F - 0.1F * Math.max(0.0F, 1.0F - Math.abs(cell - 0.5F) / 0.08F);
                yield shade(rgb, light * crease * (0.95F + 0.08F * smooth(x / 6.0F, y / 6.0F, 8) + 0.03F * hash(i, j, 9)));
            }
            case SUEDE -> shade(rgb, light * (0.8F + 0.24F * smooth(x / 4.0F + y / 9.0F, y / 3.0F, 11) + 0.1F * hash(i, j, 12)));
            case WOOD -> {
                // Long rings, a bit bent, and little flecks along them.
                float bend = 2.4F * smooth(x / 46.0F, y / 15.0F, 21) + 0.5F * smooth(x / 14.0F, y / 6.0F, 22);
                float ring = y * 0.24F + bend * 1.9F;
                float line = ring - (float) Math.floor(ring);
                float grain = DashFace.smooth(line < 0.75F ? line / 0.75F : (1.0F - line) / 0.25F);
                float fleck = smooth(x / 9.0F, y * 1.6F, 23);
                yield shade(mix(shadeOf(rgb, 0.68F), shadeOf(rgb, 1.16F), Math.clamp(grain * 0.7F + fleck * 0.4F, 0.0F, 1.0F)), light);
            }
            case BRUSHED -> shade(rgb, light * (0.88F + 0.2F * hash((int) Math.floor(x / 7.0F + hash(j, 2, 31) * 5.0F), j, 32) + 0.06F * hash(i, j, 33)));
            case TURNED -> {
                // Rows of swirls, each half over the one before.
                float size = 7.0F;
                float best = 0.0F;
                float px = x % (size * 0.62F);
                float py = y % size;
                float dx = px - size * 0.31F;
                float dy = py - size * 0.5F;
                double round = Math.atan2(dy, dx);
                best = (float) (0.5 + 0.5 * Math.cos(2.0 * round + 0.9));
                float edge = (float) Math.hypot(dx, dy) > size * 0.47F ? 0.86F : 1.0F;
                yield shade(rgb, light * edge * (0.72F + 0.5F * best + 0.05F * hash(i, j, 41)));
            }
            case CARBON -> {
                boolean over = Math.floorMod(i / 2 + j / 2, 4) < 2;
                float thread = (over ? i : j) % 2 == 0 ? 1.0F : 0.88F;
                yield shade(mix(0x191B1F, rgb, 0.4F), light * thread * (over ? 1.25F : 0.72F));
            }
            case GLOSS -> shade(rgb, light * (1.0F + 0.28F * DashFace.smooth(1.0F - Math.abs(((x * 0.35F + y) % 60.0F) - 30.0F) / 9.0F)) + 0.02F);
            case PAINTED -> shade(rgb, Math.min(1.04F, light * (0.99F + 0.02F * hash(i, j, 51))));
        };
    }

    private static int shadeOf(int rgb, float light) {
        return shade(rgb, light) & 0xFFFFFF;
    }

    // ---- dials ----

    /** Chrome, black, brass, or whatever's round one of {@code style}. */
    static int ring(int style) {
        return switch (style) {
            case 2 -> 0xB08C46;
            case 1, Thing.DIAL_GLOW -> 0x202226;
            default -> 0xC9CDD3;
        };
    }

    /** The face of a dial, {@code size} texels across, that's as big as its picture is: what's at ({@code x}, {@code y}). */
    static int dial(Thing thing, int size, int x, int y) {
        float r = size / 2.0F;
        return face(thing, x + 0.5F - r, r - y - 0.5F, r, 225.0F, 270.0F);
    }

    /** That of a fan, whose needle turns about a point near its foot. */
    static int half(Thing thing, int wide, int high, int x, int y) {
        Room.Gauge gauge = Room.gauge(thing);
        float fine = (float) wide / thing.w();
        float r = gauge.r() * fine;
        return face(thing, x + 0.5F - wide / 2.0F, high / 2.0F - y - 0.5F - gauge.v() * fine, r, gauge.start(), gauge.sweep());
    }

    /** What's at ({@code u}, {@code v}) from where the needle turns, right and up, on a face {@code r} texels round. */
    private static int face(Thing thing, float u, float v, float r, float start, float sweep) {
        Reading reading = thing.reading();
        boolean half = thing.kind() == Thing.Kind.HALF;
        int style = thing.style();
        int back = thing.a().rgb;
        int ink = thing.b().rgb;
        float out = (float) Math.hypot(u, v) / r;
        int color = shadeOf(back, 1.0F);
        if (half) {
            color = style == 1 ? mix(back, 0x000000, 0.25F * Math.clamp(-v / r + 0.6F, 0.0F, 1.0F)) : color;
        } else if (style == 5) {
            color = finish(Finish.TURNED, thing.a(), u / 3.0F + 90.0F, v / 3.0F + 90.0F, 1.0F) & 0xFFFFFF;
        } else if (style == 2) {
            color = shadeOf(back, 1.04F - 0.2F * out * out);
            color = Math.abs(out - 0.62F) < 0.9F / r ? mix(color, ink, 0.55F) : color;
        } else if (style == Thing.DIAL_GLOW) {
            color = out > 0.72F && out < 0.9F ? mix(back, ink, 0.16F) : shadeOf(back, 1.0F);
        } else {
            color = shadeOf(back, 1.06F - 0.12F * out);
        }
        float degrees = (float) Math.toDegrees(Math.atan2(v, u));
        float along = reading.isRound() ? floor((90.0F - degrees) / 360.0F) : floor((start - degrees) / 360.0F) * 360.0F / sweep;
        float ring = style == Thing.DIAL_GLOW && !half ? 0.68F : 0.95F;
        if (style != Thing.DIAL_GLOW || half || reading.isRound()) {
            // Where it's trouble: too hot, or nearly empty.
            boolean bad = !reading.isRound() && switch (reading) {
                case TEMP, BRAKES -> along > 0.82F && along <= 1.005F;
                case FUEL, OIL -> along >= 0.0F && along < 0.13F;
                default -> false;
            };
            if (bad && out > ring - 0.1F && out < ring) {
                color = 0xD8302A;
            }
            int majors = reading == Reading.CLOCK ? 12 : 8;
            int minors = reading.isRound() ? majors * (r > 34 ? 5 : 1) : majors * (r > 34 ? 5 : 2);
            if (reading == Reading.COMPASS) {
                minors = 32;
            }
            float wide = style == 1 ? 1.5F : 1.0F;
            if (tick(along, majors, sweep(reading, sweep), out * r, wide) && out < ring && out > ring - (style == 1 ? 0.2F : 0.16F)
                    || r > 15 && tick(along, minors, sweep(reading, sweep), out * r, 0.6F) && out < ring && out > ring - 0.08F) {
                color = ink;
            }
        }
        int letters = Math.max(1, Math.round(r * 0.2F / WheelLetters.HEIGHT));
        if (reading == Reading.COMPASS) {
            String[] ways = {"N", "E", "S", "W"};
            for (int i = 0; i < 4; i++) {
                double at = Math.toRadians(90.0 - 90.0 * i);
                color = writes(ways[i], u - 0.62F * r * (float) Math.cos(at), v - 0.62F * r * (float) Math.sin(at), Math.max(1, letters)) ? ink : color;
            }
        }
        if (!reading.isRound() && r < 26.0F && !Room.icon(reading).isEmpty()) {
            // Too small for words: a picture says it.
            float foot = half ? 0.44F : style == Thing.DIAL_GLOW ? 0.0F : -0.5F;
            int px = (int) Math.floor(u + DashIcons.SIZE / 2.0F);
            int py = (int) Math.floor(DashIcons.SIZE / 2.0F - (v - foot * r));
            color = DashIcons.is(Room.icon(reading), px, py) ? ink : color;
        } else if (!reading.isRound()) {
            float room = r * (half ? 1.1F : 0.8F);
            int scale = WheelLetters.width(reading.label) * letters > room ? Math.max(1, letters - 1) : letters;
            float foot = half ? 0.42F : style == Thing.DIAL_GLOW ? -0.36F : -0.42F;
            if (!reading.label.isEmpty() && !reading.isNumbered() && writes(reading.label, u, v - foot * r, scale)) {
                color = ink;
            }
            for (int end = 0; end < 2; end++) {
                String text = end == 0 ? reading.low : reading.high;
                double at = Math.toRadians(end == 0 ? start - sweep * (half ? 0.045 : -0.01) : start - sweep * (half ? 0.955 : 1.01));
                if (!text.isEmpty() && writes(text, u - 0.66F * r * (float) Math.cos(at), v - 0.66F * r * (float) Math.sin(at) - (half ? 0.06F * r : 0.0F), letters)) {
                    color = ink;
                }
            }
        }
        return 0xFF000000 | color;
    }

    private static float sweep(Reading reading, float sweep) {
        return reading.isRound() ? 360.0F : sweep;
    }

    /** Only what's after the point. */
    private static float floor(float value) {
        return value - (float) Math.floor(value);
    }

    /** Whether {@code along}, 0 to 1, is by one of {@code count} marks, {@code far} texels out, that are {@code wide} texels to either side. */
    private static boolean tick(float along, int count, float sweep, float far, float wide) {
        float at = along * count;
        float off = Math.abs(at - Math.round(at)) / count * (float) Math.toRadians(sweep) * far;
        return at > -0.5F && at < count + 0.5F && off < wide * 0.75F;
    }

    /** Whether {@code text}, with its middle at nothing and squares {@code scale} texels big, is at ({@code u}, {@code v}). */
    private static boolean writes(String text, float u, float v, int scale) {
        float x = u / scale + WheelLetters.width(text) / 2.0F;
        float y = WheelLetters.HEIGHT / 2.0F - v / scale;
        return x >= 0.0F && y >= 0.0F && WheelLetters.is(text, (int) x, (int) y);
    }
}
