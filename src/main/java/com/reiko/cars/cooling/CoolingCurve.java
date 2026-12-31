package com.reiko.cars.cooling;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * How cool something that's been built by hand keeps an engine, at every speed from standing still to flat out. There's air to be got through the radiator, by the
 * wind there is or by a fan; tubes and fins for it to take the heat from; and water to be got round to them. Whichever there's least of is what counts.
 *
 * <p>Heat's counted in horsepower's worth, as an engine's is: what a radiator that comes in one piece says it cools, it cools at any speed.
 */
public final class CoolingCurve {
    /** Standing still, in town, on the highway, and flat out, as shares of a car's top speed. */
    public static final double[] PLACES = {0.0, 0.35, 0.7, 1.0};
    /** What stands in the way of its being any cooler. */
    public enum Limit {
        /** There's not enough air going through: it wants a fan, or a bigger one. */
        AIR,
        /** The core's too small, or too thin, for all that heat. */
        CORE,
        /** The water doesn't get round fast enough: the pump's too small, or it's making froth, or the hoses are too narrow. */
        PUMP, FROTH, HOSES
    }

    /** The speed that an ordinary car does flat out, in blocks a tick: there's this much wind through a radiator then. */
    private static final double ORDINARY = 0.9;
    /** Horsepower's worth of heat that's got rid of by every square centimeter of a core that all the air there is goes through and takes as much as it can. */
    private static final double SHEDS = 0.36;
    /** How much of what there is to take each row of tubes does, how much of that fins are worth, and how much harder depth makes it to get air through. */
    private static final double TAKES = 0.45;
    private static final double FINS = 0.7;
    private static final double DEPTH = 0.06;
    /** The air that gets through one by itself, for being warm. */
    private static final double RISES = 0.05;
    /** The air that a fan as big as this moves, turned at an ordinary speed; and how much of that goes round again if there's no shroud. */
    private static final double FAN = 41.0;
    private static final double FANS = 0.44;
    private static final double ROUND_AGAIN = 0.55;
    /** The horsepower's worth of heat that the water takes along, with an impeller so many millimeters across, at so many revs. */
    private static final double IMPELLER = 68.0;
    private static final double CARRIES = 520.0;
    private static final double TURNS = 3000.0;
    /** The revs past which one that big starts to make froth, if it's an ordinary one. */
    private static final double FROTHS = 5500.0;
    /** The most a fan with a clutch is turned, before that slips. */
    static final double SLIPS = 1.15;
    /** How much more of an engine's heat its oil takes with it, if it has no water in it: that has nowhere else to put it. */
    static final double DRY = 2.2;
    /** What the pump and the hoses it came with carry: enough for the engine as that came, and a good bit more. */
    private static final double AS_IT_CAME = 1.6;
    private static final double PLAIN_HOSES = 700.0;
    private static final double PLENTY = 1.0E6;

    /** What the engine makes of heat flat out, and how fast it goes. */
    public final double makes;
    public final double top;
    /** The horsepower that turning its fan and its pump take, at the speed it makes most of its own. */
    public final double takes;
    private final double idle;
    private final double peak;
    /** What goes into the air by itself, off an engine's fins or its block; and what the rest of the car makes that better by. */
    private final double rest;
    private final double better;
    private final double plain;
    private final boolean dry;
    private final double pumpStock;
    private final double melts;

    // The core, what's behind it, and what's in the pump.
    @Nullable
    private final Fitted core;
    private final double area;
    private final double sheds;
    private final double fins;
    private final double stuffy;
    private final double fanBig;
    private final double fanMoves;
    private final int fanSpun;
    private final int fans;
    private final double covers;
    private final double blocks;
    private final double ducts;
    @Nullable
    private final Fitted impeller;
    private final int pumpSpun;
    private final double pumpMoves;
    private final double impellerBig;
    private final double hoses;
    private final double thermostat;
    private final double pipes;
    @Nullable
    private final CustomPart oil;
    private final double oilArea;
    private final double oilShare;

