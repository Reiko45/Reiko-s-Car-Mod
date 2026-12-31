package com.reiko.cars.custom;

import com.reiko.cars.blower.BlowerText;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.cooling.CoolingText;
import com.reiko.cars.gears.Cases;
import com.reiko.cars.fuel.FuelText;
import com.reiko.cars.nitrous.NitrousText;
import com.reiko.cars.gears.GearTrain;
import com.reiko.cars.gears.Teeth;
import com.reiko.cars.springs.Pick;
import com.reiko.cars.springs.SpringDesign;
import com.reiko.cars.tune.EngineTune;
import com.reiko.cars.tune.Harness;
import com.reiko.cars.turbo.Sizes;
import com.reiko.cars.turbo.TurboText;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** A part's numbers in words, for its tooltip, the Parts Bench and the panel you get looking at a car with a part in your hand. */
public final class PartText {
    private PartText() {
    }

    /**
     * About an engine built on a stand (or a gearbox, a driveline or an axle), or its bare block: what it makes, or what it still needs; and what's in it, if {@code all} of
     * it's wanted.
     */
    public static List<Component> engine(Fitted engine, boolean all) {
        List<Component> out = new ArrayList<>();
        List<BuildStats.Problem> left = Engines.problems(engine);
        if (left.isEmpty() && engine.part().isCase()) {
            geared(engine).forEach(line -> out.add(line.copy().withStyle(ChatFormatting.DARK_AQUA)));
        } else if (left.isEmpty()) {
            power(new EnginePower(engine, Build.EMPTY)).forEach(line -> out.add(line.copy().withStyle(ChatFormatting.DARK_AQUA)));
        } else {
            CustomPart block = engine.part();
            if (block.isBlock() && !Engines.isMotor(block)) {
                out.add(Component.translatable("part_stat.reikocars.block", String.format(Locale.ROOT, "%.1f", block.stat("litres")),
                        (int) block.stat("cylinders")).withStyle(ChatFormatting.DARK_AQUA));
                if (block.design() instanceof com.reiko.cars.casting.BlockDesign cast) {
                    out.add(Component.translatable("part_stat.reikocars.bore_and_stroke", cast.bore(), cast.stroke(), cast.walls().displayName()).withStyle(ChatFormatting.DARK_AQUA));
                }
            }
            stats(block, engine.grade(), engine.rust(), engine.craft().level()).forEach(line -> out.add(line.copy().withStyle(ChatFormatting.DARK_AQUA)));
        }
        if (engine.inside().isEmpty()) {
            return out;
        }
        if (!left.isEmpty()) {
            MutableComponent names = Component.empty();
            for (int i = 0; i < Math.min(3, left.size()); i++) {
                names.append(i == 0 ? "" : ", ").append(Engines.slotName(engine.part(), left.get(i).slot()));
            }
            out.add(Component.translatable(left.size() > 3 ? "custom.reikocars.engine_needs_more" : "custom.reikocars.engine_needs", names, left.size() - 3)
                    .withStyle(ChatFormatting.GOLD));
        }
        if (all) {
            for (PartSlot slot : Engines.slots(engine.part())) {
                Fitted in = engine.inside().get(slot);
                if (in != null) {
                    out.add(Component.literal(" ").append(CustomPartItem.stack(in).getHoverName()).withStyle(ChatFormatting.GRAY));
                }
            }
        } else {
            out.add(Component.translatable("custom.reikocars.engine_shift").withStyle(ChatFormatting.DARK_GRAY));
        }
        return out;
    }

    /** What a gearbox, a driveline, an axle, a turbo or a supercharger that's finished does, and what it's good for. */
    public static List<Component> geared(Fitted built) {
        if (built.part().isTurboCore()) {
            return TurboText.built(built);
        }
        if (built.part().isBlowerCase()) {
            return BlowerText.built(built);
        }
        if (built.part().isFuelCase()) {
            return FuelText.built(built);
        }
        if (built.part().isNitrousCase()) {
            return NitrousText.built(built);
        }
        if (built.part().isCoolingCase()) {
            return CoolingText.built(built);
        }
        List<Component> out = new ArrayList<>();
        GearTrain train = new GearTrain(Build.EMPTY.with(PartSlot.of(built.part().kind()).getFirst(), built));
        if (train.hasBox()) {
            line(out, built.part().stat("sequential") > 0 ? "sequential" : "speeds", (int) built.part().stat("speeds"));
            MutableComponent ratios = Component.empty();
            for (double ratio : train.ratios()) {
                ratios.append(ratios.getSiblings().isEmpty() ? "" : ", ").append(ratio <= 0.0 ? "-" : Teeth.text(ratio));
            }
            line(out, "ratios", ratios);
            line(out, "clutch_holds", Math.round(train.clutch));
        }
        if (train.hasAxle()) {
            line(out, "final_drive", Teeth.text(train.drive));
        }
        // (Its clutch is what holds a gearbox back if it's less than the rest of it.)
        double good = train.goodFor();
        if (good < 1.0E5) {
            line(out, "good_for", Math.round(good));
        }
        if (built.stat("traction") > 0) {
            line(out, "traction", Math.round(built.stat("traction") * 100));
        }
        if (built.stat("slip") > 0) {
            line(out, "slip." + (int) built.stat("slip"), Component.keybind("key.reikocars.lock_diffs"));
        }
        if (built.stat("low") > 0) {
            line(out, "low", String.format(Locale.ROOT, "%.1f", built.stat("low")), Component.keybind("key.reikocars.low_range"));
        }
        double mass = built.part().mass();
        for (Fitted in : built.inside().fitted()) {
            mass += in.part().mass();
        }
        line(out, "mass", Math.round(mass));
        return out;
    }

    /** What's been done to a gear in the hand, or how worn a clutch is: {@code setting} is what's kept of that. */
    public static List<Component> cut(CustomPart part, int setting) {
        if (Teeth.isGear(part)) {
            return List.of((setting == 0 ? Component.translatable("item.reikocars.part.uncut")
                    : Component.translatable("item.reikocars.part.cut", Teeth.stamp(part, setting), Teeth.text(Teeth.ratio(part, setting)))).withStyle(ChatFormatting.GRAY));
        }
        return setting <= 0 || part.stat("lasts") <= 0.0F && part.kind() != PartKind.SYNCHROS ? List.of()
                : List.of(Component.translatable("item.reikocars.part.worn", setting).withStyle(setting >= 75 ? ChatFormatting.RED : ChatFormatting.GRAY));
    }

    /** What's in an engine computer: which engine it's set up for, how far it's been wired, and what the last one died of. */
    public static List<Component> tuned(EngineTune tune, CustomPart computer) {
        List<Component> out = new ArrayList<>();
        out.add((tune.engine().isEmpty() ? Component.translatable("item.reikocars.part.no_map")
                : Component.translatable("item.reikocars.part.map_for", Engines.familyName(tune.engine()))).withStyle(ChatFormatting.GRAY));
        long wired = tune.wires().stream().filter(pin -> pin != Harness.LOOSE).count();
        if (computer.stat("plugs") <= 0.0F) {
            out.add(Component.translatable("item.reikocars.part.wires", wired, Harness.PINS).withStyle(ChatFormatting.GRAY));
        }
        if (!tune.failures().isEmpty()) {
            out.add(Component.translatable("item.reikocars.part.saw_go", tune.failures().size()).withStyle(ChatFormatting.GOLD));
        }
        return out;
    }

