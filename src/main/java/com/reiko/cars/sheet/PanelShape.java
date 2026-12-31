package com.reiko.cars.sheet;

import com.google.common.collect.Interner;
import com.google.common.collect.Interners;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.CustomPart;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * The shape somebody's worked a panel into: what of, and everything that's been done to it, in order. How high the metal stands anywhere comes from
 * that, and so does what the panel's worth to a car. There's only ever one of each shape, so two that look alike are the same thing.
 */
public final class PanelShape {
    /** How much can be done to one. */
    public static final int MOST = 40;
    /** How many pieces a stroke's curve is taken in. */
    private static final int BITS = 12;
    private static final Interner<PanelShape> ALL = Interners.newWeakInterner();
    private static final AtomicInteger COUNT = new AtomicInteger();

    public static final Codec<PanelShape> CODEC = Codec.STRING.comapFlatMap(code -> {
        PanelShape shape = of(code);
        return shape == null ? DataResult.error(() -> "Not a panel's shape: " + code) : DataResult.success(shape);
    }, PanelShape::code);
    public static final StreamCodec<ByteBuf, PanelShape> STREAM_CODEC = ByteBufCodecs.byteArray(2 + MOST * Stroke.BYTES).map(bytes -> {
        PanelShape shape = of(bytes);
        return shape == null ? of(Panel.HOOD, SheetMetal.STEEL, List.of()) : shape;
    }, shape -> shape.bytes);

    public final Panel panel;
    public final SheetMetal metal;
    public final List<Stroke> strokes;
    /** Its number, while the game's running: no two shapes have the same. */
    public final int number = COUNT.incrementAndGet();
    private final byte[] bytes;
    /** Each stroke's curve, as points in the pattern's pixels. */
    private final float[][] curves;
    private final Map<Object, Object> made = new ConcurrentHashMap<>();

    private PanelShape(Panel panel, SheetMetal metal, List<Stroke> strokes) {
        this.panel = panel;
        this.metal = metal;
        this.strokes = strokes;
        this.bytes = new byte[2 + strokes.size() * Stroke.BYTES];
        bytes[0] = (byte) panel.ordinal();
        bytes[1] = (byte) metal.ordinal();
        this.curves = new float[strokes.size()][];
        for (int i = 0; i < strokes.size(); i++) {
            System.arraycopy(strokes.get(i).bytes(), 0, bytes, 2 + i * Stroke.BYTES, Stroke.BYTES);
            curves[i] = curve(strokes.get(i));
        }
    }

    public static PanelShape of(Panel panel, SheetMetal metal, List<Stroke> strokes) {
        return ALL.intern(new PanelShape(panel, metal, List.copyOf(strokes.size() > MOST ? strokes.subList(0, MOST) : strokes)));
    }

    @Nullable
    private static PanelShape of(byte[] bytes) {
        if (bytes.length < 2 || (bytes.length - 2) % Stroke.BYTES != 0 || bytes[0] < 0 || bytes[0] >= Panel.values().length || bytes[1] < 0 || bytes[1] >= SheetMetal.ALL.size()) {
            return null;
        }
        List<Stroke> strokes = new ArrayList<>();
        for (int at = 2; at < bytes.length; at += Stroke.BYTES) {
            strokes.add(Stroke.of(bytes, at));
        }
        return of(Panel.values()[bytes[0]], SheetMetal.ALL.get(bytes[1]), strokes);
    }

