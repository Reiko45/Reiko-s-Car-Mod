package com.reiko.cars.bikeparts;

import static com.reiko.cars.glass.ShapeMaker.BODY;
import static com.reiko.cars.glass.ShapeMaker.DETAIL;
import static com.reiko.cars.glass.ShapeMaker.TRIM;
import static com.reiko.cars.glass.ShapeMaker.hash;
import static com.reiko.cars.glass.ShapeMaker.mix;
import static com.reiko.cars.glass.ShapeMaker.shade;

import com.reiko.cars.bikeparts.TankDesign.Finish;
import com.reiko.cars.bikeparts.TankDesign.Metal;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.glass.ShapeMaker.Patch;
import org.jetbrains.annotations.Nullable;

/** What fairings and tails of people's own look like, made to fit whatever motorcycle they're on (see {@link Fit}). */
final class SkinShapes extends Smith {
    /** How thick the metal looks. */
    private static final float DEEP = 0.32F;
    private static final int WHITE = 0xF4F4F1;

    /** A sheet that's the same on both sides of a motorcycle: {@code t} is how far back on it, and {@code s} how far down from its top edge, 0 to 1. */
    private interface Sheet {
        /** How far out it is there, and how high, as it's drawn. */
        float[] drawn(float t, float s);

        /** Where that is, on the right. */
        float[] at(float t, float s);

        /** Which way it'd look if it were the same all along, where going down it is {@code down}. */
        default float[] square(float[] down) {
            return new float[] {-down[1], down[0], 0.0F};
        }
    }

    /** What's on the sheet at a place on it. */
    private interface Look {
        /** 0 for the sheet itself, {@link #HOLE}, {@link #DARK}, or a color. */
        int at(float t, float s, int side);
    }

    private static final int HOLE = 1;
    private static final int DARK = 2;

    private final Metal metal;
    private final Finish finish;
    private final boolean painted;

    private SkinShapes(Metal metal, Finish finish) {
        this.metal = metal;
        this.finish = finish;
        this.painted = finish == Finish.PAINT;
    }

    static PartMesh make(ShapedDesign design, String shape, String model) {
        Fit fit = Fit.of(design, model);
        if (design instanceof FairingDesign fairing) {
            SkinShapes out = new SkinShapes(fairing.metal(), fairing.finish());
            out.fairing(fairing, (Fit.Nose) fit);
            return out.m.make(shape, model);
        }
        TailDesign tail = (TailDesign) design;
        SkinShapes out = new SkinShapes(tail.metal(), tail.finish());
        return out.m.make(shape, model, out.tail(tail, (Fit.Tail) fit));
    }

    // ---- fairings ----

    private void fairing(FairingDesign design, Fit.Nose fit) {
        float end = design.end();
        Sheet sheet = new Sheet() {
            @Override
            public float[] drawn(float t, float s) {
                return design.skin(t * end, s);
            }

            @Override
            public float[] at(float t, float s) {
                float[] at = design.skin(t * end, s);
                return fit.at(design, t * end, at[0], at[1]);
            }
        };
        float[] vented = design.vented();
        String number = design.number();
        boolean behind = design.isLong() && design.vents() == Vents.NONE;
        // (The number goes where the vents would, or if there are any, in front of them.)
        float nv = behind ? vented[0] : 4.9F;
        float nu = behind ? vented[1] : Curve.mix(design.low(nv), design.top(nv), 0.44F);
        float nr = Math.min(2.5F, behind ? vented[3] * 0.66F : (design.top(nv) - design.low(nv)) * 0.36F);
        Look look = (t, s, side) -> {
            float v = t * end;
            float[] at = design.skin(v, s);
            int cut = design.vents().at((v - vented[0]) / vented[2] * 2.0F, (at[1] - vented[1]) / vented[3] * 2.0F, vented[2], vented[3]);
            if (cut != 0) {
                return cut == 1 ? HOLE : DARK;
            }
            if (!number.isEmpty() && s > 0.12F) {
                int plate = roundel(number, side > 0 ? nv - v : v - nv, at[1] - nu, nr);
                if (plate != 0) {
                    return plate;
                }
            }
            float top = design.top(v);
            float low = design.low(v);
            return design.stripe().is(at[0], (at[1] - low) / Math.max(0.1F, top - low), v / Math.max(9.0F, end), v) ? design.color(FairingDesign.STRIPE_COLOR) | 0xFF000000 : 0;
        };
        float[] stops = stops(design);
        sheet(sheet, look, stops, 8, end, 13.0F, true, t -> t * end > FairingDesign.BROW - 0.05F, true, false);
        // Underneath: a chin behind its nose, and a belly under the engine.
        for (int i = 1; i < stops.length; i++) {
            if (design.isClosed(stops[i - 1] * end) && design.isClosed(stops[i] * end)) {
                float[] a = sheet.at(stops[i - 1], 1.0F);
                float[] b = sheet.at(stops[i], 1.0F);
                plate(bone(painted), 0, "under", painted ? PRIMED : shade(metal.color, 0.8F) & 0xFFFFFF, new float[] {0, -1, -0.2F}, flip(a, -1), a, b, flip(b, -1));
            }
        }
        bowl(design, fit, sheet);
        if (design.screen().isThere()) {
            screen(design, sheet, end);
        }
        if (design.nose() == FairingDesign.Nose.BEAK) {
            beak(design, fit);
        }
        stays(design, fit);
    }

