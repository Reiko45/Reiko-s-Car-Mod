package com.reiko.cars.client.dashboard;

import static com.reiko.cars.client.dashboard.DashPen.faint;
import static com.reiko.cars.client.dashboard.DashPen.mix;
import static com.reiko.cars.client.dashboard.DashPen.shade;
import static com.reiko.cars.client.dashboard.DashPen.solid;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.dashboard.DashFace.Plate;
import com.reiko.cars.dashboard.DashIcons;
import com.reiko.cars.dashboard.DashMount;
import com.reiko.cars.dashboard.Reading;
import com.reiko.cars.dashboard.Room;
import com.reiko.cars.dashboard.Thing;
import com.reiko.cars.wheels.WheelLetters;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/**
 * What moves and lights up on a dashboard of somebody's own, over what's always the same ({@link com.reiko.cars.dashboard.DashShapes}): needles and the numbers they go by,
 * bars, figures, warning lamps, switches, the slats of its vents, its glovebox's lid and its light strips.
 */
public final class DashLook {
    private static final int RED = 0xFFFF3A2C;
    private static final int STEEL = 0xFFC4C8CE;
    private static final int DARK = 0xFF121316;
    /** Which strokes each figure's made of, for the sort that are made of strokes. */
    private static final String[] STROKES = {"abcdef", "bc", "abged", "abgcd", "fgbc", "afgcd", "afgedc", "abc", "abcdefg", "abcdfg"};
    /** How far round to go for each number on a dial, for it to be one that's easy to read. */
    private static final double[] STEPS = {2.0, 2.5, 5.0, 10.0, 15.0, 20.0, 25.0, 30.0, 40.0, 50.0, 60.0, 75.0, 100.0};

    private DashLook() {
    }

    /**
     * Draws all of it.
     *
     * @param pose where the pixels are that {@code mount} is in
     * @param close whether anybody's near enough to read what's on it
     */
    static void draw(DashMount mount, DashState state, PoseStack pose, MultiBufferSource buffers, DashPen.Lit lit, int light, boolean close) {
        moving(mount, state, new DashPen(pose.last(), buffers.getBuffer(DashPen.Ink.SOLID), lit, light), close);
        if (close && state.isOn()) {
            shining(mount, state, new DashPen(pose.last(), buffers.getBuffer(DashPen.Ink.GLOW), lit, light));
        }
    }

    static void moving(DashMount mount, DashState state, DashPen pen, boolean close) {
        for (int i = 0; i < mount.plates.size(); i++) {
            Thing thing = mount.design.things.get(i);
            pen.on(mount.plates.get(i));
            switch (thing.kind()) {
                case DIAL, HALF -> dial(pen, thing, state, close);
                case BAR -> bar(pen, thing, state);
                case FIGURES -> figures(pen, thing, state, close);
                case LAMP -> lamp(pen, thing, state);
                case SWITCH -> flip(pen, thing, state.over(i), state.isLit(i));
                case VENT -> vent(pen, thing, state.over(i));
                case GLOVEBOX -> glovebox(pen, thing, mount.plates.get(i), state.over(i));
                case SCREEN -> {
                    if (state.paintsScreen()) {
                        screen(pen, thing, state);
                    }
                }
                case STRIP -> strip(pen, thing, mount, i, state);
                default -> {
                }
            }
        }
    }

    static void shining(DashMount mount, DashState state, DashPen pen) {
        for (int i = 0; i < mount.plates.size(); i++) {
            glow(pen.on(mount.plates.get(i)), mount.design.things.get(i), state, i);
        }
    }

    // ---- dials ----

    /** What's at the far end of a dial for speeds: eight numbers up from nothing, each easy to read, with a bit to spare over the most the car does. */
    static double most(Reading reading, DashState state) {
        double top = reading == Reading.SPEED ? state.topSpeed() / 0.93 : state.redline() / 0.86;
        if (reading == Reading.RPM) {
            return top <= 8.6 ? 8.0 : top <= 12.5 ? 12.0 : top <= 17.0 ? 16.0 : 24.0;
        }
        for (double step : STEPS) {
            if (step * 8.0 >= top) {
                return step * 8.0;
            }
        }
        return STEPS[STEPS.length - 1] * 8.0;
    }

    static double share(Reading reading, DashState state) {
        return switch (reading) {
            case SPEED -> Math.abs(state.speed()) / most(reading, state);
            case RPM -> state.revs() / most(reading, state);
            default -> state.share(reading);
        };
    }

