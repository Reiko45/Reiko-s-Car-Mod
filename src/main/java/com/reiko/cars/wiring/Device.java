package com.reiko.cars.wiring;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Leaf.Opens;
import com.reiko.cars.custom.PartSlot;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What a circuit can work: something made to be wired up, or something the car has already. Some run for as long as there's current,
 * and some ({@link #moves}) open with it, and shut again without.
 */
public enum Device {
    HORN(PartSlot.HORN, false, 0),
    /** The horn every car comes with. */
    CAR_HORN(null, false, 5),
    SMOKE(PartSlot.SMOKE_MAKER, false, 0),
    LIGHTS(PartSlot.GADGET_LIGHTS, false, 0),
    LIGHT_BAR(PartSlot.LIGHT_BAR, false, 10),
    UNDERGLOW(PartSlot.UNDERGLOW, false, 4),
    HAZARDS(null, true, 4),
    DOORS_LEFT(PartSlot.DOOR_OPENERS, true, 0),
    DOORS_RIGHT(PartSlot.DOOR_OPENERS, true, 0),
    /** A trunk with a subwoofer in it, and what that does; or one with a rack of pumps to look at. */
    TRUNK(PartSlot.SUBWOOFER, true, 8),
    TOP(PartSlot.ROOF, true, 20),
    POP_UPS(PartSlot.HEADLIGHTS, true, 8),
    WING(PartSlot.SPOILER, true, 6),
    VALVE(PartSlot.MUFFLER, true, 2),
    PLOW(PartSlot.PLOW, true, 25),
    CAMERA(PartSlot.BACKUP_CAMERA, false, 0),
    HOP_FRONT(PartSlot.FRONT_SUSPENSION, true, 30),
    HOP_BACK(PartSlot.REAR_SUSPENSION, true, 30),
    SIREN(PartSlot.SIREN, false, 10),
    SCREEN(PartSlot.DASH_SCREEN, false, 0),
    DASHCAM(PartSlot.DASHCAM, false, 0);

    public static final Device[] ALL = values();

    /** The part that does it, or null for what every car has. */
    @Nullable
    public final PartSlot slot;
    /** Whether it goes one way when the current comes on, and back when it goes off, rather than running for as long as that's on. */
    public final boolean moves;
    private final int amps;

    Device(@Nullable PartSlot slot, boolean moves, int amps) {
        this.slot = slot;
        this.moves = moves;
        this.amps = amps;
    }

    public int bit() {
        return 1 << ordinal();
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** What it is on {@code car}: "Train Horns", "Left Doors". */
    public Component displayName(CustomCar car) {
        CustomPart part = switch (this) {
            case HORN, SMOKE, LIGHTS, LIGHT_BAR, CAMERA, SIREN, SCREEN, DASHCAM -> car.build().part(slot);
            default -> null;
        };
        return part != null ? part.displayName() : Component.translatable("wiring.reikocars.device." + id());
    }

    /** In a word, to go by a switch: "Horn", "Doors L". */
    public Component shortName() {
        return Component.translatable("wiring.reikocars.device." + id() + ".short");
    }

    /** Whether {@code car} has it. */
    public boolean isOn(CustomCar car) {
        Build build = car.build();
        return switch (this) {
            case CAR_HORN, HAZARDS -> true;
            case LIGHT_BAR, SIREN -> build.has(slot) && build.part(slot).stat("current") > 0.0F; // (not a row of lanterns, or one with a handle)
            case SCREEN, DASHCAM -> build.has(slot) && build.part(slot).stat("socket") <= 0.0F; // (what plugs into the lighter is no business of the wiring's)
            case DOORS_LEFT -> build.has(slot) && (build.has(PartSlot.DOOR_FL) || build.has(PartSlot.DOOR_RL));
            case DOORS_RIGHT -> build.has(slot) && (build.has(PartSlot.DOOR_FR) || build.has(PartSlot.DOOR_RR));
            case TRUNK -> car.hasSomethingToShow();
            case TOP -> car.openings().has(Opens.TOP);
            case POP_UPS -> car.openings().has(Opens.LIGHT_L);
            case WING -> car.openings().has(Opens.WING);
            case VALVE -> car.hasValve();
            case HOP_FRONT -> car.stats().front.pumped();
            case HOP_BACK -> car.stats().back.pumped();
            default -> build.has(slot);
        };
    }

    /** What it draws on {@code car} while it's at it, in amps. */
    public int amps(CustomCar car) {
        if (amps > 0) {
            return amps;
        }
        CustomPart part = car.build().part(slot);
        float draws = part == null ? 0.0F : part.stat("amps");
        return Mth.ceil(this == DOORS_LEFT || this == DOORS_RIGHT ? draws / 2.0F : draws);
    }

    /** Which of them {@code car} has, a bit for each. */
    public static int on(CustomCar car) {
        int out = 0;
        for (Device device : ALL) {
            out |= device.isOn(car) ? device.bit() : 0;
        }
        return out;
    }

    /** What all of {@code devices} (a bit for each) draw together. */
    public static int amps(CustomCar car, int devices) {
        int out = 0;
        for (Device device : ALL) {
            out += (devices & device.bit()) != 0 ? device.amps(car) : 0;
        }
        return out;
    }
}
