package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CarGameTests.vehicle;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.bodyshop.BodyShop;
import com.reiko.cars.bodyshop.Cracks;
import com.reiko.cars.bodyshop.PanelWork;
import com.reiko.cars.bodyshop.PanelWork.Coat;
import com.reiko.cars.bodyshop.Panels;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarDamage.Zone;
import com.reiko.cars.car.CarType;
import com.reiko.cars.composite.Baking;
import com.reiko.cars.composite.Bed;
import com.reiko.cars.composite.Composite;
import com.reiko.cars.composite.CompositeMenu;
import com.reiko.cars.composite.CompositeMenu.Work;
import com.reiko.cars.composite.CompositeShop;
import com.reiko.cars.composite.Fiber;
import com.reiko.cars.composite.HandJob;
import com.reiko.cars.composite.Mold;
import com.reiko.cars.composite.Moldable;
import com.reiko.cars.composite.Rolling;
import com.reiko.cars.composite.Samples;
import com.reiko.cars.composite.Trimming;
import com.reiko.cars.composite.Weave;
import com.reiko.cars.config.CarsConfig;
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
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Rust;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.network.CompositePayload;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.sheet.PanelShape;
import com.reiko.cars.sheet.SheetMetal;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Body parts of carbon fiber and fiberglass: taking a mold, laying up, baking and trimming, and what they're like on a car. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class CompositeGameTests {
    private static final String EMPTY = "empty";

    private CompositeGameTests() {
    }

    private static List<CustomPart> moldable() {
        return CustomParts.ALL.stream().filter(Moldable::takes).toList();
    }

    // ---- as it's saved ----

    /** All there is to a panel and to a mold is saved, sent, kept by the part as an item and on a car, and there's no making one of rubbish. */
    @GameTest(template = EMPTY)
    public static void compositesAreKept(GameTestHelper helper) {
        CustomPart hood = CustomParts.get("hood_scoop");
        for (Fiber fiber : Fiber.values()) {
            for (Weave weave : Weave.values()) {
                for (DyeColor dye : new DyeColor[] {null, DyeColor.WHITE, DyeColor.BLACK}) {
                    Composite made = new Composite(fiber, weave, true, fiber, 5, dye == null, dye, dye != null, 88, 77, 66, 99);
                    Composite saved = Composite.CODEC.encodeStart(NbtOps.INSTANCE, made).flatMap(tag -> Composite.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow();
                    ByteBuf buffer = Unpooled.buffer();
                    Composite.STREAM_CODEC.encode(buffer, made);
                    check(helper, saved.equals(made) && Composite.STREAM_CODEC.decode(buffer).equals(made) && buffer.readableBytes() == 0, made + " saves and is sent whole");
                    check(helper, Paint.finish(made.paint()) == (made.satin() ? PaintFinish.WOVEN_SATIN : PaintFinish.WOVEN) && Paint.finish(made.look().paint()).isWoven(), "its weave shows");
                    Fitted fitted = Fitted.tight(hood).withComposite(made);
                    check(helper, made.equals(fitted.composite()) && fitted.isWoven() && fitted.color() == made.paint(), "it's on there: " + fitted);
                    Fitted again = Fitted.CODEC.encodeStart(NbtOps.INSTANCE, fitted).flatMap(tag -> Fitted.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow();
                    Fitted.STREAM_CODEC.encode(buffer, fitted);
                    check(helper, again.equals(fitted) && Fitted.STREAM_CODEC.decode(buffer).equals(fitted), "a part keeps it");
                    ItemStack stack = CustomPartItem.stack(fitted);
                    check(helper, made.equals(stack.get(ModDataComponents.COMPOSITE.get())) && CustomPartItem.fitted(stack, hood.kind().bolts).equals(fitted), "and so does the item: " + stack);
                    Fitted red = fitted.withColor(Paint.of(0xFF0000, PaintFinish.GLOSS, null));
                    check(helper, !red.isWoven() && CustomPartItem.fitted(CustomPartItem.stack(red), hood.kind().bolts).equals(red), "painted over, too");
                    Mold mold = new Mold(hood, null, 71, 9, new Mold.Layup(made, Optional.ofNullable(dye), 12345L, dye == null));
                    Mold kept = Mold.CODEC.encodeStart(NbtOps.INSTANCE, mold).flatMap(tag -> Mold.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow();
                    Mold.STREAM_CODEC.encode(buffer, mold);
                    check(helper, kept.equals(mold) && Mold.STREAM_CODEC.decode(buffer).equals(mold) && mold.equals(Mold.of(mold.stack())), "a mold keeps what's in it");
                }
            }
        }
        for (byte[] rubbish : new byte[][] {{}, {0, 4, -1, 1, 1, 1, 1}, {28, 4, -1, 1, 1, 1, 1, 0}, {0, 4, 16, 1, 1, 1, 1, 0}, {0, 4, -2, 1, 1, 1, 1, 0}}) {
            check(helper, Composite.of(rubbish) == null, "that isn't one: " + java.util.Arrays.toString(rubbish));
        }
        check(helper, Composite.of(new byte[] {-1 & ~28, 127, -1, 127, -128, 5, 100, 0}).quality() <= 100, "numbers there can't be are put right");
        // A build and its blueprint have it in them.
        Build build = panels(Examples.of(CarType.MIDSIZE_FRAME), Composite.CARBON);
        Blueprint print = new Blueprint("Feather", "Somebody", CarType.MIDSIZE_FRAME, build, 0x123456, com.reiko.cars.tuning.Livery.PLAIN);
        Blueprint copy = Blueprint.CODEC.encodeStart(NbtOps.INSTANCE, print).flatMap(tag -> Blueprint.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow();
        check(helper, build.slots().stream().allMatch(slot -> java.util.Objects.equals(build.get(slot).composite(), copy.build().get(slot).composite())), "a blueprint has it");
        helper.succeed();
    }

    /** {@code build} with every panel it can be made of {@code composite}. */
    private static Build panels(Build build, Composite composite) {
        Build out = build;
        for (PartSlot slot : build.slots()) {
            if (Moldable.takes(build.get(slot).part())) {
                out = out.with(slot, build.get(slot).withComposite(composite));
            }
        }
        return out;
    }

    // ---- which parts, and what they're worth ----

    /** Every panel somebody'd paint can be made of cloth, whatever it's for, and nothing else: each has a bed to roll and an edge to cut. */
    @GameTest(template = EMPTY)
    public static void panelsTakeCloth(GameTestHelper helper) {
        List<CustomPart> all = moldable();
        check(helper, all.size() > 170, all.size() + " parts can be");
        for (String id : List.of("hood_scoop", "fenders_wide", "door_plain", "bumper_front_smooth", "spoiler_ducktail", "roof_hard", "tank_teardrop", "mudguard_sport", "farm_fenders_shell", "nose_sled_race")) {
            check(helper, Moldable.takes(CustomParts.get(id)), id + " can");
        }
        for (String id : List.of("hood_carbon", "roof_soft", "rim_five_spoke", "bumper_front_chrome", "mirror_chrome", "belt_drive")) {
            check(helper, !Moldable.takes(CustomParts.get(id)), id + " can't");
            check(helper, Fitted.tight(CustomParts.get(id)).withComposite(Composite.CARBON).composite() == null, "nor is it ever");
        }
        for (CustomPart part : all) {
            Bed bed = Bed.of(part, null);
            check(helper, bed.covered > 20 && bed.columns * bed.rows >= bed.covered, part.id() + " has room for a roller: " + bed.covered);
            check(helper, Moldable.sheets(part) >= 1 && Moldable.sheets(part) <= 5, part.id() + " takes " + Moldable.sheets(part));
            for (Work work : new Work[] {Work.MOLD, Work.LAYUP}) {
                ItemStack stack = work == Work.MOLD ? CustomPartItem.fresh(part) : Mold.off(Fitted.tight(part), 90).stack();
                for (SizedIngredient each : CompositeMenu.materials(work, stack, Samples.CUBES, DyeColor.RED)) {
                    check(helper, each.count() > 0 && each.count() <= 64 && each.getItems().length > 0, part.id() + " takes " + each.count() + " to " + work);
                }
            }
            Fitted made = Fitted.tight(part).withComposite(Composite.CARBON);
            check(helper, made.mass() < Fitted.tight(part).mass() * 0.6F, part.id() + " is lighter: " + made.mass());
            check(helper, made.withRust(2).rust() == Rust.CLEAN && made.withPlating(com.reiko.cars.plating.Plating.POLISHED).plating() == null, "it doesn't rust, and it can't be plated");
        }
        helper.succeed();
    }

    /** Glass is cheap and hardens anywhere; carbon's light and strong, and wants an autoclave; and poor work costs weight, strength and worth. */
    @GameTest(template = EMPTY)
    public static void clothHasItsWays(GameTestHelper helper) {
        Composite carbon = Composite.CARBON;
        Composite glass = Composite.FIBERGLASS;
        check(helper, carbon.weight() < glass.weight() && glass.weight() < 0.6F && carbon.weight() > 0.1F, "carbon " + carbon.weight() + ", glass " + glass.weight());
        check(helper, carbon.strength() > 0.85F && glass.strength() < carbon.strength() && Samples.ARAMID.strength() > carbon.strength(), "carbon " + carbon.strength() + ", glass " + glass.strength() + ", aramid " + Samples.ARAMID.strength());
        float was = 0.0F;
        for (int layers = Composite.FEWEST; layers <= Composite.MOST; layers++) {
            Composite more = carbon.withLayers(Fiber.CARBON, layers, false);
            Composite core = carbon.withLayers(Fiber.CARBON, layers, true);
            check(helper, more.strength() > was && more.weight() < 1.0F, layers + " layers are stronger: " + more.strength());
            check(helper, core.strength() > more.strength() + 0.05F && core.weight() < more.weight() + 0.05F, "and with a core more so");
            was = more.strength();
        }
        check(helper, Mold.byItself(glass) > Mold.byItself(carbon) + 20, "by themselves: glass " + Mold.byItself(glass) + ", carbon " + Mold.byItself(carbon));
        Composite poor = carbon.withWork(20, 30, 20, 40);
        CustomPart hood = CustomParts.get("hood_scoop");
        check(helper, poor.weight() > carbon.weight() && poor.strength() < carbon.strength() * 0.75F && poor.value(hood) < carbon.value(hood) * 0.6 && poor.value(hood) > 0.0, "poor work: " + poor.strength() + ", " + poor.value(hood));
        check(helper, poor.quality() < 30 && poor.flaws() == 2 && carbon.quality() == 100 && carbon.flaws() == 0, "and it shows: " + poor.quality());
        check(helper, carbon.look().equals(carbon.withLayers(Fiber.GLASS, 6, true).look()), "what's inside doesn't");
        // On a car.
        CustomCar car = (CustomCar) vehicle(helper, CarType.MIDSIZE_FRAME, 4.5, 4.5);
        Build steel = Examples.of(CarType.MIDSIZE_FRAME);
        Build light = panels(steel, carbon);
        car.setBuild(steel);
        double heavy = car.mass();
        double quick = car.stats().mass;
        car.setBuild(light);
        check(helper, car.mass() < heavy - 60.0 && car.stats().mass < quick - 60.0, "a whole car's lighter: " + heavy + " to " + car.mass());
        long usual = Worth.of(CarType.MIDSIZE_FRAME, steel, CarCondition.NEW, 0.0F).total();
        long rich = Worth.of(CarType.MIDSIZE_FRAME, light, CarCondition.NEW, 0.0F).total();
        check(helper, rich > usual, "and worth more: " + usual + " to " + rich);
        car.discard();
        helper.succeed();
    }

    // ---- words ----

    private static void words(GameTestHelper helper, JsonObject lang, Component name) {
        if (name.getContents() instanceof TranslatableContents words) {
            check(helper, lang.has(words.getKey()), "there are words for " + words.getKey());
            for (Object each : words.getArgs()) {
                if (each instanceof Component inner) {
                    words(helper, lang, inner);
                }
            }
        }
        name.getSiblings().forEach(each -> words(helper, lang, each));
    }

    /** Whatever's to be said of them has words. */
    @GameTest(template = EMPTY)
    public static void compositesHaveWords(GameTestHelper helper) {
        JsonObject lang = JsonParser.parseReader(new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        CustomPart hood = CustomParts.get("hood_scoop");
        List<String> keys = new ArrayList<>();
        for (Fiber fiber : Fiber.values()) {
            words(helper, lang, fiber.displayName());
            words(helper, lang, fiber.shortName());
            keys.add("composite.reikocars.fiber." + fiber.name().toLowerCase(java.util.Locale.ROOT) + ".hint");
            for (Weave weave : Weave.values()) {
                words(helper, lang, weave.displayName());
                keys.add("composite.reikocars.weave." + weave.name().toLowerCase(java.util.Locale.ROOT) + ".hint");
                for (boolean other : new boolean[] {false, true}) {
                    Composite made = new Composite(fiber, weave, other, fiber, 3, other, null, false, 100, 100, 100, 100);
                    words(helper, lang, made.material());
                    words(helper, lang, made.cloth());
                    List<Component> tooltip = new ArrayList<>();
                    made.addTo(tooltip, hood, other);
                    tooltip.forEach(line -> words(helper, lang, line));
                    ItemStack stack = CustomPartItem.stack(Fitted.tight(hood).withComposite(made));
                    words(helper, lang, stack.getHoverName());
                    check(helper, stack.getHoverName().getString().length() < 48, "that's no name: " + stack.getHoverName().getString());
                }
            }
        }
        for (CompositeShop shop : CompositeShop.values()) {
            words(helper, lang, shop.displayName());
            keys.add("gui.reikocars.composite.nothing." + shop.getSerializedName());
            keys.add("gui.reikocars.composite.about." + shop.getSerializedName());
        }
        for (Work work : Work.values()) {
            String name = work.name().toLowerCase(java.util.Locale.ROOT);
            keys.add("gui.reikocars.composite.do." + name);
            keys.add("gui.reikocars.composite.then." + name);
        }
        for (String row : List.of("direction", "backing", "layers", "core", "coat", "color")) {
            keys.add("gui.reikocars.composite.row." + row);
            keys.add("gui.reikocars.composite.row." + row + ".hint");
        }
        for (String verdict : List.of("layup.good", "layup.bubbles", "layup.dry", "layup.rich", "trim.good", "trim.gaps", "trim.off", "trim.shaky", "bake.good", "bake.no_pressure", "bake.early", "bake.late", "bake.hot", "bake.cold")) {
            keys.add("gui.reikocars.composite.verdict." + verdict);
        }
        for (String id : List.of("fiberglass_cloth", "carbon_cloth", "aramid_cloth", "epoxy_resin", "honeycomb_core", "panel_mold", "patch_kit")) {
            keys.add("item.reikocars." + id);
        }
        for (String key : keys) {
            check(helper, lang.has(key) && !lang.get(key).getAsString().isBlank(), "there are words for " + key);
        }
        List<ItemStack> samples = Samples.all();
        check(helper, samples.size() == 8 && samples.stream().allMatch(stack -> Mold.of(stack) != null || stack.has(ModDataComponents.COMPOSITE.get())), "and samples to look at: " + samples);
        helper.succeed();
    }

    // ---- doing it ----

    private static int score(HandJob job, byte[] trace) {
        job.replay(trace, HandJob.LONGEST);
        return job.score();
    }

    /** With care each of the three comes out fine, whatever it's done to, and any old how it doesn't. */
    @GameTest(template = EMPTY)
    public static void careShowsInTheWeave(GameTestHelper helper) {
        byte[] nonsense = new byte[HandJob.LONGEST * 2];
        new java.util.Random(4).nextBytes(nonsense);
        for (String id : List.of("hood_scoop", "door_plain", "fenders_wide", "spoiler_lip", "mirror_door", "tank_teardrop", "bumper_front_smooth", "roof_hard", "rear_wagon")) {
            Bed bed = Bed.of(CustomParts.get(id), null);
            for (Weave weave : id.equals("hood_scoop") ? Weave.values() : new Weave[] {Weave.TWILL}) {
                byte[] trace = SteadyHands.all(new Rolling(bed, 4, weave));
                int good = score(new Rolling(bed, 4, weave), trace);
                check(helper, good >= 88 && trace.length < 2000, id + " of " + weave + " rolled: " + good + " in " + trace.length / 2);
                check(helper, score(new Rolling(bed, 4, weave), java.util.Arrays.copyOf(trace, trace.length / 5)) < good - 30, "half done is not done");
            }
            check(helper, score(new Rolling(bed, 4, Weave.TWILL), nonsense) < 60, "nor is just anything: " + score(new Rolling(bed, 4, Weave.TWILL), nonsense) + " for " + id);
            byte[] cut = SteadyHands.all(new Trimming(bed));
            check(helper, score(new Trimming(bed), cut) >= 95, id + " trimmed: " + score(new Trimming(bed), cut));
            check(helper, score(new Trimming(bed), nonsense) < 40, "and any old how: " + score(new Trimming(bed), nonsense));
        }
        for (Fiber fiber : Fiber.values()) {
            byte[] trace = SteadyHands.all(new Baking(fiber));
            check(helper, score(new Baking(fiber), trace) >= 95 && trace.length == Baking.TAKES * 2, fiber + " baked: " + score(new Baking(fiber), trace));
            byte[] cold = new byte[Baking.TAKES * 2];
            check(helper, score(new Baking(fiber), cold) < 25, "with no heat at all: " + score(new Baking(fiber), cold));
            byte[] dry = trace.clone();
            for (int i = 1; i < dry.length; i += 2) {
                dry[i] &= Baking.HEAT;
            }
            check(helper, score(new Baking(fiber), dry) < 80, "with no pressure: " + score(new Baking(fiber), dry));
            check(helper, score(new Baking(fiber), nonsense) < 60, "nor is just anything: " + score(new Baking(fiber), nonsense));
        }
        for (HandJob job : new HandJob[] {new Rolling(Bed.of(CustomParts.get("hood_scoop"), null), 4, Weave.TWILL), new Trimming(Bed.of(CustomParts.get("hood_scoop"), null)), new Baking(Fiber.CARBON)}) {
            check(helper, job.score() <= 20 && !job.isUsed() && !job.isOver(), "nothing done is nothing gained: " + job.score());
        }
        helper.succeed();
    }

    private static CompositeMenu open(GameTestHelper helper, ServerPlayer player, CompositeShop shop) {
        BlockPos at = new BlockPos(2 + shop.ordinal() * 3, 2, 3);
        helper.setBlock(at.below(), Blocks.STONE);
        helper.setBlock(at, (shop == CompositeShop.TABLE ? ModBlocks.LAYUP_TABLE : ModBlocks.AUTOCLAVE).get());
        player.moveTo(helper.absoluteVec(new Vec3(3.5, 2.0, 4.5)));
        CompositeMenu menu = CompositeMenu.create(5, player, helper.absolutePos(at), shop);
        player.containerMenu = menu;
        return menu;
    }

    private static void pay(ServerPlayer player, List<SizedIngredient> costs) {
        for (SizedIngredient each : costs) {
            player.getInventory().add(each.getItems()[0].copyWithCount(each.count()));
        }
    }

    private static int count(ServerPlayer player, net.minecraft.world.level.ItemLike item) {
        return player.getInventory().items.stream().filter(stack -> stack.is(item.asItem())).mapToInt(ItemStack::getCount).sum();
    }

    /** Where the mold is, or the part that's made of cloth. */
    private static int find(ServerPlayer player, boolean mold) {
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            ItemStack stack = player.getInventory().items.get(i);
            if (mold ? Mold.of(stack) != null : stack.has(ModDataComponents.COMPOSITE.get())) {
                return i;
            }
        }
        return -1;
    }

    private static void works(GameTestHelper helper, CompositeMenu menu, int slot, Composite plan, DyeColor gel, boolean signed) {
        Work work = menu.work(menu.carried(slot));
        byte[] trace = SteadyHands.all(CompositeMenu.job(work, menu.carried(slot), plan));
        check(helper, menu.start(slot, plan, gel, signed), "started to " + work);
        menu.waited(trace.length / 2);
        menu.done(trace);
        check(helper, menu.result() >= 85, work + " came out " + menu.result());
    }

    /** A hood off somebody's car, a mold off that, and one of carbon out of the mold: laid up, baked, trimmed and signed. */
    @GameTest(template = EMPTY)
    public static void aHoodLaidUpByHand(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CustomPart hood = CustomParts.get("hood_scoop");
            player.getInventory().add(CustomPartItem.fresh(hood));
            CompositeMenu table = open(helper, player, CompositeShop.TABLE);
            check(helper, table.stillValid(player) && table.things().equals(List.of(0)) && table.work(table.carried(0)) == Work.MOLD, "it finds the hood: " + table.things());
            check(helper, !table.start(0, Composite.CARBON, null, false), "a mold takes glass and resin");
            List<SizedIngredient> tooling = CompositeMenu.materials(Work.MOLD, table.carried(0), Composite.CARBON, null);
            pay(player, tooling);
            check(helper, table.start(0, Composite.CARBON, null, false) && count(player, ModItems.EPOXY_RESIN.get()) == 0 && !table.start(0, Composite.CARBON, null, false), "paid for, and started once");
            check(helper, table.carried(0).is(CustomPartItem.fresh(hood).getItem()), "the hood's still there");
            table.act(player, CompositePayload.of(CompositePayload.STOP, 0));
            check(helper, tooling.stream().allMatch(each -> table.carried(each) == each.count()) && table.times() == 0, "thought better of, it's given back");
            works(helper, table, 0, Composite.CARBON, null, false);
            Mold mold = Mold.of(table.carried(find(player, true)));
            check(helper, mold.part() == hood && mold.fine() >= 85 && mold.pulls() >= 17 && mold.isEmpty() && CustomPartItem.of(table.carried(0)) == hood && earned(player, "breaking_the_mold"), "a mold, and the hood besides: " + mold);

            // Laying up: what it's worth to them isn't theirs to say.
            Composite plan = Composite.CARBON.withCloth(Fiber.CARBON, Weave.TWILL, true).withLayers(Fiber.GLASS, 4, true);
            int in = find(player, true);
            check(helper, table.things().getFirst() == in && !table.start(in, plan, null, false), "it takes cloth");
            pay(player, CompositeMenu.materials(Work.LAYUP, table.carried(in), plan, null));
            check(helper, count(player, ModItems.CARBON_CLOTH.get()) == 2 && count(player, ModItems.FIBERGLASS_CLOTH.get()) == 6 && count(player, ModItems.HONEYCOMB_CORE.get()) == 2, "so much of each: " + player.getInventory().items);
            check(helper, table.start(in, plan, null, false), "started");
            table.act(player, CompositePayload.of(CompositePayload.USED, 0));
            table.act(player, CompositePayload.of(CompositePayload.STOP, 0));
            check(helper, count(player, ModItems.CARBON_CLOTH.get()) == 0 && Mold.of(table.carried(in)).isEmpty(), "left once it's wet, that's gone");
            pay(player, CompositeMenu.materials(Work.LAYUP, table.carried(in), plan, null));
            byte[] trace = SteadyHands.all(CompositeMenu.job(Work.LAYUP, table.carried(in), plan));
            table.start(in, plan, null, false);
            table.done(trace);
            check(helper, table.result() < 60 && !Mold.of(table.carried(in)).isEmpty(), "done in no time, it's a poor job: " + table.result());
            check(helper, table.wrong(table.carried(in)) != null && !table.start(in, plan, null, false), "and still wet");
            // Once more, in a fresh mold.
            player.getInventory().items.set(in, mold.stack());
            pay(player, CompositeMenu.materials(Work.LAYUP, table.carried(in), plan, null));
            works(helper, table, in, plan.withWork(100, 100, 100, 100), null, false);
            Mold.Layup layup = Mold.of(table.carried(in)).layup();
            check(helper, layup.composite().wet() == table.result() && layup.composite().cure() == 0 && layup.composite().mold() == mold.fine() && layup.left(helper.getLevel().getGameTime()) > 0L, "laid up: " + layup);
            table.removed(player);

            CompositeMenu autoclave = open(helper, player, CompositeShop.AUTOCLAVE);
            check(helper, autoclave.things().equals(List.of(in)) && autoclave.work(autoclave.carried(in)) == Work.BAKE && autoclave.wrong(autoclave.carried(in)) == null, "in it goes");
            works(helper, autoclave, in, plan, null, false);
            check(helper, Mold.of(autoclave.carried(in)).layup().baked() && (earned(player, "pressure_cooker") || autoclave.result() < 90) && autoclave.wrong(autoclave.carried(in)) != null, "baked, and only once");
            autoclave.removed(player);

            CompositeMenu saw = open(helper, player, CompositeShop.TABLE);
            check(helper, saw.work(saw.carried(in)) == Work.TRIM && saw.wrong(saw.carried(in)) == null, "it's hard");
            works(helper, saw, in, plan, null, true);
            Mold after = Mold.of(saw.carried(in));
            check(helper, after.isEmpty() && after.pulls() == mold.pulls() - 1, "the mold's one pull older");
            Fitted made = CustomPartItem.fitted(saw.carried(find(player, false)), 0);
            check(helper, made.part() == hood && made.composite().withWork(0, 0, 0, 0).equals(plan.withWork(0, 0, 0, 0)) && made.composite().quality() >= 85 && made.isWoven() && made.grade() == Grade.STOCK, "a hood: " + made);
            check(helper, made.craft().isSigned() && made.craft().maker().equals(player.getGameProfile().getName()) && earned(player, "carbon_footprint") && !earned(player, "glass_half_full"), "with a name on it: " + made.craft());
            check(helper, earned(player, "dream_weaver") == made.composite().quality() >= 95, "as good as it gets: " + made.composite().quality());
            check(helper, made.mass() < Fitted.tight(hood).mass() * 0.5F, "and light: " + made.mass());

            // It's painted like any other, and sanded back to its weave.
            int slot = find(player, false);
            check(helper, !saw.sand(slot), "there's no paint on it");
            saw.carried(slot).set(net.minecraft.core.component.DataComponents.DYED_COLOR, new net.minecraft.world.item.component.DyedItemColor(0xB02E26, true));
            check(helper, !CustomPartItem.fitted(saw.carried(slot), 0).isWoven() && saw.sand(slot) && CustomPartItem.fitted(saw.carried(slot), 0).isWoven(), "sanded back");
            saw.removed(player);
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Fiberglass doesn't need an autoclave: left alone it hardens, in whatever color was put in the mold first; and molds wear out. */
    @GameTest(template = EMPTY)
    public static void glassHardensByItself(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            long now = helper.getLevel().getGameTime();
            long cures = CarsConfig.get(CarsConfig.CURE_SECONDS) * 20L;
            Composite wet = Composite.FIBERGLASS.withWork(92, 0, 0, 90);
            Mold mold = new Mold(CustomParts.get("bumper_front_smooth"), null, 90, 1, new Mold.Layup(wet, Optional.of(DyeColor.ORANGE), now - cures + 100L, false));
            player.getInventory().items.set(4, mold.stack());
            CompositeMenu table = open(helper, player, CompositeShop.TABLE);
            check(helper, mold.layup().left(now) == 100L && table.wrong(table.carried(4)) != null && !table.start(4, wet, null, false), "five seconds to go");
            mold = mold.with(new Mold.Layup(wet, Optional.of(DyeColor.ORANGE), now - cures, false));
            player.getInventory().items.set(4, mold.stack());
            check(helper, table.wrong(table.carried(4)) == null, "hard");
            CompositeMenu autoclave = open(helper, player, CompositeShop.AUTOCLAVE);
            check(helper, autoclave.wrong(autoclave.carried(4)) != null, "it's too late to bake it");
            table = open(helper, player, CompositeShop.TABLE);
            works(helper, table, 4, wet, null, false);
            Fitted made = CustomPartItem.fitted(table.carried(find(player, false)), 0);
            check(helper, made.composite().cure() == Mold.byItself(wet) && made.composite().quality() >= 80 && !made.craft().isSigned(), "that's good enough: " + made.composite());
            check(helper, !made.isWoven() && Paint.rgb(made.color()) == Paint.rgb(DyeColor.ORANGE), "orange: " + Integer.toHexString(made.color()));
            check(helper, find(player, true) < 0 && earned(player, "glass_half_full") && !earned(player, "carbon_footprint"), "and that was the last of the mold");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- on a car ----

    private static int worst(CustomCar car, Zone zone, boolean cloth) {
        int out = -1;
        for (int i = PanelWork.first(zone); i < PanelWork.first(zone) + PanelWork.count(zone); i++) {
            if (Panels.of(car).has(i) && Cracks.at(car, i) != null == cloth && (out < 0 || BodyShop.spot(car, i).metal() > BodyShop.spot(car, out).metal())) {
                out = i;
            }
        }
        return out;
    }

    /** What dents steel a little springs back out of carbon, and what dents it a lot cracks that: a patch mends it, and nothing else does. */
    @GameTest(template = "yard")
    public static void lightPanelsSpringBackOrCrack(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            Build steel = Examples.of(CarType.MIDSIZE_FRAME);
            CustomCar car = (CustomCar) vehicle(helper, CarType.MIDSIZE_FRAME, 4.5, 12.0);
            car.setBuild(steel);
            car.setOwner(player);
            check(helper, worst(car, Zone.LEFT, true) < 0, "all steel");
            car.crash(0.32, Mth.HALF_PI);
            float dented = car.condition().damage().left();
            float body = car.condition().body();
            check(helper, dented > 0.03F && body < 1.0F, "steel dents: " + dented);
            // The same again, in the strongest there is.
            Composite strong = Samples.ARAMID.withLayers(Fiber.ARAMID, 8, true);
            check(helper, Cracks.springs(strong) > Cracks.springs(Composite.CARBON) && Cracks.springs(Composite.CARBON) > Cracks.springs(Composite.FIBERGLASS), "how much each takes");
            car.setCondition(CarCondition.NEW);
            car.setBuild(panels(steel, strong));
            int spot = worst(car, Zone.LEFT, true);
            check(helper, spot >= 0, "there's cloth in its side now");
            car.crash(0.32, Mth.HALF_PI);
            // (What's still steel on that side is dented as ever, and where it's hit hardest isn't always the same.)
            check(helper, BodyShop.spot(car, worst(car, Zone.LEFT, true)).metal() <= 0.004F && car.condition().body() > body, "it springs back: " + car.condition().damage() + ", " + car.condition().body() + " to " + body);
            // And harder, in ordinary carbon.
            car.setCondition(CarCondition.NEW);
            car.setBuild(panels(steel, Composite.CARBON));
            car.crash(1.0, Mth.HALF_PI);
            spot = worst(car, Zone.LEFT, true);
            PanelWork.Spot split = BodyShop.spot(car, spot);
            check(helper, split.metal() > 0.05F && split.coat() == Coat.SCRAPED && split.fill() == 0.0F, "cracked: " + split);
            Panels panels = Panels.of(car);
            Vec3 at = BodyShop.inWorld(car, panels, spot);
            Vec3 look = panels.out(spot);
            Vec3 eye = at.add(com.reiko.cars.custom.PartPicker.Spot.of(car).turned(look.x, 0.0, look.z).normalize().scale(1.6)).add(0.0, 0.5, 0.0);
            player.moveTo(eye.x, eye.y - player.getEyeHeight(), eye.z, 0.0F, 0.0F);
            player.lookAt(EntityAnchorArgument.Anchor.EYES, at);
            for (var tool : List.of(ModItems.BODY_HAMMER, ModItems.BODY_FILLER)) {
                ItemStack held = tool.get().getDefaultInstance();
                player.setItemInHand(InteractionHand.MAIN_HAND, held);
                BodyShop.Job job = BodyShop.job(player, held);
                check(helper, job != null && job.spot() == spot && !job.can(), "a crack isn't for " + held + ": " + job);
            }
            ItemStack kit = ModItems.PATCH_KIT.get().getDefaultInstance();
            player.setItemInHand(InteractionHand.MAIN_HAND, kit);
            check(helper, BodyShop.job(player, kit).can(), "but for a patch: " + BodyShop.job(player, kit));
            kit.use(player.level(), player, InteractionHand.MAIN_HAND);
            for (int i = 0; player.isUsingItem() && i < 200 && BodyShop.spot(car, spot).metal() > 0.004F; i++) {
                kit.getItem().onUseTick(player.level(), player, kit, 72000 - i);
            }
            player.stopUsingItem();
            PanelWork.Spot patched = BodyShop.spot(car, spot);
            check(helper, patched.metal() <= 0.004F && patched.fill() > 0.0F && patched.coat() == Coat.BARE && kit.getDamageValue() > 0 && earned(player, "patch_things_up"), "patched: " + patched + ", " + kit.getDamageValue());
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** The three examples are whole, they're light, and their weaves show; and a hood somebody shaped themselves is that shape in carbon, too. */
    @GameTest(template = EMPTY)
    public static void lightExamplesAreAllThere(GameTestHelper helper) {
        check(helper, Examples.light().size() == 3, "three of them");
        for (Examples.Wild each : Examples.light()) {
            FrameKind frame = FrameKind.of(each.type());
            BuildStats stats = new BuildStats(frame, each.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), each.id() + " runs: " + stats.problems);
            Build put = Build.EMPTY;
            Build steel = each.build();
            int woven = 0;
            // (What holds something else up has to be on before that is, whichever comes first.)
            List<PartSlot> left = new ArrayList<>(each.build().slots());
            for (int round = 0; round < 8; round++) {
                for (PartSlot slot : List.copyOf(left)) {
                    if (Assembly.refusal(frame, put, slot, each.build().get(slot)) == null) {
                        put = put.with(slot, each.build().get(slot));
                        left.remove(slot);
                    }
                }
            }
            check(helper, left.isEmpty(), each.id() + " takes all its parts, but for " + left);
            for (PartSlot slot : each.build().slots()) {
                steel = steel.with(slot, each.build().get(slot).withComposite(null));
                woven += each.build().get(slot).isWoven() ? 1 : 0;
            }
            check(helper, woven >= 4, each.id() + " has " + woven + " with the weave showing");
            check(helper, stats.mass < new BuildStats(frame, steel).mass - 10.0, each.id() + " is lighter for it: " + stats.mass);
        }
        PanelShape bulge = com.reiko.cars.sheet.Samples.bulge(SheetMetal.COPPER);
        Fitted shaped = Fitted.tight(CustomParts.get(bulge.panel.part)).withShape(bulge);
        Mold mold = Mold.off(shaped, 90);
        check(helper, bulge.equals(mold.shape()) && mold.bed().covered > 20, "a mold of a hood that's one of a kind: " + mold);
        Fitted made = mold.cast(Composite.CARBON, Composite.CARBON.paint());
        check(helper, bulge.equals(made.shape()) && made.isWoven() && made.mass() < shaped.mass() * 0.4F, "gives one of the same shape: " + made);
        check(helper, Math.abs(made.mass() - Fitted.tight(CustomParts.get(bulge.panel.part)).withShape(com.reiko.cars.sheet.Samples.bulge(SheetMetal.ALLOY)).withComposite(Composite.CARBON).mass()) < 0.2F, "and what that was hammered out of is nothing to it");
        helper.succeed();
    }

    /** The table, the autoclave, the cloth and all can be made, and the two dug up again. */
    @GameTest(template = EMPTY)
    public static void theCompositeShopHasRecipes(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        for (String id : List.of("layup_table", "autoclave", "fiberglass_cloth", "carbon_cloth", "aramid_cloth", "epoxy_resin", "honeycomb_core", "patch_kit")) {
            var recipe = recipes.byKey(ReikoCars.id(id));
            check(helper, recipe.isPresent() && !recipe.get().value().getResultItem(helper.getLevel().registryAccess()).isEmpty(), "there's a recipe for " + id);
        }
        for (var block : List.of(ModBlocks.LAYUP_TABLE, ModBlocks.AUTOCLAVE)) {
            check(helper, block.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), block.getId() + " is dug up with a pickaxe");
            check(helper, !net.minecraft.world.level.block.Block.getDrops(block.get().defaultBlockState(), helper.getLevel(), helper.absolutePos(BlockPos.ZERO), null).isEmpty(), "and drops itself");
        }
        helper.succeed();
    }

    /** Dye goes on a light panel as on any other, and spraying the whole car doesn't hide a weave. */
    @GameTest(template = EMPTY)
    public static void weavesTakePaint(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = (CustomCar) vehicle(helper, CarType.MIDSIZE_FRAME, 4.5, 4.5);
            Build build = panels(Examples.of(CarType.MIDSIZE_FRAME), Composite.CARBON);
            car.setBuild(build);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.RED_DYE, 8));
            PartSlot hood = build.slots().stream().filter(slot -> build.get(slot).part().kind() == PartKind.HOOD).findFirst().orElseThrow();
            check(helper, car.build().get(hood).isWoven(), "a woven hood");
            Assembly.paint(player, car, player.getMainHandItem(), hood, false);
            Fitted painted = car.build().get(hood);
            check(helper, !painted.isWoven() && painted.composite() != null && Paint.rgb(painted.color()) == 0xB02E26, "it's red now: " + painted);
            check(helper, CustomPartItem.fitted(CustomPartItem.stack(painted), painted.bolts()).equals(painted), "and comes off red");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }
}
