package com.reiko.cars.custom;

import com.reiko.cars.custom.FrameKind.EngineSize;
import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.turbo.Sizes;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.Nullable;

/**
 * What turbos that are built by hand look like: their wheels and what's round those are as big as they were made, and charge pipes go from one to wherever
 * the intercooler is and on to the intake, whatever car it is. So the pipes aren't among the mod's shapes: only their skin is, and they're bent to fit here.
 *
 * <p>All in model pixels, with everything about an engine's own foot: x to its right, y up, z to its back. The shapes themselves, and where their openings
 * are, are in {@code tools/models/custom_turbo.py}.
 */
public final class TurboShapes {
    /** How far out from an engine's port a turbo's shaft is, and how far up. */
    private static final float OUT = 1.9F;
    private static final float UP = 0.2F;
    /** How far from the middle of a core its ends are, as they're made; a heavy one's are further. */
    private static final float END = 0.5F;
    private static final float HEAVY_END = 0.8F;
    /** How much lower the pipes are at the front of the engine than over the turbo, as a hood is. */
    private static final float FALLS = 0.9F;
    /** Where the air comes out of a compressor's cover, from the middle of its core, and how far along the shaft that is from the core's end. */
    private static final float MOUTH_X = -0.95F;
    private static final float MOUTH_Y = 1.55F;
    private static final float MOUTH_Z = 0.62F;
    /** How far out pipes go to get by a radiator, clear of the wheels. */
    private static final float PAST = 7.3F;
    private static final int SIDES = 10;

    private static final Map<Sized, PartMesh> SIZED = new ConcurrentHashMap<>();
    private static final Map<Run, PartMesh> RUNS = new ConcurrentHashMap<>();
    private static final int KEPT = 400;

    private TurboShapes() {
    }

    // ---- the turbo itself ----

    /** Where one of a core's turbos is, by the middle of it, and whether it's the other way over. */
    public record Unit(float x, float y, float z, boolean mirrored) {
    }

    private record Sized(PartMesh mesh, float across, float from, float moved) {
    }

    /** How much bigger than it's made what goes round a wheel of {@code mm} is. */
    public static float scale(double mm) {
        return (float) Math.pow(mm / 50.0, 0.75);
    }

    /** How far behind the middle of {@code core} its turbine is. */
    static float end(CustomPart core) {
        return core.is("turbocore_heavy") ? HEAVY_END : END;
    }

    /** How big what the exhaust goes through is, against one round an ordinary wheel. */
    static float turbine(Fitted turbo) {
        return wheel(turbo, PartSlot.TURBINE_WHEEL);
    }

    private static float wheel(Fitted turbo, PartSlot slot) {
        return scale(Sizes.wheel(turbo.part(), turbo.inside().get(slot)));
    }

    /** Where {@code turbo}'s core is, from an engine's port or the middle of a stand: twice, for two. A V engine has one on either side. */
    static List<Unit> units(Fitted turbo, @Nullable CustomPart engine) {
        float big = Math.max(wheel(turbo, PartSlot.TURBINE_WHEEL), wheel(turbo, PartSlot.COMPRESSOR_WHEEL));
        float more = Math.max(0.0F, big - 1.0F);
        float x = OUT + more * 1.1F;
        // (It hangs lower the bigger it is, and on a tall engine: there's a hood to shut over it.)
        float y = UP - more * 1.3F - (engine == null ? 0.0F : Math.max(0.0F, FrameKind.engine(engine).port() - 4.4F) * 0.7F);
        if (turbo.part().stat("turbos") < 2.0F) {
            return List.of(new Unit(x, y, 0.0F, false));
        }
        if (engine != null && isWide(engine)) {
            EngineSize size = FrameKind.engine(engine);
            return List.of(new Unit(x, y, 0.0F, false), new Unit(-x - 2.0F * size.side(), y, 0.0F, true));
        }
        float apart = 1.25F + big * 0.95F;
        return List.of(new Unit(x, y, -apart, false), new Unit(x, y, apart, false));
    }

    /** Whether it has cylinders on both sides. */
    static boolean isWide(CustomPart engine) {
        String family = Engines.family(engine);
        return family.startsWith("v") || family.startsWith("flat") || family.equals("big_v8") || family.equals("long_v8") || family.equals("screamer");
    }

