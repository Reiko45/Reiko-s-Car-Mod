package com.reiko.cars.speaker;

import com.reiko.cars.badge.Stamp;
import com.reiko.cars.dashboard.DashColor;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Speaker boxes to start from. */
public enum BoxPreset {
    /** One twelve in gray carpet. It fits in nearly anything, and it does what it's told. */
    EVERYDAY(on -> on.size(64, 36, 32, 0)),
    /** Two little ones, for where there's no room. */
    TIGHT_FIT(on -> on.size(66, 26, 24, 4).speakers(2, 8, Woofer.STREET).cone(BoxChoice.POLY, DashColor.CHARCOAL, BoxChoice.DOME, DashColor.CHARCOAL).covered(BoxChoice.CARPET, DashColor.BLACK)),
    /** Two twelves, with a port between them: louder all over. */
    DAILY_THUNDER(on -> on.size(92, 42, 52, 10).speakers(2, 12, Woofer.STREET).cone(BoxChoice.WOVEN, DashColor.BLACK, BoxChoice.FLAT, DashColor.RED).set(BoxChoice.RING, DashColor.RED)
            .ported(1, 18, 38).set(BoxChoice.BRACES, 1).covered(BoxChoice.CARPET, DashColor.CHARCOAL).corners(BoxChoice.CAPS, DashColor.BLACK)),
    /** One fifteen that's in no hurry, tuned so low you feel it more than you hear it. */
    LONG_NOTE(on -> on.size(76, 60, 50, 0).speakers(1, 15, Woofer.LONG_THROW).cone(BoxChoice.PAPER, DashColor.BLACK, BoxChoice.DOME, DashColor.BLACK).slotted(1, 41, 29).set(BoxChoice.BRACES, 2)
            .set(BoxChoice.WALL, 2).covered(BoxChoice.QUILTED, DashColor.OXBLOOD).set(BoxChoice.SURROUND, DashColor.OXBLOOD).corners(BoxChoice.STUDDED, DashColor.GOLD)),
    /** See right through it: two tens that play at each other, and light. */
    GLASS_HOUSE(on -> on.size(84, 40, 56, 0).set(BoxChoice.KIND, BoxTuning.BANDPASS).set(BoxChoice.SPLIT, 3).speakers(2, 10, Woofer.STREET)
            .cone(BoxChoice.POLY, DashColor.WHITE, BoxChoice.BULLET, DashColor.SILVER).ported(1, 16, 52).set(BoxChoice.PORT_COLOR, DashColor.SILVER).set(BoxChoice.WOOD, BoxWood.ACRYLIC)
            .covered(BoxChoice.BARE, DashColor.BLACK).set(BoxChoice.BRACES, 1).corners(BoxChoice.EDGED, DashColor.SILVER).lit(BoxChoice.INSIDE, DashColor.CYAN)),
    /** Six tens in three rows of two and a van to put them in. */
    WALL_OF_TENS(on -> on.size(110, 72, 44, 6).speakers(6, 10, Woofer.STREET).cone(BoxChoice.PAPER, DashColor.CHARCOAL, BoxChoice.FLAT, DashColor.SILVER).set(BoxChoice.RING, DashColor.SILVER)
            .set(BoxChoice.BRACES, 2).covered(BoxChoice.VINYL, DashColor.BLACK).corners(BoxChoice.CAPS, DashColor.SILVER).set(BoxChoice.GRILLE, BoxChoice.BARS)),
    /** Just the one, but what a one. */
    BIG_EIGHTEEN(on -> on.size(84, 72, 62, 0).speakers(1, 18, Woofer.LONG_THROW).cone(BoxChoice.CARBON, DashColor.CHARCOAL, BoxChoice.DOME, DashColor.CHARCOAL).slotted(1, 48, 25)
            .set(BoxChoice.BRACES, 3).set(BoxChoice.WALL, 2).set(BoxChoice.WOOD, BoxWood.BIRCH).covered(BoxChoice.GLOSS, DashColor.NAVY).set(BoxChoice.RING, DashColor.COPPER).set(BoxChoice.PORT_COLOR, DashColor.COPPER)),
    /** For parking lots and picnics: it does the rest of the music too, and it lights up. */
    PARTY_PIECE(on -> on.size(92, 46, 44, 8).speakers(2, 12, Woofer.THRIFT).cone(BoxChoice.POLY, DashColor.MAGENTA, BoxChoice.DOME, DashColor.CYAN).set(BoxChoice.TWEETERS, 1).set(BoxChoice.BRACES, 1)
            .covered(BoxChoice.TREAD, DashColor.SILVER).corners(BoxChoice.EDGED, DashColor.BLACK).lit(BoxChoice.RINGS, DashColor.CYAN)),
    /** Bare oak and brass, like something out of somebody's living room. */
    OLD_OAK(on -> on.size(92, 58, 60, 0).speakers(2, 15, Woofer.THRIFT).cone(BoxChoice.PAPER, DashColor.CREAM, BoxChoice.DOME, DashColor.BROWN).set(BoxChoice.SURROUND, DashColor.SADDLE)
            .set(BoxChoice.RING, DashColor.BRASS).set(BoxChoice.WOOD, BoxWood.OAK).set(BoxChoice.BRACES, 1).set(BoxChoice.STUFFING, 2).covered(BoxChoice.BARE, DashColor.OLIVE).corners(BoxChoice.CAPS, DashColor.BRASS)),
    /** It does one thing. */
    ONE_LOUD_THING(on -> on.size(156, 66, 72, 0).speakers(2, 15, Woofer.COMPETITION).cone(BoxChoice.CARBON, DashColor.BLACK, BoxChoice.FLAT, DashColor.YELLOW).set(BoxChoice.EMBLEM, emblem("skull"))
            .set(BoxChoice.SURROUND, DashColor.YELLOW).set(BoxChoice.RING, DashColor.BLACK).slotted(2, 60, 36).set(BoxChoice.WOOD, BoxWood.BAMBOO).set(BoxChoice.WALL, 3).set(BoxChoice.BRACES, 3)
            .covered(BoxChoice.GLOSS, DashColor.BLACK).set(BoxChoice.PORT_COLOR, DashColor.YELLOW).lettered("LOUD", DashColor.YELLOW));

