package com.reiko.cars.cooling;

import com.reiko.cars.cooling.CoolSizes.Solder;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** What there is to say about cooling that's built by hand: for tooltips, for a Cooling Bench, and for whoever's working on a car with some of it. */
public final class CoolingText {
    private CoolingText() {
    }

    // ---- parts, off the car ----

    /** What a radiator or a water pump that's finished comes to. */
    public static List<Component> built(Fitted built) {
        List<Component> out = new ArrayList<>();
        CustomPart body = built.part();
        Build inside = built.inside();
        double current = CoolingSystem.draws(Build.EMPTY.with(body.isRadiatorCore() ? PartSlot.RADIATOR : PartSlot.WATER_PUMP, built));
        if (body.isRadiatorCore()) {
            out.addAll(size(body, built.setting()));
            Fitted fan = inside.get(PartSlot.FAN);
            if (fan == null) {
                line(out, "cooling.no_fan");
            } else {
                line(out, fan.part().stat("fans") > 1.0F ? "cooling.fans" : "cooling.fan", CoolSizes.tidy(CoolingSystem.fan(built, fan)), (int) CoolSizes.big(fan, 1));
            }
            line(out, "cooling.cap", tenths(inside.has(PartSlot.RADIATOR_CAP) ? inside.part(PartSlot.RADIATOR_CAP).stat("cap") : 0.0));
            line(out, "cooling.seams", tenths(CoolingSystem.seams(built)));
        } else {
            Fitted impeller = inside.get(PartSlot.IMPELLER);
            line(out, "cooling.impeller", CoolSizes.IMPELLER.text(impeller.part(), impeller.setting()));
            Fitted opens = inside.get(PartSlot.THERMOSTAT);
            if (opens == null || opens.part().stat("melts") <= 0.0F) {
                line(out, "cooling.never_shut");
            } else {
                line(out, "cooling.melts", Math.round(opens.part().stat("melts")));
            }
        }
        if (current > 0.0) {
            line(out, "cooling.current", Math.round(current * 100));
        }
        double mass = body.isRadiatorCore() ? CoolingSystem.mass(body, built.setting()) : body.mass();
        for (Fitted in : inside.fitted()) {
            mass += in.part().mass();
        }
        line(out, "mass", Math.round(mass));
        return out;
    }

    /** What one part of it does; {@code good}, by how well it's made. */
    public static void stats(List<Component> out, CustomPart part, float good) {
        if (part.group() != PartKind.Group.COOLING) {
            return;
        }
        switch (part.kind()) {
            case RADIATOR -> {
                line(out, "cooling.good_for", round(CoolingCurve.sheds(part, 0, false) * Math.sqrt(good)), round(CoolingCurve.sheds(part, 0, true) * Math.sqrt(good)));
                share(out, "cooling.sheds", part.stat("sheds") * Math.sqrt(good) - 1.0);
                line(out, "cooling.rows", (int) part.stat("ranks"), tenths(part.stat("rank")));
                line(out, "cooling.seams", tenths(part.stat("bars")));
            }
            case FAN -> {
                line(out, "cooling.spun." + CoolingSystem.spun(part));
                share(out, "cooling.moves", part.stat("moves") * good - 1.0);
            }
            case SHROUD -> {
                line(out, "cooling.covers", Math.round(part.stat("covers") * 100));
                share(out, "cooling.wind", (1.0 - part.stat("blocks")) * (1.0 + part.stat("ducts")) - 1.0);
                share(out, "drag", part.stat("drag"));
            }
            case RADIATOR_CAP -> {
                line(out, "cooling.cap", tenths(part.stat("cap")));
                line(out, "cooling.boils", Math.round(CoolingSystem.boilsAt(part.stat("cap"))));
            }
            case OVERFLOW -> line(out, part.stat("returns") >= 1.0F ? "cooling.returns_all" : "cooling.returns", Math.round(part.stat("returns") * 100));
            case WATER_PUMP -> {
                line(out, "cooling.pump." + CoolingSystem.spun(part));
                share(out, "cooling.flows", part.stat("moves") * good - 1.0);
            }
            case IMPELLER -> {
                share(out, "cooling.flows", part.stat("flows") * good - 1.0);
                line(out, "cooling.froths", com.reiko.cars.custom.PartText.rpm(CoolingCurve.froths(part, part.stat("blank"))), Math.round(part.stat("blank")));
            }
            case THERMOSTAT -> {
                if (part.stat("melts") > 0.0F) {
                    line(out, "cooling.melts", Math.round(part.stat("melts")));
                } else {
                    line(out, "cooling.never_shut");
                    share(out, "cooling.flows", part.stat("flows", 1.0F) - 1.0);
                }
                if (part.stat("calms") != 0.0F) {
                    line(out, part.stat("calms") > 0.0F ? "cooling.calms" : "cooling.knocks");
                }
            }
            case COOLANT_HOSES -> line(out, "cooling.holds", tenths(part.stat("bars")));
            case OIL_COOLER -> {
                line(out, part.stat("wets") > 0.0F ? "cooling.oil_wet" : part.stat("fanned") > 0.0F ? "cooling.oil_fan" : "cooling.oil_air");
                if (part.stat("sinks") > 0.0F) {
                    line(out, "cooling.oil_takes", Math.round(part.stat("share") * 100), Math.round(part.stat("share") * CoolingCurve.DRY * 100));
                }
                line(out, "cooling.oil_lasts", Math.round((1.0 / (part.stat("wets") > 0.0F ? CoolingSystem.WET_OIL : CoolingSystem.COOL_OIL) - 1.0) * 100));
            }
            default -> {
            }
        }
        share(out, "burn", part.stat("burns", 1.0F) - 1.0);
        if (part.stat("draws") > 0) {
            line(out, "cooling.current", Math.round(part.stat("draws") * Math.max(1.0F, part.stat("fans")) * 100));
        }
        if (CoolSizes.of(part) != null) {
            line(out, "cooling.bench");
        }
    }

