package com.reiko.cars.brakes;

import com.reiko.cars.custom.Fitted;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * A disc that's got too hot doesn't stay flat. How far out it is goes in steps, up to {@link #WORST}, and is kept as the setting of a brake
 * somebody's made themselves: 0 for one that's true. It shakes the pedal, and stops a little worse for each; and turned true again at a
 * Brake Bench, it's as good as it was.
 */
public final class Warp {
    /** As bad as it gets. */
    public static final int WORST = 6;
    /** What each step costs of how hard it stops. */
    private static final float COSTS = 0.03F;

    private Warp() {
    }

    /** How warped {@code brake}'s disc is, in steps: only ones made by hand ever are. */
    public static int of(@Nullable Fitted brake) {
        return brake != null && brake.part().design() instanceof BrakeDesign ? Mth.clamp(brake.setting(), 0, WORST) : 0;
    }

    /** What's left of how hard one stops. */
    public static float bites(int steps) {
        return 1.0F - COSTS * steps;
    }

    /** {@code brake} with its disc {@code steps} out. */
    public static Fitted warped(Fitted brake, int steps) {
        return brake.withSetting(Mth.clamp(steps, 0, WORST));
    }

    /** How far out it is in hundredths of a millimeter, the way a dial gauge would say. */
    public static int runout(int steps) {
        return steps == 0 ? 2 : 4 + steps * 6;
    }
}
