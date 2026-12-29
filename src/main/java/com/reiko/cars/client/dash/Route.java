package com.reiko.cars.client.dash;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import org.jetbrains.annotations.Nullable;

/**
 * The way from one place to another, along the roads there are on the map, and over open country where there aren't any: the points it goes
 * through, in blocks, and how far along each one is.
 */
public final class Route {
    /** How far there and back it'll look for the way, in blocks; any farther, and it's straight there. */
    static final int FARTHEST = 3600;
    /** How far out of the way it'll go, in blocks to each side. */
    private static final int MARGIN = 220;
    /** What it costs to go a block over each: nobody knows, land, water, and a road. */
    private static final float[] COSTS = {4.2F, 4.6F, 34.0F, 1.0F};
    private static final int CELL = MapTiles.CELL;
    /** How far round a bend has to go to be worth a word, in degrees. */
    private static final float A_TURN = 32.0F;

    /** A turn on the way: how far along it is, and how far round it goes, right being more than 0. */
    public record Turn(float along, float degrees) {
    }

    private final float[] xs;
    private final float[] zs;
    private final float[] along;
    private final List<Turn> turns;
    /** How much of it's on roads, 0 to 1. */
    private final float roads;

    private Route(List<float[]> points, float roads) {
        xs = new float[points.size()];
        zs = new float[points.size()];
        along = new float[points.size()];
        for (int i = 0; i < points.size(); i++) {
            xs[i] = points.get(i)[0];
            zs[i] = points.get(i)[1];
            along[i] = i == 0 ? 0.0F : along[i - 1] + Mth.sqrt(Mth.square(xs[i] - xs[i - 1]) + Mth.square(zs[i] - zs[i - 1]));
        }
        this.roads = roads;
        turns = turns();
    }

    public int size() {
        return xs.length;
    }

    public float x(int i) {
        return xs[i];
    }

    public float z(int i) {
        return zs[i];
    }

    public float length() {
        return along[along.length - 1];
    }

    public float roads() {
        return roads;
    }

    public List<Turn> bends() {
        return turns;
    }

    /** Where the nearest point on it to {@code x, z} is: how far along, and how far off it that is. */
    public float[] nearest(double x, double z) {
        float best = Float.MAX_VALUE;
        float at = 0.0F;
        for (int i = 1; i < xs.length; i++) {
            float dx = xs[i] - xs[i - 1];
            float dz = zs[i] - zs[i - 1];
            float long2 = dx * dx + dz * dz;
            float t = long2 < 1.0E-4F ? 0.0F : Mth.clamp((float) ((x - xs[i - 1]) * dx + (z - zs[i - 1]) * dz) / long2, 0.0F, 1.0F);
            float off = (float) (Mth.square(x - xs[i - 1] - dx * t) + Mth.square(z - zs[i - 1] - dz * t));
            if (off < best) {
                best = off;
                at = along[i - 1] + (along[i] - along[i - 1]) * t;
            }
        }
        return new float[] {at, Mth.sqrt(best)};
    }

    /** Which way it goes at {@code at} along it, over the next few blocks: x and z. */
    public float[] way(float at) {
        float[] from = point(at);
        float[] to = point(Math.min(length(), at + 10.0F));
        return new float[] {to[0] - from[0], to[1] - from[1]};
    }

    private float[] point(float at) {
        int i = 1;
        while (i < along.length - 1 && along[i] < at) {
            i++;
        }
        float span = along[i] - along[i - 1];
        float t = span < 1.0E-4F ? 0.0F : Mth.clamp((at - along[i - 1]) / span, 0.0F, 1.0F);
        return new float[] {Mth.lerp(t, xs[i - 1], xs[i]), Mth.lerp(t, zs[i - 1], zs[i])};
    }

    /** The next turn after {@code at} along it, or null if there's nothing but straight ahead. */
    @Nullable
    public Turn next(float at) {
        for (Turn turn : turns) {
            if (turn.along > at + 3.0F) {
                return turn;
            }
        }
        return null;
    }

    private List<Turn> turns() {
        List<Turn> out = new ArrayList<>();
        float round = 0.0F;
        float from = 0.0F;
        for (int i = 1; i < xs.length - 1; i++) {
            float in = (float) Mth.atan2(xs[i] - xs[i - 1], -(zs[i] - zs[i - 1])) * Mth.RAD_TO_DEG;
            float to = (float) Mth.atan2(xs[i + 1] - xs[i], -(zs[i + 1] - zs[i])) * Mth.RAD_TO_DEG;
            float bend = Mth.wrapDegrees(to - in);
            if (round != 0.0F && (along[i] - from > 22.0F || Math.signum(bend) != Math.signum(round))) { // (that bend's over)
                if (Math.abs(round) >= A_TURN) {
                    out.add(new Turn(from, round));
                }
                round = 0.0F;
            }
            if (round == 0.0F) {
                from = along[i];
            }
            round += bend;
        }
        if (Math.abs(round) >= A_TURN) {
            out.add(new Turn(from, round));
        }
        return out;
    }

    // ---- finding it ----

    /** What's there, a cell to {@link MapTiles#CELL} blocks. */
    interface Ground {
        byte at(int cx, int cz);
    }

