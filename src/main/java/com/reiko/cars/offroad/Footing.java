package com.reiko.cars.offroad;

import com.reiko.cars.advancement.CarAdvancements;
import com.reiko.cars.car.CarCondition;
import com.reiko.cars.car.CarCondition.Part;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.config.CarsConfig;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * What a car's standing on, and what it can do about it: how far it's sunk into the ground ({@link Bog}), the air in its tires
 * ({@link TirePressure}), its low range and its locking differentials ({@link Drivetrain}), and climbing ledges with all of those.
 *
 * <p>The driver's own client works out how far it's in, and how it's climbing; the server keeps the rest, and lets everyone else know.
 */
public final class Footing {
    /** What its driver has switched on, and whether it's on its way up something: {@link CarEntity#gearing}. */
    public static final int LOW = 1;
    public static final int LOCK_REAR = 2;
    public static final int LOCK_FRONT = 4;
    public static final int CLIMBING = 8;
    /** What any car goes up without thinking about it, and the most anything crawls up, in blocks. */
    public static final double KERB = 1.0;
    public static final double HIGHEST = 2.05;
    /** What it takes in its stride in low range: anything more, it climbs, a little each tick. */
    private static final float STRIDE = 0.13F;
    /** The fastest it can be going for the transfer case to shift. */
    private static final double SHIFTS_AT = 0.15;
    /** How deep it has to be, and how long it has to have been stuck there, to count as stuck, or as out again. */
    private static final float DEEP = 0.14F;
    private static final int STUCK_FOR = 40;
    private static final double OUT_AFTER = 6.0;

    private final CarEntity car;
    private final Bog bog = new Bog();
    private Terrain.Spot[] on = new Terrain.Spot[0];
    private Tread tread = new Tread(0.45, 0.5, 0.45, 0.0, 1.0);

    // On whichever side works out where it goes
    /** Whether that was us last tick. */
    private boolean ours;
    private int gas;
    /** How well dug out it was, last we heard. */
    private float dugTo;
    /** Where it was standing before it started up a ledge, and whether it's hanging on the face of one. */
    private double base;
    private boolean hung;
    private int hungBy;
    private Vec3 hungAt = Vec3.ZERO;
    private boolean balked;
    private int stuckFor;
    private int hints;

    // On the server
    private int since;
    private int bogged;
    private double freed = -1.0;
    private double climbedFrom = Double.NaN;
    private double soft;

    public Footing(CarEntity car) {
        this.car = car;
    }

    // ---- what it has, and what's switched on ----

    public Drivetrain drivetrain() {
        return car.drivetrain();
    }

    private boolean is(int flag) {
        return (car.gearing() & flag) != 0;
    }

    public boolean isLow() {
        return is(LOW) && drivetrain().hasLow();
    }

    /** How far locked its differentials are, 0 to 1. */
    public double locked(boolean front) {
        return drivetrain().locked(front, car.gearing());
    }

    /** How far down it is, in blocks. */
    public double sunk() {
        return ours ? bog.sunk() : car.sunk();
    }

    /** Whether it's too far in to slide about on top of it. */
    public boolean isDeep() {
        return sunk() > 0.05;
    }

    public boolean isStuck() {
        return ours && bog.isStuck();
    }

    /** Whether its wheels are going round in it and getting nowhere, on the driver's client. */
    public boolean isSpinning() {
        return ours && (bog.isSpinning() && gas != 0 || balked);
    }

    /** Whether that's backwards. */
    public boolean spinsBack() {
        return ours && gas < 0;
    }

    public boolean isClimbing() {
        return ours ? hung : is(CLIMBING);
    }

    /** What's under each wheel, as of its last tick on whichever side drives it; empty before that. */
    public Terrain.Spot[] on() {
        return on;
    }