    /** What's in a gearbox, a driveline or an axle, or goes in one: see {@code com.reiko.cars.gears}. And what a computer can do. */
    private static void train(List<Component> out, CustomPart part, float good) {
        if (part.isFarm()) {
            return; // (a grain tank holds something else)
        }
        if (part.stat("holds") > 0) {
            line(out, part.isCase() ? "case_holds" : "holds_hp", Math.round(part.stat("holds") * good));
        }
        if (part.stat("bites") > 0 && part.group() == PartKind.Group.GEARS) { // (a pulley has it too, for its belt)
            line(out, "clutch_holds", Math.round(part.stat("bites") * good));
        }
        if (part.stat("clamps") > 1) {
            share(out, "clamps", part.stat("clamps") - 1.0F);
        }
        if (part.stat("grabs") >= 0.5F) {
            line(out, "grabs");
        }
        if (part.stat("lasts") > 1) {
            line(out, "lasts", String.format(Locale.ROOT, "%.1f", part.stat("lasts")).replace(".0", ""));
        }
        if (part.stat("dogs") > 0) {
            line(out, "dogs");
        } else if (part.kind() == PartKind.SYNCHROS && part.stat("quick") > 0) {
            line(out, "quick");
        }
        share(out, "chills", part.stat("chills"));
        if (part.stat("whine") > 0) {
            line(out, "whines");
        }
        if (part.isCase() && part.kind() == PartKind.DRIVETRAIN && part.stat("both") > 0) {
            line(out, "wants_transfer");
        }
        if (part.isComputer()) {
            line(out, part.stat("plugs") > 0 ? "plugs_in" : "wires_up");
            line(out, "trims", (int) part.stat("trims"));
            if (part.stat("boosts") > 0) {
                line(out, "boosts", (int) part.stat("boosts"));
            }
            if (part.stat("overs") > 0) {
                line(out, "overs", (int) part.stat("overs"));
            }
            for (String does : List.of("launches", "hears", "saves")) {
                if (part.stat(does) > 0) {
                    line(out, does);
                }
            }
        }
    }

    /** What an engine makes and what it's good for, a line each. */
    public static List<Component> power(EnginePower engine) {
        List<Component> out = new ArrayList<>();
        double[] torque = engine.mostTorque();
        line(out, "makes", Math.round(engine.horsepower), rpm(engine.peakRpm));
        line(out, "torque", Math.round(torque[0]), rpm(torque[1]));
        line(out, "redline", rpm(engine.redline));
        if (engine.compression > 0.0) {
            line(out, "compression", String.format(Locale.ROOT, "%.1f", engine.compression), Math.round(engine.goodFor));
        }
        if (engine.regen > 0.0 && Math.abs(engine.regen - 1.0) > 0.01) {
            share(out, "regen", (float) engine.regen - 1.0F);
        }
        return out;
    }

    /** Revs a minute, to the nearest hundred: "5,600". */
    public static String rpm(double rpm) {
        return String.format(Locale.ROOT, "%,d", Math.round(rpm / 100.0) * 100);
    }

    /** One line for each thing worth knowing about {@code part}, made to {@code grade}. */
    public static List<Component> stats(CustomPart part, Grade grade) {
        return stats(part, grade, Rust.CLEAN, Workmanship.SOUND);
    }

