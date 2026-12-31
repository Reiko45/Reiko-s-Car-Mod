package com.reiko.cars.custom;

import com.reiko.cars.cooling.CoolSizes;
import com.reiko.cars.cooling.CoolSizes.Solder;
import com.reiko.cars.cooling.CoolingSystem;
import com.reiko.cars.custom.FrameKind.EngineSize;
import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.custom.FuelShapes.Bit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What cooling that's built by hand looks like: a core as wide, as tall and as thick as it's been cut, with as many fins as it has; a fan with that many blades, twisted
 * that far; a shroud that fits round both; and hoses from there to whatever engine it is.
 *
 * <p>All in model pixels. A radiator's zero is the middle of its foot, with its front to -z, as those that come in one piece have it; a water pump's is the middle of
 * its shaft. Most of this is put together here, a face at a time, out of a part's "skin": squares of what it's made of, that {@code tools/models/custom_cooling.py} paints.
 */
public final class CoolingShapes {
    private static final float PIXEL = (float) CoolingSystem.PIXEL;
    /** Where the back of a core is, from the middle of its foot; and how far behind that its shroud and the middle of its fan are. */
    private static final float BACK = 0.2F;
    private static final float SHROUD = 0.34F;
    private static final float FAN = 0.52F;
    /** How far the front of an engine sticks out, with its pulleys, and what there has to be left between that and a fan. */
    private static final float PULLEYS = 0.78F;
    private static final float LEFT = 0.12F;
    /** How much of a core is tank, at either end of it; and its bars at the sides. */
    private static final float TANK = 0.62F;
    private static final float BAR = 0.2F;
    /** How high its neck is, that the cap goes on. */
    private static final float NECK = 0.26F;
    /** How big a square of fins is, across and up; and how many of an oil cooler's plates there are on one of those. */
    private static final float FINS_WIDE = 1.6F;
    private static final float FINS_TALL = 2.0F;
    private static final int PLATES = 6;
    private static final float PLATE = 0.77F * PIXEL;
    /** How big an impeller's shape is made, in millimeters. */
    private static final double IMPELLER = 68.0;
    /** Where an engine's crankshaft is, from its foot; how big round the pulley on that is; and how far in front of the engine a water pump's belt goes round it. */
    private static final float CRANK = 2.6F;
    private static final float CRANK_ROUND = 1.25F;
    private static final float BELT = 0.68F;
    private static final float PUMP_ROUND = 0.62F;

    private static final int KEPT = 400;
    private static final Map<Object, PartMesh> MADE = new ConcurrentHashMap<>();

    private CoolingShapes() {
    }

    private static PartMesh kept(Object key, Supplier<PartMesh> make) {
        if (MADE.size() > KEPT) {
            MADE.clear();
        }
        PartMesh mesh = MADE.get(key);
        if (mesh == null) {
            mesh = make.get();
            MADE.put(key, mesh);
        }
        return mesh;
    }

    // ---- a radiator, or a water pump, by itself ----

    /** All of {@code built} that shows, about its zero: a radiator with a fan of whatever sort, or a pump with its impeller shut up inside it. */
    static List<Bit> of(Fitted built, float ahead) {
        List<Bit> out = new ArrayList<>(shell(built, ahead));
        for (PartSlot in : built.inside().slots()) {
            if (in != PartSlot.IMPELLER) {
                out.addAll(inside(built, in, built.inside().get(in), ahead));
            }
        }
        return out;
    }

    /** The core, or the body, with nothing on it. {@code ahead} is how much further forward it is than it might be. */
    static List<Bit> shell(Fitted built, float ahead) {
        return List.of(bit(null, built.part().isRadiatorCore() ? core(built) : PartMesh.of(built.part().id(), "one"), 0.0F, 0.0F, built.part().isRadiatorCore() ? BACK - ahead : 0.0F));
    }

    private static Bit bit(@Nullable PartSlot in, PartMesh mesh, float x, float y, float z) {
        return new Bit(in, mesh, x, y, z, false, false);
    }

    /** What {@code part} looks like at {@code slot} of {@code built}, wherever there's one of it. */
    static List<Bit> inside(Fitted built, PartSlot slot, Fitted part, float ahead) {
        if (!built.part().isRadiatorCore()) {
            if (slot == PartSlot.IMPELLER) {
                float big = (float) (CoolSizes.big(part, 0) / IMPELLER);
                return List.of(bit(slot, scaled(PartMesh.of(part.part().id(), "one"), big), 0.0F, 0.0F, 0.34F));
            }
            return List.of(bit(slot, PartMesh.of(part.part().id(), "one"), 0.0F, 0.92F, 0.05F));
        }
        Core core = Core.of(built);
        float back = BACK - ahead;
        return switch (slot) {
            case FAN -> {
                List<Bit> out = new ArrayList<>();
                PartMesh mesh = fan(part, (float) CoolingSystem.fan(built, part) * PIXEL / 2.0F, !built.inside().has(PartSlot.SHROUD));
                for (float x : core.middles(part.part())) {
                    out.add(bit(slot, mesh, x, core.tall / 2.0F, back + FAN));
                }
                yield out;
            }
            case SHROUD -> List.of(bit(slot, shroud(built, part, core), 0.0F, 0.0F, back));
            case RADIATOR_CAP -> List.of(bit(slot, PartMesh.of(part.part().id(), "one"), core.neck(), core.tall + NECK, back - core.thick / 2.0F));
            // Beside it, if there's room between the wheels for that; or else in the corner behind it.
            case OVERFLOW -> List.of(core.wide / 2.0F + 1.2F < 6.9F ? bit(slot, PartMesh.of(part.part().id(), "one"), core.wide / 2.0F + 0.62F, Math.max(0.0F, core.tall - 2.5F), back - 0.35F)
                    : bit(slot, PartMesh.of(part.part().id(), "one"), core.wide / 2.0F - 0.75F, Math.max(0.0F, core.tall - 2.9F), back + 0.95F));
            default -> List.of();
        };
    }

    /** How high the middle of {@code built} is on a stand, and what that turns about. */
    static float axis(Fitted built) {
        return built.part().isRadiatorCore() ? Core.of(built).tall / 2.0F : 0.0F;
    }

    /** How big a core is, all in pixels, and whether its tanks are at its sides. */
    private record Core(float wide, float tall, float thick, boolean sideways, Fitted fitted) {
        static Core of(Fitted core) {
            return new Core((float) CoolSizes.big(core, 0) * PIXEL, (float) CoolSizes.big(core, 1) * PIXEL, Math.max(0.3F, (float) CoolingSystem.thick(core.part(), core.setting()) * PIXEL),
                    core.part().is("radcore_aluminum"), core);
        }

