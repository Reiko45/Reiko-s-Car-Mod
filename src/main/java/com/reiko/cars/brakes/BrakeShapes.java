package com.reiko.cars.brakes;

import static com.reiko.cars.wheels.WheelMaker.BODY;
import static com.reiko.cars.wheels.WheelMaker.DETAIL;
import static com.reiko.cars.wheels.WheelMaker.TRIM;
import static com.reiko.cars.wheels.WheelMaker.at;
import static com.reiko.cars.wheels.WheelMaker.hash;
import static com.reiko.cars.wheels.WheelMaker.mix;
import static com.reiko.cars.wheels.WheelMaker.shade;

import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.wheels.Size;
import com.reiko.cars.wheels.WheelLetters;
import com.reiko.cars.wheels.WheelMaker;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What brakes of people's own look like, for each size of wheel there is on a car (they go by the tire's radius, in the model's pixels). One's made about the
 * axle, for the left side: its outside looks along -x. The disc, and what it's bolted on by, turn with the wheel; the caliper only steers with it.
 */
public final class BrakeShapes {
    /** The size of wheel to show one behind when there isn't one. */
    public static final String MODEL = "6";
    /** How big the disc is, as a share of a standard rim. */
    private static final float[] BIG = {0.545F, 0.6F, 0.652F, 0.727F, 0.803F};
    private static final int KEPT = 120;
    private static final Map<String, PartMesh> MADE = new LinkedHashMap<>(64, 0.75F, true);
    /** Texels to each of the model's pixels: it's looked at from close to, through the spokes. */
    private static final float FINE = 8.0F;
    /** How many flats the disc is round, and how many of those go by before its pattern comes again. */
    private static final int FLATS = 24;
    private static final int AGAIN = 4;
    /** What paint goes over. */
    private static final int PRIMED = 0xECECEE;
    /** Where the middle of the caliper is, round from the top: in front of the axle, and a little up. */
    private static final double CALIPER = -1.32;

    private BrakeShapes() {
    }

    /** The shape {@link com.reiko.cars.custom.CustomPart#shape} is the name of, for the size of wheel called {@code model}. */
    public static PartMesh of(String shape, String model) {
        synchronized (MADE) {
            PartMesh mesh = MADE.get(shape + "/" + model);
            if (mesh == null) {
                BrakeDesign design = BrakeDesign.of(shape.substring(shape.indexOf('#') + 1));
                mesh = new BrakeShapes.Maker(design == null ? BrakeDesign.PLAIN : design, radius(model)).make().make(shape, model);
                MADE.put(shape + "/" + model, mesh);
                if (MADE.size() > KEPT) {
                    MADE.remove(MADE.keySet().iterator().next());
                }
            }
            return mesh;
        }
    }

    private static float radius(String model) {
        try {
            return Float.parseFloat(model);
        } catch (NumberFormatException e) {
            return 6.0F;
        }
    }

    /** How brightly a face with {@code tag} glows when the disc does, 0 to 1. All that have a tag at all turn with the wheel. */
    public static float shines(int tag) {
        return (tag & 15) / 15.0F;
    }

    /** How much further down the picture the same face is as it looks red hot, in texels: what's cut in it stays dark. */
    public static int hotter(int tag) {
        return tag >> 4;
    }

    /** One that's being made. */
    private static final class Maker {
        private final BrakeDesign design;
        private final WheelMaker m = new WheelMaker();
        /** How much bigger than on an ordinary wheel everything is; how big the disc is, how big its middle, and half how thick. */
        private final float k;
        private final float big;
        private final float hub;
        private final float half;

        private Maker(BrakeDesign design, float r) {
            this.design = design;
            float rim = Size.STANDARD.rim(r);
            this.k = rim / Size.STANDARD.rim(6.0F);
            this.big = rim * BIG[design.size()];
            this.hub = big * 0.5F;
            this.half = (0.2F + 0.07F * design.thick()) * k;
        }

        private WheelMaker make() {
            disc();
            hat();
            m.tag(0);
            if (design.backing() != BrakeDesign.Backing.NONE) {
                backing();
            }
            pads();
            caliper();
            return m;
        }