    private static void dial(DashPen pen, Thing thing, DashState state, boolean close) {
        Reading reading = thing.reading();
        Room.Gauge gauge = Room.gauge(thing);
        boolean half = thing.kind() == Thing.Kind.HALF;
        boolean on = state.isOn();
        float base = half ? 0.21F : 0.1F;
        float r = gauge.r();
        int ink = solid(thing.b().rgb);
        int color = solid(thing.c().rgb);
        boolean glows = !half && thing.style() == Thing.DIAL_GLOW && !reading.isRound();
        double share = Math.clamp(share(reading, state), reading.isRound() ? -10.0 : -0.02, reading.isRound() ? 10.0 : 1.03);
        if (reading == Reading.RPM) {
            float from = (float) Math.min(1.0, state.redline() / most(reading, state));
            float out = glows ? 0.97F : half || thing.style() != Thing.DIAL_GLOW ? 0.95F : 0.7F;
            pen.arc(gauge.u(), gauge.v(), r * (out - (glows ? 0.05F : 0.09F)), r * out, gauge.start() - gauge.sweep() * from, gauge.start() - gauge.sweep(), base + 0.02F, on ? RED : 0xFFB82A22, on ? RED : 0xFFB82A22, on);
        }
        if (close && reading.isNumbered()) {
            numbers(pen, thing, state, gauge, base + 0.03F, ink, on, glows);
        }
        if (glows) {
            if (on) {
                float to = gauge.start() - gauge.sweep() * (float) Math.max(0.0, share);
                boolean over = reading == Reading.RPM && state.revs() > state.redline() || reading == Reading.TEMP && share > 0.82;
                int lit = over ? RED : color;
                pen.arc(gauge.u(), gauge.v(), r * 0.72F, r * 0.9F, gauge.start(), to, base + 0.03F, shade(lit, 0.7F), mix(lit, 0xFFFFFFFF, 0.3F), true);
                pen.hand(gauge.u(), gauge.v(), to, r * 0.66F, r * 0.94F, r * 0.03F, r * 0.03F, base + 0.05F, 0xFFFFFFFF, true);
            }
            return;
        }
        needle(pen, thing, gauge, reading, share, base, color, ink, on);
    }

    private static void needle(DashPen pen, Thing thing, Room.Gauge gauge, Reading reading, double share, float base, int color, int ink, boolean on) {
        float u = gauge.u();
        float v = gauge.v();
        float r = gauge.r();
        int style = thing.kind() == Thing.Kind.HALF ? thing.style() == 2 ? 2 : thing.style() : thing.style();
        float w = base + 0.09F;
        if (reading == Reading.CLOCK) {
            pen.hand(u, v, 90.0 - 360.0 * share, -0.12F * r, 0.52F * r, 0.07F * r, 0.04F * r, w, color, on);
            pen.hand(u, v, 90.0 - 360.0 * (share * 12.0 % 1.0), -0.16F * r, 0.84F * r, 0.045F * r, 0.025F * r, w + 0.03F, color, on);
        } else if (reading == Reading.COMPASS) {
            double at = 90.0 - 360.0 * share;
            pen.hand(u, v, at, 0.0F, 0.86F * r, 0.12F * r, 0.012F * r, w, color, on);
            pen.hand(u, v, at + 180.0, 0.0F, 0.6F * r, 0.12F * r, 0.012F * r, w, ink, on);
        } else {
            double at = gauge.start() - gauge.sweep() * share;
            switch (style) {
                case 1 -> pen.hand(u, v, at, -0.18F * r, 0.9F * r, 0.075F * r, 0.03F * r, w, color, on);
                case 2 -> { // (a thin one with a spade on it)
                    pen.hand(u, v, at, -0.24F * r, 0.9F * r, 0.035F * r, 0.018F * r, w, color, on);
                    double way = Math.toRadians(at);
                    pen.disc(u + 0.6F * r * (float) Math.cos(way), v + 0.6F * r * (float) Math.sin(way), 0.085F * r, w + 0.01F, color, on);
                }
                case 3 -> pen.hand(u, v, at, -0.14F * r, 0.94F * r, 0.035F * r, 0.035F * r, w, color, on);
                default -> pen.hand(u, v, at, -0.22F * r, 0.9F * r, 0.06F * r, 0.02F * r, w, color, on);
            }
        }
        int cap = switch (style) {
            case 2 -> 0xFFB08C46;
            case 0, 5 -> 0xFF8F949C;
            default -> 0xFF1B1C20;
        };
        pen.puck(u, v, (style == 1 ? 0.2F : 0.13F) * r, (style == 1 ? 0.16F : 0.09F) * r, w - 0.02F, w + 0.09F, cap, false);
    }

