package com.reiko.cars.chassis;

import static com.reiko.cars.wheels.WheelMaker.BODY;
import static com.reiko.cars.wheels.WheelMaker.DETAIL;
import static com.reiko.cars.wheels.WheelMaker.TRIM;
import static com.reiko.cars.wheels.WheelMaker.hash;
import static com.reiko.cars.wheels.WheelMaker.mix;
import static com.reiko.cars.wheels.WheelMaker.shade;

import com.reiko.cars.chassis.FrameDesign.Gauge;
import com.reiko.cars.chassis.FrameDesign.Joint;
import com.reiko.cars.chassis.FrameDesign.Metal;
import com.reiko.cars.chassis.FrameDesign.Tube;
import com.reiko.cars.custom.BikeStance;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.wheels.WheelMaker;
import com.reiko.cars.wheels.WheelMaker.Patch;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * What a frame to somebody's own design looks like: its tubes, notched to fit round each other, the welds that hold them, the brackets for
 * what's bolted to it, and the sheet metal of its floor and firewall.
 */
public final class FrameShape {
    /** Texels to a pixel. */
    private static final float FINE = 4.0F;
    /** How long the picture of a tube is, in pixels. */
    private static final float LONG = 60.0F;
    /** How wide a weld is each way, in pixels. */
    private static final float BEAD = 0.21F;
    private static final int SHEET = 128;

    /** The end of a tube at a joint: which, the way it goes from there, and how thick it is, {@code stout} times what that is on a car. */
    public record End(int tube, float[] way, Gauge gauge, float stout) {
        /** What there is instead of a tube on a motorcycle's steering head: that, one way along it or the other. */
        static final int HEAD = -2;

        boolean isHead() {
            return tube == HEAD;
        }

        float half() {
            return isHead() ? HEAD_HALF : gauge.half * stout;
        }
    }

    /** Half how thick a motorcycle's steering head is. */
    private static final float HEAD_HALF = 0.95F;

    /** What's round one end of a tube where it's welded to the rest: a loop of points where it meets them, and how far out from its middle each is. */
    public record Ring(float[] at, End end, float[][] round, float[] along) {
        /** Corner {@code i} of it, {@code more} along the tube from there and {@code out} further from its middle. */
        public float[] point(int i, float more, float out) {
            float t = along[i % along.length] + more;
            float[] r = round[i % round.length];
            float k = 1.0F + out / Math.max(0.01F, length(r));
            return new float[] {at[0] + end.way[0] * t + r[0] * k, at[1] + end.way[1] * t + r[1] * k, at[2] + end.way[2] * t + r[2] * k};
        }

        public int corners() {
            return round.length;
        }
    }

    private final WheelMaker m = new WheelMaker();
    private final FrameKind kind;
    private final FrameDesign design;
    private final FrameTest test;
    /** How it stands, if it's a motorcycle's. */
    @org.jetbrains.annotations.Nullable
    private final BikeStance stance;
    private final Metalwork work;
    private final int bone;
    private final boolean bare;
    private final Patch tube;
    private final Patch box;
    private final Patch cap;
    private final Patch[] welds = new Patch[6];
    private final Patch tint;
    private final Patch floor;
    private final Patch under;
    private final Patch wall;
    private final Patch plate;
    private final Patch rubber;

    /** Its shape on {@code kind}, which is made to somebody's design, with its joints welded as {@code joints} says. */
    public static PartMesh of(FrameKind kind, String joints) {
        return new FrameShape(kind, joints).make();
    }

