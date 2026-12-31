package com.reiko.cars.client.key;

import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.key.Keychain;

/** What hangs on a key's ring, each about sixteen points high: the middle of its top, where it hangs from, is at nothing, and it goes down from there. */
final class Charms {
    private Charms() {
    }

    static void draw(KeyPen pen, Keychain what, DashColor dye) {
        int color = KeyPen.solid(dye.rgb);
        int dark = KeyPen.shade(dye.rgb, 0.7F);
        switch (what) {
            case NONE -> {
            }
            case TAG -> {
                float[] line = {-1.6F, 0.0F, -4.6F, -3.0F, -4.6F, -16.0F, -3.4F, -17.5F, 3.4F, -17.5F, 4.6F, -16.0F, 4.6F, -3.0F, 1.6F, 0.0F};
                pen.slab(0.0F, -9.0F, line, -0.7F, 0.7F, color, dark);
                pen.disc(0.0F, -2.8F, 1.1F, -0.8F, 0.8F, 8, 0xFFC9CDD3, 0xFFC9CDD3);
                int thread = KeyPen.shade(com.reiko.cars.glass.ShapeMaker.mix(dye.rgb, 0xFFFFFF, 0.6F), 1.0F);
                for (int i = 0; i < 5; i++) {
                    pen.box(-3.9F, -6.4F - i * 2.2F, 0.7F, -3.5F, -5.2F - i * 2.2F, 0.8F, thread);
                    pen.box(3.5F, -6.4F - i * 2.2F, 0.7F, 3.9F, -5.2F - i * 2.2F, 0.8F, thread);
                }
            }
            case DICE -> {
                die(pen, -3.6F, -4.0F, 0.4F, color);
                die(pen, 3.4F, -10.6F, -0.4F, color);
                pen.box(-0.25F, -4.0F, -0.25F, 0.25F, 0.0F, 0.25F, 0xFFE8E4DA);
                pen.box(2.0F, -8.0F, -0.65F, 2.5F, -0.5F, -0.15F, 0xFFE8E4DA);
            }
            case POMPOM -> {
                pen.ball(0.0F, -8.0F, 0.0F, 7.0F, 7.0F, 7.0F, color, 0.2F);
                for (int i = 0; i < 18; i++) { // (tufts)
                    double up = Math.asin(-0.9 + 1.8 * i / 17.0);
                    double round = i * 2.4;
                    float x = 6.6F * (float) (Math.cos(up) * Math.sin(round));
                    float y = -8.0F + 6.6F * (float) Math.sin(up);
                    float z = 6.6F * (float) (Math.cos(up) * Math.cos(round));
                    pen.ball(x, y, z, 1.8F, 1.8F, 1.8F, KeyPen.shade(dye.rgb, i % 3 == 0 ? 1.12F : i % 3 == 1 ? 0.86F : 1.0F), 0.1F);
                }
            }
            case STAR -> {
                float[] line = new float[20];
                for (int i = 0; i < 10; i++) {
                    double way = Math.PI / 2.0 + Math.PI * i / 5.0;
                    float r = i % 2 == 0 ? 8.0F : 3.7F;
                    line[i * 2] = r * (float) Math.cos(way);
                    line[i * 2 + 1] = -8.0F + r * (float) Math.sin(way);
                }
                raised(pen, 0.0F, -8.0F, line, 1.0F, 2.4F, color);
            }
            case HEART -> {
                float[] line = new float[40];
                for (int i = 0; i < 20; i++) {
                    double t = -Math.PI * 2.0 * i / 20.0;
                    double s = Math.sin(t);
                    line[i * 2] = (float) (0.47 * 16.0 * s * s * s);
                    line[i * 2 + 1] = -8.0F + (float) (0.47 * (13.0 * Math.cos(t) - 5.0 * Math.cos(2 * t) - 2.0 * Math.cos(3 * t) - Math.cos(4 * t)));
                }
                raised(pen, 0.0F, -9.0F, line, 1.2F, 2.8F, color);
            }
            case DUCK -> {
                pen.ball(0.8F, -11.6F, 0.0F, 6.4F, 4.2F, 4.2F, color, 0.0F);
                pen.ball(5.8F, -9.2F, 0.0F, 2.2F, 1.6F, 1.4F, color, 0.0F);
                pen.ball(-3.0F, -5.0F, 0.0F, 3.7F, 3.7F, 3.5F, color, 0.0F);
                pen.box(-8.4F, -6.2F, -1.4F, -5.8F, -5.0F, 1.4F, 0xFFF08A1E);
                for (int side = -1; side <= 1; side += 2) {
                    pen.ball(-4.8F, -3.9F, 2.6F * side, 0.7F, 0.8F, 0.7F, 0xFF14161A, 0.0F);
                    pen.ball(1.6F, -11.0F, 3.4F * side, 3.6F, 2.2F, 1.6F, dark, 0.0F);
                }
            }
            case CAR -> {
                pen.box(-8.0F, -11.4F, -3.2F, 8.0F, -7.4F, 3.2F, color);
                pen.box(-4.4F, -7.4F, -2.8F, 4.6F, -4.0F, 2.8F, 0xFF27303C);
                pen.box(-3.8F, -4.2F, -2.9F, 4.0F, -3.4F, 2.9F, color);
                pen.box(-0.4F, -7.4F, -2.95F, 0.4F, -4.0F, 2.95F, color);
                for (int i = 0; i < 4; i++) {
                    float z = i < 2 ? 2.4F : -3.6F;
                    float x = i % 2 == 0 ? -4.8F : 4.8F;
                    pen.disc(x, -11.4F, 2.2F, z, z + 1.2F, 10, 0xFF17191D, 0xFF17191D);
                    pen.disc(x, -11.4F, 1.1F, z - 0.1F, z + 1.3F, 8, 0xFFC9CDD3, 0xFFC9CDD3);
                }
                pen.box(-8.2F, -9.4F, -2.6F, -7.9F, -8.2F, 2.6F, 0xFFFFF0B8);
                pen.box(7.9F, -9.4F, -2.6F, 8.2F, -8.2F, 2.6F, 0xFFD8281E);
            }
            case CREEPER -> {
                pen.box(-5.5F, -13.0F, -5.0F, 5.5F, -2.0F, 5.0F, 0xFF55B04C);
                patches(pen, -13.0F, 0x55B04C);
                int black = 0xFF101210;
                pen.box(-4.1F, -7.5F, 5.0F, -1.4F, -4.8F, 5.15F, black);
                pen.box(1.4F, -7.5F, 5.0F, 4.1F, -4.8F, 5.15F, black);
                pen.box(-1.4F, -10.2F, 5.0F, 1.4F, -7.5F, 5.15F, black);
                pen.box(-2.75F, -11.6F, 5.0F, -1.4F, -8.8F, 5.15F, black);
                pen.box(1.4F, -11.6F, 5.0F, 2.75F, -8.8F, 5.15F, black);
            }
            case EIGHT_BALL -> {
                pen.ball(0.0F, -8.0F, 0.0F, 7.0F, 7.0F, 7.0F, 0xFF16181C, 0.0F);
                pen.disc(0.0F, -8.0F, 3.4F, 5.6F, 6.9F, 12, 0xFFF4F2EC, 0xFFF4F2EC);
                pen.ring(0.0F, -7.0F, 0.95F, 0.28F, 0xFF16181C);
                for (int i = 0; i < 2; i++) {
                    float r = i == 0 ? 0.9F : 1.15F;
                    float y = i == 0 ? -6.75F : -9.0F;
                    pen.disc(0.0F, y, r, 6.9F, 7.0F, 10, 0xFF16181C, 0xFF16181C);
                    pen.disc(0.0F, y, r * 0.45F, 7.0F, 7.05F, 8, 0xFFF4F2EC, 0xFFF4F2EC);
                }
            }
            case BELL -> {
                pen.turned(0.0F, color, 0.0F, -0.6F, 2.2F, -1.2F, 4.0F, -3.6F, 4.6F, -9.0F, 6.6F, -12.4F, 6.6F, -13.4F, 0.0F, -13.2F);
                pen.turned(0.0F, dark, 4.75F, -8.4F, 4.95F, -9.6F, 4.6F, -9.6F);
                pen.ball(0.0F, -14.0F, 0.0F, 1.8F, 1.8F, 1.8F, 0xFF3A3D44, 0.0F);
            }
            case SLIME -> {
                pen.box(-6.0F, -14.0F, -6.0F, 6.0F, -2.0F, 6.0F, com.reiko.cars.glass.ShapeMaker.shade(dye.rgb, 1.06F));
                patches(pen, -14.0F, dye.rgb);
                int eye = 0xFF16301A;
                pen.box(-4.2F, -7.4F, 6.0F, -1.6F, -4.8F, 6.15F, eye);
                pen.box(1.6F, -7.4F, 6.0F, 4.2F, -4.8F, 6.15F, eye);
                pen.box(-0.2F, -11.2F, 6.0F, 1.6F, -9.6F, 6.15F, eye);
            }
            case SKULL -> {
                int bone = 0xFFE6E2D4;
                pen.box(-5.4F, -9.6F, -4.6F, 5.4F, -1.0F, 4.6F, bone);
                pen.box(-3.8F, -13.0F, -3.6F, 3.8F, -9.6F, 3.9F, KeyPen.shade(bone, 0.93F));
                pen.box(-4.2F, -7.4F, 4.6F, -1.2F, -4.4F, 4.75F, 0xFF1C1B1A);
                pen.box(1.2F, -7.4F, 4.6F, 4.2F, -4.4F, 4.75F, 0xFF1C1B1A);
                pen.box(-0.7F, -9.2F, 4.6F, 0.7F, -7.6F, 4.75F, 0xFF1C1B1A);
                for (int i = 0; i < 3; i++) {
                    pen.box(-2.2F + i * 2.0F, -13.0F, 3.9F, -1.8F + i * 2.0F, -10.4F, 4.0F, 0xFF4A463E);
                }
            }
        }
    }

