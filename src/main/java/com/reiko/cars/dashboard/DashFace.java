package com.reiko.cars.dashboard;

import com.reiko.cars.custom.PartMesh;
import org.joml.Vector3f;

/**
 * Where the points of a design's board are on the dashboard it's of, on one size of car: from door to door, up from under the windshield, and out toward whoever's
 * sitting there. It's about the same zero as the dashboards that come ready made (tools/models/custom_inside.py), and fits where they do. In the model's pixels.
 */
public final class DashFace {
    /** How tall those are, and where their fronts and backs are. */
    static final float TALL = 4.6F;
    static final float FRONT = 4.2F;
    static final float BACK = 0.9F;
    /** How thick a panel is, and how far off its face everything is, so that it doesn't show through. */
    static final float PANEL = 0.12F;
    static final float OFF = 0.03F;
    /** The place on the board that stays where it is, however far back the face leans. */
    private static final float PIVOT = 32.0F;

    public final DashDesign design;
    /** Half of how wide it is, how high the top of an ordinary one is, and how big a point is across it and down it. */
    public final float half;
    public final float base;
    public final float across;
    public final float down;

    /** That of {@code design} on the size of car {@code model}: see {@link com.reiko.cars.custom.FrameKind}. */
    public DashFace(DashDesign design, String model) {
        this.design = design;
        PartMesh usual = PartMesh.of("dash_basic", model);
        half = usual.max[0];
        base = usual.min[1] + TALL;
        across = half * 2.0F / DashDesign.WIDE;
        down = Math.clamp(across, 0.095F, 0.15F);
    }

    /** How far back the face is, {@code x} across the board and {@code y} down it. */
    float z(float x, float y) {
        float u = x / DashDesign.WIDE * 2.0F - 1.0F;
        float round = switch (design.wrap) {
            case STRAIGHT -> 0.0F;
            case CURVED -> 1.3F * u * u;
            // Nearer and nearer the further it is from the driver, and then away again before the passenger.
            case COCKPIT -> 1.25F * smooth((x - 72.0F) / 50.0F) * (1.0F - smooth((x - 124.0F) / 16.0F));
        };
        return FRONT + round - (PIVOT - y) * down * design.lean.back;
    }

    static float smooth(float t) {
        t = Math.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    public float modelX(float x) {
        return (x / DashDesign.WIDE * 2.0F - 1.0F) * half;
    }

    public float modelY(float y) {
        return base + (DashDesign.BASE - y) * down;
    }

    /** A point {@code out} from the face. */
    public Vector3f at(float x, float y, float out) {
        float back = design.lean.back;
        float long_ = (float) Math.sqrt(1.0F + back * back);
        return new Vector3f(modelX(x), modelY(y) + out * back / long_, z(x, y) + out / long_);
    }

    /** How much higher its top is than an ordinary one's, {@code x} pixels right of the car's middle, and how much lower its bottom. */
    public float over(float x) {
        return modelY(design.topAt(board(x))) - base;
    }

    public float under(float x) {
        return base - TALL - modelY(design.bottomAt(board(x)));
    }

    /** How much nearer its face is than an ordinary one's there, if it is: just under its top, or a hand's breadth down. */
    public float out(float x) {
        float at = board(x);
        float top = design.topAt(at);
        return Math.max(0.0F, Math.max(z(at, top + 3.0F), z(at, top + 24.0F)) - FRONT);
    }

    private float board(float x) {
        return (x / half + 1.0F) / 2.0F * DashDesign.WIDE;
    }

    /**
     * What one thing's drawn on: flat, however the face goes under it. A place on it is so many points right of its middle, so many up, and so many pixels out.
     *
     * @param x one point across, {@code y} one point up, and {@code out} one pixel out
     */
    public record Plate(Vector3f middle, Vector3f x, Vector3f y, Vector3f out) {
        public Vector3f at(float u, float v, float w) {
            return new Vector3f(middle).add(x.x * u + y.x * v + out.x * w, x.y * u + y.y * v + out.y * w, x.z * u + y.z * v + out.z * w);
        }
    }

    /** Thing {@code i}'s. */
    public Plate plate(int i) {
        return plate(design.things.get(i), design.lift(i));
    }

    Plate plate(Thing thing, float lift) {
        float midX = thing.midX();
        float midY = thing.midY();
        Vector3f left = at(thing.x(), midY, 0.0F);
        Vector3f right = at(thing.x() + thing.w(), midY, 0.0F);
        Vector3f middle = new Vector3f(left).add(right).mul(0.5F);
        // As far out as it takes for none of the face to come through it.
        float proud = 0.0F;
        for (int i = 1; i < 6; i++) {
            float t = i / 6.0F;
            proud = Math.max(proud, z(thing.x() + thing.w() * t, midY) - (left.z + (right.z - left.z) * t));
        }
        Vector3f x = new Vector3f(right).sub(left).div(thing.w());
        Vector3f y = at(midX, midY - 1.0F, 0.0F).sub(at(midX, midY, 0.0F));
        Vector3f out = new Vector3f(x).cross(y).normalize();
        if (thing.isSquare() || thing.kind() == Thing.Kind.HALF) { // (what's round is, on every car)
            float least = Math.min(x.length(), y.length());
            x.normalize(least);
            y.normalize(least);
        }
        middle.add(new Vector3f(out).mul(proud + lift + OFF));
        return new Plate(middle, x, y, out);
    }
}
