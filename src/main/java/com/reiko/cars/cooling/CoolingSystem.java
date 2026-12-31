package com.reiko.cars.cooling;

import com.reiko.cars.cooling.CoolSizes.Solder;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Cooling that's built up by hand: a radiator, round its core, and a water pump, in its body, each put together on an Engine Stand the way a gearbox is
 * ({@link com.reiko.cars.gears.Cases}); and the hoses and the oil cooler that go with them. This is what goes in what, how big it can be, and what it holds. How cool
 * it keeps an engine is {@link CoolingCurve}'s to say.
 *
 * <p>What comes in one piece does just what it always has: only a car with something of this on it can be fine flat out and boil in traffic, or the other way round.
 */
public final class CoolingSystem {
    /** The places there are on a radiator's core and in a water pump, in the order they're put together. */
    private static final List<PartSlot> RADIATOR = List.of(PartSlot.FAN, PartSlot.SHROUD, PartSlot.RADIATOR_CAP, PartSlot.OVERFLOW);
    private static final List<PartSlot> PUMP = List.of(PartSlot.IMPELLER, PartSlot.THERMOSTAT);
    /** What a plain one has on it. */
    private static final Map<PartSlot, String> STOCK = Map.of(PartSlot.FAN, "radfan_belt", PartSlot.SHROUD, "shroud_plastic", PartSlot.RADIATOR_CAP, "radcap_plain", PartSlot.OVERFLOW, "overflow_plastic",
            PartSlot.IMPELLER, "impeller_cast", PartSlot.THERMOSTAT, "thermostat_plain");
    /** What turns a fan or a pump: the engine, with nothing in between; the same with a clutch; or a motor. */
    public static final int BELT = 1;
    public static final int CLUTCH = 2;
    public static final int MOTOR = 3;

    /** Pixels to a centimeter: the cars are drawn 16 to a block. */
    public static final double PIXEL = 0.16;
    /** The widest there's room for between the front wheels, in pixels; how much air there has to be over the top; and how far down past its foot one can hang on a truck, and on a big rig or a bus. */
    private static final double WIDEST = 13.6;
    private static final double OVER = 0.9;
    private static final double HANGS_TRUCK = 2.0;
    private static final double HANGS_RIG = 4.0;
    /** What a cap holds that a car comes with, and hoses; and how much hotter it can get for each bar more. */
    private static final double PLAIN_CAP = 0.9;
    private static final double PLAIN_HOSES = 1.3;
    private static final double BAR = 9.0;
    /** How much oil that's kept cool wears, against oil that isn't: by the coolant, or by the air. */
    static final double WET_OIL = 0.8;
    static final double COOL_OIL = 0.7;
    /** The hose that others are measured against: the wider one is, the less it holds. */
    private static final double ORDINARY = 36.0;

    private CoolingSystem() {
    }

    // ---- what goes in what ----

    public static List<PartSlot> slots(CustomPart body) {
        return body.isRadiatorCore() ? RADIATOR : PUMP;
    }

    public static String stock(PartSlot slot) {
        return STOCK.get(slot);
    }

    /** What must be on {@code body} before {@code slot}'s part can be. */
    public static List<PartSlot> needs(PartSlot slot) {
        return switch (slot) {
            case SHROUD -> List.of(PartSlot.FAN); // (it's bolted on round it)
            case OVERFLOW -> List.of(PartSlot.RADIATOR_CAP); // (its hose is on the neck)
            default -> List.of();
        };
    }

    /** Whether one does without what goes in {@code slot}: only a cap keeps the water in, and only an impeller moves it. */
    public static boolean isExtra(PartSlot slot) {
        return slot == PartSlot.FAN || slot == PartSlot.SHROUD || slot == PartSlot.OVERFLOW || slot == PartSlot.THERMOSTAT;
    }

    /** Whether {@code slot}'s in one of these, and which thing on a car that is: the radiator, the water pump, or null. */
    @Nullable
    public static PartSlot home(PartSlot slot) {
        return RADIATOR.contains(slot) ? PartSlot.RADIATOR : PUMP.contains(slot) ? PartSlot.WATER_PUMP : null;
    }

    /** Why {@code fitted} is the wrong size for {@code body}, or null if it goes on: a fan has to have a radiator behind all of it. */
    @Nullable
    public static Component wrongSize(Fitted body, Fitted fitted) {
        if (fitted.part().kind() != PartKind.FAN) {
            return null;
        }
        double room = fanRoom(body, fitted.part());
        double big = fan(body, fitted);
        return big <= room + 0.01 ? null : Component.translatable("custom.reikocars.fan_too_big", CoolSizes.tidy(big), body.part().displayName(), (int) room);
    }