    /** What share of the work wheel {@code wheel} can do now, 0 to 1: what it's got to hold on to, and what its differential lets it have. For its driver to see. */
    public float works(int wheel) {
        Drivetrain drive = drivetrain();
        boolean front = wheel < 2;
        if (on.length < 4 || !(front ? drive.front() : drive.rear()).isDriven()) {
            return 0.0F;
        }
        double own = holds(wheel);
        double other = holds(wheel ^ 1);
        double lock = locked(front);
        return (float) Mth.clamp(Mth.lerp(lock, Math.min(own, other), own), 0.0, 1.0);
    }

    private double holds(int wheel) {
        return !on[wheel].wheel().touches() ? 0.0 : on[wheel].wheel().bite() / 1.2;
    }

    // ---- driving it ----

    /** Before it works out its speed: which way its driver's trying to go (1 on, -1 back, or 0), and what's under it. */
    public void before(int gas) {
        this.gas = gas;
        if (!ours) {
            ours = true;
            bog.set(car.sunk(), car.dug());
            dugTo = car.dug();
            base = car.getY();
            hung = false;
        }
        if (car.dug() > dugTo + 0.01F) {
            // Somebody with a shovel's been at it.
            bog.pack(car.dug() - dugTo);
            bog.pulled(0.08);
        }
        dugTo = car.dug();
        look();
        if (hung) {
            car.setOnGround(true);
        } else {
            base = car.getY();
        }
    }

    /** Somebody else is working out where it goes now. */
    public void elsewhere() {
        ours = hung = balked = false;
        gas = stuckFor = 0;
    }

    private void look() {
        tread = Tread.of(car);
        if (on.length != 4) {
            on = new Terrain.Spot[4];
        }
        boolean firm = !car.onGround() || car.isInWater() || car.floats();
        for (int wheel = 0; wheel < 4; wheel++) {
            on[wheel] = Terrain.under(car.level(), Terrain.at(car, Terrain.foot(car, wheel)), KERB + 0.05, 1.05, tread);
            if (firm) {
                on[wheel] = new Terrain.Spot(on[wheel].height(), on[wheel].ground(), Bog.Wheel.FIRM);
            }
        }
    }

    /** What share of its top speed, its pull and its brakes the air in its tires and the range it's in leave it. */
    public double pace() {
        return (isLow() ? 1.0 / drivetrain().low() : 1.0) * (TirePressure.has(car) ? TirePressure.pace(car.tirePressure(), isHard()) : 1.0);
    }

    public double pull() {
        return (isLow() ? drivetrain().low() : 1.0) * grip();
    }

    public double grip() {
        return TirePressure.has(car) ? TirePressure.grip(car.tirePressure(), isHard()) : 1.0;
    }

    /** And of how sharply it turns: two wheels locked together don't care to go round a corner. */
    public double turn() {
        double locks = locked(true) * 0.18 + locked(false) * 0.14;
        boolean single = car.carType().isBike() || !car.isOnTires();
        return (single ? 1.0 : 1.0 - locks * (isHard() ? 1.0 : 0.35)) * (TirePressure.has(car) ? TirePressure.turn(car.tirePressure(), isHard()) : 1.0);
    }

    /** Whether it's on a road, or something as hard as one. */
    private boolean isHard() {
        return !car.isOffRoad();
    }

    /** How it presses on the ground, and how it's driven. */
    private Bog.Car rig() {
        Drivetrain drive = drivetrain();
        double load = Math.pow(car.mass() / Math.max(0.2, tread.rubber()) / 1_658.0, 0.6);
        boolean truck = !drive.front().isDriven() && car.mass() > 4_500.0; // (most of a truck's weight is on its back axles)
        double rear = !drive.rear().isDriven() ? 0.0 : car.carType().isBike() ? 0.6 : truck ? 0.7 : 0.5;
        return new Bog.Car(load, TirePressure.has(car) ? car.tirePressure() : 1.0, drive.front().isDriven() ? 0.5 : 0.0, rear, locked(true), locked(false));
    }

    private Bog.Wheel[] wheels() {
        return new Bog.Wheel[] {on[0].wheel(), on[1].wheel(), on[2].wheel(), on[3].wheel()};
    }

