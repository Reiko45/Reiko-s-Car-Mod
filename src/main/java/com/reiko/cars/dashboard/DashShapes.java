package com.reiko.cars.dashboard;

import static com.reiko.cars.glass.ShapeMaker.BODY;
import static com.reiko.cars.glass.ShapeMaker.DETAIL;
import static com.reiko.cars.glass.ShapeMaker.TRIM;
import static com.reiko.cars.glass.ShapeMaker.hash;
import static com.reiko.cars.glass.ShapeMaker.mix;
import static com.reiko.cars.glass.ShapeMaker.shade;

import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.dashboard.DashFace.Plate;
import com.reiko.cars.glass.ShapeMaker;
import com.reiko.cars.glass.ShapeMaker.Patch;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.joml.Vector3f;

/**
 * What dashboards of people's own look like, for each size of car. This is all of one that stays as it is: its body, and the frames, plates and faces of what's on it.
 * What moves and lights up is drawn over that by {@code client.dashboard.DashLook}.
 */
public final class DashShapes {
    private static final int KEPT = 90;
    private static final Map<String, PartMesh> MADE = new LinkedHashMap<>(64, 0.75F, true);
    /** The size of car to show one for when it's by itself. */
    public static final String MODEL = "m";
    /** What's lit up with the car's lights: its number in the mod's own files. */
    private static final int LIT = PartMesh.LIGHTS;
    /** Texels to a point of the board: for what the dashboard's covered in, and for what there is to read on it. */
    private static final float ROUGH = 1.5F;
    private static final float FINE = 3.0F;

    private DashShapes() {
    }

    /** The shape {@link com.reiko.cars.custom.CustomPart#shape} is the name of, for the size of car called {@code model}. */
    public static PartMesh of(String shape, String model) {
        synchronized (MADE) {
            PartMesh mesh = MADE.get(shape + "/" + model);
            if (mesh == null) {
                DashDesign design = DashDesign.of(shape.substring(shape.indexOf('#') + 1));
                mesh = new Maker(new DashFace(design == null ? DashPreset.DAILY.design : design, model)).make(shape, model);
                MADE.put(shape + "/" + model, mesh);
                if (MADE.size() > KEPT) {
                    MADE.remove(MADE.keySet().iterator().next());
                }
            }
            return mesh;
        }
    }

    /** One that's being made. */
    private static final class Maker {
        private final DashFace face;
        private final DashDesign design;
        private final ShapeMaker m = new ShapeMaker();

        private Maker(DashFace face) {
            this.face = face;
            this.design = face.design;
        }

        private PartMesh make(String shape, String model) {
            body();
            for (int i = 0; i < design.things.size(); i++) {
                thing(i, design.things.get(i));
            }
            return m.make(shape, model);
        }

        private static float[] v(Vector3f at, float u, float v) {
            return new float[] {at.x, at.y, at.z, u, v};
        }

        private static float[] way(Vector3f way) {
            return new float[] {way.x, way.y, way.z};
        }

        private static int bone(Finish finish) {
            return finish == Finish.PAINTED ? BODY : TRIM;
        }

        /** One color all over, a bit uneven. */
        private Patch plain(int rgb) {
            return m.patch("plain " + rgb, 4, 4, (x, y) -> shade(rgb, 0.95F + 0.08F * hash(x, y, rgb)));
        }

        private Patch plain(int rgb, float light) {
            return plain(shade(rgb, light) & 0xFFFFFF);
        }

        // ---- the dashboard itself ----

        /** The places across it where it might bend. */
        private List<Float> across() {
            List<Float> out = new ArrayList<>();
            int step = design.edge == DashDesign.Edge.SHARP && design.wrap == DashDesign.Wrap.STRAIGHT ? DashDesign.APART : 4;
            float last = -1.0F;
            for (int x = 0; x <= DashDesign.WIDE; x += step) {
                // (Nothing for a place it goes straight past.)
                boolean straight = design.wrap == DashDesign.Wrap.STRAIGHT && x > 0 && x < DashDesign.WIDE && even(x - step, x, x + step, true) && even(x - step, x, x + step, false);
                if (!straight) {
                    out.add((float) x);
                }
            }
            return out;
        }

        private boolean even(float a, float b, float c, boolean top) {
            float from = top ? design.topAt(a) : design.bottomAt(a);
            float at = top ? design.topAt(b) : design.bottomAt(b);
            float to = top ? design.topAt(c) : design.bottomAt(c);
            return Math.abs(from + to - 2.0F * at) < 0.01F;
        }