    private FrameShape(FrameKind kind, String joints) {
        this.kind = kind;
        this.design = kind.form.design();
        this.stance = design.stance;
        this.test = kind.test() != null ? kind.test() : FrameTest.of(kind);
        this.work = new Metalwork(kind.form, 0L, 0L, joints);
        // (It isn't powder coated till it's all in one piece.)
        int finish = work.tacked() > 0 ? FrameDesign.BARE : design.finish;
        this.bare = finish == FrameDesign.BARE;
        this.bone = finish == FrameDesign.CAR_COLOR ? BODY : TRIM;
        Metal metal = design.metal;
        int light = bare ? metal.light : finish == FrameDesign.CAR_COLOR ? 0xEDEEF0 : design.color();
        int dark = bare ? metal.dark : shade(light, 0.86F) & 0xFFFFFF;
        this.tube = m.patch("tube", LONG * FINE, 16, (x, y) -> bare ? raw(metal, x, y) : shade(light, 0.95F + 0.05F * hash(x, y, 3)));
        this.box = m.patch("box", LONG * FINE, 8, (x, y) -> {
            float edge = y == 0 || y == 7 ? 1.08F : 0.96F;
            return bare ? shade(raw(metal, x, y + 40), edge) : shade(light, edge * (0.97F + 0.03F * hash(x, y, 4)));
        });
        this.cap = m.patch("cap", 8, 8, (x, y) -> shade(mix(light, dark, 0.4F), 0.94F + 0.08F * hash(x, y, 5)));
        for (int i = 0; i < welds.length; i++) {
            int quality = i;
            welds[i] = m.patch("weld" + i, 64, 4, (x, y) -> weld(quality, x, y, light, bare));
        }
        this.tint = m.patch("tint", 32, 6, (x, y) -> tint(metal, x, y, light));
        this.floor = m.patch("floor", SHEET, SHEET, (x, y) -> pressed(0x8A8F97, x, y));
        this.under = m.patch("under", SHEET, SHEET, (x, y) -> shade(0x2B2C30, 0.88F + 0.2F * hash(x / 2, y / 2, 8)));
        this.wall = m.patch("wall", SHEET, SHEET, (x, y) -> riveted(0x9DA2AA, x, y));
        this.plate = m.patch("plate", 12, 12, (x, y) -> {
            float d = (float) Math.hypot(x - 5.5, y - 5.5);
            return d < 1.6F ? shade(0xD6D9DE, 1.0F) : d < 2.5F ? shade(0x3A3C42, 1.0F) : shade(mix(light, dark, 0.25F), x == 0 || y == 0 || x == 11 || y == 11 ? 1.1F : 0.95F);
        });
        this.rubber = m.patch("rubber", 8, 4, (x, y) -> shade(0x232428, 0.85F + 0.3F * hash(x, y, 9)));
    }

    // ---------------------------------------------------------------- how it's painted

    /** Tube as it comes from the mill. */
    static int raw(Metal metal, int x, int y) {
        float streak = hash(x / 9, y, 11) * 0.6F + hash(x / 3, y, 12) * 0.4F;
        float cloud = hash(x / 14, y / 3, 13);
        int is = mix(metal.dark, metal.light, switch (metal) {
            case ALLOY -> 0.55F + 0.45F * streak;
            case CHROMOLY -> 0.3F + 0.4F * streak + 0.3F * cloud;
            case STEEL -> 0.25F + 0.35F * streak + 0.4F * cloud;
        });
        // (Black oxide in patches on plain steel; a little oil on the other.)
        return shade(metal == Metal.STEEL && cloud > 0.82F ? mix(is, 0x5D6673, 0.4F) : metal == Metal.CHROMOLY && cloud < 0.2F ? mix(is, 0x7A6B57, 0.3F) : is, 0.97F + 0.05F * hash(x, y, 14));
    }

    /** A weld, bead after bead like a row of coins lying over one another; {@code coat} is what color the frame is, if that covers it. */
    static int weld(int quality, int x, int y, int coat, boolean bare) {
        float step = quality == Metalwork.POOR ? 5.0F + 2.0F * hash(x / 9, 0, 21) : 4.0F;
        float in = (x + (quality <= Metalwork.FAIR && quality > Metalwork.CUT ? y * 0.6F * hash(x / 7, 1, 22) : y == 0 || y == 3 ? 0.8F : 0.0F)) % step / step;
        float light = 0.78F + 0.42F * in + (quality == Metalwork.POOR ? 0.3F * hash(x, y, 23) - 0.2F : 0.06F * hash(x, y, 24));
        if (!bare) {
            return shade(coat, Math.min(1.12F, 0.1F + light));
        }
        int is = switch (quality) {
            case Metalwork.CUT -> 0x6E6A66;
            case Metalwork.POOR -> hash(x / 2, y, 25) > 0.86F ? 0x1C1A19 : 0x7B6C5D;
            case Metalwork.FAIR -> 0x938D86;
            case Metalwork.PERFECT -> in < 0.35F ? 0x8F9CC0 : 0xD3D6DB;
            default -> 0xB9BCC2;
        };
        return shade(is, light);
    }

    /** What the heat's done to bare metal beside a weld: straw nearest it, then purple, then blue, and gone. */
    static int tint(Metal metal, int x, int y, int light) {
        int[] bands = {0xB59A62, 0xA98A5C, 0x8C6F86, 0x6F7FAE, 0x8E9BB4, light};
        return shade(mix(bands[y], raw(metal, x, y), metal == Metal.ALLOY ? 0.8F : 0.38F), 0.97F + 0.06F * hash(x, y, 6));
    }

