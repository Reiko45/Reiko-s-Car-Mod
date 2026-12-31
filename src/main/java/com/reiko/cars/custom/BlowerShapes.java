package com.reiko.cars.custom;

import com.reiko.cars.blower.Blowers;
import com.reiko.cars.blower.Pulleys;
import com.reiko.cars.blower.RotorCut;
import com.reiko.cars.custom.FrameKind.EngineSize;
import com.reiko.cars.turbo.Sizes;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import org.jetbrains.annotations.Nullable;

/**
 * What superchargers that are built by hand look like. A case is as long as the rotors that were cut for it, and those have the lobes and the twist they were cut
 * with; and out in front of the engine there's a pulley on the crankshaft and one on the supercharger, each as big as it was turned, with a belt as long as it takes to
 * go round the two. So rotors and belts aren't among the mod's shapes: only their skin is, and they're made here.
 *
 * <p>All in model pixels, about an engine's own foot: x to its right, y up, z to its back. The rest of the shapes are in {@code tools/models/custom_blower.py}, which has
 * the same sizes as these.
 */
public final class BlowerShapes {
    /** How long an inch is. */
    public static final float INCH = 0.42F;
    /** How high an engine's crankshaft is. */
    private static final float CRANK = 2.6F;
    /** How far in front of the engine there's room for a belt, past the one that turns the water pump. */
    private static final float CLEAR = 0.85F;
    /** How thick a cover there is on the front of a case, over the gears; and the least that sticks out of that for a pulley to go on. */
    private static final float COVER = 0.75F;
    private static final float LEAST = 0.3F;
    /** How long a snout is, as it's made. */
    private static final float SNOUT = 1.0F;
    /** How thick a belt is, and how much of it there is from one mark on it to the next. */
    private static final float THICK = 0.17F;
    private static final float MARKED = 4.0F;
    /** How many steps a belt goes from one of those marks to the next in. */
    public static final int STEPS = 8;
    /** How big pulleys are as they're made, in inches. */
    private static final float CRANK_MADE = 6.0F;
    private static final float BLOWER_MADE = 4.0F;

    private static final int KEPT = 300;
    private static final Map<Object, PartMesh> MADE = new ConcurrentHashMap<>();
    private static final Map<String, PartMesh[]> TURNING = new ConcurrentHashMap<>();

    private BlowerShapes() {
    }

    // ---- the supercharger itself ----

    /** How big a case is inside: how far its rotors are from the middle of it, how big round they are, and how high up; and how long it's made. */
    private record Bores(float out, float round, float high, float half) {
    }

    private static Bores bores(CustomPart blower) {
        return switch (blower.id()) {
            case "blowercase_big" -> new Bores(0.85F, 1.15F, 2.25F, 9.0F * INCH / 2.0F);
            case "blowercase_screw" -> new Bores(0.63F, 0.85F, 1.85F, 7.0F * INCH / 2.0F);
            default -> new Bores(0.555F, 0.75F, 1.75F, 6.0F * INCH / 2.0F);
        };
    }

    /** Which of the shapes there are of what goes in a supercharger is the one for {@code blower}. */
    private static String model(CustomPart blower) {
        return blower.id().substring(blower.id().indexOf('_') + 1);
    }

    /** How long the rotors in {@code blower} are from the middle to either end. */
    private static float half(Fitted blower) {
        return Blowers.isHead(blower.part()) ? 0.0F : (float) RotorCut.of(blower.part(), blower.inside().get(PartSlot.BLOWER_ROTORS)).inches() * INCH / 2.0F;
    }

    /** How much further it is from the middle of {@code blower} to its end than it's made, with the rotors that are in it. */
    static float grown(Fitted blower) {
        return Blowers.isHead(blower.part()) ? 0.0F : half(blower) - bores(blower.part()).half;
    }

    /** How high the shaft that turns it is, over what it stands on. */
    static float axis(CustomPart blower) {
        return Blowers.isHead(blower) ? 0.0F : bores(blower).high;
    }

