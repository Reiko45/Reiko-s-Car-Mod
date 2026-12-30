package com.reiko.cars.assist;

import com.reiko.cars.road.Asphalt;
import com.reiko.cars.road.RoadMarking;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The lane a car's in, as a camera behind its windshield makes it out: from the lines painted on the road, or where there are none, from
 * where the asphalt ends. It's followed along ahead of the car a step at a time, so it's found round bends too.
 */
public final class Lane {
    /** What's at the side of a lane. */
    public enum Side {
        /** Nothing it can make out; the end of the asphalt; a line that's not for crossing; and one that is, into a lane going the same way. */
        NOTHING, VERGE, LINE, DASHES
    }

    /** One step along it: the middle of it, how wide it is, and whether there was really anything there to tell by. */
    public record Step(Vec3 at, double width, boolean seen) {
    }

    /** How far apart the steps are, in blocks. */
    static final double STEP = 1.25;
    /** How far to either side it looks. */
    private static final double SIDEWAYS = 7.0;
    private static final double NARROWEST = 1.7;
    private static final double WIDEST = 6.2;
    /** Asphalt wider than this with nothing on it is a parking lot, not a road. */
    private static final double LOT = 15.0;
    /** How many steps it goes straight on for with nothing to go by: across a junction, or a worn patch. */
    private static final int BLIND = 9;

    public final List<Step> steps;
    /** Which way it runs where the car is (a unit vector), and what's to each side there. */
    public final Vec3 along;
    public final Side left;
    public final Side right;
    /** How far to its left the line on the left is, and how far to its right the one on the right, from the middle of the car. */
    public final double toLeft;
    public final double toRight;

    private Lane(List<Step> steps, Vec3 along, Side left, Side right, double toLeft, double toRight) {
        this.steps = steps;
        this.along = along;
        this.left = left;
        this.right = right;
        this.toLeft = toLeft;
        this.toRight = toRight;
    }

    /** Whether there's anything at all where the car is now to say that this is a lane. */
    public boolean isSeen() {
        return steps.getFirst().seen;
    }

    /** Whether there's a painted line to at least one side of it. */
    public boolean isPainted() {
        return left == Side.LINE || left == Side.DASHES || right == Side.LINE || right == Side.DASHES;
    }

    /** The point {@code far} blocks along it, or as far as it's been made out. */
    public Vec3 ahead(double far) {
        double at = far / STEP;
        int i = Math.min((int) at, steps.size() - 1);
        Vec3 from = steps.get(i).at;
        return i + 1 < steps.size() ? from.lerp(steps.get(i + 1).at, at - i) : from;
    }

