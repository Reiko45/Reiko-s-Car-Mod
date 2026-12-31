package com.reiko.cars.security;

import com.reiko.cars.assist.CarAssists;
import com.reiko.cars.assist.Errand;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.key.CarKey;
import com.reiko.cars.key.CarKeys;
import com.reiko.cars.network.FobPayload;
import com.reiko.cars.network.SecurityPayload;
import com.reiko.cars.network.Tell;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.registry.ModSounds;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The buttons on a car's key, besides the one that locks it. Sneak and right-click with it for them: how the car is, and starting it, finding
 * it, setting its alarm off, and whatever else the parts in it can do from afar. Every car's key has them; the server does what they say.
 */
public final class Fob {
    /** How far off a car can still be heard, in blocks, so there's any point in it honking. */
    private static final double FINDS = 64.0;

    private Fob() {
    }

    /** Sneaking and right-clicking with a key: its screen, or if it's for something that has nothing more to it, its one button. */
    public static void open(ServerPlayer player, InteractionHand hand) {
        ItemStack key = player.getItemInHand(hand);
        long code = CarKeys.codeOf(key);
        CarEntity car = find(player, code);
        if (car == null && !hasCar(key)) {
            CarKeys.fob(player, key);
            return;
        }
        tell(player, hand, key, car, true);
    }

    /** (A trailer's has only the one button.) */
    private static boolean hasCar(ItemStack key) {
        CarKey data = key.get(ModDataComponents.CAR_KEY.get());
        return data != null && !data.vehicle().contains("trailer");
    }