    /** How fast it's going after this tick, having gone {@code speed}, when its engine and its brakes would have it at {@code wants}. */
    public double work(double speed, double wants, double grip) {
        if (isLow() && gas == 0 && Math.abs(wants) > 0.0) {
            wants = Math.copySign(Math.max(0.0, Math.abs(wants) - 0.012), wants); // (its engine holds it back)
        }
        if (car.getControllingPassenger() == null) {
            return wants;
        }
        double after = bog.tick(rig(), wheels(), speed, wants, gas, grip);
        stuckFor = bog.isStuck() && gas != 0 ? stuckFor + 1 : 0;
        if (stuckFor > STUCK_FOR) {
            hint(advice());
        }
        return after;
    }

    /** What'd do most for a driver who's stuck. */
    private Component advice() {
        Drivetrain drive = drivetrain();
        if (drive.canLock() && (car.gearing() & (LOCK_REAR | LOCK_FRONT)) == 0) {
            return Component.translatable("offroad.reikocars.stuck.lock", Component.keybind("key.reikocars.lock_diffs"));
        }
        if (drive.hasLow() && !isLow()) {
            return Component.translatable("offroad.reikocars.stuck.low", Component.keybind("key.reikocars.low_range"));
        }
        if (TirePressure.has(car) && car.tirePressure() > TirePressure.LOW) {
            return car.hasAirOnBoard() ? Component.translatable("offroad.reikocars.stuck.air", Component.keybind("key.reikocars.air_down"))
                    : Component.translatable("offroad.reikocars.stuck.gauge");
        }
        return Component.translatable("offroad.reikocars.stuck.rock");
    }

    private void hint(Component text) {
        if (hints > 0) {
            hints--;
        } else if (car.level().isClientSide && car.getControllingPassenger() instanceof Player driver) {
            hints = 80;
            driver.displayClientMessage(text, true);
        }
    }

    // ---- crawling up things ----

    /** The tallest ledge it can get up as it is, in blocks. */
    public double reach() {
        if (!isLow() || !CarsConfig.get(CarsConfig.ROCK_CRAWLING)) {
            return KERB;
        }
        Drivetrain drive = drivetrain();
        double locks = (drive.front().isDriven() ? locked(true) : 0.0) * 0.175 + (drive.rear().isDriven() ? locked(false) : 0.0) * 0.175;
        double air = TirePressure.has(car) ? 0.15 * Mth.clamp((1.0 - car.tirePressure()) / 0.45, 0.0, 1.0) : 0.0;
        return Mth.clamp(KERB + car.clearance() + locks + 0.3 * tread.rock() + air, KERB, HIGHEST);
    }

    /** How high it steps at once: hardly at all when it's crawling, as then it climbs. */
    public float stride(float otherwise) {
        return ours && isLow() && otherwise <= 1.0F && CarsConfig.get(CarsConfig.ROCK_CRAWLING) ? STRIDE : otherwise;
    }

    /** After it's worked out where it's going: {@code vy}, or what takes it up the ledge it's at. */
    public double climb(double vy) {
        balked = false;
        double stride = car.maxUpStep();
        if (stride > STRIDE + 0.01) {
            hung = false;
            return vy;
        }
        double rate = 0.17 / drivetrain().low();
        int way = gas != 0 ? gas : hungBy;
        double up = way == 0 ? 0.0 : ledge(way, reach() - (car.getY() - base));
        if (gas != 0 && up > 0.0 && (gas == hungBy || !hung)) {
            if (!hung) {
                hung = true;
                hungBy = gas;
                hungAt = car.position();
            }
            return Math.min(up, rate);
        }
        if (gas != 0 && up < 0.0 && !hung) {
            balked = true;
            hint(tooTall());
        }
        if (!hung) {
            return vy;
        }
        // On the face of it still: it holds there, or lets itself down again.
        boolean under = !car.level().noBlockCollision(car, car.getBoundingBox().move(0.0, -0.05, 0.0));
        if (under || car.position().subtract(hungAt).horizontalDistance() > 0.6) {
            hung = false;
            hungBy = 0;
            return vy;
        }
        return gas == 0 || gas == hungBy ? Math.max(vy, up > 0.0 || gas == 0 ? 0.0 : vy) : -rate * 1.4;
    }

