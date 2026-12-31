package com.reiko.cars.dashboard;

import com.reiko.cars.dashboard.DashDesign.Brow;
import com.reiko.cars.dashboard.DashDesign.Edge;
import com.reiko.cars.dashboard.DashDesign.Lean;
import com.reiko.cars.dashboard.DashDesign.Wrap;
import com.reiko.cars.dashboard.Thing.Kind;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Dashboards to start from. */
public enum DashPreset {
    BLANK(on -> {
    }),
    /** What any car might have. */
    DAILY(on -> {
        on.form(DashForm.HOODED).clad(Finish.VINYL, DashColor.BLACK, Finish.VINYL, DashColor.CHARCOAL, DashColor.SILVER);
        dial(on, 14, 15, 25, 0, Reading.SPEED, DashColor.BLACK, DashColor.WHITE, DashColor.RED);
        dial(on, 42, 15, 25, 0, Reading.RPM, DashColor.BLACK, DashColor.WHITE, DashColor.RED);
        bar(on, 14, 43, 24, 7, 0, Reading.FUEL, DashColor.GREEN);
        bar(on, 43, 43, 24, 7, 0, Reading.TEMP, DashColor.ORANGE);
        lamps(on, 30, 9, 6, DashColor.AMBER);
        vent(on, 1, 22, 10, 14, 1);
        vent(on, 70, 23, 24, 12, 0);
        vent(on, 98, 23, 24, 12, 0);
        vent(on, 176, 22, 14, 14, 1);
        switches(on, 72, 40, 10, 14, 0, DashColor.CHARCOAL, DashColor.AMBER, Job.HAZARDS, Job.WIPERS, Job.CLIMATE, Job.RADIO);
        on.put(new Thing(Kind.GLOVEBOX, 128, 26, 44, 22, 1, DashColor.CHARCOAL, DashColor.BLACK, DashColor.SILVER, Finish.VINYL.ordinal(), ""));
    }),
    /** Two big dials, three small ones, and nothing that isn't needed. */
    ROADSTER(on -> {
        on.form(DashForm.SLIM).bent(Edge.SOFT, Lean.LEANED, Wrap.CURVED, Brow.NONE).clad(Finish.LEATHER, DashColor.SADDLE, Finish.PAINTED, DashColor.RED, DashColor.CREAM);
        dial(on, 17, 19, 22, 2, Reading.SPEED, DashColor.CREAM, DashColor.BROWN, DashColor.BLACK);
        dial(on, 43, 19, 22, 2, Reading.RPM, DashColor.CREAM, DashColor.BROWN, DashColor.BLACK);
        for (int i = 0; i < 3; i++) {
            dial(on, 72 + i * 17, 20, 14, 2, new Reading[] {Reading.FUEL, Reading.TEMP, Reading.OIL}[i], DashColor.CREAM, DashColor.BROWN, DashColor.BLACK);
        }
        switches(on, 121, 22, 8, 13, 1, DashColor.SILVER, DashColor.CREAM, Job.HAZARDS, Job.WIPERS, Job.HORN);
        on.put(new Thing(Kind.GRAB, 150, 25, 38, 6, 1, DashColor.SADDLE, DashColor.BLACK, DashColor.SILVER, 0, ""));
    }),
    /** Walnut from door to door. */
    GRAND_TOURER(on -> {
        on.form(DashForm.WAVE).bent(Edge.SOFT, Lean.LEANED, Wrap.STRAIGHT, Brow.SMALL).clad(Finish.LEATHER, DashColor.OXBLOOD, Finish.LEATHER, DashColor.OXBLOOD, DashColor.CREAM);
        on.put(new Thing(Kind.PANEL, 6, 24, 180, 22, 2, DashColor.WALNUT, DashColor.BLACK, DashColor.BLACK, Finish.WOOD.ordinal(), ""));
        dial(on, 19, 25, 20, 0, Reading.SPEED, DashColor.BLACK, DashColor.CREAM, DashColor.ORANGE);
        dial(on, 42, 25, 20, 0, Reading.RPM, DashColor.BLACK, DashColor.CREAM, DashColor.ORANGE);
        dial(on, 67, 28, 14, 0, Reading.FUEL, DashColor.BLACK, DashColor.CREAM, DashColor.ORANGE);
        dial(on, 83, 28, 14, 0, Reading.TEMP, DashColor.BLACK, DashColor.CREAM, DashColor.ORANGE);
        dial(on, 99, 28, 14, 0, Reading.CLOCK, DashColor.BLACK, DashColor.CREAM, DashColor.ORANGE);
        vent(on, 120, 27, 15, 15, 1);
        vent(on, 158, 27, 15, 15, 1);
        words(on, 139, 32, 5, 1, DashColor.GOLD, "GT");
        switches(on, 80, 47, 9, 11, 0, DashColor.CREAM, DashColor.CREAM, Job.HAZARDS, Job.CLIMATE, Job.RADIO);
    }),
    /** Bare, light, and only what a race takes. */
    TRACK_DAY(on -> {
        on.form(DashForm.COCKPIT).bent(Edge.SHARP, Lean.UPRIGHT, Wrap.STRAIGHT, Brow.NONE).clad(Finish.CARBON, DashColor.CHARCOAL, Finish.CARBON, DashColor.CHARCOAL, DashColor.RED);
        dial(on, 23, 9, 38, 1, Reading.RPM, DashColor.BLACK, DashColor.WHITE, DashColor.RED);
        figures(on, 64, 18, 30, 13, 0, Reading.SPEED, DashColor.BLACK, DashColor.YELLOW);
        figures(on, 11, 45, 16, 11, 0, Reading.GEAR, DashColor.BLACK, DashColor.RED);
        dial(on, 30, 46, 13, 1, Reading.OIL, DashColor.BLACK, DashColor.WHITE, DashColor.RED);
        dial(on, 45, 47, 13, 1, Reading.TEMP, DashColor.BLACK, DashColor.WHITE, DashColor.RED);
        dial(on, 60, 46, 13, 1, Reading.FUEL, DashColor.BLACK, DashColor.WHITE, DashColor.RED);
        lamp(on, 8, 14, 9, 0, Warning.SHIFT, DashColor.RED);
        on.put(new Thing(Kind.PANEL, 100, 34, 62, 18, 0, DashColor.SILVER, DashColor.BLACK, DashColor.BLACK, Finish.BRUSHED.ordinal(), ""));
        switches(on, 103, 36, 10, 14, 3, DashColor.RED, DashColor.AMBER, Job.WIRE_1, Job.WIRE_2);
        switches(on, 127, 36, 10, 14, 1, DashColor.SILVER, DashColor.AMBER, Job.WIPERS, Job.HORN, Job.HAZARDS);
    }),
    /** A big screen, and next to nothing else. */
    MINIMAL(on -> {
        on.form(DashForm.SLIM).bent(Edge.SOFT, Lean.LEANED, Wrap.CURVED, Brow.NONE).clad(Finish.SUEDE, DashColor.GRAY, Finish.WOOD, DashColor.TAN, DashColor.WHITE);
        on.top = DashForm.STACK.top();
        on.bottom = new int[] {40, 40, 41, 42, 42, 44, 52, 56, 56, 56, 50, 42, 40, 40, 40, 40, 40};
        on.put(new Thing(Kind.SCREEN, 71, 20, 52, 32, Thing.SCREEN_FLOATING, DashColor.BLACK, DashColor.BLACK, DashColor.BLACK, 0, ""));
        figures(on, 27, 20, 32, 14, 1, Reading.SPEED, DashColor.BLACK, DashColor.ICE);
        vent(on, 1, 22, 24, 6, 2);
        vent(on, 130, 22, 58, 6, 2);
        strip(on, 128, 32, 62, 1, DashColor.CYAN);
        switches(on, 60, 34, 8, 8, 5, DashColor.BLACK, DashColor.WHITE, Job.HAZARDS);
    }),
    /** All lit up, side to side. */
    NEON(on -> {
        on.form(DashForm.SWOOP).bent(Edge.SOFT, Lean.LAID_BACK, Wrap.COCKPIT, Brow.SMALL).clad(Finish.SUEDE, DashColor.BLACK, Finish.GLOSS, DashColor.BLACK, DashColor.MAGENTA);
        dial(on, 28, 13, 30, 4, Reading.SPEED, DashColor.BLACK, DashColor.CYAN, DashColor.MAGENTA);
        dial(on, 7, 24, 18, 4, Reading.RPM, DashColor.BLACK, DashColor.MAGENTA, DashColor.CYAN);
        dial(on, 61, 24, 18, 4, Reading.BOOST, DashColor.BLACK, DashColor.MAGENTA, DashColor.CYAN);
        on.put(new Thing(Kind.SCREEN, 82, 21, 48, 28, Thing.SCREEN_FLUSH, DashColor.BLACK, DashColor.BLACK, DashColor.CHARCOAL, 0, ""));
        strip(on, 6, 51, 184, 1, DashColor.MAGENTA);
        strip(on, 134, 27, 52, 1, DashColor.CYAN);
        vent(on, 135, 30, 50, 9, 0);
        switches(on, 137, 40, 9, 9, 5, DashColor.BLACK, DashColor.CYAN, Job.HAZARDS, Job.CLIMATE, Job.WIRE_1, Job.WIRE_2, Job.WIRE_3);
    }),
    /** Bright metal, all swirls, and a dial for everything. */
    HOT_ROD(on -> {
        on.form(DashForm.STRAIGHT).bent(Edge.SOFT, Lean.UPRIGHT, Wrap.STRAIGHT, Brow.NONE).clad(Finish.PAINTED, DashColor.RED, Finish.PAINTED, DashColor.RED, DashColor.WHITE);
        on.bottom = DashForm.SLIM.bottom();
        java.util.Arrays.fill(on.bottom, 47);
        on.put(new Thing(Kind.PANEL, 10, 21, 124, 24, 2, DashColor.SILVER, DashColor.BLACK, DashColor.BLACK, Finish.TURNED.ordinal(), ""));
        dial(on, 13, 22, 22, 0, Reading.SPEED, DashColor.BLACK, DashColor.WHITE, DashColor.ORANGE); // (none of them behind the middle of the wheel)
        Reading[] small = {Reading.RPM, Reading.OIL, Reading.TEMP, Reading.VOLTS, Reading.FUEL};
        int[] at = {52, 68, 84, 100, 116};
        for (int i = 0; i < small.length; i++) {
            dial(on, at[i], 25, 15, 0, small[i], DashColor.BLACK, DashColor.WHITE, DashColor.ORANGE);
        }
        lamp(on, 39, 24, 8, 0, Warning.LEFT, DashColor.GREEN);
        on.put(new Thing(Kind.GLOVEBOX, 140, 23, 44, 18, 1, DashColor.RED, DashColor.BLACK, DashColor.SILVER, Finish.PAINTED.ordinal(), ""));
    }),
    /** Something to hold on to, and switches you can work with gloves on. */
    TRAIL_BOSS(on -> {
        on.form(DashForm.BLOCKY).bent(Edge.SHARP, Lean.UPRIGHT, Wrap.STRAIGHT, Brow.DEEP).clad(Finish.VINYL, DashColor.BLACK, Finish.VINYL, DashColor.OLIVE, DashColor.TAN);
        dial(on, 15, 16, 24, 1, Reading.SPEED, DashColor.BLACK, DashColor.WHITE, DashColor.ORANGE);
        dial(on, 45, 16, 24, 1, Reading.RPM, DashColor.BLACK, DashColor.WHITE, DashColor.ORANGE);
        dial(on, 10, 43, 14, 1, Reading.FUEL, DashColor.BLACK, DashColor.WHITE, DashColor.ORANGE);
        dial(on, 26, 43, 14, 1, Reading.TEMP, DashColor.BLACK, DashColor.WHITE, DashColor.ORANGE);
        dial(on, 42, 43, 14, 1, Reading.OIL, DashColor.BLACK, DashColor.WHITE, DashColor.ORANGE);
        dial(on, 58, 43, 14, 1, Reading.COMPASS, DashColor.BLACK, DashColor.WHITE, DashColor.ORANGE);
        vent(on, 76, 23, 18, 14, 3);
        vent(on, 98, 23, 18, 14, 3);
        switches(on, 77, 41, 9, 15, 0, DashColor.CHARCOAL, DashColor.ORANGE, Job.WIRE_1, Job.WIRE_2, Job.WIRE_3, Job.WIRE_4);
        on.put(new Thing(Kind.GRAB, 126, 25, 60, 7, 0, DashColor.BLACK, DashColor.BLACK, DashColor.CHARCOAL, 0, ""));
        on.put(new Thing(Kind.GLOVEBOX, 124, 37, 64, 20, 0, DashColor.OLIVE, DashColor.BLACK, DashColor.BLACK, Finish.VINYL.ordinal(), ""));
    }),
    /** Everything there was room for. */
    COMMAND(on -> {
        on.form(DashForm.STACK).bent(Edge.SOFT, Lean.LEANED, Wrap.COCKPIT, Brow.SMALL).clad(Finish.VINYL, DashColor.NAVY, Finish.VINYL, DashColor.NAVY, DashColor.SILVER);
        on.top = DashForm.HOODED.top();
        dial(on, 16, 13, 24, 5, Reading.SPEED, DashColor.SILVER, DashColor.BLACK, DashColor.RED);
        dial(on, 44, 13, 24, 5, Reading.RPM, DashColor.SILVER, DashColor.BLACK, DashColor.RED);
        half(on, 17, 38, 18, Reading.FUEL, DashColor.BLACK, DashColor.WHITE, DashColor.RED);
        half(on, 45, 38, 18, Reading.VOLTS, DashColor.BLACK, DashColor.WHITE, DashColor.RED);
        on.put(new Thing(Kind.PANEL, 74, 21, 44, 40, 1, DashColor.CHARCOAL, DashColor.BLACK, DashColor.BLACK, Finish.BRUSHED.ordinal(), ""));
        figures(on, 77, 23, 38, 10, 0, Reading.CLOCK, DashColor.BLACK, DashColor.GREEN);
        Job[][] rows = {{Job.HAZARDS, Job.WIPERS, Job.CLIMATE, Job.RADIO}, {Job.WIRE_1, Job.WIRE_2, Job.WIRE_3, Job.WIRE_4}};
        switches(on, 77, 35, 9, 12, 1, DashColor.SILVER, DashColor.AMBER, rows[0]);
        switches(on, 77, 48, 9, 12, 1, DashColor.SILVER, DashColor.AMBER, rows[1]);
        vent(on, 124, 22, 28, 12, 0);
        vent(on, 158, 22, 28, 12, 0);
        on.put(new Thing(Kind.SPEAKER, 128, 38, 24, 10, 1, DashColor.BLACK, DashColor.CHARCOAL, DashColor.BLACK, 0, ""));
        on.put(new Thing(Kind.GLOVEBOX, 155, 37, 34, 12, 0, DashColor.NAVY, DashColor.BLACK, DashColor.SILVER, Finish.VINYL.ordinal(), ""));
    }),
    /** Pink, white, and as sweet as anything. */
    CANDY(on -> {
        on.form(DashForm.TWIN).bent(Edge.SOFT, Lean.LEANED, Wrap.CURVED, Brow.SMALL).clad(Finish.LEATHER, DashColor.WHITE, Finish.LEATHER, DashColor.PINK, DashColor.WHITE);
        half(on, 22, 14, 40, Reading.SPEED, DashColor.WHITE, DashColor.MAGENTA, DashColor.MAGENTA);
        dial(on, 22, 41, 13, 3, Reading.FUEL, DashColor.WHITE, DashColor.MAGENTA, DashColor.MAGENTA);
        dial(on, 49, 41, 13, 3, Reading.TEMP, DashColor.WHITE, DashColor.MAGENTA, DashColor.MAGENTA);
        vent(on, 72, 26, 14, 14, 1);
        dial(on, 88, 25, 16, 2, Reading.CLOCK, DashColor.WHITE, DashColor.MAGENTA, DashColor.MAGENTA);
        vent(on, 106, 26, 14, 14, 1);
        switches(on, 78, 43, 10, 10, 2, DashColor.WHITE, DashColor.MAGENTA, Job.HAZARDS, Job.RADIO, Job.HORN);
        on.put(new Thing(Kind.GLOVEBOX, 128, 26, 48, 22, 1, DashColor.WHITE, DashColor.BLACK, DashColor.PINK, Finish.LEATHER.ordinal(), ""));
        words(on, 134, 13, 7, 1, DashColor.MAGENTA, "CANDY");
    });