    /** The numbers round it, and what they're of. */
    private static void numbers(DashPen pen, Thing thing, DashState state, Room.Gauge gauge, float w, int ink, boolean on, boolean glows) {
        Reading reading = thing.reading();
        boolean half = thing.kind() == Thing.Kind.HALF;
        float r = gauge.r();
        double most = most(reading, state);
        double step = most / 8.0;
        float high = Math.max(1.5F, r * (half ? 0.17F : 0.19F));
        // Every one of them if there's room, or every other.
        String longest = Integer.toString((int) most);
        float wide = DashIcons.figures(longest).wide() * high / WheelLetters.HEIGHT;
        float apart = (float) Math.toRadians(gauge.sweep()) / 8.0F * r * 0.62F;
        int every = r < 6.5F ? 4 : step % 1.0 != 0.0 || wide * 1.12F > apart ? 2 : 1;
        float out = glows ? 0.54F : half ? 0.7F : 0.64F;
        if (!(glows && r < 11.0F)) {
            for (int i = 0; i <= 8; i += every) {
                double at = Math.toRadians(gauge.start() - gauge.sweep() * i / 8.0);
                String number = Integer.toString((int) Math.round(step * i));
                float size = high * (glows ? 0.75F : 1.0F);
                // (Long ones further in at the sides, to be clear of the marks.)
                float in = r * out - Math.max(0.0F, DashIcons.figures(number).wide() * size / WheelLetters.HEIGHT - size) * 0.42F * (float) Math.abs(Math.cos(at));
                write(pen, number, gauge.u() + (float) Math.cos(at) * in, gauge.v() + (float) Math.sin(at) * r * (half ? out + 0.02F : out), size, w, ink, on);
            }
        }
        if (glows) {
            // In the middle of all that light, what it says in figures: how fast it's going, or which gear it's in.
            String says = reading == Reading.SPEED ? state.says(Reading.SPEED) : state.says(Reading.GEAR);
            write(pen, says, gauge.u(), gauge.v() + (r < 11.0F ? 0.05F : 0.02F) * r, r * (r < 11.0F ? 0.6F : 0.42F), w, on ? 0xFFFFFFFF : mix(DARK, ink, 0.25F), on);
        }
        if (reading == Reading.SPEED ? r > 6.5F : r > 8.7F) {
            float foot = half ? 0.36F : glows ? r < 11.0F ? -0.5F : -0.42F : -0.4F;
            write(pen, reading == Reading.SPEED ? state.unit() : reading.label, gauge.u(), gauge.v() + foot * r, Math.max(1.3F, r * 0.14F), w, ink, on);
        }
    }

    /** {@code text} with its middle at ({@code u}, {@code v}), {@code high} points high. */
    private static void write(DashPen pen, String text, float u, float v, float high, float w, int color, boolean shines) {
        DashIcons.Figures figures = DashIcons.figures(text);
        float size = high / WheelLetters.HEIGHT;
        pen.drawn(figures.boxes(), u - figures.wide() * size / 2.0F, v + high / 2.0F, size, w, color, shines);
    }

    // ---- bars and figures ----

    /** What color a bar is at {@code at} of the way along: red where it's trouble. */
    private static int hue(Thing thing, DashState state, double share, double at) {
        Reading reading = thing.reading();
        boolean bad = switch (reading) {
            case RPM -> at > state.redline() / most(reading, state);
            case TEMP, BRAKES -> at > 0.82;
            case FUEL, OIL -> share < 0.14;
            default -> false;
        };
        return bad ? RED : solid(thing.b().rgb);
    }

    private static void bar(DashPen pen, Thing thing, DashState state) {
        Room lit = Room.lit(thing);
        boolean up = Room.isUpright(thing);
        boolean on = state.isOn();
        double share = on ? Math.clamp(share(thing.reading(), state), 0.0, 1.0) : 0.0;
        float length = up ? lit.high() : lit.wide();
        float w = thing.style() == 2 ? 0.07F : 0.11F;
        int back = solid(thing.a().rgb);
        if (thing.style() == 1) { // (all in one piece)
            float to = length * (float) share;
            along(pen, lit, up, 0.0F, length, w - 0.01F, mix(back, solid(thing.b().rgb), 0.14F), on);
            if (to > 0.05F) {
                int color = hue(thing, state, share, share);
                along(pen, lit, up, 0.0F, to, w, color, true);
                along(pen, lit, up, Math.max(0.0F, to - 0.7F), to, w + 0.02F, mix(color, 0xFFFFFFFF, 0.65F), true);
            }
            return;
        }
        int count = Math.clamp(Math.round(length / (thing.style() == 2 ? 1.6F : 2.3F)), 5, 32);
        float each = length / count;
        for (int i = 0; i < count; i++) {
            double at = (i + 0.5) / count;
            int color = hue(thing, state, share, at);
            boolean full = on && share > (i + 0.25) / count;
            along(pen, lit, up, i * each + each * 0.1F, (i + 1) * each - each * 0.1F, w, full ? color : mix(back, color, 0.17F), full || on);
        }
    }

    private static void along(DashPen pen, Room room, boolean up, float from, float to, float w, int color, boolean shines) {
        if (up) {
            pen.rect(room.u0(), room.v0() + from, room.u1(), room.v0() + to, w, color, shines);
        } else {
            pen.rect(room.u0() + from, room.v0(), room.u0() + to, room.v1(), w, color, shines);
        }
    }