        private void body() {
            float brow = design.brow.out;
            float lip = brow > 0.0F ? 3.0F : 0.0F;
            Finish over = design.topFinish;
            Finish front = design.faceFinish;
            int wide = Math.round(DashDesign.WIDE * ROUGH);
            int tall = Math.round(DashDesign.TALL * ROUGH);
            Patch faceArt = m.patch("face", wide, tall, (px, py) -> {
                float x = (px + 0.5F) / ROUGH;
                float y = (py + 0.5F) / ROUGH;
                float below = y - design.topAt(x) - lip;
                float above = design.bottomAt(x) - y;
                // Darker toward its foot, and under the brow.
                float light = 1.04F - 0.16F * Math.clamp(below / 40.0F, 0.0F, 1.0F) - (lip > 0.0F && below < 4.0F ? 0.22F * (1.0F - Math.max(0.0F, below) / 4.0F) : 0.0F) - (above < 1.2F ? 0.18F : 0.0F);
                if (front.isSewn() && above > 2.2F && above < 2.9F && Math.floorMod(px, 5) < 3) {
                    return shade(design.thread.rgb, 0.95F);
                }
                return DashPaint.finish(front, design.faceColor, x, y, light);
            });
            int deep = 40;
            Patch topArt = m.patch("top", wide, deep, (px, py) -> {
                if (over.isSewn() && py >= 4 && py < 5 && Math.floorMod(px, 5) < 3) {
                    return shade(design.thread.rgb, 0.95F);
                }
                return DashPaint.finish(over, design.topColor, (px + 0.5F) / ROUGH, (py + 0.5F) / ROUGH + 70.0F, 1.0F - 0.004F * py);
            });
            Patch lipArt = m.patch("lip", wide, 6, (px, py) -> DashPaint.finish(over, design.topColor, (px + 0.5F) / ROUGH, (py + 0.5F) / ROUGH + 66.0F, 1.08F - 0.07F * py));
            Patch dark = plain(0x141518);
            List<Float> xs = across();
            float[] up = {0.0F, 1.0F, 0.0F};
            float[] toUs = {0.0F, 0.05F, 1.0F};
            for (int i = 0; i + 1 < xs.size(); i++) {
                float a = xs.get(i);
                float b = xs.get(i + 1);
                float ta = design.topAt(a);
                float tb = design.topAt(b);
                float ba = design.bottomAt(a);
                float bb = design.bottomAt(b);
                m.face(bone(front), 0, 0, faceArt, List.of(v(face.at(a, ta + lip, 0), a * ROUGH, (ta + lip) * ROUGH), v(face.at(b, tb + lip, 0), b * ROUGH, (tb + lip) * ROUGH),
                        v(face.at(b, bb, 0), b * ROUGH, bb * ROUGH), v(face.at(a, ba, 0), a * ROUGH, ba * ROUGH)), toUs);
                if (lip > 0.0F) {
                    m.face(bone(over), 0, 0, lipArt, List.of(v(face.at(a, ta, brow), a * ROUGH, 0), v(face.at(b, tb, brow), b * ROUGH, 0), v(face.at(b, tb + lip, brow * 0.8F), b * ROUGH, 6),
                            v(face.at(a, ta + lip, brow * 0.8F), a * ROUGH, 6)), toUs);
                    m.face(TRIM, 0, 0, dark, List.of(v(face.at(a, ta + lip, brow * 0.8F), 0, 0), v(face.at(b, tb + lip, brow * 0.8F), 4, 0), v(face.at(b, tb + lip, 0), 4, 4),
                            v(face.at(a, ta + lip, 0), 0, 4)), 0.0F, -1.0F, 0.0F);
                }
                Vector3f[] back = {ridge(a), ridge(b)};
                float along = 16.0F;
                m.face(bone(over), 0, 0, topArt, List.of(v(face.at(a, ta, brow), a * ROUGH, 0), v(face.at(b, tb, brow), b * ROUGH, 0), v(back[1], b * ROUGH, along), v(back[0], a * ROUGH, along)), up);
                m.face(bone(over), 0, 0, topArt, List.of(v(back[0], a * ROUGH, along), v(back[1], b * ROUGH, along), v(behind(b), b * ROUGH, deep), v(behind(a), a * ROUGH, deep)), up);
                m.face(TRIM, 0, 0, dark, List.of(v(face.at(a, ba, 0), 0, 0), v(face.at(b, bb, 0), 4, 0), v(under(b), 4, 4), v(under(a), 0, 4)), 0.0F, -1.0F, 0.0F);
            }
            Patch side = plain(design.topColor.rgb, 0.8F);
            for (int end = 0; end < 2; end++) {
                float x = end * DashDesign.WIDE;
                m.face(TRIM, 0, 0, side, List.of(v(face.at(x, design.topAt(x), brow), 0, 0), v(ridge(x), 2, 0), v(behind(x), 4, 0), v(under(x), 4, 4), v(face.at(x, design.bottomAt(x), 0), 0, 4)),
                        end == 0 ? -1.0F : 1.0F, 0.0F, 0.0F);
            }
        }

        /** Where its top stops going straight back, and goes down behind (or up, for one that's low): clear of the windshield, which leans in over it. */
        private Vector3f ridge(float x) {
            float y = design.topAt(x);
            Vector3f front = face.at(x, y, 0.0F);
            float rise = front.y - face.base;
            return new Vector3f(front.x, front.y, Math.min(front.z - 0.15F, Math.max(front.z - 0.8F, DashFace.BACK + rise * 1.45F)));
        }

        private Vector3f behind(float x) {
            return new Vector3f(face.modelX(x), face.base, DashFace.BACK);
        }

        private Vector3f under(float x) {
            return new Vector3f(face.modelX(x), Math.min(face.modelY(design.bottomAt(x)), face.base - 0.5F), DashFace.BACK);
        }

        // ---- shapes to make things out of ----