    /** How far back it's drawn from: closer together where it turns. */
    private static float[] stops(FairingDesign design) {
        float[] near = {0.0F, 0.7F, 1.5F, 2.3F, 3.0F, 3.7F, 4.6F, 5.5F, 6.4F, 7.2F};
        float end = design.end();
        if (!design.isLong()) {
            return shares(near, end);
        }
        float[] far = {7.6F, 8.0F, 8.4F, 9.2F, 10.1F, 11.0F};
        int more = Math.max(2, Math.round((end - 11.0F) / 1.6F));
        float[] out = java.util.Arrays.copyOf(near, near.length + far.length + more);
        System.arraycopy(far, 0, out, near.length, far.length);
        for (int i = 1; i <= more; i++) {
            out[near.length + far.length + i - 1] = 11.0F + (end - 11.0F) * i / more;
        }
        return shares(out, end);
    }

    private static float[] shares(float[] at, float end) {
        float[] out = new float[at.length];
        for (int i = 0; i < out.length; i++) {
            out[i] = Math.min(1.0F, at[i] / end);
        }
        return out;
    }

    /** Where the headlight sits: the sheet goes in from the edge of its nose to a hole in the middle. */
    private void bowl(FairingDesign design, Fit.Nose fit, Sheet sheet) {
        float middle = (design.top(0.0F) + design.low(0.0F)) / 2.0F;
        float[] eye = fit.at(design, 0.0F, 0.0F, middle);
        float deep = 0.9F * fit.k();
        float high = (design.top(0.0F) - design.low(0.0F)) / 2.0F;
        float r = Math.min(1.5F, Math.min(high, design.wide(0.0F)) * 0.72F) * fit.k();
        int steps = 8;
        Patch in = m.patch("bowl", 8, 8, (x, y) -> painted ? shade(PRIMED, 0.95F - 0.05F * y) : metal(metal.color, finish == Finish.POLISHED, y / 8.0F, x, y));
        float[][] rim = new float[2 * steps + 2][];
        float[][] ring = new float[2 * steps + 2][];
        for (int j = 0; j <= steps; j++) {
            float s = (float) j / steps;
            double turn = Math.toRadians(90.0F - 180.0F * s * 0.92F);
            rim[j] = sheet.at(0.0F, s);
            ring[j] = new float[] {r * (float) Math.cos(turn), eye[1] + r * (float) Math.sin(turn), eye[2] + deep};
            rim[2 * steps + 1 - j] = flip(rim[j], -1);
            ring[2 * steps + 1 - j] = flip(ring[j], -1);
        }
        for (int i = 0; i < rim.length; i++) {
            int next = (i + 1) % rim.length;
            quad(bone(painted), 0, in, rim[i], rim[next], ring[next], ring[i], 0, 0, 8, 8, new float[] {0, 0, -1});
        }
        plate(TRIM, 0, "eye", INSIDE, new float[] {0, 0, -1}, java.util.Arrays.stream(ring).filter(at -> true).toArray(float[][]::new));
        if (design.nose() == FairingDesign.Nose.DUCTS) {
            float wide = Math.max(design.wide(1.6F) * 0.76F, 1.9F);
            float u = Curve.mix(design.low(1.6F), design.top(1.6F), 0.42F);
            for (int side = -1; side <= 1; side += 2) {
                float[] at = fit.at(design, 1.0F, side * wide, u);
                duct(at, 0.62F * fit.k(), 1.1F * fit.k());
            }
        }
    }

