package com.reiko.cars.custom;

import com.reiko.cars.car.Headlights;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.network.CarActionPayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.weather.RoadWeather;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What's open on a car: its doors, a convertible's top, headlights that hide and an active wing. The server says which are (one bit each,
 * see {@link CustomCar}), by what people do and, for the headlights and the wing, by itself; clients take them there bit by bit.
 *
 * <p>Doors that nobody's opened open and shut by themselves for whoever's getting in or out.
 */
public final class OpenState implements Leaf.Openings {
    /** A wing comes up at this many blocks a tick, and goes down again below the other; and one stands on end to brake above the last. */
    public static final double WING_UP = 0.75;
    public static final double WING_DOWN = 0.45;
    private static final double AIR_BRAKE = 0.55;
    /** A top only moves with the car going slower than this, and doors don't stay open above it. */
    public static final double SLOW = 0.3;
    /** What moving a top takes out of the battery, and what headlights and wings do. */
    private static final double TOP_DRAWS = 6.0;
    private static final double DRAWS = 0.5;
    /** Set in the car's flags when the driver's had a hand on the wing's switch: it stays up. */
    static final int WING_HELD = 1 << 12;
    /** The hood's up. (Those before it have a bit each by where they come in the list.) */
    private static final int HOOD_UP = 1 << 16;
    /** Counts winks, so clients see each one: two bits. */
    private static final int WINK = 1 << 13;

    private final CustomCar car;

    // On the server: what the driver's switched the headlights to, if they have, and whether it was running when they did.
    @Nullable
    private Boolean lights;
    private boolean ran;
    private boolean dark;
    private boolean shown;
    /** Ticks for which its door's still held open at a stop. */
    private int holding;
    private static final int AT_A_STOP = 80;
    /** How fast it's going, with the bumps smoothed out. */
    private double pace;

    // On a client.
    private final float[] now = new float[Opens.ALL.length];
    private final float[] before = new float[Opens.ALL.length];
    private boolean seen;
    /** Ticks for which each door's held open for somebody. */
    private final int[] passing = new int[4];
    /** Ticks for which its stop arm stays out, and its warning lights go on flashing. */
    private int boarding;
    private int lingering;
    private static final int LINGERS = 40;
    private final java.util.Map<Entity, Opens> seated = new java.util.HashMap<>();
    private int winks;
    private int winking;
    /** On the driver's client: how long it's been braking hard, and whether it's asked for the wing to stand on end. */
    private int braking;
    private boolean flapping;

    OpenState(CustomCar car) {
        this.car = car;
    }

    /** Whether there's {@code what} on the car to open. */
    public boolean has(Opens what) {
        Build build = car.build();
        return !car.carType().isLittle() && switch (what) {
            case DOOR_FL, DOOR_FR -> build.has(PartSlot.DOORS.get(what.ordinal()));
            case DOOR_RL, DOOR_RR -> build.has(PartSlot.DOORS.get(what.ordinal())) && !car.frame().rearType.isBusFrame(); // (that's a bus's whole side)
            case TOP -> build.has(PartSlot.ROOF) && (opens(build.part(PartSlot.ROOF)) || build.get(PartSlot.ROOF).glazing() != null && build.get(PartSlot.ROOF).glazing().opens());
            case LIGHT_L, LIGHT_R -> build.has(PartSlot.HEADLIGHTS) && opens(build.part(PartSlot.HEADLIGHTS));
            case WING, FLAP -> build.has(PartSlot.SPOILER) && opens(build.part(PartSlot.SPOILER));
            case TRUNK -> build.has(PartSlot.SUBWOOFER) || hasBackDoor() || build.has(PartSlot.PUMPS) || build.has(PartSlot.DRAWERS);
            case CONES, ENGINE -> false; // (they go with the music, and with the revs: see CustomCarRenderer)
            case STOP_ARM -> build.has(PartSlot.STOP_ARM);
            case HOOD -> build.has(PartSlot.HOOD) && opens(build.part(PartSlot.HOOD));
            case BELT, PLUGS -> false; // (nobody opens those: see of)
            case HATCH -> build.has(PartSlot.COUNTER);
            case AWNING -> build.has(PartSlot.AWNING);
            case TENT -> Tents.on(build) != null;
            case DRAWERS -> build.has(PartSlot.DRAWERS);
            case HITCH, FRONT_TOOL, DECK, AUGER, REEL, RAIN_CAP, IMPLEMENT, WINGS, WORKS, GAPE,
                    LOCKERS, PULLS, BENCH, MAST, SPIN, CRANE_TURN, CRANE_LIFT, CRANE_ELBOW, CRANE_REACH, CRANE_LEGS -> false; // (nobody opens those by hand: see of)
        };
    }