    /** How far along it there's something to go by. */
    public double length() {
        int last = 0;
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i).seen) {
                last = i;
            }
        }
        return last * STEP;
    }

    /** How hard it bends at its worst between {@code from} and {@code to} blocks ahead, in radians for each block. */
    public double bend(double from, double to) {
        double worst = 0.0;
        int reach = 3;
        for (int i = Math.max(reach, (int) (from / STEP)); i + reach < steps.size() && i * STEP <= to; i++) {
            Vec3 in = steps.get(i).at.subtract(steps.get(i - reach).at);
            Vec3 out = steps.get(i + reach).at.subtract(steps.get(i).at);
            double turn = Math.abs(Mth.atan2(in.x * out.z - in.z * out.x, in.x * out.x + in.z * out.z));
            worst = Math.max(worst, turn / (reach * STEP));
        }
        return worst;
    }

    static Vec3 leftOf(Vec3 way) {
        return new Vec3(way.z, 0.0, -way.x);
    }

    // ---- finding it ----

    /** One side of it, {@code out} blocks to the left (or if it's below 0, the right) of where it's looked for. */
    private record Edge(Side side, double out, @Nullable Vec3 along) {
    }

    /**
     * The lane something at {@code at}, headed {@code way}, is in, for {@code reach} blocks ahead: null if it isn't in one. {@code aside}
     * looks for the one that many blocks over to the left instead (or the right, below 0).
     */
    @Nullable
    public static Lane find(Level level, Vec3 at, Vec3 way, double reach, double aside) {
        Vec3 along = new Vec3(way.x, 0.0, way.z).normalize();
        Vec3 point = at.add(leftOf(along).scale(aside));
        List<Step> steps = new ArrayList<>();
        Vec3 first = null;
        Side left = Side.NOTHING;
        Side right = Side.NOTHING;
        double toLeft = Double.MAX_VALUE;
        double toRight = Double.MAX_VALUE;
        double width = 0.0;
        int blind = 0;
        int seen = 0;
        int count = Mth.ceil(reach / STEP) + 1;
        double y = at.y;
        for (int i = 0; i < count; i++) {
            Vec3 out = leftOf(along);
            y = surface(level, point, y);
            if (Double.isNaN(y)) {
                break;
            }
            Edge[] sides = sides(level, new Vec3(point.x, y, point.z), along, out);
            double middle = Double.NaN;
            double wide = width;
            if (sides != null) {
                double l = sides[0].out;
                double r = sides[1].out;
                wide = l - r;
                if (wide <= WIDEST) {
                    middle = (l + r) / 2.0;
                } else if (l < 90.0 && r > -90.0 && wide <= LOT) { // a road with nothing down the middle of it: on the right, then
                    middle = r + wide / 4.0;
                    wide /= 2.0;
                }
                // It's opened right out: a junction, or the end of the lines.
                if (!Double.isNaN(middle) && (width > 0.0 && (wide > width + 2.4 || Math.abs(middle) > 1.6) || wide < NARROWEST)) {
                    middle = Double.NaN;
                }
            }
            boolean clear = !Double.isNaN(middle);
            if (i == 0 && sides != null) {
                left = sides[0].side;
                right = sides[1].side;
                toLeft = sides[0].out + aside;
                toRight = -sides[1].out - aside;
            }
            if (clear) {
                seen++;
                blind = 0;
                width = width == 0.0 ? wide : width * 0.7 + wide * 0.3;
                Vec3 lines = lean(sides, along);
                Vec3 to = point.add(out.scale(middle));
                if (lines != null) {
                    along = along.scale(0.35).add(lines.scale(0.65)).normalize();
                } else if (steps.size() >= 2) {
                    Vec3 from = steps.get(Math.max(0, steps.size() - 4)).at;
                    Vec3 run = new Vec3(to.x - from.x, 0.0, to.z - from.z);
                    if (run.lengthSqr() > 0.5) {
                        along = along.scale(0.5).add(run.normalize().scale(0.5)).normalize();
                    }
                }
                point = to;
            } else if (++blind > BLIND) {
                break;
            }
            if (first == null) {
                first = along;
            }
            steps.add(new Step(new Vec3(point.x, y, point.z), width, clear));
            point = point.add(along.scale(STEP));
        }
        if (seen < 2 || first == null) {
            return null;
        }
        return new Lane(smooth(steps), first, left, right, toLeft, toRight);
    }

    /** Evens it out, as asphalt that ends in corners would have it zigzagging. */
    private static List<Step> smooth(List<Step> rough) {
        List<Step> even = new ArrayList<>(rough.size());
        for (int i = 0; i < rough.size(); i++) {
            int reach = Math.min(2, Math.min(i, rough.size() - 1 - i));
            Vec3 sum = Vec3.ZERO;
            for (int j = i - reach; j <= i + reach; j++) {
                sum = sum.add(rough.get(j).at);
            }
            even.add(new Step(sum.scale(1.0 / (2 * reach + 1)), rough.get(i).width, rough.get(i).seen));
        }
        return even;
    }

    /** Which way the lines to its sides run, if there are any. */
    @Nullable
    private static Vec3 lean(Edge[] sides, Vec3 along) {
        Vec3 sum = Vec3.ZERO;
        for (Edge edge : sides) {
            if (edge.along != null) {
                sum = sum.add(edge.along);
            }
        }
        return sum.lengthSqr() < 0.01 ? null : sum.normalize();
    }

    /** How high the road is at {@code point}, near {@code y}; or NaN if there's no asphalt there or for a block each way. */
    private static double surface(Level level, Vec3 point, double y) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int out = 0; out < 5; out++) {
            double x = point.x + (out == 1 ? 1 : out == 2 ? -1 : 0);
            double z = point.z + (out == 3 ? 1 : out == 4 ? -1 : 0);
            int found = road(level, pos, x, z, y);
            if (found != Integer.MIN_VALUE) {
                return found + top(level.getBlockState(pos), level, pos);
            }
        }
        return Double.NaN;
    }

    private static double top(BlockState state, Level level, BlockPos pos) {
        return Math.max(0.5, state.getCollisionShape(level, pos).max(Direction.Axis.Y));
    }

    /** The block of road at {@code x}, {@code z} near height {@code y}, left in {@code pos}. */
    private static int road(Level level, BlockPos.MutableBlockPos pos, double x, double z, double y) {
        int middle = Mth.floor(y - 0.1);
        for (int up : new int[] {0, 1, -1}) {
            if (level.getBlockState(pos.set(Mth.floor(x), middle + up, Mth.floor(z))).is(Asphalt.ROAD)) {
                return middle + up;
            }
        }
        return Integer.MIN_VALUE;
    }

    /** What's nearest to each side of {@code point}: the left, then the right. Null if it isn't on a road at all. */
    @Nullable
    private static Edge[] sides(Level level, Vec3 point, Vec3 along, Vec3 out) {
        Edge[] found = new Edge[2];
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int side = 0; side < 2; side++) {
            double sign = side == 0 ? 1.0 : -1.0;
            Edge line = null;
            Edge verge = null;
            BlockPos last = BlockPos.ZERO;
            int off = 0;
            for (double t = 0.0; t <= SIDEWAYS + 1.0 && verge == null; t += 0.4) {
                double x = point.x + out.x * t * sign;
                double z = point.z + out.z * t * sign;
                if (road(level, pos, x, z, point.y) == Integer.MIN_VALUE) {
                    if (++off == 2) {
                        verge = new Edge(Side.VERGE, (t - 0.6) * sign, null);
                    }
                    continue;
                }
                off = 0;
                if (line == null && !pos.equals(last)) {
                    last = pos.immutable();
                    line = line(level.getBlockState(pos), pos, point, along, out, sign);
                }
                if (line != null && Math.abs(line.out) < t - 1.0) {
                    break;
                }
            }
            found[side] = line != null && Math.abs(line.out) <= SIDEWAYS ? line : verge != null ? verge : new Edge(Side.NOTHING, 99.0 * sign, null);
        }
        if (found[0].side == Side.NOTHING && found[1].side == Side.NOTHING) {
            return null;
        }
        return found;
    }

    /** The line painted on {@code state}, if it's one that runs {@code along}, and to that side of {@code point}. */
    @Nullable
    private static Edge line(BlockState state, BlockPos pos, Vec3 point, Vec3 along, Vec3 out, double sign) {
        if (!state.hasProperty(Asphalt.MARKING)) {
            return null;
        }
        RoadMarking marking = state.getValue(Asphalt.MARKING);
        int[][] ends = ends(marking, state.getValue(Asphalt.FACING));
        if (ends == null) {
            return null;
        }
        Vec3 a = new Vec3(pos.getX() + ends[0][0] / 2.0 - point.x, 0.0, pos.getZ() + ends[0][1] / 2.0 - point.z);
        Vec3 b = new Vec3(pos.getX() + ends[1][0] / 2.0 - point.x, 0.0, pos.getZ() + ends[1][1] / 2.0 - point.z);
        Vec3 run = b.subtract(a).normalize();
        double with = run.dot(along);
        if (Math.abs(with) < 0.7) {
            return null; // it goes across
        }
        double sa = a.dot(along);
        double sb = b.dot(along);
        double share = Mth.clamp(-sa / (sb - sa), -0.6, 1.6);
        double at = a.lerp(b, share).dot(out);
        if (at * sign < 0.0) {
            return null;
        }
        return new Edge(sort(marking), at, with < 0.0 ? run.scale(-1.0) : run);
    }

    private static Side sort(RoadMarking marking) {
        return switch (marking) {
            case LANE_DASHED, LANE_DASHED_DIAGONAL, LANE_DASHED_TURN, LANE_DASHED_SHALLOW_LEFT, LANE_DASHED_SHALLOW_RIGHT -> Side.DASHES;
            default -> Side.LINE;
        };
    }

    /** The two ends of the line that's painted on a block, in half blocks from its north-west corner; or null if there's none along it. */
    @Nullable
    static int[][] ends(RoadMarking marking, Direction facing) {
        if (marking == RoadMarking.EDGE) { // (down the left side of the block)
            int turns = switch (facing) {
                case EAST -> 1;
                case SOUTH -> 2;
                case WEST -> 3;
                default -> 0;
            };
            return new int[][] {RoadMarking.rotate(new int[] {0, 2}, turns), RoadMarking.rotate(new int[] {0, 0}, turns)};
        }
        return marking.anchors(facing);
    }
}
