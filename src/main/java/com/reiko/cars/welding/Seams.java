package com.reiko.cars.welding;

import com.reiko.cars.chassis.TrailerTest;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomTrailer;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.Metalwork.Half;
import com.reiko.cars.custom.Metalwork.Seam;
import com.reiko.cars.custom.PartPicker;
import com.reiko.cars.custom.PartPicker.Hit;
import com.reiko.cars.custom.PartPicker.Spot;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.TrailerFrame;
import com.reiko.cars.custom.Workpiece;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Where a custom car can be cut and welded: along two seams, one through the pillars that hold its roof up and one right around
 * its middle, each of them in a few bits a hand's breadth to a door's height long. A bit is only there while there's metal at it:
 * a car without a roof has no pillars behind its doors to cut.
 */
public final class Seams {
    /** How far to either side of a pillar's middle its cut goes. */
    private static final float PILLAR = 1.3F;
    /** How far off its line someone can point and still be at a bit, and how far something may be in front of it, in pixels. */
    private static final double NEAR = 3.0;
    private static final double BEHIND = 5.0;

    /** A straight length of seam: from a to b in the car's pixels, on a surface that looks along (nx, ny). */
    public record Bit(float ax, float ay, float az, float bx, float by, float bz, float nx, float ny) {
        public float length() {
            return (float) Math.sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay) + (bz - az) * (bz - az));
        }

        /** Where it is {@code t} of the way along: x, y, z. */
        public float[] at(float t) {
            return new float[] {ax + (bx - ax) * t, ay + (by - ay) * t, az + (bz - az) * t};
        }
    }

    /** One bit of a seam to cut or weld at a time, by its number in {@link Metalwork#cell}. (On a stretched car it's there twice, at both ends of what's been let in.) */
    public record Cell(Seam seam, int index, List<Bit> bits) {
    }

    /** What someone's pointing at: which car or trailer, which bit of which seam, and where on it, in its pixels. */
    public record Aim(Workpiece on, Cell cell, float[] at, Bit bit) {
        /** The car it's on. (Only a car can be cut: what's to weld may be on a trailer.) */
        public CustomCar car() {
            return (CustomCar) on;
        }

        public Entity entity() {
            return (Entity) on;
        }

        public int state() {
            return on.build().work().cell(cell.seam, cell.index);
        }

        public boolean isSmooth() {
            return on.build().work().isSmooth(cell.seam, cell.index);
        }

        public Vec3 inWorld() {
            return Spot.of(entity()).toWorld(at);
        }

        /** Away from the car, there. */
        public Vec3 out() {
            return Spot.of(entity()).turned(bit.nx, bit.ny, 0.0);
        }
    }

    private Seams() {
    }

    // ---------------------------------------------------------------- which bits there are

    /** Whether there's metal at bit {@code index} of {@code seam}. */
    private static boolean exists(FrameKind frame, Build build, Seam seam, int index) {
        if (frame.farm || frame.isHalf() || frame.bike && seam != Seam.JOINTS) { // (a motorcycle's welded together, but never cut up)
            return false;
        }
        if (seam == Seam.JOINTS) { // (once it's been cut up, nobody'd know which were which)
            return frame.design() != null && frame.design().ends(index) > 1;
        }
        if (seam == Seam.ROOF) {
            CustomPart windshield = build.part(PartSlot.WINDSHIELD);
            return index / 2 < frame.posts().length && windshield != null && !windshield.isLowWindshield() && (index < 2 || build.isCovered());
        }
        if (!frame.comesApart()) {
            return false;
        }
        boolean door = build.has(index < 4 ? PartSlot.DOOR_FL : PartSlot.DOOR_FR);
        return index < 8 && switch (index % 4) {
            case 0 -> true;
            case 3 -> build.isCovered();
            default -> door;
        };
    }

    /** The numbers of all the bits {@code seam} has on a car like this. */
    public static List<Integer> indexes(FrameKind frame, Build build, Seam seam) {
        List<Integer> out = new ArrayList<>();
        for (int i = seam != Seam.JOINTS ? Seam.CELLS : frame.design() == null ? 0 : frame.design().joints.size(); --i >= 0;) {
            if (exists(frame, build, seam, i)) {
                out.addFirst(i);
            }
        }
        return out;
    }

    /** Whether any of {@code seam} is cut and not welded up. */
    public static boolean isOpen(FrameKind frame, Build build, Seam seam) {
        return build.work().isOpen(seam) && indexes(frame, build, seam).stream().anyMatch(i -> build.work().cell(seam, i) == Metalwork.CUT);
    }

    /** Whether it's cut all the way through, so what's on either side of it can be moved. */
    public static boolean isThrough(FrameKind frame, Build build, Seam seam) {
        if (!build.work().isOpen(seam)) {
            return false;
        }
        List<Integer> cells = indexes(frame, build, seam);
        return !cells.isEmpty() && cells.stream().allMatch(i -> build.work().cell(seam, i) == Metalwork.CUT);
    }

    public static boolean isThrough(CustomCar car, Seam seam) {
        return isThrough(car.frame(), car.build(), seam);
    }

    // ---------------------------------------------------------------- where they are

    public static List<Cell> of(Layout layout) {
        List<Cell> out = new ArrayList<>();
        for (Seam seam : Seam.values()) {
            out.addAll(of(layout, seam));
        }
        return out;
    }

    /** The numbers of all the joints there are to weld on {@code trailer}: none, unless its frame's to somebody's own design. */
    public static List<Integer> joints(TrailerFrame trailer) {
        return trailer.test() == null ? List.of() : java.util.stream.IntStream.range(0, trailer.test().welds.size()).boxed().toList();
    }

    public static List<Cell> of(Layout layout, Seam seam) {
        FrameKind frame = layout.frame;
        List<Cell> out = new ArrayList<>();
        if (layout.trailer != null && seam == Seam.JOINTS) {
            for (int index : joints(layout.trailer)) {
                TrailerTest.Weld weld = layout.trailer.test().welds.get(index);
                List<Bit> bits = new ArrayList<>();
                for (int side = weld.twice() ? -1 : 1; side <= 1; side += 2) {
                    // (All round it, so it's found from whichever side someone gets at it.)
                    for (int i = weld.round() ? 0 : 1; i < 4; i += weld.round() ? 1 : 2) {
                        float[] a = weld.corner(i, 0.0F, 0.0F, side);
                        float[] b = weld.corner((i + 1) % 4, 0.0F, 0.0F, side);
                        float nx = (a[0] + b[0]) / 2.0F - weld.at()[0] * side;
                        float ny = (a[1] + b[1]) / 2.0F - weld.at()[1];
                        float length = (float) Math.sqrt(nx * nx + ny * ny);
                        bits.add(new Bit(a[0], a[1], a[2], b[0], b[1], b[2], length < 0.1F ? side * 0.7F : nx / length, length < 0.1F ? 0.7F : ny / length));
                    }
                }
                out.add(new Cell(seam, index, bits));
            }
            return out;
        }
        if (frame == null) {
            return out;
        }
        float[][] section = frame.section();
        for (int index : indexes(frame, layout.build, seam)) {
            List<Bit> bits = new ArrayList<>();
            if (seam == Seam.JOINTS) {
                // (The same joint on both sides is one to weld: nobody wants to do it all twice.)
                com.reiko.cars.chassis.FrameDesign.Joint joint = frame.design().joints.get(index);
                float up = layout.rise(joint.pz() + frame.origin);
                for (int side = -1; side <= (joint.isMiddle() ? -1 : 1); side += 2) {
                    float x = joint.px() * side;
                    float z = joint.pz() + frame.origin;
                    bits.add(new Bit(x, joint.py() + up, z - 0.4F, x, joint.py() + up, z + 0.4F, joint.isMiddle() ? 0.0F : side * 0.8F, joint.isMiddle() ? 1.0F : 0.6F));
                }
            } else if (seam == Seam.ROOF) {
                float side = index % 2 == 0 ? -1.0F : 1.0F;
                float[] post = frame.posts()[index / 2];
                float up = post[1] + layout.rise(post[2]);
                float lean = (section[6][1] - section[7][1]) / Math.max(1.0F, section[7][0] - section[6][0]);
                float length = (float) Math.sqrt(1.0F + lean * lean);
                bits.add(new Bit(side * post[0], up, post[2] - PILLAR, side * post[0], up, post[2] + PILLAR, side / length, lean / length));
            } else {
                float side = index < 4 ? -1.0F : 1.0F;
                float high = layout.build.has(PartSlot.ROOF, "roof_high") ? 5.6F : 0.0F;
                List<float[]> line = new ArrayList<>(); // {half the width, height}
                int[] ends = {1, 3, 6, 7, 8};
                for (int i = ends[index % 4]; i <= ends[index % 4 + 1]; i++) {
                    line.add(new float[] {section[i][1], section[i][0] + (i == 8 ? high : 0.0F)});
                }
                if (index % 4 == 3) {
                    line.add(new float[] {0.0F, section[8][0] + high});
                }
                for (float z : frame.stretch() > 0 ? new float[] {frame.cut(), frame.cut() + frame.stretch()} : new float[] {frame.cut()}) {
                    float up = layout.rise(z);
                    for (int i = 0; i + 1 < line.size(); i++) {
                        float[] a = line.get(i);
                        float[] b = line.get(i + 1);
                        float dx = b[0] - a[0];
                        float dy = b[1] - a[1];
                        float length = Math.max(0.01F, (float) Math.sqrt(dx * dx + dy * dy));
                        bits.add(new Bit(side * a[0], a[1] + up, z, side * b[0], b[1] + up, z, side * dy / length, -dx / length));
                    }
                }
            }
            out.add(new Cell(seam, index, bits));
        }
        return out;
    }

    // ---------------------------------------------------------------- pointing at one

    /** The custom car {@code player} is looking at, near enough to work on, or null. */
    @Nullable
    public static CustomCar carAt(Player player) {
        return at(player) instanceof CustomCar car ? car : null;
    }

    /** The same, or a trailer that somebody's drawn. */
    @Nullable
    static Workpiece at(Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 way = player.getLookAngle();
        double reach = reach(player);
        Workpiece out = null;
        double best = Double.MAX_VALUE;
        for (Entity each : near(player, eye, reach)) {
            Workpiece car = (Workpiece) each;
            List<Hit> hits = PartPicker.along(each, car.layout(), eye, way, reach);
            if (!hits.isEmpty() && hits.getFirst().distance() < best) {
                best = hits.getFirst().distance();
                out = car;
            }
        }
        return out;
    }

    /** What there may be to work on round here: custom cars, and trailers on frames of somebody's own. */
    private static List<Entity> near(Player player, Vec3 eye, double reach) {
        return player.level().getEntitiesOfClass(Entity.class, new AABB(eye, eye).inflate(reach + 6.0), each -> each instanceof CustomCar || each instanceof CustomTrailer trailer && trailer.frame().design != null);
    }

    private static double reach(Player player) {
        Vec3 eye = player.getEyePosition();
        double reach = player.blockInteractionRange() + 0.5;
        HitResult wall = player.level().clip(new ClipContext(eye, eye.add(player.getLookAngle().scale(reach)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return wall.getType() == HitResult.Type.MISS ? reach : wall.getLocation().distanceTo(eye) + 0.05;
    }

    /** The bit of a seam nearest to where {@code player} is looking, of the ones {@code wanted}: on the side they're on, and close to the line. Or null. */
    @Nullable
    public static Aim aim(Player player, Predicate<Aim> wanted) {
        if (player.isPassenger() || player.isSpectator()) {
            return null;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 way = player.getLookAngle();
        double reach = reach(player);
        Aim out = null;
        double best = Double.MAX_VALUE;
        for (Entity each : near(player, eye, reach)) {
            if (each instanceof CustomCar is && (is.frame().bike && is.frame().design() == null || is.frame().farm || is.frame().isHalf())) {
                continue;
            }
            Workpiece car = (Workpiece) each;
            Spot spot = Spot.of(each);
            Vec3 from = spot.toModel(eye);
            Vec3 along = spot.turn(way);
            List<Hit> hits = PartPicker.along(each, car.layout(), eye, way, reach);
            double wall = hits.isEmpty() ? Double.MAX_VALUE : hits.getFirst().distance() * 16.0 + BEHIND;
            for (Cell cell : of(car.layout())) {
                for (Bit bit : cell.bits) {
                    double[] near = nearest(from, along, bit);
                    if (near[0] > NEAR || near[1] > Math.min(wall, reach * 16.0) || near[0] + near[1] * 0.02 >= best) {
                        continue;
                    }
                    Aim aim = new Aim(car, cell, bit.at((float) near[2]), bit);
                    if (wanted.test(aim)) {
                        best = near[0] + near[1] * 0.02;
                        out = aim;
                    }
                }
            }
        }
        return out;
    }

    /** How close a line of sight comes to {@code bit}, how far along the line that is, and how far along the bit (0 to 1). */
    private static double[] nearest(Vec3 from, Vec3 along, Bit bit) {
        Vec3 a = new Vec3(bit.ax, bit.ay, bit.az);
        Vec3 span = new Vec3(bit.bx, bit.by, bit.bz).subtract(a);
        Vec3 gap = from.subtract(a);
        double b = along.dot(span);
        double c = span.lengthSqr();
        double d = along.dot(gap);
        double e = span.dot(gap);
        double below = c - b * b;
        double t = Math.clamp(below < 1.0E-6 ? 0.5 : (e - b * d) / below, 0.0, 1.0);
        double s = Math.max(0.0, a.add(span.scale(t)).subtract(from).dot(along));
        t = Math.clamp(from.add(along.scale(s)).subtract(a).dot(span) / Math.max(1.0E-6, c), 0.0, 1.0);
        s = Math.max(0.0, a.add(span.scale(t)).subtract(from).dot(along));
        return new double[] {from.add(along.scale(s)).distanceTo(a.add(span.scale(t))), s, t};
    }

    /** Whether it's one car, all in one piece: not a half, nor a motorcycle, nor a tractor. */
    public static boolean isWhole(CustomCar car) {
        return !car.frame().bike && !car.frame().farm && car.frame().form.half() == Half.WHOLE;
    }
}
