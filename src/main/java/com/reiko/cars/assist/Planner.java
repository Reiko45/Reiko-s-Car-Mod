package com.reiko.cars.assist;

import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongHeapPriorityQueue;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Finds a way for a car to get somewhere by itself: near somebody, or exactly into a space. First it works out how far it is to there from
 * everywhere round about, block by block, as if the car could go any way it liked; and then, going by that, a way that something as long and
 * as wide as it is, that steers as it does, can really take. It's a good deal to work out, so it's done a bit at a time: see {@link #work}.
 */
public final class Planner {
    /** Where it's to be, exactly. */
    public record Pose(double x, double z, double angle, float y) {
    }

    /** What it costs to go backwards rather than forwards, to stop and change, and to turn the wheel. */
    private static final double BACKWARDS = 1.5;
    private static final double CHANGE = 4.0;
    private static final double TURNING = 0.08;
    private static final double SWERVING = 0.12;
    private static final int[][] AROUND = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
    private static final float FAR = 1.0E6F;

    private final Room room;
    private final Room tight;
    private final Ground ground;
    private final Room.Body body;
    private final Pose start;
    private final List<Pose> goals;
    @Nullable
    private final Vec3 near;
    private final double close;
    /** How many blocks round about it'll look at, and how many turns of the wheel it'll try. */
    private final int mostCells;
    private final int mostNodes;

    // How far it is from everywhere: for each block looked at, what it costs to get from it to where it's going, and how high it is.
    private final Long2IntOpenHashMap cells = new Long2IntOpenHashMap();
    private final FloatArrayList costs = new FloatArrayList();
    private final FloatArrayList floors = new FloatArrayList();
    private final FloatArrayList stopping = new FloatArrayList();
    private final IntArrayList cellX = new IntArrayList();
    private final IntArrayList cellZ = new IntArrayList();
    private final LongHeapPriorityQueue open = new LongHeapPriorityQueue();
    private float reached = Float.NaN;
    private boolean mapped;

    // The ways tried.
    private final Long2IntOpenHashMap bins = new Long2IntOpenHashMap();
    private final List<Node> nodes = new ArrayList<>();
    private final LongHeapPriorityQueue ahead = new LongHeapPriorityQueue();
    private double best = Double.MAX_VALUE;
    private int bestNode = -1;
    @Nullable
    private List<Curves.Piece> bestShot;

    // What came of it, while it's being straightened out.
    @Nullable
    private List<Route.Point> rough;
    private int pass;
    private int from;

    private boolean done;
    @Nullable
    private Route route;

    private static final class Node {
        double x;
        double z;
        double angle;
        float y;
        double cost;
        int from;
        int gear;
        double steer;
        double length;
    }

    /** How far above and below whoever's called it there might be ground for it. */
    private static final int[] LEVELS = {0, 1, -1, 2, -2, 3, -3, 4, -4, -5, -6, -7, -8, -9, -10, -11, -12};

    private Planner(Room room, Pose start, List<Pose> goals, @Nullable Vec3 near, double close, int mostCells, int mostNodes) {
        this.room = room;
        this.tight = room.tight();
        this.ground = room.ground;
        this.body = room.body;
        this.start = start;
        this.goals = goals;
        this.near = near;
        this.close = close;
        this.mostCells = mostCells;
        this.mostNodes = mostNodes;
        cells.defaultReturnValue(-1);
        bins.defaultReturnValue(-1);
    }

    /** A way from {@code start} into whichever of {@code goals} is easiest. */
    public static Planner into(Room room, Pose start, List<Pose> goals, int mostCells) {
        Planner planner = new Planner(room, start, goals, null, 0.0, mostCells, 14000);
        for (Pose goal : goals) {
            planner.seed(Mth.floor(goal.x), Mth.floor(goal.z), goal.y, 0.0F);
        }
        return planner;
    }

    /** A way from {@code start} to within about {@code close} blocks of {@code who}, or as near as there is. */
    public static Planner near(Room room, Pose start, Vec3 who, double close, int mostCells) {
        Planner planner = new Planner(room, start, List.of(), who, close, mostCells, 26000);
        int reach = 18;
        int cx = Mth.floor(who.x);
        int cz = Mth.floor(who.z);
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double away = Math.hypot(cx + dx + 0.5 - who.x, cz + dz + 0.5 - who.z);
                if (away > reach || away < room.body.half() + 1.0) {
                    continue;
                }
                // It might be up a bank from them, or down one; or they're calling it from an upstairs window.
                for (int up : LEVELS) {
                    float floor = room.ground.floor(cx + dx, cz + dz, (float) who.y + up);
                    if (!Float.isNaN(floor)) {
                        planner.seed(cx + dx, cz + dz, floor, (float) (10.0 * Math.max(0.0, away - close) + 2.0 * Math.max(0.0, close * 0.75 - away) + 1.5 * Math.abs(floor - who.y)));
                        break;
                    }
                }
            }
        }
        return planner;
    }

    /** To try again with next to no room to spare, when there was no other way; null if that's what this was. */
    @Nullable
    public Planner tighter() {
        return room == tight ? null : goals.isEmpty() ? near(tight, start, near, close, mostCells) : into(tight, start, goals, mostCells);
    }

    public boolean isDone() {
        return done;
    }

    /** The way it found; null if it found none, or hasn't yet. */
    @Nullable
    public Route route() {
        return route;
    }

    // ---- how far it is from everywhere ----

    private static long key(int x, int z) {
        return (long) x << 32 | z & 0xFFFFFFFFL;
    }

    private static long queued(double cost, int index) {
        return (long) Float.floatToIntBits((float) Math.max(0.0, cost)) << 32 | index & 0xFFFFFFFFL;
    }

    private void seed(int x, int z, float y, float cost) {
        float floor = passable(x, z, y);
        if (goals.isEmpty() && Float.isNaN(floor)) {
            return;
        }
        put(x, z, Float.isNaN(floor) ? y : floor, cost, goals.isEmpty() ? cost : FAR);
    }

    private void put(int x, int z, float y, float cost, float stops) {
        long key = key(x, z);
        int at = cells.get(key);
        if (at < 0) {
            at = costs.size();
            cells.put(key, at);
            costs.add(cost);
            floors.add(y);
            stopping.add(stops);
            cellX.add(x);
            cellZ.add(z);
        } else if (cost < costs.getFloat(at)) {
            costs.set(at, cost);
            floors.set(at, y);
        } else {
            return;
        }
        open.enqueue(queued(cost, at));
    }

    /** How high the ground is for its middle to be at {@code x}, {@code z}, coming from {@code y}; NaN if there isn't the room. */
    private float passable(int x, int z, float y) {
        float floor = ground.floor(x, z, y);
        if (Float.isNaN(floor)) {
            return Float.NaN;
        }
        double wide = body.half() - 0.35;
        for (double dx = -wide; dx <= wide + 0.01; dx += Math.max(0.5, wide)) {
            for (double dz = -wide; dz <= wide + 0.01; dz += Math.max(0.5, wide)) {
                if (Float.isNaN(ground.floor(x + 0.5 + dx, z + 0.5 + dz, floor))) {
                    return Float.NaN;
                }
            }
        }
        for (Room.Box box : room.boxes) {
            double px = x + 0.5 - box.x();
            double pz = z + 0.5 - box.z();
            double along = Math.abs(pz * Math.cos(box.angle()) + px * Math.sin(box.angle()));
            double across = Math.abs(px * Math.cos(box.angle()) - pz * Math.sin(box.angle()));
            if (along < box.halfLength() + body.half() - 0.3 && across < box.halfWidth() + body.half() - 0.3) {
                return Float.NaN;
            }
        }
        return floor;
    }

    private int map(int budget) {
        while (budget > 0) {
            if (open.isEmpty() || cells.size() > mostCells) {
                mapped = true;
                break;
            }
            long next = open.dequeueLong();
            int at = (int) next;
            float cost = Float.intBitsToFloat((int) (next >>> 32));
            if (cost > costs.getFloat(at)) {
                continue;
            }
            if (!Float.isNaN(reached) && cost > reached + 14.0F) {
                mapped = true;
                break;
            }
            budget--;
            int x = cellX.getInt(at);
            int z = cellZ.getInt(at);
            float y = floors.getFloat(at);
            if (Float.isNaN(reached) && Math.abs(x + 0.5 - start.x) < 1.1 && Math.abs(z + 0.5 - start.z) < 1.1 && Math.abs(y - start.y) < 1.6) {
                reached = cost;
            }
            for (int i = 0; i < AROUND.length; i++) {
                int nx = x + AROUND[i][0];
                int nz = z + AROUND[i][1];
                int known = cells.get(key(nx, nz));
                if (known >= 0 && costs.getFloat(known) <= cost + 0.9F) {
                    continue;
                }
                float floor = passable(nx, nz, y);
                if (Float.isNaN(floor) || i >= 4 && (Float.isNaN(ground.floor(nx, z, y)) || Float.isNaN(ground.floor(x, nz, y)))) {
                    continue;
                }
                float step = ground.cost(nx, nz, floor) * (i < 4 ? 1.0F : 1.4142F) + Math.abs(floor - y) * 0.8F + squeeze(nx, nz, floor);
                put(nx, nz, floor, cost + step, FAR);
            }
        }
        if (mapped && Float.isNaN(reached)) {
            done = true; // there's no way there at all
        }
        return budget;
    }

    /** What it's worth to keep a bit away from walls, where there's room to. */
    private float squeeze(int x, int z, float y) {
        int out = Mth.ceil(body.half());
        float cost = 0.0F;
        for (int i = 0; i < 4; i++) {
            if (Float.isNaN(ground.floor(x + AROUND[i][0] * out, z + AROUND[i][1] * out, y))) {
                cost += 0.5F;
            }
        }
        return cost;
    }

    /** What it costs to get there from {@code x}, {@code z}, going by the map. */
    private float left(double x, double z) {
        int at = cells.get(key(Mth.floor(x), Mth.floor(z)));
        if (at >= 0) {
            return costs.getFloat(at);
        }
        // Up against something, where its middle wouldn't fit going any which way: as next door, and a bit.
        float least = FAR;
        for (int i = 0; i < AROUND.length; i++) {
            int next = cells.get(key(Mth.floor(x) + AROUND[i][0], Mth.floor(z) + AROUND[i][1]));
            if (next >= 0) {
                least = Math.min(least, costs.getFloat(next) + 1.5F);
            }
        }
        return least;
    }

    // ---- the ways there are ----

    /** Does some of the working out: {@code budget} is how much, and it stops sooner if it's taken {@code millis}. True once it's done, one way or the other. */
    public boolean work(int budget, double millis) {
        long until = System.nanoTime() + (long) (millis * 1.0E6);
        while (budget > 0 && !done && System.nanoTime() < until) {
            if (rough != null) {
                budget -= 100;
                straighten();
            } else if (!mapped) {
                budget -= 100 - map(100);
                if (mapped && !done) {
                    begin();
                }
            } else {
                budget -= 12;
                search();
            }
        }
        return done;
    }

    private void begin() {
        Node node = new Node();
        node.x = start.x;
        node.z = start.z;
        node.angle = start.angle;
        node.y = start.y;
        node.from = -1;
        nodes.add(node);
        ahead.enqueue(queued(left(start.x, start.z), 0));
    }

    private void search() {
        if (ahead.isEmpty() || nodes.size() > mostNodes) {
            finish();
            return;
        }
        long next = ahead.dequeueLong();
        int at = (int) next;
        double total = Float.intBitsToFloat((int) (next >>> 32));
        if (total >= best) {
            finish();
            return;
        }
        Node node = nodes.get(at);
        if (goals.isEmpty()) {
            int cell = cells.get(key(Mth.floor(node.x + Math.sin(node.angle) * body.middle()), Mth.floor(node.z + Math.cos(node.angle) * body.middle())));
            if (cell >= 0 && costs.getFloat(cell) >= stopping.getFloat(cell) - 0.01F && !bumps(node)) {
                best = node.cost;
                bestNode = at;
                finish();
                return;
            }
        } else {
            for (Pose goal : goals) {
                double away = Math.hypot(goal.x - node.x, goal.z - node.z);
                if (away < 5.0 * body.radius() && (at == 0 || away < 2.5 * body.radius() || at % 5 == 0)) {
                    shoot(node, at, goal);
                }
            }
        }
        for (int gear = 1; gear >= -1; gear -= 2) {
            for (int turn = -2; turn <= 2; turn++) {
                step(node, at, gear, turn / 2.0);
            }
        }
    }

    /** Whether it'd be standing on the toes of whoever it's going to. */
    private boolean bumps(Node node) {
        if (near == null) {
            return false;
        }
        double cx = node.x + Math.sin(node.angle) * (body.front() - body.back()) / 2.0;
        double cz = node.z + Math.cos(node.angle) * (body.front() - body.back()) / 2.0;
        return Room.touches(cx, cz, node.angle, (body.front() + body.back()) / 2.0, body.half(), new Room.Box(near.x, near.z, node.angle, 0.7, 0.7, 0.7));
    }

    /** Whether there's room: with less to spare where it's standing now, and right where it's going. It got there, after all. */
    private float fits(double x, double z, double angle, float y) {
        float floor = room.fits(x, z, angle, y);
        if (!Float.isNaN(floor) || room == tight) {
            return floor;
        }
        boolean close = Math.hypot(x - start.x, z - start.z) < 1.5;
        for (Pose goal : goals) {
            close |= Math.hypot(x - goal.x, z - goal.z) < 1.5;
        }
        return close ? tight.fits(x, z, angle, y) : Float.NaN;
    }

    private void step(Node from, int at, int gear, double turn) {
        double steer = turn / body.radius();
        double length = goals.isEmpty() ? 1.0 : 0.7;
        double x = from.x;
        double z = from.z;
        double angle = from.angle;
        float y = from.y;
        for (int half = 0; half < 2; half++) {
            double by = length / 2.0;
            double middle = angle + gear * steer * by / 2.0;
            x += Math.sin(middle) * by * gear;
            z += Math.cos(middle) * by * gear;
            angle += gear * steer * by;
            y = fits(x, z, angle, y);
            if (Float.isNaN(y)) {
                return;
            }
        }
        float left = left(x, z);
        if (left >= FAR) {
            return;
        }
        double cost = from.cost + length * ground.cost(Mth.floor(x), Mth.floor(z), y) * (gear < 0 ? BACKWARDS : 1.0) + Math.abs(turn) * TURNING
                + (from.gear != 0 && from.gear != gear ? CHANGE : 0.0) + (from.gear == gear ? Math.abs(steer - from.steer) * body.radius() * SWERVING : 0.0) + Math.abs(y - from.y) * 0.5;
        double fine = goals.isEmpty() ? 1.0 : 0.6;
        // (From where it starts, not from the middle of the world, for the numbers to fit.)
        long bin = (long) (Math.floor((x - start.x) / fine) + 0x80000) << 34 | (long) (Math.floor((z - start.z) / fine) + 0x80000) << 8 | (long) Math.floorMod(Math.round(angle / (Math.PI / 18.0)), 36) << 1 | (gear > 0 ? 1 : 0);
        int known = bins.get(bin);
        if (known >= 0 && nodes.get(known).cost <= cost + 1.0E-4) {
            return;
        }
        Node node = new Node();
        node.x = x;
        node.z = z;
        node.angle = angle;
        node.y = y;
        node.cost = cost;
        node.from = at;
        node.gear = gear;
        node.steer = steer;
        node.length = length;
        int index = nodes.size();
        nodes.add(node);
        bins.put(bin, index);
        double guess = left;
        if (!goals.isEmpty() && left < 4.0 * body.radius()) {
            double nearest = Double.MAX_VALUE;
            for (Pose goal : goals) {
                double[] to = relative(x, z, angle, goal);
                List<List<Curves.Piece>> ways = Curves.to(to[0], to[1], to[2], CHANGE / body.radius());
                if (!ways.isEmpty()) {
                    nearest = Math.min(nearest, Curves.cost(ways.getFirst(), CHANGE / body.radius()) * body.radius());
                }
            }
            guess = nearest == Double.MAX_VALUE ? left : Math.max(left, nearest);
        }
        ahead.enqueue(queued(cost + guess, index));
    }

    /** Where {@code goal} is from there: ahead and to the left, in radii of the tightest turn, and how far round. */
    private double[] relative(double x, double z, double angle, Pose goal) {
        double dx = goal.x - x;
        double dz = goal.z - z;
        return new double[] {(dz * Math.cos(angle) + dx * Math.sin(angle)) / body.radius(), (dx * Math.cos(angle) - dz * Math.sin(angle)) / body.radius(), Curves.turn(goal.angle - angle)};
    }

    /** Tries going from {@code node} into {@code goal} with no more ado: the best few ways there'd be if there was nothing about. */
    private void shoot(Node node, int at, Pose goal) {
        double[] to = relative(node.x, node.z, node.angle, goal);
        int tries = 0;
        for (List<Curves.Piece> way : Curves.to(to[0], to[1], to[2], CHANGE / body.radius())) {
            double cost = node.cost + Curves.cost(way, CHANGE / body.radius()) * body.radius() + (node.gear != 0 && !way.isEmpty() && way.getFirst().length() * node.gear < 0.0 ? CHANGE : 0.0);
            if (cost >= best || ++tries > 10) {
                return;
            }
            if (drive(node.x, node.z, node.angle, node.y, way, null)) {
                best = cost;
                bestNode = at;
                bestShot = way;
                return;
            }
        }
    }

    /** Goes along {@code way} from there, a quarter of a block at a time, leaving where it goes in {@code points} if that's not null: false if it hits anything. */
    private boolean drive(double x, double z, double angle, float y, List<Curves.Piece> way, @Nullable List<Route.Point> points) {
        for (Curves.Piece piece : way) {
            double length = Math.abs(piece.length()) * body.radius();
            int gear = piece.length() < 0.0 ? -1 : 1;
            int steps = Math.max(1, Mth.ceil(length / Route.STEP));
            double bend = gear * piece.steer() / body.radius();
            for (int i = 1; i <= steps; i++) {
                double[] to = Curves.along(0.0, 0.0, angle, piece.length() * i / steps, piece.steer());
                double px = x + to[1] * body.radius();
                double pz = z + to[0] * body.radius();
                if (points == null ? i % 2 == 0 || i == steps : true) {
                    float on = fits(px, pz, to[2], y);
                    if (Float.isNaN(on)) {
                        if (points == null) {
                            return false;
                        }
                    } else {
                        y = on;
                    }
                }
                if (points != null) {
                    points.add(new Route.Point(px, pz, to[2], gear, bend, y));
                }
                if (i == steps) {
                    x = px;
                    z = pz;
                    angle = to[2];
                }
            }
        }
        return true;
    }

    // ---- putting it together ----

    private void finish() {
        if (bestNode < 0) {
            done = true;
            return;
        }
        List<Integer> chain = new ArrayList<>();
        for (int at = bestNode; at > 0; at = nodes.get(at).from) {
            chain.add(at);
        }
        Collections.reverse(chain);
        List<Route.Point> points = new ArrayList<>();
        Node last = nodes.getFirst();
        for (int at : chain) {
            Node node = nodes.get(at);
            arc(points, last, node);
            last = node;
        }
        if (bestShot != null) {
            drive(last.x, last.z, last.angle, last.y, bestShot, points);
        }
        if (points.isEmpty()) {
            points.add(new Route.Point(start.x, start.z, start.angle, 1, 0.0, start.y));
        }
        rough = points;
    }

    /** From one turn of the wheel to the next. */
    private static void arc(List<Route.Point> points, Node from, Node to) {
        int steps = Math.max(1, (int) Math.round(to.length / Route.STEP));
        double x = from.x;
        double z = from.z;
        double angle = from.angle;
        double by = to.length / steps;
        for (int i = 1; i <= steps; i++) {
            double middle = angle + to.gear * to.steer * by / 2.0;
            x += Math.sin(middle) * by * to.gear;
            z += Math.cos(middle) * by * to.gear;
            angle += to.gear * to.steer * by;
            points.add(new Route.Point(x, z, angle, to.gear, to.gear * to.steer, Mth.lerp((float) i / steps, from.y, to.y)));
        }
    }

    /**
     * Takes the wiggles out of it, a stretch at a time: wherever a couple of bends and a straight would do instead of what's there, and there's
     * room, and it's no worse to drive on.
     */
    private void straighten() {
        List<Route.Point> points = rough;
        if (from >= points.size() - 8) {
            from = 0;
            if (++pass >= 3 || points.size() <= 8) {
                route = new Route(points);
                rough = null;
                done = true;
            }
            return;
        }
        int gear = points.get(from + 1).gear();
        int end = from + 1;
        while (end + 1 < points.size() && points.get(end + 1).gear() == gear && end - from < 160) {
            end++;
        }
        for (int to = end; to - from >= 8; to -= Math.max(4, (to - from) / 4)) {
            List<Route.Point> shorter = cut(points, from, to, gear);
            if (shorter != null) {
                List<Route.Point> all = new ArrayList<>(points.subList(0, from + 1));
                all.addAll(shorter);
                from = all.size() - 1;
                all.addAll(points.subList(to + 1, points.size()));
                rough = all;
                return;
            }
        }
        from += 6;
    }

    @Nullable
    private List<Route.Point> cut(List<Route.Point> points, int from, int to, int gear) {
        Route.Point a = points.get(from);
        Route.Point b = points.get(to);
        double[] way = relative(a.x(), a.z(), a.angle(), new Pose(b.x(), b.z(), b.angle(), b.y()));
        double was = worth(points.subList(from + 1, to + 1));
        int tries = 0;
        for (List<Curves.Piece> pieces : Curves.to(way[0], way[1], way[2], 100.0)) {
            if (Curves.cost(pieces, 100.0) > 90.0 || ++tries > 3) {
                return null;
            }
            if (pieces.isEmpty() || pieces.getFirst().length() * gear < 0.0) {
                continue;
            }
            List<Route.Point> tried = new ArrayList<>();
            if (drive(a.x(), a.z(), a.angle(), a.y(), pieces, null) && drive(a.x(), a.z(), a.angle(), a.y(), pieces, tried) && worth(tried) < was - 0.02) {
                return tried;
            }
        }
        return null;
    }

    /** What a stretch of it costs, wiggles and all. */
    private double worth(List<Route.Point> points) {
        double sum = 0.0;
        double bend = points.getFirst().bend();
        Route.Point last = null;
        for (Route.Point point : points) {
            double length = last == null ? Route.STEP : Math.hypot(point.x() - last.x(), point.z() - last.z());
            sum += length * ground.cost(Mth.floor(point.x()), Mth.floor(point.z()), point.y()) + Math.abs(point.bend() - bend) * body.radius() * 0.35 + Math.abs(point.bend()) * body.radius() * 0.02;
            bend = point.bend();
            last = point;
        }
        return sum;
    }
}
