package com.reiko.cars.key;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Shapes for a fob to start from. */
public enum KeyForm {
    REMOTE(oblong(19, 34, 10)), OVAL(oval(21, 33)), ROUND(oval(26, 26)), SLAB(oblong(20, 36, 3)), PEBBLE(egg(20, 26, 34)), SHIELD(-22, -30, 0, -34, 22, -30, 22, 0, 14, 20, 0, 34, -14, 20, -22, 0),
    HEART(heart()), STAR(star(5, 32, 17)), DIAMOND(0, -34, 24, 0, 0, 34, -24, 0), HEXAGON(-13, -30, 13, -30, 26, 0, 13, 30, -13, 30, -26, 0), PICK(egg(26, 12, 32)), COFFIN(-13, -36, 13, -36, 22, -12, 12, 38, -12, 38, -22, -12),
    PAW(paw()), CAR(-12, -34, 12, -34, 18, -24, 18, -8, 21, -4, 21, 8, 18, 12, 18, 30, 12, 34, -12, 34, -18, 30, -18, 12, -21, 8, -21, -4, -18, -8, -18, -24);

    /** How far from the middle its edge is, for each of the handles, from the top round to the right. */
    private final int[] radii = new int[KeyDesign.HANDLES];

    KeyForm(float... line) {
        for (int i = 0; i < radii.length; i++) {
            double way = Math.PI * 2.0 * i / radii.length;
            radii[i] = Math.clamp(Math.round(ray(line, (float) Math.sin(way), (float) -Math.cos(way))), KeyDesign.LEAST, KeyDesign.most(i));
        }
    }

    /** How far off the line is from the middle, going that way. */
    private static float ray(float[] line, float dx, float dy) {
        float best = 0.0F;
        int n = line.length / 2;
        for (int i = 0; i < n; i++) {
            float ax = line[i * 2];
            float ay = line[i * 2 + 1];
            float ex = line[(i + 1) % n * 2] - ax;
            float ey = line[(i + 1) % n * 2 + 1] - ay;
            float cross = dx * ey - dy * ex;
            if (Math.abs(cross) < 1.0E-6F) {
                continue;
            }
            float t = (ax * ey - ay * ex) / cross;
            float s = (ax * dy - ay * dx) / cross;
            if (t > 0.0F && s >= -1.0E-4F && s <= 1.0001F) {
                best = Math.max(best, t);
            }
        }
        return best;
    }

    private static float[] oval(float a, float b) {
        return egg(a, b, b);
    }

    /** Wider or narrower at one end: {@code up} is how far it goes up, and {@code down} down. */
    private static float[] egg(float a, float up, float down) {
        float[] out = new float[96];
        for (int i = 0; i < 48; i++) {
            double way = Math.PI * 2.0 * i / 48;
            out[i * 2] = a * (float) Math.sin(way);
            out[i * 2 + 1] = (float) -Math.cos(way) * (Math.cos(way) > 0.0 ? up : down);
        }
        return out;
    }

    private static float[] oblong(float a, float b, float round) {
        float[] out = new float[64];
        for (int i = 0; i < 32; i++) {
            int corner = i / 8;
            double way = Math.PI / 2.0 * (corner + i % 8 / 7.0);
            float cx = corner < 2 ? a - round : round - a;
            float cy = corner == 0 || corner == 3 ? round - b : b - round;
            out[i * 2] = cx + round * (float) Math.sin(way);
            out[i * 2 + 1] = cy - round * (float) Math.cos(way);
        }
        return out;
    }

    private static float[] heart() {
        float[] out = new float[96];
        for (int i = 0; i < 48; i++) {
            double t = Math.PI * 2.0 * i / 48;
            double s = Math.sin(t);
            out[i * 2] = (float) (1.72 * 16.0 * s * s * s);
            out[i * 2 + 1] = (float) (-1.9 * (13.0 * Math.cos(t) - 5.0 * Math.cos(2 * t) - 2.0 * Math.cos(3 * t) - Math.cos(4 * t)) - 2.0);
        }
        return out;
    }

    private static float[] star(int points, float far, float near) {
        float[] out = new float[points * 4];
        for (int i = 0; i < points * 2; i++) {
            double way = Math.PI * i / points;
            float r = i % 2 == 0 ? far : near;
            out[i * 2] = r * (float) Math.sin(way);
            out[i * 2 + 1] = -r * (float) Math.cos(way);
        }
        return out;
    }

    /** Three toes on top of a pad. */
    private static float[] paw() {
        float[] out = new float[144];
        for (int i = 0; i < 72; i++) {
            double way = Math.PI * 2.0 * i / 72;
            double off = Math.toDegrees(way > Math.PI ? Math.PI * 2.0 - way : way);
            float r = off < 80.0 ? 23.0F + 9.0F * (float) Math.abs(Math.cos(Math.toRadians(off * 180.0 / 52.0))) : 26.0F;
            out[i * 2] = r * (float) Math.sin(way) * 0.95F;
            out[i * 2 + 1] = -r * (float) Math.cos(way);
        }
        return out;
    }

    public int[] radii() {
        return radii.clone();
    }

    /** The one {@code design} has the shape of, or null if it's its own. */
    @Nullable
    public static KeyForm of(KeyDesign design) {
        for (KeyForm form : values()) {
            boolean same = true;
            for (int i = 0; i < KeyDesign.HANDLES; i++) {
                same &= design.radius(i) == form.radii[i];
            }
            if (same) {
                return form;
            }
        }
        return null;
    }

    public Component displayName() {
        return Component.translatable("key.reikocars.form." + name().toLowerCase(Locale.ROOT));
    }
}