    /** What's in {@code tiles}, and in the files for the rest. For one thread. */
    static Ground ground(MapTiles map, Map<Long, byte[]> tiles) {
        Map<Long, byte[]> read = new HashMap<>(tiles);
        byte[] nothing = new byte[0];
        return (cx, cz) -> {
            int tx = Math.floorDiv(cx, MapTiles.CELLS);
            int tz = Math.floorDiv(cz, MapTiles.CELLS);
            byte[] cells = read.computeIfAbsent(ChunkPos.asLong(tx, tz), key -> {
                byte[] kept = map.readCells(tx, tz);
                return kept == null ? nothing : kept;
            });
            return cells.length == 0 ? MapTiles.UNKNOWN : cells[Math.floorMod(cz, MapTiles.CELLS) * MapTiles.CELLS + Math.floorMod(cx, MapTiles.CELLS)];
        };
    }

    /** The cheapest way there; null if it's too far to work out. */
    @Nullable
    public static Route find(Ground ground, double fromX, double fromZ, double toX, double toZ) {
        if (Math.abs(toX - fromX) > FARTHEST || Math.abs(toZ - fromZ) > FARTHEST) {
            return null;
        }
        int left = Mth.floor((Math.min(fromX, toX) - MARGIN) / CELL);
        int top = Mth.floor((Math.min(fromZ, toZ) - MARGIN) / CELL);
        int wide = Mth.floor((Math.max(fromX, toX) + MARGIN) / CELL) - left + 1;
        int high = Mth.floor((Math.max(fromZ, toZ) + MARGIN) / CELL) - top + 1;
        int start = (Mth.floor(fromZ / CELL) - top) * wide + Mth.floor(fromX / CELL) - left;
        int end = (Mth.floor(toZ / CELL) - top) * wide + Mth.floor(toX / CELL) - left;
        float[] cost = new float[wide * high];
        int[] before = new int[wide * high];
        byte[] kinds = new byte[wide * high];
        Arrays.fill(cost, Float.MAX_VALUE);
        Arrays.fill(kinds, (byte) -1);
        Arrays.fill(before, -1);
        record Step(int cell, float cost, float guess) {
        }
        PriorityQueue<Step> open = new PriorityQueue<>((a, b) -> Float.compare(a.guess, b.guess));
        cost[start] = 0.0F;
        open.add(new Step(start, 0.0F, 0.0F));
        int endX = end % wide;
        int endZ = end / wide;
        while (!open.isEmpty()) {
            Step step = open.poll();
            if (step.cell == end) {
                break;
            }
            if (step.cost > cost[step.cell]) {
                continue;
            }
            int x = step.cell % wide;
            int z = step.cell / wide;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    int nx = x + dx;
                    int nz = z + dz;
                    if (dx == 0 && dz == 0 || nx < 0 || nz < 0 || nx >= wide || nz >= high) {
                        continue;
                    }
                    int to = nz * wide + nx;
                    if (kinds[to] < 0) {
                        kinds[to] = ground.at(left + nx, top + nz);
                    }
                    float fresh = step.cost + COSTS[kinds[to]] * (dx != 0 && dz != 0 ? 1.4142F : 1.0F);
                    if (fresh < cost[to]) {
                        cost[to] = fresh;
                        before[to] = step.cell;
                        float ax = Math.abs(nx - endX);
                        float az = Math.abs(nz - endZ);
                        open.add(new Step(to, fresh, fresh + Math.max(ax, az) + 0.4142F * Math.min(ax, az)));
                    }
                }
            }
        }
        if (cost[end] == Float.MAX_VALUE) {
            return null;
        }
        List<float[]> points = new ArrayList<>();
        int road = 0;
        for (int at = end; at >= 0; at = before[at]) {
            road += kinds[at] == MapTiles.ROAD ? 1 : 0;
            points.addFirst(new float[] {(left + at % wide + 0.5F) * CELL, (top + at / wide + 0.5F) * CELL});
        }
        float share = road / (float) points.size();
        points.set(0, new float[] {(float) fromX, (float) fromZ});
        if (points.size() == 1) {
            points.add(new float[] {(float) toX, (float) toZ});
        } else {
            points.set(points.size() - 1, new float[] {(float) toX, (float) toZ});
        }
        return new Route(straighten(points, 3.4F), share);
    }

    /** Leaves out every point that's within {@code slack} blocks of the line without it. */
    private static List<float[]> straighten(List<float[]> points, float slack) {
        boolean[] keep = new boolean[points.size()];
        keep[0] = keep[points.size() - 1] = true;
        java.util.ArrayDeque<int[]> spans = new java.util.ArrayDeque<>();
        spans.push(new int[] {0, points.size() - 1});
        while (!spans.isEmpty()) {
            int[] span = spans.pop();
            float[] a = points.get(span[0]);
            float[] b = points.get(span[1]);
            float dx = b[0] - a[0];
            float dz = b[1] - a[1];
            float length = Mth.sqrt(dx * dx + dz * dz);
            float worst = slack;
            int at = -1;
            for (int i = span[0] + 1; i < span[1]; i++) {
                float[] p = points.get(i);
                float off = length < 0.01F ? Mth.sqrt(Mth.square(p[0] - a[0]) + Mth.square(p[1] - a[1])) : Math.abs((p[0] - a[0]) * dz - (p[1] - a[1]) * dx) / length;
                if (off > worst) {
                    worst = off;
                    at = i;
                }
            }
            if (at >= 0) {
                keep[at] = true;
                spans.push(new int[] {span[0], at});
                spans.push(new int[] {at, span[1]});
            }
        }
        List<float[]> out = new ArrayList<>();
        for (int i = 0; i < points.size(); i++) {
            if (keep[i]) {
                out.add(points.get(i));
            }
        }
        return out;
    }
}