    /** As long as it ever says, for each. */
    private static String longest(Reading reading, DashState state) {
        return switch (reading) {
            case SPEED -> state.topSpeed() >= 95.0 ? "888" : "88";
            case RPM -> state.redline() >= 9.5 ? "88888" : "8888";
            case OIL -> "88";
            case VOLTS -> "88.8";
            case OUTSIDE -> "-88";
            case CLOCK -> "88:88";
            case COMPASS -> "NW";
            case GEAR -> "8";
            case ODOMETER -> "888888";
            default -> "888";
        };
    }

    private static void figures(DashPen pen, Thing thing, DashState state, boolean close) {
        Room lit = Room.lit(thing);
        boolean on = state.isOn();
        boolean pale = thing.style() == 2;
        if (!on && !pale) {
            return;
        }
        String text = on ? state.says(thing.reading()) : "";
        String longest = longest(thing.reading(), state);
        int ink = solid(pale ? shade(thing.b().rgb, 0.9F) : thing.b().rgb);
        float w = 0.11F;
        DashIcons.Figures most = DashIcons.figures(longest.length() < text.length() ? text : longest);
        float size = Math.min(lit.high() / WheelLetters.HEIGHT, lit.wide() / most.wide());
        // What it's in, after it, if there's room for that.
        String unit = thing.reading() == Reading.SPEED ? state.unit() : "";
        float small = size * 0.5F;
        float beside = unit.isEmpty() ? 0.0F : DashIcons.figures(unit).wide() * small + size * 1.5F;
        if (most.wide() * size + beside > lit.wide()) {
            beside = 0.0F;
        }
        float right = lit.midU() + (most.wide() * size + beside) / 2.0F - beside;
        if (thing.style() == 1 && !text.isEmpty() && text.chars().allMatch(letter -> letter >= '0' && letter <= '9')) {
            strokes(pen, text, longest.length(), right, lit.midV(), WheelLetters.HEIGHT * size, most.wide() * size, w, ink, close ? mix(solid(thing.a().rgb), ink, 0.1F) : 0);
        } else if (!text.isEmpty()) {
            DashIcons.Figures now = DashIcons.figures(text);
            boolean middle = thing.reading() == Reading.GEAR || thing.reading() == Reading.COMPASS;
            float from = middle ? right - (most.wide() + now.wide()) * size / 2.0F : right - now.wide() * size;
            pen.drawn(now.boxes(), from, lit.midV() + WheelLetters.HEIGHT * size / 2.0F, size, w, ink, on);
        }
        if (beside > 0.0F && on && close) {
            pen.drawn(DashIcons.figures(unit).boxes(), right + size * 1.5F, lit.midV() - WheelLetters.HEIGHT * size / 2.0F + WheelLetters.HEIGHT * small, small, w, ink, on);
        }
    }

    /** Figures made of strokes, with the ones that aren't lit just to be seen, {@code wide} for {@code places} of them. */
    private static void strokes(DashPen pen, String text, int places, float right, float v, float high, float wide, float w, int ink, int unlit) {
        places = Math.max(places, text.length());
        float each = wide / places;
        float half = Math.min(each * 0.38F, high * 0.3F);
        float thick = Math.max(0.12F, high * 0.075F);
        float up = high / 2.0F;
        for (int i = 0; i < places; i++) {
            int at = text.length() - 1 - i;
            float u = right - each * (i + 0.5F);
            String on = at < 0 ? "" : STROKES[text.charAt(at) - '0'];
            for (char stroke : "abcdefg".toCharArray()) {
                boolean lit = on.indexOf(stroke) >= 0;
                if (!lit && unlit == 0) {
                    continue;
                }
                int color = lit ? ink : unlit;
                switch (stroke) {
                    case 'a' -> pen.rect(u - half, v + up - 2.0F * thick, u + half, v + up, w, color, true);
                    case 'g' -> pen.rect(u - half + 2.0F * thick, v - thick, u + half - 2.0F * thick, v + thick, w, color, true);
                    case 'd' -> pen.rect(u - half, v - up, u + half, v - up + 2.0F * thick, w, color, true);
                    case 'f' -> pen.rect(u - half, v + 0.2F * thick, u - half + 2.0F * thick, v + up - 2.2F * thick, w, color, true);
                    case 'b' -> pen.rect(u + half - 2.0F * thick, v + 0.2F * thick, u + half, v + up - 2.2F * thick, w, color, true);
                    case 'e' -> pen.rect(u - half, v - up + 2.2F * thick, u - half + 2.0F * thick, v - 0.2F * thick, w, color, true);
                    default -> pen.rect(u + half - 2.0F * thick, v - up + 2.2F * thick, u + half, v - 0.2F * thick, w, color, true);
                }
            }
        }
    }