    /** What's been done to one on a Cooling Bench: how big it is, and how well it's been soldered. */
    public static List<Component> size(CustomPart part, int setting) {
        List<Component> out = new ArrayList<>();
        CoolSizes sizes = CoolSizes.of(part);
        if (sizes != null) {
            out.add(Component.translatable(sizes.isSet(setting) ? "item.reikocars.part.made_to.cooling" : "item.reikocars.part.as_it_came.cooling", sizes.text(part, setting)).withStyle(ChatFormatting.GRAY));
            if (sizes == CoolSizes.CORE && sizes.isSet(setting)) {
                Solder solder = sizes.solder(setting);
                out.add(solder.displayName().copy().withStyle(solder == Solder.LEAKS ? ChatFormatting.RED : ChatFormatting.GRAY));
            }
        }
        return out;
    }

    /** Whether it has something kept in its setting that isn't what's been turned on a dial. */
    public static boolean isMeasured(CustomPart part) {
        return CoolSizes.of(part) != null;
    }

    // ---- at a bench ----

    /** What {@code part} would do, made like {@code setting} has it: for a Cooling Bench. */
    public static List<Component> bench(CustomPart part, int setting) {
        List<Component> out = new ArrayList<>();
        CoolSizes sizes = CoolSizes.of(part);
        switch (sizes) {
            case CORE -> {
                double wide = sizes.at(setting, 0);
                double tall = sizes.at(setting, 1);
                say(out, "covers", Math.round(wide * tall / 100.0));
                say(out, "thick", tenths(CoolingSystem.thick(part, setting)));
                say(out, "weighs", Math.round(CoolingSystem.mass(part, setting)));
                say(out, "fan_room", (int) (Math.min(wide, tall) + 1.0), (int) (Math.min(tall, wide / 2.0) + 1.0));
                say(out, "wants_fan", round(CoolingCurve.sheds(part, setting, false)));
                say(out, "wants_wind", round(CoolingCurve.sheds(part, setting, true)));
                say(out, "metal", CoolingSystem.metal(part, setting));
            }
            case FAN -> {
                double big = CoolSizes.big(part, setting, 0);
                double blades = CoolSizes.big(part, setting, 1);
                double pitch = CoolSizes.big(part, setting, 2);
                boolean motor = CoolingSystem.spun(part) == CoolingSystem.MOTOR;
                say(out, "moves", Math.round(CoolingCurve.air(part, big, blades, pitch) * 100.0));
                say(out, "best_pitch." + (pitch < 22.0 ? "less" : pitch > 32.0 ? "more" : "right"));
                if (motor) {
                    say(out, "current", Math.round(CoolingCurve.draws(part, big, blades, pitch) * 100.0));
                } else {
                    say(out, "takes", tenths(CoolingCurve.drags(big, blades, pitch, 1.0)), tenths(CoolingCurve.drags(big, blades, pitch, CoolingSystem.spun(part) == CoolingSystem.CLUTCH ? CoolingCurve.SLIPS : 2.0)));
                }
                say(out, part.stat("fans") > 1.0F ? "core_for_two" : "core_for", CoolSizes.tidy(Math.max(20.0, big - 1.0)), CoolSizes.tidy(Math.max(30.0, (big - 1.0) * part.stat("fans"))));
            }
            case IMPELLER -> {
                double big = CoolSizes.big(part, setting, 0);
                say(out, "carries_low", round(CoolingCurve.pumps(part, big, 900.0)));
                say(out, "carries_high", round(CoolingCurve.pumps(part, big, 3000.0)));
                say(out, "froths", com.reiko.cars.custom.PartText.rpm(CoolingCurve.froths(part, big)));
                say(out, "pump_takes", tenths(CoolingCurve.stirs(big, 6000.0)));
            }
            case HOSE -> {
                double bore = CoolSizes.big(part, setting, 0);
                say(out, "carries", round(CoolingCurve.carries(bore)));
                say(out, "holds", tenths(CoolingSystem.holds(part, bore)));
            }
            case OIL -> {
                say(out, "oil_sheds", round(CoolingCurve.oils(part, setting)));
                say(out, "oil_most", Math.round(part.stat("share") * 100), Math.round(part.stat("share") * CoolingCurve.DRY * 100));
            }
        }
        return out;
    }