    /** The same, as {@code rust}y as it is, and made as well as it was. */
    public static List<Component> stats(CustomPart part, Grade grade, int rust, Workmanship level) {
        List<Component> out = new ArrayList<>();
        float good = (part.kind().graded ? grade.quality * level.quality : 1.0F) * Rust.quality(rust);
        if (part.stat("hp") > 0) {
            line(out, "hp", Math.round(part.stat("hp") * good));
            if (part.stat("size") > 0) {
                line(out, "size", (int) part.stat("size"));
            }
            line(out, part.stat("fuel") == 1 ? "diesel" : part.stat("fuel") == 2 ? "electric" : "gasoline");
            if (part.stat("air") > 0) {
                line(out, "air_cooled");
            }
        }
        if (part.stat("rotary") > 0) {
            line(out, "rotary");
        } else if (part.stat("diesel") > 0) {
            line(out, "diesel_only");
        }
        share(out, "power", part.stat("power") * (part.stat("power") > 0 ? good : 1.0F));
        float strong = Math.max(part.stat("strong"), part.stat("seals"));
        boolean motor = part.kind() == PartKind.STATOR || part.kind() == PartKind.ROTOR || part.kind() == PartKind.INVERTER || part.kind() == PartKind.MOTOR_COOLING;
        if (strong > 0 && motor) {
            line(out, "current", Math.round(strong * good * 100.0F));
        } else if (strong > 0) {
            line(out, "strong", Math.round(Math.max(0.0F, strong * good - 1.0F) * EnginePower.PSI));
        }
        if (part.stat("squeeze") != 0) {
            line(out, "squeeze", String.format(Locale.ROOT, "%+.1f", part.stat("squeeze")));
        }
        share(out, "stroke", part.stat("stroke"));
        share(out, "revs", part.stat("revs"));
        if (part.stat("peak") != 0) {
            line(out, part.stat("peak") > 0 ? "peak_up" : "peak_down", Math.round(Math.abs(part.stat("peak")) * 100));
        }
        if (part.stat("lope") > 0) {
            line(out, part.stat("lope") > 0.5F ? "lope_much" : "lope");
        }
        share(out, part.kind() == PartKind.RIM ? "rolls" : "pickup", part.stat("spin"));
        if (part.stat("oils") > 0) {
            share(out, "oils", part.stat("oils") - 1.0F);
        }
        if (part.group() == PartKind.Group.ENGINE && part.kind() != PartKind.ENGINE && part.stat("burn") > 0) {
            share(out, "burn", part.stat("burn") - 1.0F);
        }
        if (part.kind() == PartKind.BOOST) {
            share(out, "heat", part.stat("heat") * 0.5F);
        }
        if (part.kind() == PartKind.RADIATOR && !part.isRadiatorCore()) { // (how much a core cools is up to how big it's cut: see CoolingText)
            line(out, "radiator", Math.round(part.stat("cool") * good));
        } else {
            share(out, "cool", part.stat("cool"));
        }
        if (part.kind() == PartKind.BATTERY || part.kind() == PartKind.ALTERNATOR) {
            line(out, part.kind() == PartKind.BATTERY ? "battery" : "charging", Math.round(part.stat("charge") * good * (part.kind() == PartKind.BATTERY ? 1 : 100)));
        }
        if (part.stat("shots") > 0) {
            line(out, "shots", Math.round(part.stat("shots") / 20.0F));
        }
        if (part.isOwnTank()) {
            line(out, "fuel.any_size");
        }
        if (part.design() instanceof com.reiko.cars.bikeparts.TankDesign tank) {
            line(out, tank.buckets() == 1.0F ? "tank_one" : "tank", com.reiko.cars.bikeparts.BikePartText.quarters(tank.buckets()));
        } else if (part.stat("tank") > 0 && part.group() != PartKind.Group.TRAILER) {
            line(out, part.isPack() ? "pack" : part.stat("tank") == 1.0F ? "tank_one" : "tank", Math.round(part.stat("tank") * (part.isPack() ? 10_000 : 1)));
        }
        if (part.stat("rating") > 0) {
            line(out, part.kind() == PartKind.PUMP ? "feeds" : "takes", Math.round(part.stat("rating") * good));
        }
        if (part.stat("traction") > 0) {
            line(out, "traction", Math.round(part.stat("traction") * good * 100));
        }
        if (part.stat("loss") > 0) {
            share(out, "loss", -part.stat("loss"));
        }
        if (part.stat("brake") > 0) {
            line(out, "brake", Math.round(part.stat("brake") * good * 100));
        }
        if (part.kind() == PartKind.STEERING) {
            line(out, "steering", Math.round(part.stat("turn") * good * 100));
        } else {
            share(out, "turn", part.stat("turn"));
        }
        if (part.kind() == PartKind.TIRE || part.kind() == PartKind.TRACK) {
            line(out, "grip", Math.round(part.stat("grip", 1.0F) * 100));
            share(out, "wet", part.stat("wet"));
            if (part.design() instanceof com.reiko.cars.wheels.WheelDesign) {
                share(out, "wears", part.stat("wears", 1.0F) * level.wear - 1.0F);
            }
        } else {
            share(out, "grip_more", part.stat("grip"));
        }
        share(out, "snow", part.stat("snow"));
        if (part.stat("studs") > 0) {
            line(out, "studs");
        }
        if (part.stat("tough") > 0) {
            line(out, "tough", Math.round(Math.min(1.0F, part.stat("tough") * level.quality) * 100));
        }
        if (part.design() instanceof com.reiko.cars.wheels.WheelDesign) {
            line(out, part.kind() == PartKind.TIRE ? "tire_size" : "rim_size", com.reiko.cars.wheels.Size.of(part).displayName());
        }
        if (part.design() instanceof com.reiko.cars.glass.LampDesign lamps) {
            if (!lamps.rear) {
                line(out, "beam_power", Math.round(lamps.beam() * 100));
            }
            line(out, "lamps", lamps.lamps());
            line(out, "lights_up", lamps.startup.displayName());
        }
        if (part.design() instanceof com.reiko.cars.brakes.BrakeDesign brake) {
            line(out, "disc", brake.across(), brake.vents().displayName());
            line(out, "fades_from", Math.round(brake.fadesFrom()));
            line(out, "warps_at", Math.round(brake.limit()));
            share(out, "pads_wear", brake.wears() * level.wear - 1.0F);
        }
        if (part.design() instanceof com.reiko.cars.dashboard.DashDesign dash) {
            dash.says().forEach(says -> line(out, says.key(), says.with()));
        }
        if (part.design() instanceof com.reiko.cars.bodykit.KitDesign kit) {
            if (kit.what == com.reiko.cars.bodykit.KitDesign.What.GRILLE) {
                line(out, "kit_open", Math.round(kit.sums().open * 100));
            }
            if (kit.count(com.reiko.cars.bodykit.KitThing.Kind.BALL) > 0) {
                line(out, "kit_ball");
            }
            if (kit.sums().stalled) {
                line(out, "kit_stalled");
            }
        }
        if (part.design() instanceof com.reiko.cars.bikeparts.BarsDesign bars) {
            line(out, "bars_size", bars.wide(), bars.high());
            line(out, "bars_sits." + bars.sits());
        }
        if (part.design() instanceof com.reiko.cars.bikeparts.FairingDesign fairing && fairing.screen().isThere()) {
            line(out, "fairing_screen", com.reiko.cars.bikeparts.FairingDesign.SCREEN.says(fairing.get(com.reiko.cars.bikeparts.FairingDesign.SCREEN)),
                    com.reiko.cars.bikeparts.FairingDesign.TALL.says(fairing.get(com.reiko.cars.bikeparts.FairingDesign.TALL)));
        }
        if (part.design() instanceof com.reiko.cars.bikeparts.SaddleDesign saddle) {
            line(out, "saddle_made_of", com.reiko.cars.bikeparts.SaddleDesign.FABRIC.says(saddle.get(com.reiko.cars.bikeparts.SaddleDesign.FABRIC)), saddle.foam().displayName());
            line(out, "saddle_sits." + com.reiko.cars.bikeparts.BikePartText.comfort(saddle));
        }
        if (part.design() instanceof com.reiko.cars.headers.HeaderDesign headers) {
            com.reiko.cars.headers.HeaderRoute route = headers.route();
            line(out, "header_pipes", com.reiko.cars.headers.HeaderText.tube(headers.plan()), com.reiko.cars.headers.HeaderText.inches(route.length()));
            line(out, headers.even() > 0.97F ? "header_equal" : "header_spread", com.reiko.cars.headers.HeaderText.inches(route.spread()));
            line(out, headers.plan().pairs() ? "header_pairs" : "header_all");
            if (headers.finish() != com.reiko.cars.headers.HeaderDesign.Finish.BARE) {
                line(out, headers.finish() == com.reiko.cars.headers.HeaderDesign.Finish.WRAP ? "header_wrap" : "header_ceramic");
            }
        }
        if (part.design() instanceof com.reiko.cars.mufflers.MufflerDesign muffler) {
            line(out, "muffler_size", com.reiko.cars.mufflers.MufflerText.across(muffler), com.reiko.cars.mufflers.MufflerText.inches(muffler.length() / 2.0), com.reiko.cars.mufflers.MufflerText.inches(muffler.inches()));
            line(out, "muffler_rooms." + muffler.rooms().size(), muffler.rooms().stream().map(room -> Component.translatable("mufflers.reikocars.room." + room.kind().name().toLowerCase(Locale.ROOT)))
                    .reduce((a, b) -> Component.translatable("mufflers.reikocars.and", a, b)).orElseThrow());
            if (muffler.isPacked()) {
                line(out, "muffler_packing", muffler.packing().displayName());
            }
        }
        if (part.design() instanceof com.reiko.cars.grips.GripDesign grip) {
            line(out, grip.isWheel() ? "grip_wheel" : "grip_knob", grip.isWheel() ? com.reiko.cars.grips.GripForm.centimeters(grip.get(com.reiko.cars.grips.Choice.SIZE)) : grip.knobGrams(),
                    grip.stuff().displayName());
            for (int which = com.reiko.cars.grips.Choice.FIRST; which <= com.reiko.cars.grips.Choice.SECOND; which++) {
                int over = which;
                if (java.util.stream.IntStream.range(0, grip.zones()).anyMatch(zone -> grip.zone(zone) == over)) {
                    line(out, "grip_wrapped", grip.covering(which).displayName(), grip.coverColor(which).displayName());
                }
            }
            if (grip.sewn() > 0.0F) {
                line(out, "grip_sewn", com.reiko.cars.grips.Choice.STITCH.says(grip.stitch()), grip.thread().displayName());
            }
            share(out, "grip_carries", -part.stat("heft"));
        }
        if (part.design() instanceof com.reiko.cars.seats.SeatDesign seats) {
            line(out, "seat_made_of", seats.tube().displayName(), seats.foam().displayName());
            line(out, "seat_holds", Math.round(seats.hold() * 100.0F));
            line(out, "seat_soft", Math.round(seats.comfort() * 100.0F));
        }
        if (part.design() instanceof com.reiko.cars.cage.CageDesign cage) {
            com.reiko.cars.cage.CageTest test = cage.test();
            line(out, "cage_made_of", cage.metal().displayName(), Component.translatable("cage.reikocars.mm", com.reiko.cars.cage.CageDesign.SIZES[cage.get(com.reiko.cars.cage.Pick.SIZE)]));
            line(out, "cage_guards", percent(test, com.reiko.cars.cage.CageTest.Hit.FRONT), percent(test, com.reiko.cars.cage.CageTest.Hit.SIDE));
            line(out, "cage_guards_more", percent(test, com.reiko.cars.cage.CageTest.Hit.REAR), percent(test, com.reiko.cars.cage.CageTest.Hit.ROOF));
            line(out, "cage_cabin", cage.room().displayName());
        }
        if (part.design() instanceof com.reiko.cars.speaker.BoxDesign box) {
            line(out, "box_size", box.across(), box.high(), box.back());
            line(out, "box_speakers", box.cones(), com.reiko.cars.speaker.BoxChoice.SIZE.says(box.get(com.reiko.cars.speaker.BoxChoice.SIZE)), box.model().displayName());
            line(out, "box_kind." + box.kind(), Math.round(box.tuning().tuned));
            line(out, "box_sounds", Component.translatable("speaker.reikocars.sounds." + box.tuning().sounds()));
        }
        if (part.kind() == PartKind.BRAKE_BALANCE) {
            line(out, "balance", (int) part.stat("up"));
            line(out, part.stat("knob") > 0 ? "balance_knob" : "balance_valve", Component.keybind("key.reikocars.brakes"));
            if (part.stat("antilock") > 0) {
                line(out, "antilock");
            }
        }
        share(out, "rough", part.stat("rough") * (part.kind() == PartKind.TIRE || part.kind() == PartKind.RIM ? 4 : 1));
        offRoad(out, part);
        if (part.stat("lift") != 0) {
            out.add(Component.translatable(part.stat("lift") > 0 ? part.isToyOnly() ? "part_stat.reikocars.lift_toy" : part.isBike() ? "part_stat.reikocars.lift_bike" : "part_stat.reikocars.lift" : "part_stat.reikocars.lowers"));
        }
        if (part.stat("long") > 0 && !part.isHandmade()) {
            line(out, "long");
        }
        if (part.stat("ratio") != 0) {
            line(out, part.stat("ratio") > 0 ? "ratio_tall" : "ratio_short");
        }
        if (part.stat("solo") > 0) {
            line(out, "solo");
        }
        if (part.stat("speeds") > 0) {
            line(out, part.stat("sequential") > 0 ? "sequential" : "speeds", (int) part.stat("speeds"));
        }
        if ((part.kind() == PartKind.SHIFTER || part.kind() == PartKind.STEERING_WHEEL) && part.stat("quick") > 0) {
            line(out, part.kind() == PartKind.SHIFTER ? "quick" : "grip_paddles");
        }
        if (part.stat("lamp") > 0) {
            line(out, "lamp");
        }
        if (part.stat("reach") > 0) {
            line(out, part.stat("hops") > 0 ? "hops" : "moves");
        }
        if (part.stat("wide") > 0) {
            line(out, "wide");
        }
        if (part.stat("flames") > 0) {
            line(out, "flames");
        }
        if (part.stat("swing") > 0) {
            line(out, "swing." + (int) part.stat("swing"));
            line(out, "opens_door", Component.keybind("key.reikocars.door"));
        }
        if (part.stat("folds") > 0 || part.stat("flips") > 0 || part.stat("slides") > 0) {
            line(out, part.stat("slides") > 0 ? "slides" : part.stat("flips") > 0 ? "flips" : "folds", Component.keybind("key.reikocars.top"));
        }
        if (part.stat("pops") > 0 || part.stat("shutters") > 0) {
            line(out, "pops", Component.keybind("key.reikocars.pop_ups"));
        }
        if (part.stat("active") > 0) {
            line(out, "active", Component.keybind("key.reikocars.wing"));
        }
        electric(out, part, good);
        share(out, "down", part.stat("press"));
        share(out, "drag", part.stat("drag"));
        share(out, "armor", part.stat("armor"));
        share(out, "carry", part.stat("carry"));
        if (part.group() == PartKind.Group.TRAILER) {
            trailer(out, part, good);
        } else if (part.group() == PartKind.Group.ADDONS) {
            addOn(out, part, good);
        } else if (part.group() == PartKind.Group.EMERGENCY) {
            addOn(out, part, good);
            duty(out, part);
        } else if (part.stat("rows") != 0) {
            line(out, part.stat("rows") > 0 ? "rows" : "rows_less", Math.abs((int) part.stat("rows")) * 9);
        }
        if (part.group() == PartKind.Group.CAMPER) {
            lived(out, part);
        } else if (part.stat("box") > 0) {
            line(out, "box");
        }
        if (part.group() == PartKind.Group.EXPEDITION) {
            trip(out, part);
        }
        if (part.stat("service") > 0) {
            service(out, part);
        }
        if (part.stat("bunk") > 0) {
            line(out, part.stat("bunk") > 1 ? "bunks" : "bunk", (int) part.stat("bunk"));
        }
        if (part.stat("warns") > 0 || part.stat("beacons") > 0) {
            line(out, part.stat("warns") > 0 ? "warns" : "beacons");
        }
        if (part.stat("horn") > 0) {
            line(out, "horn", Component.keybind("key.reikocars.horn"));
        }
        wild(out, part, good);
        farm(out, part);
        sound(out, part);
        wired(out, part);
        assists(out, part);
        weather(out, part);
        train(out, part, good);
        TurboText.stats(out, part, good);
        BlowerText.stats(out, part, good);
        FuelText.stats(out, part, good);
        NitrousText.stats(out, part);
        CoolingText.stats(out, part, good);
        setup(out, part, good);
        axles(out, part);
        if (part.kind() == PartKind.SHOCKS && part.stat("up") > 0) {
            line(out, "clicks", (int) (part.stat("up") + part.stat("down")));
            line(out, "spanner");
        } else if (com.reiko.cars.springs.Clicks.takes(part)) {
            line(out, "clicks", 2 * com.reiko.cars.springs.Clicks.most(part));
            line(out, "spanner");
        } else if (com.reiko.cars.springs.Tired.canTire(part)) {
            // (its setting's how far it's sagged, and nobody turns that)
        } else if ((part.kind() == PartKind.SWAY_BAR || part.kind() == PartKind.STEERING) && part.stat("up") > 0) {
            line(out, "adjusts_rack");
        } else if (part.stat("up") > 0 && part.kind() != PartKind.EXTRA_AXLE && part.group() != PartKind.Group.GEARS && part.group() != PartKind.Group.BLOWER && part.kind() != PartKind.BRAKE && part.kind() != PartKind.BRAKE_BALANCE && Sizes.of(part) == null && !FuelText.isMeasured(part) && !NitrousText.isMeasured(part) && !CoolingText.isMeasured(part)) {
            line(out, part.isTurboCore() ? "adjusts_boost" : "adjusts");
        }
        if (part.stat("spare") > 0) {
            line(out, "spare", (int) part.stat("spare"));
        }
        if (part.isToy()) {
            line(out, "goes_on", toys(part));
        }
        line(out, "mass", Math.round(part.mass() * (part.kind().graded ? grade.mass : 1.0F)));
        return out;
    }

