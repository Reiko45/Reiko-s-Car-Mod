package com.reiko.cars.custom;

import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.FrameKind.EngineSize;
import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.fuel.FuelSizes;
import com.reiko.cars.fuel.FuelSystems;
import com.reiko.cars.fuel.TankShape;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.Nullable;

/**
 * What fuel systems that are built by hand look like: a carburetor's barrels, an injector over every cylinder of whatever engine it's on, a pump's rotor as big as
 * it was cut, tanks as long and as wide as they were welded, and the lines from one to the next, whatever car it is.
 *
 * <p>All in model pixels. An intake's zero is the middle of the top of its engine: x to the right of that, y up, z to its back. The shapes themselves are in
 * {@code tools/models/custom_fuel.py}, which has the same numbers.
 */
public final class FuelShapes {
    /** How big a throat's, a throttle's and a rotor's shape is made, in millimeters. */
    private static final double THROAT = 34.0;
    private static final double PLATE = 50.0;
    private static final double ROTOR = 28.0;
    /** Half as long as the engine is that manifolds, rails and rows of throttles are made for, and how far those go either way. */
    private static final float MADE_FOR = 3.8F;
    private static final float LONG = 3.3F;
    /** How far out from the middle of an engine that has cylinders on both sides each row of them is. */
    private static final float ROW = 1.35F;
    /** How big a float bowl and a squirter are on a carburetor that's only for one cylinder. */
    private static final float SMALL = 0.62F;
    /** And how big injectors are, so that the rail on them isn't in the way of a hood; and how high they stand then. */
    private static final float INJECTOR = 0.85F;
    private static final float STANDS = 0.98F * INJECTOR;
    /** Where the middle of a manifold's pipe is, and where its throttle bolts on. */
    private static final float PIPE_Y = 1.02F;
    private static final float FLANGE = -3.46F;

    private static final int KEPT = 600;
    private static final Map<Shaped, PartMesh> SHAPED = new ConcurrentHashMap<>();
    private static final Map<Tank, PartMesh> TANKS = new ConcurrentHashMap<>();

    private FuelShapes() {
    }

    /** One bit of a carburetor, an injection or a pump: what it's in (null for the body itself), and where, from that body's zero; the other way over, or turned about, if it is. */
    record Bit(@Nullable PartSlot in, PartMesh mesh, float x, float y, float z, boolean mirrored, boolean turned) {
    }

    // ---- the cylinders it feeds ----

    /** Where each cylinder of an engine is, and how long that is for a manifold; on a stand, it's as if for an ordinary four. */
    private record Cylinders(List<float[]> at, List<Float> rows, float longer) {
        boolean isWide() {
            return rows.size() > 1;
        }
    }

    private static Cylinders cylinders(@Nullable CustomPart engine) {
        EngineSize size = engine == null ? null : FrameKind.engine(engine);
        float half = size == null ? MADE_FOR : size.half();
        int count = engine == null ? 4 : Math.max(1, (int) engine.stat("cylinders", 4.0F));
        List<Float> rows = engine != null && TurboShapes.isWide(engine) && count > 1 ? List.of(-ROW, ROW) : List.of(0.0F);
        int each = Math.max(1, (count + rows.size() - 1) / rows.size());
        float step = 1.7F * half / each;
        List<float[]> at = new ArrayList<>();
        for (float row : rows) {
            for (int i = 0; i < each; i++) {
                at.add(new float[] {row, (i - (each - 1) * 0.5F) * step});
            }
        }
        return new Cylinders(at, rows, half / MADE_FOR);
    }

    /** The side of an engine what's at {@code x} looks out to: the left, on one with a single row. */
    private static float side(float x) {
        return x > 0.01F ? 1.0F : -1.0F;
    }

    // ---- carburetors and injection ----

    /** Where the barrels are in a carburetor that has more than one of them in a body, how far each body goes either way of its middle, where those are, and how high. */
    private record Body(float[] barrels, float[] deep, float x, float z, float[] at, float high, float base) {
    }

    private static final Body SINGLE = new Body(new float[] {0.0F}, new float[] {0.0F}, 0.85F, 0.9F, new float[] {0.0F}, 1.5F, 1.4F);
    private static final Body DOUBLE = new Body(new float[] {-0.72F, 0.72F}, new float[] {0.0F}, 1.45F, 0.9F, new float[] {0.0F}, 1.6F, 1.5F);
    private static final Body FOUR = new Body(new float[] {-0.72F, 0.72F}, new float[] {-0.75F, 0.75F}, 1.45F, 1.6F, new float[] {0.0F}, 1.7F, 2.4F);
    private static final Body SIXPACK = new Body(new float[] {-0.68F, 0.68F}, new float[] {0.0F}, 1.35F, 0.8F, new float[] {-2.35F, 0.0F, 2.35F}, 1.7F, 3.5F);
    private static final Body THROTTLES = new Body(new float[] {-0.72F, 0.72F}, new float[] {0.0F}, 1.45F, 0.95F, new float[] {0.0F}, 1.6F, 1.5F);