    public static final List<BoxPreset> ALL = List.of(values());

    public final BoxDesign design;

    BoxPreset(Consumer<Draft> draws) {
        Draft draft = new Draft();
        draws.accept(draft);
        design = draft.design;
    }

    static int emblem(String name) {
        return Arrays.asList(Stamp.EMBLEMS).indexOf(name) + 1;
    }

    /** The one {@code design} still is, whatever it's called, or null if it's been changed. */
    @Nullable
    public static BoxPreset of(BoxDesign design) {
        BoxDesign plain = design.name.isEmpty() ? design : design.named("");
        return ALL.stream().filter(preset -> preset.design.equals(plain)).findFirst().orElse(null);
    }

    public Component displayName() {
        return Component.translatable("speaker.reikocars.preset." + name().toLowerCase(Locale.ROOT));
    }

    /** One that's being drawn up, a few things at a time. */
    private static final class Draft {
        private BoxDesign design = BoxDesign.plain();

        private Draft set(BoxChoice choice, int value) {
            design = design.with(choice, value);
            return this;
        }

        private Draft set(BoxChoice choice, Enum<?> value) {
            return set(choice, value.ordinal());
        }

        private Draft size(int wide, int tall, int deep, int leans) {
            return set(BoxChoice.WIDE, (wide - BoxDesign.LEAST_WIDE) / 2).set(BoxChoice.TALL, (tall - BoxDesign.LEAST_TALL) / 2).set(BoxChoice.DEEP, (deep - BoxDesign.LEAST_DEEP) / 2).set(BoxChoice.SLANT, leans / 2);
        }

        private Draft speakers(int count, int inches, Woofer model) {
            return set(BoxChoice.CONES, count - 1).set(BoxChoice.SIZE, Arrays.binarySearch(Woofer.INCHES, inches)).set(BoxChoice.MODEL, model);
        }

        private Draft cone(int stuff, DashColor color, int cap, DashColor other) {
            return set(BoxChoice.CONE, stuff).set(BoxChoice.CONE_COLOR, color).set(BoxChoice.CAP, cap).set(BoxChoice.CAP_COLOR, other);
        }

        /** With round ports {@code across} centimeters, tuned to {@code hertz}. */
        private Draft ported(int count, int across, float hertz) {
            if (design.kind() == BoxTuning.SEALED) {
                set(BoxChoice.KIND, BoxTuning.PORTED);
            }
            set(BoxChoice.PORTS, count - 1).set(BoxChoice.PORT_WIDE, across - 5);
            design = design.tuned(hertz);
            return this;
        }

        /** With slots {@code across} centimeters, tuned to {@code hertz}. */
        private Draft slotted(int count, int across, float hertz) {
            set(BoxChoice.KIND, BoxTuning.PORTED).set(BoxChoice.SLOT, 1).set(BoxChoice.PORTS, count - 1).set(BoxChoice.PORT_WIDE, Math.round((across - 12) / 2.4F));
            design = design.tuned(hertz);
            return this;
        }

        private Draft covered(int cover, DashColor color) {
            return set(BoxChoice.COVER, cover).set(BoxChoice.COLOR, color);
        }

        private Draft corners(int corners, DashColor color) {
            return set(BoxChoice.CORNERS, corners).set(BoxChoice.CORNER_COLOR, color);
        }

        private Draft lit(int light, DashColor color) {
            return set(BoxChoice.LIGHT, light).set(BoxChoice.LIGHT_COLOR, color);
        }

        private Draft lettered(String text, DashColor ink) {
            design = design.lettered(text);
            return set(BoxChoice.INK, ink);
        }
    }
}