    /** How big across a fan can be behind {@code core}, in centimeters. */
    public static double fanRoom(Fitted core, CustomPart fan) {
        return Math.min(CoolSizes.big(core, 1), CoolSizes.big(core, 0) / Math.max(1.0F, fan.stat("fans"))) + 1.0;
    }

    /** How big across the {@code fan} on {@code core} is: one that's as it came is as big as they come that there's room for. */
    public static double fan(Fitted core, Fitted fan) {
        double big = CoolSizes.big(fan, 0);
        return CoolSizes.FAN.isSet(fan.setting()) ? big : Math.min(big, CoolSizes.FAN.dims.getFirst().at(CoolSizes.FAN.dims.getFirst().within(fanRoom(core, fan.part()))));
    }

    /** Whether {@code build}'s radiator, its water pump, its hoses or its oil cooler are something somebody's built. */
    public static boolean isAny(Build build) {
        CustomPart radiator = build.part(PartSlot.RADIATOR);
        return radiator != null && radiator.isRadiatorCore() || build.has(PartSlot.WATER_PUMP) || build.has(PartSlot.COOLANT_HOSES) || build.has(PartSlot.OIL_COOLER);
    }

    /** Whether all of what keeps {@code build} cool is. */
    public static boolean isAll(Build build) {
        CustomPart radiator = build.part(PartSlot.RADIATOR);
        return radiator != null && radiator.isRadiatorCore() && build.has(PartSlot.WATER_PUMP) && build.has(PartSlot.COOLANT_HOSES);
    }

    /** The core of {@code build}'s radiator, if somebody's built it. */
    @Nullable
    public static Fitted core(Build build) {
        Fitted radiator = build.get(PartSlot.RADIATOR);
        return radiator != null && radiator.part().isRadiatorCore() ? radiator : null;
    }

    /** What's in {@code slot} on the core of {@code build}'s radiator, or in its water pump; or null. */
    @Nullable
    public static Fitted on(Build build, PartSlot slot) {
        Fitted body = build.get(home(slot));
        return body == null || !body.part().isCoolingCase() ? null : body.inside().get(slot);
    }

    public static Solder solder(Fitted core) {
        return CoolSizes.CORE.solder(core.setting());
    }

    // ---- where there's room for one ----

    /** How far down past its foot there's room for a radiator on {@code frame}, in pixels: a truck's sits up on its frame, with nothing much under it. */
    public static float hangs(FrameKind frame) {
        List<Place> places = frame.places("radiator");
        return places.isEmpty() || places.getFirst().y() < 8.0F ? 0.0F : (float) (places.getFirst().y() > 12.0F ? HANGS_RIG : HANGS_TRUCK);
    }

    /** How far down past its foot {@code core} sits on {@code frame}, in pixels: just as far as it has to, for its top to be out of the hood's way. */
    public static float sinks(FrameKind frame, Fitted core) {
        List<Place> places = frame.places("radiator");
        return places.isEmpty() || !core.part().isRadiatorCore() ? 0.0F
                : (float) Math.clamp(CoolSizes.big(core, 1) * PIXEL - (frame.hoodAt(-1.0E6F) - places.getFirst().y() - OVER), 0.0, hangs(frame));
    }

    /** How big a core there's room for on {@code frame}: across and up, in centimeters. */
    public static double[] room(FrameKind frame) {
        List<Place> places = frame.places("radiator");
        return places.isEmpty() ? new double[2] : new double[] {WIDEST / PIXEL, Math.max(20.0, (frame.hoodAt(-1.0E6F) - places.getFirst().y() - OVER + hangs(frame)) / PIXEL)};
    }

    /** {@code core} made no bigger than there's room for on {@code frame}, with a fan that has something there to turn it; and anything else just as it is. */
    public static Fitted within(FrameKind frame, Fitted core) {
        if (!core.part().isRadiatorCore() || frame.places("radiator").isEmpty()) {
            return core;
        }
        double[] room = room(frame);
        CoolSizes sizes = CoolSizes.CORE;
        int wide = Math.min(sizes.index(core.setting(), 0), sizes.dims.get(0).within(room[0]));
        int tall = Math.min(sizes.index(core.setting(), 1), sizes.dims.get(1).within(room[1]));
        if (wide < sizes.index(core.setting(), 0) || tall < sizes.index(core.setting(), 1)) {
            core = core.withSetting(sizes.with(sizes.with(sizes.soldered(core.setting(), Solder.GOOD), 0, wide), 1, tall));
        }
        Fitted fan = core.inside().get(PartSlot.FAN);
        if (fan != null && spun(fan.part()) != MOTOR && !isFacing(frame)) {
            core = core.withInside(core.inside().with(PartSlot.FAN, Fitted.tight(CustomParts.get("radfan_electric"))));
        }
        return core;
    }

