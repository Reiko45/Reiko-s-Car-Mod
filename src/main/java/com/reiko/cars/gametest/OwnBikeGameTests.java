package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.giveKey;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.WeldingGameTests.car;
import static com.reiko.cars.gametest.WeldingGameTests.job;
import static com.reiko.cars.gametest.WeldingGameTests.weld;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.bikeparts.BarsDesign;
import com.reiko.cars.bikeparts.BikeBenchMenu;
import com.reiko.cars.bikeparts.BikePartDesign;
import com.reiko.cars.bikeparts.BikePartShapes;
import com.reiko.cars.bikeparts.BikeWork;
import com.reiko.cars.bikeparts.TankDesign;
import com.reiko.cars.car.CarType;
import com.reiko.cars.chassis.Drafting;
import com.reiko.cars.chassis.FrameDesign;
import com.reiko.cars.chassis.FrameDesign.Metal;
import com.reiko.cars.chassis.FrameDesign.Stance;
import com.reiko.cars.chassis.FrameTableBlockEntity;
import com.reiko.cars.chassis.FrameTableMenu;
import com.reiko.cars.chassis.FrameTemplate;
import com.reiko.cars.chassis.FrameTest;
import com.reiko.cars.composite.Moldable;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.BikeStance;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomCarItem;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.Metalwork;
import com.reiko.cars.custom.Metalwork.Seam;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.dev.SteadyHand;
import com.reiko.cars.network.BikePartMakingPayload;
import com.reiko.cars.network.FrameWorkPayload;
import com.reiko.cars.plating.Platable;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.Livery;
import com.reiko.cars.welding.Seams;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Motorcycles of somebody's own: a frame drawn at the Frame Table, a gas tank and handlebars from the Motorcycle Bench, and the ordinary parts bent to fit. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class OwnBikeGameTests {
    private static final String EMPTY = "empty";
    private static final String YARD = "yard";

    private OwnBikeGameTests() {
    }

    /** A motorcycle nobody's drawn any tubes for that stands any way at all it can. */
    private static FrameDesign shape(RandomSource random, CarType type) {
        FrameDesign shape = FrameDesign.blank(type);
        for (Stance stance : Stance.values()) {
            int[] range = shape.range(stance);
            shape = shape.with(stance, range[0] + random.nextInt(range[1] - range[0] + 1));
        }
        return shape.of(Metal.values()[random.nextInt(Metal.values().length)]).finished(random.nextInt(FrameDesign.COLORS));
    }

    private static List<FrameTemplate> ways(FrameDesign shape) {
        return FrameTemplate.of(shape).stream().filter(each -> each != FrameTemplate.BLANK).toList();
    }

    private static FrameTest test(FrameDesign design) {
        return FrameKind.of(design).test();
    }

    private static Fitted fitted(BikePartDesign design) {
        return Fitted.tight(CustomParts.get(design.part()).with(design));
    }

    private static BuildStats stats(CarType type, Build build) {
        return new BuildStats(FrameKind.of(type), build);
    }

    // ---- frames ----

    /** Any motorcycle's frame comes back the same from what it's saved, sent and shared as, and is still a motorcycle's; and it doesn't go wrong with a code nobody made. */
    @GameTest(template = EMPTY)
    public static void drawnBikeFramesSaveAndShare(GameTestHelper helper) {
        RandomSource random = RandomSource.create(41L);
        for (int i = 0; i < 96; i++) {
            CarType type = FrameDesign.BIKES.get(i % FrameDesign.BIKES.size());
            FrameDesign shape = shape(random, type);
            FrameDesign design = ways(shape).get(random.nextInt(ways(shape).size())).on(shape).named("Number " + i);
            check(helper, design.isBike() && design.type() == type, design + " is a motorcycle");
            check(helper, design.equals(FrameDesign.of(design.code())) && design.equals(FrameDesign.shared(" " + design.share() + "\n")), "comes back the same: " + design + " as " + design.share());
            Build build = Build.EMPTY.withWork(Metalwork.of(design, false));
            check(helper, Build.CODEC.encodeStart(NbtOps.INSTANCE, build).flatMap(tag -> Build.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow().equals(build), "saved on a motorcycle: " + design);
            byte[] junk = new byte[4 + random.nextInt(80)];
            for (int j = 0; j < junk.length; j++) {
                junk[j] = (byte) (j == 0 ? 1 : random.nextInt(256));
            }
            junk[1] = 0;
            junk[2] = junk[3] = (byte) CarType.CHOPPER_FRAME.ordinal();
            FrameDesign read = FrameDesign.read(junk);
            check(helper, read == null || Double.isFinite(test(read).mass) && read.equals(FrameDesign.of(read.code())), "whatever's in it, what comes out of a code is a frame");
        }
        helper.succeed();
    }

    /** However it stands, every way to start is a frame that can be cut and ridden, knows which it is, and has room for the engine it's meant for. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void everyWayToStartABikeHoldsUp(GameTestHelper helper) {
        RandomSource random = RandomSource.create(43L);
        int all = 0;
        int none = 0;
        int bad = 0;
        for (CarType type : FrameDesign.BIKES) {
            for (int i = 0; i < 14; i++) {
                FrameDesign shape = i == 0 ? FrameDesign.blank(type) : shape(random, type);
                check(helper, ways(shape).size() >= 4, "there's something to start from for " + shape);
                for (FrameTemplate way : ways(shape)) {
                    FrameDesign design = way.on(shape);
                    FrameTest test = test(design);
                    bad += test.isSound() ? 0 : 1;
                    check(helper, (i > 0 || test.isSound()) && test.tubing > 0 && test.tubing < 30, way + " on " + design + ": " + test.faults.stream().map(fault -> fault.what() + " " + fault.where()).toList());
                    check(helper, Drafting.template(design) == way, way + " knows itself: " + Drafting.template(design));
                    List<String> blocked = CustomParts.of(PartKind.ENGINE).stream().filter(part -> part.isBike() && !part.isToyOnly() && part.stat("size") <= test.kind.bay)
                            .filter(part -> test.blocks(FrameKind.engine(part)) && !Engines.isMotor(part)).map(CustomPart::id).toList();
                    check(helper, i > 0 || blocked.isEmpty(), way + " on an ordinary " + type.id() + " has room for any engine it's big enough for, not all but " + blocked);
                    all++;
                    none += test.blocks(FrameKind.engine(Examples.over(design, 0x808080, "").part(PartSlot.ENGINE))) ? 1 : 0;
                }
            }
        }
        check(helper, none * 100 <= all && bad * 100 <= all, "whichever way they're pulled about, there's hardly one no engine goes in, or that won't do: " + none + " and " + bad + " of " + all);
        helper.succeed();
    }

    /** Left as it was, one stands just as the ordinary frame it started from does; and moving things moves them. */
    @GameTest(template = EMPTY)
    public static void bikesStandAsTheyreDrawn(GameTestHelper helper) {
        for (CarType type : FrameDesign.BIKES) {
            FrameDesign plain = FrameDesign.blank(type);
            BikeStance was = BikeStance.ordinary(type);
            BikeStance is = plain.stance;
            check(helper, was.frontAxle == is.frontAxle && was.rearAxle == is.rearAxle && was.rake == is.rake && was.seat == is.seat && was.gy == is.gy && was.gz == is.gz && was.bay == is.bay && was.hard == is.hard, type.id() + " stands as it did");
            FrameDesign raked = plain.with(Stance.RAKE, plain.range(Stance.RAKE)[1]);
            check(helper, raked.stance.rake > is.rake && raked.stance.frontAxle < is.frontAxle && raked.stance.trail() > is.trail(), type.id() + " raked: the wheel's further out, and it's steadier");
            FrameDesign longer = plain.with(Stance.SWING, plain.range(Stance.SWING)[1]);
            check(helper, longer.stance.rearAxle > is.rearAxle && FrameKind.of(longer).rearAxle > FrameKind.of(plain).rearAxle, type.id() + " drawn out");
            FrameDesign rigid = plain.with(Stance.RIGID, 1);
            check(helper, rigid.stance.hard != is.hard && FrameKind.of(rigid).takes(PartSlot.REAR_SUSPENSION, CustomParts.get("swingarm_mono")) == is.hard, type.id() + " has springs behind, or none, when it had the other");
            // One that isn't as it was made isn't the same as one that is, on the road either.
            FrameTemplate way = ways(plain).getFirst();
            BuildStats quick = new BuildStats(FrameKind.of(way.on(plain)), Examples.over(way.on(plain), 0, ""));
            BuildStats slow = new BuildStats(FrameKind.of(way.on(raked)), Examples.over(way.on(raked), 0, ""));
            check(helper, quick.turnRate > slow.turnRate, type.id() + " turns " + quick.turnRate + ", and raked " + slow.turnRate);
        }
        helper.succeed();
    }

    /** Everything there is for motorcycles has a shape on any of them that's drawn, and goes together into one that runs. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void everyPartFitsBikesOfYourOwn(GameTestHelper helper) {
        RandomSource random = RandomSource.create(47L);
        List<String> wrong = new ArrayList<>();
        for (CarType type : FrameDesign.BIKES) {
            for (int i = 0; i < 3; i++) {
                FrameDesign shape = shape(random, type);
                FrameDesign design = ways(shape).get(random.nextInt(ways(shape).size())).on(shape);
                FrameKind frame = FrameKind.of(design);
                Build build = Examples.over(design, 0x808080, "");
                BuildStats stats = new BuildStats(frame, build);
                check(helper, stats.canRun() && Double.isFinite(stats.score) && stats.topSpeed > 0.2, design + " runs: " + stats.problems);
                Layout layout = Layout.of(frame, build);
                int fits = 0;
                for (CustomPart part : CustomParts.ALL) {
                    for (PartSlot slot : PartSlot.of(part.kind())) {
                        if (slot.isInside() || !frame.takes(slot, part)) {
                            continue;
                        }
                        fits++;
                        List<Layout.Piece> pieces = layout.pieces(slot, part);
                        if (pieces.isEmpty() || pieces.stream().anyMatch(piece -> piece.mesh.faces == 0)) {
                            wrong.add(design + " " + slot.id() + " " + part.id());
                        }
                    }
                }
                check(helper, fits > 150, "motorcycles' parts fit " + design + ": " + fits);
                check(helper, frame.seats.size() >= 1 && frame.bikeShell.tall() >= 1.0F && frame.bikeShell.tall() < 2.0F, design + " is " + frame.bikeShell.tall() + " tall");
            }
        }
        check(helper, wrong.isEmpty(), wrong.size() + " without a shape: " + wrong.subList(0, Math.min(8, wrong.size())));
        helper.succeed();
    }

    /** From tubes to a frame, joint by joint with the Welder, and then to a motorcycle somebody rides away on. */
    @GameTest(template = YARD, timeoutTicks = 300)
    public static void bikeFramesAreCutAndWelded(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            BlockPos at = new BlockPos(3, 1, 3);
            helper.setBlock(at, ModBlocks.FRAME_TABLE.get());
            FrameTableBlockEntity table = (FrameTableBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(at));
            for (CarType type : List.of(CarType.CHOPPER_FRAME, CarType.CAFE_FRAME, CarType.MINI_BIKE_FRAME)) {
                player.getInventory().clearContent();
                player.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(at)).add(1.2, 0.0, 0.0));
                FrameTableMenu menu = FrameTableMenu.create(1, player, table);
                player.containerMenu = menu;
                FrameDesign shape = FrameDesign.blank(type).with(Stance.RAKE, 4).with(Stance.SWING, 3).of(Metal.CHROMOLY).finished(FrameDesign.CAR_COLOR);
                FrameDesign design = ways(shape).get(type == CarType.CAFE_FRAME ? 2 : 0).on(shape).named("Whippet");
                int needed = test(design).tubing;
                player.getInventory().add(new ItemStack(FrameTableBlockEntity.tube(Metal.CHROMOLY), 64));
                menu.act(player, new FrameWorkPayload(design, true));
                check(helper, menu.carried(Metal.CHROMOLY) == 64 - needed && needed < 12, type.id() + " took " + (64 - menu.carried(Metal.CHROMOLY)) + " of " + needed);
                ItemStack frame = player.getInventory().items.stream().filter(stack -> stack.getItem() instanceof CustomCarItem).findFirst().orElse(ItemStack.EMPTY);
                check(helper, !frame.isEmpty() && design.equals(CustomCarItem.build(frame).work().form().design()), "a frame, only tacked: " + frame);

                CustomCar bike = car(helper, design.type(), CustomCarItem.build(frame), 4.5, 12.0);
                bike.setOwner(player);
                check(helper, Assembly.refusal(bike.frame(), bike.build(), PartSlot.STEERING, CustomParts.get("clamps_chrome")) != null, "nothing on one that's only tacked");
                ItemStack welder = ModItems.WELDER.get().getDefaultInstance();
                player.getInventory().clearContent();
                player.setItemInHand(InteractionHand.MAIN_HAND, welder);
                player.getInventory().add(new ItemStack(ModItems.WELDING_ROD.get(), 64));
                player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.WELDING_MASK.get()));
                List<Integer> joints = Seams.indexes(bike.frame(), bike.build(), Seam.JOINTS);
                check(helper, joints.size() == design.joints.size(), "every joint's there to weld: " + joints);
                for (int joint : joints) {
                    FrameDesignGameTests.look(player, bike, joint);
                    check(helper, weld(player, welder, () -> bike.build().work().cell(Seam.JOINTS, joint) >= Metalwork.POOR), "welded " + joint + " of " + design + ": " + bike.build().work() + job(player));
                }
                check(helper, bike.build().work().tacked() == 0 && Assembly.refusal(bike.frame(), bike.build(), PartSlot.STEERING, CustomParts.get("clamps_chrome")) == null, "and then things go on it");
                player.getInventory().clearContent();

                // Put together with a tank and bars of their own, it's all theirs.
                Build whole = Examples.over(design, 0, "").with(PartSlot.FUEL_TANK, fitted(TankDesign.Preset.PEANUT.design)).withWork(bike.build().work());
                bike.setBuild(whole);
                bike.worked(player);
                check(helper, bike.stats().canRun() && earned(player, "on_two_wheels") && !earned(player, "out_of_your_head"), "it runs, but the handlebars came out of a box: " + bike.stats().problems);
                bike.setBuild(whole.with(PartSlot.STEERING_WHEEL, fitted(BarsDesign.Preset.APE.design)));
                bike.worked(player);
                check(helper, earned(player, "out_of_your_head"), "and now it's all theirs");
                bike.setFuel(1000.0);
                bike.setCharge(1.0F);
                giveKey(player, bike);
                player.startRiding(bike, true);
                bike.tick();
                check(helper, bike.isEngineRunning() && player.getVehicle() == bike && player.getY() > bike.getY(), "somebody's on it, and it's running");
                player.stopRiding();
                bike.discard();
                AdvancementGameTests.forget(player, "out_of_your_head");
            }
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- tanks and handlebars ----

    /** Everything to start from can be made, comes back the same from what it's saved, sent and shared as, and has a shape on every motorcycle. */
    @GameTest(template = EMPTY)
    public static void tanksAndBarsToStartFromAreSound(GameTestHelper helper) {
        List<BikePartDesign> all = new ArrayList<>();
        all.addAll(Arrays.stream(TankDesign.Preset.values()).map(each -> each.design).toList());
        all.addAll(Arrays.stream(BarsDesign.Preset.values()).map(each -> each.design).toList());
        all.addAll(TankDesign.samples());
        all.addAll(BarsDesign.samples());
        for (BikePartDesign design : all) {
            String name = design.displayName().getString() + " " + design.code();
            check(helper, design.isSound() && !design.materials().isEmpty() && design.materials().size() <= 6, design.materials().size() + " things for " + name + " can be made");
            check(helper, design.equals(BikePartDesign.shared(" " + design.share() + "\n")) && BikePartDesign.shared(design.share().substring(0, design.share().length() - 1)) == null, name + " comes back from " + design.share());
            ItemStack stack = CustomPartItem.stack(fitted(design));
            check(helper, design.equals(CustomPartItem.of(stack).design()), name + " is kept on an item");
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            ItemStack.STREAM_CODEC.encode(buf, stack);
            check(helper, ItemStack.isSameItemSameComponents(stack, ItemStack.STREAM_CODEC.decode(buf)) && buf.readableBytes() == 0, name + " is sent");
            PartSlot slot = design instanceof TankDesign ? PartSlot.FUEL_TANK : PartSlot.STEERING_WHEEL;
            for (CarType type : FrameDesign.BIKES) {
                Build build = Examples.of(type).with(slot, fitted(design));
                check(helper, Assembly.refusal(FrameKind.of(type), Examples.of(type).without(PartSlot.FRONT_END).without(slot), slot, fitted(design).part()) == null, name + " goes on " + type.id());
                List<Layout.Piece> pieces = Layout.of(FrameKind.of(type), build).pieces.stream().filter(piece -> piece.slot == slot).toList();
                check(helper, pieces.size() == 1 && pieces.getFirst().mesh.faces > 100 && pieces.getFirst().mesh.faces < 1200, name + " can be seen on " + type.id());
                check(helper, stats(type, build).canRun() && Worth.of(type, build, com.reiko.cars.car.CarCondition.NEW, 0.0F).total() > 0, name + " runs on " + type.id());
            }
            check(helper, Platable.takes(fitted(design).part()) && !Moldable.takes(fitted(design).part()), name + " is metal: it's plated, and not laid up in a mold");
        }
        for (String part : List.of(TankDesign.PART, BarsDesign.PART)) {
            for (CarType type : List.of(CarType.SPORT_FRAME, CarType.PICKUP_FRAME, CarType.QUAD_FRAME)) {
                check(helper, PartSlot.of(CustomParts.get(part).kind()).stream().noneMatch(slot -> FrameKind.of(type).takes(slot, CustomParts.get(part))), part + " doesn't go on a " + type.id());
            }
        }
        helper.succeed();
    }

    /** Whichever way the dots are dragged, it's drawn as something, and what can't be made says why. */
    @GameTest(template = EMPTY)
    public static void anyShapeIsATankOrSaysWhyNot(GameTestHelper helper) {
        RandomSource random = RandomSource.create(53L);
        int sound = 0;
        int[] why = new int[BarsDesign.Trouble.values().length];
        for (int i = 0; i < 160; i++) {
            TankDesign.Form form = TankDesign.Preset.values()[i % 8].design.form();
            BarsDesign.Bend bend = BarsDesign.Preset.values()[i % 8].design.bend();
            for (int j = 0; j < 4; j++) {
                TankDesign.Line line = TankDesign.Line.values()[random.nextInt(3)];
                form = form.with(line, random.nextInt(TankDesign.Form.STATIONS), random.nextInt(90) - 20);
                BarsDesign.Spot spot = BarsDesign.Spot.values()[random.nextInt(BarsDesign.Spot.values().length)];
                float[] to = bend.at(spot).clone();
                to[random.nextInt(3)] += random.nextFloat() * 10.0F - 5.0F;
                bend = bend.with(spot, to).withSweep(random.nextInt(30) - 5).withDroop(random.nextInt(30) - 10);
            }
            TankDesign tank = TankDesign.Preset.values()[i % 8].design.withForm(form.withRound(random.nextInt(12)).withDents(random.nextInt(9)));
            check(helper, tank.equals(TankDesign.of(tank.code())) && Float.isFinite(tank.buckets()) && tank.buckets() < 8.0F, "it's kept as it's drawn: " + tank.code() + " " + tank.buckets());
            PartMesh mesh = BikePartShapes.of("#" + tank.code(), BikePartShapes.tank(5.0F + random.nextInt(8)));
            check(helper, mesh.faces > 100 && Float.isFinite(mesh.max[1]) && mesh.max[0] < 9.0F, "and it's a shape: " + tank.code());
            BarsDesign bars = BarsDesign.Preset.values()[i % 8].design.withBend(bend).withGauge(random.nextInt(4));
            check(helper, bars.equals(BarsDesign.of(bars.code())) && (bars.trouble() == null) == bars.isSound(), "it's in trouble or it's sound: " + bars.code());
            if (bars.isSound()) {
                sound++;
                check(helper, BikePartShapes.of("#" + bars.code(), BikePartShapes.BARS).faces > 100 && bars.wide() > 14 && bars.wide() < 60 && bars.high() < 45, "bars " + bars.wide() + " by " + bars.high());
            } else {
                why[bars.trouble().ordinal()]++;
            }
        }
        check(helper, sound > 20 && sound < 140 && Arrays.stream(why).filter(each -> each > 0).count() >= 2, sound + " were sound, and the rest wrong like this: " + Arrays.toString(why));
        for (String junk : List.of("", "m", "z", "mAAAA", "zAAAA", "m" + "_".repeat(24), "RKM1-", "RKZ1-abc", "RKM1-" + BarsDesign.plain().share().substring(5))) {
            check(helper, TankDesign.of(junk) == null && BarsDesign.of(junk) == null && BikePartDesign.shared(junk) == null, junk + " isn't either");
        }
        helper.succeed();
    }

    /** A big tank goes further and weighs more, and knees hold on to one with dents in it; high handlebars catch the wind and low ones duck it. */
    @GameTest(template = EMPTY)
    public static void shapesDoWhatTheySay(GameTestHelper helper) {
        TankDesign fat = TankDesign.Preset.FAT.design;
        TankDesign peanut = TankDesign.Preset.PEANUT.design;
        check(helper, fat.buckets() > peanut.buckets() + 1.0F && fat.mass() > peanut.mass(), "a fat one holds " + fat.buckets() + ", a peanut " + peanut.buckets());
        TankDesign smooth = fat.withForm(fat.form().withDents(0));
        TankDesign dented = fat.withForm(fat.form().withDents(TankDesign.Form.DEEPEST));
        check(helper, dented.turn() > smooth.turn() && dented.buckets() <= smooth.buckets(), "something to hold on to, with less room for gas");
        check(helper, fat.withMetal(TankDesign.Metal.ALUMINUM).mass() < fat.withMetal(TankDesign.Metal.STEEL).mass(), "aluminum's lighter");
        BarsDesign ape = BarsDesign.Preset.APE.design;
        BarsDesign drag = BarsDesign.Preset.DRAG.design;
        BarsDesign clubman = BarsDesign.Preset.CLUBMAN.design;
        check(helper, ape.drag() > drag.drag() && drag.drag() > clubman.drag() && ape.high() > 10 && clubman.high() < 1, "how high they are: " + ape.high() + ", " + drag.high() + ", " + clubman.high());
        for (CarType type : List.of(CarType.CHOPPER_FRAME, CarType.SUPERBIKE_FRAME)) {
            Build build = Examples.of(type).without(PartSlot.FRONT_END);
            BuildStats big = stats(type, build.with(PartSlot.FUEL_TANK, fitted(fat)));
            BuildStats small = stats(type, build.with(PartSlot.FUEL_TANK, fitted(peanut)));
            check(helper, big.tank > small.tank * 1.2 && big.mass > small.mass, type.id() + " goes further on a big one: " + big.tank + ", " + small.tank);
            BuildStats high = stats(type, build.with(PartSlot.STEERING_WHEEL, fitted(ape)));
            BuildStats low = stats(type, build.with(PartSlot.STEERING_WHEEL, fitted(clubman)));
            check(helper, low.powerSpeed > high.powerSpeed, type.id() + " is quicker tucked down: " + low.powerSpeed + ", " + high.powerSpeed);
        }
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

    /** From a drawing to a tank and to handlebars with a name on them: paid for, given back if it's thought better of, and gone once the metal's been touched. */
    @GameTest(template = EMPTY)
    public static void makesTanksAndBars(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            BlockPos at = new BlockPos(3, 2, 3);
            helper.setBlock(at.below(), Blocks.STONE);
            helper.setBlock(at, ModBlocks.MOTORCYCLE_BENCH.get());
            player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
            BikeBenchMenu menu = BikeBenchMenu.create(6, player, helper.absolutePos(at));
            player.containerMenu = menu;
            for (BikePartDesign design : List.of(TankDesign.Preset.TEARDROP.design, BarsDesign.Preset.ZED.design)) {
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
                check(helper, carried(player).isEmpty() && menu.times() == before, "once it's been touched, it's gone");
                // All in a moment, it can't have been done well.
                byte[] trace = SteadyHand.making(design, 5L, 0.1F);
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
                check(helper, menu.result() >= 88 && menu.times() == before + 2, "a steady hand's: " + menu.result());
                check(helper, CustomPartItem.craft(made).level().ordinal() >= Workmanship.GOOD.ordinal() && CustomPartItem.craft(made).maker().equals(player.getGameProfile().getName()), "with a name on: " + CustomPartItem.craft(made));
                // It goes on a motorcycle the way any part does.
                CustomCar bike = CustomCarGameTests.car(helper, CarType.BOBBER_FRAME);
                PartSlot slot = design instanceof TankDesign ? PartSlot.FUEL_TANK : PartSlot.STEERING_WHEEL;
                bike.setBuild(Examples.of(CarType.BOBBER_FRAME).without(slot));
                bike.setOwner(player);
                CustomCarGameTests.fit(helper, player, bike, slot, made.copy());
                check(helper, design.equals(bike.build().part(slot).design()) && bike.stats().canRun(), "it's on, and it runs: " + bike.stats().problems);
                bike.discard();
            }
            check(helper, earned(player, "tank_you") && earned(player, "behind_bars"), "both count");
            check(helper, !earned(player, "reach_for_the_sky"), "those weren't that high");
            BarsDesign.Bend bend = BarsDesign.Preset.APE.design.bend().withLift(8);
            for (BarsDesign.Spot spot : List.of(BarsDesign.Spot.OUTER, BarsDesign.Spot.GRIP)) {
                float[] to = bend.at(spot).clone();
                to[1] += 3.2F;
                bend = bend.with(spot, to);
            }
            BarsDesign sky = BarsDesign.Preset.APE.design.withBend(bend);
            check(helper, sky.isSound() && sky.high() >= BikeBenchMenu.SKY, "as high as they come: " + sky.high() + " " + sky.trouble());
            pay(player, sky);
            check(helper, menu.start(sky, false), "they can be made");
            menu.done(new byte[0]);
            check(helper, earned(player, "reach_for_the_sky") && CustomPartItem.craft(carried(player).getFirst()).maker().isEmpty(), "nobody has to say who made them");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** The steadier somebody is, the better it comes out, whatever it's made of; and the same work's worth the same to whoever's watching. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void steadyHandsMakeBetterOnes(GameTestHelper helper) {
        List<BikePartDesign> all = new ArrayList<>();
        for (TankDesign.Metal metal : TankDesign.Metal.values()) {
            all.add(TankDesign.Preset.CAFE.design.withMetal(metal));
        }
        for (BarsDesign.Metal metal : BarsDesign.Metal.values()) {
            all.add(BarsDesign.Preset.STREET.design.withMetal(metal));
        }
        for (BikePartDesign design : all) {
            double[] scores = new double[3];
            for (int hand = 0; hand < 3; hand++) {
                for (int i = 0; i < 6; i++) {
                    byte[] trace = SteadyHand.making(design, 60L + i, hand * 0.5F);
                    check(helper, trace.length < BikeWork.LONGEST, "it's done before anybody's tired of it: " + trace.length);
                    int score = BikeWork.of(design, trace).score();
                    check(helper, score == BikeWork.of(design, trace).score() && score >= BikeWork.WORST && score <= 100, "it's worth what it's worth: " + score);
                    scores[hand] += score / 6.0;
                }
            }
            check(helper, scores[0] > 85.0 && scores[0] > scores[1] && scores[1] > scores[2] && scores[2] < 88.0, design.displayName().getString() + " " + design.code() + ": " + Arrays.toString(scores));
        }
        check(helper, BikeWork.of(TankDesign.plain(), new byte[0]).score() < 30 && BikeWork.of(BarsDesign.plain(), new byte[0]).score() < 30, "nothing done is worth next to nothing");
        helper.succeed();
    }

    /** The bench can be made, dug up and found. */
    @GameTest(template = EMPTY)
    public static void theMotorcycleBenchIsFound(GameTestHelper helper) {
        var recipe = helper.getLevel().getRecipeManager().byKey(ReikoCars.id("motorcycle_bench"));
        check(helper, recipe.isPresent() && recipe.get().value().getResultItem(helper.getLevel().registryAccess()).is(ModBlocks.MOTORCYCLE_BENCH.get().asItem()), "there's a recipe for it");
        check(helper, ModBlocks.MOTORCYCLE_BENCH.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), "it's dug up with a pickaxe");
        BlockPos at = new BlockPos(3, 2, 3);
        helper.setBlock(at, ModBlocks.MOTORCYCLE_BENCH.get());
        List<ItemStack> drops = net.minecraft.world.level.block.Block.getDrops(helper.getBlockState(at), helper.getLevel(), helper.absolutePos(at), null);
        check(helper, drops.size() == 1 && drops.getFirst().is(ModBlocks.MOTORCYCLE_BENCH.get().asItem()), "and comes up in one piece: " + drops);
        helper.succeed();
    }

    /** The finished ones are sound, run, are no two alike, and can be drawn on a blueprint and off it again. */
    @GameTest(template = EMPTY)
    public static void theDrawnExamplesAreSound(GameTestHelper helper) {
        List<Examples.Wild> drawn = Examples.drawn();
        check(helper, drawn.size() == 6 && drawn.stream().map(each -> each.build().work().form().design()).distinct().count() == 6, "six of them");
        for (Examples.Wild each : drawn) {
            FrameDesign design = each.build().work().form().design();
            FrameKind frame = FrameKind.of(design);
            check(helper, test(design).isSound(), each.id() + ": " + test(design).faults.stream().map(fault -> fault.what() + " " + fault.where()).toList());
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
            check(helper, build.has(PartSlot.FUEL_TANK, TankDesign.PART) && build.has(PartSlot.STEERING_WHEEL, BarsDesign.PART), each.id() + " has a tank and handlebars of its own");
            Blueprint read = Blueprint.read(new Blueprint(each.id(), "", each.type(), each.build(), each.color(), Livery.PLAIN).code()).blueprint();
            check(helper, read != null && read.build().work().form().design().equals(design) && read.build().part(PartSlot.FUEL_TANK).equals(each.build().part(PartSlot.FUEL_TANK))
                    && read.build().part(PartSlot.STEERING_WHEEL).equals(each.build().part(PartSlot.STEERING_WHEEL)), each.id() + " comes off a blueprint as it went on");
        }
        helper.succeed();
    }
}
