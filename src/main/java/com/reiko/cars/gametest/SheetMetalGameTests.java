package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Workmanship;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The Sheet Metal Bench: hoods and fenders rolled, folded, cut and welded out of flat sheets, signed, and put on a car. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class SheetMetalGameTests {
    private static final String EMPTY = "empty";

    private SheetMetalGameTests() {
    }

    private static void act(ServerPlayer player, int action, int value) {
        ((SheetBenchMenu) player.containerMenu).act(player, SheetWorkPayload.of(action, value));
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
                    act(player, SheetWorkPayload.START, Panel.HOOD.ordinal());
                    check(helper, bench.work().isEmpty(), "three sheets aren't enough for a hood");
                    player.getInventory().add(new ItemStack(ModItems.SHEETS.get(SheetMetal.STEEL).get(), 3));
                    act(player, SheetWorkPayload.START, Panel.HOOD.ordinal());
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
            for (PanelShape shape : List.of(Samples.bulge(metal), Samples.spear(metal), Samples.shaker(metal), Samples.open(metal), Samples.flares(metal), Samples.boxes(metal))) {
                check(helper, PanelShape.of(shape.code()).equals(shape), "by its code: " + shape);
                check(helper, PanelShape.CODEC.encodeStart(NbtOps.INSTANCE, shape).flatMap(tag -> PanelShape.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow().equals(shape), "saved");
                ByteBuf buffer = Unpooled.buffer();
                PanelShape.STREAM_CODEC.encode(buffer, shape);
                check(helper, PanelShape.STREAM_CODEC.decode(buffer).equals(shape) && !buffer.isReadable(), "sent");
                Fitted fitted = Fitted.tight(CustomParts.get(shape.panel.part)).withShape(shape).withColor(metal.bare);
                Fitted back = CustomPartItem.fitted(CustomPartItem.stack(fitted), fitted.bolts());
                check(helper, shape.equals(back.shape()), "on an item");
                PartSlot slot = shape.panel == Panel.HOOD ? PartSlot.HOOD : PartSlot.FENDERS;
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

    /** Both of them go on every frame that has hoods and fenders, bent to fit it, and leave the wheels alone. */
    @GameTest(template = EMPTY)
    public static void panelsFitEveryFrame(GameTestHelper helper) {
        int hoods = 0;
        int fenders = 0;
        for (CarType type : CarType.values()) {
            if (!type.isCustom()) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            for (Panel panel : Panel.values()) {
                PartSlot slot = panel == Panel.HOOD ? PartSlot.HOOD : PartSlot.FENDERS;
                CustomPart part = CustomParts.get(panel.part);
                if (!frame.takes(slot, part)) {
                    continue;
                }
                PanelShape shape = panel == Panel.HOOD ? Samples.bulge(SheetMetal.STEEL) : Samples.flares(SheetMetal.STEEL);
                Fitted fitted = Fitted.tight(part).withShape(shape);
                Build build = Examples.of(type).with(slot, fitted);
                List<Layout.Piece> pieces = Layout.of(frame, build).pieces(slot, fitted);
                check(helper, !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 20), panel + " on " + type);
                List<Layout.Piece> plain = Layout.of(frame, build).pieces(slot, Fitted.tight(part).withShape(PanelShape.of(panel, SheetMetal.STEEL, List.of())));
                check(helper, pieces.getFirst().mesh != plain.getFirst().mesh, "its own shape on " + type);
                hoods += panel == Panel.HOOD ? 1 : 0;
                fenders += panel == Panel.FENDERS ? 1 : 0;
            }
        }
        check(helper, hoods >= 10 && fenders >= 10, hoods + " frames take a hood, and " + fenders + " fenders");
        helper.succeed();
    }
}