    /** How much further up it has to go to clear what's ahead of it that way: 0 if nothing is, and -1 if it's over {@code most}, but not by much. */
    private double ledge(int way, double most) {
        double nose = Math.max(0.0, (car.length() - car.carType().width) / 2.0 - 0.4);
        Vec3 ahead = car.forward().scale(way * (0.12 + nose));
        AABB box = car.getBoundingBox().deflate(1.0E-3, 0.0, 1.0E-3);
        if (clear(box.move(ahead.x, STRIDE, ahead.z))) {
            return 0.0;
        }
        for (double up = STRIDE + 0.0625; up <= HIGHEST + STRIDE; up += 0.0625) {
            if (clear(box.move(ahead.x, up, ahead.z))) {
                return up > most + 0.07 ? -1.0 : clear(box.move(0.0, up, 0.0)) ? up : 0.0;
            }
        }
        return 0.0;
    }

    private boolean clear(AABB box) {
        return car.level().noBlockCollision(car, box);
    }

    /** What'd get it up one it can't. */
    private Component tooTall() {
        Drivetrain drive = drivetrain();
        if (drive.canLock() && ((car.gearing() & LOCK_REAR) == 0 && drive.rear().canLock() || (car.gearing() & LOCK_FRONT) == 0 && drive.front().canLock())) {
            return Component.translatable("offroad.reikocars.tall.lock", Component.keybind("key.reikocars.lock_diffs"));
        }
        return Component.translatable(TirePressure.has(car) && car.tirePressure() > 0.6F ? "offroad.reikocars.tall.air" : "offroad.reikocars.tall");
    }

    /** A winch has moved it {@code by} blocks. */
    public void pulled(double by) {
        if (by <= 0.0) {
            return;
        }
        if (ours) {
            bog.pulled(by);
        }
        if (!car.level().isClientSide) {
            car.setSunk((float) Math.max(0.0, car.sunk() - by * 0.5));
        }
    }

    // ---- the server's end of it ----

    /** From its driver's client: how far in it is, how well packed the ground is, and what it's doing about it. */
    public void told(float sunk, boolean stuck, boolean climbing) {
        car.setSunk(Mth.clamp(sunk, 0.0F, 0.6F));
        car.setGearing(climbing ? car.gearing() | CLIMBING : car.gearing() & ~CLIMBING);
        bogged = stuck ? Math.max(1, bogged) : 0;
    }

    /** Once a tick on the server, having gone {@code moved} blocks with {@code driver} at the wheel. */
    public void serverTick(@org.jetbrains.annotations.Nullable ServerPlayer driver, double moved) {
        if (ours && car.getControllingPassenger() != null) {
            told((float) bog.sunk(), bog.isStuck(), hung);
        }
        if (driver == null) {
            bogged = 0;
            freed = -1.0;
            if (car.getControllingPassenger() == null) {
                if ((car.gearing() & CLIMBING) != 0) {
                    car.setGearing(car.gearing() & ~CLIMBING);
                }
                if (car.tickCount % 20 == 0) {
                    settle();
                    bog.set(car.sunk(), car.dug());
                }
            }
            return;
        }
        if (moved > 0.0 && car.dug() > 0.0F) {
            car.setDug((float) Math.max(0.0, car.dug() - moved * 0.25));
        }
        if (bogged > 0 && ++bogged == STUCK_FOR && car.sunk() > DEEP) {
            CarAdvancements.award(driver, "stuck");
            freed = 0.0;
        }
        if (freed >= 0.0) {
            // Out of it again, and on its way, by itself.
            freed = car.sunk() > 0.05F ? 0.0 : freed + moved;
            if (freed > OUT_AFTER) {
                freed = -1.0;
                CarAdvancements.award(driver, "unstuck");
            }
        }
        climbed(driver);
        if (TirePressure.has(car)) {
            softly(driver, moved);
        }
    }