    /** Null for what has one for each cylinder, or a manifold. */
    @Nullable
    private static Body body(CustomPart part) {
        return switch (part.id()) {
            case "carb_single" -> SINGLE;
            case "carb_double" -> DOUBLE;
            case "carb_four" -> FOUR;
            case "carb_sixpack" -> SIXPACK;
            case "injection_throttle_body" -> THROTTLES;
            default -> null;
        };
    }

    private static boolean isEach(CustomPart part) {
        return part.is("carb_each") || part.is("injection_throttles");
    }

    /** How high the way in is on one that has them for each cylinder. */
    private static float top(CustomPart part) {
        Body body = body(part);
        return body != null ? body.high : part.is("carb_each") ? 1.6F : 1.42F;
    }

    /** What a short engine takes off the length of a body that's longer than it. */
    private static float squeeze(Body body, @Nullable CustomPart engine) {
        return engine == null ? 1.0F : Math.min(1.0F, FrameKind.engine(engine).half() / body.base);
    }

    /** All there is of {@code built} on {@code engine}, or on a stand for null; in a car, without what's behind something else. */
    static List<Bit> of(Fitted built, @Nullable CustomPart engine, boolean all) {
        List<Bit> out = new ArrayList<>(shell(built.part(), engine));
        for (PartSlot in : built.inside().slots()) {
            if (all || !isHidden(built.inside(), in)) {
                out.addAll(inside(built, engine, in, built.inside().get(in)));
            }
        }
        return out;
    }

    private static boolean isHidden(Build inside, PartSlot slot) {
        return switch (slot) {
            case JETS -> inside.has(PartSlot.FLOAT_BOWL);
            case THROATS -> inside.has(PartSlot.AIR_HORNS, "airhorn_cleaner") || inside.has(PartSlot.AIR_HORNS, "airhorn_scoop");
            case PUMP_ROTOR -> inside.has(PartSlot.STRAINER);
            default -> false;
        };
    }

    /** The body itself, with nothing in it. */
    private static List<Bit> shell(CustomPart part, @Nullable CustomPart engine) {
        if (part.isPumpBody()) {
            return List.of(bit(null, part, "one", 0, 0, 0));
        }
        Body body = body(part);
        if (body != null) {
            return List.of(new Bit(null, shaped(PartMesh.of(part.id(), "one"), 1.0F, 1.0F, squeeze(body, engine)), 0, 0, 0, false, false));
        }
        Cylinders cylinders = cylinders(engine);
        List<Bit> out = new ArrayList<>();
        PartMesh base = shaped(PartMesh.of(part.id(), "base"), 1.0F, 1.0F, cylinders.longer);
        if (isEach(part)) {
            for (float row : cylinders.rows) {
                out.add(new Bit(null, base, row, 0, 0, row > 0.0F, false));
            }
            for (float[] at : cylinders.at) {
                out.add(bit(null, part, "unit", at[0], 0, at[1]));
            }
        } else {
            out.add(new Bit(null, base, 0, 0, 0, false, false));
            for (float[] at : cylinders.at) {
                out.add(new Bit(null, PartMesh.of(part.id(), "runner"), 0, 0, at[1], side(at[0]) < 0.0F, false));
            }
        }
        return out;
    }

    private static Bit bit(@Nullable PartSlot in, CustomPart part, String model, float x, float y, float z) {
        return new Bit(in, PartMesh.of(part.id(), model), x, y, z, false, false);
    }

    /** What {@code part} looks like at {@code slot} in {@code built}, wherever there's one of it. */
    static List<Bit> inside(Fitted built, @Nullable CustomPart engine, PartSlot slot, Fitted part) {
        return built.part().isPumpBody() ? inPump(built.part(), slot, part) : built.part().isCarburetor() ? onCarburetor(built, engine, slot, part) : onInjection(built, engine, slot, part);
    }

