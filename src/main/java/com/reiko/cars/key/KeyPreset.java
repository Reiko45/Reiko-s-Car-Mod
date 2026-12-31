package com.reiko.cars.key;

import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.dashboard.Finish;
import com.reiko.cars.key.KeyDesign.Cut;
import com.reiko.cars.key.KeyDesign.Edge;
import com.reiko.cars.key.KeyDesign.Join;
import com.reiko.cars.key.KeyDesign.Thick;
import com.reiko.cars.key.KeyThing.Kind;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Keys to start from. */
public enum KeyPreset {
    /** What any car might come with. */
    DAILY(on -> {
        on.form(KeyForm.REMOTE).built(Edge.SOFT, Thick.MEDIUM, Join.FIXED, Cut.EDGE, Metal.STEEL).clad(Finish.VINYL, DashColor.BLACK, 0, DashColor.SILVER);
        button(on, FobButton.LOCK, 32, 27, 14, 0, DashColor.CHARCOAL, DashColor.WHITE);
        button(on, FobButton.TRUNK, 32, 44, 14, 0, DashColor.CHARCOAL, DashColor.WHITE);
        button(on, FobButton.PANIC, 32, 61, 14, 0, DashColor.CHARCOAL, DashColor.RED);
    }),
    /** Nothing but metal: the kind that's been in a drawer since before there were buttons. */
    OLD_TIMER(on -> {
        on.form(KeyForm.OVAL).built(Edge.SOFT, Thick.CARD, Join.BARE, Cut.EDGE, Metal.BRASS).hung(Metal.BRASS, Keychain.TAG, DashColor.SADDLE);
        emblem(on, "crown", 32, 40, 20, 1, DashColor.BRASS);
        words(on, 32, 58, 7, 1, DashColor.BRASS, "1932");
    }),
    /** One round button, and a flick of the wrist. */
    SPORT(on -> {
        on.form(KeyForm.SLAB).built(Edge.SHARP, Thick.SLIM, Join.FLIP, Cut.GROOVE, Metal.BLACK).clad(Finish.CARBON, DashColor.CHARCOAL, 1, DashColor.RED).hung(Metal.BLACK, Keychain.NONE, DashColor.RED);
        button(on, FobButton.LOCK, 32, 31, 14, 1, DashColor.BLACK, DashColor.RED);
        button(on, FobButton.START, 32, 48, 14, 0, DashColor.RED, DashColor.WHITE);
        button(on, FobButton.TRUNK, 32, 65, 14, 1, DashColor.BLACK, DashColor.RED);
    }),
    /** Shaped like the car it's for, with a button for its engine under the hood. */
    SUPERCAR(on -> {
        on.form(KeyForm.CAR).built(Edge.SOFT, Thick.MEDIUM, Join.HIDDEN, Cut.GROOVE, Metal.STEEL).clad(Finish.PAINTED, DashColor.RED, 0, DashColor.BLACK).hung(Metal.STEEL, Keychain.NONE, DashColor.RED);
        button(on, FobButton.LOCK, 32, 52, 13, 0, DashColor.BLACK, DashColor.WHITE);
        button(on, FobButton.START, 32, 67, 13, 0, DashColor.BLACK, DashColor.RED);
        emblem(on, "horse", 32, 28, 16, 1, DashColor.GOLD);
    }),
    /** Walnut and gold. */
    GRAND_TOURER(on -> {
        on.form(KeyForm.PEBBLE).built(Edge.SOFT, Thick.MEDIUM, Join.RING, Cut.EDGE, Metal.GOLD).clad(Finish.WOOD, DashColor.WALNUT, 2, DashColor.GOLD).hung(Metal.GOLD, Keychain.TAG, DashColor.OXBLOOD);
        button(on, FobButton.LOCK, 32, 38, 13, 0, DashColor.GOLD, DashColor.WALNUT);
        button(on, FobButton.FIND, 23, 55, 13, 0, DashColor.GOLD, DashColor.WALNUT);
        button(on, FobButton.TRUNK, 41, 55, 13, 0, DashColor.GOLD, DashColor.WALNUT);
        words(on, 32, 69, 5, 1, DashColor.GOLD, "GT");
    }),
    /** For whoever has everybody's heart. */
    SWEETHEART(on -> {
        on.form(KeyForm.HEART).built(Edge.SOFT, Thick.CHUNKY, Join.FIXED, Cut.DOUBLE, Metal.COPPER).clad(Finish.GLOSS, DashColor.PINK, 1, DashColor.WHITE).hung(Metal.GOLD, Keychain.HEART, DashColor.RED);
        button(on, FobButton.LOCK, 23, 40, 13, 0, DashColor.WHITE, DashColor.MAGENTA);
        button(on, FobButton.FIND, 41, 40, 13, 0, DashColor.WHITE, DashColor.MAGENTA);
        button(on, FobButton.PANIC, 32, 54, 11, 0, DashColor.WHITE, DashColor.RED);
    }),
    /** It's been dropped in a river, and it was fine. */
    TRAIL(on -> {
        on.form(KeyForm.SHIELD).built(Edge.SHARP, Thick.CHUNKY, Join.FIXED, Cut.EDGE, Metal.STEEL).clad(Finish.VINYL, DashColor.OLIVE, 3, DashColor.BLACK).hung(Metal.BLACK, Keychain.BELL, DashColor.ORANGE);
        button(on, FobButton.LOCK, 32, 30, 13, 2, DashColor.BLACK, DashColor.ORANGE);
        button(on, FobButton.LIGHTS, 32, 46, 13, 1, DashColor.BLACK, DashColor.AMBER);
        emblem(on, "mountain", 32, 62, 15, 0, DashColor.ORANGE);
    }),
    /** For after dark. */
    MIDNIGHT(on -> {
        on.form(KeyForm.COFFIN).built(Edge.SHARP, Thick.SLIM, Join.HIDDEN, Cut.GROOVE, Metal.BURNT).clad(Finish.GLOSS, DashColor.BLACK, 1, DashColor.PURPLE).hung(Metal.BURNT, Keychain.SKULL, DashColor.WHITE);
        button(on, FobButton.LOCK, 32, 28, 13, 3, DashColor.BLACK, DashColor.CYAN);
        button(on, FobButton.LIGHTS, 32, 44, 13, 3, DashColor.BLACK, DashColor.MAGENTA);
        button(on, FobButton.START, 32, 60, 13, 3, DashColor.BLACK, DashColor.LIME);
        stone(on, 32, 74, 5, 2, KeyThing.Gem.AMETHYST);
    }),
    /** For a car that comes when it's called. */
    BUTLER(on -> {
        on.form(KeyForm.SLAB).built(Edge.SOFT, Thick.SLIM, Join.HIDDEN, Cut.GROOVE, Metal.STEEL).clad(Finish.BRUSHED, DashColor.SILVER, 1, DashColor.CHARCOAL).hung(Metal.STEEL, Keychain.NONE, DashColor.RED);
        button(on, FobButton.LOCK, 24, 27, 13, 1, DashColor.CHARCOAL, DashColor.ICE);
        button(on, FobButton.START, 40, 27, 13, 1, DashColor.CHARCOAL, DashColor.ICE);
        button(on, FobButton.COME, 32, 44, 13, 2, DashColor.CYAN, DashColor.WHITE);
        button(on, FobButton.AHEAD, 24, 61, 13, 1, DashColor.CHARCOAL, DashColor.CYAN);
        button(on, FobButton.BACK, 40, 61, 13, 1, DashColor.CHARCOAL, DashColor.CYAN);
        button(on, FobButton.PARK, 32, 77, 11, 1, DashColor.CHARCOAL, DashColor.CYAN);
    }),
    /** A crown, a lot of gold, and stones all round. */
    ROYAL(on -> {
        on.form(KeyForm.ROUND).built(Edge.SOFT, Thick.MEDIUM, Join.FIXED, Cut.DOUBLE, Metal.GOLD).clad(Finish.LEATHER, DashColor.PURPLE, 3, DashColor.GOLD).hung(Metal.GOLD, Keychain.STAR, DashColor.GOLD);
        emblem(on, "crown", 32, 37, 16, 1, DashColor.GOLD);
        button(on, FobButton.LOCK, 24, 56, 13, 0, DashColor.GOLD, DashColor.PURPLE);
        button(on, FobButton.DOOR, 40, 56, 13, 0, DashColor.GOLD, DashColor.PURPLE);
        stone(on, 15, 46, 5, 0, KeyThing.Gem.RUBY);
        stone(on, 49, 46, 5, 0, KeyThing.Gem.RUBY);
        stone(on, 32, 69, 5, 0, KeyThing.Gem.DIAMOND);
    }),
    /** Paws off. */
    PAWS(on -> {
        on.form(KeyForm.ROUND).built(Edge.SOFT, Thick.CHUNKY, Join.FIXED, Cut.EDGE, Metal.STEEL).clad(Finish.SUEDE, DashColor.TAN, 0, DashColor.CREAM).hung(Metal.STEEL, Keychain.POMPOM, DashColor.CREAM);
        button(on, FobButton.LOCK, 20, 38, 11, 0, DashColor.BROWN, DashColor.CREAM);
        button(on, FobButton.FIND, 32, 32, 11, 0, DashColor.BROWN, DashColor.CREAM);
        button(on, FobButton.PANIC, 44, 38, 11, 0, DashColor.BROWN, DashColor.CREAM);
        button(on, FobButton.DOOR, 32, 56, 20, 0, DashColor.BROWN, DashColor.CREAM);
    }),
    /** Plain enough that nobody'll want to keep it. */
    VALET(on -> {
        on.form(KeyForm.HEXAGON).built(Edge.SHARP, Thick.CARD, Join.FIXED, Cut.EDGE, Metal.STEEL).clad(Finish.VINYL, DashColor.GRAY, 1, DashColor.YELLOW).hung(Metal.STEEL, Keychain.TAG, DashColor.YELLOW);
        words(on, 32, 34, 7, 0, DashColor.YELLOW, "VALET");
        button(on, FobButton.LOCK, 32, 52, 14, 0, DashColor.CHARCOAL, DashColor.WHITE);
    });