    /** A round mouth that looks forward, with nothing but dark in it. */
    private void duct(float[] at, float r, float long_) {
        int sides = 10;
        Patch lip = m.patch("duct", sides, 4, (x, y) -> y == 0 ? shade(0x9BA1AB, 1.1F) : painted ? shade(0x3A3C42, 1.0F) : shade(metal.color, 0.8F));
        float[][] front = new float[sides][];
        float[][] back = new float[sides][];
        float[][] deep = new float[sides][];
        for (int i = 0; i < sides; i++) {
            double turn = 2.0 * Math.PI * i / sides;
            float x = (float) Math.sin(turn);
            float y = (float) Math.cos(turn);
            front[i] = new float[] {at[0] + x * r, at[1] + y * r * 0.8F, at[2] - long_ * 0.6F};
            back[i] = new float[] {at[0] + x * r * 1.25F, at[1] + y * r, at[2] + long_};
            deep[i] = new float[] {at[0] + x * r * 0.86F, at[1] + y * r * 0.68F, at[2] - long_ * 0.6F};
        }
        for (int i = 0; i < sides; i++) {
            int next = (i + 1) % sides;
            float[] out = Way.minus(Way.mix(front[i], back[next], 0.5F), new float[] {at[0], at[1], at[2]});
            quad(TRIM, 0, lip, front[i], front[next], back[next], back[i], i, 0, i + 1, 4, new float[] {out[0], out[1], 0});
        }
        plate(TRIM, 0, "ductrim", 0x9BA1AB, new float[] {0, 0, -1}, front);
        for (float[] each : deep) {
            each[2] -= 0.02F;
        }
        plate(TRIM, 0, "ductmouth", 0x08090A, new float[] {0, 0, -1}, deep);
    }

    /** The screen: its foot goes round the opening from one side to the other, and it leans back from there. */
    private void screen(FairingDesign design, Sheet sheet, float end) {
        Screen glass = design.screen();
        float tall = design.screenTall();
        float lean = (float) Math.tan(Math.toRadians(design.screenLean()));
        int across = 7;
        int up = 3;
        int wide = 34;
        int high = Math.max(6, Math.round(tall * 4.0F));
        Patch pane = m.patch("screen", wide, high, (x, y) -> {
            boolean edge = y == 0 || x == 0;
            boolean foot = y >= high - 1;
            if (foot) {
                return shade(0x17181B, 1.0F);
            }
            // (A bright line across it, where the sky's in it.)
            float shine = Math.abs(x + y * 0.8F - wide * 0.42F);
            int alpha = Math.min(255, glass.dense + (edge ? 90 : 0) + (shine < 1.6F ? 34 : shine < 3.0F ? 14 : 0));
            return shade(shine < 1.6F ? mix(glass.color, 0xFFFFFF, 0.5F) : glass.color, edge ? 0.8F : 1.0F, alpha);
        });
        float brow = FairingDesign.BROW / end;
        float hands = (FairingDesign.HANDS - 0.25F) / end;
        for (int side = -1; side <= 1; side += 2) {
            float[][][] at = new float[across + 1][up + 1][];
            for (int i = 0; i <= across; i++) {
                float q = (float) i / across;
                float[] foot = sheet.at(Curve.mix(brow, hands, (float) Math.pow(q, 1.5)), 0.0F);
                float falls = tall * (1.0F - 0.7F * (float) Math.pow(q, 2.4));
                for (int j = 0; j <= up; j++) {
                    float r = (float) j / up;
                    float bulge = 0.35F * (float) Math.sin(Math.PI * r);
                    float back = falls * lean * r * (1.0F - 0.62F * q);
                    at[i][j] = new float[] {side * (foot[0] * (1.0F - 0.2F * r * r) + bulge * q), foot[1] + falls * r + bulge * 0.4F * (1.0F - q), foot[2] + 0.06F + back - bulge * (1.0F - q)};
                }
            }
            for (int i = 0; i < across; i++) {
                for (int j = 0; j < up; j++) {
                    float[] a = at[i][j];
                    float[] b = at[i + 1][j];
                    float[] c = at[i + 1][j + 1];
                    float[] d = at[i][j + 1];
                    float[] out = {side * (0.2F + i), 0.6F, -2.0F};
                    float u0 = wide - (float) i / across * wide;
                    float u1 = wide - (float) (i + 1) / across * wide;
                    quad(TRIM, 0, pane, a, b, c, d, u0, high - (float) j / up * high, u1, high - (float) (j + 1) / up * high, out);
                    quad(TRIM, 0, pane, a, b, c, d, u0, high - (float) j / up * high, u1, high - (float) (j + 1) / up * high, new float[] {-out[0], -out[1], -out[2]});
                }
            }
            // The screws it's held by.
            for (int i = 1; i < across; i += 2) {
                float[] on = at[i][0];
                box(TRIM, DETAIL, "screenscrew", 0xB9BEC6, on[0] - 0.12F, on[1] + 0.12F, on[2] - 0.2F, on[0] + 0.12F, on[1] + 0.36F, on[2] + 0.04F);
            }
        }
    }

