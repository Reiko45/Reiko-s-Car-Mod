package com.reiko.cars.paint;

import com.reiko.cars.car.CarEntity;
import com.reiko.cars.custom.Assembly;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.Rust;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * How much of a car a Paint Booth is to paint: all of it, one sort of thing on it, or a single part. A car that came out of the
 * factory is one piece as far as paint goes, so there it's always all of it.
 *
 * @param code the number it's sent as: a {@link Group}'s, or a {@link PartSlot}'s after those
 */
public record PaintScope(int code) {
    /** What can be painted at once. */
    public enum Group {
        /** Everything but the engine, which keeps its own color, as it does when the whole car's dyed. */
        WHOLE, BODY, WHEELS,
        /** What's under it and under its hood, engine and all. */
        MECHANICAL, FRAME;

        public static final List<Group> ALL = List.of(values());
    }

    public static final PaintScope WHOLE = of(Group.WHOLE);
    /** Part slots' numbers start here, which leaves room for more groups. */
    private static final int PARTS = 16;
    /** How many parts a pot does. */
    private static final int PARTS_PER_POT = 8;
    private static final int MOST_POTS = 4;

    /** Something to paint: a part, or the frame if {@code slot} is null; and where it is along the car, 0 at the front of it all to 1 at the back. */
    public record Spot(@Nullable PartSlot slot, float along) {
    }

    public static PaintScope of(Group group) {
        return new PaintScope(group.ordinal());
    }

    public static PaintScope of(@Nullable PartSlot slot) {
        return slot == null ? of(Group.FRAME) : new PaintScope(PARTS + slot.ordinal());
    }

    /** The one part it's about, or null if it's about a group of them, or the frame. */
    @Nullable
    public PartSlot slot() {
        int slot = code - PARTS;
        return slot < 0 || slot >= PartSlot.values().length ? null : PartSlot.values()[slot];
    }

    /** The group it's about, or null if it's about one part. */
    @Nullable
    public Group group() {
        return code < 0 || code >= Group.ALL.size() ? null : Group.ALL.get(code);
    }

    /** Whether it takes in what's in {@code slot}, or the frame if that's null, on a car that has one, or on a motorcycle. */
    private boolean has(@Nullable PartSlot slot, boolean bike) {
        Group group = group();
        if (group == null) {
            return slot != null && slot == slot();
        }
        if (slot == null) {
            return group == Group.WHOLE || group == Group.FRAME;
        }
        boolean wheels = slot.kind.group == PartKind.Group.WHEELS;
        boolean mechanical = (slot.kind.group == PartKind.Group.MECHANICAL || slot.kind.group == PartKind.Group.FUEL || slot.kind.group == PartKind.Group.NITROUS || slot.kind.group == PartKind.Group.COOLING) && !(bike && slot == PartSlot.FUEL_TANK); // (that's most of a motorcycle's body)
        return slot != PartSlot.UNDERGLOW && slot != PartSlot.SPEAKERS && slot != PartSlot.SUBWOOFER && slot != PartSlot.AMPLIFIER
                && slot != PartSlot.PUMPS && slot != PartSlot.ORNAMENT
                && slot.kind.group != PartKind.Group.WIRING
                && !com.reiko.cars.custom.Build.isOwnColor(slot, bike) && switch (group) {
            case WHOLE -> slot != PartSlot.ENGINE;
            case BODY -> !wheels && !mechanical;
            case WHEELS -> wheels;
            case MECHANICAL -> mechanical;
            case FRAME -> false;
        };
    }

    /**
     * Every part of {@code car} it paints, from its nose to its tail, whatever color they are now: those that take paint, and aren't too
     * rusty to hold it; and a weave that's to be seen only if it's asked for by itself. For a car from the factory, one spot that stands for all of it.
     */
    public List<Spot> spots(CarEntity car) {
        if (!(car instanceof CustomCar custom)) {
            return group() == Group.WHOLE ? List.of(new Spot(null, 0.5F)) : List.of();
        }
        List<Spot> spots = new ArrayList<>();
        Layout layout = custom.layout();
        for (PartSlot slot : custom.build().slots()) {
            Fitted fitted = custom.build().get(slot);
            if (has(slot, layout.frame.bike) && fitted.rust() == Rust.CLEAN && !(fitted.isWoven() && slot() == null) && Assembly.takesPaint(layout, slot)) {
                spots.add(new Spot(slot, along(custom, slot, fitted.part())));
            }
        }
        if (has(null, layout.frame.bike) && custom.frameRust() == Rust.CLEAN) {
            spots.add(new Spot(null, 0.5F));
        }
        spots.sort(java.util.Comparator.comparingDouble(Spot::along));
        return spots;
    }

    private static float along(CustomCar car, PartSlot slot, CustomPart part) {
        float[] middle = car.layout().middle(slot, part);
        return middle == null ? 0.5F : Math.clamp((middle[2] - car.frame().nose) / (car.frame().tail - car.frame().nose), 0.0F, 1.0F);
    }

    /** How many pots of paint it takes on {@code car}: 0 if there's nothing there for it. */
    public int pots(CarEntity car) {
        int spots = spots(car).size();
        if (spots == 0 || car instanceof CustomCar) {
            return Math.min(MOST_POTS, (spots + PARTS_PER_POT - 1) / PARTS_PER_POT);
        }
        return car.carType().isBike() ? 1 : car.length() > 6.0F ? MOST_POTS : MOST_POTS - 1;
    }

    /** What to call it: "Whole car", or the part's name. */
    public Component describe(CarEntity car) {
        PartSlot slot = slot();
        return slot == null ? Component.translatable("gui.reikocars.paint_booth." + java.util.Objects.requireNonNullElse(group(), Group.WHOLE).name().toLowerCase(Locale.ROOT) + ".long")
                : car instanceof CustomCar custom ? custom.frame().slotName(slot) : slot.displayName();
    }
}