    /**
     * What cools {@code build}'s engine, which makes {@code makes} of heat flat out, idles at {@code idle} rpm and makes its most at {@code peak}, in a car that does
     * {@code top}: {@code plain} is what its radiator cools if that came in one piece, {@code rest} what gets away without one, and {@code better} what the rest of the
     * car does for both.
     */
    public CoolingCurve(Build build, double makes, double top, double idle, double peak, double plain, double rest, double better) {
        this.makes = makes;
        this.top = top;
        this.idle = Math.max(400.0, idle);
        this.peak = Math.max(this.idle + 200.0, peak);
        this.plain = plain;
        this.rest = rest;
        this.better = better;
        CustomPart engine = build.part(PartSlot.ENGINE);
        this.dry = engine == null || engine.stat("air") > 0.0F;
        this.core = CoolingSystem.core(build);
        // (What came with a radiator that comes in one piece is as much as that can do with.)
        this.pumpStock = core == null ? PLENTY : engine == null ? 0.0 : Math.max(60.0, engine.stat("hp") * engine.stat("heat", 1.0F) * AS_IT_CAME);
        CoolSizes sizes = CoolSizes.CORE;
        this.area = core == null ? 0.0 : CoolSizes.big(core, 0) * CoolSizes.big(core, 1);
        double rows = core == null ? 1.0 : CoolingSystem.rows(core.part(), core.setting());
        this.fins = core == null ? 14.0 : sizes.at(core.setting(), 3);
        this.sheds = core == null ? 1.0 : core.part().stat("sheds") * Math.pow(rows, 0.75) * Math.pow(fins / 14.0, FINS) * Math.pow(core.quality(), 0.5);
        this.stuffy = core == null ? 1.0 : stuffy(core.part(), core.setting());
        Fitted fan = core == null ? null : core.inside().get(PartSlot.FAN);
        this.fanBig = fan == null ? 0.0 : CoolingSystem.fan(core, fan);
        this.fanSpun = fan == null ? 0 : CoolingSystem.spun(fan.part());
        this.fans = fan == null ? 0 : (int) fan.part().stat("fans");
        double blades = fan == null ? 7.0 : CoolSizes.big(fan, 1);
        double pitch = fan == null ? 27.0 : CoolSizes.big(fan, 2);
        this.fanMoves = fan == null ? 0.0 : fan.part().stat("moves") * moves(blades, pitch) * Math.pow(fan.quality(), 0.35);
        CustomPart shroud = core == null ? null : core.inside().part(PartSlot.SHROUD);
        this.covers = shroud == null ? 0.0 : shroud.stat("covers");
        this.blocks = shroud == null ? 0.0 : shroud.stat("blocks");
        this.ducts = shroud == null ? 0.0 : shroud.stat("ducts");
        Fitted pump = build.get(PartSlot.WATER_PUMP);
        this.impeller = pump == null ? null : pump.inside().get(PartSlot.IMPELLER);
        this.pumpSpun = pump == null ? CoolingSystem.BELT : CoolingSystem.spun(pump.part());
        this.impellerBig = impeller == null ? IMPELLER : CoolSizes.big(impeller, 0);
        this.pumpMoves = impeller == null ? 0.0 : pump.part().stat("moves") * impeller.part().stat("flows") * Math.pow(pump.quality() * impeller.quality(), 0.35);
        CustomPart opens = pump == null ? null : pump.inside().part(PartSlot.THERMOSTAT);
        this.thermostat = opens == null ? 1.0 : opens.stat("flows", 1.0F);
        this.melts = CoolingSystem.keepsAt(build);
        Fitted hose = build.get(PartSlot.COOLANT_HOSES);
        this.hoses = hose == null ? core == null ? PLENTY : PLAIN_HOSES : carries(CoolSizes.big(hose, 0));
        this.pipes = hose == null ? 0.0 : hose.part().stat("sheds");
        Fitted cooler = build.get(PartSlot.OIL_COOLER);
        this.oil = cooler == null || cooler.part().stat("wets") > 0.0F ? null : cooler.part();
        this.oilArea = oil == null ? 0.0 : sheds(oil, cooler.setting()) * Math.pow(cooler.quality(), 0.35);
        this.oilShare = oil == null ? 0.0 : oil.stat("share") * (dry ? DRY : 1.0);
        this.takes = (fanSpun == CoolingSystem.BELT || fanSpun == CoolingSystem.CLUTCH ? fans * drags(fanBig, blades, pitch, turns(peak)) : 0.0)
                + (impeller != null && pumpSpun != CoolingSystem.MOTOR ? stirs(impellerBig, peak) : 0.0);
    }

