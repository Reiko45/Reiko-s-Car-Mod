package com.reiko.cars.plating;

import com.reiko.cars.wheels.WheelLetters;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.Nullable;

/**
 * What's been cut into a part at an Engraver's Bench.
 *
 * @param place where on it the pattern goes
 * @param size how big that is, 0 to {@link #BIGGEST}
 * @param fill what's been put in the cuts
 * @param enamel the color of that, if it's {@link Fill#ENAMEL}
 * @param words what it says, across the widest place there is on each side of it; "" for nothing
 * @param cut how cleanly it's been cut, 0 to 100
 */
public record Engraving(EngravingPattern pattern, Place place, int size, Fill fill, DyeColor enamel, String words, int cut) {
    public static final int BIGGEST = 3;
    /** The most letters there's room for. */
    public static final int LONGEST = 16;
    public static final Engraving PLAIN = new Engraving(EngravingPattern.ready("scrolls"), Place.ALL_OVER, 1, Fill.BARE, DyeColor.RED, "", 100);

    /** All over it; in a band round its middle; or once, in the widest place there is. */
    public enum Place {
        ALL_OVER, BAND, ONCE;

        public Component displayName() {
            return word("place", this);
        }
    }

    /** What the cuts are filled with: nothing, black ink, gold leaf, silver leaf, or enamel in any dye's color. */
    public enum Fill {
        BARE, INK, GOLD, SILVER, ENAMEL;

        public Component displayName() {
            return word("fill", this);
        }
    }

    private static Component word(String what, Enum<?> which) {
        return Component.translatable("plating.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT));
    }

    public Engraving {
        size = Mth.clamp(size, 0, BIGGEST);
        cut = Mth.clamp(cut, 0, 100);
        enamel = fill == Fill.ENAMEL ? enamel : DyeColor.RED; // (so two that look the same are the same)
        words = tidy(words);
    }

    /** {@code words} in the letters there are. */
    private static String tidy(String words) {
        StringBuilder out = new StringBuilder();
        for (char letter : words.toUpperCase(Locale.ROOT).toCharArray()) {
            if (WheelLetters.has(letter) && out.length() < LONGEST) {
                out.append(letter);
            }
        }
        return out.toString().strip();
    }

    /** How far it is across all of the pattern, in the model's pixels: a sixteenth of a block each. */
    public float across() {
        return 6.0F * (float) Math.pow(2.0, size / 2.0); // (6, 8.5, 12 and 17)
    }

    public boolean isEmpty() {
        return pattern.isEmpty() && words.isEmpty();
    }

    public Engraving withPattern(EngravingPattern pattern) {
        return new Engraving(pattern, place, size, fill, enamel, words, cut);
    }

    public Engraving withPlace(Place place) {
        return new Engraving(pattern, place, size, fill, enamel, words, cut);
    }

    public Engraving withSize(int size) {
        return new Engraving(pattern, place, Math.floorMod(size, BIGGEST + 1), fill, enamel, words, cut);
    }

    public Engraving withFill(Fill fill, DyeColor enamel) {
        return new Engraving(pattern, place, size, fill, enamel, words, cut);
    }

    public Engraving withWords(String words) {
        return new Engraving(pattern, place, size, fill, enamel, words, cut);
    }

    public Engraving withCut(int cut) {
        return new Engraving(pattern, place, size, fill, enamel, words, cut);
    }

    /** What to call it: "Scrollwork", the words on it, or an engraving of somebody's own. */
    public Component displayName() {
        int ready = pattern.ready();
        return !words.isEmpty() ? Component.literal("\u201c" + words + "\u201d") : ready >= 0 ? EngravingPattern.READY.get(ready).displayName()
                : Component.translatable("plating.reikocars.pattern.own");
    }

    // ---- as bytes ----

    /** One that's all there is to it, but for {@link #pattern} if it's somebody's own: then that's after it. */
    byte[] bytes() {
        byte[] text = words.getBytes(StandardCharsets.US_ASCII);
        int ready = pattern.ready();
        byte[] out = new byte[5 + text.length + (ready < 0 ? EngravingPattern.BYTES : 0)];
        out[0] = (byte) (place.ordinal() | size << 2 | fill.ordinal() << 4);
        out[1] = (byte) enamel.getId();
        out[2] = (byte) cut;
        out[3] = (byte) ready;
        out[4] = (byte) text.length;
        System.arraycopy(text, 0, out, 5, text.length);
        if (ready < 0) {
            System.arraycopy(pattern.bytes(), 0, out, 5 + text.length, EngravingPattern.BYTES);
        }
        return out;
    }

    /** What {@link #bytes} made, from {@code from} on; null if it isn't one. */
    @Nullable
    static Engraving of(byte[] in, int from) {
        if (in.length < from + 5) {
            return null;
        }
        int fill = in[from] >> 4 & 15;
        int place = in[from] & 3;
        int ready = in[from + 3];
        int letters = in[from + 4];
        int end = from + 5 + letters;
        if (fill >= Fill.values().length || place >= Place.values().length || ready >= EngravingPattern.READY.size() || letters < 0 || letters > LONGEST
                || in.length < end + (ready < 0 ? EngravingPattern.BYTES : 0)) {
            return null;
        }
        return new Engraving(ready < 0 ? EngravingPattern.of(Arrays.copyOfRange(in, end, end + EngravingPattern.BYTES)) : EngravingPattern.READY.get(ready).pattern(),
                Place.values()[place], in[from] >> 2 & 3, Fill.values()[fill], DyeColor.byId(in[from + 1] & 15), new String(in, from + 5, letters, StandardCharsets.US_ASCII), in[from + 2]);
    }
}
