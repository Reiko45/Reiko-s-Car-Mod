package com.reiko.cars.custom;

import com.reiko.cars.custom.Layout.Source;
import com.reiko.cars.glass.Glazing;
import com.reiko.cars.glass.Glazing.Cut;
import com.reiko.cars.glass.Glazing.Pane;
import com.reiko.cars.glass.Glazing.Side;
import com.reiko.cars.glass.PaneDesign;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Finds what a pane of glass would do, held up against a custom car: which window it'd go in, or where one would be cut for it. */
public final class WindowFitting {
    /** What it's against: metal, one of the windows the part came with, or one that somebody's cut in it. */
    public enum Against {
        METAL, WINDOW, CUT
    }

    /**
     * @param cut   the window there'd be, if it's to be cut; one that's there already, for {@link Against#CUT}
     * @param which which of the ones that have been cut that is, or -1
     * @param no    the end of the translation key of why not, or null if there's nothing against it
     * @param on    what it's on, as it's made
     */
    public record Spot(PartSlot slot, Against against, @Nullable Cut cut, int which, @Nullable String no, Source on) {
        /** Whether it's on the side of the car that's the other's mirror image. */
        public boolean flip() {
            return on.piece().isMirrored();
        }

        /** The line round it, each point where it is on the car, in the model's pixels; there's none round a window the part came with. */
        public float[][] line(Layout layout) {
            return cut == null ? new float[0][] : WindowFitting.placed(layout, on, GlassMesh.line(on.piece().mesh, cut));
        }

        /** The pane itself, held up there: every four a flat bit of it, each with its place on the pane after it, 0 to 1 across and down. */
        public float[][] sheet(Layout layout) {
            return cut == null ? new float[0][] : WindowFitting.placed(layout, on, GlassMesh.sheet(on.piece().mesh, cut));
        }

        /** Which way the car's metal looks there, on the car. */
        public float[] out(Layout layout) {
            float[][] line = line(layout);
            int n = line.length;
            if (n < 3) {
                return new float[] {0.0F, 1.0F, 0.0F};
            }
            float[] a = line[0];
            float[] b = line[n / 3];
            float[] c = line[2 * n / 3];
            Vec3 way = new Vec3(b[0] - a[0], b[1] - a[1], b[2] - a[2]).cross(new Vec3(c[0] - a[0], c[1] - a[1], c[2] - a[2])).normalize();
            Side side = cut.side();
            double along = side.axis == 0 ? way.x * (flip() ? -1.0 : 1.0) : side.axis == 1 ? way.y : way.z;
            // (Which way the part's own outside is on the car: the same way, but for left and right.)
            return along * side.way < 0.0 ? new float[] {(float) -way.x, (float) -way.y, (float) -way.z} : new float[] {(float) way.x, (float) way.y, (float) way.z};
        }
    }

    /** Windows go to the nearest half pixel, and to the middle of the car if that's as near as this. */
    private static final float STEP = 0.5F;
    private static final float MIDDLE = 1.3F;

    private WindowFitting() {
    }

    /**
     * What {@code pane} (null for a pair of empty hands) is against, looking {@code along} from {@code from}, in the model's pixels, no further
     * than {@code most} of them. {@code free}: whether it goes exactly where it's held. Null if that's nothing that takes glass.
     */
    @Nullable
    public static Spot find(Layout layout, Vec3 from, Vec3 along, double most, @Nullable Pane pane, int turn, boolean free) {
        if (layout.frame == null || layout.frame.bike) {
            return null;
        }
        double nearest = most;
        Source on = null;
        int hit = -1;
        PartSlot slot = null;
        float[][] corners = new float[4][];
        for (PartSlot each : layout.build.slots()) {
            Fitted fitted = layout.build.get(each);
            if (!Glazing.takes(fitted.part())) {
                continue;
            }
            for (Source source : layout.sources(each)) {
                PartMesh mesh = source.piece().mesh;
                for (int face = 0; face < mesh.faces; face++) {
                    if (layout.hides(source.piece(), face) || mesh.bone(face) == PartMesh.SIGNAL_LEFT || mesh.bone(face) == PartMesh.SIGNAL_RIGHT) {
                        continue;
                    }
                    for (int i = 0; i < 4; i++) {
                        int at = face * 12 + i * 3;
                        corners[i] = layout.point(source, mesh.corners[at], mesh.corners[at + 1], mesh.corners[at + 2]);
                    }
                    double far = Math.min(PartPicker.cross(from, along, corners[0], corners[1], corners[2]), PartPicker.cross(from, along, corners[0], corners[2], corners[3]));
                    if (far < nearest) {
                        float[] at = on(layout, source, face, from.add(along.scale(far)));
                        if (layout.kept(source, at[0], at[1], at[2]) && GlassMesh.isThere(mesh, at[3], at[4])) {
                            nearest = far;
                            on = source;
                            hit = face;
                            slot = each;
                        }
                    }
                }
            }
        }
        if (on == null) {
            return null;
        }
        PartMesh mesh = on.piece().mesh;
        Fitted fitted = layout.build.get(slot);
        boolean flip = on.piece().isMirrored();
        Glazing glazing = fitted.glazing() == null ? Glazing.NONE : fitted.glazing();
        int which = GlassMesh.window(mesh, hit);
        if (which >= 0 && which < glazing.cuts.size()) {
            Cut there = glazing.cuts.get(which);
            Cut cut = pane == null ? there : there.withPane(new Pane(pane.design(), pane.craft(), there.pane().flip()));
            String no = pane == null ? null : GlassMesh.refusal(GlassMesh.of(before(mesh), glazing.without(which)), cut);
            return new Spot(slot, Against.CUT, cut, which, no, on);
        }
        if (GlassMesh.isGlass(mesh, hit)) {
            return new Spot(slot, Against.WINDOW, null, -1, null, on);
        }
        if (pane == null) {
            return null;
        }
        float[] at = on(layout, on, hit, from.add(along.scale(nearest)));
        Side side = Side.of(mesh.normals[hit * 3], mesh.normals[hit * 3 + 1], mesh.normals[hit * 3 + 2]);
        if (side == null || !Glazing.cuts(fitted.part())) {
            return new Spot(slot, Against.METAL, null, -1, "not_here", on);
        }
        if (!free) {
            for (int axis : new int[] {side.rightAxis(), side.downAxis()}) {
                at[axis] = Math.round(at[axis] / STEP) * STEP;
                boolean both = axis == 0 && Math.abs(mesh.middle(0)) < 0.6F;
                at[axis] = both && Math.abs(at[axis]) < MIDDLE ? 0.0F : at[axis];
            }
        }
        Cut cut = GlassMesh.cut(mesh, new Pane(pane.design(), pane.craft(), flip), side, at, turn);
        String no = glazing.cuts.size() >= Glazing.MOST ? "too_many" : GlassMesh.refusal(mesh, cut);
        // (One that's too big for where it's held gets ground down till it goes in.)
        for (int i = 1; i <= PaneDesign.TRIMS && no != null && !no.equals("too_many"); i++) {
            Cut less = cut.withPane(new Pane(pane.design().trimmed(i), pane.craft(), flip));
            if (GlassMesh.refusal(mesh, less) == null) {
                cut = less;
                no = null;
            }
        }
        return new Spot(slot, Against.METAL, cut, -1, no, on);
    }

