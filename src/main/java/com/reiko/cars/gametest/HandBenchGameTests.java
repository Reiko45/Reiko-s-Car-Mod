package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.YARD;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.car.FuelType;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.BikePack;
import com.reiko.cars.custom.BikeStance;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.electric.hand.CellDesign;
import com.reiko.cars.electric.hand.CellPreset;
import com.reiko.cars.electric.hand.CoilPreset;
import com.reiko.cars.electric.hand.HandBench;
import com.reiko.cars.electric.hand.HandBenchBlock;
import com.reiko.cars.electric.hand.HandBenchMenu;
import com.reiko.cars.electric.hand.HandDesign;
import com.reiko.cars.electric.hand.HandWork;
import com.reiko.cars.electric.hand.RotorDesign;
import com.reiko.cars.electric.hand.StatorDesign;
import com.reiko.cars.network.HandBenchPayload;
import com.reiko.cars.plan.Planner;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.tuning.Livery;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Electric motors wound by hand, batteries rolled, filled and welded, and motorcycles with a pack full of those. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class HandBenchGameTests {
    private static final String EMPTY = "empty";

    private HandBenchGameTests() {
    }

    /** Every design there is to start from. */
    private static List<HandDesign> presets() {
        List<HandDesign> out = new ArrayList<>();
        for (CoilPreset preset : CoilPreset.values()) {
            out.add(preset.design);
        }
        for (CellPreset preset : CellPreset.values()) {
            out.add(preset.design);
        }
        return out;
    }

    /** What somebody practiced does for {@code design}, with a hand that's {@code off} from where it should be. */
    private static byte[] make(HandDesign design, float off) {
        HandWork work = design.work();
        ByteArrayOutputStream trace = new ByteArrayOutputStream();
        while (!work.isOver() && trace.size() < HandWork.LONGEST) {
            int input = work.practiced();
            if (off != 0.0F && input != HandWork.NEXT) {
                input = HandWork.input((input & HandWork.DOWN) != 0, (input & 127) / (float) HandWork.HIGH + off);
            }
            work.step(input);
            trace.write(input);
        }
        return trace.toByteArray();
    }

    /** Taking care pays, the server says the same as whoever's at it was told, and doing just anything doesn't come to much. */
    @GameTest(template = EMPTY)
    public static void windingAndRollingTakeCare(GameTestHelper helper) {
        for (HandDesign design : presets()) {
            String name = design.displayName().getString();
            byte[] careful = make(design, 0.0F);
            HandWork work = HandWork.of(design, careful);
            ReikoCars.LOGGER.info("[hand] {}: {} in {} steps, {}; rough {} {}", name, work.score(), careful.length, work.verdict(), HandWork.of(design, make(design, 0.2F)).score(), HandWork.of(design, make(design, -0.2F)).score());
            check(helper, work.score() >= 90 && work.isOver() && work.verdict().equals("good") && careful.length < 1500, name + " with care: " + work.score() + " in " + careful.length + ", " + work.verdict());
            check(helper, HandWork.of(design, careful).score() == work.score(), "the same again");
            byte[] nonsense = new byte[HandWork.LONGEST * 2];
            for (int i = 0; i < nonsense.length; i++) {
                nonsense[i] = (byte) (i * 7919 >> 3);
            }
            check(helper, HandWork.of(design, nonsense).score() < 60, "just anything's no good for " + name + ": " + HandWork.of(design, nonsense).score());
            check(helper, HandWork.of(design, new byte[0]).score() <= 30, "and nothing at all is worse: " + HandWork.of(design, new byte[0]).score());
        }
        check(helper, CellDesign.PLAIN.isSound(), "sound");
        helper.succeed();
    }

    /** So many designs of every sort, picked out of a hat. */
    private static List<HandDesign> any(int many) {
        RandomSource random = RandomSource.create(6L);
        List<HandDesign> out = new ArrayList<>(presets());
        for (int i = 0; i < many; i++) {
            out.add(new StatorDesign(random.nextInt(5), 3 + random.nextInt(58), 5 + random.nextInt(56), StatorDesign.Wire.values()[random.nextInt(2)], StatorDesign.Metal.values()[random.nextInt(3)], random.nextBoolean()));
            out.add(new RotorDesign(RotorDesign.Magnets.values()[random.nextInt(4)], random.nextInt(6), 3 + random.nextInt(12), 3 + random.nextInt(18), RotorDesign.Sleeve.values()[random.nextInt(3)]));
            out.add(new CellDesign(CellDesign.Plus.values()[random.nextInt(4)], CellDesign.Minus.values()[random.nextInt(3)], CellDesign.Form.values()[random.nextInt(3)], 14 + random.nextInt(37), 4 + random.nextInt(17),
                    random.nextInt(41), 1 + random.nextInt(10)));
        }
        return out;
    }

    /** Each has a code of its own that says all of it; and one that's made up, or for another bench, is nothing. */
    @GameTest(template = EMPTY)
    public static void coilsAndCellsKeepTheirShape(GameTestHelper helper) {
        for (HandDesign design : any(400)) {
            check(helper, design.equals(HandDesign.of(design.code())) && design.code().length() <= 24, "the same back: " + design.code());
            check(helper, design.equals(HandDesign.shared(design.bench(), design.share())), "and from somebody else: " + design.share());
            check(helper, HandDesign.shared(design.bench() == HandBench.CELL ? HandBench.WINDING : HandBench.CELL, design.share()) == null, "but not at the other bench");
            if (design.isSound()) {
                ItemStack stack = CustomPartItem.fresh(design.made());
                check(helper, design.equals(CustomPartItem.of(stack).design()) && design.part().equals(CustomPartItem.of(stack).id()), "it's what's in the item: " + stack);
                check(helper, !design.materials().isEmpty() && design.materials().stream().allMatch(each -> each.count() >= 1 && each.count() <= 64 && each.getItems().length > 0), "and it's made of something: " + design.materials());
            }
        }
        for (String wrong : List.of("", "q", "qs", "qsAAAA", "qr////////", "xcAAAAAAAAAAAAAAAAAAAA", "qxAgwU", "zz", "qs!!!!!!", "xc" + "A".repeat(40))) {
            check(helper, HandDesign.of(wrong) == null, "nobody drew that: " + wrong);
        }
        check(helper, HandDesign.shared(HandBench.WINDING, "RKQ1-nonsense") == null && HandDesign.shared(HandBench.CELL, "") == null, "nor that");
        helper.succeed();
    }

    /** The plain ones are what's sold; every way to better something costs something else; and nothing's out of all bounds. */
    @GameTest(template = EMPTY)
    public static void coilsAndCellsAreWorthMaking(GameTestHelper helper) {
        CustomPart shop = CustomParts.get("module_lithium");
        CustomPart own = CellDesign.PLAIN.made();
        for (String stat : List.of("store", "push", "fill")) {
            check(helper, Math.abs(own.stat(stat) - shop.stat(stat)) < shop.stat(stat) * 0.03F, "an ordinary one's as good as one that's bought: " + stat + " " + own.stat(stat));
        }
        check(helper, Math.abs(own.mass() - shop.mass()) <= 2, "and weighs the same: " + own.mass());
        Fitted sold = Engines.stock(CustomParts.get("block_electric"), Grade.STOCK);
        EnginePower usual = new EnginePower(sold, Build.EMPTY);
        EnginePower plain = new EnginePower(inside(sold, StatorDesign.PLAIN, RotorDesign.PLAIN), Build.EMPTY);
        check(helper, Math.abs(plain.horsepower - usual.horsepower) < usual.horsepower * 0.03 && Math.abs(plain.redline - usual.redline) < usual.redline * 0.03, "a motor wound the usual way is the usual motor: "
                + plain.horsepower + " of " + usual.horsepower + ", " + plain.redline + " of " + usual.redline);
        double store = 0.0;
        double push = 0.0;
        double fill = 0.0;
        double power = 0.0;
        for (HandDesign design : any(1500)) {
            CustomPart made = design.made();
            check(helper, made.mass() > 0 && made.value(Grade.STOCK) > 0, design.code() + " weighs something and is worth something");
            if (design instanceof CellDesign) {
                store = Math.max(store, made.stat("store"));
                push = Math.max(push, made.stat("push"));
                fill = Math.max(fill, made.stat("fill"));
                check(helper, !(made.stat("store") > 2.6F && made.stat("push") > 260.0F) && !(made.stat("store") > 2.6F && made.stat("fill") > 22.0F), "not everything at once: " + design.code() + " " + made.stat("store") + " "
                        + made.stat("push") + " " + made.stat("fill"));
            } else if (design.isSound()) {
                power = Math.max(power, made.stat("power"));
            }
        }
        ReikoCars.LOGGER.info("[hand] the most there is in a module: {} stored, {} hp, {} a tick; and in a coil or a rotor {}", store, push, fill, power);
        check(helper, store > 2.6 && store < 4.2 && push > 280.0 && push < 520.0 && fill > 20.0 && fill < 40.0 && power <= 0.24, "worth the trouble, and no more: " + store + " " + push + " " + fill + " " + power);
        // What each thing's for.
        StatorDesign coils = StatorDesign.PLAIN;
        check(helper, coils.withTurns(9).revs() > coils.revs() && coils.withTurns(15).corner() < coils.corner(), "fewer turns for revs, more for pulling away");
        check(helper, coils.withMetal(StatorDesign.Metal.ALUMINUM).mass() < coils.mass() && coils.withMetal(StatorDesign.Metal.ALUMINUM).power() < coils.power(), "aluminum's lighter, and carries less");
        check(helper, !coils.withTurns(40).isSound() && coils.withTurns(coils.fits()).isSound() && !coils.withTurns(coils.fits() + 1).isSound(), "there's only so much room: " + coils.fits());
        RotorDesign rotor = RotorDesign.PLAIN;
        check(helper, rotor.withMagnets(RotorDesign.Magnets.LODESTONE).power() > rotor.power() && rotor.withSleeve(RotorDesign.Sleeve.CARBON).revs() > rotor.revs() && rotor.withThick(12).revs() < rotor.revs()
                && rotor.withGap(16).pull() < rotor.pull() && rotor.withMagnets(RotorDesign.Magnets.CAGE).regen() < rotor.regen(), "magnets pull, sleeves hold, and weight flies off");
        CellDesign cell = CellDesign.PLAIN;
        check(helper, cell.withCoat(15).store() > cell.store() && cell.withCoat(15).push() < cell.push() && cell.withStrap(8).push() > cell.push() && cell.withStrap(8).mass() > cell.mass() && cell.withSize(40).fill() < cell.fill(),
                "thick for distance, thin for a shove");
        helper.succeed();
    }

    private static Fitted inside(Fitted motor, HandDesign coils, HandDesign rotor) {
        return motor.withInside(motor.inside().with(PartSlot.STATOR, Fitted.tight(coils.made())).with(PartSlot.ROTOR, Fitted.tight(rotor.made())));
    }

    /** They go in every sort of housing, in a hand's order, and there they are to be seen. */
    @GameTest(template = EMPTY)
    public static void everyMotorTakesThem(GameTestHelper helper) {
        int on = 0;
        for (CustomPart block : CustomParts.ALL) {
            if (!block.id().startsWith("block_") || !Engines.isMotor(block)) {
                continue;
            }
            Fitted motor = Engines.stock(block, Grade.STOCK);
            Fitted bare = motor.withInside(motor.inside().without(PartSlot.STATOR).without(PartSlot.ROTOR).without(PartSlot.INVERTER).without(PartSlot.MOTOR_COOLING));
            check(helper, Engines.refusal(bare, PartSlot.STATOR, StatorDesign.PLAIN.made()) == null && Engines.refusal(bare, PartSlot.ROTOR, RotorDesign.PLAIN.made()) != null, "coils first, in a " + block.id());
            Fitted wound = bare.withInside(bare.inside().with(PartSlot.STATOR, Fitted.tight(StatorDesign.PLAIN.made())));
            check(helper, Engines.refusal(wound, PartSlot.ROTOR, RotorDesign.PLAIN.made()) == null, "and then what goes round in them");
            check(helper, Engines.isFinished(inside(motor, StatorDesign.PLAIN, RotorDesign.PLAIN)), "and that's all it needs");
            double usual = new EnginePower(motor, Build.EMPTY).horsepower;
            for (CoilPreset preset : CoilPreset.values()) {
                HandDesign coils = preset.design instanceof StatorDesign ? preset.design : StatorDesign.PLAIN;
                HandDesign rotor = preset.design instanceof RotorDesign ? preset.design : RotorDesign.PLAIN;
                EnginePower power = new EnginePower(inside(motor, coils, rotor), Build.EMPTY);
                check(helper, power.horsepower > usual * 0.75 && power.horsepower < usual * 1.35 && !power.isOverstrained(), preset + " in a " + block.id() + ": " + power.horsepower + " of " + usual + ", strain " + power.strain);
            }
            on++;
        }
        check(helper, on >= 5, "every housing there is: " + on);
        CustomPart v8 = CustomParts.get("block_v8");
        check(helper, Engines.refusal(Engines.stock(v8, Grade.STOCK).withInside(Build.EMPTY), PartSlot.ROTOR, RotorDesign.PLAIN.made()) != null, "but not in a V8");
        helper.succeed();
    }

    // ---- motorcycles ----

    private static CustomPart part(String id) {
        return CustomParts.get(id);
    }

    /** The finished motorcycle on {@code type}, with a motor, and {@code pack} where its tank was. */
    private static Build plugged(CarType type, String motor, String pack) {
        Build build = Examples.of(type);
        for (PartSlot slot : List.of(PartSlot.INTAKE, PartSlot.IGNITION, PartSlot.ALTERNATOR, PartSlot.BATTERY, PartSlot.FUEL_PUMP, PartSlot.EXHAUST, PartSlot.RADIATOR, PartSlot.BOOST)) {
            build = build.without(slot);
        }
        return build.with(PartSlot.ENGINE, Fitted.tight(part(motor))).with(PartSlot.TRANSMISSION, Fitted.tight(part("gearbox_single"))).with(PartSlot.FUEL_TANK, Fitted.tight(part(pack)));
    }

    /** {@code build} with as many modules as its case takes, and what looks after them. */
    private static Build filled(Build build, CustomPart module, String manager) {
        for (PartSlot slot : PartSlot.MODULES.subList(0, (int) build.part(PartSlot.FUEL_TANK).stat("modules"))) {
            build = build.with(slot, Fitted.tight(module));
        }
        return build.with(PartSlot.PACK_MANAGER, Fitted.tight(part(manager)));
    }

    /** Each case goes on whatever has the backbone for it, with a car's own modules in it; nothing of a car's goes on besides; and it's all in its place. */
    @GameTest(template = EMPTY)
    public static void packsGoOnMotorcycles(GameTestHelper helper) {
        List<String> cases = List.of("pack_bike_two", "pack_bike_four", "pack_bike_six");
        List<String> said = new ArrayList<>();
        for (CarType type : CarType.values()) {
            FrameKind frame = type.isCustom() ? FrameKind.of(type) : null;
            if (frame == null || !type.isBike()) {
                check(helper, frame == null || frame.backbone == 0.0F && !frame.takes(PartSlot.FUEL_TANK, part("pack_bike_two")), type.id() + " has no backbone");
                continue;
            }
            int most = 0;
            for (String pack : cases) {
                int modules = (int) part(pack).stat("modules");
                Build bare = plugged(type, "engine_hub_motor", pack);
                boolean fits = Assembly.refusal(frame, bare.without(PartSlot.FUEL_TANK), PartSlot.FUEL_TANK, part(pack)) == null;
                check(helper, fits == (frame.backbone >= part(pack).stat("spine")), pack + " on a " + type.id() + ": " + fits + ", " + frame.backbone);
                check(helper, fits == (BikePack.room(frame.backbone) >= modules), "both say the same");
                if (!fits) {
                    continue;
                }
                most = modules;
                check(helper, !new BuildStats(frame, bare).canRun(), "an empty one runs nothing");
                for (PartSlot slot : PartSlot.MODULES) {
                    boolean in = PartSlot.MODULES.indexOf(slot) < modules;
                    check(helper, Assembly.refusal(frame, bare, slot, CellDesign.PLAIN.made()) == null == in, type.id() + "'s " + pack + " and its " + slot.id());
                }
                Build full = filled(bare, CellDesign.PLAIN.made(), "bms_smart").with(PartSlot.PACK_COOLER, Fitted.tight(part("cooler_plate"))).with(PartSlot.CHARGE_PORT, Fitted.tight(part("port_fast")));
                for (PartSlot slot : List.of(PartSlot.PACK_MANAGER, PartSlot.PACK_COOLER, PartSlot.CHARGE_PORT)) {
                    check(helper, Assembly.refusal(frame, full.without(slot), slot, full.get(slot)) == null, type.id() + " takes its " + slot.id());
                }
                BuildStats stats = new BuildStats(frame, full);
                check(helper, stats.canRun() && stats.pack.modules == modules && stats.pack.room == modules, type.id() + " with " + pack + ": " + stats.problems);
                check(helper, Math.abs(stats.tank - modules * CellDesign.PLAIN.store() * 10_000.0) < 1.0, "holds what they hold: " + stats.tank);
                Layout layout = Layout.of(frame, full);
                float[] low = {99.0F, 99.0F, 99.0F};
                float[] high = {-99.0F, -99.0F, -99.0F};
                for (PartSlot slot : full.slots()) {
                    if (slot.kind == PartKind.PACK_MODULE || slot == PartSlot.PACK_MANAGER || slot == PartSlot.PACK_COOLER || slot == PartSlot.CHARGE_PORT || slot == PartSlot.FUEL_TANK) {
                        List<Layout.Piece> pieces = layout.pieces(slot, full.part(slot));
                        check(helper, pieces.size() == 1 && pieces.getFirst().mesh.faces > 10, type.id() + "'s " + slot.id() + " is there to see: " + pieces.size());
                        if (slot.kind == PartKind.PACK_MODULE) {
                            float[] zero = layout.zero(slot);
                            for (int i = 0; i < 3; i++) {
                                low[i] = Math.min(low[i], zero[i]);
                                high[i] = Math.max(high[i], zero[i]);
                            }
                        }
                    }
                }
                check(helper, high[2] - low[2] < 8.0F && high[1] - low[1] < 8.0F && (modules == 6) == (high[0] - low[0] > 1.0F), "all together, on the backbone: " + java.util.Arrays.toString(low) + java.util.Arrays.toString(high));
            }
            // Nothing else of a car's goes on, and a sealed pack's as sealed as ever.
            Build sealed = plugged(type, "engine_hub_motor", "pack_bike");
            check(helper, Assembly.refusal(frame, sealed, PartSlot.MODULE_1, part("module_lithium")) != null, "nothing goes in a sealed one");
            for (String no : List.of("pack_tray", "pack_skateboard", "engine_electric", "radiator_large", "hybrid_lithium")) {
                PartSlot slot = PartSlot.of(part(no).kind()).getFirst();
                check(helper, !frame.takes(slot, part(no)), "a " + no + " doesn't go on a " + type.id());
            }
            said.add(type.id() + " " + most);
        }
        check(helper, FrameKind.of(CarType.MINI_BIKE_FRAME).backbone < 5.1F && BikePack.room(FrameKind.of(CarType.SUPERBIKE_FRAME).backbone) == 6, "as many as go on each: " + said);
        FrameKind car = FrameKind.of(CarType.MIDSIZE_FRAME);
        check(helper, cases.stream().noneMatch(pack -> car.takes(PartSlot.FUEL_TANK, part(pack))), "and a motorcycle's case is no use to a car");
        ReikoCars.LOGGER.info("[hand] modules on each: {}", said);
        helper.succeed();
    }

    /** One somebody's drawn: a longer backbone has room for a longer case, and it's on there. */
    @GameTest(template = EMPTY)
    public static void drawnMotorcyclesTakePacks(GameTestHelper helper) {
        int two = 0;
        int six = 0;
        for (CarType type : CarType.values()) {
            if (!FrameDesign.BIKES.contains(type)) {
                continue;
            }
            for (int far : new int[] {-3, 0, 4}) {
                FrameDesign design = FrameDesign.blank(type).with(FrameDesign.Stance.REACH, far);
                FrameKind frame = FrameKind.of(design);
                check(helper, Math.abs(frame.backbone - BikeStance.of(frame).tank()) < 0.01F, "as long as it's drawn: " + frame.backbone);
                for (String pack : List.of("pack_bike_two", "pack_bike_six")) {
                    if (frame.takes(PartSlot.FUEL_TANK, part(pack))) {
                        Build full = filled(Build.EMPTY.withWork(Metalwork.of(design, true)).with(PartSlot.FUEL_TANK, Fitted.tight(part(pack))), part("module_iron"), "bms_basic").with(PartSlot.CHARGE_PORT, Fitted.tight(part("port_home")));
                        Layout layout = Layout.of(frame, full);
                        check(helper, full.slots().stream().allMatch(slot -> layout.pieces(slot, full.part(slot)).size() == 1), "it's all on there: " + type.id() + " " + far + " " + pack + " " + full.slots().stream().map(slot -> slot.id() + " " + layout.pieces(slot, full.part(slot)).size()).toList());
                        two += pack.endsWith("two") ? 1 : 0;
                        six += pack.endsWith("six") ? 1 : 0;
                    }
                }
            }
        }
        check(helper, two > six && six >= 6, "short ones and long ones: " + two + ", " + six);
        helper.succeed();
    }

    /** What the bigger motor and a fuller pack come to on two wheels; and a pack that can't push holds a motor back. */
    @GameTest(template = EMPTY)
    public static void electricMotorcyclesPull(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(CarType.SUPERBIKE_FRAME);
        BuildStats small = new BuildStats(frame, plugged(CarType.SUPERBIKE_FRAME, "engine_hub_motor", "pack_bike"));
        // (That one's sprocket is for leaping off the line. A small one lets it stretch its legs.)
        Build long_ = filled(plugged(CarType.SUPERBIKE_FRAME, "engine_hub_dual", "pack_bike_six"), part("module_lithium"), "bms_smart").with(PartSlot.DIFFERENTIAL, Fitted.tight(part("sprocket_tall")));
        BuildStats big = new BuildStats(frame, long_);
        BuildStats lead = new BuildStats(frame, filled(plugged(CarType.SUPERBIKE_FRAME, "engine_hub_dual", "pack_bike_two"), part("module_lead"), "bms_basic"));
        BuildStats gas = new BuildStats(frame, Examples.of(CarType.SUPERBIKE_FRAME));
        ReikoCars.LOGGER.info("[hand] superbike: small {} hp {} kg {}, big {} hp {} kg {}, lead {} hp {}, gas {} hp {} kg {}", small.horsepower, small.mass, small.topSpeed, big.horsepower, big.mass, big.topSpeed, lead.horsepower,
                lead.topSpeed, gas.horsepower, gas.mass, gas.topSpeed);
        ReikoCars.LOGGER.info("[hand] pickup: small {}, big {}, gas {}", small.acceleration, big.acceleration, gas.acceleration);
        check(helper, small.canRun() && big.canRun() && lead.canRun(), "they all go");
        check(helper, big.horsepower > small.horsepower * 1.6 && big.topSpeed > small.topSpeed && big.topSpeed <= BuildStats.FASTEST, "twice the motor: " + big.horsepower);
        // What a pack holds, it weighs: for leaping off the line it wants a light one that pushes hard.
        BuildStats quick = new BuildStats(frame, filled(plugged(CarType.SUPERBIKE_FRAME, "engine_hub_dual", "pack_bike_two"), part("module_race"), "bms_smart"));
        check(helper, quick.limitedBy == null && quick.mass < big.mass - 120.0 && quick.acceleration > small.acceleration * 1.2 && quick.acceleration > big.acceleration, "off the line: " + quick.acceleration + " of " + small.acceleration
                + ", " + quick.mass + " kg");
        check(helper, lead.limitedBy == PartSlot.FUEL_TANK && lead.acceleration < quick.acceleration, "two old modules can't keep up with it: " + lead.limitedBy);
        check(helper, big.topSpeed < gas.topSpeed * 1.25 && big.tank > small.tank * 1.8, "about as quick as one that burns gas, and it goes a good way: " + big.tank);
        // Bought and built, it's the same motor.
        check(helper, Math.abs(new EnginePower(Fitted.tight(part("engine_hub_dual")), Build.EMPTY).horsepower - new EnginePower(Engines.stock(part("block_hub_dual"), Grade.STOCK), Build.EMPTY).horsepower) < 0.5, "the same built up");
        helper.succeed();
    }

    /** The finished ones are whole, and so are their blueprints; and somebody could put each together. */
    @GameTest(template = EMPTY)
    public static void theOnesWoundByHandAreAllThere(GameTestHelper helper) {
        check(helper, Examples.wound().size() == 6 && Examples.wound().stream().filter(each -> each.type().isBike()).count() == 4, "six of them");
        List<String> all = new ArrayList<>();
        for (Examples.Wild each : Examples.wound()) {
            FrameKind frame = FrameKind.of(each.type());
            BuildStats stats = new BuildStats(frame, each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            check(helper, HandDesign.isAllOf(each.build()) && !HandDesign.isAllOf(each.build().with(PartSlot.MODULE_1, Fitted.tight(part("module_lead")))), each.id() + "'s all made by hand");
            check(helper, !stats.engine.isOverstrained() && stats.limitedBy != PartSlot.FUEL_TANK, each.id() + "'s motor lasts, and its pack keeps up: " + stats.engine.strain + ", " + stats.limitedBy);
            Blueprint plan = new Blueprint("", "", each.type(), each.build(), 0xFF0000, Livery.PLAIN);
            check(helper, plan.code().length() < Blueprint.LONGEST_CODE && plan.equals(Blueprint.read(plan.code()).blueprint()), each.id() + "'s blueprint has it just as it is: " + plan.code().length());
            Build put = Build.EMPTY;
            List<PartSlot> order = new ArrayList<>(each.build().slots());
            if (order.remove(PartSlot.HOOD)) {
                order.add(PartSlot.HOOD);
            }
            for (int round = 0; round < 12 && !order.isEmpty(); round++) {
                for (PartSlot slot : List.copyOf(order)) {
                    if (Assembly.refusal(frame, put, slot, each.build().get(slot)) == null) {
                        put = put.with(slot, each.build().get(slot));
                        order.remove(slot);
                    }
                }
            }
            check(helper, order.isEmpty(), each.id() + " goes together, all but its " + order);
            all.add(each.id() + " " + Math.round(stats.horsepower) + " hp, " + Math.round(stats.mass) + " kg, " + stats.topSpeed + ", " + Math.round(stats.tank) + " MJ, " + Math.round(stats.tank / stats.fuelPerBlock) + " blocks, "
                    + stats.pack.fill + " a tick, strain " + stats.engine.strain);
        }
        ReikoCars.LOGGER.info("[hand] the finished ones: {}", all);
        helper.succeed();
    }

    /** The planner puts what it takes with a case, and gets it off again; and offers coils and cells that are drawn up already. */
    @GameTest(template = EMPTY)
    public static void plannedMotorcyclesPlugIn(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(CarType.CAFE_FRAME);
        Build sealed = plugged(CarType.CAFE_FRAME, "engine_hub_motor", "pack_bike");
        Planner.Try with = Planner.fit(frame, sealed, Map.of(PartSlot.FUEL_TANK, Fitted.tight(part("pack_bike_six"))));
        BuildStats stats = new BuildStats(frame, with.build());
        check(helper, with.fits() && stats.canRun(), "a case comes with something in it: " + with.no() + ", " + stats.problems);
        Build more = with.build();
        for (int i = 0; i < 8; i++) {
            more = Planner.modules(more, true);
        }
        check(helper, new BuildStats(frame, more).pack.modules == 6, "up to as many as go in: " + new BuildStats(frame, more).pack.modules);
        Planner.Try less = Planner.fit(frame, more, Map.of(PartSlot.FUEL_TANK, Fitted.tight(part("pack_bike_two"))));
        check(helper, less.fits() && new BuildStats(frame, less.build()).pack.modules == 2 && !less.build().has(PartSlot.MODULE_3), "a smaller one has room for two of them");
        Planner.Try gas = Planner.fit(frame, more, Map.of(PartSlot.ENGINE, Fitted.tight(part("engine_vtwin"))));
        check(helper, gas.fits() && gas.build().slots().stream().noneMatch(slot -> slot.kind == PartKind.PACK_MODULE || slot == PartSlot.PACK_MANAGER), "and with an engine that burns something, it's a tank again: " + gas.no() + " " + gas.build().slots());
        helper.succeed();
    }

    // ---- at the bench ----

    private static List<ItemStack> carried(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    private static void pay(ServerPlayer player, HandDesign design, int count) {
        for (int i = 0; i < count; i++) {
            for (SizedIngredient material : design.materials()) {
                player.getInventory().add(material.getItems()[0].copyWithCount(material.count()));
            }
        }
    }

    /** From a drawing to something with a name on it: paid for, given back if it's thought better of, and gone once it's been used; and twelve modules in one go, all like the first. */
    @GameTest(template = EMPTY)
    public static void benchesMakeCoilsAndCells(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            BlockPos at = new BlockPos(3, 2, 3);
            helper.setBlock(at.below(), Blocks.STONE);
            helper.setBlock(at, ModBlocks.WINDING_BENCH.get());
            player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
            HandBenchMenu menu = HandBenchMenu.create(6, player, helper.absolutePos(at), HandBench.WINDING);
            player.containerMenu = menu;
            HandDesign coils = CoilPreset.STREET.design;
            check(helper, menu.stillValid(player) && !menu.start(coils, 1, true), "it's not made of nothing");
            pay(player, coils, 1);
            pay(player, CellDesign.PLAIN, 2);
            check(helper, menu.canMake(coils, 1) && !menu.canMake(coils, 2) && !menu.canMake(CellDesign.PLAIN, 1), "one, and no cells here");
            check(helper, !menu.canMake(StatorDesign.PLAIN.withTurns(60), 1), "and what won't go in the slots isn't wound");
            player.getInventory().clearContent();
            pay(player, coils, 1);
            menu.act(player, new HandBenchPayload(HandBenchPayload.START, coils, 1, true, new byte[0]));
            check(helper, carried(player).isEmpty() && helper.getBlockState(at).getValue(HandBenchBlock.LIT), "it's on the bench: " + carried(player));
            menu.act(player, new HandBenchPayload(HandBenchPayload.STOP, coils, 1, true, new byte[0]));
            check(helper, menu.canMake(coils, 1) && !helper.getBlockState(at).getValue(HandBenchBlock.LIT), "and back off it");
            menu.start(coils, 1, true);
            menu.act(player, new HandBenchPayload(HandBenchPayload.USED, coils, 1, true, new byte[0]));
            menu.act(player, new HandBenchPayload(HandBenchPayload.STOP, coils, 1, true, new byte[0]));
            check(helper, carried(player).isEmpty() && menu.times() == 0, "what's been wound is gone");
            // All in a moment, it can't have been done well.
            byte[] trace = make(coils, 0.0F);
            pay(player, coils, 1);
            menu.start(coils, 1, true);
            menu.done(trace);
            check(helper, menu.times() == 1 && menu.result() < 50, "done in no time: " + menu.result());
            player.getInventory().clearContent();
            pay(player, coils, 1);
            menu.start(coils, 1, true);
            menu.waited(trace.length);
            menu.done(trace);
            ItemStack made = carried(player).getFirst();
            check(helper, carried(player).size() == 1 && coils.equals(CustomPartItem.of(made).design()) && menu.result() >= 90, "one, to the drawing: " + made + " " + menu.result());
            check(helper, CustomPartItem.craft(made).level() == Workmanship.GOOD && CustomPartItem.craft(made).maker().equals(player.getGameProfile().getName()), "with a name on: " + CustomPartItem.craft(made));
            check(helper, AdvancementGameTests.earned(player, "going_in_circles") && !AdvancementGameTests.earned(player, "no_room_to_spare") && !AdvancementGameTests.earned(player, "opposites_attract"), "their own coils");
            for (HandDesign next : List.of(CoilPreset.SQUARE_DEAL.design, CoilPreset.BEAR_HUG.design)) {
                player.getInventory().clearContent();
                pay(player, next, 1);
                menu.start(next, 1, false);
                byte[] careful = make(next, 0.0F);
                menu.waited(careful.length);
                menu.done(careful);
                check(helper, CustomPartItem.craft(carried(player).getFirst()).maker().isEmpty(), "nobody has to say who made it");
            }
            check(helper, AdvancementGameTests.earned(player, "no_room_to_spare") && AdvancementGameTests.earned(player, "opposites_attract") && AdvancementGameTests.earned(player, "animal_magnetism"), "flat wire, and lodestone");
            // And cells, at the other.
            helper.setBlock(at, ModBlocks.CELL_BENCH.get());
            check(helper, !menu.stillValid(player), "that bench is gone");
            HandBenchMenu cells = HandBenchMenu.create(7, player, helper.absolutePos(at), HandBench.CELL);
            player.containerMenu = cells;
            HandDesign cell = CellPreset.EVERYDAY.design;
            player.getInventory().clearContent();
            pay(player, cell, 12);
            check(helper, cells.canMake(cell, 12) && !cells.canMake(cell, 13), "a whole floor of them");
            check(helper, cells.start(cell, 12, true), "twelve");
            byte[] careful = make(cell, 0.0F);
            cells.waited(careful.length);
            cells.done(careful);
            check(helper, carried(player).stream().mapToInt(ItemStack::getCount).sum() == 12 && carried(player).stream().allMatch(stack -> cell.equals(CustomPartItem.of(stack).design())), "twelve alike: " + carried(player));
            check(helper, AdvancementGameTests.earned(player, "cell_by_cell") && AdvancementGameTests.earned(player, "production_run"), "a production run");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- on the road ----

    /** One with nothing on it but what's made by hand: it goes, slowing down fills its pack, and it's plugged in like any car. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void electricMotorcyclesRideAndCharge(GameTestHelper helper) {
        ServerPlayer rider = join(helper);
        CustomCar bike = WildGameTests.driven(helper, rider, CarType.CAFE_FRAME, Examples.wound("current_affair").build(), 5.0, 1.0, 2.0);
        Runnable done = () -> leave(helper, rider);
        bike.setFuel(bike.tankCapacity() * 0.5);
        double[] was = {bike.getZ(), 0.0};
        run(helper, done, () -> {
            check(helper, bike.isElectric() && bike.electricDrive().isElectrified() && bike.canRun(), "it's electric: " + bike.stats().problems);
            check(helper, bike.takesFuel(FuelType.ELECTRIC) && !bike.takesFuel(FuelType.GASOLINE) && bike.chargesAt() > 10.0, "and it plugs in: " + bike.chargesAt());
            Vec3 plug = bike.plugPoint().subtract(bike.position());
            check(helper, plug.horizontalDistance() < 1.2 && plug.y > 0.2 && plug.y < 1.2, "on its side: " + plug);
            bike.electricDrive().recover(0.4);
            check(helper, bike.fuel() > bike.tankCapacity() * 0.5, "slowing down fills it: " + bike.fuel());
            bike.setFuel(bike.tankCapacity() * 0.5);
        });
        for (int i = 5; i < 60; i++) {
            helper.runAtTickTime(i, () -> bike.setInput(bike.getZ() < helper.absoluteVec(new Vec3(0.0, 0.0, 9.0)).z, false, false, false, false));
        }
        helper.runAtTickTime(60, () -> run(helper, done, () -> {
            bike.setInput(false, false, false, true, false);
            check(helper, bike.getZ() - was[0] > 4.0 && bike.isAlive(), "off it goes: " + (bike.getZ() - was[0]));
            check(helper, AdvancementGameTests.earned(rider, "current_events"), "and it was all made by hand");
            rider.stopRiding();
        }));
        helper.runAtTickTime(90, () -> run(helper, done, () -> {
            check(helper, bike.build().equals(Examples.wound("current_affair").build()), "with everything still on it");
            // Its modules come out with what's in them.
            double share = bike.fuel() / 4.0;
            List<ItemStack> off = bike.takeOff(PartSlot.MODULE_4);
            double took = off.getFirst().getOrDefault(ModDataComponents.FUEL.get(), 0.0);
            check(helper, Math.abs(took - share) < 2.0 && bike.stats().pack.modules == 3, "a module comes off with its share: " + took + " of " + share);
            done.run();
            bike.discard();
            helper.succeed();
        }));
    }

    // ---- words ----

    private static void words(Component said, List<String> keys) {
        if (said.getContents() instanceof TranslatableContents contents) {
            keys.add(contents.getKey());
            for (Object arg : contents.getArgs()) {
                if (arg instanceof Component inner) {
                    words(inner, keys);
                }
            }
        }
        said.getSiblings().forEach(each -> words(each, keys));
    }

    /** Everything there is to read has words, and everything there is to use can be made. */
    @GameTest(template = EMPTY)
    public static void handBenchesHaveWordsAndRecipes(GameTestHelper helper) throws java.io.IOException {
        JsonObject words;
        try (var in = new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)) {
            words = JsonParser.parseReader(in).getAsJsonObject();
        }
        List<String> keys = new ArrayList<>(List.of("custom.reikocars.short_backbone"));
        for (HandDesign design : any(60)) {
            words(design.displayName(), keys);
            words(design.made().displayName(), keys);
            PartText.stats(design.made(), Grade.STOCK).forEach(line -> words(line, keys));
        }
        for (CoilPreset preset : CoilPreset.values()) {
            words(preset.displayName(), keys);
        }
        for (CellPreset preset : CellPreset.values()) {
            words(preset.displayName(), keys);
        }
        for (String verdict : List.of("good", "tight", "loose", "over", "under", "stopped", "scorched", "cooled", "chipped", "backwards", "slow", "crooked", "dry", "wet", "spilled", "weak", "burned", "unfinished")) {
            keys.add("gui.reikocars.hand_bench.verdict." + verdict);
        }
        for (String id : List.of("pack_bike_two", "pack_bike_four", "pack_bike_six", "engine_hub_dual", "block_hub_dual", "windings_handmade", "rotor_handmade", "module_handmade")) {
            words(part(id).displayName(), keys);
            PartText.stats(part(id), Grade.STOCK).forEach(line -> words(line, keys));
        }
        for (Examples.Wild each : Examples.wound()) {
            keys.add("plan.reikocars.idea." + each.id());
            FrameKind frame = FrameKind.of(each.type());
            each.build().slots().forEach(slot -> words(frame.slotName(slot), keys));
        }
        for (HandBench bench : HandBench.values()) {
            words(bench.displayName(), keys);
            Block block = bench == HandBench.CELL ? ModBlocks.CELL_BENCH.get() : ModBlocks.WINDING_BENCH.get();
            keys.add(block.getDescriptionId());
            keys.add("jei.reikocars.about." + bench.id);
            var recipe = helper.getLevel().getRecipeManager().byKey(ReikoCars.id(bench.id));
            check(helper, recipe.isPresent() && !recipe.get().value().getResultItem(helper.getLevel().registryAccess()).isEmpty(), "there's a recipe for the " + bench.id);
            check(helper, block.defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE) || block.defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE), "and it's dug up");
        }
        for (String key : keys) {
            check(helper, words.has(key), "words for " + key);
        }
        helper.succeed();
    }
}