    /** The shape of what's in {@code slot} of {@code turbo}, or of one that would be, as big as it is there. */
    static PartMesh inside(Fitted turbo, PartSlot slot, Fitted part) {
        PartMesh mesh = PartMesh.of(part.part().id(), "one");
        float end = end(turbo.part());
        return switch (slot) {
            case TURBINE_WHEEL -> sized(mesh, scale(Sizes.wheel(turbo.part(), part)), END, end - END);
            case COMPRESSOR_WHEEL -> sized(mesh, scale(Sizes.wheel(turbo.part(), part)), -END, END - end);
            case TURBINE_HOUSING, WASTEGATE -> sized(mesh, wheel(turbo, PartSlot.TURBINE_WHEEL), END, end - END);
            case COMPRESSOR_COVER -> sized(mesh, wheel(turbo, PartSlot.COMPRESSOR_WHEEL), -END, END - end);
            default -> mesh;
        };
    }

    /** {@code mesh}, {@code across} times as big about a shaft along z, from {@code from} along that, and then moved along it. */
    static PartMesh sized(PartMesh mesh, float across, float from, float moved) {
        if (Math.abs(across - 1.0F) < 1.0E-3F && moved == 0.0F) {
            return mesh;
        }
        if (SIZED.size() > KEPT) {
            SIZED.clear();
        }
        return SIZED.computeIfAbsent(new Sized(mesh, across, from, moved), key -> {
            PartMesh.Maker out = new PartMesh.Maker(mesh);
            for (int face = 0; face < mesh.faces; face++) {
                for (int i = 0; i < 4; i++) {
                    int c = face * 12 + i * 3;
                    out.corner(new float[] {mesh.corners[c] * across, mesh.corners[c + 1] * across, from + (mesh.corners[c + 2] - from) * across + moved}, mesh.uvs[face * 8 + i * 2],
                            mesh.uvs[face * 8 + i * 2 + 1]);
                }
                out.face(mesh, face, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
            return out.make(mesh.plate);
        });
    }

    /** An intercooler's shape, as thick as it was made: its back stays where it is. */
    static PartMesh cooler(Fitted cooler, String model) {
        PartMesh mesh = PartMesh.of(cooler.part().id(), model);
        float thick = 0.55F + 0.45F * (float) (Sizes.core(cooler) / 3.0);
        if (Math.abs(thick - 1.0F) < 1.0E-3F || model.equals("front")) {
            return mesh;
        }
        if (SIZED.size() > KEPT) {
            SIZED.clear();
        }
        return SIZED.computeIfAbsent(new Sized(mesh, thick, BACK, 0.0F), key -> {
            PartMesh.Maker out = new PartMesh.Maker(mesh);
            for (int face = 0; face < mesh.faces; face++) {
                for (int i = 0; i < 4; i++) {
                    int c = face * 12 + i * 3;
                    out.corner(new float[] {mesh.corners[c], mesh.corners[c + 1], BACK + (mesh.corners[c + 2] - BACK) * thick}, mesh.uvs[face * 8 + i * 2], mesh.uvs[face * 8 + i * 2 + 1]);
                }
                out.face(mesh, face, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
            return out.make(mesh.plate);
        });
    }

    // ---- an intercooler, and where it is ----

    /** The back of an intercooler's core, from a radiator's foot. */
    private static final float BACK = -1.1F;

    /** Where air goes in and out of an intercooler, from its own zero, and which way it's going there. */
    private record Ports(float[] in, float[] into, float[] out, float[] outward) {
    }

    private static Ports ports(CustomPart cooler) {
        return switch (cooler.id()) {
            case "intercooler_side" -> new Ports(new float[] {7.5F, 2.7F, -0.9F}, new float[] {0, 0, -1}, new float[] {9.0F, 0.8F, -0.9F}, new float[] {0, 0, 1});
            case "intercooler_race" -> new Ports(new float[] {6.7F, 0.8F, -1.75F}, new float[] {-1, 0, 0}, new float[] {-6.7F, 0.8F, -1.75F}, new float[] {-1, 0, 0});
            case "intercooler_truck" -> new Ports(new float[] {8.6F, 4.6F, -1.75F}, new float[] {-1, 0, 0}, new float[] {-8.6F, 4.6F, -1.75F}, new float[] {-1, 0, 0});
            case "intercooler_water" -> new Ports(new float[] {0.0F, 0.9F, -2.0F}, new float[] {0, 0, 1}, new float[] {0.9F, 1.9F, 0.4F}, new float[] {0, 1, 0});
            default -> new Ports(new float[] {6.0F, 0.8F, -1.75F}, new float[] {-1, 0, 0}, new float[] {-6.0F, 0.8F, -1.75F}, new float[] {-1, 0, 0});
        };
    }

    /** Whether it's cooled by water, and sits beside the engine with only its radiator out in front. */
    static boolean isWater(CustomPart cooler) {
        return cooler.is("intercooler_water");
    }

    /**
     * Where an intercooler's zero is from the foot of the engine at {@code engine}: at the foot of the radiator, out in front of that, if they're at the same
     * end of the car; or else hard up against the front of the engine.
     */
    static float[] cooled(FrameKind frame, Place engine, EngineSize size, CustomPart cooler, boolean front) {
        if (isWater(cooler) && !front) {
            return new float[] {-size.side() - 1.3F, size.port() - 0.6F, -0.4F};
        }
        List<Place> radiators = frame.places("radiator");
        float turn = engine.turned() ? -1.0F : 1.0F;
        if (!radiators.isEmpty() && radiators.getFirst().turned() == engine.turned()) {
            Place at = radiators.getFirst();
            return new float[] {(at.x() - engine.x()) * turn, at.y() - engine.y(), (at.z() - engine.z()) * turn};
        }
        return new float[] {0.0F, 1.2F, -size.half() - 1.2F};
    }

    // ---- the pipes ----

    /** Pipes made of {@code part}, {@code thick} from the middle to the outside, going by {@code ways}: x, y and z of each corner of each, one after another. */
    private record Run(String part, float thick, List<List<Float>> ways) {
    }

    /** Which way pipes go: the shape of them, and where on them there's room for a valve. */
    public record Piped(PartMesh mesh, float[] valve) {
    }

    /**
     * The pipes for what's on {@code build} in {@code frame}, whose blower is {@code blower}, as thick as {@code pipes} are: from that to the intercooler if
     * there is one, and from there into the intake.
     */
    static Piped pipes(FrameKind frame, Build build, Fitted blower, Fitted pipes) {
        Place at = frame.places("engine").getFirst();
        CustomPart engine = build.part(PartSlot.ENGINE);
        EngineSize size = FrameKind.engine(engine);
        CustomPart cooler = build.part(PartSlot.INTERCOOLER);
        CustomPart intake = build.part(PartSlot.INTAKE);
        float r = (float) Sizes.pipe(pipes) * 0.2F + 0.02F;
        float ahead = -size.half() - 1.0F - r;

        // Out of the blower, or both of them, and to the front of the engine.
        List<List<float[]>> ways = new ArrayList<>();
        List<float[]> hot = new ArrayList<>();
        float high = 0.0F;
        if (blower.part().isTurboCore()) {
            float big = wheel(blower, PartSlot.COMPRESSOR_WHEEL);
            List<Unit> units = units(blower, engine);
            float[] first = mouth(blower, units.getLast(), size, big);
            float[] other = units.size() < 2 ? null : mouth(blower, units.getFirst(), size, big);
            if (other != null && units.getLast().mirrored()) { // (one each side: the left one's pipe comes across the front to the right one's)
                high = first[1] + 0.45F + r;
                ways.add(List.of(first, new float[] {first[0], high, first[2]}, new float[] {first[0], high - FALLS, ahead}, new float[] {other[0], high - FALLS, ahead}));
                first = other;
                other = null;
            }
            high = first[1] + 0.45F + r;
            hot.add(first);
            hot.add(new float[] {first[0], high, first[2]});
            if (other != null) {
                ways.add(List.of(other, new float[] {other[0], high, other[2]}));
            }
        } else if (blower.part().isBlowerCase()) { // (its cover's a turbo's, the other way round, and there's a belt to get past)
            float big = BlowerShapes.cover(blower);
            float[] zero = BlowerShapes.at(blower, size);
            float[] first = {zero[0] - MOUTH_X * big, zero[1] + MOUTH_Y * big, zero[2] + END + MOUTH_Z * big};
            ahead = Math.min(ahead, BlowerShapes.plane(build, size) - 0.9F - r);
            high = first[1] + 0.45F + r;
            hot.add(first);
            hot.add(new float[] {first[0], high, first[2]});
        } else if (blower.part().is("supercharger_centrifugal")) {
            hot.add(new float[] {size.side() + 1.3F, size.top() - 0.3F, 1.2F - size.half()});
            high = size.top() + 0.9F + r;
            hot.add(new float[] {size.side() + 1.3F, high, 1.2F - size.half()});
        } else {
            boolean twin = blower.part().is("turbo_twin");
            float z = 0.6F + (twin ? 0.8F : -1.5F);
            high = size.port() + 2.5F + r;
            hot.add(new float[] {size.side() + 2.1F, size.port() + 1.1F, z});
            hot.add(new float[] {size.side() + 2.1F, high, z});
            if (twin) {
                ways.add(List.of(new float[] {size.side() + 2.1F, size.port() + 0.9F, -3.2F}, new float[] {size.side() + 2.1F, high, -3.2F}));
            }
        }
        float x = hot.getLast()[0];

        // Into the intake, from in front of it.
        float[] mouth = {0.0F, size.top() + 0.9F, -0.8F * size.half()};
        if (intake != null) {
            PartMesh mesh = PartMesh.of(intake.id(), "one");
            boolean aside = mesh.min[1] < -1.0F; // (its box is down beside the engine, and its throat's all there is on top)
            mouth = new float[] {aside ? 0.0F : mesh.middle(0), size.top() + Math.min(1.5F, mesh.max[1] * 0.5F), aside ? -1.6F : mesh.min[2] + 0.4F};
        }
        float[] before = {mouth[0], mouth[1], Math.min(mouth[2] - 2.0F, ahead)};
        List<float[]> cold = new ArrayList<>();
        if (cooler == null) {
            hot.add(new float[] {x, high - FALLS, ahead});
            hot.add(new float[] {before[0], Math.max(before[1], Math.min(high, before[1] + 0.5F)), ahead});
            hot.set(hot.size() - 1, new float[] {before[0], before[1], ahead});
            hot.add(mouth);
        } else {
            Ports ports = ports(cooler);
            float[] zero = cooled(frame, at, size, cooler, false);
            float[] in = add(zero, ports.in);
            float[] out = add(zero, ports.out);
            if (isWater(cooler)) {
                hot.add(new float[] {x, high - FALLS, ahead});
                hot.add(new float[] {in[0], in[1], ahead});
                hot.add(in);
                cold.add(out);
                cold.add(new float[] {out[0], Math.max(out[1] + 1.0F, mouth[1]), out[2]});
                cold.add(new float[] {out[0] + 0.6F, mouth[1], before[2] + 0.8F});
                cold.add(new float[] {mouth[0], mouth[1], before[2] + 0.8F});
                cold.add(mouth);
            } else {
                boolean near = zero[2] > ahead - 2.4F; // (right up against it)
                float past = Math.max(PAST, Math.abs(in[0]) + 0.4F + r);
                float back = near ? ahead + 1.8F : Math.min(in[2] + 3.6F, ahead - 0.6F);
                hot.add(new float[] {x, high - FALLS, ahead + 0.6F});
                if (ports.into[0] != 0.0F) {
                    hot.add(new float[] {past, in[1], back});
                    hot.add(new float[] {past, in[1], in[2]});
                } else {
                    hot.add(new float[] {in[0], in[1], back});
                }
                hot.add(in);
                cold.add(out);
                if (ports.outward[0] != 0.0F) {
                    cold.add(new float[] {-past, out[1], out[2]});
                    cold.add(new float[] {-past, out[1], back});
                    float side = Math.max(2.4F, size.side() * 0.7F);
                    cold.add(new float[] {-side, (out[1] + mouth[1]) * 0.5F + 0.6F, ahead - 0.2F});
                } else {
                    cold.add(new float[] {out[0], out[1], back});
                    cold.add(new float[] {size.side() * 0.6F, out[1] + 0.4F, ahead - 1.0F - 2.0F * r});
                    cold.add(new float[] {mouth[0], mouth[1] - 1.0F, ahead - 1.0F - 2.0F * r});
                }
                cold.add(before);
                cold.add(mouth);
            }
        }
        ways.addFirst(hot);
        if (!cold.isEmpty()) {
            ways.add(cold);
        }
        List<float[]> last = cold.isEmpty() ? hot : cold;
        int from = Math.max(0, last.size() - (cold.isEmpty() ? 2 : 3)); // (behind an intercooler, where it's still on its way up)
        float[] a = last.get(from);
        float[] b = last.get(from + 1);
        float[] valve = {a[0] + (b[0] - a[0]) * 0.55F, a[1] + (b[1] - a[1]) * 0.55F + r * 0.8F, a[2] + (b[2] - a[2]) * 0.55F};
        return new Piped(swept(pipes.part().id(), r, ways), valve);
    }

    /** Pipe, or line, with the skin of {@code part}, {@code r} thick from its middle, that goes by every corner of each of {@code ways}. */
    static PartMesh swept(String part, float r, List<List<float[]>> ways) {
        Run run = new Run(part, r, ways.stream().map(way -> way.stream().flatMap(p -> java.util.stream.Stream.of(tidy(p[0]), tidy(p[1]), tidy(p[2]))).toList()).toList());
        if (RUNS.size() > KEPT) {
            RUNS.clear();
        }
        return RUNS.computeIfAbsent(run, TurboShapes::bent);
    }

    private static float tidy(float at) {
        return Math.round(at * 64.0F) / 64.0F;
    }

    private static float[] add(float[] a, float[] b) {
        return new float[] {a[0] + b[0], a[1] + b[1], a[2] + b[2]};
    }

    /** Where the air comes out of the cover of the turbo at {@code unit}, from the engine's foot. */
    private static float[] mouth(Fitted turbo, Unit unit, EngineSize size, float big) {
        return new float[] {size.side() + unit.x + MOUTH_X * big * (unit.mirrored ? -1.0F : 1.0F), size.port() + unit.y + MOUTH_Y * big, 0.6F + unit.z - end(turbo.part()) - MOUTH_Z * big};
    }

    // ---- bending them ----

    /** What a pipe's skin has on it, one square after another: see {@code skin} in custom_turbo.py. */
    private static final int METAL = 0;
    private static final int HOSE = 1;
    private static final int CLAMP = 2;
    private static final int SEAM = 3;
    /** How long a piece of skin is, in pixels. */
    private static final float SKIN = 4.0F;

    private static PartMesh bent(Run run) {
        PartMesh skin = PartMesh.of(run.part, "skin");
        PartMesh.Maker out = new PartMesh.Maker(skin);
        for (List<Float> way : run.ways) {
            List<float[]> corners = new ArrayList<>();
            for (int i = 0; i < way.size(); i += 3) {
                corners.add(new float[] {way.get(i), way.get(i + 1), way.get(i + 2)});
            }
            tube(out, skin, smooth(corners, run.thick), run.thick);
        }
        return out.make(null);
    }

    /** One point on the way: where it is, how far along, and whether there's a joint there. */
    private record Ring(float[] at, float along, boolean joint) {
    }

    /** The corners of {@code way} rounded off, as tightly as pipe that thick can be bent. */
    private static List<Ring> smooth(List<float[]> way, float r) {
        List<float[]> out = new ArrayList<>();
        List<Boolean> joints = new ArrayList<>();
        out.add(way.getFirst());
        joints.add(true);
        for (int i = 1; i + 1 < way.size(); i++) {
            float[] a = way.get(i - 1);
            float[] b = way.get(i);
            float[] c = way.get(i + 1);
            float ab = apart(a, b);
            float bc = apart(b, c);
            float bend = Math.min(2.0F + r, Math.min(ab, bc) * 0.48F);
            float[] from = between(b, a, bend / Math.max(0.01F, ab));
            float[] to = between(b, c, bend / Math.max(0.01F, bc));
            if (ab > 9.0F) { // (a long way's in two pieces, with a hose between them)
                out.add(between(a, b, 0.5F));
                joints.add(true);
            }
            for (int step = 0; step <= 5; step++) {
                float t = step / 5.0F;
                float[] p = between(between(from, b, t), between(b, to, t), t);
                out.add(p);
                joints.add(false);
            }
        }
        out.add(way.getLast());
        joints.add(true);
        List<Ring> rings = new ArrayList<>();
        float along = 0.0F;
        for (int i = 0; i < out.size(); i++) {
            if (i > 0) {
                float gone = apart(out.get(i - 1), out.get(i));
                if (gone < 0.02F) {
                    continue;
                }
                along += gone;
            }
            rings.add(new Ring(out.get(i), along, joints.get(i)));
        }
        return rings;
    }

    private static void tube(PartMesh.Maker out, PartMesh skin, List<Ring> rings, float r) {
        if (rings.size() < 2) {
            return;
        }
        // Which way's "up" all the way along, without a twist in it.
        float[][] ways = new float[rings.size()][];
        for (int i = 0; i < ways.length; i++) {
            float[] a = rings.get(Math.max(0, i - 1)).at;
            float[] b = rings.get(Math.min(ways.length - 1, i + 1)).at;
            ways[i] = unit(new float[] {b[0] - a[0], b[1] - a[1], b[2] - a[2]});
        }
        float[][] ups = new float[ways.length][];
        float[] up = Math.abs(ways[0][1]) > 0.9F ? new float[] {0, 0, 1} : new float[] {0, 1, 0};
        for (int i = 0; i < ways.length; i++) {
            float dot = up[0] * ways[i][0] + up[1] * ways[i][1] + up[2] * ways[i][2];
            up = unit(new float[] {up[0] - dot * ways[i][0], up[1] - dot * ways[i][1], up[2] - dot * ways[i][2]});
            ups[i] = up;
        }
        for (int i = 1; i < ways.length; i++) {
            float long_ = rings.get(i).along - rings.get(i - 1).along;
            int parts = Math.max(1, (int) Math.ceil(long_ / SKIN));
            for (int part = 0; part < parts; part++) {
                float s = part / (float) parts;
                float t = (part + 1) / (float) parts;
                float from = (rings.get(i - 1).along + long_ * s) % SKIN / SKIN;
                float to = from + long_ / parts / SKIN;
                if (to > 1.0F) {
                    from = 0.0F;
                    to = Math.min(1.0F, long_ / parts / SKIN);
                }
                band(out, skin, METAL, between(rings.get(i - 1).at, rings.get(i).at, s), between(rings.get(i - 1).at, rings.get(i).at, t), ways[i - 1], ways[i], ups[i - 1], ups[i], r, r, from, to);
            }
        }
        float whole = rings.getLast().along;
        for (int i = 0; i < ways.length; i++) {
            if (!rings.get(i).joint) {
                continue;
            }
            // A hose over the joint, with a clamp at each end of it, and a seam where the pipe comes out of it.
            float half = r < 0.3F ? 0.35F + r * 1.5F : 0.65F + r * 0.5F;
            float from = i == 0 ? 0.0F : i == ways.length - 1 ? -2.0F * half : -half;
            if (whole < 3.0F * half) {
                continue;
            }
            float[] way = ways[i == 0 ? 0 : i];
            float[] at = rings.get(i).at;
            float fat = r + Math.min(0.12F, r * 0.5F);
            sleeve(out, skin, HOSE, at, way, ups[i], from, from + 2.0F * half, fat);
            sleeve(out, skin, CLAMP, at, way, ups[i], from + 0.18F, from + 0.40F, fat + 0.05F);
            sleeve(out, skin, CLAMP, at, way, ups[i], from + 2.0F * half - 0.40F, from + 2.0F * half - 0.18F, fat + 0.05F);
            if (i < ways.length - 1) {
                sleeve(out, skin, SEAM, at, way, ups[i], from + 2.0F * half + 0.1F, from + 2.0F * half + 0.7F, r + 0.025F);
            }
        }
    }

    /** A short straight bit of tube round the way at {@code at}, open at the ends if it's thin and shut if it isn't. */
    private static void sleeve(PartMesh.Maker out, PartMesh skin, int kind, float[] at, float[] way, float[] up, float from, float to, float r) {
        float[] a = {at[0] + way[0] * from, at[1] + way[1] * from, at[2] + way[2] * from};
        float[] b = {at[0] + way[0] * to, at[1] + way[1] * to, at[2] + way[2] * to};
        float share = Math.min(1.0F, (to - from) / SKIN);
        band(out, skin, kind, a, b, way, way, up, up, r, r, 0.0F, kind == HOSE ? share : 1.0F);
        if (kind == HOSE) {
            band(out, skin, kind, a, a, way, way, up, up, 0.0F, r, 0.0F, 0.1F);
            band(out, skin, kind, b, b, way, way, up, up, r, 0.0F, 0.0F, 0.1F);
        }
    }

    private static void band(PartMesh.Maker out, PartMesh skin, int kind, float[] a, float[] b, float[] wayA, float[] wayB, float[] upA, float[] upB, float ra, float rb, float from, float to) {
        // (The skin's squares lie flat, one behind another: its picture goes along them the way z does, and round them the way x does.)
        int face = square(skin, kind);
        int zero = corner(skin, face, false, false) * 2;
        int across = corner(skin, face, true, false) * 2;
        int behind = corner(skin, face, false, true) * 2;
        float[] sideA = cross(upA, wayA);
        float[] sideB = cross(upB, wayB);
        for (int i = 0; i < SIDES; i++) {
            float[][] at = new float[4][];
            float[] looks = new float[3];
            for (int corner = 0; corner < 4; corner++) {
                boolean end = corner == 1 || corner == 2;
                double turn = (i + (corner >= 2 ? 1 : 0)) * 2.0 * Math.PI / SIDES;
                float s = (float) Math.sin(turn);
                float c = (float) Math.cos(turn);
                float[] p = end ? b : a;
                float[] side = end ? sideB : sideA;
                float[] up = end ? upB : upA;
                float r = end ? rb : ra;
                at[corner] = new float[] {p[0] + (side[0] * s + up[0] * c) * r, p[1] + (side[1] * s + up[1] * c) * r, p[2] + (side[2] * s + up[2] * c) * r};
                for (int axis = 0; axis < 3; axis++) {
                    looks[axis] += ra == rb ? side[axis] * s + up[axis] * c : wayA[axis] * (ra < rb ? -1.0F : 1.0F);
                }
            }
            looks = unit(looks);
            for (int corner = 0; corner < 4; corner++) {
                float v = 0.02F + 0.96F * (corner == 1 || corner == 2 ? to : from);
                float u = 0.02F + 0.96F * (i + (corner >= 2 ? 1 : 0)) / SIDES;
                float[] uv = new float[2];
                for (int k = 0; k < 2; k++) {
                    float start = skin.uvs[face * 8 + zero + k];
                    uv[k] = start + (skin.uvs[face * 8 + across + k] - start) * u + (skin.uvs[face * 8 + behind + k] - start) * v;
                }
                out.corner(at[corner], uv[0], uv[1]);
            }
            out.face(skin, face, looks[0], looks[1], looks[2]);
        }
    }

    /** Which corner of a square of skin is the one to the right, or not, and at the back, or not. */
    static int corner(PartMesh skin, int face, boolean right, boolean behind) {
        for (int i = 0; i < 4; i++) {
            float x = skin.corners[face * 12 + i * 3];
            float z = skin.corners[face * 12 + i * 3 + 2];
            if (x > 1.6F == right && z - (float) Math.floor(z / 5.0F + 0.01F) * 5.0F > 2.0F == behind) {
                return i;
            }
        }
        return 0;
    }

    /** Which face of a skin is its square number {@code kind}: they're made one behind another. */
    static int square(PartMesh skin, int kind) {
        for (int face = 0; face < skin.faces; face++) {
            float z = (skin.corners[face * 12 + 2] + skin.corners[face * 12 + 8]) / 2.0F;
            if (skin.normals[face * 3 + 1] > 0.5F && Math.abs(z - (kind * 5.0F + 2.0F)) < 1.0F) {
                return face;
            }
        }
        return 0;
    }

    private static float apart(float[] a, float[] b) {
        float x = b[0] - a[0];
        float y = b[1] - a[1];
        float z = b[2] - a[2];
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    private static float[] between(float[] a, float[] b, float t) {
        return new float[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    private static float[] unit(float[] a) {
        float length = (float) Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]);
        return length < 1.0E-5F ? new float[] {0, 1, 0} : new float[] {a[0] / length, a[1] / length, a[2] / length};
    }

    private static float[] cross(float[] a, float[] b) {
        return new float[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }
}