        // ---- the disc ----

        /** How far out the edge is, at the flat numbered {@code i}. */
        private float edge(int i) {
            return design.face() == BrakeDesign.Face.WAVE && Math.floorMod(i, 3) == 0 ? big * 0.92F : big;
        }

        /** What's cut at {@code round} of the way (0 to 1) along the pattern, and {@code out} of the way (0 to 1) from the middle to the edge: 0 nothing, 1 a hole, 2 a slot. */
        private int cut(float round, float out, float wide, float tall) {
            BrakeDesign.Face face = design.face();
            if (face == BrakeDesign.Face.SLOTTED || face == BrakeDesign.Face.BOTH) {
                // Two to a repeat, leaning back.
                float at = (round * 2.0F + out * 0.42F) % 1.0F;
                if (at * wide / 2.0F < 1.5F && out > 0.1F && out < 0.9F) {
                    return 2;
                }
            }
            if (face == BrakeDesign.Face.DRILLED || face == BrakeDesign.Face.BOTH || face == BrakeDesign.Face.WAVE) {
                int rows = 3;
                float row = out * rows;
                int number = (int) row;
                float along = (round * AGAIN + 0.5F + number * 0.36F) % 1.0F;
                float dx = (along - 0.5F) * wide / AGAIN;
                float dy = (row - number - 0.5F) * tall / rows;
                if (dx * dx + dy * dy < 1.9F) {
                    return 1;
                }
            }
            return 0;
        }

        private void disc() {
            int wide = Math.max(12, Math.round((float) (2.0 * Math.PI * big * 0.78F * AGAIN / FLATS) * FINE));
            int tall = Math.max(8, Math.round((big - hub) * FINE));
            int metal = design.metal().color;
            boolean carbon = design.metal() == BrakeDesign.Metal.CARBON;
            // The top half's how it looks, and the bottom half how it looks when it's red hot.
            WheelMaker.Patch face = m.patch("face", wide, tall * 2, (x, y) -> {
                boolean hot = y >= tall;
                float out = 1.0F - (y % tall + 0.5F) / tall;
                float round = (x + 0.5F) / wide;
                int cut = cut(round, out, wide, tall);
                if (hot) {
                    // (Hottest where the pads run, and black where there's nothing there.)
                    return cut == 1 ? 0xFF2A0E08 : cut == 2 ? 0xFF6A5650 : shade(0xFFFFFF, 0.72F + 0.28F * (float) Math.sin(Math.PI * Math.clamp(out * 1.1F, 0.0F, 1.0F)) - 0.05F * hash(x, y, 5));
                }
                if (cut != 0) {
                    return shade(metal, cut == 1 ? 0.22F : 0.42F);
                }
                // Turned: rings in it, all the way round. Carbon has chips of all sorts of grays in it.
                float ring = 0.94F + 0.08F * hash(0, y, 3) + (carbon ? 0.22F * hash(x / 2, y / 2, 9) - 0.08F : 0.03F * hash(x, y, 4));
                boolean lip = out < 0.06F || out > 0.95F;
                return shade(metal, lip ? ring * 0.82F : ring);
            });
            m.tag(15 | tall << 4);
            float mid = (big + hub) / 2.0F;
            for (int side = -1; side <= 1; side += 2) {
                for (int i = 0; i < FLATS; i++) {
                    double from = 2.0 * Math.PI * i / FLATS;
                    double to = 2.0 * Math.PI * (i + 1) / FLATS;
                    float u0 = (float) wide * (i % AGAIN) / AGAIN;
                    float u1 = (float) wide * (i % AGAIN + 1) / AGAIN;
                    float x = side * half;
                    int flags = side > 0 ? DETAIL : 0; // (hardly anybody sees the back of it)
                    m.face(TRIM, flags, face, at(x, edge(i), from), at(x, edge(i + 1), to), at(x, mid, to), at(x, mid, from), u0, 0.0F, u1, tall / 2.0F);
                    m.face(TRIM, flags, face, at(x, mid, from), at(x, mid, to), at(x, hub, to), at(x, hub, from), u0, tall / 2.0F, u1, tall);
                }
            }
            // Its edge, with the vanes to be seen in it.
            int flat = Math.max(4, Math.round((float) (2.0 * Math.PI * big / FLATS) * FINE));
            int deep = Math.max(3, Math.round(half * 2.0F * FINE));
            boolean open = design.vents() != BrakeDesign.Vents.SOLID;
            boolean curved = design.vents() == BrakeDesign.Vents.CURVED;
            WheelMaker.Patch edge = m.patch("edge", flat, deep * 2, (x, y) -> {
                boolean hot = y >= deep;
                int row = y % deep;
                boolean gap = open && row > 0 && row < deep - 1 && (x + (curved ? row : 0)) % 3 != 0;
                return hot ? shade(0xFFFFFF, gap ? 1.0F : 0.7F) : shade(metal, gap ? 0.2F : 0.74F + 0.06F * hash(x, y, 13));
            });
            m.tag(12 | deep << 4);
            for (int i = 0; i < FLATS; i++) {
                double from = 2.0 * Math.PI * i / FLATS;
                double to = 2.0 * Math.PI * (i + 1) / FLATS;
                m.face(TRIM, 0, edge, at(-half, edge(i), from), at(-half, edge(i + 1), to), at(half, edge(i + 1), to), at(half, edge(i), from), 0.0F, 0.0F, flat, deep);
            }
        }

