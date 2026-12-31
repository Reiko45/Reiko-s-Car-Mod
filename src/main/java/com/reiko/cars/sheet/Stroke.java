package com.reiko.cars.sheet;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

/**
 * One thing done to a panel: with which tool, on the front fenders or the back ones or both, and on the other side of a hood or a roof too if it's
 * {@code mirrored}. It goes from one point of the pattern to another, bent toward a third between them; {@code width} pixels either way, and from one
 * height to another. How {@code even} the hand was goes from 0 to 100. It's all kept in bytes, so that the same stroke is the same everywhere.
 */
public record Stroke(SheetTool tool, int ends, boolean mirrored, boolean backward, int round, int x0, int y0, int x1, int y1, int x2, int y2, int broad, int from, int to,
        int even) {
    public static final int FRONT = 1;
    public static final int REAR = 2;
    public static final int BOTH = FRONT | REAR;
    /** How many bytes one takes. */
    static final int BYTES = 12;
    /** What a pixel of height comes to, and one of width. */
    private static final float HEIGHTS = 16.0F;
    private static final float WIDTHS = 16.0F;
    /** How round a scoop can be, at most. */
    public static final int ROUND = 7;

    public static final StreamCodec<ByteBuf, Stroke> STREAM_CODEC = StreamCodec.of((buffer, stroke) -> buffer.writeBytes(stroke.bytes()), buffer -> {
        byte[] bytes = new byte[BYTES];
        buffer.readBytes(bytes);
        return of(bytes, 0);
    });

    public Stroke {
        ends = Mth.clamp(ends, FRONT, BOTH);
        round = Mth.clamp(round, 0, ROUND);
        x0 = Mth.clamp(x0, 0, 255);
        y0 = Mth.clamp(y0, 0, 255);
        x1 = Mth.clamp(x1, 0, 255);
        y1 = Mth.clamp(y1, 0, 255);
        x2 = Mth.clamp(x2, 0, 255);
        y2 = Mth.clamp(y2, 0, 255);
        broad = Mth.clamp(broad, Math.round(tool.narrowest * WIDTHS), Math.round(tool.widest * WIDTHS));
        from = Mth.clamp(from, Math.round(tool.lowest * HEIGHTS), Math.round(tool.highest * HEIGHTS));
        to = Mth.clamp(to, Math.round(tool.lowest * HEIGHTS), Math.round(tool.highest * HEIGHTS));
        even = Mth.clamp(even, 0, 100);
        backward &= tool.faces();
    }

    /** One along a line from {@code a} to {@code b} by way of {@code middle}, each as shares of the pattern's width and height, from 0 to 1. */
    public static Stroke of(SheetTool tool, int ends, boolean mirrored, boolean backward, int round, float[] a, float[] middle, float[] b, float width, float from, float to, int even) {
        return new Stroke(tool, ends, mirrored, backward, round, share(a[0]), share(a[1]), share(middle[0]), share(middle[1]), share(b[0]), share(b[1]), Math.round(width * WIDTHS),
                Math.round(from * HEIGHTS), Math.round(to * HEIGHTS), even);
    }

    private static int share(float at) {
        return Math.round(Mth.clamp(at, 0.0F, 1.0F) * 255.0F);
    }

    public float width() {
        return broad / WIDTHS;
    }

    /** How high it is {@code along} its way, from 0 to 1. */
    public float high(float along) {
        return Mth.lerp(along, from, to) / HEIGHTS;
    }

    public Stroke withEven(int even) {
        return new Stroke(tool, ends, mirrored, backward, round, x0, y0, x1, y1, x2, y2, broad, from, to, even);
    }

    public boolean isOn(int end) {
        return (ends & end) != 0;
    }

    byte[] bytes() {
        return new byte[] {(byte) (tool.ordinal() | ends << 4 | (mirrored ? 64 : 0) | (backward ? 128 : 0)), (byte) round, (byte) broad, (byte) even,
                (byte) x0, (byte) y0, (byte) x1, (byte) y1, (byte) x2, (byte) y2, (byte) from, (byte) to};
    }

    static Stroke of(byte[] bytes, int at) {
        int first = bytes[at] & 255;
        return new Stroke(SheetTool.ALL.get(first & 7), Math.max(FRONT, first >> 4 & BOTH), (first & 64) != 0, (first & 128) != 0, bytes[at + 1], bytes[at + 4] & 255, bytes[at + 5] & 255,
                bytes[at + 6] & 255, bytes[at + 7] & 255, bytes[at + 8] & 255, bytes[at + 9] & 255, bytes[at + 2] & 255, bytes[at + 10], bytes[at + 11], bytes[at + 3]);
    }
}
