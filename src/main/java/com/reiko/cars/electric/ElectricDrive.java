package com.reiko.cars.electric;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartSlot;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * The electric side of a custom car on the road: which of its engine and its electric motors is turning the wheels just now, what that
 * does to the little pack between them, what a range extender's up to, and how hard the motors brake it when the driver lifts off.
 *
 * <p>The server decides, going by the driver's foot and what's in the pack; clients are told, in a few bits and a share. In a hybrid
 * left to itself the motors move it off, the engine comes in when they can't keep up, both push while it's gaining speed, and the
 * engine stops again whenever it's not wanted.
 */
public final class ElectricDrive {
    /** What the driver's asked for. */
    public enum Mode {
        /** Whatever burns least. */
        AUTO,
        /** Not the engine, as long as there's anything in the pack. */
        ELECTRIC,
        /** Everything, all the time. */
        SPORT,
        /** The engine, with some to spare for the pack. */
        CHARGE;

        public Component displayName() {
            return Component.translatable("drive_mode.reikocars." + name().toLowerCase(Locale.ROOT));
        }
    }

    /** How hard the motors brake when the driver's foot is off everything: how much speed a tick, in blocks a tick. */
    public enum Braking {
        OFF(0.0), LIGHT(0.0025), STRONG(0.007), ONE_PEDAL(0.014);

        public final double slows;

        Braking(double slows) {
            this.slows = slows;
        }

        public Component displayName() {
            return Component.translatable("regen.reikocars." + name().toLowerCase(Locale.ROOT));
        }
    }

    // How it all fits in one number, for clients: the mode, how hard it brakes, and what's going on.
    private static final int MODE = 3;
    private static final int BRAKING = 12;
    /** The engine's off, with somebody driving. */
    private static final int SILENT = 1 << 4;
    /** The same, and the motors aren't pushing either: it's rolling. */
    private static final int ROLLING = 1 << 5;
    /** The motors are helping the engine; the engine's filling the pack; the range extender's running. */
    private static final int HELPING = 1 << 6;
    private static final int FILLING = 1 << 7;
    private static final int EXTENDING = 1 << 8;
    private static final int STATE = SILENT | ROLLING | HELPING | FILLING | EXTENDING;
    public static final int NEW = Braking.LIGHT.ordinal() << 2;

    /** Blocks' worth of driving that a block-per-tick of speed gives back: as much as in any electric car. */
    private static final double RECOVERS = 8.0;
    /** How much of the gas both of them pushing saves, and how much of the electricity it takes to go it alone they use. */
    private static final double SAVES = 0.2;
    private static final double SHARES = 0.6;
    /** The same for filling the pack on the way: a little more gas, and a good deal of electricity. */
    private static final double EXTRA = 0.22;
    private static final double MAKES = 0.45;
    /** And with that what the driver's asked for. */
    private static final double EXTRA_ASKED = 0.35;
    private static final double MAKES_ASKED = 0.8;
    /** Standing still with the engine running to fill it: gas burned, and electricity made, in MJ a tick. */
    private static final double STANDING_BURNS = 14.0;
    private static final double STANDING_MAKES = 5.0;

    private final CustomCar car;
    /** MJ in its other tank or pack: exact on the server. */
    private double reserve;
    /** The driver's foot is on the gas, as their own client says. */
    private boolean pedal;
    /** Blocks it's gone without its engine since that was last on, and what its driver's got back by braking: for the advancements. */
    private double quietBlocks;
    private double recovered;
    /** On a client: what the motors are doing, -1 braking as hard as they do to 1 flat out, eased so it can be read. */
    private float power;
    private double paceBefore;

    public ElectricDrive(CustomCar car) {
        this.car = car;
    }

    // ---- what there is, and how it's set ----

    @Nullable
    public HybridStats stats() {
        return car.stats().hybrid;
    }

    /** Whether there's anything here at all: it's electric, or partly. */
    public boolean isElectrified() {
        HybridStats hybrid = stats();
        return car.isElectric() || hybrid != null && hybrid.isHybrid();
    }

    private boolean isHybrid() {
        HybridStats hybrid = stats();
        return hybrid != null && hybrid.isHybrid();
    }

    /** What there is to choose from: nothing, in a car that's only ever the one thing. */
    public List<Mode> modes() {
        HybridStats hybrid = stats();
        return hybrid == null ? List.of() : hybrid.isExtended() ? List.of(Mode.AUTO, Mode.ELECTRIC, Mode.CHARGE)
                : hybrid.goesAlone() ? List.of(Mode.values()) : List.of(Mode.AUTO, Mode.SPORT, Mode.CHARGE);
    }

    public Mode mode() {
        Mode mode = Mode.values()[car.driveState() & MODE];
        return modes().contains(mode) ? mode : Mode.AUTO;
    }

