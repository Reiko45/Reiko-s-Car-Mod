package com.reiko.cars.client.assist;

import com.mojang.blaze3d.platform.InputConstants;
import com.reiko.cars.assist.CarAssists;
import com.reiko.cars.assist.Cruise;
import com.reiko.cars.assist.LaneKeeper;
import com.reiko.cars.assist.Note;
import com.reiko.cars.assist.ParkAssist;
import com.reiko.cars.car.CarSignals;
import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.client.custom.DriverControls;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.network.AssistPayload;
import com.reiko.cars.network.CarActionPayload;
import com.reiko.cars.registry.ModSounds;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/** The keys for what helps with the driving of a custom car, and what it has to say about it: chimes, a buzz of the wheel, and a few words over the hotbar. */
public final class AssistKeys {
    /** Where these keys do anything: at the wheel of a car that has what they work. */
    private enum AtTheWheel implements IKeyConflictContext {
        CRUISE, LANES, PARK;

        @Override
        public boolean isActive() {
            CustomCar car = DriverControls.driving(Minecraft.getInstance());
            return car != null && Minecraft.getInstance().screen == null && switch (this) {
                case CRUISE -> car.assists().cruise().kind() > 0;
                case LANES -> car.assists().lanes().kind() > 0;
                case PARK -> car.assists().park().kind() > 0;
            };
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            return other instanceof AtTheWheel;
        }
    }

    public static final KeyMapping CRUISE = key("cruise", InputConstants.KEY_HOME, AtTheWheel.CRUISE);
    public static final KeyMapping FASTER = key("cruise_faster", InputConstants.KEY_INSERT, AtTheWheel.CRUISE);
    public static final KeyMapping SLOWER = key("cruise_slower", InputConstants.KEY_DELETE, AtTheWheel.CRUISE);
    public static final KeyMapping LANES = key("lane_keeping", InputConstants.KEY_END, AtTheWheel.LANES);
    public static final KeyMapping PARK = key("park", InputConstants.KEY_P, AtTheWheel.PARK);
    public static final List<KeyMapping> KEYS = List.of(CRUISE, FASTER, SLOWER, LANES, PARK);

    /** Held this long, in ticks, a key does its other thing. */
    private static final int HELD = 9;
    /** What a turn of the wheel or a press makes the speed it holds change by, in what the speedometer's in. */
    private static final double STEP = 5.0;
    /** How often the server hears how far it's been driving itself, in blocks. */
    private static final double TELLS = 100.0;

    @Nullable
    private static CustomCar told;
    private static int cruising;
    private static int parking;
    private static int turning;
    private static boolean combined;
    /** How far it's gone with nobody touching the pedals, behind somebody, and with nobody touching the wheel, in blocks. */
    private static final double[] gone = new double[3];
    /** For the gauges: when the car last wanted braking, and when it last went over the line to its left and its right, in game time. */
    static long braked = -1000L;
    static long crossedLeft = -1000L;
    static long crossedRight = -1000L;

    private AssistKeys() {
    }

    private static KeyMapping key(String name, int key, IKeyConflictContext where) {
        return new KeyMapping("key.reikocars." + name, where, InputConstants.Type.KEYSYM, key, "key.categories.reikocars");
    }

    /** One step of the speed it holds, in blocks a tick. */
    private static double step() {
        return STEP / CarsClientConfig.speedUnit().perBlockPerTick;
    }

    /** "65 mph". */
    public static Component speed(double speed) {
        CarsClientConfig.SpeedUnit unit = CarsClientConfig.speedUnit();
        return Component.translatable("assist.reikocars.speed", Math.round(speed * unit.perBlockPerTick), Component.translatable(unit.translationKey));
    }

    // ---- every tick, before the car's ----

    public static void tick(Minecraft minecraft) {
        CustomCar car = DriverControls.driving(minecraft);
        if (car != told) {
            told = car;
            cruising = parking = turning = 0;
            gone[0] = gone[1] = gone[2] = 0.0;
            braked = crossedLeft = crossedRight = -1000L;
            KEYS.forEach(KeyMapping::consumeClick);
        }
        if (car == null || !car.assists().any()) {
            return;
        }
        CarAssists assists = car.assists();
        cruise(assists.cruise());
        while (LANES.consumeClick()) {
            assists.lanes().toggle();
        }
        park(minecraft, car, assists.park());
        for (Note note = assists.nextNote(); note != null; note = assists.nextNote()) {
            say(minecraft, car, note);
        }
        report(minecraft, car);
    }

