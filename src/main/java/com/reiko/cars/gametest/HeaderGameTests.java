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
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.ExhaustNote;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.HeaderPipes;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.headers.HeaderDesign;
import com.reiko.cars.headers.HeaderFit;
import com.reiko.cars.headers.HeaderLayout;
import com.reiko.cars.headers.HeaderMenu;
import com.reiko.cars.headers.HeaderPlan;
import com.reiko.cars.headers.HeaderPlan.Point;
import com.reiko.cars.headers.HeaderWork;
import com.reiko.cars.hoist.EngineSwap;
import com.reiko.cars.network.HeaderMakingPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.tuning.Livery;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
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
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Exhaust headers somebody's bent and welded themselves: drawing them up, making them, what goes with what, and what they do to an engine and how it sounds. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class HeaderGameTests {
    private static final String EMPTY = "empty";
    private static final CarType TYPE = CarType.SPORT_FRAME;

    private HeaderGameTests() {
    }

    private static Fitted fitted(HeaderDesign design) {
        return Fitted.tight(CustomParts.get(HeaderDesign.PART).with(design));
    }

    private static Fitted tight(String part) {
        return Fitted.tight(CustomParts.get(part));
    }

    /** {@code build} with {@code design} on it, and nothing for it to argue with. */
    private static Build with(Build build, HeaderDesign design) {
        return build.with(PartSlot.HEADERS, fitted(design));
    }

    private static EnginePower power(Build build) {
        return new EnginePower(build.get(PartSlot.ENGINE), build);
    }

    private static String said(Component no) {
        return no == null ? "" : no.getString();
    }

    /** Everything there is to start from can be made, is as long as it's meant to be, and comes back from its code, from a tag and from the network just as it was. */
    @GameTest(template = EMPTY)
    public static void everyHeaderToStartFromIsSound(GameTestHelper helper) {
        for (HeaderLayout layout : HeaderLayout.values()) {
            for (HeaderDesign.Preset preset : HeaderDesign.Preset.values()) {
                HeaderDesign design = preset.of(layout);
                String name = preset + " for a " + layout;
                check(helper, design.isSound() && design.layout() == layout, name + " can be made");
                check(helper, design.plan().turbo() == (preset == HeaderDesign.Preset.TURBO), name + " leads where it should");
                float spread = design.route().spread();
                check(helper, preset == HeaderDesign.Preset.RUMBLER ? spread >= HeaderMenu.LOPSIDED : spread < 0.7F, name + " are that far apart: " + spread);
                check(helper, design.equals(HeaderDesign.of(design.code())) && design.equals(HeaderDesign.shared(design.share())) && design.equals(HeaderDesign.shared(" " + design.share() + "\n")), name + " comes back from " + design.share());
                var tag = HeaderDesign.CODEC.encodeStart(NbtOps.INSTANCE, design).getOrThrow();
                check(helper, design.equals(HeaderDesign.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow()), name + " is kept");
                ItemStack stack = CustomPartItem.stack(fitted(design));
                RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
                ItemStack.STREAM_CODEC.encode(buf, stack);
                check(helper, design.equals(CustomPartItem.of(ItemStack.STREAM_CODEC.decode(buf)).design()), name + " is told as it is");
                check(helper, design.mass() > 1.0F && design.mass() < 40.0F && !design.materials().isEmpty(), name + " weighs something: " + design.mass());
            }
            float shortest = HeaderDesign.Preset.EVERYDAY.of(layout).route().length();
            float longest = HeaderDesign.Preset.LONG_TUBE.of(layout).route().length();
            check(helper, longest > shortest + 9.0F, "long ones are longer: " + shortest + ", " + longest);
        }
        for (String nonsense : List.of("", "h", "hAAAA", "h????", "RKH1-", "RKH1-AAAAAA", "RKD1-" + HeaderDesign.PLAIN.share(), HeaderDesign.PLAIN.share() + "A", "h".repeat(500))) {
            check(helper, HeaderDesign.of(nonsense) == null && HeaderDesign.shared(nonsense) == null, "that's nothing: " + nonsense);
        }
        helper.succeed();
    }

    /** Whatever anybody drags about, it's either made right or it says what's wrong; and what's sent by somebody who'd skip that isn't made. */
    @GameTest(template = EMPTY)
    public static void bendsThatWontDoSaySo(GameTestHelper helper) {
        RandomSource random = RandomSource.create(11L);
        int bad = 0;
        for (int i = 0; i < 300; i++) {
            HeaderDesign design = HeaderDesign.Preset.values()[random.nextInt(6)].of(HeaderLayout.values()[random.nextInt(8)]);
            HeaderPlan plan = design.plan();
            for (int j = 0; j < 3; j++) {
                plan = plan.with(random.nextInt(design.layout().pipes), random.nextInt(HeaderPlan.EACH), new Point(random.nextInt(90) - 5, random.nextInt(100) - 40, random.nextInt(100) - 50));
            }
            HeaderDesign moved = design.withPlan(plan);
            check(helper, moved.equals(HeaderDesign.of(moved.code())), "it's kept as it's drawn: " + moved.code());
            boolean troubled = java.util.Arrays.stream(moved.route().troubles()).anyMatch(java.util.Objects::nonNull);
            check(helper, troubled != moved.isSound(), "it's in trouble or it's sound");
            bad += moved.isSound() ? 0 : 1;
            EnginePower tried = HeaderPipes.tried(HeaderPipes.engines().stream().filter(engine -> HeaderPipes.layout(engine) == moved.layout()).findFirst().orElseThrow(), moved).after();
            check(helper, tried.horsepower > 0.0 && Double.isFinite(tried.horsepower) && Double.isFinite(tried.spread), "and it comes to something: " + tried.horsepower);
        }
        check(helper, bad > 200, "most of what's thrown about at random won't do: " + bad);
        // The bench's own buttons: longer, shorter, and all of a length.
        for (HeaderLayout layout : HeaderLayout.values()) {
            HeaderPlan plan = HeaderDesign.Preset.RUMBLER.of(layout).plan();
            HeaderPlan even = HeaderFit.even(plan);
            check(helper, even != null && HeaderDesign.route(even).isSound() && HeaderDesign.route(even).spread() < HeaderDesign.route(plan).spread() / 3.0F, layout + " evens out: " + (even == null ? "no" : HeaderDesign.route(even).spread()));
            HeaderPlan start = HeaderDesign.Preset.RACE.of(layout).plan();
            float was = HeaderDesign.route(start).length();
            HeaderPlan longer = HeaderFit.fit(start, was + 2.0F);
            check(helper, longer != null && HeaderDesign.route(longer).isSound() && Math.abs(HeaderDesign.route(longer).length() - was - 2.0F) < 1.0F, layout + " gets longer: " + was + " to " + (longer == null ? "no" : HeaderDesign.route(longer).length()));
        }
        helper.succeed();
    }

    /** Long pipes pull low down and short ones high up; narrow ones choke; all of a length is worth more than not; and good work's worth more than bad. */
    @GameTest(template = EMPTY)
    public static void shapeIsPower(GameTestHelper helper) {
        for (CustomPart engine : HeaderPipes.engines()) {
            HeaderLayout layout = HeaderPipes.layout(engine);
            HeaderDesign shorts = HeaderDesign.Preset.EVERYDAY.of(layout);
            HeaderDesign longs = shorts.withPlan(HeaderDesign.Preset.LONG_TUBE.of(layout).plan().withPairs(shorts.plan().pairs()).withTube(shorts.plan().tube()).withCollector(shorts.plan().collector()));
            EnginePower low = HeaderPipes.tried(engine, longs).after();
            EnginePower high = HeaderPipes.tried(engine, shorts).after();
            EnginePower plain = HeaderPipes.tried(engine, shorts).before();
            String name = engine.id();
            check(helper, plain.headers() == null && low.headers().tuned < high.headers().tuned - 100.0, name + ": long ones work lower down: " + low.headers().tuned + ", " + high.headers().tuned);
            double early = low.headers().tuned;
            double redline = plain.redline;
            check(helper, early > redline || low.headers().gain(early) > high.headers().gain(early), name + ": and beat short ones there");
            // (Not always the racing ones: a big block that never turns that fast does better with long ones.)
            double best = 0.0;
            for (HeaderDesign.Preset preset : HeaderDesign.Preset.values()) {
                best = Math.max(best, HeaderPipes.tried(engine, HeaderPipes.ready(preset, engine)).after().headers().best(redline)[0]);
            }
            check(helper, best > (redline > 4000.0 ? 0.05 : 0.01), name + " gains by the best of them: " + best); // (a big rig's diesel never turns fast enough to get much out of it)
            for (HeaderDesign.Preset preset : HeaderDesign.Preset.values()) {
                if (preset != HeaderDesign.Preset.TURBO) {
                    HeaderDesign suited = HeaderPipes.ready(preset, engine);
                    check(helper, suited.isSound() && suited.plan().tube() >= preset.of(layout).plan().tube(), name + " on " + preset + " fits, and is wide enough");
                    double gain = HeaderPipes.tried(engine, suited).after().horsepower / plain.horsepower - 1.0;
                    check(helper, gain > -0.12 && gain < 0.16, name + " on " + preset + " makes about as much as ever: " + gain);
                }
            }
            EnginePower choked = HeaderPipes.tried(engine, shorts.withPlan(shorts.plan().withTube(0))).after();
            check(helper, choked.power(redline) < high.power(redline) || shorts.plan().tube() == 0, name + ": narrow ones choke it");
            double uneven = HeaderPipes.tried(engine, HeaderDesign.Preset.RUMBLER.of(layout)).after().headers().even;
            check(helper, uneven < high.headers().even - 0.3, name + ": it's worth having them all of a length: " + uneven);
        }
        // The better they're made, the better they do.
        Build build = Build.EMPTY.with(PartSlot.ENGINE, tight("engine_v8")).with(PartSlot.EXHAUST, tight("exhaust_dual"));
        double last = power(build).horsepower;
        for (Workmanship level : List.of(Workmanship.ROUGH, Workmanship.GOOD, Workmanship.MASTERPIECE)) {
            Fitted headers = CustomPartItem.fitted(CustomPartItem.withCraft(CustomPartItem.stack(fitted(HeaderDesign.Preset.RACE.of(HeaderLayout.V8))), new com.reiko.cars.custom.Craft(level, "", "")), 0);
            double now = power(build.with(PartSlot.HEADERS, headers)).horsepower;
            check(helper, now > last, level + " ones make more: " + last + " to " + now);
            last = now;
        }
        helper.succeed();
    }

    /** A turbo on short, wrapped, narrow pipes is awake sooner than on long bare ones; and either turbo, one-piece or built up, knows it. */
    @GameTest(template = EMPTY)
    public static void turbosWakeUpOnGoodHeaders(GameTestHelper helper) {
        for (HeaderLayout layout : HeaderLayout.values()) {
            HeaderDesign quick = HeaderDesign.Preset.TURBO.of(layout);
            HeaderDesign slow = quick.withFinish(HeaderDesign.Finish.BARE).withPlan(quick.plan().withTube(HeaderPlan.WIDEST));
            check(helper, quick.flow(3.0, 6000.0).wakes < slow.flow(3.0, 6000.0).wakes, layout + ": " + quick.flow(3.0, 6000.0).wakes + " and " + slow.flow(3.0, 6000.0).wakes);
        }
        Examples.Wild car = Examples.blown("early_bird");
        HeaderDesign quick = HeaderDesign.Preset.TURBO.of(HeaderLayout.I4);
        EnginePower plain = power(car.build());
        EnginePower better = power(with(car.build(), quick));
        check(helper, plain.turbo != null && better.turbo != null && better.turbo.lag < plain.turbo.lag && better.boostAt(2000.0) > plain.boostAt(2000.0), "it's there sooner: " + plain.boostAt(2000.0) + " to " + better.boostAt(2000.0) + ", " + plain.turbo.lag + " to "
                + better.turbo.lag);
        check(helper, better.heat < plain.heat, "and keeps its heat in the pipes: " + plain.heat + " to " + better.heat);
        helper.succeed();
    }

    /** Pipes of all sorts of lengths make an engine lope, long ones sound deeper, and one with ready-made pipes sounds as it always did. */
    @GameTest(template = EMPTY)
    public static void shapeIsSound(GameTestHelper helper) {
        for (CustomPart engine : HeaderPipes.engines()) {
            HeaderLayout layout = HeaderPipes.layout(engine);
            ExhaustNote even = HeaderPipes.tried(engine, HeaderDesign.Preset.RACE.of(layout)).note();
            ExhaustNote lopes = HeaderPipes.tried(engine, HeaderDesign.Preset.RUMBLER.of(layout)).note();
            ExhaustNote deep = HeaderPipes.tried(engine, HeaderDesign.Preset.LONG_TUBE.of(layout)).note();
            check(helper, even.voice.uneven() < 0.03 && lopes.voice.uneven() > 0.2, engine.id() + " lopes: " + even.voice.uneven() + ", " + lopes.voice.uneven());
            check(helper, deep.voice.pipe() > even.voice.pipe() && !lopes.voice.equals(even.voice), engine.id() + ": more pipe to ring: " + even.voice.pipe() + ", " + deep.voice.pipe());
        }
        for (CarType type : CarType.values()) {
            if (type.isCustom()) {
                Build build = Examples.of(type);
                BuildStats stats = new BuildStats(FrameKind.of(type), build);
                check(helper, stats.engine.headers() == null && (stats.note.voice == null || stats.note.voice.uneven() == 0.0), type + " is as it was");
            }
        }
        helper.succeed();
    }

    // ---- making them ----

    /** What a careful pair of hands does for {@code design}: each bend {@code past} degrees too far, and the torch {@code high} over the seam and {@code hot} over just right. */
    public static byte[] make(HeaderDesign design, float past, float high, float hot) {
        HeaderWork work = new HeaderWork(design);
        ByteArrayOutputStream trace = new ByteArrayOutputStream();
        while (!work.isOver() && trace.size() < HeaderWork.LONGEST) {
            boolean down = false;
            float hand = 0.5F;
            if (work.stage() == HeaderWork.Stage.BEND) {
                down = !work.isPaused() && (work.pulled() + 1.0F) * (1.0F - design.metal().springs) < work.mark() + past;
            } else {
                float at = Math.min(1.0F, (work.run() + 3.0F) / HeaderWork.SEAM);
                hand = Mth.clamp(work.seam(at) + high, 0.0F, 1.0F);
                down = work.heat() < HeaderWork.RIGHT + hot;
            }
            int input = HeaderWork.input(down, hand);
            work.step(input);
            trace.write(input);
        }
        return trace.toByteArray();
    }

    /** The same moves come to the same thing on either side; a careful hand's worth more than a careless one; and just anything's worth next to nothing. */
    @GameTest(template = EMPTY)
    public static void headersAreAsGoodAsTheHand(GameTestHelper helper) {
        RandomSource random = RandomSource.create(6L);
        for (HeaderLayout layout : HeaderLayout.values()) {
            for (HeaderDesign.Preset preset : HeaderDesign.Preset.values()) {
                HeaderDesign design = preset.of(layout);
                String name = preset + " for a " + layout;
                byte[] careful = make(design, 0.0F, 0.0F, 0.0F);
                HeaderWork work = HeaderWork.of(design, careful);
                check(helper, work.score() >= 88 && work.stage() == HeaderWork.Stage.OVER && work.verdict().equals("good") && careful.length < 1000, name + " with care: " + work.score() + " in " + careful.length + ", " + work.verdict());
                check(helper, HeaderWork.of(design, careful).score() == work.score(), "the same again");
                HeaderWork over = HeaderWork.of(design, make(design, 9.0F, 0.0F, 0.0F));
                check(helper, over.score() < work.score() - 12 && over.verdict().equals("over"), name + " bent too far: " + over.score() + ", " + over.verdict());
                HeaderWork off = HeaderWork.of(design, make(design, 0.0F, 0.16F, 0.0F));
                check(helper, off.score() < work.score() - 12 && off.verdict().equals("wander"), name + " off the seam: " + off.score() + ", " + off.verdict());
                HeaderWork hot = HeaderWork.of(design, make(design, 0.0F, 0.0F, 0.4F));
                check(helper, hot.score() < work.score() - 12 && (hot.verdict().equals("hot") || hot.verdict().equals("holes")), name + " too hot: " + hot.score() + ", " + hot.verdict());
            }
            byte[] nonsense = new byte[HeaderWork.LONGEST * 2];
            for (int at = 0; at < nonsense.length; at++) {
                nonsense[at] = (byte) random.nextInt(256);
            }
            HeaderDesign design = HeaderDesign.Preset.RACE.of(layout);
            check(helper, HeaderWork.of(design, nonsense).score() < 60 && HeaderWork.of(design, new byte[0]).score() <= 10, "just anything's no good: " + HeaderWork.of(design, nonsense).score());
        }
        helper.succeed();
    }

    private static List<ItemStack> carried(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    private static void pay(ServerPlayer player, HeaderDesign design) {
        for (SizedIngredient material : design.materials()) {
            player.getInventory().add(material.getItems()[0].copyWithCount(material.count()));
        }
    }

    /** From a drawing to a set of headers with a name on them: paid for, given back if it's thought better of, and gone once a pipe's been bent. */
    @GameTest(template = EMPTY)
    public static void makesHeaders(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            HeaderDesign design = HeaderDesign.Preset.SNAKES.of(HeaderLayout.V8);
            BlockPos at = new BlockPos(3, 2, 3);
            helper.setBlock(at.below(), Blocks.STONE);
            helper.setBlock(at, ModBlocks.HEADER_BENCH.get());
            player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
            HeaderMenu menu = HeaderMenu.create(6, player, helper.absolutePos(at));
            player.containerMenu = menu;
            check(helper, menu.stillValid(player) && !menu.start(design, true), "it's not made of nothing");
            pay(player, design);
            check(helper, menu.canMake(design), "that's all it takes");
            HeaderDesign kinked = design.withPlan(design.plan().with(0, 0, new Point(0, 0, 0)));
            check(helper, !kinked.isSound() && !menu.start(kinked, true), "what can't be made isn't");
            menu.act(player, new HeaderMakingPayload(HeaderMakingPayload.START, design, true, new byte[0]));
            check(helper, carried(player).isEmpty() && !menu.start(design, true), "it's on the bench: " + carried(player));
            menu.act(player, HeaderMakingPayload.of(HeaderMakingPayload.STOP, design));
            check(helper, menu.canMake(design), "and back off it");
            menu.start(design, true);
            menu.act(player, HeaderMakingPayload.of(HeaderMakingPayload.USED, design));
            menu.act(player, HeaderMakingPayload.of(HeaderMakingPayload.STOP, design));
            check(helper, carried(player).isEmpty() && menu.times() == 0, "what's been bent is gone");
            // All in a moment, it can't have been done well.
            byte[] trace = make(design, 0.0F, 0.0F, 0.0F);
            pay(player, design);
            menu.start(design, true);
            menu.done(trace);
            check(helper, menu.times() == 1 && menu.result() < 50, "done in no time: " + menu.result());
            player.getInventory().clearContent();
            pay(player, design);
            check(helper, menu.start(design, true), "again");
            menu.waited(trace.length);
            menu.done(trace);
            ItemStack made = carried(player).getFirst();
            check(helper, carried(player).size() == 1 && design.equals(CustomPartItem.of(made).design()), "one, to the drawing: " + made);
            check(helper, CustomPartItem.craft(made).level() == Workmanship.GOOD && CustomPartItem.craft(made).maker().equals(player.getGameProfile().getName()), "with a name on: " + CustomPartItem.craft(made));
            check(helper, menu.result() >= 88 && menu.times() == 2 && AdvancementGameTests.earned(player, "round_the_bend") && AdvancementGameTests.earned(player, "bundle_of_snakes")
                    && !AdvancementGameTests.earned(player, "potato_potato"), "as good as an apprentice makes them: " + menu.result());
            HeaderDesign lopsided = HeaderDesign.Preset.RUMBLER.of(HeaderLayout.FLAT4);
            player.getInventory().clearContent();
            pay(player, lopsided);
            menu.start(lopsided, false);
            menu.done(new byte[0]);
            check(helper, CustomPartItem.craft(carried(player).getFirst()).maker().isEmpty() && AdvancementGameTests.earned(player, "potato_potato"), "nobody has to say who made them");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- on a car ----

    /** They go on the engine they're made for, lead up to a turbo or don't, whichever's there; and nothing goes on after that they'd be in the way of. */
    @GameTest(template = EMPTY)
    public static void headersGoWithWhatTheyreMadeFor(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(TYPE);
        Build v8 = Examples.of(TYPE).without(PartSlot.HOOD).without(PartSlot.BOOST).with(PartSlot.ENGINE, tight("engine_v8")).with(PartSlot.EXHAUST, tight("exhaust_dual"));
        Fitted plain = fitted(HeaderDesign.Preset.EVERYDAY.of(HeaderLayout.V8));
        Fitted turbo = fitted(HeaderDesign.Preset.TURBO.of(HeaderLayout.V8));
        check(helper, Assembly.refusal(frame, v8, PartSlot.HEADERS, plain) == null, "a V8's go on a V8: " + said(Assembly.refusal(frame, v8, PartSlot.HEADERS, plain)));
        check(helper, Assembly.refusal(frame, v8.without(PartSlot.EXHAUST), PartSlot.HEADERS, plain) == null, "with nothing behind them, too");
        check(helper, Assembly.refusal(frame, v8, PartSlot.HEADERS, fitted(HeaderDesign.Preset.EVERYDAY.of(HeaderLayout.V6))) != null, "a V6's don't");
        check(helper, Assembly.refusal(frame, v8.without(PartSlot.ENGINE), PartSlot.HEADERS, plain) != null, "nor with no engine");
        check(helper, Assembly.refusal(frame, v8.with(PartSlot.EXHAUST, tight("exhaust_zoomies")), PartSlot.HEADERS, plain) != null, "zoomies are headers already");
        check(helper, Assembly.refusal(frame, v8, PartSlot.HEADERS, turbo) != null, "there's no turbo for those");
        for (String blower : List.of("turbo_single", "turbo_twin")) {
            Build blown = v8.with(PartSlot.BOOST, tight(blower));
            check(helper, Assembly.refusal(frame, blown, PartSlot.HEADERS, turbo) == null && Assembly.refusal(frame, blown, PartSlot.HEADERS, plain) != null, blower + " wants those that lead up to it");
        }
        Build roots = v8.with(PartSlot.BOOST, tight("supercharger_roots"));
        check(helper, Assembly.refusal(frame, roots, PartSlot.HEADERS, plain) == null && Assembly.refusal(frame, roots, PartSlot.HEADERS, turbo) != null, "a supercharger doesn't care");
        Build on = v8.with(PartSlot.HEADERS, plain);
        check(helper, Assembly.refusal(frame, on, PartSlot.BOOST, tight("turbo_single")) != null && Assembly.refusal(frame, on, PartSlot.BOOST, tight("supercharger_roots")) == null, "no turbo goes on top of those");
        check(helper, Assembly.refusal(frame, on.without(PartSlot.EXHAUST), PartSlot.EXHAUST, tight("exhaust_zoomies")) != null && Assembly.refusal(frame, on.without(PartSlot.EXHAUST), PartSlot.EXHAUST, tight("exhaust_side")) == null, "nor zoomies");
        helper.succeed();
    }

    /** What comes with an engine comes out with it: headers, too. */
    @GameTest(template = EMPTY)
    public static void headersComeOutWithTheEngine(GameTestHelper helper) {
        CustomCar car = CustomCarGameTests.car(helper, TYPE);
        HeaderDesign design = HeaderDesign.Preset.RACE.of(HeaderLayout.V12);
        Examples.Wild high = Examples.piped("high_note");
        car.setBuild(high.build().without(PartSlot.HOOD));
        EngineSwap out = EngineSwap.out(car.workpiece());
        check(helper, out.load().get(PartSlot.HEADERS) != null && design.equals(out.load().part(PartSlot.HEADERS).design()), "they're still on it");
        check(helper, car.build().get(PartSlot.HEADERS) == null && car.build().get(PartSlot.ENGINE) == null && car.build().get(PartSlot.EXHAUST) != null, "and the exhaust's still on the car");
        helper.succeed();
    }

    /** A ready-made car takes them, too, with its hood up; and its other engine if they came on that. */
    @GameTest(template = EMPTY)
    public static void readyMadeCarsTakeHeaders(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            com.reiko.cars.car.CarEntity car = CarGameTests.car(helper, CarType.SEDAN);
            car.setOwner(player);
            com.reiko.cars.custom.Restomod mods = car.restomod();
            CustomPart engine = mods.build().part(PartSlot.ENGINE);
            Fitted headers = fitted(HeaderDesign.Preset.RACE.of(HeaderPipes.layout(engine)));
            check(helper, mods.outOfReach(player, PartSlot.HEADERS, true) != null, "not through the hood");
            mods.setHoodUp(true);
            check(helper, mods.outOfReach(player, PartSlot.HEADERS, true) == null, "with that up, with no lift: " + said(mods.outOfReach(player, PartSlot.HEADERS, true)));
            check(helper, mods.refusal(PartSlot.HEADERS, headers) == null, "they go on: " + said(mods.refusal(PartSlot.HEADERS, headers)));
            double was = mods.stats().acceleration;
            mods.setBuild(mods.build().with(PartSlot.HEADERS, headers));
            check(helper, car.isRestomod() && mods.stats().acceleration > was && com.reiko.cars.custom.Restomod.changes(mods.frame(), mods.build()).size() == 1, "and it's quicker: " + was + " to " + mods.stats().acceleration);
            check(helper, !mods.layout().pieces(PartSlot.HEADERS, headers.part()).isEmpty(), "and there they are");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** On every frame that takes them, on every sort of engine, there's a shape for them, what an exhaust comes with for headers is gone, and they stay under a hood. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void headersFitUnderTheHood(GameTestHelper helper) {
        int on = 0;
        for (CarType type : CarType.values()) {
            FrameKind frame = type.isCustom() ? FrameKind.of(type) : null;
            if (frame == null || !frame.has(PartSlot.HEADERS)) {
                continue;
            }
            for (CustomPart engine : HeaderPipes.engines()) {
                Build bare = Examples.of(type).without(PartSlot.HOOD).without(PartSlot.BOOST).without(PartSlot.INTAKE).without(PartSlot.ENGINE).without(PartSlot.TRANSMISSION);
                if (Assembly.refusal(frame, bare, PartSlot.ENGINE, Fitted.tight(engine)) != null) {
                    continue;
                }
                Build build = bare.with(PartSlot.ENGINE, Fitted.tight(engine));
                CustomPart exhaust = build.part(PartSlot.EXHAUST);
                build = exhaust == null || HeaderPipes.isOwn(exhaust) || exhaust.isElectric() ? build.without(PartSlot.EXHAUST) : build;
                for (HeaderDesign.Preset preset : List.of(HeaderDesign.Preset.LONG_TUBE, HeaderDesign.Preset.RUMBLER, HeaderDesign.Preset.TURBO)) {
                    Fitted headers = fitted(preset.of(HeaderPipes.layout(engine)));
                    Build whole = preset == HeaderDesign.Preset.TURBO ? build.with(PartSlot.BOOST, tight("turbo_single")) : build;
                    if (preset == HeaderDesign.Preset.TURBO && Assembly.refusal(frame, build, PartSlot.BOOST, tight("turbo_single")) != null) {
                        continue;
                    }
                    Component no = Assembly.refusal(frame, whole, PartSlot.HEADERS, headers);
                    check(helper, no == null, type.id() + " with an " + engine.id() + " takes them: " + said(no));
                    whole = whole.with(PartSlot.HEADERS, headers);
                    Layout layout = Layout.of(frame, whole);
                    List<Layout.Piece> pieces = layout.pieces(PartSlot.HEADERS, headers.part());
                    check(helper, !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 100), "they're there in a " + type.id());
                    on++;
                    if (frame.has(PartSlot.HOOD) && !frame.rearEngine && !type.isHeavyFrame() && Assembly.refusal(frame, whole, PartSlot.HOOD, tight("hood_flat")) == null) {
                        float out = TurboGameTests.pokes(Layout.of(frame, whole.with(PartSlot.HOOD, tight("hood_flat"))).pieces(PartSlot.HOOD, CustomParts.get("hood_flat")), pieces);
                        check(helper, out < 0.25F, preset + " on an " + engine.id() + " in a " + type.id() + " sticks out of the hood by " + out);
                    }
                }
            }
        }
        check(helper, on > 200, "they go on in that many ways: " + on);
        helper.succeed();
    }

    /** The three finished cars are whole, and better for them. */
    @GameTest(template = EMPTY)
    public static void theCarsWithHeadersAreAllThere(GameTestHelper helper) {
        check(helper, Examples.piped().size() == 3, "three of them");
        for (Examples.Wild each : Examples.piped()) {
            FrameKind frame = FrameKind.of(each.type());
            BuildStats stats = new BuildStats(frame, each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            check(helper, stats.engine.headers() != null, each.id() + " has its headers");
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
        Examples.Wild high = Examples.piped("high_note");
        BuildStats with = new BuildStats(FrameKind.of(high.type()), high.build());
        BuildStats without = new BuildStats(FrameKind.of(high.type()), high.build().without(PartSlot.HEADERS));
        check(helper, with.horsepower > without.horsepower * 1.03 && with.topSpeed >= without.topSpeed && with.acceleration >= without.acceleration, "it's stronger: " + without.horsepower + " to " + with.horsepower);
        Build small = Examples.of(CarType.MIDSIZE_FRAME).with(PartSlot.ENGINE, tight("engine_i4"));
        double was = new BuildStats(FrameKind.of(CarType.MIDSIZE_FRAME), small).acceleration;
        double now = new BuildStats(FrameKind.of(CarType.MIDSIZE_FRAME), with(small, HeaderDesign.Preset.RACE.of(HeaderLayout.I4))).acceleration;
        check(helper, now > was * 1.02, "and a small one gets away quicker: " + was + " to " + now);
        check(helper, HeaderPipes.of(Examples.handmade().getFirst().build()) != null, "and so's the one that's handmade all through");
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
    public static void headersHaveWordsAndRecipes(GameTestHelper helper) throws java.io.IOException {
        JsonObject words;
        try (var in = new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)) {
            words = JsonParser.parseReader(in).getAsJsonObject();
        }
        List<String> keys = new ArrayList<>(List.of("container.reikocars.header_bench", "block.reikocars.header_bench", "jei.reikocars.about.header_bench", "jei.reikocars.about.headers_handmade"));
        for (HeaderLayout layout : HeaderLayout.values()) {
            for (HeaderDesign.Preset preset : HeaderDesign.Preset.values()) {
                words(preset.displayName(), keys);
                for (HeaderDesign.Finish finish : HeaderDesign.Finish.values()) {
                    CustomPart part = CustomParts.get(HeaderDesign.PART).with(preset.of(layout).withFinish(finish));
                    words(part.displayName(), keys);
                    PartText.stats(part, Grade.STOCK).forEach(line -> words(line, keys));
                    keys.add("headers.reikocars.finish." + finish.name().toLowerCase(Locale.ROOT) + ".hint");
                }
            }
        }
        for (HeaderDesign.Metal metal : HeaderDesign.Metal.values()) {
            words(metal.displayName(), keys);
            keys.add("headers.reikocars.metal." + metal.name().toLowerCase(Locale.ROOT) + ".hint");
        }
        for (String row : List.of("engine", "goes_to", "tube", "joined", "collector", "metal", "finish")) {
            keys.add("gui.reikocars.headers.row." + row);
            keys.add("gui.reikocars.headers.row." + row + ".hint");
        }
        for (String verdict : List.of("good", "over", "under", "again", "hot", "cold", "holes", "wander", "unfinished")) {
            keys.add("gui.reikocars.headers.verdict." + verdict);
        }
        for (String trouble : List.of("kink", "engine", "pipe", "room")) {
            keys.add("gui.reikocars.headers.trouble." + trouble);
        }
        words(PartSlot.HEADERS.displayName(), keys);
        for (String key : keys) {
            check(helper, words.has(key), "words for " + key);
        }
        var recipe = helper.getLevel().getRecipeManager().byKey(ReikoCars.id("header_bench"));
        check(helper, recipe.isPresent() && !recipe.get().value().getResultItem(helper.getLevel().registryAccess()).isEmpty(), "there's a recipe for the bench");
        check(helper, ModBlocks.HEADER_BENCH.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), "and it's dug up with a pickaxe");
        helper.succeed();
    }
}
