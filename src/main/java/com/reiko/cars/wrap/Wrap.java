package com.reiko.cars.wrap;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.registry.ModDataComponents;
import io.netty.buffer.ByteBuf;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.zip.CRC32;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * A design a player's drawn to go all over a car: its name, who drew it, its {@link View#PIXELS pixels} (each {@link #CLEAR}, where the
 * car's own paint shows, or one of its {@link #COLORS} colors), and how shiny it is. It never changes: it's drawn on a {@link Sketch}.
 *
 * <p>It's saved and sent packed up ({@link #packed}), a few hundred bytes for a simple one and never more than about 20,000; and a line of
 * text with that in it, its {@link #code}, takes it to a friend.
 */
public final class Wrap {
    /** Colors on a wrap's palette, numbered from 1. */
    public static final int COLORS = 31;
    public static final int CLEAR = 0;
    public static final int LONGEST_NAME = 24;
    public static final int LONGEST_AUTHOR = 16;
    /** How shiny a wrap can be: every finish of paint that doesn't turn to a second color. */
    public static final List<PaintFinish> FINISHES = List.of(PaintFinish.STANDARD, PaintFinish.GLOSS, PaintFinish.MATTE, PaintFinish.METALLIC, PaintFinish.FLAKE,
            PaintFinish.CHROME);
    /** The colors a new one starts with: the dyes, in their usual order, and some more. (Codes only say which ones are different, so these must stay.) */
    private static final int[] USUAL = {0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52, 0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432,
            0x5E7C16, 0xB02E26, 0x1D1D21, 0xD9DEE3, 0xE7B93C, 0xB87333, 0x0E2A5C, 0x0B4F3C, 0x6B0F1A, 0xF2E6CF, 0xC9A27A, 0xFF4A1C, 0xFF2D87, 0xB49BE8, 0x8DE0C4, 0xA8D8FF,
            0x2FE06B, 0x5A6B3B};
    /** What a code starts with: the mod, and which way it's written. */
    private static final String MARK = "RKW1-";
    /** As many letters as the longest there could be has, and some to spare. */
    public static final int LONGEST_CODE = 40_000;
    private static final int MOST_BYTES = 24_000;
    /** Which way it's packed: squeezed, or five bits for every pixel, for the rare one that's nothing but noise. */
    private static final int SQUEEZED = 1;
    private static final int FLAT = 2;

    public static final Wrap BLANK = new Wrap("", "", PaintFinish.STANDARD, USUAL, new byte[View.PIXELS]);

    public static final Codec<Wrap> CODEC = Codec.BYTE_BUFFER.comapFlatMap(buffer -> {
        byte[] bytes = new byte[buffer.remaining()];
        buffer.duplicate().get(bytes);
        Wrap wrap = unpack(bytes);
        return wrap == null ? DataResult.error(() -> "Not a car wrap") : DataResult.success(wrap);
    }, wrap -> ByteBuffer.wrap(wrap.packed()));

    public static final StreamCodec<ByteBuf, Wrap> STREAM_CODEC = ByteBufCodecs.byteArray(MOST_BYTES).map(Wrap::unpacked, Wrap::packed);

    public final String name;
    public final String author;
    public final PaintFinish finish;
    private final int[] palette;
    private final byte[] pixels;
    private final boolean blank;
    private final int hash;
    private byte @Nullable [] packed;

    /** Whatever it's given, what comes out is one that can be drawn. {@code palette} has {@link #COLORS} colors, red, green and blue. */
    public Wrap(String name, String author, PaintFinish finish, int[] palette, byte[] pixels) {
        this.name = tidy(name, LONGEST_NAME);
        this.author = tidy(author, LONGEST_AUTHOR);
        this.finish = FINISHES.contains(finish) ? finish : PaintFinish.STANDARD;
        this.palette = Arrays.copyOf(palette, COLORS);
        for (int i = 0; i < COLORS; i++) {
            this.palette[i] = i < palette.length ? palette[i] & 0xFFFFFF : USUAL[i];
        }
        this.pixels = Arrays.copyOf(pixels, View.PIXELS);
        boolean any = false;
        for (int i = 0; i < View.PIXELS; i++) {
            this.pixels[i] &= 31;
            any |= this.pixels[i] != CLEAR;
        }
        this.blank = !any;
        this.hash = 31 * (31 * (31 * Arrays.hashCode(this.pixels) + Arrays.hashCode(this.palette)) + this.finish.ordinal()) + this.name.hashCode();
    }

    private static String tidy(String text, int longest) {
        text = StringUtil.filterText(text).strip();
        return text.length() > longest ? text.substring(0, longest).strip() : text;
    }

    /** The colors a new one has. */
    public static int[] usualColors() {
        return USUAL.clone();
    }

    /** Which color pixel {@code index} is (see {@link View#index}), or {@link #CLEAR}. */
    public int at(int index) {
        return pixels[index];
    }

    /** Color {@code number}, from 1: red, green and blue. */
    public int color(int number) {
        return palette[number - 1];
    }

    public byte[] pixels() {
        return pixels.clone();
    }

    public int[] palette() {
        return palette.clone();
    }

    /** Whether there's nothing drawn on it. */
    public boolean isBlank() {
        return blank;
    }

    /** Its name, or what it's called if it has none. */
    public Component title() {
        return name.isEmpty() ? Component.translatable("wrap.reikocars.unnamed") : Component.literal(name);
    }

    public Wrap by(String author) {
        return new Wrap(name, author, finish, palette, pixels);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Wrap wrap && hash == wrap.hash && finish == wrap.finish && name.equals(wrap.name) && author.equals(wrap.author)
                && Arrays.equals(palette, wrap.palette) && Arrays.equals(pixels, wrap.pixels);
    }

    @Override
    public int hashCode() {
        return hash;
    }

    @Override
    public String toString() {
        return "Wrap[" + (blank ? "blank" : name + " by " + author + ", " + packed().length + " bytes") + "]";
    }

    /** Says what's on the car {@code stack} is, if it's wrapped. */
    public static void addTo(List<Component> tooltip, ItemStack stack) {
        Wrap wrap = stack.get(ModDataComponents.WRAP.get());
        if (wrap != null) {
            tooltip.add(Component.translatable("item.reikocars.car.wrap", wrap.title()).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }

    // ---- packed up ----

    /** All of it, in as few bytes as it'll go in: which way it's packed, its finish, its name and author, the colors that aren't the usual ones, and its pixels. */
    public byte[] packed() {
        byte[] done = packed;
        if (done == null) {
            byte[] squeezed = Squeeze.write(pixels);
            boolean flat = squeezed.length > View.PIXELS * 5 / 8;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            out.write(flat ? FLAT : SQUEEZED);
            out.write(finish.ordinal());
            for (String text : new String[] {name, author}) {
                byte[] letters = text.getBytes(StandardCharsets.UTF_8);
                out.write(letters.length);
                out.writeBytes(letters);
            }
            int different = 0;
            for (int i = 0; i < COLORS; i++) {
                different |= palette[i] != USUAL[i] ? 1 << i : 0;
            }
            for (int shift = 0; shift < 32; shift += 8) {
                out.write(different >> shift);
            }
            for (int i = 0; i < COLORS; i++) {
                if ((different >> i & 1) != 0) {
                    out.write(palette[i] >> 16);
                    out.write(palette[i] >> 8);
                    out.write(palette[i]);
                }
            }
            out.writeBytes(flat ? flat(pixels) : squeezed);
            packed = done = out.toByteArray();
        }
        return done;
    }

    private static byte[] flat(byte[] pixels) {
        byte[] out = new byte[pixels.length * 5 / 8];
        for (int i = 0; i < pixels.length * 5; i++) {
            out[i / 8] |= (byte) ((pixels[i / 5] >> i % 5 & 1) << i % 8);
        }
        return out;
    }

    /** What {@link #packed} made, or a blank one if that's not what it is. */
    public static Wrap unpacked(byte[] in) {
        Wrap wrap = unpack(in);
        return wrap == null ? BLANK : wrap;
    }

    /** What {@link #packed} made; or null if that's not what it is. */
    @Nullable
    private static Wrap unpack(byte[] in) {
        try {
            int way = in[0];
            int finish = in[1];
            if (way != SQUEEZED && way != FLAT || in.length > MOST_BYTES || finish < 0 || finish >= PaintFinish.SPRAYED.size()) {
                return null;
            }
            int at = 2;
            String[] texts = new String[2];
            for (int i = 0; i < 2; i++) {
                int length = in[at++] & 255;
                texts[i] = new String(in, at, length, StandardCharsets.UTF_8);
                at += length;
            }
            int different = 0;
            for (int shift = 0; shift < 32; shift += 8) {
                different |= (in[at++] & 255) << shift;
            }
            int[] palette = USUAL.clone();
            for (int i = 0; i < COLORS; i++) {
                if ((different >> i & 1) != 0) {
                    palette[i] = (in[at] & 255) << 16 | (in[at + 1] & 255) << 8 | in[at + 2] & 255;
                    at += 3;
                }
            }
            byte[] pixels;
            if (way == FLAT) {
                pixels = new byte[View.PIXELS];
                for (int i = 0; i < View.PIXELS * 5; i++) {
                    pixels[i / 5] |= (byte) ((in[at + i / 8] >> i % 8 & 1) << i % 5);
                }
            } else {
                pixels = Squeeze.read(in, at);
            }
            return new Wrap(texts[0], texts[1], PaintFinish.SPRAYED.get(finish), palette, pixels);
        } catch (IndexOutOfBoundsException e) {
            return null; // (there isn't as much of it as it says)
        }
    }

    // ---- as a code ----

    public String code() {
        byte[] body = packed();
        byte[] all = new byte[body.length + 2];
        int check = check(body);
        all[0] = (byte) (check >> 8);
        all[1] = (byte) check;
        System.arraycopy(body, 0, all, 2, body.length);
        return MARK + Base64.getUrlEncoder().withoutPadding().encodeToString(all);
    }

    /** Two bytes that tell whether a code's been copied whole. */
    private static int check(byte[] body) {
        CRC32 crc = new CRC32();
        crc.update(body);
        return (int) (crc.getValue() & 0xFFFF);
    }

    /** What {@link #code} wrote, wherever it is in {@code text}; or null if it isn't there, or not all of it. */
    @Nullable
    public static Wrap read(String text) {
        int from = text.indexOf(MARK);
        if (from < 0) {
            return null;
        }
        // It may have been broken over lines on its way here, and there may be more words after it: whichever way it's whole.
        StringBuilder letters = new StringBuilder();
        for (int i = from + MARK.length(); i <= text.length() && letters.length() <= LONGEST_CODE; i++) {
            char c = i < text.length() ? text.charAt(i) : 0;
            if (c < 128 && (Character.isLetterOrDigit(c) || c == '-' || c == '_')) {
                letters.append(c);
                continue;
            }
            Wrap found = decode(letters.toString());
            if (found != null || !Character.isWhitespace(c)) {
                return found;
            }
        }
        return null;
    }

    @Nullable
    private static Wrap decode(String letters) {
        try {
            byte[] all = Base64.getUrlDecoder().decode(letters);
            if (all.length < 3) {
                return null;
            }
            byte[] body = Arrays.copyOfRange(all, 2, all.length);
            return check(body) != ((all[0] & 255) << 8 | all[1] & 255) ? null : unpack(body);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
