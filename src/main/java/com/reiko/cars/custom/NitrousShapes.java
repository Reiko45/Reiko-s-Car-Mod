package com.reiko.cars.custom;

import com.reiko.cars.custom.FrameKind.EngineSize;
import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.nitrous.BottleShape;
import com.reiko.cars.nitrous.LineSize;
import com.reiko.cars.nitrous.NitrousSystems;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.Nullable;

/**
 * What nitrous that's built by hand looks like: bottles as big as they've been rolled, side by side; a nozzle, a plate or one nozzle to a cylinder on whatever
 * engine it is, with its solenoids on a bracket beside it; and the lines from one to the other, whatever car they're in.
 *
 * <p>All in model pixels. A bottle's zero is the middle of it, with its valve to the front; a stage's is where its nozzle goes into the side of an intake. The
 * shapes themselves are in {@code tools/models/custom_nitrous.py}, which has the same numbers.
 */
public final class NitrousShapes {
    /** How big across and how long a bottle's shape is made, how much of each end of it isn't stretched, and from its middle down to its cradle's foot. */
    private static final float ACROSS = 2.88F;
    private static final float LONG = 8.0F;
    private static final float END = 1.35F;
    private static final float FOOT = ACROSS * 0.5F + 0.35F;
    /** How far a valve's fitting is in front of the neck it's on, and how long a siphon's made. */
    private static final float FITTING = 1.28F;
    private static final float SIPHON = 6.7F;
    /** Where a stage's solenoids stand on its bracket: how far out, how high, and how far to the front or the back. */
    private static final float[] SOLENOID = {1.5F, -0.2F, 0.52F};
    /** Where the middle of its nozzle is. */
    private static final float[] NOZZLE = {0.42F, 0.18F};
    /** Half as wide and half as long as a plate is made, how thick it is, and how far from the middle of a plate a stage's zero is. */
    private static final float[] PLATE = {1.8F, 1.5F};
    private static final float THICK = 0.26F;
    private static final float BESIDE = PLATE[0] + 0.26F;
    /** Where the blocks are that share it out between the cylinders, and how high the pipes from them go before they come down again. */
    private static final float BLOCK_X = 1.02F;
    private static final float BLOCK_Y = 1.32F;
    /** The room a bracket takes up along an engine, and how much higher it stands on one with a row of cylinders on each side. */
    private static final float BRACKET = 2.25F;
    private static final float OVER = 1.45F;
    /** How far to the side of a car the line goes along under its floor. */
    private static final float OUT = 5.6F;
    private static final int KEPT = 400;
    private static final Map<Rolled, PartMesh> ROLLED = new ConcurrentHashMap<>();

    private NitrousShapes() {
    }

    // ---- bottles ----

    private record Rolled(PartMesh mesh, float across, float far) {
    }

