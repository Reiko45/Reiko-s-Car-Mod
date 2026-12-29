package com.reiko.cars.gametest;

import static com.reiko.cars.gametest.AdvancementGameTests.earned;
import static com.reiko.cars.gametest.CarGameTests.check;
import static com.reiko.cars.gametest.CarGameTests.join;
import static com.reiko.cars.gametest.CarGameTests.leave;
import static com.reiko.cars.gametest.CarGameTests.run;
import static com.reiko.cars.gametest.CustomCarGameTests.car;
import static com.reiko.cars.gametest.MovingPartsGameTests.ready;

import com.mojang.serialization.JsonOps;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.car.CarType;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Examples;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.WiringPayload;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.wiring.CarWiring;
import com.reiko.cars.wiring.Circuit;
import com.reiko.cars.wiring.Device;
import com.reiko.cars.wiring.Source;
import com.reiko.cars.wiring.Wiring;
import com.reiko.cars.wiring.WiringWork;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Custom cars' wiring: what a switch works, fuses that blow and wires that burn, what it all takes, and what's on the ends of it. */
@GameTestHolder(ReikoCars.MODID)
@PrefixGameTestTemplate(false)
public final class WiringGameTests {
    private static final String EMPTY = "empty";

    private WiringGameTests() {
    }

    private static CustomCar wired(GameTestHelper helper, CarType type, String... parts) {
        Build build = Examples.of(type);
        for (String id : parts) {
            CustomPart part = CustomParts.get(id);
            for (PartSlot slot : PartSlot.of(part.kind())) {
                if (FrameKind.of(type).has(slot)) {
                    build = build.with(slot, Fitted.tight(part));
                }
            }
        }
        return ready(car(helper, type), build);
    }

    private static Circuit circuit(Source source, int fuse, boolean heavy, Device... devices) {
        int bits = 0;
        for (Device device : devices) {
            bits |= device.bit();
        }
        return new Circuit(source, bits, 14, heavy, fuse, Circuit.State.OK, false);
    }

    private static void wire(CustomCar car, Circuit... circuits) {
        car.setWiring(new Wiring(List.of(circuits), 0, List.of()));
        tick(car, 1);
    }

    private static void tick(CustomCar car, int ticks) {
        for (int i = 0; i < ticks; i++) {
            car.tickCount++;
            car.electrics().tick();
        }
    }

    /** How many ticks it takes until {@code done}, or 10,000. */
    private static int until(CustomCar car, BooleanSupplier done) {
        for (int i = 0; i < 10_000; i++) {
            if (done.getAsBoolean()) {
                return i;
            }
            car.setCharge(1.0F);
            tick(car, 1);
        }
        return 10_000;
    }

    private static void act(ServerPlayer player, CustomCar car, int action, int index, int value) {
        WiringWork.act(player, car, new WiringPayload(car.getId(), action, index, value));
    }