    public final DashDesign design;

    DashPreset(Consumer<DashDesign.Draft> what) {
        DashDesign.Draft draft = new DashDesign.Draft();
        what.accept(draft);
        design = draft.done();
    }

    private static void dial(DashDesign.Draft on, int x, int y, int size, int style, Reading reading, DashColor face, DashColor ink, DashColor needle) {
        on.put(new Thing(Kind.DIAL, x, y, size, size, style, face, ink, needle, reading.ordinal(), ""));
    }

    private static void half(DashDesign.Draft on, int x, int y, int wide, Reading reading, DashColor face, DashColor ink, DashColor needle) {
        on.put(new Thing(Kind.HALF, x, y, wide, wide, 0, face, ink, needle, reading.ordinal(), ""));
    }

    private static void bar(DashDesign.Draft on, int x, int y, int wide, int tall, int style, Reading reading, DashColor lit) {
        on.put(new Thing(Kind.BAR, x, y, wide, tall, style, DashColor.BLACK, lit, DashColor.BLACK, reading.ordinal(), ""));
    }

    private static void figures(DashDesign.Draft on, int x, int y, int wide, int tall, int style, Reading reading, DashColor back, DashColor lit) {
        on.put(new Thing(Kind.FIGURES, x, y, wide, tall, style, back, lit, DashColor.BLACK, reading.ordinal(), ""));
    }

