package com.reiko.cars.client.composite;

import com.reiko.cars.composite.Composite;
import com.reiko.cars.composite.Fiber;
import com.reiko.cars.composite.Weave;
import com.reiko.cars.paint.Paint;
import net.minecraft.util.Mth;

/**
 * How cloth looks close to: which thread's on top at a place, and how the light lies on it there. The threads that run lengthwise are drawn in the part's own
 * color, which gets brighter and darker as it's turned; and those across them by themselves, always the same. So a weave shimmers like a real one.
 */
public final class WeaveArt {
    /** How wide a thread is, in a part's pixels: three texels. */
    private static final float TOW = 0.75F;
    private static final float WIDE_TOW = 2.25F;
    private static final float CUBE = 1.3F;
    /** How far apart shards are strewn. */
    private static final float SHARDS = 1.7F;

    private WeaveArt() {
    }

    /**
     * What's on top at (u, v), in a part's pixels, of cloth that's woven like {@code cloth}: how light it is, 0 to 1; and below 0, that's a thread that goes across.
     */
    public static float at(Composite cloth, float u, float v) {
        if (cloth.turned()) {
            float across = (u + v) * 0.70710677F;
            v = (v - u) * 0.70710677F;
            u = across;
        }
        return switch (cloth.weave()) {
            case PLAIN -> woven(u / TOW, v / TOW, 2, 1, false);
            case TWILL -> woven(u / TOW, v / TOW, 4, 2, false);
            case SPREAD -> woven(u / WIDE_TOW, v / WIDE_TOW, 2, 1, true);
            case HONEYCOMB -> cubes(u / CUBE, v / CUBE);
            case CHOPPED -> cloth.fiber() == Fiber.GLASS ? mat(u, v) : shards(u, v);
        };
    }

    /** Over {@code over} threads out of {@code of}, and a step along for each thread. */
    private static float woven(float u, float v, int of, int over, boolean flat) {
        int i = Mth.floor(u);
        int j = Mth.floor(v);
        boolean along = Math.floorMod(i + j, of) < over;
        float side = (along ? u - i : v - j) * 2.0F - 1.0F;
        // How far along where it's on top it is: it goes under at both ends.
        float run = (along ? Mth.positiveModulo(v + i, of) : Mth.positiveModulo(u + j, of) - over) / over * 2.0F - 1.0F;
        float light = flat ? 1.0F - 0.3F * Mth.square(side * side * side) - 0.16F * run * run * run * run : 1.0F - 0.26F * side * side - 0.24F * run * run;
        if (flat) { // (its fibers can be seen, spread out like that)
            light *= 0.9F + 0.14F * hash(Mth.floor((along ? u : v) * 9.0F), along ? i : j + 77, 3);
        }
        return along ? light : -light;
    }

    /** Lozenges three ways round: stacked cubes, lit from one side. */
    private static float cubes(float x, float y) {
        // The nearest middle of a hexagon with its points up.
        float high = 1.5F;
        float wide = 1.7320508F;
        float best = Float.MAX_VALUE;
        float dx = 0.0F;
        float dy = 0.0F;
        int row = Mth.floor(y / high);
        for (int r = row; r <= row + 1; r++) {
            float shift = (r & 1) * wide / 2.0F;
            float cx = Math.round((x - shift) / wide) * wide + shift;
            float cy = r * high;
            float away = Mth.square(x - cx) + Mth.square(y - cy);
            if (away < best) {
                best = away;
                dx = x - cx;
                dy = y - cy;
            }
        }
        double angle = Math.atan2(dy, dx) * 180.0 / Math.PI; // (down is up)
        boolean top = angle > -150.0 && angle <= -30.0;
        boolean right = angle > -30.0 && angle <= 90.0;
        double middle = top ? -90.0 : right ? 30.0 : 150.0;
        float off = (float) Math.abs(Mth.wrapDegrees(angle - middle)) / 60.0F;
        float light = 1.0F - 0.16F * off * off * off;
        return top ? light : right ? -light : light * 0.56F;
    }

    /** Bits of cloth pressed every which way, one over the other. */
    private static float shards(float u, float v) {
        int cx = Mth.floor(u / SHARDS);
        int cy = Mth.floor(v / SHARDS);
        float best = -1.0F;
        float out = 0.62F;
        for (int j = cy - 2; j <= cy + 2; j++) {
            for (int i = cx - 2; i <= cx + 2; i++) {
                for (int n = 0; n < 3; n++) {
                    int seed = 31 + n * 7;
                    float height = hash(i, j, seed);
                    if (height <= best) {
                        continue;
                    }
                    float angle = hash(i, j, seed + 1) * Mth.PI;
                    float cos = Mth.cos(angle);
                    float sin = Mth.sin(angle);
                    float x = u - (i + hash(i, j, seed + 2)) * SHARDS;
                    float y = v - (j + hash(i, j, seed + 3)) * SHARDS;
                    float along = Math.abs(x * cos + y * sin);
                    float across = Math.abs(y * cos - x * sin);
                    float length = 1.3F + 1.5F * hash(i, j, seed + 4);
                    float width = 0.35F + 0.5F * hash(i, j, seed + 5);
                    if (along < length && across < width) {
                        best = height;
                        float edge = across > width - 0.22F ? 0.8F : 1.0F;
                        float light = (0.42F + 0.58F * Mth.square(Mth.cos(angle - 0.7F))) * (0.8F + 0.2F * hash(i, j, seed + 6)) * edge;
                        out = hash(i, j, seed + 7) < 0.4F ? -light : light;
                    }
                }
            }
        }
        return out;
    }