    /** {@code mesh}, that's round a bottle, on one that's so far across and that long: its ends only move, and what's between them stretches. */
    private static PartMesh rolled(PartMesh mesh, float across, float far) {
        if (ROLLED.size() > KEPT) {
            ROLLED.clear();
        }
        return ROLLED.computeIfAbsent(new Rolled(mesh, across, far), key -> {
            PartMesh.Maker out = new PartMesh.Maker(mesh);
            float big = across / ACROSS;
            float in = LONG * 0.5F - END;
            for (int face = 0; face < mesh.faces; face++) {
                for (int i = 0; i < 4; i++) {
                    int c = face * 12 + i * 3;
                    float z = mesh.corners[c + 2];
                    z = Math.abs(z) >= in ? Math.signum(z) * ((Math.abs(z) - LONG * 0.5F) * Math.min(1.0F, big) + far * 0.5F) : z * (far * 0.5F - END * Math.min(1.0F, big)) / in;
                    out.corner(new float[] {mesh.corners[c] * big, mesh.corners[c + 1] * big, z}, mesh.uvs[face * 8 + i * 2], mesh.uvs[face * 8 + i * 2 + 1]);
                }
                out.face(mesh, face, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
            return out.make(mesh.plate);
        });
    }

    private static float across(BottleShape shape) {
        return (float) (shape.across() * BottleShape.PIXEL);
    }

    private static float far(BottleShape shape) {
        return (float) (shape.length() * BottleShape.PIXEL);
    }

    /** How big a valve is on bottles that size: they come in three or four sizes, not in every one. */
    private static float valve(BottleShape shape) {
        return Math.clamp((float) Math.sqrt(across(shape) / ACROSS), 0.8F, 1.1F);
    }

    /** How far to the right of the middle of the row each bottle is. */
    private static List<Float> row(BottleShape shape) {
        List<Float> out = new ArrayList<>();
        for (int i = 0; i < shape.count(); i++) {
            out.add((i - (shape.count() - 1) * 0.5F) * (across(shape) + BottleShape.GAP));
        }
        return out;
    }

    /** The bottles themselves, with nothing in them, about the middle of the row. */
    static List<FuelShapes.Bit> bottles(Fitted built) {
        BottleShape shape = BottleShape.of(built);
        PartMesh mesh = rolled(PartMesh.of(built.part().id(), "one"), across(shape), far(shape));
        return row(shape).stream().map(x -> new FuelShapes.Bit(null, mesh, x, 0.0F, 0.0F, false, false)).toList();
    }

    private static List<FuelShapes.Bit> onBottles(Fitted built, PartSlot slot, Fitted part) {
        BottleShape shape = BottleShape.of(built);
        PartMesh one = PartMesh.of(part.part().id(), "one");
        float big = valve(shape);
        PartMesh mesh = switch (slot) {
            case BOTTLE_WARMER -> rolled(one, across(shape), far(shape));
            case SIPHON -> FuelShapes.shaped(one, big, Math.min(1.0F, across(shape) / ACROSS), Math.min(1.0F, (far(shape) - 0.6F) / SIPHON));
            default -> FuelShapes.shaped(one, big, big, big);
        };
        float z = slot == PartSlot.BOTTLE_WARMER ? 0.0F : -far(shape) * 0.5F;
        return row(shape).stream().map(x -> new FuelShapes.Bit(slot, mesh, x, 0.0F, z, false, false)).toList();
    }

    // ---- what sprays it ----

    /** How a stage sits on an engine: how far out its bracket is, how high, how far back, and how big that is on one that's short. */
    private record Seat(float x, float y, float z, float big) {
    }

    private static final Seat STAND = new Seat(0.0F, 0.0F, 0.0F, 1.0F);

    /** Where the bracket of stage number {@code index} is, from the middle of the top of its engine: the first in the middle, and one either side of it. */
    private static Seat seat(CustomPart stage, @Nullable Fitted intake, CustomPart engine, int index) {
        float half = FrameKind.engine(engine).half();
        float apart = Math.min(BRACKET, (2.0F * half - 0.2F) / 3.0F);
        boolean wide = TurboShapes.isWide(engine);
        float x = intake == null ? 1.2F : intake.part().isFuelCase() ? 1.9F : Math.clamp(PartMesh.of(intake.part().id(), "one").max[0], 1.0F, 2.2F);
        if (stage.is("nosstage_plate")) {
            x = Math.max(x, plate(half)[0] * PLATE[0] + 0.3F);
        }
        return new Seat(x + (stage.is("nosstage_direct") ? 0.7F : 0.0F), wide ? OVER : 0.55F, (index == 0 ? 0.0F : index == 1 ? -apart : apart), Math.min(1.0F, apart / BRACKET));
    }

    /** How much bigger than it's made a plate is each way, under an intake on an engine half that long. */
    private static float[] plate(float half) {
        return new float[] {1.14F, Math.clamp(half * 0.62F / PLATE[1], 0.9F, 1.9F)};
    }

    private static PartMesh sized(CustomPart part, String model, float big) {
        return FuelShapes.shaped(PartMesh.of(part.id(), model), big, big, big);
    }

    /** All there is of a stage but what's in it: on {@code engine}, or on a stand for null. */
    static List<FuelShapes.Bit> stage(Fitted built, @Nullable Fitted intake, @Nullable CustomPart engine, int index) {
        CustomPart part = built.part();
        List<FuelShapes.Bit> out = new ArrayList<>();
        Seat seat = engine == null ? STAND : seat(part, intake, engine, index);
        out.add(new FuelShapes.Bit(null, sized(part, "base", seat.big), seat.x, seat.y, seat.z, false, false));
        if (part.is("nosstage_plate")) {
            float[] big = engine == null ? new float[] {1.0F, 1.0F} : plate(FrameKind.engine(engine).half());
            // (One on top of another, if there's more than one: each a bit bigger than what's on it.)
            float lip = 1.0F + 0.05F * (2 - index);
            out.add(new FuelShapes.Bit(null, FuelShapes.shaped(PartMesh.of(part.id(), "plate"), big[0] * (engine == null ? 1.0F : lip), engine == null ? 1.0F : 0.8F, big[1] * (engine == null ? 1.0F : lip)),
                    engine == null ? -BESIDE : 0.0F, engine == null ? -0.3F : index * THICK * 0.8F - 0.05F, 0.0F, false, false));
        } else if (part.is("nosstage_direct")) {
            for (float[] at : ports(engine)) {
                out.add(new FuelShapes.Bit(null, PartMesh.of(part.id(), "unit"), at[0] - NOZZLE[0] * at[3], at[1], at[2], at[3] < 0.0F, false));
            }
            out.add(new FuelShapes.Bit(null, pipes(seat, engine), 0.0F, 0.0F, 0.0F, false, false));
        }
        return out;
    }

    /** Where the nozzle for each cylinder is, and which way it's looking from (1 from the right). */
    private static List<float[]> ports(@Nullable CustomPart engine) {
        List<float[]> out = new ArrayList<>();
        if (engine == null) { // (on a stand, it's as if for an ordinary four)
            for (float z : new float[] {-2.4F, -0.8F, 0.8F, 2.4F}) {
                out.add(new float[] {-0.13F, 0.3F, z, 1.0F});
            }
            return out;
        }
        for (float[] at : FuelShapes.cylinders(engine).at()) {
            float side = at[0] < -0.01F ? -1.0F : 1.0F;
            out.add(new float[] {at[0] + side * (Math.abs(at[0]) > 0.01F ? 0.85F : 1.35F), 0.55F, at[1] + 0.42F, side});
        }
        return out;
    }

    /** The little pipes from the blocks on a bracket, over the top, and down to every one of those. */
    private static PartMesh pipes(Seat seat, @Nullable CustomPart engine) {
        List<List<float[]>> ways = new ArrayList<>();
        float from = seat.x + BLOCK_X * seat.big;
        float top = seat.y + BLOCK_Y * seat.big;
        for (float[] at : ports(engine)) {
            float s = at[2] > seat.z ? 1.0F : -1.0F; // (from the block on that side of the bracket)
            float over = Math.max(top + 0.45F, at[1] + 0.7F);
            ways.add(List.of(new float[] {from, top, seat.z + s * SOLENOID[2] * seat.big}, new float[] {from - 0.1F, over, seat.z + s * SOLENOID[2] * seat.big},
                    new float[] {at[0], over, at[2] + 0.1F}, new float[] {at[0], at[1] + 0.12F, at[2]}));
        }
        return TurboShapes.swept("nosline_hard", 0.065F, ways);
    }

    private static List<FuelShapes.Bit> onStage(Fitted built, @Nullable Fitted intake, @Nullable CustomPart engine, int index, PartSlot slot, Fitted part) {
        Seat seat = engine == null ? STAND : seat(built.part(), intake, engine, index);
        if (slot == PartSlot.STAGE_JETS) {
            boolean dry = NitrousSystems.isDry(built.part());
            float[] at = built.part().is("nosstage_plate") ? new float[] {0.12F, -0.17F} : built.part().is("nosstage_direct") ? new float[] {BLOCK_X, 0.45F} : NOZZLE;
            return List.of(new FuelShapes.Bit(slot, sized(part.part(), dry ? "dry" : "in", seat.big), seat.x + at[0] * seat.big, seat.y + at[1] * seat.big, seat.z, false, false));
        }
        float z = slot == PartSlot.NITROUS_SOLENOID ? -SOLENOID[2] : SOLENOID[2];
        return List.of(new FuelShapes.Bit(slot, sized(part.part(), "one", seat.big), seat.x + SOLENOID[0] * seat.big, seat.y + SOLENOID[1] * seat.big, seat.z + z * seat.big, false, false));
    }

    // ---- either ----

    /** {@code built} itself, whichever it is, on an Engine Stand. */
    static List<FuelShapes.Bit> onStand(Fitted built) {
        return built.part().isOwnBottle() ? bottles(built) : stage(built, null, null, 0);
    }

    /** What {@code part} looks like at {@code slot} in {@code built}, on an Engine Stand. */
    static List<FuelShapes.Bit> inside(Fitted built, PartSlot slot, Fitted part) {
        return built.part().isOwnBottle() ? onBottles(built, slot, part) : onStage(built, null, null, 0, slot, part);
    }

    /** Bottles and all that's on them, in a car: a siphon's inside, where nobody sees it. */
    static List<FuelShapes.Bit> all(Fitted built) {
        List<FuelShapes.Bit> out = new ArrayList<>(bottles(built));
        built.inside().slots().stream().filter(slot -> slot != PartSlot.SIPHON).forEach(slot -> out.addAll(onBottles(built, slot, built.inside().get(slot))));
        return out;
    }

    /** A stage and all that's on it, on {@code engine}. */
    static List<FuelShapes.Bit> all(Fitted built, @Nullable Fitted intake, CustomPart engine, int index) {
        List<FuelShapes.Bit> out = new ArrayList<>(stage(built, intake, engine, index));
        built.inside().slots().forEach(slot -> out.addAll(onStage(built, intake, engine, index, slot, built.inside().get(slot))));
        return out;
    }

    // ---- where bottles go in a car ----

    /** Where the middle of a row of bottles is in {@code frame}, or null if there's nowhere for one. */
    @Nullable
    static Place bottlesAt(FrameKind frame, Fitted bottles) {
        List<Place> spots = frame.places(PartSlot.NITROUS.id());
        if (spots.isEmpty()) {
            return null;
        }
        BottleShape shape = BottleShape.of(bottles);
        return new Place("one", shape.middle(frame), spots.getFirst().y() + FOOT * across(shape) / ACROSS, BottleShape.front(frame) + BottleShape.VALVE + far(shape) * 0.5F, false, false);
    }

    /** How wide, how high and how long a row of bottles is from the middle of it, for an Engine Stand to hold it by. */
    public static float half(Fitted bottles) {
        return far(BottleShape.of(bottles)) * 0.5F;
    }

    // ---- the lines ----

    /** How thick a line that size looks, from its middle: a bit thicker than it is, or there'd be no seeing it. */
    private static float thick(Fitted lines) {
        return 0.09F + 0.02F * LineSize.dash(lines.setting());
    }

    /** The lines on {@code build}: out of every bottle into one, along under the floor to the engine, up beside that and on to every stage, and to a purge. They're where they go on the car already. */
    static PartMesh lines(FrameKind frame, Build build, Fitted lines) {
        Place at = frame.places("engine").getFirst();
        CustomPart engine = build.part(PartSlot.ENGINE);
        EngineSize size = FrameKind.engine(engine);
        float turn = at.turned() ? -1.0F : 1.0F;
        float r = thick(lines);
        List<List<float[]>> ways = new ArrayList<>();
        List<float[]> way = new ArrayList<>();

        Fitted bottles = build.get(PartSlot.NITROUS);
        Place row = bottles == null ? null : bottlesAt(frame, bottles);
        List<Place> kits = frame.places(PartSlot.NITROUS.id());
        float side = turn * OUT * (at.turned() ? 1.12F : 1.0F); // (clear of what fuel goes along the left in)
        float low = frame.floor - 0.35F;
        if (row != null) {
            BottleShape shape = BottleShape.of(bottles);
            float mouth = row.z() - far(shape) * 0.5F - FITTING * valve(shape);
            float across = mouth - 0.45F;
            List<Float> each = row(shape);
            for (float x : each) {
                ways.add(List.of(new float[] {row.x() + x, row.y(), mouth + 0.2F}, new float[] {row.x() + x, row.y(), across}));
            }
            float near = row.x() + (turn > 0.0F ? each.getLast() : each.getFirst());
            float far = row.x() + (turn > 0.0F ? each.getFirst() : each.getLast());
            way.add(new float[] {far, row.y(), across});
            if (Math.abs(near - side) > 0.4F) {
                way.add(new float[] {side, row.y(), across});
            }
            way.add(new float[] {side, low, across});
        } else {
            way.add(new float[] {side, low, kits.isEmpty() ? 0.0F : kits.getFirst().z()});
        }

        // Along to the back of the engine, up behind that, and forward past every stage's solenoid.
        float top = at.y() + size.top() + com.reiko.cars.blower.Blowers.raises(build.part(PartSlot.BOOST));
        float back = at.z() + turn * (size.half() + 1.1F);
        Fitted intake = build.get(PartSlot.INTAKE);
        List<float[]> feeds = new ArrayList<>();
        for (int i = 0; i < PartSlot.STAGES.size(); i++) {
            Fitted stage = build.get(PartSlot.STAGES.get(i));
            if (stage != null) {
                Seat seat = seat(stage.part(), intake, engine, i);
                feeds.add(new float[] {seat.x + (SOLENOID[0] + 0.62F) * seat.big, seat.y, seat.z - SOLENOID[2] * seat.big});
            }
        }
        float run = feeds.stream().map(feed -> feed[0]).max(Float::compare).orElse(2.6F) + 0.45F;
        float high = feeds.isEmpty() ? 0.9F : feeds.getFirst()[1];
        way.add(new float[] {side, low, back});
        way.add(new float[] {at.x() + run * turn, top + high, back});
        float front = feeds.stream().map(feed -> feed[2]).min(Float::compare).orElse(size.half() - 0.5F);
        way.add(new float[] {at.x() + run * turn, top + high, at.z() + front * turn});
        ways.add(way);
        for (float[] feed : feeds) {
            ways.add(List.of(new float[] {at.x() + run * turn, top + feed[1], at.z() + feed[2] * turn}, new float[] {at.x() + (feed[0] - 0.25F) * turn, top + feed[1], at.z() + feed[2] * turn}));
        }

        // And from the back of the engine to wherever it's let out in a cloud.
        Fitted purge = build.get(PartSlot.PURGE);
        if (purge != null && !at.turned()) {
            for (Place out : frame.places(purge(purge.part()))) {
                float down = purge.part().stat("purge") == 2.0F ? 0.0F : 0.5F;
                float in = purge.part().stat("purge") == 2.0F ? -Math.signum(out.x()) * 0.6F : 0.0F;
                float z = Math.max(back, at.z() + size.half() + 0.6F);
                ways.add(List.of(new float[] {at.x() + run, top + high, back}, new float[] {at.x() + run, Math.min(top + high + 0.3F, out.y() - 0.8F), z},
                        new float[] {out.x() + in, Math.min(top + high + 0.3F, out.y() - 0.8F), (z + out.z()) * 0.5F}, new float[] {out.x() + in, out.y() - down, out.z()}));
            }
        }
        return TurboShapes.swept(lines.part().id(), r, ways);
    }

    /** What the places are called that {@code purge} comes out at. */
    public static String purge(CustomPart purge) {
        return purge.stat("purge") == 2.0F ? "purge_fender" : purge.stat("purge") == 3.0F ? "purge_tower" : PartSlot.PURGE.id();
    }

    /** How far the end of the pipe is from the zero of {@code purge}, and which way it blows: out to its own side, up, and back. */
    public static float[][] nozzle(CustomPart purge) {
        return purge.stat("purge") == 2.0F ? new float[][] {{0.62F, 0.0F, 0.0F}, {1.0F, 0.12F, 0.1F}} : purge.stat("purge") == 3.0F ? new float[][] {{0.0F, 3.5F, 0.0F}, {0.05F, 1.0F, 0.0F}}
                : new float[][] {{0.35F, 1.2F, 0.0F}, {0.35F, 0.94F, 0.0F}};
    }
}