    /** Parked, it goes down where it stands, but only so far. */
    private void settle() {
        if (car.isPassenger() || car.isOnLift() || car.isStored() || !car.onGround()) {
            if (car.sunk() > 0.0F && (car.isPassenger() || car.isOnLift() || car.isStored())) {
                car.setSunk(0.0F);
            }
            return;
        }
        look();
        double to = Bog.settles(rig(), wheels());
        double most = 0.0;
        for (Terrain.Spot spot : on) {
            most += spot.wheel().touches() ? spot.wheel().depth() * 0.275 : 0.0;
        }
        float sunk = car.sunk();
        if (sunk < to) {
            car.setSunk((float) Math.min(to, sunk + 0.03));
        } else if (sunk > most + 0.001) {
            car.setSunk((float) Math.max(most, sunk - 0.1)); // (the ground's gone, or it's been moved)
        }
    }

    private void climbed(ServerPlayer driver) {
        if ((car.gearing() & CLIMBING) != 0) {
            climbedFrom = Double.isNaN(climbedFrom) ? car.yo : Math.min(climbedFrom, car.yo);
            since = 0;
        } else if (!Double.isNaN(climbedFrom) && ++since > 5) {
            CarAdvancements.reach(driver, "crawled", car.getY() - climbedFrom + 0.02);
            climbedFrom = Double.NaN;
        }
    }

    /** What going about on soft tires does to them. */
    private void softly(ServerPlayer driver, double moved) {
        float pressure = car.tirePressure();
        if (moved <= 0.0 || pressure >= 1.0F) {
            return;
        }
        double turned = Math.abs(Mth.wrapDegrees(car.getYRot() - car.yRotO));
        if (pressure < TirePressure.LOW && pressure > 0.02F && car.isOffRoad()) {
            soft += moved;
            if (soft > 100.0) {
                soft = 0.0;
                CarAdvancements.award(driver, "aired_down");
            }
        }
        if (pressure > 0.02F && pressure < TirePressure.SLIPS_OFF && !TirePressure.isBolted(car)) {
            // It's the sideways pull that does it: hard round a corner, faster than anyone should on tires like that.
            double pulls = moved * turned * (1.0 - pressure / TirePressure.SLIPS_OFF);
            if (pulls > 0.35 && car.getRandom().nextFloat() < pulls * 0.04) {
                car.setTirePressure(TirePressure.FLAT);
                car.level().playSound(null, car.getX(), car.getY(), car.getZ(), ModSounds.HOP.get(), SoundSource.NEUTRAL, 1.2F, 0.7F);
                car.level().playSound(null, car.getX(), car.getY(), car.getZ(), ModSounds.AIR_OUT.get(), SoundSource.NEUTRAL, 1.2F, 0.8F);
                driver.displayClientMessage(Component.translatable("offroad.reikocars.off_the_rim"), true);
                CarAdvancements.award(driver, "off_the_rim");
            }
        } else if (pressure <= 0.02F) {
            CarCondition worn = car.condition();
            car.setCondition(worn.with(Part.TIRES, (float) Math.max(0.02, worn.tires() - moved * 0.0004 * CarsConfig.get(CarsConfig.WEAR))));
        }
    }

    /** How much sooner its tires wear out as they are: soft, or dragged round corners by a locked axle. */
    public double wear() {
        double locks = car.isOnTires() && !car.carType().isBike() ? 0.4 * (locked(true) + locked(false)) : 0.0;
        return (TirePressure.has(car) ? TirePressure.wear(car.tirePressure(), isHard()) : 1.0) * (isHard() ? 1.0 + locks : 1.0);
    }

    // ---- what its driver does with it ----