    /** The case itself, as long as what's in it. */
    static PartMesh shell(Fitted blower) {
        PartMesh mesh = PartMesh.of(blower.part().id(), "one");
        return Blowers.isHead(blower.part()) ? mesh : longer(mesh, bores(blower.part()).half, half(blower), 0.0F);
    }

    /**
     * What's in {@code slot} of {@code blower}, as it is there; {@code snout} is how much longer than it's made the snout has to be for its end to be where the belt is.
     */
    static PartMesh inside(Fitted blower, PartSlot slot, Fitted part, float snout) {
        CustomPart core = blower.part();
        if (Blowers.isHead(core)) {
            return switch (slot) {
                // (Half a turbo, the other way round: the pulley's in front, and it breathes in at the back.)
                case COMPRESSOR_WHEEL -> about(TurboShapes.sized(PartMesh.of(part.part().id(), "one"), TurboShapes.scale(Sizes.wheel(core, part)), -0.5F, 0.0F));
                case COMPRESSOR_COVER -> about(TurboShapes.sized(PartMesh.of(part.part().id(), "one"), cover(blower), -0.5F, 0.0F));
                case BLOWER_NOSE -> longer(PartMesh.of(part.part().id(), "head"), 0.0F, 0.0F, snout);
                default -> PartMesh.of(part.part().id(), "head");
            };
        }
        if (slot == PartSlot.BLOWER_ROTORS) {
            return rotors(core, part);
        }
        return longer(PartMesh.of(part.part().id(), model(core)), bores(core).half, half(blower), slot == PartSlot.BLOWER_NOSE ? snout : 0.0F);
    }

    /** How much bigger than it's made what goes round the wheel in {@code blower} is. */
    static float cover(Fitted blower) {
        return TurboShapes.scale(Sizes.wheel(blower.part(), blower.inside().get(PartSlot.COMPRESSOR_WHEEL)));
    }