    /** Sheet metal with ribs pressed in it. */
    private static int pressed(int color, int x, int y) {
        int in = y % 16;
        boolean end = x % 64 < 5 || x % 64 > 58;
        float light = end || in < 5 || in > 12 ? 1.0F : in == 5 ? 1.16F : in == 12 ? 0.76F : 1.05F;
        return shade(color, light * (0.95F + 0.07F * hash(x, y, 31)));
    }

    /** And with a row of rivets every so often. */
    private static int riveted(int color, int x, int y) {
        int u = x % 32;
        int v = y % 32;
        boolean seam = u == 0 || v == 0;
        boolean rivet = (u == 2 || u == 3) && v % 8 >= 3 && v % 8 <= 4 || (v == 2 || v == 3) && u % 8 >= 3 && u % 8 <= 4;
        return shade(color, (seam ? 0.7F : rivet ? u + v & 1 : 0) == 0 && !seam && rivet ? 0.82F : seam ? 0.72F : rivet ? 1.2F : 0.95F + 0.06F * hash(x / 4, y, 32));
    }

    // ---------------------------------------------------------------- the pieces

    private PartMesh make() {
        for (int i = 0; i < design.tubes.size(); i++) {
            Tube each = design.tubes.get(i);
            boolean twice = !test.isOneOff(each);
            tube(test.at(each.a(), 1), test.at(each.b(), each.across() ? -1 : 1), each.gauge(), twice, i * 37);
        }
        for (int i = 0; i < design.joints.size(); i++) {
            joint(i);
        }
        brackets();
        if (stance == null) {
            sheets();
        } else {
            head();
        }
        return m.make("frame", "own-" + design.metal.id() + "-" + (bare ? FrameDesign.BARE : design.finish));
    }

    /** A face, and if it's there {@code twice}, the same on the other side of the car. */
    private void face(int bone, int flags, Patch patch, boolean twice, float[] a, float[] b, float[] c, float[] d, float u0, float v0, float u1, float v1) {
        m.face(bone, flags, patch, a, b, c, d, u0, v0, u1, v1);
        if (twice) {
            m.face(bone, flags, patch, mirror(b), mirror(a), mirror(d), mirror(c), u1, v0, u0, v1);
        }
    }

    private static float[] mirror(float[] at) {
        return new float[] {-at[0], at[1], at[2]};
    }

    private static float length(float[] v) {
        return (float) Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
    }