    /** Its edges thinner than its middle, so there's a side to it that's lit. */
    private static void raised(KeyPen pen, float cx, float cy, float[] line, float thin, float thick, int color) {
        int n = line.length / 2;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            float ax = line[i * 2];
            float ay = line[i * 2 + 1];
            float bx = line[j * 2];
            float by = line[j * 2 + 1];
            pen.quad(color, cx, cy, thick, ax, ay, thin, bx, by, thin, cx, cy, thick);
            pen.quad(color, cx, cy, -thick, bx, by, -thin, ax, ay, -thin, cx, cy, -thick);
            pen.quad(color, ax, ay, -thin, bx, by, -thin, bx, by, thin, ax, ay, thin);
        }
    }

    /** Squares a bit lighter and darker than the rest, on what's in front. */
    private static void patches(KeyPen pen, float bottom, int rgb) {
        for (int i = 0; i < 9; i++) {
            float x = -4.5F + (i * 5 % 9) * 1.0F;
            float y = bottom + 1.0F + (i * 7 % 10) * 0.95F;
            pen.box(x, y, 4.9F, x + 1.3F, y + 1.3F, 5.05F, com.reiko.cars.glass.ShapeMaker.shade(rgb, i % 2 == 0 ? 1.16F : 0.82F));
        }
    }

    private static void die(KeyPen pen, float x, float y, float z, int color) {
        float half = 3.0F;
        pen.box(x - half, y - half * 2.0F, z - half, x + half, y, z + half, color);
        int pip = com.reiko.cars.glass.ShapeMaker.mix(color & 0xFFFFFF, 0xFFFFFF, 1.0F) | 0xFF000000;
        if ((color >> 16 & 255) + (color >> 8 & 255) + (color & 255) > 560) {
            pip = 0xFF17191D;
        }
        float[][] pips = {{0, 0}, {-1.5F, -1.5F}, {1.5F, 1.5F}, {-1.5F, 1.5F}, {1.5F, -1.5F}};
        for (float[] at : pips) {
            pen.disc(x + at[0], y - half + at[1], 0.62F, z + half, z + half + 0.08F, 8, pip, pip);
        }
        for (int i = 1; i <= 2; i++) {
            float dy = i == 1 ? -1.4F : 1.4F;
            pen.quad(pip, x + half + 0.05F, y - half + dy - 0.6F, z + dy + 0.6F, x + half + 0.05F, y - half + dy - 0.6F, z + dy - 0.6F, x + half + 0.05F, y - half + dy + 0.6F, z + dy - 0.6F, x + half + 0.05F, y - half + dy + 0.6F, z + dy + 0.6F);
        }
    }
}