        /** Where the fins are: from here to there, across and up. */
        float[] fins() {
            return sideways ? new float[] {-wide / 2.0F + TANK, BAR, wide / 2.0F - TANK, tall - BAR} : new float[] {-wide / 2.0F + BAR, TANK, wide / 2.0F - BAR, tall - TANK};
        }

        float neck() {
            return wide / 2.0F - (sideways ? TANK * 0.5F : 1.0F);
        }

        /** Where the middle of each of a fan's wheels is, across. */
        float[] middles(CustomPart fan) {
            return fan.stat("fans") > 1.0F ? new float[] {-wide / 4.0F, wide / 4.0F} : new float[] {0.0F};
        }

        /** Where the hot water comes in, and where it goes out again: x and y. */
        float[][] ends() {
            float x = wide / 2.0F - (sideways ? TANK * 0.5F : Math.min(1.1F, wide * 0.2F));
            float y = sideways ? Math.min(0.85F, tall * 0.2F) : TANK * 0.5F;
            return new float[][] {{-x, tall - y}, {x, y}};
        }
    }

    // ---- the core ----

    private static final int COARSE = 0;
    private static final int MIDDLING = 1;
    private static final int FINE = 2;
    private static final int METAL = 3;
    private static final int SIDE = 4;
    private static final int SEAM = 5;
    private static final int DRIPS = 6;

    private static PartMesh core(Fitted fitted) {
        Core core = Core.of(fitted);
        double count = CoolSizes.CORE.at(fitted.setting(), 3);
        int fins = count < 12.5 ? COARSE : count < 17.0 ? MIDDLING : FINE;
        int seam = CoolingSystem.solder(fitted) == Solder.LEAKS ? DRIPS : SEAM;
        PartMesh skin = PartMesh.of(fitted.part().id(), "skin");
        return kept(List.of("core", skin.key(), core.wide, core.tall, core.thick, fins, seam), () -> {
            Skin out = new Skin(skin);
            float front = -core.thick;
            float[] at = core.fins();
            boolean heavy = fitted.part().is("radcore_heavy");
            out.tiles(fins, at[0], at[1], at[2], at[3], front, -1.0F, FINS_WIDE, FINS_TALL);
            out.tiles(fins, at[0], at[1], at[2], at[3], 0.0F, 1.0F, FINS_WIDE, FINS_TALL);
            float half = core.wide / 2.0F;
            if (core.sideways) {
                out.box(SIDE, -half + TANK, 0.0F, front - 0.03F, half - TANK, BAR, 0.03F);
                out.box(SIDE, -half + TANK, core.tall - BAR, front - 0.03F, half - TANK, core.tall, 0.03F);
                for (int side = -1; side <= 1; side += 2) {
                    // Round on the outside, and flat where the tubes go in.
                    float in = side * (half - TANK);
                    out.along(METAL, false, round(in, side * half, front - 0.1F, 0.1F), 0.0F, core.tall);
                    out.box(seam, Math.min(in, in - side * 0.09F), 0.04F, front - 0.07F, Math.max(in, in - side * 0.09F), core.tall - 0.04F, 0.07F);
                }
                out.tube(METAL, new float[] {core.neck(), core.tall - 0.1F, front / 2.0F}, new float[] {core.neck(), core.tall + NECK, front / 2.0F}, 0.27F, 0.27F, 8);
            } else {
                for (int side = -1; side <= 1; side += 2) {
                    float a = side * half;
                    out.box(SIDE, Math.min(a, a - side * BAR), TANK * 0.6F, front - 0.05F, Math.max(a, a - side * BAR), core.tall - TANK * 0.6F, 0.05F);
                }
                for (int up = 0; up < 2; up++) {
                    float in = up == 0 ? TANK : core.tall - TANK;
                    float edge = up == 0 ? 0.0F : core.tall;
                    if (heavy) { // (cast, with a flange that's bolted down all round)
                        out.box(METAL, -half, Math.min(in, edge), front - 0.12F, half, Math.max(in, edge), 0.12F);
                        out.box(SIDE, -half - 0.08F, in - 0.09F, front - 0.22F, half + 0.08F, in + 0.09F, 0.22F);
                        int bolts = Math.max(3, Math.round(core.wide / 1.1F));
                        for (int i = 0; i < bolts; i++) {
                            float x = -half + core.wide * (i + 0.5F) / bolts;
                            out.box(seam, x - 0.08F, in - 0.13F, front - 0.21F, x + 0.08F, in + 0.13F, front - 0.13F);
                            out.box(seam, x - 0.08F, in - 0.13F, 0.13F, x + 0.08F, in + 0.13F, 0.21F);
                        }
                    } else {
                        out.along(METAL, true, round(in, edge, front - 0.1F, 0.1F), -half, half);
                        out.box(seam, -half + 0.03F, in - 0.05F, front - 0.12F, half - 0.03F, in + 0.05F, 0.12F);
                    }
                }
                out.tube(METAL, new float[] {core.neck(), core.tall - 0.1F, front / 2.0F}, new float[] {core.neck(), core.tall + NECK, front / 2.0F}, 0.27F, 0.27F, 8);
            }
            for (float[] end : core.ends()) {
                out.tube(METAL, new float[] {end[0], end[1], -0.05F}, new float[] {end[0], end[1], 0.5F}, 0.3F, 0.3F, 8);
            }
            return out.make();
        });
    }

    /** The outline of a tank, from the flat of it at {@code in} to the round of it at {@code out}, as thick as from {@code front} to {@code back}: how far out, and how far back. */
    private static float[][] round(float in, float out, float front, float back) {
        float deep = back - front;
        float far = in + (out - in) * 0.62F;
        float most = in + (out - in) * 0.92F;
        return new float[][] {{in, front}, {far, front}, {most, front + deep * 0.16F}, {out, front + deep * 0.36F}, {out, back - deep * 0.36F}, {most, back - deep * 0.16F}, {far, back}, {in, back}};
    }

    // ---- the fan ----

    private static final int BLADE = 0;
    private static final int HUB = 1;
    private static final int MOTOR = 2;
    private static final int ARM = 3;
    private static final int BADGE = 4;