    /** Out over the wheel, and down at the end. */
    private void beak(FairingDesign design, Fit.Nose fit) {
        float k = fit.k();
        boolean tipped = design.stripe() == Stripe.NOSE; // (then it's part of that)
        int bone = tipped ? TRIM : bone(painted);
        int color = tipped ? design.color(FairingDesign.STRIPE_COLOR) : painted ? PRIMED : metal.color;
        float[] from = fit.at(design, 0.35F, 0.0F, design.low(0.35F) + 0.35F);
        float wide = Math.min(2.6F, design.wide(0.35F) * 0.92F) * k;
        float[][] rows = {{wide, from[1], from[2]}, {wide * 0.92F, from[1] - 0.35F * k, from[2] - 2.6F * k}, {wide * 0.34F, from[1] - 1.5F * k, from[2] - 6.4F * k}};
        for (int i = 1; i < rows.length; i++) {
            float[] a = rows[i - 1];
            float[] b = rows[i];
            for (int side = -1; side <= 1; side += 2) {
                float[] ridge = {0.0F, a[1] + 0.45F * k, a[2]};
                float[] next = {0.0F, b[1] + (i == 2 ? 0.1F : 0.42F) * k, b[2]};
                float[] out = {side * a[0], a[1], a[2]};
                float[] far = {side * b[0], b[1], b[2]};
                plate(bone, 0, "beak", color, new float[] {side * 0.3F, 1, -0.3F}, ridge, out, far, next);
                plate(TRIM, 0, "beakunder", INSIDE, new float[] {0, -1, 0.2F}, new float[] {0, a[1] + 0.1F * k, a[2]}, out, far, new float[] {0, b[1] - 0.02F, b[2]});
                float[] lip = {side * a[0] * 1.02F, a[1] - 0.5F * k, a[2]};
                float[] tip = {side * b[0] * 1.02F, b[1] - (i == 2 ? 0.12F : 0.5F) * k, b[2]};
                plate(bone, 0, "beak", color, new float[] {side, 0, 0}, out, far, tip, lip);
                plate(TRIM, 0, "beakunder", INSIDE, new float[] {-side, 0, 0}, out, far, tip, lip);
            }
        }
        float[] end = rows[2];
        plate(bone, 0, "beak", color, new float[] {0, 0, -1}, new float[] {-end[0], end[1], end[2]}, new float[] {end[0], end[1], end[2]}, new float[] {end[0], end[1] - 0.12F * k, end[2]},
                new float[] {-end[0], end[1] - 0.12F * k, end[2]});
    }

    /** What holds it. */
    private void stays(FairingDesign design, Fit.Nose fit) {
        float v = 6.2F;
        float[] at = design.skin(v, 0.55F);
        for (int side = -1; side <= 1; side += 2) {
            float[] on = fit.at(design, v, side * (at[0] - 0.3F), at[1]);
            float[] to = fit.turns() ? new float[] {side * com.reiko.cars.custom.BikeStance.LEGS, 0.4F, -0.6F} : new float[] {side * 1.0F, fit.stayY() - 0.6F, fit.stayZ() + 0.6F};
            rod(TRIM, 0, "stay", BLACK, false, 0.22F, on, to);
        }
        if (design.isLong() && design.end() > 14.0F) { // (and down by the engine)
            float far = Math.min(design.end() - 1.0F, 17.5F);
            float[] low = design.skin(far, 0.62F);
            for (int side = -1; side <= 1; side += 2) {
                float[] on = fit.at(design, far, side * (low[0] - 0.25F), low[1]);
                rod(TRIM, DETAIL, "stay", BLACK, false, 0.2F, on, new float[] {side * 1.6F, on[1] + 0.3F, on[2] + 0.4F});
            }
        }
    }