    /** Where each barrel's middle is, on top of {@code part}. */
    private static List<float[]> barrels(CustomPart part, @Nullable CustomPart engine) {
        Body body = body(part);
        if (body == null) {
            return cylinders(engine).at;
        }
        float squeeze = squeeze(body, engine);
        List<float[]> out = new ArrayList<>();
        for (float at : body.at) {
            for (float z : body.deep) {
                for (float x : body.barrels) {
                    out.add(new float[] {x, (at + z) * squeeze});
                }
            }
        }
        return out;
    }

    private static List<Bit> onCarburetor(Fitted built, @Nullable CustomPart engine, PartSlot slot, Fitted part) {
        CustomPart carburetor = built.part();
        List<Bit> out = new ArrayList<>();
        float wide = Math.min(1.25F, (float) Math.pow(FuelSizes.big(carburetor, slot == PartSlot.THROATS ? part : built.inside().get(PartSlot.THROATS)) / THROAT, 0.8));
        switch (slot) {
            case THROATS -> {
                PartMesh mesh = shaped(PartMesh.of(part.part().id(), "one"), wide, 1.0F, wide);
                for (float[] at : barrels(carburetor, engine)) {
                    out.add(new Bit(slot, mesh, at[0], top(carburetor), at[1], false, false));
                }
            }
            case JETS, FLOAT_BOWL, SQUIRTER -> {
                boolean squirts = slot == PartSlot.SQUIRTER;
                float y = squirts ? 0.75F : 0.62F;
                Body body = body(carburetor);
                if (body == null) { // (one on the outside of each, and what squirts across from it)
                    PartMesh mesh = shaped(PartMesh.of(part.part().id(), "side"), SMALL, SMALL, SMALL);
                    for (float[] at : cylinders(engine).at) {
                        float side = squirts ? -side(at[0]) : side(at[0]);
                        out.add(new Bit(slot, mesh, at[0] + side * 0.58F, y + 0.08F, at[1], side > 0.0F, false));
                    }
                    break;
                }
                float squeeze = squeeze(body, engine);
                for (float at : body.at) {
                    if (squirts) {
                        out.add(new Bit(slot, PartMesh.of(part.part().id(), "side"), body.x, y, at * squeeze, true, false));
                        continue;
                    }
                    out.add(bit(slot, part.part(), "one", 0, y, (at - body.z) * squeeze));
                    if (body.deep.length > 1) { // (another for the two at the back)
                        out.add(new Bit(slot, PartMesh.of(part.part().id(), "one"), 0, y, (at + body.z) * squeeze, false, true));
                    }
                }
            }
            case AIR_HORNS -> horns(out, carburetor, engine, part, top(carburetor), wide);
            default -> {
            }
        }
        return out;
    }

    /** What the air goes in by, at the top of {@code body}: a horn or a sock each, or one cleaner or one scoop over them all. */
    private static void horns(List<Bit> out, CustomPart part, @Nullable CustomPart engine, Fitted horns, float y, float wide) {
        String id = horns.part().id();
        Body body = body(part);
        boolean scoop = id.equals("airhorn_scoop");
        if (scoop || id.equals("airhorn_cleaner") && body != null) {
            Cylinders cylinders = cylinders(engine);
            float x = body == null ? cylinders.isWide() ? 1.35F : 0.62F : body == SINGLE ? 0.62F : scoop ? 1.0F : body == FOUR ? 0.95F : 0.75F;
            float z = body == null ? 1.75F * cylinders.longer : body == SINGLE ? 0.62F : body == FOUR ? 1.0F : body == SIXPACK ? (scoop ? 1.85F : 1.4F) * squeeze(body, engine) : 0.75F;
            out.add(new Bit(PartSlot.AIR_HORNS, shaped(PartMesh.of(id, "one"), x, 1.0F, z), 0, y, 0, false, false));
            return;
        }
        float big = Math.min(wide, 0.92F); // (any wider, and there'd be no room for the one next to it)
        PartMesh mesh = shaped(PartMesh.of(id, id.equals("airhorn_cleaner") ? "sock" : "one"), big, 1.0F, big);
        for (float[] at : barrels(part, engine)) {
            out.add(new Bit(PartSlot.AIR_HORNS, mesh, at[0], y, at[1], false, false));
        }
    }

    /** Where the injectors on each row of cylinders stand, how far out from the middle that is, and how high the rail on top of them is. */
    private record Stand(float x, float y) {
        float rail() {
            return y + STANDS;
        }
    }

    private static Stand stand(CustomPart part) {
        return part.is("injection_throttles") ? new Stand(0.70F, 0.36F) : part.is("injection_port") ? new Stand(1.80F, 0.68F) : new Stand(2.10F, 0.16F);
    }

