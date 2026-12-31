package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.cage.CageDesign;
import com.reiko.cars.cage.CageDesign.Bar;
import com.reiko.cars.cage.CageDesign.Joint;
import com.reiko.cars.cage.CageDesign.Spot;
import com.reiko.cars.cage.CageFit;
import com.reiko.cars.cage.CageMenu;
import com.reiko.cars.cage.CagePreset;
import com.reiko.cars.cage.CageRoom;
import com.reiko.cars.cage.CageShapes;
import com.reiko.cars.cage.CageTest;
import com.reiko.cars.cage.CageTest.Hit;
import com.reiko.cars.cage.CageWork;
import com.reiko.cars.cage.Pick;
import com.reiko.cars.car.CarType;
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
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.interior.Fabric;
import com.reiko.cars.network.CageMakingPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.tuning.Livery;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Roll cages somebody's bent and welded themselves: drawing them up, what they'd stand, making them, which cabins they go in, and what they do in a crash. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class CageGameTests {
    private static final String EMPTY = "empty";
    private static final CageRoom MID = CageRoom.of("m27");

    private CageGameTests() {
    }

    private static Fitted fitted(CageDesign design) {
        return Fitted.tight(CustomParts.get(CageDesign.PART).with(design));
    }

    private static String said(Component no) {
        return no == null ? "" : no.getString();
    }

    /** Any old bars, anywhere. */
    private static CageDesign any(RandomSource random) {
        List<Joint> joints = new ArrayList<>();
        List<Bar> bars = new ArrayList<>();
        int most = 2 + random.nextInt(CageDesign.MOST_JOINTS - 2);
        for (int i = 0; i < most; i++) {
            joints.add(new Joint(random.nextInt(4) == 0 ? 0 : random.nextInt(CageRoom.ACROSS + 1), random.nextInt(CageRoom.UP + 1), random.nextInt(CageRoom.ALONG + 1)));
        }
        for (int i = 1 + random.nextInt(CageDesign.MOST_BARS); i > 0; i--) {
            List<Spot> spots = new ArrayList<>();
            for (int k = 2 + random.nextInt(CageDesign.MOST_SPOTS - 1); k > 0; k--) {
                spots.add(new Spot(random.nextInt(most), random.nextBoolean()));
            }
            bars.add(new Bar(spots, random.nextBoolean(), random.nextInt(4) == 0));
        }
        CageDesign design = CageDesign.of(joints, bars);
        for (Pick pick : Pick.values()) {
            design = design.with(pick, random.nextInt(pick.most + 1));
        }
        return random.nextBoolean() ? design : design.named("No. " + random.nextInt(1000) + " é");
    }

    /** Whatever's drawn, it comes back from its code, from a tag and from the network just as it was; it weighs and costs something; and there's a shape for it, if it could be made. */
    @GameTest(template = EMPTY)
    public static void cagesComeBackFromTheirCodes(GameTestHelper helper) {
        RandomSource random = RandomSource.create(8L);
        List<CageDesign> all = new ArrayList<>(CagePreset.ALL.stream().map(CagePreset::design).toList());
        check(helper, all.size() == 12 && all.stream().distinct().count() == 12, "twelve to start from, and no two the same");
        for (int i = 0; i < 80; i++) {
            all.add(any(random));
        }
        for (CageDesign design : all) {
            String name = design.code();
            check(helper, name.length() < CageDesign.LONGEST, "it's not too long to send: " + name.length());
            check(helper, design.equals(CageDesign.of(design.code())) && design.equals(CageDesign.shared(design.share())) && design.equals(CageDesign.shared("  " + design.share() + "\n")), name + " comes back from " + design.share());
            var tag = CageDesign.CODEC.encodeStart(NbtOps.INSTANCE, design).getOrThrow();
            check(helper, design.equals(CageDesign.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow()), name + " is kept");
            ItemStack stack = CustomPartItem.stack(fitted(design));
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            ItemStack.STREAM_CODEC.encode(buf, stack);
            check(helper, design.equals(CustomPartItem.of(ItemStack.STREAM_CODEC.decode(buf)).design()), name + " is told as it is");
            CustomPart part = CustomPartItem.of(stack);
            CageTest test = design.test();
            check(helper, part.mass() > 0.0F && part.mass() < 900.0F && part.value(Grade.STOCK) > 0, name + " weighs something, and is worth something: " + part.mass() + ", " + part.value(Grade.STOCK));
            check(helper, test.armor() >= 0.0F && test.armor() < 0.4F && test.turn() >= 0.0F && test.turn() < 0.045F && test.mass > 0.0F, name + " isn't magic: " + test.armor() + ", " + test.turn());
            for (Hit hit : Hit.values()) {
                check(helper, test.guard(hit) >= 0.0F && test.guard(hit) <= 1.0F, name + " keeps off some, from " + hit + ": " + test.guard(hit));
            }
            for (float load : test.loads) {
                check(helper, load >= 0.0F && Float.isFinite(load), name + "'s bars bear something: " + load);
            }
            for (SizedIngredient material : design.materials()) {
                check(helper, material.count() > 0 && material.getItems().length > 0 && !material.getItems()[0].is(Items.BARRIER), name + " is made of things there are");
            }
            PartMesh mesh = PartMesh.of(part.shape(), CageShapes.SHOWN);
            check(helper, mesh.faces > 0 && mesh.faces < 30000, name + " has a shape: " + mesh.faces);
            for (float at : mesh.corners) {
                check(helper, Float.isFinite(at) && Math.abs(at) < 120.0F, name + " is where it ought to be: " + at);
            }
        }
        for (String nonsense : List.of("", "RCC1-", "RCC1-!!!", "RKS1-AAAA", "hello", CagePreset.FULL.design().share().substring(0, 20), "RCC1-" + "A".repeat(800))) {
            CageDesign out = CageDesign.shared(nonsense);
            check(helper, out == null || out.code().length() < CageDesign.LONGEST, "just anything's nothing much: " + nonsense);
        }
        helper.succeed();
    }

    /** Every one there is to start from can be made, in every cabin there is; nobody's in the way of it; and it's worth having. */
    @GameTest(template = EMPTY)
    public static void cagesFitEveryCabin(GameTestHelper helper) {
        check(helper, CageRoom.LIST.size() == 14, "every cabin's been measured: " + CageRoom.LIST.size());
        for (CageRoom room : CageRoom.LIST) {
            for (CagePreset preset : CagePreset.ALL) {
                CageDesign design = preset.design(room);
                CageTest test = design.test();
                check(helper, test.isSound(), preset + " can be made for " + room.id + ": " + test.faults);
                check(helper, design.room() == room && CagePreset.of(design) == preset, preset + " is still that one in " + room.id + ": " + CagePreset.of(design));
                check(helper, test.guard(Hit.ROOF) > 0.15F && test.mass < 130.0F, preset + " does something in " + room.id + ": " + test.guard(Hit.ROOF) + ", " + test.mass + " kg");
                for (float[] at : design.joints.stream().map(joint -> room.at(joint, false)).toList()) {
                    check(helper, at[0] >= 0.0F && at[0] < room.wide && at[1] >= room.floor - 0.01F && at[1] < room.eave && at[2] > 0.0F && at[2] < room.length, preset + " stays inside " + room.id + ": " + Arrays.toString(at));
                }
            }
        }
        helper.succeed();
    }

    /** More bars, thicker ones and better metal bear more; a bar across a door's what stops a door; and one that's not held to anything stops nothing. */
    @GameTest(template = EMPTY)
    public static void barsBearWhatTheyWould(GameTestHelper helper) {
        CageDesign full = CagePreset.FULL.design(MID).with(Pick.METAL, 0).with(Pick.SIZE, 2).with(Pick.WALL, 1).with(Pick.GUSSETS, 0);
        CageDesign half = CagePreset.HALF.design(MID).with(Pick.METAL, 0).with(Pick.SIZE, 2).with(Pick.WALL, 1).with(Pick.GUSSETS, 0);
        check(helper, full.test().guard() > half.test().guard() + 0.05F && full.test().mass > half.test().mass, "a whole one's better than half of one, and heavier: " + full.test().guard() + ", " + half.test().guard());
        for (Pick pick : List.of(Pick.SIZE, Pick.WALL)) {
            CageTest thin = full.with(pick, 0).test();
            CageTest thick = full.with(pick, pick.most).test();
            check(helper, thick.guard() > thin.guard() + 0.05F && thick.mass > thin.mass * 1.2F, pick + " counts: " + thin.guard() + " at " + thin.mass + ", " + thick.guard() + " at " + thick.mass);
        }
        CageTest steel = full.test();
        CageTest chromoly = full.with(Pick.METAL, 1).test();
        CageTest alloy = full.with(Pick.METAL, 2).test();
        check(helper, chromoly.guard() > steel.guard() && steel.guard() > alloy.guard() && alloy.mass < steel.mass * 0.6F, "so does the metal: " + chromoly.guard() + ", " + steel.guard() + ", " + alloy.guard());
        // Without anything across the doors.
        CageRoom room = full.room();
        List<Bar> open = full.bars.stream().filter(bar -> !(full.isPair(bar) && bar.spots().stream().allMatch(spot -> room.at(full.joints.get(spot.joint()), false)[1] < room.belt - 0.5F)
                && Math.abs(room.at(full.joints.get(bar.first().joint()), false)[2] - room.at(full.joints.get(bar.last().joint()), false)[2]) > 4.0F)).toList();
        CageTest without = full.with(full.joints, open).test();
        check(helper, open.size() < full.bars.size() && without.isSound(), "there's something across them: " + full.bars.size() + ", " + open.size() + " " + without.faults);
        check(helper, without.guard(Hit.SIDE) < full.test().guard(Hit.SIDE) - 0.05F, "and that's what keeps a car out of them: " + full.test().guard(Hit.SIDE) + ", then " + without.guard(Hit.SIDE));
        // One in the middle of nowhere.
        List<Joint> joints = new ArrayList<>(full.joints);
        joints.add(new Joint(20, 60, 60));
        joints.add(new Joint(20, 60, 50));
        List<Bar> bars = new ArrayList<>(full.bars);
        bars.add(new Bar(List.of(new Spot(joints.size() - 2, false), new Spot(joints.size() - 1, false)), true, true));
        CageTest loose = full.with(joints, bars).test();
        check(helper, !loose.isSound() && loose.faults.stream().anyMatch(fault -> fault.what() == CageTest.Fault.What.LOOSE), "it's not joined to anything: " + loose.faults);
        check(helper, !CageDesign.EMPTY.test().isSound() && CageDesign.EMPTY.test().faults.getFirst().what() == CageTest.Fault.What.EMPTY, "nothing's nothing");
        // And one right through the driver.
        CageDesign through = CageDesign.of(List.of(new Joint(32, 20, 8), new Joint(32, 34, 8), new Joint(32, 34, 40), new Joint(32, 0, 40)),
                List.of(new Bar(List.of(new Spot(3, false), new Spot(2, false), new Spot(2, true), new Spot(3, true)), false, true), new Bar(List.of(new Spot(0, false), new Spot(2, true)), true, true))).in(MID);
        check(helper, !through.test().isSound(), "there's somebody there: " + through.test().faults);
        // A crash from the right's as bad as one from the left, when it's the same on both sides.
        check(helper, Hit.at(0.0) == Hit.FRONT && Hit.at(Math.PI) == Hit.REAR && Hit.at(Math.PI / 2.0) == Hit.SIDE && Hit.at(-Math.PI / 2.0) == Hit.SIDE, "it matters where it comes from");
        helper.succeed();
    }

    /** Whatever's welded to a bar stays welded to it when that's pulled about. */
    @GameTest(template = EMPTY)
    public static void barsGoAlongWithWhatTheyreWeldedTo(GameTestHelper helper) {
        // A hoop, with a bar across it from halfway up one side to halfway up the other.
        CageDesign hoop = CageDesign.of(List.of(new Joint(32, 0, 32), new Joint(32, 64, 32), new Joint(32, 32, 32)),
                List.of(new Bar(List.of(new Spot(0, false), new Spot(1, false), new Spot(1, true), new Spot(0, true)), false, false), new Bar(List.of(new Spot(2, false), new Spot(2, true)), true, false))).in(MID);
        check(helper, hoop.test().isSound() && hoop.test().faults.stream().noneMatch(fault -> fault.what() == CageTest.Fault.What.HANGING), "it's on it to start with: " + hoop.test().faults);
        CageDesign leant = hoop.moved(1, new Joint(32, 64, 48));
        float[] was = MID.at(hoop.joints.get(2), false);
        float[] now = MID.at(leant.joints.get(2), false);
        check(helper, leant.joints.get(1).along() == 48 && now[2] > was[2] + 1.0F, "it's leant back with it: from " + was[2] + " to " + now[2]);
        check(helper, leant.test().isSound() && leant.test().faults.stream().noneMatch(fault -> fault.what() == CageTest.Fault.What.HANGING), "and it's still on it: " + leant.test().faults);
        CageDesign alone = hoop.with(List.of(hoop.joints.get(0), new Joint(32, 64, 48), hoop.joints.get(2)), hoop.bars);
        check(helper, !alone.joints.get(2).equals(leant.joints.get(2)), "it wouldn't be, by itself");
        check(helper, hoop.moved(1, hoop.joints.get(1)).equals(hoop), "nothing's moved if it's put back");
        // A bend that's pulled into one side of the hoop is in the other as well, wherever that is: so it's still the one hoop.
        for (int piece = 1; piece < 4; piece++) {
            for (boolean left : new boolean[] {false, true}) {
                CageDesign bent = hoop.bent(0, piece, new Joint(piece == 2 ? 12 : 30, piece == 2 ? 60 : 20, 28), left);
                check(helper, bent.bars.size() == 2 && bent.isOwnOther(bent.bars.getFirst()) && bent.bars.getFirst().spots().size() == 6, "still one hoop, bent at " + piece + ", " + left + ": " + bent.bars);
            }
        }
        CageDesign peak = hoop.bent(0, 2, new Joint(0, 60, 32), false);
        check(helper, peak.isOwnOther(peak.bars.getFirst()) && peak.bars.getFirst().spots().size() == 5 && peak.isKeptInTheMiddle(peak.bars.getFirst().spots().get(2).joint()) && !hoop.isKeptInTheMiddle(1), "and one in the middle's just the one");
        CageDesign full = peak;
        for (int i = 0; full != null && i < 6; i++) {
            full = full.bent(0, 1, new Joint(31, 5 + i, 32), false);
        }
        check(helper, full == null, "there's an end to it");
        helper.succeed();
    }

    // ---- making them ----

    /** What somebody'd do who knew what they were doing, but for how much their hands shake. */
    private static byte[] make(CageDesign design, float shaky) {
        CageWork work = new CageWork(design);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        while (!work.isOver() && work.steps() < CageWork.LONGEST) {
            int input = work.expert(shaky);
            work.step(input);
            out.write(input);
        }
        return out.toByteArray();
    }

    /** The same moves come to the same thing on either side; a careful hand's worth more than a careless one; and just anything's worth next to nothing. */
    @GameTest(template = EMPTY)
    public static void cagesAreAsGoodAsTheHand(GameTestHelper helper) {
        RandomSource random = RandomSource.create(9L);
        for (CagePreset preset : CagePreset.ALL) {
            for (CageRoom room : List.of(MID, CageRoom.of("c19"), CageRoom.of("h25"))) {
                CageDesign design = preset.design(room);
                byte[] careful = make(design, 0.0F);
                CageWork work = CageWork.of(design, careful);
                check(helper, work.isOver() && work.score() >= 90 && work.verdict().equals("good") && careful.length < 1600, preset + " with care: " + work.score() + " " + work.verdict() + " in " + careful.length);
                check(helper, CageWork.of(design, careful).score() == work.score(), "the same again");
                CageWork shaky = CageWork.of(design, make(design, 0.8F));
                check(helper, shaky.score() < work.score() - 15 && !shaky.verdict().equals("good"), preset + " with shaking hands: " + shaky.score() + " " + shaky.verdict());
                byte[] nonsense = new byte[CageWork.LONGEST];
                for (int at = 0; at < nonsense.length; at++) {
                    nonsense[at] = (byte) random.nextInt(256);
                }
                check(helper, CageWork.of(design, nonsense).score() < 55 && CageWork.of(design, new byte[0]).score() <= 10, preset + " made of just anything: " + CageWork.of(design, nonsense).score());
                CageWork half = CageWork.of(design, Arrays.copyOf(careful, 80));
                check(helper, half.score() < 40 && half.isUsed() && half.verdict().equals("unfinished"), preset + " left at the start: " + half.score() + " " + half.verdict());
            }
        }
        helper.succeed();
    }

    private static List<ItemStack> carried(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    private static void pay(ServerPlayer player, List<SizedIngredient> materials) {
        for (SizedIngredient material : materials) {
            player.getInventory().add(material.getItems()[0].copyWithCount(material.count()));
        }
    }

    private static CageMenu open(GameTestHelper helper, ServerPlayer player) {
        player.setGameMode(GameType.SURVIVAL);
        BlockPos at = new BlockPos(3, 2, 3);
        helper.setBlock(at.below(), Blocks.STONE);
        helper.setBlock(at, ModBlocks.CAGE_BENCH.get());
        player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        CageMenu menu = CageMenu.create(6, player, helper.absolutePos(at));
        player.containerMenu = menu;
        return menu;
    }

    /** From a drawing to something with a name on it: paid for, given back if it's thought better of, and gone once the saw's been at it. */
    @GameTest(template = EMPTY)
    public static void makesCages(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CageDesign design = CagePreset.RALLY.design(MID);
            CageMenu menu = open(helper, player);
            check(helper, menu.stillValid(player) && !menu.start(design, true), "it's not made of nothing");
            pay(player, design.materials());
            check(helper, menu.canMake(design), "that's all it takes");
            menu.act(player, new CageMakingPayload(CageMakingPayload.START, design, true, new byte[0]));
            check(helper, carried(player).isEmpty() && !menu.start(design, true), "it's on the bench: " + carried(player));
            menu.act(player, new CageMakingPayload(CageMakingPayload.STOP, design, true, new byte[0]));
            check(helper, menu.canMake(design), "and back off it");
            menu.start(design, true);
            menu.act(player, new CageMakingPayload(CageMakingPayload.USED, design, true, new byte[0]));
            menu.act(player, new CageMakingPayload(CageMakingPayload.STOP, design, true, new byte[0]));
            check(helper, carried(player).isEmpty() && menu.times() == 0, "what's been bent is gone");
            // All in a moment, it can't have been done well.
            byte[] trace = make(design, 0.0F);
            pay(player, design.materials());
            menu.start(design, true);
            menu.done(trace);
            check(helper, menu.times() == 1 && menu.result() < 50 && !AdvancementGameTests.earned(player, "dead_square") && AdvancementGameTests.earned(player, "raising_the_bar"), "done in no time: " + menu.result());
            player.getInventory().clearContent();
            pay(player, design.materials());
            check(helper, menu.start(design, true), "again");
            menu.waited(trace.length);
            menu.done(trace);
            ItemStack made = carried(player).getFirst();
            check(helper, carried(player).size() == 1 && design.equals(CustomPartItem.of(made).design()), "one of them, to the drawing: " + made);
            check(helper, CustomPartItem.craft(made).level() == Workmanship.GOOD && CustomPartItem.craft(made).maker().equals(player.getGameProfile().getName()), "with a name on: " + CustomPartItem.craft(made));
            check(helper, menu.result() >= 95 && menu.times() == 2 && AdvancementGameTests.earned(player, "dead_square") && AdvancementGameTests.earned(player, "all_four_sides") && !AdvancementGameTests.earned(player, "light_and_strong"),
                    "as good as anybody makes them: " + menu.result());
            // One that can't be made isn't.
            pay(player, design.materials());
            check(helper, !menu.canMake(CageDesign.EMPTY) && !menu.start(design.with(design.joints, List.of()), true), "nobody makes nothing");
            // A lighter one, that nobody says who made.
            CageDesign light = light();
            check(helper, light != null, "there's a light one that's strong");
            player.getInventory().clearContent();
            pay(player, light.materials());
            menu.start(light, false);
            menu.done(new byte[0]);
            check(helper, CustomPartItem.craft(carried(player).getFirst()).maker().isEmpty() && AdvancementGameTests.earned(player, "light_and_strong"), "it doesn't take a good one to have drawn a light one");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** One of those there are to start from that's under the weight it takes, and strong enough: if there weren't one, it'd be a lot to ask. */
    private static CageDesign light() {
        for (CagePreset preset : CagePreset.ALL) {
            for (CageRoom room : CageRoom.LIST) {
                for (int metal = 1; metal < 3; metal++) {
                    for (int size = 0; size <= Pick.SIZE.most; size++) {
                        for (int wall = 0; wall <= Pick.WALL.most; wall++) {
                            CageDesign design = preset.design(room).with(Pick.METAL, metal).with(Pick.SIZE, size).with(Pick.WALL, wall);
                            if (design.test().isSound() && design.test().mass <= CageMenu.LIGHT && design.test().guard() >= CageMenu.STRONG) {
                                return design;
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    // ---- in a car ----

    /** They go in every custom car, truck and bus, right where a ready-made one would, inside of it; and in nothing else. */
    @GameTest(template = EMPTY)
    public static void cagesGoWhereOthersDo(GameTestHelper helper) {
        int cars = 0;
        for (CarType type : CarType.values()) {
            if (!type.isCustom()) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            Build whole = Examples.of(type).without(PartSlot.ROLL_CAGE);
            CageRoom room = CageRoom.of(frame);
            if (room == null) {
                Fitted made = fitted(CagePreset.FULL.design(MID));
                check(helper, !frame.has(PartSlot.ROLL_CAGE) || !frame.takes(PartSlot.ROLL_CAGE, made.part()) || Assembly.refusal(frame, whole, PartSlot.ROLL_CAGE, made) != null, type.id() + " has no use for one");
                continue;
            }
            for (CagePreset preset : List.of(CagePreset.FULL, CagePreset.RALLY, CagePreset.SHOW)) {
                Fitted made = fitted(preset.design(room));
                Component no = Assembly.refusal(frame, whole, PartSlot.ROLL_CAGE, made);
                check(helper, no == null && frame.takes(PartSlot.ROLL_CAGE, made.part()), type.id() + " takes " + preset + ": " + said(no));
                Build build = whole.with(PartSlot.ROLL_CAGE, made);
                List<Layout.Piece> pieces = Layout.of(frame, build).pieces(PartSlot.ROLL_CAGE, made.part());
                check(helper, pieces.size() == 1 && pieces.getFirst().mesh.faces > 60, "there's one in a " + type.id() + ": " + pieces.size());
                BuildStats stats = new BuildStats(frame, build);
                BuildStats without = new BuildStats(frame, whole);
                check(helper, stats.problems.equals(without.problems) && stats.cage != null && stats.cage.measured() && without.cage == null, type.id() + " drives with it: " + stats.problems);
                check(helper, stats.crashShare < without.crashShare || without.crashShare <= 0.35, type.id() + " is safer for it: " + without.crashShare + ", now " + stats.crashShare);
                check(helper, stats.mass > without.mass, type.id() + " is heavier for it");
                cars++;
            }
        }
        check(helper, cars > 60, "they go in that many: " + cars);
        helper.succeed();
    }

    /** One that was bent for another cabin's a little weaker, or doesn't go in at all if there'd be a bar through somebody. */
    @GameTest(template = EMPTY)
    public static void cagesFitBestWhereTheyWereMeasured(GameTestHelper helper) {
        FrameKind frame = FrameKind.of(CarType.MIDSIZE_FRAME);
        Build whole = Examples.of(CarType.MIDSIZE_FRAME).without(PartSlot.ROLL_CAGE);
        CageDesign own = CagePreset.FULL.design(MID);
        CageDesign other = own.in(CageRoom.of("l29"));
        CageFit fits = CageFit.of(frame, fitted(own));
        CageFit sleeved = CageFit.of(frame, fitted(other));
        check(helper, fits.measured() && !sleeved.measured() && sleeved.goesIn(), "one of them's been measured for it");
        check(helper, Math.abs(sleeved.armor() - fits.armor() * CageFit.SLEEVED) < 0.001F, "and that's worth something: " + fits.armor() + ", " + sleeved.armor());
        int no = 0;
        for (CagePreset preset : CagePreset.ALL) {
            for (CageRoom room : CageRoom.LIST) {
                Fitted made = fitted(preset.design(room));
                boolean goes = CageFit.of(frame, made).goesIn();
                check(helper, goes == (Assembly.refusal(frame, whole, PartSlot.ROLL_CAGE, made) == null), preset + " from " + room.id + ": " + goes);
                no += goes ? 0 : 1;
            }
        }
        // (Everything's drawn by where it is in the cabin, so nearly all of them go in nearly anything.)
        check(helper, no < 24, "not many are turned away: " + no);
        // One right through the driver never gets as far as a car.
        CageDesign through = own.moved(own.bars.getFirst().first().joint(), new Joint(18, 40, 26));
        Component refused = Assembly.refusal(frame, whole, PartSlot.ROLL_CAGE, fitted(through));
        check(helper, through.test().isSound() || refused != null && refused.getContents() instanceof TranslatableContents words && words.getKey().equals("custom.reikocars.cage_through"), "not through somebody: " + said(refused));
        helper.succeed();
    }

    private static CustomCar with(GameTestHelper helper, CageDesign design) {
        CustomCar car = (CustomCar) CarGameTests.car(helper, CarType.MIDSIZE_FRAME);
        Build whole = Examples.of(CarType.MIDSIZE_FRAME).without(PartSlot.ROLL_CAGE);
        car.setBuild(design == null ? whole : whole.with(PartSlot.ROLL_CAGE, fitted(design)));
        return car;
    }

    /** Which side it's hit on matters: bars across the doors keep a door from coming in, and do little for the front. And what's bare is hard on a head. */
    @GameTest(template = EMPTY)
    public static void cagesKeepOffWhatTheyreInTheWayOf(GameTestHelper helper) {
        CageDesign bar = CagePreset.ROLL_BAR.design(MID);
        CageDesign rally = CagePreset.RALLY.design(MID);
        double[] angles = {0.0, Mth.HALF_PI, Mth.PI, -Mth.HALF_PI};
        CustomCar none = with(helper, null);
        CustomCar little = with(helper, bar);
        CustomCar much = with(helper, rally);
        for (double angle : angles) {
            Hit hit = Hit.at(angle);
            double a = none.stats().crashShare(angle);
            double b = little.stats().crashShare(angle);
            double c = much.stats().crashShare(angle);
            check(helper, a == none.stats().crashShare && b <= a && c < b, "more of a cage lets less of it through, from " + hit + ": " + a + ", " + b + ", " + c);
            check(helper, rally.test().guard(hit) > bar.test().guard(hit), "it says so: " + hit);
        }
        // What the car makes of it.
        none.crash(1.0, Mth.HALF_PI);
        much.crash(1.0, Mth.HALF_PI);
        check(helper, much.condition().damage().left() < none.condition().damage().left() - 0.03F, "and it shows: " + none.condition().damage().left() + ", " + much.condition().damage().left());
        check(helper, CageFit.of(FrameKind.of(CarType.MIDSIZE_FRAME), fitted(rally.padded(Pick.ALL_OVER, Fabric.CLOTH, 0x26272B, 0xD8322E))).bump() < CageFit.of(FrameKind.of(CarType.MIDSIZE_FRAME), fitted(rally.with(Pick.PADS, 0))).bump(),
                "padding's kinder to a head");
        // A ready-made one's just as good all round as it was.
        Build ready = Examples.of(CarType.MIDSIZE_FRAME).with(PartSlot.ROLL_CAGE, Fitted.tight(CustomParts.ALL.stream().filter(part -> part.kind() == PartSlot.ROLL_CAGE.kind && !part.isHandmade()).findFirst().orElseThrow()));
        BuildStats stats = new BuildStats(FrameKind.of(CarType.MIDSIZE_FRAME), ready);
        check(helper, stats.cage == null && stats.crashShare(0.0) == stats.crashShare && stats.crashShare(Mth.HALF_PI) == stats.crashShare, "ready-made ones are the same all round");
        none.discard();
        little.discard();
        much.discard();
        helper.succeed();
    }

    /** Whoever's behind good bars in a hard crash, and lives, gets told so. */
    @GameTest(template = EMPTY)
    public static void cagesSavePeople(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CustomCar car = with(helper, CagePreset.RALLY.design(MID));
            player.startRiding(car, true);
            check(helper, car.stats().cage.guard(Hit.FRONT) >= 0.6F && !AdvancementGameTests.earned(player, "cage_match"), "it's a good one: " + car.stats().cage.guard(Hit.FRONT));
            car.crash(0.5, 0.0);
            check(helper, !AdvancementGameTests.earned(player, "cage_match"), "that wasn't hard");
            player.setHealth(player.getMaxHealth());
            player.invulnerableTime = 0;
            car.crash(1.0, 0.0);
            check(helper, player.isAlive() && AdvancementGameTests.earned(player, "cage_match"), "that was: " + player.getHealth() + " left");
            player.stopRiding();
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** The three finished cars are whole, and have the cages their names say. */
    @GameTest(template = EMPTY)
    public static void theCarsWithCagesAreAllThere(GameTestHelper helper) {
        check(helper, Examples.caged().size() == 3, "three of them");
        for (Examples.Wild each : Examples.caged()) {
            FrameKind frame = com.reiko.cars.plan.Planner.frame(each.type(), each.build());
            BuildStats stats = new BuildStats(frame, each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            check(helper, stats.cage != null && stats.cage.measured() && stats.cage.goesIn(), each.id() + " has one of its own, for its own cabin");
            Blueprint plan = new Blueprint("", "", each.type(), each.build(), 0xFF0000, Livery.PLAIN);
            check(helper, plan.code().length() < Blueprint.LONGEST_CODE / 2 && plan.equals(Blueprint.read(plan.code()).blueprint()), each.id() + "'s blueprint has it just as it is, in " + plan.code().length() + " letters");
            PlannerGameTests.checkOrder(helper, each.type(), each.build());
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
    public static void cagesHaveWordsAndRecipes(GameTestHelper helper) throws java.io.IOException {
        JsonObject words;
        try (var in = new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)) {
            words = JsonParser.parseReader(in).getAsJsonObject();
        }
        List<String> keys = new ArrayList<>(List.of("container.reikocars.cage_bench", "block.reikocars.cage_bench", "jei.reikocars.about.cage_bench", "jei.reikocars.about.cage_handmade", "custom.reikocars.cage_through",
                "cage.reikocars.named", "item.reikocars.cage_handmade"));
        for (CagePreset preset : CagePreset.ALL) {
            words(preset.displayName(), keys);
            CustomPart part = CustomParts.get(CageDesign.PART).with(preset.design());
            words(part.displayName(), keys);
            words(preset.design().named("Any").displayName(), keys);
            PartText.stats(part, Grade.STOCK).forEach(line -> words(line, keys));
        }
        for (CageRoom room : CageRoom.LIST) {
            words(room.displayName(), keys);
        }
        String screen = "gui.reikocars.cages.";
        for (Pick pick : Pick.values()) {
            words(pick.displayName(), keys);
            for (int i = 0; i <= Math.min(pick.most, CageRoom.LIST.size() - 1); i++) {
                words(pick.say(i), keys);
            }
            keys.add(screen + "row." + pick.id() + ".hint");
        }
        for (Hit hit : Hit.values()) {
            words(hit.displayName(), keys);
            keys.add(screen + "guard." + hit.id() + ".hint");
        }
        for (CageTest.Fault.What what : CageTest.Fault.What.values()) {
            words(new CageTest.Fault(what, -1, -1).displayName(), keys);
        }
        for (String verdict : List.of("good", "slipped", "over", "under", "slant", "grabbed", "rubbed", "thin", "burnt", "crooked", "unfinished")) {
            keys.add(screen + "verdict." + verdict);
        }
        for (String key : List.of("make", "again", "back", "leave", "signed", "unsigned", "sign.hint", "copy", "copy.hint", "copied", "paste", "pasted", "no_code", "undo", "undo.hint", "own", "preset.hint", "name", "name.hint", "percent", "carried", "full",
                "full.bends", "figures", "figures.car", "page.bars", "page.finish", "look.free", "look.side", "look.top", "look.front", "look.hint", "tool.move", "tool.move.hint", "tool.move.joint", "tool.move.bar", "tool.bar", "tool.bar.hint",
                "tool.bar.joint", "tool.bar.bar", "tool.erase", "tool.erase.hint", "tool.erase.joint", "tool.erase.bar", "view.move", "view.bar", "view.erase", "row.bar", "row.bar.hint", "row.sides", "row.sides.hint", "row.cabin.near", "bar.main",
                "bar.brace", "sides.both", "sides.one", "sides.across", "is.foot", "is.bend", "is.joint", "load", "load.bends", "metal.steel.hint", "metal.chromoly.hint", "metal.alloy.hint", "stage.bend", "stage.notch", "stage.weld", "then", "bend.of",
                "notch.of", "weld.of", "degrees", "wanted", "is", "now", "square", "say.slide", "say.slide_good", "say.pump", "say.pump_springs", "say.pumping", "say.pump_let_good", "say.pump_again_more", "say.bend_good", "say.bend_over_bad",
                "say.bend_short_more", "say.slant", "say.slant_good", "say.notch_good", "say.notch_slant_more", "say.saw", "say.sawing_good", "say.saw_hard_bad", "say.saw_grab_bad", "say.weld", "say.welding", "say.weld_let_good", "say.weld_burns_bad",
                "say.weld_next", "say.weld_pulled_more")) {
            keys.add(screen + key);
        }
        for (String sound : List.of("pump", "creak", "saw", "grab", "weld", "clink")) {
            keys.add("subtitles.reikocars.cages." + sound);
        }
        for (Examples.Wild each : Examples.caged()) {
            keys.add("plan.reikocars.idea." + each.id());
        }
        List<String> missing = keys.stream().distinct().filter(key -> key.contains("reikocars") && !words.has(key)).toList();
        check(helper, missing.isEmpty(), "there are words for all of it: " + missing);
        var recipe = helper.getLevel().getRecipeManager().byKey(ReikoCars.id("cage_bench"));
        check(helper, recipe.isPresent() && !recipe.get().value().getResultItem(helper.getLevel().registryAccess()).isEmpty(), "there's a recipe for the bench");
        check(helper, ModBlocks.CAGE_BENCH.get().defaultBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE), "it's dug up with a pickaxe");
        helper.succeed();
    }
}
