package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.brakes.BrakeDesign;
import com.reiko.cars.brakes.BrakeMenu;
import com.reiko.cars.brakes.BrakeWork;
import com.reiko.cars.brakes.Disc;
import com.reiko.cars.brakes.Stopping;
import com.reiko.cars.brakes.Warp;
import com.reiko.cars.car.CarType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.network.BrakeMakingPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.wheels.RimDesign;
import com.reiko.cars.wheels.Size;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Brakes somebody's drawn and turned themselves: making them, how hot they get and what that does, and which end of the car does the stopping. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class BrakeGameTests {
    private static final String EMPTY = "empty";
    private static final String YARD = "yard";
    private static final CarType TYPE = CarType.SPORT_FRAME;

    private BrakeGameTests() {
    }

    private static CustomPart part(BrakeDesign design) {
        return CustomParts.get(BrakeDesign.PART).with(design);
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 1.0E-4;
    }

    /** {@code build} with {@code front} and {@code rear} on it. */
    private static Build braked(Build build, BrakeDesign front, BrakeDesign rear) {
        for (int i = 0; i < 4; i++) {
            build = build.with(PartSlot.BRAKES.get(i), Fitted.tight(part(i < 2 ? front : rear)));
        }
        return build;
    }

    private static Build with(Build build, String control, int setting) {
        return build.with(PartSlot.BRAKE_BALANCE, Fitted.tight(CustomParts.get(control)).withSetting(setting));
    }

    private static Stopping stopping(Build build) {
        return new Stopping(FrameKind.of(TYPE), build);
    }

    private static <T> T any(T[] all, RandomSource random) {
        return all[random.nextInt(all.length)];
    }

    private static BrakeDesign any(RandomSource random) {
        return new BrakeDesign(any(BrakeDesign.Metal.values(), random), random.nextInt(BrakeDesign.BIGGEST + 1), random.nextInt(BrakeDesign.THICKEST + 1), any(BrakeDesign.Vents.values(), random),
                any(BrakeDesign.Face.values(), random), DyeColor.byId(random.nextInt(16)), any(BrakeDesign.Caliper.values(), random), any(BrakeDesign.Pads.values(), random),
                any(BrakeDesign.Backing.values(), random), "BRAKE 2000".substring(0, random.nextInt(9)), DyeColor.byId(random.nextInt(16)));
    }

    /** Cars that nobody's made brakes for stop as they always have, however hot they've got: every example there is, but for those that are here for this. */
    @GameTest(template = EMPTY)
    public static void readyMadeBrakesAreAsTheyWere(GameTestHelper helper) {
        float[] hot = {900.0F, 20.0F, 1200.0F, 450.0F};
        List<Stopping> all = new ArrayList<>();
        List.of(Examples.wild(), Examples.rods(), Examples.wired(), Examples.weathered(), Examples.duty(), Examples.electric(), Examples.homes(), Examples.geared(), Examples.trips(), Examples.setUp(), Examples.farm())
                .forEach(some -> some.forEach(each -> all.add(new BuildStats(FrameKind.of(each.type()), each.build()).stopping)));
        for (CarType type : CarType.values()) {
            if (type.isCustom()) {
                all.add(new BuildStats(FrameKind.of(type), Examples.of(type)).stopping);
            }
        }
        for (Stopping each : all) {
            check(helper, !each.own && each.wears == 1.0 && each.bites(hot, true) == 1.0 && each.balance(0.1, 1.0) == 1.0 && each.locks(0.95, 0.2) == 0, "nobody's touched these: " + each.discs);
        }
        check(helper, all.size() > 60, "that's all of them: " + all.size());
        CustomCar car = CustomCarGameTests.car(helper, TYPE);
        car.setBuild(Examples.of(TYPE));
        car.brakes().setHeat(900.0F, 900.0F, 900.0F, 900.0F);
        for (int i = 0; i < 40; i++) {
            check(helper, car.brakes().bites(true, 0.8, 1.0) == 1.0 && car.brakes().steers() == 1.0, "not a bit less");
        }
        helper.succeed();
    }

    /** What's been drawn comes back the same out of a code, a save and a packet, and nonsense isn't a brake. */
    @GameTest(template = EMPTY)
    public static void brakeCodesComeBack(GameTestHelper helper) {
        RandomSource random = RandomSource.create(8L);
        for (int i = 0; i < 400; i++) {
            BrakeDesign design = any(random);
            check(helper, design.equals(BrakeDesign.of(design.code())), "the same: " + design + " by " + design.code());
            check(helper, design.equals(BrakeDesign.shared(design.share())) && design.share().startsWith("RKD1-"), "to a friend as well: " + design.share());
            String text = design.share();
            int at = 5 + random.nextInt(text.length() - 5);
            String wrong = text.substring(0, at) + (text.charAt(at) == 'A' ? 'B' : 'A') + text.substring(at + 1);
            check(helper, BrakeDesign.shared(wrong) == null, "a letter wrong and it's not one: " + wrong);
            if (i < 40) {
                ItemStack stack = CustomPartItem.stack(Fitted.tight(part(design)).withSetting(3));
                var ops = helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
                ItemStack saved = ItemStack.CODEC.encodeStart(ops, stack).flatMap(tag -> ItemStack.CODEC.parse(ops, tag)).getOrThrow();
                check(helper, design.equals(CustomPartItem.of(saved).design()) && Warp.of(CustomPartItem.fitted(saved, 0)) == 3, "it's kept, and so is how warped it is");
                Build build = braked(Examples.of(TYPE), design, design);
                RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
                Build.STREAM_CODEC.encode(buf, build);
                check(helper, Build.STREAM_CODEC.decode(buf).equals(build), "and told to everybody");
            }
        }
        for (String no : List.of("", "b", "b!!!!", "bAAAA", "b________", "rAAAAAAA", BrakeDesign.PLAIN.code() + "AAAAAAAAAAAAAAAAAAAA")) {
            check(helper, BrakeDesign.of(no) == null, "not a brake: " + no);
        }
        check(helper, BrakeDesign.shared("RKR1-AAAA") == null && BrakeDesign.tidy("ab-c ~d efghijk").length() <= 10, "nor's somebody else's code");
        helper.succeed();
    }

    private static void more(GameTestHelper helper, String what, Function<BrakeDesign, Float> of, BrakeDesign... rising) {
        for (int i = 1; i < rising.length; i++) {
            check(helper, of.apply(rising[i]) > of.apply(rising[i - 1]), what + ": " + of.apply(rising[i - 1]) + " to " + of.apply(rising[i]) + " for " + rising[i]);
        }
    }

    /** Every choice there is does what it says beside it, and none of them's best at everything. */
    @GameTest(template = EMPTY)
    public static void everyBrakeChoiceCounts(GameTestHelper helper) {
        BrakeDesign plain = BrakeDesign.PLAIN;
        more(helper, "bigger stops harder", BrakeDesign::stops, plain.withSize(0), plain.withSize(2), plain.withSize(4));
        more(helper, "and holds more", BrakeDesign::holds, plain.withSize(0), plain.withSize(1), plain.withSize(2), plain.withSize(3), plain.withSize(4));
        more(helper, "and weighs more", BrakeDesign::mass, plain.withSize(0), plain.withSize(1), plain.withSize(2), plain.withSize(3), plain.withSize(4));
        more(helper, "so does a thicker one", BrakeDesign::holds, plain.withThick(0), plain.withThick(1), plain.withThick(2));
        more(helper, "air gets rid of heat", BrakeDesign::cools, plain.withVents(BrakeDesign.Vents.SOLID), plain, plain.withVents(BrakeDesign.Vents.CURVED));
        more(helper, "and so does copper", BrakeDesign::cools, plain, plain.withMetal(BrakeDesign.Metal.COPPER));
        more(helper, "what takes more heat to warp", BrakeDesign::limit, plain.withMetal(BrakeDesign.Metal.COPPER), plain, plain.withMetal(BrakeDesign.Metal.STEEL), plain.withMetal(BrakeDesign.Metal.CARBON));
        more(helper, "holes make it weaker", BrakeDesign::limit, plain.withFace(BrakeDesign.Face.BOTH), plain.withFace(BrakeDesign.Face.DRILLED), plain.withFace(BrakeDesign.Face.SLOTTED), plain);
        more(helper, "and better in the wet", BrakeDesign::wet, plain, plain.withFace(BrakeDesign.Face.DRILLED));
        more(helper, "pistons squeeze", BrakeDesign::stops, plain.withCaliper(BrakeDesign.Caliper.SINGLE), plain, plain.withCaliper(BrakeDesign.Caliper.FOUR), plain.withCaliper(BrakeDesign.Caliper.SIX),
                plain.withCaliper(BrakeDesign.Caliper.EIGHT));
        more(helper, "pads fade later", BrakeDesign::fadesFrom, plain, plain.withPads(BrakeDesign.Pads.LONG_LIFE), plain.withPads(BrakeDesign.Pads.SPORT), plain.withPads(BrakeDesign.Pads.RACE));
        more(helper, "and wear faster", BrakeDesign::wears, plain.withPads(BrakeDesign.Pads.LONG_LIFE), plain, plain.withPads(BrakeDesign.Pads.SPORT), plain.withPads(BrakeDesign.Pads.RACE));
        more(helper, "but mind the cold", design -> design.bite(20.0F), plain.withPads(BrakeDesign.Pads.RACE), plain.withPads(BrakeDesign.Pads.SPORT), plain);
        for (BrakeDesign.Preset preset : BrakeDesign.Preset.values()) {
            BrakeDesign design = preset.design;
            check(helper, design.stops() >= 0.7F && design.stops() <= 1.6F && design.mass() > 5.0F && design.mass() < 45.0F && !design.materials().isEmpty(), preset + ": " + design.stops() + ", " + design.mass() + " kg");
            float best = 0.0F;
            for (float heat = 20.0F; heat <= 1200.0F; heat += 5.0F) {
                best = Math.max(best, design.bite(heat));
                check(helper, design.bite(heat) >= 0.3F && design.bite(heat) <= 1.0F, "it's never nothing: " + design.bite(heat));
            }
            check(helper, best == 1.0F && design.bite(1200.0F) < 0.6F, preset + " has a best, and an end to it");
        }
        CustomPart part = part(plain);
        check(helper, part.isHandmade() && part.stat("brake") == plain.stops() && !part.isForTractors() && part.shape().equals(part(plain).shape()) && !part.shape().equals(part(plain.withSize(2)).shape()), "a part like any other");
        helper.succeed();
    }

    // ---- making them ----

    /** What somebody does who follows the line {@code out} too high, drills {@code late} too late, and lets go of the boring bar {@code deep} too deep. */
    private static byte[] make(BrakeDesign design, boolean whole, float out, float late, float deep) {
        BrakeWork work = new BrakeWork(design, whole);
        ByteArrayOutputStream trace = new ByteArrayOutputStream();
        boolean was = true;
        while (!work.isOver() && trace.size() < BrakeWork.LONGEST) {
            boolean down = false;
            float hand = 0.5F;
            if (work.isPaused()) {
                down = false;
            } else if (work.stage() == BrakeWork.Stage.TURN) {
                float at = work.across();
                hand = net.minecraft.util.Mth.clamp(work.tool() + (work.line(at) + out - work.rough(at) * 0.35F - work.tool()) / 0.32F, 0.0F, 1.0F);
                down = work.steps() > 8;
            } else if (work.stage() == BrakeWork.Stage.DRILL) {
                down = !was && work.round() + work.spin() >= work.struck() + late;
            } else {
                down = work.depth() + 0.01F < work.wanted() + deep;
            }
            int input = BrakeWork.input(down, hand);
            was = down;
            work.step(input);
            trace.write(input);
        }
        return trace.toByteArray();
    }

    /** The same moves come to the same thing on either side; a careful hand's worth more than a careless one; and just anything's worth next to nothing. */
    @GameTest(template = EMPTY)
    public static void brakesAreAsGoodAsTheHand(GameTestHelper helper) {
        RandomSource random = RandomSource.create(5L);
        for (int i = 0; i < 60; i++) {
            BrakeDesign design = any(random);
            byte[] careful = make(design, true, 0.0F, 0.0F, 0.0F);
            BrakeWork work = BrakeWork.of(design, true, careful);
            check(helper, work.score() >= 90 && work.stage() == BrakeWork.Stage.OVER && work.verdict().equals("good") && careful.length < 1000, design + " with care: " + work.score() + " in " + careful.length);
            check(helper, BrakeWork.of(design, true, careful).score() == work.score(), "the same again");
            int high = BrakeWork.of(design, true, make(design, true, 0.12F, 0.0F, 0.0F)).score();
            check(helper, high < work.score() - 10 && BrakeWork.of(design, true, make(design, true, 0.12F, 0.0F, 0.0F)).verdict().equals("high"), "too high: " + high);
            BrakeWork deep = BrakeWork.of(design, true, make(design, true, 0.0F, 0.0F, 0.15F));
            check(helper, deep.score() < work.score() - 8 && deep.verdict().equals("deep"), "too deep: " + deep.score() + ", " + deep.verdict());
            if (design.face().isCut()) {
                BrakeWork late = BrakeWork.of(design, true, make(design, true, 0.0F, 0.25F, 0.0F));
                check(helper, late.score() < work.score() - 8 && late.verdict().equals("late"), "too late: " + late.score() + ", " + late.verdict());
            }
            BrakeWork flat = BrakeWork.of(design, false, make(design, false, 0.0F, 0.0F, 0.0F));
            check(helper, flat.score() >= 90 && flat.stage() == BrakeWork.Stage.OVER, "only turning it: " + flat.score());
            byte[] nonsense = new byte[BrakeWork.LONGEST * 2];
            for (int at = 0; at < nonsense.length; at++) {
                nonsense[at] = (byte) random.nextInt(256);
            }
            check(helper, BrakeWork.of(design, true, nonsense).score() < 60 && BrakeWork.of(design, true, new byte[0]).score() <= 20, "just anything's no good: " + BrakeWork.of(design, true, nonsense).score());
        }
        helper.succeed();
    }

    private static List<ItemStack> carried(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    private static void pay(ServerPlayer player, BrakeDesign design, int count) {
        for (SizedIngredient material : design.materials()) {
            player.getInventory().add(material.getItems()[0].copyWithCount(material.count() * count));
        }
    }

    private static BrakeMenu bench(GameTestHelper helper, ServerPlayer player) {
        BlockPos at = new BlockPos(3, 2, 3);
        helper.setBlock(at.below(), Blocks.STONE);
        helper.setBlock(at, ModBlocks.BRAKE_BENCH.get());
        player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        BrakeMenu menu = BrakeMenu.create(6, player, helper.absolutePos(at));
        player.containerMenu = menu;
        return menu;
    }

    /** From a drawing to a pair of brakes with a name on them: paid for, given back if it's thought better of, and gone once it's been cut. */
    @GameTest(template = EMPTY)
    public static void makesBrakes(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            BrakeDesign design = BrakeDesign.Preset.BIG_RED.design;
            BrakeMenu menu = bench(helper, player);
            check(helper, menu.stillValid(player) && !menu.start(design, 1, true), "it's not made of nothing");
            pay(player, design, 2);
            check(helper, !menu.start(design, 3, true) && !menu.start(design, -1, true) && menu.canMake(design, 2), "one or two");
            menu.act(player, new BrakeMakingPayload(BrakeMakingPayload.START, design, 2, true, new byte[0]));
            check(helper, carried(player).isEmpty() && !menu.start(design, 1, true), "it's on the bench: " + carried(player));
            menu.act(player, new BrakeMakingPayload(BrakeMakingPayload.STOP, design, 2, true, new byte[0]));
            check(helper, menu.canMake(design, 2), "and back off it");
            menu.start(design, 2, true);
            menu.act(player, new BrakeMakingPayload(BrakeMakingPayload.USED, design, 2, true, new byte[0]));
            menu.act(player, new BrakeMakingPayload(BrakeMakingPayload.STOP, design, 2, true, new byte[0]));
            check(helper, carried(player).isEmpty() && menu.times() == 0, "what's been cut is gone");
            // All in a moment, it can't have been done well.
            byte[] trace = make(design, true, 0.0F, 0.0F, 0.0F);
            pay(player, design, 1);
            menu.start(design, 1, true);
            menu.done(trace);
            check(helper, menu.times() == 1 && menu.result() < 50, "done in no time: " + menu.result());
            player.getInventory().clearContent();
            pay(player, design, 2);
            check(helper, menu.start(design, 2, true), "a pair");
            menu.waited(trace.length);
            menu.done(trace);
            ItemStack made = carried(player).getFirst();
            check(helper, carried(player).size() == 1 && made.getCount() == 2 && design.equals(CustomPartItem.of(made).design()), "two alike, to the drawing: " + made);
            check(helper, CustomPartItem.craft(made).level() == Workmanship.GOOD && CustomPartItem.craft(made).maker().equals(player.getGameProfile().getName()), "with a name on: " + CustomPartItem.craft(made));
            check(helper, menu.result() >= 90 && menu.times() == 2 && AdvancementGameTests.earned(player, "stop_right_there"), "as good as an apprentice makes them: " + menu.result());
        });
        leave(helper, player);
        helper.succeed();
    }

    /** A warped disc in the hand is turned flat again: all the way if it's done well, half way if it isn't. */
    @GameTest(template = EMPTY)
    public static void warpedDiscsAreTurnedFlat(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            BrakeDesign design = BrakeDesign.PLAIN;
            BrakeMenu menu = bench(helper, player);
            player.getInventory().selected = 0;
            player.getInventory().setItem(0, CustomPartItem.stack(Fitted.tight(part(design))));
            check(helper, menu.warped() == null && !menu.canMake(design, BrakeMenu.TRUE_UP), "that one's flat");
            CustomPartItem.withWarp(player.getInventory().getSelected(), 6);
            check(helper, menu.warped() != null && menu.start(design, BrakeMenu.TRUE_UP, false), "this one isn't");
            byte[] bad = make(design, false, 0.2F, 0.0F, 0.0F);
            menu.waited(bad.length);
            menu.done(bad);
            check(helper, Warp.of(CustomPartItem.fitted(player.getInventory().getSelected(), 0)) == 3 && menu.result() < BrakeMenu.FLAT, "half of it's gone: " + menu.result());
            menu.start(design, BrakeMenu.TRUE_UP, false);
            byte[] good = make(design, false, 0.0F, 0.0F, 0.0F);
            menu.waited(good.length);
            menu.done(good);
            check(helper, Warp.of(CustomPartItem.fitted(player.getInventory().getSelected(), 0)) == 0 && menu.warped() == null, "and now all of it");
            check(helper, AdvancementGameTests.earned(player, "flat_as_a_pancake") && carried(player).size() == 1 && player.getInventory().getSelected().getCount() == 1, "with nothing else to it");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- on a car ----

    /** The two biggest discs don't go behind a small rim, whichever of them's there first. */
    @GameTest(template = EMPTY)
    public static void bigDiscsWantBigRims(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(TYPE);
        CustomPart small = CustomParts.get("rim_handmade").with(RimDesign.PLAIN.withSize(Size.SMALL));
        CustomPart big = CustomParts.get("rim_handmade").with(RimDesign.PLAIN.withSize(Size.BIG));
        Build bare = Examples.of(TYPE);
        for (int i = 0; i < 4; i++) {
            bare = bare.without(PartSlot.TIRES.get(i)).without(PartSlot.RIMS.get(i)).without(PartSlot.BRAKES.get(i));
        }
        PartSlot brake = PartSlot.BRAKES.getFirst();
        PartSlot rim = PartSlot.RIMS.getFirst();
        for (int size = 0; size <= BrakeDesign.BIGGEST; size++) {
            CustomPart disc = part(BrakeDesign.PLAIN.withSize(size));
            Component one = Assembly.refusal(frame, bare.with(brake, Fitted.tight(disc)), rim, Fitted.tight(small));
            Component other = com.reiko.cars.wheels.Mounting.refusal(bare.with(rim, Fitted.tight(small)), brake, disc);
            check(helper, (one != null) == size >= 3 && (other == null) == (one == null), "size " + size + ": " + one + ", " + other);
            check(helper, Assembly.refusal(frame, bare.with(brake, Fitted.tight(disc)), rim, Fitted.tight(big)) == null, "there's room in a big one");
            check(helper, Assembly.refusal(frame, bare.with(brake, Fitted.tight(disc)), rim, Fitted.tight(CustomParts.get("rim_steel"))) == null, "and in one off the shelf");
        }
        check(helper, CustomParts.ALL.stream().filter(each -> each.kind() == PartKind.BRAKE_BALANCE).allMatch(each -> frame.takes(PartSlot.BRAKE_BALANCE, each)), "it takes something to set them with");
        for (CarType type : CarType.values()) {
            if (type.isCustom()) {
                FrameKind kind = FrameKind.of(type);
                check(helper, kind.takes(PartSlot.BRAKES.getFirst(), part(BrakeDesign.PLAIN)) == (!kind.bike && !kind.farm && kind.toy == null && kind.takes(PartSlot.BRAKES.getFirst(), CustomParts.get("brake_disc"))), type + " takes them, or doesn't");
            }
        }
        helper.succeed();
    }

    /** Stopping makes them hot, hot ones fade, and left alone they cool; a big thick disc takes it better than a little thin one. */
    @GameTest(template = EMPTY)
    public static void stoppingMakesThemHot(GameTestHelper helper) {
        CustomCar car = CustomCarGameTests.car(helper, TYPE);
        BrakeDesign thin = BrakeDesign.PLAIN.withSize(0).withThick(0);
        BrakeDesign thick = BrakeDesign.PLAIN.withSize(3).withThick(2).withVents(BrakeDesign.Vents.CURVED).withPads(BrakeDesign.Pads.SPORT);
        float[] first = new float[2];
        double[] left = new double[2];
        for (int round = 0; round < 2; round++) {
            BrakeDesign design = round == 0 ? thin : thick;
            car.setBuild(braked(Examples.of(TYPE), design, design));
            car.brakes().setHeat(20.0F, 20.0F, 20.0F, 20.0F);
            check(helper, near(car.stats().stopping.bites(new float[] {150.0F, 150.0F, 150.0F, 150.0F}, false), 1.0), "warm, they're at their best");
            for (int stop = 0; stop < 9; stop++) {
                for (double pace = 0.9; pace > 0.1; pace -= 0.04) {
                    car.brakes().worked(pace, pace - 0.04, false);
                    car.brakes().clientTick(true);
                }
                if (stop == 0) {
                    first[round] = car.brakes().heat(0);
                    check(helper, car.brakes().heat(0) > car.brakes().heat(2) + 5.0F && car.brakes().heat(0) == car.brakes().heat(1), "the front ones do the most: " + car.brakes().heat(0) + ", " + car.brakes().heat(2));
                }
            }
            left[round] = car.brakes().bites(true, 0.8, 1.0) / car.stats().stopping.balance(car.stats().stopping.front(heats(car), false), 1.0);
            float hot = car.brakes().hottest();
            for (int tick = 0; tick < 1200; tick++) {
                car.brakes().clientTick(true);
            }
            check(helper, hot > 200.0F && car.brakes().hottest() < hot * 0.5F, "a minute later it's cooler: " + hot + " to " + car.brakes().hottest());
        }
        check(helper, first[0] > 60.0F && first[0] > first[1] * 1.5F, "a stop heats a thin one more: " + first[0] + " against " + first[1]);
        check(helper, left[0] < 0.75 && left[1] > 0.95, "after nine it's fading, and the other's just got going: " + left[0] + ", " + left[1]);
        // Going along, they're cooled by the wind; and in the water, at once.
        Disc disc = car.stats().stopping.discs.getFirst();
        check(helper, 500.0F - disc.cooled(500.0F, 1.0, false) > 2.0F * (500.0F - disc.cooled(500.0F, 0.0, false)) * 0.8F && disc.cooled(500.0F, 0.0, true) < 480.0F && disc.cooled(20.0F, 1.0, true) == 20.0F, "wind and water");
        check(helper, Disc.glow(400.0F) == 0.0F && Disc.glow(600.0F) > 0.2F && Disc.glow(900.0F) >= 1.0F && Disc.color(500.0F) != Disc.color(900.0F), "red, then orange");
        helper.succeed();
    }

    private static float[] heats(CustomCar car) {
        return new float[] {car.brakes().heat(0), car.brakes().heat(1), car.brakes().heat(2), car.brakes().heat(3)};
    }

    /** Too hot for too long and a disc warps, a step at a time; hot iron does in cold water, too; steel doesn't mind that; and what came ready made never does. */
    @GameTest(template = EMPTY)
    public static void hotDiscsWarp(GameTestHelper helper) {
        CustomCar car = CustomCarGameTests.car(helper, TYPE);
        Build iron = braked(Examples.of(TYPE), BrakeDesign.PLAIN, BrakeDesign.PLAIN);
        car.setBuild(iron);
        for (int tick = 0; tick < 30; tick++) {
            car.brakes().setHeat(900.0F, 300.0F, 300.0F, 300.0F);
            car.brakes().serverTick(0.0);
        }
        check(helper, car.build().equals(iron), "it's not done in a moment");
        for (int tick = 0; tick < 60; tick++) {
            car.brakes().setHeat(900.0F, 300.0F, 300.0F, 300.0F);
            car.brakes().serverTick(0.0);
        }
        int warp = Warp.of(car.build().get(PartSlot.BRAKES.getFirst()));
        check(helper, warp == 2 && Warp.of(car.build().get(PartSlot.BRAKES.get(1))) == 0, "one of them's out by now: " + warp);
        check(helper, car.brakes().shakes() > 0.05F && car.stats().stopping.bites(new float[] {100.0F, 100.0F, 100.0F, 100.0F}, false) < 1.0, "it shakes, and stops a bit worse");
        for (int tick = 0; tick < 500; tick++) {
            car.brakes().setHeat(900.0F, 20.0F, 20.0F, 20.0F);
            car.brakes().serverTick(0.0);
        }
        check(helper, Warp.of(car.build().get(PartSlot.BRAKES.getFirst())) == Warp.WORST, "and there's an end to it");
        BrakeDesign steel = BrakeDesign.PLAIN.withMetal(BrakeDesign.Metal.STEEL);
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                car.level().setBlockAndUpdate(car.blockPosition().offset(x, 0, z), Blocks.WATER.defaultBlockState());
            }
        }
        helper.runAfterDelay(3, () -> {
            check(helper, car.isInWater(), "it's in the water");
            for (Build build : List.of(iron, braked(Examples.of(TYPE), steel, steel), Examples.of(TYPE))) {
                car.brakes().setHeat(20.0F, 20.0F, 20.0F, 20.0F);
                car.brakes().serverTick(0.0);
                car.setBuild(build);
                car.brakes().setHeat(550.0F, 550.0F, 550.0F, 550.0F);
                car.brakes().serverTick(0.0);
                car.brakes().serverTick(0.0);
                check(helper, car.build().equals(build) == (build != iron), "iron cracks out of true, and nothing else does");
                if (build == iron) {
                    check(helper, Warp.of(car.build().get(PartSlot.BRAKES.getFirst())) == 1, "one step for one ducking");
                }
            }
            helper.succeed();
        });
    }

    /** The front has the weight on it, so it ought to do the most: a share that's right stops best, and too much at either end locks its wheels. */
    @GameTest(template = EMPTY)
    public static void theBalanceIsWorthSetting(GameTestHelper helper) {
        BrakeDesign plain = BrakeDesign.PLAIN;
        Build even = braked(Examples.of(TYPE), plain, plain);
        Stopping stopping = stopping(even);
        check(helper, stopping.own && near(stopping.front, 0.6) && stopping.weight > 0.3 && stopping.weight < 0.7, "three fifths at the front with four alike: " + stopping.front + ", " + stopping.weight);
        check(helper, stopping.wants(1.0) > stopping.wants(0.3) + 0.03, "on ice the back can do more");
        int right = stopping.stepsOff(1.0);
        double best = 0.0;
        int at = 99;
        for (int step = -18; step <= 18; step++) {
            Stopping set = stopping(with(even, "bias_pedals", step));
            double worth = set.balance(set.front, 1.0);
            if (worth > best) {
                best = worth;
                at = step;
            }
        }
        check(helper, Math.abs(at - right) <= 2 && best == Stopping.BEST, "it's best where it says it is: " + at + " and " + right + ", " + best);
        Build strong = braked(Examples.of(TYPE), plain.withCaliper(BrakeDesign.Caliper.FOUR), plain);
        int less = stopping(strong).stepsOff(1.0);
        check(helper, less < right - 1, "with better ones at the front there's less to set: " + less + " against " + right);
        Stopping good = stopping(with(strong, "bias_pedals", less));
        Stopping nose = stopping(with(strong, "bias_pedals", 18));
        Stopping tail = stopping(with(strong, "bias_pedals", -18));
        check(helper, good.stepsOff(1.0) == 0 && good.locks(good.front, 1.0) == 0, "set right, nothing locks");
        check(helper, nose.locks(nose.front, 1.0) == 1 && tail.locks(tail.front, 1.0) == -1 && nose.balance(nose.front, 1.0) < 1.0 && tail.balance(tail.front, 1.0) < 1.0, "and set wrong, one end does: right at " + right + ", " + nose.front + ", " + tail.front + ", strength " + good.strength);
        check(helper, with(even, "bias_valve", 30).get(PartSlot.BRAKE_BALANCE).setting() == 6 && with(even, "bias_pedals", -30).get(PartSlot.BRAKE_BALANCE).setting() == -18, "each goes only so far");
        Stopping anti = stopping(with(even, "bias_antilock", 4));
        check(helper, anti.antilock && anti.locks(0.95, 1.0) == 0 && anti.locks(0.1, 1.0) == 0, "anti-lock lets go in time");
        // Hot at the front, the back's left to do it.
        check(helper, stopping.front(new float[] {900.0F, 900.0F, 100.0F, 100.0F}, false) < stopping.front - 0.1, "it shifts as they fade");
        // A strong pair at the front and a weak one at the back is a lot at the front.
        check(helper, stopping(braked(Examples.of(TYPE), BrakeDesign.Preset.CERAMICS.design, plain.withCaliper(BrakeDesign.Caliper.SINGLE))).front > 0.68, "so do the brakes themselves");
        helper.succeed();
    }

    /** Set from the driver's seat: a knob any time, a valve only standing still; and by nobody else. */
    @GameTest(template = EMPTY)
    public static void theBalanceIsSetFromTheSeat(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = CustomCarGameTests.car(helper, TYPE);
            Build build = braked(Examples.of(TYPE), BrakeDesign.PLAIN, BrakeDesign.PLAIN);
            car.setBuild(build);
            car.brakes().set(player, 3);
            check(helper, car.build().equals(build) && car.brakes().control() == null, "there's nothing to set it with");
            car.setBuild(with(build, "bias_valve", 0));
            check(helper, car.brakes().canSet(0.0) && !car.brakes().canSet(0.5) && !car.brakes().isKnob(), "a valve wants it to stand still");
            car.brakes().set(player, 3);
            check(helper, car.brakes().control().setting() == 3 && near(car.stats().stopping.front, 0.63), "three to the front");
            car.setBuild(with(build, "bias_knob", 0));
            check(helper, car.brakes().canSet(0.5) && car.brakes().isKnob(), "a knob doesn't");
            int right = car.stats().stopping.stepsOff(1.0);
            car.brakes().set(player, right > 0 ? -9 : 9);
            check(helper, !AdvancementGameTests.earned(player, "fair_share"), "that's not it");
            car.brakes().set(player, right);
            check(helper, AdvancementGameTests.earned(player, "fair_share") == (Math.abs(right) <= 11), "that is: " + right);
            car.brakes().set(player, 99);
            check(helper, car.brakes().control().setting() == 10, "and no further than it goes: " + car.brakes().control().setting());
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Driven down the yard and stopped: good brakes set right stop sooner than the same ones all at the front, which don't let it steer; and both come out of it warm. */
    @GameTest(template = YARD, timeoutTicks = 300)
    public static void stopsSoonerSetRight(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 34; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
        BrakeDesign plain = BrakeDesign.PLAIN;
        Build even = braked(Examples.of(TYPE), plain, plain);
        int right = stopping(even).stepsOff(1.0);
        double[] took = new double[3];
        float[] turned = new float[3];
        float[] heat = new float[3];
        int[] locked = new int[3];
        for (int round = 0; round < 3; round++) {
            int which = round;
            CustomCar[] car = new CustomCar[1];
            double[] from = new double[1];
            int start = 1 + round * 80;
            helper.runAfterDelay(start, () -> car[0] = WildGameTests.driven(helper, driver, TYPE, which == 0 ? with(even, "bias_pedals", right) : which == 1 ? with(even, "bias_pedals", 18) : with(even, "bias_pedals", -18), 5.0, 1.0, 3.0));
            double line = helper.absoluteVec(new Vec3(5.0, 1.0, 13.0)).z;
            for (int i = 1; i <= 70; i++) {
                helper.runAfterDelay(start + i, () -> {
                    if (from[0] == 0.0 && car[0].getZ() < line) {
                        car[0].setInput(true, false, false, false, false);
                        return;
                    }
                    if (from[0] == 0.0) {
                        from[0] = car[0].getZ();
                    }
                    boolean rolling = car[0].pace() > 0.05;
                    if (rolling) {
                        took[which] = car[0].getZ() - from[0];
                        heat[which] = Math.max(heat[which], car[0].brakes().heat(0));
                        locked[which] = car[0].brakes().locked() != 0 ? car[0].brakes().locked() : locked[which];
                        turned[which] = Math.abs(net.minecraft.util.Mth.wrapDegrees(car[0].getYRot()));
                    }
                    car[0].setInput(false, rolling, false, true, false);
                });
            }
            helper.runAfterDelay(start + 72, () -> {
                driver.stopRiding();
                car[0].discard();
            });
        }
        helper.runAfterDelay(250, () -> {
            run(helper, done, () -> {
                check(helper, took[0] > 0.5 && took[0] < took[1] && took[0] < took[2], "it stops in " + took[0] + " blocks set right, in " + took[1] + " with the front doing it all and in " + took[2] + " with too much at the back");
                check(helper, heat[0] > 25.0F && heat[1] > heat[2], "and they're warm: " + heat[0] + ", " + heat[1] + ", " + heat[2]);
                check(helper, locked[0] == 0 && locked[1] >= 0 && locked[2] <= 0, "only what's set wrong locks: " + locked[0] + ", " + locked[1] + ", " + locked[2]);
            });
            done.run();
            helper.succeed();
        });
    }

    /** With the pedal down long enough, whichever end's asked too much of locks, and says so; let go, it rolls again; and it can all be turned off. */
    @GameTest(template = EMPTY)
    public static void wheelsLockAndLetGo(GameTestHelper helper) {
        CustomCar car = CustomCarGameTests.car(helper, TYPE);
        Build even = braked(Examples.of(TYPE), BrakeDesign.PLAIN.withCaliper(BrakeDesign.Caliper.FOUR), BrakeDesign.PLAIN);
        int right = stopping(even).stepsOff(1.0);
        for (int way = -1; way <= 1; way++) {
            car.setBuild(with(even, "bias_pedals", way == 0 ? right : way * 18));
            car.brakes().setHeat(150.0F, 150.0F, 150.0F, 150.0F);
            for (int tick = 0; tick < 5; tick++) {
                car.brakes().bites(true, 0.8, 1.0);
            }
            check(helper, car.brakes().locked() == 0 && car.brakes().steers() == 1.0, "a dab's all right");
            for (int tick = 0; tick < 20; tick++) {
                car.brakes().bites(true, 0.8, 1.0);
            }
            check(helper, car.brakes().locked() == way && (car.brakes().steers() < 0.5) == (way == 1), "held down, " + way + ": " + car.brakes().locked() + ", right at " + right);
            car.brakes().bites(false, 0.8, 1.0);
            check(helper, car.brakes().locked() == 0, "and let go of");
        }
        check(helper, CarsConfig.get(CarsConfig.BRAKE_HEAT) && CarsConfig.get(CarsConfig.BRAKE_LOCKING), "and it's all a setting");
        helper.succeed();
    }

    /** What the driver's own computer says about them is what everybody's told, to within a few degrees. */
    @GameTest(template = EMPTY)
    public static void everybodySeesThemGlow(GameTestHelper helper) {
        CustomCar car = CustomCarGameTests.car(helper, TYPE);
        car.setBuild(braked(Examples.of(TYPE), BrakeDesign.PLAIN, BrakeDesign.PLAIN));
        car.brakes().setHeat(20.0F, 333.0F, 777.0F, 1250.0F);
        int packed = car.brakes().pack();
        CustomCar other = CustomCarGameTests.car(helper, TYPE);
        other.setBuild(car.build());
        other.brakes().heard(packed);
        check(helper, car.brakeHeat() == packed && car.brakes().glow(0) == 0.0F && car.brakes().glow(2) > car.brakes().glow(1) && car.brakes().glow(3) > 0.9F, "it's told as it is");
        car.setBuild(Examples.of(TYPE).with(PartSlot.BRAKES.get(3), Fitted.tight(CustomParts.get("brake_drum"))));
        check(helper, car.brakes().glow(3) == 0.0F, "but nobody sees into a drum");
        helper.succeed();
    }

    /** The three finished cars are whole, stop hard, and are set right. */
    @GameTest(template = EMPTY)
    public static void theBrakedCarsAreAllThere(GameTestHelper helper) {
        check(helper, Examples.braked().size() == 3, "three of them");
        for (Examples.Wild each : Examples.braked()) {
            FrameKind frame = FrameKind.of(each.type());
            BuildStats stats = new BuildStats(frame, each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            check(helper, stats.stopping.own && Math.abs(stats.stopping.stepsOff(1.0)) <= 1 && stats.stopping.locks(stats.stopping.front, 1.0) == 0, each.id() + " is set right: " + stats.stopping.stepsOff(1.0));
            Build put = Build.EMPTY;
            for (PartSlot slot : each.build().slots()) {
                Component no = Assembly.refusal(frame, put, slot, each.build().get(slot));
                check(helper, no == null, each.id() + " takes its " + slot.id() + ": " + (no == null ? "" : no.getString()));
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
    public static void brakesHaveWordsAndRecipes(GameTestHelper helper) throws java.io.IOException {
        JsonObject words;
        try (var in = new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)) {
            words = JsonParser.parseReader(in).getAsJsonObject();
        }
        List<String> keys = new ArrayList<>(List.of("container.reikocars.brake_bench", "key.reikocars.brakes", "block.reikocars.brake_bench"));
        RandomSource random = RandomSource.create(2L);
        for (int i = 0; i < 60; i++) {
            CustomPart part = part(any(random));
            words(part.displayName(), keys);
            PartText.stats(part, Grade.STOCK).forEach(line -> words(line, keys));
        }
        for (CustomPart part : CustomParts.ALL) {
            if (part.kind() == PartKind.BRAKE_BALANCE) {
                words(part.displayName(), keys);
                PartText.stats(part, Grade.STOCK).forEach(line -> words(line, keys));
            }
        }
        for (BrakeDesign.Preset preset : BrakeDesign.Preset.values()) {
            words(preset.displayName(), keys);
        }
        for (String row : List.of("metal", "size", "thick", "vents", "face", "hat", "caliper", "pads", "backing", "letters")) {
            keys.add("gui.reikocars.brakes.row." + row);
            keys.add("gui.reikocars.brakes.row." + row + ".hint");
        }
        for (BrakeDesign.Metal each : BrakeDesign.Metal.values()) {
            keys.add("brakes.reikocars.metal." + each.name().toLowerCase(java.util.Locale.ROOT) + ".hint");
        }
        for (String verdict : List.of("good", "high", "low", "early", "late", "deep", "shallow", "unfinished")) {
            keys.add("gui.reikocars.brakes.verdict." + verdict);
        }
        words(PartSlot.BRAKE_BALANCE.displayName(), keys);
        for (String key : keys) {
            check(helper, words.has(key), "words for " + key);
        }
        var recipes = helper.getLevel().getRecipeManager();
        var recipe = recipes.byKey(ReikoCars.id("brake_bench"));
        check(helper, recipe.isPresent() && !recipe.get().value().getResultItem(helper.getLevel().registryAccess()).isEmpty(), "there's a recipe for the bench");
        check(helper, ModBlocks.BRAKE_BENCH.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), "and it's dug up with a pickaxe");
        helper.succeed();
    }
}