        /** What the disc's bolted to the hub by. */
        private void hat() {
            int color = 0xFF000000 | design.hat().getTextureDiffuseColor();
            float x = -Math.max(half + 0.3F * k, 0.62F * k);
            float top = hub * 0.88F;
            int flat = Math.max(2, Math.round((float) (2.0 * Math.PI * hub / 12) * FINE));
            int side = Math.max(2, Math.round((-half - x) * FINE));
            int tall = Math.max(4, Math.round(top * FINE));
            m.tag(2);
            m.band(TRIM, 0, m.patch("hatside", flat, side, (u, v) -> shade(color, 0.72F + 0.05F * hash(u, v, 17))), 12, x, top, -half - 0.01F, hub * 1.03F);
            m.band(TRIM, 0, m.patch("hat", flat, tall, (u, v) -> shade(color, (v == 0 ? 1.12F : 0.92F) + 0.06F * hash(u, v, 19))), 12, x, top, x, 0.0F);
            // One that floats is held on by a button for every second flat.
            if (design.caliper().isFixed()) {
                float e = 0.12F * k;
                for (int i = 0; i < 8; i++) {
                    m.peg(TRIM, DETAIL, m.patch("button", 2, 2, (u, v) -> shade(0xD8DBE1, u == 0 && v == 0 ? 1.1F : 0.9F)), m.patch("buttonside", 2, 1, (u, v) -> shade(0x80838B, 0.9F)),
                            -half - 0.12F * k, -half, hub * 1.0F, 2.0 * Math.PI * (i + 0.5) / 8, e, e);
                }
            }
        }

        // ---- what doesn't turn ----

        /**
         * A piece of a ring, from {@code in} to {@code out} and from {@code x0} (the outside) to {@code x1}, {@code spread} round to each side of {@code middle}: its front, its back, its outer and inner faces, and its ends.
         */
        private void arc(int bone, int flags, WheelMaker.Patch front, WheelMaker.Patch side, float x0, float x1, float in, float out, double middle, double spread, int n) {
            for (int i = 0; i < n; i++) {
                double from = middle - spread + 2.0 * spread * i / n;
                double to = middle - spread + 2.0 * spread * (i + 1) / n;
                float u0 = (float) front.width * i / n;
                float u1 = (float) front.width * (i + 1) / n;
                m.face(bone, flags, front, at(x0, out, from), at(x0, out, to), at(x0, in, to), at(x0, in, from), u0, 0.0F, u1, front.height);
                m.face(bone, flags | DETAIL, side, at(x1, out, to), at(x1, out, from), at(x1, in, from), at(x1, in, to));
                m.face(bone, flags, side, at(x1, out, from), at(x1, out, to), at(x0, out, to), at(x0, out, from));
                m.face(bone, flags, side, at(x0, in, from), at(x0, in, to), at(x1, in, to), at(x1, in, from));
            }
            m.face(bone, flags, side, at(x1, out, middle - spread), at(x0, out, middle - spread), at(x0, in, middle - spread), at(x1, in, middle - spread));
            m.face(bone, flags, side, at(x0, out, middle + spread), at(x1, out, middle + spread), at(x1, in, middle + spread), at(x0, in, middle + spread));
        }

