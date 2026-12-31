package com.reiko.cars.wiring;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.network.WiringPayload;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Wiring a car up, on the server: what a player does on the wiring screen, what it takes out of their pockets, and what goes back in. */
public final class WiringWork {
    private WiringWork() {
    }

    /** Wire, heavy wire, fuses and copper coins: how many more of each something takes than it gives back. */
    public record Cost(int wire, int heavy, int fuses, int coins) {
        public static final Cost NONE = new Cost(0, 0, 0, 0);

        /** What going from {@code before} to {@code after} takes. A burnt wire and a blown fuse are no use to anybody. */
        public static Cost between(Wiring before, Wiring after, boolean breakers) {
            Cost was = in(before, breakers, true);
            Cost is = in(after, breakers, false);
            return new Cost(is.wire - was.wire, is.heavy - was.heavy, is.fuses - was.fuses, is.coins - was.coins);
        }

        private static Cost in(Wiring wiring, boolean breakers, boolean good) {
            int wire = 0;
            int heavy = 0;
            int fuses = 0;
            int coins = 0;
            for (Circuit circuit : wiring.circuits()) {
                if (!good || circuit.state() != Circuit.State.BURNT) {
                    wire += circuit.heavy() ? 0 : circuit.wires();
                    heavy += circuit.heavy() ? circuit.wires() : 0;
                }
                if (!breakers && circuit.fuse() > 0 && (!good || circuit.state() == Circuit.State.OK)) {
                    fuses += circuit.fuse() == Circuit.COIN ? 0 : 1;
                    coins += circuit.fuse() == Circuit.COIN ? 1 : 0;
                }
            }
            return new Cost(wire, heavy, fuses, coins);
        }

        /** What {@code player} hasn't enough of for it, in words, or null if they have. */
        @Nullable
        public Component lacks(Player player) {
            if (player.hasInfiniteMaterials()) {
                return null;
            }
            Item[] items = {ModItems.WIRE.get(), ModItems.HEAVY_WIRE.get(), ModItems.FUSE.get(), Items.COPPER_INGOT};
            int[] takes = {wire, heavy, fuses, coins};
            net.minecraft.network.chat.MutableComponent out = null;
            for (int i = 0; i < items.length; i++) {
                int short_ = takes[i] - player.getInventory().countItem(items[i]);
                if (takes[i] > 0 && short_ > 0) {
                    Component line = Component.translatable("custom.reikocars.wiring.count", short_, items[i].getDescription());
                    out = out == null ? Component.empty().append(line) : out.append(", ").append(line);
                }
            }
            return out == null ? null : Component.translatable("custom.reikocars.wiring.lacks", out);
        }

        void settle(ServerPlayer player) {
            if (player.hasInfiniteMaterials()) {
                return;
            }
            settle(player, ModItems.WIRE.get(), wire);
            settle(player, ModItems.HEAVY_WIRE.get(), heavy);
            settle(player, ModItems.FUSE.get(), fuses);
            settle(player, Items.COPPER_INGOT, coins);
        }

        private static void settle(ServerPlayer player, Item item, int takes) {
            if (takes > 0) {
                player.getInventory().clearOrCountMatchingItems(stack -> stack.is(item), takes, player.inventoryMenu.getCraftSlots());
            } else if (takes < 0) {
                player.getInventory().placeItemBackInInventory(new ItemStack(item, -takes));
            }
        }
    }

    // ---- what they may do ----

    /** Whether {@code player} can reach {@code car}'s switches: from the front seats, or standing by it if it's theirs to use. */
    public static boolean canSwitch(Player player, CustomCar car) {
        if (player.getVehicle() == car) {
            int seat = car.seatOf(player);
            return seat == 0 || seat == 1;
        }
        return !player.isPassenger() && car.isInReach(player) && car.canBeUsedBy(player);
    }

    /** Why {@code player} can't work on {@code car}'s wiring, or null if they can. */
    @Nullable
    public static Component mayNot(Player player, CustomCar car) {
        if (!car.canManage(player)) {
            return Component.translatable("car.reikocars.not_yours", car.ownerName());
        }
        return car.isMoving() ? Component.translatable("custom.reikocars.moving") : null;
    }

    /** Whether they have what it takes to cut and join wires. (Fuses only take fingers.) */
    public static boolean hasStrippers(Player player) {
        return player.hasInfiniteMaterials() || player.getInventory().contains(stack -> stack.is(ModItems.WIRE_STRIPPERS.get()));
    }

