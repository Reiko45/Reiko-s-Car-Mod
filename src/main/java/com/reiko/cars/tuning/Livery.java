package com.reiko.cars.tuning;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;
import org.jetbrains.annotations.Nullable;

/**
 * What's painted on a car over its paint: a race number (1 to 99 on roundels on its doors, 0 for none) and racing stripes (a dye
 * color, or none). A custom car's stripes come in several styles, and it can have flames and a second color too, each in a style
 * of its own; the other cars leave those out.
 *
 * <p>Colors are 0 for none, then the dyes in their usual order; flames have one more, {@link #FIRE}. All of it packs into one
 * number, the race number and the stripes' color first, as they were before there was anything else.
 */
public record Livery(int number, int stripes, Stripes stripeStyle, int flames, Flames flameStyle, int second, TwoTone secondStyle) {
    public static final int MAX_NUMBER = 99;
    /** How many colors there are for stripes and the second color, with none; flames have {@link #FIRE} on top. */
    public static final int COLORS = DyeColor.values().length + 1;
    /** Flames that go from yellow to red. */
    public static final int FIRE = COLORS;
    public static final Livery PLAIN = new Livery(0, 0);

    /** One of the ways to paint something. */
    public interface Style {
        String group();

        String name();

        /** "Twin". */
        default Component displayName() {
            return Component.translatable("livery.reikocars." + group() + "." + name().toLowerCase(Locale.ROOT));
        }
    }

    public enum Stripes implements Style {
        /** Two down the middle; one wide one with a thin one each side; the pair on the driver's side; and along the bottom of the doors. */
        TWIN, SINGLE, OFFSET, SIDE;

        @Override
        public String group() {
            return "stripes";
        }
    }

    public enum Flames implements Style {
        /** Back from the nose; the same, most of the way to the tail; and off the wheel arches. */
        NOSE, LONG, WHEELS;

        @Override
        public String group() {
            return "flames";
        }
    }

    public enum TwoTone implements Style {
        /** The second color below a line along the doors; above the windows; below a line that dips and kicks up; and behind a slant. */
        LOWER, ROOF, SWEEP, SLANT;

        @Override
        public String group() {
            return "two_tone";
        }
    }

    public static final Codec<Livery> CODEC = Codec.INT.xmap(Livery::unpack, Livery::pack);
    public static final StreamCodec<ByteBuf, Livery> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(Livery::unpack, Livery::pack);

    public Livery {
        number = Math.clamp(number, 0, MAX_NUMBER);
        stripes = Math.clamp(stripes, 0, COLORS - 1);
        flames = Math.clamp(flames, 0, FIRE);
        second = Math.clamp(second, 0, COLORS - 1);
        // What isn't there has no style, so two liveries that look the same are.
        stripeStyle = stripes == 0 ? Stripes.TWIN : stripeStyle;
        flameStyle = flames == 0 ? Flames.NOSE : flameStyle;
        secondStyle = second == 0 ? TwoTone.LOWER : secondStyle;
    }

    /** One with only what every car can have. */
    public Livery(int number, int stripes) {
        this(number, stripes, Stripes.TWIN, 0, Flames.NOSE, 0, TwoTone.LOWER);
    }

    public int pack() {
        return number | stripes << 7 | flames << 12 | second << 17 | stripeStyle.ordinal() << 22 | flameStyle.ordinal() << 24 | secondStyle.ordinal() << 26;
    }

    public static Livery unpack(int packed) {
        return new Livery(packed & 127, packed >> 7 & 31, style(Stripes.values(), packed >> 22), packed >> 12 & 31, style(Flames.values(), packed >> 24),
                packed >> 17 & 31, style(TwoTone.values(), packed >> 26));
    }

    private static <T> T style(T[] styles, int bits) {
        return styles[Math.min(bits & 3, styles.length - 1)];
    }

    public boolean isPlain() {
        return number == 0 && stripes == 0 && flames == 0 && second == 0;
    }

    /** As much of it as an ordinary car can have. */
    public Livery ordinary() {
        return new Livery(number, stripes);
    }

    /** The stripes' color, or null for none. */
    @Nullable
    public DyeColor stripeColor() {
        return dye(stripes);
    }

    /** The dye {@code color} stands for, or null for none (or for {@link #FIRE}). */
    @Nullable
    public static DyeColor dye(int color) {
        return color == 0 || color >= FIRE ? null : DyeColor.byId(color - 1);
    }

    /** "Light Blue", "Fire" or "None". */
    public static Component colorName(int color) {
        DyeColor dye = dye(color);
        return dye != null ? Component.translatable("color.minecraft." + dye.getName())
                : Component.translatable(color == FIRE ? "livery.reikocars.fire" : "livery.reikocars.none");
    }

    public static int color(@Nullable DyeColor dye) {
        return dye == null ? 0 : dye.getId() + 1;
    }

    public static Livery of(int number, @Nullable DyeColor stripes) {
        return new Livery(number, color(stripes));
    }

    public Livery withStripes(@Nullable DyeColor color, Stripes style) {
        return new Livery(number, color(color), style, flames, flameStyle, second, secondStyle);
    }

    /** With flames in {@code color}: a dye's, or {@link #FIRE}. */
    public Livery withFlames(int color, Flames style) {
        return new Livery(number, stripes, stripeStyle, color, style, second, secondStyle);
    }

    public Livery withSecond(@Nullable DyeColor color, TwoTone style) {
        return new Livery(number, stripes, stripeStyle, flames, flameStyle, color(color), style);
    }
}
