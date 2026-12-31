package com.reiko.cars.springs;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Dial;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.setup.Handling;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * How a shock or a fork's been clicked round, on one with more than the one knob: how far its spring's been wound up before there's any weight on it, how hard it is to push
 * together, and how hard to pull apart. Each goes so many clicks either way from where it came, and all three are packed into its part's setting ({@link Fitted#setting}).
 *
 * <p>A part that's turned like that says how many knobs it has ({@code ways}: 1 for only the first, 2 for only the other two, 3 for all of them), and how far they go ({@code clicks}).
 */
public record Clicks(int preload, int squash, int rebound) {
    /** The furthest any of them goes, either way. */
    public static final int MOST = 8;
    private static final int STEP = 2 * MOST + 1;
    public static final Clicks NONE = new Clicks(0, 0, 0);
    /** How much higher a click of preload holds it, in the model's pixels; how much less of its travel it sits down into; and what a click of either of the others does. */
    private static final float RAISES = 0.12F;
    static final double UNSAGS = 0.02;
    private static final double HARDER = 0.08;

    /** One of the knobs. */
    public enum Which {
        PRELOAD, SQUASH, REBOUND;

        public Component displayName() {
            return Component.translatable("springs.reikocars.knob." + key());
        }

        public Component about() {
            return Component.translatable("springs.reikocars.knob." + key() + ".about");
        }

        public String key() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** Whether {@code part}'s setting is one of these. */
    public static boolean takes(CustomPart part) {
        return part.stat("ways") > 0.0F;
    }

    /** Whether {@code part} has that knob. */
    public static boolean has(CustomPart part, Which which) {
        int ways = (int) part.stat("ways");
        return which == Which.PRELOAD ? (ways & 1) != 0 : (ways & 2) != 0;
    }

    public static int most(CustomPart part) {
        return Math.min(MOST, (int) part.stat("clicks"));
    }

    public static Clicks of(@Nullable Fitted fitted) {
        return fitted == null || !takes(fitted.part()) ? NONE : read(fitted.setting());
    }

    private static Clicks read(int setting) {
        int preload = digit(setting);
        int rest = (setting - preload) / STEP;
        int squash = digit(rest);
        return new Clicks(preload, squash, digit((rest - squash) / STEP));
    }

    /** The last of the digits {@code number} is written in: they go from -{@link #MOST} up to it, instead of from 0. */
    private static int digit(int number) {
        return Math.floorMod(number + MOST, STEP) - MOST;
    }

    public int pack() {
        return preload + STEP * (squash + STEP * rebound);
    }

    public int get(Which which) {
        return switch (which) {
            case PRELOAD -> preload;
            case SQUASH -> squash;
            case REBOUND -> rebound;
        };
    }

    public Clicks with(Which which, int to) {
        return new Clicks(which == Which.PRELOAD ? to : preload, which == Which.SQUASH ? to : squash, which == Which.REBOUND ? to : rebound);
    }

    /** With nothing turned further than {@code part} lets it be. */
    private Clicks within(CustomPart part) {
        int most = most(part);
        return new Clicks(has(part, Which.PRELOAD) ? Mth.clamp(preload, -most, most) : 0, has(part, Which.SQUASH) ? Mth.clamp(squash, -most, most) : 0,
                has(part, Which.REBOUND) ? Mth.clamp(rebound, -most, most) : 0);
    }

    /** {@code setting}, or as near to that as {@code part} goes. */
    public static int tidy(CustomPart part, int setting) {
        int far = (STEP * STEP * STEP - 1) / 2;
        return read(Mth.clamp(setting, -far, far)).within(part).pack();
    }

    /** {@code fitted} with that knob turned {@code to}, or as near as it goes. */
    public static Fitted turned(Fitted fitted, Which which, int to) {
        return takes(fitted.part()) ? fitted.withSetting(of(fitted).with(which, to).within(fitted.part()).pack()) : fitted;
    }

    // ---- what it does ----

    /** How much higher its setting holds a car, or a motorcycle, up at that end, in the model's pixels: for one of these, that's its preload; for other suspension, all there is to it. */
    public static float raises(@Nullable Fitted fitted) {
        return fitted == null ? 0.0F : takes(fitted.part()) ? of(fitted).preload * RAISES : fitted.setting() * Dial.HEIGHT_STEP;
    }

    /** How hard {@code fitted} is to push together, clicked round as it is; and to pull apart. */
    public static double squash(Fitted fitted) {
        return one(fitted, "squash", of(fitted).squash);
    }

    public static double rebound(Fitted fitted) {
        return one(fitted, "rebound", of(fitted).rebound);
    }

    private static double one(Fitted fitted, String name, int clicks) {
        CustomPart part = fitted.part();
        double plain = part.stat(name) > 0.0F ? fitted.good(name) : fitted.good("damps");
        // (One with only the one knob to it does both ways at once with that.)
        return plain * (takes(part) ? 1.0 + HARDER * clicks : Math.max(0.1, 1.0 + 0.1 * fitted.setting()));
    }

    /** Where there's something of the sort at the front of a car or a motorcycle, or at the back of it: its shocks, or its fork; or null. */
    @Nullable
    public static PartSlot slot(Build build, boolean front) {
        PartSlot shocks = front ? PartSlot.FRONT_SHOCKS : PartSlot.REAR_SHOCKS;
        if (Handling.isBuilt(build, front) && build.has(shocks)) {
            return shocks;
        }
        PartSlot arms = front ? PartSlot.FRONT_SUSPENSION : PartSlot.REAR_SUSPENSION;
        return front && build.has(arms) && build.part(arms).stat("stiff") > 0.0F && build.part(arms).isBike() ? arms : null;
    }

    /** What's been turned on one that's off, a line for each. */
    public static List<Component> said(CustomPart part, int setting) {
        Clicks is = read(tidy(part, setting));
        List<Component> out = new ArrayList<>();
        for (Which which : Which.values()) {
            if (is.get(which) != 0) {
                out.add(Component.translatable("springs.reikocars.knob.says", which.displayName(), text(which, is.get(which))).withStyle(ChatFormatting.GRAY));
            }
        }
        return out;
    }

    /** "3 clicks harder", or "in the middle". */
    public static Component text(Which which, int at) {
        return at == 0 ? Component.translatable("springs.reikocars.knob.middle")
                : Component.translatable("springs.reikocars.knob." + (which == Which.PRELOAD ? "wound" : "turned") + (at > 0 ? ".more" : ".less"), Math.abs(at));
    }
}
