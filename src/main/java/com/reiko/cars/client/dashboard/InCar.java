package com.reiko.cars.client.dashboard;

import com.mojang.blaze3d.vertex.PoseStack;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.client.interior.Cabin;
import com.reiko.cars.client.wiring.PanelView;
import com.reiko.cars.climate.Glass;
import com.reiko.cars.crash.Belt;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.dashboard.DashDesign;
import com.reiko.cars.dashboard.DashMount;
import com.reiko.cars.dashboard.Job;
import com.reiko.cars.dashboard.Reading;
import com.reiko.cars.dashboard.Thing;
import com.reiko.cars.dashboard.Warning;
import com.reiko.cars.logbook.CarLog;
import com.reiko.cars.radio.CarRadio;
import com.reiko.cars.wiring.Source;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/** What there is to show on somebody's own dashboard in a car that's near enough to see it, on this client. */
public final class InCar implements DashState {
    /** How near a car has to be, in blocks, for any of it to move; and for there to be anything to read on it. */
    static final double NEAR = 14.0;
    static final double CLOSE = 8.0;
    private static final Map<CustomCar, InCar> ALL = new WeakHashMap<>();
    /** How long all its warning lamps are on for after it's started, in ticks, to show that they work. */
    private static final int CHECKS = 32;
    /** How long something that's only pushed stays in. */
    private static final int PUSHED = 5;

    private final CustomCar car;
    private DashDesign design;
    private final float[] was = new float[DashDesign.MOST];
    private final float[] now = new float[DashDesign.MOST];
    private final int[] pushed = new int[DashDesign.MOST];
    private int running;
    private float partial;
    private long ticked = Long.MIN_VALUE;

    private InCar(CustomCar car) {
        this.car = car;
    }

    /** {@code car}'s, {@code partialTick} into this tick; or null if it's got no dashboard of anybody's own, or it's too far off. */
    @Nullable
    static InCar of(CustomCar car, float partialTick) {
        InCar state = ALL.get(car);
        if (state != null) {
            state.partial = partialTick;
        }
        return state;
    }

