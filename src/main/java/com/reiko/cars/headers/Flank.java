package com.reiko.cars.headers;

import com.reiko.cars.casting.Stretch;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The side of an engine that headers bolt on to: where its exhaust ports are, which way they look, and what there is in the way. In model pixels from the
 * engine's foot, on its right side (the left's a mirror's image of that): x is out, y up, and z to the back of it. The engines' own shapes, which these
 * numbers are out of, are in {@code tools/models/custom_engine.py}.
 */
public final class Flank {
    /** Where the exhaust begins, from any engine's foot: how far out, how high, and how far back. */
    public static final float EXHAUST_X = 4.8F;
    public static final float EXHAUST_Y = 0.6F;
    public static final float EXHAUST_Z = 5.4F;
    /** How low pipes can go before they scrape along the road, and how far out before they're in a wheel. */
    public static final float LOWEST = -0.9F;
    public static final float WIDEST = 7.0F;

    private static final Map<String, Flank> ALL = new ConcurrentHashMap<>();

    public final HeaderLayout layout;
    /** Where the ports are, and how far back each is, front one first; and which way they look, out and up. */
    public final float portX;
    public final float portY;
    public final float[] ports;
    public final float outX;
    public final float outY;
    /** Its middle as far out, and its top; half its length; and where turbos hang by it (see {@link com.reiko.cars.custom.TurboShapes}): how far out and how high. */
    public final float top;
    public final float half;
    public final float side;
    public final float port;
    final List<Solid> solids = new ArrayList<>();

    /** Something that's in the way: a box, leaned over by {@code sin} and {@code cos} about ({@code 0}, {@code py}), as the banks of a V are. */
    public record Solid(float x0, float x1, float y0, float y1, float z0, float z1, float py, float sin, float cos) {
        /** How far ({@code x}, {@code y}, {@code z}) is from it; less than nothing if it's in it. */
        float away(float x, float y, float z) {
            float across = x * cos - (y - py) * sin;
            float up = py + x * sin + (y - py) * cos;
            float dx = Math.max(x0 - across, across - x1);
            float dy = Math.max(y0 - up, up - y1);
            float dz = Math.max(z0 - z, z - z1);
            if (dx <= 0.0F && dy <= 0.0F && dz <= 0.0F) {
                return Math.max(dx, Math.max(dy, dz));
            }
            float ox = Math.max(0.0F, dx);
            float oy = Math.max(0.0F, dy);
            float oz = Math.max(0.0F, dz);
            return (float) Math.sqrt(ox * ox + oy * oy + oz * oz);
        }
    }

    private Flank(HeaderLayout layout, float x, float y, float outX, float outY, float[] ports, float[] size) {
        this.layout = layout;
        this.portX = x;
        this.portY = y;
        this.outX = outX;
        this.outY = outY;
        this.ports = ports;
        this.top = size[0];
        this.side = size[1];
        this.half = size[2];
        this.port = size[3];
    }

    /** The side of an engine like {@code family}, or of a straight four if headers don't come for those. */
    public static Flank of(String family) {
        return ALL.computeIfAbsent(family, Flank::make);
    }

    public static Flank of(HeaderLayout layout) {
        return of(layout.family);
    }

    /** {@code base}'s, on an engine that's been cast to a size of its own. */
    private Flank(Flank base, Stretch by) {
        this(base.layout, base.portX * by.x(), by.up(base.portY), base.outX, base.outY, base.ports.clone(), new float[] {by.up(base.top), base.side * by.x(), base.half * by.z(), by.up(base.port)});
        for (int i = 0; i < ports.length; i++) {
            ports[i] *= by.z();
        }
        for (int i = 0; i < base.solids.size() - DRESSED; i++) { // (what's bolted to it is as big as ever, and goes where there's room)
            Solid s = base.solids.get(i);
            // (What's leaned over is as much wider as it's taller, so it still leans as far.)
            float py = s.py == 0.0F ? 0.0F : by.up(s.py);
            solids.add(new Solid(s.x0 * by.x(), s.x1 * by.x(), s.py == 0.0F ? by.up(s.y0) : py + (s.y0 - s.py) * by.y(), s.py == 0.0F ? by.up(s.y1) : py + (s.y1 - s.py) * by.y(),
                    s.z0 * by.z(), s.z1 * by.z(), py, s.sin, s.cos));
        }
        dressed();
    }

