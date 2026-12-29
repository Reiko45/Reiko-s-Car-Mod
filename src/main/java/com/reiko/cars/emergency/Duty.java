package com.reiko.cars.emergency;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.fire.FireTrucks;
import com.reiko.cars.wiring.Device;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What a custom car does as a police car, a fire engine, an ambulance or a tow truck: lights that flash, a siren, a tank of water and a gun
 * to throw it with ({@link WaterGun}), somebody in the back ({@link Patients}) and a radar ({@link Radar}). Any car can have any of it.
 *
 * <p>What everybody can see is in one number the car sends to its clients: {@link #SIREN}, {@link #SPRAYING}, and the siren's tune.
 */
public final class Duty {
    private static final int SIREN = 1;
    private static final int SPRAYING = 2;
    private static final int TUNE = 4;
    private static final int TUNES = 15 * TUNE;
    /** What lamps draw with no light bar to say so. */
    private static final double LAMPS = 0.008;
    /** How long one turn of a hand siren's handle from outside the car is good for, in ticks. */
    private static final int CRANKED = 45;
    /** How long it takes to winch a car up onto a rollback's deck, in ticks. */
    private static final int WINCHES = 50;

    private final CustomCar car;
    public final WaterGun gun;
    public final Patients patients;
    public final Radar radar;
    /** Whether any of what's on it flashes, worked out for one build. */
    private boolean flashers;
    @Nullable
    private Build flashersFor;
    private int crankedUntil;
    /** How much of the way up its deck the car on it is, in ticks. */
    private int winched = WINCHES;

    public Duty(CustomCar car) {
        this.car = car;
        this.gun = new WaterGun(car);
        this.patients = new Patients(car);
        this.radar = new Radar(car);
    }

    private boolean is(int flag) {
        return (car.dutyFlags() & flag) != 0;
    }

    private void set(int flag, boolean on) {
        car.setDutyFlags(on ? car.dutyFlags() | flag : car.dutyFlags() & ~flag);
    }

    // ---- lights ----

    /** Whether it has any lamps that flash. */
    public boolean hasFlashers() {
        Build build = car.build();
        if (flashersFor != build) {
            flashersFor = build;
            flashers = build.slots().stream().anyMatch(slot -> build.part(slot).stat("emergency") > 0.0F);
        }
        return flashers;
    }

    /** Whether they're flashing. */
    public boolean isFlashing() {
        return hasFlashers() && car.isBarLit();
    }

    // ---- its siren ----

    /** What sort of siren it has, if any. */
    @Nullable
    public Siren siren() {
        return Siren.of(car.build().part(PartSlot.SIREN));
    }

    /** Whether its siren's going: switched on, wired on, or being cranked. */
    public boolean isSounding() {
        CustomPart part = car.build().part(PartSlot.SIREN);
        return part != null && (is(SIREN) || car.isPowered(Device.SIREN)) && (part.stat("current") <= 0.0F || car.hasCurrent());
    }

    /** The tune it's set to. */
    @Nullable
    public Siren.Tune tune() {
        Siren siren = siren();
        return siren == null ? null : siren.tunes.get((car.dutyFlags() & TUNES) / TUNE % siren.tunes.size());
    }

    public void setSiren(boolean on) {
        set(SIREN, on);
    }

    /** The siren key, pressed and let go: its lights on or off, and its siren off with them. With no lights, it's the siren's. */
    public void key(ServerPlayer driver) {
        boolean lights = car.build().has(PartSlot.LIGHT_BAR) || hasFlashers();
        if (!lights) {
            if (siren() != null) {
                hold(driver);
            }
            return;
        }
        car.switchLightBar(driver);
        if (!car.isBarLit()) {
            setSiren(false);
        } else if (hasFlashers()) {
            CarAdvancements.award(driver, "on_duty");
        }
    }

    /** And held down: its siren on, and its lights with it, or its siren off. One with a handle goes for as long as it's held. */
    public void hold(ServerPlayer driver) {
        Siren siren = siren();
        if (siren == null) {
            return;
        }
        boolean on = siren == Siren.HAND || !is(SIREN);
        CustomPart part = car.build().part(PartSlot.SIREN);
        if (on && part.stat("current") > 0.0F && !car.hasCurrent()) {
            driver.displayClientMessage(Component.translatable("custom.reikocars.bar_flat"), true);
            return;
        }
        crankedUntil = Integer.MAX_VALUE;
        setSiren(on);
        if (siren != Siren.HAND) {
            click(PartSlot.SIREN, on);
            driver.displayClientMessage(on ? sirenLine() : Component.translatable("duty.reikocars.siren_off"), true);
            if (on && !car.isBarLit() && hasFlashers()) {
                car.switchLightBar(driver);
            }
        }
        if (on && hasFlashers()) {
            CarAdvancements.award(driver, "on_duty");
        }
    }

    /** The key's let go of again. */
    public void letGo() {
        if (siren() == Siren.HAND) {
            setSiren(false);
        }
    }

    /** The horn key with the siren going: another tune, if it knows any more. False if it should be the horn after all. */
    public boolean changeTune(ServerPlayer driver) {
        Siren siren = siren();
        if (siren == null || !isSounding() || siren.tunes.size() < 2) {
            return false;
        }
        int next = ((car.dutyFlags() & TUNES) / TUNE + 1) % siren.tunes.size();
        car.setDutyFlags(car.dutyFlags() & ~TUNES | next * TUNE);
        click(PartSlot.SIREN, true);
        driver.displayClientMessage(sirenLine(), true);
        return true;
    }

    private Component sirenLine() {
        return siren().tunes.size() < 2 ? Component.translatable("duty.reikocars.siren_on") : Component.translatable("duty.reikocars.siren_tune", tune().displayName());
    }

    /** Somebody turns the handle of a siren that has one, standing by it. */
    void crank() {
        crankedUntil = car.tickCount + CRANKED;
        setSiren(true);
    }

    private void click(PartSlot slot, boolean on) {
        Vec3 at = car.partPosition(slot);
        car.level().playSound(null, at.x, at.y, at.z, SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.4F, on ? 1.5F : 1.2F);
    }

    /** How much of the way up onto its deck a car being winched there is, from 0 to 1. */
    public double winchedUp() {
        return Mth.smoothstep(winched / (double) WINCHES);
    }

    // ---- water ----

    /** Millibuckets its fire pump's tank holds, if it has one, and its water tank. */
    public int waterCapacity() {
        CustomPart pump = car.build().part(PartSlot.FIRE_PUMP);
        CustomPart tank = car.build().part(PartSlot.WATER_TANK);
        return (pump == null ? 0 : (int) pump.stat("water") * 1000) + (tank == null ? 0 : (int) tank.stat("buckets") * 1000);
    }

    boolean isSpraying() {
        return is(SPRAYING);
    }

    void setSpraying(boolean on) {
        set(SPRAYING, on);
    }

    // ---- hands on it ----

    /** Somebody's bare hand on what's in {@code slot}. */
    public void use(ServerPlayer player, PartSlot slot, boolean other) {
        switch (slot) {
            case SIREN -> {
                if (siren() == Siren.HAND) {
                    crank();
                } else {
                    hold(player);
                }
            }
            case RESCUE -> patients.use(player, other);
            case FIRE_PUMP -> player.displayClientMessage(Component.translatable("fire.reikocars.water_level", car.water() / 1000, waterCapacity() / 1000), true);
            default -> {
            }
        }
    }

    /** What's gone from {@code build} stops what it was doing. */
    public void drop(Build build) {
        if (!build.has(PartSlot.SIREN)) {
            car.setDutyFlags(car.dutyFlags() & ~(SIREN | TUNES));
        }
        if (!build.has(PartSlot.WATER_GUN)) {
            gun.leave();
        }
        if (!build.has(PartSlot.RESCUE) || build.part(PartSlot.RESCUE).stat("aid") <= Patients.FIRST_AID) {
            patients.letOut(null);
        }
        if (car.water() > waterCapacity()) {
            car.setWater(waterCapacity());
        }
    }

    // ---- every tick ----

    /** On both sides. */
    public void tick() {
        // (One that's aboard when it's loaded stays where it is.)
        winched = car.towed() == null ? 0 : car.tickCount < 5 ? WINCHES : Math.min(winched + 1, WINCHES);
        gun.tick();
        patients.tick();
    }

    /** On the server. */
    public void serverTick() {
        if (is(SIREN)) {
            CustomPart part = car.build().part(PartSlot.SIREN);
            if (part == null || part.stat("siren") == 5.0F && (car.tickCount > crankedUntil || crankedUntil == Integer.MAX_VALUE && car.getControllingPassenger() == null)
                    || part.stat("current") > 0.0F && !car.draw(part.stat("current"))) {
                setSiren(false);
            }
        }
        if (isSounding() && car.tickCount % 10 == 0 && CarsConfig.get(CarsConfig.SIRENS_SCARE) && car.level() instanceof ServerLevel level) {
            car.electrics().scare(level, car.build().part(PartSlot.SIREN).stat("volume") * 4.0, siren() == Siren.RUMBLER);
        }
        if (hasFlashers() && !car.build().has(PartSlot.LIGHT_BAR) && car.isBarLit() && !car.draw(LAMPS)) {
            car.putOut();
        }
        if (car.build().has(PartSlot.FIRE_PUMP) || car.trip().isPumping()) {
            FireTrucks.draft(car, car.level().getGameTime());
        }
        gun.serverTick();
        patients.serverTick();
        radar.serverTick();
    }

    /** How far {@code share} of the way from {@code from} to {@code to} it is round, the short way, in degrees. */
    static float round(float share, float from, float to) {
        return from + Mth.wrapDegrees(to - from) * share;
    }
}