        /** A flat piece with {@code outline} (places on {@code plate}, going round), from {@code w0} off it to {@code w1}: its front, with all of {@code art} on it, and its sides. */
        private void slab(Plate plate, List<float[]> outline, float w0, float w1, int bone, int flags, Patch art, Patch side) {
            float u0 = Float.MAX_VALUE;
            float v0 = Float.MAX_VALUE;
            float u1 = -Float.MAX_VALUE;
            float v1 = -Float.MAX_VALUE;
            for (float[] at : outline) {
                u0 = Math.min(u0, at[0]);
                u1 = Math.max(u1, at[0]);
                v0 = Math.min(v0, at[1]);
                v1 = Math.max(v1, at[1]);
            }
            List<float[]> front = new ArrayList<>();
            for (float[] at : outline) {
                front.add(v(plate.at(at[0], at[1], w1), (at[0] - u0) / (u1 - u0) * art.width, (v1 - at[1]) / (v1 - v0) * art.height));
            }
            m.face(bone, flags, 0, art, front, way(plate.out()));
            if (side != null) {
                for (int i = 0; i < outline.size(); i++) {
                    float[] a = outline.get(i);
                    float[] b = outline.get((i + 1) % outline.size());
                    Vector3f middle = plate.at((a[0] + b[0]) / 2.0F, (a[1] + b[1]) / 2.0F, 0.0F).sub(plate.at((u0 + u1) / 2.0F, (v0 + v1) / 2.0F, 0.0F));
                    m.face(TRIM, flags, 0, side, List.of(v(plate.at(a[0], a[1], w1), 0, 0), v(plate.at(b[0], b[1], w1), 4, 0), v(plate.at(b[0], b[1], w0), 4, 4), v(plate.at(a[0], a[1], w0), 0, 4)), way(middle));
                }
            }
        }

        private static List<float[]> circle(float u, float v, float r, int sides) {
            List<float[]> out = new ArrayList<>();
            for (int i = 0; i < sides; i++) {
                double at = Math.PI * 2.0 * i / sides;
                out.add(new float[] {u + r * (float) Math.cos(at), v + r * (float) Math.sin(at)});
            }
            return out;
        }

        /** With its corners taken off, {@code round} from each. */
        private static List<float[]> box(Room room, float round) {
            if (round <= 0.0F) {
                return List.of(new float[] {room.u0(), room.v0()}, new float[] {room.u1(), room.v0()}, new float[] {room.u1(), room.v1()}, new float[] {room.u0(), room.v1()});
            }
            List<float[]> out = new ArrayList<>();
            int steps = round > 3.0F ? 5 : 2;
            float[][] corners = {{room.u1() - round, room.v0() + round, -90}, {room.u1() - round, room.v1() - round, 0}, {room.u0() + round, room.v1() - round, 90}, {room.u0() + round, room.v0() + round, 180}};
            for (float[] corner : corners) {
                for (int i = 0; i <= steps; i++) {
                    double at = Math.toRadians(corner[2] + 90.0 * i / steps);
                    out.add(new float[] {corner[0] + round * (float) Math.cos(at), corner[1] + round * (float) Math.sin(at)});
                }
            }
            return out;
        }

        /** A ring from {@code r0} to {@code r1} out, {@code w1} high at the inside of its top and {@code w2} at the outside. */
        private void ring(Plate plate, float u, float v, float r0, float r1, float w0, float w1, float w2, Patch art, Patch side, int sides) {
            for (int i = 0; i < sides; i++) {
                double a = Math.PI * 2.0 * i / sides;
                double b = Math.PI * 2.0 * (i + 1) / sides;
                float ca = (float) Math.cos(a);
                float sa = (float) Math.sin(a);
                float cb = (float) Math.cos(b);
                float sb = (float) Math.sin(b);
                float from = (float) i / sides * art.width;
                float to = (float) (i + 1) / sides * art.width;
                Vector3f outward = plate.at(u + ca + cb, v + sa + sb, 0.0F).sub(plate.at(u, v, 0.0F));
                m.face(TRIM, 0, 0, art, List.of(v(plate.at(u + r0 * ca, v + r0 * sa, w1), from, art.height), v(plate.at(u + r0 * cb, v + r0 * sb, w1), to, art.height),
                        v(plate.at(u + r1 * cb, v + r1 * sb, w2), to, 0), v(plate.at(u + r1 * ca, v + r1 * sa, w2), from, 0)), way(plate.out()));
                m.face(TRIM, 0, 0, side, List.of(v(plate.at(u + r1 * ca, v + r1 * sa, w2), 0, 0), v(plate.at(u + r1 * cb, v + r1 * sb, w2), 4, 0), v(plate.at(u + r1 * cb, v + r1 * sb, w0), 4, 4),
                        v(plate.at(u + r1 * ca, v + r1 * sa, w0), 0, 4)), way(outward));
                m.face(TRIM, DETAIL, 0, side, List.of(v(plate.at(u + r0 * ca, v + r0 * sa, w1), 0, 0), v(plate.at(u + r0 * cb, v + r0 * sb, w1), 4, 0), v(plate.at(u + r0 * cb, v + r0 * sb, w0), 4, 4),
                        v(plate.at(u + r0 * ca, v + r0 * sa, w0), 0, 4)), way(new Vector3f(outward).negate()));
            }
        }

