package com.reiko.cars.service;

import com.reiko.cars.cooling.CoolingSystem;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.registry.ModItems;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

/**
 * Something small that goes wrong with a custom car all of a sudden, rather than wearing out: what it does to the car is for
 * {@link Symptoms} to say, and each is put right with a new one of whatever it is.
 */
public enum Fault {
    /** A split vacuum hose lets air in where there shouldn't be any; and a clogged fuel filter lets too little fuel by. Either way it runs lean. */
    HOSE(PartSlot.ENGINE),
    FUEL_FILTER(PartSlot.FUEL_PUMP),
    /** An oxygen sensor that's always asking for more fuel: it runs rich. */
    SENSOR(PartSlot.ENGINE),
    /** A thermostat stuck shut, and a radiator fan that never comes on: it runs hot, all the time or only when it's going slowly. */
    THERMOSTAT(PartSlot.ENGINE),
    FAN_RELAY(PartSlot.RADIATOR),
    /** The alternator doesn't charge; or it does, but the battery's terminals are too corroded for much of it to get in. */
    REGULATOR(PartSlot.ALTERNATOR),
    TERMINALS(PartSlot.BATTERY);

    public static final Fault[] ALL = values();

    /** The part it's on, and that takes it along when it comes off the car. */
    public final PartSlot on;

    Fault(PartSlot on) {
        this.on = on;
    }

    public int bit() {
        return 1 << ordinal();
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("service.reikocars.part." + id());
    }

    /** Whether it could go wrong on {@code car}. */
    public boolean canBe(CustomCar car) {
        if (car.isElectric() || !car.build().has(on) || !car.build().has(PartSlot.ENGINE)) {
            return false;
        }
        // (With what's been built by hand: there's no relay for a fan that a belt turns, and nothing to stick in a plate with a hole in it.)
        return switch (this) {
            case FAN_RELAY -> CoolingSystem.core(car.build()) == null || CoolingSystem.on(car.build(), PartSlot.FAN) instanceof Fitted fan && CoolingSystem.spun(fan.part()) == CoolingSystem.MOTOR;
            case THERMOSTAT -> !(CoolingSystem.on(car.build(), PartSlot.THERMOSTAT) instanceof Fitted own && own.part().is("thermostat_plate"));
            default -> true;
        };
    }

    /** What puts it right; null for terminals, which only want cleaning with a wire brush. */
    @Nullable
    public Item item() {
        return switch (this) {
            case HOSE -> ModItems.VACUUM_HOSE.get();
            case FUEL_FILTER -> ModItems.FUEL_FILTER.get();
            case SENSOR -> ModItems.OXYGEN_SENSOR.get();
            case THERMOSTAT -> ModItems.THERMOSTAT.get();
            case FAN_RELAY, REGULATOR -> ModItems.RELAY.get();
            case TERMINALS -> null;
        };
    }
}
