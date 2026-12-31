package com.reiko.cars.fuel;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** What there is to say about fuel systems that are built by hand: for tooltips, for a Fuel Bench, and for whoever's working on a car with one. */
public final class FuelText {
    /** The engines a set of injectors is said to feed, by their cylinders. */
    private static final int[] SETS = {4, 6, 8};

    private FuelText() {
    }

    // ---- parts, off the car ----

    /** What a carburetor, a fuel injection or a pump that's finished comes to. */
    public static List<Component> built(Fitted built) {
        List<Component> out = new ArrayList<>();
        CustomPart body = built.part();
        Build inside = built.inside();
        if (body.isPumpBody()) {
            Fitted rotor = inside.get(PartSlot.PUMP_ROTOR);
            Build only = Build.EMPTY.with(PartSlot.FUEL_PUMP, built);
            line(out, "fuel.rotor", FuelSizes.ROTOR.text(FuelSizes.big(body, rotor)));
            line(out, "fuel.pumps_low", round(FuelSystems.pumps(only, 0.3)));
            if (body.stat("bar") >= FuelSystems.BAR) {
                line(out, "fuel.pumps_high", round(FuelSystems.pumps(only, FuelSystems.BAR)));
            }
            line(out, "fuel.pushes", tenths(body.stat("bar")));
        } else {
            double bore = FuelSystems.bore(built);
            boolean each = FuelSystems.holes(body, 1) == 1 && body.stat(body.isCarburetor() ? "barrels" : "plates") <= 0.0F;
            Fitted hole = inside.get(body.isCarburetor() ? PartSlot.THROATS : PartSlot.THROTTLE);
            line(out, each ? "fuel.bore_each" : "fuel.bore", FuelSystems.holes(body, 1), FuelSizes.BORE.text(bore));
            line(out, each ? "fuel.air_each" : "fuel.air", round(FuelSystems.air(body, hole.part(), bore, 1)));
            if (body.isCarburetor()) {
                line(out, "fuel.jets", FuelSystems.jets(built).text());
            } else {
                Fitted injectors = inside.get(PartSlot.INJECTORS);
                line(out, "fuel.injectors", FuelSizes.INJECTOR.text(FuelSizes.big(null, injectors)), String.format(Locale.ROOT, "%.2f", FuelSystems.pressure(built)));
            }
            share(out, "power", built.good("power"));
        }
        double current = built.stat("current");
        if (current > 0.0) {
            line(out, "fuel.current", Math.round(current * 100));
        }
        double mass = body.mass();
        for (Fitted in : inside.fitted()) {
            mass += in.part().mass();
        }
        line(out, "mass", Math.round(mass));
        return out;
    }

