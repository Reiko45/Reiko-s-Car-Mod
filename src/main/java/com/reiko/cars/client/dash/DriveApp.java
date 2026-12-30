package com.reiko.cars.client.dash;

import com.reiko.cars.assist.Ahead;
import com.reiko.cars.assist.CarAssists;
import com.reiko.cars.assist.Cruise;
import com.reiko.cars.assist.Lane;
import com.reiko.cars.assist.LaneKeeper;
import com.reiko.cars.assist.ParkAssist;
import com.reiko.cars.assist.Route;
import com.reiko.cars.assist.Space;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.client.custom.DriverControls;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.trailer.TrailerEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * What the car sees, from above, with itself in the middle: its lane, who's about, and while it's parking, the spaces and the way into one.
 * Beside that, what helps with the driving, to be turned on and off; a space that's tapped is parked in.
 */
final class DriveApp extends App {
    private static final int ROAD = 0xFF28323F;
    private static final int GROUND = 0xFF121920;
    private static final int LINE = 0xFFDDE4EC;
    private static final int KEPT = 0xFF35C46A;
    private static final int WALL = 0xFF47566A;
    private static final int CAR = 0xFF8FA0B4;
    /** How far off it shows walls, in blocks, when it's going slowly enough to matter. */
    private static final int NEAR = 13;

    /** Where things go: the car at ({@code midX}, {@code midY}), and so many points to a block. */
    private float midX;
    private float midY;
    private float scale = 3.0F;
    private float zoom = 3.0F;
    private Vec3 at = Vec3.ZERO;
    private Vec3 ahead = new Vec3(0.0, 0.0, 1.0);
    private Room view = new Room(0.0F, 0.0F, 0.0F, 0.0F);
    private List<BlockPos> walls = List.of();

    @Override
    void tick(CustomCar car, boolean shown) {
        if (!shown) {
            return;
        }
        if (!isClose(car)) {
            walls = List.of();
        } else if (car.tickCount % 10 == 0 || walls.isEmpty()) {
            walls = walls(car);
        }
    }

    private static boolean isClose(CustomCar car) {
        return car.assists().park().doing() != ParkAssist.Doing.OFF || Math.abs(car.speedNow()) < 0.12;
    }