    /** Whether the radiator is out in front of the engine on {@code frame}, for a belt to turn a fan on it. */
    public static boolean isFacing(FrameKind frame) {
        List<Place> radiators = frame.places("radiator");
        List<Place> engines = frame.places("engine");
        return !radiators.isEmpty() && !engines.isEmpty() && radiators.getFirst().turned() == engines.getFirst().turned() && Math.abs(radiators.getFirst().z() - engines.getFirst().z()) < 26.0F;
    }

    /** Why {@code fitted} doesn't go in {@code slot} on {@code frame}, with what's in {@code build} already; or null if it does. */
    @Nullable
    public static Component refusal(FrameKind frame, Build build, PartSlot slot, Fitted fitted) {
        CustomPart part = fitted.part();
        boolean core = part.isRadiatorCore();
        if (!core && part.group() != PartKind.Group.COOLING) {
            return null;
        }
        CustomPart engine = build.part(PartSlot.ENGINE);
        if (engine != null && Engines.isMotor(engine)) {
            return Component.translatable("custom.reikocars.not_electric", part.displayName());
        }
        boolean dry = part.kind() == PartKind.OIL_COOLER && part.stat("wets") <= 0.0F;
        if (engine != null && engine.stat("air") > 0.0F && !dry) {
            return Component.translatable("custom.reikocars.no_water_in_it", part.displayName());
        }
        if (core) {
            double[] room = room(frame);
            for (int side = 0; side < 2; side++) {
                if (CoolSizes.big(fitted, side) > room[side] + 0.5) {
                    return Component.translatable("custom.reikocars.radiator_too_big." + side, part.displayName(), CoolSizes.tidy(CoolSizes.big(fitted, side)), (int) room[side]);
                }
            }
            Fitted fan = fitted.inside().get(PartSlot.FAN);
            if (fan != null && spun(fan.part()) != MOTOR && !isFacing(frame)) {
                return Component.translatable("custom.reikocars.fan_wants_engine", fan.part().displayName());
            }
        }
        return null;
    }

    // ---- what it's made to ----

    /** {@code core}, that big, with so many rows of tubes and fins to the inch, and soldered that well. */
    public static Fitted cored(Fitted core, double wide, double tall, int rows, int fins, Solder solder) {
        return core.withSetting(CoolSizes.CORE.soldered(CoolSizes.CORE.near(wide, tall, rows, fins), solder));
    }

    /** {@code body} with what's in {@code slot} made as near as it comes to those sizes. */
    public static Fitted sized(Fitted body, PartSlot slot, double... sizes) {
        Fitted in = body.inside().get(slot);
        return in == null ? body : body.withInside(body.inside().with(slot, CoolSizes.made(in, sizes)));
    }

    /** Whether what goes in {@code slot} of a car is there to keep its engine cool. */
    public static boolean cools(@Nullable PartSlot slot) {
        return slot == PartSlot.RADIATOR || slot == PartSlot.WATER_PUMP || slot == PartSlot.COOLANT_HOSES || slot == PartSlot.OIL_COOLER;
    }

    /** How many rows of tubes {@code core} has: some have no room for as many as others. */
    public static double rows(CustomPart core, int setting) {
        return Math.min(core.stat("ranks"), CoolSizes.CORE.at(setting, 2));
    }

    /** How thick it is, in centimeters. */
    public static double thick(CustomPart core, int setting) {
        return rows(core, setting) * core.stat("rank");
    }

    /** What a core weighs with nothing on it, in kilograms. */
    public static double mass(CustomPart core, int setting) {
        CoolSizes sizes = CoolSizes.CORE;
        double liters = sizes.at(setting, 0) * sizes.at(setting, 1) * thick(core, setting) / 1000.0;
        return core.stat("metal") * (0.8 + liters * (0.7 + 0.022 * sizes.at(setting, 3)));
    }

    /** What metal it takes to make, in ingots. */
    public static int metal(CustomPart core, int setting) {
        CoolSizes sizes = CoolSizes.CORE;
        return Math.max(2, (int) Math.ceil(sizes.at(setting, 0) * sizes.at(setting, 1) * (1.0 + rows(core, setting)) / 1100.0));
    }

    // ---- what it holds ----

    /** The pressure in it at its hottest, in bar. */
    public static double cap(Build build) {
        Fitted cap = on(build, PartSlot.RADIATOR_CAP);
        return cap == null ? PLAIN_CAP : cap.part().stat("cap");
    }