    /** What one part of it does; {@code good}, by how well it's made. */
    public static void stats(List<Component> out, CustomPart part, float good) {
        if (part.group() != PartKind.Group.FUEL) {
            return;
        }
        if (part.stat("barrels") > 0) {
            line(out, part.stat("barrels") == 1.0F ? "fuel.barrel" : "fuel.barrels", (int) part.stat("barrels"));
        } else if (part.stat("plates") > 0) {
            line(out, part.stat("plates") == 1.0F ? "fuel.plate" : "fuel.plates", (int) part.stat("plates"));
        } else if (part.isCarburetor() || part.isInjection()) {
            line(out, part.isCarburetor() ? "fuel.barrel_each" : "fuel.plate_each");
        }
        if (part.stat("small") > 0) {
            line(out, part.isPumpBody() ? "fuel.takes_rotors" : part.isCarburetor() ? "fuel.takes_throats" : "fuel.takes_plates", (int) part.stat("small"), (int) part.stat("large"));
        }
        if (part.stat("bar") > 0) {
            line(out, "fuel.pushes", tenths(part.stat("bar")));
        }
        if (part.stat("signal") > 0) {
            line(out, "fuel.signal", Math.round(part.stat("signal") * 100));
        }
        share(out, part.kind() == PartKind.PUMP_ROTOR || part.kind() == PartKind.STRAINER ? "fuel.moves" : "fuel.flows", part.stat("flows", 1.0F) - 1.0F);
        if (part.kind() == PartKind.FLOAT_BOWL) {
            line(out, "fuel.bowl", Math.round(part.stat("feeds") * 100));
            line(out, part.stat("spills") > 0.7F ? "fuel.spills" : part.stat("spills") > 0.2F ? "fuel.spills_little" : "fuel.spills_never");
        } else if (part.stat("feeds") > 0) {
            line(out, "fuel.rail", round(part.stat("feeds") * good));
        }
        if (part.kind() == PartKind.JETS && part.stat("fussy") < 1.0F) {
            line(out, "fuel.forgives", Math.round((1.0F - part.stat("fussy")) * 100));
        }
        if (part.stat("squirts") > 0) {
            line(out, part.stat("squirts") > 1.0F ? "fuel.squirts_big" : part.stat("squirts") > 0.7F ? "fuel.squirts" : "fuel.squirts_small");
        }
        share(out, "fuel.top", part.stat("top"));
        share(out, "fuel.bottom", part.stat("bottom"));
        if (part.kind() == PartKind.AIR_HORNS) {
            line(out, "fuel.stands", tenths(part.stat("tall")));
        }
        if (part.stat("turndown") > 0) {
            line(out, "fuel.turndown", tenths(part.stat("turndown")));
        }
        if (part.stat("squeezes") > 0) {
            line(out, part.isInjection() ? "fuel.wants_squeeze" : "fuel.squeezes");
        }
        if (part.stat("calms") > 0) {
            line(out, "fuel.calms");
        }
        if (part.isInjection()) {
            line(out, "fuel.wants_pump");
        }
        if (part.kind() == PartKind.REGULATOR) {
            line(out, part.stat("follows") > 0 ? "fuel.follows" : part.stat("up") > 0 ? "fuel.adjustable" : "fuel.fixed");
        }
        if (part.stat("loses") > 0) {
            line(out, "fuel.loses", Math.round(part.stat("loses") * 100));
        }
        if (part.stat("drive") > 0) {
            line(out, part.stat("drive") > 1 ? "fuel.drive_motor" : "fuel.drive_lever");
            share(out, "fuel.turns", part.stat("turns", 1.0F) - 1.0F);
        }
        if (part.stat("clogs") > 0) {
            line(out, part.stat("clogs") < 0.5F ? "fuel.clean" : "fuel.clogs");
        }
        if (part.stat("bars") > 0) {
            line(out, "fuel.holds", tenths(part.stat("bars")));
        }
        share(out, "burn", part.stat("burn", 1.0F) - 1.0F);
        if (part.stat("current") > 0) {
            line(out, "fuel.current", Math.round(part.stat("current") * 100));
        }
        if (part.stat("foam") > 0) {
            line(out, "fuel.foam");
        }
        if (FuelSizes.of(part) != null || part.isOwnTank()) {
            line(out, "fuel.bench");
        }
        if (part.kind() == PartKind.JETS) {
            line(out, "fuel.kit");
        }
    }

    /** What's been done to one on a Fuel Bench: how big it is, how well injectors are matched, and how well a tank's welded. */
    public static List<Component> size(CustomPart part, int setting) {
        List<Component> out = new ArrayList<>();
        FuelSizes sizes = FuelSizes.of(part);
        if (part.isOwnTank()) {
            TankShape shape = TankShape.of(part, setting);
            out.add(Component.translatable(TankShape.isSet(setting) ? "item.reikocars.part.made_to.tank" : "item.reikocars.part.as_it_came.tank", shape.text(part)).withStyle(ChatFormatting.GRAY));
            out.add(Component.translatable("fuel.reikocars.tank", halves(shape.buckets(part)), shape.baffles()).withStyle(ChatFormatting.GRAY));
            if (TankShape.isSet(setting)) {
                out.add(shape.welded().displayName().copy().withStyle(shape.welded().leaks > 0.0 ? ChatFormatting.RED : ChatFormatting.GRAY));
            }
        } else if (part.kind() == PartKind.JETS) {
            out.add((Jets.isSet(setting) ? Component.translatable("item.reikocars.part.made_to.jets", Jets.of(setting, 0.0).text()) : Component.translatable("item.reikocars.part.as_it_came.jets"))
                    .withStyle(ChatFormatting.GRAY));
        } else if (sizes != null) {
            int step = sizes == FuelSizes.INJECTOR ? setting & 31 : setting;
            MutableComponent line = step == 0 ? Component.translatable(FuelSizes.isBore(part) ? "item.reikocars.part.as_it_came.bore" : "item.reikocars.part.as_it_came.fuel", sizes.text(sizes.factory()))
                    : Component.translatable("item.reikocars.part.made_to.fuel", sizes.text(sizes.at(step)));
            if (sizes == FuelSizes.INJECTOR && step > 0) {
                line.append(", ").append(FuelSizes.Matched.values()[setting >> 5 & 3].displayName());
            }
            out.add(line.withStyle(ChatFormatting.GRAY));
        }
        return out;
    }

    /** Whether it has something kept in its setting that isn't what's been turned on a dial. */
    public static boolean isMeasured(CustomPart part) {
        return FuelSizes.of(part) != null || part.isOwnTank() || part.kind() == PartKind.JETS;
    }