    /** Glass matting: fine strands, going anywhere. */
    private static float mat(float u, float v) {
        float light = 0.9F + 0.06F * noise(u * 0.8F, v * 0.8F, 5);
        for (int way = 0; way < 4; way++) {
            float angle = way * 0.79F + 0.3F;
            float x = u * Mth.cos(angle) + v * Mth.sin(angle);
            float y = v * Mth.cos(angle) - u * Mth.sin(angle) + 0.5F * noise(x * 0.5F, way, 6);
            boolean strand = hash(Mth.floor(y * 3.6F), Mth.floor(x / 2.6F + way * 0.4F), 40 + way) > 0.84F;
            light = strand ? way % 2 == 0 ? 1.0F : 0.82F : light;
        }
        return light;
    }

    /** How dark the threads of {@code cloth} are where they're lightest, against its color. */
    public static float dark(Composite cloth) {
        return switch (cloth.fiber()) {
            case GLASS -> 0.94F;
            case ARAMID -> 0.86F;
            case CARBON -> cloth.dye() == null ? 0.39F : 0.6F;
            case HYBRID -> 0.31F;
        };
    }

    /** What color the threads across it are, where they're lightest. */
    public static int across(Composite cloth) {
        if (cloth.fiber() == Fiber.HYBRID) {
            return cloth.thread();
        }
        float much = dark(cloth) * (cloth.fiber() == Fiber.CARBON ? 0.56F : cloth.fiber() == Fiber.ARAMID ? 0.8F : 0.87F);
        int rgb = Paint.rgb(cloth.paint());
        return dimmed(rgb, much);
    }

    /** {@code rgb}, {@code much} as light. */
    public static int dimmed(int rgb, float much) {
        return Math.min(255, (int) ((rgb >> 16 & 255) * much)) << 16 | Math.min(255, (int) ((rgb >> 8 & 255) * much)) << 8 | Math.min(255, (int) ((rgb & 255) * much));
    }

    /** What color it is at (u, v), as near as a flat picture gets, on the {@code cloth} itself. */
    public static int color(Composite cloth, float u, float v) {
        float light = at(cloth, u, v);
        return light < 0.0F ? dimmed(across(cloth), -light) : dimmed(Paint.rgb(cloth.paint()), dark(cloth) * light * (cloth.fiber() == Fiber.CARBON || cloth.fiber() == Fiber.HYBRID ? 1.25F : 1.0F));
    }

    /** How much of a dry patch there is at (u, v), 0 to 1, or a pinhole there (2), if {@code cloth} was laid up badly. */
    public static float dry(Composite cloth, float u, float v) {
        int flaws = cloth.flaws();
        if (flaws == 0) {
            return 0.0F;
        }
        if (hash(Mth.floor(u * 3.0F), Mth.floor(v * 3.0F), 91) > (flaws == 1 ? 0.988F : 0.965F)) {
            return 2.0F;
        }
        float cloud = 0.65F * noise(u * 0.34F, v * 0.34F, 92) + 0.35F * noise(u * 1.1F, v * 1.1F, 93);
        return Mth.clamp((cloud - (flaws == 1 ? 0.66F : 0.53F)) * 5.0F, 0.0F, 1.0F);
    }

    /** A number for the {@code i}th texel, 0 to 1, for a patch to peter out by. */
    public static float grain(int i) {
        return 0.05F + 0.95F * hash(i, i >> 7, 94);
    }

    static float noise(float x, float y, int seed) {
        int x0 = Mth.floor(x);
        int y0 = Mth.floor(y);
        float tx = x - x0;
        float ty = y - y0;
        tx = tx * tx * (3.0F - 2.0F * tx);
        ty = ty * ty * (3.0F - 2.0F * ty);
        return Mth.lerp(ty, Mth.lerp(tx, hash(x0, y0, seed), hash(x0 + 1, y0, seed)), Mth.lerp(tx, hash(x0, y0 + 1, seed), hash(x0 + 1, y0 + 1, seed)));
    }

    static float hash(int x, int y, int seed) {
        long h = x * 0xC2B2AE3D27D4EB4FL + y * 0x165667B19E3779F9L + seed * 0x27D4EB2F165667C5L;
        h ^= h >>> 29;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 32;
        return (h & 0xFFFFFF) / (float) 0x1000000;
    }
}
