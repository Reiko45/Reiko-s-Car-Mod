package com.reiko.cars.grips;

import com.reiko.cars.badge.Stamp;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.dashboard.Job;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Steering wheels and gear levers to start from. */
public enum GripPreset {
    /** Black leather, three spokes, nothing to say about it. */
    EVERYDAY(true, on -> { }),
    /** Big and thin, polished, on drilled spokes. */
    GENTLEMAN(true, on -> on.set(Choice.SIZE, 7).set(Choice.THICK, 1).set(Choice.GRIP, Choice.FINGERS).set(Choice.STUFF, Stuff.WALNUT).covered(0, 0, 0, 0, 0).spokes(Choice.DRILLED, Stuff.ALUMINUM, 2, 3, 6)
            .set(Choice.DISH, 2).set(Choice.HUB, Choice.CAP).set(Choice.HUB_COLOR, DashColor.BLACK).face(Choice.STAMPED, "horse", "", DashColor.GOLD)),
    /** Small, flat along the bottom, and marked at the top. */
    TRACK_DAY(true, on -> on.set(Choice.SIZE, 3).set(Choice.THICK, 5).shaped(22, 22, 22, 22, 22, 22, 21, 16, 13).set(Choice.GRIP, Choice.THUMBS).wrapped(Covering.SUEDE, DashColor.BLACK, Covering.LEATHER, DashColor.RED)
            .set(Choice.STITCH, Choice.HERRINGBONE).set(Choice.THREAD, DashColor.RED).set(Choice.MARK, 1).set(Choice.MARK_COLOR, DashColor.YELLOW).spokes(Choice.SLOTTED, Stuff.BLACK_STEEL, 1, 3, 5)
            .set(Choice.DISH, 3).set(Choice.HUB, Choice.RELEASE).set(Choice.HUB_COLOR, DashColor.RED).face(Choice.LETTERED, "star", "GO", DashColor.WHITE).set(Choice.PADDLES, 1).buttons(Job.LEFT, Job.RIGHT)),
    /** What's left of a wheel once nobody needs the top of it. */
    COCKPIT(true, on -> on.set(Choice.SIZE, 3).set(Choice.THICK, 6).shaped(20, 21, 24, 25, 24, 23, 24, 18, 14).set(Choice.OPEN_TOP, 3).set(Choice.GRIP, Choice.FACETED).set(Choice.STUFF, Stuff.CARBON)
            .covered(0, 0, 1, 1, 0).wrapped(Covering.PERFORATED, DashColor.BLACK, Covering.SUEDE, DashColor.CHARCOAL).set(Choice.STITCH, Choice.STRAIGHT).set(Choice.THREAD, DashColor.CYAN)
            .spokes(Choice.TWIN, Stuff.CARBON, 3, 3, 5).set(Choice.HUB, Choice.PAD).set(Choice.HUB_COLOR, DashColor.BLACK).face(Choice.STAMPED, "bolt", "", DashColor.CYAN).set(Choice.PADDLES, 1)
            .buttons(Job.LEFT, Job.RIGHT, Job.CRUISE, Job.HORN)),
    /** Cream, with chrome wires for spokes, and a ball to spin it by. */
    SUNDAY_CRUISE(true, on -> on.set(Choice.SIZE, 8).set(Choice.THICK, 1).set(Choice.STUFF, Stuff.RESIN).set(Choice.STUFF_COLOR, DashColor.CREAM).covered(0, 0, 0, 0, 0).spokes(Choice.BANJO, Stuff.ALUMINUM, 2, 3, 6)
            .set(Choice.DISH, 3).set(Choice.HUB_COLOR, DashColor.TEAL).face(Choice.STAMPED, "wing", "", DashColor.CREAM).set(Choice.SPINNER, 1)),
    /** Sunk in deep, for elbows. */
    GRAVEL(true, on -> on.set(Choice.SIZE, 4).set(Choice.THICK, 4).set(Choice.GRIP, Choice.THUMBS).wrapped(Covering.SUEDE, DashColor.NAVY, Covering.SUEDE, DashColor.ORANGE).covered(1, 1, 2, 1, 1)
            .set(Choice.STITCH, Choice.CROSS).set(Choice.THREAD, DashColor.WHITE).set(Choice.MARK, 2).set(Choice.MARK_COLOR, DashColor.ORANGE).spokes(Choice.SOLID, Stuff.ALUMINUM, 2, 2, 4, 6)
            .set(Choice.DISH, 6).set(Choice.HUB_COLOR, DashColor.NAVY).face(Choice.LETTERED, "star", "4X4", DashColor.WHITE)),
    /** A heart, in pink fur. */
    SWEETHEART(true, on -> on.set(Choice.SIZE, 6).set(Choice.THICK, 3).shaped(8, 21, 28, 27, 22, 17, 15, 17, 26).set(Choice.STUFF, Stuff.CHERRY).wrapped(Covering.FUR, DashColor.PINK, Covering.LEATHER, DashColor.WHITE)
            .set(Choice.STITCH, Choice.NO_STITCH).spokes(Choice.TAPERED, Stuff.BRASS, 1, 3, 6).set(Choice.HUB_COLOR, DashColor.RED).face(Choice.STAMPED, "heart", "", DashColor.WHITE)),
    /** Carved jade, and gold wherever that isn't. */
    EMPEROR(true, on -> on.set(Choice.SIZE, 5).set(Choice.THICK, 3).set(Choice.GRIP, Choice.TWISTED).set(Choice.STUFF, Stuff.JADE).covered(0, 0, 0, 0, 0).spokes(Choice.TAPERED, Stuff.BRASS, 3, 2, 4)
            .set(Choice.DISH, 2).set(Choice.HUB, Choice.PAD).set(Choice.HUB_COLOR, DashColor.OXBLOOD).face(Choice.STAMPED, "crown", "", DashColor.GOLD)),
    /** Every spoke there's room for, and cord where the hands go. */
    HELM(true, on -> on.set(Choice.SIZE, 9).set(Choice.THICK, 4).set(Choice.STUFF, Stuff.OAK).covered(0, 1, 0, 1, 0).wrapped(Covering.CORD, DashColor.CREAM, Covering.CORD, DashColor.TAN)
            .spokes(Choice.TAPERED, Stuff.MAHOGANY, 1, 0, 2, 4, 6).set(Choice.HUB, Choice.CAP).set(Choice.HUB_COLOR, DashColor.BRASS).face(Choice.STAMPED, "wave", "", DashColor.NAVY)),
    /** Nearly as wide as your shoulders. */
    LONG_HAUL(true, on -> on.set(Choice.SIZE, 11).set(Choice.THICK, 3).set(Choice.STUFF, Stuff.ACACIA).covered(0, 0, 1, 0, 1).wrapped(Covering.LEATHER, DashColor.SADDLE, Covering.LEATHER, DashColor.BLACK)
            .set(Choice.STITCH, Choice.LACE).set(Choice.THREAD, DashColor.CREAM).spokes(Choice.SOLID, Stuff.ALUMINUM, 1, 2, 4).set(Choice.HUB_COLOR, DashColor.GOLD).face(Choice.STAMPED, "eagle", "", DashColor.BROWN)
            .set(Choice.SPINNER, 1)),