    public Braking braking() {
        return Braking.values()[(car.driveState() & BRAKING) >> 2];
    }

    public void setMode(Mode mode) {
        car.setDriveState(car.driveState() & ~MODE | mode.ordinal());
    }

    public void setBraking(Braking braking) {
        car.setDriveState(car.driveState() & ~BRAKING | braking.ordinal() << 2);
    }

    /** What's set and what isn't, less what's only so this moment: for saving. */
    public int settings() {
        return car.driveState() & (MODE | BRAKING);
    }

    /** From its driver: the next mode there is. */
    public void nextMode(ServerPlayer player) {
        List<Mode> modes = modes();
        if (modes.isEmpty()) {
            player.displayClientMessage(Component.translatable(car.isElectric() ? "custom.reikocars.no_modes_electric" : "custom.reikocars.no_modes"), true);
            return;
        }
        Mode next = modes.get((modes.indexOf(mode()) + 1) % modes.size());
        setMode(next);
        String about = "drive_mode.reikocars." + next.name().toLowerCase(Locale.ROOT) + (car.isElectric() ? ".extender" : ".about");
        player.displayClientMessage(Component.translatable("drive_mode.reikocars.set", next.displayName(), Component.translatable(about)), true);
    }

    /** From its driver: brake harder, or not so hard, when they lift off. */
    public void changeBraking(ServerPlayer player, int by) {
        if (!isElectrified()) {
            player.displayClientMessage(Component.translatable("custom.reikocars.no_regen"), true);
            return;
        }
        Braking next = Braking.values()[Mth.clamp(braking().ordinal() + by, 0, Braking.values().length - 1)];
        setBraking(next);
        player.displayClientMessage(Component.translatable("regen.reikocars.set", next.displayName(),
                Component.translatable("regen.reikocars." + next.name().toLowerCase(Locale.ROOT) + ".about")), true);
    }

    // ---- its other pack, or tank ----

    /** MJ in the little pack of a hybrid, or of gasoline in a range extender's tank. */
    public double reserve() {
        return car.level().isClientSide ? car.reserveShare() * capacity() : reserve;
    }

    public double capacity() {
        HybridStats hybrid = stats();
        return hybrid == null ? 0.0 : hybrid.reserve();
    }

    /** 0 to 1. */
    public float reserveFraction() {
        double capacity = capacity();
        return capacity <= 0.0 ? 0.0F : car.level().isClientSide ? car.reserveShare() : (float) Mth.clamp(reserve / capacity, 0.0, 1.0);
    }

    public double reserveRoom() {
        return Math.max(0.0, capacity() - reserve());
    }

    public void setReserve(double mj) {
        reserve = Mth.clamp(mj, 0.0, capacity());
        car.setReserveShare(reserveFraction());
    }

    /** Puts {@code mj} in, as much of it as there's room for; how much went in. */
    public double addReserve(double mj) {
        double added = Mth.clamp(mj, 0.0, reserveRoom());
        setReserve(reserve + added);
        return added;
    }

    // ---- what's turning the wheels ----

    private boolean is(int state) {
        return (car.driveState() & state) != 0;
    }

    /** Whether its engine's stopped, though it's being driven: standing still, rolling, or going along on electricity. */
    public boolean isSilent() {
        return is(SILENT);
    }

    /** Whether it's the electric motors, and only them, moving it. */
    public boolean isOnMotors() {
        return is(SILENT) && !is(ROLLING);
    }

    public boolean isHelping() {
        return is(HELPING);
    }

    public boolean isFilling() {
        return is(FILLING);
    }

    /** Whether its range extender's running. */
    public boolean isExtending() {
        return is(EXTENDING);
    }

    private HybridStats.Going going() {
        HybridStats hybrid = stats();
        if (hybrid == null || !hybrid.isHybrid()) {
            return HybridStats.Going.ALL;
        }
        return isOnMotors() && hybrid.goesAlone() ? hybrid.motors : is(HELPING) ? HybridStats.Going.ALL : hybrid.engine;
    }

    /** How fast it'll go this moment, as a share of what it does with everything pushing. */
    public double pace() {
        if (limps()) {
            return Mth.clamp(Math.sqrt(stats().makes / Math.max(1.0, car.stats().fuelPerBlock * car.stats().topSpeed)), 0.25, 1.0);
        }
        return going().speed();
    }

    /** And how hard it pulls. */
    public double pull() {
        return limps() ? 0.6 : going().pull();
    }

    /** With nothing in its pack but what its range extender's making, it goes as fast as that takes it. */
    private boolean limps() {
        return is(EXTENDING) && car.isElectric() && car.fuelFraction() < 0.015F && stats() != null;
    }