        /** Polished all the way round: light at the top, dark in places. */
        private Patch polished(int rgb) {
            return m.patch("ring " + rgb, 48, 3, (x, y) -> {
                float at = (float) Math.cos((x + 0.5F) / 48.0F * Math.PI * 4.0 + 0.7);
                return shade(rgb, (0.86F + 0.2F * at) * (y == 0 ? 1.12F : y == 1 ? 1.0F : 0.78F));
            });
        }

        /** Four bars round {@code room}, {@code thick} wide, from {@code w0} to {@code w1}. */
        private void frame(Plate plate, Room room, float thick, float w0, float w1, Patch art, Patch side) {
            slab(plate, box(new Room(room.u0(), room.v1() - thick, room.u1(), room.v1()), 0), w0, w1, TRIM, 0, art, side);
            slab(plate, box(new Room(room.u0(), room.v0(), room.u1(), room.v0() + thick), 0), w0, w1, TRIM, 0, art, side);
            slab(plate, box(new Room(room.u0(), room.v0() + thick, room.u0() + thick, room.v1() - thick), 0), w0, w1, TRIM, 0, art, side);
            slab(plate, box(new Room(room.u1() - thick, room.v0() + thick, room.u1(), room.v1() - thick), 0), w0, w1, TRIM, 0, art, side);
        }

        /** What's drawn with boxes, flat, {@code w} off its plate, with its top left corner at ({@code u}, {@code v}) and squares {@code size} big. */
        private void drawn(Plate plate, List<DashIcons.Box> boxes, float u, float v, float size, float w, int bone, Patch art) {
            for (DashIcons.Box each : boxes) {
                m.face(bone, DETAIL, 0, art, List.of(v(plate.at(u + each.x0() * size, v - each.y0() * size, w), 0, 0), v(plate.at(u + each.x1() * size, v - each.y0() * size, w), art.width, 0),
                        v(plate.at(u + each.x1() * size, v - each.y1() * size, w), art.width, art.height), v(plate.at(u + each.x0() * size, v - each.y1() * size, w), 0, art.height)), way(plate.out()));
            }
        }

        // ---- what's on it ----

        private void thing(int i, Thing thing) {
            float lift = design.lift(i);
            Plate plate = face.plate(i);
            switch (thing.kind()) {
                case DIAL -> dial(plate, thing);
                case HALF -> half(plate, thing);
                case BAR, FIGURES -> glass(plate, thing);
                case LAMP -> lamp(plate, thing);
                case SWITCH -> knob(plate, thing);
                case VENT -> vent(plate, thing);
                case SCREEN -> screen(plate, thing);
                case PANEL -> sheet(thing, lift, lift + DashFace.PANEL, thing.style() == 1 ? 3.0F : thing.style() == 2 ? thing.h() / 2.0F : 0.0F, thing.finish(), thing.a(), thing.style() == 3);
                case GLOVEBOX -> glovebox(plate, thing, lift);
                case WORDS -> words(plate, thing);
                case STRIP -> strip(thing, lift);
                case SPEAKER -> speaker(plate, thing);
                case GRAB -> grab(plate, thing);
            }
        }

        private void dial(Plate plate, Thing thing) {
            float r = thing.w() / 2.0F;
            float inner = r * Room.face(thing.style());
            int size = Math.round(inner * 2.0F * FINE);
            Patch art = m.patch("dial " + size + " " + thing.style() + thing.a() + thing.b() + thing.what(), size, size, (x, y) -> DashPaint.dial(thing, size, x, y));
            int sides = r > 9.0F ? 28 : 18;
            Patch rim = plain(0x101114);
            slab(plate, circle(0, 0, inner + (inner < r ? 0.1F : 0.0F), sides), 0.0F, 0.1F, LIT, 0, art, inner < r ? null : rim);
            if (inner < r) {
                int color = DashPaint.ring(thing.style());
                boolean domed = thing.style() == 2;
                ring(plate, 0, 0, inner, r, 0.0F, domed ? 0.45F : 0.3F, domed ? 0.12F : 0.3F, polished(color), plain(color, 0.7F), sides);
            }
        }

        private void half(Plate plate, Thing thing) {
            Room.Gauge gauge = Room.gauge(thing);
            float r = thing.w() / 2.0F;
            float foot = -thing.h() / 2.0F;
            int wide = Math.round(thing.w() * FINE);
            int high = Math.round(thing.h() * FINE);
            Patch art = m.patch("half " + wide + " " + thing.style() + thing.a() + thing.b() + thing.what(), wide, high, (x, y) -> DashPaint.half(thing, wide, high, x, y));
            List<float[]> outline = new ArrayList<>();
            outline.add(new float[] {-r, foot});
            outline.add(new float[] {r, foot});
            for (int i = 0; i <= 16; i++) {
                double at = Math.PI * i / 16.0;
                outline.add(new float[] {r * (float) Math.cos(at), gauge.v() + r * (float) Math.sin(at)});
            }
            int color = thing.style() == 2 ? 0xB08C46 : thing.style() == 1 ? 0x202226 : 0xC9CDD3;
            // (What's round it is the same again, a bit bigger, behind.)
            Patch edge = polished(color);
            List<float[]> round = new ArrayList<>();
            for (float[] at : outline) {
                round.add(new float[] {at[0], at[1]});
            }
            slab(plate, round, 0.0F, 0.18F, TRIM, 0, edge, plain(color, 0.7F));
            List<float[]> inner = new ArrayList<>();
            for (float[] at : outline) {
                inner.add(new float[] {at[0] * 0.94F, (at[1] - foot) * 0.94F + foot + 0.6F});
            }
            List<float[]> front = new ArrayList<>();
            for (float[] at : inner) {
                front.add(v(plate.at(at[0], at[1], 0.21F), (at[0] / thing.w() + 0.5F) * art.width, (0.5F - at[1] / thing.h()) * art.height));
            }
            m.face(LIT, 0, 0, art, front, way(plate.out()));
        }