    /** The one that {@code code} is for, or null if it isn't one. */
    @Nullable
    public static PanelShape of(String code) {
        try {
            return of(Base64.getUrlDecoder().decode(code));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** All of it, in letters and numbers. */
    public String code() {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public PanelShape with(Stroke stroke) {
        List<Stroke> more = new ArrayList<>(strokes);
        more.add(stroke);
        return of(panel, metal, more);
    }

    /** With stroke {@code index} as {@code stroke}, or gone if that's null. */
    public PanelShape with(int index, @Nullable Stroke stroke) {
        List<Stroke> other = new ArrayList<>(strokes);
        if (stroke == null) {
            other.remove(index);
        } else {
            other.set(index, stroke);
        }
        return of(panel, metal, other);
    }

    public boolean isFull() {
        return strokes.size() >= MOST;
    }

    // ---- where things are ----

    private float[] curve(Stroke stroke) {
        float[] points = new float[(BITS + 1) * 2];
        for (int i = 0; i <= BITS; i++) {
            float t = (float) i / BITS;
            // (The middle point's on the curve itself, halfway along.)
            float a = (1.0F - t) * (1.0F - 2.0F * t);
            float b = 4.0F * t * (1.0F - t);
            float c = t * (2.0F * t - 1.0F);
            points[i * 2] = (a * stroke.x0() + b * stroke.x1() + c * stroke.x2()) / 255.0F * panel.width;
            points[i * 2 + 1] = (a * stroke.y0() + b * stroke.y1() + c * stroke.y2()) / 255.0F * panel.height;
        }
        return points;
    }

    /** Stroke {@code index}'s way along the pattern, in its pixels: x, y, x, y... Turned over for the other side of what's on top of a car. */
    public float[] curve(int index, boolean mirrored) {
        float[] points = curves[index].clone();
        for (int i = 0; mirrored && i < points.length; i += 2) {
            points[i] = panel.width - points[i];
        }
        return points;
    }

    /** What stroke {@code index} is laid on, from corner to corner: left, top, right and bottom, in the pattern's pixels. */
    public float[] corners(int index, boolean mirrored) {
        Stroke stroke = strokes.get(index);
        float x0 = Math.min(stroke.x0(), stroke.x2()) / 255.0F * panel.width;
        float x1 = Math.max(stroke.x0(), stroke.x2()) / 255.0F * panel.width;
        return new float[] {mirrored ? panel.width - x1 : x0, Math.min(stroke.y0(), stroke.y2()) / 255.0F * panel.height, mirrored ? panel.width - x0 : x1,
                Math.max(stroke.y0(), stroke.y2()) / 255.0F * panel.height};
    }

    /** How far ({@code x}, {@code y}) is from stroke {@code index}, and how far along it that is, from 0 to 1. */
    private void nearest(int index, float x, float y, float[] out) {
        float[] points = curves[index];
        float best = Float.MAX_VALUE;
        for (int i = 0; i < BITS; i++) {
            float ax = points[i * 2];
            float ay = points[i * 2 + 1];
            float bx = points[i * 2 + 2] - ax;
            float by = points[i * 2 + 3] - ay;
            float length = bx * bx + by * by;
            float t = length < 1.0E-6F ? 0.0F : Mth.clamp(((x - ax) * bx + (y - ay) * by) / length, 0.0F, 1.0F);
            float dx = ax + bx * t - x;
            float dy = ay + by * t - y;
            float away = dx * dx + dy * dy;
            if (away < best) {
                best = away;
                out[1] = (i + t) / BITS;
            }
        }
        out[0] = Mth.sqrt(best);
    }

    /** Each side of it that stroke {@code index} is on: as it is, and turned over if it's on both. */
    public static boolean[] sides(Stroke stroke) {
        return stroke.mirrored() ? new boolean[] {false, true} : new boolean[] {false};
    }

    /** How far stroke {@code index} moves the metal at a point of the pattern, all by itself; {@code near} is somewhere to work in. */
    private float moved(int index, float x, float y, float[] near) {
        Stroke stroke = strokes.get(index);
        float most = 0.0F;
        for (boolean over : sides(stroke)) {
            float at = over ? panel.width - x : x;
            nearest(index, at, y, near);
            if (near[0] < stroke.width()) {
                float in = near[0] / stroke.width();
                float share = stroke.tool() == SheetTool.WHEEL ? (1.0F - in * in) * (1.0F - in * in) : 1.0F - in;
                float high = stroke.high(near[1]) * share;
                // Where the hand wasn't even, it's lumpy.
                float rough = 1.0F - stroke.even() / 100.0F;
                high += share * rough * rough * metal.soft * 0.75F * lumps(at * 0.62F, y * 0.62F, index);
                most = Math.abs(high) > Math.abs(most) ? high : most;
            }
        }
        return most;
    }

    /** Smooth lumps, from -1 to 1. */
    private static float lumps(float x, float y, int seed) {
        int ix = Mth.floor(x);
        int iy = Mth.floor(y);
        float fx = x - ix;
        float fy = y - iy;
        fx = fx * fx * (3.0F - 2.0F * fx);
        fy = fy * fy * (3.0F - 2.0F * fy);
        return Mth.lerp(fy, Mth.lerp(fx, lump(ix, iy, seed), lump(ix + 1, iy, seed)), Mth.lerp(fx, lump(ix, iy + 1, seed), lump(ix + 1, iy + 1, seed)));
    }

    private static float lump(int x, int y, int seed) {
        int h = x * 374761393 + y * 668265263 + seed * 144665;
        h = (h ^ h >>> 13) * 1274126177;
        return ((h ^ h >>> 16) & 1023) / 511.5F - 1.0F;
    }

    /** How high the metal stands at a point of the pattern, in pixels, on the panel at {@code end}: as far as it stretches and no further. */
    public float height(float x, float y, int end) {
        float up = 0.0F;
        float down = 0.0F;
        float upCrease = 0.0F;
        float downCrease = 0.0F;
        float[] near = new float[2];
        for (int i = 0; i < curves.length; i++) {
            Stroke stroke = strokes.get(i);
            if (stroke.tool().stretches() && stroke.isOn(end)) {
                float high = moved(i, x, y, near);
                if (stroke.tool() == SheetTool.WHEEL) {
                    up = Math.max(up, high);
                    down = Math.min(down, high);
                } else {
                    upCrease = Math.max(upCrease, high);
                    downCrease = Math.min(downCrease, high);
                }
            }
        }
        float high = up + down + upCrease + downCrease;
        // It gives easily to begin with, and then it doesn't.
        float easy = metal.reach * 0.7F;
        return high <= easy ? Math.max(high, -1.0F) : easy + (metal.reach - easy) * (1.0F - (float) Math.exp((easy - high) / (metal.reach - easy)));
    }

    /** How high a bead stands at a point of the pattern, or how deep it's sunk: that's too narrow to be a shape, and shows as a line. */
    public float beaded(float x, float y, int end) {
        float most = 0.0F;
        float[] near = new float[2];
        for (int i = 0; i < curves.length; i++) {
            Stroke stroke = strokes.get(i);
            if (stroke.tool() != SheetTool.BEAD || !stroke.isOn(end)) {
                continue;
            }
            for (boolean over : sides(stroke)) {
                nearest(i, over ? panel.width - x : x, y, near);
                float wander = (1.0F - stroke.even() / 100.0F) * 0.5F * lumps(near[1] * 9.0F, i, 77);
                float high = stroke.high(near[1]) * Mth.clamp((stroke.width() + wander * 0.6F - near[0]) / 0.4F, 0.0F, 1.0F);
                most = Math.abs(high) > Math.abs(most) ? high : most;
            }
        }
        return most;
    }

    /** How badly the metal was worked at a point of the pattern, from 0 to 1: it's full of dings. */
    public float rough(float x, float y, int end) {
        float most = 0.0F;
        float[] near = new float[2];
        for (int i = 0; i < curves.length; i++) {
            Stroke stroke = strokes.get(i);
            if (stroke.tool().stretches() && stroke.isOn(end) && stroke.even() < 90) {
                for (boolean over : sides(stroke)) {
                    nearest(i, over ? panel.width - x : x, y, near);
                    most = Math.max(most, (1.0F - near[0] / stroke.width()) * (0.9F - stroke.even() / 100.0F));
                }
            }
        }
        return Mth.clamp(most, 0.0F, 1.0F);
    }

    /** Whether there's a hole in it there. */
    public boolean isHole(float x, float y, int end) {
        for (int i = 0; i < curves.length; i++) {
            Stroke stroke = strokes.get(i);
            if (stroke.tool() == SheetTool.SNIPS && stroke.isOn(end)) {
                for (boolean over : sides(stroke)) {
                    float[] at = corners(i, over);
                    if (x > at[0] && x < at[2] && y > at[1] && y < at[3]) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** The stroke that's nearest a point of the pattern, going by what it does there, or -1 if there's nothing near. */
    public int at(float x, float y, int end) {
        int best = -1;
        float most = 0.05F;
        float[] near = new float[2];
        for (int i = curves.length - 1; i >= 0; i--) {
            Stroke stroke = strokes.get(i);
            if (!stroke.isOn(end)) {
                continue;
            }
            for (boolean over : sides(stroke)) {
                float score;
                if (stroke.tool().drawn) {
                    nearest(i, over ? panel.width - x : x, y, near);
                    float reach = Math.max(0.8F, stroke.width());
                    score = 1.0F - near[0] / reach;
                } else {
                    float[] at = corners(i, over);
                    score = x > at[0] - 0.2F && x < at[2] + 0.2F && y > at[1] - 0.2F && y < at[3] + 0.2F ? 0.9F : 0.0F;
                }
                if (score > most) {
                    most = score;
                    best = i;
                }
            }
        }
        return best;
    }

    // ---- what it comes to ----

    /** How evenly it was worked, from 0 to 100, going by everything that's been done to it. */
    public int evenness() {
        return strokes.isEmpty() ? 0 : (int) Math.round(strokes.stream().mapToInt(Stroke::even).average().orElse(0.0));
    }

    /** What's made from it once, and kept as long as it is: a mesh, say. */
    @SuppressWarnings("unchecked")
    public <T> T made(Object key, Supplier<T> maker) {
        Object old = made.get(key);
        if (old == null) {
            old = maker.get(); // (which may well ask for something else that's kept here)
            made.put(key, old);
        }
        return (T) old;
    }

    /** What somebody who's made it has done, that they haven't by making any old panel: the name of an advancement's event, or null. */
    @Nullable
    String feat() {
        return switch (panel) {
            case DOOR -> "own_door";
            case ROOF -> highest() >= 3.2F ? "raised_roof" : null;
            case TRUNK -> tail() >= 1.2F ? "ducktail" : null;
            default -> null;
        };
    }

    /** {@code plain}, the part it's made as, with the numbers that this one's shape gives it. */
    public CustomPart tailored(CustomPart plain) {
        CustomPart whole = plain.plain(); // (it may be one of these already)
        return made("part", () -> new CustomPart(whole.index(), whole.id(), whole.kind(), Math.round(whole.mass() * weight() * 10.0F) / 10.0F, whole.values(), stats(), whole.cover()));
    }

    /** What it weighs, against a plain one in steel. */
    private float weight() {
        float more = 1.0F;
        for (int i = 0; i < strokes.size(); i++) {
            Stroke stroke = strokes.get(i);
            float[] at = corners(i, false);
            float area = (at[2] - at[0]) * (at[3] - at[1]) / (panel.width * panel.height) * (stroke.mirrored() ? 2.0F : 1.0F);
            more += stroke.tool() == SheetTool.SNIPS ? -area * 0.8F : stroke.tool() == SheetTool.SCOOP ? area * 1.5F + 0.02F : stroke.tool() == SheetTool.FIN ? 0.03F : 0.0F;
        }
        return Math.max(0.3F, more) * metal.mass;
    }

    private Map<String, Float> stats() {
        Map<String, Float> stats = new HashMap<>();
        float rough = strokes.isEmpty() ? 0.0F : 1.0F - evenness() / 100.0F;
        switch (panel) {
            case HOOD -> {
                // What of it stands in the wind, how much air goes through it, and how much room there is over the middle of the engine.
                float[] air = air(0.0011F, 0.006F, 0.0024F, 0.0022F);
                put(stats, "drag", Math.min(0.08F, front() * 0.0003F + rough * 0.006F + air[0]));
                put(stats, "cool", Math.min(0.16F, air[1]));
                put(stats, "room", room());
            }
            case FENDERS -> {
                float lip = Math.min(lip(Stroke.FRONT), lip(Stroke.REAR));
                float wide = Mth.clamp((lip - 0.7F) * 0.75F, 0.0F, 2.2F);
                put(stats, "wide", Math.round(wide * 10.0F) / 10.0F);
                put(stats, "turn", wide * 0.028F);
                put(stats, "drag", Math.min(0.07F, (lip(Stroke.FRONT) + lip(Stroke.REAR)) * 0.006F + rough * 0.006F));
                float cool = 0.0F;
                for (int i = 0; i < strokes.size(); i++) {
                    Stroke stroke = strokes.get(i);
                    if (stroke.isOn(Stroke.FRONT) && (stroke.tool() == SheetTool.LOUVERS || stroke.tool() == SheetTool.SNIPS)) {
                        cool += area(i) * 0.003F;
                    }
                }
                put(stats, "cool", Math.min(0.06F, cool));
            }
            case DOOR -> {
                // (There are two to a car, or four: each has its share. A scoop in one's for the brakes and whatever's behind the seats.)
                float[] air = air(0.0005F, 0.0025F, 0.0008F, 0.0006F);
                put(stats, "drag", Math.min(0.02F, front() * 0.0002F + rough * 0.002F + air[0]));
                put(stats, "cool", Math.min(0.03F, air[1]));
                put(stats, "armor", Mth.clamp(stiff() * 0.02F - open() * 0.02F, 0.0F, 0.02F));
            }
            case ROOF -> {
                // A flat sheet drums, and one with ribs in it holds a car up when it's lying on it.
                float[] air = air(0.0011F, 0.004F, 0.0008F, 0.0006F);
                put(stats, "drag", Math.min(0.07F, front() * 0.0003F + rough * 0.005F + air[0]));
                put(stats, "cool", Math.min(0.06F, air[1]));
                put(stats, "armor", Mth.clamp((metal == SheetMetal.STEEL ? 0.025F : 0.015F) + stiff() * 0.03F - open() * 0.04F, 0.0F, 0.05F));
            }
            case TRUNK -> {
                // What the back edge of it turns up holds the back wheels down, the more the wider it is; and a fin on it does a little.
                float[] air = air(0.0006F, 0.002F, 0.0008F, 0.0006F);
                float tail = tail();
                put(stats, "press", Math.min(0.06F, tail * 0.018F + (float) strokes.stream().filter(stroke -> stroke.tool() == SheetTool.FIN).mapToDouble(stroke -> 0.003 * sides(stroke).length).sum()));
                put(stats, "drag", Math.min(0.05F, Math.max(0.0F, front() / panel.width - tail) * 0.004F + tail * 0.002F + rough * 0.004F + air[0]));
                put(stats, "cool", Math.min(0.04F, air[1]));
            }
        }
        return Map.copyOf(stats);
    }

    /** How big stroke {@code index} is, of those that are laid on from corner to corner, on both sides if it's on both; in square pixels. */
    private float area(int index) {
        float[] at = corners(index, false);
        return (at[2] - at[0]) * (at[3] - at[1]) * sides(strokes.get(index)).length;
    }

    /** What the wind sees of it: how high it stands, all told, from one side of its front to the other. */
    private float front() {
        float front = 0.0F;
        float across = panel.top ? panel.width : panel.height;
        float along = panel.top ? panel.height : panel.width;
        for (float a = 0.5F; a < across; a++) {
            float most = 0.0F;
            for (float b = 0.5F; b < along; b++) {
                most = Math.max(most, panel.top ? height(a, b, Stroke.FRONT) : height(b, a, Stroke.FRONT));
            }
            front += most;
        }
        return front;
    }

    /** What its scoops, slots, holes and fins catch of the wind, and how much air goes through them: for each square pixel of a scoop's mouth the first two, and of louvers and of a hole the others. */
    private float[] air(float caught, float mouth, float louvers, float hole) {
        float drag = 0.0F;
        float cool = 0.0F;
        for (int i = 0; i < strokes.size(); i++) {
            Stroke stroke = strokes.get(i);
            int sides = sides(stroke).length;
            float[] at = corners(i, false);
            switch (stroke.tool()) {
                case SCOOP -> {
                    float open = (panel.top ? at[2] - at[0] : at[3] - at[1]) * stroke.high(0.0F) * sides;
                    drag += open * (stroke.backward() ? 0.545F : 1.0F) * caught;
                    cool += open * (stroke.backward() ? 0.667F : 1.0F) * mouth;
                }
                case LOUVERS -> cool += area(i) * louvers;
                case SNIPS -> cool += area(i) * hole;
                case FIN -> drag += 0.002F * sides;
                default -> {
                }
            }
        }
        return new float[] {drag, cool};
    }

    /** How much stiffer it is for what's been rolled and folded into it, from 0 to 1: that's a couple of good long ribs. */
    private float stiff() {
        float ribs = 0.0F;
        for (Stroke stroke : strokes) {
            if (stroke.tool() == SheetTool.BEAD || stroke.tool() == SheetTool.BRAKE) {
                ribs += Handwork.length(panel, stroke) * sides(stroke).length * stroke.even() / 100.0F * (stroke.tool() == SheetTool.BRAKE ? 1.5F : 1.0F);
            }
        }
        return Math.min(1.0F, ribs / 60.0F);
    }

    /** How much of it's been cut away, from 0 to 1. */
    private float open() {
        int open = 0;
        for (float x = 0.5F; x < panel.width; x++) {
            for (float y = 0.5F; y < panel.height; y++) {
                open += isHole(x, y, Stroke.FRONT) ? 1 : 0;
            }
        }
        return (float) open / (panel.width * panel.height);
    }

    /** How high it stands where it's highest, with whatever's welded on: what goes on top of a roof has to go over that. */
    public float highest() {
        return made("highest", () -> {
            float most = 0.0F;
            for (float y = 0.5F; y < panel.height; y++) {
                for (float x = 0.5F; x < panel.width; x++) {
                    most = Math.max(most, height(x, y, Stroke.FRONT));
                }
            }
            for (Stroke stroke : strokes) {
                if (stroke.tool() == SheetTool.SCOOP || stroke.tool() == SheetTool.FIN || stroke.tool() == SheetTool.LOUVERS) {
                    float middle = height((stroke.x0() + stroke.x2()) / 510.0F * panel.width, (stroke.y0() + stroke.y2()) / 510.0F * panel.height, Stroke.FRONT);
                    most = Math.max(most, middle + Math.max(stroke.high(0.0F), stroke.high(1.0F)));
                }
            }
            return most;
        });
    }

    /** How far the back edge of what's on top of a car stands up, from one side to the other. */
    private float tail() {
        float sum = 0.0F;
        for (float x = 0.5F; x < panel.width; x++) {
            sum += Math.max(0.0F, height(x, panel.height - 0.3F, Stroke.FRONT) - height(x, panel.height * 0.55F, Stroke.FRONT) * 0.5F);
        }
        return sum / panel.width;
    }

    private static void put(Map<String, Float> stats, String name, float value) {
        if (value > 0.0005F) {
            stats.put(name, value > 1.0F ? Math.round(value * 10.0F) / 10.0F : Math.round(value * 1000.0F) / 1000.0F);
        }
    }

    /** How much further up there's room over the middle of the engine than there is under a flat one; or as much as you like, through a hole. */
    private float room() {
        float sum = 0.0F;
        int open = 0;
        int count = 0;
        for (float x = panel.width / 2.0F - 3.5F; x <= panel.width / 2.0F + 3.5F; x++) {
            for (float y = panel.height * 0.35F; y <= panel.height * 0.8F; y++) {
                count++;
                open += isHole(x, y, Stroke.FRONT) ? 1 : 0;
                float high = height(x, y, Stroke.FRONT);
                for (int i = 0; i < strokes.size(); i++) {
                    Stroke stroke = strokes.get(i);
                    for (boolean over : stroke.tool() == SheetTool.SCOOP ? sides(stroke) : new boolean[0]) {
                        float[] at = corners(i, over);
                        float along = (y - at[1]) / Math.max(0.1F, at[3] - at[1]);
                        if (x > at[0] && x < at[2] && along > 0.0F && along < 1.0F) {
                            high += stroke.high(0.0F) * (1.0F - 0.8F * (stroke.backward() ? 1.0F - along : along));
                        }
                    }
                }
                sum += high;
            }
        }
        return open > count * 0.75F ? 99.0F : Math.max(0.0F, sum / count - 0.1F);
    }

    /** How far the edge over the wheel stands out, over the top half of it. */
    private float lip(int end) {
        float sum = 0.0F;
        int count = 0;
        for (float x = panel.width * 0.3F; x <= panel.width * 0.7F; x++) {
            sum += height(x, panel.height - 0.3F, end); // (its edge is along the bottom of the pattern)
            count++;
        }
        return Math.max(0.0F, sum / count);
    }

    @Override
    public boolean equals(Object other) {
        return other == this || other instanceof PanelShape shape && Arrays.equals(shape.bytes, bytes);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(bytes);
    }

    @Override
    public String toString() {
        return panel.part + "#" + number;
    }
}