    /** What the water in {@code build} boils at, in degrees C. */
    public static float boilsAt(Build build) {
        return core(build) == null ? CustomCar.OVERHEATED : boilsAt(cap(build));
    }

    /** What water does with {@code bar} of pressure on it. */
    static float boilsAt(double bar) {
        return (float) (CustomCar.OVERHEATED + BAR * (bar - PLAIN_CAP));
    }

    /** How much pressure hoses like that hold, {@code bore} millimeters across the inside, in bar. */
    public static double holds(CustomPart hoses, double bore) {
        return hoses.stat("bars") * Math.sqrt(ORDINARY / bore);
    }

    /** What {@code build}'s hoses do: with nobody's own on it, it has what it came with. */
    public static double hoses(Build build) {
        Fitted hoses = build.get(PartSlot.COOLANT_HOSES);
        return hoses == null ? PLAIN_HOSES : holds(hoses.part(), CoolSizes.big(hoses, 0));
    }

    /** And its radiator. */
    public static double seams(Fitted core) {
        return core.part().stat("bars") * solder(core).holds;
    }

    /** Whether {@code build}'s radiator drips: it was never soldered up, or there's more pressure in it than it holds. */
    public static boolean weeps(Build build) {
        Fitted core = core(build);
        return core != null && (solder(core) == Solder.LEAKS || cap(build) > seams(core) + 0.01);
    }

    /** The share of what boils over that comes back again. */
    public static double returns(Build build) {
        Fitted bottle = on(build, PartSlot.OVERFLOW);
        return bottle == null ? 0.0 : bottle.part().stat("returns");
    }

    // ---- what it does to the engine besides ----

    /** What turns {@code part}, a fan or a water pump. */
    public static int spun(CustomPart part) {
        return (int) part.stat("spun");
    }

    /** How much later {@code build}'s engine knocks for how cool it's kept; below 0 for sooner. */
    public static double calms(Build build) {
        Fitted thermostat = on(build, PartSlot.THERMOSTAT);
        return thermostat == null ? 0.0 : thermostat.part().stat("calms");
    }

    /** What it burns, against what it would with what it came with: for how warm it's kept, and how thin that keeps its oil. */
    public static double burns(Build build) {
        Fitted thermostat = on(build, PartSlot.THERMOSTAT);
        CustomPart oil = build.part(PartSlot.OIL_COOLER);
        return (thermostat == null ? 1.0 : thermostat.part().stat("burns", 1.0F)) * (oil == null ? 1.0 : oil.stat("burns", 1.0F));
    }

    /** What a thermostat of {@code build}'s keeps it at once it's warm, in degrees C; 0 if there isn't one somebody's put in. */
    public static double keepsAt(Build build) {
        Fitted thermostat = on(build, PartSlot.THERMOSTAT);
        return thermostat == null ? 0.0 : thermostat.part().stat("melts");
    }

    /** What {@code build}'s fans, its water pump and its oil cooler take from its battery, in amounts of the rest. */
    public static double draws(Build build) {
        double out = 0.0;
        Fitted core = core(build);
        Fitted fan = core == null ? null : core.inside().get(PartSlot.FAN);
        if (fan != null && spun(fan.part()) == MOTOR) {
            out += CoolingCurve.draws(fan.part(), fan(core, fan), CoolSizes.big(fan, 1), CoolSizes.big(fan, 2));
        }
        Fitted pump = build.get(PartSlot.WATER_PUMP);
        if (pump != null) {
            Fitted impeller = pump.inside().get(PartSlot.IMPELLER);
            out += pump.part().stat("draws") * (impeller == null ? 1.0 : Math.pow(CoolSizes.big(impeller, 0) / 68.0, 3.0));
        }
        CustomPart oil = build.part(PartSlot.OIL_COOLER);
        return out + (oil == null ? 0.0 : oil.stat("draws"));
    }

    /** Whether anything goes on cooling it with the engine off: a fan or a pump with a motor. */
    public static boolean runsOn(Build build) {
        Fitted fan = on(build, PartSlot.FAN);
        CustomPart pump = build.part(PartSlot.WATER_PUMP);
        return fan != null && spun(fan.part()) == MOTOR || pump != null && spun(pump) == MOTOR;
    }

    /** How much slower {@code build}'s oil wears out for being kept cool. */
    public static double oilWear(Build build) {
        CustomPart oil = build.part(PartSlot.OIL_COOLER);
        return oil == null ? 1.0 : oil.stat("wets") > 0.0F ? WET_OIL : COOL_OIL;
    }
}