    /** What an axle past the second does, and steering that turns all of a car's wheels. */
    private static void axles(List<Component> out, CustomPart part) {
        if (part.stat("crab") > 0) {
            line(out, "crab", Component.keybind("key.reikocars.steer_mode"), (int) part.stat("crab"));
        }
        if (part.stat("pivots") > 0) {
            line(out, "pivots");
        }
        if (part.kind() != PartKind.EXTRA_AXLE) {
            return;
        }
        line(out, "axle_goes");
        if (part.stat("drives") > 0) {
            line(out, "axle_drives");
        }
        if (part.stat("steers") > 0) {
            line(out, part.stat("trails") > 0 ? "axle_trails" : "axle_steers", (int) part.stat("steers"));
        } else if (part.stat("lifts") <= 0) {
            line(out, "axle_fixed");
        }
        if (part.stat("lifts") > 0) {
            line(out, "axle_lifts", Component.keybind("key.reikocars.lift_axles"));
        }
    }

    /** "quads and buggies": which off-road toys it goes on. */
    private static Component toys(CustomPart part) {
        List<Component> on = new ArrayList<>();
        for (FrameKind.Toy toy : FrameKind.Toy.values()) {
            if (part.stat("fits") == 0.0F || ((int) part.stat("fits") & 1 << toy.ordinal()) != 0) {
                on.add(Component.translatable("custom.reikocars.toys." + toy.name().toLowerCase(Locale.ROOT)));
            }
        }
        if (on.size() == FrameKind.Toy.values().length) {
            return Component.translatable("custom.reikocars.toys.all");
        }
        Component all = on.getFirst();
        for (int i = 1; i < on.size(); i++) {
            all = Component.translatable(i == on.size() - 1 ? "custom.reikocars.toys.and" : "custom.reikocars.toys.comma", all, on.get(i));
        }
        return all;
    }