    /** How many boxes {@link #dressed} puts in the way. */
    private static final int DRESSED = 2;

    private static Flank make(String family) {
        if (family.indexOf(Stretch.MARK) > 0) {
            return new Flank(make(Stretch.plain(family)), Stretch.in(family));
        }
        return switch (family) {
            case "i3", "diesel_i3" -> inline(HeaderLayout.I3, 6.0F, 4.0F, 0.0F, 6.2F, 2.4F, 3.0F, 4.4F);
            case "diesel_i4" -> inline(HeaderLayout.I4, 8.0F, 4.8F, 0.6F, 6.8F, 2.9F, 4.0F, 5.0F);
            case "i6" -> inline(HeaderLayout.I6, 10.4F, 4.4F, 0.0F, 6.2F, 2.6F, 5.2F, 4.4F);
            case "diesel_i6" -> inline(HeaderLayout.I6, 11.0F, 5.2F, 1.0F, 7.2F, 3.1F, 5.5F, 5.4F);
            case "big_six" -> inline(HeaderLayout.I6, 14.4F, 5.8F, 1.8F, 8.0F, 3.4F, 7.2F, 6.2F);
            case "v6", "diesel_v6" -> vee(HeaderLayout.V6, 6.2F, 7.6F, 0.0F, 45.0, 4.9F, 5.0F, 3.1F, 3.6F);
            case "v8", "diesel_v8" -> vee(HeaderLayout.V8, 7.8F, 8.2F, 0.0F, 45.0, 4.9F, 5.0F, 3.9F, 3.6F);
            case "big_v8" -> vee(HeaderLayout.V8, 8.8F, 9.0F, 0.5F, 45.0, 5.4F, 5.4F, 4.4F, 3.8F);
            case "long_v8" -> vee(HeaderLayout.V8, 10.8F, 9.6F, 1.4F, 45.0, 6.3F, 5.8F, 5.4F, 4.4F);
            case "screamer" -> vee(HeaderLayout.V8, 10.2F, 9.0F, 0.8F, 32.0, 8.0F, 5.2F, 5.1F, 4.2F);
            case "v12", "diesel_v12" -> vee(HeaderLayout.V12, 11.6F, 8.0F, 0.0F, 34.0, 5.0F, 4.6F, 5.8F, 4.2F);
            case "flat4" -> {
                Flank out = new Flank(HeaderLayout.FLAT4, 4.27F, 1.05F, 0.0F, -1.0F, new float[] {-1.45F, 1.45F}, new float[] {5.0F, 5.4F, 3.1F, 1.6F});
                out.box(0.0F, 1.85F, 0.0F, 4.85F, -3.1F, 3.1F);
                out.box(1.85F, 5.6F, 1.65F, 4.4F, -3.0F, 3.0F);
                out.box(0.0F, 3.2F, 0.0F, 1.5F, -2.35F, -0.85F);
                yield out.dressed();
            }
            case "rotary" -> {
                Flank out = new Flank(HeaderLayout.ROTARY, 3.05F, 2.4F, 1.0F, 0.0F, new float[] {-1.2F, 1.2F}, new float[] {5.6F, 2.9F, 2.8F, 2.3F});
                out.box(0.0F, 2.1F, 0.0F, 5.6F, -2.8F, 2.8F);
                yield out.dressed();
            }
            case "flathead" -> {
                Flank out = new Flank(HeaderLayout.V6, 3.6F, 2.5F, 1.0F, 0.0F, new float[] {-2.6F, 0.0F, 2.6F}, new float[] {4.4F, 4.7F, 3.9F, 2.7F});
                out.box(0.0F, 2.9F, 0.0F, 4.6F, -3.9F, 3.9F);
                yield out.dressed();
            }
            default -> inline(HeaderLayout.I4, 7.6F, 4.4F, 0.0F, 6.2F, 2.6F, 3.8F, 4.4F);
        };
    }