    /** Tapped, it's on or off; held, it's set to what the car's doing. The two next to it turn it up and down, or with it held, how far it keeps back. */
    private static void cruise(Cruise cruise) {
        boolean tapped = false;
        while (CRUISE.consumeClick()) {
            tapped = true;
        }
        boolean held = CRUISE.isDown();
        for (KeyMapping key : new KeyMapping[] {FASTER, SLOWER}) {
            int by = key == FASTER ? 1 : -1;
            while (key.consumeClick()) {
                if (held) {
                    combined = true;
                    gap(cruise, by);
                } else {
                    turn(cruise, by);
                }
            }
        }
        // (Held down, it goes on turning.)
        int way = (FASTER.isDown() ? 1 : 0) - (SLOWER.isDown() ? 1 : 0);
        turning = way == 0 || held ? 0 : turning + 1;
        if (turning > 10 && turning % 4 == 0) {
            turn(cruise, way);
        }
        if (held) {
            if (++cruising == HELD && !combined) {
                cruise.setHere();
            }
        } else {
            if ((cruising > 0 && cruising < HELD || cruising == 0 && tapped) && !combined) {
                cruise.tap();
            }
            cruising = 0;
            combined = false;
        }
    }

    private static void turn(Cruise cruise, int by) {
        boolean was = cruise.isHolding();
        cruise.turn(by * step());
        if (was && cruise.isHolding()) {
            sound(ModSounds.ASSIST_TICK.get(), by > 0 ? 1.08F : 0.94F, 0.6F);
            tell(Component.translatable("assist.reikocars.cruise", speed(cruise.setTo())));
        }
    }

    private static void gap(Cruise cruise, int by) {
        if (cruise.kind() < Cruise.RADAR) {
            return;
        }
        cruise.setGap(cruise.gap() + by);
        sound(ModSounds.ASSIST_TICK.get(), 1.0F + 0.08F * cruise.gap(), 0.6F);
        tell(Component.translatable("assist.reikocars.gap." + cruise.gap()));
    }

