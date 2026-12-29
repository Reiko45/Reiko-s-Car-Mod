package com.reiko.cars.badge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringUtil;
import org.jetbrains.annotations.Nullable;

/**
 * A car brand's own badge, as a player's drawn it: the brand's name, and its picture, {@link #SIZE} pixels square, row by row from the
 * top, a letter for each ({@link Ink}'s, or {@link #CLEAR} where there's nothing). It can be written out as a {@link #code}, a line of
 * text, for a friend.
 */
public record Badge(String name, String art) {
    public static final int SIZE = 24;
    public static final int PIXELS = SIZE * SIZE;
    public static final char CLEAR = '.';
    public static final int LONGEST_NAME = 24;
    public static final int LONGEST_CODE = 900;
    /** What a code starts with: the mod, and which way it's written. */
    private static final String MARK = "RKB1-";

    public static final Codec<Badge> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("name", "").forGetter(Badge::name),
            Codec.STRING.fieldOf("art").forGetter(Badge::art)
    ).apply(instance, Badge::new));

    public static final StreamCodec<ByteBuf, Badge> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(LONGEST_NAME), Badge::name,
            ByteBufCodecs.stringUtf8(PIXELS), Badge::art,
            Badge::new);

    /** Whatever it's given, what comes out is one that can be drawn. */
    public Badge {
        name = StringUtil.filterText(name).strip();
        name = name.length() > LONGEST_NAME ? name.substring(0, LONGEST_NAME).strip() : name;
        StringBuilder drawn = new StringBuilder(PIXELS);
        for (int i = 0; i < PIXELS; i++) {
            char ink = i < art.length() ? art.charAt(i) : CLEAR;
            drawn.append(Ink.isOne(ink) ? ink : CLEAR);
        }
        art = drawn.toString();
    }

    /** The ink at (x, y), or {@link #CLEAR}: it is all round it, too. */
    public char at(int x, int y) {
        return x < 0 || y < 0 || x >= SIZE || y >= SIZE ? CLEAR : art.charAt(y * SIZE + x);
    }

    /** Whether there's nothing drawn on it. */
    public boolean isBlank() {
        for (int i = 0; i < PIXELS; i++) {
            if (art.charAt(i) != CLEAR) {
                return false;
            }
        }
        return true;
    }

    /** The brand's name, or what it's called if it has none. */
    public Component title() {
        return name.isEmpty() ? Component.translatable("badge.reikocars.unnamed") : Component.literal(name);
    }

    public Badge named(String name) {
        return new Badge(name, art);
    }

    /** Its drawn part: from (x0, y0) up to (x1, y1), as {x0, y0, x1, y1}. All of it if it's blank. */
    public int[] bounds() {
        int[] at = {SIZE, SIZE, 0, 0};
        for (int i = 0; i < PIXELS; i++) {
            if (art.charAt(i) != CLEAR) {
                at[0] = Math.min(at[0], i % SIZE);
                at[1] = Math.min(at[1], i / SIZE);
                at[2] = Math.max(at[2], i % SIZE + 1);
                at[3] = Math.max(at[3], i / SIZE + 1);
            }
        }
        return at[2] == 0 ? new int[] {0, 0, SIZE, SIZE} : at;
    }

    // ---- as a code ----

    public String code() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION, true);
        try (DataOutputStream out = new DataOutputStream(new DeflaterOutputStream(bytes, deflater))) {
            byte[] called = name.getBytes(StandardCharsets.UTF_8);
            out.writeByte(called.length);
            out.write(called);
            out.write(art.getBytes(StandardCharsets.US_ASCII));
        } catch (IOException e) {
            throw new IllegalStateException("Couldn't write a badge's code", e);
        } finally {
            deflater.end();
        }
        byte[] body = bytes.toByteArray();
        byte[] all = new byte[body.length + 2];
        int check = check(body, body.length);
        all[0] = (byte) (check >> 8);
        all[1] = (byte) check;
        System.arraycopy(body, 0, all, 2, body.length);
        return MARK + Base64.getUrlEncoder().withoutPadding().encodeToString(all);
    }

    /** Two bytes that tell whether a code's been copied whole. */
    private static int check(byte[] body, int length) {
        CRC32 crc = new CRC32();
        crc.update(body, 0, length);
        return (int) (crc.getValue() & 0xFFFF);
    }

    /** What {@link #code} wrote, wherever it is in {@code text}; or null if it isn't there, or not all of it. */
    @Nullable
    public static Badge read(String text) {
        int from = text.indexOf(MARK);
        if (from < 0) {
            return null;
        }
        // It may have been broken over lines on its way here, and there may be more words after it: whichever way it's whole.
        StringBuilder letters = new StringBuilder();
        Badge found = null;
        for (int i = from + MARK.length(); i <= text.length() && letters.length() <= LONGEST_CODE; i++) {
            char c = i < text.length() ? text.charAt(i) : 0;
            if (c < 128 && (Character.isLetterOrDigit(c) || c == '-' || c == '_')) {
                letters.append(c);
                continue;
            }
            found = decode(letters.toString());
            if (found != null || !Character.isWhitespace(c)) {
                break;
            }
        }
        return found;
    }

    @Nullable
    private static Badge decode(String letters) {
        try {
            byte[] all = Base64.getUrlDecoder().decode(letters);
            if (all.length < 3) {
                return null;
            }
            byte[] body = java.util.Arrays.copyOfRange(all, 2, all.length);
            if (check(body, body.length) != ((all[0] & 255) << 8 | all[1] & 255)) {
                return null;
            }
            java.util.zip.Inflater inflater = new java.util.zip.Inflater(true);
            try (DataInputStream in = new DataInputStream(new InflaterInputStream(new ByteArrayInputStream(body), inflater))) {
                byte[] called = in.readNBytes(in.readUnsignedByte());
                byte[] drawn = in.readNBytes(PIXELS);
                return drawn.length < PIXELS ? null : new Badge(new String(called, StandardCharsets.UTF_8), new String(drawn, StandardCharsets.US_ASCII));
            } finally {
                inflater.end();
            }
        } catch (IllegalArgumentException | IOException e) {
            return null;
        }
    }
}
