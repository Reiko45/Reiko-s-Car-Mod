package com.reiko.cars.headers;

import com.reiko.cars.headers.HeaderPlan.Point;
import com.reiko.cars.headers.HeaderRoute.Pipe;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import org.jetbrains.annotations.Nullable;

/**
 * Finds a way for the pipes of a set of headers to be all of one length, without running into anything: by nudging where they go by, a little at a time, and
 * keeping whatever's better. The same plan always comes out the same.
 */
public final class HeaderFit {
    /** How many nudges each pipe gets. */
    private static final int TRIES = 900;
    /** How much more than touching pipes are kept apart, in pixels. */
    private static final float CLEAR = 0.1F;

    private final HeaderPlan plan;
    private final HeaderRoute route;
    private final float target;
    private final float[] more;
    private final float stays;
    private final float[][][] at;
    private final float[][][] first;
    private final float[][][] spots;
    private final float[] own;
    private final float[][] meets;

    private HeaderFit(HeaderPlan plan, float inches, @Nullable float[] more, float stays) {
        this.plan = plan;
        this.route = HeaderRoute.of(plan);
        this.target = inches;
        this.more = more == null ? new float[plan.layout().pipes] : more;
        this.stays = stays;
        int n = plan.layout().pipes;
        at = new float[n][HeaderPlan.EACH][];
        first = new float[n][HeaderPlan.EACH][];
        spots = new float[n][][];
        own = new float[n];
        meets = new float[n][n];
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < HeaderPlan.EACH; k++) {
                at[i][k] = plan.point(i, k).place();
                first[i][k] = at[i][k].clone();
            }
            Pipe pipe = route.pipe(i, at[i][0], at[i][1]);
            spots[i] = HeaderRoute.spots(pipe);
            own[i] = worth(i, pipe, spots[i], at[i]);
        }
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < i; j++) {
                meets[i][j] = meets[j][i] = near(spots[i], spots[j]);
            }
        }
    }

    /** {@code plan} with its pipes as near {@code inches} long as they'll go, each of them. */
    public static HeaderPlan fit(HeaderPlan plan, float inches) {
        return fit(plan, inches, null);
    }

    /** The same, with each pipe as much longer than that as {@code more} says, if it says anything. */
    public static HeaderPlan fit(HeaderPlan plan, float inches, @Nullable float[] more) {
        HeaderPlan best = null;
        float least = Float.MAX_VALUE;
        HeaderPlan from = plan;
        for (int go = 0; go < 6; go++) {
            HeaderFit fit = new HeaderFit(from, inches, more, go == 0 ? 0.012F : 0.002F);
            HeaderPlan out = fit.settle(go);
            HeaderRoute route = HeaderRoute.of(out);
            float off = Math.abs(route.length() - inches) + (more == null ? route.spread() * 1.5F : 0.0F) + (route.isSound() ? 0.0F : 1000.0F);
            if (off < least) {
                least = off;
                best = out;
            }
            if (off < 1.2F) {
                break;
            }
            from = go % 2 == 1 && !HeaderRoute.of(best).isSound() ? spread(plan) : best;
        }
        return best;
    }

    /** {@code plan} evened out, at about the length its pipes are already. */
    public static HeaderPlan even(HeaderPlan plan) {
        return fit(plan, HeaderRoute.of(plan).length());
    }

    /** Somewhere to start from, that isn't in anything's way: out from each port and down, side by side. */
    public static HeaderPlan spread(HeaderPlan plan) {
        Flank flank = Flank.of(plan.layout());
        float[] out = flank.outlet(plan.turbo());
        List<Point> points = new ArrayList<>();
        int n = plan.layout().pipes;
        for (int i = 0; i < n; i++) {
            float back = n == 1 ? 0.0F : (float) i / (n - 1);
            float x = flank.portX + Math.max(1.2F, 2.6F - back * 1.0F) * Math.max(0.35F, flank.outX);
            points.add(Point.at(Math.min(x, Flank.WIDEST - 0.6F), flank.portY - 0.9F - (1.0F - back) * 1.0F, flank.ports[i] + (plan.turbo() ? 0.0F : 0.4F)));
            points.add(plan.turbo() ? Point.at(out[0] - 0.4F + 0.5F * back, -0.3F + 0.4F * back, out[2] + (back - 0.5F) * 2.6F)
                    : Point.at(Math.min(Flank.WIDEST - 0.6F, out[0] + 0.7F - 0.9F * back), out[1] - 0.5F + back * 1.4F, Math.max(flank.ports[i] + 0.8F, out[2] - plan.joint() - 2.4F)));
        }
        return plan.withPoints(points);
    }

    private HeaderPlan settle(int seed) {
        int n = at.length;
        SplittableRandom random = new SplittableRandom(plan.points().hashCode() * 31L + Math.round(target * 4.0F) + seed * 7919L + plan.tube() * 101L);
        float reach = 1.6F;
        for (int go = 0; go < TRIES; go++) {
            float how = reach * (float) Math.pow(0.04, (double) go / TRIES);
            float heat = 0.6F * (1.0F - (float) go / TRIES) * (1.0F - (float) go / TRIES);
            for (int i = 0; i < n; i++) {
                float[][] to = new float[HeaderPlan.EACH][];
                int which = random.nextInt(HeaderPlan.EACH + 1);
                for (int k = 0; k < HeaderPlan.EACH; k++) {
                    to[k] = at[i][k].clone();
                    if (which == k || which == HeaderPlan.EACH) {
                        for (int axis = 0; axis < 3; axis++) {
                            to[k][axis] += (float) (random.nextDouble() + random.nextDouble() - 1.0) * how;
                        }
                        // (On the grid it's drawn on, so that what's found is what's kept.)
                        to[k] = Point.at(to[k][0], to[k][1], to[k][2]).place();
                    }
                }
                Pipe pipe = route.pipe(i, to[0], to[1]);
                float[][] on = HeaderRoute.spots(pipe);
                float worth = worth(i, pipe, on, to);
                float was = own[i];
                float is = worth;
                float[] near = new float[n];
                for (int j = 0; j < n; j++) {
                    if (j != i) {
                        near[j] = near(on, spots[j]);
                        was += meets[i][j];
                        is += near[j];
                    }
                }
                if (is < was || heat > 0.01F && random.nextDouble() < Math.exp((was - is) / heat)) {
                    at[i] = to;
                    spots[i] = on;
                    own[i] = worth;
                    for (int j = 0; j < n; j++) {
                        meets[i][j] = meets[j][i] = near[j];
                    }
                }
            }
        }
        List<Point> points = new ArrayList<>();
        for (float[][] pipe : at) {
            for (float[] point : pipe) {
                points.add(Point.at(point[0], point[1], point[2]));
            }
        }
        return plan.withPoints(points);
    }

    /** What's wrong with one pipe by itself: how far off the length is, how it's bent, what it's in the way of, and how far it's gone from where it was. */
    private float worth(int i, Pipe pipe, float[][] spots, float[][] to) {
        float off = pipe.length() - target - more[i];
        float out = off * off * 0.6F + Math.abs(off) * 0.4F + pipe.bend() * 0.004F;
        out += 40.0F * Math.max(0.0F, 1.05F - pipe.tightest());
        float r = plan.radius();
        for (int k = 3; k < spots.length; k++) {
            float[] p = spots[k];
            out += 14.0F * Math.max(0.0F, r + CLEAR - route.flank.away(p[0], p[1], p[2]));
            out += 14.0F * (Math.max(0.0F, Flank.LOWEST - p[1]) + Math.max(0.0F, p[1] - route.flank.highest() + 0.1F) + Math.max(0.0F, p[0] - Flank.WIDEST + 0.05F) + Math.max(0.0F, route.flank.foremost() - p[2]));
        }
        int skip = 2 + (int) Math.ceil(2.0F * r * 2.4F / 0.34F);
        for (int a = 0; a < spots.length; a++) {
            for (int b = a + skip; b < spots.length; b++) {
                out += 6.0F * apart(spots[a], spots[b], 2.0F * r + CLEAR);
            }
        }
        for (int k = 0; k < to.length; k++) {
            float[] gone = HeaderRoute.minus(to[k], first[i][k]);
            out += stays * HeaderRoute.dot(gone, gone);
        }
        return out;
    }

    /** How much two pipes are in each other's way. */
    private float near(float[][] a, float[][] b) {
        float out = 0.0F;
        float need = 2.0F * plan.radius() + CLEAR;
        // (Where they come together at the end they're meant to touch.)
        for (int i = 0; i < a.length - 3; i++) {
            for (int j = 0; j < b.length - 3; j++) {
                out += 6.0F * apart(a[i], b[j], need);
            }
        }
        return out;
    }

    private static float apart(float[] a, float[] b, float need) {
        float x = a[0] - b[0];
        float y = a[1] - b[1];
        float z = a[2] - b[2];
        float far = x * x + y * y + z * z;
        return far >= need * need ? 0.0F : need - (float) Math.sqrt(far);
    }
}
