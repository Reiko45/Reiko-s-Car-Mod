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
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Blueprint;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.network.PlatingPayload;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.plating.Buffing;
import com.reiko.cars.plating.Dipping;
import com.reiko.cars.plating.Engraving;
import com.reiko.cars.plating.EngravingPattern;
import com.reiko.cars.plating.Graving;
import com.reiko.cars.plating.Platable;
import com.reiko.cars.plating.Plating;
import com.reiko.cars.plating.Plating.Metal;
import com.reiko.cars.plating.Plating.Sheen;
import com.reiko.cars.plating.PlatingMenu;
import com.reiko.cars.plating.PlatingShop;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.wheels.Forming;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Buffing, plating, engraving and gold trim: which parts take it, how good it comes out, and what's become of the part afterwards. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class PlatingGameTests {
    private static final String EMPTY = "empty";
    private static final Engraving FANCY = new Engraving(EngravingPattern.READY.getFirst().pattern(), Engraving.Place.BAND, 2, Engraving.Fill.ENAMEL, DyeColor.LIME, "Reel Gone", 83);

    private PlatingGameTests() {
    }

    // ---- as it's saved ----

    private static Plating back(GameTestHelper helper, Plating plating) {
        Plating saved = Plating.CODEC.encodeStart(NbtOps.INSTANCE, plating).flatMap(tag -> Plating.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow();
        ByteBuf buffer = Unpooled.buffer();
        Plating.STREAM_CODEC.encode(buffer, plating);
        check(helper, saved.equals(plating) && Plating.STREAM_CODEC.decode(buffer).equals(plating) && buffer.readableBytes() == 0, plating + " saves and is sent whole");
        return saved;
    }

    /** All there is to a plating is saved, sent, kept by the part as an item and on a car, and an engraving can be given away as a code. */
    @GameTest(template = EMPTY)
    public static void platingSavesAndShares(GameTestHelper helper) {
        CustomPart rim = CustomParts.get("rim_five_spoke");
        for (Metal metal : Metal.values()) {
            for (Sheen sheen : Sheen.values()) {
                back(helper, new Plating(metal, sheen, 77, 88, null, null));
                Plating full = new Plating(metal, sheen, 100, 91, metal == Metal.GOLD ? Metal.CHROME : Metal.GOLD, FANCY);
                back(helper, full);
                Fitted fitted = Fitted.tight(rim).withPlating(full);
                check(helper, full.equals(fitted.plating()) && fitted.color() == full.paint(), "it's on there: " + fitted);
                Fitted saved = Fitted.CODEC.encodeStart(NbtOps.INSTANCE, fitted).flatMap(tag -> Fitted.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow();
                ByteBuf buffer = Unpooled.buffer();
                Fitted.STREAM_CODEC.encode(buffer, fitted);
                check(helper, saved.equals(fitted) && Fitted.STREAM_CODEC.decode(buffer).equals(fitted), "a part keeps it");
                ItemStack stack = CustomPartItem.stack(fitted);
                check(helper, full.equals(stack.get(ModDataComponents.PLATING.get())) && CustomPartItem.fitted(stack, rim.kind().bolts).equals(fitted), "and so does the item: " + stack);
                List<Component> tooltip = new ArrayList<>();
                full.addTo(tooltip);
                check(helper, tooltip.size() == 2, "with two lines about it");
            }
        }
        for (EngravingPattern.Ready ready : EngravingPattern.READY) {
            Engraving engraving = FANCY.withPattern(ready.pattern());
            String code = Plating.share(engraving);
            check(helper, engraving.withCut(100).equals(Plating.shared("  " + code + "\n")), ready.id() + " can be given away: " + code);
            check(helper, Plating.shared(code.substring(0, code.length() - 1)) == null && Plating.shared(code.replace("RKE1", "RKW1")) == null, "but not half of it");
            char other = code.charAt(20) == 'A' ? 'B' : 'A';
            check(helper, Plating.shared(code.substring(0, 20) + other + code.substring(21)) == null, "nor with a letter wrong");
        }
        check(helper, EngravingPattern.READY.size() == 13 && Plating.shared("") == null && Plating.shared("RKE1-hello") == null, "nonsense is nothing");
        // A build and its blueprint have it in them.
        Build build = Examples.of(CarType.CRUISER_FRAME);
        PartSlot slot = platable(build);
        Build plated = build.with(slot, build.get(slot).withPlating(Plating.POLISHED.withMetal(Metal.GOLD, Sheen.SATIN, 95)));
        Blueprint print = new Blueprint("Goldie", "Somebody", CarType.CRUISER_FRAME, plated, 0x123456, com.reiko.cars.tuning.Livery.PLAIN);
        Blueprint copy = Blueprint.CODEC.encodeStart(NbtOps.INSTANCE, print).flatMap(tag -> Blueprint.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow();
        check(helper, copy.build().get(slot).plating() != null && copy.build().get(slot).plating().metal() == Metal.GOLD, "a blueprint has it");
        helper.succeed();
    }

    private static PartSlot platable(Build build) {
        return build.slots().stream().filter(slot -> Platable.takes(build.get(slot).part())).findFirst().orElseThrow();
    }

    /** Whatever's to be said of it has words, and every bath and trim has something it's made of. */
    @GameTest(template = EMPTY)
    public static void platingHasWords(GameTestHelper helper) {
        JsonObject lang = JsonParser.parseReader(new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        List<Component> names = new ArrayList<>();
        for (Metal metal : Metal.values()) {
            names.add(metal.displayName());
            for (Sheen sheen : Sheen.values()) {
                names.add(sheen.displayName());
                names.add(new Plating(metal, sheen, 100, 100, null, null).displayName());
            }
            check(helper, (metal == Metal.POLISHED) == metal.materials().isEmpty() && (metal == Metal.POLISHED) == metal.baths.isEmpty(), metal + " takes " + metal.materials());
            for (SizedIngredient each : metal.materials()) {
                check(helper, each.getItems().length > 0, metal + " is made of something there is: " + each);
            }
            check(helper, metal == Metal.POLISHED || metal.trim().getItems().length > 0, "and so are edges of " + metal);
        }
        for (Plating.Bath bath : Plating.Bath.values()) {
            names.add(bath.displayName());
        }
        for (Engraving.Place place : Engraving.Place.values()) {
            names.add(place.displayName());
        }
        for (Engraving.Fill fill : Engraving.Fill.values()) {
            names.add(fill.displayName());
            SizedIngredient cost = Plating.fillCost(Engraving.PLAIN.withFill(fill, DyeColor.CYAN));
            check(helper, (cost == null) == (fill == Engraving.Fill.BARE) && (cost == null || cost.getItems().length > 0), fill + " takes " + cost);
        }
        EngravingPattern.READY.forEach(ready -> names.add(ready.displayName()));
        for (PlatingShop shop : PlatingShop.values()) {
            names.add(shop.displayName());
            for (ItemStack stack : List.of(new ItemStack(Items.STICK), CustomPartItem.fresh(CustomParts.get("rim_five_spoke")),
                    CustomPartItem.withGrade(CustomPartItem.fresh(CustomParts.get("rim_five_spoke")), Grade.JUNK), CustomPartItem.withRust(CustomPartItem.fresh(CustomParts.get("rim_five_spoke")), 2))) {
                if (Platable.wrong(stack, shop) != null) {
                    names.add(Platable.wrong(stack, shop));
                }
            }
        }
        for (Component name : names) {
            check(helper, name.getContents() instanceof TranslatableContents words && lang.has(words.getKey()), "there are words for " + name);
        }
        // However it goes, the screen has something to say of it.
        RandomSource random = RandomSource.create(11);
        for (int i = 0; i < 90; i++) {
            PlatingShop shop = PlatingShop.values()[i % 3];
            Forming forming = PlatingMenu.forming(shop, new Plating(Metal.values()[1 + i % (Metal.values().length - 1)], Sheen.MIRROR, 100, 100, null, FANCY));
            int hold = 1 + random.nextInt(120);
            for (int input = 0; !forming.isOver(); ) {
                input = forming.steps() % hold == 0 ? random.nextInt(128) : input;
                forming.step(shop == PlatingShop.TANK ? input % 3 : input);
            }
            check(helper, lang.has("gui.reikocars.plating.verdict." + shop.name().toLowerCase(java.util.Locale.ROOT) + "." + forming.verdict()), "the screen says something about " + forming.verdict());
        }
        helper.succeed();
    }

    // ---- which parts ----

    /** Metal parts take it, but not junk or rust, and not before they've been buffed. */
    @GameTest(template = EMPTY)
    public static void onlyCleanMetalCanBePlated(GameTestHelper helper) {
        long takes = CustomParts.ALL.stream().filter(Platable::takes).count();
        check(helper, takes > 300 && takes < CustomParts.ALL.size() * 3 / 4, takes + " parts can be plated, of " + CustomParts.ALL.size());
        for (String id : List.of("rim_five_spoke", "engine_v8", "hood_scoop", "grille_mesh", "chargepipe_steel", "compcover_ported")) {
            CustomPart part = CustomParts.byId(id);
            check(helper, part == null || Platable.takes(part), id + " is metal");
        }
        for (String id : List.of("hood_carbon", "roofext_hot_dog", "belt_drive", "chargepipe_rubber")) {
            check(helper, !Platable.takes(CustomParts.get(id)), id + " isn't");
        }
        ItemStack rim = CustomPartItem.fresh(CustomParts.get("rim_five_spoke"));
        check(helper, Platable.wrong(rim, PlatingShop.WHEEL) == null, "a new rim can be buffed");
        check(helper, Platable.wrong(rim, PlatingShop.TANK) != null && Platable.wrong(rim, PlatingShop.BENCH) != null, "but that comes first");
        check(helper, Platable.wrong(CustomPartItem.withRust(rim.copy(), 1), PlatingShop.WHEEL) != null, "rust won't do");
        check(helper, Platable.wrong(CustomPartItem.withGrade(rim.copy(), Grade.JUNK), PlatingShop.WHEEL) != null, "nor will junk");
        check(helper, Platable.wrong(new ItemStack(Items.IRON_INGOT), PlatingShop.WHEEL) != null && Platable.wrong(ItemStack.EMPTY, PlatingShop.TANK) != null, "nor what isn't a part");
        rim.set(ModDataComponents.PLATING.get(), Plating.POLISHED);
        for (PlatingShop shop : PlatingShop.values()) {
            check(helper, Platable.wrong(rim, shop) == null, "buffed, it's ready for the " + shop);
        }
        rim.set(ModDataComponents.PLATING.get(), Plating.POLISHED.withMetal(Metal.CHROME, Sheen.MIRROR, 90));
        check(helper, Platable.wrong(rim, PlatingShop.WHEEL) != null && Platable.wrong(rim, PlatingShop.TANK) == null, "plated, buffing would go right through it");
        // Rust gets under plating and lifts it off, and what can't have it doesn't.
        Fitted fitted = Fitted.tight(CustomParts.get("rim_five_spoke")).withPlating(Plating.POLISHED.withMetal(Metal.GOLD, Sheen.MIRROR, 100));
        check(helper, fitted.withRust(1).plating() == null && fitted.plating() != null, "rust ends it");
        check(helper, Fitted.tight(CustomParts.get("hood_carbon")).withPlating(Plating.POLISHED).plating() == null, "carbon fiber never has any");
        check(helper, fitted.withColor(0xFF0000).equals(fitted) && !Paint.finish(fitted.withPlating(null).color()).isMetal(), "paint doesn't stick to it, until it's stripped");
        helper.succeed();
    }

    // ---- doing it ----

    /** Goes up and down the part with the wheel, {@code seconds} for each time along, until it's done; {@code pauses} to let it cool. */
    private static byte[] buff(float seconds, boolean pauses) {
        Buffing buffing = new Buffing();
        ByteArrayOutputStream trace = new ByteArrayOutputStream();
        for (int i = 0; !buffing.isOver(); i++) {
            float along = i / 20.0F / seconds % 2.0F;
            int input = buffing.done() >= 0.995F ? Buffing.FINISHED : pauses && buffing.heat() > 0.9F ? Buffing.LIFTED : Math.round((along > 1.0F ? 2.0F - along : along) * Buffing.END);
            buffing.step(input);
            trace.write(input);
        }
        return trace.toByteArray();
    }

    /** Keeps the current in the green, a little {@code off}, and lifts it out {@code late} steps after it's ready. */
    private static byte[] dip(Metal metal, Metal edges, float off, int late) {
        Dipping dipping = new Dipping(metal, edges);
        ByteArrayOutputStream trace = new ByteArrayOutputStream();
        int after = 0;
        float was = 0.0F;
        while (!dipping.isOver()) {
            after = dipping.rinsing() > 0 ? 0 : after;
            float mid = (dipping.low() + dipping.high()) / 2.0F + off;
            float soon = dipping.heat() + (dipping.heat() - was) * 4.0F; // (it takes a moment to turn round)
            was = dipping.heat();
            int input = dipping.done() >= 0.98F && after++ >= late ? Dipping.LIFT : soon < mid ? Dipping.UP : Dipping.DOWN;
            dipping.step(input);
            trace.write(input);
        }
        return trace.toByteArray();
    }

    /** Follows the line, as it was {@code lag} steps ago. */
    private static byte[] grave(Engraving engraving, int lag) {
        Graving graving = new Graving(engraving);
        ByteArrayOutputStream trace = new ByteArrayOutputStream();
        while (!graving.isOver()) {
            float to = graving.line(graving.done() - (lag - 2) / 20.0F / graving.length());
            int input = Math.round((to + 1.0F) / 2.0F * Graving.TOP);
            graving.step(input);
            trace.write(input);
        }
        return trace.toByteArray();
    }

    private static int score(Forming forming, byte[] trace) {
        for (byte input : trace) {
            forming.step(input);
        }
        return forming.score();
    }

    /** With care each of the three comes out fine, whatever it is that's being done, and any old how it doesn't. */
    @GameTest(template = EMPTY)
    public static void careShowsInTheShine(GameTestHelper helper) {
        int buffed = score(new Buffing(), buff(1.4F, true));
        check(helper, buffed >= 90 && buff(1.4F, true).length < 900, "buffed with care: " + buffed + " in " + buff(1.4F, true).length);
        ByteArrayOutputStream still = new ByteArrayOutputStream();
        for (int i = 0; i < 400; i++) {
            still.write(50);
        }
        check(helper, score(new Buffing(), still.toByteArray()) < 40, "in one place: " + score(new Buffing(), still.toByteArray()));
        for (Metal metal : Metal.values()) {
            for (Metal edges : new Metal[] {null, Metal.GOLD, Metal.CHROME}) {
                if (metal == Metal.POLISHED && edges == null) {
                    continue;
                }
                byte[] trace = dip(metal, edges, 0.0F, 0);
                int good = score(new Dipping(metal, edges), trace);
                check(helper, good >= 88 && trace.length < 1400, metal + " with edges of " + edges + ": " + good + " in " + trace.length);
                check(helper, score(new Dipping(metal, edges), dip(metal, edges, 0.3F, 0)) < good - 12, "burnt on");
                check(helper, score(new Dipping(metal, edges), dip(metal, edges, 0.0F, 120)) < good - 12, "left in");
            }
        }
        for (EngravingPattern.Ready ready : EngravingPattern.READY) {
            Engraving engraving = FANCY.withPattern(ready.pattern());
            byte[] trace = grave(engraving, 0);
            int good = score(new Graving(engraving), trace);
            check(helper, good >= 88 && trace.length < 900, ready.id() + ": " + good + " in " + trace.length);
            check(helper, score(new Graving(engraving), grave(engraving, 16)) < good - 15, "with a slow hand: " + score(new Graving(engraving), grave(engraving, 16)));
        }
        RandomSource random = RandomSource.create(4);
        byte[] nonsense = new byte[Forming.LONGEST * 2];
        for (int i = 0; i < nonsense.length; i++) {
            nonsense[i] = (byte) random.nextInt(256);
        }
        Plating plating = new Plating(Metal.CHROME, Sheen.MIRROR, 100, 100, Metal.GOLD, FANCY);
        for (PlatingShop shop : PlatingShop.values()) {
            check(helper, PlatingMenu.forming(shop, plating).score() <= 20, "nothing done is nothing gained at the " + shop);
            check(helper, score(PlatingMenu.forming(shop, plating), nonsense) < 65, "nor is just anything: " + score(PlatingMenu.forming(shop, plating), nonsense) + " at the " + shop);
        }
        helper.succeed();
    }

    private static PlatingMenu open(GameTestHelper helper, ServerPlayer player, PlatingShop shop) {
        BlockPos at = new BlockPos(2 + shop.ordinal() * 2, 2, 3);
        helper.setBlock(at.below(), Blocks.STONE);
        helper.setBlock(at, (switch (shop) {
            case WHEEL -> ModBlocks.BUFFING_WHEEL;
            case TANK -> ModBlocks.PLATING_TANK;
            case BENCH -> ModBlocks.ENGRAVERS_BENCH;
        }).get());
        player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        PlatingMenu menu = new PlatingMenu(5, player.getInventory(), shop, helper.absolutePos(at), player);
        player.containerMenu = menu;
        return menu;
    }

    private static void pay(ServerPlayer player, PlatingShop shop, Plating plating, int count) {
        for (SizedIngredient material : PlatingMenu.materials(shop, plating)) {
            player.getInventory().add(material.getItems()[0].copyWithCount(material.count() * count));
        }
    }

    private static int count(ServerPlayer player, ItemStack like) {
        return player.getInventory().items.stream().filter(stack -> ItemStack.isSameItemSameComponents(stack, like)).mapToInt(ItemStack::getCount).sum();
    }

    /** Where the rims are that are {@code metal}, or bare if that's null. */
    private static int find(ServerPlayer player, Metal metal) {
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            ItemStack stack = player.getInventory().items.get(i);
            Plating plating = stack.get(ModDataComponents.PLATING.get());
            if (CustomPartItem.of(stack) != null && (plating == null ? metal == null : plating.metal() == metal)) {
                return i;
            }
        }
        return -1;
    }

    /** A set of rims, from the box to gold-edged chrome with scrolls all over: what it costs, what it's worth, and what thinking better of it does. */
    @GameTest(template = EMPTY)
    public static void buffsPlatesAndEngravesASet(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            player.getInventory().add(CustomPartItem.fresh(CustomParts.get("rim_five_spoke")).copyWithCount(6));
            PlatingMenu wheel = open(helper, player, PlatingShop.WHEEL);
            check(helper, wheel.stillValid(player) && wheel.parts().equals(List.of(0)), "it finds them: " + wheel.parts());
            check(helper, !wheel.start(0, 4, Plating.POLISHED), "it takes compound");
            pay(player, PlatingShop.WHEEL, Plating.POLISHED, 4);
            check(helper, !wheel.start(0, 5, Plating.POLISHED) && !wheel.start(0, 0, Plating.POLISHED) && !wheel.start(3, 1, Plating.POLISHED), "four at most, and of something");
            check(helper, wheel.start(0, 4, Plating.POLISHED) && !wheel.start(0, 1, Plating.POLISHED) && count(player, new ItemStack(ModItems.POLISHING_COMPOUND.get())) == 0, "started, and paid for");
            wheel.act(player, PlatingPayload.of(PlatingPayload.STOP));
            check(helper, count(player, new ItemStack(ModItems.POLISHING_COMPOUND.get())) == 4 && wheel.times() == 0, "thought better of, it's given back");
            byte[] trace = buff(1.4F, true);
            wheel.start(0, 4, Plating.POLISHED);
            wheel.done(trace);
            int hasty = player.getInventory().items.get(find(player, Metal.POLISHED)).get(ModDataComponents.PLATING.get()).polish();
            check(helper, hasty < 40 && player.getInventory().items.get(find(player, Metal.POLISHED)).getCount() == 4, "done in no time, it's a poor job: " + hasty);
            check(helper, player.getInventory().items.get(find(player, null)).getCount() == 2, "and two are left as they were");
            pay(player, PlatingShop.WHEEL, Plating.POLISHED, 4);
            check(helper, wheel.start(find(player, Metal.POLISHED), 4, Plating.POLISHED), "it can be gone over again");
            wheel.waited(trace.length);
            wheel.done(trace);
            Plating polished = player.getInventory().items.get(find(player, Metal.POLISHED)).get(ModDataComponents.PLATING.get());
            check(helper, polished.polish() >= 90 && wheel.result() == polished.polish() && wheel.times() == 2 && earned(player, "elbow_grease"), "and that does it: " + polished);
            wheel.removed(player);

            PlatingMenu tank = open(helper, player, PlatingShop.TANK);
            Plating wanted = Plating.POLISHED.withMetal(Metal.CHROME, Sheen.MIRROR, 100).withEdges(Metal.GOLD);
            check(helper, !tank.start(find(player, Metal.POLISHED), 4, Plating.POLISHED) && !tank.canPay(wanted, 1), "polished isn't something you're dipped in");
            pay(player, PlatingShop.TANK, wanted, 4);
            check(helper, !tank.start(find(player, null), 1, wanted), "nor do bare ones go in");
            check(helper, tank.start(find(player, Metal.POLISHED), 4, wanted), "in they go");
            trace = dip(Metal.CHROME, Metal.GOLD, 0.0F, 0);
            tank.waited(trace.length);
            tank.done(trace);
            Plating chrome = player.getInventory().items.get(find(player, Metal.CHROME)).get(ModDataComponents.PLATING.get());
            check(helper, chrome.edges() == Metal.GOLD && chrome.plate() >= 88 && chrome.polish() == polished.polish() && chrome.quality() >= 80, "chrome, with gold edges: " + chrome);
            check(helper, earned(player, "heavy_metal") && earned(player, "gilding_the_lily") && earned(player, "triple_chrome") == chrome.quality() >= 90, "that's something");
            check(helper, player.getInventory().items.stream().allMatch(stack -> stack.isEmpty() || CustomPartItem.of(stack) != null), "and all of it's used up");
            tank.removed(player);

            PlatingMenu bench = open(helper, player, PlatingShop.BENCH);
            Plating cut = chrome.withEngraving(FANCY);
            pay(player, PlatingShop.BENCH, cut, 4);
            check(helper, bench.start(find(player, Metal.CHROME), 4, cut), "on the bench");
            // Walked away from once it's begun, there's no getting that back.
            bench.act(player, PlatingPayload.of(PlatingPayload.USED));
            bench.removed(player);
            check(helper, count(player, new ItemStack(Items.LIME_DYE)) == 0 && find(player, Metal.CHROME) >= 0, "the enamel's gone, but the rims aren't");
            pay(player, PlatingShop.BENCH, cut, 4);
            bench = open(helper, player, PlatingShop.BENCH);
            bench.start(find(player, Metal.CHROME), 4, cut);
            trace = grave(FANCY, 0);
            bench.waited(trace.length);
            bench.done(trace);
            ItemStack rims = player.getInventory().items.get(find(player, Metal.CHROME));
            Plating done = rims.get(ModDataComponents.PLATING.get());
            check(helper, rims.getCount() == 4 && done.engraving() != null && done.engraving().words().equals(FANCY.words()) && done.engraving().cut() >= 88 && done.edges() == Metal.GOLD, "all of it: " + done);
            check(helper, earned(player, "written_in_steel"), "signed, in steel");
            check(helper, done.value() > chrome.value() && chrome.value() > polished.value() && polished.value() > 0.0, "each step's worth something");

            // On second thoughts.
            tank = open(helper, player, PlatingShop.TANK);
            check(helper, tank.strip(find(player, Metal.CHROME)) && find(player, Metal.CHROME) < 0 && !tank.strip(find(player, null)), "stripped, they're bare again");
            check(helper, count(player, CustomPartItem.fresh(CustomParts.get("rim_five_spoke"))) == 6, "all six, like new: " + player.getInventory().items);
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- on a car ----

    /** A plated part on a car: it's worth more, spraying the whole car leaves it be, it isn't paint, and it comes off as it went on. */
    @GameTest(template = EMPTY)
    public static void platedPartsKeepTheirShine(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = (CustomCar) vehicle(helper, CarType.CRUISER_FRAME, 4.5, 4.5);
            Build plain = Examples.of(CarType.CRUISER_FRAME);
            Plating gold = Plating.POLISHED.withMetal(Metal.GOLD, Sheen.MIRROR, 100);
            Build plated = plain;
            int parts = 0;
            for (PartSlot slot : plain.slots()) {
                if (Platable.takes(plain.get(slot).part())) {
                    plated = plated.with(slot, plain.get(slot).withPlating(gold));
                    parts++;
                }
            }
            check(helper, parts > 12, parts + " of its parts can be gold");
            long usual = Worth.of(CarType.CRUISER_FRAME, plain, CarCondition.NEW, 0.0F).total();
            long rich = Worth.of(CarType.CRUISER_FRAME, plated, CarCondition.NEW, 0.0F).total();
            check(helper, rich > usual, "it's worth more: " + rich + " to " + usual);
            car.setBuild(plated);
            car.setBaseColor(0x204080);
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.RED_DYE, 8));
            Assembly.paint(player, car, player.getMainHandItem(), null, false);
            check(helper, car.baseColor() == 0xB02E26, "the frame's red");
            for (PartSlot slot : plain.slots()) {
                if (Platable.takes(plain.get(slot).part())) {
                    check(helper, gold.equals(car.build().get(slot).plating()) && Paint.finish(car.build().get(slot).color()) == PaintFinish.PLATED, slot + " is still gold");
                }
            }
            PartSlot slot = platable(plated);
            check(helper, !Assembly.paint(player, car, player.getMainHandItem(), slot, false), "nor does dye take on one of them");
            check(helper, gold.equals(CustomPartItem.stack(car.build().get(slot)).get(ModDataComponents.PLATING.get())), "and it comes off gold");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** The three machines and the compound can be made, and dug up again. */
    @GameTest(template = EMPTY)
    public static void thePlatingShopHasRecipes(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        for (String id : List.of("buffing_wheel", "plating_tank", "engravers_bench", "polishing_compound")) {
            var recipe = recipes.byKey(ReikoCars.id(id));
            check(helper, recipe.isPresent() && !recipe.get().value().getResultItem(helper.getLevel().registryAccess()).isEmpty(), "there's a recipe for " + id);
        }
        for (var block : List.of(ModBlocks.BUFFING_WHEEL, ModBlocks.PLATING_TANK, ModBlocks.ENGRAVERS_BENCH)) {
            check(helper, block.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), block.getId() + " is dug up with a pickaxe");
            check(helper, !net.minecraft.world.level.block.Block.getDrops(block.get().defaultBlockState(), helper.getLevel(), helper.absolutePos(BlockPos.ZERO), null).isEmpty(), "and drops itself");
        }
        helper.succeed();
    }
}