    /** What somebody's chosen for a pair of springs or shocks, or a fork. */
    private static void made(List<Component> out, SpringDesign design) {
        switch (design.what) {
            case SPRINGS -> {
                line(out, "spring_wire", Pick.WIRE.says(design.what, design.get(Pick.WIRE)), design.steel().displayName());
                line(out, "spring_shape", Pick.LENGTH.says(design.what, design.get(Pick.LENGTH)), Pick.WIDTH.says(design.what, design.get(Pick.WIDTH)));
            }
            case SHOCKS, COILOVER -> line(out, "shock_make", Pick.MAKE.says(design.what, design.get(Pick.MAKE)), Pick.GAS.says(design.what, design.get(Pick.GAS)));
            case FORK -> {
                line(out, "fork_make", Pick.TUBE.says(design.what, design.get(Pick.TUBE)), Pick.OIL.says(design.what, design.get(Pick.OIL)));
                int longer = design.get(Pick.LONG) - Pick.USUAL_LONG;
                if (longer != 0) {
                    line(out, longer > 0 ? "fork_longer" : "fork_shorter", Pick.longer(longer));
                }
            }
        }
    }

    /** What it does for the way a car leans and steers: see {@code com.reiko.cars.setup}. */
    private static void setup(List<Component> out, CustomPart part, float good) {
        if (part.stat("mounts") > 0) {
            line(out, "mounts");
        }
        if (part.stat("camber") >= 1.0F) {
            line(out, "camber", String.format(Locale.ROOT, "%.1f", part.stat("camber")).replace(".0", ""));
        }
        if (part.design() instanceof SpringDesign design) {
            made(out, design);
        }
        if (part.stat("stiff") > 0) {
            line(out, "stiff", Math.round(part.stat("stiff") * 100));
        }
        if (part.stat("squash") > 0) {
            line(out, "shock_ways", Math.round(part.stat("squash") * good * 100), Math.round(part.stat("rebound") * good * 100));
        } else if (part.stat("damps") > 0) {
            line(out, "damps", Math.round(part.stat("damps") * good * 100));
        }
        if (part.stat("antiroll") > 0) {
            line(out, part.stat("ends") == 1.0F ? "antiroll_front" : part.stat("ends") == 2.0F ? "antiroll_back" : "antiroll", Math.round(part.stat("antiroll") * 100));
        }
        if (part.stat("lock") > 0) {
            line(out, "lock", (int) part.stat("lock"));
        }
        if (part.stat("rears") > 0) {
            line(out, "rears", (int) part.stat("rears"));
        }
    }

    /** What it does about the weather: see {@code com.reiko.cars.climate}. */
    private static void weather(List<Component> out, CustomPart part) {
        if (part.kind() == PartKind.CLIMATE) {
            if (part.stat("fan") > 0) {
                line(out, "blows");
            } else {
                if (part.stat("warm") > 0) {
                    line(out, "warms");
                }
                if (part.stat("cold") > 0) {
                    line(out, part.stat("dry") > 0 ? "cools_dry" : "cools");
                }
            }
            if (part.stat("auto") > 0) {
                line(out, "climate_auto");
            }
            line(out, "climate_key", Component.keybind("key.reikocars.climate"));
        } else if (part.kind() == PartKind.WIPERS) {
            share(out, "wipes", part.stat("sweep", 1.0F) - 1.0F);
            if (part.stat("ice") > 0) {
                line(out, "breaks_ice");
            }
            line(out, "wipers_key", Component.keybind("key.reikocars.wipers"));
        } else if (part.stat("hot") > 0) {
            line(out, "hot_days", Math.round(part.stat("hot") * 100));
        }
    }

    /** What it does in an electric car, or half of one: see {@code com.reiko.cars.electric}. */
    private static void electric(List<Component> out, CustomPart part, float good) {
        if (part.stat("modules") > 0) {
            line(out, "modules", (int) part.stat("modules"));
            if (part.stat("spine") > 0) {
                line(out, part.stat("spine") > 6.0F ? "long_backbone" : "backbone");
            }
        }
        if (part.stat("store") > 0) {
            line(out, "pack", String.format(Locale.ROOT, "%,d", Math.round(part.stat("store") * good * 1000) * 10));
        }
        if (part.stat("push") > 0) {
            line(out, "push", Math.round(part.stat("push") * good));
        }
        if (part.stat("fill") > 0) {
            line(out, "fill", Math.round(part.stat("fill") * (part.kind() == PartKind.CHARGE_PORT ? 1.0F : good)));
        }
        if (part.stat("plug") > 0) {
            line(out, "plug");
        }
        if (part.kind() == PartKind.PACK_MANAGER) {
            line(out, part.stat("alone") > 0 ? "mixes" : "no_mixing");
        }
        share(out, "gives", part.stat("gives"));
        share(out, "charges_faster", part.stat("takes") + part.stat("chill") * good / (float) com.reiko.cars.electric.PowerPack.WARM);
        if (part.stat("ring") > 0) {
            line(out, "ring");
        }
        if (part.stat("assist") > 0) {
            line(out, "assist", Math.round(part.stat("assist") * good));
            line(out, part.stat("belt") > 0 ? "belt" : part.stat("across") > 0 ? "across" : "alone");
        }
        if (part.stat("makes") > 0) {
            line(out, "generates", Math.round(part.stat("makes") * good));
        }
        if (part.stat("solar") > 0) {
            line(out, "solar", String.format(Locale.ROOT, "%.1f", part.stat("solar")));
        }
        if (Math.abs(part.stat("corner")) >= 0.04F) {
            line(out, part.stat("corner") > 0 ? "corner_up" : "corner");
        }
        share(out, "regen", part.stat("regen"));
    }

