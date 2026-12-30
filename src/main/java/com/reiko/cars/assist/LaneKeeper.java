package com.reiko.cars.assist;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.custom.CustomCar;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The camera behind the windshield that watches the lines. The plain one says so when the car drifts over one with no signal on; the better
 * one steers as well, down the middle of its lane, whenever its driver's hands are off the wheel, and goes over into the next one for a turn
 * signal. It's worked out where the car's driven from.
 */
public final class LaneKeeper {
    /** What a lane camera can do: its "lanes" stat. */
    public static final int WARNS = 1;
    public static final int KEEPS = 2;

    /** What it's doing. */
    public enum Doing {
        OFF, LOOKING, WATCHING, STEERING, CHANGING
    }

    /** Slower than these it neither steers nor says anything. */
    private static final double CREEPING = 0.1;
    private static final double WARNS_FROM = 0.35;
    /** How far off the way the lane runs it can be pointed and still take hold of it, as a cosine. */
    private static final double CATCHES = Math.cos(Math.toRadians(28.0));
    /** How long it keeps on with nothing to see before it says so, in ticks. */
    private static final int PATIENCE = 16;

    private final CustomCar car;
    private boolean on = true;
    private Doing doing = Doing.LOOKING;
    @Nullable
    private Lane lane;
    private int lost;
    /** How far over to the left the lane it's changing to is; 0 if it isn't. */
    private double aside;
    private boolean toldCant;
    private float turning;
    /** Ticks it's been properly inside its lane; and how near the lines were a tick ago. */
    private int inside;
    private double wasLeft = 99.0;
    private double wasRight = 99.0;

    LaneKeeper(CustomCar car) {
        this.car = car;
    }

    public int kind() {
        return (int) car.assists().stat(CarAssists.LANES, "lanes");
    }

    public boolean isOn() {
        return on && kind() > 0;
    }

    public Doing doing() {
        return isOn() ? doing : Doing.OFF;
    }

    /** The lane it makes out, or null. */
    @Nullable
    public Lane lane() {
        return lane;
    }

    /** Its key. */
    public void toggle() {
        if (kind() == 0) {
            return;
        }
        on = !on;
        reset();
        car.assists().note(on ? Note.LANE_ON : Note.LANE_OFF);
    }

    void setOn(boolean on) {
        this.on = on;
    }

    private void reset() {
        doing = Doing.LOOKING;
        lost = 0;
        aside = 0.0;
        turning = 0.0F;
        inside = 0;
    }

    /** Before it's worked out where the car goes. */
    void look(@Nullable Lane seen, double speed) {
        lane = seen;
        if (!isOn() || car.assists().cantHelp() != null || car.afloat().isAfloat() || speed < CREEPING) {
            if (doing != Doing.LOOKING) {
                reset();
            }
            return;
        }
        warn(speed);
        if (kind() < KEEPS) {
            doing = lane != null && lane.isPainted() ? Doing.WATCHING : Doing.LOOKING;
            return;
        }
        byte signal = car.signal();
        boolean wantsOver = signal == CarSignals.LEFT || signal == CarSignals.RIGHT;
        if (doing == Doing.CHANGING) {
            change(wantsOver);
            return;
        }
        if (!wantsOver) {
            toldCant = false;
        } else if (lane != null && (signal == CarSignals.LEFT ? lane.left : lane.right) == Lane.Side.DASHES) {
            begin(signal == CarSignals.LEFT ? 1.0 : -1.0);
            return;
        } else {
            doing = Doing.LOOKING; // they're turning off: it's theirs to steer
            turning = 0.0F;
            return;
        }
        if (lane != null && car.forward().dot(lane.along) > CATCHES) {
            doing = Doing.STEERING;
            lost = 0;
        } else if (doing == Doing.STEERING && ++lost > PATIENCE) {
            car.assists().note(Note.LANE_LOST);
            reset();
        }
    }

    /** Whether there's room in the lane on that side: nobody in it alongside, nor about to be. */
    private boolean isClear(double side, double width) {
        Vec3 out = Lane.leftOf(car.forward()).scale(side);
        for (Entity entity : car.level().getEntities(car, car.getBoundingBox().inflate(26.0, 2.0, 26.0), entity -> entity instanceof CarEntity && Ahead.matters(car, entity))) {
            Vec3 to = entity.position().subtract(car.position());
            double over = to.dot(out);
            double along = to.dot(car.forward());
            if (over < width * 0.4 || over > width * 1.6) {
                continue;
            }
            double closing = entity.position().subtract(entity.xo, entity.yo, entity.zo).dot(car.forward()) - car.speedNow();
            double room = (car.length() + ((CarEntity) entity).length()) / 2.0 + 1.5;
            double after = along + closing * 55.0; // where it'll be next to it by the time it's over there
            if (Math.min(Math.abs(along), Math.abs(after)) < room || along > 0.0 != after > 0.0) {
                return false;
            }
        }
        return true;
    }