    // ---- tails ----

    /** @return where the license plate goes on it, as {@link PartMesh#plate} has it */
    private float[] tail(TailDesign design, Fit.Tail fit) {
        boolean cowl = design.isCowl();
        Sheet sheet = new Sheet() {
            @Override
            public float[] drawn(float t, float s) {
                return design.skin(t, s, fit.tire());
            }

            @Override
            public float[] at(float t, float s) {
                float[] at = design.skin(t, s, fit.tire());
                return fit.at(design, t, at[0], at[1]);
            }

            @Override
            public float[] square(float[] down) {
                return cowl ? Sheet.super.square(down) : new float[3];
            }
        };
        float along = cowl ? TailDesign.AHEAD + design.behind() : (float) Math.toRadians(design.round() + 30.0F) * fit.gap();
        float[] vented = design.vented();
        String number = design.number();
        float nr = Math.min(1.9F, (cowl ? design.wide(0.45F) : design.wide(0.6F) + fit.tire()) * 0.86F);
        float nt = cowl ? 0.45F : 0.52F;
        Look look = (t, s, side) -> {
            float[] at = design.skin(t, s, fit.tire());
            float top = design.top(t);
            float low = design.low(t);
            int cut = design.vents().at((t - vented[0]) / vented[2] * 2.0F, (vented[1] - s) / vented[3] * 2.0F, vented[2] * along, vented[3] * (cowl ? 7.0F : 9.0F));
            if (cut != 0) {
                return cut == 1 ? HOLE : DARK;
            }
            if (!number.isEmpty() && at[1] > (cowl ? low + (top - low) * 0.5F : -1.0F)) {
                int plate = roundel(number, at[0] * side, (nt - t) * along, nr); // (on top of it, to be read from behind)
                if (plate != 0) {
                    return plate;
                }
            }
            return design.stripe().is(at[0], (at[1] - low) / Math.max(0.1F, top - low), t, t * along) ? design.color(TailDesign.STRIPE_COLOR) | 0xFF000000 : 0;
        };
        int steps = cowl ? 10 : Math.max(6, Math.round((design.round() + 30.0F) / 11.0F));
        float[] stops = new float[steps + 1];
        for (int i = 0; i <= steps; i++) {
            stops[i] = (float) i / steps;
        }
        sheet(sheet, look, stops, cowl ? 8 : 9, along, cowl ? 6.5F : 9.0F, !cowl || design.vents() != Vents.NONE, t -> false, !cowl, !cowl);
        if (cowl) {
            under(sheet, stops);
        } else {
            bars(design, fit);
        }
        return tag(design, fit);
    }

    /** Both ends of a tail, and its underside. */
    private void under(Sheet sheet, float[] stops) {
        for (int i = 1; i < stops.length; i++) {
            float[] a = sheet.at(stops[i - 1], 1.0F);
            float[] b = sheet.at(stops[i], 1.0F);
            plate(TRIM, 0, "undertail", INSIDE, new float[] {0, -1, 0}, flip(a, -1), a, b, flip(b, -1));
        }
        for (int end = 0; end < 2; end++) {
            float[][] all = new float[18][];
            for (int j = 0; j <= 8; j++) {
                all[j] = sheet.at(end, j / 8.0F);
                all[17 - j] = flip(all[j], -1);
            }
            boolean back = end == 1;
            plate(back ? bone(painted) : TRIM, 0, back ? "tailend" : "undertail", back ? painted ? PRIMED : metal.color : INSIDE, new float[] {0, 0, back ? 1 : -1}, all);
        }
    }