    private static void lamp(DashDesign.Draft on, int x, int y, int size, int style, Warning warning, DashColor lit) {
        on.put(new Thing(Kind.LAMP, x, y, size, size, style, DashColor.CHARCOAL, lit, DashColor.BLACK, warning.ordinal(), ""));
    }

    /** A row of the four that say something's wrong, each {@code apart} from the next. */
    private static void lamps(DashDesign.Draft on, int x, int y, int apart, DashColor lit) {
        Warning[] all = {Warning.LEFT, Warning.ENGINE, Warning.OIL, Warning.BATTERY, Warning.RIGHT};
        for (int i = 0; i < all.length; i++) {
            lamp(on, x + i * apart, y, 5, 2, all[i], i == 0 || i == 4 ? DashColor.GREEN : i == 1 ? lit : DashColor.RED);
        }
    }

    private static void vent(DashDesign.Draft on, int x, int y, int wide, int tall, int style) {
        on.put(new Thing(Kind.VENT, x, y, wide, tall, style, DashColor.CHARCOAL, DashColor.BLACK, DashColor.BLACK, 0, ""));
    }

    private static void switches(DashDesign.Draft on, int x, int y, int wide, int tall, int style, DashColor color, DashColor lit, Job... jobs) {
        for (int i = 0; i < jobs.length; i++) {
            on.put(new Thing(Kind.SWITCH, x + i * (wide + 1), y, wide, tall, style, color, lit, DashColor.BLACK, jobs[i].ordinal(), ""));
        }
    }

    private static void strip(DashDesign.Draft on, int x, int y, int wide, int tall, DashColor lit) {
        on.put(new Thing(Kind.STRIP, x, y, wide, tall, 0, DashColor.BLACK, lit, DashColor.BLACK, 0, ""));
    }

    private static void words(DashDesign.Draft on, int x, int y, int tall, int style, DashColor color, String text) {
        on.put(new Thing(Kind.WORDS, x, y, 10, tall, style, color, DashColor.BLACK, DashColor.BLACK, 0, text));
    }

    /** The one {@code design} still is, whatever it's called, or null if it's been drawn over. */
    @Nullable
    public static DashPreset of(DashDesign design) {
        String code = design.name.isEmpty() ? design.code() : design.draft().named("").done().code();
        for (DashPreset preset : values()) {
            if (preset.design.code().equals(code)) {
                return preset;
            }
        }
        return null;
    }

    public Component displayName() {
        return Component.translatable("dashboard.reikocars.preset." + name().toLowerCase(Locale.ROOT));
    }
}