    /** What it does where there isn't a road: see {@code com.reiko.cars.offroad}. */
    private static void offRoad(List<Component> out, CustomPart part) {
        if (part.stat("powder") > 0) {
            line(out, "powder", Math.round(part.stat("powder") * 100));
        }
        if (part.kind() == PartKind.TIRE && !part.isSki()) {
            line(out, "mud", Math.round(part.stat("mud", 0.45F) * 100));
            line(out, "sand", Math.round(part.stat("sand", 0.5F) * 100));
        }
        if (part.stat("rock") > 0) {
            line(out, "climbs", Math.round(part.stat("rock") * 10));
        }
        if (part.stat("slip") > 0) {
            line(out, "slip." + (int) part.stat("slip"), Component.keybind("key.reikocars.lock_diffs"));
            if (part.stat("both") > 0) {
                line(out, "both");
            }
        }
        if (part.stat("low") > 0) {
            line(out, "low", String.format(Locale.ROOT, "%.1f", part.stat("low")), Component.keybind("key.reikocars.low_range"));
        }
        if (part.stat("travel") > 0) {
            line(out, "travel", Math.round(part.stat("travel") * 100));
        }
        if (part.stat("bolted") > 0) {
            line(out, "bolted");
        }
        if (part.stat("compressor") > 0) {
            line(out, "airs", Component.keybind("key.reikocars.air_down"), Component.keybind("key.reikocars.air_up"));
        }
    }

    /** What you hear of it: an exhaust, a muffler, or something in a sound system. */
    private static void sound(List<Component> out, CustomPart part) {
        if (part.kind() == PartKind.EXHAUST && !part.isBike()) {
            line(out, "loudness", ExhaustNote.decibels(part.stat("loud")));
            if (part.stat("short") > 0) {
                line(out, "no_muffler");
            }
        } else if (part.kind() == PartKind.MUFFLER) {
            if (part.design() instanceof com.reiko.cars.mufflers.MufflerDesign muffler) {
                line(out, "muffler_quiets", Math.round(muffler.quiets(com.reiko.cars.mufflers.MufflerDesign.BEATS, com.reiko.cars.mufflers.MufflerDesign.REDLINE, 0)));
            } else {
                int hush = Math.round((1.0F - part.stat("hush")) * 100);
                line(out, hush > 5 ? "quieter" : "barely", hush);
            }
            if (part.stat("valve") > 0) {
                line(out, "valve");
            }
        }
        if (part.kind() == PartKind.EXHAUST || part.kind() == PartKind.MUFFLER) {
            // (The one thing it's known for.)
            String like = part.stat("whistle") > 0 ? "whistles" : part.stat("chop") > 0.5F ? "chops" : part.stat("rasp") >= 0.5F ? "raspy" : part.stat("deep") >= 0.35F ? "deep" : null;
            if (like != null) {
                line(out, like);
            }
        }
        if (part.stat("roar") >= 0.5F) {
            line(out, "roars");
        }
        if (part.stat("watts") > 0) {
            line(out, part.kind() == PartKind.AMPLIFIER ? "watts_gives" : "watts_takes", String.format(Locale.ROOT, "%,d", (int) part.stat("watts")));
            int louder = Math.round(part.stat("eff"));
            if (louder != 0) {
                line(out, louder > 0 ? "louder" : "quieter_db", Math.abs(louder));
            }
            if (part.stat("main") > 0) {
                line(out, "speakers_too");
            }
            if (part.stat("lit") > 0) {
                line(out, part.isLight() ? "lit" : "lit_own");
            }
        }
    }

    /** What there is to live with, or to sell lunch from. */
    private static void lived(List<Component> out, CustomPart part) {
        if (part.stat("burners") > 0) {
            line(out, part.stat("burners") > 1 ? "burners" : "burner", (int) part.stat("burners"));
            if (part.stat("brews") > 0) {
                line(out, "brews");
            }
            share(out, "cook", (part.stat("cook") > 0 ? part.stat("cook") : 1.0F) - 1.0F);
            if (part.stat("thrift") > 0) {
                share(out, "fire", 1.0F / part.stat("thrift") - 1.0F);
            }
        }
        for (String stat : new String[] {"beds", "sits", "sells", "chairs"}) {
            if (part.stat(stat) > 0) {
                line(out, stat.equals("beds") && part.stat(stat) == 1 ? "bunk" : stat.equals("beds") ? "bunks" : stat, (int) part.stat(stat));
            }
        }
        for (String stat : new String[] {"cosy", "crafts"}) {
            if (part.stat(stat) > 0) {
                line(out, stat);
            }
        }
        if (part.kind() == PartKind.MENU_BOARD) {
            line(out, "writes");
        }
    }

    /** What there is for a long trip: see {@code com.reiko.cars.expedition}. */
    private static void trip(List<Component> out, CustomPart part) {
        if (part.stat("tent") > 0) {
            line(out, part.stat("tent") > 1 ? "bunks" : "bunk", (int) part.stat("tent"));
            if (part.stat("lengthwise") > 0) {
                line(out, "long_roof");
            }
        }
        if (part.kind() == PartKind.SNORKEL) {
            line(out, "breathes", String.format(Locale.ROOT, "%.1f", (FrameKind.of(com.reiko.cars.car.CarType.OFF_ROAD_FRAME).roof + part.stat("breathes")) / 16.0F));
            share(out, "clean", part.stat("clean"));
        }
        if (part.stat("cans") > 0) {
            line(out, part.stat("cans") > 1 ? "cans" : "can", (int) part.stat("cans"));
        }
        if (part.stat("buckets") > 0) {
            line(out, "holds_water", (int) part.stat("buckets"));
        }
        if (part.stat("pumps") > 0) {
            line(out, "fills_itself");
        }
        if (part.stat("shower") > 0) {
            line(out, "shower");
        }
        if (part.stat("drawer") > 0) {
            lived(out, part);
            if (part.stat("tap") > 0) {
                line(out, "tap");
            }
        }
    }

    /** What a truck that's a workshop has on it: see {@code com.reiko.cars.workshop}. */
    private static void service(List<Component> out, CustomPart part) {
        if (part.stat("shop") > 0) {
            line(out, "shop_body");
        } else if (part.kind() != PartKind.GRAPHICS) {
            line(out, "shop_needs");
        }
        if (part.stat("crane") > 0) {
            line(out, part.stat("davit") > 0 ? "shop_lifts_engines" : "shop_lifts", (int) part.stat("crane"));
            line(out, "shop_reaches", String.format(Locale.ROOT, "%.1f", com.reiko.cars.workshop.Boom.of(part).furthest() / 16.0));
        }
        if (part.stat("sorts") > 0) {
            line(out, "shop_sorts");
        }
        if (part.stat("crafts") > 0) {
            line(out, "shop_crafts");
        }
        if (part.stat("blows") > 0) {
            line(out, "shop_air", 1 + (int) part.stat("blows"));
            line(out, "shop_tires");
        }
        if (part.stat("welds") > 0) {
            line(out, "shop_welds");
            line(out, "shop_jumps");
        }
        if (part.stat("handy") > 0) {
            share(out, "shop_sooner", -part.stat("handy"));
        }
        if (part.stat("carries") > 0) {
            line(out, "shop_carries", (int) part.stat("carries"));
        }
        if (part.stat("lube") > 0) {
            line(out, "shop_lubes");
        }
        if (part.stat("glares") > 0) {
            line(out, "shop_glares", (int) part.stat("glares"));
        }
    }

