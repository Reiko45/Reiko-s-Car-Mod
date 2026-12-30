package com.reiko.cars.brakes;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.weather.RoadWeather;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * How hot a custom car's four brakes are, and what comes of that as it's driven. Whichever side works out where the car goes works this out as well: its driver's own
 * client, which tells the server every few ticks; or the server, with nobody at the wheel. Everybody else is told, and sees it glow. It's not saved: a car that's been
 * put away has had time to cool.
 */
public final class CarBrakes {
    /** How hot stopping from a block a tick makes an ordinary disc that does all of it, in degrees. */
    private static final double HEATS = 515.0;
    /** How many degrees a step is of what's told to everybody else. */
    private static final float STEP = 5.0F;
    /** How many ticks the pedal can be held down on brakes that are badly balanced before a wheel locks. */
    public static final int LOCKS_AFTER = 12;
    /** How many ticks a disc can be too hot before it's warped a step; and how hot one has to be to crack like a whip going in water. */
    private static final int WARPS_AFTER = 40;
    private static final float QUENCHED = 380.0F;

    private final CustomCar car;
    private final float[] heat = {Disc.COLD, Disc.COLD, Disc.COLD, Disc.COLD};
    /** How many ticks each has been too hot, and whether it's had its ducking; on the server. */
    private final int[] over = new int[4];
    private boolean quenched;
    /** How long the pedal's been held; which wheels are locked for it (1 front, -1 back); and whether it's wet. */
    private int pressed;
    private int locked;
    private boolean wet;
    private int wetTicks;
    /** What grip there was to be had when that was last asked. */
    private double road = 1.0;
    /** What its driver's client last told the server. */
    private int told;

    public CarBrakes(CustomCar car) {
        this.car = car;
    }

    public Stopping stopping() {
        return car.stats().stopping;
    }

    // ---- what they do for whoever's driving ----

    /**
     * How well they bite this tick, against what they'd do with nothing said about any of this: exactly that, on a car with brakes that came ready made.
     *
     * @param pedal whether the brake pedal's down, and it's rolling forward
     */
    public double bites(boolean pedal, double pace, double grip) {
        Stopping stopping = stopping();
        road = grip;
        if (!stopping.own) {
            pressed = 0;
            locked = 0;
            return 1.0;
        }
        if (--wetTicks <= 0) {
            wetTicks = 20;
            wet = car.isInWater() || RoadWeather.rainingAt(car.level(), car.blockPosition().above(2));
        }
        boolean minds = CarsConfig.get(CarsConfig.BRAKE_HEAT);
        double front = stopping.front(minds ? heat : null, wet);
        pressed = pedal && pace > 0.12 ? pressed + 1 : 0;
        int locks = CarsConfig.get(CarsConfig.BRAKE_LOCKING) ? stopping.locks(front, grip) : 0;
        locked = pressed > LOCKS_AFTER ? locks : 0;
        return (minds ? stopping.bites(heat, wet) : 1.0) * stopping.balance(front, grip) * (locked > 0 ? 0.86 : locked < 0 ? 0.92 : 1.0);
    }

    /** How much grip the road it's on has, 1 for a dry one, and whether it's wet: as far as whoever's driving it knows. */
    public double road() {
        return road;
    }

    public boolean isWet() {
        return wet;
    }

    /** Which wheels are locked: 1 the front ones, -1 the back ones, 0 none. For whoever's driving it. */
    public int locked() {
        return locked;
    }

    /** How much of its steering it has left. */
    public double steers() {
        return locked > 0 ? 0.3 : 1.0;
    }

    /** They've just slowed it from {@code before} to {@code after}, in blocks a tick; {@code hand} if it was the handbrake, which leaves a good part of it to the tires. */
    public void worked(double before, double after, boolean hand) {
        double lost = before * before - after * after;
        if (lost <= 0.0) {
            return;
        }
        Stopping stopping = stopping();
        double each = HEATS * lost * Math.pow(car.stats().mass / 1300.0, 0.35) * (1.0 - car.motorShare()) * (hand ? 0.5 : 1.0);
        for (int i = 0; i < 4; i++) {
            Disc disc = stopping.discs.get(i);
            heat[i] = (float) Math.min(Disc.MOST, heat[i] + each * disc.force() / disc.holds());
        }
    }

    // ---- every tick ----

    private boolean isCold() {
        return heat[0] <= Disc.COLD && heat[1] <= Disc.COLD && heat[2] <= Disc.COLD && heat[3] <= Disc.COLD;
    }

    private void cool(double pace) {
        if (isCold()) {
            return;
        }
        Stopping stopping = stopping();
        boolean soaked = car.isInWater();
        for (int i = 0; i < 4; i++) {
            Disc disc = stopping.discs.get(i);
            heat[i] = disc == Disc.NONE ? Disc.COLD : disc.cooled(heat[i], pace, soaked);
        }
    }

    /** On a client: {@code own} if it's this player's to work out. */
    public void clientTick(boolean own) {
        if (own) {
            cool(Math.abs(car.displaySpeed()));
            return;
        }
        pressed = 0;
        locked = 0;
        int packed = car.brakeHeat();
        for (int i = 0; i < 4; i++) {
            float to = unpacked(packed, i);
            heat[i] = Math.abs(to - heat[i]) < 1.0F ? to : heat[i] + (to - heat[i]) * 0.2F;
        }
    }