        /** How far round the caliper goes to each side of its middle. */
        private double spread() {
            return switch (design.caliper()) {
                case SINGLE -> 0.4;
                case TWIN -> 0.5;
                case FOUR -> 0.58;
                case SIX -> 0.72;
                case EIGHT -> 0.86;
            };
        }

        private void pads() {
            int color = switch (design.pads()) {
                case STREET -> 0x3C3A38;
                case LONG_LIFE -> 0x8C7C66;
                case SPORT -> 0x5A4640;
                case RACE -> 0x7E5A3A;
            };
            WheelMaker.Patch side = m.patch("pad", 4, 4, (x, y) -> shade(color, 0.85F + 0.25F * hash(x, y, 23)));
            float thick = 0.17F * k;
            for (int s = -1; s <= 1; s += 2) {
                float x0 = s < 0 ? -half - thick : half;
                arc(TRIM, DETAIL, side, side, x0, x0 + thick, hub * 1.14F, big * 0.97F, CALIPER, spread() + 0.07, 2);
            }
        }

        private void caliper() {
            BrakeDesign.Caliper kind = design.caliper();
            boolean fixed = kind.isFixed();
            double spread = spread();
            float out = big + (fixed ? 0.3F : 0.24F) * k;
            float in = big * (fixed ? 0.6F : 0.66F);
            float x0 = -(half + (fixed ? 0.5F : 0.42F) * k);
            float x1 = half + (fixed ? 0.5F : 0.62F) * k;
            int n = fixed ? 4 : 3;
            float fine = 12.0F; // (finer than the rest of it, to be read)
            int wide = Math.max(8, Math.round((float) (2.0 * spread * (in + out) / 2.0F) * fine));
            int tall = Math.max(8, Math.round((out - in) * fine));
            int each = Math.max(1, kind.pistons / 2);
            WheelMaker.Patch front = m.patch("caliper", wide, tall, (x, y) -> {
                float light = 0.96F + 0.05F * hash(x, y, 29);
                if (x < 1 || y < 1 || x >= wide - 1 || y >= tall - 1) {
                    return shade(PRIMED, light * 1.05F); // (its edges have been rounded off)
                }
                // The bulge over each piston, along the side that's nearer the axle.
                float at = (x + 0.5F) / wide * (fixed ? each : kind.pistons);
                float dx = (at % 1.0F - 0.5F) * wide / (fixed ? each : kind.pistons);
                float dy = y + 0.5F - tall * 0.7F;
                float far = (float) Math.sqrt(dx * dx + dy * dy);
                float round = Math.min(tall * 0.27F, wide * 0.42F / (fixed ? each : kind.pistons));
                return shade(PRIMED, far < round - 1.0F ? light * 0.94F : far < round ? light * (dy < 0.0F ? 1.06F : 0.72F) : y > tall * 0.42F ? light * 0.88F : light);
            });
            WheelMaker.Patch side = m.patch("caliperside", 6, 6, (x, y) -> shade(PRIMED, 0.74F + 0.05F * hash(x, y, 31)));
            arc(BODY, 0, front, side, x0, x1, in, out, CALIPER, spread, n);
            letters(x0 - 0.02F, in, out, spread, n, wide, tall, fine);
            // What holds the two halves of it together, or what one that slides does that on; and the nipple it's bled at.
            float e = 0.13F * k;
            WheelMaker.Patch bolt = m.patch("bolt", 2, 2, (u, v) -> shade(0xCDD0D7, u == 0 && v == 0 ? 1.12F : 0.92F));
            WheelMaker.Patch boltside = m.patch("boltside", 2, 1, (u, v) -> shade(0x8B8E96, 0.86F));
            for (int s = -1; s <= 1; s += 2) {
                m.peg(TRIM, DETAIL, bolt, boltside, x0 - 0.1F * k, x0, out - 0.24F * k, CALIPER + s * (spread - 0.09), e, e);
            }
            m.peg(TRIM, DETAIL, bolt, boltside, 0.12F * k, 0.3F * k, out + 0.12F * k, CALIPER + spread * 0.7, 0.07F * k, 0.16F * k);
        }