    private static void lamp(DashPen pen, Thing thing, DashState state) {
        if (!state.isOn() || !state.warns(thing.warning())) {
            return;
        }
        float r = thing.w() / 2.0F;
        int color = solid(thing.b().rgb);
        int mark = mix(color, 0xFF000000, 0.78F);
        Room middle = new Room(-0.66F * r, -0.66F * r, 0.66F * r, 0.66F * r);
        switch (thing.style()) {
            case 0 -> {
                pen.disc(0.0F, 0.0F, r * 0.82F, 0.215F, mix(color, 0xFFFFFFFF, 0.16F), true);
                pen.icon(thing.warning().icon(), middle, 0.23F, mark, true);
            }
            case 1 -> {
                pen.rect(Room.all(thing).in(r * 0.14F), 0.185F, mix(color, 0xFFFFFFFF, 0.16F), true);
                pen.icon(thing.warning().icon(), middle, 0.2F, mark, true);
            }
            default -> pen.icon(thing.warning().icon(), new Room(-r, -r, r, r), 0.06F, color, true);
        }
    }

    // ---- switches ----

    private static void flip(DashPen pen, Thing thing, float over, boolean lit) {
        Room works = Room.works(thing);
        int color = solid(thing.a().rgb);
        int shine = solid(thing.b().rgb);
        float u = works.midU();
        float v = works.midV();
        String icon = thing.job().icon();
        if (lit && thing.style() != Thing.SWITCH_BUTTON && thing.style() != Thing.SWITCH_KEY) {
            pen.icon(icon, Room.picture(thing), 0.115F, mix(shine, 0xFFFFFFFF, 0.25F), true);
        }
        switch (thing.style()) {
            case Thing.SWITCH_ROCKER -> {
                // A seesaw: one end in, the other out, and a window in the top one.
                pen.rect(works, 0.11F, DARK, false);
                Room cap = works.in(0.4F);
                float up = Mth.lerp(over, 0.5F, 0.2F);
                float down = Mth.lerp(over, 0.2F, 0.5F);
                pen.box(cap.u0(), v, cap.u1(), cap.v1(), 0.1F, 0.32F, up, shade(color, 1.0F + 0.12F * over), false);
                pen.box(cap.u0(), cap.v0(), cap.u1(), v, 0.1F, down, 0.32F, shade(color, 0.96F - 0.12F * over), false);
                float bar = Math.min(1.1F, cap.high() * 0.09F);
                float foot = v + cap.high() * 0.24F;
                float w = Mth.lerp(0.5F, 0.32F, up) + 0.04F;
                pen.rect(-cap.wide() * 0.28F, foot - bar, cap.wide() * 0.28F, foot + bar, w, lit ? shine : mix(DARK, shine, 0.3F), lit);
            }
            case Thing.SWITCH_BUTTON -> {
                float r = thing.w() / 2.0F;
                float top = Mth.lerp(over, 0.44F, 0.2F);
                pen.disc(0.0F, 0.0F, r * 0.84F, 0.07F, lit ? shine : DARK, lit);
                pen.puck(0.0F, 0.0F, r * 0.76F, r * 0.7F, 0.05F, top, color, false);
                pen.icon(icon, Room.picture(thing), top + 0.015F, lit ? mix(shine, 0xFFFFFFFF, 0.25F) : shade(shine, 0.72F), lit);
            }
            case Thing.SWITCH_KEY -> {
                float top = Mth.lerp(over, 0.4F, 0.22F);
                pen.rect(works, 0.105F, DARK, false);
                pen.box(works.in(0.3F), 0.1F, top, color, false);
                pen.icon(icon, Room.picture(thing), top + 0.015F, lit ? mix(shine, 0xFFFFFFFF, 0.25F) : shade(shine, 0.8F), lit);
                float under = works.v0() + 1.0F;
                pen.rect(-works.wide() * 0.26F, under, works.wide() * 0.26F, under + 0.8F, top + 0.015F, lit ? shine : mix(color, 0xFF000000, 0.4F), lit);
            }
            case Thing.SWITCH_KNOB -> {
                float r = Math.min(works.wide(), works.high()) / 2.0F;
                pen.puck(u, v, r, r * 0.96F, 0.1F, 0.2F, shade(color, 0.7F), false);
                pen.puck(u, v, r * 0.74F, r * 0.66F, 0.2F, 0.72F, color, false);
                double at = Mth.lerp(over, 135.0F, 45.0F);
                pen.hand(u, v, at, 0.0F, r * 0.62F, r * 0.09F, r * 0.09F, 0.74F, lit ? shine : 0xFFE8EAEE, lit);
                pen.hand(u, v, at, r * 0.78F, r * 0.95F, r * 0.08F, r * 0.08F, 0.215F, lit ? shine : shade(shine, 0.6F), lit);
            }
            default -> {
                boolean covered = thing.style() == Thing.SWITCH_COVERED;
                float r = Math.min(works.wide(), works.high()) * 0.26F;
                float reach = works.high() * 0.36F * Mth.lerp(over, -1.0F, 1.0F);
                pen.puck(u, v, r * 1.25F, r, 0.1F, 0.24F, 0xFF8E949C, false);
                float out = covered ? 0.72F : 0.95F;
                int lever = covered ? STEEL : color;
                pen.rod(new float[] {u, v, 0.16F}, new float[] {u, v + reach, out}, 0.13F, lever, false);
                pen.rod(new float[] {u, v + reach * 0.94F, out - 0.05F}, new float[] {u, v + reach * 1.12F, out + 0.1F}, 0.17F, shade(lever, 1.08F), false);
                if (covered) {
                    cover(pen, works, over, color);
                }
            }
        }
    }