    private void begin(double side) {
        double width = Mth.clamp(lane.toLeft + lane.toRight, 2.4, 5.0);
        Lane next = Lane.find(car.level(), car.position(), car.forward(), 10.0, side * width);
        if (next == null || !next.isSeen() || !isClear(side, width)) {
            if (!toldCant) {
                toldCant = true;
                car.assists().note(Note.CANT_CHANGE);
            }
            doing = Doing.STEERING; // (it stays where it is till there's room)
            return;
        }
        aside = side * width;
        doing = Doing.CHANGING;
        lost = 0;
    }

    private void change(boolean wantsOver) {
        Lane next = Lane.find(car.level(), car.position(), car.forward(), 8.0 + car.speedNow() * 26.0, aside);
        if (next == null || !wantsOver && Math.abs(aside) > 1.6) {
            if (next != null || ++lost > PATIENCE) {
                doing = Doing.STEERING; // they've thought better of it
                aside = 0.0;
            }
            return;
        }
        lost = 0;
        lane = next;
        Vec3 to = next.steps.getFirst().at().subtract(car.position());
        aside = to.dot(Lane.leftOf(car.forward()));
        if (Math.abs(aside) < 0.45) {
            doing = Doing.STEERING;
            aside = 0.0;
            car.assists().note(Note.CHANGED_LANES);
        }
    }

    /** Says so as a side of it goes over a line, unless its driver's signalled that they mean it. */
    private void warn(double speed) {
        double half = car.carType().width / 2.0 - 0.1;
        if (lane == null || !lane.isPainted() || !lane.isSeen()) {
            inside = 0;
            return;
        }
        boolean overLeft = lane.toLeft < half && (lane.left == Lane.Side.LINE || lane.left == Lane.Side.DASHES);
        boolean overRight = lane.toRight < half && (lane.right == Lane.Side.LINE || lane.right == Lane.Side.DASHES);
        if (!overLeft && !overRight) {
            inside++;
        } else {
            boolean left = overLeft && (!overRight || lane.toLeft < lane.toRight);
            boolean nearing = left ? lane.toLeft < wasLeft : lane.toRight < wasRight;
            if (inside >= 8 && nearing && speed > WARNS_FROM && doing != Doing.CHANGING && car.signal() != (left ? CarSignals.LEFT : CarSignals.RIGHT)) {
                car.assists().note(left ? Note.CROSSED_LEFT : Note.CROSSED_RIGHT);
            }
            inside = 0;
        }
        wasLeft = lane.toLeft;
        wasRight = lane.toRight;
    }

    /** How fast it could take the bends coming up, if it's what's steering. */
    double bendLimit(double speed) {
        if (doing != Doing.STEERING || lane == null) {
            return Double.MAX_VALUE;
        }
        double bend = lane.bend(1.0, 5.0 + speed * 26.0);
        return bend < 0.03 ? Double.MAX_VALUE : Math.max(0.16, 0.5 * car.turnRate() / (bend * Mth.RAD_TO_DEG));
    }

    /** How far it turns this tick, in degrees to the left, when {@code most} is all it could; NaN if it's leaving that to its driver. */
    float steer(double speed, float most) {
        if (doing != Doing.STEERING && doing != Doing.CHANGING || lane == null || speed < CREEPING) {
            turning = 0.0F;
            return Float.NaN;
        }
        double far = Mth.clamp(2.4 + speed * 9.0, 3.2, 13.0) * (doing == Doing.CHANGING ? 1.7 : 1.0); // (no hurry)
        Vec3 to = lane.ahead(far).subtract(car.position()).multiply(1.0, 0.0, 1.0);
        Vec3 forward = car.forward();
        double away = to.length();
        if (away < 0.5 || to.dot(forward) <= 0.0) {
            return Float.NaN;
        }
        double sine = to.dot(Lane.leftOf(forward)) / away;
        float want = (float) (2.0 * sine / away * speed * Mth.RAD_TO_DEG);
        turning += Mth.clamp(Mth.clamp(want, -most * 0.8F, most * 0.8F) - turning, -0.5F, 0.5F);
        return turning;
    }
}