    /** Whether there's any point in opening it at the back: there's a home in there to look into, or a lid somebody's made to show off. */
    public boolean hasBackDoor() {
        return car.build().has(PartSlot.TRUNK_LID) || Room.isLivedIn(car.build()) && car.build().part(PartSlot.REAR_BODY).stat("opens") > 0.0F;
    }

    /** Whether {@code part} is one that opens or moves by itself. */
    public static boolean opens(CustomPart part) {
        return switch (part.kind()) {
            case DOOR -> !part.isBike();
            case ROOF -> part.isConvertible() || part.stat("slides") > 0.0F;
            case HEADLIGHTS -> part.stat("pops") > 0.0F || part.stat("shutters") > 0.0F;
            case SPOILER -> part.stat("active") > 0.0F;
            case HOOD -> !part.isBike() && !part.is("hood_cutout"); // (with an engine standing up through it, there's no call to)
            case TRUNK_LID -> true;
            default -> false;
        };
    }

    /** Whether it's open, or on its way there. */
    public boolean isOpen(Opens what) {
        return switch (what) {
            // (Whatever's shut behind a drawer waits till that's in.)
            case TRUNK -> car.isShowing() || isFlagged(what) || car.trip().isDrawn() || car.level().isClientSide && now[Opens.DRAWERS.ordinal()] > 0.3F;
            case STOP_ARM -> isBoarding();
            case HATCH -> car.home().isServing();
            case AWNING -> car.home().isCamped();
            case TENT -> car.trip().isPitched();
            case DRAWERS -> car.trip().isDrawn();
            default -> isFlagged(what);
        } && has(what);
    }

    /** Whether it's down as open in the car's own flags, which have a bit for everything that isn't open because of something else. */
    private boolean isFlagged(Opens what) {
        return (car.openFlags() & bit(what)) != 0;
    }

    private static int bit(Opens what) {
        return switch (what) {
            case HOOD -> HOOD_UP;
            case STOP_ARM, ENGINE, BELT, PLUGS, HATCH, AWNING, TENT, DRAWERS, HITCH, FRONT_TOOL, DECK, AUGER, REEL, RAIN_CAP, IMPLEMENT, WINGS, WORKS, GAPE,
                    LOCKERS, PULLS, BENCH, MAST, SPIN, CRANE_TURN, CRANE_LIFT, CRANE_ELBOW, CRANE_REACH, CRANE_LEGS -> 0;
            default -> 1 << what.ordinal();
        };
    }

    private void set(Opens what, boolean open) {
        int bit = bit(what);
        car.setOpenFlags(open ? car.openFlags() | bit : car.openFlags() & ~bit);
    }

    /** How far open it is: where it's got to, on a client. */
    @Override
    public float of(Opens what) {
        return what.isShop() ? car.workshop().of(what, 1.0F) : what.isFarm() ? car.gear().of(what, 1.0F) : isEnginePart(what) ? gone(what) : car.level().isClientSide ? now[what.ordinal()] : isOpen(what) ? 1.0F : 0.0F;
    }