    private static float dot(float[] a, float[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    private static float[] way(float[] from, float[] to) {
        float[] out = {to[0] - from[0], to[1] - from[1], to[2] - from[2]};
        float length = Math.max(1.0E-4F, length(out));
        return new float[] {out[0] / length, out[1] / length, out[2] / length};
    }

    /** The corners of a tube's outline round its middle, clockwise looking along {@code way}. */
    private static float[][] round(float[] way, Gauge gauge, float stout) {
        float[] side = Math.abs(way[1]) > 0.94F ? new float[] {1.0F, 0.0F, 0.0F} : new float[] {way[2], 0.0F, -way[0]};
        float out = dot(side, way);
        side = way(new float[3], new float[] {side[0] - way[0] * out, side[1] - way[1] * out, side[2] - way[2] * out});
        float[] up = {way[1] * side[2] - way[2] * side[1], way[2] * side[0] - way[0] * side[2], way[0] * side[1] - way[1] * side[0]};
        int n = gauge.isSquare() ? 4 : gauge == Gauge.THIN ? 6 : 8;
        float r = gauge.half * stout * (gauge.isSquare() ? 1.4142F : 1.05F);
        float[][] round = new float[n][];
        for (int i = 0; i < n; i++) {
            double turn = 2.0 * Math.PI * (i + 0.5) / n;
            float c = (float) Math.cos(turn) * r;
            float s = (float) Math.sin(turn) * r;
            round[i] = new float[] {up[0] * c + side[0] * s, up[1] * c + side[1] * s, up[2] * c + side[2] * s};
        }
        return round;
    }

    private static float[] plus(float[] at, float[] way, float t, float[] round) {
        return new float[] {at[0] + way[0] * t + round[0], at[1] + way[1] * t + round[1], at[2] + way[2] * t + round[2]};
    }

    private void tube(float[] a, float[] b, Gauge gauge, boolean twice, int seed) {
        float[] way = way(a, b);
        float all = length(new float[] {b[0] - a[0], b[1] - a[1], b[2] - a[2]});
        float[][] round = round(way, gauge, design.stout());
        int n = round.length;
        Patch patch = gauge.isSquare() ? box : tube;
        float rows = gauge.isSquare() ? 8.0F : 16.0F / n;
        int parts = (int) Math.ceil(all / LONG);
        for (int part = 0; part < parts; part++) {
            float from = all * part / parts;
            float to = all * (part + 1) / parts;
            float room = LONG - (to - from);
            float u = room * hash(seed, part, 41) * FINE;
            for (int i = 0; i < n; i++) {
                float[] p = round[i];
                float[] q = round[(i + 1) % n];
                float v = gauge.isSquare() ? 0.0F : i * rows;
                face(bone, 0, patch, twice, plus(a, way, from, q), plus(a, way, to, q), plus(a, way, to, p), plus(a, way, from, p), u, v, u + (to - from) * FINE, v + rows);
            }
        }
    }

    /** The tubes that meet at {@code joint} on one {@code side}: what's straight through it first, then the thickest. */
    public static List<End> ends(FrameTest test, int joint, int side) {
        List<End> out = new ArrayList<>();
        FrameDesign design = test.design;
        boolean middle = design.joints.get(joint).isMiddle();
        float[] at = test.at(joint, side);
        for (int i = 0; i < design.tubes.size(); i++) {
            Tube tube = design.tubes.get(i);
            for (int way = 0; way < 2; way++) {
                if ((way == 0 ? tube.a() : tube.b()) != joint || way == 1 && tube.a() == tube.b()) {
                    continue;
                }
                int other = way == 0 ? tube.b() : tube.a();
                out.add(new End(i, way(at, test.at(other, tube.across() ? -side : side)), tube.gauge(), design.stout()));
                if (middle && !design.joints.get(other).isMiddle()) {
                    out.add(new End(i, way(at, test.at(other, -side)), tube.gauge(), design.stout()));
                }
            }
        }
        if (!out.isEmpty() && design.isAtHead(joint)) { // (it goes right through, whatever's welded to it)
            float[][] head = design.stance.head();
            float[] up = way(new float[] {0.0F, head[0][0], head[0][1]}, new float[] {0.0F, head[1][0], head[1][1]});
            out.add(new End(End.HEAD, up, Gauge.BOX, 1.0F));
            out.add(new End(End.HEAD, new float[] {0.0F, -up[1], -up[2]}, Gauge.BOX, 1.0F));
        }
        out.sort(Comparator.comparingInt((End end) -> end.isHead() ? -100 : -(end.gauge.ordinal() + (out.stream().anyMatch(other -> dot(other.way, end.way) < -0.9F && other.gauge.ordinal() >= end.gauge.ordinal()) ? 10 : 0))));
        return out;
    }

    /** The welds that hold the tubes at {@code joint} together, on one {@code side}. */
    public static List<Ring> rings(FrameTest test, int joint, int side) {
        List<Ring> out = new ArrayList<>();
        List<End> ends = ends(test, joint, side);
        float[] at = test.at(joint, side);
        for (int i = 1; i < ends.size(); i++) {
            End end = ends.get(i);
            if (end.isHead()) {
                continue;
            }
            float[][] round = round(end.way, end.gauge, end.stout);
            float[] along = new float[round.length];
            boolean through = false;
            for (int k = 0; k < i; k++) {
                End other = ends.get(k);
                if (i == 1 && ends.size() > 2 && dot(other.way, end.way) < -0.9F) {
                    through = true; // (one tube that goes on, or as good as)
                }
                for (int c = 0; c < round.length; c++) {
                    along[c] = Math.max(along[c], leaves(end.way, round[c], other));
                }
            }
            if (!through) {
                out.add(new Ring(at, end, round, along));
            }
        }
        return out;
    }

    /** How far along {@code way} a line that's {@code off} from it comes out of tube {@code other}. */
    private static float leaves(float[] way, float[] off, End other) {
        float H = other.half() * 1.02F;
        float c = dot(way, other.way);
        float q = dot(off, other.way);
        float h = length(off);
        float flat = 1.0F - c * c;
        float t = 0.0F;
        if (flat > 0.02F) {
            float under = c * c * q * q + flat * (H * H + q * q - h * h);
            t = under <= 0.0F ? 0.0F : (c * q + (float) Math.sqrt(under)) / flat;
        } else if (c > 0.0F) {
            t = 4.0F;
        }
        if (t * c + q < 0.0F) { // (it's come out past that one's end)
            t = (float) Math.sqrt(Math.max(0.0F, H * H - h * h));
        }
        return Math.clamp(t, 0.0F, 4.0F);
    }

    private void joint(int joint) {
        Joint is = design.joints.get(joint);
        List<End> ends = ends(test, joint, 1);
        if (ends.isEmpty()) {
            return;
        }
        boolean twice = !is.isMiddle();
        float[] at = test.at(joint, 1);
        End first = ends.getFirst();
        if (ends.size() == 1) {
            end(at, first, twice);
            return;
        }
        if (!first.isHead() && dot(first.way, ends.get(1).way) > -0.9995F) {
            ball(at, first, twice);
        }
        int state = work.cell(Metalwork.Seam.JOINTS, joint);
        if (work.isSmooth(Metalwork.Seam.JOINTS, joint)) {
            return;
        }
        for (Ring ring : rings(test, joint, 1)) {
            int n = ring.corners();
            float w = BEAD * (ring.end.gauge == Gauge.THIN ? 0.8F : ring.end.gauge.half > 0.5F ? 1.25F : 1.0F) * ring.end.stout;
            for (int i = 0; i < n; i++) {
                if (state == Metalwork.CUT && i % 3 != 0) {
                    continue; // only tacked: a spot here and there
                }
                float ra = state == Metalwork.POOR ? 0.6F + 0.8F * hash(joint, i, 51) : 1.0F;
                float rb = state == Metalwork.POOR ? 0.6F + 0.8F * hash(joint, (i + 1) % n, 51) : 1.0F;
                float u = 64.0F * i / n;
                face(bone, DETAIL, welds[state == Metalwork.SOUND ? Metalwork.GOOD : state], twice, ring.point(i + 1, -0.04F, w * rb), ring.point(i + 1, w * rb, 0.01F), ring.point(i, w * ra, 0.01F),
                        ring.point(i, -0.04F, w * ra), 0.0F, u, 0.0F, u, i);
                if (bare && state != Metalwork.CUT && state != Metalwork.POOR) {
                    face(bone, DETAIL, tint, twice, ring.point(i, w * 0.6F, 0.018F), ring.point(i + 1, w * 0.6F, 0.018F), ring.point(i + 1, w + 0.75F, 0.018F), ring.point(i, w + 0.75F, 0.018F), 32.0F * i / n, 0.0F,
                            32.0F * (i + 1) / n, 6.0F);
                }
            }
        }
    }

    /** A bit of weld: its picture lies along the tube's edge, which is this face's side. */
    private void face(int bone, int flags, Patch patch, boolean twice, float[] a, float[] b, float[] c, float[] d, float none, float u, float zero, float same, int i) {
        // (a and d are on the other tube, b and c on this one: the picture's top is at the first, and it goes from d to a.)
        m.face(bone, flags, patch, d, a, b, c, u, 0.0F, u + 8.0F, 4.0F);
        if (twice) {
            m.face(bone, flags, patch, mirror(a), mirror(d), mirror(c), mirror(b), u + 8.0F, 0.0F, u, 4.0F);
        }
    }

    /** The open end of a tube that goes nowhere, capped. */
    private void end(float[] at, End end, boolean twice) {
        float[] back = {-end.way[0], -end.way[1], -end.way[2]};
        float[][] round = round(back, end.gauge, end.stout);
        int n = round.length;
        for (int i = 0; i < n; i += 2) {
            face(bone, 0, cap, twice, at.clone(), plus(at, back, 0.0F, round[(i + 2) % n]), plus(at, back, 0.0F, round[(i + 1) % n]), plus(at, back, 0.0F, round[i]), 0.0F, 0.0F, 8.0F, 8.0F);
        }
    }

    /** Fills the gap at the outside of a corner. */
    private void ball(float[] at, End end, boolean twice) {
        float r = end.half() * (end.gauge.isSquare() ? 1.12F : 1.0F);
        int n = 8;
        for (int ring = 0; ring < 4; ring++) {
            double from = Math.PI * ring / 4.0;
            double to = Math.PI * (ring + 1) / 4.0;
            for (int i = 0; i < n; i++) {
                double a = 2.0 * Math.PI * i / n;
                double b = 2.0 * Math.PI * (i + 1) / n;
                face(bone, 0, cap, twice, spot(at, r, from, a), spot(at, r, from, b), spot(at, r, to, b), spot(at, r, to, a), 0.0F, ring * 2.0F, 8.0F, ring * 2.0F + 2.0F);
            }
        }
    }

    private static float[] spot(float[] at, float r, double down, double turn) {
        return new float[] {at[0] - (float) (Math.sin(down) * Math.cos(turn)) * r, at[1] + (float) Math.cos(down) * r, at[2] + (float) (Math.sin(down) * Math.sin(turn)) * r};
    }

    // ---------------------------------------------------------------- what's bolted and riveted to it

    private void brackets() {
        for (int i = 0; i < test.legs.size(); i++) {
            FrameTest.Leg leg = test.legs.get(i);
            tube(leg.from(), leg.to(), Gauge.THIN, true, 1000 + i * 17);
        }
        for (int i = 0; i < test.mounts.size(); i++) {
            Mount mount = test.mounts.get(i);
            int at = i;
            if (test.legs.stream().noneMatch(leg -> leg.mount() == at) && test.faults.stream().anyMatch(fault -> fault.what() == FrameTest.Fault.What.MOUNT && fault.where() == at)) {
                continue;
            }
            switch (mount.what()) {
                case FRONT_SPRING, REAR_SPRING -> {
                    box(mount.x() - 1.5F, mount.y() - 0.1F, mount.z() - 1.5F, mount.x() + 1.5F, mount.y() + 0.3F, mount.z() + 1.5F, plate, plate);
                    box(mount.x() - 0.6F, mount.y() + 0.3F, mount.z() - 0.6F, mount.x() + 0.6F, mount.y() + 0.75F, mount.z() + 0.6F, plate, rubber);
                }
                case FRONT_ARM, REAR_ARM -> {
                    for (int s = -1; s <= 1; s += 2) {
                        box(mount.x() - 0.5F, mount.y() - 0.6F, mount.z() + s * 2.4F - 0.5F, mount.x() + 0.5F, mount.y() + 0.6F, mount.z() + s * 2.4F + 0.5F, plate, plate);
                    }
                    tube(new float[] {mount.x(), mount.y(), mount.z() - 2.4F}, new float[] {mount.x(), mount.y(), mount.z() + 2.4F}, Gauge.THIN, true, 77 + i);
                }
                case ENGINE -> {
                    box(mount.x() - 0.8F, mount.y() - 0.4F, mount.z() - 0.8F, mount.x() + 0.8F, mount.y(), mount.z() + 0.8F, plate, plate);
                    box(mount.x() - 0.6F, mount.y(), mount.z() - 0.6F, mount.x() + 0.6F, mount.y() + 0.6F, mount.z() + 0.6F, plate, rubber);
                }
                case ENGINE_FRONT, ENGINE_BACK -> box(mount.x() - 0.35F, mount.y() - 0.7F, mount.z() - 0.6F, mount.x() + 0.15F, mount.y() + 0.7F, mount.z() + 0.6F, plate, plate);
                case PIVOT -> {
                    box(mount.x() - 0.3F, mount.y() - 1.5F, mount.z() - 1.0F, mount.x() + 0.2F, mount.y() + 1.3F, mount.z() + 0.9F, plate, plate);
                    round(new float[] {mount.x() + 0.2F, mount.y(), mount.z()}, new float[] {mount.x() + 0.55F, mount.y(), mount.z()}, 0.55F, 10, cap, true);
                }
                case AXLE -> {
                    box(mount.x() - 0.22F, mount.y() - 1.0F, mount.z() - 1.1F, mount.x() + 0.22F, mount.y() + 0.9F, mount.z() + 1.3F, plate, plate);
                    round(new float[] {mount.x() + 0.22F, mount.y(), mount.z()}, new float[] {mount.x() + 0.6F, mount.y(), mount.z()}, 0.5F, 6, cap, true);
                }
                case FIFTH_WHEEL -> {
                    box(mount.x() - 1.1F, mount.y() - 0.3F, mount.z() - 3.0F, mount.x() + 1.1F, mount.y() + 0.1F, mount.z() + 3.0F, plate, plate);
                    box(mount.x() - 0.3F, mount.y() + 0.1F, mount.z() - 2.6F, mount.x() + 0.3F, mount.y() + 1.0F, mount.z() + 2.6F, plate, plate);
                }
                case SHOCK -> box(mount.x() - 0.35F, mount.y() - 0.5F, mount.z() - 0.5F, mount.x() + 0.1F, mount.y() + 0.5F, mount.z() + 0.5F, plate, plate);
                default -> {
                }
            }
        }
    }

    /** A motorcycle's steering head: a thick tube the fork turns in, with a bearing at each end. */
    private void head() {
        float[] low = stance.onFork(stance.neck + 0.5F, BikeStance.OFF);
        float[] high = stance.onFork(stance.neck + BikeStance.CLAMP - 0.5F, BikeStance.OFF);
        float[] a = {0.0F, low[0], low[1]};
        float[] b = {0.0F, high[0], high[1]};
        float[] up = way(a, b);
        round(a, b, HEAD_HALF, 12, tube, false);
        float[][] ends = {a, b};
        for (int end = 0; end < 2; end++) {
            float s = end == 0 ? 1.0F : -1.0F;
            round(plus(ends[end], up, s * -0.12F, new float[3]), plus(ends[end], up, s * 0.42F, new float[3]), HEAD_HALF + 0.18F, 12, cap, false);
        }
    }

    /** A short round thing from {@code a} to {@code b}, both its ends closed; and if it's there {@code twice}, one on the other side. */
    private void round(float[] a, float[] b, float half, int sides, Patch patch, boolean twice) {
        float[] way = way(a, b);
        float all = length(new float[] {b[0] - a[0], b[1] - a[1], b[2] - a[2]});
        float[] side = Math.abs(way[1]) > 0.94F || Math.abs(way[0]) > 0.94F ? new float[] {0.0F, 0.0F, 1.0F} : new float[] {1.0F, 0.0F, 0.0F};
        float[] up = {way[1] * side[2] - way[2] * side[1], way[2] * side[0] - way[0] * side[2], way[0] * side[1] - way[1] * side[0]};
        float[][] ring = new float[sides][];
        for (int i = 0; i < sides; i++) {
            double turn = 2.0 * Math.PI * i / sides;
            float c = (float) Math.cos(turn) * half;
            float s = (float) Math.sin(turn) * half;
            ring[i] = new float[] {side[0] * c + up[0] * s, side[1] * c + up[1] * s, side[2] * c + up[2] * s};
        }
        float wide = Math.min(patch.width, all * FINE);
        float high = (float) patch.height / sides;
        for (int i = 0; i < sides; i++) {
            float[] p = ring[i];
            float[] q = ring[(i + 1) % sides];
            face(bone, 0, patch, twice, plus(a, way, 0.0F, p), plus(a, way, all, p), plus(a, way, all, q), plus(a, way, 0.0F, q), 0.0F, i * high, wide, (i + 1) * high);
        }
        for (int i = 1; i + 1 < sides; i += 2) {
            float[] r = ring[Math.min(sides - 1, i + 2)];
            face(bone, 0, cap, twice, plus(b, way, 0.0F, ring[0]), plus(b, way, 0.0F, ring[i]), plus(b, way, 0.0F, ring[i + 1]), plus(b, way, 0.0F, r), 0.0F, 0.0F, 8.0F, 8.0F);
            face(bone, 0, cap, twice, plus(a, way, 0.0F, r), plus(a, way, 0.0F, ring[i + 1]), plus(a, way, 0.0F, ring[i]), plus(a, way, 0.0F, ring[0]), 0.0F, 0.0F, 8.0F, 8.0F);
        }
    }

    /** A box on each side of the car. */
    private void box(float x0, float y0, float z0, float x1, float y1, float z1, Patch top, Patch sides) {
        int on = sides == rubber ? TRIM : bone;
        face(bone, DETAIL, top, true, new float[] {x0, y1, z0}, new float[] {x1, y1, z0}, new float[] {x1, y1, z1}, new float[] {x0, y1, z1}, 0, 0, top.width, top.height);
        face(bone, DETAIL, top, true, new float[] {x0, y0, z1}, new float[] {x1, y0, z1}, new float[] {x1, y0, z0}, new float[] {x0, y0, z0}, 0, 0, top.width, top.height);
        face(on, DETAIL, sides, true, new float[] {x0, y1, z1}, new float[] {x1, y1, z1}, new float[] {x1, y0, z1}, new float[] {x0, y0, z1}, 0, 0, sides.width, sides.height);
        face(on, DETAIL, sides, true, new float[] {x1, y1, z0}, new float[] {x0, y1, z0}, new float[] {x0, y0, z0}, new float[] {x1, y0, z0}, 0, 0, sides.width, sides.height);
        face(on, DETAIL, sides, true, new float[] {x1, y1, z1}, new float[] {x1, y1, z0}, new float[] {x1, y0, z0}, new float[] {x1, y0, z1}, 0, 0, sides.width, sides.height);
        face(on, DETAIL, sides, true, new float[] {x0, y1, z0}, new float[] {x0, y1, z1}, new float[] {x0, y0, z1}, new float[] {x0, y0, z0}, 0, 0, sides.width, sides.height);
    }

    /** The floor with its tunnel, the firewall ahead of it and the bulkhead behind. */
    private void sheets() {
        float[][] section = kind.section();
        float half = section[1][1] - 0.5F;
        float y = kind.floor;
        float z0 = kind.cowl;
        float z1 = kind.rearType.isBusFrame() ? kind.tail - 1.4F : kind.bulkhead + (design.isHeavy() ? -0.4F : 1.0F);
        sheet(floor, new float[] {-half, y, z0}, new float[] {half * 2.0F, 0.0F, 0.0F}, new float[] {0.0F, 0.0F, z1 - z0});
        sheet(under, new float[] {-half, y - 0.35F, z1}, new float[] {half * 2.0F, 0.0F, 0.0F}, new float[] {0.0F, 0.0F, z0 - z1});
        sheet(under, new float[] {half, y, z1}, new float[] {0.0F, 0.0F, z0 - z1}, new float[] {0.0F, -0.35F, 0.0F});
        sheet(under, new float[] {-half, y, z0}, new float[] {0.0F, 0.0F, z1 - z0}, new float[] {0.0F, -0.35F, 0.0F});
        // The tunnel its driveshaft goes down.
        float w = 1.9F;
        float h = 2.0F;
        sheet(floor, new float[] {-w + 0.5F, y + h, z0}, new float[] {w * 2.0F - 1.0F, 0.0F, 0.0F}, new float[] {0.0F, 0.0F, z1 - z0});
        sheet(floor, new float[] {w - 0.5F, y + h, z1}, new float[] {0.0F, 0.0F, z0 - z1}, new float[] {0.5F, -h, 0.0F});
        sheet(floor, new float[] {-w + 0.5F, y + h, z0}, new float[] {0.0F, 0.0F, z1 - z0}, new float[] {-0.5F, -h, 0.0F});
        for (int end = 0; end < 2; end++) {
            // (As wide as there's room for between the panels, and no higher than where the seats' backs hide it.)
            float z = end == 0 ? z0 : z1;
            float top = end == 0 ? kind.belt - 1.3F : Math.min(kind.belt - 1.6F, y + 7.0F);
            float wide = section[2][1] - 1.0F;
            sheet(wall, new float[] {wide, top, z - 0.15F}, new float[] {-wide * 2.0F, 0.0F, 0.0F}, new float[] {0.0F, y - top, 0.0F});
            sheet(wall, new float[] {-wide, top, z + 0.15F}, new float[] {wide * 2.0F, 0.0F, 0.0F}, new float[] {0.0F, y - top, 0.0F});
            sheet(cap, new float[] {-wide, top, z - 0.15F}, new float[] {wide * 2.0F, 0.0F, 0.0F}, new float[] {0.0F, 0.0F, 0.3F});
        }
        if (design.isHeavy()) {
            wells(y);
        }
    }

    /** Boxes in the floor over the wheels that come up through it: a bus's front ones, if it's flat in front. */
    private void wells(float y) {
        float top = kind.radius + kind.frontWheel + 1.6F;
        if (top < y || kind.frontAxle < kind.cowl) {
            return;
        }
        float in = kind.track - 3.2F;
        float out = kind.section()[1][1] - 0.6F;
        float z0 = kind.frontAxle - kind.frontWheel - 0.9F;
        float z1 = kind.frontAxle + kind.frontWheel + 0.9F;
        for (int s = -1; s <= 1; s += 2) {
            float a = s < 0 ? -out : in;
            float b = s < 0 ? -in : out;
            sheet(floor, new float[] {a, top, z0}, new float[] {b - a, 0.0F, 0.0F}, new float[] {0.0F, 0.0F, z1 - z0});
            sheet(wall, new float[] {a, top, z1}, new float[] {b - a, 0.0F, 0.0F}, new float[] {0.0F, y - top, 0.0F});
            sheet(wall, new float[] {b, top, z0}, new float[] {a - b, 0.0F, 0.0F}, new float[] {0.0F, y - top, 0.0F});
            if (s > 0) {
                sheet(wall, new float[] {in, top, z0}, new float[] {0.0F, 0.0F, z1 - z0}, new float[] {0.0F, y - top, 0.0F});
            } else {
                sheet(wall, new float[] {-in, top, z1}, new float[] {0.0F, 0.0F, z0 - z1}, new float[] {0.0F, y - top, 0.0F});
            }
        }
    }

    /** A flat sheet from its corner {@code at}, {@code right} across and {@code down}, in as many pieces as its picture needs. */
    private void sheet(Patch patch, float[] at, float[] right, float[] down) {
        float wide = length(right) * FINE;
        float high = length(down) * FINE;
        int across = Math.max(1, (int) Math.ceil(wide / patch.width - 0.001F));
        int rows = Math.max(1, (int) Math.ceil(high / patch.height - 0.001F));
        for (int i = 0; i < across; i++) {
            for (int k = 0; k < rows; k++) {
                float[][] corners = new float[4][];
                for (int c = 0; c < 4; c++) {
                    float u = (i + (c == 1 || c == 2 ? 1 : 0)) / (float) across;
                    float v = (k + (c >= 2 ? 1 : 0)) / (float) rows;
                    corners[c] = new float[] {at[0] + right[0] * u + down[0] * v, at[1] + right[1] * u + down[1] * v, at[2] + right[2] * u + down[2] * v};
                }
                m.face(TRIM, 0, patch, corners[0], corners[1], corners[2], corners[3], 0.0F, 0.0F, Math.min(patch.width, wide / across), Math.min(patch.height, high / rows));
            }
        }
    }
}