    // ---- what each does ----

    /** How much a fan with that many blades moves, twisted that far, against one with seven at 27 degrees: past that they mostly stir it. */
    static double moves(double blades, double pitch) {
        double off = (pitch - 27.0) / 24.0;
        return Math.pow(blades / 7.0, 0.4) * (1.0 - off * off);
    }

    /** The horsepower it takes to turn one that big, {@code turns} times as fast as an ordinary one. */
    static double drags(double big, double blades, double pitch, double turns) {
        return 1.1 * Math.pow(big / FAN, 4.0) * Math.pow(blades / 7.0, 0.7) * Math.pow(pitch / 27.0, 1.5) * Math.pow(turns, 3.0);
    }

    /** And what one with a motor takes from the battery. */
    static double draws(CustomPart fan, double big, double blades, double pitch) {
        return fan.stat("draws") * fan.stat("fans") * Math.pow(big / 35.0, 2.0) * Math.pow(blades / 7.0, 0.7) * Math.pow(pitch / 27.0, 1.5);
    }

    /** The horsepower that a water pump takes, with an impeller that {@code big}, at {@code rpm}. */
    static double stirs(double big, double rpm) {
        return 0.5 * Math.pow(big / IMPELLER, 5.0) * Math.pow(rpm / TURNS, 3.0);
    }

    /** The revs that an impeller that {@code big} starts to make froth at. */
    static double froths(CustomPart impeller, double big) {
        return FROTHS * impeller.stat("tip", 1.0F) * IMPELLER / big;
    }

    /** The horsepower's worth of heat that the water takes along, with an impeller that {@code big} in an ordinary body, at {@code rpm}. */
    static double pumps(CustomPart impeller, double big, double rpm) {
        return frothed(CARRIES * impeller.stat("flows") * Math.pow(big / IMPELLER, 3.0) * rpm / TURNS, rpm / froths(impeller, big));
    }

    /** What's left of {@code all} that a pump moves when it's {@code froth} times as fast as it can go without making any: the faster past that, the less. */
    private static double frothed(double all, double froth) {
        return froth <= 1.0 ? all : all * Math.pow(froth, -4.0);
    }

    /** The air that a fan made like that moves, turning at an ordinary speed, against an ordinary one. */
    static double air(CustomPart fan, double big, double blades, double pitch) {
        return fan.stat("moves") * fan.stat("fans") * Math.pow(big / FAN, CoolingSystem.spun(fan) == CoolingSystem.MOTOR ? 2.0 : 2.5) * moves(blades, pitch);
    }

    /** The horsepower's worth of heat that a core made like that gets rid of, at speed, or standing still with a good fan and a shroud. */
    static double sheds(CustomPart core, int setting, boolean going) {
        CoolSizes sizes = CoolSizes.CORE;
        double fins = sizes.at(setting, 3);
        double stuffy = stuffy(core, setting);
        double wind = going ? 1.0 / Math.sqrt(stuffy) : 0.6 / Math.pow(stuffy, 0.8);
        return SHEDS * sizes.at(setting, 0) * sizes.at(setting, 1) * takes(core.stat("sheds") * Math.pow(CoolingSystem.rows(core, setting), 0.75) * Math.pow(fins / 14.0, FINS), wind);
    }