    public final KeyDesign design;

    KeyPreset(Consumer<KeyDesign.Draft> how) {
        KeyDesign.Draft draft = new KeyDesign.Draft();
        how.accept(draft);
        design = draft.done();
    }

    private static void button(KeyDesign.Draft on, FobButton job, int x, int y, int size, int style, DashColor a, DashColor b) {
        on.put(KeyThing.button(job, x, y, size, style, a, b));
    }

    private static void emblem(KeyDesign.Draft on, String which, int x, int y, int size, int style, DashColor color) {
        int what = java.util.Arrays.asList(com.reiko.cars.badge.Stamp.EMBLEMS).indexOf(which);
        on.put(new KeyThing(Kind.EMBLEM, 0, 0, size, size, style, color, color, what, "").middle(x, y));
    }

    private static void words(KeyDesign.Draft on, int x, int y, int high, int style, DashColor color, String text) {
        on.put(new KeyThing(Kind.WORDS, 0, 0, 1, high, style, color, color, 0, text).middle(x, y));
    }

    private static void stone(KeyDesign.Draft on, int x, int y, int size, int style, KeyThing.Gem gem) {
        on.put(new KeyThing(Kind.STONE, 0, 0, size, size, style, DashColor.WHITE, DashColor.WHITE, gem.ordinal(), "").middle(x, y));
    }

    /** The one {@code design} is, whatever it's called, or null if it's been changed. */
    @Nullable
    public static KeyPreset of(KeyDesign design) {
        for (KeyPreset each : values()) {
            if (each.design.equals(design)) {
                return each;
            }
        }
        return null;
    }

    public Component displayName() {
        return Component.translatable("key.reikocars.preset." + name().toLowerCase(Locale.ROOT));
    }
}
