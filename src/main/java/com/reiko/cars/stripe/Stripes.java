package com.reiko.cars.stripe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.registry.ModDataComponents;
import com.reiko.cars.wrap.View;
import io.netty.buffer.ByteBuf;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.zip.CRC32;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** All the lines that have been painted on a car by hand, in the order they were. It never changes: painting one more makes another. */
public final class Stripes {
    public static final int MOST_LINES = 500;
    public static final int MOST_POINTS = 6000;
    public static final Stripes NONE = new Stripes(List.of());
    private static final int WRITTEN = 1;
    private static final int MOST_BYTES = 60_000;
    /** What a code starts with: the mod, and which way it's written. */
    private static final String MARK = "RKP1-";
    public static final int LONGEST_CODE = 90_000;

    public static final Codec<Stripes> CODEC = Codec.BYTE_BUFFER.comapFlatMap(buffer -> {
        byte[] bytes = new byte[buffer.remaining()];
        buffer.duplicate().get(bytes);
        Stripes stripes = unpack(bytes);
        return stripes == null ? DataResult.error(() -> "Not pinstripes") : DataResult.success(stripes);
    }, stripes -> ByteBuffer.wrap(stripes.packed()));

    public static final StreamCodec<ByteBuf, Stripes> STREAM_CODEC = ByteBufCodecs.byteArray(MOST_BYTES).map(Stripes::unpacked, Stripes::packed);

    public final List<Line> lines;
    private final int points;
    private final int hash;
    private byte @Nullable [] packed;

    /** As many of {@code lines} as there's room for. */
    public Stripes(List<Line> lines) {
        int points = 0;
        List<Line> kept = new ArrayList<>();
        for (Line line : lines) {
            if (line.count() == 0) {
                continue;
            }
            if (kept.size() >= MOST_LINES || points + line.count() > MOST_POINTS) {
                break;
            }
            kept.add(line);
            points += line.count();
        }
        this.lines = List.copyOf(kept);
        this.points = points;
        this.hash = this.lines.hashCode();
    }

    public boolean isNone() {
        return lines.isEmpty();
    }

    /** How full of paint it is: 0 for none, 1 for not one more place. */
    public float full() {
        return Math.max(lines.size() / (float) MOST_LINES, points / (float) MOST_POINTS);
    }

    /** How many pulls of the brush are on it. */
    public int pulls() {
        return (int) lines.stream().filter(line -> !line.joined).count();
    }

    public boolean hasRoomFor(List<Line> more) {
        return lines.size() + more.size() <= MOST_LINES && points + more.stream().mapToInt(Line::count).sum() <= MOST_POINTS;
    }

    public Stripes with(List<Line> more) {
        List<Line> all = new ArrayList<>(lines);
        all.addAll(more);
        return new Stripes(all);
    }

    /** Without the last pull of the brush. */
    public Stripes withoutLast() {
        int end = lines.size() - 1;
        while (end > 0 && lines.get(end).joined) {
            end--;
        }
        return end <= 0 ? NONE : new Stripes(lines.subList(0, end));
    }

    /**
     * With a rag gone over it: {@code rag}'s places are where it went and its width how wide it is. A line that's on both sides of the car
     * comes off both.
     */
    public Stripes wiped(Line rag) {
        float[] spots = new float[rag.count() * 3];
        float[] others = new float[spots.length];
        for (int i = 0; i < spots.length; i++) {
            spots[i] = rag.at(i / 3, i % 3);
            others[i] = i % 3 == 0 ? -spots[i] : spots[i];
        }
        float reach = rag.width / (float) Line.FINE;
        List<Line> out = new ArrayList<>();
        boolean begun = false;
        for (Line line : lines) {
            begun &= line.joined;
            List<Line> left = List.of(line);
            if (line.view == rag.view) {
                left = line.wiped(spots, reach);
            }
            if (line.mirrored && line.view == rag.view.other()) {
                left = left.stream().flatMap(bit -> bit.wiped(others, reach).stream()).toList();
            }
            for (Line bit : left) {
                out.add(bit.joined == begun ? bit : bit.with(bit.points(), begun));
                begun = true; // (what's left of a pull is still one pull, wherever it starts now)
            }
        }
        Stripes stripes = new Stripes(out);
        return stripes.equals(this) ? this : stripes;
    }

