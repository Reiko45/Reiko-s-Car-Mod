package com.reiko.cars.security;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.logbook.CarLog;
import com.reiko.cars.logbook.Logbook;
import com.reiko.cars.network.LockPickPayload;
import com.reiko.cars.network.Tell;
import com.reiko.cars.registry.ModItems;
import com.reiko.cars.registry.ModSounds;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Picking a car's lock. There's a row of pins in it, and one at a time is stiff: that's the one to push, until it clicks, and no further.
 * Too far and it slips, with the last one that was set. In better locks, some click early and are lying. The client draws it all and feels
 * for the clicks; each push is judged here.
 */
public final class LockPicking {
    /** What came of a push. */
    public static final int STARTED = 0;
    public static final int SET = 1;
    public static final int NOTHING = 2;
    public static final int SLIPPED = 3;
    public static final int OPEN = 4;
    public static final int OVER = 5;

    /** Pins in an ordinary lock, and how far off a push can be: heights go from 0 to 1. */
    public static final int PINS = 5;
    public static final float ROOM = 0.06F;
    private static final double REACH = 6.0;
    /** The fewest ticks between one push and the next. */
    private static final int HASTE = 3;

    /** Somebody at a lock. */
    public static final class Attempt {
        final int car;
        final int[] order;
        final float[] heights;
        /** Where each one clicks early, or 0 if it's honest. */
        final float[] lies;
        int set;
        int slips;
        private long last;

        Attempt(int car, int pins, int liars, RandomSource random) {
            this.car = car;
            order = new int[pins];
            heights = new float[pins];
            lies = new float[pins];
            for (int i = 0; i < pins; i++) {
                int to = random.nextInt(i + 1);
                order[i] = order[to];
                order[to] = i;
                heights[i] = 0.42F + random.nextFloat() * 0.48F;
            }
            for (int i = 0; i < liars; i++) {
                int pin = order[pins - 1 - i * 2];
                lies[pin] = heights[pin] - 0.16F - random.nextFloat() * 0.1F;
            }
        }

        public int pins() {
            return order.length;
        }

        /** Which one's stiff now, or -1 with all of them set. */
        public int stiff() {
            return set < order.length ? order[set] : -1;
        }

        public float height(int pin) {
            return heights[pin];
        }

        public int set() {
            return set;
        }

        /** What pushing {@code pin} up to {@code height} does. */
        public int push(int pin, float height) {
            if (pin != stiff() || height < heights[pin] - ROOM) {
                return NOTHING;
            }
            if (height > heights[pin] + ROOM) {
                set = Math.max(0, set - 1);
                slips++;
                return SLIPPED;
            }
            set++;
            return set == order.length ? OPEN : SET;
        }
    }

    private static final Map<UUID, Attempt> AT_IT = new HashMap<>();

    private LockPicking() {
    }

    /** Right-clicking a car with a set of picks. */
    public static InteractionResult useOn(CarEntity car, Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer at)) {
            return InteractionResult.SUCCESS;
        }
        if (!car.isLocked()) {
            at.displayClientMessage(Component.translatable("security.reikocars.not_locked"), true);
            return InteractionResult.CONSUME;
        }
        Component no = Theft.refusal(at, car);
        if (no != null) {
            at.displayClientMessage(no, true);
            return InteractionResult.CONSUME;
        }
        begin(at, car);
        return InteractionResult.CONSUME;
    }

    /** A new attempt at {@code car}'s lock. */
    public static Attempt begin(ServerPlayer player, CarEntity car) {
        CustomPart locks = car instanceof CustomCar custom ? custom.build().part(PartSlot.DOOR_LOCKS) : null;
        int pins = locks == null ? PINS : (int) locks.stat("pins");
        Attempt attempt = new Attempt(car.getId(), pins, Math.max(0, pins - PINS), car.getRandom());
        AT_IT.put(player.getUUID(), attempt);
        tell(player, attempt, STARTED);
        return attempt;
    }

    @Nullable
    public static Attempt attempt(ServerPlayer player) {
        return AT_IT.get(player.getUUID());
    }

    /** From the player: {@code pin} pushed up to {@code height}. */
    public static void push(ServerPlayer player, int pin, float height) {
        Attempt attempt = AT_IT.get(player.getUUID());
        if (attempt == null || pin < 0 || pin >= attempt.pins()) {
            return;
        }
        CarEntity car = player.level().getEntity(attempt.car) instanceof CarEntity at ? at : null;
        ItemStack picks = picks(player);
        long now = player.level().getGameTime();
        if (car == null || picks.isEmpty() || !car.isLocked() || player.distanceToSqr(car) > Mth.square(REACH + car.length() / 2.0) || Theft.refusal(player, car) != null) {
            leave(player);
            tell(player, attempt, OVER);
            return;
        }
        if (now - attempt.last < HASTE && attempt.last != 0L) {
            return;
        }
        attempt.last = now;
        int result = attempt.push(pin, height);
        switch (result) {
            case SET -> {
                sound(car, ModSounds.PIN_SET.get(), 0.4F, 0.9F + 0.05F * attempt.set);
                wear(player, picks, 1);
            }
            case SLIPPED -> {
                sound(car, ModSounds.PIN_SLIP.get(), 0.7F, 1.0F);
                wear(player, picks, 3);
                Theft.risk(player, car, 0.12F, Incident.Kind.SLIPPED);
            }
            case OPEN -> {
                AT_IT.remove(player.getUUID());
                open(player, car);
            }
            default -> {
            }
        }
        tell(player, attempt, result == SLIPPED && picks(player).isEmpty() ? OVER : result);
    }

    private static void open(ServerPlayer player, CarEntity car) {
        car.setLocked(false);
        sound(car, ModSounds.LOCK.get(), 0.7F, 1.3F);
        CarAdvancements.award(player, "lock_picked");
        player.displayClientMessage(Component.translatable("security.reikocars.picked"), true);
        if (!Theft.isThief(player, car)) {
            return;
        }
        car.log().write(Logbook.Kind.BROKEN_INTO, Component.empty(), CarLog.name(player), -1.0);
        Theft.note(car, player, Incident.Kind.PICKED);
        if (car instanceof CustomCar custom && custom.security().kind(PartSlot.ALARM) > 0) {
            CarSignals.brokenInto(car, player); // (the doors are open, and nobody's told it that's all right)
        }
    }

    public static void leave(ServerPlayer player) {
        AT_IT.remove(player.getUUID());
    }

    private static void wear(ServerPlayer player, ItemStack picks, int by) {
        picks.hurtAndBreak(by, player, player.getOffhandItem() == picks ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND);
    }

    private static ItemStack picks(ServerPlayer player) {
        return player.getMainHandItem().is(ModItems.LOCK_PICKS.get()) ? player.getMainHandItem()
                : player.getOffhandItem().is(ModItems.LOCK_PICKS.get()) ? player.getOffhandItem() : ItemStack.EMPTY;
    }

    private static void sound(CarEntity car, SoundEvent sound, float volume, float pitch) {
        car.level().playSound(null, car.getX(), car.getY() + 0.8, car.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
    }

    private static void tell(ServerPlayer player, Attempt attempt, int result) {
        Tell.player(player, new LockPickPayload(attempt.car, result, attempt.set, attempt.order, attempt.heights, attempt.lies));
    }
}
