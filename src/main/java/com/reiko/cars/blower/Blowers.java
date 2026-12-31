package com.reiko.cars.blower;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.turbo.Plumbing;
import com.reiko.cars.turbo.Sizes;
import com.reiko.cars.turbo.Turbos;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleUnaryOperator;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Superchargers that are built up by hand: a case with a pair of rotors in it (or screws, or a turbo's compressor wheel on a gearbox), the gears that keep them in
 * step, a snout for the pulley to go on, and what it stands on. They go together on an Engine Stand the way a turbo does ({@link com.reiko.cars.gears.Cases}). On
 * a car, they want a pulley on the crankshaft, another on themselves, and a belt round the two; and how big those are is what sets the boost. This is where the
 * parts are turned into the numbers that {@link BlowerCurve} wants.
 */
public final class Blowers {
    /** The places there are in one with rotors in it, in the order it's put together; and in one with a wheel. */
    public static final List<PartSlot> SLOTS = List.of(PartSlot.BLOWER_BEARINGS, PartSlot.BLOWER_ROTORS, PartSlot.BLOWER_GEARS, PartSlot.BLOWER_NOSE, PartSlot.BLOWER_BASE,
            PartSlot.BLOWER_BYPASS);
    public static final List<PartSlot> HEAD_SLOTS = List.of(PartSlot.BLOWER_BEARINGS, PartSlot.BLOWER_GEARS, PartSlot.COMPRESSOR_WHEEL, PartSlot.COMPRESSOR_COVER, PartSlot.BLOWER_NOSE);
    /** What a plain one has in it. */
    public static final Map<PartSlot, String> STOCK = Map.of(PartSlot.BLOWER_BEARINGS, "blowerbearings_ball", PartSlot.BLOWER_ROTORS, "blowerrotors_cast", PartSlot.BLOWER_GEARS,
            "blowergears_helical", PartSlot.BLOWER_NOSE, "blowernose_plain", PartSlot.BLOWER_BASE, "blowerbase_plain", PartSlot.BLOWER_BYPASS, "blowerbypass_vacuum",
            PartSlot.COMPRESSOR_WHEEL, "compwheel_cast", PartSlot.COMPRESSOR_COVER, "compcover_plain");
    /** What turns one, on the car. */
    public static final List<PartSlot> DRIVE = List.of(PartSlot.CRANK_PULLEY, PartSlot.BLOWER_PULLEY, PartSlot.BLOWER_BELT);
    /** The psi that's worth as much again as the engine makes by itself, before what it takes to turn it: that comes off after. */
    public static final double DOUBLES = 15.0;
    /** How much an engine loses that has to breathe through one that isn't turning. */
    public static final double DEAD_WEIGHT = 0.10;

    private Blowers() {
    }

    public static List<PartSlot> slots(CustomPart blower) {
        return isHead(blower) ? HEAD_SLOTS : SLOTS;
    }

    /** What must be in it before {@code slot}'s part can be. */
    public static List<PartSlot> needs(CustomPart blower, PartSlot slot) {
        return switch (slot) {
            case BLOWER_ROTORS -> List.of(PartSlot.BLOWER_BEARINGS);
            case BLOWER_GEARS -> List.of(isHead(blower) ? PartSlot.BLOWER_BEARINGS : PartSlot.BLOWER_ROTORS);
            case BLOWER_NOSE, COMPRESSOR_WHEEL -> List.of(PartSlot.BLOWER_GEARS);
            case COMPRESSOR_COVER -> List.of(PartSlot.COMPRESSOR_WHEEL);
            case BLOWER_BYPASS -> List.of(PartSlot.BLOWER_BASE);
            default -> List.of();
        };
    }

    /** Why {@code part} couldn't turn in {@code blower}, or null: rotors go in the sort of case they're cut for, if they're neither too long for it nor too short. */
    @Nullable
    public static Component unfit(CustomPart blower, Fitted part) {
        if (Sizes.isWheel(part.part())) {
            return Turbos.unfit(blower, part);
        }
        RotorCut cut = part.part().kind() == PartKind.BLOWER_ROTORS ? RotorCut.read(part.setting()) : null;
        if (cut == null || cut.fits(blower)) {
            return null;
        }
        return cut.lobes().screw != (blower.stat("sort") == 1.0F) ? Component.translatable(cut.lobes().screw ? "custom.reikocars.rotors_screw" : "custom.reikocars.rotors_plain", blower.displayName())
                : Component.translatable("custom.reikocars.rotors_length", BlowerText.inches(cut.inches()), blower.displayName(), (int) blower.stat("small"), (int) blower.stat("large"));
    }

    /** Whether it's half a turbo: a wheel on a gearbox, that blows down pipes. */
    public static boolean isHead(CustomPart blower) {
        return blower.isBlowerCase() && blower.stat("sort") == 2.0F;
    }

    /** Whether {@code blower} is one that's been built by hand. */
    public static boolean isBuilt(@Nullable Fitted blower) {
        return blower != null && blower.part().isBlowerCase();
    }

    /** Whether it has all it needs to turn. */
    public static boolean isWhole(@Nullable Fitted blower) {
        return isBuilt(blower) && blower.isTight() && Engines.isFinished(blower);
    }

    /** Whether it stands on top of the engine, where the intake would be, so that has to go on top of it. */
    public static boolean isOnTop(@Nullable CustomPart blower) {
        return blower != null && (blower.is("supercharger_roots") || blower.isBlowerCase() && !isHead(blower));
    }

    /** How high the intake stands over the engine for {@code blower}, in pixels: as high as that is. (tools/models/custom_blower.py makes them so.) */
    public static float raises(@Nullable CustomPart blower) {
        return !isOnTop(blower) ? 0.0F : blower.isBlowerCase() ? blower.stat("tall", 3.2F) : 3.2F;
    }

    public static boolean isPulley(CustomPart part) {
        return part.kind() == PartKind.CRANK_PULLEY || part.kind() == PartKind.BLOWER_PULLEY;
    }

    /** Whether there's a belt on it, and pulleys for that to go round, all done up. */
    public static boolean isDriven(Build build) {
        return DRIVE.stream().allMatch(slot -> build.has(slot) && build.get(slot).isTight());
    }

    /** Whether there's a supercharger on {@code build} that's been built by hand, and nothing's keeping it from making boost. */
    public static boolean blows(Build build) {
        return isWhole(build.get(PartSlot.BOOST)) && isDriven(build) && !Turbos.leaks(build);
    }

    // ---- making them ----

    /** {@code blower} with its rotors cut like that. */
    public static Fitted cut(Fitted blower, RotorCut cut) {
        Fitted rotors = blower.inside().get(PartSlot.BLOWER_ROTORS);
        return rotors == null ? blower : blower.withInside(blower.inside().with(PartSlot.BLOWER_ROTORS, rotors.withSetting(cut.setting())));
    }

    /** {@code blower} with a wheel {@code mm} across in it, balanced as well as that. */
    public static Fitted sized(Fitted blower, double mm, Sizes.Balanced balanced) {
        Fitted wheel = blower.inside().get(PartSlot.COMPRESSOR_WHEEL);
        return wheel == null ? blower : blower.withInside(blower.inside().with(PartSlot.COMPRESSOR_WHEEL, wheel.withSetting(Sizes.setting(Sizes.WHEEL.nearest(mm), balanced))));
    }

    /** {@code build} with {@code belt} on it, round pulleys that size, all of them done up. */
    public static Build driven(Build build, String crank, double crankInches, String pulley, double inches, String belt) {
        return build.with(PartSlot.CRANK_PULLEY, Pulleys.turned(Fitted.tight(CustomParts.get(crank)), crankInches))
                .with(PartSlot.BLOWER_PULLEY, Pulleys.turned(Fitted.tight(CustomParts.get(pulley)), inches)).with(PartSlot.BLOWER_BELT, Fitted.tight(CustomParts.get(belt)));
    }

    // ---- in numbers ----

    /** How many times the blower on {@code build} is turned for each time its engine goes round, by the pulleys alone. */
    public static double ratio(Build build) {
        double small = Pulleys.across(build.get(PartSlot.BLOWER_PULLEY));
        return small <= 0.0 ? 0.0 : Pulleys.across(build.get(PartSlot.CRANK_PULLEY)) / small;
    }

    /** What goes through {@code blower} for each time round, in litres; or for one with a wheel, how big that is in millimeters. */
    public static double litres(Fitted blower) {
        CustomPart blows = blower.part();
        if (isHead(blows)) {
            return Sizes.wheel(blows, blower.inside().get(PartSlot.COMPRESSOR_WHEEL));
        }
        RotorCut cut = RotorCut.of(blows, blower.inside().get(PartSlot.BLOWER_ROTORS));
        return cut.inches() * blows.stat("inch") * cut.lobes().fills;
    }

    /** The supercharger on {@code build}, with what turns it there. */
    public static BlowerSpec spec(Build build) {
        Fitted blower = build.get(PartSlot.BOOST);
        Fitted crank = build.get(PartSlot.CRANK_PULLEY);
        Fitted pulley = build.get(PartSlot.BLOWER_PULLEY);
        CustomPart belt = build.part(PartSlot.BLOWER_BELT);
        double small = Pulleys.across(pulley);
        boolean teeth = belt != null && belt.stat("teeth") > 0.0F;
        // A little pulley has less of the belt round it to hold on by; and a big one on the crankshaft has it going faster, so that it does more for the same pull.
        double wraps = Math.min(1.08, Math.pow(small / 4.0, 0.35));
        double bites = teeth ? 1.0 : (stat(crank, "bites") + stat(pulley, "bites")) / 2.0;
        double grip = belt == null ? 1.0 : belt.stat("carries") * wraps * bites * Pulleys.across(crank) / 6.0;
        return spec(blower, ratio(build), grip, teeth);
    }

    /** {@code blower}, turned {@code ratio} times as fast as the engine by a belt that carries {@code grip} horsepower. */
    public static BlowerSpec spec(Fitted blower, double ratio, double grip, boolean teeth) {
        CustomPart blows = blower.part();
        Build inside = blower.inside();
        Fitted bearings = inside.get(PartSlot.BLOWER_BEARINGS);
        Fitted rotors = inside.get(PartSlot.BLOWER_ROTORS);
        Fitted gears = inside.get(PartSlot.BLOWER_GEARS);
        Fitted nose = inside.get(PartSlot.BLOWER_NOSE);
        Fitted wheel = inside.get(PartSlot.COMPRESSOR_WHEEL);
        boolean head = isHead(blows);
        RotorCut cut = RotorCut.of(blows, rotors);
        BlowerSpec.Sort sort = head ? BlowerSpec.Sort.WHEEL : cut.lobes().screw ? BlowerSpec.Sort.SCREW : BlowerSpec.Sort.ROOTS;
        double litres = litres(blower);
        double whirls = head ? (stat(bearings, "whirls") + stat(gears, "whirls")) / 2.0 : (stat(bearings, "whirls") + stat(gears, "whirls") + stat(rotors, "whirls")) / 3.0;
        double turns = blows.stat("turns") * whirls * made(bearings, 0.15) * made(gears, 0.1) * made(rotors, 0.1);
        double rubs = (head ? 4.0 : 5.5 * litres / 1.26) * stat(bearings, "rubs") * stat(gears, "rubs") * stat(rotors, "rubs") / made(bearings, 0.3);
        CustomPart bypass = inside.part(PartSlot.BLOWER_BYPASS);
        double sips = (head ? 0.03 : 0.09) * (1.0 - (bypass == null ? 0.0 : bypass.stat("saves"))) * (nose != null && nose.part().stat("rests") > 0.0F ? 0.3 : 1.0);
        return new BlowerSpec(sort, litres, cut.inches(), cut.loose(), cut.tight(), cut.leaks() * stat(rotors, "slips") / made(rotors, 0.3),
                (head ? 0.77 : cut.well()) * made(head ? wheel : rotors, 0.12), cut.home(), ratio, blows.stat("steps", 1.0F), turns, head ? Turbos.holds(wheel) : 0.0,
                head ? stat(wheel, "flows") * stat(inside.get(PartSlot.COMPRESSOR_COVER), "flows") * made(wheel, 0.25) : 1.0, rubs, head ? 0.0 : stat(rotors, "grows"),
                stat(bearings, "slack") / made(bearings, 0.5), grip, teeth, stat(nose, "snout") * made(nose, 0.5), sips);
    }

    /** What there is between the supercharger on {@code build} and its engine: what it stands on, or for one that hangs on the front, pipes like a turbo's. */
    public static Plumbing plumbing(Build build) {
        Fitted blower = build.get(PartSlot.BOOST);
        if (isHead(blower.part())) {
            return Turbos.plumbing(build);
        }
        Fitted base = blower.inside().get(PartSlot.BLOWER_BASE);
        double soaks = base == null ? 0.0 : base.part().stat("soaks");
        return soaks <= 0.0 ? Plumbing.NONE : new Plumbing(0.0, 0.0, Math.min(0.92, soaks * made(base, 0.15)), base.part().stat("core") * made(base, 1.0), 1.5, Plumbing.Valve.NONE);
    }

    /** How many litres {@code engine} has room for each time it goes round: half of what it's called, since only every other stroke's a breath in; all of it, for a rotary. */
    public static double swallows(Fitted engine) {
        CustomPart crank = engine.inside().part(PartSlot.CRANKSHAFT);
        double litres = engine.part().stat("litres", engine.part().stat("hp") / 70.0F) * (1.0 + (crank == null ? 0.0 : crank.stat("stroke")));
        return Engines.isRotary(engine.part()) ? litres : litres / 2.0;
    }

    /** What the supercharger that's been built by hand on {@code build} does for an engine that {@code makes} so much by itself; or null if there isn't one that works. */
    @Nullable
    public static BlowerCurve curve(@Nullable Fitted engine, Build build, DoubleUnaryOperator makes, double redline) {
        return engine == null || !blows(build) ? null : new BlowerCurve(spec(build), plumbing(build), makes, swallows(engine), redline, DOUBLES);
    }

    /** Whether a backfire has a way out of {@code blower} that isn't through it. */
    public static boolean hasPanel(Fitted blower) {
        CustomPart bypass = blower.inside().part(PartSlot.BLOWER_BYPASS);
        return bypass != null && bypass.stat("panel") > 0.0F;
    }

    /** How loud {@code build}'s is about it, 0 to 1: straight teeth howl, and so does a belt with teeth, a bit. */
    public static double whines(Build build) {
        Fitted blower = build.get(PartSlot.BOOST);
        CustomPart gears = blower.inside().part(PartSlot.BLOWER_GEARS);
        CustomPart belt = build.part(PartSlot.BLOWER_BELT);
        return Math.min(1.0, (gears == null ? 0.0 : gears.stat("whines")) + (belt == null ? 0.0 : 0.4 * belt.stat("whines")));
    }

    /** How many times it hums for each turn of the engine: once for every lobe of each rotor that goes by, or every other tooth of a wheel's gears. */
    public static double hums(Build build) {
        Fitted blower = build.get(PartSlot.BOOST);
        return ratio(build) * (isHead(blower.part()) ? 17.0 : 2.0 * RotorCut.of(blower.part(), blower.inside().get(PartSlot.BLOWER_ROTORS)).lobes().count);
    }

    private static double made(@Nullable Fitted fitted, double matters) {
        return fitted == null ? 1.0 : Math.pow(Math.max(0.3, fitted.quality()), matters);
    }

    /** A part's number called {@code name}, which is 1 if it hasn't one or isn't there. */
    private static double stat(@Nullable Fitted fitted, String name) {
        return fitted == null ? 1.0 : fitted.part().stat(name, 1.0F);
    }

    /** Whether {@code part} has anything to do with one: it, what's in it, or what turns it. */
    public static boolean isPart(CustomPart part) {
        return part.group() == PartKind.Group.BLOWER;
    }
}