    /** How hard it is to get air through one: deep ones with a lot of fins are like a pillow. */
    private static double stuffy(CustomPart core, int setting) {
        return 1.0 + DEPTH * CoolingSystem.thick(core, setting) / 1.3 * Math.pow(CoolSizes.CORE.at(setting, 3) / 14.0, 1.6);
    }

    /** The horsepower's worth of heat that an oil cooler made like that gets rid of on the highway, if the oil brings it that much. */
    static double oils(CustomPart oil, int setting) {
        return SHEDS * sheds(oil, setting) * takes(2.0, 0.75);
    }

    /** The horsepower's worth of heat that goes along a hose {@code bore} millimeters across. */
    static double carries(double bore) {
        return 640.0 * Math.pow(bore / 36.0, 2.5);
    }

    /** How much of a core an oil cooler's as good as. */
    static double sheds(CustomPart oil, int setting) {
        return CoolSizes.OIL.at(setting, 0) * 0.77 * CoolSizes.OIL.at(setting, 1) * oil.stat("sinks") * 0.8;
    }

    /** What the air takes out of one that's {@code sheds} good at letting it, going by at {@code wind}. */
    private static double takes(double sheds, double wind) {
        return wind * (1.0 - Math.exp(-TAKES * sheds * Math.pow(wind, -0.4)));
    }

    /** How fast the engine turns, going {@code share} of its top speed. */
    public double revs(double share) {
        return idle + (peak - idle) * Math.pow(Mth.clamp(share, 0.0, 1.0), 0.6);
    }

    /** How fast the fan does, against an ordinary one. */
    private double turns(double rpm) {
        double turns = rpm / 2400.0;
        return fanSpun == CoolingSystem.MOTOR ? 1.0 : fanSpun == CoolingSystem.CLUTCH ? Math.min(turns, SLIPS) : turns;
    }

    /** And how hard it pulls: one on a belt does better in traffic than it would at idle, since nobody keeps their foot off it for long there. */
    private double pulls(double rpm) {
        return fanSpun == CoolingSystem.MOTOR ? 1.0 : Math.min(1.9, 0.5 + 0.5 * turns(rpm));
    }

    /** The wind there is at the front of the car. */
    private double wind(double share) {
        return Math.pow(Math.max(0.0, share) * top / ORDINARY, 0.8);
    }

    /** What the air takes out of the radiator, whatever the water does, going {@code share} as fast as it does flat out; {@code moving} times what the fan gives it. */
    private double air(double share, double moving) {
        if (core == null) {
            return plain;
        }
        double wind = wind(share) * (1.0 - blocks) * (1.0 + ducts) / Math.sqrt(stuffy);
        double round = Math.min(area, fans * Math.PI / 4.0 * fanBig * fanBig);
        double covered = round + (area - round) * covers;
        double bare = Math.hypot(wind, RISES);
        if (covered <= 0.0) {
            return SHEDS * area * takes(sheds, bare);
        }
        // (What it moves goes by how big round it is, and with no motor of its own, how fast the edge of it's going.)
        double blown = moving * FANS * fans * fanBig * fanBig * (fanSpun == CoolingSystem.MOTOR ? 1.0 : Math.sqrt(fanBig / FAN)) * pulls(revs(share)) * fanMoves / covered / Math.pow(stuffy, 0.8)
                * (covers > 0.0 ? 1.0 : ROUND_AGAIN);
        double both = Math.cbrt(Math.pow(bare, 3.0) + Math.pow(blown, 3.0));
        return SHEDS * (covered * takes(sheds, both) + (area - covered) * takes(sheds, bare));
    }

    /** How near an impeller is to making nothing but froth: past 1 it's started. */
    private double froths(double rpm) {
        return impeller == null || pumpSpun == CoolingSystem.MOTOR ? 0.0 : impellerBig / IMPELLER * rpm / FROTHS / impeller.part().stat("tip", 1.0F);
    }

