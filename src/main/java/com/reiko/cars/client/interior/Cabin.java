package com.reiko.cars.client.interior;

import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.client.EngineSounds;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.Gearbox;
import com.reiko.cars.custom.PartSlot;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * What moves inside a custom car, on this client: its needles, its shifter, and what's hanging from its mirror. Only for those near enough
 * to see in.
 */
public final class Cabin implements Needles.Reading {
    /** How near a car has to be for it to matter, in blocks. */
    public static final double NEAR = 24.0;
    private static final Map<CustomCar, Cabin> ALL = new WeakHashMap<>();
    private static final String[] NEEDLES = {"speed", "rpm", "temp", "fuel", "oil", "volts", "boost", "nitrous"};
    /** How fast what's hanging swings, and how soon it stops. */
    private static final float PULL = 0.11F;
    private static final float DRAG = 0.93F;
    /** What a block a tick, each tick, is against gravity: a block's a metre, and a tick a twentieth of a second. */
    private static final double GRAVITY = 0.0245;

    /** Where something is, and where it was a tick ago. */
    private static final class Moving {
        private float now;
        private float was;
        private float speed;

        void toward(double to, float share) {
            was = now;
            now += (float) (to - now) * share;
        }

        void swing(double to, float most) {
            was = now;
            speed = (speed + ((float) to - now) * PULL) * DRAG;
            now += speed;
            if (Math.abs(now) > most) {
                now = Math.copySign(most, now);
                speed *= -0.3F; // against the glass
            }
        }

        float at(float partialTick) {
            return Mth.lerp(partialTick, was, now);
        }
    }

    private final Map<String, Moving> needles = new HashMap<>();
    /** The lever: how far forward it's pushed, and how far over to the driver, in degrees. */
    private final Moving push = new Moving();
    private final Moving over = new Moving();
    /** What hangs from the mirror: how far back it's swung, and how far to the right. */
    private final Moving back = new Moving();
    private final Moving side = new Moving();
    private double speed;
    private double fall;
    private float yaw;
    private int gear;
    private int knocked;
    private boolean on;
    private boolean shift;
    private int figures;
    private double time;
    private double compass;
    private long ticked = Long.MIN_VALUE;
    private float partialTick;

    private Cabin() {
    }

    /** {@code car}'s, as it is {@code partialTick} into this tick; or null if it's too far off to have one. */
    public static Cabin of(CustomCar car, float partialTick) {
        Cabin cabin = ALL.get(car);
        if (cabin != null) {
            cabin.partialTick = partialTick;
        }
        return cabin;
    }

    /** Every client tick. */
    public static void tick(Minecraft minecraft) {
        long now = minecraft.level.getGameTime();
        for (CustomCar car : minecraft.level.getEntitiesOfClass(CustomCar.class, minecraft.player.getBoundingBox().inflate(NEAR))) {
            Build build = car.build();
            if (build.has(PartSlot.DASHBOARD) || build.has(PartSlot.GAUGES) || build.has(PartSlot.SHIFTER) || build.has(PartSlot.CHARM) || build.has(PartSlot.STEERING_WHEEL)) {
                ALL.computeIfAbsent(car, it -> new Cabin()).tick(car, now);
            }
        }
        ALL.values().removeIf(cabin -> now - cabin.ticked > 20 || cabin.ticked > now);
    }

    private void tick(CustomCar car, long now) {
        boolean first = now - ticked > 5;
        ticked = now;
        double pace = car.displaySpeed();
        read(car, pace, first ? 1.0F : 0.35F);
        lever(car, pace, first);
        if (first) {
            speed = pace;
            fall = car.getY() - car.yo;
            yaw = car.getYRot();
        }
        hang(car, pace);
    }

    // ---- its gauges ----

    private void read(CustomCar car, double pace, float share) {
        on = car.isEngineRunning();
        EnginePower engine = car.stats().engine;
        Double heard = EngineSounds.rpm(car);
        double revs = !on ? 0.0 : car.isElectric() || engine.redline <= 0.0 ? Math.min(1.0, car.enginePace()) : (heard != null ? heard : car.revs().rpm()) / engine.redline;
        for (String what : NEEDLES) {
            double to = !on ? 0.0 : switch (what) {
                case "speed" -> Math.abs(pace) / Math.max(0.1, car.topGear()) * 0.86;
                case "rpm" -> revs * 0.82;
                case "temp" -> (car.heat() - CustomCar.COLD) / (CustomCar.OVERHEATED - CustomCar.COLD) * 0.82;
                case "fuel" -> car.fuelFraction();
                case "oil" -> (0.3 + 0.4 * revs) * (0.25 + 0.75 * car.condition().get(Part.OIL));
                case "volts" -> 0.2 + 0.45 * car.charge() + (car.isElectric() ? 0.0 : 0.08);
                case "boost" -> engine.turbo != null ? 0.85 * car.turbo().share() : engine.supercharger != null ? 0.85 * car.blower().share() : car.build().has(PartSlot.BOOST) ? Mth.clamp((revs - 0.25) * 1.3, 0.0, 1.0) * (0.2 + 0.8 * pedal(car)) : 0.0;
                default -> car.nitrous();
            };
            // (A bit of a tremble, at the top of its revs.)
            double shake = what.equals("rpm") && revs > 0.9 ? (car.getRandom().nextDouble() - 0.5) * 0.02 : 0.0;
            needles.computeIfAbsent(what, it -> new Moving()).toward(to + shake, what.equals("rpm") ? Math.max(share, 0.6F) : share);
        }
        shift = on && revs > 0.92 && now(car) % 4 < 2;
        figures = (int) Math.round(Math.abs(pace) * CarsClientConfig.speedUnit().perBlockPerTick);
        time = (car.level().getDayTime() % 12000L + 6000L) % 12000L / 12000.0;
        compass = car.getYRot() / 360.0 + 0.5; // (north's straight ahead at 180)
    }