    /** What a fuse box, a switch panel, or something to wire to them does. */
    private static void wired(List<Component> out, CustomPart part) {
        if (part.group() != PartKind.Group.WIRING && part.group() != PartKind.Group.SECURITY) {
            return;
        }
        if (part.stat("circuits") > 0) {
            line(out, "circuits", (int) part.stat("circuits"));
            line(out, part.stat("breakers") > 0 ? "breakers" : "fuses");
        }
        if (part.stat("switches") > 0) {
            line(out, "switches", (int) part.stat("switches"));
        }
        if (part.stat("amps") > 0) {
            line(out, "draws", (int) part.stat("amps"));
        }
        if (part.stat("beam") > 0) {
            line(out, "beam", (int) part.stat("beam"));
        }
        if (part.stat("hides") > 0) {
            line(out, "hides");
        }
        if (part.kind() == PartKind.HORN && !part.is("horn_beeper")) {
            line(out, "scares", Math.round(part.stat("loud") * 4.0F));
        }
        if (part.kind() == PartKind.DOOR_OPENERS) {
            line(out, part.stat("shuts") > 0 ? "opens_shuts" : "opens_only");
        }
        if (part.kind() == PartKind.BACKUP_CAMERA) {
            line(out, "sees_" + (int) part.stat("sees"));
            if (part.stat("beeps") > 0) {
                line(out, "beeps");
            }
        }
        switch (part.kind()) {
            case ALARM -> {
                line(out, "alarm_" + (int) part.stat("alarm"));
                if (part.stat("alarm") >= 2.0F) {
                    line(out, "alarm_tilt");
                    line(out, "alarm_reach", (int) com.reiko.cars.security.CarSecurity.LONG_FOB);
                }
            }
            case IMMOBILIZER -> line(out, "immobilizer_" + (int) part.stat("immobilizer"));
            case REMOTE_START -> line(out, "starts", (int) part.stat("starts"), (int) part.stat("minutes"));
            case DOOR_LOCKS -> line(out, "pins", (int) part.stat("pins"));
            case DASH_SCREEN -> line(out, "screen");
            case DASHCAM -> line(out, "records_" + (int) part.stat("records"));
            default -> {
            }
        }
        if (part.stat("socket") > 0.0F) {
            line(out, "socket");
        }
    }

    /** What helps with the driving, and how much. */
    private static void assists(List<Component> out, CustomPart part) {
        switch (part.kind()) {
            case CRUISE_CONTROL -> {
                line(out, "cruise");
                if (part.stat("eyes") > 0.0F) {
                    line(out, "cruise_eyes", (int) part.stat("eyes"));
                    line(out, "cruise_" + (int) part.stat("cruise"));
                }
            }
            case LANE_CAMERA -> {
                line(out, "lanes_1");
                if (part.stat("lanes") > 1.0F) {
                    line(out, "lanes_2");
                }
            }
            case PARK_ASSIST -> {
                line(out, "parks_1");
                if (part.stat("parks") > 1.0F) {
                    line(out, "parks_2", (int) part.stat("calls"));
                }
            }
            case SUMMON -> {
                line(out, "summons_1", (int) part.stat("calls"));
                if (part.stat("summons") > 1.0F) {
                    line(out, "summons_2", (int) part.stat("calls"));
                }
            }
            default -> {
            }
        }
    }

    /** What a trailer's part does for it. (Sides are as good as the trailer's long: it says what they'd hold on a car trailer, 16 feet of it.) */
    private static void trailer(List<Component> out, CustomPart part, float good) {
        float length = TrailerFrame.of(com.reiko.cars.trailer.TrailerType.TANDEM_TRAILER_FRAME).length();
        if (part.stat("bear") > 0) {
            line(out, part.kind() == PartKind.DECK ? "deck_bears" : "bears", kilos(part.stat("bear") * good * (part.kind() == PartKind.DECK ? Math.sqrt(length) : 1.0)));
        }
        share(out, "smooth", part.stat("smooth"));
        share(out, "steady", part.stat("sway"));
        if (part.stat("reach") > 0) {
            line(out, "hitches", String.format(Locale.ROOT, "%.2f", part.stat("reach")).replaceAll("0+$", ""));
        }
        if (part.stat("stop") > 0) {
            line(out, "stops", Math.min(100, Math.round(part.stat("stop") * good * 100)));
        }
        if (part.stat("rows") > 0) {
            line(out, part.kind() == PartKind.SIDES ? part.stat("logs") > 0 ? "holds_logs" : "holds" : "rows", Math.round(part.stat("rows") * (part.kind() == PartKind.TONGUE ? 1.0F : length)) * 9);
        }
        if (part.stat("tank") > 0) {
            line(out, "holds_buckets", Math.round(part.stat("tank") * length));
        }
        for (String does : List.of("stock", "shut", "cold", "ramp", "spare", "shift")) {
            if (part.stat(does) > 0) {
                line(out, "trailer_" + does);
            }
        }
        if (part.stat("tops_up") > 0) {
            line(out, "tops_up");
        }
    }

    /** What something for a truck does. */
    private static void addOn(List<Component> out, CustomPart part, float good) {
        if (part.stat("haul") > 0) {
            line(out, "pulls", kilos(part.stat("haul") * good * com.reiko.cars.addon.Winch.KILOS));
            line(out, "rope", (int) part.stat("reach"), String.format(Locale.ROOT, "%.1f", part.stat("reel") * 20.0F));
            line(out, part.stat("current") <= 0 ? "by_hand" : part.is("winch_hydraulic") ? "hydraulic" : "on_battery", minutes(part));
        }
        if (part.stat("clear") > 0) {
            line(out, "clears", (int) part.stat("clear"), String.format(Locale.ROOT, "%.1f", part.stat("deep")));
            line(out, part.stat("keep") > 0 ? "keeps_snow" : part.stat("both") > 0 ? "throws_both" : "throws", (int) part.stat("throw"));
        }
        for (String does : List.of("ball", "strap", "hoist", "fifth", "amber")) {
            if (part.stat(does) > 0) {
                line(out, "tows_" + does);
            }
        }
        if (part.stat("beam") > 0) {
            line(out, "beam", (int) part.stat("beam"));
        }
        if (part.kind() == PartKind.LIGHT_BAR) {
            line(out, part.stat("current") <= 0 ? "burns_free" : "on_battery", minutes(part));
        }
    }

