package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.blower.Blowers;
import com.reiko.cars.brakes.BrakeDesign;
import com.reiko.cars.car.CarType;
import com.reiko.cars.care.Skin;
import com.reiko.cars.composite.Composite;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.WindowFitting;
import com.reiko.cars.electric.ElectricDrive;
import com.reiko.cars.electric.ElectricDrive.Mode;
import com.reiko.cars.expedition.JerryCanItem;
import com.reiko.cars.fuel.TankShape;
import com.reiko.cars.gears.Cases;
import com.reiko.cars.glass.Glazing.Pane;
import com.reiko.cars.glass.Glazing;
import com.reiko.cars.glass.LampDesign;
import com.reiko.cars.glass.LampPreset;
import com.reiko.cars.glass.LampShapes;
import com.reiko.cars.glass.PanePreset;
import com.reiko.cars.hoist.EngineSwap;
import com.reiko.cars.logbook.Logbook.Kind;
import com.reiko.cars.network.SecurityPayload;
import com.reiko.cars.plan.Planner;
import com.reiko.cars.plating.Plating;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.security.Fob;
import com.reiko.cars.service.CarServicedEvent;
import com.reiko.cars.service.Plug;
import com.reiko.cars.service.Service;
import com.reiko.cars.setup.Alignment;
import com.reiko.cars.setup.Rack;
import com.reiko.cars.sheet.PanelShape;
import com.reiko.cars.sheet.Samples;
import com.reiko.cars.sheet.SheetMetal;
import com.reiko.cars.turbo.Sizes;
import com.reiko.cars.turbo.Turbos;
import com.reiko.cars.weather.Outside;
import com.reiko.cars.wheels.Balance;
import com.reiko.cars.wheels.Mounting;
import com.reiko.cars.wheels.RimDesign;
import com.reiko.cars.wheels.TireDesign;
import com.reiko.cars.workshop.Crane;
import com.reiko.cars.workshop.Drawers.Shelf;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Where one sort of custom car meets another: lowriders and ambulances, campers and pump racks, hybrids and spark plugs. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class TogetherGameTests {
    private static final String EMPTY = "empty";
    private static final String YARD = "yard";

    private TogetherGameTests() {
    }

    private static Build with(Build build, String... parts) {
        for (String id : parts) {
            CustomPart part = CustomParts.get(id);
            build = build.with(PartSlot.of(part.kind()).getFirst(), Fitted.tight(part));
        }
        return build;
    }

    private static boolean goes(CarType type, Build build, String id) {
        CustomPart part = CustomParts.get(id);
        PartSlot slot = PartSlot.of(part.kind()).getFirst();
        return FrameKind.of(type).takes(slot, part) && Assembly.refusal(FrameKind.of(type), build.without(slot), slot, part) == null;
    }

    /** What goes in the back of a car leaves room for what's there, whichever went in first. */
    @GameTest(template = EMPTY)
    public static void everythingSharesTheBack(GameTestHelper helper) {
        CarType van = CarType.VAN_FRAME;
        Build panel = with(Examples.of(van).without(PartSlot.SUBWOOFER).without(PartSlot.AMPLIFIER).without(PartSlot.ROOF_EXTRA), "rear_panel");
        String[][] clashes = {{"bed_platform", "pumps_double"}, {"bed_platform", "rescue_stretcher"}, {"bed_platform", "rescue_cell"}, {"kitchen_stove", "pumps_double"},
                {"kitchen_stove", "rescue_stretcher"}, {"bed_platform", "sub_single"}, {"pumps_double", "rescue_stretcher"}};
        for (String[] two : clashes) {
            check(helper, goes(van, panel, two[0]) && goes(van, panel, two[1]), two[0] + " and " + two[1] + " each go in an empty van");
            check(helper, !goes(van, with(panel, two[0]), two[1]) && !goes(van, with(panel, two[1]), two[0]), two[0] + " or " + two[1] + ", and not both");
        }
        check(helper, goes(van, with(panel, "bed_platform", "kitchen_stove"), "rescue_first_aid"), "a first aid locker's no trouble in a camper");
        // A lowrider can be an ambulance, but not with a truck's box on it.
        CarType low = CarType.LOWRIDER_FRAME;
        Build slammed = Examples.of(low);
        check(helper, goes(low, slammed, "lightbar_vee") && goes(low, slammed, "graphics_rescue") && goes(low, slammed, "siren_two_tone"), "lights and a siren go on a lowrider");
        for (CustomPart part : CustomParts.ALL) {
            check(helper, part.stat("truck") == 0.0F || !FrameKind.of(low).takes(PartSlot.of(part.kind()).getFirst(), part), part.id() + " on a lowrider");
        }
        helper.succeed();
    }

    /** A box, or a sign on the roof, counts when it's parked under another deck. */
    @GameTest(template = EMPTY)
    public static void whatsOnTheRoofCounts(GameTestHelper helper) {
        CustomCar car = (CustomCar) CarGameTests.car(helper, CarType.VAN_FRAME);
        car.setBuild(Examples.of(CarType.VAN_FRAME));
        double was = car.standsTall();
        Examples.Wild taco = Examples.home("taco_truck");
        CustomCar truck = (CustomCar) CarGameTests.car(helper, taco.type());
        truck.setBuild(taco.build());
        check(helper, truck.standsTall() > was + 0.5, "a taco on the roof: " + truck.standsTall() + " and a van: " + was);
        car.discard();
        truck.discard();
        helper.succeed();
    }

    /** With its engine stopped, a hybrid goes as well as ever on two dead spark plugs. */
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void silentEnginesDontMisfire(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Build hybrid = with(Examples.of(CarType.MIDSIZE_FRAME), "drive_front", "assist_axle", "hybrid_plugin");
        CustomCar car = WildGameTests.driven(helper, driver, CarType.MIDSIZE_FRAME, hybrid, 5.0, 1.0, 4.0);
        ElectricDrive drive = car.electricDrive();
        drive.setReserve(drive.capacity());
        helper.runAtTickTime(5, () -> car.setInput(true, false, false, false, false));
        helper.runAtTickTime(40, () -> run(helper, () -> leave(helper, driver), () -> {
            double fast = car.topSpeed();
            double quick = car.acceleration();
            car.setService(car.service().withPlug(0, new Plug(Plug.Kind.STOCK, 0.0F)).withPlug(1, new Plug(Plug.Kind.STOCK, 0.0F)));
            check(helper, drive.isSilent() && car.topSpeed() == fast && car.acceleration() == quick, "it's off on its motors, and doesn't need them");
            drive.setMode(Mode.SPORT);
        }));
        helper.runAtTickTime(50, () -> run(helper, () -> leave(helper, driver), () -> {
            double quick = car.acceleration();
            car.setService(Service.NEW);
            check(helper, !drive.isSilent() && quick < 0.95 * car.acceleration(), "with its engine running it does: " + quick + " of " + car.acceleration());
            leave(helper, driver);
            car.discard();
            helper.succeed();
        }));
    }

    /** With Terrain and Weather there, a tornado that would have a car off its wheels leaves it on a storage lift that's holding it. */
    @GameTest(template = YARD, skyAccess = true)
    public static void storageLiftsHoldOn(GameTestHelper helper) {
        if (!Outside.isInstalled()) {
            helper.succeed();
            return;
        }
        CustomCar car = (CustomCar) CarGameTests.car(helper, CarType.HIGHBOY_FRAME);
        car.setBuild(Examples.of(CarType.HIGHBOY_FRAME));
        Vec3 stood = car.position();
        var tornado = TheOtherMod.tornado(helper.getLevel(), stood.add(6.0, 0.0, 0.0), 5);
        double[] moved = new double[2];
        for (int i = 0; i < 2; i++) {
            for (int tick = 0; tick < 10; tick++) {
                car.setStored(i == 0 ? car.blockPosition() : null);
                car.tick();
            }
            moved[i] = car.position().subtract(stood).horizontalDistance(); // (it may settle a little first)
        }
        tornado.discard();
        car.discard();
        check(helper, moved[0] < 0.01 && moved[1] > 0.5, "how far it went, held and not: " + moved[0] + ", " + moved[1]);
        helper.succeed();
    }

    /** A job done on a car is in its logbook, by whoever did it. */
    @GameTest(template = EMPTY)
    public static void jobsGoInTheLogbook(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        CustomCar car = (CustomCar) CarGameTests.car(helper, CarType.HIGHBOY_FRAME);
        car.setBuild(Examples.of(CarType.HIGHBOY_FRAME));
        run(helper, () -> leave(helper, player), () -> {
            NeoForge.EVENT_BUS.post(new CarServicedEvent(car, player, Component.literal("Oil change")));
            long lines = car.log().book().lines().stream().filter(line -> line.kind() == Kind.SERVICE && line.what().getString().equals("Oil change") && line.who().equals(player.getGameProfile().getName())).count();
            check(helper, lines == 1, "one line in its logbook: " + car.log().book().lines());
        });
        leave(helper, player);
        car.discard();
        helper.succeed();
    }

    private static boolean fits(CarType type, Build build, PartSlot slot, Fitted fitted) {
        return FrameKind.of(type).takes(slot, fitted.part()) && Assembly.refusal(FrameKind.of(type), build.without(slot), slot, fitted.part()) == null;
    }

    private static final List<String> EXTRAS = List.of("alarm_pager", "immobilizer_tracker", "remote_start_long", "locks_deadbolt", "dashcam_dual", "screen_tower", "belts_tension",
            "airbag_curtains", "roofext_wedge", "snorkel_ram", "cans_spare", "water_tank_under", "drawers_slide");

    /** A truck with something of everything on it: a gearbox, a driveline and an axle somebody built, an engine computer, panels and wheels made by hand, an
     * alarm and a dash screen, belts and airbags, and a tent, a snorkel, cans, water and a kitchen for the trip. */
    private static Build everything(GameTestHelper helper) {
        Examples.Wild stump = Examples.geared("stump_puller");
        Build build = with(stump.build(), "roof_ribbed"); // (its own's too high for a tent)
        for (String id : EXTRAS) {
            CustomPart part = CustomParts.get(id);
            PartSlot slot = PartSlot.of(part.kind()).getFirst();
            check(helper, goes(stump.type(), build, id), id + " goes on: " + Assembly.refusal(FrameKind.of(stump.type()), build.without(slot), slot, part));
            build = build.with(slot, Fitted.tight(part));
        }
        for (PanelShape shape : List.of(Samples.bulge(SheetMetal.ALLOY), Samples.flares(SheetMetal.COPPER))) {
            Fitted panel = Fitted.tight(CustomParts.get(shape.panel.part)).withShape(shape);
            PartSlot slot = PartSlot.of(panel.part().kind()).getFirst();
            check(helper, fits(stump.type(), build, slot, panel), panel.part().id() + " goes on");
            build = build.with(slot, panel);
        }
        for (PartSlot slot : PartSlot.RIMS) {
            Fitted rim = Fitted.tight(CustomParts.get(RimDesign.PLAIN.part()).with(RimDesign.PLAIN)).withSetting(Balance.setting(20));
            build = build.without(slot.wheelmate());
            check(helper, fits(stump.type(), build, slot, rim), "a rim of its own");
            build = build.with(slot, rim);
            Fitted tire = Fitted.tight(CustomParts.get(TireDesign.PLAIN.part()).with(TireDesign.PLAIN));
            check(helper, fits(stump.type(), build, slot.wheelmate(), tire), "and a tire");
            build = build.with(slot.wheelmate(), tire);
        }
        return build;
    }

    /** All of it goes on one car, which runs, and comes back out of the world's files as it went in. */
    @GameTest(template = EMPTY)
    public static void oneCarTakesTheLot(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        CustomCar rig = (CustomCar) CarGameTests.car(helper, CarType.PICKUP_FRAME);
        run(helper, () -> leave(helper, player), () -> {
            Build build = everything(helper);
            for (String id : EXTRAS) { // (nor does what went on later crowd out what was there before it)
                check(helper, goes(CarType.PICKUP_FRAME, build, id), id + " with all the rest on");
            }
            rig.setBuild(build);
            rig.setOwner(player);
            rig.setFuel(rig.tankCapacity());
            rig.setCharge(1.0F);
            check(helper, rig.stats().canRun() && rig.canRun(), "it runs: " + rig.stats().problems);
            check(helper, rig.stats().train.hasBox() && rig.stats().train.hasAxle(), "through gears of its own");
            Fob.act(player, rig, SecurityPayload.CUT, 1);
            rig.trip().flood();
            check(helper, rig.security().isCut() && rig.trip().isFlooded() && rig.trip().creeps() == 0.0, "stopped from afar, its starter won't turn either");
            CompoundTag saved = rig.saveWithoutId(new CompoundTag());
            CustomCar again = (CustomCar) CarGameTests.car(helper, CarType.PICKUP_FRAME);
            again.load(saved);
            for (PartSlot slot : PartSlot.values()) {
                check(helper, build.has(slot) == again.build().has(slot) && (!build.has(slot) || build.get(slot).equals(again.build().get(slot))), slot + " is as it was: "
                        + build.get(slot) + ", " + again.build().get(slot));
            }
            check(helper, again.security().isCut() && again.trip().isFlooded(), "and so is what's wrong with it");
            Fob.act(player, again, SecurityPayload.CUT, 0);
            check(helper, again.trip().creeps() > 0.0, "let go, it creeps");
            again.discard();
        });
        leave(helper, player);
        rig.discard();
        helper.succeed();
    }

    /** Quads and the like don't drown, or take a truck's things; and a Jerry Can pours into one as it does into any car. */
    @GameTest(template = EMPTY)
    public static void toysTravelLight(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            for (CarType type : CarType.values()) {
                if (!type.isToy()) {
                    continue;
                }
                CustomCar toy = (CustomCar) CarGameTests.car(helper, type);
                toy.setBuild(Examples.of(type));
                check(helper, !toy.trip().mindsWater(), type + " doesn't mind a river");
                for (CustomPart part : CustomParts.ALL) {
                    PartKind.Group group = part.group();
                    boolean cars = group == PartKind.Group.EXPEDITION || group == PartKind.Group.SECURITY || group == PartKind.Group.ASSISTS || group == PartKind.Group.GEARS || group == PartKind.Group.TURBO || part.kind() == PartKind.ENGINE_COMPUTER
                            || part.kind() == PartKind.BELTS || part.kind() == PartKind.AIRBAGS || part.kind() == PartKind.DASH_SCREEN;
                    check(helper, !cars || PartSlot.of(part.kind()).stream().noneMatch(slot -> FrameKind.of(type).takes(slot, part)), part.id() + " on " + type);
                }
                toy.discard();
            }
            CustomCar quad = (CustomCar) CarGameTests.car(helper, CarType.UTILITY_QUAD_FRAME);
            quad.setBuild(Examples.of(CarType.UTILITY_QUAD_FRAME));
            quad.setOwner(player);
            quad.setFuel(0);
            ItemStack can = new ItemStack(ModItems.JERRY_CAN.get());
            JerryCanItem.handler(can).fill(new FluidStack(CarGameTests.bc("fuel_light"), 4000), IFluidHandler.FluidAction.EXECUTE);
            player.moveTo(quad.getX() - 1.5, quad.getY(), quad.getZ());
            player.setItemInHand(InteractionHand.MAIN_HAND, can);
            quad.interact(player, InteractionHand.MAIN_HAND);
            check(helper, quad.hasFuel(), "there's gas in it now: " + player.getMainHandItem());
            quad.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** A wheel is all of one sort: a car's, a motorcycle's or a quad's. */
    @GameTest(template = EMPTY)
    public static void wheelsKeepToTheirOwnSort(GameTestHelper helper) {
        String[][] sorts = {{"rim_steel", "tire_standard"}, {"rim_bike_mag", "tire_bike_street"}, {"rim_quad_beadlock", "tire_quad_mud"}};
        for (int rim = 0; rim < sorts.length; rim++) {
            for (int tire = 0; tire < sorts.length; tire++) {
                Component no = Mounting.refusal(CustomParts.get(sorts[rim][0]), CustomParts.get(sorts[tire][1]));
                check(helper, (no == null) == (rim == tire), sorts[tire][1] + " on " + sorts[rim][0] + ": " + no);
            }
        }
        helper.succeed();
    }

    /** A frame of somebody's own takes springs, shocks and bars and lines up, has its metal plated and its paint coated, and keeps all of it. */
    @GameTest(template = EMPTY)
    public static void ownFramesTakeItAll(GameTestHelper helper) {
        for (Examples.Wild own : Examples.own()) {
            FrameKind frame = FrameKind.of(own.build().work().form().design(), own.type());
            Build build = own.build();
            Plating plating = new Plating(Plating.Metal.CHROME, Plating.Sheen.MIRROR, 97, 96, Plating.Metal.GOLD, null);
            for (String id : List.of("suspension_arms", "springs_race", "shocks_race", "sway_bar_blade", "steering_ratio")) {
                CustomPart part = CustomParts.get(id);
                for (PartSlot slot : PartSlot.of(part.kind())) {
                    Component no = Assembly.refusal(frame, build.without(slot), slot, part);
                    check(helper, frame.takes(slot, part) && no == null, id + " on " + own.id() + ": " + no);
                    Fitted fitted = Fitted.tight(part).withPlating(plating);
                    check(helper, fitted.plating() != null, id + " can be plated");
                    build = build.with(slot, fitted);
                }
            }
            CustomCar car = (CustomCar) CarGameTests.car(helper, own.type());
            car.setBuild(build);
            Alignment.What lean = Alignment.What.CAMBER_LEFT;
            int most = Math.max(-25, Alignment.least(build.part(PartSlot.FRONT_SUSPENSION), lean));
            check(helper, Rack.isSettable(car, true) && Rack.isSettable(car, false), own.id() + " can be lined up");
            car.setBuild(Rack.set(car, true, lean, most, true));
            check(helper, !car.stats().handling.isPlain() && car.stats().handling.cornering > 0.5, own.id() + " corners as it's set: " + car.stats().handling.cornering);
            Fitted arms = car.build().get(PartSlot.FRONT_SUSPENSION);
            check(helper, arms.align().get(lean) == most && plating.equals(arms.plating()), "lining it up leaves the plating on: " + arms);
            check(helper, arms.withPlating(null).align().equals(arms.align()) && arms.withBolts(1).align().equals(arms.align()) && arms.withBolts(1).plating() != null, "and the other way round");
            ByteBuf buffer = Unpooled.buffer();
            Fitted.STREAM_CODEC.encode(buffer, arms);
            check(helper, Fitted.STREAM_CODEC.decode(buffer).equals(arms) && buffer.readableBytes() == 0, "sent whole");
            // Its paint: patches on the body as it was drawn, not on the car the panels come from.
            Skin skin = Skin.of(car);
            check(helper, skin != null && skin.count() >= 6, own.id() + " has paint to look after");
            float wide = 0.0F;
            for (int i = 0; i < Skin.PATCHES; i++) {
                if (skin.has(i)) {
                    float[] at = skin.at(i);
                    wide = Math.max(wide, Math.abs(at[0]));
                    check(helper, Math.abs(at[0]) <= car.across() * 8.0F + 3.0F && Math.abs(at[2]) <= car.length() * 8.0F + 6.0F && at[1] < car.tall() * 16.0F + 3.0F,
                            own.id() + "'s patch " + i + " is on it: " + at[0] + ", " + at[1] + ", " + at[2] + " of " + car.across() + ", " + car.tall() + ", " + car.length());
                }
            }
            check(helper, wide > frame.width * 0.6F, own.id() + "'s sides are where they are: " + wide + " of " + frame.width);
            CompoundTag saved = car.saveWithoutId(new CompoundTag());
            CustomCar again = (CustomCar) CarGameTests.car(helper, own.type());
            again.load(saved);
            check(helper, again.build().equals(car.build()) && again.frame().length() == car.frame().length(), own.id() + " comes back as it went");
            again.discard();
            car.discard();
        }
        helper.succeed();
    }

    /** Lights and windows somebody's made fit a body somebody's drawn: the lights in its nose and tail, wherever those are, and the windows in its own doors and roof; and a plated door takes one too. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void ownFramesTakeLightsAndGlass(GameTestHelper helper) {
        int doors = 0;
        int roofs = 0;
        Pane porthole = GlassGameTests.pane(PanePreset.PORTHOLE);
        Pane sunroof = GlassGameTests.pane(PanePreset.SUNROOF);
        List<String> without = new ArrayList<>();
        Map<String, PartMesh> cut = new HashMap<>();
        for (Examples.Wild own : Examples.own()) {
            FrameKind frame = FrameKind.of(own.build().work().form().design(), own.type());
            Build build = own.build().without(PartSlot.ROOF_EXTRA);
            for (LampPreset preset : LampPreset.values()) {
                LampDesign design = preset.design;
                PartSlot slot = design.rear ? PartSlot.TAILLIGHTS : PartSlot.HEADLIGHTS;
                if (!build.has(slot)) {
                    continue;
                }
                Component no = Assembly.refusal(frame, build.without(slot), slot, GlassGameTests.part(design));
                check(helper, no == null, preset + " goes on " + own.id() + ": " + (no == null ? "" : no.getString()));
                Layout before = Layout.of(frame, build.with(slot, Fitted.tight(CustomParts.get(design.rear ? "taillights_round" : "lights_round"))));
                Layout after = Layout.of(frame, build.with(slot, Fitted.tight(GlassGameTests.part(design))));
                float[] was = GlassGameTests.box(before, slot);
                float[] now = GlassGameTests.box(after, slot);
                check(helper, Math.abs(was[0] - now[0]) < 5.5F && Math.abs(was[1] - now[1]) < 4.0F && Math.abs(was[2] - now[2]) < 4.0F,
                        preset + " of " + own.id() + " is where its lights go: " + Arrays.toString(was) + ", " + Arrays.toString(now));
                // Its glow's where its lenses are, too.
                for (Layout.Source source : after.sources(slot)) {
                    Layout.Piece piece = source.piece();
                    float near = Float.MAX_VALUE;
                    for (LampShapes.Spot spot : LampShapes.spots(design, piece.mesh.model)) {
                        float[] at = piece.fitted(spot.x(), spot.y(), spot.z());
                        for (int face = 0; face < piece.mesh.faces; face++) {
                            if (piece.mesh.bone(face) == PartMesh.LENS) {
                                int c = face * 12;
                                near = Math.min(near, (float) Math.sqrt((piece.mesh.corners[c] - at[0]) * (piece.mesh.corners[c] - at[0])
                                        + (piece.mesh.corners[c + 1] - at[1]) * (piece.mesh.corners[c + 1] - at[1]) + (piece.mesh.corners[c + 2] - at[2]) * (piece.mesh.corners[c + 2] - at[2])));
                            }
                        }
                    }
                    check(helper, near < 2.5F, preset + " of " + own.id() + " glows " + near + " from its lens");
                }
            }
            if (build.has(PartSlot.DOOR_FR) && Glazing.cuts(build.part(PartSlot.DOOR_FR))) {
                Plating gold = new Plating(Plating.Metal.GOLD, Plating.Sheen.MIRROR, 96, 95, null, null);
                for (PartSlot slot : List.of(PartSlot.DOOR_FL, PartSlot.DOOR_FR)) {
                    build = build.with(slot, build.get(slot).withPlating(gold));
                }
                Layout layout = Layout.of(frame, build);
                WindowFitting.Spot spot = GlassGameTests.door(layout, frame, porthole);
                if (spot == null || spot.no() != null) {
                    without.add(own.id() + " door " + (spot == null ? null : spot.slot() + " " + spot.no()));
                } else {
                    build = GlassGameTests.goesIn(helper, own.type(), frame, build, spot, porthole);
                    Fitted door = build.get(spot.slot());
                    check(helper, gold.equals(door.plating()) && door.glazing() != null && door.withPlating(null).glazing() != null && door.withGlazing(null).plating() != null, "it's gold with a window in it: " + door);
                    ByteBuf buffer = Unpooled.buffer();
                    Fitted.STREAM_CODEC.encode(buffer, door);
                    check(helper, Fitted.STREAM_CODEC.decode(buffer).equals(door) && buffer.readableBytes() == 0, "sent whole");
                    // (A door off the same sort of car that's another shape here has a window of its own.)
                    PartMesh mesh = Layout.of(frame, build).sources(spot.slot()).getFirst().piece().mesh;
                    for (Map.Entry<String, PartMesh> other : cut.entrySet()) {
                        check(helper, other.getValue() != mesh && !other.getValue().key().equals(mesh.key()), own.id() + " doesn't have the door of " + other.getKey());
                    }
                    cut.put(own.id(), mesh);
                    doors++;
                }
            }
            Fitted hard = Fitted.tight(CustomParts.get("roof_hard"));
            if (build.has(PartSlot.ROOF) && Assembly.refusal(frame, build.without(PartSlot.ROOF), PartSlot.ROOF, hard.part()) == null) {
                build = build.with(PartSlot.ROOF, hard);
                WindowFitting.Spot spot = GlassGameTests.roof(Layout.of(frame, build), frame, sunroof);
                if (spot == null || spot.no() != null) {
                    without.add(own.id() + " roof " + (spot == null ? null : spot.slot() + " " + spot.no()));
                } else {
                    build = GlassGameTests.goesIn(helper, own.type(), frame, build, spot, sunroof);
                    check(helper, build.get(spot.slot()).glazing().opens(), "a sunroof on " + own.id() + " opens");
                    roofs++;
                }
            }
            CustomCar car = (CustomCar) CarGameTests.car(helper, own.type());
            car.setBuild(build);
            CustomCar again = (CustomCar) CarGameTests.car(helper, own.type());
            again.load(car.saveWithoutId(new CompoundTag()));
            check(helper, again.build().equals(car.build()), own.id() + " comes back with its glass in");
            again.discard();
            car.discard();
        }
        check(helper, doors >= 3 && roofs >= 3 && without.size() <= 1, doors + " doors and " + roofs + " roofs, but not " + without);
        helper.succeed();
    }

    /** What helps with the driving is where it should be on a body somebody's drawn: its sensors in the bumpers, its radar in the nose, and the rest up in the cabin. */
    @GameTest(template = EMPTY)
    public static void ownFramesHaveEyes(GameTestHelper helper) {
        for (Examples.Wild own : Examples.own()) {
            FrameKind frame = FrameKind.of(own.build().work().form().design(), own.type());
            Build build = with(own.build(), "park_valet", "cruise_radar_long", "lane_keeping", "summon_smart");
            Layout layout = Layout.of(frame, build);
            int eyes = 0;
            for (Layout.Piece piece : layout.pieces) {
                if (piece.slot == PartSlot.PARK_ASSIST && piece.mesh.toString().endsWith("eye")) {
                    // As far forward (or back) as the bumper is, just there.
                    float[] at = layout.point(piece, 0.0F, 0.0F, 0.0F);
                    float end = 0.0F;
                    float[] corner = new float[3];
                    for (Layout.Piece bumper : layout.pieces) {
                        if (bumper.slot == (at[2] < 0.0F ? PartSlot.FRONT_BUMPER : PartSlot.REAR_BUMPER)) {
                            for (int i = 0; i < bumper.mesh.faces * 4; i++) {
                                layout.corner(bumper, i / 4, i % 4, corner);
                                if (Math.abs(corner[0] - at[0]) < 4.0F && Math.abs(corner[1] - at[1]) < 3.0F) {
                                    end = Math.max(end, Math.abs(corner[2]));
                                }
                            }
                        }
                    }
                    check(helper, end == 0.0F || Math.abs(Math.abs(at[2]) - end) < 2.2F, own.id() + ": a sensor at " + at[0] + ", " + at[1] + ", " + at[2] + ", and its bumper out to " + end);
                    eyes++;
                } else if (piece.slot == PartSlot.SUMMON || piece.slot == PartSlot.LANE_CAMERA || piece.slot == PartSlot.CRUISE_CONTROL) {
                    float[] at = layout.point(piece, 0.0F, 0.0F, 0.0F);
                    boolean nose = piece.mesh.toString().endsWith("nose");
                    check(helper, nose ? at[2] < frame.frontAxle : at[2] > frame.cowl - 1.0F && at[2] < frame.bulkhead - 4.0F && at[1] > frame.floor,
                            own.id() + "'s " + piece.slot + " is at " + at[0] + ", " + at[1] + ", " + at[2]);
                }
            }
            check(helper, eyes == 8, own.id() + " has all its sensors: " + eyes);
        }
        helper.succeed();
    }

    /** Bodies somebody's drawn come in carbon fiber too, windows cut in them and all; and what's made of it is weighed as that. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void ownFramesComeInCarbon(GameTestHelper helper) {
        Pane porthole = GlassGameTests.pane(PanePreset.PORTHOLE);
        int doors = 0;
        for (Examples.Wild own : Examples.own()) {
            FrameKind frame = FrameKind.of(own.build().work().form().design(), own.type());
            Build steel = own.build();
            Build build = steel;
            int panels = 0;
            for (PartSlot slot : steel.slots()) {
                Fitted made = steel.get(slot).withComposite(Composite.CARBON);
                if (made.composite() != null) {
                    build = build.with(slot, made);
                    panels++;
                }
            }
            check(helper, panels >= 3 && new BuildStats(frame, build).mass < new BuildStats(frame, steel).mass - 20.0, own.id() + " is lighter in carbon: " + panels + " panels, "
                    + new BuildStats(frame, steel).mass + " to " + new BuildStats(frame, build).mass);
            // It's the same shape: only what it's made of is another.
            for (PartSlot slot : steel.slots()) {
                List<Layout.Piece> before = Layout.of(frame, steel).pieces(slot, steel.get(slot));
                List<Layout.Piece> after = Layout.of(frame, build).pieces(slot, build.get(slot));
                check(helper, before.stream().map(piece -> piece.mesh.key()).toList().equals(after.stream().map(piece -> piece.mesh.key()).toList()), own.id() + "'s " + slot + " keeps its shape");
            }
            if (build.has(PartSlot.DOOR_FR) && build.get(PartSlot.DOOR_FR).composite() != null && Glazing.cuts(build.part(PartSlot.DOOR_FR))) {
                WindowFitting.Spot spot = GlassGameTests.door(Layout.of(frame, build), frame, porthole);
                if (spot != null && spot.no() == null) {
                    build = GlassGameTests.goesIn(helper, own.type(), frame, build, spot, porthole);
                    Fitted door = build.get(spot.slot());
                    check(helper, door.composite() != null && door.isWoven() && door.glazing() != null, "a window in a carbon door: " + door);
                    ByteBuf buffer = Unpooled.buffer();
                    Fitted.STREAM_CODEC.encode(buffer, door);
                    check(helper, Fitted.STREAM_CODEC.decode(buffer).equals(door) && buffer.readableBytes() == 0, "sent whole");
                    check(helper, com.reiko.cars.custom.CustomPartItem.fitted(com.reiko.cars.custom.CustomPartItem.stack(door), door.bolts()).equals(door), "and it comes off as it is");
                    doors++;
                }
            }
            CustomCar car = (CustomCar) CarGameTests.car(helper, own.type());
            car.setBuild(build);
            CustomCar again = (CustomCar) CarGameTests.car(helper, own.type());
            again.load(car.saveWithoutId(new CompoundTag()));
            check(helper, again.build().equals(car.build()), own.id() + " comes back as it went");
            again.discard();
            car.discard();
        }
        check(helper, doors >= 3, doors + " carbon doors with a window");
        helper.succeed();
    }

    /** {@code build} with every panel that can be laid up in carbon fiber made of that. */
    private static Build light(Build build) {
        for (PartSlot slot : build.slots()) {
            Fitted made = build.get(slot).withComposite(Composite.CARBON);
            build = made.composite() == null ? build : build.with(slot, made);
        }
        return build;
    }

    /** What's done to a car's body is nothing to its turbo or its brakes: in carbon fiber, those that were made for one or the other are as strong as they were, and quicker for it. */
    @GameTest(template = EMPTY)
    public static void lightCarsBlowAndStop(GameTestHelper helper) {
        List<Examples.Wild> all = new ArrayList<>(Examples.blown());
        all.addAll(Examples.braked());
        all.addAll(Examples.fed());
        all.addAll(Examples.sprayed());
        all.addAll(Examples.cooled());
        for (Examples.Wild each : all) {
            FrameKind frame = FrameKind.of(each.type());
            BuildStats steel = new BuildStats(frame, each.build());
            BuildStats carbon = new BuildStats(frame, light(each.build()));
            check(helper, carbon.canRun() && carbon.problems.isEmpty(), each.id() + " runs in carbon: " + carbon.problems);
            check(helper, carbon.mass < steel.mass - 20.0 && carbon.acceleration >= steel.acceleration, each.id() + " is lighter, and gets away as quick or quicker: " + steel.mass + " to " + carbon.mass + ", " + steel.acceleration
                    + " to " + carbon.acceleration);
            check(helper, Math.abs(carbon.horsepower - steel.horsepower) < 1.0E-6, each.id() + " is as strong: " + steel.horsepower + " to " + carbon.horsepower);
            check(helper, (carbon.engine.turbo == null) == (steel.engine.turbo == null) && (steel.engine.turbo == null || carbon.engine.turbo.lag == steel.engine.turbo.lag && carbon.engine.turbo.most == steel.engine.turbo.most),
                    each.id() + "'s turbo doesn't know");
            check(helper, carbon.stopping.own == steel.stopping.own && carbon.braking >= steel.braking && (!steel.stopping.own || Math.abs(carbon.stopping.stepsOff(1.0)) <= 1), each.id() + " stops as well, and is still set right: "
                    + steel.braking + " to " + carbon.braking + ", " + carbon.stopping.stepsOff(1.0));
        }
        helper.succeed();
    }

    /** Turbos and brakes of somebody's own go on frames of somebody's own: there's somewhere for all of it, the pipes stay under a hood however long it's drawn, and discs are inside their wheels. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void ownFramesBlowAndStop(GameTestHelper helper) {
        int blown = 0;
        CustomPart brake = CustomParts.get("brake_handmade").with(BrakeDesign.Preset.CERAMICS.design);
        for (Examples.Wild own : Examples.own()) {
            FrameKind frame = FrameKind.of(own.build().work().form().design(), own.type());
            for (String core : new String[] {"turbocore_twin", "turbocore_single", "turbocore_heavy"}) {
                Fitted turbo = Cases.with(CustomParts.get(core), Grade.STOCK);
                Build build = own.build().without(PartSlot.BOOST);
                Component no = Assembly.refusal(frame, build.without(PartSlot.HOOD), PartSlot.BOOST, turbo);
                if (no != null) {
                    continue;
                }
                blown++;
                double wheels = core.equals("turbocore_heavy") ? 90 : core.equals("turbocore_twin") ? 48 : 60;
                build = with(build, "hood_flat").with(PartSlot.BOOST, Turbos.sized(turbo, wheels - 6, wheels, Sizes.Balanced.GOOD, 0))
                        .with(PartSlot.CHARGE_PIPES, Turbos.sized(Fitted.tight(CustomParts.get("chargepipe_steel")), 3.0)).with(PartSlot.INTERCOOLER, Fitted.tight(CustomParts.get("intercooler_front")))
                        .with(PartSlot.BLOW_OFF, Fitted.tight(CustomParts.get("blowoff_vented")));
                Layout layout = Layout.of(frame, build);
                for (PartSlot slot : List.of(PartSlot.BOOST, PartSlot.CHARGE_PIPES, PartSlot.INTERCOOLER, PartSlot.BLOW_OFF)) {
                    List<Layout.Piece> pieces = layout.pieces(slot, build.part(slot));
                    check(helper, !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 0), core + "'s " + slot + " is on " + own.id());
                    float out = frame.places("engine").getFirst().turned() ? 0.0F : TurboGameTests.pokes(layout.pieces(PartSlot.HOOD, build.part(PartSlot.HOOD)), pieces);
                    check(helper, slot == PartSlot.INTERCOOLER || out < 0.25F, core + "'s " + slot + " sticks out of the hood of " + own.id() + " by " + out);
                }
                check(helper, new BuildStats(frame, build).canRun(), own.id() + " runs with a " + core + ": " + new BuildStats(frame, build).problems);
            }
            for (int i = 0; i < 4; i++) {
                PartSlot slot = PartSlot.BRAKES.get(i);
                Component no = Assembly.refusal(frame, own.build().without(PartSlot.TIRES.get(i)).without(PartSlot.RIMS.get(i)).without(slot), slot, brake);
                check(helper, no == null, own.id() + " takes brakes of its own: " + (no == null ? "" : no.getString()));
            }
            Build build = own.build();
            for (PartSlot slot : PartSlot.BRAKES) {
                build = build.with(slot, Fitted.tight(brake));
            }
            Layout layout = Layout.of(frame, build);
            for (int i = 0; i < 4; i++) {
                float[] disc = GlassGameTests.box(layout, PartSlot.BRAKES.get(i));
                float[] rim = GlassGameTests.box(layout, PartSlot.RIMS.get(i));
                check(helper, disc[0] <= rim[0] && Math.abs(disc[1] - rim[1]) < 0.5F && Math.abs(disc[2] - rim[2]) < 0.5F, own.id() + "'s disc " + i + " is in its wheel: " + Arrays.toString(disc) + ", " + Arrays.toString(rim));
            }
            check(helper, new BuildStats(frame, build).stopping.own, own.id() + " stops on them");
        }
        check(helper, blown >= 12, "turbos go on in that many ways: " + blown);
        helper.succeed();
    }

    /** The one with everything that can be made by hand is whole, runs, goes together piece by piece, fits on a plan, and stays what it is wherever it goes. */
    @GameTest(template = EMPTY)
    public static void oneCarIsAllByHand(GameTestHelper helper) {
        check(helper, Examples.handmade().size() == 1, "one of them");
        for (Examples.Wild each : Examples.handmade()) {
            Build build = each.build();
            FrameKind frame = FrameKind.of(build.work().form().design(), each.type());
            BuildStats stats = new BuildStats(frame, build);
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            check(helper, stats.engine.turbo != null && stats.stopping.own && stats.train.hasBox() && stats.train.hasAxle(), each.id() + " has a turbo, brakes and gears of its own");
            check(helper, stats.engine.risk() == null && stats.engine.knock < 1.0 && stats.engine.turbo.spin < 1.0 && stats.engine.turbo.most < stats.engine.plumbing.bursts(), each.id() + " is in no danger: "
                    + stats.engine.risk() + ", " + stats.engine.knock + ", " + stats.engine.turbo.spin + ", " + stats.engine.turbo.most);
            check(helper, Math.abs(stats.stopping.stepsOff(1.0)) <= 1, each.id() + " is set right: " + stats.stopping.stepsOff(1.0));
            check(helper, build.slots().stream().filter(slot -> build.get(slot).composite() != null).count() >= 8, each.id() + " is carbon all over");
            // Put together from nothing, in whatever order it goes.
            Build put = Build.EMPTY.withWork(build.work());
            List<PartSlot> left = new ArrayList<>(build.slots());
            left.remove(PartSlot.HOOD);
            left.add(PartSlot.HOOD); // (that's shut last)
            for (boolean more = true; more && !left.isEmpty(); ) {
                more = false;
                for (PartSlot slot : List.copyOf(left)) {
                    if (Assembly.refusal(frame, put, slot, build.get(slot)) == null) {
                        put = put.with(slot, build.get(slot));
                        left.remove(slot);
                        more = true;
                    }
                }
            }
            Build had = put;
            check(helper, left.isEmpty(), each.id() + " takes all of it but " + left.stream().map(slot -> slot + ": " + Assembly.refusal(frame, had, slot, build.get(slot)).getString()).toList());
            for (PartSlot slot : build.slots()) {
                Fitted fitted = build.get(slot);
                Fitted off = com.reiko.cars.custom.CustomPartItem.fitted(com.reiko.cars.custom.CustomPartItem.stack(fitted), fitted.bolts());
                check(helper, (fitted.composite() == null ? off.withColor(fitted.color()) : off).equals(fitted), slot + " comes off as it was: " + fitted + ", " + off); // (what can't be painted forgets the car's color)
            }
            Blueprint plan = new Blueprint("", "", each.type(), build, each.color(), com.reiko.cars.tuning.Livery.PLAIN);
            Blueprint.Reading read = Blueprint.read(plan.code());
            check(helper, plan.code().length() < Blueprint.LONGEST_CODE && read.blueprint() != null, each.id() + "'s code, of " + plan.code().length() + " letters: " + read);
            ByteBuf buffer = Unpooled.buffer();
            Build.STREAM_CODEC.encode(buffer, build);
            int bytes = buffer.readableBytes();
            check(helper, Build.STREAM_CODEC.decode(buffer).equals(build) && buffer.readableBytes() == 0, each.id() + " gets sent whole");
            CustomCar car = (CustomCar) CarGameTests.car(helper, each.type());
            car.setBuild(build);
            CompoundTag saved = car.saveWithoutId(new CompoundTag());
            CustomCar again = (CustomCar) CarGameTests.car(helper, each.type());
            again.load(saved);
            check(helper, again.build().equals(car.build()), each.id() + " comes back as it went");
            ReikoCars.LOGGER.info("{}: {} hp, {} kg, 0-60 like {}, {} parts, a code of {} letters, {} bytes to send, {} saved", each.id(), Math.round(stats.horsepower), Math.round(stats.mass), stats.acceleration, build.slots().size(),
                    plan.code().length(), bytes, saved.sizeInBytes());
            again.discard();
            car.discard();
        }
        helper.succeed();
    }

    /**
     * A truck with a workshop on it knows what to do with all the rest: it has a drawer for each thing there is to lay up, bolt on or stop with, its crane lifts a car
     * that's handmade all through, and takes its engine out with the turbo that was built for it still on, once the pipes from that are off; and what comes out of its
     * drawers is what went in.
     */
    @GameTest(template = ServiceTruckGameTests.LOT, skyAccess = true)
    public static void serviceTrucksKnowTheRest(GameTestHelper helper) {
        ServerPlayer player = ServiceTruckGameTests.mechanic(helper, ServiceTruckGameTests.X - 1.2, ServiceTruckGameTests.Z - 5.0);
        CustomCar truck = ServiceTruckGameTests.truck(helper, player, "field_mechanic");
        run(helper, () -> leave(helper, player), () -> {
            Object[][] all = {{ModItems.CARBON_CLOTH.get(), Shelf.BODY}, {ModItems.EPOXY_RESIN.get(), Shelf.BODY}, {ModItems.PANEL_MOLD.get(), Shelf.BODY}, {ModItems.PATCH_KIT.get(), Shelf.TOOLS},
                    {ModItems.customPart(CustomParts.get("turbocore_single")), Shelf.ENGINE}, {ModItems.customPart(CustomParts.get("chargepipe_steel")), Shelf.ENGINE},
                    {ModItems.customPart(CustomParts.get("turbinewheel_nickel")), Shelf.ENGINE}, {ModItems.customPart(CustomParts.get("brake_handmade")), Shelf.WHEELS},
                    {ModItems.customPart(CustomParts.get("bias_knob")), Shelf.WHEELS}, {ModItems.customPart(CustomParts.get("crane_davit")), Shelf.BODY}};
            for (Object[] each : all) {
                ItemStack stack = new ItemStack((net.minecraft.world.item.Item) each[0]);
                check(helper, Shelf.of(stack) == each[1], stack + " goes with " + Shelf.of(stack));
            }
            Examples.Wild made = Examples.handmade().getFirst();
            FrameKind frame = FrameKind.of(made.build().work().form().design(), made.type());
            Build build = made.build().without(PartSlot.HOOD).without(PartSlot.EXHAUST).without(PartSlot.EXHAUST_TIPS).without(PartSlot.DRIVETRAIN);
            build = build.with(PartSlot.ENGINE, build.get(PartSlot.ENGINE).withBolts(0));
            CustomCar car = (CustomCar) CarGameTests.vehicle(helper, made.type(), ServiceTruckGameTests.X - 0.6, ServiceTruckGameTests.Z - truck.length() / 2.0 - frame.length() / 2.0 - 0.3);
            car.setBuild(build);
            car.setOwner(player);
            Crane crane = truck.workshop().crane;
            check(helper, crane.refusalToLift(player, car) == null, "it lifts all of it: " + crane.refusalToLift(player, car));
            Component stuck = EngineSwap.stuck(car.workpiece(), player);
            check(helper, stuck != null && stuck.getString().contains("Charge Pipes"), "its engine's held by its pipes: " + stuck);
            car.setBuild(build.without(PartSlot.BLOW_OFF).without(PartSlot.INTERCOOLER).without(PartSlot.CHARGE_PIPES));
            check(helper, EngineSwap.stuck(car.workpiece(), player) == null, "and by nothing else: " + EngineSwap.stuck(car.workpiece(), player));
            ServiceTruckGameTests.use(player, truck, PartSlot.CRANE, false);
            check(helper, crane.refusal(player, car, false) == null, "so it goes on the hook: " + crane.refusal(player, car, false));
            crane.hook(player, car, net.minecraft.core.BlockPos.ZERO, false);
            Fitted turbo = build.get(PartSlot.BOOST);
            check(helper, truck.rigging().hasEngine() && !car.build().has(PartSlot.BOOST) && turbo.equals(truck.rigging().engine().get(PartSlot.BOOST)), "out it comes, turbo and all: " + truck.rigging().engine());
            ServiceTruckGameTests.use(player, truck, PartSlot.CRANE, true);
            check(helper, truck.rigging().isStowed(), "and into the drawers");
            List<Fitted> kept = new ArrayList<>();
            for (int slot = 0; slot < truck.storageRows() * 9; slot++) {
                ItemStack stack = truck.bed().getItem(slot);
                if (com.reiko.cars.custom.CustomPartItem.of(stack) != null) {
                    kept.add(com.reiko.cars.custom.CustomPartItem.fitted(stack, turbo.bolts()).withColor(turbo.color()));
                }
            }
            check(helper, kept.contains(turbo), "where it's still what it was: " + kept.size());
            car.discard();
        });
        truck.discard();
        leave(helper, player);
        helper.succeed();
    }

    /** Service trucks come in fiberglass, as they do out there; and go and stop on what's made by hand as well as any. */
    @GameTest(template = EMPTY)
    public static void serviceTrucksTakeTheRest(GameTestHelper helper) {
        for (Examples.Wild each : Examples.service()) {
            FrameKind frame = FrameKind.of(each.type());
            Build build = each.build();
            BuildStats before = new BuildStats(frame, build);
            int panels = 0;
            for (PartSlot slot : build.slots()) {
                Fitted made = build.get(slot).withComposite(Composite.FIBERGLASS);
                if (made.composite() != null) {
                    check(helper, Layout.of(frame, build).pieces(slot, build.get(slot)).stream().map(piece -> piece.mesh.key()).toList()
                            .equals(Layout.of(frame, build.with(slot, made)).pieces(slot, made).stream().map(piece -> piece.mesh.key()).toList()), each.id() + "'s " + slot + " keeps its shape");
                    build = build.with(slot, made);
                    panels++;
                }
            }
            CustomPart brake = CustomParts.get("brake_handmade").with(BrakeDesign.Preset.BIG_RED.design);
            for (PartSlot slot : PartSlot.BRAKES) {
                check(helper, frame.takes(slot, brake), each.id() + " takes brakes of its own");
                build = build.with(slot, Fitted.tight(brake));
            }
            check(helper, build.get(PartSlot.REAR_BODY).composite() != null && panels >= 3, each.id() + "'s service body comes in fiberglass, and so do its panels: " + panels);
            // (Little wheels only choke an engine as big as a truck's.)
            Fitted turbo = Turbos.sized(Cases.with(CustomParts.get("turbocore_heavy"), Grade.STOCK), 84, 90, Sizes.Balanced.GOOD, 0);
            Component no = Assembly.refusal(frame, build.without(PartSlot.BOOST).without(PartSlot.HOOD), PartSlot.BOOST, turbo);
            check(helper, no == null, each.id() + " takes a turbo: " + (no == null ? "" : no.getString()));
            build = build.with(PartSlot.BOOST, turbo).with(PartSlot.CHARGE_PIPES, Fitted.tight(CustomParts.get("chargepipe_steel")));
            BuildStats after = new BuildStats(frame, build);
            check(helper, after.canRun() && after.storageRows == before.storageRows && after.mass < before.mass && after.stopping.own && after.horsepower > before.horsepower, each.id() + " is as good a workshop, lighter and quicker: "
                    + before.mass + " to " + after.mass + ", " + before.horsepower + " to " + after.horsepower + ", " + before.storageRows + " to " + after.storageRows + ", " + after.problems);
        }
        helper.succeed();
    }

    /** How far {@code pieces} reach each way, as the frame's drawn: {least x, y, z, most x, y, z}. */
    private static float[] reach(List<Layout.Piece> pieces) {
        float[] out = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        for (Layout.Piece piece : pieces) {
            for (int i = 0; i < piece.mesh.corners.length; i += 3) {
                float[] at = piece.raw(piece.mesh.corners[i], piece.mesh.corners[i + 1], piece.mesh.corners[i + 2]);
                for (int k = 0; k < 3; k++) {
                    out[k] = Math.min(out[k], at[k]);
                    out[k + 3] = Math.max(out[k + 3], at[k]);
                }
            }
        }
        return out;
    }

    private static String numbers(float[] all) {
        StringBuilder out = new StringBuilder();
        for (float each : all) {
            out.append(Math.round(each * 10.0F) / 10.0F).append(' ');
        }
        return out.toString();
    }

    /** Whatever feeds an engine stands on whatever supercharger's on top of it, its fuel gets up there, and the two of them drive. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void carburetorsStandOnSuperchargers(GameTestHelper helper) {
        List<CustomPart> blowers = CustomParts.of(PartKind.BOOST).stream().filter(CustomPart::isBlowerCase).toList();
        List<CustomPart> feeds = CustomParts.of(PartKind.INTAKE).stream().filter(CustomPart::isFuelCase).toList();
        check(helper, blowers.size() == 4 && feeds.size() >= 9, "all of them: " + blowers + ", " + feeds);
        int stood = 0;
        for (CarType type : List.of(CarType.CRUISER_FRAME, CarType.HOT_ROD_FRAME, CarType.PICKUP_FRAME)) {
            FrameKind frame = FrameKind.of(type);
            Build bare = Planner.fit(frame, Planner.without(frame, Examples.of(type), List.of(PartSlot.HOOD, PartSlot.BOOST)).build(), List.of(PartSlot.ENGINE), CustomParts.get("engine_v8"), Grade.STOCK, 0).build();
            for (CustomPart blower : blowers) {
                for (CustomPart feed : feeds) {
                    if (!frame.takes(PartSlot.INTAKE, feed) || Assembly.refusal(frame, bare.without(PartSlot.INTAKE), PartSlot.INTAKE, com.reiko.cars.custom.Engines.stock(feed, Grade.STOCK)) != null) {
                        continue; // (it's for a diesel)
                    }
                    String both = feed.id() + " on " + blower.id() + " in a " + type.id();
                    Planner.Try first = Planner.fit(frame, bare, List.of(PartSlot.BOOST), blower, Grade.STOCK, 0);
                    Planner.Try tried = Planner.fit(frame, first.build(), List.of(PartSlot.INTAKE), feed, Grade.STOCK, 0);
                    Planner.Try lines = Planner.fit(frame, tried.build(), List.of(PartSlot.FUEL_LINES), CustomParts.get("fuelline_braided"), Grade.STOCK, 0);
                    check(helper, first.fits() && tried.fits() && lines.fits() && lines.build().has(PartSlot.BOOST, blower.id()) && lines.build().has(PartSlot.INTAKE, feed.id()), both + " goes: " + tried.no() + ", " + lines.dropped());
                    Build build = lines.build();
                    PlannerGameTests.checkOrder(helper, type, build);
                    BuildStats stats = new BuildStats(frame, build);
                    check(helper, stats.canRun() && stats.engine.supercharger != null && Blowers.blows(build), both + " blows: " + stats.problems + ", " + stats.engine.boost + "; " + PlannerGameTests.says(first) + "; " + PlannerGameTests.says(tried) + "; " + PlannerGameTests.says(lines));
                    Layout layout = Layout.of(frame, build);
                    float[] under = reach(layout.pieces(PartSlot.BOOST, build.get(PartSlot.BOOST)));
                    float[] on = reach(layout.pieces(PartSlot.INTAKE, build.get(PartSlot.INTAKE)));
                    float[] up = reach(layout.pieces(PartSlot.FUEL_LINES, build.get(PartSlot.FUEL_LINES)));
                    float raised = Blowers.raises(blower);
                    if (raised > 0.0F) {
                        float[] low = reach(Layout.of(frame, bare.with(PartSlot.INTAKE, build.get(PartSlot.INTAKE))).pieces(PartSlot.INTAKE, build.get(PartSlot.INTAKE)));
                        check(helper, Math.abs(on[1] - low[1] - raised) < 0.01F && on[4] > under[4], both + " stands on it: " + numbers(on) + "over " + numbers(under));
                        stood++;
                    }
                    check(helper, up[4] > on[1] && up[4] < on[4] + 1.0F, both + " gets its fuel up there: " + numbers(up) + "to " + numbers(on));
                }
            }
        }
        check(helper, stood >= 40, "that many stand on one: " + stood);
        helper.succeed();
    }

    /** What hangs under a car or goes along it keeps clear of any more axles there are: tanks of every shape, their lines, and headers. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void moreAxlesLeaveRoomForTheRest(GameTestHelper helper) {
        List<CustomPart> tanks = CustomParts.of(PartKind.TANK).stream().filter(CustomPart::isOwnTank).toList();
        int went = 0;
        for (Examples.Wild each : Examples.axled()) {
            FrameKind frame = Planner.frame(each.type(), each.build());
            List<PartSlot> tires = PartSlot.of(PartKind.TIRE).stream().filter(slot -> slot.extraAxle() != null && each.build().has(slot)).toList();
            if (tires.isEmpty() || each.build().part(PartSlot.FUEL_TANK).isPack()) {
                continue;
            }
            for (CustomPart tank : tanks) {
                for (boolean big : new boolean[] {false, true}) {
                    if (!frame.takes(PartSlot.FUEL_TANK, tank)) {
                        continue;
                    }
                    Build build = each.build().without(PartSlot.HEADERS);
                    TankShape shape = TankShape.of(Fitted.tight(tank));
                    double[] room = TankShape.room(frame, tank);
                    for (int side = 0; big && side < 3; side++) {
                        shape = shape.with(side, TankShape.within(tank, side, room[side]));
                    }
                    Fitted made = Fitted.tight(tank).withSetting(shape.setting());
                    if (Assembly.refusal(frame, build.without(PartSlot.FUEL_TANK), PartSlot.FUEL_TANK, made) != null) {
                        continue;
                    }
                    went++;
                    build = Planner.fit(frame, build.with(PartSlot.FUEL_TANK, made), List.of(PartSlot.FUEL_LINES), CustomParts.get("fuelline_steel"), Grade.STOCK, 0).build();
                    for (CustomPart headers : Planner.ready(build, PartKind.HEADERS)) {
                        Planner.Try with = Planner.fit(frame, build, List.of(PartSlot.HEADERS), headers, Grade.STOCK, 0);
                        build = with.clean() ? with.build() : build;
                    }
                    check(helper, new BuildStats(frame, build).canRun(), each.id() + " runs on a " + tank);
                    Layout layout = Layout.of(frame, build);
                    for (PartSlot tire : tires) {
                        float[] wheel = reach(layout.pieces(tire, build.get(tire)));
                        for (PartSlot slot : List.of(PartSlot.FUEL_TANK, PartSlot.FUEL_LINES, PartSlot.HEADERS)) {
                            for (Layout.Piece piece : build.has(slot) ? layout.pieces(slot, build.get(slot)) : List.<Layout.Piece>of()) {
                                for (int i = 0; i < piece.mesh.corners.length; i += 3) {
                                    float[] at = piece.raw(piece.mesh.corners[i], piece.mesh.corners[i + 1], piece.mesh.corners[i + 2]);
                                    boolean in = true;
                                    for (int k = 0; k < 3; k++) {
                                        in &= at[k] > wheel[k] + 0.3F && at[k] < wheel[k + 3] - 0.3F;
                                    }
                                    check(helper, !in, each.id() + "'s " + slot + " (" + build.part(slot) + ") is in its " + tire + ": " + numbers(at) + "in " + numbers(wheel));
                                }
                            }
                        }
                    }
                }
            }
        }
        check(helper, went >= 20, "that many tanks went on: " + went);
        helper.succeed();
    }

    private static com.reiko.cars.springs.BikeRide ride(Build build, BuildStats stats) {
        return new com.reiko.cars.springs.BikeRide(build, stats.mass);
    }

    /** The one that has all there is to make by hand under its hood is all there, is in no danger, and stays what it is. */
    @GameTest(template = EMPTY)
    public static void allHandsIsAllThere(GameTestHelper helper) {
        for (Examples.Wild each : Examples.together()) {
            Build build = each.build();
            FrameKind frame = Planner.frame(each.type(), build);
            PlannerGameTests.checkOrder(helper, each.type(), build);
            BuildStats stats = new BuildStats(frame, build);
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            // Each has what was new when it was made.
            java.util.function.Predicate<PartSlot> own = slot -> build.has(slot) && build.part(slot).design() != null;
            com.reiko.cars.springs.BikeRide ride = frame.bike ? ride(build, stats) : null;
            boolean springs = frame.bike && own.test(PartSlot.FRONT_SUSPENSION) && own.test(PartSlot.REAR_SHOCKS) && ride.front.verdict().equals("good") && ride.back.verdict().equals("good");
            boolean drives = !frame.bike && com.reiko.cars.custom.HeaderPipes.of(build) != null && com.reiko.cars.dashboard.DashDesign.on(build) != null;
            // Everything on it that anybody can make is something somebody did.
            List<PartSlot> bought = build.slots().stream().filter(slot -> build.get(slot).part().design() == null && build.get(slot).shape() == null && CustomParts.ALL.stream().anyMatch(part -> part.isHandmade() && frame.takes(slot, part))).toList();
            check(helper, !frame.bike || frame.bikeShell != null && own.test(PartSlot.STEERING_WHEEL), each.id() + " is drawn");
            check(helper, switch (each.id()) {
                case "own_two_hands" -> own.test(PartSlot.ENGINE) && own.test(PartSlot.FUEL_TANK);
                case "quiet_hands" -> springs && own.test(PartSlot.MODULE_1) && build.get(PartSlot.ENGINE).inside().part(PartSlot.STATOR).design() != null && build.get(PartSlot.ENGINE).inside().part(PartSlot.ROTOR).design() != null;
                case "nose_to_tail" -> springs && bought.isEmpty() && own.test(PartSlot.ENGINE) && own.test(PartSlot.FUEL_TANK) && own.test(PartSlot.FRONT_END) && own.test(PartSlot.REAR_BODY) && own.test(PartSlot.SEATS);
                case "whole_nine_yards" -> bought.isEmpty() && frame.design() != null && frame.design().isHeavy() && build.part(PartSlot.TOW_GEAR).is("tow_fifth") && stats.cage != null && stats.cage.measured();
                case "all_hands" -> drives && stats.engine.supercharger != null && stats.engine.fuel != null && build.has(PartSlot.EXTRA_AXLE_1);
                case "sum_of_its_parts" -> drives && own.test(PartSlot.ENGINE) && stats.spray != null && com.reiko.cars.cooling.CoolingSystem.isAll(build) && com.reiko.cars.bodykit.KitDesign.isWholeKit(build)
                        && com.reiko.cars.grips.GripDesign.on(build, true) != null && com.reiko.cars.grips.GripDesign.on(build, false) != null;
                case "nothing_store_bought" -> drives && bought.isEmpty()
                        && java.util.Arrays.stream(com.reiko.cars.sheet.Panel.values()).allMatch(panel -> panel.slots().stream().anyMatch(slot -> build.has(slot) && build.get(slot).shape() != null)) && com.reiko.cars.custom.Trunk.isSnug(frame, build) && stats.towBall;
                default -> false;
            }, each.id() + " has some of everything, and bought " + bought);
            check(helper, stats.engine.risk() == null && stats.engine.knock < 1.0, each.id() + " is in no danger: " + stats.engine.risk() + ", " + stats.engine.knock);
            ReikoCars.LOGGER.info("{}: {} hp, {} kg, {} boost, {} parts, {}, {}", each.id(), Math.round(stats.horsepower), Math.round(stats.mass), stats.engine.boost, build.slots().size(), stats.lines().stream().map(net.minecraft.network.chat.Component::getString).toList(), stats.engine.weakest);
            Blueprint plan = new Blueprint("", "", each.type(), build, each.color(), com.reiko.cars.tuning.Livery.PLAIN);
            Blueprint.Reading read = Blueprint.read(plan.code());
            // (A frame somebody's drawn comes off a blueprint with all its welding still to do.)
            check(helper, plan.code().length() < Blueprint.LONGEST_CODE && read.blueprint() != null && read.blueprint().build().work().form().equals(build.work().form())
                    && read.blueprint().build().withWork(build.work()).equals(build), each.id() + "'s code, of " + plan.code().length() + " letters: " + read);
            ByteBuf buffer = Unpooled.buffer();
            Build.STREAM_CODEC.encode(buffer, build);
            check(helper, Build.STREAM_CODEC.decode(buffer).equals(build) && buffer.readableBytes() == 0, each.id() + " gets sent whole");
            CustomCar car = (CustomCar) CarGameTests.car(helper, each.type());
            car.setBuild(build);
            CustomCar again = (CustomCar) CarGameTests.car(helper, each.type());
            again.load(car.saveWithoutId(new CompoundTag()));
            check(helper, again.build().equals(car.build()), each.id() + " comes back as it went");
            again.discard();
            car.discard();
        }
        helper.succeed();
    }
}