    /** With cruise control's key held, the wheel turns it up and down. */
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        CustomCar car = DriverControls.driving(minecraft);
        if (car == null || minecraft.screen != null || event.getScrollDeltaY() == 0.0 || !CRUISE.isDown() || car.assists().cruise().kind() == 0) {
            return;
        }
        combined = true;
        turn(car.assists().cruise(), event.getScrollDeltaY() > 0.0 ? 1 : -1);
        event.setCanceled(true);
    }

    private static void park(Minecraft minecraft, CustomCar car, ParkAssist park) {
        boolean tapped = false;
        while (PARK.consumeClick()) {
            tapped = true;
        }
        if (tapped && minecraft.options.keySocialInteractions.getKey().equals(PARK.getKey())) {
            while (minecraft.options.keySocialInteractions.consumeClick()) {
                // (not at the wheel)
            }
        }
        if (park.kind() == 0) {
            return;
        }
        if (park.doing() == ParkAssist.Doing.LOOKING) {
            park.lookAt(lookedAt(minecraft, car));
        }
        if (PARK.isDown()) {
            if (++parking == HELD && park.doing() != ParkAssist.Doing.OFF) {
                park.stop(park.isDriving() ? Note.PARK_STOPPED : Note.PARK_OFF);
                parking = HELD + 1;
            }
        } else {
            if (parking > 0 && parking < HELD || parking == 0 && tapped) {
                park.press();
            }
            parking = 0;
        }
    }

    /** Where on the ground they're looking: at it, or some way off if they're looking over it. */
    private static Vec3 lookedAt(Minecraft minecraft, CustomCar car) {
        Vec3 eye = minecraft.gameRenderer.getMainCamera().getPosition();
        Vec3 way = new Vec3(minecraft.gameRenderer.getMainCamera().getLookVector());
        if (way.y < -0.02) {
            double far = (car.getY() - eye.y) / way.y;
            if (far > 0.0 && far < 40.0) {
                return eye.add(way.scale(far));
            }
        }
        Vec3 flat = way.multiply(1.0, 0.0, 1.0);
        return new Vec3(car.getX(), car.getY(), car.getZ()).add(flat.lengthSqr() < 1.0E-4 ? car.forward().scale(8.0) : flat.normalize().scale(9.0));
    }

    // ---- what it has to say ----

    private static void say(Minecraft minecraft, CustomCar car, Note note) {
        long now = car.level().getGameTime();
        Cruise cruise = car.assists().cruise();
        String key = "assist.reikocars." + note.name().toLowerCase(java.util.Locale.ROOT);
        switch (note) {
            case CRUISE_SET, CRUISE_RESUMED -> {
                sound(ModSounds.ASSIST_ON.get(), 1.0F, 0.6F);
                tell(Component.translatable("assist.reikocars.cruise", speed(cruise.setTo())));
            }
            case CRUISE_OFF, LANE_OFF, PARK_OFF -> {
                sound(ModSounds.ASSIST_OFF.get(), 1.0F, 0.5F);
                tell(Component.translatable(key));
            }
            case CRUISE_TOO_SLOW -> {
                sound(ModSounds.ASSIST_OFF.get(), 0.85F, 0.6F);
                tell(Component.translatable(key, speed(Cruise.SLOWEST)));
            }
            case CRUISE_CANT, PARK_CANT, PARK_NONE, PARK_NO_WAY, PARK_STOPPED -> {
                sound(ModSounds.ASSIST_OFF.get(), 0.85F, 0.6F);
                tell(Component.translatable(key));
            }
            case BRAKE -> {
                braked = now;
                sound(ModSounds.ASSIST_BRAKE.get(), 1.0F, 0.9F);
                tell(Component.translatable(key).withStyle(net.minecraft.ChatFormatting.RED));
            }
            case OVER_TO_YOU, LANE_LOST -> {
                sound(ModSounds.ASSIST_TAKE_OVER.get(), 1.0F, 0.7F);
                tell(Component.translatable(key).withStyle(net.minecraft.ChatFormatting.GOLD));
            }
            case LANE_ON -> {
                sound(ModSounds.ASSIST_ON.get(), 1.12F, 0.6F);
                tell(Component.translatable(car.assists().lanes().kind() >= LaneKeeper.KEEPS ? key : key + "_warns"));
            }
            case CROSSED_LEFT, CROSSED_RIGHT -> {
                if (note == Note.CROSSED_LEFT) {
                    crossedLeft = now;
                } else {
                    crossedRight = now;
                }
                sound(ModSounds.LANE_BUZZ.get(), 1.0F, 0.8F);
            }
            case CHANGED_LANES -> {
                sound(ModSounds.ASSIST_TICK.get(), 1.2F, 0.6F);
                // It turns the signal off itself, once it's over.
                if (car.signal() == CarSignals.LEFT || car.signal() == CarSignals.RIGHT) {
                    PacketDistributor.sendToServer(new CarActionPayload(car.signal() == CarSignals.LEFT ? CarActionPayload.SIGNAL_LEFT : CarActionPayload.SIGNAL_RIGHT));
                }
                PacketDistributor.sendToServer(new AssistPayload(AssistPayload.CHANGED_LANES, 0.0F));
            }
            case CANT_CHANGE -> {
                sound(ModSounds.ASSIST_OFF.get(), 1.0F, 0.5F);
                tell(Component.translatable(key));
            }
            case PARK_LOOKING -> {
                sound(ModSounds.PARK_FOUND.get(), 1.0F, 0.6F);
                tell(Component.translatable(key, PARK.getTranslatedKeyMessage()));
            }
            case PARK_STARTED -> {
                sound(ModSounds.ASSIST_ON.get(), 1.0F, 0.6F);
                tell(Component.translatable(key));
            }
            case PARK_BLOCKED -> {
                sound(ModSounds.ASSIST_TAKE_OVER.get(), 1.1F, 0.6F);
                tell(Component.translatable(key));
            }
            case PARKED -> {
                sound(ModSounds.PARK_FOUND.get(), 1.26F, 0.7F);
                tell(Component.translatable(key));
                PacketDistributor.sendToServer(new AssistPayload(AssistPayload.PARKED, car.assists().park().lastIn().ordinal()));
            }
        }
    }

    private static void sound(SoundEvent sound, float pitch, float volume) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
    }

    private static void tell(Component text) {
        Minecraft.getInstance().gui.setOverlayMessage(text, false);
    }

    /** Now and then the server's told how far it's got without being touched, for the advancements. */
    private static void report(Minecraft minecraft, CustomCar car) {
        CarAssists assists = car.assists();
        Input input = minecraft.player.input;
        double by = Math.max(0.0, car.speedNow());
        boolean pedals = input.up || input.down || input.jumping;
        boolean wheel = input.left || input.right;
        LaneKeeper.Doing lanes = assists.lanes().doing();
        boolean[] on = {assists.cruise().isHolding() && !pedals, assists.cruise().lead() != null && assists.cruise().lead().isCar() && !pedals,
                (lanes == LaneKeeper.Doing.STEERING || lanes == LaneKeeper.Doing.CHANGING) && !wheel};
        for (int i = 0; i < gone.length; i++) {
            double before = gone[i];
            // (Behind somebody, it's all of it that counts: they come and go.)
            gone[i] = on[i] ? before + by : i == 1 && on[0] ? before : 0.0;
            if (Mth.floor(gone[i] / TELLS) > Mth.floor(before / TELLS)) {
                PacketDistributor.sendToServer(new AssistPayload(AssistPayload.CRUISED + i, (float) gone[i]));
            }
        }
    }
}