    /** What the pump moves along, in horsepower's worth of heat. */
    private double pumps(double rpm) {
        if (impeller == null) {
            return pumpStock * Mth.clamp(0.25 + 0.75 * rpm / peak, 0.0, 1.1) * thermostat;
        }
        double turns = pumpSpun == CoolingSystem.MOTOR ? 1.0 : rpm / TURNS;
        return frothed(CARRIES * pumpMoves * Math.pow(impellerBig / IMPELLER, 3.0) * turns * thermostat, froths(rpm));
    }

    /** As much as there is of whichever of these there's least of, and a bit less if there's not much more of the other. */
    private static double least(double a, double b) {
        return a <= 0.0 || b <= 0.0 ? 0.0 : Math.pow(Math.pow(a, -4.0) + Math.pow(b, -4.0), -0.25);
    }

    /** What all of the water takes away. */
    private double water(double share, double moving) {
        if (core == null) { // (what it says it cools, it cools, as long as the water gets there at all)
            return dry ? plain : Math.min(plain, least(pumps(revs(share)), hoses)) + pipes;
        }
        return dry ? 0.0 : least(air(share, moving), least(pumps(revs(share)), hoses)) + pipes;
    }

    /** What the oil does. */
    private double oil(double share) {
        if (oil == null) {
            return 0.0;
        }
        double wind = Math.max(Math.hypot(wind(share), RISES), oil.stat("fanned") > 0.0F ? 0.4 : 0.0);
        return Math.min(SHEDS * oilArea * takes(2.0, wind), oilShare * made(share));
    }

    // ---- what comes of it ----

    /** The heat there is to get rid of, going {@code share} as fast as it does flat out. */
    public double made(double share) {
        return makes * (0.25 + 0.75 * Mth.clamp(share, 0.0, 1.0));
    }

    /** How much could be got rid of, before it's any hotter than an engine should be. */
    public double shed(double share) {
        return (water(share, 1.0) + rest) * better + oil(share);
    }

    /** What that comes to: 1 is as hot as it should ever get, against 1 for an engine that comes with what it needs, flat out. With {@code moving} less than 1, not all of its fan's turning. */
    public double runs(double share, double moving) {
        double oil = oil(share);
        return (made(share) - oil) / Math.max(1.0, (water(share, moving) + rest) * better);
    }

    public double runs(double share) {
        return runs(share, 1.0);
    }

    /** The degrees C it settles at like that, on an ordinary day. */
    public double degrees(double share) {
        return Math.max(melts, 40.0 + 60.0 * runs(share));
    }

    /** What there'd have to be more of for it to be any cooler, going {@code share} as fast as it does flat out. */
    public Limit limit(double share) {
        double air = air(share, 1.0);
        double pump = pumps(revs(share));
        if (!dry && Math.min(pump, hoses) < air) {
            return hoses < pump ? Limit.HOSES : froths(revs(share)) > 1.0 ? Limit.FROTH : Limit.PUMP;
        }
        return share < 0.5 && core != null ? Limit.AIR : Limit.CORE;
    }

    /** The share of the core that the fan pulls air through, 0 to 1. */
    public double covered() {
        double round = Math.min(area, fans * Math.PI / 4.0 * fanBig * fanBig);
        return area <= 0.0 ? 0.0 : (round + (area - round) * covers) / area;
    }

    /** Whether there's a fan on it at all. */
    public boolean hasFan() {
        return fans > 0;
    }

    /** Whether it's somebody's own core. */
    public boolean hasCore() {
        return core != null;
    }

    /** The slowest it goes, as a share of flat out, that it doesn't overheat at {@code boils} degrees; and the fastest. Null if it does at any speed. */
    @Nullable
    public double[] fine(double boils) {
        double from = -1.0;
        double to = -1.0;
        for (int i = 0; i <= 40; i++) {
            double share = i / 40.0;
            if (degrees(share) < boils) {
                from = from < 0.0 ? share : from;
                to = share;
            } else if (from >= 0.0) {
                break;
            }
        }
        return from < 0.0 ? null : new double[] {from, to};
    }
}