    /** What stands in the way round about: whatever's too high to drive over. */
    private static List<BlockPos> walls(CustomCar car) {
        List<BlockPos> walls = new ArrayList<>();
        BlockPos from = BlockPos.containing(car.getX(), car.getY() + 0.3, car.getZ());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = -NEAR; x <= NEAR; x++) {
            for (int z = -NEAR; z <= NEAR; z++) {
                for (int y = 0; y <= 1; y++) {
                    pos.setWithOffset(from, x, y, z);
                    VoxelShape shape = car.level().getBlockState(pos).getCollisionShape(car.level(), pos);
                    if (!shape.isEmpty() && pos.getY() + shape.max(net.minecraft.core.Direction.Axis.Y) > car.getY() + 1.05) {
                        walls.add(pos.immutable());
                        break;
                    }
                }
            }
        }
        return walls;
    }

    @Override
    void draw(Canvas canvas, Room room, CustomCar car) {
        boolean tall = canvas.isTall();
        float side = 66.0F;
        view = tall ? new Room(room.x(), room.y(), room.w(), room.h() - 78.0F) : new Room(room.x() + side, room.y(), room.w() - side, room.h());
        boolean parks = car.assists().park().doing() != ParkAssist.Doing.OFF;
        float to = parks ? 5.6F : isClose(car) ? 4.4F : 3.2F;
        zoom += (to - zoom) * 0.12F;
        scale = zoom;
        at = car.getPosition(canvas.partialTick);
        float yaw = car.getViewYRot(canvas.partialTick) * Mth.DEG_TO_RAD;
        ahead = new Vec3(-Mth.sin(yaw), 0.0, Mth.cos(yaw));
        midX = view.x() + view.w() / 2.0F;
        midY = view.y() + view.h() * Mth.lerp(Mth.clamp((zoom - 3.2F) / 1.8F, 0.0F, 1.0F), 0.76F, 0.55F);

        canvas.fill(view.x(), view.y(), view.w(), view.h(), GROUND);
        scene(canvas, car);
        canvas.flush();
        if (parks) {
            canvas.tappable(view.x(), view.y(), view.w(), view.h(), (x, y) -> tapped(car, view.x() + x, view.y() + y));
        }
        // (What went over the edge of it is under these.)
        if (tall) {
            canvas.fill(room.x(), view.bottom(), room.w(), canvas.high - view.bottom(), Canvas.BACK);
            controls(canvas, new Room(room.x(), view.bottom(), room.w(), room.bottom() - view.bottom()), car, true);
        } else {
            canvas.fill(0.0F, 0.0F, view.x(), canvas.high, Canvas.BACK);
            controls(canvas, new Room(room.x(), room.y(), side, room.h()), car, false);
        }
    }

    // ---- what it sees ----

    private float x(Vec3 of) {
        Vec3 off = of.subtract(at);
        return midX - (float) (off.x * ahead.z - off.z * ahead.x) * scale;
    }

    private float y(Vec3 of) {
        Vec3 off = of.subtract(at);
        return midY - (float) (off.x * ahead.x + off.z * ahead.z) * scale;
    }

    private void quad(Canvas canvas, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color) {
        Strokes.quad(canvas.graphics, x(a), y(a), x(b), y(b), x(c), y(c), x(d), y(d), color);
    }

    private void line(Canvas canvas, Vec3 a, Vec3 b, float wide, int color) {
        Strokes.line(canvas.graphics, x(a), y(a), x(b), y(b), wide, color);
    }

    private boolean isInView(Vec3 of, float margin) {
        float x = x(of);
        float y = y(of);
        return x > view.x() - margin && x < view.right() + margin && y > view.y() - margin && y < view.bottom() + margin;
    }

    private static Vec3 leftOf(Vec3 way) {
        return new Vec3(way.z, 0.0, -way.x);
    }

    private void scene(Canvas canvas, CustomCar car) {
        CarAssists assists = car.assists();
        ParkAssist park = assists.park();
        for (BlockPos wall : walls) {
            Vec3 corner = Vec3.atLowerCornerOf(wall);
            if (isInView(corner, 8.0F)) {
                quad(canvas, corner, corner.add(1.0, 0.0, 0.0), corner.add(1.0, 0.0, 1.0), corner.add(0.0, 0.0, 1.0), WALL);
            }
        }
        if (park.doing() == ParkAssist.Doing.OFF) {
            lane(canvas, car, assists);
        } else {
            spaces(canvas, park);
        }
        Ahead lead = assists.cruise().lead();
        Vec3 eye = car.position();
        for (Entity entity : car.level().getEntities(car, car.getBoundingBox().inflate(44.0, 5.0, 44.0), entity -> entity instanceof CarEntity || entity instanceof LivingEntity || entity instanceof TrailerEntity)) {
            Vec3 there = entity.getPosition(canvas.partialTick);
            if (entity.getVehicle() != null && !(entity instanceof CarEntity) || !isInView(there, 14.0F)) {
                continue;
            }
            boolean seen = lead != null && lead.who() == entity;
            if (entity instanceof CarEntity other) {
                body(canvas, there, entity.getViewYRot(canvas.partialTick), other.length(), other.carType().width, seen ? 0xFF5FC98A : CAR, seen);
            } else if (entity instanceof TrailerEntity) {
                body(canvas, there, entity.getViewYRot(canvas.partialTick), entity.getBbWidth(), entity.getBbWidth() * 0.7F, CAR, false);
            } else if (there.distanceToSqr(eye) < 32.0 * 32.0) {
                Strokes.circle(canvas.graphics, x(there), y(there), Math.max(1.6F, entity.getBbWidth() * 0.6F * scale),
                        entity instanceof Player ? 0xFF66C2FF : entity instanceof Enemy ? Canvas.RED : Canvas.AMBER);
            }
        }
        if (lead != null && lead.isCar()) {
            Component far = Component.literal(DashClient.distance(lead.gap()));
            Vec3 there = lead.who().getPosition(canvas.partialTick);
            canvas.text(far, x(there) + 6.0F, y(there) - 3.0F, 0.75F, Canvas.WHITE);
        }
        body(canvas, at, car.getViewYRot(canvas.partialTick), car.length(), car.carType().width, 0xFF000000 | car.color(), true);
    }

    /** A car from above: its body, with its windows in it. */
    private void body(Canvas canvas, Vec3 there, float yaw, float length, float width, int color, boolean lit) {
        com.mojang.blaze3d.vertex.PoseStack pose = canvas.graphics.pose();
        pose.pushPose();
        pose.translate(x(there), y(there), 0.0F);
        double own = Math.toDegrees(Mth.atan2(-ahead.x, ahead.z));
        pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees((float) (yaw - own)));
        float l = length * scale;
        float w = width * scale;
        if (lit) {
            Strokes.box(canvas.graphics, -w / 2.0F - 1.0F, -l / 2.0F - 1.0F, w + 2.0F, l + 2.0F, w * 0.34F, 0xFFF2F5F8);
        }
        Strokes.box(canvas.graphics, -w / 2.0F, -l / 2.0F, w, l, w * 0.3F, color);
        Strokes.box(canvas.graphics, -w * 0.38F, -l * 0.2F, w * 0.76F, l * 0.15F, w * 0.08F, 0xFF1B2430);
        Strokes.box(canvas.graphics, -w * 0.36F, l * 0.24F, w * 0.72F, l * 0.1F, w * 0.08F, 0xFF1B2430);
        pose.popPose();
    }

    private void lane(Canvas canvas, CustomCar car, CarAssists assists) {
        Lane lane = assists.lanes().lane();
        if (lane == null || lane.steps.size() < 3 || lane.along.dot(ahead) < 0.4) {
            return;
        }
        LaneKeeper.Doing doing = assists.lanes().doing();
        boolean kept = doing == LaneKeeper.Doing.STEERING || doing == LaneKeeper.Doing.CHANGING;
        List<Vec3> middle = new ArrayList<>();
        List<Double> half = new ArrayList<>();
        Lane.Step first = lane.steps.getFirst();
        middle.add(first.at().subtract(lane.along.scale(16.0)));
        half.add(first.width() / 2.0);
        for (Lane.Step step : lane.steps) {
            middle.add(step.at());
            half.add(step.width() / 2.0);
        }
        Vec3 way = lane.along;
        List<Vec3> lefts = new ArrayList<>();
        for (int i = 0; i < middle.size(); i++) {
            Vec3 to = middle.get(Math.min(i + 1, middle.size() - 1)).subtract(middle.get(Math.max(0, i - 1))).multiply(1.0, 0.0, 1.0);
            way = to.lengthSqr() > 0.01 ? to.normalize() : way;
            lefts.add(leftOf(way));
        }
        double leftmost = lane.left == Lane.Side.DASHES ? 1.0 : 0.0;
        double rightmost = lane.right == Lane.Side.DASHES ? 1.0 : 0.0;
        double run = 0.0;
        double gone = car.odometer() % 5.0;
        for (int i = 0; i + 1 < middle.size(); i++) {
            Vec3 a = middle.get(i);
            Vec3 b = middle.get(i + 1);
            Vec3 la = lefts.get(i);
            Vec3 lb = lefts.get(i + 1);
            double ha = half.get(i);
            double hb = half.get(i + 1);
            quad(canvas, a.add(la.scale(ha * (1.0 + 2.0 * leftmost) + 0.3)), b.add(lb.scale(hb * (1.0 + 2.0 * leftmost) + 0.3)),
                    b.subtract(lb.scale(hb * (1.0 + 2.0 * rightmost) + 0.3)), a.subtract(la.scale(ha * (1.0 + 2.0 * rightmost) + 0.3)), ROAD);
            if (kept && i > 0) {
                float fades = 1.0F - (float) i / middle.size();
                quad(canvas, a.add(la.scale(ha * 0.55)), b.add(lb.scale(hb * 0.55)), b.subtract(lb.scale(hb * 0.55)), a.subtract(la.scale(ha * 0.55)), Math.round(70.0F * fades) << 24 | KEPT & 0xFFFFFF);
            }
            for (int side = 1; side >= -1; side -= 2) {
                Lane.Side what = side > 0 ? lane.left : lane.right;
                if (what == Lane.Side.NOTHING) {
                    continue;
                }
                int color = kept ? KEPT : what == Lane.Side.VERGE ? 0xFF5C6A7C : LINE;
                Vec3 from = a.add(la.scale(side * ha));
                Vec3 till = b.add(lb.scale(side * hb));
                double long_ = from.distanceTo(till);
                if (what != Lane.Side.DASHES) {
                    line(canvas, from, till, 1.3F, color);
                    continue;
                }
                // Dashes, that go by as it does.
                for (double s = -Mth.positiveModulo(run + gone, 5.0); s < long_; s += 5.0) {
                    double s0 = Math.max(0.0, s);
                    double s1 = Math.min(long_, s + 2.6);
                    if (s1 > s0) {
                        line(canvas, from.lerp(till, s0 / long_), from.lerp(till, s1 / long_), 1.1F, color);
                    }
                }
            }
            run += a.distanceTo(b);
        }
    }

    private void spaces(Canvas canvas, ParkAssist park) {
        Space chosen = park.chosen();
        for (Space space : park.doing() == ParkAssist.Doing.LOOKING ? park.spaces() : chosen == null ? List.<Space>of() : List.of(chosen)) {
            double yaw = Math.toRadians(space.yaw());
            Vec3 along = new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw)).scale(space.length() / 2.0);
            Vec3 left = leftOf(along).normalize().scale(Math.min(space.width(), 3.4) / 2.0);
            Vec3[] corners = {space.at().add(along).add(left), space.at().add(along).subtract(left), space.at().subtract(along).subtract(left), space.at().subtract(along).add(left)};
            boolean mine = space == chosen;
            quad(canvas, corners[0], corners[1], corners[2], corners[3], mine ? 0x70308FD0 : 0x30AEBBC9);
            for (int i = 0; i < 4; i++) {
                line(canvas, corners[i], corners[(i + 1) % 4], mine ? 1.5F : 0.8F, mine ? 0xFF4FC3F7 : 0xFF8794A3);
            }
            canvas.icon(Icon.PARK, x(space.at()), y(space.at()), mine ? 11.0F : 8.0F, mine ? Canvas.WHITE : 0xFF8794A3);
        }
        Route route = park.route();
        if (route != null) {
            List<Route.Point> points = route.points;
            int from = Mth.clamp(points.size() - (int) (park.left() / route.length() * points.size()), 0, points.size());
            for (int i = from; i + 1 < points.size(); i++) {
                Route.Point a = points.get(i);
                Route.Point b = points.get(i + 1);
                if (a.gear() == b.gear()) {
                    line(canvas, new Vec3(a.x(), 0.0, a.z()), new Vec3(b.x(), 0.0, b.z()), 1.8F, a.gear() > 0 ? 0xFF6EE7A0 : 0xFFFFB74D);
                }
            }
        }
    }

    /** A space that's tapped is the one to go into. */
    private void tapped(CustomCar car, float x, float y) {
        ParkAssist park = car.assists().park();
        Vec3 there = at.add(ahead.scale((midY - y) / scale)).add(leftOf(ahead).scale((midX - x) / scale));
        Space nearest = null;
        for (Space space : park.spaces()) {
            double away = space.at().subtract(there).horizontalDistance();
            if (away < 2.6 && (nearest == null || away < nearest.at().subtract(there).horizontalDistance())) {
                nearest = space;
            }
        }
        if (nearest != null) {
            park.take(nearest);
        }
    }

    // ---- what's beside it ----

    private static void controls(Canvas canvas, Room room, CustomCar car, boolean across) {
        CarAssists assists = car.assists();
        Cruise cruise = assists.cruise();
        LaneKeeper lanes = assists.lanes();
        ParkAssist park = assists.park();
        boolean mine = car == DriverControls.driving(Minecraft.getInstance());
        CarsClientConfig.SpeedUnit unit = CarsClientConfig.speedUnit();
        float third = across ? room.w() / 3.0F : room.w();
        float cx = room.x() + third / 2.0F;
        // How fast it's going.
        canvas.middle(Component.literal(Long.toString(Math.round(Math.abs(car.displaySpeed()) * unit.perBlockPerTick))), cx, room.y() + 7.0F, third - 6.0F, 2.6F, Canvas.WHITE);
        canvas.middle(Component.translatable(unit.translationKey), cx, room.y() + 29.0F, third - 6.0F, 0.85F, Canvas.GRAY);
        // What it's to go.
        float y = across ? room.y() + 8.0F : room.y() + 42.0F;
        float x = across ? room.x() + third : room.x();
        cx = x + third / 2.0F;
        if (cruise.kind() > 0) {
            boolean on = cruise.isHolding();
            canvas.row(x + 4.0F, y, third - 8.0F, 32.0F, false, mine ? cruise::tap : null);
            canvas.middle(Component.translatable("dash.reikocars.drive.cruise"), cx, y + 4.0F, third - 12.0F, 0.75F, Canvas.GRAY);
            canvas.middle(Component.literal(cruise.setTo() > 0.0 ? Long.toString(Math.round(cruise.setTo() * unit.perBlockPerTick)) : "--"), cx, y + 14.0F, third - 40.0F, 1.6F, on ? Canvas.GREEN : Canvas.GRAY);
            double step = 5.0 / unit.perBlockPerTick;
            canvas.round(Icon.MINUS, x + 13.5F, y + 20.0F, 6.5F, Canvas.RAISED, Canvas.WHITE, mine ? () -> cruise.turn(-step) : null);
            canvas.round(Icon.PLUS, x + third - 13.5F, y + 20.0F, 6.5F, Canvas.RAISED, Canvas.WHITE, mine ? () -> cruise.turn(step) : null);
        }
        y = across ? room.y() + 22.0F : room.y() + 91.0F;
        x = across ? room.x() + third * 2.0F : room.x();
        cx = x + third / 2.0F;
        float apart = lanes.kind() > 0 && park.kind() > 0 ? 14.0F : 0.0F;
        if (lanes.kind() > 0) {
            int color = !lanes.isOn() ? Canvas.RAISED : switch (lanes.doing()) {
                case STEERING, CHANGING -> Canvas.GREEN;
                default -> 0xFF3A5068;
            };
            canvas.round(Icon.LANE, cx - apart, y, 11.0F, color, lanes.isOn() ? Canvas.WHITE : Canvas.DIM, mine ? lanes::toggle : null);
        }
        if (park.kind() > 0) {
            canvas.round(Icon.PARK, cx + apart, y, 11.0F, park.doing() == ParkAssist.Doing.OFF ? Canvas.RAISED : Canvas.BLUE, park.doing() == ParkAssist.Doing.OFF ? Canvas.GRAY : Canvas.WHITE,
                    mine ? park::press : null);
        }
        Component doing = doing(cruise, lanes, park, mine);
        if (across) {
            canvas.middle(doing, room.x() + room.w() / 2.0F, room.bottom() - 26.0F, room.w() - 10.0F, 1.0F, Canvas.WHITE);
        } else {
            canvas.lines(doing, room.x() + 4.0F, room.y() + 108.0F, room.w() - 8.0F, 0.8F, Canvas.WHITE, 3, true);
        }
    }

    /** In a few words. */
    private static Component doing(Cruise cruise, LaneKeeper lanes, ParkAssist park, boolean mine) {
        if (!mine) {
            return Component.translatable("dash.reikocars.drive.drivers");
        }
        String what = switch (park.doing()) {
            case LOOKING -> park.spaces().isEmpty() ? "looking" : "pick";
            case THINKING -> "thinking";
            case PARKING -> park.isWaiting() ? "blocked" : "parking";
            case OFF -> switch (lanes.doing()) {
                case CHANGING -> "changing";
                case STEERING -> cruise.lead() != null ? "follows" : "keeping";
                default -> cruise.lead() != null ? "follows" : cruise.isHolding() ? "holding" : lanes.isOn() && lanes.lane() == null ? "no_lines" : "ready";
            };
        };
        return Component.translatable("dash.reikocars.drive." + what);
    }
}
