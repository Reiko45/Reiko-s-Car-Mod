package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.near;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarType;
import com.reiko.cars.car.FuelType;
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
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.Metalwork.Form;
import com.reiko.cars.custom.Metalwork.Half;
import com.reiko.cars.custom.Metalwork.Seam;
import com.reiko.cars.custom.PartPicker.Spot;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.custom.Wrecks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.welding.Seams;
import com.reiko.cars.welding.Torch;
import com.reiko.cars.welding.Welding;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/** Cutting custom cars up and welding them together again: what shape they come to, what each half keeps, and doing it by hand. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class WeldingGameTests {
    private static final String EMPTY = "empty";
    private static final String YARD = "yard";
    private static final List<Integer> ALL = List.of(0, 1, 2, 3, 4, 5, 6, 7);

    private WeldingGameTests() {
    }

    private static List<CarType> frames() {
        return Arrays.stream(CarType.values()).filter(type -> type.isCustom() && !type.isLittle() && FrameKind.of(type).comesApart()).toList();
    }

    private static Metalwork shape(int chop, int stretch, Half half, @Nullable CarType rear) {
        return new Metalwork(new Form(chop, chop, stretch, half, rear), 0L, 0L);
    }

    static CustomCar car(GameTestHelper helper, CarType type, Build build, double x, double z) {
        CustomCar car = (CustomCar) CarGameTests.vehicle(helper, type, x, z);
        car.setBuild(build);
        return car;
    }

    /** {@code metalwork} with all of {@code seam} that {@code build} has on it made {@code state}. */
    static Build all(CarType type, Build build, Seam seam, int state) {
        FrameKind frame = FrameKind.of(type).shaped(build.work());
        return build.withWork(build.work().with(seam, Seams.indexes(frame, build, seam), state));
    }

    /** Everything goes on every car, however it's been cut about, and has a shape there that's all in one place. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void everyPartFitsCarsThatHaveBeenCut(GameTestHelper helper) {
        List<CarType> frames = frames();
        List<String> wrong = new ArrayList<>();
        for (int i = 0; i < frames.size(); i++) {
            CarType type = frames.get(i);
            CarType other = frames.get((i + 5) % frames.size());
            int low = FrameKind.of(type).mostChop();
            check(helper, low >= 2 && low <= 8, type.id() + "'s roof comes down " + low);
            for (Metalwork work : List.of(shape(low, 0, Half.WHOLE, null), shape(0, Metalwork.LONGEST, Half.WHOLE, null), shape(0, 0, Half.WHOLE, other),
                    shape(2, 8, Half.WHOLE, other))) {
                FrameKind frame = FrameKind.of(type).shaped(work);
                Build whole = Examples.of(type).with(PartSlot.ENGINE, Fitted.tight(CustomParts.get("engine_i4"))).with(PartSlot.EXHAUST, Fitted.tight(CustomParts.get("exhaust_stock")))
                        .withWork(work);
                Layout layout = Layout.of(frame, whole);
                for (CustomPart part : CustomParts.ALL) {
                    for (PartSlot slot : PartSlot.of(part.kind())) {
                        if (slot.isInside() || !frame.takes(slot, part) || part.stat("fifth") > 0.0F || Assembly.refusal(frame, Build.EMPTY.withWork(work), slot, part) != null) {
                            continue;
                        }
                        List<Layout.Piece> pieces = layout.pieces(slot, part);
                        if (pieces.isEmpty()) {
                            wrong.add(type.id() + work.form() + " " + slot.id() + " " + part.id());
                        }
                    }
                }
                Build car = Examples.of(type).withWork(work);
                for (PartSlot axle : PartSlot.EXTRA_AXLES) { // (there's no room for more than two under some of them any more)
                    car = frame.has(axle) ? car : car.without(axle);
                }
                BuildStats stats = new BuildStats(frame, car);
                check(helper, Double.isFinite(stats.score) && (stats.canRun() || FrameKind.of(type).single), type.id() + work.form() + " runs: " + stats.problems);
            }
        }
        check(helper, wrong.isEmpty(), wrong.size() + " without a shape: " + wrong.subList(0, Math.min(8, wrong.size())));
        helper.succeed();
    }

    /** What's been done to it is kept in a save, sent to players, drawn in a blueprint and carried by the item. */
    @GameTest(template = EMPTY)
    public static void metalworkIsKept(GameTestHelper helper) {
        Metalwork work = new Metalwork(new Form(3, 2, 12, Half.WHOLE, CarType.PICKUP_FRAME), 0L, 0L).with(Seam.ROOF, List.of(0, 1), Metalwork.GOOD)
                .with(Seam.MIDDLE, ALL, Metalwork.FAIR).smoothed(Seam.MIDDLE, 7);
        for (Metalwork each : List.of(work, Metalwork.NONE, shape(0, 0, Half.REAR, null))) {
            var saved = Metalwork.CODEC.encodeStart(NbtOps.INSTANCE, each).getOrThrow();
            check(helper, Metalwork.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow().equals(each), "saved: " + saved);
            ByteBuf buffer = Unpooled.buffer();
            Metalwork.STREAM_CODEC.encode(buffer, each);
            check(helper, Metalwork.STREAM_CODEC.decode(buffer).equals(each) && !buffer.isReadable(), "sent: " + each);
        }
        Build build = Examples.of(CarType.MIDSIZE_FRAME).withWork(work);
        CustomCar car = car(helper, CarType.MIDSIZE_FRAME, build, 4.0, 5.0);
        CompoundTag tag = car.saveWithoutId(new CompoundTag());
        CustomCar again = car(helper, CarType.MIDSIZE_FRAME, Build.EMPTY, 4.0, 5.0);
        again.load(tag);
        check(helper, again.build().equals(build) && again.frame().rearType == CarType.PICKUP_FRAME && again.frame().stretch() == 12, "loaded: " + again.build().work());
        check(helper, again.length() == again.frame().length() && again.length() != CarType.MIDSIZE_FRAME.length, "and as long as that makes it: " + again.length());
        Blueprint blueprint = Blueprint.of(car, "");
        check(helper, blueprint.build().work().form().equals(work.form()) && blueprint.build().work().strength(Seam.MIDDLE) == 1.0, "a blueprint has the shape and good welds: "
                + blueprint.build().work());
        car.discard();
        again.discard();
        helper.succeed();
    }

    /** A lower roof slips through the air, a longer car weighs more and turns wider, and one that isn't welded up doesn't run. */
    @GameTest(template = EMPTY)
    public static void shapesDriveDifferently(GameTestHelper helper) {
        CarType type = CarType.MIDSIZE_FRAME;
        Build plain = Examples.of(type);
        FrameKind kind = FrameKind.of(type);
        Metalwork low = shape(4, 0, Half.WHOLE, null);
        Metalwork far = shape(0, 24, Half.WHOLE, null);
        BuildStats stock = new BuildStats(kind, plain);
        BuildStats lowered = new BuildStats(kind.shaped(low), plain.withWork(low));
        BuildStats longer = new BuildStats(kind.shaped(far), plain.withWork(far));
        check(helper, lowered.topSpeed > stock.topSpeed, "chopped is faster: " + lowered.topSpeed + " after " + stock.topSpeed);
        check(helper, longer.mass > stock.mass && kind.shaped(far).turnRate < kind.turnRate, "longer is heavier and turns wider: " + longer.mass);
        check(helper, kind.shaped(far).seats.size() > kind.seats.size(), "and has room for more: " + kind.shaped(far).seats.size() + " after " + kind.seats.size());
        for (Seam seam : Seam.values()) {
            if (seam == Seam.JOINTS) {
                check(helper, Seams.indexes(kind, plain, seam).isEmpty(), "a ready-made frame has no joints to weld"); // (FrameDesignGameTests has those)
                continue;
            }
            Build open = all(type, plain, seam, Metalwork.CUT);
            check(helper, !new BuildStats(kind, open).canRun(), seam + " cut open doesn't run");
            check(helper, new BuildStats(kind, all(type, plain, seam, Metalwork.POOR)).canRun(), seam + " welded up does");
            check(helper, Seams.isThrough(kind, open, seam) && !Seams.isThrough(kind, plain, seam), seam + " is through");
        }
        // What it's worth: good welds add to it, poor ones take off, and half a car's worth less than half.
        double whole = worth(type, plain, 0);
        double perfect = worth(type, all(type, plain, Seam.MIDDLE, Metalwork.PERFECT).withWork(all(type, plain, Seam.MIDDLE, Metalwork.PERFECT).work().finished()), 0);
        double poor = worth(type, all(type, plain, Seam.MIDDLE, Metalwork.POOR), 0);
        double front = worth(type, Welding.half(type, plain, Half.FRONT), 0);
        double rear = worth(type, Welding.half(type, plain, Half.REAR), 0);
        check(helper, perfect > whole && poor < whole, "worth " + poor + ", " + whole + ", " + perfect);
        check(helper, front > 0.0 && rear > 0.0 && front + rear < whole, "halves are worth " + front + " and " + rear + " of " + whole);
        helper.succeed();
    }

    /** Pulled apart, every part goes with one half or the other, and joined again it's the same car. */
    @GameTest(template = YARD)
    public static void halvesKeepTheirParts(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            for (CarType type : frames()) {
                Build build = Examples.of(type).without(PartSlot.ROOF_EXTRA);
                if (build.part(PartSlot.FUEL_TANK).isPack()) {
                    build = build.with(PartSlot.FUEL_TANK, Fitted.tight(CustomParts.get("tank_standard")));
                }
                for (PartSlot slot : PartSlot.values()) {
                    build = slot.isExtra() ? build.without(slot) : build; // (axles past the second come off first)
                }
                build = all(type, build, Seam.MIDDLE, Metalwork.CUT);
                CustomCar car = car(helper, type, build, 4.5, 12.0);
                car.setOwner(player);
                car.setFuel(car.tankCapacity() * 0.5);
                double fuel = car.fuel();
                aim(player, car, Seam.MIDDLE, 0, 2.4);
                check(helper, use(player, ModItems.ANGLE_GRINDER.get().getDefaultInstance()), type.id() + " comes apart: " + job(player));
                check(helper, car.frame().form.half() == Half.FRONT, type.id() + "'s front half stays");
                CustomCar rear = Welding.otherHalf(car);
                check(helper, rear != null && rear.owner() != null, type.id() + " has a rear half");
                var offcuts = Welding.offcuts(rear.frame(), rear.build());
                for (PartSlot slot : build.slots()) {
                    int on = (car.build().has(slot) ? 1 : 0) + (rear.build().has(slot) && !offcuts.contains(slot) ? 1 : 0);
                    check(helper, on == 1, type.id() + "'s " + slot.id() + " is on " + on + " of them");
                }
                check(helper, !car.stats().canRun() && !rear.stats().canRun() && car.seatCount() == 0, "half a " + type.id() + " doesn't run");
                boolean diesel = car.fuelType() == FuelType.DIESEL; // (a tank with no engine to go by counts as gasoline, which there's less in)
                if (!diesel) {
                    near(helper, car.fuel() + rear.fuel(), fuel, type.id() + "'s fuel");
                }
                check(helper, player.getInventory().isEmpty() || !player.getInventory().contains(stack -> stack.getItem() instanceof com.reiko.cars.custom.CustomPartItem),
                        "nothing comes off with it");

                player.getInventory().clearContent();
                // (A truck's sides start higher up; and a hot rod has none at all by its engine, so it's its door that's looked at.)
                Vec3 at = car.position().add(0.0, type.isHeavyFrame() ? 1.1 : 0.5, 0.0).add(car.forward().scale(-0.4));
                stand(player, at.add(3.0, 0.4, 0.0), at);
                check(helper, use(player, ModItems.WELDER.get().getDefaultInstance()), type.id() + " goes together: " + job(player));
                check(helper, rear.isRemoved() && car.build().equals(build), type.id() + " is what it was: " + car.build().work() + " after " + build.work());
                if (!diesel) {
                    near(helper, car.fuel(), fuel, type.id() + "'s fuel again");
                }
                car.discard();
            }
            leave(helper, player);
            helper.succeed();
        });
    }

    /** Half of one car and half of another: one has the engine, the other the bed, and what there'd be two of is left over. */
    @GameTest(template = YARD)
    public static void twoCarsMakeOne(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer stranger = join(helper);
        run(helper, () -> leave(helper, player, stranger), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CustomCar front = car(helper, CarType.MIDSIZE_FRAME, Welding.half(CarType.MIDSIZE_FRAME, Examples.of(CarType.MIDSIZE_FRAME), Half.FRONT), 4.5, 14.0);
            CustomCar rear = car(helper, CarType.PICKUP_FRAME, Welding.half(CarType.PICKUP_FRAME, Examples.of(CarType.PICKUP_FRAME), Half.REAR), 4.5, 11.0);
            check(helper, Welding.otherHalf(front) == rear && Welding.otherHalf(rear) == front, "they'd go together");
            rear.setOwner(stranger);
            rear.setLocked(true);
            Vec3 at = front.position().add(0.0, 0.5, 0.0);
            stand(player, at.add(2.6, 0.4, 0.0), at);
            check(helper, !use(player, ModItems.WELDER.get().getDefaultInstance()) && !rear.isRemoved(), "not with somebody else's");
            rear.setLocked(false);
            rear.setOwner(player);
            check(helper, use(player, ModItems.WELDER.get().getDefaultInstance()) && rear.isRemoved(), "joined: " + job(player));
            check(helper, front.frame().rearType == CarType.PICKUP_FRAME && front.frame().form.half() == Half.WHOLE, "a midsize with a pickup's back");
            check(helper, front.build().has(PartSlot.ENGINE) && front.build().has(PartSlot.REAR_SUSPENSION), "with an engine and something to stand on");
            check(helper, Seams.isThrough(front, Seam.MIDDLE) && !front.stats().canRun(), "it isn't welded yet");
            front.setBuild(all(CarType.MIDSIZE_FRAME, front.build(), Seam.MIDDLE, Metalwork.GOOD));
            check(helper, front.stats().problems.stream().noneMatch(problem -> problem.reason() == BuildStats.Reason.FRAME_CUT), "and now it is: " + front.stats().problems);
            check(helper, front.getDisplayName().getString().length() > 0 && Welding.lines(front.carType(), front.build()).size() == 2, "it says so");
            check(helper, front.frame().has(PartSlot.WINCH) || !front.frame().has(PartSlot.PLOW), "with places for a truck's things as they come");

            // Two fronts don't make a car.
            CustomCar other = car(helper, CarType.VAN_FRAME, Welding.half(CarType.VAN_FRAME, Examples.of(CarType.VAN_FRAME), Half.FRONT), 4.5, 20.0);
            CustomCar same = car(helper, CarType.SPORT_FRAME, Welding.half(CarType.SPORT_FRAME, Examples.of(CarType.SPORT_FRAME), Half.FRONT), 4.5, 23.0);
            check(helper, Welding.otherHalf(other) == null && Welding.otherHalf(same) == null, "two fronts don't go together");
            leave(helper, player, stranger);
            helper.succeed();
        });
    }

    /** The whole job by hand: cut the pillars, let the roof down, weld it up and grind it flat; then the middle, and a longer car. */
    @GameTest(template = YARD)
    public static void choppedAndStretchedByHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer stranger = join(helper);
        run(helper, () -> leave(helper, player, stranger), () -> {
            player.setGameMode(GameType.SURVIVAL);
            Build before = Examples.of(CarType.MIDSIZE_FRAME).without(PartSlot.ROOF_EXTRA);
            CustomCar car = car(helper, CarType.MIDSIZE_FRAME, before, 4.5, 12.0);
            car.setOwner(player);
            ItemStack grinder = ModItems.ANGLE_GRINDER.get().getDefaultInstance();
            ItemStack welder = ModItems.WELDER.get().getDefaultInstance();

            // Nobody else's car, once it's locked.
            car.setLocked(true);
            aim(stranger, car, Seam.ROOF, 0, 1.6);
            stranger.setItemInHand(InteractionHand.MAIN_HAND, grinder.copy());
            Torch.Job job = Torch.job(stranger, grinder);
            check(helper, job != null && job.no() != null, "a stranger can't");
            car.setLocked(false);

            // Pillar by pillar.
            List<Integer> posts = Seams.indexes(car.frame(), car.build(), Seam.ROOF);
            check(helper, posts.size() >= 6, "posts: " + posts);
            aim(player, car, Seam.ROOF, 0, 1.6);
            check(helper, hold(player, grinder, 5, () -> false) && car.build().work().cell(Seam.ROOF, 0) == Metalwork.SOUND, "it takes longer than that");
            for (int post : posts) {
                aim(player, car, Seam.ROOF, post, 1.6);
                check(helper, hold(player, grinder, 40, () -> car.build().work().cell(Seam.ROOF, post) == Metalwork.CUT), "cut " + post + ": " + car.build().work() + job(player));
            }
            check(helper, grinder.getDamageValue() == posts.size() && Seams.isThrough(car, Seam.ROOF), "all cut, and the disc's worn: " + grinder.getDamageValue());
            aim(player, car, Seam.ROOF, 0, 1.6);
            for (int i = 0; i < 3; i++) {
                check(helper, use(player, grinder), "down a bit: " + job(player));
                aim(player, car, Seam.ROOF, 0, 1.6);
            }
            check(helper, car.frame().form.chop() == 3 && car.frame().roof < FrameKind.of(CarType.MIDSIZE_FRAME).roof, "three down: " + car.frame().form);
            player.setShiftKeyDown(true);
            check(helper, use(player, grinder) && car.frame().form.chop() == 2, "and one up: " + car.frame().form);
            player.setShiftKeyDown(false);

            // Welding takes rods. (It's all in one tick here, so it never cools, and burns through now and then: see goodWeldsTakeCare.)
            aim(player, car, Seam.ROOF, 0, 1.6);
            check(helper, !use(player, welder), "no rods, no weld");
            player.getInventory().add(new ItemStack(ModItems.WELDING_ROD.get(), 64));
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.WELDING_MASK.get()));
            for (int post : posts) {
                aim(player, car, Seam.ROOF, post, 1.6);
                check(helper, weld(player, welder, () -> car.build().work().cell(Seam.ROOF, post) >= Metalwork.POOR), "welded " + post + ": " + car.build().work());
            }
            check(helper, player.getInventory().countItem(ModItems.WELDING_ROD.get()) <= 64 - posts.size(), "a rod each");
            check(helper, car.stats().canRun() && earned(player, "chop_shop"), "it runs again, and counts");
            check(helper, Welding.lines(car.carType(), car.build()).size() == 2, "it says what it is: " + Welding.lines(car.carType(), car.build()));
            aim(player, car, Seam.ROOF, 0, 1.6);
            check(helper, hold(player, grinder, 30, () -> car.build().work().isSmooth(Seam.ROOF, 0)), "ground flat");

            // Longer: the middle's cut, and body sections go in.
            ItemStack sections = new ItemStack(ModItems.BODY_SECTION.get(), 10);
            aim(player, car, Seam.MIDDLE, 1, 2.0);
            check(helper, !use(player, sections) && sections.getCount() == 10, "not into a car that isn't cut");
            for (int bit : Seams.indexes(car.frame(), car.build(), Seam.MIDDLE)) {
                aim(player, car, Seam.MIDDLE, bit, 1.6);
                check(helper, hold(player, grinder, 40, () -> car.build().work().cell(Seam.MIDDLE, bit) == Metalwork.CUT), "cut " + bit + ": " + car.build().work() + job(player));
            }
            for (int i = 1; i <= Metalwork.LONGEST / Metalwork.SECTION; i++) {
                aim(player, car, Seam.MIDDLE, 1, 2.0);
                check(helper, use(player, sections) && car.frame().stretch() == i * Metalwork.SECTION, "longer: " + car.frame().form + job(player));
            }
            check(helper, sections.getCount() == 1 && !use(player, sections), "that's the longest: " + sections.getCount());
            player.setShiftKeyDown(true);
            aim(player, car, Seam.MIDDLE, 1, 2.0);
            check(helper, use(player, grinder) && car.frame().stretch() == Metalwork.LONGEST - Metalwork.SECTION && player.getInventory().contains(new ItemStack(ModItems.BODY_SECTION.get())),
                    "and one comes out again: " + job(player));
            player.setShiftKeyDown(false);
            aim(player, car, Seam.MIDDLE, 1, 2.0);
            check(helper, use(player, sections) && car.frame().stretch() == Metalwork.LONGEST, "and back in");
            for (int bit : Seams.indexes(car.frame(), car.build(), Seam.MIDDLE)) {
                aim(player, car, Seam.MIDDLE, bit, 1.6);
                check(helper, weld(player, welder, () -> car.build().work().cell(Seam.MIDDLE, bit) >= Metalwork.POOR), "welded " + bit + ": " + car.build().work());
            }
            check(helper, car.stats().canRun() && earned(player, "stretch_goals"), "a long one: " + car.stats().problems);
            check(helper, Assembly.asItem(car, PartSlot.HOOD) != null && car.build().slots().equals(before.slots()), "with all it had");
            leave(helper, player, stranger);
            helper.succeed();
        });
    }

    /** Whoever watches the heat, and wears a mask, makes a perfect weld; whoever just holds the key burns a hole. */
    @GameTest(template = YARD, timeoutTicks = 400)
    public static void goodWeldsTakeCare(GameTestHelper helper) {
        ServerPlayer welder = join(helper);
        ServerPlayer blinded = join(helper);
        ServerPlayer hasty = join(helper);
        Runnable done = () -> leave(helper, welder, blinded, hasty);
        List<CustomCar> cars = new ArrayList<>();
        List<ServerPlayer> players = List.of(welder, blinded, hasty);
        ItemStack tool = ModItems.WELDER.get().getDefaultInstance();
        int[] rushed = new int[1];
        run(helper, done, () -> {
            for (ServerPlayer player : players) {
                Build build = all(CarType.MICRO_FRAME, Examples.of(CarType.MICRO_FRAME), Seam.ROOF, Metalwork.PERFECT);
                CustomCar car = car(helper, CarType.MICRO_FRAME, build.withWork(build.work().with(Seam.ROOF, 0, Metalwork.CUT)), 4.5, 5.0 + 6.0 * cars.size());
                cars.add(car);
                player.setGameMode(GameType.SURVIVAL);
                player.setItemInHand(InteractionHand.MAIN_HAND, tool.copy());
                player.getInventory().add(new ItemStack(ModItems.WELDING_ROD.get(), 30));
                if (player != blinded) {
                    player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.WELDING_MASK.get()));
                }
                aim(player, car, Seam.ROOF, 0, 1.6);
            }
        });
        helper.onEachTick(() -> run(helper, done, () -> {
            for (int i = 0; i < 3 && helper.getTick() < 100; i++) {
                ServerPlayer player = players.get(i);
                aim(player, cars.get(i), Seam.ROOF, 0, 1.6); // (it settles on its springs)
                Torch torch = Torch.of(player);
                float heat = torch == null ? 0.0F : torch.heat(player.level().getGameTime());
                boolean hold = player == hasty || cars.get(i).build().work().cell(Seam.ROOF, 0) == Metalwork.CUT && heat < Torch.BEST + 0.03F;
                ItemStack held = player.getMainHandItem();
                if (hold && !player.isUsingItem()) {
                    held.use(player.level(), player, InteractionHand.MAIN_HAND);
                } else if (!hold && player.isUsingItem()) {
                    player.releaseUsingItem();
                }
                if (player.isUsingItem()) {
                    held.getItem().onUseTick(player.level(), player, held, 1000);
                }
            }
            Build last = cars.get(2).build();
            if (last.work().cell(Seam.ROOF, 0) != Metalwork.CUT) { // on to the next, without letting it cool
                rushed[0]++;
                cars.get(2).setBuild(last.withWork(last.work().with(Seam.ROOF, 0, Metalwork.CUT)));
            }
        }));
        helper.runAtTickTime(105, () -> run(helper, done, () -> {
            check(helper, cars.get(0).build().work().cell(Seam.ROOF, 0) == Metalwork.PERFECT && welder.getInventory().countItem(ModItems.WELDING_ROD.get()) == 29,
                    "a perfect one: " + cars.get(0).build().work());
            check(helper, earned(welder, "stack_of_dimes") && !earned(blinded, "stack_of_dimes"), "which is something to be proud of");
            int blind = cars.get(1).build().work().cell(Seam.ROOF, 0);
            check(helper, blind == Metalwork.GOOD, "without a mask, the same work's a grade worse: " + blind);
            int used = 30 - hasty.getInventory().countItem(ModItems.WELDING_ROD.get());
            check(helper, rushed[0] > 1 && used > rushed[0], "and a hasty one burns through: " + used + " rods for " + rushed[0]);
            done.run();
            helper.succeed();
        }));
    }

    /** Bad welds let go in a crash, good ones don't. */
    @GameTest(template = YARD)
    public static void badWeldsBreak(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            Build build = Examples.of(CarType.MIDSIZE_FRAME);
            CustomCar car = car(helper, CarType.MIDSIZE_FRAME, build, 4.5, 12.0);
            car.setOwner(player);
            check(helper, !Welding.breaks(car, 1.0, 0.0), "not one that's never been cut");
            car.setBuild(all(CarType.MIDSIZE_FRAME, build, Seam.MIDDLE, Metalwork.PERFECT));
            check(helper, !Welding.breaks(car, 1.0, 0.0), "nor one that's welded well");
            car.setBuild(all(CarType.MIDSIZE_FRAME, build, Seam.MIDDLE, Metalwork.POOR));
            check(helper, Welding.breaks(car, 1.0, 0.1) && !Welding.breaks(car, 0.3, 0.0) && !Welding.breaks(car, 1.0, 0.9), "a bad one can, if it's hit hard");
            player.startRiding(car, true);
            Welding.snap(car);
            check(helper, !player.isPassenger() && car.frame().isHalf() && Welding.otherHalf(car) != null, "in two, with the driver out of it");
            check(helper, earned(player, "parting_ways"), "which is something to tell");
            leave(helper, player);
            helper.succeed();
        });
    }

    /** Some of the wrecks in junkyards are only half a car, with what goes with that half. */
    @GameTest(template = EMPTY)
    public static void someWrecksAreHalves(GameTestHelper helper) {
        RandomSource random = RandomSource.create(4L);
        int halves = 0;
        for (int i = 0; i < 400; i++) {
            Wrecks.Wreck wreck = Wrecks.random(Wrecks.Kind.JUNKYARD, random);
            Metalwork work = wreck.build().work();
            if (work.form().half() == Half.WHOLE) {
                check(helper, work.isNone(), "the rest have never been cut");
                continue;
            }
            halves++;
            FrameKind frame = FrameKind.of(wreck.type()).shaped(work);
            check(helper, !new BuildStats(frame, wreck.build()).canRun() && worth(wreck.type(), wreck.build(), wreck.frameRust()) > 0.0, "half a " + wreck.type().id());
            if (work.form().half() == Half.REAR) {
                check(helper, !wreck.build().has(PartSlot.HOOD) && !wreck.build().has(PartSlot.WINDSHIELD), "a rear half has no hood");
            }
            check(helper, Wrecks.random(Wrecks.Kind.BARN, random).build().work().isNone(), "barns have whole ones");
        }
        check(helper, halves > 15 && halves < 100, halves + " halves in 400");
        helper.succeed();
    }

    /** Whatever opens on a car opens on one that's been cut about: a door's in one piece, and a canvas top reaches all the way back and folds up. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void cutCarsOpenUp(GameTestHelper helper) {
        List<Metalwork> shapes = List.of(shape(0, 4, Half.WHOLE, null), shape(9, 24, Half.WHOLE, null), shape(9, 0, Half.WHOLE, CarType.MIDSIZE_FRAME),
                shape(0, 36, Half.WHOLE, CarType.COMPACT_FRAME));
        for (CarType type : frames()) {
            for (Metalwork work : shapes) {
                FrameKind frame = FrameKind.of(type).shaped(work);
                for (String id : List.of("roof_folding", "roof_flip", "roof_sunroof")) {
                    Build build = Examples.of(type).without(PartSlot.ROOF_EXTRA).with(PartSlot.ROOF, Fitted.tight(CustomParts.get(id))).withWork(work);
                    Layout layout = Layout.of(FrameKind.of(type), build);
                    String name = id + " on " + type.id() + " " + work.form();
                    float from = Float.MAX_VALUE;
                    float to = -Float.MAX_VALUE;
                    List<float[]> runs = new ArrayList<>();
                    java.util.Set<Leaf> top = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
                    float[] at = new float[3];
                    for (Layout.Piece piece : layout.pieces) {
                        if (piece.slot != PartSlot.ROOF) {
                            continue;
                        }
                        for (int face = 0; face < piece.mesh.faces; face++) {
                            float[] run = {Float.MAX_VALUE, -Float.MAX_VALUE};
                            for (int i = 0; i < 4; i++) {
                                layout.corner(piece, face, i, at);
                                run[0] = Math.min(run[0], at[2]);
                                run[1] = Math.max(run[1], at[2]);
                            }
                            runs.add(run);
                            from = Math.min(from, run[0]);
                            to = Math.max(to, run[1]);
                            Leaf leaf = layout.leaf(piece, face);
                            if (piece.mesh.leaf(face) == 1) {
                                check(helper, leaf != null && leaf.what == Leaf.Opens.TOP, name + ": all of it opens");
                                top.add(leaf);
                                Matrix4f shut = leaf.pose(what -> 0.0F);
                                check(helper, shut != null && shut.equals(new Matrix4f(), 0.02F), name + " is shut when it's shut: " + shut);
                            }
                        }
                    }
                    check(helper, to - from > (frame.bulkhead - frame.cowl) * 0.3F, name + " is " + (to - from) + " long");
                    for (float z = from + 0.3F; z < to - 0.3F; z += 0.5F) {
                        float here = z;
                        check(helper, runs.stream().anyMatch(run -> run[0] <= here && run[1] >= here), name + " has a hole at " + here + " of " + from + " to " + to);
                    }
                    check(helper, id.equals("roof_folding") == top.size() > 1, name + " has " + top.size() + " folds");
                    if (!id.equals("roof_sunroof")) {
                        MovingPartsGameTests.staysIn(helper, FrameKind.of(type), build, name);
                    }
                }
            }
        }
        helper.succeed();
    }

    /** Nobody's head goes through a closed roof, on a frame as it comes or with its roof lowered; under the open sky they sit up straight. */
    @GameTest(template = EMPTY)
    public static void headsStayUnderTheRoof(GameTestHelper helper) {
        for (CarType type : frames()) {
            FrameKind plain = FrameKind.of(type);
            for (int chop : new int[] {0, 3}) {
                FrameKind frame = chop == 0 ? plain : plain.shaped(shape(chop, 0, Half.WHOLE, null));
                for (float[] hips : frame.seats) {
                    double back = Math.toRadians(hips.length > 3 ? hips[3] : 0.0F);
                    double top = hips[1] + 12.7 * Math.cos(back) + 7.6; // their neck, and their head on it
                    check(helper, top <= frame.roof + 0.05, type.id() + " chopped " + chop + ": a head at " + top + " under a roof at " + frame.roof);
                    check(helper, hips[1] >= frame.floor, type.id() + " chopped " + chop + ": sitting at " + hips[1] + " on a floor at " + frame.floor);
                }
            }
            for (String roof : List.of("roof_hard", "roof_open")) {
                Build build = Examples.of(type).without(PartSlot.ROOF_EXTRA).with(PartSlot.ROOF, Fitted.tight(CustomParts.get(roof)));
                CustomCar car = (CustomCar) com.reiko.cars.registry.ModEntities.car(type).create(helper.getLevel());
                car.setBuild(build);
                boolean low = plain.seats.getFirst()[3] > 0.0F;
                check(helper, car.laidBack(0) > 0.0F == (low && roof.equals("roof_hard")), type.id() + " with " + roof + ": laid back " + car.laidBack(0));
                car.discard();
            }
        }
        helper.succeed();
    }

    private static double worth(CarType type, Build build, int rust) {
        return Worth.of(type, build, rust, false, CarCondition.NEW, 0.0F).total();
    }

    // ---- someone with a tool ----

    static void stand(ServerPlayer player, Vec3 eye, Vec3 at) {
        player.moveTo(eye.x, eye.y - player.getEyeHeight(), eye.z, 0.0F, 0.0F);
        player.lookAt(EntityAnchorArgument.Anchor.EYES, at);
    }

    /** Has {@code player} look at a bit of a seam from {@code away} blocks off, on its side of the car. */
    static void aim(ServerPlayer player, CustomCar car, Seam seam, int index, double away) {
        for (Seams.Cell cell : Seams.of(car.layout(), seam)) {
            if (cell.index() == index) {
                Seams.Bit bit = cell.bits().getFirst();
                Vec3 at = Spot.of(car).toWorld(bit.at(0.5F));
                Vec3 out = Spot.of(car).turned(bit.nx(), 0.0, 0.0).normalize();
                stand(player, at.add(out.scale(away)).add(0.0, index % 4 == 3 && seam == Seam.MIDDLE ? 1.2 : 0.3, 0.0), at);
                return;
            }
        }
        throw new IllegalStateException("there's no " + seam + " " + index);
    }

    static String job(ServerPlayer player) {
        Torch.Job job = Torch.job(player, player.getMainHandItem());
        return job == null ? " (nothing to do)" : " (" + job.does() + ", " + (job.no() == null ? "fine" : job.no().getString()) + ")";
    }

    /** One press of the use key; whether that did something at once. */
    static boolean use(ServerPlayer player, ItemStack tool) {
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        player.getCooldowns().removeCooldown(tool.getItem());
        return tool.use(player.level(), player, InteractionHand.MAIN_HAND).getResult().consumesAction() && !player.isUsingItem();
    }

    /** Holds the use key until {@code done}, or for {@code ticks}; whether it did get done, or was only meant to be held. */
    static boolean hold(ServerPlayer player, ItemStack tool, int ticks, BooleanSupplier done) {
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        player.stopUsingItem();
        tool.use(player.level(), player, InteractionHand.MAIN_HAND);
        if (!player.isUsingItem()) {
            return false;
        }
        for (int i = 0; i < ticks && !done.getAsBoolean(); i++) {
            tool.getItem().onUseTick(player.level(), player, tool, 1000 - i);
        }
        player.releaseUsingItem();
        return done.getAsBoolean() || ticks < 10;
    }

    /** Welds the way someone does who watches the heat: the key's let go whenever it gets too hot. */
    static boolean weld(ServerPlayer player, ItemStack tool, BooleanSupplier done) {
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        for (int i = 0; i < 200 && !done.getAsBoolean(); i++) {
            if (!player.isUsingItem()) {
                tool.use(player.level(), player, InteractionHand.MAIN_HAND);
            }
            tool.getItem().onUseTick(player.level(), player, tool, 1000);
        }
        player.releaseUsingItem();
        return done.getAsBoolean();
    }
}
