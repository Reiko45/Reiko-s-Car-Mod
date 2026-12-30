package com.reiko.cars.assist;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.road.Asphalt;
import com.reiko.cars.road.RoadMarking;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Somewhere to park: its middle, which way it runs, how big it is, and how it was told from the rest of the road. */
public record Space(Vec3 at, float yaw, double length, double width, Kind kind) {
    public enum Kind {
        /** With a P in it; between two lines; and ahead of, behind or beside a car that's parked already. */
        SIGN, LINES, GAP
    }

    /** What a P stands for: a space this long and wide. */
    private static final double LONG = 5.0;
    private static final double WIDE = 3.0;
    /** Lines longer than this are a road's; and how far apart the ones either side of a space can be. */
    private static final int LONGEST = 9;
    private static final int SHORTEST = 3;
    private static final double NARROWEST = 2.4;
    private static final double WIDEST = 5.1;

    /** Where a car's to be to be in it, in the middle: pointed in, and pointed out. */
    List<Planner.Pose> poses(Room.Body body) {
        List<Planner.Pose> poses = new ArrayList<>(2);
        for (float turn : new float[] {0.0F, 180.0F}) {
            double angle = Route.angle(yaw + turn);
            poses.add(new Planner.Pose(at.x - Math.sin(angle) * body.middle(), at.z - Math.cos(angle) * body.middle(), Curves.turn(angle), (float) at.y));
        }
        return poses;
    }

    /** The spaces there's room for {@code car} in within {@code reach} blocks, the nearest first; {@code gaps} says whether next to other cars will do. */
    public static List<Space> near(CustomCar car, Room room, double reach, boolean gaps) {
        List<Space> spaces = new ArrayList<>();
        List<Line> lines = painted(car.level(), car.blockPosition(), Mth.ceil(reach), spaces);
        if (gaps) {
            List<Space> beside = new ArrayList<>();
            beside(car, room, reach, beside);
            // (Where there are painted ones it goes in those, in the middle, and not anyhow across them.)
            beside.removeIf(space -> lines.stream().anyMatch(line -> line.isUnder(space, room.body))
                    || spaces.stream().anyMatch(painted -> painted.at.distanceTo(space.at) < (painted.width + space.width) * 0.4));
            spaces.addAll(beside);
        }
        List<Space> free = new ArrayList<>();
        spaces.sort(Comparator.comparingDouble(space -> space.at.distanceToSqr(car.position()) + space.kind.ordinal() * 6.0));
        for (Space space : spaces) {
            if (free.size() < 12 && space.at.distanceTo(car.position()) <= reach && space.at.distanceTo(car.position()) > 1.2 && space.width >= room.body.half() * 2.0 && isFree(space, room)
                    && free.stream().noneMatch(other -> other.at.distanceToSqr(space.at) < 3.0)) {
                free.add(space);
            }
        }
        return free;
    }

    static boolean isFree(Space space, Room room) {
        for (Planner.Pose pose : space.poses(room.body)) {
            if (Float.isNaN((space.kind == Kind.GAP ? room : room.tight()).fits(pose.x(), pose.z(), pose.angle(), pose.y()))) {
                return false;
            }
        }
        return true;
    }

    // ---- painted ones ----

    /** A white line along the side of a space, a block at a time: where it is across (in half blocks), and how high. */
    private record Row(boolean northSouth, int across, int y) {
    }