    /** The cover over a switch nobody's to flip by accident: hinged along its top, and out of the way when it's on. */
    private static void cover(DashPen pen, Room works, float over, int color) {
        float at = Mth.lerp(over, 0.0F, 105.0F) * Mth.DEG_TO_RAD;
        float up = Mth.cos(at);
        float out = Mth.sin(at);
        float high = works.high() * 0.92F;
        float hinge = works.v1();
        // (Points along the plate are about a ninth of a pixel, which is what it stands out in.)
        float pixel = 0.115F;
        float u0 = works.u0() + 0.3F;
        float u1 = works.u1() - 0.3F;
        float deep = 0.95F;
        // Where a place on it goes, so far down from the hinge and so far out, with it shut.
        java.util.function.BiFunction<Float, Float, float[]> put = (down, w) -> new float[] {hinge - down * up + w / pixel * out * 1.0F, 0.14F + w * up + down * pixel * out};
        float[] topIn = put.apply(0.0F, deep - 0.12F);
        float[] topOut = put.apply(0.0F, deep);
        float[] footIn = put.apply(high, deep - 0.12F);
        float[] footOut = put.apply(high, deep);
        pen.slab(new float[] {u0, footIn[0], footIn[1], u1, footIn[0], footIn[1], u1, topIn[0], topIn[1], u0, topIn[0], topIn[1]},
                new float[] {u0, footOut[0], footOut[1], u1, footOut[0], footOut[1], u1, topOut[0], topOut[1], u0, topOut[0], topOut[1]}, color, false);
        float[] back = put.apply(0.0F, 0.0F);
        float[] foot = put.apply(high, 0.35F);
        for (int side = 0; side < 2; side++) {
            float a = side == 0 ? u0 : u1 - 0.5F;
            float b = a + 0.5F;
            pen.slab(new float[] {a, foot[0], foot[1], b, foot[0], foot[1], b, back[0], back[1], a, back[0], back[1]},
                    new float[] {a, footOut[0], footOut[1], b, footOut[0], footOut[1], b, topOut[0], topOut[1], a, topOut[0], topOut[1]}, shade(color, 0.92F), false);
        }
    }

    // ---- vents, and the glovebox ----

    private static void vent(DashPen pen, Thing thing, float shut) {
        Room inside = Room.inside(thing);
        int color = solid(thing.a().rgb);
        int style = thing.style();
        if (style == 3) { // (a grille, with something that slides across behind it)
            if (shut > 0.02F) {
                pen.rect(inside.u0(), inside.v1() - inside.high() * shut, inside.u1(), inside.v1(), 0.06F, shade(color, 0.62F), false);
            }
        } else {
            boolean upright = style == 2;
            float across = upright ? inside.wide() : inside.high();
            int count = Math.max(2, Math.round(across / 3.3F));
            float each = across / count;
            // Edge on when they're open, and one over the next when they're shut.
            float turn = Mth.lerp(shut, 68.0F, 4.0F) * Mth.DEG_TO_RAD;
            float flat = each * 0.54F * Mth.cos(turn);
            float deep = each * 0.115F * 0.54F * Mth.sin(turn);
            float w = thing.isRound() ? 0.26F : 0.24F;
            float r = thing.w() * 0.41F;
            for (int i = 0; i < count; i++) {
                float at = (upright ? inside.u0() : inside.v0()) + each * (i + 0.5F);
                float half = thing.isRound() ? (float) Math.sqrt(Math.max(0.0F, r * r - at * at)) : (upright ? inside.high() : inside.wide()) / 2.0F;
                int shaded = shade(color, 1.04F - 0.1F * i / count);
                float[] foot;
                float[] top;
                if (upright) {
                    foot = new float[] {at - flat, -half, w - deep - 0.03F, at + flat, -half, w + deep - 0.03F, at + flat, half, w + deep - 0.03F, at - flat, half, w - deep - 0.03F};
                } else {
                    foot = new float[] {-half, at - flat, w + deep - 0.03F, half, at - flat, w + deep - 0.03F, half, at + flat, w - deep - 0.03F, -half, at + flat, w - deep - 0.03F};
                }
                top = foot.clone();
                for (int j = 0; j < 4; j++) {
                    top[j * 3 + 2] += 0.03F;
                }
                // (Thick enough at the edge to see it end on.)
                float thick = 0.5F * Mth.sin(turn);
                for (int j = 0; j < 4; j++) {
                    boolean near = upright ? j == 1 || j == 2 : j < 2;
                    if (near) {
                        top[j * 3 + (upright ? 0 : 1)] += upright ? thick : -thick;
                    }
                }
                pen.slab(foot, top, shaded, false);
            }
        }
        if (thing.isRound()) {
            pen.puck(0.0F, 0.0F, thing.w() * 0.1F, thing.w() * 0.075F, 0.2F, 0.46F, solid(thing.c().rgb), false);
        } else if (thing.h() >= 9) {
            // What you push along to shut it.
            float u = Mth.lerp(shut, -1.0F, 1.0F) * Math.min(4.0F, inside.wide() * 0.18F);
            pen.box(u - 1.3F, inside.v0() + 0.4F, u + 1.3F, inside.v0() + 2.2F, 0.2F, 0.52F, 0.52F, shade(solid(thing.c().rgb), 1.25F), false);
        }
    }