    /** With every place moved the way {@code move} does, in pixels; or with whatever that says null of left out. */
    public Stripes moved(java.util.function.UnaryOperator<float[]> move) {
        List<Line> out = new ArrayList<>();
        for (Line line : lines) {
            int[] points = new int[line.count() * 3];
            int n = 0;
            for (int i = 0; i < line.count(); i++) {
                float[] at = move.apply(new float[] {line.at(i, 0), line.at(i, 1), line.at(i, 2)});
                if (at != null) {
                    for (int k = 0; k < 3; k++) {
                        points[n++] = Math.round(at[k] * Line.FINE);
                    }
                }
            }
            if (n > 0) {
                out.add(line.with(Arrays.copyOf(points, n), line.joined && !out.isEmpty()));
            }
        }
        return new Stripes(out);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Stripes stripes && hash == stripes.hash && lines.equals(stripes.lines);
    }

    @Override
    public int hashCode() {
        return hash;
    }

    @Override
    public String toString() {
        return "Stripes[" + lines.size() + " lines, " + points + " places]";
    }

    /** Says that the car {@code stack} is has been striped. */
    public static void addTo(List<Component> tooltip, ItemStack stack) {
        Stripes stripes = stack.get(ModDataComponents.STRIPES.get());
        if (stripes != null && !stripes.isNone()) {
            tooltip.add(Component.translatable(stripes.pulls() == 1 ? "item.reikocars.car.striped_one" : "item.reikocars.car.striped", stripes.pulls()).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }

    // ---- packed up ----

    /** Every line, squeezed: what's the same as on the one before isn't written again, and each place is how far it is from the last. */
    public byte[] packed() {
        byte[] done = packed;
        if (done == null) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            write(out, lines.size());
            Line before = null;
            for (Line line : lines) {
                boolean same = before != null && before.color == line.color && before.sort == line.sort && before.width == line.width;
                out.write(line.view.ordinal() | line.sort.ordinal() << 3 | (line.mirrored ? 32 : 0) | (line.joined ? 64 : 0) | (same ? 128 : 0));
                if (!same) {
                    out.write(line.color >> 16);
                    out.write(line.color >> 8);
                    out.write(line.color);
                    out.write(line.width);
                }
                write(out, line.count());
                for (int i = 0; i < line.count() * 3; i++) {
                    int by = line.points()[i] - (i < 3 ? 0 : line.points()[i - 3]);
                    write(out, by << 1 ^ by >> 31);
                }
                before = line;
            }
            Deflater deflater = new Deflater(9, true);
            deflater.setInput(out.toByteArray());
            deflater.finish();
            ByteArrayOutputStream squeezed = new ByteArrayOutputStream();
            squeezed.write(WRITTEN);
            byte[] some = new byte[4096];
            while (!deflater.finished()) {
                squeezed.write(some, 0, deflater.deflate(some));
            }
            deflater.end();
            packed = done = squeezed.toByteArray();
        }
        return done;
    }

    private static void write(ByteArrayOutputStream out, int number) {
        while ((number & ~127) != 0) {
            out.write(number & 127 | 128);
            number >>>= 7;
        }
        out.write(number);
    }

    /** What {@link #packed} made, or none if that's not what it is. */
    public static Stripes unpacked(byte[] in) {
        Stripes stripes = in.length == 0 ? NONE : unpack(in);
        return stripes == null ? NONE : stripes;
    }

    /** What {@link #packed} made; or null if that's not what it is. */
    @Nullable
    private static Stripes unpack(byte[] in) {
        if (in.length < 2 || in[0] != WRITTEN || in.length > MOST_BYTES) {
            return null;
        }
        Inflater inflater = new Inflater(true);
        try {
            inflater.setInput(in, 1, in.length - 1);
            // (As much as there could be of it, and no more, whatever it says.)
            byte[] all = new byte[MOST_LINES * 8 + MOST_POINTS * 9 + 16];
            int length = inflater.inflate(all);
            return new Reader(all, length).read();
        } catch (DataFormatException | IndexOutOfBoundsException e) {
            return null;
        } finally {
            inflater.end();
        }
    }

    private static final class Reader {
        private final byte[] in;
        private int at;

        private Reader(byte[] in, int length) {
            this.in = Arrays.copyOf(in, length);
        }

        private int number() {
            int out = 0;
            for (int shift = 0; shift < 35; shift += 7) {
                int next = in[at++];
                out |= (next & 127) << shift;
                if (next >= 0) {
                    break;
                }
            }
            return out;
        }

        @Nullable
        private Stripes read() {
            int count = number();
            if (count < 0 || count > MOST_LINES) {
                return null;
            }
            List<Line> lines = new ArrayList<>();
            int color = 0xFFFFFF;
            int width = 8;
            Line.Sort sort = Line.Sort.ENAMEL;
            for (int n = 0; n < count; n++) {
                int flags = in[at++];
                if ((flags & 7) >= View.ALL.length || (flags >> 3 & 3) >= Line.Sort.ALL.size()) {
                    return null;
                }
                if ((flags & 128) == 0) {
                    color = (in[at] & 255) << 16 | (in[at + 1] & 255) << 8 | in[at + 2] & 255;
                    width = in[at + 3] & 255;
                    at += 4;
                }
                sort = Line.Sort.ALL.get(flags >> 3 & 3);
                int points = number();
                if (points < 0 || points > Line.MOST_POINTS) {
                    return null;
                }
                int[] places = new int[points * 3];
                for (int i = 0; i < places.length; i++) {
                    int by = number();
                    places[i] = (by >>> 1 ^ -(by & 1)) + (i < 3 ? 0 : places[i - 3]);
                }
                lines.add(new Line(View.ALL[flags & 7], color, sort, width, (flags & 32) != 0, (flags & 64) != 0, places));
            }
            return new Stripes(lines);
        }
    }

    // ---- as a code ----

    /** All of it as a line of text, to send to a friend. */
    public String code() {
        byte[] body = packed();
        byte[] all = new byte[body.length + 2];
        int check = check(body);
        all[0] = (byte) (check >> 8);
        all[1] = (byte) check;
        System.arraycopy(body, 0, all, 2, body.length);
        return MARK + Base64.getUrlEncoder().withoutPadding().encodeToString(all);
    }

    private static int check(byte[] body) {
        CRC32 crc = new CRC32();
        crc.update(body);
        return (int) (crc.getValue() & 0xFFFF);
    }

    /** What {@link #code} wrote, wherever it is in {@code text}, broken over lines or not; or null if it isn't there, or not all of it. */
    @Nullable
    public static Stripes read(String text) {
        int from = text.indexOf(MARK);
        if (from < 0) {
            return null;
        }
        StringBuilder letters = new StringBuilder();
        for (int i = from + MARK.length(); i <= text.length() && letters.length() <= LONGEST_CODE; i++) {
            char c = i < text.length() ? text.charAt(i) : 0;
            if (c < 128 && (Character.isLetterOrDigit(c) || c == '-' || c == '_')) {
                letters.append(c);
                continue;
            }
            Stripes found = decode(letters.toString());
            if (found != null || !Character.isWhitespace(c)) {
                return found;
            }
        }
        return null;
    }

    @Nullable
    private static Stripes decode(String letters) {
        try {
            byte[] all = Base64.getUrlDecoder().decode(letters);
            if (all.length < 4) {
                return null;
            }
            byte[] body = Arrays.copyOfRange(all, 2, all.length);
            return check(body) != ((all[0] & 255) << 8 | all[1] & 255) ? null : unpack(body);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