    private static List<Line> painted(Level level, BlockPos middle, int reach, List<Space> spaces) {
        Map<Row, TreeSet<Integer>> rows = new HashMap<>();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                if (!level.hasChunkAt(pos.set(middle.getX() + x, middle.getY(), middle.getZ() + z))) {
                    continue;
                }
                for (int y = 3; y >= -4; y--) {
                    BlockState state = level.getBlockState(pos.set(middle.getX() + x, middle.getY() + y, middle.getZ() + z));
                    if (!state.hasProperty(Asphalt.MARKING)) {
                        continue;
                    }
                    RoadMarking marking = state.getValue(Asphalt.MARKING);
                    Direction facing = state.getValue(Asphalt.FACING);
                    double top = pos.getY() + Math.max(0.5, state.getCollisionShape(level, pos).max(Direction.Axis.Y));
                    if (marking == RoadMarking.PARKING) {
                        spaces.add(new Space(new Vec3(pos.getX() + 0.5, top, pos.getZ() + 0.5), facing.toYRot(), LONG, WIDE, Kind.SIGN));
                    } else if (marking == RoadMarking.EDGE || marking == RoadMarking.EDGE_LINE) {
                        int[][] ends = Lane.ends(marking, facing);
                        boolean northSouth = facing.getAxis() == Direction.Axis.Z;
                        int across = northSouth ? pos.getX() * 2 + ends[0][0] : pos.getZ() * 2 + ends[0][1];
                        rows.computeIfAbsent(new Row(northSouth, across, pos.getY()), row -> new TreeSet<>()).add(northSouth ? pos.getZ() : pos.getX());
                    }
                    break;
                }
            }
        }
        return lined(rows, spaces);
    }

    /** One line, from block to block. */
    private record Line(Row row, int from, int to) {
        /** Whether a car parked in {@code space} would stand on it. */
        boolean isUnder(Space space, Room.Body body) {
            boolean northSouth = Math.abs(Mth.cos(space.yaw * Mth.DEG_TO_RAD)) > 0.7F;
            double off = (northSouth ? space.at.x : space.at.z) - row.across / 2.0;
            double middle = northSouth ? space.at.z : space.at.x;
            return northSouth == row.northSouth && Math.abs(off) < body.half() && middle + space.length / 2.0 > from + 0.5 && middle - space.length / 2.0 < to - 0.5;
        }
    }

    private static List<Line> lined(Map<Row, TreeSet<Integer>> rows, List<Space> spaces) {
        List<Line> lines = new ArrayList<>();
        rows.forEach((row, blocks) -> {
            int from = Integer.MIN_VALUE;
            int last = Integer.MIN_VALUE;
            for (int at : blocks) {
                if (at != last + 1) {
                    if (from != Integer.MIN_VALUE) {
                        lines.add(new Line(row, from, last + 1));
                    }
                    from = at;
                }
                last = at;
            }
            lines.add(new Line(row, from, last + 1));
        });
        lines.removeIf(line -> line.to - line.from < SHORTEST || line.to - line.from > LONGEST);
        for (Line a : lines) {
            Line next = null;
            for (Line b : lines) {
                if (b.row.northSouth == a.row.northSouth && b.row.y == a.row.y && b.row.across > a.row.across && Math.min(a.to, b.to) - Math.max(a.from, b.from) >= SHORTEST
                        && (next == null || b.row.across < next.row.across)) {
                    next = b;
                }
            }
            double wide = next == null ? 0.0 : (next.row.across - a.row.across) / 2.0;
            if (wide < NARROWEST || wide > WIDEST) {
                continue;
            }
            int from = Math.max(a.from, next.from);
            int to = Math.min(a.to, next.to);
            double across = (a.row.across + next.row.across) / 4.0;
            double along = (from + to) / 2.0;
            spaces.add(a.row.northSouth ? new Space(new Vec3(across, a.row.y + 1.0, along), 0.0F, to - from, wide, Kind.LINES)
                    : new Space(new Vec3(along, a.row.y + 1.0, across), 90.0F, to - from, wide, Kind.LINES));
        }
        return lines;
    }

    // ---- next to other cars ----

    private static void beside(CustomCar car, Room room, double reach, List<Space> spaces) {
        double length = car.length();
        double width = car.carType().width;
        for (Entity entity : car.level().getEntities(car, new AABB(car.position(), car.position()).inflate(reach + 4.0, 3.0, reach + 4.0), entity -> entity instanceof CarEntity && Ahead.matters(car, entity))) {
            CarEntity parked = (CarEntity) entity;
            if (parked.getControllingPassenger() != null || parked.isRunningAlone() || parked.position().subtract(parked.xo, parked.yo, parked.zo).horizontalDistance() > 0.01) {
                continue;
            }
            Vec3 forward = parked.forward();
            Vec3 out = Lane.leftOf(forward);
            // Along a curb there's room ahead of it and behind; with its nose or its tail to one, there's room to each side.
            // And where others stand in a line or in a row already, that's how it's done there.
            boolean along = edge(room, parked, out, parked.getBbWidth() / 2.0) || edge(room, parked, out.scale(-1.0), parked.getBbWidth() / 2.0) || hasCompany(car, parked, forward, out, parked.length() + length);
            boolean across = edge(room, parked, forward, parked.length() / 2.0) || edge(room, parked, forward.scale(-1.0), parked.length() / 2.0) || hasCompany(car, parked, out, forward, parked.getBbWidth() + width);
            for (int side = -1; side <= 1; side += 2) {
                if (along) {
                    double away = (parked.length() + length) / 2.0 + 1.1;
                    spaces.add(new Space(parked.position().add(forward.scale(away * side)), parked.getYRot(), length + 1.4, width + 0.4, Kind.GAP));
                }
                if (across) {
                    double away = (parked.getBbWidth() + width) / 2.0 + 0.9;
                    spaces.add(new Space(parked.position().add(out.scale(away * side)), parked.getYRot(), length + 0.4, width + 0.9, Kind.GAP));
                }
            }
        }
    }

    /** Whether another car stands the same way as {@code parked}, on along {@code way} from it, with room for no more than a few between them. */
    private static boolean hasCompany(CustomCar car, CarEntity parked, Vec3 way, Vec3 aside, double room) {
        return !parked.level().getEntities(parked, parked.getBoundingBox().inflate(room * 2.0, 1.0, room * 2.0), entity -> {
            if (!(entity instanceof CarEntity other) || other == car || other.getControllingPassenger() != null || other.isRunningAlone()) {
                return false;
            }
            Vec3 to = other.position().subtract(parked.position());
            return Math.abs(to.dot(aside)) < 1.1 && Math.abs(to.dot(way)) < room * 2.0 && Math.abs(other.forward().dot(parked.forward())) > 0.97;
        }).isEmpty();
    }

    /** Whether the road stops within a block and a half of {@code parked} that way: at a curb, a verge or a wall. */
    private static boolean edge(Room room, CarEntity parked, Vec3 way, double from) {
        Level level = parked.level();
        for (double s = 0.3; s <= 1.7; s += 0.7) {
            BlockPos on = BlockPos.containing(parked.getX() + way.x * (from + s), parked.getY() - 0.1, parked.getZ() + way.z * (from + s));
            if (!level.getBlockState(on).is(Asphalt.ROAD) || !level.getBlockState(on.above()).getCollisionShape(level, on.above()).isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
