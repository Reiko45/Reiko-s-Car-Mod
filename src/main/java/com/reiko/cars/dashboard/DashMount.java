package com.reiko.cars.dashboard;

import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.dashboard.DashFace.Plate;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * A dashboard of somebody's own in a car: where each thing on it is, in the pixels of that car's {@link Layout}, however the frame's been cut, stretched or bent.
 * For drawing what moves, and for telling what somebody's pointing at.
 */
public final class DashMount {
    /** Nothing. */
    public static final int NONE = -1;

    public final DashDesign design;
    public final DashFace face;
    /** One for each of the {@link DashDesign#things}. */
    public final List<Plate> plates;
    /** For a light strip, which goes round with the face: the two ends of each place it bends at, the top one first. For anything else, there's nothing. */
    public final List<List<Vector3f>> ribbons;

    /** Where a point of a dashboard's own model is. */
    private interface Put {
        Vector3f at(Vector3f point);
    }

    private DashMount(DashDesign design, DashFace face, Put put) {
        this.design = design;
        this.face = face;
        List<Plate> plates = new ArrayList<>();
        List<List<Vector3f>> ribbons = new ArrayList<>();
        for (int i = 0; i < design.things.size(); i++) {
            Thing thing = design.things.get(i);
            Plate made = face.plate(i);
            float u = thing.w() / 2.0F;
            float v = thing.h() / 2.0F;
            Vector3f middle = put.at(made.middle());
            Vector3f x = put.at(made.at(u, 0.0F, 0.0F)).sub(put.at(made.at(-u, 0.0F, 0.0F))).div(2.0F * u);
            Vector3f y = put.at(made.at(0.0F, v, 0.0F)).sub(put.at(made.at(0.0F, -v, 0.0F))).div(2.0F * v);
            Vector3f out = put.at(made.at(0.0F, 0.0F, 1.0F)).sub(middle);
            plates.add(new Plate(middle, x, y, out));
            List<Vector3f> ribbon = new ArrayList<>();
            if (thing.kind() == Thing.Kind.STRIP) {
                // (It bends just where what's under it does, or that'd come up through it.)
                float to = thing.x() + thing.w();
                for (float next = thing.x(), at = next; at <= to; at = next) {
                    next = at >= to ? to + 1.0F : design.wrap == DashDesign.Wrap.STRAIGHT || at + 6.0F >= to - 3.0F ? to : at + 6.0F;
                    ribbon.add(put.at(face.at(at, thing.y(), design.lift(i) + 0.09F)));
                    ribbon.add(put.at(face.at(at, thing.y() + thing.h(), design.lift(i) + 0.09F)));
                }
            }
            ribbons.add(List.copyOf(ribbon));
        }
        this.plates = List.copyOf(plates);
        this.ribbons = List.copyOf(ribbons);
    }

    /** {@code design} by itself, in the pixels of its own model, for the size of car called {@code model}. */
    public static DashMount alone(DashDesign design, String model) {
        return new DashMount(design, new DashFace(design, model), Vector3f::new);
    }

    /** The one in {@code layout}, or null if there's none, or it's not one of somebody's own. */
    @Nullable
    public static DashMount of(Layout layout) {
        if (DashDesign.on(layout.build) == null) {
            return null;
        }
        List<Layout.Source> sources = layout.sources(PartSlot.DASHBOARD);
        for (Layout.Source source : sources) {
            Layout.Piece piece = source.piece();
            if (piece.fitted == null || !(piece.fitted.part().design() instanceof DashDesign design)) {
                continue;
            }
            DashFace face = new DashFace(design, piece.mesh.model);
            if (sources.size() > 1 && !layout.kept(source, 0.0F, face.base, DashFace.FRONT)) {
                continue; // (it's on the half that was thrown away)
            }
            return new DashMount(design, face, at -> {
                float[] bent = piece.fitted(at.x, at.y, at.z);
                return new Vector3f(layout.point(source, bent[0], bent[1], bent[2]));
            });
        }
        return null;
    }

    /** Which thing a hand would be on that reached from {@code from} along {@code way}, of those there's something to do with; or {@link #NONE}. */
    public int hit(Vector3f from, Vector3f way) {
        int best = NONE;
        float nearest = 1.0F;
        for (int i = 0; i < plates.size(); i++) {
            Thing thing = design.things.get(i);
            if (!isForHands(thing)) {
                continue;
            }
            float[] at = where(plates.get(i), from, way, 0.3F);
            if (at == null) {
                continue;
            }
            // (There's a bit to spare round what's small.)
            float u = Math.max(0.0F, Math.abs(at[0]) - Math.max(0.0F, thing.w() / 2.0F - 4.0F)) / Math.min(5.5F, thing.w() / 2.0F + 1.2F);
            float v = Math.max(0.0F, Math.abs(at[1]) - Math.max(0.0F, thing.h() / 2.0F - 4.0F)) / Math.min(5.5F, thing.h() / 2.0F + 1.2F);
            float off = Math.max(u, v);
            if (off < nearest) {
                nearest = off;
                best = i;
            }
        }
        return best;
    }

    /** Whether there's anything to be done with it. */
    public static boolean isForHands(Thing thing) {
        return thing.kind() == Thing.Kind.SWITCH || thing.kind() == Thing.Kind.VENT || thing.kind() == Thing.Kind.GLOVEBOX;
    }

    /** Where a line goes through {@code plate}, {@code out} off it: points right of its middle, and up; or null if it doesn't, near enough to reach. */
    @Nullable
    public static float[] where(Plate plate, Vector3f from, Vector3f way, float out) {
        Vector3f normal = new Vector3f(plate.x()).cross(plate.y());
        float into = way.dot(normal);
        if (Math.abs(into) < 1.0E-7F) {
            return null;
        }
        Vector3f middle = plate.at(0.0F, 0.0F, out);
        float far = new Vector3f(middle).sub(from).dot(normal) / into;
        if (far <= 0.0F || far > 60.0F) {
            return null;
        }
        Vector3f on = new Vector3f(way).mul(far).add(from).sub(middle);
        return new float[] {on.dot(plate.x()) / plate.x().lengthSquared(), on.dot(plate.y()) / plate.y().lengthSquared()};
    }
}