        /** A bar, or figures: a bit of dark glass in a frame, with a picture in front of what lights up. */
        private void glass(Plate plate, Thing thing) {
            Room all = Room.all(thing);
            Room glass = Room.glass(thing);
            Room sign = Room.sign(thing);
            boolean pale = thing.kind() == Thing.Kind.FIGURES && thing.style() == 2;
            int back = thing.a().rgb;
            int ink = pale ? thing.b().rgb : mix(back, thing.b().rgb, 0.75F);
            String icon = Room.icon(thing.reading());
            int wide = Math.round(glass.wide() * FINE);
            int high = Math.round(glass.high() * FINE);
            Patch art = m.patch("glass " + wide + " " + high + thing.a() + thing.b() + pale + icon, wide, high, (x, y) -> {
                float u = glass.u0() + (x + 0.5F) / FINE;
                float v = glass.v1() - (y + 0.5F) / FINE;
                if (sign != null && u >= sign.u0() && u < sign.u1() && v > sign.v0() && v <= sign.v1()
                        && DashIcons.is(icon, (int) ((u - sign.u0()) / sign.wide() * DashIcons.SIZE), (int) ((sign.v1() - v) / sign.high() * DashIcons.SIZE))) {
                    return shade(ink, 1.0F);
                }
                boolean edge = x < 1 || y < 1;
                return shade(back, edge ? 0.6F : 1.0F + 0.12F * (1.0F - (float) y / high));
            });
            boolean bare = thing.kind() == Thing.Kind.BAR && thing.style() == 2;
            slab(plate, box(glass.in(-0.05F), 0), 0.0F, bare ? 0.04F : 0.08F, LIT, 0, art, null);
            if (!bare) {
                int color = thing.c().rgb;
                frame(plate, all, 1.0F, 0.0F, thing.style() == 1 ? 0.34F : 0.2F, plain(color, 1.05F), plain(color, 0.7F));
            }
        }

        private void lamp(Plate plate, Thing thing) {
            float r = thing.w() / 2.0F;
            int size = Math.round(thing.w() * FINE);
            int dull = mix(0x17181B, thing.b().rgb, 0.22F);
            int mark = mix(0x17181B, thing.b().rgb, 0.45F);
            int style = thing.style();
            int back = style == 2 ? thing.a().rgb : dull;
            Patch art = m.patch("lamp " + size + " " + style + thing.a() + thing.b() + thing.what(), size, size, (x, y) -> {
                float at = 0.17F;
                int px = (int) Math.floor(((x + 0.5F) / size - at) / (1.0F - 2.0F * at) * DashIcons.SIZE);
                int py = (int) Math.floor(((y + 0.5F) / size - at) / (1.0F - 2.0F * at) * DashIcons.SIZE);
                boolean on = DashIcons.is(thing.warning().icon(), px, py);
                float shine = 1.15F - 0.4F * (float) (x + y) / (2 * size);
                return on ? shade(mark, 1.0F) : shade(back, style == 2 ? 1.0F : shine);
            });
            Patch side = plain(thing.a().rgb, 0.8F);
            if (style == 0) {
                slab(plate, circle(0, 0, r * 0.84F, 16), 0.0F, 0.2F, TRIM, 0, art, null);
                ring(plate, 0, 0, r * 0.82F, r, 0.0F, 0.26F, 0.16F, polished(thing.a().rgb), side, 16);
            } else if (style == 1) {
                slab(plate, box(Room.all(thing), 0.6F), 0.0F, 0.14F, TRIM, 0, plain(thing.a().rgb), side);
                slab(plate, box(Room.all(thing).in(r * 0.14F), 0), 0.14F, 0.17F, TRIM, 0, art, null);
            } else {
                drawn(plate, DashIcons.boxes(thing.warning().icon()), -r, r, thing.w() / (float) DashIcons.SIZE, 0.03F, TRIM, plain(mix(design.faceColor.rgb, 0x808890, 0.35F)));
            }
        }

