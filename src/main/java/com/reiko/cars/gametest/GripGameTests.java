package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.grips.Choice;
import com.reiko.cars.grips.Covering;
import com.reiko.cars.grips.GripAim;
import com.reiko.cars.grips.GripDesign;
import com.reiko.cars.grips.GripForm;
import com.reiko.cars.grips.GripMenu;
import com.reiko.cars.grips.GripPreset;
import com.reiko.cars.grips.GripShapes;
import com.reiko.cars.grips.GripWork;
import com.reiko.cars.grips.Stuff;
import com.reiko.cars.network.GripMakingPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.tuning.Livery;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.joml.Vector3f;

/** Steering wheels and gear levers somebody's carved, wrapped and sewn themselves: drawing them up, making them, where they go, what they do there, and the buttons on them. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class GripGameTests {
    private static final String EMPTY = "empty";

    private GripGameTests() {
    }

    private static Fitted fitted(GripDesign design) {
        return Fitted.tight(CustomParts.get(design.part()).with(design));
    }

    private static Fitted tight(String part) {
        return Fitted.tight(CustomParts.get(part));
    }

    private static PartSlot slot(GripDesign design) {
        return design.isWheel() ? PartSlot.STEERING_WHEEL : PartSlot.SHIFTER;
    }

    private static String said(Component no) {
        return no == null ? "" : no.getString();
    }

    private static GripDesign any(RandomSource random, boolean wheel) {
        GripDesign design = GripDesign.plain(wheel);
        for (Choice choice : wheel ? Choice.WHEEL : Choice.KNOB) {
            design = design.with(choice, random.nextInt(choice.most + 1));
        }
        return random.nextBoolean() ? design : design.named("No. " + random.nextInt(1000) + " é");
    }

    /** Whatever's picked, it comes back from its code, from a tag and from the network just as it was, there's a shape for it, and it weighs and costs something. */
    @GameTest(template = EMPTY)
    public static void gripsComeBackFromTheirCodes(GameTestHelper helper) {
        RandomSource random = RandomSource.create(5L);
        List<GripDesign> all = new ArrayList<>(Arrays.stream(GripPreset.values()).map(each -> each.design).toList());
        check(helper, GripPreset.WHEELS.size() == 10 && GripPreset.KNOBS.size() == 10 && all.stream().allMatch(GripDesign::isSound), "ten of each to start from, and every one can be made");
        for (int i = 0; i < 80; i++) {
            all.add(any(random, i % 2 == 0));
        }
        for (GripDesign design : all) {
            String name = design.code();
            check(helper, name.length() < GripDesign.LONGEST, "it's not too long to send: " + name.length());
            check(helper, design.equals(GripDesign.of(design.code())) && design.equals(GripDesign.shared(design.share())) && design.equals(GripDesign.shared("  " + design.share() + "\n")), name + " comes back from " + design.share());
            var tag = GripDesign.CODEC.encodeStart(NbtOps.INSTANCE, design).getOrThrow();
            check(helper, design.equals(GripDesign.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow()), name + " is kept");
            ItemStack stack = CustomPartItem.stack(fitted(design));
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            ItemStack.STREAM_CODEC.encode(buf, stack);
            check(helper, design.equals(CustomPartItem.of(ItemStack.STREAM_CODEC.decode(buf)).design()), name + " is told as it is");
            CustomPart part = CustomPartItem.of(stack);
            check(helper, design.mass() > 0.4F && design.mass() < 30.0F && part.value(Grade.STOCK) > 0, name + " weighs something, and is worth something: " + design.mass());
            for (SizedIngredient material : design.materials()) {
                check(helper, material.count() > 0 && material.getItems().length > 0 && !material.getItems()[0].is(net.minecraft.world.item.Items.BARRIER), name + " is made of things there are");
            }
            for (String model : List.of(GripShapes.CAR, GripShapes.TRUCK, GripShapes.TOY)) {
                int faces = PartMesh.of(part.shape(), model).faces;
                check(helper, faces > 60 && faces < 6000, name + " has a shape: " + faces);
            }
        }
        for (String nonsense : List.of("", "v", "vw", "vk", "vwAAAA", "vx" + all.getFirst().code().substring(2), "vk" + all.getFirst().code().substring(2), "RKV1-", "RKV1-AAAAAA", "RKH1-" + all.getFirst().share().substring(5), all.getFirst().share() + "A", "v".repeat(500))) {
            check(helper, GripDesign.of(nonsense) == null && GripDesign.shared(nonsense) == null, "that's nothing: " + nonsense);
        }
        GripDesign named = all.getFirst().named("  Gwen's §4favorite\nwheel, the very best of them all ");
        check(helper, named.name.length() <= GripDesign.LONGEST_NAME && !named.name.contains("§") && !named.name.contains("\n") && named.equals(GripDesign.of(named.code())), "names are kept short, and plain: " + named.name);
        helper.succeed();
    }

    /** A rim with nothing to hold it on can't be made, nor one in two halves with only one of them held. */
    @GameTest(template = EMPTY)
    public static void rimsNeedSpokes(GameTestHelper helper) {
        GripDesign bare = GripDesign.plain(true);
        for (int i = 0; i < Choice.SPOKE_PLACES; i++) {
            bare = bare.with(Choice.spoke(i), 0);
        }
        check(helper, !bare.isSound() && bare.spokes() == 0, "nothing holds it");
        for (int i = 0; i < Choice.SPOKE_PLACES; i++) {
            GripDesign one = bare.with(Choice.spoke(i), 1);
            check(helper, one.isSound() && one.spokes() == (i == 0 || i == Choice.SPOKE_PLACES - 1 ? 1 : 2), "one's enough, at " + i);
            GripDesign halves = one.with(Choice.OPEN_TOP, 4).with(Choice.OPEN_BOTTOM, 3);
            boolean there = i >= 3 && i <= 4;
            check(helper, halves.isSound() == there, "but not for two halves, unless there's one to each: " + i);
        }
        check(helper, GripDesign.plain(false).isSound(), "there's nothing to go wrong with a knob");
        helper.succeed();
    }

    // ---- making them ----

    /** What a pair of hands does for {@code design} that's {@code off} by that much each way; and if they're {@code rough}, they cut too deep, and pull too hard. */
    private static byte[] make(GripDesign design, float off, boolean rough) {
        GripWork work = new GripWork(design);
        ByteArrayOutputStream trace = new ByteArrayOutputStream();
        while (!work.isOver() && trace.size() < GripWork.LONGEST * 2) {
            int[] hand = work.steady(off);
            if (rough && work.stage() == GripWork.Stage.CARVE && !work.isPaused()) {
                hand[1] = GripWork.up(work.carved() > 0.9F, 0.12F);
            }
            work.step(hand[0], hand[1]);
            trace.write(hand[0]);
            trace.write(hand[1]);
        }
        return trace.toByteArray();
    }

    /** The same moves come to the same thing on either side; a careful hand's worth more than a careless one; and just anything's worth next to nothing. */
    @GameTest(template = EMPTY)
    public static void gripsAreAsGoodAsTheHand(GameTestHelper helper) {
        RandomSource random = RandomSource.create(6L);
        for (GripPreset preset : GripPreset.values()) {
            GripDesign design = preset.design;
            byte[] careful = make(design, 0.0F, false);
            GripWork work = GripWork.of(design, careful);
            check(helper, work.isOver() && work.score() >= GripMenu.PERFECT && work.verdict().equals("good") && careful.length < 1400 * 2, preset + " with care: " + work + " in " + careful.length / 2);
            check(helper, GripWork.of(design, careful).score() == work.score(), "the same again");
            GripWork shaky = GripWork.of(design, make(design, 0.35F, false));
            check(helper, shaky.score() < work.score(), preset + " with shaking hands: " + shaky);
            GripWork rough = GripWork.of(design, make(design, 0.0F, true));
            check(helper, rough.score() < work.score() - 12 && !rough.verdict().equals("good"), preset + " cut too deep: " + rough);
            byte[] nonsense = new byte[GripWork.LONGEST * 2];
            for (int at = 0; at < nonsense.length; at++) {
                nonsense[at] = (byte) (random.nextInt(256) & (at % 2 == 1 ? 127 : 255));
            }
            check(helper, GripWork.of(design, nonsense).score() < 60 && GripWork.of(design, new byte[0]).score() <= 10, preset + " made of just anything: " + GripWork.of(design, nonsense));
            GripWork half = GripWork.of(design, Arrays.copyOf(careful, 60));
            check(helper, half.score() < 40 && half.isUsed(), preset + " left at the start: " + half);
        }
        helper.succeed();
    }

    private static List<ItemStack> carried(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    private static void pay(ServerPlayer player, GripDesign design) {
        for (SizedIngredient material : design.materials()) {
            player.getInventory().add(material.getItems()[0].copyWithCount(material.count()));
        }
    }

    /** From a drawing to something with a name on it: paid for, given back if it's thought better of, and gone once it's been cut. */
    @GameTest(template = EMPTY)
    public static void makesGrips(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            GripDesign design = GripPreset.SWEETHEART.design;
            BlockPos at = new BlockPos(3, 2, 3);
            helper.setBlock(at.below(), Blocks.STONE);
            helper.setBlock(at, ModBlocks.CARVING_BENCH.get());
            player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
            GripMenu menu = GripMenu.create(6, player, helper.absolutePos(at));
            player.containerMenu = menu;
            check(helper, menu.stillValid(player) && !menu.start(design, true), "it's not made of nothing");
            pay(player, design);
            check(helper, menu.canMake(design), "that's all it takes");
            GripDesign loose = design.with(Choice.SPOKE_3, 0).with(Choice.SPOKE_6, 0);
            check(helper, !loose.isSound() && !menu.start(loose, true), "what can't be made isn't");
            menu.act(player, new GripMakingPayload(GripMakingPayload.START, design, true, new byte[0]));
            check(helper, carried(player).isEmpty() && !menu.start(design, true), "it's on the bench: " + carried(player));
            menu.act(player, GripMakingPayload.of(GripMakingPayload.STOP, design));
            check(helper, menu.canMake(design), "and back off it");
            menu.start(design, true);
            menu.act(player, GripMakingPayload.of(GripMakingPayload.USED, design));
            menu.act(player, GripMakingPayload.of(GripMakingPayload.STOP, design));
            check(helper, carried(player).isEmpty() && menu.times() == 0, "what's been cut is gone");
            // All in a moment, it can't have been done well.
            byte[] trace = make(design, 0.0F, false);
            pay(player, design);
            menu.start(design, true);
            menu.done(trace);
            check(helper, menu.times() == 1 && menu.result() < 50 && !AdvancementGameTests.earned(player, "steady_as_she_goes"), "done in no time: " + menu.result());
            player.getInventory().clearContent();
            pay(player, design);
            check(helper, menu.start(design, true), "again");
            menu.waited(trace.length / 2);
            menu.done(trace);
            ItemStack made = carried(player).getFirst();
            check(helper, carried(player).size() == 1 && design.equals(CustomPartItem.of(made).design()), "one, to the drawing: " + made);
            check(helper, CustomPartItem.craft(made).level() == Workmanship.GOOD && CustomPartItem.craft(made).maker().equals(player.getGameProfile().getName()), "with a name on: " + CustomPartItem.craft(made));
            check(helper, menu.result() >= 95 && menu.times() == 2 && AdvancementGameTests.earned(player, "get_a_grip") && AdvancementGameTests.earned(player, "steady_as_she_goes") && AdvancementGameTests.earned(player, "warm_and_fuzzy")
                    && !AdvancementGameTests.earned(player, "stick_with_it"), "as good as anybody makes them: " + menu.result());
            GripDesign knob = GripPreset.HEAVYWEIGHT.design;
            player.getInventory().clearContent();
            pay(player, knob);
            menu.start(knob, false);
            menu.done(new byte[0]);
            check(helper, CustomPartItem.craft(carried(player).getFirst()).maker().isEmpty() && AdvancementGameTests.earned(player, "stick_with_it") && AdvancementGameTests.earned(player, "heavy_handed"), "nobody has to say who made it");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- in a car ----

    /** They go wherever a ready-made one does, and are there to see; and nowhere that's steered with bars. */
    @GameTest(template = EMPTY)
    public static void gripsGoWhereOthersDo(GameTestHelper helper) {
        int wheels = 0;
        int knobs = 0;
        for (CarType type : CarType.values()) {
            if (!type.isCustom()) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            Build whole = Examples.of(type);
            for (GripDesign design : List.of(GripPreset.LONG_HAUL.design, GripPreset.COCKPIT.design, GripPreset.WIZARD.design)) {
                PartSlot slot = slot(design);
                Fitted made = fitted(design);
                boolean bars = frame.toy != null ? frame.toy.isAstride() : frame.bike;
                if (!frame.has(slot) || bars || frame.toy != null && !design.isWheel()) {
                    check(helper, !frame.has(slot) || !frame.takes(slot, made.part()), type.id() + " has no use for one");
                    continue;
                }
                Component no = Assembly.refusal(frame, whole.without(slot), slot, made);
                check(helper, no == null && frame.takes(slot, made.part()), type.id() + " takes " + design + ": " + said(no));
                Build build = whole.with(slot, made);
                List<Layout.Piece> pieces = Layout.of(frame, build).pieces(slot, made.part());
                check(helper, !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 60), "it's there in a " + type.id());
                check(helper, new BuildStats(frame, build).problems.equals(new BuildStats(frame, whole).problems), type.id() + " drives with it");
                wheels += design.isWheel() ? 1 : 0;
                knobs += design.isWheel() ? 0 : 1;
            }
        }
        check(helper, wheels > 50 && knobs > 20, "they go on that many: " + wheels + ", " + knobs);
        helper.succeed();
    }

    private static double turn(CarType type, GripDesign design) {
        return new BuildStats(FrameKind.of(type), Examples.of(type).with(slot(design), fitted(design))).turnRate;
    }

    /** Small wheels are quick in a car and big ones in a truck; it helps to have hold of them; and short levers, paddles and heavy knobs help a gearbox. */
    @GameTest(template = EMPTY)
    public static void gripsAreWorthHoldingOnTo(GameTestHelper helper) {
        GripDesign small = GripDesign.plain(true).with(Choice.SIZE, 0);
        GripDesign big = GripDesign.plain(true).with(Choice.SIZE, Choice.SIZE.most);
        for (CarType type : List.of(CarType.SPORT_FRAME, CarType.PICKUP_FRAME, CarType.KART_FRAME)) {
            check(helper, turn(type, small) > turn(type, big), type.id() + " turns quicker with a small one: " + turn(type, small) + ", " + turn(type, big));
        }
        for (CarType type : List.of(CarType.LONG_NOSE_FRAME, CarType.SCHOOL_BUS_FRAME)) {
            check(helper, turn(type, small) < turn(type, big), type.id() + " turns quicker with a big one: " + turn(type, small) + ", " + turn(type, big));
        }
        GripDesign slippery = GripDesign.plain(true).with(Choice.COVER_A, Covering.FUR);
        GripDesign sure = GripDesign.plain(true).with(Choice.COVER_A, Covering.SUEDE).with(Choice.GRIP, Choice.FINGERS);
        check(helper, sure.hold() > slippery.hold() + 0.3F && turn(CarType.SPORT_FRAME, sure) > turn(CarType.SPORT_FRAME, slippery), "suede's better to hold on to than fur: " + sure.hold() + ", " + slippery.hold());
        for (GripPreset each : GripPreset.values()) {
            // (No more in it than there is in the ready-made ones, give or take.)
            check(helper, Math.abs(each.design.isWheel() ? each.design.turn() : 0.0F) < 0.05F && Math.abs(each.design.isWheel() ? each.design.heavyTurn() : 0.0F) < 0.05F, each + " isn't magic");
        }
        FrameKind frame = FrameKind.of(CarType.SPORT_FRAME);
        Build plain = Examples.of(CarType.SPORT_FRAME).without(PartSlot.SHIFTER).without(PartSlot.STEERING_WHEEL).with(PartSlot.TRANSMISSION, tight("transmission_manual5"));
        check(helper, !new BuildStats(frame, plain).quick, "nothing's quick about it");
        check(helper, new BuildStats(frame, plain.with(PartSlot.STEERING_WHEEL, fitted(small.with(Choice.PADDLES, 1)))).quick && !new BuildStats(frame, plain.with(PartSlot.STEERING_WHEEL, fitted(small))).quick, "paddles are quicker");
        GripDesign knob = GripDesign.plain(false);
        check(helper, new BuildStats(frame, plain.with(PartSlot.SHIFTER, fitted(knob.with(Choice.LEVER, 0)))).quick && !new BuildStats(frame, plain.with(PartSlot.SHIFTER, fitted(knob.with(Choice.LEVER, 6)))).quick, "and so's a short lever");
        Build worn = plain.with(PartSlot.TRANSMISSION, tight("transmission_manual5").withGrade(Grade.JUNK).withRust(1));
        double light = new BuildStats(frame, worn.with(PartSlot.SHIFTER, fitted(knob.with(Choice.KNOB_STUFF, Stuff.RESIN).with(Choice.TALL, 0)))).balky;
        double heavy = new BuildStats(frame, worn.with(PartSlot.SHIFTER, fitted(GripPreset.HEAVYWEIGHT.design))).balky;
        check(helper, light > 0.0 && heavy < light * 0.6, "a heavy knob goes in where a light one catches: " + light + " to " + heavy);
        check(helper, GripPreset.BLACK_BALL.design.knobGrams() > 40 && GripPreset.BLACK_BALL.design.knobGrams() < 120 && GripPreset.HEAVYWEIGHT.design.knobGrams() > 800, "and they weigh about what they would: " + GripPreset.BLACK_BALL.design.knobGrams()
                + ", " + GripPreset.HEAVYWEIGHT.design.knobGrams());
        helper.succeed();
    }

    /** Whoever looks at the middle of it, or at one of its buttons, finds it there, however far round it's turned; and they don't find what isn't there. */
    @GameTest(template = EMPTY)
    public static void handsFindTheHornAndTheButtons(GameTestHelper helper) {
        GripDesign design = GripPreset.COCKPIT.design;
        for (CarType type : List.of(CarType.SPORT_FRAME, CarType.VAN_FRAME, CarType.LONG_NOSE_FRAME, CarType.SCHOOL_BUS_FRAME, CarType.HOT_ROD_FRAME)) {
            FrameKind frame = FrameKind.of(type);
            Layout layout = Layout.of(frame, Examples.of(type).with(PartSlot.STEERING_WHEEL, fitted(design)));
            Layout.Source source = layout.sources(PartSlot.STEERING_WHEEL).getFirst();
            String model = GripShapes.model(frame);
            for (float degrees : new float[] {0.0F, 40.0F, -90.0F}) {
                Vector3f eye = point(layout, source, model, 0.6F, 3.0F, 9.0F, 0.0F);
                for (int i = 0; i < 4; i++) {
                    float[] button = GripForm.button(design, i);
                    Vector3f at = point(layout, source, model, button[0], button[1], button[2] + 0.06F, degrees);
                    int found = GripAim.aim(layout, design, degrees, eye, at.sub(eye).normalize());
                    check(helper, found == i, "button " + i + " in a " + type.id() + ", " + degrees + " round: " + found);
                }
                Vector3f hub = point(layout, source, model, 0.1F, 0.0F, 0.24F - GripForm.dish(design), degrees);
                check(helper, GripAim.aim(layout, design, degrees, eye, hub.sub(eye).normalize()) == GripAim.HUB, "the horn in a " + type.id());
                Vector3f rim = point(layout, source, model, 0.0F, GripForm.radius(design, 180.0F) * -1.0F, 0.0F, degrees);
                check(helper, GripAim.aim(layout, design, degrees, eye, rim.sub(eye).normalize()) == GripAim.NOTHING, "there's nothing on the rim");
                Vector3f front = point(layout, source, model, 0.0F, 0.0F, -9.0F, 0.0F);
                Vector3f from = point(layout, source, model, 0.0F, 0.0F, 0.0F, 0.0F);
                check(helper, GripAim.aim(layout, design, degrees, front, from.sub(front).normalize()) == GripAim.NOTHING, "nor from the front of it");
            }
            GripDesign plain = GripPreset.EVERYDAY.design;
            float[] button = GripForm.button(design, 0);
            Vector3f eye = point(layout, source, model, 0.6F, 3.0F, 9.0F, 0.0F);
            check(helper, GripAim.aim(layout, plain, 0.0F, eye, point(layout, source, model, button[0] - 0.4F, button[1], button[2], 0.0F).sub(eye).normalize()) == GripAim.NOTHING, "and no buttons on one without");
        }
        helper.succeed();
    }

    /** Where a point in the wheel's own plane is in the car, with the wheel turned {@code degrees} to the left. */
    private static Vector3f point(Layout layout, Layout.Source source, String model, float x, float y, float z, float degrees) {
        double turn = Math.toRadians(degrees);
        float u = (float) (x * Math.cos(turn) - y * Math.sin(turn));
        float v = (float) (x * Math.sin(turn) + y * Math.cos(turn));
        float[] in = GripShapes.put(model, u, v, z);
        return new Vector3f(layout.point(source, in[0], in[1], in[2]));
    }

    /** The three finished cars are whole, and hold what's in their name. */
    @GameTest(template = EMPTY)
    public static void theCarsToHoldOnToAreAllThere(GameTestHelper helper) {
        check(helper, Examples.held().size() == 3, "three of them");
        for (Examples.Wild each : Examples.held()) {
            FrameKind frame = FrameKind.of(each.type());
            BuildStats stats = new BuildStats(frame, each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            check(helper, GripDesign.on(each.build(), true) != null && GripDesign.on(each.build(), false) != null, each.id() + " has its wheel and its lever");
            Blueprint plan = new Blueprint("", "", each.type(), each.build(), 0xFF0000, Livery.PLAIN);
            check(helper, plan.code().length() < Blueprint.LONGEST_CODE / 2 && plan.equals(Blueprint.read(plan.code()).blueprint()), each.id() + "'s blueprint has them just as they are, in " + plan.code().length() + " letters");
            Build put = Build.EMPTY;
            List<PartSlot> order = new ArrayList<>(each.build().slots());
            order.remove(PartSlot.HOOD);
            order.add(PartSlot.HOOD);
            for (PartSlot slot : order) {
                Component no = Assembly.refusal(frame, put, slot, each.build().get(slot));
                check(helper, no == null, each.id() + " takes its " + slot.id() + ": " + said(no));
                put = put.with(slot, each.build().get(slot));
            }
        }
        helper.succeed();
    }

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
    public static void gripsHaveWordsAndRecipes(GameTestHelper helper) throws java.io.IOException {
        JsonObject words;
        try (var in = new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)) {
            words = JsonParser.parseReader(in).getAsJsonObject();
        }
        List<String> keys = new ArrayList<>(List.of("container.reikocars.carving_bench", "block.reikocars.carving_bench", "jei.reikocars.about.carving_bench", "jei.reikocars.about.wheel_handmade", "jei.reikocars.about.shifter_handmade"));
        RandomSource random = RandomSource.create(7L);
        List<GripDesign> all = new ArrayList<>(Arrays.stream(GripPreset.values()).map(each -> each.design).toList());
        for (int i = 0; i < 60; i++) {
            all.add(any(random, i % 2 == 0));
        }
        for (GripDesign design : all) {
            CustomPart part = CustomParts.get(design.part()).with(design);
            words(part.displayName(), keys);
            words(design.named("").displayName(), keys);
            PartText.stats(part, Grade.STOCK).forEach(line -> words(line, keys));
        }
        for (Choice choice : Choice.values()) {
            if (choice.name().matches("(OUT|ZONE|SPOKE|ROUND|KNOB_ZONE)_\\d")) {
                continue; // (those are picked on the picture)
            }
            for (int i = 0; i <= choice.most; i++) {
                words(choice.says(i), keys);
            }
        }
        for (Stuff stuff : Stuff.values()) {
            words(stuff.displayName(), keys);
            keys.add("grips.reikocars.stuff." + stuff.sort.name().toLowerCase(Locale.ROOT) + ".hint");
        }
        for (Covering covering : Covering.values()) {
            words(covering.displayName(), keys);
            keys.add("grips.reikocars.covering." + covering.name().toLowerCase(Locale.ROOT) + ".hint");
        }
        for (String row : List.of("size", "thick", "grip", "open_top", "open_bottom", "dish", "spokes", "spokes_wide", "spokes_stuff", "color", "stuff", "cover_a", "cover_b", "stitch", "thread", "mark", "hub", "hub_color", "face", "emblem", "letters",
                "ink", "paddles", "spinner", "buttons", "job", "tall", "across", "section", "twist", "ground", "lever", "lean", "lever_stuff", "collar", "boot", "base", "base_stuff")) {
            keys.add("gui.reikocars.grips.row." + row);
            keys.add("gui.reikocars.grips.row." + row + ".hint");
        }
        for (String verdict : List.of("good", "proud", "gouged", "chipped", "dull", "streaky", "slack", "creased", "crooked", "loose", "tight", "unfinished")) {
            keys.add("gui.reikocars.grips.verdict." + verdict);
        }
        for (String key : List.of("wheel", "knob", "make", "again", "back", "leave", "skip", "skip.hint", "signed", "unsigned", "sign.hint", "copy", "copy.hint", "copied", "paste", "pasted", "no_code", "undo", "undo.hint", "look", "look.hint", "preset.hint", "name",
                "name.hint", "own", "unsound", "percent", "carried", "page.shape", "page.wrap", "page.middle", "page.lever", "figures.wheel", "figures.knob", "dot.wheel", "dot.knob", "spoke.on", "spoke.off", "zone.bare", "zone.covered", "zone.hint", "view.wheel",
                "view.knob", "view.wrap", "row.job.0", "row.job.1", "row.job.2", "row.job.3", "row.job.0.alone", "row.job.1.alone", "stage.carve", "stage.oil", "stage.wrap", "stage.sew", "then.wheel", "then.knob", "say.carve", "say.carving", "say.carve_last_good",
                "say.chip_bad", "say.gouge_bad", "say.oil", "say.oiling", "say.oil_last", "say.oil_bad", "say.oil_tape_more", "say.wrap", "say.wrap_good", "say.wrap_hard_bad", "say.wrap_slack_more", "say.sew", "say.sewing_good", "say.sew_now_good", "say.sew_tight_bad",
                "say.sew_pull_more", "say.sew_beside_more", "say.sew_loose_more", "say.sew_over_more")) {
            keys.add("gui.reikocars.grips." + key);
        }
        for (String key : keys) {
            check(helper, words.has(key), "words for " + key);
        }
        var recipe = helper.getLevel().getRecipeManager().byKey(ReikoCars.id("carving_bench"));
        check(helper, recipe.isPresent() && !recipe.get().value().getResultItem(helper.getLevel().registryAccess()).isEmpty(), "there's a recipe for the bench");
        check(helper, ModBlocks.CARVING_BENCH.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), "and it's dug up with a pickaxe");
        helper.succeed();
    }
}
