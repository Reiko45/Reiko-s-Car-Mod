package com.reiko.cars.bodykit;

import com.reiko.cars.dashboard.DashColor;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/**
 * Everything about a grille, a bumper or a spoiler that's one of a few: what it's made of, how thick it is, which pattern's across it. A design has a number for
 * each of those that has to do with what it's for (see {@link KitDesign#get}). They're saved in this order, so new ones go last.
 */
public enum Dial {
    // ---- what it's made of ----
    /** What {@link Skin#ENAMEL} is, and whatever else on it has a color of its own. */
    ACCENT(DashColor.values().length, DashColor.RED.ordinal(), Look.COLOR, "gfrs"),
    FRAME(Skin.values().length, Skin.CHROME.ordinal(), Look.SKIN, "g"),
    AROUND(Skin.values().length, Skin.PAINTED.ordinal(), Look.SKIN, "g"),
    BARS(Skin.values().length, Skin.CHROME.ordinal(), Look.SKIN, "g"),
    COVER(Skin.values().length, Skin.PAINTED.ordinal(), Look.SKIN, "fr"),
    MESH(Skin.values().length, Skin.BLACK.ordinal(), Look.SKIN, "fr"),
    WING(Skin.values().length, Skin.PAINTED.ordinal(), Look.SKIN, "s"),
    ENDS(Skin.values().length, Skin.BLACK.ordinal(), Look.SKIN, "s"),
    LEGS(Skin.values().length, Skin.BLACK.ordinal(), Look.SKIN, "s"),
    /** What can be seen between the bars: {@link Behind}. */
    BEHIND(Behind.values().length, 0, Look.WORD, "g"),
    // ---- a grille's shape ----
    COUNT(3, 0, Look.COUNT, "g"),
    RIM(8, 2, Look.STEP, "g"),
    PROUD(8, 1, Look.STEP, "g"),
    FILL(Fill.values().length, Fill.BARS.ordinal(), Look.WORD, "g"),
    /** How far it is from one bar to the next, and how wide they are; in a bumper's openings too. */
    PITCH(10, 4, Look.STEP, "gfr"),
    THICK(8, 2, Look.STEP, "gfr"),
    /** How far in from the front of the frame they are. */
    DEEP(4, 1, Look.STEP, "g"),
    NOSE(Nose.values().length, 0, Look.WORD, "g"),
    BOW(8, 2, Look.STEP, "g"),
    LEAN(7, 3, Look.LEAN, "g"),
    // ---- a bumper's ----
    MAKE(Make.values().length, 0, Look.WORD, "fr"),
    /** How its edges go from one place to the next. */
    EDGE(2, 0, Look.WORD, "frs"),
    SECTION(Section.values().length, 0, Look.WORD, "fr"),
    SWELL(8, 2, Look.STEP, "fr"),
    /** How thick what it's made of is. */
    GAUGE(5, 1, Look.STEP, "frs"),
    // ---- a spoiler's ----
    MOUNT(Mount.values().length, 0, Look.WORD, "s"),
    WIDTH(8, 4, Look.STEP, "s"),
    ANGLE(16, 4, Look.ANGLE, "s"),
    CAMBER(4, 1, Look.STEP, "s"),
    PLANES(3, 0, Look.COUNT, "s"),
    GAP(8, 3, Look.STEP, "s"),
    GURNEY(4, 0, Look.STEP, "s"),
    PLATES(8, 0, Look.STEP, "s"),
    LEG_PAIRS(3, 0, Look.COUNT, "s"),
    SPREAD(8, 4, Look.STEP, "s");

    /** How a row on the screen shows it. */
    public enum Look {
        COLOR, SKIN, WORD, STEP, COUNT, LEAN, ANGLE
    }

    /** What's behind a grille's bars. */
    public enum Behind {
        DARK, MESH, PAINTED,
        /** Whatever's under the hood. */
        OPEN
    }

    /** How a grille goes from one side to the other. */
    public enum Nose {
        FLAT, ROUND, POINTED, HOLLOW
    }

    /** What a bumper's put together from. */
    public enum Make {
        SHEET, TUBES
    }

    /** What a bumper's like from top to bottom, seen from the side. */
    public enum Section {
        FLAT, ROUND, CREASED, STEPPED, CHIN, TUCKED, SCOOPED, RIBBED;

