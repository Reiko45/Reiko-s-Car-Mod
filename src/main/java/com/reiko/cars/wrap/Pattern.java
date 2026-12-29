package com.reiko.cars.wrap;

import java.util.Locale;
import net.minecraft.network.chat.Component;

/**
 * A ready-made pattern to put on a wrap and draw on from there. Each goes by where a pixel is on an ordinary car with its skin unrolled
 * flat: how far {@code along} it is from the nose, and how far up and {@code around} it is from the ground, over the edge of the roof and in to the
 * middle. So it runs on from the sides over the top, and round the corners to the front and the back.
 */
public enum Pattern {
    /** All over. */
    SOLID {
        @Override
        int at(float along, float around, float across) {
            return 1;
        }
    },
    /** Below a line along the sides. */
    LOWER {
        @Override
        int at(float along, float around, float across) {
            return around < 10.4F ? 1 : 0;
        }
    },
    /** Thick at the nose, and thinning out toward the tail. */
    FADE_BACK {
        @Override
        int at(float along, float around, float across) {
            return 1.06F - along / LENGTH > grain(along, around) ? 1 : 0;
        }
    },
    /** Thick at the bottom, and thinning out toward the roof. */
    FADE_UP {
        @Override
        int at(float along, float around, float across) {
            return 1.06F - around / HEIGHT > grain(along, around) ? 1 : 0;
        }
    },
    /** Two down the middle. */
    STRIPES {
        @Override
        int at(float along, float around, float across) {
            return across > 1.3F && across < 4.8F ? 1 : 0;
        }
    },
    SLASHES {
        @Override
        int at(float along, float around, float across) {
            return wrapped(along + around * 0.62F, 13.0F) < 4.5F ? 1 : 0;
        }
    },
    CHECKERS {
        @Override
        int at(float along, float around, float across) {
            return (floor(along / 3.625F) + floor(around / 3.25F) & 1) == 0 ? 1 : 0;
        }
    },
    DOTS {
        @Override
        int at(float along, float around, float across) {
            int row = floor(around / 4.0F);
            float x = wrapped(along + (row & 1) * 2.3F, 4.6F) - 2.3F;
            float y = around - row * 4.0F - 2.0F;
            return x * x + y * y < 1.7F ? 1 : 0;
        }
    },
    CAMO {
        @Override
        int at(float along, float around, float across) {
            return noise(along, around, 8.0F, 1) > 0.56F ? 1 : noise(along, around, 7.0F, 2) > 0.58F ? 2 : 0;
        }
    },
    DIGITAL {
        @Override
        int at(float along, float around, float across) {
            float a = floor(along / 1.36F) * 1.36F;
            float b = floor(around / 1.22F) * 1.22F;
            float rough = 0.14F * (hash(floor(along / 1.36F), floor(around / 1.22F), 5) - 0.5F);
            return noise(a, b, 8.0F, 3) + rough > 0.56F ? 1 : noise(a, b, 7.0F, 4) - rough > 0.58F ? 2 : 0;
        }
    },
    TIGER {
        @Override
        int at(float along, float around, float across) {
            float bent = along + 1.5F * (float) Math.sin(around * 0.42F) + 2.0F * (noise(along, around, 6.0F, 6) - 0.5F);
            int stripe = floor(bent / 5.0F);
            float off = Math.abs(bent - stripe * 5.0F - 2.5F);
            // Down from the top, or up from the bottom, and every other one further.
            float reach = 13.0F + 9.0F * hash(stripe, 0, 7);
            float down = (hash(stripe, 1, 7) < 0.35F ? around : HEIGHT + 4.0F - around) / reach;
            return off < 1.75F * (1.0F - Math.max(0.0F, down)) || around > HEIGHT + 4.0F && off < 1.5F * hash(stripe, 2, 7) + 0.4F ? 1 : 0;
        }
    },
    /** Back from the nose: the first color with the second inside it. */
    FLAMES {
        @Override
        int at(float along, float around, float across) {
            float in = -1.0F;
            for (int lick = 0; lick < 12; lick++) {
                float half = 1.5F + 0.9F * hash(lick, 0, 9);
                float length = 13.0F + (lick % 2 == 0 ? 22.0F : 7.0F) * (0.7F + 0.5F * hash(lick, 1, 9));
                float way = (along - 3.0F) / length;
                if (way > 1.0F) {
                    continue;
                }
                float middle = lick * 3.3F + 1.5F + (way <= 0.0F ? 0.0F : 1.3F * (float) Math.sin(way * 5.5F + lick) * way);
                float wide = way <= 0.0F ? 3.0F : (half + 0.8F) * (float) Math.pow(1.0F - way, 0.62);
                in = Math.max(in, wide - Math.abs(around - middle));
            }
            return in <= 0.0F ? 0 : in > 0.85F && along < 26.0F || in > 1.0F ? 2 : 1;
        }
    },
    ZIGZAG {
        @Override
        int at(float along, float around, float across) {
            float line = 12.0F + 3.4F * (Math.abs(wrapped(along, 9.0F) - 4.5F) / 2.25F - 1.0F);
            return Math.abs(around - line) < 1.5F ? 1 : 0;
        }
    },
    HONEYCOMB {
        @Override
        int at(float along, float around, float across) {
            float wide = 5.4F;
            float tall = wide * 0.866F;
            float near = Float.MAX_VALUE;
            float next = Float.MAX_VALUE;
            int row = floor(around / tall);
            for (int r = row - 1; r <= row + 2; r++) {
                float shift = (r & 1) * wide / 2.0F;
                int column = floor((along - shift) / wide);
                for (int c = column - 1; c <= column + 2; c++) {
                    float dx = along - shift - c * wide;
                    float dy = around - r * tall;
                    float away = (float) Math.sqrt(dx * dx + dy * dy);
                    if (away < near) {
                        next = near;
                        near = away;
                    } else {
                        next = Math.min(next, away);
                    }
                }
            }
            return next - near < 0.62F ? 1 : 0;
        }
    },
    SPLATTER {
        @Override
        int at(float along, float around, float across) {
            for (float size : new float[] {9.0F, 4.0F}) {
                int column = floor(along / size);
                int row = floor(around / size);
                for (int c = column - 1; c <= column + 1; c++) {
                    for (int r = row - 1; r <= row + 1; r++) {
                        if (hash(c, r, 11 + (int) size) > 0.45F) {
                            continue;
                        }
                        float dx = along - (c + 0.2F + 0.6F * hash(c, r, 12)) * size;
                        float dy = around - (r + 0.2F + 0.6F * hash(c, r, 13)) * size;
                        float round = (float) Math.atan2(dy, dx);
                        float reach = size * (0.12F + 0.26F * hash(c, r, 14)) * (1.0F + 0.34F * (float) Math.sin(round * 5.0F + c * 3.0F) + 0.22F * (float) Math.sin(round * 9.0F + r));
                        if (dx * dx + dy * dy < reach * reach) {
                            return 1;
                        }
                    }
                }
            }
            return 0;
        }
    },
    /** A few big ones with four points, and a lot of little ones. */
    STARS {
        @Override
        int at(float along, float around, float across) {
            int column = floor(along / 6.0F);
            int row = floor(around / 6.0F);
            float dx = Math.abs(along - (column + 0.3F + 0.4F * hash(column, row, 15)) * 6.0F);
            float dy = Math.abs(around - (row + 0.3F + 0.4F * hash(column, row, 16)) * 6.0F);
            float big = hash(column, row, 17) < 0.4F ? 1.0F + 1.5F * hash(column, row, 18) : 0.0F;
            boolean star = big > 0.0F && Math.sqrt(dx) + Math.sqrt(dy) < Math.sqrt(big);
            return star || hash(floor(along / 0.4531F), floor(around / 0.40625F), 19) < 0.018F ? 1 : 0;
        }
    };

