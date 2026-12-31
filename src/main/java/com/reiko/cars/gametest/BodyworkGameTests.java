package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.bikeparts.BarsDesign;
import com.reiko.cars.bikeparts.BikeBenchMenu;
import com.reiko.cars.bikeparts.BikePartDesign;
import com.reiko.cars.bikeparts.BikeWork;
import com.reiko.cars.bikeparts.Dial;
import com.reiko.cars.bikeparts.FairingDesign;
import com.reiko.cars.bikeparts.SaddleDesign;
import com.reiko.cars.bikeparts.SaddleWork;
import com.reiko.cars.bikeparts.ShapedDesign;
import com.reiko.cars.bikeparts.TailDesign;
import com.reiko.cars.bikeparts.TankDesign;
import com.reiko.cars.bikeparts.Vents;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameTemplate;
import com.reiko.cars.composite.Moldable;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.dev.SteadyHand;
import com.reiko.cars.interior.Fabric;
import com.reiko.cars.interior.Stitch;
import com.reiko.cars.interior.Upholstery;
import com.reiko.cars.interior.UpholsteryItem;
import com.reiko.cars.network.BikePartMakingPayload;
import com.reiko.cars.network.CustomCarActionPayload;
import com.reiko.cars.plating.Platable;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.tuning.Livery;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Fairings, tails and saddles somebody's shaped at the Motorcycle Bench: rolled, trimmed, bubbled and riveted, or carved, sewn and tacked. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class BodyworkGameTests {
    private static final String EMPTY = "empty";

    private BodyworkGameTests() {
    }

    private static List<ShapedDesign> ready() {
        List<ShapedDesign> all = new ArrayList<>();
        Arrays.stream(FairingDesign.Preset.values()).forEach(each -> all.add(each.design));
        Arrays.stream(TailDesign.Preset.values()).forEach(each -> all.add(each.design));
        Arrays.stream(SaddleDesign.Preset.values()).forEach(each -> all.add(each.design));
        return all;
    }

    private static PartSlot slot(BikePartDesign design) {
        return design instanceof FairingDesign ? PartSlot.FRONT_END : design instanceof TailDesign ? PartSlot.REAR_BODY : PartSlot.SEATS;
    }

    private static Fitted fitted(BikePartDesign design) {
        return Fitted.tight(CustomParts.get(design.part()).with(design));
    }

    private static BuildStats stats(CarType type, Build build) {
        return new BuildStats(FrameKind.of(type), build);
    }

    /** {@code design} with everything there is to set about it set to anything at all. */
    private static ShapedDesign any(ShapedDesign design, RandomSource random) {
        for (Dial dial : design.dials()) {
            design = design.with(dial, dial.least + random.nextInt(dial.most - dial.least + 1));
        }
        return design;
    }

    /** What it's made of on {@code frame}, or null if it isn't there in one piece. */
    private static Layout.Piece piece(FrameKind frame, Build build, ShapedDesign design) {
        List<Layout.Piece> pieces = Layout.of(frame, build.with(slot(design), fitted(design))).pieces.stream().filter(piece -> piece.slot == slot(design)).toList();
        return pieces.size() == 1 ? pieces.getFirst() : null;
    }

    /** Everything to start from can be made, comes back the same from what it's saved, sent and shared as, and goes on every motorcycle and on nothing else. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void bodyworkToStartFromIsSound(GameTestHelper helper) {
        List<ShapedDesign> all = ready();
        all.addAll(FairingDesign.samples());
        all.addAll(TailDesign.samples());
        all.addAll(SaddleDesign.samples());
        check(helper, ready().stream().distinct().count() == 25, "they're all different");
        for (ShapedDesign design : all) {
            String name = design.displayName().getString() + " " + design.code();
            check(helper, design.isSound() && !design.materials().isEmpty() && design.materials().size() <= 6, design.materials().size() + " things for " + name + " can be made");
            check(helper, design.equals(BikePartDesign.shared(" " + design.share() + "\n")) && BikePartDesign.shared(design.share().substring(0, design.share().length() - 1)) == null, name + " comes back from " + design.share());
            ItemStack stack = CustomPartItem.stack(fitted(design));
            check(helper, design.equals(CustomPartItem.of(stack).design()), name + " is kept on an item");
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            ItemStack.STREAM_CODEC.encode(buf, stack);
            check(helper, ItemStack.isSameItemSameComponents(stack, ItemStack.STREAM_CODEC.decode(buf)) && buf.readableBytes() == 0, name + " is sent");
            PartSlot slot = slot(design);
            for (CarType type : FrameDesign.BIKES) {
                Build build = Examples.of(type).with(slot, fitted(design));
                Component no = Assembly.refusal(FrameKind.of(type), Examples.of(type).without(PartSlot.HEADLIGHTS).without(slot), slot, fitted(design).part());
                check(helper, no == null, name + " goes on " + type.id() + ": " + (no == null ? "" : no.getString()));
                Layout.Piece piece = piece(FrameKind.of(type), Examples.of(type), design);
                check(helper, piece != null && piece.mesh.faces > 60 && piece.mesh.faces < 2500, name + " can be seen on " + type.id() + ": " + (piece == null ? -1 : piece.mesh.faces));
                check(helper, piece.mesh.isUpholstered() == design instanceof SaddleDesign, "only saddles are upholstered");
                check(helper, stats(type, build).canRun() && Worth.of(type, build, CarCondition.NEW, 0.0F).total() > 0, name + " runs on " + type.id() + ": " + stats(type, build).problems);
            }
            check(helper, Platable.takes(fitted(design).part()) == !(design instanceof SaddleDesign) && !Moldable.takes(fitted(design).part()), name + " is plated if it's metal, and isn't laid up in a mold");
        }
        for (String part : List.of(FairingDesign.PART, TailDesign.PART, SaddleDesign.PART)) {
            for (CarType type : CarType.values()) {
                if (type.isCustom() && !FrameDesign.BIKES.contains(type)) {
                    check(helper, PartSlot.of(CustomParts.get(part).kind()).stream().noneMatch(slot -> FrameKind.of(type).takes(slot, CustomParts.get(part))), part + " doesn't go on a " + type.id());
                }
            }
        }
        helper.succeed();
    }

    /** Whichever way the dots are dragged, it's a shape on any motorcycle anybody's drawn, and it's kept as it's drawn; and no code nobody made upsets it. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void anyBodyworkFitsAnyBike(GameTestHelper helper) {
        RandomSource random = RandomSource.create(59L);
        List<ShapedDesign> start = List.of(FairingDesign.plain(), TailDesign.plain(), SaddleDesign.plain());
        for (int i = 0; i < 240; i++) {
            ShapedDesign design = any(start.get(i % 3), random);
            check(helper, design.equals(ShapedDesign.read(design.code())) && design.equals(BikePartDesign.shared(design.share())), "it's kept as it's drawn: " + design.code());
            check(helper, design.mass() > 0.5F && design.mass() < 45.0F && Math.abs(design.drag()) < 0.4F && Math.abs(design.turn()) < 0.1F && Math.abs(design.cool()) < 0.1F && design.rough() >= 0.0F && design.rough() < 0.06F,
                    design.code() + " weighs " + design.mass() + ", drag " + design.drag() + ", turn " + design.turn() + ", cool " + design.cool() + ", rough " + design.rough());
            check(helper, design.materials().size() <= 6 && design.materials().stream().allMatch(each -> each.count() > 0 && each.count() <= 64 && each.getItems().length > 0), "it can be made of something: " + design.code());
            CarType type = FrameDesign.BIKES.get(random.nextInt(FrameDesign.BIKES.size()));
            FrameDesign shape = FrameDesign.blank(type);
            for (FrameDesign.Stance stance : FrameDesign.Stance.values()) {
                int[] range = shape.range(stance);
                shape = shape.with(stance, range[0] + random.nextInt(range[1] - range[0] + 1));
            }
            FrameDesign frame = FrameTemplate.of(shape).getFirst().on(shape);
            Layout.Piece piece = piece(FrameKind.of(frame), Examples.over(frame, 0x808080, ""), design);
            check(helper, piece != null && piece.mesh.faces > 60, design.code() + " on " + frame);
            for (int axis = 0; axis < 3; axis++) {
                check(helper, Float.isFinite(piece.mesh.min[axis]) && Float.isFinite(piece.mesh.max[axis]) && piece.mesh.max[axis] - piece.mesh.min[axis] < 48.0F, design.code() + " isn't enormous: " + Arrays.toString(piece.mesh.min) + " to " + Arrays.toString(piece.mesh.max));
            }
            // A code with a letter or two wrong is another one that can be made, or none at all.
            char[] typo = design.code().toCharArray();
            typo[1 + random.nextInt(typo.length - 1)] = "AZaz09-_".charAt(random.nextInt(8));
            ShapedDesign read = ShapedDesign.read(new String(typo));
            check(helper, read == null || read.equals(ShapedDesign.read(read.code())) && Float.isFinite(read.mass()) && read.dials().stream().allMatch(dial -> read.get(dial) >= dial.least && read.get(dial) <= dial.most), "whatever's in it, it's sound: " + new String(typo));
        }
        for (String junk : List.of("", "f", "g", "k", "fAAAA", "gAAAA", "kAAAA", "f" + "_".repeat(40), "g" + "_".repeat(40), "k" + "_".repeat(40), "RKA1-", "RKA1-f", "RKA1-x" + FairingDesign.plain().code().substring(1), "RKZ1-" + FairingDesign.plain().code(),
                "g" + FairingDesign.plain().code().substring(1), "k" + FairingDesign.plain().code().substring(1), "f" + SaddleDesign.plain().code().substring(1))) {
            check(helper, ShapedDesign.read(junk) == null && BikePartDesign.shared(junk) == null, junk + " isn't one");
        }
        // Nor is one that's been put on the wrong part.
        check(helper, CustomParts.get(FairingDesign.PART).with(FairingDesign.plain()).shape().startsWith(FairingDesign.PART + "#f") && CustomParts.get(SaddleDesign.PART).with(SaddleDesign.plain()).isCovered(), "a part knows what it is");
        helper.succeed();
    }

    /** A race fairing slips through the air and a barn door doesn't; an engine that's shut in runs hot; and a slim firm saddle turns quicker, where a soft one's for bad roads. */
    @GameTest(template = EMPTY)
    public static void bodyworkDoesWhatItSays(GameTestHelper helper) {
        FairingDesign half = FairingDesign.Preset.HALF.design;
        FairingDesign race = FairingDesign.Preset.RACE.design;
        FairingDesign tourer = FairingDesign.Preset.TOURER.design;
        FairingDesign batwing = FairingDesign.Preset.BATWING.design;
        FairingDesign shut = race.set(FairingDesign.VENTS, Vents.NONE);
        for (CarType type : FrameDesign.BIKES) {
            Build naked = Examples.of(type).without(PartSlot.FRONT_END);
            BuildStats none = stats(type, naked);
            BuildStats quick = stats(type, naked.with(PartSlot.FRONT_END, fitted(race)));
            BuildStats slower = stats(type, naked.with(PartSlot.FRONT_END, fitted(half)));
            check(helper, quick.powerSpeed > slower.powerSpeed && slower.powerSpeed > none.powerSpeed, type.id() + ": " + quick.powerSpeed + ", " + slower.powerSpeed + ", " + none.powerSpeed);
            check(helper, quick.mass > slower.mass && slower.mass > none.mass, type.id() + " weighs what's on it");
        }
        check(helper, shut.cool() < race.cool() && shut.drag() < race.drag() && half.cool() == 0.0F, "vents let the heat out and the wind in: " + shut.cool() + ", " + race.cool() + ", " + half.cool());
        check(helper, tourer.shelter() > half.shelter() && tourer.shelter() > 0.8F, "a tall screen hides whoever's behind it: " + tourer.shelter());
        check(helper, batwing.turns() && batwing.turn() < half.turn() && !batwing.isLong() && batwing.covers() == 0.0F, "what's on the bars has to be turned with them");
        for (ShapedDesign each : ready()) {
            Dial metal = each instanceof FairingDesign ? FairingDesign.METAL : each instanceof TailDesign ? TailDesign.METAL : null;
            if (metal != null) {
                check(helper, each.with(metal, TankDesign.Metal.ALUMINUM.ordinal()).mass() < each.with(metal, TankDesign.Metal.STEEL.ordinal()).mass(), "aluminum's lighter: " + each.code());
            }
        }

        SaddleDesign slim = SaddleDesign.Preset.RACE.design;
        SaddleDesign chair = SaddleDesign.Preset.ARMCHAIR.design;
        check(helper, chair.comfort() > slim.comfort() + 0.3F && slim.hold() > chair.hold() + 0.2F, "comfortable " + chair.comfort() + ", " + slim.comfort() + "; holding " + chair.hold() + ", " + slim.hold());
        for (CarType type : List.of(CarType.CHOPPER_FRAME, CarType.SUPERBIKE_FRAME, CarType.MOTOCROSS_FRAME)) {
            BuildStats firm = stats(type, Examples.of(type).with(PartSlot.SEATS, fitted(slim)));
            BuildStats soft = stats(type, Examples.of(type).with(PartSlot.SEATS, fitted(chair)));
            check(helper, firm.turnRate > soft.turnRate, type.id() + " turns " + firm.turnRate + " and " + soft.turnRate);
        }
        helper.succeed();
    }

    /** Whoever's on a fat saddle sits higher; there's nobody behind a hump; and it's covered again like any other seat. */
    @GameTest(template = EMPTY)
    public static void saddlesAreSatOn(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CustomCar bike = CustomCarGameTests.car(helper, CarType.CAFE_FRAME);
            bike.setOwner(player);
            Build build = Examples.of(CarType.CAFE_FRAME);
            SaddleDesign thin = SaddleDesign.Preset.STREET.design;
            SaddleDesign fat = (SaddleDesign) thin.moved(SaddleDesign.THICK, 12);
            bike.setBuild(build.with(PartSlot.SEATS, fitted(thin)));
            float low = bike.hips(0)[1];
            check(helper, bike.seatCount() == 2, "there's room for somebody behind");
            bike.setBuild(build.with(PartSlot.SEATS, fitted(fat)));
            float high = bike.hips(0)[1];
            check(helper, high > low + 0.5F && high < low + 2.5F, "higher up: " + low + ", " + high);
            check(helper, player.startRiding(bike, true), "somebody's on");
            check(helper, player.getY() > bike.getY(), "up on it");
            player.stopRiding();
            for (SaddleDesign solo : List.of(SaddleDesign.Preset.CAFE.design, SaddleDesign.Preset.SPRUNG.design)) {
                bike.setBuild(build.with(PartSlot.SEATS, fitted(solo)));
                check(helper, solo.isSolo() && bike.seatCount() == 1, solo.code() + " is for one: " + bike.seatCount());
            }
            bike.setBuild(build.with(PartSlot.SEATS, fitted(fat)));
            check(helper, fat.cover().equals(bike.build().get(PartSlot.SEATS).covering()), "it's in what it was sewn in: " + bike.build().get(PartSlot.SEATS).covering());
            Upholstery velvet = new Upholstery(Fabric.VELVET, Stitch.DIAMONDS, 0x1F6B4A, 0x2A8A60, 0xE8C051);
            player.setPos(bike.position());
            player.setItemInHand(InteractionHand.MAIN_HAND, UpholsteryItem.roll(velvet, 2));
            Assembly.act(player, bike, CustomCarActionPayload.COVER, PartSlot.SEATS);
            check(helper, velvet.equals(bike.build().get(PartSlot.SEATS).cover()) && player.getMainHandItem().getCount() == 1, "and now it's in velvet: " + bike.build().get(PartSlot.SEATS).cover());
            check(helper, fat.equals(bike.build().part(PartSlot.SEATS).design()) && bike.hips(0)[1] == high, "and no thinner");
            bike.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    private static List<ItemStack> carried(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    private static void pay(ServerPlayer player, BikePartDesign design) {
        player.getInventory().clearContent();
        for (SizedIngredient material : design.materials()) {
            player.getInventory().add(material.getItems()[0].copyWithCount(material.count()));
        }
    }

    /** From a drawing to a fairing, a tail and a saddle with a name on them, and then onto a motorcycle that's somebody's own from its nose to its tail. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void makesFairingsTailsAndSaddles(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            BlockPos at = new BlockPos(3, 2, 3);
            helper.setBlock(at.below(), Blocks.STONE);
            helper.setBlock(at, ModBlocks.MOTORCYCLE_BENCH.get());
            player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
            BikeBenchMenu menu = BikeBenchMenu.create(6, player, helper.absolutePos(at));
            player.containerMenu = menu;
            Build build = Examples.of(CarType.CAFE_FRAME).with(PartSlot.FUEL_TANK, fitted(TankDesign.Preset.CAFE.design)).with(PartSlot.STEERING_WHEEL, fitted(BarsDesign.Preset.CLUBMAN.design));
            CustomCar bike = CustomCarGameTests.car(helper, CarType.CAFE_FRAME);
            bike.setBuild(build.without(PartSlot.HEADLIGHTS).without(PartSlot.FRONT_END).without(PartSlot.REAR_BODY).without(PartSlot.SEATS));
            bike.setOwner(player);
            List<ShapedDesign> designs = List.of(FairingDesign.Preset.HALF.design, TailDesign.Preset.SPORT.design, SaddleDesign.Preset.CAFE.design);
            List<String> awards = List.of("wind_breaker", "tail_to_tell", "saddle_up");
            for (int i = 0; i < 3; i++) {
                ShapedDesign design = designs.get(i);
                int before = menu.times();
                player.getInventory().clearContent();
                check(helper, menu.stillValid(player) && !menu.start(design, true), "it's not made of nothing");
                pay(player, design);
                check(helper, menu.canMake(design), "that's all it takes");
                menu.act(player, new BikePartMakingPayload(BikePartMakingPayload.START, design, true, new byte[0]));
                check(helper, carried(player).isEmpty() && !menu.start(design, true), "it's on the bench: " + carried(player));
                menu.act(player, BikePartMakingPayload.of(BikePartMakingPayload.STOP, design));
                check(helper, menu.canMake(design), "and back off it");
                menu.start(design, true);
                menu.act(player, BikePartMakingPayload.of(BikePartMakingPayload.USED, design));
                menu.act(player, BikePartMakingPayload.of(BikePartMakingPayload.STOP, design));
                check(helper, carried(player).isEmpty() && menu.times() == before && !earned(player, awards.get(i)), "once it's been touched, it's gone");
                // All in a moment, it can't have been done well.
                byte[] trace = SteadyHand.making(design, 5L, 0.0F);
                pay(player, design);
                menu.start(design, true);
                menu.done(trace);
                check(helper, menu.times() == before + 1 && menu.result() < 60, "done in no time: " + menu.result());
                pay(player, design);
                check(helper, menu.start(design, true), "again");
                menu.waited(trace.length);
                menu.done(trace);
                ItemStack made = carried(player).getFirst();
                check(helper, carried(player).size() == 1 && design.equals(CustomPartItem.of(made).design()), "one, to the drawing: " + made);
                check(helper, menu.result() >= 88 && menu.times() == before + 2 && earned(player, awards.get(i)), "a steady hand's: " + menu.result());
                check(helper, CustomPartItem.craft(made).level().ordinal() >= Workmanship.GOOD.ordinal() && CustomPartItem.craft(made).maker().equals(player.getGameProfile().getName()), "with a name on: " + CustomPartItem.craft(made));
                check(helper, !earned(player, "head_to_tail"), "it isn't all theirs yet");
                CustomCarGameTests.fit(helper, player, bike, slot(design), made.copy());
                check(helper, design.equals(bike.build().part(slot(design)).design()), "it's on");
            }
            check(helper, earned(player, "not_a_stitch_wrong") && !earned(player, "slippery_customer"), "the seam was straight, and that fairing wasn't the slipperiest");
            // With a light in its nose, it's all theirs from head to tail.
            CustomCarGameTests.fit(helper, player, bike, PartSlot.HEADLIGHTS, CustomPartItem.stack(build.get(PartSlot.HEADLIGHTS)));
            check(helper, bike.stats().canRun(), "it runs: " + bike.stats().problems);
            bike.worked(player);
            check(helper, earned(player, "head_to_tail"), "all of it was made here");
            bike.discard();
            ShapedDesign slippery = FairingDesign.Preset.DUSTBIN.design;
            pay(player, slippery);
            check(helper, menu.start(slippery, false), "they can be made");
            menu.done(new byte[0]);
            check(helper, earned(player, "slippery_customer") && CustomPartItem.craft(carried(player).getFirst()).maker().isEmpty(), "nobody has to say who made it: " + FairingDesign.Preset.DUSTBIN.design.drag());
        });
        leave(helper, player);
        helper.succeed();
    }

    /** The steadier somebody is, the better it comes out; and the same work's worth the same to whoever's watching. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void steadyHandsShapeBetterOnes(GameTestHelper helper) {
        for (ShapedDesign design : ready()) {
            double[] scores = new double[3];
            for (int hand = 0; hand < 3; hand++) {
                for (int i = 0; i < 4; i++) {
                    byte[] trace = SteadyHand.making(design, 60L + i, hand * 0.5F);
                    check(helper, trace.length < BikeWork.LONGEST, "it's done before anybody's tired of it: " + trace.length + " " + design.code());
                    BikeWork work = BikeWork.of(design, trace);
                    check(helper, work.score() == BikeWork.of(design, trace).score() && work.score() >= BikeWork.WORST && work.score() <= 100, "it's worth what it's worth: " + work.score());
                    check(helper, hand > 0 || !(work instanceof SaddleWork saddle) || saddle.isStraight(), "a steady hand sews straight");
                    scores[hand] += work.score() / 4.0;
                }
            }
            check(helper, scores[0] > 92.0 && scores[0] > scores[1] - 1.0 && scores[1] > scores[2] && scores[0] > scores[2] + 4.0, design.displayName().getString() + " " + design.code() + ": " + Arrays.toString(scores));
        }
        for (ShapedDesign design : List.of(FairingDesign.plain(), TailDesign.plain(), SaddleDesign.plain())) {
            check(helper, BikeWork.of(design, new byte[0]).score() < 30, "nothing done is worth next to nothing: " + BikeWork.of(design, new byte[0]).score());
        }
        helper.succeed();
    }

    /** The finished ones run, are no two alike, could be built by hand, and come off a blueprint as they went on. */
    @GameTest(template = EMPTY)
    public static void theBodiedExamplesAreSound(GameTestHelper helper) {
        List<Examples.Wild> all = Examples.bodied();
        check(helper, all.size() == 7 && all.stream().map(each -> each.build().part(PartSlot.FRONT_END).design()).distinct().count() == 7, "seven of them: " + all.size());
        for (Examples.Wild each : all) {
            FrameKind frame = each.build().work().form().design() == null ? FrameKind.of(each.type()) : FrameKind.of(each.build().work().form().design());
            BuildStats stats = new BuildStats(frame, each.build());
            check(helper, stats.canRun() && stats.score > 0, each.id() + " runs: " + stats.problems);
            Build build = Build.EMPTY.withWork(each.build().work());
            for (PartSlot slot : frame.slots) {
                Fitted part = each.build().get(slot);
                if (part != null) {
                    Component no = Assembly.refusal(frame, build, slot, part.part());
                    check(helper, no == null, each.id() + " could be built by hand, but not " + part.part().id() + ": " + (no == null ? "" : no.getString()));
                    build = build.with(slot, part);
                }
            }
            Blueprint read = Blueprint.read(new Blueprint(each.id(), "", each.type(), each.build(), each.color(), Livery.PLAIN).code()).blueprint();
            for (PartSlot slot : List.of(PartSlot.FRONT_END, PartSlot.REAR_BODY, PartSlot.SEATS)) {
                CustomPart part = each.build().part(slot);
                check(helper, part != null && part.design() instanceof ShapedDesign && slot((ShapedDesign) part.design()) == slot, each.id() + " has its own " + slot.id());
                check(helper, read != null && read.build().part(slot).equals(part), each.id() + "'s " + slot.id() + " comes off a blueprint as it went on");
            }
        }
        helper.succeed();
    }
}
