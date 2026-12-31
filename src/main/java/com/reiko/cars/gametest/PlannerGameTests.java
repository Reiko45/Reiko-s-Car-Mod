package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.blower.Blowers;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.HeaderPipes;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.headers.HeaderDesign;
import com.reiko.cars.plan.Planner;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The build planner: trying parts on a car that's only on paper. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class PlannerGameTests {
    private static final String EMPTY = "empty";

    private PlannerGameTests() {
    }

    private static List<CarType> frames() {
        return java.util.Arrays.stream(CarType.values()).filter(CarType::isCustom).toList();
    }

    private static Planner.Try fit(CarType type, Build build, PartSlot slot, String part) {
        FrameKind frame = Planner.frame(type, build);
        Planner.Row row = java.util.Objects.requireNonNull(Planner.row(frame, build, slot), type.id() + " has no " + slot);
        return Planner.fit(frame, build, Planner.places(frame, build, row, CustomParts.get(part), true), CustomParts.get(part), Grade.STOCK, 0x336699);
    }

    /** Every part of it, by name. */
    private static String says(Build build) {
        return build.slots().stream().map(slot -> slot + "=" + build.part(slot)).toList().toString();
    }

    static String says(Planner.Try tried) {
        return says(tried.build()) + ", added " + tried.added().stream().map(Fitted::part).toList() + ", dropped " + tried.dropped().stream().map(Fitted::part).toList() + (tried.no() == null ? "" : ", " + tried.no().getString());
    }

    /** Whether a car can be put together by hand that way: every part goes on when its turn comes. */
    static void checkOrder(GameTestHelper helper, CarType type, Build build) {
        FrameKind frame = Planner.frame(type, build);
        List<PartSlot> order = Planner.order(frame, build);
        Build on = Build.EMPTY.withWork(build.work());
        for (PartSlot slot : order) {
            Component no = Assembly.refusal(frame, on, slot, build.get(slot));
            check(helper, no == null, type.id() + ": " + slot + " when its turn comes: " + (no == null ? "" : no.getString()));
            on = on.with(slot, build.get(slot));
        }
        Build left = build;
        for (PartSlot slot : order) {
            left = left.without(slot);
        }
        for (PartSlot slot : left.slots()) {
            Component no = Assembly.refusal(frame, on, slot, build.get(slot));
            check(helper, false, type.id() + " leaves out " + left.slots() + ": " + build.part(slot) + ", " + (no == null ? "for nothing" : no.getString()) + " (" + says(build) + ")");
        }
    }

    /** Every finished car there is can be put together one part after another, and there's an order for it. */
    @GameTest(template = EMPTY)
    public static void plansGoTogetherByHand(GameTestHelper helper) {
        frames().forEach(type -> checkOrder(helper, type, Examples.of(type)));
        List.of(Examples.wild(), Examples.rods(), Examples.own(), Examples.drawn(), Examples.bodied(), Examples.rigs(), Examples.duty(), Examples.electric(), Examples.homes(), Examples.trips(), Examples.service(), Examples.farm(), Examples.blown(),
                Examples.driven(), Examples.fed(), Examples.sprayed(), Examples.cooled(), Examples.piped(), Examples.muffled(), Examples.cast(), Examples.dashed(), Examples.held(), Examples.loud(), Examples.seated(), Examples.caged(), Examples.kitted(), Examples.shaped(), Examples.axled(), Examples.sprung(), Examples.together(), Examples.wired(), Examples.weathered(), Examples.assisted()).forEach(list -> list.forEach(each -> checkOrder(helper, each.type(), each.build())));
        helper.succeed();
    }

    /** From nothing but a frame, "Finish it" makes something that drives out of everyday parts, and then gives it a body. */
    @GameTest(template = EMPTY)
    public static void plansFinishThemselves(GameTestHelper helper) {
        for (CarType type : frames()) {
            FrameKind frame = FrameKind.of(type);
            Planner.Try done = Planner.finish(frame, Build.EMPTY);
            check(helper, new BuildStats(frame, done.build()).canRun(), type.id() + " still wants " + Planner.wants(frame, done.build()) + ", with " + says(done.build()));
            check(helper, done.dropped().isEmpty(), "nothing to take off");
            checkOrder(helper, type, done.build());
            Planner.Try dressed = Planner.dress(frame, done.build(), 0x336699);
            check(helper, new BuildStats(frame, dressed.build()).canRun() && !Planner.isUndressed(frame, dressed.build()), type.id() + " has a body: " + says(dressed.build()));
            ReikoCars.LOGGER.info("{}: {} parts to drive, {} with a body, class {}", type.id(), done.build().size(), dressed.build().size(), new BuildStats(frame, dressed.build()).letter());
        }
        helper.succeed();
    }

    /** One frame of each sort: what goes on one goes on the rest like it. (All of them would take ten seconds.) */
    private static final List<CarType> SORTS = List.of(CarType.MIDSIZE_FRAME, CarType.PICKUP_FRAME, CarType.VAN_FRAME, CarType.TRIKE_FRAME, CarType.HOT_ROD_FRAME, CarType.DAY_CAB_FRAME,
            CarType.SCHOOL_BUS_FRAME, CarType.SUPERBIKE_FRAME, CarType.QUAD_FRAME, CarType.KART_FRAME, CarType.BEACH_BUGGY_FRAME, CarType.SLED_FRAME, CarType.UTILITY_TRACTOR_FRAME, CarType.COMBINE_FRAME);

    /** Every part there is, tried on every sort of frame it might go on: a car that drove still does, and could be built. */
    @GameTest(template = EMPTY, timeoutTicks = 2000)
    public static void plansTakeEveryPart(GameTestHelper helper) {
        int tried = 0;
        int refused = 0;
        long most = 0;
        long start = System.nanoTime();
        for (CarType type : SORTS) {
            FrameKind frame = FrameKind.of(type);
            Build build = Examples.of(type);
            for (Planner.Row row : Planner.rows(frame, build)) {
                for (CustomPart part : CustomParts.of(row.kind())) {
                    List<PartSlot> places = part.isHandmade() ? List.of() : Planner.places(frame, build, row, part, true);
                    if (places.isEmpty()) {
                        continue;
                    }
                    long before = System.nanoTime();
                    Planner.Try got = Planner.fit(frame, build, places, part, Grade.STOCK, 0x336699);
                    most = Math.max(most, System.nanoTime() - before);
                    tried++;
                    if (!got.fits()) {
                        refused++;
                        check(helper, got.build().equals(build), "nothing changes");
                        check(helper, !got.no().getString().contains("Take it off first"), "whatever's in the way is no reason: " + type.id() + " with " + part + ": " + got.no().getString());
                        continue;
                    }
                    check(helper, places.stream().allMatch(slot -> got.build().has(slot, part.id())), type.id() + " has its " + part);
                    check(helper, Planner.wants(Planner.frame(type, got.build()), got.build()).isEmpty(), type.id() + " with " + part + " wants " + Planner.wants(Planner.frame(type, got.build()), got.build()));
                }
            }
        }
        ReikoCars.LOGGER.info("Tried {} parts on, {} wouldn't go, {} us each, {} us at most", tried, refused, (System.nanoTime() - start) / 1000 / tried, most / 1000);
        helper.succeed();
    }

    /** What goes with a part comes with it, what doesn't comes off, and it's said. */
    @GameTest(template = EMPTY)
    public static void plansPutTheRestRight(GameTestHelper helper) {
        CarType type = CarType.MIDSIZE_FRAME;
        FrameKind frame = FrameKind.of(type);
        Build build = Examples.of(type);
        // A motor instead of an engine: a battery and a single speed, and nothing left that burns.
        Planner.Try motor = fit(type, build, PartSlot.ENGINE, "engine_electric");
        check(helper, motor.fits() && motor.build().part(PartSlot.FUEL_TANK).isPack() && motor.build().part(PartSlot.TRANSMISSION).isSingleSpeed(), "a battery and one speed: " + says(motor));
        check(helper, !motor.build().has(PartSlot.EXHAUST) && motor.dropped().stream().anyMatch(part -> part.part().equals(build.part(PartSlot.EXHAUST))), "and no exhaust");
        check(helper, new BuildStats(frame, motor.build()).canRun(), "it goes");
        // And back.
        Planner.Try back = fit(type, motor.build(), PartSlot.ENGINE, "engine_v8");
        check(helper, new BuildStats(frame, back.build()).canRun() && back.build().has(PartSlot.IGNITION) && !back.build().part(PartSlot.FUEL_TANK).isPack(), "and it burns again: " + says(back));
        // Too big for the car.
        Planner.Try big = fit(CarType.MICRO_FRAME, Examples.of(CarType.MICRO_FRAME), PartSlot.ENGINE, "engine_v12");
        check(helper, !big.fits() && big.build().equals(Examples.of(CarType.MICRO_FRAME)), "no V12 in that");
        // Four of them at once, or the front ones only.
        Planner.Try rims = fit(type, build, PartSlot.RIM_FL, "rim_wire");
        check(helper, PartSlot.RIMS.stream().allMatch(slot -> rims.build().has(slot, "rim_wire")) && rims.clean(), "four new rims, and the tires stay on");
        Planner.Row front = Planner.rows(frame, build).stream().filter(row -> row.slots().contains(PartSlot.RIM_FL)).findFirst().orElseThrow();
        check(helper, Planner.places(frame, build, front, CustomParts.get("rim_wire"), false).equals(List.of(PartSlot.RIM_FL, PartSlot.RIM_FR)), "the front ones only");
        // On nothing at all, it brings what it stands on.
        Planner.Try tire = fit(type, Build.EMPTY, PartSlot.TIRE_FL, "tire_standard");
        check(helper, tire.fits() && tire.build().has(PartSlot.RIM_RR) && tire.build().has(PartSlot.FRONT_SUSPENSION) && !tire.added().isEmpty(), "tires bring their rims, and what those hang on: " + says(tire));
        // What comes off takes what's on it along.
        Planner.Try without = Planner.without(frame, build, List.of(PartSlot.REAR_BODY));
        check(helper, !without.build().has(PartSlot.TAILLIGHTS) && without.build().has(PartSlot.HOOD), "no trunk, no taillights");
        // A hood that doesn't clear what's under it.
        Planner.Try stacks = fit(CarType.HOT_ROD_FRAME, Examples.of(CarType.HOT_ROD_FRAME), PartSlot.HOOD, "hood_flat");
        check(helper, stacks.fits() && !stacks.dropped().isEmpty() && stacks.build().has(PartSlot.HOOD, "hood_flat"), "a flat hood wants the stacks off: " + says(stacks));
        checkOrder(helper, CarType.HOT_ROD_FRAME, stacks.build());
        helper.succeed();
    }

    /** Headers are there to be picked for whatever engine's planned, and change along with it; and so are dashboards. */
    @GameTest(template = EMPTY)
    public static void plansBendHeaders(GameTestHelper helper) {
        CarType type = CarType.CRUISER_FRAME;
        FrameKind frame = FrameKind.of(type);
        Build build = Planner.without(frame, Examples.of(type), List.of(PartSlot.BOOST, PartSlot.HOOD)).build();
        List<CustomPart> ready = Planner.ready(build, PartKind.HEADERS);
        check(helper, ready.size() == 5 && java.util.stream.Stream.of("Everyday", "Long Tube", "Rumbler").allMatch(name -> ready.stream().anyMatch(part -> Planner.name(build, part).getString().startsWith(name + ": "))),
                "five to pick from: " + ready.stream().map(part -> Planner.name(build, part).getString()).toList());
        for (CustomPart part : ready) {
            Planner.Try on = Planner.fit(frame, build, List.of(PartSlot.HEADERS), part, Grade.STOCK, 0);
            check(helper, on.fits() && part.equals(on.build().part(PartSlot.HEADERS)) && new BuildStats(frame, on.build()).canRun(), part + " goes on: " + says(on));
        }
        Build race = Planner.fit(frame, build, List.of(PartSlot.HEADERS), CustomParts.get(HeaderDesign.PART).with(HeaderPipes.ready(HeaderDesign.Preset.RACE, build.part(PartSlot.ENGINE))), Grade.STOCK, 0).build();
        Planner.Try six = fit(type, race, PartSlot.ENGINE, "engine_i6");
        check(helper, HeaderPipes.of(six.build()) != null && HeaderPipes.of(six.build()).layout() == com.reiko.cars.headers.HeaderLayout.I6
                && HeaderPipes.preset(HeaderPipes.of(six.build()), six.build().part(PartSlot.ENGINE)) == HeaderDesign.Preset.RACE, "the same sort for a six: " + says(six));
        Planner.Try turbo = fit(type, race, PartSlot.BOOST, "turbocore_single");
        check(helper, turbo.fits() && HeaderPipes.of(turbo.build()) != null && HeaderPipes.of(turbo.build()).plan().turbo(), "turbo headers for a turbo: " + says(turbo));
        check(helper, Planner.ready(turbo.build(), PartKind.HEADERS).equals(List.of(turbo.build().part(PartSlot.HEADERS))), "and there are no others for one");
        Planner.Try plain = Planner.without(frame, turbo.build(), List.of(PartSlot.BOOST));
        check(helper, HeaderPipes.of(plain.build()) != null && !HeaderPipes.of(plain.build()).plan().turbo(), "and without it, ordinary ones: " + says(plain));
        check(helper, !Planner.without(frame, race, List.of(PartSlot.HEADERS)).build().has(PartSlot.HEADERS), "off is off");
        Planner.Try motor = fit(type, race, PartSlot.ENGINE, "engine_electric");
        check(helper, motor.fits() && !motor.build().has(PartSlot.HEADERS) && Planner.ready(motor.build(), PartKind.HEADERS).isEmpty(), "none for a motor: " + says(motor));
        // Somebody's own bends are nobody else's to change.
        HeaderDesign own = HeaderPipes.of(race).withPlan(HeaderPipes.of(race).plan().withTube(HeaderPipes.of(race).plan().tube() - 1));
        Planner.Try other = fit(type, race.with(PartSlot.HEADERS, com.reiko.cars.custom.Fitted.tight(CustomParts.get(HeaderDesign.PART).with(own))), PartSlot.ENGINE, "engine_i6");
        check(helper, other.fits() && !other.build().has(PartSlot.HEADERS) && other.dropped().stream().anyMatch(part -> part.part().kind() == PartKind.HEADERS), "they come off: " + says(other));
        List<CustomPart> dashes = Planner.ready(build, PartKind.DASHBOARD);
        check(helper, dashes.size() >= 10, "dashboards: " + dashes);
        for (CustomPart part : dashes) {
            Planner.Try on = Planner.fit(frame, build, List.of(PartSlot.DASHBOARD), part, Grade.STOCK, 0);
            check(helper, on.fits() && part.equals(on.build().part(PartSlot.DASHBOARD)), part + " goes in: " + says(on));
        }
        helper.succeed();
    }

    /** What's in an engine is planned too. */
    @GameTest(template = EMPTY)
    public static void plansBringWhatMakesThemWork(GameTestHelper helper) {
        CarType type = CarType.CRUISER_FRAME;
        FrameKind frame = FrameKind.of(type);
        Build build = Planner.without(frame, Examples.of(type), List.of(PartSlot.BOOST, PartSlot.HOOD)).build();
        double plain = new BuildStats(frame, build).horsepower;
        // A turbo's no use without pipes, nor a supercharger without a belt: they come along.
        Planner.Try turbo = fit(type, build, PartSlot.BOOST, "turbocore_single");
        check(helper, turbo.clean() && turbo.build().has(PartSlot.CHARGE_PIPES) && new BuildStats(frame, turbo.build()).horsepower > plain * 1.1, "a turbo and its pipes: " + says(turbo));
        for (CustomPart part : CustomParts.of(PartKind.BOOST).stream().filter(CustomPart::isBlowerCase).toList()) {
            Planner.Try blower = fit(type, build, PartSlot.BOOST, part.id());
            ReikoCars.LOGGER.info("{}: {} hp, from {}", part, new BuildStats(frame, blower.build()).horsepower, plain);
            check(helper, blower.clean() && Blowers.blows(blower.build()), part + " and its belt: " + says(blower));
            check(helper, blower.added().stream().anyMatch(each -> each.part().kind() == PartKind.BLOWER_BELT), "which is said");
            checkOrder(helper, type, blower.build());
            // Something else instead, and they're gone; or nothing.
            Planner.Try other = fit(type, blower.build(), PartSlot.BOOST, "turbo_single");
            check(helper, other.fits() && Blowers.DRIVE.stream().noneMatch(other.build()::has) && !other.dropped().isEmpty(), "a turbo wants no belt: " + says(other));
            check(helper, Blowers.DRIVE.stream().noneMatch(Planner.without(frame, blower.build(), List.of(PartSlot.BOOST)).build()::has), "nothing left to turn");
        }
        // Start from the belt, and there's something for it to turn.
        Planner.Try belt = fit(type, build, PartSlot.BLOWER_BELT, "blowerbelt_toothed");
        check(helper, belt.clean() && Blowers.blows(belt.build()) && belt.build().has(PartSlot.BLOWER_BELT, "blowerbelt_toothed"), "a belt brings the rest: " + says(belt));
        Planner.Try pulley = fit(type, fit(type, build, PartSlot.BOOST, "turbo_single").build(), PartSlot.CRANK_PULLEY, "crankpulley_steel");
        check(helper, Blowers.blows(pulley.build()) && pulley.dropped().stream().anyMatch(part -> part.part().is("turbo_single")), "in place of a turbo: " + says(pulley));
        check(helper, !fit(type, fit(type, build, PartSlot.ENGINE, "engine_electric").build(), PartSlot.CRANK_PULLEY, "crankpulley_steel").fits(), "but not on a motor");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void plansGoInsideEngines(GameTestHelper helper) {
        CarType type = CarType.CRUISER_FRAME;
        FrameKind frame = FrameKind.of(type);
        Planner.Try block = fit(type, Examples.of(type), PartSlot.ENGINE, "block_v8");
        check(helper, block.fits() && Engines.isFinished(block.build().get(PartSlot.ENGINE)) && new BuildStats(frame, block.build()).canRun(), "a block with everything in it");
        double before = new BuildStats(frame, block.build()).horsepower;
        Planner.Try pistons = Planner.fitInside(frame, block.build(), PartSlot.ENGINE, PartSlot.PISTONS, CustomParts.get("pistons_high"), Grade.RACE);
        Fitted in = pistons.build().get(PartSlot.ENGINE).inside().get(PartSlot.PISTONS);
        check(helper, pistons.clean() && in.part().is("pistons_high") && in.grade() == Grade.RACE && Engines.isFinished(pistons.build().get(PartSlot.ENGINE)), "other pistons, and all else as it was");
        check(helper, new BuildStats(frame, pistons.build()).horsepower > before, "and more power");
        check(helper, !Planner.fitInside(frame, block.build(), PartSlot.ENGINE, PartSlot.PISTONS, CustomParts.get("pistons_diesel"), Grade.STOCK).fits(), "no diesel's pistons in that");
        // Another block keeps what fits.
        Planner.Try other = fit(type, pistons.build(), PartSlot.ENGINE, "block_i6");
        check(helper, other.build().get(PartSlot.ENGINE).inside().has(PartSlot.PISTONS, "pistons_high"), "the pistons move over: " + says(other.build().get(PartSlot.ENGINE).inside()));
        Planner.Try open = Planner.withoutInside(pistons.build(), PartSlot.ENGINE, PartSlot.CRANKSHAFT);
        check(helper, !open.build().get(PartSlot.ENGINE).inside().has(PartSlot.PISTONS) && !new BuildStats(frame, open.build()).canRun(), "no crankshaft, no pistons");
        check(helper, new BuildStats(frame, Planner.finish(frame, open.build()).build()).canRun(), "finished again");
        helper.succeed();
    }

    /** One more axle comes with its wheels and brakes, like the ones at the back, and makes the car longer if there's no room for it as it is. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void plansGrowAxles(GameTestHelper helper) {
        for (CarType type : List.of(CarType.PICKUP_FRAME, CarType.MIDSIZE_FRAME, CarType.VAN_FRAME, CarType.LONG_NOSE_FRAME, CarType.SCHOOL_BUS_FRAME)) {
            Build build = Examples.of(type);
            FrameKind plain = Planner.frame(type, build);
            check(helper, !Planner.isThere(plain, build, PartSlot.RIM_3L) && Planner.isThere(plain, build, PartSlot.EXTRA_AXLE_1) && !Planner.isThere(plain, build, PartSlot.EXTRA_AXLE_2), type.id() + " takes one at a time");
            Planner.Try one = fit(type, build, PartSlot.EXTRA_AXLE_1, "xaxle_drive");
            check(helper, one.fits(), type.id() + " takes another axle: " + says(one));
            FrameKind frame = Planner.frame(type, one.build());
            check(helper, new BuildStats(FrameKind.of(type), one.build()).canRun() && Planner.wants(frame, one.build()).isEmpty(), type.id() + " runs with it: " + Planner.wants(frame, one.build()));
            for (PartSlot[] same : new PartSlot[][] {{PartSlot.RIM_3L, PartSlot.RIM_RL}, {PartSlot.RIM_3R, PartSlot.RIM_RR}, {PartSlot.TIRE_3L, PartSlot.TIRE_RL}, {PartSlot.TIRE_3R, PartSlot.TIRE_RR},
                    {PartSlot.BRAKES_3L, PartSlot.BRAKES_RL}, {PartSlot.BRAKES_3R, PartSlot.BRAKES_RR}}) {
                check(helper, one.build().has(same[0]) && one.build().part(same[0]).equals(one.build().part(same[1])), type.id() + "'s " + same[0] + " is like its " + same[1] + ": " + says(one));
            }
            check(helper, frame.stretch() == 0 == plain.has(PartSlot.EXTRA_AXLE_1) && frame.stretch() % Metalwork.SECTION == 0, type.id() + " is " + frame.stretch() + " longer");
            check(helper, frame.stretch() == 0 || Planner.longer(frame, one.build(), -1) == null, type.id() + " can't be any shorter than that");
            checkOrder(helper, type, one.build());
            // All of its rims at once, or that axle's.
            Planner.Try rims = fit(type, one.build(), PartSlot.RIM_3L, "rim_steel");
            check(helper, !frame.takes(PartSlot.RIM_3L, CustomParts.get("rim_steel")) || rims.fits() && rims.build().has(PartSlot.RIM_3R, "rim_steel") && rims.build().has(PartSlot.RIM_FL, "rim_steel"), type.id() + "'s six rims: " + says(rims));
            Planner.Row third = Planner.row(frame, one.build(), PartSlot.RIM_3R);
            check(helper, third.slots().equals(List.of(PartSlot.RIM_3L, PartSlot.RIM_3R)) && third.name(frame).getString().contains("3"), "a row of its own: " + third.name(frame).getString());
            Planner.Try two = fit(type, one.build(), PartSlot.EXTRA_AXLE_2, "xaxle_tag");
            ReikoCars.LOGGER.info("{}: {} longer for one axle, {} for two{}", type.id(), frame.stretch(), Planner.frame(type, two.build()).stretch(), two.fits() ? "" : " (" + two.no().getString() + ")");
            check(helper, two.fits() ? two.build().has(PartSlot.TIRE_4R) && new BuildStats(FrameKind.of(type), two.build()).canRun() : two.build().equals(one.build()), type.id() + " with two: " + says(two));
            Planner.Try off = Planner.without(frame, one.build(), List.of(PartSlot.EXTRA_AXLE_1));
            check(helper, off.build().slots().stream().noneMatch(PartSlot::isExtra) && off.dropped().size() == 6 && new BuildStats(FrameKind.of(type), off.build()).canRun(), type.id() + " loses all that was on it: " + says(off));
        }
        for (CarType type : List.of(CarType.SUPERBIKE_FRAME, CarType.TRIKE_FRAME, CarType.QUAD_FRAME, CarType.UTILITY_TRACTOR_FRAME)) {
            check(helper, Planner.row(FrameKind.of(type), Examples.of(type), PartSlot.EXTRA_AXLE_1) == null, "not on a " + type.id());
        }
        helper.succeed();
    }
}
