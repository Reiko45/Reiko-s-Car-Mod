package com.reiko.cars.gametest;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.dash.CarDash;
import com.reiko.cars.dash.CarPhones;
import com.reiko.cars.network.DashPayload;
import com.reiko.cars.radio.CarRadio;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Dash screens: the songs on them, and their phones. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class DashGameTests {
    private DashGameTests() {
    }

    /** A car with a screen, and somebody at its wheel. */
    private static CustomCar called(GameTestHelper helper, List<ServerPlayer> players, int x) {
        CustomCar car = SecurityGameTests.with(helper, CarType.MIDSIZE_FRAME, "screen_clip", "dashcam_front");
        car.moveTo(car.getX() + x, car.getY(), car.getZ());
        ServerPlayer player = CarGameTests.join(helper);
        player.startRiding(car, true);
        players.add(player);
        return car;
    }

    /** Discs are copied on to it and stay in hand; it plays them in order, forgets them again, and has them after it's been saved. */
    @GameTest(template = "empty", batch = "dash")
    public static void songsAreCopied(GameTestHelper helper) {
        List<ServerPlayer> players = new ArrayList<>();
        try {
            CustomCar car = called(helper, players, 0);
            ServerPlayer player = players.getFirst();
            CarDash dash = car.dash();
            helper.assertTrue(dash.isOn(), "a clip-on screen is on with somebody in the car");
            helper.assertTrue(dash.copy(player) != null, "there's no disc to copy");
            ItemStack[] discs = {new ItemStack(Items.MUSIC_DISC_CAT), new ItemStack(Items.MUSIC_DISC_BLOCKS), new ItemStack(Items.MUSIC_DISC_MALL)};
            for (ItemStack disc : discs) {
                player.setItemInHand(InteractionHand.MAIN_HAND, disc);
                helper.assertTrue(dash.copy(player) == null, "a disc in hand is copied");
            }
            helper.assertTrue(player.getMainHandItem().is(Items.MUSIC_DISC_MALL), "and stays there");
            helper.assertTrue(dash.copy(player) != null && dash.songs().size() == 3, "the same one isn't copied twice");
            dash.play(0);
            helper.assertTrue(dash.isPlaying() && CarRadio.on(car.radioState()) && car.radioDiscPlaying().is(Items.MUSIC_DISC_CAT), "the first plays");
            dash.skip(1);
            helper.assertTrue(dash.at() == 1 && car.radioDiscPlaying().is(Items.MUSIC_DISC_BLOCKS), "then the next");
            dash.skip(-1);
            dash.skip(-1);
            helper.assertTrue(dash.at() == 2, "and back past the first is the last");
            dash.erase(0);
            helper.assertTrue(dash.songs().size() == 2 && dash.at() == 1 && car.radioDiscPlaying().is(Items.MUSIC_DISC_MALL), "rubbing one out leaves the others as they are");
            CompoundTag saved = dash.save();
            dash.erase(0);
            dash.erase(0);
            helper.assertTrue(dash.songs().isEmpty() && !CarRadio.on(car.radioState()), "with none left it's quiet");
            dash.load(saved);
            helper.assertTrue(dash.songs().size() == 2 && dash.songs().get(1).is(Items.MUSIC_DISC_MALL), "they're there again when the car is");
            // A disc in the slot is what plays once these stop.
            car.radioDisc().setItem(0, new ItemStack(Items.MUSIC_DISC_WARD));
            dash.play(0);
            helper.assertTrue(car.radioDiscPlaying().is(Items.MUSIC_DISC_BLOCKS), "a song goes before the disc in the slot");
            dash.stop();
            helper.assertTrue(car.radioDiscPlaying().is(Items.MUSIC_DISC_WARD) && car.radioDisc().getItem(0).is(Items.MUSIC_DISC_WARD), "and the disc's still there after");
            for (int i = 0; i < 20; i++) {
                ItemStack disc = new ItemStack(i % 2 == 0 ? Items.MUSIC_DISC_FAR : Items.MUSIC_DISC_STRAD);
                car.radioDisc().setItem(0, disc);
                dash.copy(player);
            }
            helper.assertTrue(dash.songs().size() == 4, "two more, once each");
        } finally {
            CarGameTests.leave(helper, players.toArray(ServerPlayer[]::new));
        }
        helper.succeed();
    }

    /** One car rings another: it's answered, they talk, and one hangs up. A call that isn't answered is missed. */
    @GameTest(template = "empty", batch = "dash")
    public static void carsCallEachOther(GameTestHelper helper) {
        List<ServerPlayer> players = new ArrayList<>();
        try {
            CustomCar one = called(helper, players, 0);
            CustomCar two = called(helper, players, 0);
            helper.assertTrue(CarPhones.dial(one, one) != null, "nobody rings themselves");
            helper.assertTrue(CarPhones.dial(one, two) == null, "it rings");
            helper.assertTrue(CarPhones.isRinging(two) && !CarPhones.isTalking(one), "but nobody's talking yet");
            helper.assertTrue(CarPhones.say(players.get(0), one, Component.literal("Hello?")) == 0, "so nobody hears anything");
            CarPhones.answer(two);
            helper.assertTrue(CarPhones.isTalking(one) && CarPhones.isTalking(two), "it's answered");
            helper.assertTrue(CarPhones.say(players.get(0), one, Component.literal("Hello!")) == 2, "and heard in both cars");
            helper.assertTrue(CarPhones.sendPlace(players.get(0), one, "The lake", BlockPos.ZERO) == 1, "a place goes to the other one");
            CarPhones.hangUp(one);
            helper.assertTrue(CarPhones.call(one) == null && CarPhones.call(two) == null, "one hanging up ends it");
            helper.assertTrue(one.dash().recents().getFirst().way() == CarDash.Recent.Way.OUT && two.dash().recents().getFirst().way() == CarDash.Recent.Way.IN, "both remember it");
            // Not answered.
            helper.assertTrue(CarPhones.dial(two, one) == null, "it rings back");
            CarPhones.hangUp(two);
            helper.assertTrue(CarPhones.call(one) == null && one.dash().recents().getFirst().way() == CarDash.Recent.Way.MISSED, "giving up is a missed call");
            // Left alone.
            one.dash().setQuiet(true);
            helper.assertTrue(CarPhones.dial(two, one) != null && CarPhones.call(two) == null, "one that wants to be left alone can't be rung");
            one.dash().setQuiet(false);
            // Getting out ends it.
            CarPhones.dial(one, two);
            CarPhones.answer(two);
            players.get(1).stopRiding();
            CarPhones.tick();
            helper.assertTrue(CarPhones.call(one) == null, "getting out hangs up");
            helper.assertTrue(CarPhones.dial(one, two) != null, "and nobody answers an empty car");
        } finally {
            CarGameTests.leave(helper, players.toArray(ServerPlayer[]::new));
        }
        helper.succeed();
    }

    /** Four cars can be in one call; a fifth can't, and the rest go on when one leaves. */
    @GameTest(template = "empty", batch = "dash")
    public static void fourCarsInACall(GameTestHelper helper) {
        List<ServerPlayer> players = new ArrayList<>();
        try {
            List<CustomCar> cars = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                cars.add(called(helper, players, 0));
            }
            for (int i = 1; i < 4; i++) {
                helper.assertTrue(CarPhones.dial(cars.get(i - 1), cars.get(i)) == null, "car " + i + " is brought in"); // (by whoever was last)
                CarPhones.answer(cars.get(i));
            }
            helper.assertTrue(CarPhones.call(cars.get(0)).talking() == 4, "all four are talking");
            helper.assertTrue(CarPhones.dial(cars.get(0), cars.get(4)) != null, "there's no room for a fifth");
            helper.assertTrue(CarPhones.dial(cars.get(4), cars.get(2)) != null, "and the line's busy from outside");
            helper.assertTrue(CarPhones.say(players.get(3), cars.get(3), Component.literal("Party!")) == 4, "everybody hears it");
            CarPhones.hangUp(cars.get(0));
            helper.assertTrue(CarPhones.call(cars.get(1)).talking() == 3 && CarPhones.isTalking(cars.get(3)), "the rest go on");
            for (CustomCar car : cars) {
                CarPhones.hangUp(car);
            }
            helper.assertTrue(cars.stream().allMatch(car -> CarPhones.call(car) == null), "till they've all gone");
        } finally {
            CarGameTests.leave(helper, players.toArray(ServerPlayer[]::new));
        }
        helper.succeed();
    }

    /** What the server makes of taps: only from somebody in the car, and with its screen on. */
    @GameTest(template = "empty", batch = "dash")
    public static void tapsAreChecked(GameTestHelper helper) {
        List<ServerPlayer> players = new ArrayList<>();
        CustomCar car = called(helper, players, 0);
        ServerPlayer player = players.getFirst();
        com.reiko.cars.dash.DashWork.act(player, new DashPayload(DashPayload.RADIO, CarRadio.BUTTON_SOURCE + 1));
        helper.assertTrue(CarRadio.on(car.radioState()) && CarRadio.source(car.radioState()) == 1, "it tunes the radio");
        com.reiko.cars.dash.DashWork.act(player, new DashPayload(DashPayload.QUIET, 1));
        helper.assertTrue(car.dash().isQuiet(), "and the bell's off");
        com.reiko.cars.dash.DashWork.act(player, new DashPayload(DashPayload.PLAY, 5));
        com.reiko.cars.dash.DashWork.act(player, new DashPayload(DashPayload.ERASE, -3));
        com.reiko.cars.dash.DashWork.act(player, new DashPayload(DashPayload.RADIO, 99));
        com.reiko.cars.dash.DashWork.act(player, new DashPayload(99));
        helper.assertTrue(CarRadio.source(car.radioState()) == 1, "nonsense does nothing");
        player.stopRiding();
        com.reiko.cars.dash.DashWork.act(player, new DashPayload(DashPayload.QUIET, 0));
        helper.assertTrue(car.dash().isQuiet(), "nor does somebody who isn't in it");
        // One that's wired in needs its circuit; and a tall one doesn't share the dash with gauges.
        CustomCar wired = SecurityGameTests.with(helper, CarType.MIDSIZE_FRAME, "screen_touch", "fuse_relay");
        player.startRiding(wired, true);
        Runnable gone = () -> CarGameTests.leave(helper, player);
        helper.runAfterDelay(4, () -> CarGameTests.run(helper, gone, () -> {
            helper.assertTrue(!wired.dash().isOn(), "with no wires to it it's dark");
            wired.setWiring(com.reiko.cars.wiring.WiringWork.suggest(wired));
            helper.runAfterDelay(6, () -> CarGameTests.run(helper, gone, () -> {
                helper.assertTrue(wired.dash().isOn(), "wired up, it's on with the car");
                gone.run();
                helper.succeed();
            }));
        }));
    }
}