    /** What it burns, as a share of what its engine does on its own. */
    public double thirst() {
        if (!isHybrid()) {
            return 1.0;
        }
        return is(SILENT) ? 0.0 : is(HELPING) ? 1.0 - SAVES : is(FILLING) ? 1.0 + (mode() == Mode.CHARGE ? EXTRA_ASKED : EXTRA) : 1.0;
    }

    /** Whether it can be driven with nothing in its tank. */
    public boolean runsWithoutFuel() {
        HybridStats hybrid = stats();
        return hybrid != null && (hybrid.isExtended() ? is(EXTENDING) : hybrid.goesAlone() && reserveFraction() > 0.0F);
    }

    // ---- on the server ----

    /** The driver's foot went down on the gas, or came off it. */
    public void setPedal(boolean down) {
        pedal = down;
    }

    /** Once a tick, having gone {@code blocks} in it. */
    public void tick(double blocks, boolean running) {
        if (car.tickCount % 20 == 0) {
            shine();
        }
        HybridStats hybrid = stats();
        boolean driven = car.getControllingPassenger() != null && car.canRun() && !car.isBrokenDown() && car.keyedIn();
        if (car.getControllingPassenger() == null) {
            pedal = false;
        }
        int state = 0;
        if (hybrid != null && driven && hybrid.isExtended()) {
            state = extend(hybrid);
        } else if (hybrid != null && driven && hybrid.isHybrid()) {
            state = share(hybrid, blocks);
        }
        if (driven && blocks > 0.05 && car.isElectric() && car.fuel() <= 0.0 && (hybrid == null || !is(EXTENDING)) && car.getControllingPassenger() instanceof ServerPlayer driver) {
            CarAdvancements.award(driver, "ran_flat");
        }
        int now = car.driveState() & ~STATE | state;
        if (now != car.driveState()) {
            car.setDriveState(now);
        }
    }

    /** Which of them does what, in a hybrid, and what it takes out of the pack or puts in. */
    private int share(HybridStats hybrid, double blocks) {
        BuildStats stats = car.stats();
        double scale = CarsConfig.get(CarsConfig.SPEED);
        double left = reserve / hybrid.holds;
        double alone = hybrid.motors.speed() * stats.topSpeed * scale;
        double engine = hybrid.engine.speed() * stats.topSpeed * scale;
        boolean gas = pedal || car.isGasDown();
        boolean was = is(SILENT);
        boolean goes = hybrid.goesAlone();
        boolean dry = car.fuel() <= 0.0;
        boolean silent;
        boolean helps = false;
        boolean fills = false;
        Mode mode = mode();
        switch (mode) {
            case ELECTRIC -> {
                silent = goes && left > (was ? 0.005 : 0.12);
                fills = !silent && left < 0.3;
            }
            case SPORT -> {
                silent = false;
                helps = left > (is(HELPING) ? 0.005 : 0.06);
            }
            case CHARGE -> {
                silent = false;
                fills = left < 1.0;
            }
            default -> {
                if (!gas) { // rolling along, or waiting at the lights: nothing wants an engine
                    silent = left > (was ? 0.03 : 0.06) && (goes || blocks < 0.03);
                } else {
                    silent = goes && left > (was ? 0.1 : 0.25) && blocks < alone * (was ? 0.62 : 0.3);
                }
                boolean near = blocks > engine * (is(HELPING) ? 0.97 : 0.86);
                helps = !silent && gas && !near && left > (is(HELPING) ? 0.02 : 0.08);
                fills = !silent && !helps && left < (is(FILLING) ? 0.8 : 0.6);
            }
        }
        if (car.isRevving()) {
            silent = false;
        }
        if (dry) { // it's the motors or nothing
            silent = goes && left > 0.0;
            helps = fills = false;
        }
        double use = CarsConfig.get(CarsConfig.FUEL_USE);
        double far = blocks * hybrid.perBlock * car.towingLoad() * use;
        double change = 0.0;
        if (silent) {
            change = gas ? -far : 0.0;
        } else if (helps) {
            change = gas ? -far * SHARES : 0.0;
        } else if (fills) {
            change = Math.min(hybrid.fill, far * (mode == Mode.CHARGE ? MAKES_ASKED : MAKES));
            if (mode == Mode.CHARGE && blocks < 0.02) {
                change = STANDING_MAKES;
                car.setFuel(car.fuel() - STANDING_BURNS);
            }
        }
        if (change != 0.0) {
            setReserve(reserve + change);
        }
        quietBlocks = silent && gas ? quietBlocks + blocks : !silent && !dry ? 0.0 : quietBlocks;
        if (quietBlocks > 300.0 && car.getControllingPassenger() instanceof ServerPlayer driver) {
            CarAdvancements.award(driver, "hybrid_quiet");
            quietBlocks = 0.0;
        }
        return (silent ? SILENT : 0) | (silent && !gas && !(mode == Mode.ELECTRIC) ? ROLLING : 0) | (helps ? HELPING : 0) | (fills ? FILLING : 0);
    }