    public float of(Opens what, float partialTick) {
        return what.isShop() ? car.workshop().of(what, partialTick) : what.isFarm() ? car.gear().of(what, partialTick) : what == Opens.ENGINE ? car.engineRock().lean(partialTick) : isEnginePart(what) ? gone(what) : Mth.lerp(partialTick, before[what.ordinal()], now[what.ordinal()]);
    }

    private static boolean isEnginePart(Opens what) {
        return what == Opens.BELT || what == Opens.PLUGS;
    }

    private float gone(Opens what) {
        return what == Opens.PLUGS || car.symptoms().beltGone ? 1.0F : 0.0F;
    }

    /** Whether there's a wing that's held up all the time. */
    public boolean isWingHeld() {
        return (car.openFlags() & WING_HELD) != 0;
    }

    // ---- somebody opens or shuts something, on the server ----

    /** Somebody's hand on what's in {@code slot}, from outside. */
    void use(ServerPlayer player, PartSlot slot) {
        Opens door = Opens.door(slot);
        if (door != null) {
            swing(player, door);
        } else {
            switch (slot) {
                case ROOF -> moveTop(player);
                case HEADLIGHTS -> switchLights(player);
                case SPOILER -> switchWing(player);
                case HOOD -> hood(!isOpen(Opens.HOOD));
                case REAR_BODY, TRUNK_LID -> openBack(player);
                default -> {
                }
            }
        }
    }

    /** The driver's door, or the {@code top}, from afar, by a button on its key; false if there isn't one that opens. */
    public boolean byKey(ServerPlayer player, boolean top) {
        if (!has(top ? Opens.TOP : Opens.DOOR_FL)) {
            return false;
        }
        if (top) {
            moveTop(player);
        } else {
            swing(player, Opens.DOOR_FL);
        }
        return true;
    }

    /** The door at the back, the same way. */
    public void backByKey(ServerPlayer player) {
        openBack(player);
    }

    /** Somebody lifts the hood, or lets it down. */
    public void hood(boolean up) {
        if (has(Opens.HOOD) && up != isOpen(Opens.HOOD) && !(up && car.isMoving())) {
            set(Opens.HOOD, up);
            noise(PartSlot.HOOD, up ? ModSounds.DOOR_OPEN.get() : ModSounds.DOOR_SHUT.get(), 0.8F, 0.8F);
        }
    }

    private void openBack(ServerPlayer player) {
        if (!hasBackDoor()) {
            return;
        }
        boolean open = !isFlagged(Opens.TRUNK);
        if (open && car.roadSpeed() > SLOW) {
            say(player, "custom.reikocars.door_moving");
            return;
        }
        set(Opens.TRUNK, open);
        noise(PartSlot.REAR_BODY, open ? ModSounds.DOOR_OPEN.get() : ModSounds.DOOR_SHUT.get(), 0.8F, 0.85F);
    }

    /** The door by {@code player}'s own seat; or for a bus's driver, the one everyone else gets on by. */
    public void door(ServerPlayer player) {
        int seat = car.seatOf(player);
        Opens door = seat == 0 && isBus() && has(Opens.DOOR_FR) ? Opens.DOOR_FR : door(seat);
        if (door != null) {
            swing(player, door);
        }
    }

    /** One of the driver's switches: for the top, the headlights or the wing. */
    public void key(ServerPlayer player, Opens what) {
        if (car.getControllingPassenger() == player) {
            switch (what) {
                case TOP -> moveTop(player);
                case WING -> switchWing(player);
                default -> switchLights(player);
            }
        }
    }

    private void swing(ServerPlayer player, Opens door) {
        if (!has(door)) {
            return;
        }
        boolean open = !isOpen(door);
        if (open && car.roadSpeed() > SLOW) {
            say(player, "custom.reikocars.door_moving");
            return;
        }
        set(door, open);
        noise(PartSlot.DOORS.get(door.ordinal()), open ? ModSounds.DOOR_OPEN.get() : ModSounds.DOOR_SHUT.get(), 0.7F, 1.0F);
        CustomPart hinges = car.build().part(PartSlot.DOOR_HINGES);
        if (open && hinges != null && hinges.stat("swing") < Leaves.COACH) {
            com.reiko.cars.advancement.CarAdvancements.award(player, "doors_up");
        }
    }

