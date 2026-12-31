package com.reiko.cars.cage;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * A handmade cage in a car: what it's worth in the cabin it's ended up in, made as well as it was made. One that was measured for another cabin has to be cut and sleeved
 * to go in, and isn't as strong for it.
 */
public record CageFit(CageDesign design, CageTest test, boolean measured, float share) {
    /** What's left of one that had to be made to fit. */
    public static final float SLEEVED = 0.85F;

    /** The one in {@code build}, or null if it hasn't one, or hasn't one of somebody's own. */
    @Nullable
    public static CageFit of(FrameKind frame, Build build) {
        Fitted fitted = build.get(PartSlot.ROLL_CAGE);
        return fitted == null ? null : of(frame, fitted);
    }

    @Nullable
    public static CageFit of(FrameKind frame, Fitted fitted) {
        CageRoom room = CageRoom.of(frame);
        if (room == null || !(fitted.part().design() instanceof CageDesign design)) {
            return null;
        }
        boolean measured = design.room() == room;
        return new CageFit(design, CageTest.of(design, room), measured, (measured ? 1.0F : SLEEVED) * fitted.made());
    }

    /** Whether it can go in at all: not if it'd go through somebody, or the steering wheel. */
    public boolean goesIn() {
        return test.isSound();
    }

    /** How much of a crash it keeps off the car, taking one with another. */
    public float armor() {
        return test.armor() * share;
    }

    /** The same, of a crash from there: {@code angle} is as crashes have it, 0 from in front and a quarter turn from the left. */
    public float armor(double angle) {
        return test.armor(CageTest.Hit.at(angle)) * share;
    }

    /** How much of what there is to keep off from there it does, 0 to 1. */
    public float guard(CageTest.Hit hit) {
        return Mth.clamp(test.guard(hit) * share, 0.0F, 1.0F);
    }

    /** How much harder a bump on the head is for having it there: bare bars are hard, and one that's right by a head is worse. Padding's what that's for. */
    public float bump() {
        return design.is(Pick.PADS) ? 1.0F : test.faults.stream().anyMatch(fault -> fault.what() == CageTest.Fault.What.HEAD) ? 1.3F : 1.15F;
    }
}