    /** Why {@code player} can't do what {@code payload} says to {@code car}'s wiring, or null if they can: it isn't theirs, or they've run out of wire. */
    @Nullable
    public static Component refusal(Player player, CustomCar car, WiringPayload payload) {
        Component no = mayNot(player, car);
        if (no != null) {
            return no;
        }
        boolean tools = switch (payload.action()) {
            case WiringPayload.SOURCE, WiringPayload.DEVICE, WiringPayload.HEAVY, WiringPayload.CLEAR, WiringPayload.AUTO -> true;
            default -> false;
        };
        if (tools && !hasStrippers(player)) {
            return Component.translatable("custom.reikocars.wiring.needs_strippers");
        }
        Wiring after = change(car, car.wiring(), payload);
        return after == null ? null : Cost.between(car.wiring(), after, Wiring.hasBreakers(car)).lacks(player);
    }

    /** Does what a player's client says they did. */
    public static void act(ServerPlayer player, CustomCar car, WiringPayload payload) {
        switch (payload.action()) {
            case WiringPayload.PRESS -> {
                if (canSwitch(player, car)) {
                    car.electrics().press(player, payload.index());
                    if (car.wiring().first(car, Source.ALL[Math.clamp(payload.index(), 0, Source.SWITCHES - 1)]) != null) {
                        CarAdvancements.award(player, "flip_switch");
                    }
                }
                return;
            }
            case WiringPayload.RELEASE -> {
                car.electrics().release(payload.index());
                return;
            }
            case WiringPayload.PEDALS -> {
                if (car.getControllingPassenger() == player) {
                    car.electrics().pedals(payload.index());
                }
                return;
            }
            default -> {
            }
        }
        if (player.getVehicle() != car && !car.isInReach(player)) {
            return;
        }
        Wiring before = car.wiring();
        Wiring after = change(car, before, payload);
        Component no = refusal(player, car, payload);
        if (no != null) {
            player.displayClientMessage(no, true);
            return;
        }
        if (after == null || after.equals(before)) {
            return;
        }
        Cost cost = Cost.between(before, after, Wiring.hasBreakers(car));
        cost.settle(player);
        car.setWiring(after);
        SoundEvent sound = switch (payload.action()) {
            case WiringPayload.FUSE, WiringPayload.RESET -> ModSounds.FUSE_IN.get();
            case WiringPayload.NAME, WiringPayload.COLOR, WiringPayload.FLASH, WiringPayload.SPRING -> ModSounds.SWITCH_CLICK.get();
            default -> cost.wire + cost.heavy >= 0 ? ModSounds.WIRE_JOIN.get() : SoundEvents.SHEEP_SHEAR;
        };
        Vec3 at = car.partPosition(car.build().has(PartSlot.FUSE_BOX) ? PartSlot.FUSE_BOX : car.build().has(PartSlot.SWITCH_PANEL) ? PartSlot.SWITCH_PANEL : PartSlot.DASHBOARD);
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, 0.5F, 1.0F);
        praise(player, car, after);
    }

    private static void praise(ServerPlayer player, CustomCar car, Wiring wiring) {
        int live = 0;
        for (int i = 0; i < Wiring.box(car); i++) {
            Circuit circuit = wiring.circuit(i);
            if (circuit.isLive() && Wiring.has(car, circuit.source())) {
                live++;
                CarAdvancements.award(player, "wired_up");
                if (circuit.works(Device.CAMERA) && circuit.source() == Source.REVERSE && car.build().has(PartSlot.BACKUP_CAMERA)) {
                    CarAdvancements.award(player, "backup_camera");
                }
            }
        }
        if (live >= 10) {
            CarAdvancements.award(player, "ten_circuits");
        }
    }

    /** {@code wiring} with that done to it, or null if it makes no sense. */
    @Nullable
    public static Wiring change(CustomCar car, Wiring wiring, WiringPayload what) {
        int index = what.index();
        if (what.action() == WiringPayload.AUTO) {
            return suggest(car);
        }
        if (what.action() == WiringPayload.NAME || what.action() == WiringPayload.SPRING) {
            if (index < 0 || index >= Source.SWITCHES) {
                return null;
            }
            return what.action() == WiringPayload.SPRING ? wiring.withSpring(index, !wiring.springs(index)) : wiring.withName(index, StringUtil.filterText(what.text()).strip());
        }
        if (index < 0 || index >= Wiring.box(car)) {
            return null;
        }
        Circuit circuit = wiring.circuit(index);
        boolean burnt = circuit.state() == Circuit.State.BURNT;
        Circuit after = switch (what.action()) {
            case WiringPayload.SOURCE -> {
                Source source = what.value() < 0 || what.value() >= Source.ALL.length ? null : Source.ALL[what.value()];
                yield burnt || source == null || !Wiring.has(car, source) ? null : circuit.withSource(circuit.source() == source ? null : source);
            }
            case WiringPayload.DEVICE -> {
                Device device = what.value() < 0 || what.value() >= Device.ALL.length ? null : Device.ALL[what.value()];
                yield burnt || device == null || !circuit.works(device) && !device.isOn(car) ? null : circuit.withDevices(circuit.devices() ^ device.bit());
            }
            case WiringPayload.HEAVY -> burnt ? null : circuit.withHeavy(!circuit.heavy());
            case WiringPayload.COLOR -> circuit.withColor(what.value());
            case WiringPayload.FLASH -> circuit.withFlash(!circuit.flash());
            case WiringPayload.CLEAR -> Circuit.EMPTY.withColor(circuit.color());
            case WiringPayload.FUSE -> burnt ? null : fused(car, circuit, what.value());
            case WiringPayload.RESET -> circuit.state() == Circuit.State.BLOWN && Wiring.hasBreakers(car) ? circuit.withState(Circuit.State.OK) : null;
            default -> null;
        };
        return after == null ? null : wiring.with(index, after);
    }

    @Nullable
    private static Circuit fused(CustomCar car, Circuit circuit, int amps) {
        boolean coin = amps == Circuit.COIN && !Wiring.hasBreakers(car);
        if (amps != 0 && !coin && java.util.Arrays.stream(Circuit.FUSES).noneMatch(fuse -> fuse == amps)) {
            return null;
        }
        return circuit.withFuse(amps).withState(Circuit.State.OK);
    }

    // ---- wiring it for them ----

    private static final int[] COLORS = {14, 11, 4, 13, 1, 10, 3, 5, 6, 9, 0, 12}; // (red, blue, yellow, green and so on, as dyes go)

    /** Everything on {@code car} wired up sensibly, as far as its fuse box and its switches go; what's written by them is kept. */
    public static Wiring suggest(CustomCar car) {
        Plan plan = new Plan(car);
        CustomPart horn = car.build().part(PartSlot.HORN);
        boolean beeper = horn != null && horn.is("horn_beeper");
        plan.add(Source.REVERSE, beeper ? new Device[] {Device.CAMERA, Device.HORN} : new Device[] {Device.CAMERA});
        if (!beeper) {
            plan.add(Source.HORN_BUTTON, Device.HORN);
        }
        plan.add(Source.IGNITION, Device.SCREEN, Device.DASHCAM);
        plan.onSwitch(false, Device.LIGHTS);
        plan.onSwitch(false, Device.SMOKE);
        boolean pops = car.build().has(PartSlot.DOOR_OPENERS) && car.build().part(PartSlot.DOOR_OPENERS).stat("shuts") <= 0.0F;
        if (plan.room() >= 6) {
            plan.onSwitch(pops, Device.DOORS_LEFT);
            plan.onSwitch(pops, Device.DOORS_RIGHT);
        } else {
            plan.onSwitch(pops, Device.DOORS_LEFT, Device.DOORS_RIGHT);
        }
        plan.onSwitch(true, Device.HOP_FRONT);
        plan.onSwitch(true, Device.HOP_BACK);
        for (Device device : new Device[] {Device.LIGHT_BAR, Device.SIREN, Device.TOP, Device.POP_UPS, Device.TRUNK, Device.PLOW, Device.WING, Device.VALVE, Device.UNDERGLOW}) {
            plan.onSwitch(false, device);
        }
        return plan.wiring;
    }

    private static final class Plan {
        private final CustomCar car;
        private Wiring wiring;
        private int circuits;
        private int switches;

        Plan(CustomCar car) {
            this.car = car;
            this.wiring = new Wiring(java.util.List.of(), 0, car.wiring().names());
        }

        /** How many more switches could do something. */
        int room() {
            return Math.min(Wiring.box(car) - circuits, Wiring.switches(car) - switches);
        }

        void onSwitch(boolean spring, Device... devices) {
            if (switches < Wiring.switches(car) && add(Source.ALL[switches], devices)) {
                wiring = wiring.withSpring(switches++, spring);
            }
        }

        boolean add(Source source, Device... devices) {
            int on = 0;
            for (Device device : devices) {
                on |= device.isOn(car) ? device.bit() : 0;
            }
            if (on == 0 || circuits >= Wiring.box(car)) {
                return false;
            }
            int amps = Device.amps(car, on);
            wiring = wiring.with(circuits, new Circuit(source, on, COLORS[circuits], amps > Circuit.THIN, Circuit.fuseFor(amps), Circuit.State.OK, false));
            circuits++;
            return true;
        }
    }
}