    /** What holds a fender up. */
    private void bars(TailDesign design, Fit.Tail fit) {
        int color = design.finish() == Finish.BRUSHED ? 0x9BA0A9 : CHROME;
        for (int side = -1; side <= 1; side += 2) {
            float[] foot = fit.hard() ? new float[] {side * (fit.tire() + 0.5F), fit.wheelY(), fit.wheelZ() + 0.4F} : new float[] {side * 1.9F, fit.pan(-1.0F) - 0.6F, -1.0F};
            float[] spots = switch (design.stays()) {
                case HIDDEN -> new float[0];
                case ONE -> new float[] {0.62F};
                case TWO -> new float[] {0.5F, 0.86F};
                case HOOP -> new float[] {0.8F};
            };
            for (float t : spots) {
                float x = side * (design.wide(t) + fit.tire() + 0.12F);
                float[] on = fit.at(design, t, x, Math.max(design.low(t) * 0.5F, -0.9F));
                rod(TRIM, 0, "fenderbar", color, true, 0.24F, foot, on);
            }
            if (design.stays() == TailDesign.Stays.HIDDEN) {
                float[] on = fit.at(design, 0.2F, side * (design.wide(0.2F) + fit.tire() - 0.3F), -0.3F);
                rod(TRIM, 0, "fenderbar", BLACK, false, 0.24F, new float[] {side * 1.5F, fit.pan(-1.4F) - 0.6F, -1.4F}, on);
            }
        }
        if (design.stays() == TailDesign.Stays.HOOP) {
            float x = Math.max(2.1F, fit.tire() + design.wide(0.5F) + 0.35F);
            float foot = fit.hard() ? fit.wheelY() : -1.0F;
            float z = fit.hard() ? fit.wheelZ() : -1.0F;
            float top = 6.2F * fit.k();
            rod(TRIM, 0, "hoop", color, true, 0.3F, new float[] {-x, foot, z}, new float[] {-x, 0.6F, 0.9F}, new float[] {-x * 0.86F, top - 1.4F, 1.9F}, new float[] {-x * 0.5F, top, 2.2F}, new float[] {x * 0.5F, top, 2.2F},
                    new float[] {x * 0.86F, top - 1.4F, 1.9F}, new float[] {x, 0.6F, 0.9F}, new float[] {x, foot, z});
        }
    }

    private float[] tag(TailDesign design, Fit.Tail fit) {
        float[] lamp = fit.lamp(design);
        if (design.tag() == TailDesign.Tag.NONE) {
            return new float[] {lamp[1] - 2.0F, lamp[2], 0.0F, 0.0F};
        }
        boolean hung = design.tag() == TailDesign.Tag.HUNG;
        float wide = fit.k() < 1.0F ? 3.2F : 4.0F;
        float high = 2.4F;
        float drop = hung ? 3.0F : 2.65F;
        float y = lamp[1] - drop;
        float z = lamp[2] + (hung ? 0.1F : -0.5F);
        if (!design.isCowl()) { // clear of the fender, which is further back lower down
            float out = fit.gap() + design.top(0.8F) + 0.85F;
            float up = y - high / 2.0F - fit.wheelY();
            z = Math.min(lamp[2] + 1.7F, Math.max(z, fit.wheelZ() + (float) Math.sqrt(Math.max(0.0F, out * out - up * up))));
        }
        rod(TRIM, 0, "platehanger", BLACK, false, 0.34F, new float[] {0, lamp[1] - 0.2F, lamp[2] - 0.5F}, new float[] {0, y, z + 0.1F});
        float face = z + 0.55F;
        box(TRIM, 0, "plateframe", 0x141518, -wide / 2.0F - 0.4F, y - high / 2.0F - 0.4F, face - 0.4F, wide / 2.0F + 0.4F, y + high / 2.0F + 0.4F, face - 0.1F);
        Patch blank = m.patch("plate", 10, 6, (x, py) -> shade(0xF2F3F1, py == 0 || py == 5 ? 0.9F : 1.0F));
        quad(TRIM, 0, blank, new float[] {-wide / 2.0F, y + high / 2.0F, face}, new float[] {wide / 2.0F, y + high / 2.0F, face}, new float[] {wide / 2.0F, y - high / 2.0F, face}, new float[] {-wide / 2.0F, y - high / 2.0F, face}, 0,
                0, 10, 6, new float[] {0, 0, 1});
        return new float[] {y, face, wide, high};
    }

    // ---- the sheet itself ----

    private interface Edge {
        boolean isThere(float t);
    }