    private static void glovebox(DashPen pen, Thing thing, Plate plate, float open) {
        if (open < 0.01F) {
            return;
        }
        Room all = Room.all(thing);
        int color = solid(thing.a().rgb);
        pen.rect(all, 0.225F, 0xFF08090A, false);
        pen.rect(all.u0() + 1.0F, all.v0(), all.u1() - 1.0F, all.v0() + all.high() * 0.3F, 0.235F, 0xFF191A1D, false);
        // The lid comes down about its foot, with its inside up.
        float pixel = plate.y().length();
        float at = open * 112.0F * Mth.DEG_TO_RAD;
        float up = all.high() * Mth.cos(at);
        float out = all.high() * pixel * Mth.sin(at);
        float hinge = all.v0();
        float thick = 0.16F;
        float du = thick / pixel * Mth.sin(at);
        float dw = thick * Mth.cos(at);
        float w = 0.24F;
        float[] inner = {all.u0(), hinge, w, all.u1(), hinge, w, all.u1(), hinge + up, w + out, all.u0(), hinge + up, w + out};
        float[] outer = {all.u0(), hinge - du, w + dw, all.u1(), hinge - du, w + dw, all.u1(), hinge + up - du, w + out + dw, all.u0(), hinge + up - du, w + out + dw};
        pen.slab(outer, inner, shade(color, 0.72F), false);
    }

    // ---- light strips, and what's on a screen that's only for show ----

    /** How bright a strip is: steady, or up and down as if it breathed. */
    private static float bright(Thing thing, DashState state) {
        return !state.isOn() ? 0.0F : thing.style() == 0 ? 1.0F : 0.55F + 0.45F * (float) Math.sin(state.time() * 1.9);
    }

    private static void strip(DashPen pen, Thing thing, DashMount mount, int index, DashState state) {
        int color = solid(thing.b().rgb);
        float bright = bright(thing, state);
        int now = bright <= 0.0F ? mix(0xFF2A2C30, color, 0.18F) : mix(shade(color, 0.35F), mix(color, 0xFFFFFFFF, 0.22F), bright);
        var ribbon = mount.ribbons.get(index);
        for (int i = 0; i + 3 < ribbon.size(); i += 2) {
            pen.free(ribbon.get(i), ribbon.get(i + 1), ribbon.get(i + 3), ribbon.get(i + 2), now, now, bright > 0.0F);
        }
    }

    private static void screen(DashPen pen, Thing thing, DashState state) {
        Room picks = Room.picks(thing);
        float w = Room.glassOff(thing) + 0.02F;
        if (!state.isOn()) {
            return;
        }
        pen.rect(picks, w, 0xFF10161F, true);
        float bar = picks.high() * (thing.style() == Thing.SCREEN_TALL ? 0.09F : 0.15F);
        pen.rect(picks.u0(), picks.v1() - bar, picks.u1(), picks.v1(), w + 0.01F, 0xFF1C2735, true);
        write(pen, state.says(Reading.CLOCK), picks.midU(), picks.v1() - bar / 2.0F, bar * 0.62F, w + 0.02F, 0xFFE6EEF6, true);
        int[] colors = {0xFF3E8EE0, 0xFF46B36B, 0xFFE0943A, 0xFFC2519A, 0xFF7A63D6, 0xFF3BB2C4, 0xFFD0524A, 0xFF8A97A6};
        int columns = 4;
        int rows = thing.style() == Thing.SCREEN_TALL ? 4 : 2;
        float cell = Math.min(picks.wide() / columns, (picks.high() - bar) / rows);
        for (int i = 0; i < columns * rows; i++) {
            float u = picks.midU() + (i % columns - (columns - 1) / 2.0F) * picks.wide() / columns;
            float v = picks.v0() + (rows - 0.5F - i / columns) * (picks.high() - bar) / rows;
            float half = cell * 0.32F;
            int color = colors[i % colors.length];
            pen.rect(u - half, v - half, u + half, v + half, w + 0.01F, color, true);
            pen.rect(u - half * 0.45F, v - half * 0.45F, u + half * 0.45F, v + half * 0.45F, w + 0.02F, mix(color, 0xFFFFFFFF, 0.7F), true);
        }
    }