    private static void say(List<Component> out, String id, Object... args) {
        out.add(Component.translatable("gui.reikocars.cooling_bench." + id, args));
    }

    // ---- on a car ----

    /** How cool {@code build}'s engine's kept, and what's wrong with that: nothing at all if nobody's built any of it by hand. */
    public static List<Component> onCar(Build build, @Nullable CoolingCurve curve) {
        List<Component> out = new ArrayList<>();
        if (curve == null || !CoolingSystem.isAny(build)) {
            return out;
        }
        float boils = CoolingSystem.boilsAt(build);
        if (curve.hasCore()) {
            out.add(tell("runs", Math.round(curve.degrees(0.0)), Math.round(curve.degrees(CoolingCurve.PLACES[1])), Math.round(curve.degrees(1.0)), Math.round(boils)));
        } else {
            CustomPart engine = build.part(PartSlot.ENGINE);
            out.add(tell(engine != null && engine.stat("air") > 0.0F ? "runs_dry" : "runs_flat_out", Math.round(curve.degrees(1.0)), Math.round(boils)));
        }
        String why = trouble(build, curve);
        if (why != null) {
            out.add(tell(why).copy().withStyle(ChatFormatting.GOLD));
        }
        if (curve.takes >= 1.0) {
            Fitted fan = CoolingSystem.on(build, PartSlot.FAN);
            out.add(tell(fan == null || CoolingSystem.spun(fan.part()) == CoolingSystem.MOTOR ? "takes_pump" : "takes", Math.round(curve.takes)));
        }
        Fitted hoses = build.get(PartSlot.COOLANT_HOSES);
        if (hoses != null && !hoses.isTight()) {
            out.add(tell("loose_hoses").copy().withStyle(ChatFormatting.GOLD));
        } else if (strains(build)) {
            out.add(tell("strains", tenths(CoolingSystem.cap(build)), tenths(CoolingSystem.hoses(build))).copy().withStyle(ChatFormatting.GOLD));
        }
        Fitted core = CoolingSystem.core(build);
        if (core != null && CoolingSystem.solder(core) == Solder.LEAKS) {
            out.add(tell("leaks").copy().withStyle(ChatFormatting.GOLD));
        } else if (CoolingSystem.weeps(build)) {
            out.add(tell("weeps", tenths(CoolingSystem.seams(core))).copy().withStyle(ChatFormatting.GOLD));
        }
        return out;
    }

    /** Whether there's more pressure in {@code build}'s hoses than they hold, once it's as hot as it gets. */
    public static boolean strains(Build build) {
        return CoolingSystem.core(build) != null && CoolingSystem.cap(build) > CoolingSystem.hoses(build) + 0.01;
    }

    /**
     * What's wrong with how cool that keeps it, as the end of what says so, or null if nothing is: {@code hot.<when>.<why>}, when it's in traffic, always or flat out, for what there's
     * least of ({@link CoolingCurve.Limit}, or {@code no_fan} or {@code no_shroud} if that's all the air wants).
     */
    @Nullable
    public static String trouble(Build build, CoolingCurve curve) {
        float boils = CoolingSystem.boilsAt(build);
        boolean slow = curve.hasCore() && curve.degrees(0.0) >= boils;
        boolean fast = curve.degrees(1.0) >= boils;
        if (!slow && !fast) {
            return null;
        }
        // (At any speed at all is what's wrong with one that's hot at both ends and in the middle.)
        boolean always = slow && fast && curve.degrees(CoolingCurve.PLACES[1]) >= boils && curve.degrees(CoolingCurve.PLACES[2]) >= boils;
        CoolingCurve.Limit limit = curve.limit(slow ? 0.0 : 1.0);
        String why = limit != CoolingCurve.Limit.AIR ? limit.name().toLowerCase(Locale.ROOT) : !curve.hasFan() ? "no_fan" : curve.covered() < 0.7 ? "no_shroud" : "air";
        return "hot." + (always ? "always" : slow ? "slow" : "fast") + "." + (curve.hasCore() ? why : "plain");
    }

    private static Component tell(String id, Object... args) {
        return Component.translatable("custom.reikocars.cooling." + id, args);
    }

    // ---- numbers ----

    /** Horsepower's worth of heat, to the nearest ten, or five if there's not much of it. */
    static long round(double horsepower) {
        long to = horsepower < 100.0 ? 5 : 10;
        return Math.round(horsepower / to) * to;
    }

    public static String tenths(double x) {
        return String.format(Locale.ROOT, "%.1f", x);
    }

    private static void share(List<Component> out, String id, double share) {
        if (Math.abs(share) > 0.004) {
            line(out, id, (share > 0 ? "+" : "") + Math.round(share * 100));
        }
    }

    private static void line(List<Component> out, String id, Object... args) {
        out.add(Component.translatable("part_stat.reikocars." + id, args));
    }
}