    /** Whether the range extender runs, and what it makes. */
    private int extend(HybridStats hybrid) {
        float full = car.fuelFraction();
        boolean on = reserve > 0.0 && switch (mode()) {
            case ELECTRIC -> false;
            case CHARGE -> full < 1.0F;
            default -> full < (is(EXTENDING) ? 0.85F : 0.35F);
        };
        if (!on) {
            return 0;
        }
        car.setFuel(car.fuel() + hybrid.makes);
        setReserve(reserve - hybrid.burns);
        if (reserve <= 0.0 && car.getControllingPassenger() instanceof ServerPlayer driver) {
            driver.displayClientMessage(Component.translatable("custom.reikocars.extender_dry"), true);
        }
        return EXTENDING;
    }

    /** Once a second: what the panels on its roof make of the daylight, driving or parked. */
    private void shine() {
        double solar = car.build().has(PartSlot.ROOF_EXTRA) ? car.build().part(PartSlot.ROOF_EXTRA).stat("solar") : 0.0;
        if (solar <= 0.0 || !car.level().isDay() || com.reiko.cars.weather.Outside.falling(car.level(), car.blockPosition()) || !car.level().canSeeSky(BlockPos.containing(car.getX(), car.getY() + car.carType().height, car.getZ()))) {
            return;
        }
        double mj = solar * 20.0;
        if (car.isElectric()) {
            car.setFuel(car.fuel() + mj);
        } else if (isHybrid()) {
            addReserve(mj);
        }
        if (!car.isElectric() && car.build().has(PartSlot.BATTERY)) {
            car.setCharge(car.charge() + 0.002F);
        }
    }

    /**
     * What the motors get back out of {@code braked} blocks a tick of speed: as much as in any electric car, if they're good for it, and if
     * the pack takes it that fast.
     */
    public void recover(double braked) {
        double use = CarsConfig.get(CarsConfig.FUEL_USE);
        BuildStats stats = car.stats();
        double got;
        if (car.isElectric()) {
            double most = stats.pack == null || !stats.pack.isBuilt() ? Double.MAX_VALUE : stats.pack.fill * 30.0;
            double before = car.fuel();
            car.setFuel(before + Math.min(most, braked * car.fuelPerBlock() * RECOVERS * stats.engine.regen * use));
            got = car.fuel() - before;
        } else if (isHybrid()) {
            HybridStats hybrid = stats.hybrid;
            got = addReserve(Math.min(hybrid.fill * 30.0, braked * hybrid.perBlock * RECOVERS * Math.min(1.1, 0.4 + hybrid.assist / 140.0) * use));
        } else {
            return;
        }
        recovered += got;
        if (recovered > 2_000.0 && car.getControllingPassenger() instanceof ServerPlayer driver) {
            CarAdvancements.award(driver, "regen");
            recovered = 0.0;
        }
    }

    // ---- wherever it's driven ----

    /** How much speed its motors take off it a tick with the driver's feet off everything. */
    public double coasts() {
        if (!isElectrified()) {
            return 0.0;
        }
        double strong = car.isElectric() ? car.stats().engine.regen : 0.5 + stats().assist / 140.0;
        return braking().slows * Mth.clamp(strong, 0.6, 1.2) * CarsConfig.get(CarsConfig.SPEED);
    }

    /** How much of the braking the pads are spared. */
    public double spares() {
        return !isElectrified() ? 0.0 : car.isElectric() ? 0.5 : Math.min(0.5, stats().assist / 280.0);
    }

    /** Once a tick on a client: what the needle says. */
    public void read() {
        double pace = Math.abs(car.displaySpeed());
        double gains = pace - paceBefore;
        paceBefore = pace;
        double top = Math.max(0.05, car.topSpeed() * CarsConfig.get(CarsConfig.SPEED));
        float to = 0.0F;
        if (car.isEngineRunning() && isElectrified()) {
            if (gains < -0.0012 && pace > 0.02) {
                to = (float) Math.max(-1.0, gains / 0.03);
            } else if (pace > 0.01 && (car.isElectric() || isOnMotors() || is(HELPING))) {
                to = (float) Mth.clamp(0.75 * Math.pow(pace / top, 1.6) + 0.6 * Math.max(0.0, gains) / Math.max(0.002, car.acceleration()), 0.0, 1.0);
            } else if (is(FILLING)) {
                to = -0.2F;
            }
        }
        power += (to - power) * 0.18F;
    }

    /** What the motors are giving, 0 to 1, or getting back, down to -1. */
    public float power() {
        return power;
    }
}