    /** Round, black, and says where the gears are. */
    BLACK_BALL(false, on -> on.set(Choice.KNOB_STUFF, Stuff.RESIN).set(Choice.KNOB_COLOR, DashColor.BLACK)),
    EIGHT_BALL(false, on -> on.shaped(5, 9, 12, 14, 14, 13, 11, 7).set(Choice.TALL, 4).set(Choice.KNOB_COLOR, DashColor.BLACK).face(Choice.KNOB_LETTERED, "star", "8", DashColor.BLACK).set(Choice.KNOB_GROUND, DashColor.WHITE)
            .set(Choice.BASE_COLOR, DashColor.BLACK)),
    /** Turned from the solid, on hardly any lever at all. */
    SHORT_THROW(false, on -> on.shaped(6, 7, 7, 6, 6, 7, 9, 8).set(Choice.TALL, 4).set(Choice.KNOB_STUFF, Stuff.ALUMINUM).face(Choice.GEARS_6, "star", "", DashColor.RED).set(Choice.LEVER, 1).set(Choice.LEAN, 0)
            .set(Choice.BOOT, Choice.GATE).set(Choice.BASE_STUFF, Stuff.CARBON)),
    /** A pear of walnut on a long bent stick. */
    OLD_TIMER(false, on -> on.shaped(3, 5, 8, 11, 12, 12, 9, 5).set(Choice.TALL, 4).set(Choice.KNOB_STUFF, Stuff.WALNUT).face(Choice.GEARS_4, "star", "", DashColor.CREAM).set(Choice.KNOB_GROUND, DashColor.WALNUT)
            .set(Choice.COLLAR, Stuff.BRASS).set(Choice.LEVER, 6).set(Choice.LEAN, 2).set(Choice.BOOT, Choice.BELLOWS).set(Choice.BASE, Choice.PLATE).set(Choice.BASE_STUFF, Stuff.BLACK_STEEL)),
    /** For pulling, once, as hard as you can. */
    T_HANDLE(false, on -> on.shaped(4, 4, 4, 4, 4, 5, 5, 3).set(Choice.TALL, 7).set(Choice.ACROSS, 1).set(Choice.KNOB_STUFF, Stuff.BRASS).covered(0, 1, 0).wrapped(Covering.CORD, DashColor.BLACK, Covering.CORD, DashColor.RED)
            .face(Choice.PLAIN, "star", "", DashColor.WHITE).set(Choice.LEVER, 5).set(Choice.LEAN, 0).set(Choice.BOOT, Choice.GATE).set(Choice.BASE_STUFF, Stuff.ALUMINUM)),
    /** Leather, sewn up the back like a baseball. */
    DUGOUT(false, on -> on.shaped(5, 9, 11, 12, 12, 11, 9, 5).covered(1, 1, 1).wrapped(Covering.LEATHER, DashColor.WHITE, Covering.LEATHER, DashColor.SADDLE).set(Choice.KNOB_STITCH, Choice.CROSS).set(Choice.KNOB_THREAD, DashColor.RED)
            .set(Choice.KNOB_STUFF, Stuff.MAPLE).face(Choice.PLAIN, "star", "", DashColor.RED).set(Choice.BOOT_COLOR, DashColor.SADDLE).set(Choice.BASE_STUFF, Stuff.MAPLE)),
    /** Purple crystal, cut and twisted. */
    WIZARD(false, on -> on.shaped(4, 6, 9, 12, 13, 11, 7, 3).set(Choice.TALL, 6).set(Choice.SECTION, Choice.HEXAGON).set(Choice.TWIST, 2).set(Choice.KNOB_STUFF, Stuff.AMETHYST).face(Choice.PLAIN, "star", "", DashColor.GOLD)
            .set(Choice.COLLAR, Stuff.BRASS).set(Choice.LEVER_STUFF, Stuff.BRASS).set(Choice.BOOT_COLOR, DashColor.PURPLE).set(Choice.BASE_STUFF, Stuff.ONYX)),
    /** Red and shiny, with a twist all the way up. */
    BARBER(false, on -> on.shaped(6, 7, 7, 7, 7, 7, 7, 6).set(Choice.TALL, 7).set(Choice.SECTION, Choice.FLUTED).set(Choice.TWIST, 4).set(Choice.KNOB_COLOR, DashColor.RED).face(Choice.PLAIN, "star", "", DashColor.WHITE)
            .set(Choice.BASE_COLOR, DashColor.WHITE)),
    /** A bone, more or less, with a skull on it. */
    BONEYARD(false, on -> on.shaped(9, 10, 6, 4, 4, 6, 11, 10).set(Choice.TALL, 6).set(Choice.KNOB_STUFF, Stuff.BONE).face(Choice.KNOB_STAMPED, "skull", "", DashColor.BLACK).set(Choice.KNOB_GROUND, DashColor.CREAM)
            .set(Choice.COLLAR, Stuff.BLACK_STEEL).set(Choice.LEVER_STUFF, Stuff.BLACK_STEEL).set(Choice.LEVER, 5)),
    /** Heavy enough to change gear by itself. */
    HEAVYWEIGHT(false, on -> on.shaped(8, 11, 13, 14, 14, 13, 12, 10).set(Choice.TALL, 5).set(Choice.SECTION, Choice.OCTAGON).set(Choice.KNOB_STUFF, Stuff.BRASS).covered(0, 1, 0)
            .wrapped(Covering.LEATHER, DashColor.OXBLOOD, Covering.LEATHER, DashColor.BLACK).set(Choice.KNOB_STITCH, Choice.WHIP).set(Choice.KNOB_THREAD, DashColor.GOLD).face(Choice.GEARS_5, "star", "", DashColor.GOLD)
            .set(Choice.KNOB_GROUND, DashColor.OXBLOOD).set(Choice.LEVER, 2).set(Choice.BASE_STUFF, Stuff.WALNUT).set(Choice.BASE, Choice.TOWER));