    /** What police, firefighters, ambulances and tow trucks have it for: see {@code com.reiko.cars.emergency}. */
    private static void duty(List<Component> out, CustomPart part) {
        if (part.stat("rows") > 0) {
            line(out, "rows", (int) part.stat("rows") * 9);
        }
        if (part.stat("emergency") > 0) {
            if (part.kind() == PartKind.LIGHT_BAR) {
                line(out, "flashes", Component.keybind("key.reikocars.siren"));
            } else {
                line(out, "flashes_too");
            }
        }
        com.reiko.cars.emergency.Siren siren = com.reiko.cars.emergency.Siren.of(part);
        if (siren != null) {
            MutableComponent tunes = Component.empty();
            for (com.reiko.cars.emergency.Siren.Tune tune : siren.tunes) {
                tunes.append(tunes.getSiblings().isEmpty() ? "" : ", ").append(tune.displayName());
            }
            line(out, "siren_plays", tunes);
            line(out, "siren_heard", (int) part.stat("volume") * 16);
        }
        if (part.stat("water") > 0) {
            line(out, "holds_water", (int) part.stat("water"));
        }
        if (part.stat("jet") > 0) {
            line(out, "throws_water", (int) Math.round(com.reiko.cars.fire.Firefighting.reach(part.stat("jet"))));
        }
        if (part.stat("radar") > 0) {
            line(out, "radar", (int) com.reiko.cars.emergency.Radar.SEES);
            if (part.stat("radar") > 1) {
                line(out, "radar_plates");
            }
        }
        if (part.stat("aid") > 0) {
            line(out, "aid." + (int) part.stat("aid"));
        }
        if (part.stat("hauls") > 0) {
            line(out, "hauls", Component.keybind("key.reikocars.hitch"));
        }
        if (part.stat("lifts") > 0) {
            line(out, "lifts_anything");
        }
        if (part.stat("under") > 0) {
            line(out, "goes_under");
        }
        if (part.stat("truck") > 0) {
            line(out, part.stat("bed") > 50 ? "for_long_rigs" : "for_trucks");
        }
    }

    /** What it does on a farm: see {@code com.reiko.cars.farm}. */
    private static void farm(List<Component> out, CustomPart part) {
        if (!part.isFarm()) {
            return;
        }
        if (part.kind() == PartKind.TIRE) {
            line(out, "farm_bite", Math.round(part.stat("bite") * 100));
            if (part.stat("packs") > 1.0F) {
                line(out, "farm_packs");
            }
        }
        share(out, "farm_hubs", part.stat("hubs"));
        for (String does : List.of("arms", "ahead", "header", "tool", "firms", "pins")) {
            if (part.stat(does) > 0) {
                line(out, "farm_" + does + "." + (int) part.stat(does), Component.keybind(does.equals("ahead") || does.equals("header") ? "key.reikocars.farm_front" : "key.reikocars.hitch"));
            }
        }
        if (part.stat("cuts") > 0) {
            line(out, "farm_cuts", (int) part.stat("cuts"), Component.keybind("key.reikocars.farm_deck"));
        }
        if (part.stat("header") > 0) {
            line(out, "farm_wide", (int) part.stat("span"));
        } else if (part.kind() == PartKind.WINGS) {
            line(out, "farm_wings", 5 + (int) part.stat("span"));
        }
        for (String does : List.of("stripes", "mulch", "tips", "chops", "steers", "shaft", "tricky", "drives", "four", "creeps", "stands", "watch")) {
            if (part.stat(does) > 0) {
                line(out, "farm_" + does + (does.equals("shaft") && part.kind() == PartKind.TOOL ? "_needed" : ""), Component.keybind("key.reikocars.farm_guide"));
            }
        }
        int stacks = Math.round(part.stat("holds") + part.stat("sows"));
        if (stacks > 0) {
            line(out, "farm_holds", stacks);
        }
        if (part.stat("thresh") > 0) {
            share(out, "farm_thresh", part.stat("thresh") - 1.0F);
            line(out, "farm_greedy", Math.round(part.stat("greedy") * 5.0F));
        }
        if (part.stat("pours") > 0) {
            line(out, "farm_pours", Math.round(part.stat("pours") * 20.0F / 64.0F), (int) part.stat("out"), Component.keybind("key.reikocars.farm_unload"));
        }
        if (part.stat("draft") > 0) {
            line(out, "farm_draft", Math.round(part.stat("draft")));
        }
    }

    /** What a track, a float, a propeller, a jet or a monstrous tire does. */
    private static void wild(List<Component> out, CustomPart part, float good) {
        if (part.stat("crush") > 0) {
            line(out, part.kind() == PartKind.TIRE ? "crush_big" : "crush", Math.round(part.stat("crush") * 100));
        }
        share(out, "slow", -part.stat("slow"));
        if (part.stat("float") > 0) {
            line(out, "floats", kilos(part.stat("float")));
        }
        if (part.stat("swim") > 0) {
            line(out, "swims", Math.round(part.stat("swim") * 20.0F * 2.23694F));
            line(out, "helm", Math.round(part.stat("helm") * 100));
        }
        if (part.stat("paddles") > 0) {
            line(out, "paddles");
        }
        if (part.stat("thrust") > 0) {
            line(out, "thrust", Math.round(part.stat("thrust") * good * 1000));
            line(out, "fastest", Math.round(part.stat("fastest") * 20.0F * 2.23694F));
            line(out, "spool", String.format(Locale.ROOT, "%.1f", part.stat("spool") / 20.0F));
            line(out, "thirst", String.format(Locale.ROOT, "%.1f", FuelType.GASOLINE.bucketEnergy / (part.stat("thirst") * com.reiko.cars.wild.JetRun.BURNS * 20.0)));
            if (part.stat("after") > 0) {
                line(out, "after");
            }
        }
    }

    /** How long a full battery runs it with the engine off, in minutes. */
    private static String minutes(CustomPart part) {
        double minutes = 0.9 / Math.max(1.0E-3, part.stat("current") * 0.1) / 60.0;
        return minutes < 10.0 ? String.format(Locale.ROOT, "%.1f", minutes) : String.valueOf(Math.round(minutes));
    }

    private static String kilos(double kilos) {
        return String.format(Locale.ROOT, "%,d", Math.round(kilos / 10.0) * 10);
    }

    /** What there is to say about a wheel that's more than its rim: which tire's on it, and how it's balanced. */
    static void wheel(List<Component> out, CustomPart tire, int grams) {
        out.add(Component.translatable("wheels.reikocars.has_tire", tire.displayName()).withStyle(net.minecraft.ChatFormatting.GRAY));
        for (Component line : stats(tire, Grade.STOCK)) {
            out.add(Component.literal(" ").append(line).withStyle(net.minecraft.ChatFormatting.DARK_AQUA));
        }
        boolean good = grams <= com.reiko.cars.wheels.Balance.GOOD;
        out.add(Component.translatable(good ? "wheels.reikocars.balanced" : "wheels.reikocars.unbalanced", grams).withStyle(good ? net.minecraft.ChatFormatting.GREEN : net.minecraft.ChatFormatting.GOLD));
    }

    private static void line(List<Component> out, String name, Object... values) {
        out.add(Component.translatable("part_stat.reikocars." + name, values));
    }

    private static int percent(com.reiko.cars.cage.CageTest test, com.reiko.cars.cage.CageTest.Hit hit) {
        return Math.round(test.guard(hit) * 100.0F);
    }

    /** A share more or less: "+5% power". */
    private static void share(List<Component> out, String name, float share) {
        int percent = Math.round(share * 100);
        if (percent != 0) {
            out.add(Component.translatable("part_stat.reikocars." + name, (percent > 0 ? "+" : "") + percent));
        }
    }
}