    /** {@code mesh}, that's made for rotors {@code was} from the middle to the end, for ones that are {@code now}; and with a snout that's {@code snout} longer. */
    private static PartMesh longer(PartMesh mesh, float was, float now, float snout) {
        if (Math.abs(was - now) < 1.0E-3F && Math.abs(snout) < 1.0E-3F) {
            return mesh;
        }
        return kept(List.of("longer", mesh.key(), was, now, snout), () -> {
            PartMesh.Maker out = new PartMesh.Maker(mesh);
            for (int face = 0; face < mesh.faces; face++) {
                for (int i = 0; i < 4; i++) {
                    int c = face * 12 + i * 3;
                    float z = mesh.corners[c + 2];
                    float at = was > 0.0F && Math.abs(z) <= was ? z * now / was : z + Math.signum(z) * (now - was);
                    float past = -z - was - COVER; // (how far along the snout it is)
                    if (snout != 0.0F && past > 0.0F) {
                        at -= snout * Math.min(1.0F, past / SNOUT);
                    }
                    out.corner(new float[] {mesh.corners[c], mesh.corners[c + 1], at}, mesh.uvs[face * 8 + i * 2], mesh.uvs[face * 8 + i * 2 + 1]);
                }
                out.face(mesh, face, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
            return out.make(mesh.plate);
        });
    }

    /** {@code mesh}, turned half round to face the other way. */
    private static PartMesh about(PartMesh mesh) {
        return kept(List.of("about", mesh.key()), () -> {
            PartMesh.Maker out = new PartMesh.Maker(mesh);
            for (int face = 0; face < mesh.faces; face++) {
                for (int i = 0; i < 4; i++) {
                    int c = face * 12 + i * 3;
                    out.corner(new float[] {-mesh.corners[c], mesh.corners[c + 1], -mesh.corners[c + 2]}, mesh.uvs[face * 8 + i * 2], mesh.uvs[face * 8 + i * 2 + 1]);
                }
                out.face(mesh, face, -mesh.normals[face * 3], mesh.normals[face * 3 + 1], -mesh.normals[face * 3 + 2]);
            }
            return out.make(mesh.plate);
        });
    }

    private static PartMesh kept(Object key, Supplier<PartMesh> make) {
        if (MADE.size() > KEPT) {
            MADE.clear();
        }
        // (Not all in one go: what's asked for may be made from another of these.)
        PartMesh mesh = MADE.get(key);
        if (mesh == null) {
            mesh = make.get();
            MADE.put(key, mesh);
        }
        return mesh;
    }

    // ---- the rotors ----

    /** What's on their skin, one square after another: see {@code rotor_skin} in custom_blower.py. */
    private static final int LOBE = 0;
    private static final int END = 1;
    private static final int SHAFT = 2;

    /** How far out the edge of a pair's first rotor or its second is, {@code turn} of the way round it (in lobes, from the top of one). */
    public static float edge(RotorCut.Lobes lobes, boolean second, double turn) {
        double wave = Math.cos(2.0 * Math.PI * turn);
        if (!lobes.screw) {
            return (float) (0.74 + 0.26 * wave);
        }
        // A screw's lobes are fat and round on the one, and the other's all thin ridges with room between them for those.
        return (float) (second ? 0.98 - 0.42 * Math.pow(0.5 - 0.5 * wave, 0.7) : 0.60 + 0.40 * Math.pow(0.5 + 0.5 * wave, 0.8));
    }

    private static PartMesh rotors(CustomPart blower, Fitted fitted) {
        RotorCut cut = RotorCut.of(blower, fitted);
        Bores bores = bores(blower);
        PartMesh skin = PartMesh.of(fitted.part().id(), "skin");
        return kept(List.of("rotors", skin.key(), blower.id(), cut.inches(), cut.lobes(), cut.twist()), () -> {
            PartMesh.Maker out = new PartMesh.Maker(skin);
            float half = (float) cut.inches() * INCH / 2.0F - 0.03F;
            pair(out, skin, cut.lobes(), cut.twist(), half, bores.out, bores.round, bores.high);
            return out.make(null);
        });
    }

    private static void pair(PartMesh.Maker out, PartMesh skin, RotorCut.Lobes lobes, int twist, float half, float apart, float round, float high) {
        for (int k = 0; k < 2; k++) {
            boolean second = k == 1;
            int count = second && lobes.screw ? lobes.count + 2 : lobes.count;
            float x = second ? apart : -apart;
            // (Where the one's lobe points at the other, that has a hollow for it: half a lobe round.)
            double start = second ? Math.PI + Math.PI / count : 0.0;
            double winds = Math.toRadians(twist) * (second ? -(double) lobes.count / count : 1.0);
            int each = Math.max(4, 20 / count);
            int sides = each * count;
            int lengths = Math.clamp((int) Math.ceil(twist / 30.0) + 1, 1, 10);
            for (int j = 0; j < lengths; j++) {
                float s = j / (float) lengths;
                float t = (j + 1) / (float) lengths;
                for (int i = 0; i < sides; i++) {
                    float[][] at = new float[4][];
                    for (int c = 0; c < 4; c++) {
                        double turn = (i + (c >= 2 ? 1 : 0)) / (double) each;
                        float along = c == 1 || c == 2 ? t : s;
                        at[c] = spot(lobes, second, turn, count, start + winds * along, x, high, round, -half + 2.0F * half * along);
                    }
                    double middle = 2.0 * Math.PI * (i + 0.5) / sides + start + winds * (s + t) / 2.0;
                    float u = i % each / (float) each;
                    square(out, skin, LOBE, at, u, u + 1.0F / each, s, t, (float) Math.cos(middle), (float) Math.sin(middle), 0.0F);
                }
            }
            for (int end = 0; end < 2; end++) {
                float z = end == 0 ? -half : half;
                double turned = start + (end == 0 ? 0.0 : winds);
                for (int i = 0; i < sides; i += 2) {
                    float[][] at = {{x, high, z}, spot(lobes, second, i / (double) each, count, turned, x, high, round, z),
                            spot(lobes, second, (i + 1) / (double) each, count, turned, x, high, round, z), spot(lobes, second, (i + 2) / (double) each, count, turned, x, high, round, z)};
                    square(out, skin, END, at, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F, 0.0F, end == 0 ? -1.0F : 1.0F);
                }
                float to = z + (end == 0 ? -0.42F : 0.42F);
                around(out, skin, SHAFT, x, high, z, to, round * 0.26F, 8);
            }
        }
    }

    /** A point on a rotor's edge, {@code turn} lobes round it. */
    private static float[] spot(RotorCut.Lobes lobes, boolean second, double turn, int count, double start, float x, float y, float round, float z) {
        double angle = 2.0 * Math.PI * turn / count + start;
        float r = edge(lobes, second, turn) * round;
        return new float[] {x + r * (float) Math.cos(angle), y + r * (float) Math.sin(angle), z};
    }

    /** A little round bar along z, with its end shut. */
    private static void around(PartMesh.Maker out, PartMesh skin, int kind, float x, float y, float from, float to, float r, int sides) {
        for (int i = 0; i < sides; i++) {
            double a = 2.0 * Math.PI * i / sides;
            double b = 2.0 * Math.PI * (i + 1) / sides;
            float[] p = {x + r * (float) Math.cos(a), y + r * (float) Math.sin(a)};
            float[] q = {x + r * (float) Math.cos(b), y + r * (float) Math.sin(b)};
            double middle = (a + b) / 2.0;
            square(out, skin, kind, new float[][] {{p[0], p[1], from}, {p[0], p[1], to}, {q[0], q[1], to}, {q[0], q[1], from}}, i / (float) sides, (i + 1) / (float) sides, 0.0F, 1.0F,
                    (float) Math.cos(middle), (float) Math.sin(middle), 0.0F);
            if (i % 2 == 0) {
                double c = 2.0 * Math.PI * (i + 2) / sides;
                square(out, skin, kind, new float[][] {{x, y, to}, {p[0], p[1], to}, {q[0], q[1], to}, {x + r * (float) Math.cos(c), y + r * (float) Math.sin(c), to}}, 0.0F, 1.0F, 0.0F, 1.0F,
                        0.0F, 0.0F, to - from);
            }
        }
    }

    /** One face with a bit of a skin's square {@code kind} on it: from {@code u0} to {@code u1} across that and from {@code v0} to {@code v1} along it. */
    private static void square(PartMesh.Maker out, PartMesh skin, int kind, float[][] at, float u0, float u1, float v0, float v1, float x, float y, float z) {
        int face = TurboShapes.square(skin, kind);
        int zero = TurboShapes.corner(skin, face, false, false) * 2;
        int across = TurboShapes.corner(skin, face, true, false) * 2;
        int behind = TurboShapes.corner(skin, face, false, true) * 2;
        for (int c = 0; c < 4; c++) {
            float u = 0.02F + 0.96F * (c >= 2 ? u1 : u0);
            float v = 0.02F + 0.96F * (c == 1 || c == 2 ? v1 : v0);
            float[] uv = new float[2];
            for (int k = 0; k < 2; k++) {
                float start = skin.uvs[face * 8 + zero + k];
                uv[k] = start + (skin.uvs[face * 8 + across + k] - start) * u + (skin.uvs[face * 8 + behind + k] - start) * v;
            }
            out.corner(at[c], uv[0], uv[1]);
        }
        out.face(skin, face, x, y, z);
    }

    // ---- where it is on an engine, and what turns it ----

    /** How wide the belt on {@code build} is, or one that would go on it. */
    private static float width(Build build) {
        CustomPart belt = build.part(PartSlot.BLOWER_BELT);
        return belt == null ? 0.8F : wide(belt);
    }

    private static float wide(CustomPart belt) {
        return switch (belt.id()) {
            case "blowerbelt_ribbed" -> 0.5F;
            case "blowerbelt_race" -> 1.26F;
            default -> 0.8F;
        };
    }

    /** Where {@code blower} is on an engine that size, from its foot: on top of it, or one with a wheel in it, up beside the front of it. */
    static float[] at(Fitted blower, EngineSize engine) {
        if (!Blowers.isHead(blower.part())) {
            return new float[] {0.0F, engine.top(), 0.0F};
        }
        float big = cover(blower);
        return new float[] {engine.side() + 0.15F + 1.1F * big, engine.top() - 0.9F - 0.6F * big, 1.5F - engine.half()};
    }

    /** How far in front of the engine's middle the belt is: past the front of the engine, and of what the pulley's on. */
    static float plane(Build build, EngineSize engine) {
        float half = width(build) / 2.0F;
        float plane = engine.half() + CLEAR + half;
        Fitted blower = build.get(PartSlot.BOOST);
        if (Blowers.isBuilt(blower)) {
            plane = Math.max(plane, half(blower) + COVER + LEAST + half - at(blower, engine)[2]);
        }
        return -plane;
    }

    /** How much longer than it's made the snout of {@code blower} has to be for its end to be where the belt is. */
    static float snout(Build build, Fitted blower, EngineSize engine) {
        float end = at(blower, engine)[2] - half(blower) - COVER - SNOUT;
        return end - (plane(build, engine) + width(build) / 2.0F);
    }

    /** Where the middle of a pulley is on {@code build}'s engine. */
    static float[] pulley(Build build, EngineSize engine, boolean crank) {
        Fitted blower = build.get(PartSlot.BOOST);
        float z = plane(build, engine);
        if (crank || !Blowers.isBuilt(blower)) {
            return new float[] {0.0F, crank ? CRANK : engine.top() + 1.8F, z};
        }
        float[] at = at(blower, engine);
        return new float[] {at[0], at[1] + axis(blower.part()), z};
    }

    /** How far a pulley's edge is from the middle of it. */
    private static float round(Fitted pulley) {
        return (float) Pulleys.across(pulley) * INCH / 2.0F;
    }

    /** A pulley, as big as it's been turned and as wide as the belt. */
    static PartMesh pulley(Build build, Fitted pulley) {
        PartMesh mesh = PartMesh.of(pulley.part().id(), "one");
        float across = (float) Pulleys.across(pulley) / (pulley.part().kind() == PartKind.CRANK_PULLEY ? CRANK_MADE : BLOWER_MADE);
        float wide = width(build) + 0.12F;
        return kept(List.of("pulley", mesh.key(), across, wide), () -> {
            PartMesh.Maker out = new PartMesh.Maker(mesh);
            for (int face = 0; face < mesh.faces; face++) {
                for (int i = 0; i < 4; i++) {
                    int c = face * 12 + i * 3;
                    out.corner(new float[] {mesh.corners[c] * across, mesh.corners[c + 1] * across, mesh.corners[c + 2] * wide}, mesh.uvs[face * 8 + i * 2], mesh.uvs[face * 8 + i * 2 + 1]);
                }
                out.face(mesh, face, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
            return out.make(mesh.plate);
        });
    }

    // ---- the belt ----

    /** What's on a belt's skin: its back, with a mark on it, its inside, its edges, and the metal of what keeps it tight. */
    private static final int BACK = 0;
    private static final int INSIDE = 1;
    private static final int EDGE = 2;
    private static final int METAL = 3;

    /**
     * The belt on {@code build}, about the engine's foot; or null if there's nothing for it to go round. It's made {@link #STEPS} times, each with its marks a little
     * further along: see {@link #turning}.
     */
    @Nullable
    static PartMesh belt(Build build, Fitted belt, EngineSize engine) {
        Fitted big = build.get(PartSlot.CRANK_PULLEY);
        Fitted small = build.get(PartSlot.BLOWER_PULLEY);
        if (big == null || small == null) {
            return null;
        }
        PartMesh skin = PartMesh.of(belt.part().id(), "skin");
        float[] a = pulley(build, engine, true);
        float[] b = pulley(build, engine, false);
        float wide = wide(belt.part());
        float ra = round(big) + THICK / 2.0F;
        float rb = round(small) + THICK / 2.0F;
        return kept(List.of("belt", skin.key(), a[0], a[1], b[0], b[1], a[2], ra, rb, wide, engine.half()), () -> {
            PartMesh[] steps = new PartMesh[STEPS];
            for (int step = 0; step < STEPS; step++) {
                steps[step] = loop(skin, a, ra, b, rb, wide, step / (float) STEPS, engine.half());
            }
            if (TURNING.size() > KEPT) {
                TURNING.clear();
            }
            TURNING.put(steps[0].key(), steps);
            return steps[0];
        });
    }

    /** All the steps a belt goes round in, from the first of them. */
    public static PartMesh[] turning(PartMesh belt) {
        PartMesh[] steps = TURNING.get(belt.key());
        return steps == null ? new PartMesh[] {belt} : steps;
    }

    /** Which of those it is when the crankshaft's gone {@code turned} times round, on {@code build}. */
    public static int step(Build build, double turned) {
        double gone = turned * 2.0 * Math.PI * (round(build.get(PartSlot.CRANK_PULLEY)) + THICK / 2.0) / MARKED;
        return Math.floorMod((int) Math.floor(gone * STEPS), STEPS);
    }

    private static PartMesh loop(PartMesh skin, float[] a, float ra, float[] b, float rb, float wide, float ahead, float front) {
        // Round the one, straight to the other, round that and back: the way the crankshaft goes, which is over the top to the engine's left.
        double way = Math.atan2(b[1] - a[1], b[0] - a[0]);
        double apart = Math.hypot(b[0] - a[0], b[1] - a[1]);
        double lean = Math.asin(Math.clamp((ra - rb) / Math.max(0.1, apart), -0.95, 0.95));
        java.util.ArrayList<float[]> at = new java.util.ArrayList<>(); // (x, y, and which way's out of the loop there)
        double wrapA = Math.PI + 2.0 * lean;
        double wrapB = Math.PI - 2.0 * lean;
        int stepsA = Math.max(5, (int) Math.ceil(wrapA * 4.0));
        int stepsB = Math.max(5, (int) Math.ceil(wrapB * 4.0));
        for (int i = 0; i <= stepsA; i++) {
            double angle = way + Math.PI / 2.0 - lean + wrapA * i / stepsA;
            at.add(new float[] {a[0] + ra * (float) Math.cos(angle), a[1] + ra * (float) Math.sin(angle), (float) Math.cos(angle), (float) Math.sin(angle)});
        }
        for (int i = 0; i <= stepsB; i++) {
            double angle = way - Math.PI / 2.0 + lean + wrapB * i / stepsB;
            at.add(new float[] {b[0] + rb * (float) Math.cos(angle), b[1] + rb * (float) Math.sin(angle), (float) Math.cos(angle), (float) Math.sin(angle)});
        }
        at.add(at.getFirst());
        // (The marks are as far apart as goes evenly into the whole of it.)
        float whole = 0.0F;
        for (int i = 1; i < at.size(); i++) {
            whole += (float) Math.hypot(at.get(i)[0] - at.get(i - 1)[0], at.get(i)[1] - at.get(i - 1)[1]);
        }
        float each = whole / Math.max(1, Math.round(whole / MARKED));
        PartMesh.Maker out = new PartMesh.Maker(skin);
        float along = -ahead * each;
        for (int i = 1; i < at.size(); i++) {
            float[] p = at.get(i - 1);
            float[] q = at.get(i);
            float length = (float) Math.hypot(q[0] - p[0], q[1] - p[1]);
            // Cut where a mark's square ends, so that each bit of it's all on one of those.
            float gone = 0.0F;
            while (gone < length - 1.0E-4F) {
                float from = (along + gone) / each;
                from -= (float) Math.floor(from + 1.0E-4F);
                from = Math.max(0.0F, from);
                float bit = Math.min(length - gone, Math.max(1.0E-3F, (1.0F - from) * each));
                strip(out, skin, between(p, q, gone / length), between(p, q, (gone + bit) / length), a[2], wide, from, Math.min(1.0F, from + bit / each));
                gone += bit;
            }
            along += length;
        }
        idler(out, skin, a, ra, b, rb, way, lean, apart, wide, front);
        return out.make(null);
    }

    private static float[] between(float[] p, float[] q, float t) {
        float x = p[2] + (q[2] - p[2]) * t;
        float y = p[3] + (q[3] - p[3]) * t;
        float length = Math.max(1.0E-4F, (float) Math.hypot(x, y));
        return new float[] {p[0] + (q[0] - p[0]) * t, p[1] + (q[1] - p[1]) * t, x / length, y / length};
    }

    /** A bit of the belt from {@code p} to {@code q}: its back, its inside and its two edges. */
    private static void strip(PartMesh.Maker out, PartMesh skin, float[] p, float[] q, float z, float wide, float from, float to) {
        float h = THICK / 2.0F;
        float front = z - wide / 2.0F;
        float back = z + wide / 2.0F;
        float x = p[2] + q[2];
        float y = p[3] + q[3];
        for (int side = 1; side >= -1; side -= 2) {
            float o = h * side;
            float[][] at = {{p[0] + p[2] * o, p[1] + p[3] * o, front}, {q[0] + q[2] * o, q[1] + q[3] * o, front}, {q[0] + q[2] * o, q[1] + q[3] * o, back}, {p[0] + p[2] * o, p[1] + p[3] * o, back}};
            square(out, skin, side > 0 ? BACK : INSIDE, at, 0.0F, 1.0F, from, to, x * side, y * side, 0.0F);
            float edge = side > 0 ? front : back;
            float[][] rim = {{p[0] - p[2] * h, p[1] - p[3] * h, edge}, {q[0] - q[2] * h, q[1] - q[3] * h, edge}, {q[0] + q[2] * h, q[1] + q[3] * h, edge}, {p[0] + p[2] * h, p[1] + p[3] * h, edge}};
            square(out, skin, EDGE, rim, 0.0F, 1.0F, from, to, 0.0F, 0.0F, -side);
        }
    }

    /** What keeps it tight: a little wheel that leans on its back where it's slack, on a peg out of the front of the engine. */
    private static void idler(PartMesh.Maker out, PartMesh skin, float[] a, float ra, float[] b, float rb, double way, double lean, double apart, float wide, float front) {
        double out_ = way - Math.PI / 2.0 + lean;
        float x = (float) Math.cos(out_);
        float y = (float) Math.sin(out_);
        float[] from = {a[0] + ra * x, a[1] + ra * y};
        float[] to = {b[0] + rb * x, b[1] + rb * y};
        float r = Math.min(0.42F, (float) apart * 0.12F);
        float t = 0.42F;
        float cx = from[0] + (to[0] - from[0]) * t + x * (r + THICK / 2.0F);
        float cy = from[1] + (to[1] - from[1]) * t + y * (r + THICK / 2.0F);
        around(out, skin, METAL, cx, cy, a[2] + wide / 2.0F, a[2] - wide / 2.0F, r, 10);
        around(out, skin, METAL, cx, cy, -front + 0.1F, a[2] - wide / 2.0F - 0.1F, r * 0.35F, 6);
    }
}