    @GameTest(template = EMPTY)
    public static void switchesWorkThings(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = wired(helper, CarType.MIDSIZE_FRAME, "fuse_glass", "switches_toggle", "glight_beacon", "smoke_bubbles", "horn_twin");
            car.setOwner(player);
            player.startRiding(car, true);
            wire(car, circuit(Source.SWITCH_1, 10, false, Device.LIGHTS), circuit(Source.SWITCH_2, 10, false, Device.SMOKE), circuit(Source.SWITCH_2, 10, false, Device.HORN));
            check(helper, !car.isPowered(Device.LIGHTS), "nothing's on yet");
            act(player, car, WiringPayload.PRESS, 0, 0);
            tick(car, 1);
            check(helper, car.isPowered(Device.LIGHTS) && !car.isPowered(Device.SMOKE) && earned(player, "what_does_this_do"), "the first switch does the beacon");
            act(player, car, WiringPayload.PRESS, 1, 0);
            tick(car, 1);
            check(helper, car.isPowered(Device.SMOKE) && car.isPowered(Device.HORN), "one switch can turn on two circuits");
            tick(car, 40);
            check(helper, car.isPowered(Device.LIGHTS), "it stays where it's put");
            act(player, car, WiringPayload.PRESS, 0, 0);
            tick(car, 1);
            check(helper, !car.isPowered(Device.LIGHTS) && car.isPowered(Device.SMOKE), "and off again");

            // One that springs back is only on while it's held.
            act(player, car, WiringPayload.PRESS, 1, 0);
            car.setWiring(car.wiring().withSpring(1, true));
            tick(car, 8);
            check(helper, !car.isPowered(Device.HORN), "not held");
            act(player, car, WiringPayload.PRESS, 1, 0);
            tick(car, 60);
            check(helper, car.isPowered(Device.HORN), "held");
            act(player, car, WiringPayload.RELEASE, 1, 0);
            tick(car, 6);
            check(helper, !car.isPowered(Device.HORN), "let go");

            // No fuse, no battery, no fuse box, or no such switch: nothing.
            act(player, car, WiringPayload.PRESS, 0, 0);
            wire(car, circuit(Source.SWITCH_1, 0, false, Device.LIGHTS));
            check(helper, !car.isPowered(Device.LIGHTS), "no fuse in it");
            wire(car, circuit(Source.SWITCH_1, 10, false, Device.LIGHTS));
            check(helper, car.isPowered(Device.LIGHTS), "a fuse in it");
            car.setCharge(0.0F);
            tick(car, 1);
            check(helper, !car.isPowered(Device.LIGHTS), "a flat battery");
            car.setCharge(1.0F);
            Build whole = car.build();
            car.setBuild(whole.without(PartSlot.FUSE_BOX));
            tick(car, 1);
            check(helper, !car.isPowered(Device.LIGHTS), "no fuse box");
            car.setBuild(whole);
            tick(car, 1);
            check(helper, car.isPowered(Device.LIGHTS), "its wires are still there when that goes back in");
            wire(car, circuit(Source.SWITCH_5, 10, false, Device.LIGHTS));
            car.electrics().setThrown(0b11111);
            tick(car, 1);
            check(helper, !car.isPowered(Device.LIGHTS), "there are three switches, not five");
            // A small box only reaches so far.
            wire(car, Circuit.EMPTY, Circuit.EMPTY, Circuit.EMPTY, Circuit.EMPTY, circuit(Source.SWITCH_1, 10, false, Device.LIGHTS));
            check(helper, car.isPowered(Device.LIGHTS), "the fifth of five");
            car.setBuild(whole.with(PartSlot.FUSE_BOX, Fitted.tight(CustomParts.get("fuse_homemade"))));
            tick(car, 1);
            check(helper, !car.isPowered(Device.LIGHTS), "the fifth of three");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void theCarWorksThingsToo(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = wired(helper, CarType.MIDSIZE_FRAME, "fuse_relay", "horn_twin", "camera_color", "glight_strobe");
            car.setOwner(player);
            wire(car, circuit(Source.REVERSE, 5, false, Device.CAMERA), circuit(Source.HORN_BUTTON, 10, false, Device.HORN), circuit(Source.BRAKE, 10, false, Device.LIGHTS),
                    circuit(Source.DOOR, 5, false, Device.CAR_HORN).withFlash(true));
            player.startRiding(car, true);
            tick(car, 30);
            check(helper, !car.isPowered(Device.CAMERA) && !car.isPowered(Device.HORN) && !car.isPowered(Device.LIGHTS) && !car.isPowered(Device.CAR_HORN), "all quiet");
            act(player, car, WiringPayload.PEDALS, CarWiring.REVERSE, 0);
            tick(car, 1);
            check(helper, car.isPowered(Device.CAMERA) && !car.isPowered(Device.HORN), "the camera comes on in reverse");
            act(player, car, WiringPayload.PEDALS, CarWiring.HORN | CarWiring.BRAKE, 0);
            tick(car, 1);
            check(helper, !car.isPowered(Device.CAMERA) && car.isPowered(Device.HORN) && car.isPowered(Device.LIGHTS), "the horn and the brakes");
            act(player, car, WiringPayload.PEDALS, 0, 0);
            car.openings().show(Opens.DOOR_FR, true);
            int on = 0;
            for (int i = 0; i < CarWiring.BLINK * 8; i++) {
                tick(car, 1);
                on += car.isPowered(Device.CAR_HORN) ? 1 : 0;
            }
            check(helper, on == CarWiring.BLINK * 4, "a door left open, and it blinks: " + on);
            // With nobody driving, nobody's foot is on anything.
            act(player, car, WiringPayload.PEDALS, CarWiring.HORN, 0);
            player.stopRiding();
            tick(car, 1);
            check(helper, !car.isPowered(Device.HORN), "nobody's on the horn");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void fusesBlow(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = wired(helper, CarType.MIDSIZE_FRAME, "fuse_glass", "switches_toggle", "horn_train", "glight_beacon");
            car.setOwner(player);
            player.setGameMode(GameType.SURVIVAL);
            player.startRiding(car, true);
            wire(car, circuit(Source.SWITCH_1, 10, true, Device.HORN), circuit(Source.SWITCH_1, 10, false, Device.LIGHTS));
            act(player, car, WiringPayload.PRESS, 0, 0);
            int ticks = until(car, () -> car.wiring().circuit(0).state() != Circuit.State.OK);
            check(helper, ticks > 2 && ticks < 12 && car.wiring().circuit(0).state() == Circuit.State.BLOWN, "thirty amps through a ten amp fuse: " + ticks);
            tick(car, 1);
            check(helper, !car.isPowered(Device.HORN) && car.isPowered(Device.LIGHTS) && earned(player, "thats_what_its_for"), "the other circuit's all right");
            act(player, car, WiringPayload.RESET, 0, 0);
            check(helper, car.wiring().circuit(0).state() == Circuit.State.BLOWN, "a fuse can't be reset");
            act(player, car, WiringPayload.FUSE, 0, 30);
            check(helper, car.wiring().circuit(0).fuse() == 10, "no fuse, no fuse");
            player.getInventory().add(new ItemStack(ModItems.FUSE.get(), 2));
            act(player, car, WiringPayload.FUSE, 0, 30);
            check(helper, car.wiring().circuit(0).isLive() && player.getInventory().countItem(ModItems.FUSE.get()) == 1, "a new one, bigger");
            check(helper, until(car, () -> !car.wiring().circuit(0).isLive()) == 10_000 && car.isPowered(Device.HORN), "and thirty through a thirty is fine, on heavy wire");
            check(helper, earned(player, "next_town_over"), "choo choo");

            // Breakers trip, and are reset for nothing.
            CustomCar other = wired(helper, CarType.MIDSIZE_FRAME, "fuse_relay", "switches_toggle", "horn_train");
            other.setOwner(player);
            player.startRiding(other, true);
            wire(other, circuit(Source.SWITCH_1, 20, true, Device.HORN));
            act(player, other, WiringPayload.PRESS, 0, 0);
            until(other, () -> other.wiring().circuit(0).state() != Circuit.State.OK);
            check(helper, other.wiring().circuit(0).state() == Circuit.State.BLOWN, "tripped");
            act(player, other, WiringPayload.PRESS, 0, 0);
            act(player, other, WiringPayload.RESET, 0, 0);
            check(helper, other.wiring().circuit(0).isLive() && player.getInventory().countItem(ModItems.FUSE.get()) == 1, "and reset");
            car.discard();
            other.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    /** Semis and buses have a place for all of it, and what's wired up beats the trumpets on the roof. */
    @GameTest(template = EMPTY)
    public static void bigOnesToo(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            for (CarType type : CarType.values()) {
                if (!type.isHeavyFrame()) {
                    continue;
                }
                CustomCar car = wired(helper, type, "fuse_glass", "switches_toggle", "horn_air", "smoke_fog", "glight_beacon", "opener_motors", "camera_color", "roofext_train_horns");
                for (PartSlot slot : new PartSlot[] {PartSlot.FUSE_BOX, PartSlot.SWITCH_PANEL, PartSlot.HORN, PartSlot.SMOKE_MAKER, PartSlot.GADGET_LIGHTS, PartSlot.DOOR_OPENERS, PartSlot.BACKUP_CAMERA}) {
                    check(helper, car.build().has(slot) && car.layout().pieces.stream().anyMatch(piece -> piece.slot == slot), type + " has nowhere for its " + slot);
                }
                car.setOwner(player);
                player.startRiding(car, true);
                wire(car, circuit(Source.HORN_BUTTON, 30, true, Device.HORN));
                car.honk();
                check(helper, !earned(player, "next_town_over"), "the wired ones sound instead");
                car.discard();
            }
        });
        leave(helper, player);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void wiresBurn(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = wired(helper, CarType.MIDSIZE_FRAME, "fuse_glass", "switches_toggle", "horn_train");
            car.setOwner(player);
            player.setGameMode(GameType.SURVIVAL);
            player.getInventory().add(new ItemStack(ModItems.WIRE_STRIPPERS.get()));
            player.startRiding(car, true);
            wire(car, circuit(Source.SWITCH_1, 30, false, Device.HORN));
            act(player, car, WiringPayload.PRESS, 0, 0);
            int big = until(car, () -> car.wiring().circuit(0).state() != Circuit.State.OK);
            check(helper, big > 20 && big < 400 && car.wiring().circuit(0).state() == Circuit.State.BURNT && earned(player, "do_you_smell_smoke"), "thin wire, thirty amps: " + big);
            tick(car, 1);
            check(helper, !car.isPowered(Device.HORN), "it's burnt through");
            player.getInventory().add(new ItemStack(ModItems.FUSE.get(), 1));
            act(player, car, WiringPayload.FUSE, 0, 30);
            check(helper, car.wiring().circuit(0).state() == Circuit.State.BURNT, "a fuse won't mend that");
            int fuses = player.getInventory().countItem(ModItems.FUSE.get());
            act(player, car, WiringPayload.CLEAR, 0, 0);
            check(helper, car.wiring().circuit(0).isEmpty() && player.getInventory().countItem(ModItems.WIRE.get()) == 0 && player.getInventory().countItem(ModItems.FUSE.get()) == fuses,
                    "it comes out, and it's no use to anyone");
            // A short toot is all right.
            wire(car, circuit(Source.SWITCH_1, Circuit.COIN, false, Device.HORN).withFlash(false));
            tick(car, 20);
            act(player, car, WiringPayload.PRESS, 0, 0);
            tick(car, 600);
            check(helper, car.wiring().circuit(0).isLive(), "it cools down again");
            act(player, car, WiringPayload.PRESS, 0, 0);
            check(helper, until(car, () -> !car.wiring().circuit(0).isLive()) < 400, "but a coin's no fuse");
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void wiringTakesWire(GameTestHelper helper) {
        ServerPlayer owner = join(helper);
        ServerPlayer stranger = join(helper);
        run(helper, () -> leave(helper, owner, stranger), () -> {
            CustomCar car = wired(helper, CarType.MIDSIZE_FRAME, "fuse_glass", "switches_toggle", "horn_twin", "camera_sonar");
            car.setOwner(owner);
            for (ServerPlayer player : List.of(owner, stranger)) {
                player.setGameMode(GameType.SURVIVAL);
                player.moveTo(car.position().add(1.8, 0.0, 0.0));
            }
            Item wire = ModItems.WIRE.get();
            act(owner, car, WiringPayload.SOURCE, 0, Source.SWITCH_1.ordinal());
            check(helper, car.wiring().isNone(), "no strippers");
            owner.getInventory().add(new ItemStack(ModItems.WIRE_STRIPPERS.get()));
            act(owner, car, WiringPayload.SOURCE, 0, Source.SWITCH_1.ordinal());
            check(helper, car.wiring().isNone(), "no wire");
            owner.getInventory().add(new ItemStack(wire, 5));
            owner.getInventory().add(new ItemStack(ModItems.FUSE.get(), 5));
            act(owner, car, WiringPayload.SOURCE, 0, Source.SWITCH_1.ordinal());
            act(owner, car, WiringPayload.DEVICE, 0, Device.HORN.ordinal());
            check(helper, !earned(owner, "live_wire") && !car.wiring().circuit(0).isLive(), "it wants a fuse");
            act(owner, car, WiringPayload.FUSE, 0, 10);
            check(helper, car.wiring().circuit(0).isLive() && owner.getInventory().countItem(wire) == 3 && owner.getInventory().countItem(ModItems.FUSE.get()) == 4 && earned(owner, "live_wire"),
                    "two lengths of wire and a fuse");
            act(owner, car, WiringPayload.DEVICE, 0, Device.SMOKE.ordinal());
            check(helper, !car.wiring().circuit(0).works(Device.SMOKE), "it has no smoke machine");
            act(owner, car, WiringPayload.HEAVY, 0, 0);
            check(helper, !car.wiring().circuit(0).heavy(), "no heavy wire");
            owner.getInventory().add(new ItemStack(ModItems.HEAVY_WIRE.get(), 2));
            act(owner, car, WiringPayload.HEAVY, 0, 0);
            check(helper, car.wiring().circuit(0).heavy() && owner.getInventory().countItem(wire) == 5 && owner.getInventory().countItem(ModItems.HEAVY_WIRE.get()) == 0, "heavy for thin");
            act(owner, car, WiringPayload.FUSE, 0, Circuit.COIN);
            check(helper, car.wiring().circuit(0).fuse() == 10, "no coin");
            owner.getInventory().add(new ItemStack(Items.COPPER_INGOT));
            act(owner, car, WiringPayload.FUSE, 0, Circuit.COIN);
            check(helper, car.wiring().circuit(0).fuse() == Circuit.COIN && owner.getInventory().countItem(Items.COPPER_INGOT) == 0 && owner.getInventory().countItem(ModItems.FUSE.get()) == 5,
                    "a coin for a fuse");
            Wiring before = car.wiring();
            act(stranger, car, WiringPayload.CLEAR, 0, 0);
            check(helper, car.wiring().equals(before), "it's none of a stranger's business");
            act(owner, car, WiringPayload.CLEAR, 0, 0);
            check(helper, car.wiring().isNone() && owner.getInventory().countItem(ModItems.HEAVY_WIRE.get()) == 2 && owner.getInventory().countItem(Items.COPPER_INGOT) == 1, "it all comes back");

            // By itself: the sensors on reverse, and the horns on the button.
            act(owner, car, WiringPayload.AUTO, 0, 0);
            check(helper, car.wiring().runs(car, Device.CAMERA, Source.REVERSE) && car.wiring().runs(car, Device.HORN, Source.HORN_BUTTON) && earned(owner, "eyes_in_the_back"),
                    "wired up for them: " + car.wiring());
            check(helper, owner.getInventory().countItem(wire) < 5 && owner.getInventory().countItem(ModItems.FUSE.get()) < 5, "out of their own pocket");
            car.discard();
        });
        leave(helper, owner, stranger);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void doorsGoByWire(GameTestHelper helper) {
        CustomCar car = wired(helper, CarType.MIDSIZE_FRAME, "fuse_relay", "switches_cockpit", "opener_motors", "roof_folding");
        wire(car, circuit(Source.SWITCH_1, 30, true, Device.DOORS_LEFT), circuit(Source.SWITCH_2, 30, true, Device.DOORS_LEFT, Device.DOORS_RIGHT), circuit(Source.SWITCH_3, 30, true, Device.TOP),
                circuit(Source.KEY_FOB, 10, false, Device.HAZARDS));
        car.electrics().setThrown(0b001);
        tick(car, 1);
        check(helper, car.openings().isOpen(Opens.DOOR_FL) && car.openings().isOpen(Opens.DOOR_RL) && !car.openings().isOpen(Opens.DOOR_FR), "the left ones");
        tick(car, 200);
        check(helper, car.openings().isOpen(Opens.DOOR_FL) && car.wiring().circuit(0).isLive(), "they stay open, and draw nothing for it");
        car.electrics().setThrown(0b000);
        tick(car, 1);
        check(helper, !car.openings().isOpen(Opens.DOOR_FL) && !car.openings().isOpen(Opens.DOOR_RL), "and shut");
        car.electrics().setThrown(0b110);
        tick(car, 1);
        check(helper, car.openings().isOpen(Opens.DOOR_FL) && car.openings().isOpen(Opens.DOOR_FR) && car.openings().isOpen(Opens.TOP), "everything at once");
        car.electrics().setThrown(0);
        tick(car, 1);
        check(helper, !car.openings().anyDoor() && !car.openings().isOpen(Opens.TOP), "and shut");
        car.electrics().fob(true);
        tick(car, 1);
        check(helper, car.signal() == CarSignals.HAZARDS, "the key's button");
        tick(car, 210);
        car.electrics().fob(false);
        check(helper, car.signal() == CarSignals.OFF, "locked");

        // Poppers only open them.
        car.setBuild(car.build().with(PartSlot.DOOR_OPENERS, Fitted.tight(CustomParts.get("opener_poppers"))));
        car.electrics().setThrown(0b001);
        tick(car, 1);
        check(helper, car.openings().isOpen(Opens.DOOR_FL), "pop");
        car.electrics().setThrown(0b000);
        tick(car, 1);
        check(helper, car.openings().isOpen(Opens.DOOR_FL), "and they're nobody's to shut but yours");
        car.discard();
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void wiringIsKept(GameTestHelper helper) {
        Examples.Wild spy = Examples.wired("spy_car");
        CustomCar car = ready(car(helper, spy.type()), spy.build());
        car.setWiring(spy.wiring().withSpring(2, true).with(9, circuit(Source.DOOR, Circuit.COIN, true, Device.CAR_HORN).withState(Circuit.State.BURNT)));
        car.electrics().setThrown(0b1010);
        CompoundTag saved = car.saveWithoutId(new CompoundTag());
        CustomCar loaded = car(helper, spy.type());
        loaded.load(saved);
        check(helper, loaded.wiring().equals(car.wiring()) && loaded.electrics().thrown() == 0b1010, "saved and loaded: " + loaded.wiring());
        tick(loaded, 1);
        check(helper, loaded.isPowered(Device.LIGHTS) && !loaded.openings().anyDoor(), "with the lights on, and no doors flying open by themselves");
        ItemStack stack = car.toItem();
        CustomCar again = car(helper, spy.type());
        again.setUpFrom(stack);
        check(helper, again.wiring().equals(car.wiring()), "picked up and put down");
        check(helper, stack.get(ModDataComponents.WIRING.get()).equals(car.wiring()), "it's in the item");
        var json = Wiring.CODEC.encodeStart(JsonOps.INSTANCE, car.wiring()).getOrThrow();
        check(helper, Wiring.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow().equals(car.wiring()), "there and back in a file");
        var buffer = Unpooled.buffer();
        Wiring.STREAM_CODEC.encode(buffer, car.wiring());
        check(helper, Wiring.STREAM_CODEC.decode(buffer).equals(car.wiring()) && !buffer.isReadable(), "and down the line, in " + buffer.writerIndex() + " bytes");
        List.of(car, loaded, again).forEach(net.minecraft.world.entity.Entity::discard);
        helper.succeed();
    }

    /** The finished examples run, what's in them is all wired, and nothing in them blows. */
    @GameTest(template = EMPTY)
    public static void wiredExamplesWork(GameTestHelper helper) {
        for (Examples.Wild example : Examples.wired()) {
            BuildStats stats = new BuildStats(FrameKind.of(example.type()), example.build());
            check(helper, stats.canRun() && stats.problems.isEmpty(), example.id() + " " + stats.problems);
            CustomCar car = ready(car(helper, example.type()), example.build());
            for (Wiring wiring : List.of(example.wiring(), WiringWork.suggest(car))) {
                car.setWiring(wiring);
                int works = 0;
                check(helper, wiring.circuits().size() <= Wiring.box(car), example.id() + " has room for it all");
                for (Circuit circuit : wiring.circuits()) {
                    int amps = Device.amps(car, circuit.devices());
                    String line = example.id() + ": " + circuit + " draws " + amps;
                    check(helper, circuit.isLive() && Wiring.has(car, circuit.source()) && (circuit.devices() & ~Device.on(car)) == 0, line);
                    check(helper, amps <= circuit.fuse() && circuit.fuse() <= circuit.rating(), line);
                    works |= circuit.devices();
                }
                for (PartSlot slot : example.build().slots()) {
                    if (slot.kind.group == PartKind.Group.WIRING && slot != PartSlot.FUSE_BOX && slot != PartSlot.SWITCH_PANEL
                            && example.build().part(slot).stat("socket") <= 0.0F) { // (a screen on a clip plugs into the lighter)
                        int by = works;
                        check(helper, java.util.Arrays.stream(Device.ALL).anyMatch(device -> device.slot == slot && (by & device.bit()) != 0), example.id() + "'s " + slot + " is wired up");
                    }
                }
            }
            car.discard();
        }
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void smokeHidesTheCar(GameTestHelper helper) {
        ServerPlayer player = join(helper);
        run(helper, () -> leave(helper, player), () -> {
            CustomCar car = wired(helper, CarType.MIDSIZE_FRAME, "fuse_relay", "switches_toggle", "smoke_screen");
            car.setOwner(player);
            player.setGameMode(GameType.SURVIVAL);
            player.startRiding(car, true);
            wire(car, circuit(Source.SWITCH_1, 30, true, Device.SMOKE));
            Zombie behind = EntityType.ZOMBIE.create(helper.getLevel());
            Zombie ahead = EntityType.ZOMBIE.create(helper.getLevel());
            Vec3 way = car.forward().scale(7.0);
            behind.moveTo(car.position().subtract(way));
            ahead.moveTo(car.position().add(way));
            for (Zombie zombie : List.of(behind, ahead)) {
                zombie.setNoAi(true);
                helper.getLevel().addFreshEntity(zombie);
                zombie.setTarget(player);
            }
            tick(car, 20);
            check(helper, behind.getTarget() == player, "there it is");
            act(player, car, WiringPayload.PRESS, 0, 0);
            tick(car, 20);
            check(helper, behind.getTarget() == null && ahead.getTarget() == player && earned(player, "vanishing_act"), "and there it was");
            behind.discard();
            ahead.discard();
            car.discard();
        });
        leave(helper, player);
        helper.succeed();
    }
}