    /** Whether any of its doors is open. */
    public boolean anyDoor() {
        return (car.openFlags() & 15) != 0;
    }

    /**
     * Something wired to a switch opens {@code what}, or shuts it: doors, a top, headlights that hide or a wing. (The current for it is the
     * circuit's to find.) Nothing happens if it's going too fast for that.
     */
    public void motor(Opens what, boolean open) {
        if (!has(what)) {
            return;
        }
        switch (what) {
            case TOP -> {
                CustomPart top = car.build().part(PartSlot.ROOF);
                if (isOpen(what) != open && !(top.isConvertible() && car.roadSpeed() > SLOW)) {
                    set(what, open);
                    noise(PartSlot.ROOF, top.isConvertible() ? ModSounds.TOP_MOTOR.get() : ModSounds.SERVO.get(), 0.7F, open ? 1.0F : 1.05F);
                }
            }
            case LIGHT_L, LIGHT_R -> {
                lights = open;
                ran = car.isEngineRunning();
                moveLights(open);
            }
            case WING -> {
                car.setOpenFlags(open ? car.openFlags() | WING_HELD : car.openFlags() & ~WING_HELD);
                moveWing(open || pace > WING_UP);
            }
            case DOOR_FL, DOOR_FR, DOOR_RL, DOOR_RR -> {
                if (isOpen(what) != open && !(open && car.roadSpeed() > SLOW)) {
                    set(what, open);
                    noise(PartSlot.DOORS.get(what.ordinal()), open ? ModSounds.DOOR_POP.get() : ModSounds.DOOR_SHUT.get(), 0.7F, 1.0F);
                }
            }
            default -> {
            }
        }
    }

    private boolean isBus() {
        return car.carType().isBusFrame();
    }

    /** Whether people are getting on or off, or could: a door's open that they'd do it by. On a client, for a little while after, too. */
    public boolean isBoarding() {
        if (car.level().isClientSide && boarding > 0) {
            return true;
        }
        for (int door = 0; door < 4; door++) {
            if (isWayOn(door) && (isOpen(Opens.ALL[door]) || car.level().isClientSide && passing[door] > 0)) {
                return true;
            }
        }
        return false;
    }

    /** On a bus, only the one door counts: the driver's getting in by the other is nobody's business. */
    private boolean isWayOn(int door) {
        return !isBus() || door == Opens.DOOR_FR.ordinal();
    }

    /** Holds a bus's door open for whoever's getting on and off at a stop. */
    void letOn() {
        if (has(Opens.DOOR_FR)) {
            if (!isOpen(Opens.DOOR_FR)) {
                set(Opens.DOOR_FR, true);
                noise(PartSlot.DOOR_FR, ModSounds.DOOR_OPEN.get(), 0.7F, 0.9F);
            }
            holding = AT_A_STOP;
        }
    }

    private void moveTop(ServerPlayer player) {
        if (!has(Opens.TOP)) {
            return;
        }
        CustomPart top = car.build().part(PartSlot.ROOF);
        if (top.isConvertible() && car.roadSpeed() > SLOW) {
            say(player, "custom.reikocars.top_moving");
            return;
        }
        if (!draw(top.isConvertible() ? TOP_DRAWS : DRAWS)) {
            say(player, "custom.reikocars.flat_battery");
            return;
        }
        boolean open = !isOpen(Opens.TOP);
        set(Opens.TOP, open);
        noise(PartSlot.ROOF, top.isConvertible() ? ModSounds.TOP_MOTOR.get() : ModSounds.SERVO.get(), 0.7F, open ? 1.0F : 1.05F);
    }

