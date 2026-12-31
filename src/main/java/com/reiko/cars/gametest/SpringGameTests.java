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
import com.reiko.cars.custom.BikeShocks;
import com.reiko.cars.custom.BikeSprings;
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
import com.reiko.cars.network.SpringMakingPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.setup.Handling;
import com.reiko.cars.springs.BikeRide;
import com.reiko.cars.springs.Clicks;
import com.reiko.cars.springs.DamperSums;
import com.reiko.cars.springs.Pick;
import com.reiko.cars.springs.Spannering;
import com.reiko.cars.springs.SpringDesign;
import com.reiko.cars.springs.SpringMenu;
import com.reiko.cars.springs.SpringPreset;
import com.reiko.cars.springs.SpringSays;
import com.reiko.cars.springs.SpringShapes;
import com.reiko.cars.springs.SpringSums;
import com.reiko.cars.springs.SpringWork;
import com.reiko.cars.springs.Steel;
import com.reiko.cars.springs.Tired;
import com.reiko.cars.springs.What;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Springs, shocks and motorcycles' forks that somebody's wound, filled and bled themselves: drawing them up, making them, where they go, what they do there, and clicking them round. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class SpringGameTests {
    private static final String EMPTY = "empty";

    private SpringGameTests() {
    }

    private static Fitted fitted(SpringDesign design) {
        return Fitted.tight(CustomParts.get(design.part()).with(design));
    }

    private static Fitted tight(String part) {
        return Fitted.tight(CustomParts.get(part));
    }

    private static String said(Component no) {
        return no == null ? "" : no.getString();
    }

    private static SpringDesign any(RandomSource random, What what) {
        SpringDesign design = SpringDesign.plain(what);
        do {
            for (Pick pick : Pick.of(what)) {
                design = design.with(pick, random.nextInt(pick.most + 1));
            }
        } while (!design.isSound());
        return random.nextBoolean() ? design : design.named("No. " + random.nextInt(1000) + " é");
    }

    /** The ones to start from are all ones somebody'd want: they hold a car up, they don't bow or foam, and no two are alike. */
    @GameTest(template = EMPTY)
    public static void springsToStartFromAreGoodOnes(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (SpringPreset preset : SpringPreset.values()) {
            SpringDesign design = preset.design;
            CustomPart part = CustomParts.get(design.part()).with(design);
            if (design.what.isDry()) {
                SpringSums coil = design.coil();
                float load = SpringSums.ORDINARY_LOAD;
                if (!coil.isSound() || coil.bows() || coil.safe(load) < 1.0F || coil.left(load) < 40.0F) {
                    wrong.add(preset.name());
                }
            } else {
                DamperSums damper = design.damper();
                if (damper.foams() > 0.05F || damper.harsh() > 0.05F || damper.lopsided() > 0.6F && preset != SpringPreset.NOSEBLEED) {
                    wrong.add(preset.name());
                }
            }
        }
        check(helper, wrong.isEmpty(), "nothing to be careful of: " + wrong);
        check(helper, Arrays.stream(SpringPreset.values()).map(preset -> preset.design).distinct().count() == SpringPreset.values().length, "no two alike");
        for (What what : What.values()) {
            check(helper, SpringPreset.all(what).size() >= 4 && SpringPreset.all(what).getFirst().design.equals(SpringDesign.plain(what).with(Pick.COLOR, SpringPreset.all(what).getFirst().design.get(Pick.COLOR))
                    .with(Pick.FINISH, SpringPreset.all(what).getFirst().design.get(Pick.FINISH))), "a few of each, and the first is nothing special: " + what);
        }
        helper.succeed();
    }

    /** The finished ones are whole, go together a part at a time, and have what they're named after. */
    @GameTest(template = EMPTY)
    public static void whatsSprungIsAllThere(GameTestHelper helper) {
        check(helper, Examples.sprung().size() == 6, "six of them");
        for (Examples.Wild each : Examples.sprung()) {
            FrameKind frame = FrameKind.of(each.type());
            BuildStats stats = new BuildStats(frame, each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            Handling handling = Handling.of(frame, each.build(), stats.mass);
            for (PartSlot slot : List.of(PartSlot.FRONT_SPRINGS, PartSlot.REAR_SPRINGS)) {
                if (each.build().get(slot) != null && each.build().part(slot).design() instanceof SpringDesign design) {
                    check(helper, design.coil().safe(SpringSums.load(stats.mass)) >= 1.0F, each.id() + " won't sag: " + design.coil().safe(SpringSums.load(stats.mass)));
                }
            }
            for (boolean front : new boolean[] {true, false}) {
                check(helper, Clicks.slot(each.build(), front) == null || Spannering.verdict(handling, front).equals("good"), each.id() + " is set up right, " + (front ? "front: " : "back: ") + Spannering.verdict(handling, front));
            }
            Blueprint plan = new Blueprint("", "", each.type(), each.build(), 0xFF0000, Livery.PLAIN);
            check(helper, plan.equals(Blueprint.read(plan.code()).blueprint()), each.id() + "'s blueprint has them just as they are, in " + plan.code().length() + " letters");
            Build put = Build.EMPTY;
            List<PartSlot> order = new ArrayList<>(each.build().slots());
            if (order.remove(PartSlot.HOOD)) {
                order.add(PartSlot.HOOD);
            }
            while (!order.isEmpty()) { // (what holds something else up goes on first, wherever that comes in the list)
                Build now = put;
                PartSlot slot = order.stream().filter(next -> Assembly.refusal(frame, now, next, each.build().get(next)) == null).findFirst().orElse(null);
                check(helper, slot != null, each.id() + " takes its " + order.getFirst().id() + ": " + said(Assembly.refusal(frame, now, order.getFirst(), each.build().get(order.getFirst()))));
                put = put.with(slot, each.build().get(slot));
                order.remove(slot);
            }
        }
        helper.succeed();
    }

    // ---- drawing them up ----

    /** Whatever's picked, it comes back from its code, from a tag and from the network just as it was, there's a shape for it, and it weighs and costs something. */
    @GameTest(template = EMPTY)
    public static void springsComeBackFromTheirCodes(GameTestHelper helper) {
        RandomSource random = RandomSource.create(5L);
        List<SpringDesign> all = new ArrayList<>(Arrays.stream(SpringPreset.values()).map(each -> each.design).toList());
        for (int i = 0; i < 80; i++) {
            all.add(any(random, What.values()[i % 4]));
        }
        for (SpringDesign design : all) {
            String name = design.code();
            check(helper, name.length() < SpringDesign.LONGEST, "it's not too long to send: " + name.length());
            check(helper, design.equals(SpringDesign.of(design.code())) && design.equals(SpringDesign.shared(design.share())) && design.equals(SpringDesign.shared("  " + design.share() + "\n")), name + " comes back from " + design.share());
            check(helper, design.share().startsWith(design.what.isDry() ? "RKJ1-" : "RKN1-"), "and says what it's of: " + design.share());
            var tag = SpringDesign.CODEC.encodeStart(NbtOps.INSTANCE, design).getOrThrow();
            check(helper, design.equals(SpringDesign.CODEC.parse(NbtOps.INSTANCE, tag).getOrThrow()), name + " is kept");
            ItemStack stack = CustomPartItem.stack(fitted(design));
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            ItemStack.STREAM_CODEC.encode(buf, stack);
            check(helper, design.equals(CustomPartItem.of(ItemStack.STREAM_CODEC.decode(buf)).design()), name + " is told as it is");
            CustomPart part = CustomPartItem.of(stack);
            check(helper, design.mass() > 1.5F && design.mass() < 60.0F && part.value(Grade.STOCK) > 0, name + " weighs something, and is worth something: " + design.mass());
            for (SizedIngredient material : design.materials()) {
                check(helper, material.count() > 0 && material.count() <= 64 && material.getItems().length > 0 && !material.getItems()[0].is(net.minecraft.world.item.Items.BARRIER), name + " is made of things there are");
            }
            PartMesh shown = SpringShapes.of(part.shape(), SpringShapes.SHOWN);
            check(helper, shown.faces > 60 && shown.faces < 6000, name + " has a shape: " + shown.faces);
        }
        String some = all.getFirst().code();
        for (String nonsense : List.of("", "j", "js", "n", "nd", "jd" + some.substring(2), "ns" + some.substring(2), "jx" + some.substring(2), "RKJ1-", "RKJ1-AAAAAA", "RKN1-" + all.getFirst().share().substring(5), all.getFirst().share() + "A", "j".repeat(500))) {
            check(helper, SpringDesign.of(nonsense) == null && SpringDesign.shared(nonsense) == null, "that's nothing: " + nonsense);
        }
        SpringDesign named = all.getFirst().named("  Gwen's \u00a74favorite\nsprings, the very best of them all ");
        check(helper, named.name.length() <= SpringDesign.LONGEST_NAME && !named.name.contains("\u00a7") && !named.name.contains("\n") && named.equals(SpringDesign.of(named.code())), "names are kept short, and plain: " + named.name);
        helper.succeed();
    }

    /** The sums go the way anybody who's wound one would say. */
    @GameTest(template = EMPTY)
    public static void springsBehaveLikeSprings(GameTestHelper helper) {
        SpringDesign plain = SpringDesign.plain(What.SPRINGS);
        SpringSums coil = plain.coil();
        float load = SpringSums.ORDINARY_LOAD;
        check(helper, Math.abs(coil.stiffAt(50.0F) / SpringSums.ORDINARY_RATE - 1.0F) < 0.01F && Math.abs(coil.free - coil.down(load) - SpringSums.ORDINARY_HEIGHT) < 2.0F, "an ordinary one's what cars come on: " + coil.stiffAt(50.0F));
        int wire = plain.get(Pick.WIRE);
        check(helper, plain.with(Pick.WIRE, wire + 2).coil().rate > coil.rate * 1.2F && plain.with(Pick.WIRE, wire + 2).coil().safe(load) > coil.safe(load), "thicker wire is stiffer, and takes more");
        check(helper, plain.with(Pick.WIDTH, plain.get(Pick.WIDTH) + 2).coil().rate < coil.rate * 0.85F, "a wider coil is softer");
        check(helper, plain.with(Pick.TURNS, plain.get(Pick.TURNS) + 2).coil().rate < coil.rate && plain.with(Pick.TURNS, plain.get(Pick.TURNS) + 2).coil().room() < coil.room(), "more turns are softer, and leave less room");
        check(helper, plain.with(Pick.STEEL, Steel.TITANIUM).coil().rate < coil.rate * 0.6F && plain.with(Pick.STEEL, Steel.TITANIUM).coil().weighs() < coil.weighs() * 0.6F, "titanium's half as stiff, and half the weight");
        check(helper, plain.with(Pick.LENGTH, Pick.LENGTH.most).with(Pick.WIDTH, 2).coil().bows() && !coil.bows(), "a long thin one bows");
        check(helper, !plain.with(Pick.LENGTH, 0).with(Pick.WIRE, 24).with(Pick.TURNS, 18).coil().isSound(), "there's no fitting forty centimeters of wire in twenty");
        for (int wound = Pick.PROGRESSIVE; wound <= Pick.DUAL; wound++) {
            SpringSums grows = plain.with(Pick.WOUND, wound).coil();
            check(helper, grows.stiffAt(10.0F) < coil.rate * 0.85F && grows.stiffAt(grows.room() - 5.0F) > coil.rate * 1.15F, "soft at first, and then not");
        }
        for (int down = 10; down < 200; down += 10) {
            check(helper, coil.force(down) > coil.force(down - 10.0F) && Math.abs(coil.down(coil.force(Math.min(down, coil.room()))) - Math.min(down, coil.room())) < 0.5F, "the further, the harder, and there's working that out backwards");
        }
        CustomPart part = CustomParts.get(What.SPRINGS.part).with(plain);
        check(helper, part.stat("stiff") == 1.0F && Math.abs(part.stat("lift")) < 0.05F, "it does nothing to an ordinary car: " + part.stats());
        SpringDesign oil = SpringDesign.plain(What.SHOCKS);
        DamperSums damper = oil.damper();
        check(helper, Math.abs(damper.squash - 1.0F) < 0.01F && Math.abs(damper.rebound - 1.0F) < 0.01F && damper.foams() == 0.0F && damper.harsh() == 0.0F, "nor does an ordinary shock");
        check(helper, oil.with(Pick.SQUASH, 8).damper().squash > 1.3F && oil.with(Pick.SQUASH, 8).damper().rebound == damper.rebound && oil.with(Pick.OIL, 8).damper().rebound > 1.2F, "more shims, and thicker oil, are harder to push");
        check(helper, oil.with(Pick.GAS, 0).damper().foams() > 0.5F && oil.with(Pick.GAS, 0).damper().lasts() < damper.lasts() && oil.with(Pick.GAS, 12).damper().harsh() > 0.5F, "no gas and it foams, too much and it's hard on its seals");
        check(helper, oil.with(Pick.MAKE, Pick.BOTTLE).with(Pick.GAS, 8).damper().lasts() > 4.0F * damper.lasts(), "a bottle keeps it cool");
        helper.succeed();
    }

    // ---- making them ----

    /** What a pair of hands does for {@code design} that's {@code off} by that much each way. */
    private static byte[] make(SpringDesign design, boolean whole, float off) {
        SpringWork work = new SpringWork(design, whole);
        ByteArrayOutputStream trace = new ByteArrayOutputStream();
        while (!work.isOver() && trace.size() < SpringWork.LONGEST) {
            int hand = work.steady(off);
            work.step(hand);
            trace.write(hand);
        }
        return trace.toByteArray();
    }

    /** The same moves come to the same thing on either side; a careful hand's worth more than a careless one; and just anything's worth next to nothing. */
    @GameTest(template = EMPTY)
    public static void springsAreAsGoodAsTheHand(GameTestHelper helper) {
        RandomSource random = RandomSource.create(6L);
        for (SpringPreset preset : SpringPreset.values()) {
            SpringDesign design = preset.design;
            for (boolean whole : design.what.isDry() ? new boolean[] {true, false} : new boolean[] {true}) {
                byte[] careful = make(design, whole, 0.0F);
                SpringWork work = SpringWork.of(design, whole, careful);
                check(helper, work.isOver() && work.score() >= SpringMenu.PERFECT && work.verdict().equals("good") && careful.length < 1200, preset + " with care: " + work.score() + ", " + work.verdict() + " in " + careful.length);
                check(helper, SpringWork.of(design, whole, careful).score() == work.score(), "the same again");
                for (float off : new float[] {-0.8F, 0.8F}) {
                    SpringWork shaky = SpringWork.of(design, whole, make(design, whole, off));
                    check(helper, shaky.isOver() && shaky.score() < work.score() - 12 && !shaky.verdict().equals("good"), preset + " with shaking hands: " + shaky.score() + ", " + shaky.verdict());
                }
                byte[] nonsense = new byte[SpringWork.LONGEST];
                random.fork().nextInt();
                for (int at = 0; at < nonsense.length; at++) {
                    nonsense[at] = (byte) random.nextInt(256);
                }
                check(helper, SpringWork.of(design, whole, nonsense).score() < 60 && SpringWork.of(design, whole, new byte[0]).score() <= 10, preset + " made of just anything: " + SpringWork.of(design, whole, nonsense).score());
            }
        }
        helper.succeed();
    }

    private static List<ItemStack> carried(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    private static void pay(ServerPlayer player, SpringDesign design) {
        for (SizedIngredient material : design.materials()) {
            player.getInventory().add(material.getItems()[0].copyWithCount(material.count()));
        }
    }

    /** From a drawing to something with a name on it: paid for, given back if it's thought better of, and gone once it's been bent. And springs that have sagged are hardened again. */
    @GameTest(template = EMPTY)
    public static void makesSprings(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            SpringDesign design = SpringPreset.ELEPHANT.design.with(Pick.WIRE, 18);
            BlockPos at = new BlockPos(3, 2, 3);
            helper.setBlock(at.below(), Blocks.STONE);
            helper.setBlock(at, ModBlocks.SPRING_BENCH.get());
            player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
            SpringMenu menu = SpringMenu.create(6, player, helper.absolutePos(at));
            player.containerMenu = menu;
            check(helper, menu.stillValid(player) && !menu.start(design, true, true), "it's not made of nothing");
            pay(player, design);
            check(helper, menu.canMake(design), "that's all it takes");
            check(helper, !menu.start(design.with(Pick.LENGTH, 0).with(Pick.TURNS, 18), true, true), "what can't be made isn't");
            menu.act(player, new SpringMakingPayload(SpringMakingPayload.START, design, true, true, new byte[0]));
            check(helper, carried(player).isEmpty() && !menu.start(design, true, true), "it's on the bench: " + carried(player));
            menu.act(player, new SpringMakingPayload(SpringMakingPayload.STOP, design, true, true, new byte[0]));
            check(helper, menu.canMake(design), "and back off it");
            menu.start(design, true, true);
            menu.act(player, new SpringMakingPayload(SpringMakingPayload.USED, design, true, true, new byte[0]));
            menu.act(player, new SpringMakingPayload(SpringMakingPayload.STOP, design, true, true, new byte[0]));
            check(helper, carried(player).isEmpty() && menu.times() == 0, "what's been bent is gone");
            // All in a moment, it can't have been done well.
            byte[] trace = make(design, true, 0.0F);
            pay(player, design);
            menu.start(design, true, true);
            menu.done(trace);
            check(helper, menu.times() == 1 && menu.result() < 50 && !AdvancementGameTests.earned(player, "spring_in_your_step"), "done in no time: " + menu.result());
            player.getInventory().clearContent();
            pay(player, design);
            check(helper, menu.start(design, true, true), "again");
            menu.waited(trace.length);
            menu.done(trace);
            ItemStack made = carried(player).getFirst();
            check(helper, carried(player).size() == 1 && design.equals(CustomPartItem.of(made).design()), "one, to the drawing: " + made);
            check(helper, CustomPartItem.craft(made).level() == Workmanship.GOOD && CustomPartItem.craft(made).maker().equals(player.getGameProfile().getName()), "with a name on: " + CustomPartItem.craft(made));
            check(helper, menu.result() >= SpringMenu.PERFECT && menu.times() == 2 && AdvancementGameTests.earned(player, "spring_in_your_step") && AdvancementGameTests.earned(player, "boing") && AdvancementGameTests.earned(player, "stiff_upper_lip"),
                    "as good as anybody makes them: " + menu.result());
            // They've sagged since.
            check(helper, menu.sagged() == null && !menu.start(design, false, true), "there's nothing wrong with new ones");
            player.getInventory().clearContent();
            player.getInventory().selected = 0;
            player.getInventory().setItem(0, CustomPartItem.stack(CustomPartItem.fitted(made, 0).withSetting(4)));
            check(helper, menu.sagged() != null && Tired.of(menu.sagged()) == 4 && menu.start(design, false, true), "those have sagged");
            menu.done(new byte[0]);
            check(helper, Tired.of(menu.sagged()) == 2 && !AdvancementGameTests.earned(player, "spring_cleaning"), "half as much, for no trouble at all");
            byte[] again = make(design, false, 0.0F);
            menu.start(design, false, true);
            menu.waited(again.length);
            menu.done(again);
            check(helper, menu.sagged() == null && design.equals(CustomPartItem.of(player.getInventory().getItem(0)).design()) && AdvancementGameTests.earned(player, "spring_cleaning"), "and as good as new, for some");
            check(helper, CustomPartItem.craft(player.getInventory().getItem(0)).maker().equals(player.getGameProfile().getName()), "they're still whoever's they were");
            player.getInventory().setItem(0, CustomPartItem.stack(CustomPartItem.fitted(made, 0).withSetting(Tired.WORST)));
            check(helper, menu.sagged() == null && !menu.start(design, false, true), "there's no mending broken ones");
            for (SpringPreset preset : List.of(SpringPreset.HOT_LAP, SpringPreset.GOLD_RUSH, SpringPreset.BANANA)) {
                player.getInventory().clearContent();
                pay(player, preset.design);
                byte[] fill = make(preset.design, true, 0.0F);
                check(helper, menu.start(preset.design, true, false), "and " + preset);
                menu.waited(fill.length);
                menu.done(fill);
                check(helper, menu.result() >= SpringMenu.PERFECT && preset.design.equals(CustomPartItem.of(carried(player).getFirst()).design()) && CustomPartItem.craft(carried(player).getFirst()).maker().isEmpty(), "nobody has to say who made it");
                check(helper, AdvancementGameTests.earned(player, preset == SpringPreset.HOT_LAP ? "shock_therapy" : "stick_a_fork_in_it"), "and that's the first of those: " + preset);
            }
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- on a car, or a motorcycle ----

    /** They go wherever a ready-made one does, and are there to see; and nowhere that has its springs built in. */
    @GameTest(template = EMPTY)
    public static void springsGoWhereOthersDo(GameTestHelper helper) {
        int cars = 0;
        int bikes = 0;
        for (CarType type : CarType.values()) {
            if (!type.isCustom()) {
                continue;
            }
            FrameKind frame = FrameKind.of(type);
            Build whole = Examples.of(type);
            if (frame.isMotorcycle()) {
                for (SpringPreset preset : SpringPreset.all(What.FORK)) {
                    Fitted fork = fitted(preset.design);
                    Component no = Assembly.refusal(frame, whole.without(PartSlot.FRONT_SUSPENSION), PartSlot.FRONT_SUSPENSION, fork);
                    // (its clamps are held by it, and come off first)
                    check(helper, frame.takes(PartSlot.FRONT_SUSPENSION, fork.part()), type.id() + " takes " + preset + ": " + said(no));
                    Build build = whole.with(PartSlot.FRONT_SUSPENSION, fork);
                    check(helper, new BuildStats(frame, build).problems.equals(new BuildStats(frame, whole).problems), type.id() + " rides with it");
                    List<Layout.Piece> pieces = Layout.of(frame, build).pieces(PartSlot.FRONT_SUSPENSION, fork.part());
                    check(helper, !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 60), "it's there on a " + type.id());
                    bikes++;
                }
                check(helper, !frame.takes(PartSlot.FRONT_SUSPENSION, CustomParts.get("suspension_arms")), "and nothing a car has");
                if (!frame.has(PartSlot.REAR_SHOCKS)) {
                    continue;
                }
                check(helper, Assembly.refusal(frame, whole.with(PartSlot.REAR_SUSPENSION, tight("swingarm_mono")).without(PartSlot.REAR_SHOCKS), PartSlot.REAR_SHOCKS, fitted(SpringPreset.BANANA.design)) != null,
                        type.id() + " has no room for shocks on a swingarm with some built in");
                for (String arm : List.of("swingarm_dual", "swingarm_linkage")) {
                    Build bare = whole.with(PartSlot.REAR_SUSPENSION, tight(arm)).without(PartSlot.REAR_SHOCKS);
                    check(helper, new BuildStats(frame, bare).problems.stream().anyMatch(problem -> problem.slot() == PartSlot.REAR_SHOCKS), "it wants some on a " + arm);
                    for (SpringPreset preset : SpringPreset.all(What.COILOVER)) {
                        Fitted shocks = fitted(preset.design);
                        Component no = Assembly.refusal(frame, bare, PartSlot.REAR_SHOCKS, shocks);
                        check(helper, no == null, type.id() + " takes " + preset + " on a " + arm + ": " + said(no));
                        Build build = bare.with(PartSlot.REAR_SHOCKS, shocks);
                        check(helper, new BuildStats(frame, build).problems.equals(new BuildStats(frame, whole).problems), "and rides with it: " + new BuildStats(frame, build).problems);
                        check(helper, Layout.of(frame, build).pieces(PartSlot.REAR_SHOCKS, shocks.part()).size() == (BikeShocks.isTwin(build.part(PartSlot.REAR_SUSPENSION)) ? 2 : 1), "there's one on each side, or one in the middle");
                    }
                    check(helper, !frame.takes(PartSlot.REAR_SHOCKS, CustomParts.get("shocks_race")) && !frame.takes(PartSlot.REAR_SHOCKS, fitted(SpringPreset.HOT_LAP.design).part()), "a car's don't fit");
                }
                continue;
            }
            check(helper, !frame.has(PartSlot.FRONT_SHOCKS) || !frame.takes(PartSlot.FRONT_SHOCKS, fitted(SpringPreset.BANANA.design).part()), "a motorcycle's don't fit a " + type.id());
            if (!frame.has(PartSlot.FRONT_SPRINGS)) {
                continue;
            }
            Build arms = whole.with(PartSlot.FRONT_SUSPENSION, tight("suspension_arms")).with(PartSlot.REAR_SUSPENSION, tight("suspension_arms"));
            if (!frame.takes(PartSlot.FRONT_SUSPENSION, CustomParts.get("suspension_arms"))) {
                continue;
            }
            for (SpringPreset preset : SpringPreset.values()) {
                if (preset.design.what.isForBikes()) {
                    continue;
                }
                for (PartSlot slot : preset.design.what.isDry() ? List.of(PartSlot.FRONT_SPRINGS, PartSlot.REAR_SPRINGS) : List.of(PartSlot.FRONT_SHOCKS, PartSlot.REAR_SHOCKS)) {
                    Fitted made = fitted(preset.design);
                    Component no = Assembly.refusal(frame, arms.without(slot), slot, made);
                    check(helper, no == null, type.id() + " takes " + preset + ": " + said(no));
                    List<Layout.Piece> pieces = Layout.of(frame, arms.with(slot, made)).pieces(slot, made.part());
                    check(helper, !pieces.isEmpty() && pieces.stream().allMatch(piece -> piece.mesh.faces > 40), "they're there under a " + type.id());
                    cars++;
                }
            }
        }
        check(helper, cars > 200 && bikes >= 40, "they go on that many: " + cars + ", " + bikes);
        helper.succeed();
    }

    private static Handling handling(CarType type, Build build) {
        FrameKind frame = FrameKind.of(type);
        return Handling.of(frame, build, new BuildStats(frame, build).mass);
    }

    /** A motorcycle's as good as its springs are for its weight, and its oil for its springs; and clicking it round makes up for what isn't. */
    @GameTest(template = EMPTY)
    public static void motorcyclesRideOnTheirSprings(GameTestHelper helper) {
        CarType type = CarType.CAFE_FRAME;
        FrameKind frame = FrameKind.of(type);
        Build whole = Examples.of(type);
        check(helper, handling(type, whole).isPlain() && handling(type, whole).bike == null, "one that came as it is rides as it did");
        Build set = whole.with(PartSlot.FRONT_SUSPENSION, fitted(SpringPreset.GOLD_RUSH.design)).with(PartSlot.REAR_SUSPENSION, tight("swingarm_dual")).with(PartSlot.REAR_SHOCKS, fitted(SpringPreset.BANANA.design));
        Handling good = handling(type, set);
        check(helper, good.bike != null && good.bike.front.built && good.bike.back.built, "this one's set up");
        for (Clicks.Which which : Clicks.Which.values()) {
            Fitted fork = set.get(PartSlot.FRONT_SUSPENSION);
            Handling less = handling(type, set.with(PartSlot.FRONT_SUSPENSION, Clicks.turned(fork, which, -8)));
            Handling more = handling(type, set.with(PartSlot.FRONT_SUSPENSION, Clicks.turned(fork, which, 8)));
            switch (which) {
                case PRELOAD -> check(helper, less.bike.front.sag > good.bike.front.sag + 0.1 && more.bike.front.sag < good.bike.front.sag - 0.1 && less.bike.steeper > more.bike.steeper, "wound up it sits higher, and turns in slower");
                case SQUASH -> check(helper, less.bike.front.squash < good.bike.front.squash && more.bike.dive < less.bike.dive && less.bike.front.rebound == more.bike.front.rebound, "harder going in dives less");
                case REBOUND -> check(helper, less.bike.front.rebound < more.bike.front.rebound && less.bike.front.squash == more.bike.front.squash, "and coming out's another thing");
            }
            check(helper, less.cornering < good.cornering + 0.02 && more.cornering < good.cornering + 0.02, "and either way it's no better: " + which);
        }
        Build soft = set.with(PartSlot.FRONT_SUSPENSION, fitted(SpringPreset.GOLD_RUSH.design.with(Pick.RATE, 1)));
        Build stiff = set.with(PartSlot.FRONT_SUSPENSION, fitted(SpringPreset.GOLD_RUSH.design.with(Pick.RATE, 24)));
        check(helper, handling(type, soft).bike.front.verdict().equals("low") && handling(type, stiff).bike.front.verdict().equals("high"), "too soft sits too low, and too stiff too high");
        check(helper, handling(type, soft).cornering < good.cornering && handling(type, stiff).cornering < good.cornering, "and neither holds on as well");
        check(helper, new BuildStats(frame, set.with(PartSlot.FRONT_SUSPENSION, fitted(SpringPreset.LONG_SHOT.design))).turnRate < new BuildStats(frame, set).turnRate, "one that's a town ahead takes its time turning");
        helper.succeed();
    }

    /** What's asked for more than its steel can stand sags a bit each time; asked for far too much, it snaps; and it's lower and softer for it. */
    @GameTest(template = EMPTY)
    public static void springsSagAndSnap(GameTestHelper helper) {
        Examples.Wild truck = Examples.sprung("bounce_house");
        CustomCar car = MovingPartsGameTests.ready(CustomCarGameTests.car(helper, truck.type()), truck.build());
        run(helper, car::discard, () -> {
            for (int i = 0; i < 6; i++) {
                Tired.landed(car, 1.5);
            }
            check(helper, Tired.of(car.build().get(PartSlot.FRONT_SPRINGS)) == 0, "good ones don't mind a hop");
            SpringDesign cheap = SpringDesign.plain(What.SPRINGS);
            Build build = truck.build().with(PartSlot.FRONT_SPRINGS, fitted(cheap)).with(PartSlot.REAR_SPRINGS, fitted(SpringPreset.ELEPHANT.design));
            car.setBuild(build);
            Tired.landed(car, 1.0);
            check(helper, Tired.of(car.build().get(PartSlot.FRONT_SPRINGS)) == 0, "a curb's nothing");
            Tired.landed(car, 1.5);
            check(helper, Tired.of(car.build().get(PartSlot.FRONT_SPRINGS)) == 1 && Tired.of(car.build().get(PartSlot.REAR_SPRINGS)) == 0, "the thin ones sag: " + Tired.of(car.build().get(PartSlot.FRONT_SPRINGS)));
            for (int i = 0; i < 9; i++) {
                Tired.landed(car, 1.5);
            }
            Fitted sagged = car.build().get(PartSlot.FRONT_SPRINGS);
            check(helper, Tired.of(sagged) == Tired.SAGGED && !Tired.isBroken(sagged) && Tired.lowers(sagged) > 0.8F && Tired.left(sagged) < 0.9F, "as far as they'll go without snapping: " + Tired.of(sagged));
            SpringDesign thread = cheap.with(Pick.WIRE, 4).with(Pick.WIDTH, 4).with(Pick.TURNS, 0).with(Pick.LENGTH, 20);
            car.setBuild(build.with(PartSlot.FRONT_SPRINGS, fitted(thread)));
            Tired.landed(car, 2.0);
            check(helper, Tired.isBroken(car.build().get(PartSlot.FRONT_SPRINGS)) && car.stats().canRun(), "three thin turns snap, and it limps home: " + thread.coil().safe(SpringSums.load(car.stats().mass)));
            check(helper, handling(truck.type(), car.build()).front.damped > handling(truck.type(), build).front.damped, "it's softer for it");
            car.setBuild(truck.build().with(PartSlot.FRONT_SPRINGS, tight("springs_touring")).with(PartSlot.REAR_SPRINGS, tight("springs_touring")));
            Tired.landed(car, 9.0);
            check(helper, car.build().get(PartSlot.FRONT_SPRINGS).setting() == 0, "ready-made ones never do");
        });
        car.discard();
        helper.succeed();
    }

    /** With a spanner in hand, whoever's car it is can click it round, and nobody else; and only as far as it goes. */
    @GameTest(template = EMPTY)
    public static void clicksShocksRound(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            Examples.Wild chicken = Examples.sprung("spring_chicken");
            Build loose = chicken.build().with(PartSlot.REAR_SHOCKS, Clicks.turned(chicken.build().get(PartSlot.REAR_SHOCKS), Clicks.Which.PRELOAD, -8));
            CustomCar bike = MovingPartsGameTests.ready(CustomCarGameTests.car(helper, chicken.type()), loose);
            player.moveTo(bike.position().add(1.4, 0.0, 0.0));
            check(helper, Spannering.mayNot(player, bike) == null && !Spannering.isAtIt(player, bike), "it could be, with a spanner");
            Spannering.turn(player, bike, true, 0, 3);
            check(helper, bike.build().equals(loose), "not without one");
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SHOCK_SPANNER.get()));
            Spannering.turn(player, bike, true, 0, 3);
            check(helper, Clicks.of(bike.build().get(PartSlot.FRONT_SUSPENSION)).preload() == 3, "three clicks up");
            Spannering.turn(player, bike, false, 2, 99);
            check(helper, Clicks.of(bike.build().get(PartSlot.REAR_SHOCKS)).equals(new Clicks(-8, 0, Clicks.MOST)), "and no further than it goes: " + Clicks.of(bike.build().get(PartSlot.REAR_SHOCKS)));
            Spannering.turn(player, bike, true, 7, 1);
            Spannering.turn(player, bike, true, -1, 1);
            Spannering.turn(player, bike, true, Spannering.BOTH, 1);
            check(helper, Clicks.of(bike.build().get(PartSlot.FRONT_SUSPENSION)).equals(new Clicks(3, 0, 0)), "there's no such knob on it");
            check(helper, !AdvancementGameTests.earned(player, "goldilocks"), "that's not right yet");
            Spannering.turn(player, bike, false, 2, 0);
            Spannering.turn(player, bike, true, 0, 0);
            check(helper, !AdvancementGameTests.earned(player, "goldilocks"), "its tail's still too low");
            Spannering.turn(player, bike, false, 0, 0);
            check(helper, AdvancementGameTests.earned(player, "goldilocks"), "now it is");
            bike.discard();
            Examples.Wild truck = Examples.sprung("bounce_house");
            CustomCar car = MovingPartsGameTests.ready(CustomCarGameTests.car(helper, truck.type()), truck.build());
            player.moveTo(car.position().add(1.8, 0.0, 0.0));
            Spannering.turn(player, car, true, Spannering.BOTH, 2);
            check(helper, car.build().get(PartSlot.FRONT_SHOCKS).setting() == 2, "one knob for both ways");
            car.setBuild(Examples.of(truck.type()));
            check(helper, Spannering.mayNot(player, car) != null, "there's nothing on that to turn");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** What's on a motorcycle's fork and its swingarm goes with them when it dives and squats, and what's on its frame doesn't. */
    @GameTest(template = EMPTY)
    public static void whatMovesGoesWithTheWheel(GameTestHelper helper) {
        for (Examples.Wild each : List.of(Examples.sprung("spring_chicken"), Examples.sprung("fork_lift"), Examples.sprung("fork_in_the_road"))) {
            Layout layout = Layout.of(FrameKind.of(each.type()), each.build());
            for (PartSlot slot : each.build().slots()) {
                for (Layout.Piece piece : layout.pieces(slot, each.build().part(slot))) {
                    float least = 1.0F;
                    float most = 0.0F;
                    for (int face = 0; face < piece.mesh.faces; face++) {
                        for (int corner = 0; corner < 4; corner++) {
                            float share = BikeSprings.moves(layout, piece) ? BikeSprings.share(layout, piece, face, corner) : 0.0F;
                            check(helper, share >= 0.0F && share <= 1.0F, "all of the way, or some of it, or none: " + share);
                            least = Math.min(least, share);
                            most = Math.max(most, share);
                        }
                    }
                    switch (slot) {
                        case FRONT_SUSPENSION -> check(helper, least == 0.0F && most == 1.0F, each.id() + "'s fork stays at the top and moves at the foot: " + least + ", " + most);
                        case REAR_SHOCKS -> check(helper, least < 0.1F && most > 0.9F, each.id() + "'s shocks are squashed: " + least + ", " + most);
                        case ENGINE, FUEL_TANK -> check(helper, most == 0.0F, each.id() + "'s " + slot.id() + " stays on its frame");
                        default -> {
                        }
                    }
                }
            }
        }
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
    public static void springsHaveWordsAndRecipes(GameTestHelper helper) throws java.io.IOException {
        JsonObject words;
        try (var in = new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)) {
            words = JsonParser.parseReader(in).getAsJsonObject();
        }
        List<String> keys = new ArrayList<>(List.of("container.reikocars.spring_bench", "block.reikocars.spring_bench", "item.reikocars.shock_spanner", "item.reikocars.shock_spanner.use1", "item.reikocars.shock_spanner.use2",
                "jei.reikocars.about.spring_bench", "jei.reikocars.about.shock_spanner", "item.reikocars.part.snapped", "item.reikocars.part.sagged", "springs.reikocars.snapped", "springs.reikocars.sagged", "springs.reikocars.no_knobs",
                "springs.reikocars.knob.both", "springs.reikocars.knob.both.about"));
        RandomSource random = RandomSource.create(7L);
        List<SpringDesign> all = new ArrayList<>(Arrays.stream(SpringPreset.values()).map(each -> each.design).toList());
        for (int i = 0; i < 120; i++) {
            all.add(any(random, What.values()[i % 4]));
        }
        Examples.Wild sport = Examples.sprung("shock_value");
        Examples.Wild cafe = Examples.sprung("spring_chicken");
        for (SpringDesign design : all) {
            CustomPart part = CustomParts.get(design.part()).with(design);
            words(part.displayName(), keys);
            words(design.named("").displayName(), keys);
            words(design.what.displayName(), keys);
            PartText.stats(part, Grade.STOCK).forEach(line -> words(line, keys));
            SpringSays.of(design).forEach(line -> words(line.text(), keys));
            for (Examples.Wild on : List.of(sport, cafe)) {
                if (SpringSays.suits(design, FrameKind.of(on.type()))) {
                    SpringSays.on(design, FrameKind.of(on.type()), on.build(), 1300.0, Component.literal("")).forEach(line -> words(line.text(), keys));
                    SpringSays.on(design, FrameKind.of(on.type()), Examples.of(on.type()), 1300.0, Component.literal("")).forEach(line -> words(line.text(), keys));
                }
            }
            for (int at : new int[] {-3, 0, 2}) {
                Clicks.said(part, new Clicks(at, at, at).pack()).forEach(line -> words(line, keys));
            }
        }
        for (What what : What.values()) {
            keys.add("gui.reikocars.springs.tab." + what.key());
            keys.add("gui.reikocars.springs.then." + what.key());
            keys.add("jei.reikocars.about." + what.part);
            keys.add("item.reikocars." + what.part + ".about");
            for (Pick pick : Pick.of(what)) {
                words(pick.displayName(what), keys);
                keys.add("springs.reikocars.pick." + pick.key() + ".hint");
                for (int i = 0; i <= pick.most; i++) {
                    words(pick.says(what, i), keys);
                    if (pick == Pick.STEEL || pick == Pick.WOUND || pick == Pick.FORM || pick == Pick.MAKE) {
                        words(pick.about(i), keys);
                    }
                }
            }
        }
        for (Clicks.Which which : Clicks.Which.values()) {
            words(which.displayName(), keys);
            words(which.about(), keys);
            words(Clicks.text(which, 0), keys);
            words(Clicks.text(which, 2), keys);
            words(Clicks.text(which, -2), keys);
        }
        for (String verdict : List.of("good", "low", "high", "packs", "kicks", "harsh", "bounces")) {
            keys.add("springs.reikocars.verdict." + verdict);
            keys.add("springs.reikocars.advice." + verdict);
        }
        for (String verdict : SpringWork.verdicts()) {
            keys.add("gui.reikocars.springs.verdict." + verdict);
        }
        for (SpringWork.Stage stage : SpringWork.Stage.values()) {
            if (stage != SpringWork.Stage.OVER) {
                keys.add("gui.reikocars.springs.stage." + stage.name().toLowerCase(Locale.ROOT));
            }
        }
        for (String key : List.of("make", "signed", "unsigned", "sign.hint", "harden", "harden.hint", "copy", "copy.hint", "copied", "paste", "pasted", "no_code", "again", "back", "leave", "undo", "undo.hint", "own", "name", "name.hint",
                "preset.hint", "carried", "nothing_near", "nothing_near.bike", "graph.down", "graph.force", "graph.in", "graph.out", "graph.speed", "graph.springs.hint", "graph.oil.hint", "gauge.heat", "gauge.glow", "gauge.soaked", "gauge.speed",
                "gauge.air", "side.left", "side.right", "say.heating", "say.wind", "say.cold_bad", "say.winding_good", "say.ahead_more", "say.behind_more", "say.too_hot", "say.too_cool_bad", "say.dunk_good", "say.steaming", "say.soaked_good",
                "say.pull_good", "say.warming", "say.too_blue_bad", "say.fill", "say.fill_other", "say.spill_bad", "say.full_good", "say.filling", "say.froth_bad", "say.bleed", "say.bleed_up", "say.bleed_down", "say.gas", "say.gas_other",
                "say.gas_bad", "say.gas_good", "say.charging", "verdict.good", "then.hardened", "then.still")) {
            keys.add("gui.reikocars.springs." + key);
        }
        for (String key : List.of("title", "front", "back", "nothing", "sag", "damped")) {
            keys.add("gui.reikocars.clicks." + key);
        }
        for (Examples.Wild each : Examples.sprung()) {
            keys.add("plan.reikocars.idea." + each.id());
        }
        for (String key : keys) {
            check(helper, words.has(key), "words for " + key);
        }
        for (String made : List.of("spring_bench", "shock_spanner")) {
            var recipe = helper.getLevel().getRecipeManager().byKey(ReikoCars.id(made));
            check(helper, recipe.isPresent() && !recipe.get().value().getResultItem(helper.getLevel().registryAccess()).isEmpty(), "there's a recipe for the " + made);
        }
        check(helper, ModBlocks.SPRING_BENCH.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), "and it's dug up with a pickaxe");
        helper.succeed();
    }
}