        /** How much of its {@link Dial#SWELL} it sticks out {@code down} from its top, 0 to 1. */
        float at(float down) {
            return switch (this) {
                case FLAT -> 0.0F;
                case ROUND -> (float) Math.sqrt(Math.max(0.0F, 1.0F - (2.0F * down - 1.0F) * (2.0F * down - 1.0F)));
                case CREASED -> 1.0F - Math.abs(2.0F * down - 1.0F);
                case STEPPED -> Math.clamp((down - 0.44F) / 0.08F, 0.0F, 1.0F);
                case CHIN -> down * down;
                case TUCKED -> 1.0F - down * down;
                case SCOOPED -> (2.0F * down - 1.0F) * (2.0F * down - 1.0F);
                case RIBBED -> down <= 0.04F || down >= 0.96F ? 0.0F : (int) ((down - 0.04F) / 0.92F * 5.0F) % 2 == 0 ? 1.0F : 0.35F;
            };
        }

        /** Where from top to bottom it has to be bent, for it to look like that. */
        float[] bends() {
            return switch (this) {
                case FLAT -> new float[] {0.0F, 1.0F};
                case ROUND -> new float[] {0.0F, 0.07F, 0.22F, 0.5F, 0.78F, 0.93F, 1.0F};
                case CREASED -> new float[] {0.0F, 0.5F, 1.0F};
                case STEPPED -> new float[] {0.0F, 0.44F, 0.52F, 1.0F};
                case CHIN, TUCKED -> new float[] {0.0F, 0.3F, 0.55F, 0.8F, 1.0F};
                case SCOOPED -> new float[] {0.0F, 0.18F, 0.36F, 0.5F, 0.64F, 0.82F, 1.0F};
                case RIBBED -> new float[] {0.0F, 0.041F, 0.22F, 0.228F, 0.404F, 0.412F, 0.588F, 0.596F, 0.772F, 0.78F, 0.959F, 1.0F};
            };
        }
    }

    /** What a spoiler stands on. */
    public enum Mount {
        /** Nothing: it comes straight up out of the trunk. */
        DECK, POSTS, SWAN,
        /** Its own end plates, that go all the way down. */
        SIDES,
        /** One fin, in the middle. */
        FIN
    }

    /** How many there are to pick from, and which one it is till somebody says otherwise. */
    public final int count;
    public final int first;
    public final Look look;
    /** What it's for: the first letters of those. */
    private final String on;

    Dial(int count, int first, Look look, String on) {
        this.count = count;
        this.first = first;
        this.look = look;
        this.on = on;
    }

    /** Whether something that's for {@code what} has one of these. */
    public boolean isFor(KitDesign.What what) {
        return on.indexOf(what.letter) >= 0;
    }

    /** How many bits it's saved in. */
    int bits() {
        return 32 - Integer.numberOfLeadingZeros(count - 1);
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** "How wide", and more about it. */
    public Component displayName() {
        return Component.translatable("bodykit.reikocars.dial." + id());
    }

    public Component hint() {
        return Component.translatable("bodykit.reikocars.dial." + id() + ".hint");
    }

    /** What number {@code which} of them is called. */
    public Component name(int which) {
        return switch (look) {
            case COLOR -> DashColor.values()[which].displayName();
            case SKIN -> Skin.values()[which].displayName();
            case WORD -> Component.translatable("bodykit.reikocars." + id() + "." + words().get(which));
            case STEP -> Component.literal(Integer.toString(which));
            case COUNT -> Component.literal(Integer.toString(which + 1));
            case LEAN -> which == first ? Component.translatable("bodykit.reikocars.lean.upright") : Component.translatable("bodykit.reikocars.lean." + (which < first ? "back" : "forward"), Math.abs(which - first));
            case ANGLE -> Component.translatable("bodykit.reikocars.degrees", which * KitDesign.DEGREES);
        };
    }

    private List<String> words() {
        Enum<?>[] all = switch (this) {
            case BEHIND -> Behind.values();
            case FILL -> Fill.values();
            case NOSE -> Nose.values();
            case MAKE -> Make.values();
            case EDGE -> com.reiko.cars.dashboard.DashDesign.Edge.values();
            case SECTION -> Section.values();
            case MOUNT -> Mount.values();
            default -> new Enum<?>[0];
        };
        return java.util.Arrays.stream(all).map(each -> each.name().toLowerCase(Locale.ROOT)).toList();
    }
}