    static void tick(Minecraft minecraft) {
        long time = minecraft.level.getGameTime();
        for (CustomCar car : minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(NEAR + 4.0))) {
            DashDesign design = car.ownDash().design();
            if (design != null) {
                ALL.computeIfAbsent(car, InCar::new).tick(design, time);
            }
        }
        ALL.values().removeIf(state -> time - state.ticked > 20 || state.ticked > time);
    }

    private void tick(DashDesign is, long time) {
        boolean first = is != design || time - ticked > 5;
        design = is;
        ticked = time;
        running = car.isEngineRunning() ? first ? CHECKS : running + 1 : 0;
        for (int i = 0; i < is.things.size(); i++) {
            Thing thing = is.things.get(i);
            pushed[i] = Math.max(0, pushed[i] - 1);
            float to = switch (thing.kind()) {
                case SWITCH -> pushed[i] > 0 && isPushed(thing.job()) || isOn(thing.job()) ? 1.0F : 0.0F;
                case VENT -> car.ownDash().isShut(is.ventNumber(i)) ? 1.0F : 0.0F;
                case GLOVEBOX -> car.ownDash().isOpen() ? 1.0F : 0.0F;
                default -> 0.0F;
            };
            float fast = thing.kind() == Thing.Kind.SWITCH ? 0.5F : thing.kind() == Thing.Kind.VENT ? 0.25F : 0.2F;
            was[i] = first ? to : now[i];
            now[i] = first ? to : now[i] + Math.clamp(to - now[i], -fast, fast);
        }
    }

    /** Somebody here's just had a hand on thing {@code index}. */
    static void push(CustomCar car, int index) {
        InCar state = ALL.get(car);
        if (state != null) {
            state.pushed[index] = PUSHED;
        }
    }

    // ---- switches ----

    /** Whether a switch for {@code job} comes straight back out by itself. */
    static boolean isPushed(Job job) {
        return switch (job) {
            case HORN, WASHERS, HITCH, DRIVE_MODE, RADIO, SPARE -> true;
            default -> false;
        };
    }

    /** Whether there's anything in this car for a switch like that to work. */
    static boolean has(CustomCar car, Job job, int seat) {
        return switch (job) {
            case WIPERS, WASHERS -> car.hasWipers();
            case CLIMATE -> !car.climateUnit().isNone() || car.hasCab();
            case POP_UPS -> car.openings().has(Opens.LIGHT_L);
            case DOOR -> door(car, seat) != null;
            case TOP -> car.openings().has(Opens.TOP);
            case WING -> car.openings().has(Opens.WING);
            case SIREN -> car.duty().hasFlashers() || car.duty().siren() != null || car.build().has(PartSlot.LIGHT_BAR);
            case VALVE -> car.hasValve();
            case WINCH -> car.build().has(PartSlot.WINCH);
            case CRUISE -> car.assists().cruise().kind() > 0;
            case DRIVE_MODE -> !car.electricDrive().modes().isEmpty();
            case JET -> car.stats().wild.jet != null;
            default -> true;
        };
    }

    @Nullable
    private static Opens door(CustomCar car, int seat) {
        Opens door = seat == 1 ? Opens.DOOR_FR : Opens.DOOR_FL;
        return car.openings().has(door) ? door : null;
    }

    /** Whether what a switch works is on. */
    boolean isOn(Job job) {
        if (job.wire() >= 0) {
            return car.isOn(Source.ALL[job.wire()]);
        }
        return switch (job) {
            case HAZARDS -> car.signal() == CarSignals.HAZARDS;
            case LEFT -> car.signal() == CarSignals.LEFT;
            case RIGHT -> car.signal() == CarSignals.RIGHT;
            case WIPERS -> car.hasWipers() && (car.climate().glass().wipers() == Glass.WiperSetting.SLOW || car.climate().glass().wipers() == Glass.WiperSetting.FAST);
            case CLIMATE -> car.climate().glass().climate() != Glass.Climate.OFF;
            case RADIO -> CarRadio.on(car.radioState());
            case POP_UPS -> car.openings().isOpen(Opens.LIGHT_L);
            case DOOR -> car.openings().anyDoor();
            case TOP -> car.openings().isOpen(Opens.TOP);
            case WING -> car.openings().isWingHeld();
            case SIREN -> car.sirenOn() || car.isBarLit() || car.duty().isFlashing();
            case VALVE -> car.hasValve() && car.isValveOpen();
            case WINCH -> car.isReeling();
            case CRUISE -> car.assists().cruise().isHolding();
            case LOCK -> car.isLocked();
            case JET -> car.isJetLit();
            default -> false;
        };
    }

    @Override
    public float over(int index) {
        return Mth.lerp(partial, was[index], now[index]);
    }

    @Override
    public boolean isLit(int index) {
        Job job = design.things.get(index).job();
        boolean on = isOn(job) || pushed[index] > 0 && isPushed(job);
        // (The ones for the lamps outside blink with them.)
        return on && (car.isEngineRunning() || car.hasCurrent()) && switch (job) {
            case HAZARDS, LEFT, RIGHT -> CarSignals.blinkOn(car);
            default -> true;
        };
    }

    // ---- gauges ----

    @Nullable
    private Cabin cabin() {
        return Cabin.of(car, partial);
    }

    private double needle(String what) {
        Cabin cabin = cabin();
        return cabin == null ? 0.0 : cabin.of(what);
    }

    private static boolean miles() {
        return CarsClientConfig.speedUnit() == CarsClientConfig.SpeedUnit.MPH;
    }

    @Override
    public boolean isOn() {
        return car.isEngineRunning();
    }

    @Override
    public double speed() {
        return needle("speed") / 0.86 * topSpeed();
    }

    @Override
    public double topSpeed() {
        return Math.max(0.1, car.topGear()) * CarsClientConfig.speedUnit().perBlockPerTick;
    }

    @Override
    public String unit() {
        return miles() ? "MPH" : "KMH";
    }

    @Override
    public double revs() {
        return Math.max(0.0, needle("rpm")) / 0.82 * redline();
    }

    @Override
    public double redline() {
        double redline = car.stats().engine.redline;
        return car.isElectric() || redline <= 0.0 ? 12.0 : redline / 1000.0;
    }

    @Override
    public double share(Reading reading) {
        return switch (reading) {
            case FUEL -> needle("fuel");
            case TEMP -> needle("temp");
            case OIL -> needle("oil");
            case VOLTS -> needle("volts");
            case BOOST -> needle("boost");
            case NITROUS -> needle("nitrous");
            case BRAKES -> isOn() ? Math.clamp(car.brakes().hottest() / 610.0, 0.0, 1.0) : 0.0;
            case OUTSIDE -> (car.climate().air() + 20.0) / 70.0;
            case CLOCK -> needle("time");
            case COMPASS -> (car.getViewYRot(partial) + 180.0) / 360.0;
            default -> 0.0;
        };
    }

    private static String degrees(double celsius) {
        return Long.toString(Math.round(miles() ? celsius * 1.8 + 32.0 : celsius));
    }

    @Override
    public String says(Reading reading) {
        return switch (reading) {
            case SPEED -> Long.toString(Math.round(Math.abs(car.displaySpeed()) * CarsClientConfig.speedUnit().perBlockPerTick));
            case RPM -> Long.toString(Math.round(revs() * 20.0) * 50L);
            case TEMP -> degrees(car.heat());
            case OIL -> Long.toString(Math.round(share(reading) * 80.0));
            case VOLTS -> String.format(Locale.ROOT, "%.1f", 10.0 + 6.0 * share(reading));
            case BRAKES -> degrees(car.brakes().hottest());
            case OUTSIDE -> degrees(car.climate().air());
            case CLOCK -> {
                long minutes = (car.level().getDayTime() % 24000L + 6000L) % 24000L * 60L / 1000L;
                long hour = minutes / 60L % 12L;
                yield (hour == 0L ? 12L : hour) + ":" + (minutes % 60L < 10L ? "0" : "") + minutes % 60L;
            }
            case COMPASS -> new String[] {"N", "NE", "E", "SE", "S", "SW", "W", "NW"}[Math.floorMod(Math.round((car.getYRot() + 180.0F) / 45.0F), 8)];
            case GEAR -> gear();
            case ODOMETER -> Long.toString((long) (car.odometer() / (miles() ? CarLog.MILE : 1000.0)));
            default -> Long.toString(Math.round(Math.clamp(share(reading), 0.0, 1.0) * 100.0));
        };
    }

    private String gear() {
        if (car.shiftsByHand()) {
            int gear = car.gearbox().gear();
            return gear < 0 ? "R" : gear == 0 ? "N" : Integer.toString(gear);
        }
        double pace = car.displaySpeed();
        return pace < -0.01 ? "R" : car.getControllingPassenger() == null ? "P" : car.gearbox().gears() > 0 && pace > 0.02 ? Integer.toString(Math.max(1, car.revs().gear())) : "D";
    }

    // ---- lamps ----

    private boolean worn(Part part) {
        return car.hasPart(part) && car.condition().level(part) != CarCondition.Level.GOOD;
    }

    @Override
    public boolean warns(Warning warning) {
        boolean check = running < CHECKS;
        return switch (warning) {
            case ENGINE -> check || worn(Part.ENGINE) || car.service().isLit();
            case OIL -> check || worn(Part.OIL);
            case BATTERY -> check || !car.isElectric() && car.stats().battery > 0.0 && car.charge() < 0.2F;
            case HEAT -> check || car.heat() >= CustomCar.HOT;
            case FUEL -> check || car.fuelFraction() < 0.15F;
            case BRAKES -> check || worn(Part.BRAKES) || car.brakes().hottest() > 520.0F;
            case BELTS -> check || loose(0) || loose(1);
            case DOOR -> check || car.openings().anyDoor();
            case TIRES -> check || worn(Part.TIRES) || car.isOnTires() && car.tirePressure() < 0.55F;
            case LIGHTS -> true;
            case LEFT -> CarSignals.lit(car, true);
            case RIGHT -> CarSignals.lit(car, false);
            case SHIFT -> needle("shift") > 0.5;
            case COLD -> check || car.climate().air() <= 3.0F;
        };
    }

    /** Whether somebody's in that seat with a belt there for them, and not in it. */
    private boolean loose(int seat) {
        for (Entity rider : car.getPassengers()) {
            if (rider instanceof Player && car.seatOf(rider) == seat) {
                return Belt.at(car, seat) != Belt.NONE && !car.isBuckled(seat);
            }
        }
        return false;
    }

    @Override
    public float blows() {
        Glass.Climate climate = car.climate().glass().climate();
        if (climate == Glass.Climate.OFF || !isOn()) {
            return 0.0F;
        }
        var unit = car.climateUnit();
        boolean warm = climate == Glass.Climate.WARM || climate == Glass.Climate.AUTO && car.climate().air() < 21.0F;
        return warm ? Math.min(1.0F, unit.warms()) : -Math.min(1.0F, unit.cools());
    }

    @Override
    public double time() {
        return (car.tickCount + partial) / 20.0;
    }

    @Override
    public boolean paintsScreen() {
        return false;
    }

    /** Draws what moves on {@code car}'s, with {@code pose} where the car's drawn. */
    public static void draw(CustomCar car, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, double distance) {
        if (distance > NEAR || car.build() == null || !car.build().has(PartSlot.DASHBOARD, DashDesign.PART)) {
            return;
        }
        InCar state = of(car, partialTick);
        DashMount mount = state == null ? null : car.ownDash().mount();
        if (mount == null || mount.design != state.design) {
            return;
        }
        pose.pushPose();
        PanelView.toLayout(car, partialTick, pose);
        DashLook.draw(mount, state, pose, buffers, DashPen.Lit.WORLD, light, distance < CLOSE);
        pose.popPose();
    }

    /** What's on one that's only being shown on a screen, as if it were going along. */
    public static void show(DashMount mount, PoseStack pose, MultiBufferSource buffers, int light) {
        DashLook.draw(mount, TryOut.STILL, pose, buffers, DashPen.Lit.SCREEN, light, true);
    }
}