    /** How far out the rail for the row of cylinders at {@code row} is. */
    private static float rail(CustomPart part, float row) {
        float out = stand(part).x;
        return isEach(part) ? row + side(row) * out : side(row) * out;
    }

    private static List<Bit> onInjection(Fitted built, @Nullable CustomPart engine, PartSlot slot, Fitted part) {
        CustomPart injection = built.part();
        List<Bit> out = new ArrayList<>();
        Cylinders cylinders = cylinders(engine);
        boolean upright = FuelSystems.isUpright(injection);
        double mm = FuelSizes.big(injection, slot == PartSlot.THROTTLE ? part : built.inside().get(PartSlot.THROTTLE));
        float wide = (float) Math.pow(mm / PLATE, upright ? 1.0 : 0.6);
        float flange = FLANGE * cylinders.longer;
        String id = part.part().id();
        switch (slot) {
            case THROTTLE -> {
                if (upright) {
                    float plate = Math.min(1.2F, wide);
                    for (float[] at : barrels(injection, engine)) {
                        out.add(new Bit(slot, shaped(PartMesh.of(id, "one"), plate, 1.0F, plate), at[0], top(injection), at[1], false, false));
                    }
                } else {
                    out.add(new Bit(slot, shaped(PartMesh.of(id, "front"), wide, wide, 1.0F), 0, PIPE_Y, flange, false, false));
                }
            }
            case AIR_HORNS -> {
                if (upright) {
                    horns(out, injection, engine, part, top(injection) + 0.34F, wide);
                } else {
                    out.add(new Bit(slot, shaped(PartMesh.of(id, "front"), wide, wide, 1.0F), 0, PIPE_Y, flange - 0.55F, false, false));
                }
            }
            case INJECTORS -> {
                PartMesh mesh = shaped(PartMesh.of(id, "one"), INJECTOR, INJECTOR, INJECTOR);
                if (injection.is("injection_throttle_body")) { // in front of each of its barrels
                    for (float x : THROTTLES.barrels) {
                        out.add(new Bit(slot, mesh, x, 0.55F, -THROTTLES.z - 0.12F, false, false));
                    }
                    break;
                }
                Stand stand = stand(injection);
                for (float[] at : cylinders.at) {
                    out.add(new Bit(slot, mesh, rail(injection, at[0]), stand.y, at[1], side(at[0]) < 0.0F, false));
                }
            }
            case FUEL_RAIL -> {
                PartMesh mesh = shaped(PartMesh.of(id, "one"), 0.9F, 0.9F, cylinders.longer);
                for (float row : cylinders.rows) {
                    out.add(new Bit(slot, mesh, rail(injection, row), stand(injection).rail(), 0, side(row) < 0.0F, false));
                }
            }
            case REGULATOR -> {
                if (injection.is("injection_throttle_body")) {
                    out.add(bit(slot, part.part(), "one", 0.9F, 1.0F, THROTTLES.z - 0.05F));
                } else {
                    float row = cylinders.rows.getLast();
                    out.add(new Bit(slot, PartMesh.of(id, "one"), rail(injection, row), stand(injection).rail(), LONG * cylinders.longer, side(row) < 0.0F, false));
                }
            }
            default -> {
            }
        }
        return out;
    }

    // ---- pumps ----

    /** How big round a pump is, where its front and its back are, and how far out each of them is, if there are two. */
    private record Pump(float round, float front, float back, float... at) {
    }

    private static Pump pump(CustomPart body) {
        return switch (body.id()) {
            case "pumpbody_mechanical" -> new Pump(0.76F, -0.62F, 0.72F, 0.0F);
            case "pumpbody_twin" -> new Pump(0.62F, -0.95F, 1.05F, -0.74F, 0.74F);
            case "pumpbody_heavy" -> new Pump(1.02F, -1.05F, 1.25F, 0.0F);
            default -> new Pump(0.72F, -0.95F, 1.15F, 0.0F);
        };
    }

    private static List<Bit> inPump(CustomPart body, PartSlot slot, Fitted part) {
        Pump pump = pump(body);
        float big = slot == PartSlot.PUMP_ROTOR ? Math.min((float) Math.pow(FuelSizes.big(body, part) / ROTOR, 0.7), pump.round * 0.98F / 0.54F) : pump.round / 0.72F;
        PartMesh mesh = shaped(PartMesh.of(part.part().id(), "one"), big, big, slot == PartSlot.PUMP_ROTOR ? 1.0F : Math.max(1.0F, big));
        List<Bit> out = new ArrayList<>();
        for (float x : pump.at) {
            out.add(new Bit(slot, mesh, x, 0, slot == PartSlot.PUMP_MOTOR ? pump.back : pump.front, false, false));
        }
        return out;
    }

