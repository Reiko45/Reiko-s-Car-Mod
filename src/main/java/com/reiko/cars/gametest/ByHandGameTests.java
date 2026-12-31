package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarType;
import com.reiko.cars.casting.BlockDesign;
import com.reiko.cars.casting.BlockLayout;
import com.reiko.cars.cooling.CoolSizes.Solder;
import com.reiko.cars.cooling.CoolingSystem;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.gears.Cases;
import com.reiko.cars.key.CarKeys;
import com.reiko.cars.key.Cutting;
import com.reiko.cars.key.KeyMenu;
import com.reiko.cars.key.KeyPreset;
import com.reiko.cars.key.Limits;
import com.reiko.cars.key.Teeth;
import com.reiko.cars.key.Valet;
import com.reiko.cars.nitrous.NitrousSpec;
import com.reiko.cars.nitrous.NitrousSystems;
import com.reiko.cars.plan.Planner;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Where keys, steering wheels, engine blocks, grilles, bumpers and spoilers, nitrous, cooling and motorcycles of somebody's own meet: what goes for one of them goes for the rest. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class ByHandGameTests {
    private static final String EMPTY = "empty";

    private ByHandGameTests() {
    }

    private static Fitted tight(String id) {
        return Fitted.tight(CustomParts.get(id));
    }

    private static Fitted built(String body, Grade grade, String... parts) {
        return Cases.with(CustomParts.get(body), grade, Arrays.stream(parts).map(CustomParts::get).toArray(CustomPart[]::new));
    }

    private static Fitted cast(BlockDesign design) {
        return Engines.with(CustomParts.get(BlockDesign.PART).with(design), Grade.STOCK);
    }

    private static ItemStack valet(CustomCar car, Limits limits) {
        Valet asked = new Valet(0L, "Dana", limits, GlobalPos.of(car.level().dimension(), car.blockPosition()), -1L);
        return KeyMenu.key(car, new KeyMenu.Job(KeyPreset.VALET.design, car.getUUID(), Teeth.of(car.lockCode()), false, false, Optional.of(asked)), new Craft(Workmanship.GOOD, "", ""),
                Cutting.profile(Teeth.of(car.lockCode())), null);
    }

    /** Whoever's lent a car with half its power doesn't get the rest of it out of a bottle; with all of it, they do. */
    @GameTest(template = EMPTY)
    public static void valetKeysLeaveTheNitrousAlone(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        ServerPlayer friend = join(helper);
        run(helper, () -> leave(helper, owner, friend), () -> {
            Examples.Wild fast = Examples.together().get(1);
            CustomCar car = CustomCarGameTests.car(helper, fast.type());
            car.setBuild(fast.build());
            car.setOwner(owner);
            car.setFuel(1.0E9);
            car.setCharge(1.0F);
            car.setCondition(CarCondition.NEW);
            car.setLockCode(Teeth.lock(Teeth.of(3, 6, 2, 5, 7, 1, 4)));
            for (boolean all : new boolean[] {false, true}) {
                car.setNitrous(1.0F);
                car.spraying().setPrime(1.0);
                car.spraying().setDegrees(NitrousSpec.RIGHT);
                friend.getInventory().clearContent();
                friend.setItemInHand(InteractionHand.MAIN_HAND, valet(car, Limits.PARKING.withPower(all ? 100 : 50)));
                friend.startRiding(car, true);
                check(helper, car.valets().isHeld() && car.lendsNitrous() == all, "with " + (all ? "all" : "half") + " the power");
                car.holdNitrous(true);
                for (int i = 0; i < 20; i++) {
                    car.tickCount = i;
                    car.spraying().tick(0.5, true);
                }
                check(helper, car.nitrous() < 1.0F == all && car.spraying().isFiring() == all, "it " + (all ? "sprays" : "doesn't spray") + ": " + car.nitrous());
                car.holdNitrous(false);
                car.purgeNitrous();
                car.spraying().tick(0.0, true);
                check(helper, car.spraying().isPurging() == all, "and the same goes for clearing its lines");
                car.holdNitrous(false);
                friend.stopRiding();
            }
            car.discard();
        });
        leave(helper, owner, friend);
        helper.succeed();
    }

    /** Nitrous goes on any car's engine that somebody's cast, and shows there; and one that's cast too thin for it cracks, with all that's in it. */
    @GameTest(template = EMPTY)
    public static void nitrousGoesOnCastBlocks(GameTestHelper helper) {
        PartSlot[] slots = {PartSlot.NITROUS, PartSlot.NITROUS_LINES, PartSlot.NITROUS_STAGE_1, PartSlot.NITROUS_STAGE_2, PartSlot.NITROUS_CONTROLLER, PartSlot.PURGE};
        int took = 0;
        for (BlockLayout sort : BlockLayout.values()) {
            BlockDesign design = new BlockDesign(sort, false, sort.sort == BlockLayout.Sort.INLINE ? 86 : 84, 76, BlockDesign.Metal.ALUMINUM, BlockDesign.Walls.ORDINARY);
            Fitted engine = cast(design);
            for (CarType type : List.of(CarType.CRUISER_FRAME, CarType.ROADSTER_FRAME, CarType.HOT_ROD_FRAME, CarType.PICKUP_FRAME)) {
                FrameKind frame = FrameKind.of(type);
                if (!frame.takes(PartSlot.ENGINE, engine.part()) || !frame.hasRoomFor(engine.part())) {
                    continue;
                }
                Build build = Examples.of(type).without(PartSlot.HOOD).without(PartSlot.BOOST).without(PartSlot.NITROUS).with(PartSlot.ENGINE, engine).with(PartSlot.INTAKE, tight("intake_cold_air"));
                Fitted[] parts = {built("nosbottle_steel", Grade.STOCK), tight("nosline_hard"), built("nosstage_plate", Grade.STOCK), built("nosstage_fogger", Grade.STOCK), tight("noscontrol_stages"), tight("purge_cowl")};
                for (int i = 0; i < slots.length; i++) {
                    var no = Assembly.refusal(frame, build, slots[i], parts[i]);
                    check(helper, no == null, type.id() + " with a " + sort + " takes a " + parts[i].part().id() + ": " + (no == null ? "" : no.getString()));
                    build = build.with(slots[i], parts[i]);
                }
                Layout layout = Layout.of(frame, build);
                for (PartSlot slot : slots) {
                    List<Layout.Piece> pieces = layout.pieces(slot, build.part(slot));
                    check(helper, !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 0), build.part(slot).id() + " has no shape on a " + type.id() + " with a " + sort);
                }
                took++;
            }
        }
        check(helper, took > 30, "that many ways: " + took);

        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CarType type = CarType.CRUISER_FRAME;
            Fitted thin = Engines.with(CustomParts.get(BlockDesign.PART).with(new BlockDesign(BlockLayout.V8, false, 100, 80, BlockDesign.Metal.ALUMINUM, BlockDesign.Walls.THIN)), Grade.RACE,
                    CustomParts.get("crank_forged"), CustomParts.get("rods_forged"), CustomParts.get("pistons_forged"), CustomParts.get("gasket_copper"));
            CustomCar car = CustomCarGameTests.car(helper, type);
            Build build = Examples.of(type).with(PartSlot.ENGINE, thin).with(PartSlot.INTAKE, tight("intake_cold_air")).with(PartSlot.FUEL_PUMP, tight("pump_high_flow"))
                    .with(PartSlot.NITROUS, built("nosbottle_steel", Grade.STOCK)).with(PartSlot.NITROUS_LINES, tight("nosline_braided")).with(PartSlot.NITROUS_CONTROLLER, tight("noscontrol_button"));
            car.setBuild(build.with(PartSlot.NITROUS_STAGE_1, NitrousSystems.jetted(built("nosstage_plate", Grade.RACE, "nossolenoid_race", "gassolenoid_race"), build, 200.0)));
            car.setCondition(CarCondition.NEW);
            EnginePower engine = car.stats().engine;
            check(helper, engine.weakest == PartSlot.ENGINE, "its block's the weakest of it: " + engine.weakest);
            player.startRiding(car, true);
            double takes = NitrousSpec.takes(engine, engine.peakRpm);
            NitrousSpec.Shot much = new NitrousSpec.Shot(takes * 1.8 + 60.0, 4.0, takes * 1.8 + 60.0, null);
            NitrousSpec.risk(engine, much, engine.peakRpm);
            check(helper, NitrousSpec.risk(engine, much, engine.peakRpm) != null, "it takes " + takes + " hp, and not that");
            Engines.blow(car, car, engine, new EnginePower.Risk(0.5, engine.weakest, EnginePower.Cause.PRESSURE, engine.peakRpm));
            check(helper, car.condition().engine() == 0.0F && car.build().get(PartSlot.ENGINE).inside().has(PartSlot.PISTONS), "the block's cracked, and what was in it isn't lost");
            player.stopRiding();
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** The biggest radiator there's room for, in front of the longest engine that comes ready and the longest that can be cast: its fan stays out of the pulleys. */
    @GameTest(template = EMPTY)
    public static void coolingGoesOnCastBlocks(GameTestHelper helper) {
        String[] fans = {"radfan_belt", "radfan_clutch", "radfan_electric", "radfan_twin"};
        for (CarType type : CarType.values()) {
            FrameKind frame = type.isCustom() ? FrameKind.of(type) : null;
            if (frame == null || !frame.has(PartSlot.WATER_PUMP) || frame.places("engine").isEmpty() || frame.places("engine").getFirst().turned() || !CoolingSystem.isFacing(frame)) {
                continue;
            }
            for (Fitted engine : longest(frame)) {
                for (String fan : fans) {
                    double[] room = CoolingSystem.room(frame);
                    Fitted core = CoolingSystem.within(frame, CoolingSystem.cored(built("radcore_heavy", Grade.STOCK, fan), room[0], room[1], 6, 14, Solder.GOOD));
                    Build build = Examples.of(type).without(PartSlot.HOOD).without(PartSlot.BOOST).without(PartSlot.INTERCOOLER).with(PartSlot.ENGINE, engine).with(PartSlot.RADIATOR, core);
                    Layout layout = Layout.of(frame, build);
                    float back = -1.0E6F;
                    float front = 1.0E6F;
                    for (Layout.Piece piece : layout.pieces(PartSlot.RADIATOR, core.part())) {
                        for (int i = 0; i < piece.mesh.corners.length; i += 3) {
                            back = Math.max(back, piece.raw(piece.mesh.corners[i], piece.mesh.corners[i + 1], piece.mesh.corners[i + 2])[2]);
                        }
                    }
                    for (Layout.Piece piece : layout.pieces(PartSlot.ENGINE, engine.part())) {
                        for (int i = 0; i < piece.mesh.corners.length; i += 3) {
                            front = Math.min(front, piece.raw(piece.mesh.corners[i], piece.mesh.corners[i + 1], piece.mesh.corners[i + 2])[2]);
                        }
                    }
                    helper.assertTrue(front - back > -0.01F, type.id() + ": a " + fan + " turns " + (back - front) + " pixels into the pulleys of " + engine.part().displayName().getString());
                }
            }
        }
        helper.succeed();
    }

    /** The longest engine that comes with that frame, and the longest that could be cast for it. */
    private static List<Fitted> longest(FrameKind frame) {
        Fitted stock = null;
        for (CustomPart part : CustomParts.ALL) {
            if (part.kind() == PartKind.ENGINE && !part.isBike() && !part.isHandmade() && !Engines.isMotor(part) && part.stat("air") <= 0.0F && frame.takes(PartSlot.ENGINE, part) && frame.hasRoomFor(part)
                    && (stock == null || FrameKind.engine(part).half() > FrameKind.engine(stock.part()).half())) {
                stock = Fitted.tight(part);
            }
        }
        Fitted cast = null;
        for (BlockLayout sort : BlockLayout.values()) {
            for (int bore = 60; bore <= 130 && !sort.air && sort.sort != BlockLayout.Sort.BIKE; bore += 2) {
                CustomPart part = CustomParts.get(BlockDesign.PART).with(new BlockDesign(sort, false, bore, 76, BlockDesign.Metal.IRON, BlockDesign.Walls.ORDINARY));
                if (frame.takes(PartSlot.ENGINE, part) && frame.hasRoomFor(part) && (cast == null || FrameKind.engine(part).half() > FrameKind.engine(cast.part()).half())) {
                    cast = Fitted.tight(part);
                }
            }
        }
        return java.util.stream.Stream.of(stock, cast).filter(java.util.Objects::nonNull).toList();
    }

    /** A motorcycle that's drawn takes an engine that's built up on a stand if it takes that one in one piece, and one that's cast as big as that, and runs with it. */
    @GameTest(template = EMPTY)
    public static void drawnMotorcyclesTakeEnginesBuiltByHand(GameTestHelper helper) {
        for (Examples.Wild each : Examples.drawn()) {
            FrameKind frame = Planner.frame(each.type(), each.build());
            Build bare = each.build().without(PartSlot.ENGINE);
            int built = 0;
            int cast = 0;
            for (CustomPart engine : CustomParts.ALL) {
                CustomPart block = engine.id().startsWith("engine_") && engine.isBike() ? CustomParts.byId(engine.id().replace("engine_", "block_")) : null;
                if (block == null || Engines.isMotor(block)) {
                    continue;
                }
                Fitted stock = Engines.stock(block, Grade.STOCK);
                boolean goes = Assembly.refusal(frame, bare, PartSlot.ENGINE, Fitted.tight(engine)) == null;
                Component no = Assembly.refusal(frame, bare, PartSlot.ENGINE, stock);
                check(helper, goes == (no == null), each.id() + " takes a " + block.id() + " if it takes one in one piece: " + goes + ", " + (no == null ? "" : no.getString()));
                check(helper, goes || !engine.id().equals(each.build().part(PartSlot.ENGINE).id()), each.id() + " takes the engine it has");
                built += goes && runs(helper, each, frame, bare.with(PartSlot.ENGINE, stock)) ? 1 : 0;
            }
            for (BlockLayout sort : BlockLayout.values()) {
                if (sort.isBike()) {
                    Fitted poured = cast(new BlockDesign(sort, false, sort.bore(false), sort.stroke(false), BlockDesign.Metal.ALUMINUM, BlockDesign.Walls.ORDINARY));
                    Component no = Assembly.refusal(frame, bare, PartSlot.ENGINE, poured);
                    check(helper, no == null == poured.part().stat("size") <= frame.bay, each.id() + " takes a " + sort + " if it's no bigger than its bay: " + (no == null ? "" : no.getString()));
                    cast += no == null && runs(helper, each, frame, bare.with(PartSlot.ENGINE, poured)) ? 1 : 0;
                }
            }
            check(helper, built >= 4 && cast >= 2, each.id() + " takes " + built + " that are built up, and " + cast + " that are cast");
        }
        helper.succeed();
    }

    private static boolean runs(GameTestHelper helper, Examples.Wild each, FrameKind frame, Build build) {
        BuildStats stats = new BuildStats(frame, build);
        check(helper, stats.canRun(), each.id() + " runs with a " + build.part(PartSlot.ENGINE).displayName().getString() + ": " + stats.problems);
        check(helper, Layout.of(frame, build).pieces(PartSlot.ENGINE, build.part(PartSlot.ENGINE)).stream().anyMatch(piece -> piece.mesh.faces > 20), "and it's there to see");
        return true;
    }

    /** The planner has everything that's been drawn up already for what people make themselves, with a name of its own for each; and tells them which bench that's made at. */
    @GameTest(template = EMPTY)
    public static void plansOfferWhatPeopleMake(GameTestHelper helper) {
        for (Examples.Wild each : Examples.together()) {
            FrameKind frame = Planner.frame(each.type(), each.build());
            for (PartKind kind : each.id().equals("whole_nine_yards") ? List.of(PartKind.ENGINE, PartKind.SEATS, PartKind.STEERING_WHEEL, PartKind.SHIFTER, PartKind.CAGE) : each.id().equals("nose_to_tail") ? List.of(PartKind.ENGINE, PartKind.TANK, PartKind.STEERING_WHEEL, PartKind.FRONT, PartKind.REAR, PartKind.SEATS)
                    : each.id().equals("quiet_hands") ? List.of(PartKind.PACK_MODULE, PartKind.STEERING_WHEEL) : frame.bike ? List.of(PartKind.ENGINE, PartKind.TANK, PartKind.STEERING_WHEEL) : List.of(PartKind.MUFFLER, PartKind.SEATS, PartKind.SUBWOOFER, PartKind.ENGINE, PartKind.HEADERS, PartKind.DASHBOARD, PartKind.STEERING_WHEEL, PartKind.SHIFTER, PartKind.GRILLE, PartKind.FRONT_BUMPER, PartKind.REAR_BUMPER, PartKind.SPOILER)) {
                List<CustomPart> ready = Planner.ready(frame, each.build(), kind);
                long names = ready.stream().map(part -> Planner.name(each.build(), part).getString()).distinct().count();
                check(helper, ready.size() >= 4 && names == ready.size(), each.id() + " has " + names + " names for " + ready.size() + " of " + kind + ": " + ready.stream().map(part -> Planner.name(each.build(), part).getString()).toList());
                check(helper, ready.stream().allMatch(part -> part.kind() == kind && part.design() != null && com.reiko.cars.guide.BuildSteps.madeAt(com.reiko.cars.custom.CustomPartItem.stack(Fitted.tight(part))) != null), "each made at a bench: " + kind);
                PartSlot slot = PartSlot.of(kind).getFirst();
                check(helper, ready.stream().anyMatch(part -> part.equals(Planner.fit(frame, each.build(), List.of(slot), part, Grade.STOCK, 0).build().part(slot))), "and one of them goes on " + each.id() + ": " + kind);
            }
        }
        helper.succeed();
    }
}