        /** What a switch is on, and the picture over it. */
        private void knob(Plate plate, Thing thing) {
            Room all = Room.all(thing);
            Room picture = Room.picture(thing);
            int under = thing.c().rgb;
            Patch side = plain(under, 0.7F);
            if (thing.style() == Thing.SWITCH_BUTTON) {
                float r = thing.w() / 2.0F;
                slab(plate, circle(0, 0, r * 0.84F, 18), 0.0F, 0.05F, TRIM, 0, plain(0x0E0F11), null);
                ring(plate, 0, 0, r * 0.82F, r, 0.0F, 0.26F, 0.14F, polished(under), side, 18);
                return;
            }
            boolean key = thing.style() == Thing.SWITCH_KEY;
            int wide = Math.round(thing.w() * FINE);
            int high = Math.round(thing.h() * FINE);
            Patch art = m.patch("switch " + wide + " " + high + key + thing.a() + thing.b() + thing.c() + thing.what(), wide, high, (x, y) -> {
                float u = all.u0() + (x + 0.5F) / FINE;
                float v = all.v1() - (y + 0.5F) / FINE;
                if (!key && u >= picture.u0() && u < picture.u1() && v > picture.v0() && v <= picture.v1()
                        && DashIcons.is(thing.job().icon(), (int) ((u - picture.u0()) / picture.wide() * DashIcons.SIZE), (int) ((picture.v1() - v) / picture.high() * DashIcons.SIZE))) {
                    return shade(thing.b().rgb, 0.95F);
                }
                return shade(under, x == 0 || y == 0 ? 1.18F : x == wide - 1 || y == high - 1 ? 0.75F : 1.0F + 0.05F * hash(x, y, 5));
            });
            slab(plate, box(all, key ? 0.0F : 0.7F), 0.0F, 0.1F, LIT, 0, art, side);
        }

        private void vent(Plate plate, Thing thing) {
            Room inside = Room.inside(thing);
            int ring = thing.c().rgb;
            Patch side = plain(ring, 0.7F);
            int wide = Math.round(inside.wide() * ROUGH);
            int high = Math.round(inside.high() * ROUGH);
            int slat = thing.a().rgb;
            int style = thing.style();
            // Dark inside, and from far off, when nobody draws what moves, there's something there all the same.
            Patch hole = m.patch("vent " + wide + " " + high + style + thing.a(), wide, high, (x, y) -> {
                if (style == 3) {
                    int row = y / 3;
                    boolean open = y % 3 != 0 && Math.floorMod(x + (row % 2) * 2, 4) != 0;
                    return shade(open ? 0x0C0D0F : slat, open ? 1.0F : 1.05F - 0.2F * y / high);
                }
                boolean line = style == 2 ? x % 4 == 0 : y % 4 == 0;
                return shade(line ? mix(0x0C0D0F, slat, 0.4F) : 0x0C0D0F, 1.0F);
            });
            if (thing.isRound()) {
                float r = thing.w() / 2.0F;
                slab(plate, circle(0, 0, r * 0.84F, 20), 0.0F, 0.04F, TRIM, 0, hole, null);
                ring(plate, 0, 0, r * 0.8F, r, 0.0F, 0.5F, 0.3F, polished(ring), side, 20);
            } else {
                slab(plate, box(inside, 0), 0.0F, 0.04F, TRIM, 0, hole, null);
                frame(plate, Room.all(thing), inside.u0() + thing.w() / 2.0F, 0.0F, 0.42F, plain(ring, 1.05F), side);
            }
        }

        private void screen(Plate plate, Thing thing) {
            Room all = Room.all(thing);
            Room picks = Room.picks(thing);
            float off = Room.glassOff(thing);
            int color = thing.c().rgb;
            Patch side = plain(color, 0.65F);
            Patch dark = m.patch("dark glass", 24, 16, (x, y) -> shade(0x0B0E13, 1.0F + (Math.abs(x - y - 6) < 3 ? 0.7F : 0.0F)));
            if (thing.style() == Thing.SCREEN_FLOATING) {
                // On a stalk.
                slab(plate, box(new Room(-thing.w() * 0.2F, -thing.h() * 0.25F, thing.w() * 0.2F, thing.h() * 0.25F), 0), 0.0F, off - 0.35F, TRIM, 0, side, side);
                slab(plate, box(all, 1.6F), off - 0.35F, off - 0.04F, TRIM, 0, plain(color), side);
                Vector3f[] behind = {plate.at(all.u0() + 1, all.v0() + 1, off - 0.35F), plate.at(all.u1() - 1, all.v0() + 1, off - 0.35F), plate.at(all.u1() - 1, all.v1() - 1, off - 0.35F),
                        plate.at(all.u0() + 1, all.v1() - 1, off - 0.35F)};
                m.face(TRIM, 0, 0, side, List.of(v(behind[0], 0, 0), v(behind[1], 4, 0), v(behind[2], 4, 4), v(behind[3], 0, 4)), way(new Vector3f(plate.out()).negate()));
            } else {
                slab(plate, box(all, thing.style() == Thing.SCREEN_FLUSH ? 0.0F : 1.2F), 0.0F, off - 0.04F, TRIM, 0, plain(color), side);
            }
            slab(plate, box(picks.in(-0.3F), 0), off - 0.04F, off - 0.01F, TRIM, 0, dark, null);
        }