    /** In and out of low range. */
    public void shiftRange(ServerPlayer driver) {
        if (!drivetrain().hasLow()) {
            driver.displayClientMessage(Component.translatable("offroad.reikocars.no_low"), true);
            return;
        }
        if (car.pace() > SHIFTS_AT) {
            driver.displayClientMessage(Component.translatable("offroad.reikocars.too_fast"), true);
            car.level().playSound(null, car.getX(), car.getY(), car.getZ(), ModSounds.GEAR_GRIND.get(), SoundSource.NEUTRAL, 0.6F, 0.8F);
            return;
        }
        boolean low = (car.gearing() & LOW) == 0;
        car.setGearing(low ? car.gearing() | LOW : car.gearing() & ~LOW);
        clunk(0.75F);
        driver.displayClientMessage(Component.translatable(low ? "offroad.reikocars.low_on" : "offroad.reikocars.low_off"), true);
    }

    /** Locks the back differential, then the front one too, and then lets them both go: those that lock. */
    public void lock(ServerPlayer driver) {
        Drivetrain drive = drivetrain();
        if (!drive.canLock()) {
            driver.displayClientMessage(Component.translatable(drive.rear() == Drivetrain.Diff.WELDED || drive.front() == Drivetrain.Diff.WELDED
                    ? "offroad.reikocars.welded" : "offroad.reikocars.no_lockers"), true);
            return;
        }
        int now = car.gearing();
        int next;
        if (drive.rear().canLock() && (now & LOCK_REAR) == 0) {
            next = now | LOCK_REAR;
        } else if (drive.front().canLock() && (now & LOCK_FRONT) == 0) {
            next = now | LOCK_FRONT;
        } else {
            next = now & ~(LOCK_REAR | LOCK_FRONT);
        }
        car.setGearing(next);
        clunk(1.1F);
        boolean rear = (next & LOCK_REAR) != 0;
        boolean front = (next & LOCK_FRONT) != 0;
        driver.displayClientMessage(Component.translatable(rear && front ? "offroad.reikocars.locked_both" : rear ? "offroad.reikocars.locked_rear"
                : front ? "offroad.reikocars.locked_front" : "offroad.reikocars.unlocked"), true);
    }

    private void clunk(float pitch) {
        car.level().playSound(null, car.getX(), car.getY(), car.getZ(), ModSounds.GEAR_SHIFT.get(), SoundSource.NEUTRAL, 0.8F, pitch);
    }

    /** Lets {@code by} of the right amount of air into its tires, or out of them; false if they're as hard or as soft as they go. */
    public boolean air(float by) {
        float before = car.tirePressure();
        float after = Mth.clamp(before + by, 0.1F, TirePressure.HARDEST);
        if (before < 0.1F && by > 0.0F) {
            after = before + by; // back onto its rim, first
        }
        if (Math.abs(after - before) < 1.0E-4F) {
            return false;
        }
        car.setTirePressure(after);
        if (car.tickCount % 4 == 0 || by > 0.0F) {
            car.level().playSound(null, car.getX(), car.getY(), car.getZ(), by < 0.0F ? ModSounds.AIR_OUT.get() : ModSounds.AIR_UP.get(), SoundSource.NEUTRAL, 0.5F, 1.0F);
        }
        return true;
    }

    /** Its driver's own air switches: out quickly, and back in as fast as a little compressor under the hood manages. */
    public void airFromWheel(ServerPlayer driver, boolean in) {
        if (!TirePressure.has(car) || !car.hasAirOnBoard()) {
            driver.displayClientMessage(Component.translatable("offroad.reikocars.no_air"), true);
            return;
        }
        air(in ? 0.0075F : -0.015F);
        driver.displayClientMessage(Recovery.reading(car), true);
    }

    /** Somebody's dug it out some with a shovel. */
    public void dig() {
        car.setSunk(Math.max(0.0F, car.sunk() - 0.04F));
        car.setDug(Math.min(1.0F, car.dug() + 0.15F));
        car.level().playSound(null, car.getX(), car.getY(), car.getZ(), SoundEvents.MUD_BREAK, SoundSource.PLAYERS, 1.0F, 0.8F);
    }
}