    /** What {@code part} would do, made as {@code big} as that: for a Fuel Bench. */
    public static List<Component> bench(CustomPart part, double big) {
        List<Component> out = new ArrayList<>();
        switch (FuelSizes.of(part)) {
            case BORE -> {
                CustomPart four = CustomParts.get("carb_four");
                CustomPart each = CustomParts.get("carb_each");
                say(out, "one_lets", round(FuelSystems.air(CustomParts.get("carb_single"), part, big, 1)));
                say(out, "four_let", round(FuelSystems.air(four, part, big, 1)));
                say(out, "each_lets", round(FuelSystems.air(each, part, big, 8)), 8);
                say(out, "pulls_from", round(FuelSystems.air(four, part, big, 1) * (0.55 + part.stat("signal"))));
                out.add(fits(part, big));
            }
            case PLATE -> {
                say(out, "one_lets", round(FuelSystems.air(CustomParts.get("injection_port"), part, big, 1)));
                say(out, "two_let", round(FuelSystems.air(CustomParts.get("injection_throttle_body"), part, big, 1)));
                say(out, "each_lets", round(FuelSystems.air(CustomParts.get("injection_throttles"), part, big, 8)), 8);
                out.add(fits(part, big));
            }
            case ROTOR -> {
                CustomPart line = CustomParts.get("pumpbody_inline");
                say(out, "pumps_low", round(FuelSystems.pumps(line, part, big, 1.0, 1.0, 0.3)));
                say(out, "pumps_high", round(FuelSystems.pumps(line, part, big, 1.0, 1.0, 3.0)));
                say(out, "pumps_boost", round(FuelSystems.pumps(line, part, big, 1.0, 1.0, 4.5)));
                out.add(fits(part, big));
            }
            case LINE -> {
                say(out, "carries", round(FuelSystems.carries(big)));
                say(out, "holds", tenths(part.stat("bars")));
            }
            case PRESSURE -> {
                say(out, "pushes", Math.round(Math.sqrt(big / FuelSystems.BAR) * 100.0));
                say(out, "pushes_psi", Math.round(big * FuelSystems.PSI));
                say(out, part.stat("follows") > 0.0F ? "follows" : "no_follow", Math.round(Math.sqrt(Math.max(0.0, big - 1.0) / big) * 100.0));
            }
            case INJECTOR -> {
                for (int count : SETS) {
                    say(out, "set_feeds", count, round(FuelSystems.feeds(big, count, FuelSystems.BAR, false)));
                }
                say(out, "idles_from", 8, round(FuelSystems.feeds(big, 8, FuelSystems.BAR, false) / part.stat("turndown")));
            }
        }
        return out;
    }

    /** What a tank cut like that comes to. */
    public static List<Component> bench(CustomPart tank, TankShape shape) {
        List<Component> out = new ArrayList<>();
        say(out, "buckets", halves(shape.buckets(tank)));
        say(out, "weighs", Math.round(shape.mass(tank)));
        say(out, "sloshes." + (shape.sloshes(tank) > 0.55 ? "much" : shape.sloshes(tank) > 0.2 ? "some" : "none"));
        say(out, "sheets", shape.sheets(tank));
        return out;
    }

    /** The bodies something that wide goes in: or, if that's most of them, the ones it doesn't. */
    private static Component fits(CustomPart part, double big) {
        List<Component> goes = new ArrayList<>();
        List<Component> not = new ArrayList<>();
        for (CustomPart body : CustomParts.ALL) {
            if (part.kind() == PartKind.THROATS ? body.isCarburetor() : part.kind() == PartKind.THROTTLE ? body.isInjection() : body.isPumpBody()) {
                (big >= body.stat("small") && big <= body.stat("large") ? goes : not).add(body.displayName());
            }
        }
        String all = "gui.reikocars.fuel_bench.fits_" + (part.kind() == PartKind.THROATS ? "carburetors" : part.kind() == PartKind.THROTTLE ? "injections" : "pumps");
        return not.isEmpty() ? Component.translatable(all) : not.size() < goes.size() ? Component.translatable(all + "_but", listed(not)) : Component.translatable("gui.reikocars.fuel_bench.fits", listed(goes));
    }

    private static Component listed(List<Component> names) {
        MutableComponent out = Component.empty();
        for (Component name : names) {
            out.append(out.getSiblings().isEmpty() ? "" : ", ").append(name);
        }
        return out;
    }

    private static void say(List<Component> out, String id, Object... args) {
        out.add(Component.translatable("gui.reikocars.fuel_bench." + id, args));
    }

    // ---- on a car ----