    /** Up if they were down, and down if they were up; until the engine's next started or stopped, they stay so. Quickly again, and one winks. */
    private void switchLights(ServerPlayer player) {
        if (!has(Opens.LIGHT_L)) {
            return;
        }
        if (!draw(DRAWS)) {
            say(player, "custom.reikocars.flat_battery");
            return;
        }
        lights = !isOpen(Opens.LIGHT_L);
        ran = car.isEngineRunning();
        moveLights(lights);
    }

    /** One headlight goes down and up again (or up and down), at somebody. */
    public void wink(ServerPlayer player) {
        if (has(Opens.LIGHT_L) && car.getControllingPassenger() == player && draw(DRAWS)) {
            car.setOpenFlags(car.openFlags() & ~(3 * WINK) | (car.openFlags() / WINK + 1 & 3) * WINK);
            noise(PartSlot.HEADLIGHTS, ModSounds.SERVO.get(), 0.4F, 1.5F);
            com.reiko.cars.advancement.CarAdvancements.award(player, "wink");
        }
    }

    private void moveLights(boolean up) {
        if (up != isOpen(Opens.LIGHT_L)) {
            set(Opens.LIGHT_L, up);
            set(Opens.LIGHT_R, up);
            noise(PartSlot.HEADLIGHTS, ModSounds.SERVO.get(), 0.4F, up ? 1.3F : 1.2F);
        }
    }

    /** By itself, or up all the time. */
    private void switchWing(ServerPlayer player) {
        if (!has(Opens.WING)) {
            return;
        }
        if (!draw(DRAWS)) {
            say(player, "custom.reikocars.flat_battery");
            return;
        }
        boolean held = !isWingHeld();
        car.setOpenFlags(held ? car.openFlags() | WING_HELD : car.openFlags() & ~WING_HELD);
        moveWing(held || pace > WING_UP);
        say(player, held ? "custom.reikocars.wing_held" : "custom.reikocars.wing_auto");
    }

    private void moveWing(boolean up) {
        if (up != isOpen(Opens.WING)) {
            set(Opens.WING, up);
            noise(PartSlot.SPOILER, ModSounds.SERVO.get(), 0.4F, up ? 0.9F : 0.85F);
        }
    }

    private boolean draw(double current) {
        return car.draw(current);
    }

    private static void say(ServerPlayer player, String key) {
        player.displayClientMessage(Component.translatable(key), true);
    }

    private void noise(PartSlot slot, SoundEvent sound, float volume, float pitch) {
        Vec3 at = car.partPosition(slot);
        car.level().playSound(null, at.x, at.y, at.z, sound, SoundSource.NEUTRAL, volume, pitch);
    }

    /** Something's come off, or gone on: what's no longer there isn't open. */
    void fit() {
        for (Opens what : Opens.ALL) {
            if (isFlagged(what) && !has(what)) {
                set(what, false);
            }
        }
        if (!has(Opens.WING) && isWingHeld()) {
            car.setOpenFlags(car.openFlags() & ~WING_HELD);
        }
    }

    // ---- by itself, on the server ----