    // ---- made bigger or smaller ----

    private record Shaped(PartMesh mesh, float x, float y, float z) {
    }

    /** {@code mesh}, that many times as big each way about its own zero. */
    private static PartMesh shaped(PartMesh mesh, float x, float y, float z) {
        if (Math.abs(x - 1.0F) + Math.abs(y - 1.0F) + Math.abs(z - 1.0F) < 1.0E-3F) {
            return mesh;
        }
        if (SHAPED.size() > KEPT) {
            SHAPED.clear();
        }
        return SHAPED.computeIfAbsent(new Shaped(mesh, x, y, z), key -> {
            PartMesh.Maker out = new PartMesh.Maker(mesh);
            for (int face = 0; face < mesh.faces; face++) {
                for (int i = 0; i < 4; i++) {
                    int c = face * 12 + i * 3;
                    out.corner(new float[] {mesh.corners[c] * x, mesh.corners[c + 1] * y, mesh.corners[c + 2] * z}, mesh.uvs[face * 8 + i * 2], mesh.uvs[face * 8 + i * 2 + 1]);
                }
                float nx = mesh.normals[face * 3] / x;
                float ny = mesh.normals[face * 3 + 1] / y;
                float nz = mesh.normals[face * 3 + 2] / z;
                float long_ = Math.max(1.0E-5F, (float) Math.sqrt(nx * nx + ny * ny + nz * nz));
                out.face(mesh, face, nx / long_, ny / long_, nz / long_);
            }
            return out.make(mesh.plate);
        });
    }

    // ---- tanks ----

    /** How big the tanks are made that the others are stretched from: across, up and back. */
    private static final float[] UNDER = {10.88F, 3.2F, 4.8F};
    private static final float[] SIDE = {6.72F, 6.72F, 15.2F};
    /** How much of a tank along its edges only moves with them, for the welds on those to stay as wide as they are. */
    private static final float EDGE = 0.3F;

    private record Tank(PartMesh mesh, float across, float up, float back) {
    }

    /** One of a car's own tanks, wherever it is: its shape, and its zero (the middle of its foot) on the car. */
    record Hung(PartMesh mesh, @Nullable PartMesh baffle, float x, float y, float z, float across, float up, float back, boolean mirrored, List<float[]> baffles) {
    }

    /** Where {@code tank}, that's been welded to size, is on {@code frame}: one, or one on each side of a big rig. */
    static List<Hung> tanks(FrameKind frame, Fitted tank) {
        TankShape shape = TankShape.of(tank);
        CustomPart part = tank.part();
        float across = shape.pixels(part, 0);
        float back = shape.pixels(part, 1);
        float up = shape.pixels(part, 2);
        List<float[]> spots = new ArrayList<>();
        List<Place> under = frame.places(PartSlot.FUEL_TANK.id());
        if (part.isSaddle()) {
            for (Place place : frame.places("saddle_tank")) {
                boolean short_ = frame.rearType == CarType.CABOVER_FRAME;
                for (int side = -1; side <= 1; side += 2) {
                    float from = short_ ? side < 0 ? 0.8F : 11.2F : -19.4F;
                    float to = short_ ? side < 0 ? 18.0F : 22.4F : -1.0F;
                    spots.add(new float[] {side * (frame.width - 0.3F - across * 0.5F), (under.isEmpty() ? 10.8F : under.getFirst().y()) + 0.8F - up, place.z() + (from + to) * 0.5F, side});
                }
            }
        } else {
            for (Place place : under) {
                float z = TankShape.isBehind(frame) ? TankShape.back(frame) - back * 0.5F : place.z();
                float y = frame.rearType.isRigFrame() ? place.y() + 1.8F - up * 0.5F : place.y() + 3.6F - up;
                spots.add(new float[] {place.x(), y, z, 1.0F});
            }
        }
        return spots.stream().map(at -> hung(part, shape, at[0], at[1], at[2], at[3] < 0.0F)).toList();
    }

    private static Hung hung(CustomPart part, TankShape shape, float x, float y, float z, boolean mirrored) {
        float across = shape.pixels(part, 0);
        float back = shape.pixels(part, 1);
        float up = shape.pixels(part, 2);
        List<float[]> baffles = new ArrayList<>();
        for (int i = 1; i <= shape.baffles(); i++) {
            float at = i / (shape.baffles() + 1.0F) - 0.5F;
            baffles.add(part.isSaddle() ? new float[] {0.0F, 0.0F, at * back} : new float[] {at * across, 0.0F, 0.0F});
        }
        return new Hung(stretched(part, "one", across, up, back), baffles.isEmpty() ? null : stretched(part, "baffle", across, up, back), x, y, z, across, up, back, mirrored, baffles);
    }

