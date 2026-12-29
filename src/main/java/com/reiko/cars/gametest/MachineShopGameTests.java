package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.EngineStandBlock;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartRecipe;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartsBenchMenu;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.machining.Blank;
import com.reiko.cars.machining.Cutting;
import com.reiko.cars.machining.Machine;
import com.reiko.cars.machining.MachineBlock;
import com.reiko.cars.machining.MachineBlockEntity;
import com.reiko.cars.machining.MachineMenu;
import com.reiko.cars.machining.Machinists;
import com.reiko.cars.machining.Operation;
import com.reiko.cars.machining.Rank;
import com.reiko.cars.network.MachiningPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The machine shop: blanks from the Parts Bench, cut by hand on the Lathe and Milling Machine, and signed. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class MachineShopGameTests {
    private static final String EMPTY = "empty";
    /** Long enough for any cut, and for any line, in ticks. */
    private static final int A_CUT = 80;
    private static final int A_LINE = 170;

    private MachineShopGameTests() {
    }

    private static CustomPart part(String id) {
        return CustomParts.get(id);
    }

    /** Puts a machine down with its main block at {@code at}, on some floor. */
    private static MachineBlockEntity machine(GameTestHelper helper, Machine machine, BlockPos at, Direction facing) {
        for (BlockPos pos : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(1, -1, 1))) {
            helper.setBlock(pos, Blocks.STONE);
        }
        MachineBlock block = (machine == Machine.LATHE ? ModBlocks.LATHE : ModBlocks.MILLING_MACHINE).get();
        BlockState state = block.defaultBlockState().setValue(MachineBlock.FACING, facing);
        helper.setBlock(at, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(at), state, null, ItemStack.EMPTY);
        return (MachineBlockEntity) helper.getBlockEntity(at);
    }

    private static byte[] along(float[] line, float off) {
        byte[] trace = new byte[line.length];
        for (int i = 0; i < line.length; i++) {
            trace[i] = Cutting.pack(line[i] + off);
        }
        return trace;
    }

    /** Everything that can be made by hand has two or three steps, on the machines there are; and nothing else has a blank. */
    @GameTest(template = EMPTY)
    public static void everyGradedPartCanBeMadeByHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            int made = 0;
            Set<Machine> both = new HashSet<>();
            for (CustomPart part : CustomParts.ALL) {
                if (!Operation.makes(part)) {
                    check(helper, !part.kind().graded || part.kind() == PartKind.ENGINE, part.id() + " ought to be made by hand");
                    continue;
                }
                made++;
                List<Operation> steps = Operation.of(part);
                check(helper, steps.size() >= 2 && steps.size() <= 3, part.id() + " takes " + steps.size() + " steps");
                steps.forEach(step -> both.add(step.machine()));
                Blank blank = Blank.of(Blank.stack(part, Grade.RACE));
                check(helper, blank != null && blank.next().equals(steps.getFirst()) && blank.isFor(player.getUUID()), part.id() + " starts at its first step");
                check(helper, Blank.CODEC.encodeStart(NbtOps.INSTANCE, blank).flatMap(tag -> Blank.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow().equals(blank),
                        part.id() + "'s blank saves");
            }
            check(helper, made > 60 && both.size() == 2, made + " parts can be made by hand, on both machines");
            // The bench makes blanks for just those, out of what the part itself takes.
            List<net.minecraft.world.item.crafting.RecipeHolder<PartRecipe>> recipes = new PartsBenchMenu(1, player.getInventory()).recipes();
            player.setGameMode(GameType.SURVIVAL);
            for (int i = 0; i < recipes.size(); i++) {
                PartRecipe recipe = recipes.get(i).value();
                CustomPart part = CustomPartItem.of(recipe.result(Grade.SPORT));
                boolean can = part != null && Operation.makes(part);
                check(helper, PartsBenchMenu.hasBlank(recipe, Grade.SPORT) == can && !PartsBenchMenu.hasBlank(recipe, Grade.JUNK), recipes.get(i).id() + " has a blank");
                player.getInventory().clearContent();
                for (var material : recipe.materials(Grade.SPORT)) {
                    player.getInventory().add(material.getItems()[0].copyWithCount(material.count()));
                }
                if (material(recipe) > 64) {
                    continue; // (more than fits the way it's handed out here)
                }
                PartsBenchMenu menu = new PartsBenchMenu(1, player.getInventory());
                check(helper, menu.clickMenuButton(player, PartsBenchMenu.blankButton(i, Grade.SPORT, false)) == can, recipes.get(i).id() + " makes a blank, or doesn't");
                if (can) {
                    List<ItemStack> left = player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList();
                    check(helper, left.size() == 1 && Blank.of(left.getFirst()) != null && Blank.of(left.getFirst()).equals(new Blank(part, Grade.SPORT)),
                            "a blank for a " + part.id() + ", and nothing left over: " + left);
                }
            }
        });
        leave(helper, player);
        helper.succeed();
    }

    private static int material(PartRecipe recipe) {
        return recipe.materials(Grade.SPORT).stream().mapToInt(net.neoforged.neoforge.common.crafting.SizedIngredient::count).max().orElse(0);
    }

    /** Close to size scores well and far from it doesn't, whoever's cutting; and there's always a line that can be followed. */
    @GameTest(template = EMPTY)
    public static void closerScoresBetter(GameTestHelper helper) {
        for (Grade grade : List.of(Grade.STOCK, Grade.SPORT, Grade.RACE)) {
            for (Rank rank : Rank.values()) {
                float pace = Cutting.pace(grade, rank);
                for (long seed = 0; seed < 20; seed++) {
                    float size = Cutting.oversize(seed);
                    int time = Cutting.time(size, pace);
                    check(helper, time > 800 && time < Cutting.LONGEST - 500, "it takes " + time + " ms to cut it in one go");
                    check(helper, Cutting.sizeScore(size - Cutting.depth(time, pace), grade) >= 98, "right on time is right on size");
                    check(helper, Cutting.depth(time + 50, pace) > Cutting.depth(time, pace) && Cutting.depth(-5, pace) == 0.0F, "longer cuts deeper");
                }
            }
            check(helper, Cutting.sizeScore(0.0F, grade) == 100 && Cutting.sizeScore(3.0F, grade) < 80 && Cutting.sizeScore(-3.0F, grade) < Cutting.sizeScore(3.0F, grade)
                    && Cutting.sizeScore(-30.0F, grade) == 0 && Cutting.sizeScore(30.0F, grade) == 0, grade + ": too much off is worse than too little");
            check(helper, Cutting.sizeScore(2.0F, grade) <= Cutting.sizeScore(2.0F, Grade.STOCK), grade + " leaves no more room than stock");
        }
        for (Operation.Look look : Operation.Look.values()) {
            if (!look.traced) {
                continue;
            }
            for (long seed = 0; seed < 50; seed++) {
                float[] line = Cutting.line(seed, look);
                float steepest = 0.0F;
                float least = 2.0F;
                float most = -2.0F;
                for (int i = 0; i < line.length; i++) {
                    least = Math.min(least, line[i]);
                    most = Math.max(most, line[i]);
                    steepest = i == 0 ? 0.0F : Math.max(steepest, Math.abs(line[i] - line[i - 1]));
                }
                check(helper, least > -1.05F && most < 1.05F && most - least > 0.35F, look + " " + seed + " goes from " + least + " to " + most);
                // A race part's line goes by in 6 seconds or so, and the cutter does 3.6 units a second.
                float needed = steepest * (Cutting.POINTS - 1) / Cutting.travel(Cutting.pace(Grade.RACE, Rank.APPRENTICE));
                check(helper, needed < 3.4F, look + " " + seed + " can be kept up with: " + needed);
                check(helper, Cutting.lineScore(line, along(line, 0.0F), Grade.RACE) == 100, look + " followed exactly");
                check(helper, Cutting.lineScore(line, along(line, 0.1F), Grade.STOCK) < 75 && Cutting.lineScore(line, along(line, 0.3F), Grade.STOCK) == 0, look + " followed badly");
                check(helper, Cutting.lineScore(line, new byte[0], Grade.STOCK) == 0, look + " not followed at all");
            }
        }
        helper.succeed();
    }

    // (These two go by the real clock too, so they're in a batch of their own, away from tests that hold the server up for seconds.)
    /** A set of pistons from blank to car: turned, grooved and milled, held to what a beginner can do, signed, and fitted. */
    @GameTest(template = EMPTY, timeoutTicks = 700, batch = "lathe")
    public static void makesAPartByHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        Runnable away = () -> leave(helper, player);
        MachineBlockEntity lathe = machine(helper, Machine.LATHE, new BlockPos(2, 2, 2), Direction.NORTH);
        MachineBlockEntity mill = machine(helper, Machine.MILL, new BlockPos(5, 2, 5), Direction.WEST);
        player.moveTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(3.5, 2.0, 3.5)));
        CustomPart pistons = part("pistons_forged");
        String name = player.getGameProfile().getName();
        ItemStack[] work = {Blank.stack(pistons, Grade.SPORT).copyWithCount(5)};
        float pace = Cutting.pace(Grade.SPORT, Rank.APPRENTICE);
        run(helper, away, () -> {
            check(helper, mill.refusal(work[0], player) != null && lathe.refusal(work[0], player) == null, "it's turned first");
            lathe.put(work[0]);
            check(helper, work[0].getCount() == 1 && lathe.work().getCount() == 4 && lathe.step().id().equals("skirts"), "four at a time go on");
            player.containerMenu = MachineMenu.create(7, player, lathe);
            check(helper, lathe.isOn() && lathe.busy(player) == null, "it's running, for whoever's at it");
            act(player, MachiningPayload.FEED, 0);
            check(helper, lathe.doing() == MachineBlockEntity.Doing.CUTTING && !lathe.follow(player), "cutting");
        });
        helper.startSequence()
                .thenExecuteAfter(A_CUT, () -> run(helper, away, () -> {
                    // A cut that leaves 6 thou, and one that takes them off.
                    act(player, MachiningPayload.CUT, Cutting.time(lathe.left() - 6.0F, pace));
                    check(helper, lathe.cuts() == 1 && lathe.left() > 5.0F && lathe.left() < 6.1F, "nearly there: " + lathe.left());
                    act(player, MachiningPayload.FEED, 0);
                }))
                .thenExecuteAfter(A_CUT, () -> run(helper, away, () -> {
                    act(player, MachiningPayload.CUT, Cutting.time(lathe.left() - 0.05F, pace));
                    act(player, MachiningPayload.DONE, 0);
                    Blank blank = lathe.blank();
                    check(helper, blank.scores().size() == 1 && blank.scores().getFirst() >= 97 && blank.maker().orElseThrow().equals(player.getUUID()) && blank.name().equals(name),
                            "turned to size: " + blank);
                    check(helper, lathe.step().id().equals("grooves") && lathe.cuts() == 0, "the grooves come next, on the lathe too");
                    act(player, MachiningPayload.FEED, 0);
                    check(helper, lathe.doing() == MachineBlockEntity.Doing.NOTHING, "they're not cut to size");
                    act(player, MachiningPayload.FOLLOW, 0);
                }))
                .thenExecuteAfter(A_LINE, () -> run(helper, away, () -> {
                    float[] line = Cutting.line(lathe.seed(), Operation.Look.TEETH);
                    ((MachineMenu) player.containerMenu).act(player, new MachiningPayload(MachiningPayload.FOLLOWED, 0, along(line, 0.0F), ""));
                    check(helper, lathe.blank().scores().size() == 2 && lathe.blank().scores().getLast() == 100 && lathe.step() == null && !lathe.isOn(),
                            "grooved, and done with on the lathe: " + lathe.blank());
                    act(player, MachiningPayload.TAKE_OFF, 0);
                    int slot = player.getInventory().findSlotMatchingItem(player.getInventory().items.stream().filter(stack -> stack.getCount() == 4).findFirst().orElseThrow());
                    player.containerMenu = MachineMenu.create(8, player, mill);
                    act(player, MachiningPayload.PUT_ON, slot);
                    check(helper, lathe.work().isEmpty() && mill.work().getCount() == 4 && mill.step().id().equals("reliefs"), "over to the mill");
                    act(player, MachiningPayload.FOLLOW, 0);
                }))
                .thenExecuteAfter(A_LINE, () -> run(helper, away, () -> {
                    float[] line = Cutting.line(mill.seed(), Operation.Look.PORT);
                    check(helper, !mill.finish(player, true, ""), "it can't be finished yet");
                    mill.followed(player, along(line, 0.01F));
                    Blank blank = mill.blank();
                    check(helper, blank.next() == null && blank.average() >= 97, "all done: " + blank);
                    check(helper, Workmanship.of(blank.average()) == Workmanship.MASTERPIECE, "a masterpiece by its cuts");
                    ((MachineMenu) player.containerMenu).act(player, new MachiningPayload(MachiningPayload.SIGN, 0, new byte[0], "  Midnight Garage "));
                    ItemStack made = player.getInventory().items.stream().filter(stack -> CustomPartItem.of(stack) == pistons).findFirst().orElse(ItemStack.EMPTY);
                    Craft craft = CustomPartItem.craft(made);
                    check(helper, made.getCount() == 4 && mill.work().isEmpty(), "four sets of pistons");
                    check(helper, craft.equals(new Craft(Workmanship.GOOD, name, "Midnight Garage")), "as good as a beginner can make, and signed: " + craft);
                    Machinists machinists = Machinists.get(player.server);
                    check(helper, machinists.points(player.getUUID()) >= 36 && machinists.points(player.getUUID()) <= 38, "practice: " + machinists.points(player.getUUID()));
                    check(helper, machinists.shop(player.getUUID()).equals("Midnight Garage"), "the shop's remembered");
                    check(helper, AdvancementGameTests.earned(player, "chips_fly") && !AdvancementGameTests.earned(player, "within_a_hair")
                            && !AdvancementGameTests.earned(player, "signature_move"), "Chips Fly");
                    // Into an engine, with their name still on them.
                    helper.setBlock(new BlockPos(2, 2, 5), ModBlocks.ENGINE_STAND.get().defaultBlockState().setValue(EngineStandBlock.FACING, Direction.SOUTH));
                    EngineStandBlockEntity stand = (EngineStandBlockEntity) helper.getBlockEntity(new BlockPos(2, 2, 5));
                    Fitted engine = Engines.stock(part("block_v8"), Grade.STOCK);
                    PartSlot slot = PartSlot.of(PartKind.PISTONS).getFirst();
                    Build inside = engine.inside();
                    for (PartSlot other : List.copyOf(inside.slots())) {
                        if (Engines.slots(engine.part()).indexOf(other) >= Engines.slots(engine.part()).indexOf(slot)) {
                            inside = inside.without(other);
                        }
                    }
                    stand.put(CustomPartItem.stack(engine.withInside(inside)));
                    player.setItemInHand(InteractionHand.MAIN_HAND, made.copyWithCount(1));
                    player.moveTo(stand.middle().add(0.0, 0.0, 1.5));
                    check(helper, Assembly.fit(player, stand, player.getMainHandItem(), slot), "they go in an engine");
                    Fitted fitted = stand.engine().inside().get(slot);
                    check(helper, fitted.craft().equals(craft) && AdvancementGameTests.earned(player, "signature_move"), "with their maker's name on: " + fitted);
                    check(helper, CustomPartItem.craft(CustomPartItem.stack(fitted)).equals(craft), "and off again with it");
                    away.run();
                }))
                .thenSucceed();
    }

    private static void act(ServerPlayer player, int action, int value) {
        ((MachineMenu) player.containerMenu).act(player, MachiningPayload.of(action, value));
    }

    /** Nobody gets a line done before the table's been along it, or goes on with somebody else's work, or gets a second go at a step. */
    @GameTest(template = EMPTY, timeoutTicks = 200, batch = "lathe")
    public static void noShortCuts(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        ServerPlayer other = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        other.setGameMode(GameType.SURVIVAL);
        MachineBlockEntity mill = machine(helper, Machine.MILL, new BlockPos(4, 2, 4), Direction.SOUTH);
        run(helper, () -> leave(helper, player, other), () -> {
            player.moveTo(mill.getBlockPos().getCenter().add(0.0, 0.0, 1.5));
            other.moveTo(mill.getBlockPos().getCenter().add(1.5, 0.0, 0.0));
            mill.put(Blank.stack(part("rods_forged"), Grade.STOCK));
            player.containerMenu = MachineMenu.create(3, player, mill);
            check(helper, mill.busy(other) != null && mill.busy(player) == null, "one at a time");
            check(helper, mill.follow(player), "following the line");
            mill.followed(player, along(Cutting.line(mill.seed(), Operation.Look.CURVE), 0.0F));
            check(helper, mill.blank().scores().equals(List.of(0)), "a line that's done at once isn't: " + mill.blank());
            check(helper, mill.notYours(mill.work(), other) != null && mill.notYours(mill.work(), player) == null, "it's whoever's started it's");
            check(helper, !mill.feed(other), "nobody else cuts it");
            // Holding the feed for an instant can't have been six seconds; and walking off with it doesn't put metal back.
            float before = mill.left();
            check(helper, mill.feed(player), "boring");
            mill.cut(player, 6000);
            check(helper, mill.cuts() == 1 && mill.left() > before - 10.0F, "a moment's cut: " + (before - mill.left()));
            player.containerMenu.removed(player);
            player.containerMenu = player.inventoryMenu;
            check(helper, mill.busy(other) == null && !mill.isOn() && mill.cuts() == 1, "left as it was");
            ItemStack off = mill.takeAway();
            check(helper, Blank.of(off).scores().equals(List.of(0, 0)) && mill.work().isEmpty(), "taken off half cut, it's done: " + Blank.of(off));
            check(helper, mill.refusal(off, player) == null && mill.refusal(off, other) != null, "only its maker can finish it");
            // The worst there is: rough, and worth less than the bench makes. With no name on it, there's nothing to say whose it is.
            mill.put(off);
            check(helper, !mill.finish(other, true, "") && mill.finish(player, false, "Nowhere"), "finished by its maker");
            ItemStack made = player.getInventory().items.stream().filter(stack -> CustomPartItem.of(stack) != null).findFirst().orElseThrow();
            check(helper, CustomPartItem.craft(made).equals(new Craft(Workmanship.ROUGH, "", "")) && Machinists.get(player.server).shop(player.getUUID()).isEmpty(),
                    "rough, and nobody's: " + CustomPartItem.craft(made));
        });
        leave(helper, player, other);
        helper.succeed();
    }

    /** Both blocks of a machine go together, whichever's broken, and drop it once, with what was on it. */
    @GameTest(template = EMPTY)
    public static void machinesComeInTwoBlocks(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        run(helper, () -> leave(helper, player), () -> {
            BlockPos at = new BlockPos(4, 2, 4);
            for (Machine kind : Machine.values()) {
                for (Direction facing : Direction.Plane.HORIZONTAL) {
                    for (boolean main : new boolean[] {true, false}) {
                        String what = kind + " facing " + facing + (main ? "" : ", by its other block");
                        MachineBlockEntity machine = machine(helper, kind, at, facing);
                        BlockPos second = kind == Machine.MILL ? at.above() : at.relative(facing.getCounterClockWise());
                        MachineBlock block = (MachineBlock) machine.getBlockState().getBlock();
                        check(helper, helper.getBlockState(second).is(block) && !helper.getBlockState(second).getValue(MachineBlock.MAIN), what + " is in two blocks");
                        machine.put(Blank.stack(part("heads_ported"), Grade.RACE));
                        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE));
                        check(helper, player.gameMode.destroyBlock(helper.absolutePos(main ? at : second)), what + " breaks");
                        check(helper, helper.getBlockState(at).isAir() && helper.getBlockState(second).isAir(), what + " is gone");
                        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(helper.absolutePos(at)).inflate(4.0));
                        long machines = drops.stream().filter(drop -> drop.getItem().is(block.asItem())).count();
                        long blanks = drops.stream().filter(drop -> Blank.of(drop.getItem()) != null).count();
                        check(helper, machines == 1 && blanks == 1 && drops.size() == 2, what + " drops itself and its work: " + drops.stream().map(ItemEntity::getItem).toList());
                        drops.forEach(ItemEntity::discard);
                    }
                }
            }
        });
        leave(helper, player);
        helper.succeed();
    }

    /** What a better made part does: more, for longer, and it's worth more; and what a rough one does. */
    @GameTest(template = EMPTY)
    public static void goodWorkPays(GameTestHelper helper) {
        Fitted pistons = new Fitted(part("pistons_forged"), Grade.SPORT, PartKind.PISTONS.bolts, Fitted.PRIMER);
        double lastWorth = -1.0;
        double lastStrength = -1.0;
        for (Workmanship level : Workmanship.values()) {
            Craft craft = new Craft(level, "Tester", "");
            Fitted made = pistons.withCraft(craft);
            Fitted engine = Engines.stock(part("block_v8"), Grade.STOCK);
            PartSlot slot = PartSlot.of(PartKind.PISTONS).getFirst();
            Fitted with = engine.withInside(engine.inside().with(slot, made));
            EnginePower power = new EnginePower(with, Build.EMPTY);
            check(helper, Worth.part(made) > lastWorth, level + " is worth more");
            check(helper, power.goodFor >= lastStrength, level + " pistons take no less: " + power.goodFor + " after " + lastStrength);
            lastWorth = Worth.part(made);
            lastStrength = power.goodFor;
            // It stays with the part: in a build that's saved, and in what's sent.
            Build build = Build.EMPTY.with(PartSlot.ENGINE, with);
            Build back = Build.CODEC.encodeStart(NbtOps.INSTANCE, build).flatMap(tag -> Build.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow();
            check(helper, back.equals(build) && back.get(PartSlot.ENGINE).inside().get(slot).craft().equals(craft), level + " is saved with the car");
            io.netty.buffer.ByteBuf buf = io.netty.buffer.Unpooled.buffer();
            Build.STREAM_CODEC.encode(buf, build);
            check(helper, Build.STREAM_CODEC.decode(buf).equals(build) && !buf.isReadable(), level + " is sent with the car");
            check(helper, Craft.makers(build).equals(java.util.Map.of("Tester", 1)) && Craft.lines(build).size() == 1, "one part by Tester");
            // But not with its plans: anybody can build it.
            Blueprint plans = new Blueprint("Plans", "Tester", CarType.PICKUP_FRAME, build, 0xFFFFFF, com.reiko.cars.tuning.Livery.PLAIN);
            check(helper, Craft.makers(plans.build()).isEmpty(), "a blueprint has nobody's name on its parts");
        }
        ItemStack plain = CustomPartItem.stack(pistons.withCraft(new Craft(Workmanship.SOUND, "", "")));
        check(helper, !plain.has(ModDataComponents.CRAFT.get()) && ItemStack.isSameItemSameComponents(plain, CustomPartItem.stack(pistons)),
                "a sound one with no name on it is the same as one off the bench");
        check(helper, new Craft(Workmanship.FINE, " A  very long name for a machinist ", "x").maker().length() <= Craft.LONGEST, "names are kept short");
        check(helper, Rank.of(0) == Rank.APPRENTICE && Rank.of(149) == Rank.APPRENTICE && Rank.of(150) == Rank.MACHINIST && Rank.of(99_999) == Rank.MASTER, "ranks");
        check(helper, ModItems.MACHINIST_BLANK.get().getDefaultMaxStackSize() == 16, "blanks stack");
        helper.succeed();
    }
}