    /** A fan {@code round} from its middle to its tips; {@code bare}, with nothing round it but a ring of its own, if it has a motor to hold up. */
    private static PartMesh fan(Fitted fan, float round, boolean bare) {
        int blades = (int) CoolSizes.big(fan, 1);
        double pitch = Math.toRadians(CoolSizes.big(fan, 2));
        PartMesh skin = PartMesh.of(fan.part().id(), "skin");
        int spun = CoolingSystem.spun(fan.part());
        return kept(List.of("fan", skin.key(), round, blades, pitch, bare), () -> {
            Skin out = new Skin(skin);
            float hub = Math.min(0.85F, round * 0.3F);
            float chord = (float) Math.min(1.0, 5.2 * round / blades / 3.0);
            // Each blade's bent forward at the tip, and twisted less there than at its foot, for going faster.
            int parts = 3;
            for (int i = 0; i < blades; i++) {
                double start = 2.0 * Math.PI * i / blades;
                float[][] lead = new float[parts + 1][];
                float[][] trail = new float[parts + 1][];
                for (int j = 0; j <= parts; j++) {
                    float t = j / (float) parts;
                    float r = hub * 0.92F + (round - hub * 0.92F) * t;
                    double twist = pitch * (1.12 - 0.24 * t);
                    double wide = chord * (0.78 + 0.34 * t - (j == parts ? 0.16 : 0.0));
                    double middle = start + 0.16 * t * t;
                    double off = wide * Math.cos(twist) / 2.0 / Math.max(0.3, r);
                    float deep = (float) Math.min(0.2, wide * Math.sin(twist) / 2.0);
                    lead[j] = new float[] {r * (float) Math.cos(middle + off), r * (float) Math.sin(middle + off), -deep};
                    trail[j] = new float[] {r * (float) Math.cos(middle - off), r * (float) Math.sin(middle - off), deep};
                }
                for (int j = 0; j < parts; j++) {
                    float[][] at = {lead[j], lead[j + 1], trail[j + 1], trail[j]};
                    float s = (float) Math.sin(start);
                    float c = (float) Math.cos(start);
                    float tip = (float) Math.sin(pitch);
                    float flat = (float) Math.cos(pitch);
                    out.square(BLADE, at, 0.0F, 1.0F, j / (float) parts, (j + 1) / (float) parts, -s * tip, c * tip, flat);
                    out.square(BLADE, at, 0.0F, 1.0F, j / (float) parts, (j + 1) / (float) parts, s * tip, -c * tip, -flat);
                }
            }
            float[] zero = {0.0F, 0.0F, 0.0F};
            out.tube(HUB, new float[] {0, 0, 0.14F}, new float[] {0, 0, -0.16F}, hub, hub * 0.88F, 12);
            if (spun == CoolingSystem.MOTOR) {
                out.tube(MOTOR, zero, new float[] {0, 0, 0.42F}, Math.min(0.62F, hub * 0.9F), Math.min(0.52F, hub * 0.8F), 10);
                float far = round + 0.12F;
                for (int i = 0; i < 4; i++) {
                    double angle = Math.PI * (0.25 + 0.5 * i);
                    out.strut(ARM, (float) Math.cos(angle), (float) Math.sin(angle), hub * 0.6F, far, 0.27F, 0.06F, 0.05F);
                }
                if (bare) {
                    out.ring(ARM, far - 0.04F, far + 0.05F, -0.12F, 0.32F, 24);
                }
            } else {
                boolean clutch = spun == CoolingSystem.CLUTCH;
                if (clutch) { // (its fins are what keep the oil in it from cooking)
                    out.tube(MOTOR, new float[] {0, 0, -0.16F}, new float[] {0, 0, -0.34F}, hub * 0.8F, hub * 0.62F, 12);
                }
                out.tube(BADGE, new float[] {0, 0, 0.14F}, new float[] {0, 0, 0.5F}, 0.34F, 0.34F, 8);
            }
            return out.make();
        });
    }

    // ---- what's round it ----

    private static final int PANEL = 0;
    private static final int LIP = 1;
    private static final int FLAP = 2;
    private static final int DUCT = 3;

    private static PartMesh shroud(Fitted built, Fitted shroud, Core core) {
        Fitted fan = built.inside().get(PartSlot.FAN);
        float round = (fan == null ? Math.min(core.tall, core.wide) / 2.0F - 0.1F : (float) CoolingSystem.fan(built, fan) * PIXEL / 2.0F) + 0.07F;
        float[] middles = fan == null ? new float[] {0.0F} : core.middles(fan.part());
        PartMesh skin = PartMesh.of(shroud.part().id(), "skin");
        return kept(List.of("shroud", skin.key(), core.wide, core.tall, core.thick, core.sideways, round, middles.length), () -> {
            Skin out = new Skin(skin);
            float[] at = core.fins();
            float y = core.tall / 2.0F;
            // From the edges of the core to a hole round each fan: straight out from there, and round it.
            for (int k = 0; k < middles.length; k++) {
                float left = k == 0 ? at[0] : 0.0F;
                float right = k == middles.length - 1 ? at[2] : 0.0F;
                List<Double> turns = new ArrayList<>();
                for (int i = 0; i < 24; i++) {
                    turns.add(2.0 * Math.PI * i / 24);
                }
                for (float x : new float[] {left, right}) { // (and to every corner)
                    for (float up : new float[] {at[1], at[3]}) {
                        turns.add(Mth.positiveModulo(Math.atan2(up - y, x - middles[k]), 2.0 * Math.PI));
                    }
                }
                turns.sort(null);
                for (int i = 0; i < turns.size(); i++) {
                    double a = turns.get(i);
                    double b = i + 1 < turns.size() ? turns.get(i + 1) : turns.getFirst() + 2.0 * Math.PI;
                    if (b - a < 1.0E-3) {
                        continue;
                    }
                    float[] ia = spoke(middles[k], y, a, round);
                    float[] ib = spoke(middles[k], y, b, round);
                    float[] oa = spoke(middles[k], y, a, Math.max(round, reach(a, left - middles[k], right - middles[k], at[1] - y, at[3] - y)));
                    float[] ob = spoke(middles[k], y, b, Math.max(round, reach(b, left - middles[k], right - middles[k], at[1] - y, at[3] - y)));
                    float[][] plate = {{oa[0], oa[1], SHROUD - 0.1F}, {ia[0], ia[1], SHROUD}, {ib[0], ib[1], SHROUD}, {ob[0], ob[1], SHROUD - 0.1F}};
                    out.square(PANEL, plate, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F);
                    out.square(PANEL, plate, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F, 0.0F, -1.0F);
                    float mx = (float) Math.cos((a + b) / 2.0);
                    float my = (float) Math.sin((a + b) / 2.0);
                    float[][] lip = {{ia[0], ia[1], SHROUD}, {ia[0], ia[1], SHROUD + 0.36F}, {ib[0], ib[1], SHROUD + 0.36F}, {ib[0], ib[1], SHROUD}};
                    out.square(LIP, lip, 0.0F, 1.0F, 0.0F, 1.0F, mx, my, 0.0F);
                    out.square(LIP, lip, 0.0F, 1.0F, 0.0F, 1.0F, -mx, -my, 0.0F);
                }
            }
            // Its sides, forward to the core.
            float deep = SHROUD - 0.1F;
            out.box(LIP, at[0], at[1] - 0.04F, 0.0F, at[2], at[1] + 0.04F, deep);
            out.box(LIP, at[0], at[3] - 0.04F, 0.0F, at[2], at[3] + 0.04F, deep);
            out.box(LIP, at[0] - 0.04F, at[1], 0.0F, at[0] + 0.04F, at[3], deep);
            out.box(LIP, at[2] - 0.04F, at[1], 0.0F, at[2] + 0.04F, at[3], deep);
            if (shroud.part().is("shroud_aluminum")) { // rubber flaps, where there's room for them
                float x = at[2] - 0.55F;
                for (int side = -1; side <= 1; side += 2) {
                    for (float up : new float[] {y - core.tall * 0.24F, y + core.tall * 0.24F}) {
                        if (Math.hypot(x - middles[middles.length - 1] - 0.4F, up - y) > round + 0.1F) {
                            out.box(FLAP, side * x - 0.36F, up - 0.3F, SHROUD - 0.06F, side * x + 0.36F, up + 0.3F, SHROUD + 0.05F);
                        }
                    }
                }
            } else if (shroud.part().stat("ducts") > 0.0F) { // boards out in front, that get wider on the way
                float front = -core.thick;
                float wider = 0.28F;
                float[][] corners = {{at[0], at[1]}, {at[2], at[1]}, {at[2], at[3]}, {at[0], at[3]}};
                for (int i = 0; i < 4; i++) {
                    float[] p = corners[i];
                    float[] q = corners[(i + 1) % 4];
                    float[][] board = {{p[0], p[1], front}, {p[0] + Math.signum(p[0]) * wider, p[1] + Math.signum(p[1] - y) * wider * 0.4F, front - 0.75F},
                            {q[0] + Math.signum(q[0]) * wider, q[1] + Math.signum(q[1] - y) * wider * 0.4F, front - 0.75F}, {q[0], q[1], front}};
                    float nx = (p[0] + q[0]) / 2.0F;
                    float ny = (p[1] + q[1]) / 2.0F - y;
                    out.square(DUCT, board, 0.0F, 1.0F, 0.0F, 1.0F, nx, ny, 0.0F);
                    out.square(DUCT, board, 0.0F, 1.0F, 0.0F, 1.0F, -nx, -ny, 0.0F);
                }
            }
            return out.make();
        });
    }