    /** {@code tank}'s shape on its own, for a bench: its zero's the middle of its foot. */
    static Hung alone(Fitted tank) {
        return hung(tank.part(), TankShape.of(tank), 0.0F, 0.0F, 0.0F, false);
    }

    private static PartMesh stretched(CustomPart part, String model, float across, float up, float back) {
        PartMesh mesh = PartMesh.of(part.id(), model);
        float[] made = part.isSaddle() ? SIDE : UNDER;
        if (TANKS.size() > KEPT) {
            TANKS.clear();
        }
        return TANKS.computeIfAbsent(new Tank(mesh, across, up, back), key -> {
            PartMesh.Maker out = new PartMesh.Maker(mesh);
            for (int face = 0; face < mesh.faces; face++) {
                float[] low = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
                float[] high = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
                for (int i = 0; i < 12; i++) {
                    low[i % 3] = Math.min(low[i % 3], mesh.corners[face * 12 + i]);
                    high[i % 3] = Math.max(high[i % 3], mesh.corners[face * 12 + i]);
                }
                int[] sticks = sticks(part, made, low, high);
                for (int i = 0; i < 4; i++) {
                    int c = face * 12 + i * 3;
                    float x = mesh.corners[c];
                    float y = mesh.corners[c + 1];
                    float z = mesh.corners[c + 2];
                    x = sticks == null ? moved(x, made[0], across) : x + sticks[0] * (across - made[0]) * 0.5F;
                    z = sticks == null ? moved(z, made[2], back) : z + sticks[1] * (back - made[2]) * 0.5F;
                    y = moved(y - made[1] * 0.5F, made[1], up) + up * 0.5F;
                    out.corner(new float[] {x, y, z}, mesh.uvs[face * 8 + i * 2], mesh.uvs[face * 8 + i * 2 + 1]);
                }
                out.face(mesh, face, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
            return out.make(mesh.plate);
        });
    }

    /** Where {@code at}, from the middle of what's {@code made} that long, is on one that's {@code big}: the edges only move. */
    private static float moved(float at, float made, float big) {
        float in = made * 0.5F - EDGE;
        return Math.abs(at) >= in ? at + Math.signum(at) * (big - made) * 0.5F : at * (big * 0.5F - EDGE) / in;
    }

    /** What isn't to be stretched, by the box round one of its faces: a filler, a cap, a step. The side it stays with, and the end; or null for the tank itself. */
    @Nullable
    private static int[] sticks(CustomPart tank, float[] made, float[] low, float[] high) {
        float x = made[0] * 0.5F;
        float y = made[1];
        float z = made[2] * 0.5F;
        if (tank.isSaddle()) {
            if (low[0] >= x - 2.3F && low[1] >= y - 0.15F && low[2] >= z - 2.5F) {
                return new int[] {1, 1}; // its cap
            }
            return high[0] > x + 0.02F && low[0] >= x - 0.06F && high[1] - low[1] <= 0.45F && low[2] >= 1.1F - z && high[2] <= 5.1F - z ? new int[] {1, -1} : null; // its steps
        }
        if (low[1] >= y - 0.06F && low[2] >= -1.3F && high[2] <= 1.3F) {
            if (low[0] >= -1.7F && high[0] <= 1.7F) {
                return new int[] {0, 0}; // the plate on a cell, with its cap
            }
            if (low[0] >= 0.5F - x && high[0] <= 2.3F - x) {
                return new int[] {-1, 0}; // what says how much is in it
            }
        }
        if (low[0] >= x - 1.6F && low[1] >= y - 0.95F && low[2] >= -0.6F && high[2] <= 1.2F) {
            return new int[] {1, 0}; // the neck it's filled by
        }
        return tank.is("fueltank_cell") && high[2] <= 0.1F - z && low[0] >= 1.5F - x && high[0] <= 4.7F - x && low[1] > 0.2F * y && high[1] < 0.8F * y ? new int[] {-1, -1} : null; // the foam in it
    }

    // ---- the lines ----

    /** How thick a line {@code inches} wide inside looks, from its middle: a bit thicker than it is, or there'd be no seeing it. */
    private static float thick(Fitted lines) {
        return 0.12F + 0.22F * (float) FuelSizes.big(null, lines);
    }

    /** The lines on {@code build}: from its tank to its pump, along the frame to the engine, and up to whatever feeds that. They're where they go on the car already. */
    static PartMesh lines(FrameKind frame, Build build, Fitted lines) {
        Place at = frame.places("engine").getFirst();
        CustomPart engine = build.part(PartSlot.ENGINE);
        EngineSize size = FrameKind.engine(engine);
        float turn = at.turned() ? -1.0F : 1.0F;
        float r = thick(lines);
        List<Place> pumps = frame.places(PartSlot.FUEL_PUMP.id());
        float[] pump = pumps.isEmpty() ? new float[] {-5.4F, at.y() + 1.4F, 0.0F} : new float[] {pumps.getFirst().x(), pumps.getFirst().y(), pumps.getFirst().z()};
        float[] tank = tank(frame, build);
        float on = Math.signum(at.z() - pump[2]); // (the way to the engine)
        List<List<float[]>> ways = new ArrayList<>();

        // Out of the tank, at whichever side of it the pump is.
        List<float[]> way = new ArrayList<>();
        if (tank != null) {
            float x = tank[0];
            float y = tank[1] + tank[4] * 0.45F;
            float z = tank[2];
            float behind = tank[5] * 0.5F;
            if (Math.abs(pump[2] - z) < behind + 1.5F || Math.abs(pump[0] - x) > tank[3] * 0.5F + 0.6F) {
                float out = Math.clamp(pump[2], z - behind + 0.8F, z + behind - 0.8F);
                way.add(new float[] {x + Math.signum(pump[0] - x) * tank[3] * 0.5F, y, out});
                way.add(new float[] {pump[0], y, out});
            } else {
                float to = Math.signum(pump[2] - z);
                float out = Math.max(x - tank[3] * 0.3F, pump[0]);
                way.add(new float[] {out, y, z + to * behind});
                way.add(new float[] {out, y, z + to * (behind + 1.4F)});
                way.add(new float[] {pump[0], pump[1], z + to * (behind + 3.0F)});
            }
            way.add(new float[] {pump[0], pump[1], pump[2] - on * 1.2F});
            ways.add(way);
        }

        // Along the frame to the back of the engine, and up behind that.
        boolean blown = build.has(PartSlot.BOOST, "supercharger_roots");
        float top = at.y() + size.top() + (blown ? 3.2F : 0.0F);
        Fitted intake = build.get(PartSlot.INTAKE);
        float back = at.z() + turn * (size.half() + 0.9F);
        List<List<float[]>> feeds = feeds(intake, engine);
        float[] first = feeds.getFirst().getFirst();
        List<float[]> up = new ArrayList<>();
        up.add(new float[] {pump[0], pump[1], pump[2] + on * 1.2F});
        up.add(new float[] {pump[0], pump[1], back});
        float side = Math.max(-size.side() - 0.3F, pump[0]);
        if (at.x() + first[0] * turn > at.x() + 0.01F) { // (an engine that's turned about has its left on the right)
            up.add(new float[] {side, top + first[1] - 0.6F, back});
        } else {
            up.add(new float[] {Math.min(side, at.x() + first[0] * turn), top + first[1] - 0.6F, back});
        }
        for (float[] point : feeds.getFirst()) {
            up.add(new float[] {at.x() + point[0] * turn, top + point[1], at.z() + point[2] * turn});
        }
        ways.add(up);
        for (List<float[]> feed : feeds.subList(1, feeds.size())) {
            ways.add(feed.stream().map(point -> new float[] {at.x() + point[0] * turn, top + point[1], at.z() + point[2] * turn}).toList());
        }
        return TurboShapes.swept(lines.part().id(), r, ways);
    }

    /** Where {@code build}'s tank is: the middle of its foot, and how big it is each way; or null for none. */
    @Nullable
    private static float[] tank(FrameKind frame, Build build) {
        Fitted tank = build.get(PartSlot.FUEL_TANK);
        if (tank == null || tank.part().isPack()) {
            return null;
        }
        if (tank.part().isOwnTank()) {
            Hung hung = tanks(frame, tank).getFirst();
            return new float[] {hung.x, hung.y, hung.z, hung.across, hung.up, hung.back};
        }
        List<Place> places = frame.places(tank.part().isSaddle() ? "saddle_tank" : PartSlot.FUEL_TANK.id());
        if (places.isEmpty()) {
            return null;
        }
        Place place = places.getFirst();
        PartMesh mesh = place.mesh(tank.part().id());
        if (tank.part().isSaddle()) { // (the left one of the two)
            return new float[] {-frame.width + 3.6F, place.y() + (mesh.min[1] + mesh.max[1]) * 0.5F - 2.0F, place.z() + mesh.middle(2), 6.6F, 4.0F, 8.0F};
        }
        float high = Math.min(4.0F, mesh.max[1]) - Math.max(0.0F, mesh.min[1]);
        return new float[] {place.x() + mesh.middle(0), place.y() + Math.max(0.0F, mesh.min[1]), place.z() + mesh.middle(2), Math.min(12.0F, mesh.max[0] - mesh.min[0]) - 0.4F, high, mesh.max[2] - mesh.min[2] - 0.4F};
    }

    /** The lines on top of an engine, from where they come up behind it, all about the zero of its intake: the first's the one that comes from the pump. */
    private static List<List<float[]>> feeds(@Nullable Fitted intake, CustomPart engine) {
        float half = FrameKind.engine(engine).half();
        List<List<float[]>> out = new ArrayList<>();
        if (intake == null || !intake.part().isFuelCase()) { // to the side of whatever's there
            PartMesh mesh = intake == null ? null : PartMesh.of(intake.part().id(), "one");
            float x = mesh == null ? -0.4F : Math.clamp(mesh.min[0] + 0.3F, -1.6F, -0.3F);
            out.add(List.of(new float[] {x - 1.2F, 0.7F, half + 0.2F}, new float[] {x - 1.2F, 0.7F, 0.8F}, new float[] {x, 0.7F, 0.3F}));
            return out;
        }
        CustomPart part = intake.part();
        Body body = body(part);
        Cylinders cylinders = cylinders(engine);
        if (part.is("injection_throttle_body")) {
            out.add(List.of(new float[] {0.9F, 1.05F, half + 0.2F}, new float[] {0.9F, 1.05F, THROTTLES.z + 0.7F}));
            return out;
        }
        if (part.isInjection()) { // to the front of the rail, past what the pressure's set with at the back of it, and round the front to the other one
            float y = stand(part).rail() + 0.16F;
            float row = cylinders.rows.getFirst();
            float x = rail(part, row);
            float front = -(LONG + 0.2F) * cylinders.longer;
            out.add(List.of(new float[] {x - 0.75F, y, half + 0.2F}, new float[] {x - 0.75F, y, front - 0.7F}, new float[] {x, y, front - 0.7F}, new float[] {x, y, front}));
            if (cylinders.isWide()) {
                float other = rail(part, cylinders.rows.getLast());
                out.add(List.of(new float[] {x, y, front - 0.7F}, new float[] {other, y, front - 0.7F}, new float[] {other, y, front}));
            }
            return out;
        }
        float y = 0.62F + 0.45F;
        if (body == null) { // along each row, with a bit to each
            y = 0.7F + 0.45F * SMALL;
            for (float row : cylinders.rows) {
                float side = side(row);
                float x = row + side * 1.4F;
                float last = cylinders.at.stream().filter(at -> side(at[0]) == side).map(at -> at[1]).min(Float::compare).orElse(0.0F);
                float bowl = row + side * (0.58F + 0.5F * SMALL);
                out.add(List.of(new float[] {x, y, half + 0.2F}, new float[] {x, y, last}, new float[] {bowl, y, last}));
                for (float[] at : cylinders.at) {
                    if (side(at[0]) == side && at[1] > last + 0.01F) {
                        out.add(List.of(new float[] {x, y, at[1]}, new float[] {bowl, y, at[1]}));
                    }
                }
            }
            if (cylinders.isWide()) { // (across the back, from one row to the other)
                float x = ROW + 1.4F;
                out.add(List.of(new float[] {-x, y, half + 0.2F}, new float[] {x, y, half + 0.2F}));
            }
            return out;
        }
        float squeeze = squeeze(body, engine);
        float x = -body.x - 0.75F;
        List<Float> bowls = new ArrayList<>();
        for (float at : body.at) {
            bowls.add((at - body.z - 0.27F) * squeeze);
            if (body.deep.length > 1) {
                bowls.add((at + body.z + 0.27F) * squeeze);
            }
        }
        float front = bowls.getFirst();
        out.add(List.of(new float[] {x, y, half + 0.2F}, new float[] {x, y, front}, new float[] {-0.55F, y, front}));
        for (float z : bowls.subList(1, bowls.size())) {
            out.add(List.of(new float[] {x, y, z}, new float[] {-0.55F, y, z}));
        }
        return out;
    }
}