    /**
     * A sheet on both sides, with an inside to it wherever that can be seen.
     *
     * @param along how long it is, and {@code round} how far it is down one side of it, about, in pixels
     * @param top where it has an edge along its top; and whether it has one at its back and one at its front
     */
    private void sheet(Sheet sheet, Look look, float[] stops, int rounds, float along, float round, boolean inside, Edge top, boolean back, boolean front) {
        int wide = Math.max(8, Math.round(along * FINE));
        int high = Math.max(8, Math.round(round * FINE));
        boolean polished = finish == Finish.POLISHED;
        for (int side = 1; side >= -1; side -= 2) {
            int s = side;
            Patch skin = m.patch("skin" + side, wide, high, (x, y) -> texel(sheet, look, (x + 0.5F) / wide, (y + 0.5F) / high, s, x, y, polished, false));
            Patch over = painted ? m.patch("over" + side, wide, high, (x, y) -> texel(sheet, look, (x + 0.5F) / wide, (y + 0.5F) / high, s, x, y, polished, true)) : null;
            Patch lining = m.patch("lining", wide, high, (x, y) -> look.at((x + 0.5F) / wide, (y + 0.5F) / high, 1) == HOLE ? 0 : shade(INSIDE, 0.92F + 0.16F * hash(x, y, 33)));
            Patch rim = m.patch("rim", 6, 2, (x, y) -> painted ? shade(PRIMED, 0.84F) : shade(metal.color, 0.72F));
            for (int i = 1; i < stops.length; i++) {
                float t0 = stops[i - 1];
                float t1 = stops[i];
                for (int j = 0; j < rounds; j++) {
                    float s0 = (float) j / rounds;
                    float s1 = (float) (j + 1) / rounds;
                    float[] a = sheet.at(t0, s0);
                    float[] b = sheet.at(t1, s0);
                    float[] c = sheet.at(t1, s1);
                    float[] d = sheet.at(t0, s1);
                    float[] out = outward(sheet, (t0 + t1) / 2.0F, (s0 + s1) / 2.0F);
                    float[] way = flip(out, side);
                    quad(bone(painted), 0, skin, flip(a, side), flip(b, side), flip(c, side), flip(d, side), t0 * wide, s0 * high, t1 * wide, s1 * high, way);
                    if (over != null) {
                        quad(TRIM, 0, over, flip(a, side), flip(b, side), flip(c, side), flip(d, side), t0 * wide, s0 * high, t1 * wide, s1 * high, way);
                    }
                    if (inside) {
                        quad(TRIM, DETAIL, lining, flip(in(sheet, t0, s0), side), flip(in(sheet, t1, s0), side), flip(in(sheet, t1, s1), side), flip(in(sheet, t0, s1), side), t0 * wide, s0 * high, t1 * wide, s1 * high,
                                flip(new float[] {-out[0], -out[1], -out[2]}, side));
                    }
                }
                if (inside && top.isThere(t0) && top.isThere(t1)) {
                    quad(bone(painted), 0, rim, flip(sheet.at(t0, 0.0F), side), flip(sheet.at(t1, 0.0F), side), flip(in(sheet, t1, 0.0F), side), flip(in(sheet, t0, 0.0F), side), 0, 0, 6, 2, new float[] {-side * 0.2F, 1, 0});
                }
                if (inside) {
                    quad(bone(painted), 0, rim, flip(sheet.at(t0, 1.0F), side), flip(sheet.at(t1, 1.0F), side), flip(in(sheet, t1, 1.0F), side), flip(in(sheet, t0, 1.0F), side), 0, 0, 6, 2, new float[] {-side * 0.4F, -1, 0});
                }
            }
            for (int end = front ? 0 : 1; inside && back && end < 2; end++) {
                for (int j = 0; j < rounds; j++) {
                    float s0 = (float) j / rounds;
                    float s1 = (float) (j + 1) / rounds;
                    float[] on = sheet.at(end, s0);
                    float[] before = sheet.at(end == 1 ? 0.96F : 0.04F, s0);
                    quad(bone(painted), 0, rim, flip(on, side), flip(sheet.at(end, s1), side), flip(in(sheet, end, s1), side), flip(in(sheet, end, s0), side), 0, 0, 6, 2, flip(Way.minus(on, before), side));
                }
            }
        }
    }