    /** Cylinders in a row, {@code length} long and {@code wide}, {@code tall} higher than most. */
    private static Flank inline(HeaderLayout layout, float length, float wide, float tall, float... size) {
        int n = layout.pipes;
        float[] ports = new float[n];
        for (int i = 0; i < n; i++) {
            ports[i] = -length / 2.0F + 0.8F + (length - 1.6F) / n * (i + 0.5F);
        }
        float deck = 3.9F + tall;
        Flank out = new Flank(layout, wide * 0.42F + 0.65F, deck + 0.48F, 1.0F, 0.0F, ports, size);
        float h = length / 2.0F;
        out.box(0.0F, wide * 0.44F, 0.0F, deck, -h, h);
        out.box(0.0F, wide * 0.42F, deck, deck + 1.4F, -h + 0.2F, h - 0.2F);
        out.box(0.0F, wide * 0.35F, deck + 1.4F, deck + 2.3F, -h + 0.2F, h - 0.2F);
        out.box(0.0F, wide * 0.44F + 0.45F, 1.7F, 2.9F, -1.1F, 0.7F);
        out.box(0.0F, wide * 0.44F + 1.3F, 1.5F, 2.9F, -h * 0.3F - 0.7F, -h * 0.3F + 0.7F);
        return out.dressed();
    }

    /** Two banks of them, {@code angle} degrees over to each side. */
    private static Flank vee(HeaderLayout layout, float length, float wide, float tall, double angle, float... size) {
        int n = layout.pipes;
        float[] ports = new float[n];
        for (int i = 0; i < n; i++) {
            ports[i] = -length / 2.0F + length / n * (i + 0.5F);
        }
        float sin = (float) Math.sin(Math.toRadians(angle));
        float cos = (float) Math.cos(Math.toRadians(angle));
        float over = 2.35F;
        float up = 5.0F + tall + 0.31F - 1.6F;
        Flank out = new Flank(layout, over * cos + up * sin, 1.6F - over * sin + up * cos, cos, -sin, ports, size);
        float h = length / 2.0F;
        float half = wide * 0.72F * 0.44F;
        out.box(0.0F, half, 0.0F, 3.4F, -h, h);
        out.box(0.0F, half + 0.45F, 1.7F, 2.9F, -1.1F, 0.7F);
        out.box(0.0F, half + 1.2F, 1.25F, 2.65F, -h * 0.3F - 1.7F, -h * 0.3F - 0.3F);
        // (Leaned over: from the crank out to the covers, which are wider at the head.)
        out.solids.add(new Solid(-1.6F, 1.6F, 4.0F, 5.0F + tall, -h + 0.05F, h - 0.05F, 1.6F, sin, cos));
        out.solids.add(new Solid(-1.7F, 1.7F, 5.0F + tall, 6.9F + tall, -h, h, 1.6F, sin, cos));
        return out.dressed();
    }

    private void box(float x0, float x1, float y0, float y1, float z0, float z1) {
        solids.add(new Solid(x0, x1, y0, y1, z0, z1, 0.0F, 0.0F, 1.0F));
    }

    /** With what's bolted to every engine: an alternator at the front, and a gearbox behind. */
    private Flank dressed() {
        // (A rotary's front port looks right at the alternator: there it only counts as far as that.)
        box(side + 0.5F, side + 2.5F, 0.9F, 2.9F, -0.2F - half, Math.min(2.1F - half, layout == HeaderLayout.ROTARY ? -1.9F : 9.0F));
        box(0.0F, 2.5F, 0.0F, 4.6F, half, half + 9.0F);
        return this;
    }

    /** How far ({@code x}, {@code y}, {@code z}) is from the nearest thing it could run into. */
    public float away(float x, float y, float z) {
        float out = Float.MAX_VALUE;
        for (Solid solid : solids) {
            out = Math.min(out, solid.away(x, y, z));
        }
        return out;
    }

    /** What's in the way, to draw it. */
    public List<Solid> solids() {
        return List.copyOf(solids);
    }

    /** As high as pipes can go and still have a hood shut over them. */
    public float highest() {
        return top - 0.2F;
    }

    /** As far forward as they can, and stay out of the fan. */
    public float foremost() {
        return -half - 1.6F;
    }

    /** Where a turbo's stood on, from the engine's foot: under the middle of what the exhaust goes into. */
    public float[] turbo() {
        return new float[] {side + 1.6F, Math.max(port - 0.9F, 1.5F), 1.6F};
    }

    /** Where what's joined up goes, and which way it's going there: into the exhaust, or up into a turbo. */
    public float[] outlet(boolean turbo) {
        return turbo ? turbo() : new float[] {EXHAUST_X, EXHAUST_Y, EXHAUST_Z};
    }
}