    public static final List<GripPreset> WHEELS = Arrays.stream(values()).filter(each -> each.design.isWheel()).toList();
    public static final List<GripPreset> KNOBS = Arrays.stream(values()).filter(each -> !each.design.isWheel()).toList();

    public final GripDesign design;

    GripPreset(boolean wheel, Consumer<Draft> draws) {
        Draft draft = new Draft(GripDesign.plain(wheel));
        draws.accept(draft);
        design = draft.design;
    }

    public static List<GripPreset> of(boolean wheel) {
        return wheel ? WHEELS : KNOBS;
    }

    /** The one {@code design} still is, whatever it's called, or null if it's been changed. */
    @Nullable
    public static GripPreset of(GripDesign design) {
        GripDesign plain = design.name.isEmpty() ? design : design.named("");
        return Arrays.stream(values()).filter(preset -> preset.design.equals(plain)).findFirst().orElse(null);
    }

    public Component displayName() {
        return Component.translatable("grips.reikocars.preset." + name().toLowerCase(Locale.ROOT));
    }

    /** One that's being drawn up, a few things at a time. */
    private static final class Draft {
        private GripDesign design;

        private Draft(GripDesign design) {
            this.design = design;
        }

        private Draft set(Choice choice, int value) {
            design = design.with(choice, value);
            return this;
        }