    // ---- light over all that ----

    private static void glow(DashPen pen, Thing thing, DashState state, int index) {
        int rgb = thing.b().rgb;
        switch (thing.kind()) {
            case LAMP -> {
                if (state.warns(thing.warning())) {
                    float r = thing.w() / 2.0F * (thing.style() == 0 ? 0.75F : 0.95F);
                    pen.arc(0.0F, 0.0F, r, r + 3.5F, 0.0F, 360.0F, 0.27F, faint(rgb, 0.4F), faint(rgb, 0.0F), true);
                }
            }
            case DIAL -> {
                if (thing.style() == Thing.DIAL_GLOW && !thing.reading().isRound()) {
                    Room.Gauge gauge = Room.gauge(thing);
                    float to = gauge.start() - gauge.sweep() * (float) Math.clamp(share(thing.reading(), state), 0.0, 1.0);
                    int color = thing.c().rgb;
                    pen.arc(0.0F, 0.0F, gauge.r() * 0.9F, gauge.r() * 1.1F, gauge.start(), to, 0.34F, faint(color, 0.35F), faint(color, 0.0F), true);
                    pen.arc(0.0F, 0.0F, gauge.r() * 0.5F, gauge.r() * 0.72F, gauge.start(), to, 0.16F, faint(color, 0.0F), faint(color, 0.3F), true);
                }
            }
            case SWITCH -> {
                if (state.isLit(index)) {
                    if (thing.style() == Thing.SWITCH_BUTTON) {
                        float r = thing.w() / 2.0F;
                        pen.arc(0.0F, 0.0F, r * 0.86F, r + 2.2F, 0.0F, 360.0F, 0.28F, faint(rgb, 0.4F), faint(rgb, 0.0F), true);
                    } else {
                        pen.halo(Room.picture(thing), 1.3F, thing.style() == Thing.SWITCH_KEY ? 0.46F : 0.13F, rgb, 0.18F);
                    }
                }
            }
            case FIGURES -> {
                if (thing.style() != 2) {
                    pen.halo(Room.glass(thing).in(1.2F), 2.6F, 0.36F, rgb, 0.13F);
                }
            }
            case STRIP -> {
                float bright = bright(thing, state);
                pen.halo(Room.all(thing), 2.5F + thing.h(), 0.1F, rgb, 0.32F * bright);
            }
            case VENT -> air(pen, thing, state, index);
            default -> {
            }
        }
    }

    /** Wisps of what's blowing out of a vent. */
    private static void air(DashPen pen, Thing thing, DashState state, int index) {
        float blows = Math.abs(state.blows()) * (1.0F - state.over(index));
        if (blows < 0.05F) {
            return;
        }
        int color = state.blows() > 0.0F ? 0xFFB67A : 0x9ADCFF;
        Room inside = Room.inside(thing);
        int count = Math.clamp(Math.round(inside.wide() / 5.0F), 2, 6);
        for (int i = 0; i < count; i++) {
            float t = (float) ((state.time() * 0.7 + i * 0.37 + index * 0.21) % 1.0);
            float u = inside.u0() + inside.wide() * (i + 0.5F) / count;
            float v = inside.v0() + inside.high() * (0.25F + 0.5F * ((i * 7 + index * 3) % 5) / 4.0F);
            float sway = (float) Math.sin(state.time() * 2.0 + i * 1.7) * 1.6F * t;
            float near = 0.5F + t * 5.0F;
            float far = near + 1.8F;
            int in = faint(color, 0.0F);
            int out = faint(color, 0.3F * blows * (1.0F - t) * Math.min(1.0F, t * 6.0F));
            float half = 0.45F + 0.8F * t;
            pen.quad(new float[] {u - half + sway, v, near, u + half + sway, v, near, u + half + sway * 1.3F, v - 0.6F, far, u - half + sway * 1.3F, v - 0.6F, far}, new int[] {out, out, in, in});
            pen.quad(new float[] {u + sway, v - half, near, u + sway, v + half, near, u + sway * 1.3F, v + half - 0.6F, far, u + sway * 1.3F, v - half - 0.6F, far}, new int[] {out, out, in, in});
        }
    }
}
