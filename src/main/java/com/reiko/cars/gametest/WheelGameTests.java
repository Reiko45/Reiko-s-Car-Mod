package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.near;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomPartItem;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Grade;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Restomod;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.custom.Worth;
import com.reiko.cars.machining.Blank;
import com.reiko.cars.machining.Machine;
import com.reiko.cars.machining.MachineBlock;
import com.reiko.cars.machining.MachineBlockEntity;
import com.reiko.cars.machining.Machinists;
import com.reiko.cars.machining.Operation;
import com.reiko.cars.machining.Rank;
import com.reiko.cars.network.WheelMakingPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModEntities;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.tuning.Upgrades;
import com.reiko.cars.wheels.Balance;
import com.reiko.cars.wheels.BalancerBlockEntity;
import com.reiko.cars.wheels.Curing;
import com.reiko.cars.wheels.Forming;
import com.reiko.cars.wheels.Mounting;
import com.reiko.cars.wheels.Pouring;
import com.reiko.cars.wheels.RimDesign;
import com.reiko.cars.wheels.Size;
import com.reiko.cars.wheels.TireDesign;
import com.reiko.cars.wheels.TireMachineBlockEntity;
import com.reiko.cars.wheels.TreadPattern;
import com.reiko.cars.wheels.WheelDesign;
import com.reiko.cars.wheels.WheelMenu;
import com.reiko.cars.wheels.WheelShapes;
import com.reiko.cars.wheels.WheelShop;
import com.reiko.cars.wheels.Wobble;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Rims and tires made by hand: drawn up, cast and cured, put together, balanced, and driven on. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class WheelGameTests {
    private static final String EMPTY = "empty";
    private static final String YARD = "yard";
    /** The sizes of wheel there are, by the radius of their tires in pixels. */
    private static final List<String> MODELS = List.of("5", "6", "7", "8", "14");

    private WheelGameTests() {
    }

    private static CustomPart part(WheelDesign design) {
        return CustomParts.get(design.part()).with(design);
    }

    private static ItemStack item(WheelDesign design) {
        return CustomPartItem.fresh(part(design));
    }

    private static <T extends Enum<T>> T any(RandomSource random, T[] values) {
        return values[random.nextInt(values.length)];
    }

    private static RimDesign rim(RandomSource random) {
        return RimDesign.PLAIN.withSpokes(any(random, RimDesign.Spokes.values())).withCount(random.nextInt(3, 13)).withWidth(random.nextInt(4)).withDepth(random.nextInt(4))
                .withCurve(random.nextInt(-2, 3)).withSize(any(random, Size.values())).withLip(any(random, RimDesign.Lip.values())).withCap(any(random, RimDesign.Cap.values()))
                .withMetal(any(random, RimDesign.Metal.values())).withFace(any(random, RimDesign.Face.values())).withAccent(any(random, DyeColor.values()));
    }

    private static TireDesign tire(RandomSource random) {
        return TireDesign.PLAIN.withTread(random.nextBoolean() ? any(random, TreadPattern.Preset.values()).pattern : TreadPattern.drawn((x, y) -> random.nextInt(3) > 0))
                .withRubber(any(random, TireDesign.Rubber.values())).withDepth(any(random, TireDesign.Depth.values())).withWidth(random.nextInt(4)).withSize(any(random, Size.values()))
                .withStuds(random.nextBoolean()).withWall(any(random, TireDesign.Wall.values())).withName(random.nextBoolean() ? "" : "GRIPPY " + random.nextInt(9999));
    }

    // ---- what's drawn up ----

    /** Any rim or tire there can be comes back the same from what it's saved, sent and shared as. */
    @GameTest(template = EMPTY)
    public static void wheelDesignsSaveAndShare(GameTestHelper helper) {
        RandomSource random = RandomSource.create(41);
        for (int i = 0; i < 300; i++) {
            WheelDesign design = i % 2 == 0 ? rim(random) : tire(random);
            String share = design.share();
            check(helper, design.equals(WheelDesign.of(design.code())) && design.equals(WheelDesign.shared("  " + share + "\n")), "comes back the same: " + design + " as " + share);
            check(helper, share.length() <= 100, share + " is short enough to chat");
            int at = share.indexOf('-') + 1 + random.nextInt(share.lastIndexOf('-') - share.indexOf('-') - 1);
            String wrong = share.substring(0, at) + (share.charAt(at) == 'A' ? 'B' : 'A') + share.substring(at + 1);
            check(helper, WheelDesign.shared(wrong) == null, "a letter of " + share + " wrong isn't one: " + wrong);
            Fitted fitted = new Fitted(part(design), Grade.STOCK, 5, 0x336699).withCraft(new Craft(Workmanship.FINE, "Tester", "Shop"));
            Build build = Build.EMPTY.with(i % 2 == 0 ? PartSlot.RIM_FL : PartSlot.TIRE_FL, fitted);
            check(helper, Build.CODEC.encodeStart(NbtOps.INSTANCE, build).flatMap(tag -> Build.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow().equals(build), "saved on a car: " + design);
            io.netty.buffer.ByteBuf buf = io.netty.buffer.Unpooled.buffer();
            Build.STREAM_CODEC.encode(buf, build);
            check(helper, Build.STREAM_CODEC.decode(buf).equals(build) && !buf.isReadable(), "sent on a car: " + design);
            ItemStack stack = CustomPartItem.stack(fitted);
            ItemStack back = ItemStack.parseOptional(helper.getLevel().registryAccess(), (net.minecraft.nbt.CompoundTag) stack.save(helper.getLevel().registryAccess()));
            check(helper, ItemStack.isSameItemSameComponents(stack, back) && design.equals(CustomPartItem.of(back).design()), "saved in a chest: " + design);
        }
        for (String not : List.of("", "RKR1-", "RKT1-AAAA-0000", "RKR1-AAAAAAAAAAAAAAAAAAA-0000", "RKW1-whatever-1234", "RKT1-" + "A".repeat(200) + "-0000")) {
            check(helper, WheelDesign.shared(not) == null, "that's not a code: " + not);
        }
        check(helper, WheelDesign.of("r") == null && WheelDesign.of("t!!") == null && WheelDesign.of("rAA") == null, "nor are those");
        helper.succeed();
    }

    /** Everything there is to pick has a name, and nothing about them is left without words. */
    @GameTest(template = EMPTY)
    public static void wheelsHaveWords(GameTestHelper helper) {
        JsonObject lang = JsonParser.parseReader(new InputStreamReader(ReikoCars.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        List<Component> names = new ArrayList<>();
        for (Size size : Size.values()) {
            names.add(size.displayName());
        }
        for (var each : RimDesign.Spokes.values()) {
            names.add(each.displayName());
            names.add(RimDesign.PLAIN.withSpokes(each).displayName());
        }
        for (var each : RimDesign.Lip.values()) {
            names.add(each.displayName());
        }
        for (var each : RimDesign.Cap.values()) {
            names.add(each.displayName());
        }
        for (var each : RimDesign.Metal.values()) {
            names.add(each.displayName());
        }
        for (var each : RimDesign.Face.values()) {
            names.add(each.displayName());
        }
        for (var each : TireDesign.Rubber.values()) {
            names.add(each.displayName());
            names.add(TireDesign.PLAIN.withRubber(each).displayName());
        }
        for (var each : TireDesign.Depth.values()) {
            names.add(each.displayName());
        }
        for (var each : TireDesign.Wall.values()) {
            names.add(each.displayName());
        }
        for (var each : TreadPattern.Preset.values()) {
            names.add(each.displayName());
        }
        for (WheelShop shop : WheelShop.values()) {
            names.add(shop.displayName());
        }
        names.add(Mounting.refusal(part(RimDesign.PLAIN), part(TireDesign.PLAIN.withSize(Size.BIG))));
        for (Operation step : Operation.of(part(RimDesign.PLAIN))) {
            check(helper, lang.has("machining.reikocars." + step.id()), "a rim's step " + step.id() + " has a name");
        }
        for (Component name : names) {
            check(helper, name.getContents() instanceof TranslatableContents words && lang.has(words.getKey()), "there are words for " + name);
        }
        // What the screens say: how each went wrong, and what each of the machines wants.
        RandomSource random = RandomSource.create(5);
        for (int i = 0; i < 60; i++) {
            Forming forming = Forming.of(i % 2 == 0 ? rim(random) : tire(random));
            while (!forming.isOver()) {
                forming.step(random.nextInt(8) == 0 && i % 4 > 1 ? 2 + random.nextInt(99) : random.nextInt(2));
            }
            check(helper, lang.has("gui.reikocars.wheels.verdict." + (i % 2 == 0 ? "foundry." : "press.") + forming.verdict()), "there are words for " + forming.verdict());
        }
        helper.succeed();
    }

    /** What's drawn decides what it's like: heavy metals weigh more, bare treads grip a dry road, open ones the mud, sipes the snow. */
    @GameTest(template = EMPTY)
    public static void whatsDrawnIsWhatItDoes(GameTestHelper helper) {
        RandomSource random = RandomSource.create(77);
        for (int i = 0; i < 400; i++) {
            WheelDesign design = i % 2 == 0 ? rim(random) : tire(random);
            CustomPart part = part(design);
            check(helper, part.mass() > 1.5F && part.mass() < 45.0F && part.isHandmade() && part.design() == design, design + " weighs " + part.mass());
            check(helper, i % 2 == 0 || part.stat("grip") >= 0.6F && part.stat("grip") <= 1.42F, design + " holds on with " + part.stat("grip"));
            check(helper, Worth.part(new Fitted(part, Grade.STOCK, 5, 0xFFFFFF)) > 0.0, design + " is worth something");
            for (SizedIngredient material : design.materials()) {
                check(helper, material.count() > 0 && material.getItems().length > 0 && !material.getItems()[0].is(Items.BARRIER), design + " is made of things there are: " + material.ingredient());
            }
        }
        TireDesign plain = TireDesign.PLAIN;
        TireDesign slick = plain.withTread(TreadPattern.Preset.SLICK.pattern);
        TireDesign blocks = plain.withTread(TreadPattern.Preset.MUD.pattern).withDepth(TireDesign.Depth.DEEP);
        TireDesign winter = plain.withTread(TreadPattern.Preset.SNOW.pattern).withRubber(TireDesign.Rubber.WINTER);
        check(helper, slick.dry() > plain.dry() && slick.wet() < plain.wet() && slick.mud() < plain.mud(), "a slick's for a dry track");
        check(helper, blocks.mud() > plain.mud() + 0.2F && blocks.dry() < plain.dry() && blocks.kind() == Upgrades.Tires.OFF_ROAD, "big blocks are for mud");
        check(helper, winter.snow() > plain.snow() + 0.15F && winter.kind() == Upgrades.Tires.WINTER, "and sipes for snow");
        check(helper, plain.withRubber(TireDesign.Rubber.SOFT).wear() > plain.wear() && plain.withRubber(TireDesign.Rubber.HARD).wear() < plain.wear(), "soft rubber wears");
        check(helper, plain.withStuds(true).on(CustomParts.get(WheelDesign.TIRE)).stat("studs") > 0.0F, "studs are for ice");
        check(helper, Math.abs(plain.dry() - 1.0F) < 0.04F, "an ordinary one's like any other tire: " + plain.dry());
        RimDesign light = RimDesign.PLAIN.withMetal(RimDesign.Metal.MAGNESIUM).withCount(5);
        RimDesign stout = RimDesign.PLAIN.withMetal(RimDesign.Metal.STEEL).withSpokes(RimDesign.Spokes.DISH);
        check(helper, light.mass() < stout.mass() && light.tough() < stout.tough() && part(light).stat("spin") > part(stout).stat("spin"), "light ones are quick, stout ones last");
        check(helper, part(RimDesign.PLAIN.withLip(RimDesign.Lip.BEADLOCK)).stat("bolted") > 0.0F, "a beadlock holds on to a soft tire");
        helper.succeed();
    }

    /** There's a shape for every one, on every size of wheel, that's as big as it should be. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void everyWheelHasAShape(GameTestHelper helper) {
        List<WheelDesign> designs = new ArrayList<>();
        for (RimDesign.Spokes spokes : RimDesign.Spokes.values()) {
            for (int count : new int[] {RimDesign.FEWEST, RimDesign.MOST}) {
                designs.add(RimDesign.PLAIN.withSpokes(spokes).withCount(count).withWidth(3).withCurve(count == RimDesign.MOST ? 2 : -2).withLip(RimDesign.Lip.values()[count % 3]));
            }
        }
        RandomSource random = RandomSource.create(9);
        for (int i = 0; i < 20; i++) {
            designs.add(rim(random));
            designs.add(tire(random));
        }
        for (WheelDesign design : designs) {
            for (String model : MODELS) {
                var mesh = WheelShapes.of(part(design).shape(), model);
                check(helper, mesh.faces > (design instanceof RimDesign ? 60 : 40) && mesh.faces < 9000, design + " on " + model + " has " + mesh.faces + " faces");
            }
        }
        helper.succeed();
    }

    // ---- making them ----

    /** What somebody who's good at it does, step by step: pours just as much as it wants, a little behind what they see. */
    private static byte[] pour(RimDesign design, int lag, float off) {
        Pouring pouring = new Pouring(design);
        ByteArrayOutputStream trace = new ByteArrayOutputStream();
        java.util.ArrayDeque<Float> seen = new java.util.ArrayDeque<>();
        boolean tipping = false;
        while (!pouring.isOver()) {
            int input;
            if (!tipping) {
                tipping = pouring.heat() >= pouring.low() + (pouring.high() - pouring.low()) * 0.7F;
                input = tipping ? Pouring.TIP : Pouring.BURN;
            } else {
                float wants = pouring.done() >= 0.985F ? 0.0F : pouring.wants(pouring.done() + 0.02F);
                seen.addLast(wants == 0.0F ? 0.0F : Mth.clamp(wants + off, 0.03F, 1.0F));
                input = Pouring.TIP + Math.round((seen.size() > lag ? seen.removeFirst() : seen.peekFirst()) * 100.0F);
            }
            pouring.step(input);
            trace.write(input);
        }
        return trace.toByteArray();
    }

    /** The same for a tire: steam on and off to keep it as hot as it ought to be, and open when it's done, or {@code late}. */
    private static byte[] cure(TireDesign design, float hot, int late) {
        Curing curing = new Curing(design);
        ByteArrayOutputStream trace = new ByteArrayOutputStream();
        int after = 0;
        while (!curing.isOver()) {
            int input = curing.done() >= 0.98F && after++ >= late ? Curing.OPEN : curing.heat() + 0.2F * curing.steam() < hot ? Curing.STEAM : Curing.OFF;
            curing.step(input);
            trace.write(input);
        }
        return trace.toByteArray();
    }

    /** Any rim can be poured well and any tire cured well, badly done they come out badly, and it always comes out the same. */
    @GameTest(template = EMPTY)
    public static void careShowsInWhatComesOut(GameTestHelper helper) {
        RandomSource random = RandomSource.create(3);
        for (int i = 0; i < 40; i++) {
            RimDesign rim = rim(random);
            byte[] careful = pour(rim, 2, 0.0F);
            int best = Forming.of(rim, careful).score();
            check(helper, best >= 90 && careful.length <= Forming.LONGEST && careful.length < 900, rim + " poured with care: " + best + " in " + careful.length);
            check(helper, Forming.of(rim, careful).score() == best, "the same again");
            int sloppy = Forming.of(rim, pour(rim, 12, 0.35F)).score();
            check(helper, sloppy < best - 15, rim + " poured any old how: " + sloppy);
            TireDesign tire = tire(random);
            byte[] cooked = cure(tire, 1.0F, 0);
            int good = Forming.of(tire, cooked).score();
            check(helper, good >= 90 && cooked.length < 900, tire + " cured with care: " + good + " in " + cooked.length);
            int burnt = Forming.of(tire, cure(tire, 1.0F, 90)).score();
            check(helper, burnt < good - 15, tire + " left in: " + burnt);
        }
        check(helper, Forming.of(RimDesign.PLAIN, new byte[0]).score() <= 20 && Forming.of(TireDesign.PLAIN, new byte[0]).score() <= 20, "nothing done is nothing made");
        byte[] nonsense = new byte[Forming.LONGEST * 2];
        for (int i = 0; i < nonsense.length; i++) {
            nonsense[i] = (byte) random.nextInt(256);
        }
        check(helper, Forming.of(RimDesign.PLAIN, nonsense).score() < 60 && Forming.of(TireDesign.PLAIN, nonsense).score() < 60, "nor is just anything");
        helper.succeed();
    }

    private static WheelMenu shop(GameTestHelper helper, ServerPlayer player, WheelShop shop) {
        BlockPos at = new BlockPos(3, 2, shop == WheelShop.FOUNDRY ? 3 : 5);
        helper.setBlock(at.below(), Blocks.STONE);
        helper.setBlock(at, shop == WheelShop.FOUNDRY ? ModBlocks.WHEEL_FOUNDRY.get() : ModBlocks.TIRE_PRESS.get());
        player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 4.5)));
        WheelMenu menu = WheelMenu.create(5, player, helper.absolutePos(at), shop);
        player.containerMenu = menu;
        return menu;
    }

    private static void pay(ServerPlayer player, WheelDesign design, int count) {
        for (SizedIngredient material : design.materials()) {
            player.getInventory().add(material.getItems()[0].copyWithCount(material.count() * count));
        }
    }

    private static List<ItemStack> carried(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    /** A set of rims from drawing to signed: paid for, poured, and finished on the lathe and the mill like any other part. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void castsRims(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            RimDesign design = RimDesign.PLAIN.withSpokes(RimDesign.Spokes.TWIN).withMetal(RimDesign.Metal.STEEL).withLip(RimDesign.Lip.BEADLOCK);
            WheelMenu menu = shop(helper, player, WheelShop.FOUNDRY);
            check(helper, menu.stillValid(player) && !menu.start(design, 1, true), "it's not made of nothing");
            pay(player, design, 4);
            check(helper, !menu.start(design, 3, true) && !menu.start(TireDesign.PLAIN, 1, true) && menu.canMake(design, 4), "one or four, and rims only");
            // Thought better of, it costs nothing.
            menu.act(player, new WheelMakingPayload(WheelMakingPayload.START, design, 4, true, new byte[0]));
            check(helper, carried(player).isEmpty(), "what it takes is in the furnace: " + carried(player));
            check(helper, !menu.start(design, 1, true), "one at a time");
            menu.act(player, WheelMakingPayload.of(WheelMakingPayload.STOP, design));
            check(helper, menu.canMake(design, 4), "and back out of it");
            // But once it's poured, it's poured.
            menu.start(design, 4, true);
            menu.act(player, WheelMakingPayload.of(WheelMakingPayload.USED, design));
            menu.removed(player);
            check(helper, carried(player).isEmpty() && menu.times() == 0, "walked away from, it's gone");
            // All in a moment, it can't have been done well.
            pay(player, design, 1);
            menu.start(design, 1, true);
            byte[] trace = pour(design, 2, 0.0F);
            menu.done(trace);
            Blank hasty = Blank.of(carried(player).getFirst());
            check(helper, hasty != null && hasty.isCast() && hasty.cast() < 50 && menu.times() == 1, "done in no time: " + hasty);
            player.getInventory().clearContent();
            pay(player, design, 4);
            check(helper, menu.start(design, 4, true), "a set");
            menu.waited(trace.length);
            menu.done(trace);
            ItemStack set = carried(player).getFirst();
            Blank blank = Blank.of(set);
            check(helper, carried(player).size() == 1 && set.getCount() == 4 && blank.cast() >= 90 && blank.part().equals(part(design)) && blank.scores().isEmpty(), "four rough rims: " + set);
            check(helper, menu.result() == blank.cast() && menu.times() == 2 && AdvancementGameTests.earned(player, "hot_metal"), "as it says on the screen: " + menu.result());
            check(helper, blank.next().machine() == Machine.LATHE && blank.isFor(player.getUUID()), "the lathe next, and only for its maker");
            check(helper, Blank.CODEC.encodeStart(NbtOps.INSTANCE, blank).flatMap(tag -> Blank.CODEC.parse(NbtOps.INSTANCE, tag)).getOrThrow().equals(blank), "a casting saves");
            // How it was cast counts along with how it's cut.
            Blank poor = new Blank(blank.part(), blank.grade(), List.of(98, 98, 98), blank.maker(), blank.name(), 20);
            Blank fine = new Blank(blank.part(), blank.grade(), List.of(98, 98, 98), blank.maker(), blank.name(), 98);
            check(helper, fine.average() == 98 && poor.average() < 85 && fine.next() == null, "a bad casting's never a good rim: " + poor.average());
            BlockPos at = new BlockPos(6, 2, 5);
            MachineBlock block = ModBlocks.MILLING_MACHINE.get();
            BlockState state = block.defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH);
            helper.setBlock(at.below(), Blocks.STONE);
            helper.setBlock(at, state);
            block.setPlacedBy(helper.getLevel(), helper.absolutePos(at), state, null, ItemStack.EMPTY);
            MachineBlockEntity mill = (MachineBlockEntity) helper.getBlockEntity(at);
            ItemStack cut = set.copy();
            cut.set(com.reiko.cars.registry.ModDataComponents.BLANK.get(), fine);
            mill.put(cut);
            player.getInventory().clearContent();
            check(helper, mill.finish(player, true, "Reel Wheels"), "finished and signed");
            ItemStack rims = carried(player).getFirst();
            check(helper, rims.getCount() == 4 && design.equals(CustomPartItem.of(rims).design()), "four rims, to the drawing: " + rims);
            check(helper, CustomPartItem.craft(rims).equals(new Craft(Workmanship.GOOD, player.getGameProfile().getName(), "Reel Wheels")), "with a name on them: " + CustomPartItem.craft(rims));
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Tires come out of the press ready to go on, as good as they were cured and as whoever did it can make them. */
    @GameTest(template = EMPTY)
    public static void curesTires(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            WheelMenu menu = shop(helper, player, WheelShop.PRESS);
            TireDesign plain = TireDesign.PLAIN.withName("ROADIE");
            pay(player, plain, 1);
            check(helper, menu.start(plain, 1, false), "one tire");
            byte[] trace = cure(plain, 1.0F, 0);
            menu.waited(trace.length);
            menu.done(trace);
            ItemStack made = carried(player).getFirst();
            check(helper, made.getCount() == 1 && plain.equals(CustomPartItem.of(made).design()) && CustomPartItem.craft(made).equals(new Craft(Workmanship.GOOD, "", "")),
                    "as good as an apprentice makes them, and nobody's: " + CustomPartItem.craft(made));
            check(helper, AdvancementGameTests.earned(player, "new_tire_smell") && !AdvancementGameTests.earned(player, "leave_your_mark"), "its tread's nothing new");
            Machinists.get(player.server).practice(player.getUUID(), 5000.0);
            TireDesign own = plain.withTread(TreadPattern.drawn((x, y) -> (x * y + x) % 5 != 0)).withStuds(true);
            player.getInventory().clearContent();
            pay(player, own, 4);
            check(helper, menu.start(own, 4, true), "a set of them");
            trace = cure(own, 1.0F, 0);
            menu.waited(trace.length);
            menu.done(trace);
            made = carried(player).getFirst();
            check(helper, made.getCount() == 4 && CustomPartItem.craft(made).level().ordinal() >= Workmanship.FINE.ordinal() && !CustomPartItem.craft(made).maker().isEmpty(),
                    "a master's: " + CustomPartItem.craft(made));
            check(helper, AdvancementGameTests.earned(player, "leave_your_mark"), "with a tread of their own");
            check(helper, WheelMenu.best(100, Rank.APPRENTICE) == Workmanship.GOOD && WheelMenu.best(100, Rank.MASTER) == Workmanship.MASTERPIECE && WheelMenu.best(0, Rank.MASTER) == Workmanship.ROUGH,
                    "ranks count");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- putting them together ----

    /** Uses {@code stand} with {@code held} as if use was held down, every four ticks from {@code from} until {@code to}. */
    private static void hold(GameTestHelper helper, Runnable done, com.reiko.cars.wheels.WheelStandBlockEntity stand, ServerPlayer player, int from, int to) {
        for (int i = from; i < to; i += 4) {
            helper.runAfterDelay(i, () -> run(helper, done, () -> stand.use(player, player.getMainHandItem(), 0.3)));
        }
    }

    /** A tire goes on a rim in a Tire Machine, is balanced on a Wheel Balancer, goes on a car in one piece, and comes off it so. */
    @GameTest(template = EMPTY, timeoutTicks = 700)
    public static void mountsAndBalancesAWheel(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        Runnable done = () -> leave(helper, player);
        helper.setBlock(new BlockPos(2, 1, 2), Blocks.STONE);
        helper.setBlock(new BlockPos(5, 1, 2), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 2, 2), ModBlocks.TIRE_MACHINE.get());
        helper.setBlock(new BlockPos(5, 2, 2), ModBlocks.WHEEL_BALANCER.get());
        TireMachineBlockEntity machine = (TireMachineBlockEntity) helper.getBlockEntity(new BlockPos(2, 2, 2));
        BalancerBlockEntity balancer = (BalancerBlockEntity) helper.getBlockEntity(new BlockPos(5, 2, 2));
        RimDesign rim = RimDesign.PLAIN.withSize(Size.BIG);
        TireDesign tire = TireDesign.PLAIN.withSize(Size.BIG);
        run(helper, done, () -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, item(tire));
            machine.use(player, player.getMainHandItem(), 0.0);
            check(helper, machine.stage() == TireMachineBlockEntity.Stage.EMPTY && !player.getMainHandItem().isEmpty(), "the rim goes on first");
        });
        helper.runAfterDelay(20, () -> run(helper, done, () -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, item(rim));
            machine.use(player, player.getMainHandItem(), 0.0);
            check(helper, machine.stage() == TireMachineBlockEntity.Stage.RIM && player.getMainHandItem().isEmpty(), "a rim's on it");
        }));
        helper.runAfterDelay(40, () -> run(helper, done, () -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, item(TireDesign.PLAIN));
            machine.use(player, player.getMainHandItem(), 0.0);
            check(helper, machine.stage() == TireMachineBlockEntity.Stage.RIM, "a tire of another size won't go on it");
        }));
        helper.runAfterDelay(60, () -> run(helper, done, () -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, item(tire));
            machine.use(player, player.getMainHandItem(), 0.0);
            check(helper, machine.stage() == TireMachineBlockEntity.Stage.LOOSE && player.getMainHandItem().isEmpty(), "one that fits lies on it");
        }));
        hold(helper, done, machine, player, 80, 160);
        helper.runAfterDelay(165, () -> run(helper, done, () -> check(helper, machine.stage() == TireMachineBlockEntity.Stage.SEATING && machine.psi() < 1.0F, "it's worked over the edge: " + machine.stage() + " " + machine.psi())));
        // At 0.32 psi a tick, 33 to 38 takes some 105 to 118 ticks.
        hold(helper, done, machine, player, 180, 284);
        helper.runAfterDelay(300, () -> run(helper, done, () -> {
            check(helper, machine.stage() == TireMachineBlockEntity.Stage.WHEEL && machine.popped() == 2, "both beads are home: " + machine.stage() + " at " + machine.psi());
            check(helper, AdvancementGameTests.earned(player, "on_the_bead"), "Pop, Pop");
            player.setShiftKeyDown(true);
            machine.use(player, ItemStack.EMPTY, 0.0);
            player.setShiftKeyDown(false);
            ItemStack wheel = carried(player).stream().filter(Mounting::isWheel).findFirst().orElse(ItemStack.EMPTY);
            check(helper, !wheel.isEmpty() && machine.stage() == TireMachineBlockEntity.Stage.EMPTY, "the wheel comes off");
            check(helper, Mounting.grams(wheel) >= 10 && Mounting.grams(wheel) <= Balance.WORST && rim.equals(CustomPartItem.of(wheel).design()) && tire.equals(Mounting.tire(wheel).part().design()),
                    "both in one, and out of balance: " + Mounting.grams(wheel));
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, Mounting.withGrams(wheel, 80));
            balancer.use(player, player.getMainHandItem(), 0.0);
            check(helper, balancer.reading() == 80 && !balancer.isKnown() && player.getMainHandItem().isEmpty(), "on the balancer");
        }));
        helper.runAfterDelay(320, () -> run(helper, done, () -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WHEEL_WEIGHTS.get(), 6));
            balancer.use(player, player.getMainHandItem(), 0.0);
            check(helper, balancer.clips().isEmpty() && player.getMainHandItem().getCount() == 6, "not before it's been spun");
        }));
        helper.runAfterDelay(340, () -> run(helper, done, () -> {
            balancer.use(player, ItemStack.EMPTY, 0.3);
            check(helper, balancer.isSpinning(), "round it goes");
        }));
        helper.runAfterDelay(420, () -> run(helper, done, () -> {
            check(helper, balancer.isKnown() && !balancer.isSpinning() && !balancer.isLinedUp(), "80 grams, and somewhere else than the top: " + balancer.off());
            int taps = 0;
            while (!balancer.isLinedUp() && taps++ < 80) {
                balancer.turn(balancer.off() > 0.0F ? -5.0F : 5.0F);
            }
            check(helper, balancer.isLinedUp(), "a tap at a time gets it there: " + balancer.off());
            balancer.use(player, player.getMainHandItem(), 0.0);
            check(helper, balancer.clips().size() == 1 && player.getMainHandItem().getCount() == 2, "four weights go on: " + player.getMainHandItem());
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }));
        helper.runAfterDelay(440, () -> run(helper, done, () -> balancer.use(player, ItemStack.EMPTY, 0.0)));
        helper.runAfterDelay(520, () -> run(helper, done, () -> {
            check(helper, balancer.isKnown() && balancer.reading() <= Balance.GOOD, "as good as it gets: " + balancer.reading());
            check(helper, AdvancementGameTests.earned(player, "in_balance"), "A Balanced Life");
            player.getInventory().clearContent();
            player.setShiftKeyDown(true);
            balancer.use(player, ItemStack.EMPTY, 0.0);
            player.setShiftKeyDown(false);
            ItemStack wheel = carried(player).getFirst();
            check(helper, Mounting.isWheel(wheel) && Mounting.grams(wheel) <= Balance.GOOD && balancer.wheel().isEmpty(), "and off again");
        }));
        helper.runAfterDelay(530, () -> {
            done.run();
            helper.succeed();
        });
    }

    /** Too much air, and it goes with a bang; and breaking a machine gives back what was on it. */
    @GameTest(template = EMPTY, timeoutTicks = 500)
    public static void tooMuchAirBurstsATire(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        player.setGameMode(GameType.SURVIVAL);
        Runnable done = () -> leave(helper, player);
        BlockPos at = new BlockPos(4, 2, 4);
        helper.setBlock(at.below(), Blocks.STONE);
        helper.setBlock(at, ModBlocks.TIRE_MACHINE.get());
        TireMachineBlockEntity machine = (TireMachineBlockEntity) helper.getBlockEntity(at);
        run(helper, done, () -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, item(RimDesign.PLAIN));
            machine.use(player, player.getMainHandItem(), 0.0);
            machine.lay(item(TireDesign.PLAIN));
        });
        hold(helper, done, machine, player, 20, 100);
        hold(helper, done, machine, player, 120, 300);
        helper.runAfterDelay(320, () -> run(helper, done, () -> {
            check(helper, machine.stage() == TireMachineBlockEntity.Stage.RIM, "bang: " + machine.stage());
            AABB near = new AABB(helper.absolutePos(at)).inflate(4.0);
            ItemStack torn = helper.getLevel().getEntitiesOfClass(ItemEntity.class, near).stream().map(ItemEntity::getItem).findFirst().orElse(ItemStack.EMPTY);
            float left = torn.getOrDefault(com.reiko.cars.registry.ModDataComponents.PART_CONDITION.get(), 1.0F);
            check(helper, CustomPartItem.of(torn) != null && left > 0.5F && left < 0.65F, "the tire's the worse for it: " + torn + " " + left);
            helper.getLevel().getEntitiesOfClass(ItemEntity.class, near).forEach(ItemEntity::discard);
            helper.getLevel().destroyBlock(helper.absolutePos(at), true);
            List<ItemStack> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, near).stream().map(ItemEntity::getItem).toList();
            check(helper, drops.size() == 2 && drops.stream().anyMatch(stack -> stack.is(ModBlocks.TIRE_MACHINE.asItem())) && drops.stream().anyMatch(stack -> CustomPartItem.of(stack) != null),
                    "the machine, and the rim that was on it: " + drops);
        }));
        helper.runAfterDelay(330, () -> {
            done.run();
            helper.succeed();
        });
    }

    /** On a car: on in one go, bolted like any rim, off in one piece; and nothing that doesn't fit. */
    @GameTest(template = EMPTY)
    public static void wheelsGoOnInOnePiece(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CustomCar car = CustomCarGameTests.car(helper, CarType.PICKUP_FRAME);
            car.setOwner(player);
            car.setBuild(Examples.of(CarType.PICKUP_FRAME).without(PartSlot.TIRE_FL).without(PartSlot.RIM_FL));
            Vec3 at = car.position();
            player.moveTo(at.x + 2.0, at.y, at.z + 1.5);
            ItemStack wheel = Mounting.wheel(item(RimDesign.PLAIN), item(TireDesign.PLAIN), 45);
            CustomCarGameTests.fit(helper, player, car, PartSlot.RIM_FL, wheel.copy());
            check(helper, car.build().has(PartSlot.TIRE_FL) && Balance.grams(car.build().get(PartSlot.RIM_FL)) == 45 && car.build().get(PartSlot.RIM_FL).isTight(), "the tire came with it");
            check(helper, Assembly.stuck(car.layout().frame, car.build(), PartSlot.TIRE_FL) != null, "which stays on that rim");
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CAR_WRENCH.get()));
            for (int i = 0; i < 20 && car.build().has(PartSlot.RIM_FL); i++) {
                Assembly.loosen(player, car, PartSlot.RIM_FL);
            }
            ItemStack off = carried(player).stream().filter(Mounting::isWheel).findFirst().orElse(ItemStack.EMPTY);
            check(helper, !off.isEmpty() && !car.build().has(PartSlot.TIRE_FL) && Mounting.grams(off) == 45, "off in one piece, no better balanced: " + carried(player));
            // By hand there's no getting one on that's come out of a press; and one off the bench wants a rim of its own size.
            CustomCarGameTests.fit(helper, player, car, PartSlot.RIM_FL, item(RimDesign.PLAIN.withSize(Size.BIG)));
            player.setItemInHand(InteractionHand.MAIN_HAND, item(TireDesign.PLAIN.withSize(Size.BIG)));
            check(helper, !Assembly.fit(player, car, player.getMainHandItem(), PartSlot.TIRE_FL), "a pressed tire wants a Tire Machine");
            player.setItemInHand(InteractionHand.MAIN_HAND, CustomCarGameTests.item("tire_standard"));
            check(helper, !Assembly.fit(player, car, player.getMainHandItem(), PartSlot.TIRE_FL), "an ordinary one doesn't fit a big rim");
            // The same on a ready-made car.
            CarEntity sedan = CarGameTests.car(helper, CarType.SEDAN);
            sedan.setOwner(player);
            Restomod mods = sedan.restomod();
            mods.setBuild(mods.build().without(PartSlot.TIRE_FR).without(PartSlot.RIM_FR));
            player.setItemInHand(InteractionHand.MAIN_HAND, wheel.copy());
            player.setGameMode(GameType.CREATIVE);
            player.moveTo(sedan.getX() - 2.0, sedan.getY(), sedan.getZ() + 1.5);
            check(helper, Assembly.fit(player, mods, player.getMainHandItem(), PartSlot.RIM_FR) && mods.build().has(PartSlot.TIRE_FR) && mods.stats().canRun(), "a wheel goes on a sedan: " + mods.stats().problems);
            check(helper, mods.stats().shake > 0.0 && Mounting.isWheel(mods.takeOff(PartSlot.RIM_FR).getFirst()), "and off it");
            car.discard();
            sedan.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- driving on them ----

    private static Build shod(Build build, RimDesign rim, int grams) {
        for (PartSlot slot : PartSlot.RIMS) {
            build = build.with(slot, new Fitted(part(rim), Grade.STOCK, 5, 0xFFFFFF).withSetting(Balance.setting(grams)))
                    .with(slot.wheelmate(), new Fitted(part(TireDesign.PLAIN), Grade.STOCK, 0, 0xFFFFFF));
        }
        return build;
    }

    /** Wheels that are out of balance shake a car, going fast, and wear its tires; hitting things puts them out, a flimsy rim the most. */
    @GameTest(template = EMPTY)
    public static void unbalancedWheelsShake(GameTestHelper helper) {
        CustomCar car = CustomCarGameTests.car(helper, CarType.PICKUP_FRAME);
        Build plain = Examples.of(CarType.PICKUP_FRAME);
        car.setBuild(plain);
        near(helper, car.stats().shake, 0.0, "ordinary wheels don't shake");
        near(helper, car.stats().wears, 1.0, "or wear");
        car.setBuild(shod(plain, RimDesign.PLAIN, 5));
        check(helper, car.stats().shake == 0.0 && car.stats().wears < 0.95 * TireDesign.PLAIN.wear(), "balanced ones last the longest: " + car.stats().wears);
        car.setBuild(shod(plain, RimDesign.PLAIN, 60));
        double some = car.stats().shake;
        car.setBuild(shod(plain, RimDesign.PLAIN, Balance.WORST));
        check(helper, some > 0.2 && some < 0.8 && car.stats().shake > 0.99 && car.stats().wears > 1.5 * TireDesign.PLAIN.wear(), "60 grams shake it, and 120 shake it badly: " + some);
        check(helper, Wobble.fault(car) == car.stats().shake && Wobble.of(car) == 0.0 && Wobble.grip(car) == 1.0, "but not standing still");
        check(helper, Wobble.at(0.4) == 0.0 && Wobble.at(1.0) > 0.4 && Wobble.at(Wobble.WORST) == 1.0 && Wobble.at(2.2) >= 0.7 && Wobble.at(2.2) < 1.0, "it's worst at about 54 mph");
        // What one hard hit on the nose does, and coming down off something.
        car.setBuild(shod(plain, RimDesign.PLAIN, 0));
        car.crash(1.2, 0.0);
        check(helper, Balance.grams(car.build().get(PartSlot.RIM_FL)) > 5 && Balance.grams(car.build().get(PartSlot.RIM_FR)) > 5 && Balance.grams(car.build().get(PartSlot.RIM_RL)) == 0,
                "the front wheels got it: " + Balance.grams(car.build().get(PartSlot.RIM_FL)));
        car.setBuild(shod(plain, RimDesign.PLAIN, 0));
        Wobble.landed(car, 2.0);
        check(helper, Balance.shakes(car.build()) == 0.0, "two blocks down is nothing");
        Wobble.landed(car, 9.0);
        check(helper, PartSlot.RIMS.stream().allMatch(slot -> Balance.grams(car.build().get(slot)) > 0), "nine is something");
        car.setBuild(plain);
        car.crash(1.2, 0.0);
        check(helper, Balance.shakes(car.build()) == 0.0, "ordinary wheels never mind");
        double flimsy = 0.0;
        double stout = 0.0;
        RandomSource random = RandomSource.create(8);
        for (int i = 0; i < 50; i++) {
            flimsy += Wobble.knocked(new Fitted(part(RimDesign.PLAIN.withMetal(RimDesign.Metal.GOLD).withCount(3).withWidth(0)), Grade.STOCK, 5, 0), 40.0, random);
            stout += Wobble.knocked(new Fitted(part(RimDesign.PLAIN.withMetal(RimDesign.Metal.STEEL).withSpokes(RimDesign.Spokes.DISH)), Grade.STOCK, 5, 0), 40.0, random);
        }
        check(helper, flimsy > stout * 1.6, "a stout rim takes more: " + flimsy + " against " + stout);
        car.discard();
        helper.succeed();
    }

    /** A sports car on bad wheels, up and down the yard: they shake it once it's going, and it's told so. */
    @SuppressWarnings("unchecked")
    @GameTest(template = YARD, timeoutTicks = 200)
    public static void aFastCarShakes(GameTestHelper helper) {
        ServerPlayer driver = join(helper);
        Runnable done = () -> leave(helper, driver);
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 34; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
        CarEntity car = new CarEntity((EntityType<? extends CarEntity>) ModEntities.car(CarType.ELECTRIC_SEDAN), helper.getLevel(), CarType.ELECTRIC_SEDAN) {
            @Override
            public boolean isControlledByLocalInstance() {
                return !isPassenger();
            }
        };
        Vec3 at = helper.absoluteVec(new Vec3(5.0, 1.0, 3.0));
        car.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        helper.getLevel().addFreshEntity(car);
        car.setFuel(car.tankCapacity());
        car.restomod().setBuild(shod(car.restomod().build(), RimDesign.PLAIN, 90));
        CarGameTests.giveKey(driver, car);
        driver.startRiding(car, true);
        double[] most = {0.0, 0.0};
        for (int i = 1; i <= 90; i++) {
            helper.runAfterDelay(i, () -> {
                boolean room = car.getZ() < at.z + 24.0;
                car.setInput(room, !room, false, false, !room);
                if (Wobble.of(car) > most[0]) {
                    most[0] = Wobble.of(car);
                }
                most[1] = Math.max(most[1], car.pace());
            });
        }
        helper.runAfterDelay(95, () -> {
            run(helper, done, () -> check(helper, car.restomod().stats().shake > 0.5 && most[1] > Wobble.STARTS && most[0] > 0.02, "it shook by " + most[0] + " at " + most[1]));
            car.discard();
            done.run();
            helper.succeed();
        });
    }

    /** The four machines and the weights can be made, and dug up again. */
    @GameTest(template = EMPTY)
    public static void theMachinesHaveRecipesAndAreFound(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        for (String id : List.of("wheel_foundry", "tire_press", "tire_machine", "wheel_balancer", "wheel_weights")) {
            var recipe = recipes.byKey(ReikoCars.id(id));
            check(helper, recipe.isPresent() && !recipe.get().value().getResultItem(helper.getLevel().registryAccess()).isEmpty(), "there's a recipe for a " + id);
        }
        check(helper, CarsConfig.get(CarsConfig.WHEEL_BALANCE), "wheels want balancing unless somebody says not");
        for (var block : List.of(ModBlocks.WHEEL_FOUNDRY, ModBlocks.TIRE_PRESS, ModBlocks.TIRE_MACHINE, ModBlocks.WHEEL_BALANCER)) {
            check(helper, block.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), block.getId() + " is dug up with a pickaxe");
        }
        Optional<CustomPart> odd = CustomParts.ALL.stream().filter(CustomPart::isHandmade).filter(part -> part.design() == null).findFirst();
        check(helper, odd.isEmpty() && CustomParts.ALL.stream().filter(CustomPart::isHandmade).count() == 30, "the ones there are (rims, tires, brakes, dashboards, headers, mufflers, engine blocks, speaker boxes, steering wheels, shifters, seats, roll cages, gas tanks, handlebars, fairings, tails and saddles for motorcycles, the lights at either end, grilles, two bumpers, spoilers, springs, shocks, forks and bike shocks, and the coils, rotors and modules of electric ones) have a plain design to begin with: " + odd);
        helper.succeed();
    }
}