        private Draft set(Choice choice, Enum<?> value) {
            return set(choice, value.ordinal());
        }

        private Draft shaped(int... out) {
            for (int i = 0; i < out.length; i++) {
                set(design.isWheel() ? Choice.out(i) : Choice.round(i), out[i]);
            }
            return this;
        }

        private Draft covered(int... zones) {
            for (int i = 0; i < zones.length; i++) {
                set(Choice.zone(design.isWheel(), i), zones[i]);
            }
            return this;
        }

        private Draft wrapped(Covering first, DashColor color, Covering second, DashColor other) {
            boolean wheel = design.isWheel();
            return set(wheel ? Choice.COVER_A : Choice.KNOB_COVER_A, first).set(wheel ? Choice.COLOR_A : Choice.KNOB_COLOR_A, color)
                    .set(wheel ? Choice.COVER_B : Choice.KNOB_COVER_B, second).set(wheel ? Choice.COLOR_B : Choice.KNOB_COLOR_B, other);
        }

        private Draft spokes(int style, Stuff stuff, int wide, int... places) {
            for (int i = 0; i < Choice.SPOKE_PLACES; i++) {
                int place = i;
                set(Choice.spoke(i), Arrays.stream(places).anyMatch(each -> each == place) ? 1 : 0);
            }
            return set(Choice.SPOKES, style).set(Choice.SPOKES_STUFF, stuff).set(Choice.SPOKES_WIDE, wide);
        }

        private Draft face(int what, String emblem, String letters, DashColor ink) {
            boolean wheel = design.isWheel();
            for (int i = 0; i < letters.length(); i++) {
                char letter = letters.charAt(i);
                set(Choice.letter(wheel, i), letter >= 'A' ? letter - 'A' + 1 : letter - '0' + 27);
            }
            return set(wheel ? Choice.FACE : Choice.KNOB_FACE, what).set(wheel ? Choice.EMBLEM : Choice.KNOB_EMBLEM, Math.max(0, Arrays.asList(Stamp.EMBLEMS).indexOf(emblem)))
                    .set(wheel ? Choice.INK : Choice.KNOB_INK, ink);
        }

        private Draft buttons(Job... jobs) {
            for (int i = 0; i < jobs.length; i++) {
                set(Choice.job(i), jobs[i]);
            }
            return set(Choice.BUTTONS, jobs.length / 2);
        }
    }
}