    private static float[] spoke(float x, float y, double angle, float r) {
        return new float[] {x + r * (float) Math.cos(angle), y + r * (float) Math.sin(angle)};
    }

    /** How far it is from the middle to the edge of a rectangle, going along {@code angle}. */
    private static float reach(double angle, float left, float right, float down, float up) {
        double c = Math.cos(angle);
        double s = Math.sin(angle);
        double across = Math.abs(c) < 1.0E-6 ? 1.0E6 : (c > 0 ? right : left) / c;
        double over = Math.abs(s) < 1.0E-6 ? 1.0E6 : (s > 0 ? up : down) / s;
        return (float) Math.min(across, over);
    }

    // ---- where it all goes on a car ----

    /** How much further forward the radiator on {@code build} has to be, for its fan to have room in front of the engine. */
    static float ahead(FrameKind frame, Build build) {
        Fitted core = CoolingSystem.core(build);
        CustomPart engine = build.part(PartSlot.ENGINE);
        if (core == null || engine == null || !core.inside().has(PartSlot.FAN) || !CoolingSystem.isFacing(frame)) {
            return 0.0F;
        }
        float gap = Math.abs(frame.places("engine").getFirst().z() - frame.places("radiator").getFirst().z()) - FrameKind.engine(engine).half();
        return Mth.clamp(BACK + FAN + 0.45F + PULLEYS + LEFT - gap, 0.0F, 0.85F);
    }

    /** Where a water pump is, from the foot of an engine that size: low at the front, on the side with nothing else on it. */
    static float[] pump(EngineSize engine) {
        return new float[] {-engine.side() * 0.73F - 0.75F, CRANK + Math.min(1.3F, (engine.top() - CRANK) * 0.35F), 0.35F - engine.half()};
    }

    /** The belt that turns {@code pump}, about the engine's foot; or null for one with a motor. */
    @Nullable
    static PartMesh belt(Fitted pump, EngineSize engine) {
        if (CoolingSystem.spun(pump.part()) == CoolingSystem.MOTOR) {
            return null;
        }
        PartMesh skin = PartMesh.of(pump.part().id(), "skin");
        float[] at = pump(engine);
        return kept(List.of("belt", skin.key(), engine.side(), engine.top(), engine.half()), () -> BlowerShapes.loop(skin, new float[] {0.0F, CRANK, -engine.half() - BELT}, CRANK_ROUND + 0.09F,
                new float[] {at[0], at[1], -engine.half() - BELT}, PUMP_ROUND + 0.09F, 0.15F, 0.0F, engine.half()));
    }

    /** A place on something that's in a car, or a way it's facing, as it is from {@code engine}'s foot; and the other way about. */
    private static float[] from(Place engine, Place other, float x, float y, float z) {
        float turn = other.turned() ? -1.0F : 1.0F;
        float back = engine.turned() ? -1.0F : 1.0F;
        return new float[] {(other.x() + x * turn - engine.x()) * back, other.y() + y - engine.y(), (other.z() + z * turn - engine.z()) * back};
    }

    /** Where the two hoses go on {@code radiator}, whoever made it, from its own foot: x, y and z of the hot end and the cool one. */
    private static float[][] ends(FrameKind frame, Build build, Fitted radiator) {
        if (radiator.part().isRadiatorCore()) {
            float z = BACK - ahead(frame, build) + 0.3F;
            float[][] ends = Core.of(radiator).ends();
            float sinks = CoolingSystem.sinks(frame, radiator);
            return new float[][] {{ends[0][0], ends[0][1] - sinks, z}, {ends[1][0], ends[1][1] - sinks, z}};
        }
        float[] stock = stock(radiator.part());
        return new float[][] {{-stock[0] / 2.0F + 1.6F, stock[1] - 0.8F, stock[2] / 2.0F}, {stock[0] / 2.0F - 1.6F, 0.9F, stock[2] / 2.0F}};
    }

    /** How wide, how tall and how thick one that comes in one piece is: as custom_mech.py has them. */
    private static float[] stock(CustomPart radiator) {
        return switch (radiator.id()) {
            case "radiator_small" -> new float[] {7.0F, 4.2F, 0.9F};
            case "radiator_large" -> new float[] {12.6F, 5.2F, 1.4F};
            case "radiator_race" -> new float[] {13.4F, 5.4F, 1.8F};
            default -> new float[] {10.0F, 4.8F, 1.0F};
        };
    }