        /** Something that lies along the face, wherever that goes: a panel, a door. From {@code w0} off it to {@code w1}, with corners {@code round} from each end. */
        private void sheet(Thing thing, float w0, float w1, float round, Finish finish, DashColor color, boolean edged) {
            int wide = Math.max(4, Math.round(thing.w() * ROUGH));
            int high = Math.max(3, Math.round(thing.h() * ROUGH));
            Patch art = m.patch("sheet " + thing.x() + " " + thing.y() + " " + wide + " " + high + finish + color + edged + round, wide, high, (px, py) -> {
                float x = thing.x() + (px + 0.5F) / ROUGH;
                float y = thing.y() + (py + 0.5F) / ROUGH;
                if (edged && (px < 2 || py < 2 || px >= wide - 2 || py >= high - 2)) {
                    return shade(0xC9CDD3, 1.05F - 0.25F * py / high);
                }
                float light = 1.06F - 0.12F * py / high - (py == high - 1 ? 0.15F : 0.0F) + (py == 0 ? 0.1F : 0.0F);
                if (finish.isSewn() && (py == 2 || py == high - 3) && Math.floorMod(px, 5) < 3) {
                    return shade(design.thread.rgb, 0.95F);
                }
                return DashPaint.finish(finish, color, x + color.ordinal() * 3.0F, y + 11.0F, light);
            });
            Patch side = plain(edged ? 0xC9CDD3 : finish == Finish.PAINTED ? 0x55585E : color.rgb, 0.7F);
            List<Float> xs = new ArrayList<>();
            float r = Math.min(round, Math.min(thing.w(), thing.h()) / 2.0F);
            int steps = r > 0.0F ? r > 5.0F ? 6 : 3 : 0;
            for (int i = 0; i < steps; i++) {
                xs.add(thing.x() + r * (1.0F - (float) Math.cos(Math.PI / 2.0 * i / steps)));
            }
            float from = thing.x() + r;
            float to = thing.x() + thing.w() - r;
            xs.add(from);
            if (design.wrap != DashDesign.Wrap.STRAIGHT) {
                for (float x = from + 6.0F; x < to - 3.0F; x += 6.0F) {
                    xs.add(x);
                }
            }
            xs.add(to);
            for (int i = steps - 1; i >= 0; i--) {
                xs.add(thing.x() + thing.w() - r * (1.0F - (float) Math.cos(Math.PI / 2.0 * i / steps)));
            }
            float[] toUs = {0.0F, 0.05F, 1.0F};
            for (int i = 0; i + 1 < xs.size(); i++) {
                float a = xs.get(i);
                float b = xs.get(i + 1);
                if (b - a < 0.01F) {
                    continue;
                }
                float ia = inset(thing, r, a);
                float ib = inset(thing, r, b);
                float ta = thing.y() + ia;
                float tb = thing.y() + ib;
                float ba = thing.y() + thing.h() - ia;
                float bb = thing.y() + thing.h() - ib;
                float ua = (a - thing.x()) * ROUGH;
                float ub = (b - thing.x()) * ROUGH;
                m.face(edged ? TRIM : bone(finish), 0, 0, art, List.of(v(face.at(a, ta, w1), ua, ia * ROUGH), v(face.at(b, tb, w1), ub, ib * ROUGH), v(face.at(b, bb, w1), ub, high - ib * ROUGH),
                        v(face.at(a, ba, w1), ua, high - ia * ROUGH)), toUs);
                m.face(TRIM, DETAIL, 0, side, List.of(v(face.at(a, ta, w1), 0, 0), v(face.at(b, tb, w1), 4, 0), v(face.at(b, tb, w0), 4, 4), v(face.at(a, ta, w0), 0, 4)), 0.0F, 1.0F, 0.0F);
                m.face(TRIM, DETAIL, 0, side, List.of(v(face.at(a, ba, w1), 0, 0), v(face.at(b, bb, w1), 4, 0), v(face.at(b, bb, w0), 4, 4), v(face.at(a, ba, w0), 0, 4)), 0.0F, -1.0F, 0.0F);
            }
            if (r <= 0.0F) {
                for (int end = 0; end < 2; end++) {
                    float x = thing.x() + end * thing.w();
                    m.face(TRIM, DETAIL, 0, side, List.of(v(face.at(x, thing.y(), w1), 0, 0), v(face.at(x, thing.y() + thing.h(), w1), 4, 0), v(face.at(x, thing.y() + thing.h(), w0), 4, 4),
                            v(face.at(x, thing.y(), w0), 0, 4)), end * 2.0F - 1.0F, 0.0F, 0.0F);
                }
            }
        }

        /** How far in from its top and its bottom a corner takes it, {@code x} across the board. */
        private static float inset(Thing thing, float r, float x) {
            float in = Math.min(x - thing.x(), thing.x() + thing.w() - x);
            return in >= r ? 0.0F : r - (float) Math.sqrt(Math.max(0.0F, r * r - (r - in) * (r - in)));
        }

        private void glovebox(Plate plate, Thing thing, float lift) {
            // A dark gap all round its door.
            Thing gap = new Thing(Thing.Kind.PANEL, thing.x() - 1, thing.y() - 1, thing.w() + 2, thing.h() + 2, 0, DashColor.BLACK, DashColor.BLACK, DashColor.BLACK, 0, "");
            sheet(gap, lift, lift + 0.02F, thing.style() == 1 ? 3.0F : 0.0F, Finish.VINYL, DashColor.BLACK, false);
            sheet(thing, lift, lift + 0.2F, thing.style() == 1 ? 2.5F : 0.0F, thing.finish(), thing.a(), false);
            int color = thing.c().rgb;
            float v = thing.h() * 0.24F;
            slab(plate, box(new Room(-thing.w() * 0.12F, v - 1.0F, thing.w() * 0.12F, v + 1.0F), 0), 0.15F, 0.32F, TRIM, DETAIL, plain(color, 1.05F), plain(color, 0.7F));
        }