    /** The car that lock's on: the nearest one here, or one anywhere that's loaded. */
    @Nullable
    public static CarEntity find(ServerPlayer player, long code) {
        if (code == 0L) {
            return null;
        }
        CarEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (CarEntity car : player.level().getEntitiesOfClass(CarEntity.class, player.getBoundingBox().inflate(160.0), car -> CarKeys.isFor(car, code))) {
            if (car.distanceToSqr(player) < best) {
                best = car.distanceToSqr(player);
                nearest = car;
            }
        }
        if (nearest != null || player.server == null) {
            return nearest;
        }
        for (ServerLevel level : player.server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof CarEntity car && CarKeys.isFor(car, code)) {
                    return car;
                }
            }
        }
        return null;
    }

    /** From the player: one of its buttons. */
    public static void press(ServerPlayer player, SecurityPayload payload) {
        InteractionHand hand = payload.index() == 1 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack key = player.getItemInHand(hand);
        long code = CarKeys.codeOf(key);
        if (code == 0L) {
            return;
        }
        CarEntity car = find(player, code);
        if (car != null && payload.action() != SecurityPayload.ASK) {
            Component no = refuses(player, key, car, payload.action());
            no = no != null ? no : act(player, car, CarKeys.reach(key, car), payload.action(), Math.round(payload.value()));
            if (no != null) {
                player.displayClientMessage(no, true);
            }
        }
        tell(player, hand, key, car, false);
    }

    /** Why {@code key} won't do that, whoever's got it: there's no button on it for that, or it's only a valet key. Null if it will. */
    @Nullable
    public static Component refuses(ServerPlayer player, ItemStack key, CarEntity car, int action) {
        com.reiko.cars.key.KeyWork work = com.reiko.cars.key.KeyWork.of(key);
        com.reiko.cars.key.FobButton button = com.reiko.cars.key.FobButton.of(action);
        if (button != null && button.isSpecial() && (work == null || !work.design().does(button)) || button != null && work != null && button != com.reiko.cars.key.FobButton.LOCK && !work.design().does(button)) {
            return Component.translatable("key.reikocars.no_button");
        }
        com.reiko.cars.key.Valet valet = car.valets().get(CarKeys.codeOf(key));
        if (valet == null) {
            return null;
        }
        if (valet.isOver(car.level().getGameTime())) {
            return Component.translatable("key.reikocars.valet.over", valet.title());
        }
        return !valet.limits().lets(player) ? Component.translatable("key.reikocars.valet.only", valet.limits().only())
                : button == null || !button.isForValets() || button == com.reiko.cars.key.FobButton.TRUNK && !valet.limits().trunk() ? Component.translatable("key.reikocars.valet.wont") : null;
    }

    /** Does what a button does; says why not if it doesn't. */
    @Nullable
    public static Component act(ServerPlayer player, CarEntity car, int action, int value) {
        return act(player, car, car.fobRange(), action, value);
    }

    /** The same, for a key that works from {@code reach} blocks off. */
    @Nullable
    public static Component act(ServerPlayer player, CarEntity car, double reach, int action, int value) {
        CarSecurity security = car instanceof CustomCar custom ? custom.security() : null;
        double away = car.level() == player.level() ? Math.sqrt(car.distanceToSqr(player)) : Double.MAX_VALUE;
        boolean inReach = away <= reach;
        if (action == SecurityPayload.CUT) {
            if (security != null && security.kind(PartSlot.IMMOBILIZER) == CarSecurity.TRACKER) {
                security.cut(player, value != 0);
            }
            return null;
        }
        if (action == SecurityPayload.FORGET || action == SecurityPayload.HIDE) {
            if (security != null && inReach && car.canManage(player)) {
                if (action == SecurityPayload.FORGET) {
                    security.forget();
                } else if (security.kind(PartSlot.IMMOBILIZER) == CarSecurity.KILL_SWITCH) {
                    security.hide(value);
                }
            }
            return null;
        }
        if (action == SecurityPayload.START) {
            if (security == null || away > starts(car)) {
                return Component.translatable("security.reikocars.too_far_to_start");
            }
            return security.startStop(player);
        }
        if (action == SecurityPayload.FIND) {
            if (away > Math.max(FINDS, car.fobRange())) {
                return Component.translatable("security.reikocars.cant_hear");
            }
            car.flashLights();
            car.honk();
            return null;
        }
        Errand.Kind errand = switch (action) {
            case SecurityPayload.COME -> Errand.Kind.COME;
            case SecurityPayload.AHEAD -> Errand.Kind.AHEAD;
            case SecurityPayload.BACK -> Errand.Kind.BACK;
            case SecurityPayload.GO_PARK -> Errand.Kind.PARK;
            default -> null;
        };
        if (errand != null) {
            return car instanceof CustomCar custom ? custom.assists().errand().send(player, errand) : null;
        }
        if (!inReach) {
            return Component.translatable("key.reikocars.out_of_range", car.kindName(), (int) reach);
        }
        if (action == SecurityPayload.LOCK) {
            car.toggleLock(player);
        } else if (action == SecurityPayload.PANIC) {
            if (car.alarmOn()) {
                CarSignals.silenceAlarm(car);
                car.playSound(ModSounds.LOCK.get(), 0.7F, 1.0F);
            } else {
                CarSignals.panic(car);
            }
        } else if (action == SecurityPayload.LIGHTS) {
            car.lightUp();
        } else if (action == SecurityPayload.DOOR || action == SecurityPayload.TOP) {
            return car instanceof CustomCar custom && custom.openings().byKey(player, action == SecurityPayload.TOP) ? null
                    : Component.translatable(action == SecurityPayload.TOP ? "key.reikocars.no_top" : "key.reikocars.no_door");
        } else if (action == SecurityPayload.TRUNK) {
            return car.openTrunk(player, away);
        }
        return null;
    }

    /** From how far off it can be started, in blocks; 0 if it can't be. */
    private static int starts(CarEntity car) {
        CustomPart starter = car instanceof CustomCar custom ? custom.build().part(PartSlot.REMOTE_START) : null;
        return starter == null ? 0 : (int) starter.stat("starts");
    }

    /** From how far off it can be sent for, whatever it is it'd do then; 0 if it can't be. */
    private static int calls(CarEntity car) {
        int far = 0;
        for (Errand.Kind kind : Errand.Kind.values()) {
            far = Math.max(far, Errand.reach(car, kind));
        }
        return far;
    }

    private static void tell(ServerPlayer player, InteractionHand hand, ItemStack key, @Nullable CarEntity car, boolean opens) {
        Tell.player(player, state(player, hand, key, car, opens));
    }

    /** What the key's screen has to say. */
    public static FobPayload state(ServerPlayer player, InteractionHand hand, ItemStack key, @Nullable CarEntity car, boolean opens) {
        int in = hand == InteractionHand.OFF_HAND ? 1 : 0;
        CarKey data = key.get(ModDataComponents.CAR_KEY.get());
        Component name = car != null ? car.getDisplayName() : data == null ? Component.empty() : Component.translatable(data.vehicle());
        int color = data == null ? 0xFFFFFF : data.color();
        double away = car == null || car.level() != player.level() ? Double.MAX_VALUE : Math.sqrt(car.distanceToSqr(player));
        CarSecurity security = car instanceof CustomCar custom ? custom.security() : null;
        boolean tracker = security != null && security.kind(PartSlot.IMMOBILIZER) == CarSecurity.TRACKER;
        boolean inReach = car != null && away <= CarKeys.reach(key, car);
        if (car == null || !inReach && !tracker && away > Math.max(Math.max(FINDS, calls(car)), starts(car))) {
            return new FobPayload(in, opens, name, "", color, 0, BlockPos.ZERO, "", 0, (int) CarKeys.reach(key, player), 0, 0, 0, -1, List.of(), java.util.Optional.empty());
        }
        int flags = FobPayload.FOUND;
        int starts = starts(car);
        if (inReach) {
            flags |= FobPayload.IN_REACH;
        }
        if (starts > 0) {
            flags |= FobPayload.STARTER | (away <= starts ? FobPayload.CAN_START : 0);
        }
        if (car.isLocked()) {
            flags |= FobPayload.LOCKED;
        }
        if (car.alarmOn()) {
            flags |= FobPayload.ALARM;
        }
        if (car.isEngineRunning()) {
            flags |= FobPayload.RUNNING;
        }
        if (car.isRunningAlone()) {
            flags |= FobPayload.ALONE;
        }
        if (tracker) {
            flags |= FobPayload.TRACKER;
        }
        if (security != null && security.isCut()) {
            flags |= FobPayload.CUT;
        }
        if (car.getControllingPassenger() != null) {
            flags |= FobPayload.DRIVEN;
        }
        if (car.isStolen()) {
            flags |= FobPayload.STOLEN;
        }
        if (Errand.reach(car, Errand.Kind.AHEAD) > 0) {
            flags |= FobPayload.ROLLS;
        }
        if (Errand.reach(car, Errand.Kind.COME) > 0) {
            flags |= FobPayload.COMES;
        }
        if (Errand.reach(car, Errand.Kind.PARK) > 0) {
            flags |= FobPayload.PARKS;
        }
        if (away <= calls(car)) {
            flags |= FobPayload.CAN_SEND;
        }
        if (car instanceof CustomCar custom && custom.assists().errand().isOn()) {
            flags |= FobPayload.SENT | ((custom.assistFlags() & CarAssists.WAITING) != 0 ? FobPayload.WAITS : 0);
        }
        com.reiko.cars.key.Valet valet = car.valets().get(CarKeys.codeOf(key));
        if (car.owner() != null && car.canManage(player)) {
            flags |= FobPayload.MANAGES;
        }
        if (car instanceof CustomCar custom) {
            flags |= (custom.openings().has(com.reiko.cars.custom.Leaf.Opens.DOOR_FL) ? FobPayload.HAS_DOOR : 0) | (custom.openings().has(com.reiko.cars.custom.Leaf.Opens.TOP) ? FobPayload.HAS_TOP : 0);
        }
        if (car.hasTrunk()) {
            flags |= FobPayload.HAS_TRUNK;
        }
        int hidden = -1;
        List<Incident> seen = List.of();
        if (security != null && inReach && valet == null && car.canManage(player)) {
            if (security.kind(PartSlot.IMMOBILIZER) == CarSecurity.KILL_SWITCH) {
                flags |= FobPayload.SWITCH;
                hidden = security.hidden();
            }
            if (((CustomCar) car).build().has(PartSlot.DASHCAM)) {
                flags |= FobPayload.CAMERA;
                seen = security.incidents();
            }
        }
        int minutes = security == null ? 0 : Mth.ceil(security.remoteTicks() / 1200.0F);
        int fuel = Math.round(100.0F * car.fuelFraction());
        return new FobPayload(in, opens, name, car.plate(), color, flags, car.blockPosition(), car.level().dimension().location().toString(),
                away == Double.MAX_VALUE ? -1 : (int) away, (int) CarKeys.reach(key, car), starts, minutes, Mth.clamp(fuel, 0, 100), hidden, seen, java.util.Optional.ofNullable(valet));
    }
}
