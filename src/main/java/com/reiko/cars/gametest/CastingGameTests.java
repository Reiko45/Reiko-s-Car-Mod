package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.casting.BlockDesign;
import com.reiko.cars.casting.BlockDesign.Metal;
import com.reiko.cars.casting.BlockDesign.Walls;
import com.reiko.cars.casting.BlockLayout;
import com.reiko.cars.casting.BlockPreset;
import com.reiko.cars.casting.BlockWork;
import com.reiko.cars.casting.CastingMenu;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.EngineStandBlock;
import com.reiko.cars.custom.EngineStandBlockEntity;
import com.reiko.cars.custom.Engines;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.network.CastingPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.tuning.Livery;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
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

/** Engine blocks somebody's cast themselves: drawing them up, pouring and boring them, building them up, and what they make and where they go; and motorcycles' engines built by hand. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class CastingGameTests {
    private static final String EMPTY = "empty";

    private CastingGameTests() {
    }

    private static CustomPart block(BlockDesign design) {
        return CustomParts.get(BlockDesign.PART).with(design);
    }

    private static Fitted tight(String id) {
        return Fitted.tight(CustomParts.get(id));
    }

    private static Fitted whole(BlockDesign design) {
        return Engines.stock(block(design), Grade.STOCK);
    }

    private static EnginePower power(BlockDesign design) {
        return new EnginePower(whole(design), Build.EMPTY);
    }

    /** One of every sort there is, as it's drawn. */
    private static List<BlockDesign> sorts() {
        List<BlockDesign> out = new ArrayList<>();
        for (BlockLayout layout : BlockLayout.values()) {
            out.add(BlockDesign.PLAIN.withLayout(layout, false));
            if (layout.hasDiesel()) {
                out.add(BlockDesign.PLAIN.withLayout(layout, true));
            }
        }
        return out;
    }

    /** {@code design} as small as it can be made, as it is, as wide or as long as it goes, and both. */
    private static List<BlockDesign> sizes(BlockDesign design) {
        BlockDesign small = design.withBore(1).withStroke(1);
        BlockDesign wide = design.withBore(250);
        return List.of(small, design, wide, design.withStroke(250), wide.withStroke(250));
    }

    private static String said(Component no) {
        return no == null ? "yes" : no.getString();
    }

    /** A drawing's the same after it's been written down, sent to a friend, and saved; and what isn't one isn't taken for one. */
    @GameTest(template = EMPTY)
    public static void castingsKeepTheirShape(GameTestHelper helper) {
        int all = 0;
        for (BlockDesign sort : sorts()) {
            for (BlockDesign size : sizes(sort)) {
                for (Metal metal : Metal.values()) {
                    BlockDesign design = size.withMetal(metal).withWalls(Walls.values()[all++ % Walls.values().length]);
                    check(helper, design.equals(BlockDesign.of(design.code())), "reads back: " + design);
                    check(helper, design.equals(BlockDesign.shared(" " + design.share() + "\n")), "a friend gets the same: " + design.share());
                    Tag saved = BlockDesign.CODEC.encodeStart(NbtOps.INSTANCE, design).getOrThrow();
                    check(helper, design.equals(BlockDesign.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow()), "and it's saved");
                    ItemStack item = CustomPartItem.fresh(block(design));
                    check(helper, design.equals(CustomPartItem.of(item).design()), "and the block's of it");
                }
            }
        }
        check(helper, all == 28 * 5 * Metal.values().length, "of every sort: " + all);
        for (String wrong : List.of("", "e", "hAAAA", "e____", "e_____w", "eAAAAAA", "e!!!!!!")) {
            check(helper, BlockDesign.of(wrong) == null, wrong + " isn't one");
        }
        check(helper, BlockDesign.shared("RKH1-AAAAAA") == null && BlockDesign.shared("hello") == null, "nor is something else's code");
        for (BlockPreset preset : BlockPreset.values()) {
            check(helper, BlockPreset.of(preset.design) == preset && preset.design.isSound(), preset + " is one that goes somewhere, as it's written: " + preset.design);
        }
        helper.succeed();
    }

    /** Whatever sort it is, and whatever size, it's built up on the stand like any other, and everything that goes in has a shape there. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void everyCastingBuildsUp(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        run(helper, () -> leave(helper, player), () -> {
            BlockPos at = new BlockPos(4, 1, 4);
            helper.setBlock(at, ModBlocks.ENGINE_STAND.get().defaultBlockState().setValue(EngineStandBlock.FACING, Direction.SOUTH));
            EngineStandBlockEntity stand = (EngineStandBlockEntity) helper.getBlockEntity(at);
            player.moveTo(stand.middle().add(0.0, 0.0, 1.5));
            for (BlockDesign sort : sorts()) {
                EngineGameTests.buildUp(helper, player, stand, block(sort));
                EngineGameTests.shapes(helper, block(sort));
                EngineGameTests.shapes(helper, block(sort.withBore(250).withStroke(250)));
                String mesh = Layout.of(Fitted.tight(block(sort))).pieces.getFirst().mesh.model;
                check(helper, mesh.startsWith(sort.family()), "it looks like a " + sort.family() + ", not a " + mesh);
                stand.put(CustomPartItem.fresh(block(sort)));
                if (sort.layout().isBike()) {
                    check(helper, stand.refusal(PartSlot.BARRELS, tight("barrels_iron")) != null, "its cylinders are cast on: " + sort.family());
                }
                stand.take();
                check(helper, Engines.isFinished(whole(sort)) && new EnginePower(whole(sort), Build.EMPTY).horsepower > 0.0, sort.family() + " runs");
            }
        });
        leave(helper, player);
        helper.succeed();
    }

    /** What it makes is what the drawing says: wider's more, longer's more but lazier, and what it's poured from is what it weighs and what it takes. */
    @GameTest(template = EMPTY)
    public static void castingsAreWhatTheyreDrawnAs(GameTestHelper helper) {
        for (BlockDesign sort : sorts()) {
            String name = sort.family();
            for (BlockDesign size : sizes(sort)) {
                EnginePower power = power(size); // (with nothing on its exhaust, which is worth two in a hundred)
                check(helper, Math.abs(power.horsepower / 1.02 - size.power()) < 1.0 + size.power() * 0.01, name + " makes what the drawing says: " + power.horsepower + ", not " + size.power());
                check(helper, Math.abs(power.peakRpm - size.rpm()) < 60.0, name + " at the revs it says: " + power.peakRpm + ", not " + size.rpm());
                check(helper, !power.isOverstrained() && !power.isKnocking() && power.redline <= power.safeRevs * 1.02, name + " is all right with stock parts: " + power.strain + ", " + power.redline + " of " + power.safeRevs);
            }
            BlockDesign wide = sort.withBore(250);
            BlockDesign longer = sort.withStroke(250);
            check(helper, wide.power() > sort.power() * 1.15 && wide.litres() > sort.litres(), name + " with wide cylinders: " + sort.power() + " to " + wide.power());
            check(helper, longer.power() > sort.power() && longer.rpm() < sort.rpm() * 0.9, name + " with a long stroke: " + sort.power() + " to " + longer.power() + ", at " + sort.rpm() + " and " + longer.rpm());
            check(helper, power(longer).mostTorque()[0] > power(sort).mostTorque()[0] * 1.1, name + " pulls harder with a long stroke");
            check(helper, sort.size().half() <= wide.size().half() && sort.size().top() <= longer.size().top() + 1.0E-3F, name + " grows as it should");
            // One that's sold, if there is one, is about the same.
            CustomPart sold = CustomParts.byId("block_" + name);
            if (sold != null && !sold.isHandmade()) {
                float per = sold.stat("hp") / sold.stat("litres");
                check(helper, sort.power() / sort.litres() > per * 0.7F && sort.power() / sort.litres() < per * 1.35F, name + " makes about what one off the shelf does for its size: " + sort.power() / sort.litres() + " and " + per);
            }
        }
        BlockDesign iron = BlockDesign.PLAIN;
        for (Metal metal : Metal.values()) {
            BlockDesign design = iron.withMetal(metal);
            check(helper, design.withWalls(Walls.THIN).mass() < design.mass() && design.mass() < design.withWalls(Walls.THICK).mass(), metal + ": thick walls weigh");
            check(helper, design.withWalls(Walls.THIN).strong() < design.strong() && design.strong() < design.withWalls(Walls.THICK).strong(), metal + ": and hold");
        }
        check(helper, iron.withMetal(Metal.ALUMINUM).mass() < iron.mass() * 0.6F && iron.withMetal(Metal.MAGNESIUM).mass() < iron.withMetal(Metal.ALUMINUM).mass(), "light metals are light");
        // What cracks first, with a lot of boost and a strong set of insides.
        Build blown = Build.EMPTY.with(PartSlot.BOOST, tight("turbo_twin"));
        for (Metal metal : List.of(Metal.MAGNESIUM, Metal.NETHERITE)) {
            Fitted built = Engines.with(block(iron.withMetal(metal).withWalls(metal == Metal.MAGNESIUM ? Walls.THIN : Walls.THICK)), Grade.RACE, CustomParts.get("crank_forged"), CustomParts.get("rods_forged"),
                    CustomParts.get("pistons_forged"), CustomParts.get("gasket_copper"));
            EnginePower power = new EnginePower(built, blown);
            check(helper, (power.weakest == PartSlot.ENGINE) == (metal == Metal.MAGNESIUM), metal + ": the first to go is the " + power.weakest + " at " + power.strain);
        }
        helper.succeed();
    }

    /** Cast blocks go in cars by their size, and where they go they stay under the hood. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void castingsFitUnderTheHood(GameTestHelper helper) {
        int on = 0;
        List<String> homes = new ArrayList<>();
        for (BlockDesign sort : sorts()) {
            for (BlockDesign size : sizes(sort)) {
                Fitted engine = whole(size);
                int here = 0;
                for (CarType type : CarType.values()) {
                    FrameKind frame = type.isCustom() ? FrameKind.of(type) : null;
                    if (frame == null || !frame.has(PartSlot.ENGINE)) {
                        continue;
                    }
                    Build bare = Examples.of(type).without(PartSlot.HOOD).without(PartSlot.BOOST).without(PartSlot.INTAKE).without(PartSlot.HEADERS).without(PartSlot.TRANSMISSION).without(PartSlot.ENGINE);
                    boolean goes = Assembly.refusal(frame, bare, PartSlot.ENGINE, engine) == null;
                    check(helper, !goes || frame.bike == size.layout().isBike(), size.family() + " in a " + type.id());
                    Component no = Assembly.refusal(frame, Build.EMPTY, PartSlot.ENGINE, engine);
                    check(helper, no == null || size.room() > frame.bay || frame.bike != size.layout().isBike() || frame.bike && type.isToy() || type.isFarmFrame() || type.isHeavyFrame(),
                            size.family() + " wants room " + size.room() + ", and a " + type.id() + " has " + frame.bay + ": " + said(no));
                    if (!goes) {
                        continue;
                    }
                    here++;
                    Build build = bare.with(PartSlot.ENGINE, engine);
                    if (frame.has(PartSlot.HOOD) && !frame.rearEngine && !type.isHeavyFrame() && Assembly.refusal(frame, build, PartSlot.HOOD, tight("hood_flat")) == null) {
                        Layout layout = Layout.of(frame, build.with(PartSlot.HOOD, tight("hood_flat")));
                        float out = TurboGameTests.pokes(layout.pieces(PartSlot.HOOD, CustomParts.get("hood_flat")), layout.pieces(PartSlot.ENGINE, engine.part()));
                        check(helper, out < 0.25F, size.family() + " " + size.bore() + " x " + size.stroke() + " in a " + type.id() + " sticks out of the hood by " + out);
                    }
                }
                check(helper, here > 0 == size.isSound(), size + " goes in " + here + " frames, and wants room " + size.room());
                on += here;
                homes.add(size.family() + " " + size.bore() + "x" + size.stroke() + ": " + size.room() + " (" + here + ")");
            }
            check(helper, sort.isSound() && sort.withBore(1).withStroke(1).room() <= sort.room(), sort.family() + " as it's drawn goes somewhere");
        }
        ReikoCars.LOGGER.info("Cast engines and the room they want: {}", homes);
        check(helper, on > 300, "they go in that many ways: " + on);
        helper.succeed();
    }

    // ---- making them ----

    /** What somebody practiced does for {@code design}; {@code off} from just right, as they pour and as they bore. */
    private static byte[] make(BlockDesign design, float pour, float feed) {
        BlockWork work = new BlockWork(design);
        ByteArrayOutputStream trace = new ByteArrayOutputStream();
        while (!work.isOver() && trace.size() < BlockWork.LONGEST) {
            int input = work.practiced();
            float off = work.stage() == BlockWork.Stage.POUR && (input & 127) > 0 ? pour : work.stage() == BlockWork.Stage.BORE ? feed : 0.0F;
            input = off == 0.0F ? input : BlockWork.input((input & BlockWork.DOWN) != 0, (input & 127) / 100.0F + off);
            work.step((byte) input);
            trace.write(input);
        }
        return trace.toByteArray();
    }

    /** The same moves come to the same thing on either side; a careful hand's worth more than a careless one; and just anything's worth next to nothing. */
    @GameTest(template = EMPTY)
    public static void castingIsAsGoodAsTheHand(GameTestHelper helper) {
        RandomSource random = RandomSource.create(6L);
        for (BlockDesign sort : sorts()) {
            for (Metal metal : Metal.values()) {
                BlockDesign design = sort.withMetal(metal);
                String name = metal + " " + sort.family();
                byte[] careful = make(design, 0.0F, 0.0F);
                BlockWork work = BlockWork.of(design, careful);
                check(helper, work.score() >= 90 && work.stage() == BlockWork.Stage.OVER && work.verdict().equals("good") && careful.length < 1100, name + " with care: " + work.score() + " in " + careful.length + ", " + work.verdict());
                check(helper, BlockWork.of(design, careful).score() == work.score(), "the same again");
                for (float off : new float[] {0.24F, -0.24F}) {
                    BlockWork poured = BlockWork.of(design, make(design, off, 0.0F));
                    check(helper, poured.score() < work.score() - 10 && (poured.verdict().equals(off > 0.0F ? "fast" : "slow") || off < 0.0F && poured.verdict().equals("short")), name + " poured " + off + ": " + poured.score() + ", " + poured.verdict());
                    BlockWork bored = BlockWork.of(design, make(design, 0.0F, off));
                    check(helper, bored.score() < work.score() - 6 && bored.verdict().equals(off > 0.0F ? "chatter" : "glazed"), name + " bored " + off + ": " + bored.score() + ", " + bored.verdict());
                }
            }
            byte[] nonsense = new byte[BlockWork.LONGEST * 2];
            for (int at = 0; at < nonsense.length; at++) {
                nonsense[at] = (byte) random.nextInt(256);
            }
            check(helper, BlockWork.of(sort, nonsense).score() < 60 && BlockWork.of(sort, new byte[0]).score() <= 10, "just anything's no good: " + BlockWork.of(sort, nonsense).score());
        }
        // An easy one's easier than a hard one, for the same hand.
        byte[] rough = make(BlockDesign.PLAIN, 0.13F, 0.13F);
        BlockDesign hard = BlockDesign.PLAIN.withMetal(Metal.NETHERITE);
        check(helper, BlockWork.of(BlockDesign.PLAIN, rough).score() > BlockWork.of(hard, make(hard, 0.13F, 0.13F)).score(), "iron forgives");
        helper.succeed();
    }

    private static List<ItemStack> carried(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    private static void pay(ServerPlayer player, BlockDesign design) {
        for (SizedIngredient material : design.materials()) {
            player.getInventory().add(material.getItems()[0].copyWithCount(material.count()));
        }
    }

    /** From a drawing to a block with a name on it: paid for, given back if it's thought better of, and gone once it's been poured. */
    @GameTest(template = EMPTY)
    public static void castsBlocks(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            BlockDesign design = BlockPreset.EVERYDAY.design;
            BlockPos at = new BlockPos(3, 2, 3);
            helper.setBlock(at.below(), Blocks.STONE);
            helper.setBlock(at, ModBlocks.ENGINE_FOUNDRY.get());
            player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
            CastingMenu menu = CastingMenu.create(6, player, helper.absolutePos(at));
            player.containerMenu = menu;
            check(helper, menu.stillValid(player) && !menu.start(design, true), "it's not made of nothing");
            pay(player, design);
            check(helper, menu.canMake(design), "that's all it takes");
            BlockDesign huge = BlockDesign.PLAIN.withLayout(BlockLayout.V16, false).withBore(250).withStroke(250);
            check(helper, !huge.isSound() && !menu.start(huge, true), "what goes nowhere isn't cast");
            menu.act(player, new CastingPayload(CastingPayload.START, design, true, new byte[0]));
            check(helper, carried(player).isEmpty() && !menu.start(design, true), "it's in the furnace: " + carried(player));
            check(helper, helper.getBlockState(at).getValue(com.reiko.cars.casting.EngineFoundryBlock.LIT), "which is lit");
            menu.act(player, CastingPayload.of(CastingPayload.STOP, design));
            check(helper, menu.canMake(design) && !helper.getBlockState(at).getValue(com.reiko.cars.casting.EngineFoundryBlock.LIT), "and back out of it");
            menu.start(design, true);
            menu.act(player, CastingPayload.of(CastingPayload.USED, design));
            menu.act(player, CastingPayload.of(CastingPayload.STOP, design));
            check(helper, carried(player).isEmpty() && menu.times() == 0, "what's been poured is gone");
            // All in a moment, it can't have been done well.
            byte[] trace = make(design, 0.0F, 0.0F);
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
            check(helper, menu.result() >= 90 && menu.times() == 2 && AdvancementGameTests.earned(player, "solid_start") && !AdvancementGameTests.earned(player, "sweet_sixteen"), "as good as an apprentice makes them: " + menu.result());
            BlockDesign sixteen = BlockPreset.SIXTEEN.design.withMetal(Metal.NETHERITE);
            player.getInventory().clearContent();
            pay(player, sixteen);
            check(helper, menu.start(sixteen, false), "a big one");
            menu.done(new byte[0]);
            check(helper, CustomPartItem.craft(carried(player).getFirst()).maker().isEmpty() && AdvancementGameTests.earned(player, "sweet_sixteen") && AdvancementGameTests.earned(player, "nether_say_die"), "nobody has to say who made it");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- motorcycles ----

    /** Every engine that goes in a motorcycle or a toy in one piece goes in built up on a stand, and drives it just as far. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void motorcyclesTakeEnginesBuiltByHand(GameTestHelper helper) {
        int on = 0;
        for (CarType type : CarType.values()) {
            FrameKind frame = type.isCustom() ? FrameKind.of(type) : null;
            if (frame == null || !frame.bike) {
                continue;
            }
            Build example = Examples.of(type);
            for (CustomPart engine : CustomParts.ALL) {
                CustomPart block = engine.id().startsWith("engine_") && engine.isBike() ? CustomParts.byId(engine.id().replace("engine_", "block_")) : null;
                if (block == null) {
                    continue;
                }
                Build bare = example.without(PartSlot.ENGINE);
                bare = Engines.isMotor(block) ? bare.without(PartSlot.INTAKE).without(PartSlot.IGNITION).without(PartSlot.EXHAUST) : bare;
                Component one = Assembly.refusal(frame, bare, PartSlot.ENGINE, Fitted.tight(engine));
                Fitted built = Engines.stock(block, Grade.STOCK);
                Component many = Assembly.refusal(frame, bare, PartSlot.ENGINE, built);
                check(helper, one == null == (many == null), type.id() + " takes a " + block.id() + " if it takes one in one piece: " + said(one) + ", " + said(many));
                if (many != null) {
                    continue;
                }
                check(helper, Assembly.refusal(frame, bare, PartSlot.ENGINE, Fitted.tight(block)) != null, "but not a bare " + block.id());
                BuildStats was = new BuildStats(frame, bare.with(PartSlot.ENGINE, Fitted.tight(engine)));
                BuildStats now = new BuildStats(frame, bare.with(PartSlot.ENGINE, built));
                check(helper, was.canRun() == now.canRun() && Math.abs(was.horsepower - now.horsepower) < 0.2 && Math.abs(was.topSpeed - now.topSpeed) < was.topSpeed * 0.03, type.id() + " goes as well with a " + block.id() + ": " + was.horsepower + ", " + now.horsepower);
                Layout layout = Layout.of(frame, bare.with(PartSlot.ENGINE, built));
                check(helper, layout.pieces(PartSlot.ENGINE, built.part()).stream().anyMatch(piece -> piece.mesh.faces > 20), "and it's there to see");
                on++;
            }
        }
        check(helper, on >= 30, "in that many ways: " + on);
        helper.succeed();
    }

    /** The finished ones are whole: four cars and two motorcycles with blocks that were cast, and two more motorcycles with engines that were built up from what's sold. */
    @GameTest(template = EMPTY)
    public static void theOnesWithCastEnginesAreAllThere(GameTestHelper helper) {
        check(helper, Examples.cast().size() == 8, "eight of them");
        List<String> all = new ArrayList<>();
        for (Examples.Wild each : Examples.cast()) {
            FrameKind frame = FrameKind.of(each.type());
            BuildStats stats = new BuildStats(frame, each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            check(helper, !stats.engine.isOverstrained() && !stats.engine.isKnocking() && stats.engine.redline <= stats.engine.safeRevs * 1.001, each.id() + "'s engine will last: " + stats.engine.strain + ", " + stats.engine.knock + ", "
                    + stats.engine.redline + " of " + stats.engine.safeRevs);
            check(helper, each.build().get(PartSlot.ENGINE).part().isBlock() && Engines.isFinished(each.build().get(PartSlot.ENGINE)), each.id() + "'s was built by hand");
            Blueprint plan = new Blueprint("", "", each.type(), each.build(), 0xFF0000, Livery.PLAIN);
            check(helper, plan.code().length() < Blueprint.LONGEST_CODE / 2 && plan.equals(Blueprint.read(plan.code()).blueprint()), each.id() + "'s blueprint has it just as it is");
            Build put = Build.EMPTY;
            List<PartSlot> order = new ArrayList<>(each.build().slots());
            if (order.remove(PartSlot.HOOD)) {
                order.add(PartSlot.HOOD);
            }
            for (int round = 0; round < 12 && !order.isEmpty(); round++) {
                for (PartSlot slot : List.copyOf(order)) {
                    if (Assembly.refusal(frame, put, slot, each.build().get(slot)) == null) {
                        put = put.with(slot, each.build().get(slot));
                        order.remove(slot);
                    }
                }
            }
            check(helper, order.isEmpty(), each.id() + " goes together, all but its " + order + (order.isEmpty() ? "" : ": " + said(Assembly.refusal(frame, put, order.getFirst(), each.build().get(order.getFirst())))));
            all.add(each.id() + " " + Math.round(stats.horsepower) + " hp, " + Math.round(stats.mass) + " kg, " + stats.engine.redline + "/" + stats.engine.safeRevs + " strain " + stats.engine.strain);
        }
        ReikoCars.LOGGER.info("The ones with cast engines: {}", all);
        helper.succeed();
    }

    // ---- words ----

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
    public static void castingHasWordsAndRecipes(GameTestHelper helper) throws java.io.IOException {
        JsonObject words;
        try (var in = new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)) {
            words = JsonParser.parseReader(in).getAsJsonObject();
        }
        List<String> keys = new ArrayList<>(List.of("container.reikocars.engine_foundry", "block.reikocars.engine_foundry", "jei.reikocars.about.engine_foundry", "jei.reikocars.about.block_handmade", "part_slot.reikocars.engine_block",
                "part_slot.reikocars.reeds"));
        for (BlockDesign sort : sorts()) {
            words(block(sort).displayName(), keys);
            words(sort.builtName(), keys);
            words(Engines.name(whole(sort)), keys);
            PartText.stats(block(sort), Grade.STOCK).forEach(line -> words(line, keys));
            keys.add("casting.reikocars.layout." + sort.layout().name().toLowerCase(Locale.ROOT) + ".hint");
        }
        for (Metal metal : Metal.values()) {
            words(metal.displayName(), keys);
            keys.add("casting.reikocars.metal." + metal.name().toLowerCase(Locale.ROOT) + ".hint");
        }
        for (Walls walls : Walls.values()) {
            words(walls.displayName(), keys);
            keys.add("casting.reikocars.walls." + walls.name().toLowerCase(Locale.ROOT) + ".hint");
        }
        for (BlockLayout.Sort sort : BlockLayout.Sort.values()) {
            words(sort.displayName(), keys);
        }
        for (BlockPreset preset : BlockPreset.values()) {
            words(preset.displayName(), keys);
        }
        for (String verdict : List.of("good", "fast", "slow", "hot", "cold", "short", "spilled", "chatter", "glazed", "stopped", "deep", "shallow", "unfinished")) {
            keys.add("gui.reikocars.casting.verdict." + verdict);
        }
        for (String key : keys) {
            check(helper, words.has(key), "words for " + key);
        }
        var recipe = helper.getLevel().getRecipeManager().byKey(ReikoCars.id("engine_foundry"));
        check(helper, recipe.isPresent() && !recipe.get().value().getResultItem(helper.getLevel().registryAccess()).isEmpty(), "there's a recipe for the foundry");
        check(helper, ModBlocks.ENGINE_FOUNDRY.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), "and it's dug up with a pickaxe");
        // A car with one in it goes on a blueprint, and comes off it the same.
        Build build = Examples.of(CarType.MIDSIZE_FRAME).with(PartSlot.ENGINE, whole(BlockPreset.EVERYDAY.design));
        Blueprint plan = new Blueprint("", "", CarType.MIDSIZE_FRAME, build, 0xFF0000, Livery.PLAIN);
        check(helper, plan.equals(Blueprint.read(plan.code()).blueprint()), "it's drawn on a blueprint just as it is");
        helper.succeed();
    }
}