    private static PartMesh before(PartMesh mesh) {
        return mesh.before == null ? mesh : mesh.before;
    }

    private static float[][] placed(Layout layout, Source on, float[][] points) {
        float[][] out = new float[points.length][];
        for (int i = 0; i < points.length; i++) {
            float[] at = layout.point(on, points[i][0], points[i][1], points[i][2]);
            out[i] = points[i].length > 3 ? new float[] {at[0], at[1], at[2], points[i][3], points[i][4]} : at;
        }
        return out;
    }

    /** The point of the part itself that's at {@code point} of the car, on its face {@code face}; and then where that is in its picture. */
    private static float[] on(Layout layout, Source source, int face, Vec3 point) {
        PartMesh mesh = source.piece().mesh;
        float[][] own = new float[4][3];
        float[][] there = new float[4][];
        for (int i = 0; i < 4; i++) {
            System.arraycopy(mesh.corners, face * 12 + i * 3, own[i], 0, 3);
            there[i] = layout.point(source, own[i][0], own[i][1], own[i][2]);
        }
        float[] best = new float[5];
        double least = Double.MAX_VALUE;
        for (int half = 0; half < 2; half++) {
            int b = half + 1;
            int c = half + 2;
            double[] share = shares(there[0], there[b], there[c], point);
            double off = Math.max(0.0, Math.max(-share[0], Math.max(-share[1], share[0] + share[1] - 1.0)));
            if (off < least) {
                least = off;
                for (int k = 0; k < 3; k++) {
                    best[k] = (float) (own[0][k] + share[0] * (own[b][k] - own[0][k]) + share[1] * (own[c][k] - own[0][k]));
                }
                for (int k = 0; k < 2; k++) {
                    float u = mesh.uvs[face * 8 + k];
                    best[3 + k] = (float) (u + share[0] * (mesh.uvs[face * 8 + b * 2 + k] - u) + share[1] * (mesh.uvs[face * 8 + c * 2 + k] - u));
                }
            }
        }
        return best;
    }

    /** How far {@code point} is from {@code a} toward {@code b}, and toward {@code c}, on the triangle they make. */
    private static double[] shares(float[] a, float[] b, float[] c, Vec3 point) {
        Vec3 p = new Vec3(b[0] - a[0], b[1] - a[1], b[2] - a[2]);
        Vec3 q = new Vec3(c[0] - a[0], c[1] - a[1], c[2] - a[2]);
        Vec3 r = point.subtract(a[0], a[1], a[2]);
        double pp = p.dot(p);
        double pq = p.dot(q);
        double qq = q.dot(q);
        double whole = pp * qq - pq * pq;
        if (whole < 1.0E-9) {
            return new double[] {-9.0, -9.0};
        }
        return new double[] {(r.dot(p) * qq - r.dot(q) * pq) / whole, (r.dot(q) * pp - r.dot(p) * pq) / whole};
    }

    /** Why {@code cut} can't go in what's in {@code slot}, in place of the window that's {@code which} of those there are or as another; or null if it can. */
    @Nullable
    public static String refusal(Layout layout, PartSlot slot, Cut cut, int which) {
        Fitted fitted = layout.build.get(slot);
        if (fitted == null || !Glazing.cuts(fitted.part()) || !cut.pane().design().isWhole()) {
            return "not_here";
        }
        Glazing glazing = fitted.glazing() == null ? Glazing.NONE : fitted.glazing();
        if (which < 0 && glazing.cuts.size() >= Glazing.MOST) {
            return "too_many";
        }
        String no = "not_here";
        for (Source source : layout.sources(slot)) {
            PartMesh mesh = source.piece().mesh;
            no = GlassMesh.refusal(which < 0 ? mesh : GlassMesh.of(before(mesh), glazing.without(which)), cut);
            if (no == null) {
                return null;
            }
        }
        return no;
    }
}