    private static long now(CustomCar car) {
        return car.level().getGameTime();
    }

    private static double pedal(CustomCar car) {
        return car.gearbox().byHand() ? car.gearbox().isGasDown() ? 1.0 : 0.0 : car.revs().pedal();
    }

    @Override
    public double of(String what) {
        return switch (what) {
            case "shift" -> shift ? 1.0 : 0.0;
            case "time" -> time;
            case "compass" -> compass;
            default -> {
                Moving needle = needles.get(what);
                yield needle == null ? 0.0 : needle.at(partialTick);
            }
        };
    }

    @Override
    public int figures() {
        return figures;
    }

    @Override
    public boolean isOn() {
        return on;
    }

    // ---- its shifter ----

    /** Where the lever goes for the gear it's in: round an H, or knocked back and forward, or along from park to drive. */
    private void lever(CustomCar car, double pace, boolean first) {
        Gearbox box = car.gearbox();
        boolean stick = box.gears() > 0;
        int into = box.byHand() ? box.gear() : !car.isEngineRunning() ? 0 : pace < -0.01 ? -1 : stick ? Math.max(1, car.revs().gear()) : 1;
        if (into != gear) {
            knocked = into > gear ? 4 : -4;
            gear = into;
        }
        float ahead;
        float across = 0.0F;
        if (stick && box.isSequential()) {
            ahead = knocked > 0 ? -13.0F : knocked < 0 ? 13.0F : 0.0F; // back for the next one up
        } else if (stick) {
            int at = gear < 0 ? box.gears() + 1 : gear;
            ahead = gear == 0 ? 0.0F : at % 2 == 1 ? 12.0F : -12.0F;
            int gates = box.gears() / 2 + 1;
            across = gear == 0 ? 0.0F : ((gates - 1) / 2.0F - (at - 1) / 2) * 8.0F;
        } else {
            // Park, reverse, neutral and drive.
            ahead = car.getControllingPassenger() == null ? 15.0F : gear < 0 ? 7.0F : gear == 0 ? 15.0F : -9.0F;
        }
        knocked -= Integer.signum(knocked);
        push.toward(ahead, first ? 1.0F : 0.5F);
        over.toward(across, first ? 1.0F : 0.5F);
    }

    /** How far forward the lever's pushed, in degrees. */
    public float push(float partialTick) {
        return push.at(partialTick);
    }

    /** How far over to the driver it is, in degrees. */
    public float over(float partialTick) {
        return over.at(partialTick);
    }

    // ---- what's hanging from its mirror ----

    /** It's left behind when the car sets off, goes on when it stops, and swings out of every turn. */
    private void hang(CustomCar car, double pace) {
        double ahead = pace - speed;
        double turned = Math.toRadians(Mth.wrapDegrees(car.getYRot() - yaw));
        double drop = car.getY() - car.yo;
        double jolt = drop - fall;
        Vec3 way = car.getForward();
        double slope = way.y;
        speed = pace;
        yaw = car.getYRot();
        fall = drop;
        // (Turning right, everything leans left.)
        double out = -turned * pace;
        back.swing(Math.toDegrees(Math.atan(Mth.clamp(ahead / GRAVITY, -1.2, 1.2))) - Math.toDegrees(Math.asin(slope)) + (car.isEngineRunning() ? (car.getRandom().nextDouble() - 0.5) * 1.6 : 0.0), 34.0F);
        side.swing(Math.toDegrees(Math.atan(Mth.clamp(out / GRAVITY, -1.2, 1.2))), 42.0F);
        if (Math.abs(jolt) > 0.08) {
            back.speed += (float) Mth.clamp(jolt, -0.5, 0.5) * 22.0F;
            side.speed += (float) (car.getRandom().nextDouble() - 0.5) * Math.min(0.5F, (float) Math.abs(jolt)) * 30.0F;
        }
    }

    /** How far it's swung back, in degrees. */
    public float back(float partialTick) {
        return back.at(partialTick);
    }

    /** How far it's swung to the right, in degrees. */
    public float side(float partialTick) {
        return side.at(partialTick);
    }
}