        private void words(Plate plate, Thing thing) {
            float size = thing.h() / 7.0F;
            List<DashIcons.Box> letters = DashIcons.letters(thing.said());
            int rgb = thing.a().rgb;
            Patch art = m.patch("words " + rgb, 2, 4, (x, y) -> shade(rgb, 1.08F - 0.09F * y));
            if (thing.style() == 1) { // (a badge: raised, with its shadow behind it)
                drawn(plate, letters, -thing.w() / 2.0F + 0.35F, thing.h() / 2.0F - 0.35F, size, 0.03F, TRIM, plain(rgb, 0.35F));
                drawn(plate, letters, -thing.w() / 2.0F, thing.h() / 2.0F, size, 0.16F, TRIM, art);
            } else {
                drawn(plate, letters, -thing.w() / 2.0F, thing.h() / 2.0F, size, 0.03F, thing.style() == Thing.WORDS_LIT ? LIT : TRIM, art);
            }
        }

        private void strip(Thing thing, float lift) {
            sheet(thing, lift, lift + 0.07F, 0.0F, Finish.GLOSS, DashColor.CHARCOAL, false);
        }

        private void speaker(Plate plate, Thing thing) {
            int mesh = thing.b().rgb;
            int ring = thing.a().rgb;
            Patch side = plain(ring, 0.7F);
            int wide = Math.round(thing.w() * 2.0F);
            int high = Math.round(thing.h() * 2.0F);
            boolean round = thing.isRound();
            Patch art = m.patch("speaker " + wide + " " + high + round + thing.b(), wide, high, (x, y) -> {
                if (round) {
                    float far = (float) Math.hypot(x + 0.5F - wide / 2.0F, y + 0.5F - high / 2.0F);
                    return Math.floorMod(x + (y / 2 % 2), 2) == 0 && y % 2 == 0 ? shade(mesh, 0.3F) : shade(mesh, 1.1F - 0.25F * far / (wide / 2.0F));
                }
                return y % 4 >= 2 && x > 2 && x < wide - 3 ? shade(mesh, 0.25F) : shade(mesh, 1.0F);
            });
            if (round) {
                float r = thing.w() / 2.0F;
                slab(plate, circle(0, 0, r * 0.88F, 20), 0.0F, 0.12F, TRIM, 0, art, null);
                ring(plate, 0, 0, r * 0.86F, r, 0.0F, 0.2F, 0.1F, polished(ring), side, 20);
            } else {
                slab(plate, box(Room.all(thing), 1.0F), 0.0F, 0.08F, TRIM, 0, plain(ring), side);
                slab(plate, box(Room.all(thing).in(0.8F), 0), 0.08F, 0.12F, TRIM, 0, art, null);
            }
        }

        private void grab(Plate plate, Thing thing) {
            int bar = thing.a().rgb;
            int ends = thing.c().rgb;
            float half = thing.w() / 2.0F;
            float high = thing.h() / 2.0F;
            float out = 0.95F;
            Patch end = plain(ends, 1.0F);
            Patch side = plain(ends, 0.7F);
            float foot = thing.style() == 0 ? 3.0F : 4.5F;
            for (int q = -1; q <= 1; q += 2) {
                Room at = q < 0 ? new Room(-half, -high, -half + foot, high) : new Room(half - foot, -high, half, high);
                slab(plate, box(at, 0), 0.0F, thing.style() == 0 ? out : 0.3F, TRIM, 0, end, side);
            }
            int wide = Math.round(thing.w() * ROUGH);
            Patch grip = m.patch("grab " + wide + thing.a() + thing.style(), wide, 6, (x, y) -> thing.style() == 1 && (y == 1 || y == 4) && x % 5 < 3 ? shade(design.thread.rgb, 0.95F)
                    : DashPaint.finish(thing.style() == 1 ? Finish.LEATHER : Finish.VINYL, thing.a(), x / ROUGH, y / ROUGH, 1.12F - 0.07F * y));
            Room middle = thing.style() == 0 ? new Room(-half + foot, -high * 0.6F, half - foot, high * 0.6F) : new Room(-half + 1.5F, -high * 0.8F, half - 1.5F, high * 0.8F);
            slab(plate, box(middle, 0), out - 0.42F, out - 0.05F, TRIM, 0, grip, plain(bar, 0.7F));
            Vector3f a = plate.at(middle.u0(), middle.v0(), out - 0.42F);
            Vector3f b = plate.at(middle.u1(), middle.v0(), out - 0.42F);
            Vector3f c = plate.at(middle.u1(), middle.v1(), out - 0.42F);
            Vector3f d = plate.at(middle.u0(), middle.v1(), out - 0.42F);
            m.face(TRIM, DETAIL, 0, plain(bar, 0.5F), List.of(v(a, 0, 0), v(b, 4, 0), v(c, 4, 4), v(d, 0, 4)), way(new Vector3f(plate.out()).negate()));
        }
    }
}