    /** What color the sheet is there; {@code over} is for what's on top of the paint, and there's nothing where that isn't. */
    private int texel(Sheet sheet, Look look, float t, float s, int side, int x, int y, boolean polished, boolean over) {
        int is = look.at(t, s, side);
        if (is == HOLE) {
            return 0;
        }
        if (is == DARK) {
            int dark = shade(INSIDE, 1.3F);
            return painted && !over ? 0 : dark;
        }
        if (painted) {
            return over ? is == 0 ? 0 : shade(is & 0xFFFFFF, 0.98F + 0.03F * hash(x, y, 4)) : is == 0 ? shade(PRIMED, 0.985F + 0.03F * hash(x, y, 3)) : 0;
        }
        return is != 0 ? shade(is & 0xFFFFFF, 0.98F + 0.03F * hash(x, y, 4)) : polished ? mirror(metal.color, (1.0F - outward(sheet, t, s)[1]) / 2.0F, x, y) : metal(metal.color, false, (1.0F - outward(sheet, t, s)[1]) / 2.0F, x, y);
    }

    /** A big polished sheet, {@code down} of the way from facing up to facing down: the sky's in it, and then the ground, with nothing sharp between them on something this round. */
    private static int mirror(int color, float down, int x, int y) {
        float light = 1.1F - 0.5F * Curve.smooth(0.18F, 0.56F, down) + 0.26F * Curve.smooth(0.56F, 0.95F, down);
        return shade(mix(color, 0xFFFFFF, 0.35F * (1.0F - Curve.smooth(0.1F, 0.3F, down))), light + 0.02F * (hash(x, y, 8) - 0.5F));
    }

    /** Which way the sheet looks there, on the right. */
    private static float[] outward(Sheet sheet, float t, float s) {
        float ds = 0.02F;
        float dt = 0.015F;
        float[] down = Way.minus(sheet.at(t, Math.min(1.0F, s + ds)), sheet.at(t, Math.max(0.0F, s - ds)));
        float[] along = Way.minus(sheet.at(Math.min(1.0F, t + dt), s), sheet.at(Math.max(0.0F, t - dt), s));
        float[] out = Way.cross(along, down);
        float[] square = sheet.square(down);
        if (Way.size(out) < 1.0E-6F) {
            return Way.size(square) < 1.0E-6F ? new float[] {0.0F, 1.0F, 0.0F} : Way.unit(square);
        }
        // (Where its edge runs off to the side there's not much to tell one way from the other by.)
        out = Way.unit(out);
        return Way.size(square) > 1.0E-6F && Way.dot(out, Way.unit(square)) < 0.3F ? Way.unit(square) : out;
    }

    private static float[] in(Sheet sheet, float t, float s) {
        float[] at = Way.along(sheet.at(t, s), outward(sheet, Math.clamp(t, 0.02F, 0.98F), Math.clamp(s, 0.03F, 0.97F)), -DEEP);
        at[0] = Math.max(0.0F, at[0]);
        return at;
    }

    /** A white disc with a number on it: what's {@code x} across from the middle of it and {@code y} up, for one that's {@code r} across; or 0 for none of it. */
    private static int roundel(String number, float x, float y, float r) {
        float far = (float) Math.hypot(x, y);
        if (far > r) {
            return 0;
        }
        if (far > r - 0.24F) {
            return 0xFF17181B;
        }
        // (Big square digits: with any more to them than that, there'd be bits missing.)
        int dots = number.length() * 4 - 1;
        float square = Math.min(r * 1.28F / 5.0F, r * 1.46F / dots);
        int across = (int) Math.floor(x / square + dots / 2.0F);
        int down = (int) Math.floor(2.5F - y / square);
        boolean on = across >= 0 && across < dots && across % 4 < 3 && down >= 0 && down < 5 && (DIGITS[number.charAt(across / 4) - '0'] >> 14 - down * 3 - across % 4 & 1) != 0;
        return on ? 0xFF17181B : 0xFF000000 | WHITE;
    }

    /** Each digit, three dots by five, from its top left. */
    private static final int[] DIGITS = {0b111_101_101_101_111, 0b010_110_010_010_111, 0b111_001_111_100_111, 0b111_001_111_001_111, 0b101_101_111_001_001, 0b111_100_111_001_111, 0b111_100_111_101_111,
            0b111_001_001_010_010, 0b111_101_111_101_111, 0b111_101_111_001_111};
}