    /** A tick in which it's gone {@code blocks}. */
    void tick(double blocks) {
        if (holding > 0 && --holding == 0 && isOpen(Opens.DOOR_FR)) {
            set(Opens.DOOR_FR, false);
            noise(PartSlot.DOOR_FR, ModSounds.DOOR_SHUT.get(), 0.7F, 0.9F);
        }
        if (blocks > 0.05) {
            hood(false); // (nobody drives far without seeing where they're going)
        }
        if (blocks > SLOW) {
            for (int door = 0; door < 4; door++) { // the wind shuts them
                if (isOpen(Opens.ALL[door])) {
                    set(Opens.ALL[door], false);
                    noise(PartSlot.DOORS.get(door), ModSounds.DOOR_SHUT.get(), 0.8F, 0.95F);
                }
            }
            if (isFlagged(Opens.TRUNK)) {
                set(Opens.TRUNK, false);
                noise(PartSlot.REAR_BODY, ModSounds.DOOR_SHUT.get(), 0.8F, 0.85F);
            }
        }
        if (car.tickCount % 5 == 0 && has(Opens.LIGHT_L)) {
            boolean running = car.isEngineRunning();
            if (running != ran) {
                lights = null;
                ran = running;
            }
            dark = Headlights.isDark(car.level(), car.blockPosition().above(), dark);
            moveLights(lights != null ? lights : running && (dark || RoadWeather.wantsLights(car)));
        }
        // (Smoothed out: what a driver's client says it did can come two ticks at a time.)
        pace += (blocks - pace) * 0.35;
        if (has(Opens.WING) && !shown) {
            boolean up = isOpen(Opens.WING);
            if (!isWingHeld() && (up ? pace < WING_DOWN && car.tickCount % 20 == 0 : pace > WING_UP)) {
                moveWing(!up);
            }
            if (isOpen(Opens.FLAP) && (!isOpen(Opens.WING) || car.getControllingPassenger() == null)) {
                set(Opens.FLAP, false);
            }
        }
    }

    /** The driver's braking hard, or not any more. */
    public void flap(ServerPlayer player, boolean up) {
        if (car.getControllingPassenger() == player && isOpen(Opens.FLAP) != up && (!up || isOpen(Opens.WING))) {
            set(Opens.FLAP, up);
        }
    }

    // ---- what comes of it ----

    /** Whether the headlights are out where they light the road. */
    boolean isLightUp() {
        return !has(Opens.LIGHT_L) || isOpen(Opens.LIGHT_L);
    }

    /** Whether there's nothing over the seats right now. */
    boolean isTopDown() {
        CustomPart roof = car.build().part(PartSlot.ROOF);
        return roof != null && roof.isConvertible() ? isOpen(Opens.TOP) : !car.build().isCovered();
    }

    /** How much of its downforce it has with its wing where that is: down on the trunk, it does next to nothing. */
    double press(double downforce) {
        if (!has(Opens.WING) || isOpen(Opens.WING)) {
            return downforce;
        }
        return downforce - 0.75 * car.build().part(PartSlot.SPOILER).stat("press");
    }

    /** What a wing on end adds to the brakes, going {@code speed}. */
    double brakes(double speed) {
        return isOpen(Opens.FLAP) ? 0.3 * Math.min(1.0, speed * speed) : 0.0;
    }

    // ---- moving, on a client ----

    /** The driver's brakes just took {@code lost} off its speed. */
    void braked(double lost) {
        if (lost > 0.45 * car.stats().braking) {
            braking = Math.min(braking + 2, 9);
        }
    }

    /** Slowing down hard, a wing that's up stands on end. Only the driver's client knows how hard. */
    private void brakeWithWing() {
        braking = Math.max(0, braking - 1);
        boolean up = braking >= 4 && isOpen(Opens.WING) && Math.abs(car.displaySpeed()) > (flapping ? SLOW * 0.5 : AIR_BRAKE);
        if (up != flapping) {
            flapping = up;
            PacketDistributor.sendToServer(new CarActionPayload(up ? CarActionPayload.FLAP_UP : CarActionPayload.FLAP_DOWN));
        }
    }

    void clientTick() {
        passBy();
        if (car.isControlledByLocalInstance() && car.getControllingPassenger() instanceof Player) {
            brakeWithWing();
        }
        int flags = car.openFlags();
        if (flags / WINK % 4 != winks) {
            winks = flags / WINK % 4;
            winking = seen ? 16 : 0;
        }
        winking = Math.max(0, winking - 1);
        boolean was = boarding > 0;
        boarding = 0;
        boolean on = isBoarding();
        boarding = on ? LINGERS : was ? lingering - 1 : 0;
        lingering = boarding;
        if (seen && was != boarding > 0 && has(Opens.STOP_ARM)) {
            Vec3 at = car.partPosition(PartSlot.STOP_ARM);
            car.level().playLocalSound(at.x, at.y, at.z, ModSounds.SERVO.get(), SoundSource.NEUTRAL, 0.5F, was ? 0.8F : 0.9F, false);
        }
        for (Opens what : Opens.ALL) {
            int i = what.ordinal();
            boolean open = isOpen(what);
            if (what.isDoor()) {
                open |= passing[i] > 0 && has(what);
                passing[i] = Math.max(0, passing[i] - 1);
            } else if (what == Opens.LIGHT_L && winking > 0) {
                open = !open;
            }
            before[i] = now[i];
            now[i] = Mth.approach(now[i], open ? 1.0F : 0.0F, seen ? rate(what) : 1.0F);
            if (!seen) {
                before[i] = now[i];
            }
        }
        seen = true;
    }