    /** How thick a coolant hose is, from its middle to its outside. */
    static float thick(Fitted hoses) {
        return (float) (CoolSizes.big(hoses, 0) + 9.0) / 10.0F * PIXEL / 2.0F;
    }

    /** The hoses on {@code build}, from its radiator to the top of its engine and back to its water pump. They're where they go on the car already. */
    static PartMesh hoses(FrameKind frame, Build build, Fitted hoses) {
        Place engine = frame.places("engine").getFirst();
        Place radiator = frame.places("radiator").getFirst();
        EngineSize size = FrameKind.engine(build.part(PartSlot.ENGINE));
        float r = thick(hoses);
        float[][] ends = ends(frame, build, build.get(PartSlot.RADIATOR));
        boolean own = build.has(PartSlot.WATER_PUMP);
        float[] pump = pump(size);
        float[] into = own ? new float[] {pump[0] - 0.1F, pump[1] - 1.05F, pump[2] + 0.1F} : new float[] {size.side() * 0.42F, 1.75F, -size.half() + 0.1F};
        float[] top = {-0.45F, size.top() - 0.7F - r, -size.half() + 0.25F};
        List<List<float[]>> ways = new ArrayList<>();
        float front = -size.half() - PULLEYS - LEFT - r;
        if (CoolingSystem.isFacing(frame)) {
            float[] hot = from(engine, radiator, ends[0][0], ends[0][1], ends[0][2]);
            float[] cool = from(engine, radiator, ends[1][0], ends[1][1], ends[1][2]);
            // Past the outside of the fan, and only in front of the engine once they're clear of it.
            float bend = Math.max(hot[2] + 0.75F, Math.min(front, hot[2] + 2.2F));
            float up = Math.max(top[1], hot[1]);
            if (isUnderCab(frame)) { // (down behind it, and in under the floor)
                float under = frame.floor - engine.y() - 2.4F - r;
                float down = hot[2] + 0.1F;
                ways.add(List.of(new float[] {hot[0], hot[1], hot[2] - 0.2F}, new float[] {hot[0], hot[1] - 0.5F, down}, new float[] {hot[0], under, down}, new float[] {top[0] - 0.9F, under, Math.max(down + 1.0F, front)}, new float[] {top[0], top[1], -size.half() - 0.5F}, top));
            } else {
                ways.add(List.of(hot, new float[] {hot[0], hot[1], bend}, new float[] {top[0] - 0.9F, up, Math.max(bend, front)}, new float[] {top[0], top[1], -size.half() - 0.5F}, top));
            }
            float low = Math.min(cool[1], CRANK - CRANK_ROUND - 0.15F - r);
            float past = Math.max(cool[2] + 0.75F, Math.min(front, cool[2] + 2.0F));
            if (own) { // (underneath the big pulley, to the other side)
                ways.add(List.of(cool, new float[] {cool[0], cool[1], past}, new float[] {CRANK_ROUND, low, front}, new float[] {into[0], low, front + 0.3F}, new float[] {into[0], Math.min(low, into[1] - 0.6F), into[2]}, into));
            } else {
                ways.add(List.of(cool, new float[] {cool[0], cool[1], past}, new float[] {into[0], into[1], front}, into));
            }
        } else {
            // At the other end of the car: along the floor beside the engine, one each side.
            float[] hot = from(engine, radiator, ends[0][0], ends[0][1], ends[0][2]);
            float[] cool = from(engine, radiator, ends[1][0], ends[1][1], ends[1][2]);
            float away = Math.signum(hot[2]);
            float low = 1.0F;
            for (int i = 0; i < 2; i++) {
                float[] end = i == 0 ? hot : cool;
                float[] to = i == 0 ? top : into;
                float side = Math.signum(end[0]) * (size.side() + 1.0F + r);
                boolean across = Math.signum(end[0]) * Math.signum(to[0]) < 0.0F;
                List<float[]> way = new ArrayList<>();
                way.add(end);
                way.add(new float[] {end[0], end[1], end[2] - away * 1.2F});
                way.add(new float[] {side, low, end[2] - away * 3.4F});
                way.add(new float[] {side, low, front - 0.4F});
                if (i == 0) {
                    way.add(new float[] {to[0], to[1], front - 0.4F});
                } else {
                    way.add(new float[] {to[0], across ? 0.6F : low, front - 0.4F});
                    way.add(new float[] {to[0], Math.min(low, to[1] - 0.5F), to[2]});
                }
                way.add(to);
                ways.add(way);
            }
        }
        return swept(engine, hoses.part(), r, ways);
    }

    /** Pipe along {@code ways}, which are from {@code engine}'s foot, where that is in the car. */
    private static PartMesh swept(Place engine, CustomPart part, float r, List<List<float[]>> ways) {
        float turn = engine.turned() ? -1.0F : 1.0F;
        return TurboShapes.swept(part.id(), r, ways.stream().map(way -> way.stream().map(p -> new float[] {engine.x() + p[0] * turn, engine.y() + p[1], engine.z() + p[2] * turn}).toList()).toList());
    }

