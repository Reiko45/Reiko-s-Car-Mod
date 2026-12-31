package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.CarGameTests.car;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.badge.Badge;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Leaf;
import com.reiko.cars.custom.Workmanship;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.dashboard.Finish;
import com.reiko.cars.key.CarKey;
import com.reiko.cars.key.CarKeys;
import com.reiko.cars.key.Cutting;
import com.reiko.cars.key.FobButton;
import com.reiko.cars.key.KeyDesign;
import com.reiko.cars.key.KeyForm;
import com.reiko.cars.key.KeyMenu;
import com.reiko.cars.key.KeyPreset;
import com.reiko.cars.key.KeyThing;
import com.reiko.cars.key.KeyWork;
import com.reiko.cars.key.Keychain;
import com.reiko.cars.key.Limits;
import com.reiko.cars.key.Metal;
import com.reiko.cars.key.Teeth;
import com.reiko.cars.key.Valet;
import com.reiko.cars.key.ValetDesk;
import com.reiko.cars.key.Valets;
import com.reiko.cars.network.FobPayload;
import com.reiko.cars.network.KeyCarsPayload;
import com.reiko.cars.network.KeyMakingPayload;
import com.reiko.cars.network.SecurityPayload;
import com.reiko.cars.network.ValetPayload;
import com.reiko.cars.network.ValetsPayload;
import com.reiko.cars.registry.ModBlocks;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.security.Fob;
import io.netty.buffer.Unpooled;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Keys people cut themselves, the fobs they've drawn up for them, and the valet keys they lend their cars out with. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class KeyGameTests {
    private static final String EMPTY = "empty";
    private static final int TEETH = Teeth.of(3, 6, 2, 5, 7, 1, 4);

    private KeyGameTests() {
    }

    private static <T> T any(T[] all, RandomSource random) {
        return all[random.nextInt(all.length)];
    }

    /** One with anything at all on it, wherever that is. */
    private static KeyDesign any(RandomSource random) {
        KeyDesign.Draft on = new KeyDesign.Draft().form(any(KeyForm.values(), random))
                .built(any(KeyDesign.Edge.values(), random), any(KeyDesign.Thick.values(), random), any(KeyDesign.Join.values(), random), any(KeyDesign.Cut.values(), random), any(Metal.values(), random))
                .clad(any(Finish.values(), random), any(DashColor.values(), random), random.nextInt(4), any(DashColor.values(), random))
                .hung(any(Metal.values(), random), any(Keychain.values(), random), any(DashColor.values(), random)).named("No. " + random.nextInt(1000));
        for (int i = 0; i < KeyDesign.HANDLES; i++) {
            on.radii[i] += random.nextInt(9) - 4;
        }
        for (int i = random.nextInt(8); i > 0; i--) {
            KeyThing thing = KeyThing.fresh(any(KeyThing.Kind.values(), random), 32, 48);
            on.put(thing.middle(16 + random.nextInt(32), 24 + random.nextInt(48)).styled(random.nextInt(4)).colored(any(DashColor.values(), random), any(DashColor.values(), random)));
        }
        return on.done();
    }

    /** What comes out of {@code codec} at the other end. */
    private static <T> T sent(GameTestHelper helper, StreamCodec<RegistryFriendlyByteBuf, T> codec, T what) {
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        codec.encode(buf, what);
        T out = codec.decode(buf);
        check(helper, buf.readableBytes() == 0, "all of it's read: " + what);
        return out;
    }

    private static ItemStack made(CarEntity car, KeyDesign design, Workmanship level) {
        if (car.lockCode() == 0L) {
            car.setLockCode(Teeth.lock(TEETH));
        }
        return KeyMenu.key(car, new KeyMenu.Job(design, car.getUUID(), Teeth.of(car.lockCode()), false, false, Optional.empty()), new Craft(level, "", ""), Cutting.profile(TEETH), null);
    }

    private static ItemStack valet(CarEntity car, String label, Limits limits) {
        if (car.lockCode() == 0L) {
            car.setLockCode(Teeth.lock(TEETH));
        }
        Valet asked = new Valet(0L, label, limits, GlobalPos.of(car.level().dimension(), car.blockPosition()), -1L);
        return KeyMenu.key(car, new KeyMenu.Job(KeyPreset.VALET.design, car.getUUID(), Teeth.of(car.lockCode()), false, false, Optional.of(asked)), new Craft(Workmanship.GOOD, "", ""), Cutting.profile(TEETH), null);
    }

    private static CarEntity owned(GameTestHelper helper, CarType type, ServerPlayer owner) {
        CarEntity car = car(helper, type);
        car.setOwner(owner);
        car.setFuel(100_000);
        return car;
    }

    private static void ticks(CarEntity car, int ticks) {
        for (int i = 0; i < ticks; i++) {
            car.tickCount++;
            car.tick();
        }
    }

    // ---- designs ----

    /** The finished ones can all be made, all of anything's kept however it's sent or saved, and what isn't a code isn't one. */
    @GameTest(template = EMPTY)
    public static void designsAreKept(GameTestHelper helper) {
        for (KeyPreset preset : KeyPreset.values()) {
            KeyDesign design = preset.design;
            check(helper, design.isWhole(), preset + " can be made: " + (design.trouble() == null ? "" : design.trouble().getString()));
            check(helper, KeyPreset.of(design) == preset && design.materials().getFirst().getItems()[0].is(ModItems.BLANK_KEY.get()), preset + " is made of a blank and the rest");
            check(helper, design.materials().size() <= 7, preset + "'s materials go in a row: " + design.materials().size());
        }
        for (KeyForm form : KeyForm.values()) {
            check(helper, new KeyDesign.Draft().form(form).done().isWhole(), form + " can be made with nothing on it");
        }
        RandomSource random = RandomSource.create(41);
        int whole = 0;
        for (int i = 0; i < 400; i++) {
            KeyDesign design = any(random);
            whole += design.isWhole() ? 1 : 0;
            check(helper, design.code().length() <= KeyDesign.LONGEST, "it's no longer than it can be: " + design.code().length());
            check(helper, design.equals(KeyDesign.shared(" " + design.share() + "\n")) && design.equals(sent(helper, KeyDesign.STREAM_CODEC.cast(), design)), "there and back: " + design);
            check(helper, design.draft().done().equals(design), "taken up and put down again: " + design);
        }
        check(helper, whole > 20, "some of those could be made: " + whole);
        String code = KeyPreset.SPORT.design.share();
        for (String bad : List.of("", "RKK1-", code.substring(0, code.length() - 3), code.replace("RKK1", "RKI1"), KeyPreset.SPORT.design.code() + "AAAA", "hello")) {
            check(helper, KeyDesign.shared(bad) == null, "that isn't one: " + bad);
        }
        helper.succeed();
    }

    // ---- cutting ----

    /** A steady hand cuts one that's as good as they come; too deep and it won't turn; and burrs take something off. */
    @GameTest(template = EMPTY)
    public static void wheelsCutBlades(GameTestHelper helper) {
        RandomSource random = RandomSource.create(7);
        for (int i = 0; i < 12; i++) {
            int teeth = 0;
            for (int j = 0; j < Teeth.CUTS; j++) {
                teeth = Teeth.with(teeth, j, random.nextInt(Teeth.DEEP));
            }
            byte[] trace = SteadyHand.cut(teeth, 0.0F, true);
            Cutting cut = new Cutting(teeth).after(trace, Cutting.LONGEST);
            check(helper, cut.turns() && cut.score() >= 90 && cut.verdict().equals("good"), "cut well: " + cut.score() + " " + cut.verdict());
            check(helper, trace.length / 2 < 1200, "in less than a minute: " + trace.length / 2);
        }
        Cutting burred = new Cutting(TEETH).after(SteadyHand.cut(TEETH, 0.0F, false), Cutting.LONGEST);
        check(helper, burred.turns() && burred.verdict().equals("burrs") && burred.score() < 85, "with the burrs still on: " + burred.score() + " " + burred.verdict());
        Cutting deep = new Cutting(TEETH).after(SteadyHand.cut(TEETH, 2.2F, true), Cutting.LONGEST);
        check(helper, !deep.turns() && deep.verdict().equals("wont_turn"), "far too deep, it doesn't turn");
        check(helper, !new Cutting(TEETH).turns(), "nor does a blank");
        // It looks the way it was cut.
        Cutting well = new Cutting(TEETH).after(SteadyHand.cut(TEETH, 0.0F, true), Cutting.LONGEST);
        String mine = well.profile();
        String machine = Cutting.profile(TEETH);
        int off = 0;
        for (int i = 0; i < Cutting.SAMPLES; i++) {
            off += Math.abs(mine.charAt(i) - machine.charAt(i));
        }
        check(helper, mine.length() == Cutting.SAMPLES && off < Cutting.SAMPLES, "close to a machine's: " + mine + " and " + machine);
        // The notches go with the lock, whatever else there is to its number.
        long lock = Teeth.lock(TEETH);
        check(helper, Teeth.of(lock) == TEETH && Teeth.lock(TEETH) != lock && Teeth.at(TEETH, 4) == 7, "the notches are in the lock");
        helper.succeed();
    }

    // ---- at the bench ----

    private static KeyMenu bench(GameTestHelper helper, ServerPlayer player) {
        BlockPos at = new BlockPos(1, 2, 5);
        helper.setBlock(at.below(), Blocks.STONE);
        helper.setBlock(at, ModBlocks.KEY_BENCH.get());
        player.moveTo(helper.absoluteVec(new Vec3(2.5, 2.0, 5.5)));
        KeyMenu menu = KeyMenu.create(6, player, helper.absolutePos(at));
        player.containerMenu = menu;
        return menu;
    }

    private static void pay(ServerPlayer player, KeyDesign design) {
        for (SizedIngredient material : design.materials()) {
            player.getInventory().add(material.getItems()[0].copyWithCount(material.count()));
        }
    }

    private static List<ItemStack> keys(ServerPlayer player) {
        return player.getInventory().items.stream().filter(stack -> stack.is(ModItems.CAR_KEY.get())).toList();
    }

    private static int blanks(ServerPlayer player) {
        return player.getInventory().countItem(ModItems.BLANK_KEY.get());
    }

    /** From a drawing to a key that starts the car: its own locks, new ones, one that's thought better of and one that's spoiled. */
    @GameTest(template = EMPTY)
    public static void benchesMakeKeys(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CarEntity car = owned(helper, CarType.SEDAN, player);
            KeyDesign design = KeyPreset.SPORT.design.draft().named("Mine").done();
            KeyMenu menu = bench(helper, player);
            check(helper, menu.stillValid(player) && KeyMenu.cars(player, menu.pos()).contains(car), "it knows whose car that is");
            check(helper, !menu.start(design, car.getUUID(), TEETH, true, Optional.empty()), "it's not made of nothing");
            pay(player, design);
            check(helper, !menu.start(design, UUID.randomUUID(), TEETH, true, Optional.empty()), "nor for a car that isn't there");
            KeyDesign off = design.draft().put(KeyThing.button(FobButton.FIND, 2, 2, 13, 0, DashColor.RED, DashColor.WHITE)).done();
            check(helper, menu.canMake(design) && !menu.canMake(off), "nor with a button that's half off it");
            Valet lent = new Valet(0L, "Dana", Limits.PARKING, GlobalPos.of(car.level().dimension(), car.blockPosition()), -1L);
            check(helper, !menu.start(design, car.getUUID(), -1, true, Optional.of(lent)), "nor a valet key, for a car that's no lock yet");

            menu.act(player, KeyMakingPayload.start(design, car.getUUID(), TEETH, true, Optional.empty()));
            check(helper, menu.job() != null && blanks(player) == 0, "it's in the vise");
            menu.act(player, KeyMakingPayload.of(KeyMakingPayload.STOP));
            check(helper, menu.canMake(design) && car.lockCode() == 0L, "and out again, with nothing done to it");

            byte[] trace = SteadyHand.cut(TEETH, 0.0F, true);
            menu.act(player, KeyMakingPayload.start(design, car.getUUID(), TEETH, true, Optional.empty()));
            menu.waited(trace.length / 2);
            menu.act(player, KeyMakingPayload.done(trace));
            check(helper, menu.times() == 1 && menu.result() >= 90 && keys(player).size() == 1, "there it is: " + menu.result());
            ItemStack key = keys(player).getFirst();
            KeyWork work = KeyWork.of(key);
            check(helper, Teeth.of(car.lockCode()) == TEETH && CarKeys.fits(key, car.lockCode()), "the car's locks go with it");
            check(helper, work.design().equals(design) && work.blade().length() == Cutting.SAMPLES && work.craft().maker().equals(player.getGameProfile().getName()), "drawn up like that, and signed: " + work.craft());
            check(helper, work.craft().level() == Workmanship.GOOD, "as good as an apprentice makes them: " + work.craft().level());
            check(helper, AdvancementGameTests.earned(player, "key_player") && AdvancementGameTests.earned(player, "under_lock_and_key") && !AdvancementGameTests.earned(player, "push_my_buttons"), "that's worth something");
            player.startRiding(car, true);
            check(helper, car.keyedIn() && car.isEngineRunning(), "and it starts the car");
            player.stopRiding();

            // A spare, with the same teeth: the locks stay as they are.
            long lock = car.lockCode();
            pay(player, design);
            menu.start(design, car.getUUID(), -1, false, Optional.empty());
            check(helper, menu.job().teeth() == TEETH && !menu.job().fresh(), "like the one there is");
            menu.waited(trace.length / 2);
            menu.done(trace);
            check(helper, car.lockCode() == lock && keys(player).size() == 2 && keys(player).stream().allMatch(each -> CarKeys.fits(each, lock)), "both of them fit");

            // One that's cut in no time at all can't have been cut.
            pay(player, design);
            int other = Teeth.of(7, 7, 7, 7, 7, 7, 7);
            menu.start(design, car.getUUID(), other, false, Optional.empty());
            menu.done(SteadyHand.cut(other, 0.0F, true));
            check(helper, menu.result() == KeyMenu.WASTED && keys(player).size() == 2 && car.lockCode() == lock && blanks(player) == 0, "it's spoiled, and the locks are as they were");

            // New teeth, new locks.
            byte[] again = SteadyHand.cut(other, 0.0F, true);
            pay(player, design);
            menu.start(design, car.getUUID(), other, false, Optional.empty());
            menu.waited(again.length / 2);
            menu.done(again);
            check(helper, car.lockCode() != lock && Teeth.of(car.lockCode()) == other && keys(player).size() == 3, "the locks have been changed");
            check(helper, keys(player).stream().filter(each -> CarKeys.fits(each, car.lockCode())).count() == 1, "only the new one fits them");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** A badge goes into a fob with a place for it, and a great many buttons are worth something. */
    @GameTest(template = EMPTY)
    public static void fobsTakeBadges(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            player.setGameMode(GameType.SURVIVAL);
            CarEntity car = owned(helper, CarType.SEDAN, player);
            KeyMenu menu = bench(helper, player);
            KeyDesign.Draft on = new KeyDesign.Draft().form(KeyForm.SLAB).put(KeyThing.fresh(KeyThing.Kind.BADGE, 32, 48).middle(32, 48));
            KeyDesign design = on.done();
            check(helper, design.isWhole(), "there's room for it");
            pay(player, design);
            check(helper, !menu.canMake(design), "with no badge there's nothing to put in it");
            ItemStack badge = new ItemStack(ModItems.BADGE.get(), 2);
            player.getInventory().add(badge);
            check(helper, menu.badge() == null && !menu.canMake(design), "nor with a blank one");
            player.getInventory().clearContent();
            pay(player, design);
            player.getInventory().add(com.reiko.cars.badge.BadgeItem.stack(BadgeGameTests.badge("Reiko", 'o')).copyWithCount(2));
            Badge drawn = menu.badge();
            check(helper, drawn != null && menu.canMake(design), "with one that's been drawn on there is");
            menu.start(design, car.getUUID(), TEETH, false, Optional.empty());
            check(helper, player.getInventory().countItem(ModItems.BADGE.get()) == 1, "it takes one of them");
            byte[] trace = SteadyHand.cut(TEETH, 0.0F, true);
            menu.waited(trace.length / 2);
            menu.done(trace);
            check(helper, KeyWork.of(keys(player).getFirst()).badge().orElseThrow().equals(drawn), "and that's what's on it");

            player.setGameMode(GameType.CREATIVE);
            KeyDesign.Draft full = new KeyDesign.Draft().form(KeyForm.SLAB);
            for (int i = 0; i < 8; i++) {
                full.put(KeyThing.button(FobButton.values()[i], i % 2 == 0 ? 25 : 39, 24 + i / 2 * 15, 11, 0, DashColor.WHITE, DashColor.BLACK));
            }
            check(helper, full.done().isWhole(), "there's room for eight buttons: " + (full.done().trouble() == null ? "" : full.done().trouble().getString()));
            menu.start(full.done(), car.getUUID(), -1, false, Optional.empty());
            menu.waited(trace.length / 2);
            menu.done(trace);
            check(helper, AdvancementGameTests.earned(player, "push_my_buttons"), "that's a lot of buttons");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- what the good ones are good for ----

    /** The better it's cut the farther off it works; a rough one takes some turning; and with no button for it, it's no good from afar. */
    @GameTest(template = EMPTY)
    public static void goodKeysReachFarther(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CarEntity car = owned(helper, CarType.SEDAN, player);
            double was = 0.0;
            for (Workmanship level : Workmanship.values()) {
                double reach = CarKeys.reach(made(car, KeyPreset.DAILY.design, level), car);
                check(helper, reach >= Math.max(was, CarKeys.FOB_RANGE), level + " reaches " + reach);
                was = reach;
            }
            check(helper, was > 40.0, "a masterpiece goes a good deal farther: " + was);
            ItemStack old = made(car, KeyPreset.OLD_TIMER.design, Workmanship.MASTERPIECE);
            check(helper, !KeyPreset.OLD_TIMER.design.does(FobButton.LOCK) && CarKeys.reach(old, car) <= CarKeys.BY_HAND, "one with no buttons has to be nearly in the lock");
            check(helper, CarKeys.reach(CarKeys.keyFor(car), car) == CarKeys.FOB_RANGE, "a plain one's as it always was");
            Vec3 off = car.position().add(38.0, 0.0, 0.0);
            player.moveTo(off.x, off.y, off.z);
            car.setLocked(true);
            CarKeys.fob(player, CarKeys.keyFor(car));
            check(helper, car.isLocked(), "too far for a plain one");
            CarKeys.fob(player, made(car, KeyPreset.DAILY.design, Workmanship.MASTERPIECE));
            check(helper, !car.isLocked(), "but not for a masterpiece");

            // A rough one sticks.
            player.getInventory().add(made(car, KeyPreset.DAILY.design, Workmanship.ROUGH));
            player.startRiding(car, true);
            check(helper, !car.keyedIn(), "a rough one doesn't turn at once");
            ticks(car, 60);
            check(helper, car.keyedIn(), "but it does turn");
            player.stopRiding();
            ticks(car, 1);
            player.getInventory().add(made(car, KeyPreset.DAILY.design, Workmanship.FINE));
            player.startRiding(car, true);
            check(helper, car.keyedIn(), "with a good one on them as well, that's what they use");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Each button does what it says, so long as it's on there. */
    @GameTest(template = EMPTY)
    public static void buttonsDoWhatTheySay(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = (CustomCar) owned(helper, CarType.ROADSTER_FRAME, player);
            car.setBuild(com.reiko.cars.custom.Examples.of(CarType.ROADSTER_FRAME));
            Vec3 by = car.position().add(3.0, 0.0, 0.0);
            player.moveTo(by.x, by.y, by.z);
            ItemStack plain = CarKeys.keyFor(car);
            ItemStack royal = made(car, KeyPreset.ROYAL.design, Workmanship.GOOD);
            check(helper, Fob.refuses(player, plain, car, SecurityPayload.DOOR) != null && Fob.refuses(player, plain, car, SecurityPayload.PANIC) == null, "a plain key's no button for the doors, but it has the others");
            check(helper, Fob.refuses(player, royal, car, SecurityPayload.DOOR) == null, "this one has");
            check(helper, Fob.refuses(player, royal, car, SecurityPayload.PANIC) != null && Fob.refuses(player, royal, car, SecurityPayload.FIND) != null, "but it can't do what's not on it");
            check(helper, Fob.act(player, car, SecurityPayload.DOOR, 0) == null && car.openings().isOpen(Leaf.Opens.DOOR_FL), "the door opens");
            check(helper, Fob.act(player, car, SecurityPayload.DOOR, 0) == null && !car.openings().isOpen(Leaf.Opens.DOOR_FL), "and shuts");
            check(helper, Fob.act(player, car, SecurityPayload.TOP, 0) == null == car.openings().has(Leaf.Opens.TOP), "so does the top, if it has one that does");
            check(helper, Fob.act(player, car, SecurityPayload.LIGHTS, 0) == null, "the lights come on");
            if (car.hasTrunk()) {
                check(helper, Fob.act(player, car, SecurityPayload.TRUNK, 0) == null && player.containerMenu instanceof ChestMenu, "and there's its trunk");
                player.closeContainer();
                player.moveTo(by.x + 12.0, by.y, by.z);
                check(helper, Fob.act(player, car, SecurityPayload.TRUNK, 0) != null && !(player.containerMenu instanceof ChestMenu), "not from over there");
            }
            FobPayload state = Fob.state(player, InteractionHand.MAIN_HAND, royal, car, true);
            check(helper, (state.flags() & FobPayload.MANAGES) != 0 && (state.flags() & FobPayload.HAS_DOOR) != 0 && state.valet().isEmpty(), "its screen knows what there is");
        });
        leave(helper, player);
        helper.succeed();
    }

    /** What's in the ignition is there for everybody to see, but not which locks it opens. */
    @GameTest(template = EMPTY)
    public static void keysHangInTheIgnition(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = (CustomCar) owned(helper, CarType.SPORT_FRAME, player);
            car.setBuild(com.reiko.cars.custom.Examples.of(CarType.SPORT_FRAME));
            ItemStack key = made(car, KeyPreset.SWEETHEART.design, Workmanship.GOOD);
            player.getInventory().add(CarKeys.keyFor(car));
            player.startRiding(car, true);
            check(helper, car.keyInIgnition().isEmpty(), "a plain key's nothing to look at");
            player.stopRiding();
            ticks(car, 1);
            player.getInventory().add(key.copy());
            player.startRiding(car, true);
            KeyWork shown = KeyWork.of(car.keyInIgnition());
            check(helper, shown != null && shown.design().equals(KeyPreset.SWEETHEART.design), "their own is");
            check(helper, CarKeys.codeOf(car.keyInIgnition()) == 0L, "and it's no use to anybody else");
            player.stopRiding();
            ticks(car, 1);
            check(helper, car.keyInIgnition().isEmpty(), "they take it with them");
        });
        leave(helper, player);
        helper.succeed();
    }

    // ---- valet keys ----

    /** A friend with a valet key can drive it, but only so fast, with so much power, and alone; and they can't get at the trunk. */
    @GameTest(template = EMPTY)
    public static void valetKeysHaveLimits(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        ServerPlayer friend = join(helper);
        ServerPlayer other = join(helper);
        run(helper, () -> leave(helper, owner, friend, other), () -> {
            CarEntity car = owned(helper, CarType.SEDAN, owner);
            car.setLocked(true);
            ItemStack key = valet(car, "Dana", Limits.PARKING);
            Valet valet = car.valets().all().getFirst();
            check(helper, key.get(ModDataComponents.CAR_KEY.get()).isValet() && CarKeys.codeOf(key) == valet.code() && valet.code() != car.lockCode(), "it isn't the car's own");
            check(helper, Teeth.of(valet.code()) == TEETH, "but it's got its teeth");
            check(helper, !car.canBeUsedBy(friend), "with nothing they can't get in");
            friend.getInventory().add(key.copy());
            check(helper, car.canBeUsedBy(friend) && !car.canManage(friend), "with that they can, and no more");
            friend.moveTo(car.position().add(4.0, 0.0, 0.0));
            CarKeys.fob(friend, key);
            check(helper, !car.isLocked(), "it unlocks it");
            friend.startRiding(car, true);
            check(helper, car.keyedIn() && car.isEngineRunning() && car.valets().driving().code() == valet.code(), "and starts it");
            check(helper, car.valets().driving().isUsed(), "and their time's running");
            check(helper, car.valets().power() == 0.5 && Math.abs(car.valets().pace() - 0.4) < 1.0E-6, "at half power and 8 blocks a second");
            check(helper, car.valets().governed(0.4, 0.5) <= 0.4 + 1.0E-6 && car.valets().governed(0.9, 1.0) < 0.9 && car.valets().governed(0.1, 0.2) == 0.2 && car.valets().governed(0.0, -0.2) == -0.2, "and no more than that");
            car.interact(other, InteractionHand.MAIN_HAND);
            check(helper, !other.isPassenger(), "nobody comes along");
            check(helper, car.isShutTo(friend) && !car.isShutTo(owner), "nor do they get into the trunk");
            check(helper, Fob.refuses(friend, key, car, SecurityPayload.START) != null && Fob.refuses(friend, key, car, SecurityPayload.LOCK) == null, "or start it from outside");
            check(helper, Fob.state(friend, InteractionHand.MAIN_HAND, key, car, true).valet().orElseThrow().code() == valet.code(), "and it says so on the key");

            // A real one, and there's nothing they can't do; but with the other in their hand, they're held to that.
            friend.stopRiding();
            ticks(car, 1);
            check(helper, !car.valets().isHeld() && car.valets().power() == 1.0, "nobody's held to anything now");
            friend.getInventory().clearContent();
            friend.getInventory().setItem(12, key.copy());
            friend.getInventory().setItem(13, CarKeys.keyFor(car));
            friend.startRiding(car, true);
            check(helper, car.keyedIn() && !car.valets().isHeld() && !car.isShutTo(friend), "with a real key there's no limits");
            friend.stopRiding();
            ticks(car, 1);
            friend.setItemInHand(InteractionHand.MAIN_HAND, key.copy());
            friend.startRiding(car, true);
            check(helper, car.valets().isHeld(), "with the valet key in hand there are, to see how it goes");
        });
        leave(helper, owner, friend, other);
        helper.succeed();
    }

    /** When their time's up it stops, and too far off it crawls; till its owner lets them have some more. */
    @GameTest(template = EMPTY)
    public static void valetKeysRunOut(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        ServerPlayer friend = join(helper);
        run(helper, () -> leave(helper, owner, friend), () -> {
            CarEntity car = owned(helper, CarType.SEDAN, owner);
            Limits limits = new Limits(0, 25, 5, 100, true, true, "");
            ItemStack key = valet(car, "Dana", limits);
            long code = CarKeys.codeOf(key);
            Valets valets = car.valets();
            friend.getInventory().add(key);
            friend.startRiding(car, true);
            check(helper, car.keyedIn() && valets.pace() > 1.0E3, "as fast as it goes, near home");
            long now = car.level().getGameTime();
            // Too far.
            Vec3 home = car.position();
            car.setPos(home.x, home.y, home.z + 30.0);
            car.setYRot(0.0F); // (that's south: farther off)
            check(helper, valets.pace() < 0.2, "past where they're let it crawls: " + valets.pace());
            car.setYRot(180.0F);
            check(helper, valets.pace() > 1.0E3, "but not on the way back");
            check(helper, !ValetDesk.act(friend, car, new ValetPayload(ValetPayload.HOME, car.getUUID(), code, "", limits)), "they can't change that themselves");
            check(helper, ValetDesk.act(owner, car, new ValetPayload(ValetPayload.HOME, car.getUUID(), code, "", limits)), "its owner can");
            car.setYRot(0.0F);
            check(helper, valets.pace() > 1.0E3, "it's measured from there now");
            car.setPos(home);

            // Too long.
            valets.set(valets.get(code).startedAt(now - 5 * 1200L - 1));
            ticks(car, 2);
            check(helper, !car.keyedIn() && !car.isEngineRunning() && !valets.isHeld(), "when their time's up it stops");
            check(helper, ValetDesk.act(owner, car, new ValetPayload(ValetPayload.AGAIN, car.getUUID(), code, "", limits)), "its owner gives them some more");
            ticks(car, 2);
            check(helper, car.keyedIn() && valets.get(code).left(car.level().getGameTime()) > 5000L, "and off they go again");
            // Another name on it, other limits, and none at all.
            ValetDesk.act(owner, car, new ValetPayload(ValetPayload.SET, car.getUUID(), code, "Somebody", limits.withPace(8).withOnly("Nobody_Here")));
            check(helper, valets.get(code).label().equals("Somebody") && valets.get(code).limits().pace() == 8, "it's changed");
            ticks(car, 2);
            check(helper, !car.keyedIn(), "with somebody else's name on it, it doesn't work for them");
            ValetDesk.act(owner, car, new ValetPayload(ValetPayload.SET, car.getUUID(), code, "Somebody", limits.withOnly(friend.getGameProfile().getName().toUpperCase(java.util.Locale.ROOT))));
            ticks(car, 2);
            check(helper, car.keyedIn(), "with theirs it does");
            ValetsPayload list = ValetDesk.list(car);
            check(helper, list.driving() == code && list.driver().equals(friend.getGameProfile().getName()) && list.valets().size() == 1, "their owner can see who's driving");
            ValetDesk.act(owner, car, new ValetPayload(ValetPayload.CANCEL, car.getUUID(), code, "", limits));
            ticks(car, 2);
            check(helper, !car.keyedIn() && valets.isEmpty(), "once it's cancelled, that's that");
            friend.stopRiding();
            car.setLocked(true);
            check(helper, !car.canBeUsedBy(friend), "it doesn't get them in either");
        });
        leave(helper, owner, friend);
        helper.succeed();
    }

    /** There's only so many of them, they go when the locks are changed, and they're kept with the car, picked up or put away. */
    @GameTest(template = EMPTY)
    public static void valetKeysStayWithTheCar(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        run(helper, () -> leave(helper, owner), () -> {
            CarEntity car = owned(helper, CarType.SEDAN, owner);
            KeyMenu menu = bench(helper, owner);
            owner.setGameMode(GameType.CREATIVE);
            ItemStack first = valet(car, "First", Limits.ERRAND);
            for (int i = 1; i < Valets.MOST; i++) {
                valet(car, "No. " + i, Limits.LEARNER);
            }
            Valet more = new Valet(0L, "One more", Limits.FRIEND, GlobalPos.of(car.level().dimension(), car.blockPosition()), -1L);
            check(helper, car.valets().all().size() == Valets.MOST && car.valets().add("One more", Limits.FRIEND) == null
                    && !menu.start(KeyPreset.VALET.design, car.getUUID(), -1, false, Optional.of(more)), "that's as many as there can be");
            List<Valet> all = car.valets().all();
            CompoundTag saved = new CompoundTag();
            car.saveWithoutId(saved);
            CarEntity again = car(helper, CarType.SEDAN);
            again.load(saved);
            check(helper, again.valets().all().equals(all) && again.valets().has(CarKeys.codeOf(first)), "they're saved with it");
            again.discard();
            List<Valet> carried = car.toItem().get(ModDataComponents.VALETS.get());
            check(helper, carried != null && carried.equals(all), "and picked up with it");
            check(helper, sent(helper, ValetsPayload.STREAM_CODEC, ValetDesk.list(car)).valets().equals(all), "and all of them can be told of");

            car.valets().cancel(all.getLast().code());
            check(helper, menu.start(KeyPreset.VALET.design, car.getUUID(), -1, false, Optional.of(more)), "with one less there's room again");
            byte[] trace = SteadyHand.cut(TEETH, 0.0F, true);
            menu.waited(trace.length / 2);
            menu.done(trace);
            check(helper, car.valets().all().getLast().label().equals("One more") && AdvancementGameTests.earned(owner, "not_a_scratch") && !AdvancementGameTests.earned(owner, "under_lock_and_key"), "from the bench too");

            ItemStack own = made(car, KeyPreset.DAILY.design, Workmanship.GOOD);
            long lock = car.lockCode();
            CarKeys.rekey(car, own);
            check(helper, car.lockCode() != lock && CarKeys.fits(own, car.lockCode()) && Teeth.of(car.lockCode()) == TEETH, "a hand-cut key keeps its teeth when the locks are changed");
            check(helper, car.valets().all().isEmpty() && !CarKeys.isFor(car, CarKeys.codeOf(first)), "and all the valet keys are no good any more");
        });
        leave(helper, owner);
        helper.succeed();
    }

    // ---- everything else ----

    /** All that goes between the server and a player's game gets there whole, whatever's on it. */
    @GameTest(template = EMPTY)
    public static void keysAreSentWhole(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        run(helper, () -> leave(helper, owner), () -> {
            CarEntity car = owned(helper, CarType.SEDAN, owner);
            ItemStack key = valet(car, "A name that's much too long for it", Limits.ERRAND.withOnly("Another_that_is_also_too_long"));
            Valet valet = car.valets().all().getFirst();
            check(helper, valet.label().length() <= Valet.LONGEST_LABEL && valet.limits().only().length() <= Limits.LONGEST_NAME, "it's cut short: " + valet);
            check(helper, sent(helper, Valet.STREAM_CODEC, valet).equals(valet), "a valet key's all there");
            check(helper, ItemStack.matches(sent(helper, ItemStack.STREAM_CODEC, key), key), "and what's in the hand");
            check(helper, ItemStack.matches(ItemStack.parse(helper.getLevel().registryAccess(), key.save(helper.getLevel().registryAccess())).orElseThrow(), key), "saved too");
            KeyMakingPayload start = sent(helper, KeyMakingPayload.STREAM_CODEC, KeyMakingPayload.start(KeyPreset.ROYAL.design, car.getUUID(), TEETH, true, Optional.of(valet)));
            check(helper, KeyPreset.ROYAL.design.equals(KeyDesign.of(start.design())) && start.teeth() == TEETH && start.valet().orElseThrow().equals(valet), "and what's asked for");
            check(helper, sent(helper, KeyMakingPayload.STREAM_CODEC, KeyMakingPayload.done(new byte[Cutting.LONGEST * 2])).trace().length == Cutting.LONGEST * 2, "and as long as anybody can take over it");
            check(helper, sent(helper, KeyCarsPayload.STREAM_CODEC, KeyCarsPayload.of(KeyMenu.cars(owner, car.blockPosition()))).cars().size() == 1, "and which cars there are");
            Limits odd = new Limits(-3, 99_999, 7, 64, true, false, "");
            check(helper, odd.pace() == 0 && odd.far() == 5000 && odd.power() == 75, "limits that nobody could have picked are the nearest ones that they could: " + odd);
            // The old keys, from before there were any of these.
            CarKey plain = new CarKey(77L, "entity.reikocars.sedan", 0xFF0000, "Somebody");
            check(helper, !plain.isValet() && sent(helper, CarKey.STREAM_CODEC, plain).equals(plain), "plain ones are as they were");
        });
        leave(helper, owner);
        helper.succeed();
    }

    private static void words(Component text, List<String> into) {
        if (text.getContents() instanceof TranslatableContents words) {
            into.add(words.getKey());
        }
    }

    /** There's a word for everything, a recipe, and something to dig it up with. */
    @GameTest(template = EMPTY)
    public static void keysAreInTheBook(GameTestHelper helper) {
        JsonObject words;
        try (InputStreamReader in = new InputStreamReader(KeyGameTests.class.getResourceAsStream("/assets/reikocars/lang/en_us.json"), StandardCharsets.UTF_8)) {
            words = JsonParser.parseReader(in).getAsJsonObject();
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
        List<String> keys = new ArrayList<>(List.of("block.reikocars.key_bench", "container.reikocars.key_bench", "jei.reikocars.about.key_bench", "jei.reikocars.about.car_key", "key.reikocars.bench.gone",
                "key.reikocars.bench.wasted", "key.reikocars.no_button", "key.reikocars.no_top", "key.reikocars.no_door", "key.reikocars.no_trunk", "key.reikocars.trunk_far", "key.reikocars.sticks",
                "hud.reikocars.valet", "hud.reikocars.valet_far", "subtitles.reikocars.key.wheel"));
        for (KeyPreset each : KeyPreset.values()) {
            words(each.displayName(), keys);
        }
        for (KeyForm each : KeyForm.values()) {
            words(each.displayName(), keys);
        }
        for (Metal each : Metal.values()) {
            words(each.displayName(), keys);
        }
        for (Keychain each : Keychain.values()) {
            words(each.displayName(), keys);
        }
        for (FobButton each : FobButton.values()) {
            words(each.displayName(), keys);
        }
        for (KeyDesign.Edge each : KeyDesign.Edge.values()) {
            words(each.displayName(), keys);
        }
        for (KeyDesign.Thick each : KeyDesign.Thick.values()) {
            words(each.displayName(), keys);
        }
        for (KeyDesign.Join each : KeyDesign.Join.values()) {
            words(each.displayName(), keys);
        }
        for (KeyDesign.Cut each : KeyDesign.Cut.values()) {
            words(each.displayName(), keys);
        }
        for (KeyThing.Kind each : KeyThing.Kind.values()) {
            words(each.displayName(), keys);
        }
        for (KeyThing.Gem each : KeyThing.Gem.values()) {
            words(each.displayName(), keys);
        }
        for (String verdict : List.of("good", "ragged", "deep", "shallow", "burrs", "wont_turn")) {
            keys.add("gui.reikocars.key.verdict." + verdict);
        }
        check(helper, keys.size() > 80, "that's all of them: " + keys.size());
        for (String key : keys) {
            check(helper, words.has(key), "words for " + key);
        }
        var recipe = helper.getLevel().getRecipeManager().byKey(ReikoCars.id("key_bench"));
        check(helper, recipe.isPresent() && recipe.get().value().getResultItem(helper.getLevel().registryAccess()).is(ModItems.KEY_BENCH.get()), "there's a recipe for the bench");
        check(helper, ModBlocks.KEY_BENCH.get().defaultBlockState().is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE), "and it's dug up with a pickaxe");
        helper.succeed();
    }
}