    /** How the engine on {@code build} is fed, and what's wrong with that: nothing at all if nobody's built any of it by hand. */
    public static List<Component> onCar(Build build, EnginePower engine) {
        List<Component> out = new ArrayList<>();
        FuelCurve curve = engine.fuel;
        Fitted intake = build.get(PartSlot.INTAKE);
        if (curve != null) {
            CustomPart body = intake.part();
            int cylinders = (int) build.part(PartSlot.ENGINE).stat("cylinders", 4.0F);
            Component hole = FuelSizes.BORE.text(curve.bore);
            out.add(curve.carbureted ? tell("carburetors", FuelSystems.holes(body, cylinders), hole, FuelSystems.jets(intake).text())
                    : tell("injection", FuelSystems.injectors(body, cylinders), FuelSizes.INJECTOR.text(FuelSizes.big(null, intake.inside().get(PartSlot.INJECTORS))),
                            String.format(Locale.ROOT, "%.2f", FuelSystems.pressure(intake)), hole));
            boolean lazy = curve.lazyBelow > engine.redline * 0.28;
            if (curve.chokesFrom > 0.0 && lazy) { // (one that revs from here to there: whichever way they were cut, it'd want the other)
                out.add(tell("between", PartText.rpm(curve.lazyBelow), PartText.rpm(curve.chokesFrom)));
            } else if (curve.chokesFrom > 0.0) {
                boolean widest = curve.bore >= body.stat("large") - 0.5; // (then it's another body that's wanted)
                out.add(tell((curve.carbureted ? "chokes" : "chokes_throttle") + (widest ? "_widest" : ""), PartText.rpm(curve.chokesFrom)));
            } else if (lazy) {
                out.add(tell(curve.carbureted ? "lazy" : "lazy_throttle", PartText.rpm(curve.lazyBelow)));
            }
            if (curve.limit != null) {
                out.add(tell("short." + curve.limit.name().toLowerCase(Locale.ROOT) + (curve.limit == FuelCurve.Limit.PRESSURE && curve.carbureted ? "_boost" : ""), PartText.rpm(curve.shortFrom),
                        Math.round((1.0 - curve.enough) * 100.0)).copy().withStyle(ChatFormatting.GOLD));
            }
            if (curve.carbureted) {
                MutableComponent plugs = Component.empty();
                for (int place = 0; place < 3; place++) {
                    Plug plug = Plug.of(engine.richAt(engine.redline * FuelCurve.PLACES[place]));
                    plugs.append(place == 0 ? "" : ", ").append(Component.translatable("fuel.reikocars.place." + place, plug.displayName()));
                }
                out.add(tell("plugs", plugs));
                if (engine.managed != null) {
                    out.add(tell("computer_spark"));
                }
            } else if (curve.oversize > intake.inside().part(PartSlot.INJECTORS).stat("turndown") * 1.05) {
                out.add(tell("too_big"));
            }
            if (curve.stumbles > 0.3) {
                out.add(tell("stumbles"));
            }
        }
        Fitted lines = build.get(PartSlot.FUEL_LINES);
        if (lines != null && !lines.isTight()) {
            out.add(tell("loose_lines").copy().withStyle(ChatFormatting.GOLD));
        } else if (weeps(build, engine)) {
            out.add(tell("weeps", tenths(lines.part().stat("bars"))).copy().withStyle(ChatFormatting.GOLD));
        }
        Fitted tank = build.get(PartSlot.FUEL_TANK);
        if (tank != null && tank.part().isOwnTank()) {
            TankShape shape = TankShape.of(tank);
            if (shape.welded().leaks > 0.0) {
                out.add(tell("tank_leaks").copy().withStyle(ChatFormatting.GOLD));
            }
            if (shape.sloshes(tank.part()) > 0.55) {
                out.add(tell("tank_sloshes"));
            }
        }
        return out;
    }

    /** Whether there's more pressure in {@code build}'s lines than they hold. */
    public static boolean weeps(Build build, EnginePower engine) {
        Fitted lines = build.get(PartSlot.FUEL_LINES);
        return lines != null && FuelSystems.inLines(build, engine.mostPsi()) > lines.part().stat("bars") + 0.01;
    }

    private static Component tell(String id, Object... args) {
        return Component.translatable("custom.reikocars.fuel." + id, args);
    }

    // ---- numbers ----

    /** Horsepower, to the nearest ten, or five if there's not much of it. */
    static long round(double horsepower) {
        long to = horsepower < 100.0 ? 5 : 10;
        return Math.round(horsepower / to) * to;
    }

    static String tenths(double x) {
        return String.format(Locale.ROOT, "%.1f", x);
    }

    /** "6", "6.5". */
    public static String halves(double x) {
        return x == Math.rint(x) ? Integer.toString((int) x) : tenths(x);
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