    /** How much of the way each goes in a tick. */
    private float rate(Opens what) {
        return switch (what) {
            case TOP -> {
                CustomPart top = car.build().part(PartSlot.ROOF);
                yield top == null ? 1.0F : 1.0F / (top.stat("folds") > 0.0F ? 72.0F : top.stat("flips") > 0.0F ? 50.0F : 24.0F);
            }
            case LIGHT_L, LIGHT_R -> 0.14F;
            case WING -> 0.07F;
            case FLAP -> 0.2F;
            case TRUNK -> car.isShowing() ? 0.028F : 0.06F;
            case STOP_ARM -> 0.06F;
            case HATCH -> 0.05F;
            case AWNING -> 0.022F;
            case TENT -> 0.018F;
            case DRAWERS -> 0.03F;
            default -> 0.1F;
        };
    }

    /** Opens doors for whoever's just got in or out. */
    private void passBy() {
        List<Entity> on = car.getPassengers();
        for (Entity rider : on) {
            if (!seated.containsKey(rider)) {
                Opens door = door(car.seatOf(rider));
                seated.put(rider, door);
                pass(door);
            }
        }
        if (seated.size() > on.size()) {
            seated.entrySet().removeIf(sat -> {
                if (on.contains(sat.getKey())) {
                    return false;
                }
                pass(sat.getValue());
                return true;
            });
        }
        for (int door = 0; door < 4; door++) {
            if (passing[door] == 1 && !isOpen(Opens.ALL[door]) && has(Opens.ALL[door])) {
                clatter(door, ModSounds.DOOR_SHUT.get());
            }
        }
    }

    private void pass(@Nullable Opens door) {
        if (!seen || door == null || !has(door) || Math.abs(car.displaySpeed()) > SLOW) {
            return;
        }
        if (passing[door.ordinal()] == 0 && !isOpen(door)) {
            clatter(door.ordinal(), ModSounds.DOOR_OPEN.get());
        }
        passing[door.ordinal()] = 17;
    }

    private void clatter(int door, SoundEvent sound) {
        Vec3 at = car.partPosition(PartSlot.DOORS.get(door));
        car.level().playLocalSound(at.x, at.y, at.z, sound, SoundSource.NEUTRAL, 0.5F, 1.0F, false);
    }

    /** The door by seat {@code seat}: those behind the front row share the back ones, if it has them; everyone but a bus's driver gets on by the one door. */
    @Nullable
    private Opens door(int seat) {
        if (seat < 0) {
            return null;
        }
        int side = seat % 2;
        if (seat > 0 && isBus()) {
            return Opens.DOOR_FR;
        }
        if (seat >= 2 && car.frame().has(PartSlot.DOOR_RL)) {
            return side == 0 ? Opens.DOOR_RL : Opens.DOOR_RR;
        }
        return side == 0 ? Opens.DOOR_FL : Opens.DOOR_FR;
    }

    // ---- for pictures and tests ----

    /** Opens or shuts {@code what} and holds it like that, whatever it'd do by itself. */
    public void show(Opens what, boolean open) {
        set(what, open);
        lights = isOpen(Opens.LIGHT_L);
        ran = car.isEngineRunning();
        shown = true;
    }
}