    /** {@code radiator}, which came in one piece, without the hoses that are on it: there are others. */
    static PartMesh bald(CustomPart radiator, PartMesh mesh) {
        return kept(List.of("bald", mesh.key()), () -> {
            float[] stock = stock(radiator);
            float back = stock[2] / 2.0F;
            float[][] rods = {{-stock[0] / 2.0F + 1.6F, stock[1] - 0.8F, 0.6F, 0.2F}, {stock[0] / 2.0F - 1.6F, 0.9F, -1.0F, 0.1F}};
            PartMesh.Maker out = new PartMesh.Maker(mesh);
            for (int face = 0; face < mesh.faces; face++) {
                boolean hose = false;
                for (float[] rod : rods) {
                    boolean on = true;
                    for (int i = 0; i < 4; i++) {
                        int c = face * 12 + i * 3;
                        float along = (mesh.corners[c + 2] - back) / 2.6F;
                        on &= along > -0.15F && along < 1.15F && Math.hypot(mesh.corners[c] - rod[0] - rod[2] * along, mesh.corners[c + 1] - rod[1] - rod[3] * along) < 0.66;
                    }
                    hose |= on;
                }
                if (hose) {
                    continue;
                }
                for (int i = 0; i < 4; i++) {
                    int c = face * 12 + i * 3;
                    out.corner(new float[] {mesh.corners[c], mesh.corners[c + 1], mesh.corners[c + 2]}, mesh.uvs[face * 8 + i * 2], mesh.uvs[face * 8 + i * 2 + 1]);
                }
                out.face(mesh, face, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
            return out.make(mesh.plate);
        });
    }

    // ---- oil coolers ----

    /** What's on an oil cooler's skin, past the four squares that its lines are bent from. */
    private static final int STACK = 4;
    private static final int END = 5;
    private static final int BRACKET = 6;
    private static final int FACE = 7;

    /** An oil cooler that goes in front of a radiator, by itself: its zero's the middle of its foot, at its back. */
    static PartMesh oil(Fitted cooler) {
        int plates = (int) CoolSizes.big(cooler, 0);
        float wide = (float) CoolSizes.big(cooler, 1) * PIXEL;
        PartMesh skin = PartMesh.of(cooler.part().id(), "skin");
        return kept(List.of("oil", skin.key(), plates, wide), () -> {
            Skin out = new Skin(skin);
            float half = wide / 2.0F;
            float tall = plates * PLATE;
            float deep = cooler.part().is("oilcooler_tube") ? 0.4F : 0.5F;
            out.tiles(STACK, -half, 0.0F, half, tall, -deep, -1.0F, FINS_WIDE, PLATES * PLATE);
            out.tiles(STACK, -half, 0.0F, half, tall, 0.0F, 1.0F, FINS_WIDE, PLATES * PLATE);
            out.box(END, -half - 0.05F, -0.05F, -deep - 0.02F, half + 0.05F, 0.03F, 0.02F);
            out.box(END, -half - 0.05F, tall - 0.03F, -deep - 0.02F, half + 0.05F, tall + 0.05F, 0.02F);
            for (int side = -1; side <= 1; side += 2) {
                float x = side * half;
                if (cooler.part().is("oilcooler_tube")) { // (one long tube, that turns back at each end)
                    for (int i = 0; i + 1 < plates / 2; i++) {
                        if (i % 2 == (side + 1) / 2) {
                            float y = (i + 0.5F) * PLATE * 2.0F;
                            out.box(END, Math.min(x, x + side * 0.2F), y - 0.06F, -deep * 0.7F, Math.max(x, x + side * 0.2F), y + PLATE * 2.0F + 0.06F, -deep * 0.3F);
                        }
                    }
                } else {
                    out.box(END, Math.min(x, x + side * 0.12F), 0.0F, -deep, Math.max(x, x + side * 0.12F), tall, 0.0F);
                }
                out.tube(HOSE_END, new float[] {side * (half - 0.22F), tall, -deep / 2.0F}, new float[] {side * (half - 0.22F), tall + 0.28F, -deep / 2.0F}, 0.17F, 0.17F, 8);
                out.box(BRACKET, side * half * 0.7F - 0.06F, -0.3F, -0.1F, side * half * 0.7F + 0.06F, tall * 0.5F, 0.05F);
            }
            if (cooler.part().stat("fanned") > 0.0F) {
                float r = Math.min(half, tall / 2.0F) + 0.1F;
                out.box(BRACKET, -r, tall / 2.0F - r, 0.0F, r, tall / 2.0F + r, 0.1F);
                out.square(FACE, new float[][] {{-r, tall / 2.0F - r, 0.3F}, {-r, tall / 2.0F + r, 0.3F}, {r, tall / 2.0F + r, 0.3F}, {r, tall / 2.0F - r, 0.3F}}, 0.0F, 1.0F, 0.0F, 1.0F, 0.0F, 0.0F, 1.0F);
                out.box(END, -r, tall / 2.0F - r, 0.1F, r, tall / 2.0F + r, 0.3F);
            }
            return out.make();
        });
    }

    /** The square of a skin that a line's ends are made of. */
    private static final int HOSE_END = 1;

    /** Whether {@code frame} has its engine under the cab's floor, with the radiator right up against the front of that. */
    private static boolean isUnderCab(FrameKind frame) {
        return frame.rearType == com.reiko.cars.car.CarType.CABOVER_FRAME;
    }

    /** Where an oil cooler is on {@code frame}, from its radiator's place (or where that would be): how far up, and how far back. */
    private static float[] oilAt(FrameKind frame, Build build, Fitted cooler) {
        Fitted radiator = build.get(PartSlot.RADIATOR);
        float tall = (float) CoolSizes.big(cooler, 0) * PLATE;
        float up = 1.3F;
        float z = -0.4F;
        if (radiator != null) {
            boolean own = radiator.part().isRadiatorCore();
            float high = own ? Core.of(radiator).tall : stock(radiator.part())[1];
            z = own ? BACK - ahead(frame, build) - Core.of(radiator).thick - 0.12F : -stock(radiator.part())[2] / 2.0F - 0.25F;
            if (radiator.part().is("radiator_race")) { // (that has one there already)
                z -= 1.0F;
            } else if (own && radiator.inside().part(PartSlot.SHROUD) != null && radiator.inside().part(PartSlot.SHROUD).stat("ducts") > 0.0F) {
                z += 0.05F;
            }
            up = Math.max(0.35F, (high - tall) / 2.0F - CoolingSystem.sinks(frame, radiator));
        }
        CustomPart between = build.part(PartSlot.INTERCOOLER);
        if (between != null && !TurboShapes.isWater(between) && z - 0.5F < -1.0F) { // out in front of that too
            z = -2.45F;
        }
        return new float[] {up, z};
    }

    /** Everything there is of {@code cooler} on {@code frame}: itself, and the lines from it to the engine and back. */
    static void oil(List<Bit> out, List<PartMesh> lines, FrameKind frame, Build build, Fitted cooler) {
        Place engine = frame.places("engine").getFirst();
        EngineSize size = FrameKind.engine(build.part(PartSlot.ENGINE));
        float block = size.side() * 0.73F;
        float filter = -size.half() * 0.3F;
        if (cooler.part().stat("wets") > 0.0F) {
            out.add(bit(null, PartMesh.of(cooler.part().id(), "one"), block, 2.2F, filter));
            return;
        }
        List<Place> places = frame.places("radiator");
        Place at = places.isEmpty() ? null : places.getFirst();
        if (at == null) {
            return;
        }
        float[] where = oilAt(frame, build, cooler);
        float half = (float) CoolSizes.big(cooler, 1) * PIXEL / 2.0F;
        float tall = (float) CoolSizes.big(cooler, 0) * PLATE;
        float[] middle = from(engine, at, 0.0F, where[0], where[1]);
        out.add(new Bit(null, oil(cooler), middle[0], middle[1], middle[2], false, at.turned() != engine.turned()));
        Fitted radiator = build.get(PartSlot.RADIATOR);
        float past = (radiator == null ? half : radiator.part().isRadiatorCore() ? Core.of(radiator).wide / 2.0F : stock(radiator.part())[0] / 2.0F) + 0.25F;
        boolean facing = CoolingSystem.isFacing(frame);
        List<List<float[]>> ways = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            // From the top of it round the end of the radiator, both on the same side, and along to where the filter is.
            float side = i == 0 ? -1.0F : 1.0F;
            float over = where[0] + tall + 0.5F + i * 0.02F;
            float gap = i * 0.3F;
            List<float[]> way = new ArrayList<>();
            way.add(from(engine, at, side * (half - 0.22F), where[0] + tall + 0.2F, where[1] - 0.25F));
            way.add(from(engine, at, side * (half - 0.22F), over + (1 - i) * 0.3F, where[1] - 0.25F));
            way.add(from(engine, at, past + 0.3F - gap, over + (1 - i) * 0.3F, where[1] - 0.25F));
            float down = (isUnderCab(frame) ? frame.floor - at.y() - 2.8F : 0.7F) + gap;
            way.add(from(engine, at, past + 0.3F - gap, down, where[1] + (isUnderCab(frame) ? 0.4F : 1.2F)));
            float[] behind = from(engine, at, past + 0.3F - gap, down, where[1] + 2.6F);
            way.add(behind);
            float low = 0.9F + gap;
            if (!facing) { // (all the way down the car, under the floor)
                float x = Math.signum(behind[0]) * (size.side() + 0.8F - gap);
                way.add(new float[] {x, low, behind[2] - Math.signum(behind[2]) * 3.0F});
                if (behind[0] < 0.0F) {
                    way.add(new float[] {x, low, filter + size.half() * 1.6F});
                    way.add(new float[] {block + 0.9F, low, filter + size.half() * 1.6F});
                }
            }
            way.add(new float[] {block + 0.95F, low, filter + (i == 0 ? -0.22F : 0.22F)});
            way.add(new float[] {block + 0.25F, 1.45F, filter + (i == 0 ? -0.22F : 0.22F)});
            ways.add(way);
        }
        lines.add(swept(engine, cooler.part(), 0.13F, ways));
    }

    // ---- making them ----

    /** {@code mesh}, so much bigger. */
    private static PartMesh scaled(PartMesh mesh, float big) {
        if (Math.abs(big - 1.0F) < 1.0E-3F) {
            return mesh;
        }
        return kept(List.of("scaled", mesh.key(), big), () -> {
            PartMesh.Maker out = new PartMesh.Maker(mesh);
            for (int face = 0; face < mesh.faces; face++) {
                for (int i = 0; i < 4; i++) {
                    int c = face * 12 + i * 3;
                    out.corner(new float[] {mesh.corners[c] * big, mesh.corners[c + 1] * big, mesh.corners[c + 2]}, mesh.uvs[face * 8 + i * 2], mesh.uvs[face * 8 + i * 2 + 1]);
                }
                out.face(mesh, face, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
            }
            return out.make(mesh.plate);
        });
    }

    /** Cuts faces out of a part's skin and puts them together. */
    private static final class Skin {
        private final PartMesh skin;
        private final PartMesh.Maker out;

        Skin(PartMesh skin) {
            this.skin = skin;
            this.out = new PartMesh.Maker(skin);
        }

        PartMesh make() {
            return out.make(null);
        }

        void square(int kind, float[][] at, float u0, float u1, float v0, float v1, float x, float y, float z) {
            BlowerShapes.square(out, skin, kind, at, u0, u1, v0, v1, x, y, z);
        }

        /** A flat wall at {@code z} that looks along {@code looks}, in squares that big, starting from its lower left. */
        void tiles(int kind, float x0, float y0, float x1, float y1, float z, float looks, float wide, float tall) {
            for (float x = x0; x < x1 - 0.01F; x += wide) {
                float right = Math.min(x1, x + wide);
                for (float y = y0; y < y1 - 0.01F; y += tall) {
                    float top = Math.min(y1, y + tall);
                    square(kind, new float[][] {{x, y, z}, {x, top, z}, {right, top, z}, {right, y, z}}, 0.0F, (right - x) / wide, 0.0F, (top - y) / tall, 0.0F, 0.0F, looks);
                }
            }
        }

        void box(int kind, float x0, float y0, float z0, float x1, float y1, float z1) {
            float[] lo = {x0, y0, z0};
            float[] hi = {x1, y1, z1};
            for (int axis = 0; axis < 3; axis++) {
                int a = (axis + 1) % 3;
                int b = (axis + 2) % 3;
                if (hi[a] - lo[a] < hi[b] - lo[b]) { // (the long way of it goes along the picture)
                    int swap = a;
                    a = b;
                    b = swap;
                }
                for (int side = 0; side < 2; side++) {
                    float at = side == 0 ? lo[axis] : hi[axis];
                    float[] looks = new float[3];
                    looks[axis] = side == 0 ? -1.0F : 1.0F;
                    // In lengths that a square's long enough for.
                    int parts = Math.max(1, Math.round((hi[a] - lo[a]) / 4.0F));
                    for (int part = 0; part < parts; part++) {
                        float from = lo[a] + (hi[a] - lo[a]) * part / parts;
                        float to = lo[a] + (hi[a] - lo[a]) * (part + 1) / parts;
                        float[][] corners = new float[4][3];
                        for (int c = 0; c < 4; c++) {
                            corners[c][axis] = at;
                            corners[c][a] = c == 1 || c == 2 ? to : from;
                            corners[c][b] = c >= 2 ? hi[b] : lo[b];
                        }
                        square(kind, corners, 0.0F, Math.min(1.0F, (hi[b] - lo[b]) / 1.2F), 0.0F, Math.min(1.0F, (to - from) / 4.0F), looks[0], looks[1], looks[2]);
                    }
                }
            }
        }

        /** Something with the same outline all along it: across, for {@code across}, with the outline up and back; or else up, with it across and back. */
        void along(int kind, boolean across, float[][] outline, float from, float to) {
            int n = outline.length;
            float mu = 0.0F;
            float mz = 0.0F;
            for (float[] p : outline) {
                mu += p[0] / n;
                mz += p[1] / n;
            }
            int parts = Math.max(1, Math.round((to - from) / 4.0F));
            for (int i = 0; i < n; i++) {
                float[] p = outline[i];
                float[] q = outline[(i + 1) % n];
                float lu = q[1] - p[1];
                float lz = p[0] - q[0];
                float way = lu * ((p[0] + q[0]) / 2.0F - mu) + lz * ((p[1] + q[1]) / 2.0F - mz) < 0.0F ? -1.0F : 1.0F;
                for (int part = 0; part < parts; part++) {
                    float a = from + (to - from) * part / parts;
                    float b = from + (to - from) * (part + 1) / parts;
                    float[][] at = across ? new float[][] {{a, p[0], p[1]}, {b, p[0], p[1]}, {b, q[0], q[1]}, {a, q[0], q[1]}} : new float[][] {{p[0], a, p[1]}, {p[0], b, p[1]}, {q[0], b, q[1]}, {q[0], a, q[1]}};
                    square(kind, at, i / (float) n, (i + 1) / (float) n, 0.0F, Math.min(1.0F, (b - a) / 4.0F), across ? 0.0F : lu * way, across ? lu * way : 0.0F, lz * way);
                }
            }
            for (int end = 0; end < 2; end++) {
                float at = end == 0 ? from : to;
                float looks = end == 0 ? -1.0F : 1.0F;
                for (int i = 0; i + 3 < n; i += 2) {
                    float[][] pts = {outline[0], outline[i + 1], outline[i + 2], outline[i + 3]};
                    float[][] corners = new float[4][];
                    for (int c = 0; c < 4; c++) {
                        corners[c] = across ? new float[] {at, pts[c][0], pts[c][1]} : new float[] {pts[c][0], at, pts[c][1]};
                    }
                    square(kind, corners, 0.0F, 0.4F, 0.0F, 0.4F, across ? looks : 0.0F, across ? 0.0F : looks, 0.0F);
                }
            }
        }

        /** A round bar from {@code a} to {@code b}, along one of the axes, that's {@code ra} round at the one end and {@code rb} at the other, with both ends shut. */
        void tube(int kind, float[] a, float[] b, float ra, float rb, int sides) {
            int axis = Math.abs(b[0] - a[0]) > 0.001F ? 0 : Math.abs(b[1] - a[1]) > 0.001F ? 1 : 2;
            int u = (axis + 1) % 3;
            int v = (axis + 2) % 3;
            float looks = Math.signum(b[axis] - a[axis]);
            for (int i = 0; i < sides; i++) {
                float[][] at = new float[4][3];
                for (int c = 0; c < 4; c++) {
                    double angle = 2.0 * Math.PI * (i + (c >= 2 ? 1 : 0)) / sides;
                    float[] end = c == 1 || c == 2 ? b : a;
                    float r = c == 1 || c == 2 ? rb : ra;
                    at[c][axis] = end[axis];
                    at[c][u] = end[u] + r * (float) Math.cos(angle);
                    at[c][v] = end[v] + r * (float) Math.sin(angle);
                }
                double middle = 2.0 * Math.PI * (i + 0.5) / sides;
                float[] way = new float[3];
                way[u] = (float) Math.cos(middle);
                way[v] = (float) Math.sin(middle);
                square(kind, at, i / (float) sides, (i + 1) / (float) sides, 0.0F, Math.min(1.0F, Math.abs(b[axis] - a[axis]) / 1.5F), way[0], way[1], way[2]);
                if (i % 2 == 0) {
                    for (int end = 0; end < 2; end++) {
                        float[] m = end == 0 ? a : b;
                        float r = end == 0 ? ra : rb;
                        float[][] cap = new float[4][3];
                        for (int c = 0; c < 4; c++) {
                            double angle = 2.0 * Math.PI * (i + c - 1) / sides;
                            cap[c][axis] = m[axis];
                            cap[c][u] = m[u] + (c == 0 ? 0.0F : r * (float) Math.cos(angle));
                            cap[c][v] = m[v] + (c == 0 ? 0.0F : r * (float) Math.sin(angle));
                        }
                        float[] out = new float[3];
                        out[axis] = end == 0 ? -looks : looks;
                        square(kind, cap, 0.0F, 0.5F, 0.0F, 0.5F, out[0], out[1], out[2]);
                    }
                }
            }
        }

        /** An arm out from the middle, from {@code from} to {@code to} along x and y, at {@code z}: {@code wide} either way of that and {@code deep} back and forth. */
        void strut(int kind, float x, float y, float from, float to, float z, float wide, float deep) {
            float[][] ends = new float[4][];
            for (int c = 0; c < 4; c++) {
                float r = c == 1 || c == 2 ? to : from;
                float w = c >= 2 ? wide : -wide;
                ends[c] = new float[] {x * r - y * w, y * r + x * w, z};
            }
            for (int side = -1; side <= 1; side += 2) {
                float[][] face = new float[4][];
                for (int c = 0; c < 4; c++) {
                    face[c] = new float[] {ends[c][0], ends[c][1], z + side * deep};
                }
                square(kind, face, 0.0F, 0.3F, 0.0F, 1.0F, 0.0F, 0.0F, side);
                int p = side < 0 ? 0 : 3;
                int q = side < 0 ? 1 : 2;
                square(kind, new float[][] {{ends[p][0], ends[p][1], z - deep}, {ends[q][0], ends[q][1], z - deep}, {ends[q][0], ends[q][1], z + deep}, {ends[p][0], ends[p][1], z + deep}}, 0.0F, 0.3F, 0.0F, 1.0F,
                        -y * side, x * side, 0.0F);
            }
        }

        /** A band round the middle. */
        void ring(int kind, float in, float out, float z0, float z1, int sides) {
            for (int i = 0; i < sides; i++) {
                double a = 2.0 * Math.PI * i / sides;
                double b = 2.0 * Math.PI * (i + 1) / sides;
                float mx = (float) Math.cos((a + b) / 2.0);
                float my = (float) Math.sin((a + b) / 2.0);
                for (int side = -1; side <= 1; side += 2) {
                    float r = side < 0 ? in : out;
                    float[] p = spoke(0.0F, 0.0F, a, r);
                    float[] q = spoke(0.0F, 0.0F, b, r);
                    square(kind, new float[][] {{p[0], p[1], z0}, {p[0], p[1], z1}, {q[0], q[1], z1}, {q[0], q[1], z0}}, 0.0F, 0.4F, 0.0F, 0.2F, mx * side, my * side, 0.0F);
                    float[] pi = spoke(0.0F, 0.0F, a, in);
                    float[] qi = spoke(0.0F, 0.0F, b, in);
                    float[] po = spoke(0.0F, 0.0F, a, out);
                    float[] qo = spoke(0.0F, 0.0F, b, out);
                    float z = side < 0 ? z0 : z1;
                    square(kind, new float[][] {{pi[0], pi[1], z}, {po[0], po[1], z}, {qo[0], qo[1], z}, {qi[0], qi[1], z}}, 0.0F, 0.4F, 0.0F, 0.2F, 0.0F, 0.0F, side);
                }
            }
        }
    }
}