    /** On the server, going {@code pace} blocks a tick. */
    public void serverTick(double pace) {
        if (car.getControllingPassenger() instanceof Player) {
            for (int i = 0; i < 4; i++) {
                heat[i] = unpacked(told, i);
            }
        } else {
            cool(pace);
            told = pack();
        }
        if (car.tickCount % 4 == 0 && car.brakeHeat() != told) {
            car.setBrakeHeat(told);
        }
        if (isCold()) {
            quenched = false;
            return;
        }
        suffer(pace);
        if (car.driver() instanceof ServerPlayer driver && car.tickCount % 10 == 0) {
            boolean glows = false;
            boolean fades = false;
            for (int i = 0; i < 4; i++) {
                BrakeDesign design = stopping().discs.get(i).design();
                glows |= design != null && heat[i] > 600.0F;
                fades |= design != null && heat[i] > design.fadesFrom() && design.bite(heat[i]) < 0.6F && pace > 0.1;
            }
            if (glows) {
                CarAdvancements.award(driver, "glowing_brakes");
            }
            if (fades) {
                CarAdvancements.award(driver, "brake_fade");
            }
        }
    }

    /** What being that hot does to discs somebody's made. */
    private void suffer(double pace) {
        if (!CarsConfig.get(CarsConfig.BRAKE_HEAT)) {
            return;
        }
        boolean ducked = car.isInWater() && !quenched;
        Build build = car.build();
        for (int i = 0; i < 4; i++) {
            Disc disc = stopping().discs.get(i);
            BrakeDesign design = disc.design();
            if (design == null) {
                continue;
            }
            over[i] = heat[i] > disc.limit() ? over[i] + 1 : Math.max(0, over[i] - 1);
            boolean cracks = ducked && design.metal() == BrakeDesign.Metal.IRON && heat[i] > QUENCHED;
            quenched |= cracks;
            if ((over[i] >= WARPS_AFTER || cracks) && disc.warp() < Warp.WORST) {
                over[i] = 0;
                PartSlot slot = PartSlot.BRAKES.get(i);
                build = build.with(slot, Warp.warped(build.get(slot), disc.warp() + 1));
                Vec3 at = car.partPosition(slot);
                car.level().playSound(null, at.x, at.y, at.z, cracks ? SoundEvents.FIRE_EXTINGUISH : SoundEvents.ANVIL_PLACE, SoundSource.NEUTRAL, 0.5F, cracks ? 1.2F : 1.9F);
                if (car.driver() instanceof ServerPlayer driver) {
                    driver.displayClientMessage(net.minecraft.network.chat.Component.translatable(cracks ? "brakes.reikocars.quenched" : "brakes.reikocars.warped", car.frame().slotName(slot)), true);
                }
            }
        }
        if (build != car.build()) {
            car.setBuild(build);
        }
    }

    // ---- telling ----

    /** How hot all four are, a byte each. */
    public int pack() {
        int out = 0;
        for (int i = 0; i < 4; i++) {
            out |= Mth.clamp(Math.round((heat[i] - Disc.COLD) / STEP), 0, 255) << 8 * i;
        }
        return out;
    }

    private static float unpacked(int packed, int wheel) {
        return Disc.COLD + (packed >>> 8 * wheel & 255) * STEP;
    }

    /** From its driver's client: how hot they are by now. */
    public void heard(int packed) {
        told = packed;
    }

    /** How hot the one at {@code wheel} is, in degrees Celsius. */
    public float heat(int wheel) {
        return heat[wheel];
    }

    /** The hottest of them. */
    public float hottest() {
        return Math.max(Math.max(heat[0], heat[1]), Math.max(heat[2], heat[3]));
    }

    /** Makes them that hot. For whatever side works it out; and for tests, and pictures. */
    public void setHeat(float frontLeft, float frontRight, float rearLeft, float rearRight) {
        heat[0] = frontLeft;
        heat[1] = frontRight;
        heat[2] = rearLeft;
        heat[3] = rearRight;
        told = pack();
        if (!car.level().isClientSide) {
            car.setBrakeHeat(told);
        }
    }

    /** How brightly the disc at {@code wheel} glows, 0 to 1: a drum never does. */
    public float glow(int wheel) {
        return stopping().discs.get(wheel).shows() ? Disc.glow(heat[wheel]) : 0.0F;
    }

    /** How much the pedal shakes for the discs that aren't true, 0 to 1. */
    public float shakes() {
        float out = 0.0F;
        for (Disc disc : stopping().discs) {
            out += disc.warp() * disc.force();
        }
        return Math.min(1.0F, out / Warp.WORST * 1.4F);
    }

    // ---- setting the balance ----

    /** What there is on it to set the balance with, or null. */
    @Nullable
    public Fitted control() {
        return car.build().get(PartSlot.BRAKE_BALANCE);
    }

    /** Whether it can be set as it goes along, from the driver's seat. */
    public boolean isKnob() {
        CustomPart part = Stopping.control(car.build());
        return part != null && part.stat("knob") > 0.0F;
    }

    /** Whether it can be set now: a valve's under the car, so that has to be standing. */
    public boolean canSet(double pace) {
        return control() != null && (isKnob() || Math.abs(pace) < 0.02);
    }

    /** Sets it {@code to} so many steps, for {@code player} at the wheel. */
    public void set(ServerPlayer player, int to) {
        Fitted control = control();
        if (control == null || !canSet(car.displaySpeed()) || control.withSetting(to).setting() == control.setting()) {
            return;
        }
        car.setBuild(car.build().with(PartSlot.BRAKE_BALANCE, control.withSetting(to)));
        Vec3 at = car.partPosition(PartSlot.BRAKE_BALANCE);
        car.level().playSound(player, at.x, at.y, at.z, com.reiko.cars.registry.ModSounds.BRAKE_CLICK.get(), SoundSource.NEUTRAL, 0.5F, 1.0F);
        Stopping now = stopping();
        if (Math.abs(now.stepsOff(1.0)) <= 1 && now.discs.stream().filter(Disc::isHandmade).count() >= 2) {
            CarAdvancements.award(player, "brake_balance");
        }
    }
}
