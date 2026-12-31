package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.composite.Composite;
import com.reiko.cars.composite.Fiber;
import com.reiko.cars.composite.Weave;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.glass.Glazing;
import com.reiko.cars.glass.PanePreset;
import com.reiko.cars.machining.Machinists;
import com.reiko.cars.network.SheetWorkPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.sheet.Panel;
import com.reiko.cars.sheet.PanelShape;
import com.reiko.cars.sheet.Samples;
import com.reiko.cars.sheet.SheetBenchBlockEntity;
import com.reiko.cars.sheet.SheetBenchMenu;
import com.reiko.cars.sheet.SheetMetal;
import com.reiko.cars.sheet.SheetTool;
import com.reiko.cars.sheet.Stroke;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The Sheet Metal Bench: hoods, fenders, doors, roofs and trunk lids rolled, folded, cut and welded out of flat sheets, signed, and put on a car. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class SheetMetalGameTests {
    private static final String EMPTY = "empty";

    private SheetMetalGameTests() {
    }

    private static void act(ServerPlayer player, int action, int value) {
        ((SheetBenchMenu) player.containerMenu).act(player, SheetWorkPayload.of(action, value));
    }

    private static void start(ServerPlayer player, Panel panel, SheetMetal metal, int count) {
        ((SheetBenchMenu) player.containerMenu).act(player, SheetWorkPayload.start(panel, metal, count));
    }

    private static void work(ServerPlayer player, Stroke stroke) {
        ((SheetBenchMenu) player.containerMenu).act(player, SheetWorkPayload.of(stroke));
    }

    private static SheetBenchBlockEntity bench(GameTestHelper helper, ServerPlayer player) {
        helper.setBlock(new BlockPos(4, 1, 4), Blocks.STONE);
        helper.setBlock(new BlockPos(4, 2, 4), ModBlocks.SHEET_BENCH.get());
        SheetBenchBlockEntity bench = (SheetBenchBlockEntity) helper.getBlockEntity(new BlockPos(4, 2, 4));
        player.setGameMode(GameType.SURVIVAL);
        player.moveTo(bench.getBlockPos().getCenter().add(0.0, 0.0, 1.5));
        player.containerMenu = SheetBenchMenu.create(3, player, bench);
        return bench;
    }

    /** From flat sheets to a signed hood: what it costs, what comes back, what the hammer does, and who gets the credit. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void aHoodOutOfFlatSheets(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer other = join(helper);
        Runnable away = () -> leave(helper, player, other);
        SheetBenchBlockEntity bench = bench(helper, player);
        Stroke bulge = Samples.stroke(Panel.HOOD, SheetTool.WHEEL, false, 12, 3, 12, 17, 6.0F, 0.8F, 2.4F);
        Stroke scoop = Samples.stroke(Panel.HOOD, SheetTool.SCOOP, false, 8.5F, 4, 15.5F, 12, 0.0F, 1.8F, 1.8F);
        helper.startSequence()
                .thenExecute(() -> run(helper, away, () -> {
                    player.getInventory().add(new ItemStack(ModItems.SHEETS.get(SheetMetal.STEEL).get(), 3));
                    start(player, Panel.HOOD, SheetMetal.STEEL, 1);
                    check(helper, bench.work().isEmpty(), "three sheets aren't enough for a hood");
                    player.getInventory().add(new ItemStack(ModItems.SHEETS.get(SheetMetal.STEEL).get(), 3));
                    start(player, Panel.HOOD, SheetMetal.STEEL, 1);
                    check(helper, bench.shape() != null && bench.shape().panel == Panel.HOOD && player.getInventory().countItem(ModItems.SHEETS.get(SheetMetal.STEEL).get()) == 2,
                            "four are: " + bench.shape());
                    check(helper, bench.busy(other) != null && bench.busy(player) == null, "one at a time");
                    act(player, SheetWorkPayload.SIGN, 0);
                    check(helper, !bench.work().isEmpty(), "there's nothing to sign about a flat one");
                }))
                .thenExecuteAfter(60, () -> run(helper, away, () -> {
                    work(player, bulge);
                    check(helper, bench.shape().strokes.size() == 1 && bench.shape().height(12.0F, 14.0F, Stroke.FRONT) > 1.0F, "a bulge down the middle: " + bench.shape());
                    check(helper, bench.shape().height(1.0F, 14.0F, Stroke.FRONT) < 0.2F, "and flat out at the side");
                    check(helper, Machinists.get(player.server).points(player.getUUID()) > 0, "practice");
                }))
                .thenExecuteAfter(60, () -> run(helper, away, () -> {
                    int points = Machinists.get(player.server).points(player.getUUID());
                    work(player, scoop);
                    check(helper, bench.shape().strokes.size() == 2 && player.getInventory().countItem(ModItems.SHEETS.get(SheetMetal.STEEL).get()) == 1, "a scoop's a sheet of its own");
                    act(player, SheetWorkPayload.REMOVE, 1);
                    check(helper, bench.shape().strokes.size() == 1 && player.getInventory().countItem(ModItems.SHEETS.get(SheetMetal.STEEL).get()) == 2, "that comes off whole");
                    check(helper, Machinists.get(player.server).points(player.getUUID()) >= points, "what's learned stays learned");
                }))
                .thenExecuteAfter(60, () -> run(helper, away, () -> {
                    int even = bench.shape().strokes.getFirst().even();
                    act(player, SheetWorkPayload.PLANISH, 0);
                    int after = bench.shape().strokes.getFirst().even();
                    check(helper, after > even || even >= 80, "the hammer evens it out: " + even + " to " + after);
                    act(player, SheetWorkPayload.PLANISH, 0);
                    check(helper, bench.shape().strokes.getFirst().even() == after, "one blow at a time");
                    ((SheetBenchMenu) player.containerMenu).act(player, SheetWorkPayload.sign("  Tin Knockers "));
                    ItemStack hood = player.getInventory().items.stream().filter(SheetBenchBlockEntity::isPanel).findFirst().orElse(ItemStack.EMPTY);
                    Craft craft = CustomPartItem.craft(hood);
                    check(helper, bench.work().isEmpty() && craft.isSigned() && craft.shop().equals("Tin Knockers"), "off the bench, signed: " + craft);
                    check(helper, craft.level().ordinal() <= Workmanship.GOOD.ordinal(), "as good as a beginner's can be: " + craft.level());
                    check(helper, earned(player, "from_a_flat_sheet"), "From a Flat Sheet");
                    // And back on it, to work some more: then it's nobody's again.
                    act(player, SheetWorkPayload.PUT_ON, player.getInventory().findSlotMatchingItem(hood));
                    check(helper, bench.shape() != null && bench.shape().strokes.size() == 1, "back on the bench");
                    act(player, SheetWorkPayload.FLATTEN, 0);
                    check(helper, bench.shape().strokes.isEmpty() && !CustomPartItem.craft(bench.work()).isSigned(), "flat again");
                    act(player, SheetWorkPayload.TAKE_OFF, 0);
                    check(helper, bench.work().isEmpty(), "and off");
                    away.run();
                }))
                .thenSucceed();
    }

    /** A shape's the same wherever it goes: saved, sent, as a code, on an item, on a car and in a blueprint. */
    @GameTest(template = EMPTY)
    public static void shapesTravel(GameTestHelper helper) {
        for (SheetMetal metal : SheetMetal.ALL) {
            for (PanelShape shape : Samples.all(metal)) {
                check(helper, PanelShape.of(shape.code()).equals(shape), "by its code: " + shape);
                check(helper, PanelShape.CODEC.encodeStart(NbtOps.INSTANCE, shape).flatMap(tag -> PanelShape.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow().equals(shape), "saved");
                ByteBuf buffer = Unpooled.buffer();
                PanelShape.STREAM_CODEC.encode(buffer, shape);
                check(helper, PanelShape.STREAM_CODEC.decode(buffer).equals(shape) && !buffer.isReadable(), "sent");
                Fitted fitted = Fitted.tight(CustomParts.get(shape.panel.part)).withShape(shape).withColor(metal.bare);
                Fitted back = CustomPartItem.fitted(CustomPartItem.stack(fitted), fitted.bolts());
                check(helper, shape.equals(back.shape()), "on an item");
                PartSlot slot = shape.panel.slot();
                Build build = Examples.of(CarType.CRUISER_FRAME).with(slot, fitted);
                Build read = Build.CODEC.encodeStart(NbtOps.INSTANCE, build).flatMap(tag -> Build.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow();
                check(helper, shape.equals(read.get(slot).shape()), "on a car");
            }
        }
        helper.succeed();
    }

    /** What a panel's shape does for a car. */
    @GameTest(template = EMPTY)
    public static void shapesDoSomething(GameTestHelper helper) {
        CustomPart hood = CustomParts.get(Panel.HOOD.part);
        CustomPart fenders = CustomParts.get(Panel.FENDERS.part);
        CustomPart flat = PanelShape.of(Panel.HOOD, SheetMetal.STEEL, List.of()).tailored(hood);
        CustomPart scoop = Samples.bulge(SheetMetal.STEEL).tailored(hood);
        CustomPart open = Samples.open(SheetMetal.STEEL).tailored(hood);
        CustomPart light = Samples.bulge(SheetMetal.ALLOY).tailored(hood);
        CustomPart wide = Samples.flares(SheetMetal.STEEL).tailored(fenders);
        check(helper, scoop.stat("cool") > flat.stat("cool") && scoop.stat("drag") > flat.stat("drag"), "a scoop cools, and catches the wind: " + scoop.stats());
        check(helper, scoop.stat("room") > 1.0F && open.stat("room") > 50.0F && flat.stat("room") < 0.2F, "a bulge makes room for an engine, and a hole all there is");
        check(helper, light.mass() < scoop.mass() * 0.5F, "alloy's light: " + light.mass() + " against " + scoop.mass());
        check(helper, wide.stat("wide") > 0.5F && wide.stat("turn") > 0.0F, "flares let the wheels stand out: " + wide.stats());
        check(helper, light.plain() == hood && CustomParts.get(light.id()) == hood, "it's still that part");
        helper.succeed();
    }

    /** And what the shapes of a door, a roof and a trunk lid do for it. */
    @GameTest(template = EMPTY)
    public static void doorsRoofsAndLidsDoSomething(GameTestHelper helper) {
        for (Panel panel : List.of(Panel.DOOR, Panel.ROOF, Panel.TRUNK)) {
            CustomPart part = CustomParts.get(panel.part);
            check(helper, PanelShape.of(panel, SheetMetal.ALLOY, List.of()).tailored(part).mass() < part.mass() * 0.5F, "alloy's light: " + panel);
            check(helper, com.reiko.cars.composite.Moldable.takes(part) && com.reiko.cars.plating.Platable.takes(part), "it can be molded, and plated: " + panel);
        }
        CustomPart door = CustomParts.get(Panel.DOOR.part);
        CustomPart roof = CustomParts.get(Panel.ROOF.part);
        CustomPart lid = CustomParts.get(Panel.TRUNK.part);
        SheetMetal steel = SheetMetal.STEEL;
        CustomPart sheet = PanelShape.of(Panel.DOOR, steel, List.of()).tailored(door);
        check(helper, Samples.creased(steel).tailored(door).stat("armor") > sheet.stat("armor"), "a crease makes a door stiffer");
        check(helper, Samples.breather(steel).tailored(door).stat("cool") > 0.0F && sheet.stat("cool") == 0.0F, "a scoop in it lets air in");
        CustomPart flat = PanelShape.of(Panel.ROOF, steel, List.of()).tailored(roof);
        // (That one's got a ridge either side of its hole, which is why anybody puts them there.)
        CustomPart holed = PanelShape.of(Panel.ROOF, steel, List.of(Samples.skylight(steel).strokes.getFirst())).tailored(roof);
        check(helper, holed.stat("armor") < Samples.skylight(steel).tailored(roof).stat("armor"), "ridges beside a hole make up for some of it");
        check(helper, Samples.ribs(steel).tailored(roof).stat("armor") > flat.stat("armor") && holed.stat("armor") < flat.stat("armor"), "ribs make a roof stronger, and a hole doesn't: "
                + Samples.ribs(steel).tailored(roof).stats() + " " + flat.stats() + " " + Samples.skylight(steel).tailored(roof).stats());
        CustomPart plain = PanelShape.of(Panel.TRUNK, steel, List.of()).tailored(lid);
        check(helper, plain.stat("press") == 0.0F && Samples.ducktail(steel).tailored(lid).stat("press") > 0.02F && Samples.fins(steel).tailored(lid).stat("press") > 0.0F, "a tail presses down: "
                + Samples.ducktail(steel).tailored(lid).stats());
        helper.succeed();
    }

    /** A roof with a sunroof in it goes back on the bench glass and all, and one of carbon fiber doesn't go on it. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void reshapingKeepsTheWindows(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Runnable away = () -> leave(helper, player);
        SheetBenchBlockEntity bench = bench(helper, player);
        Glazing.Pane pane = new Glazing.Pane(PanePreset.SUNROOF.design, Craft.NONE, false);
        Glazing sunroof = Glazing.of(null, List.of(new Glazing.Cut(pane, Glazing.Side.TOP, 500, 500, 0)));
        helper.startSequence()
                .thenExecute(() -> run(helper, away, () -> {
                    Fitted roof = Fitted.tight(CustomParts.get(Panel.ROOF.part)).withShape(PanelShape.of(Panel.ROOF, SheetMetal.STEEL, List.of()));
                    Composite carbon = new Composite(Fiber.CARBON, Weave.values()[0], true, Fiber.CARBON, 5, false, null, false, 88, 77, 66, 99);
                    player.getInventory().setItem(3, CustomPartItem.stack(roof.withComposite(carbon)));
                    act(player, SheetWorkPayload.PUT_ON, 3);
                    check(helper, bench.work().isEmpty() && !player.getInventory().getItem(3).isEmpty(), "nobody rolls carbon fiber");
                    player.getInventory().setItem(3, CustomPartItem.stack(roof.withGlazing(sunroof)));
                    act(player, SheetWorkPayload.PUT_ON, 3);
                    check(helper, bench.shape() != null, "but steel they do");
                }))
                .thenExecuteAfter(60, () -> run(helper, away, () -> {
                    work(player, Samples.ribs(SheetMetal.STEEL).strokes.getFirst());
                    check(helper, bench.shape().strokes.size() == 1 && sunroof.equals(bench.panel().glazing()), "the glass is still in it: " + bench.panel());
                }))
                .thenExecute(away)
                .thenSucceed();
    }

    /** Four doors out of twelve sheets, all alike: a scoop is four more, and they come off together. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void fourDoorsAtOnce(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        Runnable away = () -> leave(helper, player);
        SheetBenchBlockEntity bench = bench(helper, player);
        net.minecraft.world.item.Item steel = ModItems.SHEETS.get(SheetMetal.STEEL).get();
        helper.startSequence()
                .thenExecute(() -> run(helper, away, () -> {
                    player.getInventory().add(new ItemStack(steel, 17));
                    start(player, Panel.ROOF, SheetMetal.STEEL, 2);
                    start(player, Panel.DOOR, SheetMetal.STEEL, 5);
                    start(player, Panel.DOOR, SheetMetal.STEEL, 0);
                    check(helper, bench.work().isEmpty() && player.getInventory().countItem(steel) == 17, "one roof at a time, and four doors at most");
                    start(player, Panel.DOOR, SheetMetal.STEEL, 4);
                    check(helper, bench.count() == 4 && bench.shape().panel == Panel.DOOR && player.getInventory().countItem(steel) == 5, "four are clamped down: " + bench.work());
                }))
                .thenExecuteAfter(60, () -> run(helper, away, () -> {
                    work(player, Samples.stroke(Panel.DOOR, SheetTool.SCOOP, false, 11.5F, 5.4F, 17, 9, 0.0F, 1.5F, 1.5F));
                    check(helper, bench.count() == 4 && player.getInventory().countItem(steel) == 1, "a scoop for each of them");
                    work(player, Samples.stroke(Panel.DOOR, SheetTool.FIN, false, 1, 3, 9, 3, 0.0F, 0.6F, 0.6F));
                    check(helper, bench.shape().strokes.size() == 1 && player.getInventory().countItem(steel) == 1, "there aren't enough for four fins");
                    act(player, SheetWorkPayload.REMOVE, 0);
                    check(helper, bench.shape().strokes.isEmpty() && player.getInventory().countItem(steel) == 5, "and four come back");
                }))
                .thenExecuteAfter(60, () -> run(helper, away, () -> {
                    work(player, Samples.creased(SheetMetal.STEEL).strokes.getFirst());
                    check(helper, bench.shape().strokes.size() == 1 && !bench.shape().strokes.getFirst().mirrored(), "a crease, on the one side there is: " + bench.shape());
                    ((SheetBenchMenu) player.containerMenu).act(player, SheetWorkPayload.sign(""));
                    ItemStack doors = player.getInventory().items.stream().filter(SheetBenchBlockEntity::isPanel).findFirst().orElse(ItemStack.EMPTY);
                    check(helper, doors.getCount() == 4 && CustomPartItem.craft(doors).isSigned() && bench.work().isEmpty(), "four signed doors: " + doors);
                    check(helper, earned(player, "knock_knock") && earned(player, "four_of_a_kind"), "Knock, Knock, and Four of a Kind");
                    // All of them back on, and off again as they were.
                    act(player, SheetWorkPayload.PUT_ON, player.getInventory().findSlotMatchingItem(doors));
                    check(helper, bench.count() == 4, "back on it together");
                    act(player, SheetWorkPayload.TAKE_OFF, 0);
                    CustomCar car = CustomCarGameTests.car(helper, CarType.CRUISER_FRAME);
                    car.setOwner(player);
                    Build build = Examples.of(CarType.CRUISER_FRAME);
                    for (PartSlot slot : PartSlot.DOORS) {
                        build = build.without(slot);
                    }
                    car.setBuild(build);
                    ItemStack held = player.getInventory().items.stream().filter(SheetBenchBlockEntity::isPanel).findFirst().orElse(ItemStack.EMPTY);
                    int hung = 0;
                    for (PartSlot slot : PartSlot.DOORS) {
                        if (car.layout().frame.has(slot)) {
                            CustomCarGameTests.fit(helper, player, car, slot, held);
                            hung++;
                        }
                    }
                    check(helper, held.getCount() == 4 - hung && hung >= 2 && car.openings().has(Leaf.Opens.DOOR_FL), "they hang on either side, and open: " + hung);
                    away.run();
                }))
                .thenSucceed();
    }

    /** A trunk lid goes where there was one, on any of the rears that have one: it's instead of that, it opens, and whatever's on the trunk goes up with it. */
    @GameTest(template = EMPTY)
    public static void lidsGoWhereLidsWere(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = CustomCarGameTests.car(helper, CarType.CRUISER_FRAME);
            car.setOwner(player);
            Fitted lid = Fitted.tight(CustomParts.get(Panel.TRUNK.part)).withShape(Samples.ducktail(SheetMetal.STEEL));
            Build bare = Examples.of(CarType.CRUISER_FRAME);
            for (String rear : List.of("rear_notchback", "rear_coupe", "rear_turtle")) {
                Build build = bare.with(PartSlot.REAR_BODY, Fitted.tight(CustomParts.get(rear))).with(PartSlot.SPOILER, Fitted.tight(CustomParts.get("spoiler_lip")));
                car.setBuild(build);
                double before = car.stats().mass;
                check(helper, Assembly.refusal(car.layout().frame, build, PartSlot.TRUNK_LID, lid) == null, "it goes on a " + rear);
                Layout with = Layout.of(car.layout().frame, build.with(PartSlot.TRUNK_LID, lid));
                Layout.Piece body = with.pieces.stream().filter(piece -> piece.slot == PartSlot.REAR_BODY).findFirst().orElseThrow();
                int gone = 0;
                for (int face = 0; face < body.mesh.faces; face++) {
                    gone += with.hides(body, face) ? 1 : 0;
                }
                check(helper, gone > 3 && gone < body.mesh.faces, "the lid it had is gone, and nothing else is: " + gone + " of " + body.mesh.faces);
                check(helper, with.pieces.stream().anyMatch(piece -> piece.slot == PartSlot.TRUNK_LID && piece.mesh.faces > 100), "and there's this one");
                car.setBuild(build.with(PartSlot.TRUNK_LID, lid));
                check(helper, Math.abs(car.stats().mass - before) < 3.0, "it weighs about what that did: " + before + " and " + car.stats().mass);
                check(helper, car.openings().has(Leaf.Opens.TRUNK) && car.openings().hasBackDoor(), "it opens");
                car.openings().backByKey(player);
                check(helper, car.openings().isOpen(Leaf.Opens.TRUNK), "by hand");
                car.openings().backByKey(player);
                Component no = Assembly.refusal(car.layout().frame, car.build(), PartSlot.REAR_BODY, Fitted.tight(CustomParts.get("rear_wagon")));
                check(helper, no != null, "a wagon's rear has no place for it");
            }
            for (String rear : List.of("rear_fastback", "rear_wagon", "rear_bed", "rear_tube")) {
                check(helper, Assembly.refusal(car.layout().frame, bare.with(PartSlot.REAR_BODY, Fitted.tight(CustomParts.get(rear))), PartSlot.TRUNK_LID, lid) != null, "it doesn't go on a " + rear);
            }
            check(helper, !FrameKind.of(CarType.SCHOOL_BUS_FRAME).has(PartSlot.TRUNK_LID) && !FrameKind.of(CarType.CAFE_FRAME).has(PartSlot.TRUNK_LID) && !FrameKind.of(CarType.QUAD_FRAME).has(PartSlot.TRUNK_LID)
                    && !FrameKind.of(CarType.ROW_CROP_FRAME).has(PartSlot.TRUNK_LID), "nor on what never has a trunk");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** What's on a roof stands on that roof, however high somebody's raised it. */
    @GameTest(template = EMPTY)
    public static void roofsHoldThingsUp(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(CarType.CRUISER_FRAME);
        Fitted rack = Fitted.tight(CustomParts.get("roofext_rack"));
        Fitted roof = Fitted.tight(CustomParts.get(Panel.ROOF.part));
        Build build = Examples.of(CarType.CRUISER_FRAME).with(PartSlot.ROOF_EXTRA, rack);
        float flat = lowest(frame, build.with(PartSlot.ROOF, roof.withShape(PanelShape.of(Panel.ROOF, SheetMetal.STEEL, List.of()))));
        float high = lowest(frame, build.with(PartSlot.ROOF, roof.withShape(Samples.bubbles(SheetMetal.STEEL))));
        check(helper, Math.abs(flat - lowest(frame, build.with(PartSlot.ROOF, Fitted.tight(CustomParts.get("roof_hard"))))) < 0.01F, "a flat one's as high as any");
        check(helper, high > flat + 1.0F && high < flat + 4.0F, "and it goes up with a bubble: " + flat + " to " + high);
        helper.succeed();
    }

    private static float lowest(FrameKind frame, Build build) {
        float low = Float.MAX_VALUE;
        float[] at = new float[3];
        Layout layout = Layout.of(frame, build);
        for (Layout.Piece piece : layout.pieces) {
            for (int corner = 0; piece.slot == PartSlot.ROOF_EXTRA && corner < piece.mesh.faces * 4; corner++) {
                layout.corner(piece, corner / 4, corner % 4, at);
                low = Math.min(low, at[1]);
            }
        }
        return low;
    }

    /** All five of them on one car are worth something, and the finished cars have them. */
    @GameTest(template = EMPTY)
    public static void aWholeSkinOfYourOwn(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            for (Examples.Wild each : Examples.shaped()) {
                FrameKind frame = CustomCarGameTests.car(helper, each.type()).layout().frame;
                for (Panel panel : Panel.values()) {
                    check(helper, panel.slots().stream().filter(frame::has).allMatch(slot -> each.build().has(slot) && each.build().get(slot).shape() != null), each.id() + " has every " + panel);
                }
                BuildStats stats = new BuildStats(frame, each.build());
                check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            }
            Examples.Wild whole = Examples.shaped("second_skin");
            CustomCar car = CustomCarGameTests.car(helper, whole.type());
            car.setOwner(player);
            Build build = whole.build();
            List<PartSlot> slots = java.util.Arrays.stream(Panel.values()).flatMap(panel -> panel.slots().stream()).filter(whole.build()::has).toList();
            for (PartSlot slot : slots) {
                build = build.without(slot);
            }
            car.setBuild(build);
            for (PartSlot slot : slots) {
                check(helper, !earned(player, "skin_deep"), "not yet, before " + slot);
                CustomCarGameTests.fit(helper, player, car, slot, CustomPartItem.stack(whole.build().get(slot)));
            }
            check(helper, earned(player, "one_of_one") && earned(player, "skin_deep"), "Skin Deep");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** All of them go on every frame that has places for them, bent to fit it, and leave the wheels alone. */
    @GameTest(template = EMPTY)
    public static void panelsFitEveryFrame(GameTestHelper helper) {
        java.util.Map<Panel, Integer> frames = new java.util.EnumMap<>(Panel.class);
        for (CarType type : CarType.values()) {
            if (!type.isCustom()) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            for (PanelShape shape : List.of(Samples.bulge(SheetMetal.STEEL), Samples.flares(SheetMetal.STEEL), Samples.breather(SheetMetal.STEEL), Samples.ribs(SheetMetal.STEEL), Samples.ducktail(SheetMetal.STEEL))) {
                Panel panel = shape.panel;
                CustomPart part = CustomParts.get(panel.part);
                List<PartSlot> slots = panel.slots().stream().filter(slot -> frame.takes(slot, part)).toList();
                for (PartSlot slot : slots) {
                    for (String rear : panel == Panel.TRUNK ? List.of("rear_notchback", "rear_coupe", "rear_turtle") : List.of("")) {
                        Fitted fitted = Fitted.tight(part).withShape(shape);
                        Build build = rear.isEmpty() ? Examples.of(type) : Examples.of(type).with(PartSlot.REAR_BODY, Fitted.tight(CustomParts.get(rear)));
                        if (!rear.isEmpty() && !frame.takes(PartSlot.REAR_BODY, CustomParts.get(rear))) {
                            continue;
                        }
                        build = build.with(slot, fitted);
                        String what = panel + " in " + slot + " on " + type + " " + rear;
                        List<Layout.Piece> pieces = Layout.of(frame, build).pieces(slot, fitted);
                        check(helper, !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 20), what);
                        List<Layout.Piece> plain = Layout.of(frame, build).pieces(slot, Fitted.tight(part).withShape(PanelShape.of(panel, SheetMetal.STEEL, List.of())));
                        check(helper, pieces.getFirst().mesh != plain.getFirst().mesh, "its own shape: " + what);
                        // It's metal, and enough of it: that there's a surface for it at all is up to sheets.json.
                        check(helper, plain.stream().allMatch(piece -> piece.mesh.faces > (panel == Panel.DOOR ? 60 : 20)), "there's metal in it: " + what + ", " + plain.getFirst().mesh.faces);
                    }
                }
                frames.merge(panel, slots.isEmpty() ? 0 : 1, Integer::sum);
            }
        }
        check(helper, frames.values().stream().allMatch(count -> count >= 10), "frames that take them: " + frames);
        helper.succeed();
    }
}