    public static final Pattern[] ALL = values();
    /** The car it's measured on, in sixteenths of a block: how long, how high, and half as wide as it is. */
    static final float LENGTH = 58.0F;
    static final float HEIGHT = 26.0F;
    static final float HALF = 13.0F;

    /**
     * What's there: 1 for the first color, 2 for the second, or 0 for whatever was there before.
     *
     * @param across how far it is from the middle of the car
     */
    abstract int at(float along, float around, float across);

    /** The same for a pixel of {@code view}. */
    public int at(View view, int x, int y) {
        float u = (x + 0.5F) / view.width;
        float v = (y + 0.5F) / view.height;
        if (view == View.LEFT || view == View.RIGHT) {
            return at((view == View.LEFT ? u : 1.0F - u) * LENGTH, (1.0F - v) * HEIGHT, HALF);
        }
        float across = Math.abs((view == View.TOP ? v : u) * 2.0F - 1.0F) * HALF;
        if (view == View.TOP) {
            return at(u * LENGTH, HEIGHT + HALF - across, across);
        }
        return at(view == View.FRONT ? across - HALF : LENGTH + HALF - across, (1.0F - v) * HEIGHT, across);
    }

    public Component title() {
        return Component.translatable("gui.reikocars.wrap.pattern." + name().toLowerCase(Locale.ROOT));
    }

    // ---- what they're made of ----

    private static int floor(float value) {
        return (int) Math.floor(value);
    }

    /** {@code value} counted round and round from 0 to {@code by}. */
    private static float wrapped(float value, float by) {
        return value - floor(value / by) * by;
    }

    private static float hash(int x, int y, int seed) {
        long h = x * 0xC2B2AE3D27D4EB4FL + y * 0x165667B19E3779F9L + seed * 0x9E3779B97F4A7C15L;
        h ^= h >>> 29;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 32;
        return (h & 0xFFFFFF) / (float) 0x1000000;
    }

    /** Smooth blotches about {@code size} across, 0 to 1. */
    private static float noise(float x, float y, float size, int seed) {
        return 0.68F * smooth(x / size, y / size, seed) + 0.32F * smooth(x / size * 2.1F + 7.0F, y / size * 2.1F + 3.0F, seed + 50);
    }

    private static float smooth(float x, float y, int seed) {
        int x0 = floor(x);
        int y0 = floor(y);
        float tx = x - x0;
        float ty = y - y0;
        tx = tx * tx * (3.0F - 2.0F * tx);
        ty = ty * ty * (3.0F - 2.0F * ty);
        float top = hash(x0, y0, seed) + (hash(x0 + 1, y0, seed) - hash(x0, y0, seed)) * tx;
        float bottom = hash(x0, y0 + 1, seed) + (hash(x0 + 1, y0 + 1, seed) - hash(x0, y0 + 1, seed)) * tx;
        return top + (bottom - top) * ty;
    }

    /** An even scatter of heights from 0 to 1, a pixel each, to thin a color out by: the old printer's screen. */
    private static float grain(float along, float around) {
        int x = floor(along / (LENGTH / 128.0F) + 512.0F);
        int y = floor(around / (HEIGHT / 64.0F) + 512.0F);
        int sum = 0;
        for (int bit = 0; bit < 3; bit++) {
            int a = x >> bit & 1;
            int b = y >> bit & 1;
            sum |= ((a ^ b) << 1 | b) << 2 * (2 - bit);
        }
        return (sum + 0.5F) / 64.0F;
    }
}