        /** What's written on it, laid over the paint. */
        private void letters(float x, float in, float out, double spread, int n, int wide, int tall, float fine) {
            String text = design.name();
            if (text.isBlank()) {
                return;
            }
            // As big as there's room for.
            float each = Math.min(tall * 0.36F / WheelLetters.HEIGHT, wide * 0.8F / Math.max(1, WheelLetters.width(text)));
            // (On the smallest calipers a square of a letter's less than a texel, so its picture's finer.)
            int finer = each >= 1.0F ? 1 : 2;
            float square = Math.max(1.0F / finer, (float) Math.floor(each * finer) / finer);
            float start = (wide - WheelLetters.width(text) * square) / 2.0F;
            float top = Math.max(1.0F, tall * 0.4F - WheelLetters.HEIGHT * square) / 1.4F;
            int color = 0xFF000000 | design.letters().getTextureDiffuseColor();
            WheelMaker.Patch patch = m.patch("letters", wide * finer, tall * finer, (px, py) -> {
                float u = (px + 0.5F) / finer - start;
                float v = (py + 0.5F) / finer - top;
                return u >= 0.0F && v >= 0.0F && WheelLetters.is(text, (int) (u / square), (int) (v / square)) ? shade(mix(color, 0xFFFFFF, 0.08F), 1.0F) : 0;
            });
            for (int i = 0; i < n; i++) {
                double from = CALIPER - spread + 2.0 * spread * i / n;
                double to = CALIPER - spread + 2.0 * spread * (i + 1) / n;
                m.face(TRIM, 0, patch, at(x, out, from), at(x, out, to), at(x, in, to), at(x, in, from), (float) patch.width * i / n, 0.0F, (float) patch.width * (i + 1) / n, patch.height);
            }
        }

        /** A plate behind it, and a hose into that for one that has air brought to it. */
        private void backing() {
            boolean duct = design.backing() == BrakeDesign.Backing.DUCT;
            float x = half + 0.4F * k;
            int n = 12;
            int flat = Math.max(2, Math.round((float) (2.0 * Math.PI * big / n) * 4.0F));
            int tall = Math.max(2, Math.round((big - hub * 0.8F) * 4.0F));
            WheelMaker.Patch plate = m.patch("shield", flat, tall, (u, v) -> shade(duct ? 0x33363C : 0x80848C, (v == 0 ? 1.15F : 0.9F) + 0.07F * hash(u, v, 37)));
            float out = duct ? big * 0.86F : big * 1.02F;
            m.band(TRIM, 0, plate, n, x, out, x, hub * 0.8F);
            m.band(TRIM, DETAIL, plate, n, x + 0.06F * k, hub * 0.8F, x + 0.06F * k, out);
            if (duct) {
                WheelMaker.Patch hose = m.patch("hose", 6, 8, (u, v) -> shade(v % 2 == 0 ? 0xE0702A : 0xB4521A, 0.92F + 0.08F * hash(u, v, 41)));
                WheelMaker.Patch mouth = m.patch("mouth", 4, 4, (u, v) -> shade(0x17181B, 1.0F));
                m.peg(TRIM, 0, mouth, hose, x, x + 1.1F * k, big * 0.62F, CALIPER + 2.4, 0.42F * k, 0.42F * k);
            }
        }
    }
}
