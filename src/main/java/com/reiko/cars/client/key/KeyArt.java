package com.reiko.cars.client.key;

import static com.reiko.cars.glass.ShapeMaker.hash;
import static com.reiko.cars.glass.ShapeMaker.mix;
import static com.reiko.cars.glass.ShapeMaker.shade;

import com.mojang.blaze3d.platform.NativeImage;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.badge.Badge;
import com.reiko.cars.badge.Ink;
import com.reiko.cars.badge.Stamp;
import com.reiko.cars.client.badge.Stamps;
import com.reiko.cars.client.dash.Icon;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.dashboard.DashPaint;
import com.reiko.cars.dashboard.Finish;
import com.reiko.cars.key.FobButton;
import com.reiko.cars.key.KeyDesign;
import com.reiko.cars.key.KeyThing;
import com.reiko.cars.wheels.WheelLetters;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import org.jetbrains.annotations.Nullable;

/**
 * What a fob looks like from straight in front, and from behind, made: the two side by side on one picture, {@link #FINE} texels to each of its points. What stands out
 * of it is on there too, where it stands (see {@link KeyModel}). Each is made once, and the ones that haven't been seen for the longest are thrown out.
 */
public final class KeyArt {
    public static final int FINE = 4;
    static final int WIDE = KeyDesign.WIDE * FINE;
    static final int TALL = KeyDesign.TALL * FINE;
    private static final int KEPT = 48;
    /** The band round the edge gets this much wider with each step. */
    private static final float RIM = 1.7F;
    private static int made;

    private record Kind(String code, int paint, @Nullable String badge) {
    }

    private record Made(ResourceLocation id, DynamicTexture picture) {
    }

    private static final Map<Kind, Made> PICTURES = new LinkedHashMap<>(64, 0.75F, true);
    @Nullable
    private static Stamps stamps;
    @Nullable
    private static float[] icons;

    private KeyArt() {
    }

    /** {@code paint} is the color of the car it's for, for what's painted the same. */
    public static ResourceLocation of(KeyDesign design, int paint, @Nullable Badge badge) {
        Kind kind = new Kind(design.code(), design.finish == Finish.PAINTED ? paint & 0xFFFFFF : 0, badge != null && design.has(KeyThing.Kind.BADGE) ? badge.art() : null);
        Made has = PICTURES.get(kind);
        if (has == null) {
            NativeImage image = new NativeImage(WIDE * 2, TALL, true);
            new Painter(design, paint, badge).draw(image);
            has = new Made(ReikoCars.id("dynamic/key/" + made++ + ".png"), new DynamicTexture(image));
            Minecraft.getInstance().getTextureManager().register(has.id, has.picture);
            PICTURES.put(kind, has);
            if (PICTURES.size() > KEPT) {
                var oldest = PICTURES.entrySet().iterator();
                Made gone = oldest.next().getValue();
                oldest.remove();
                Minecraft.getInstance().getTextureManager().release(gone.id);
            }
        }
        return has.id;
    }

    /** How much of a texel of one of the buttons' pictures is filled in, at ({@code u}, {@code v}) across and down it, 0 to 1 each. */
    private static float icon(Icon icon, float u, float v) {
        if (icons == null) {
            icons = new float[Icon.SIZE * Icon.SIZE * Icon.values().length];
            try (InputStream in = Minecraft.getInstance().getResourceManager().open(Icon.SHEET); NativeImage sheet = NativeImage.read(in)) {
                for (int i = 0; i < icons.length; i++) {
                    int which = i / (Icon.SIZE * Icon.SIZE);
                    int at = i % (Icon.SIZE * Icon.SIZE);
                    icons[i] = (sheet.getPixelRGBA(which % Icon.ACROSS * Icon.SIZE + at % Icon.SIZE, which / Icon.ACROSS * Icon.SIZE + at / Icon.SIZE) >>> 24) / 255.0F;
                }
            } catch (IOException e) {
                ReikoCars.LOGGER.warn("Couldn't read the pictures on a key's buttons", e);
            }
        }
        // (An average of what's round it: they're drawn a good deal bigger than they're wanted.)
        float sum = 0.0F;
        for (int i = 0; i < 9; i++) {
            int x = (int) (u * Icon.SIZE + (i % 3 - 1) * 1.1F);
            int y = (int) (v * Icon.SIZE + (i / 3 - 1) * 1.1F);
            sum += x < 0 || y < 0 || x >= Icon.SIZE || y >= Icon.SIZE ? 0.0F : icons[(icon.ordinal() * Icon.SIZE + y) * Icon.SIZE + x];
        }
        return sum / 9.0F;
    }

    static Icon icon(FobButton job) {
        return switch (job) {
            case LOCK -> Icon.LOCK;
            case PANIC -> Icon.BELL;
            case START -> Icon.POWER;
            case FIND -> Icon.FIND;
            case COME -> Icon.CALL_CAR;
            case AHEAD, BACK -> Icon.ARROW;
            case PARK -> Icon.PARK;
            case DOOR -> Icon.DOOR;
            case TRUNK -> Icon.TRUNK;
            case TOP -> Icon.TOP;
            case LIGHTS -> Icon.LIGHTS;
        };
    }

    private static Stamp emblem(int which) {
        if (stamps == null) {
            stamps = Stamps.read();
        }
        return stamps.emblems.isEmpty() ? new Stamp(1, 1, new byte[] {1}) : stamps.emblems.get(which % stamps.emblems.size());
    }

    static boolean isMetal(DashColor color) {
        return color == DashColor.SILVER || color == DashColor.GOLD || color == DashColor.BRASS || color == DashColor.COPPER;
    }

    /** One picture being painted. */
    private static final class Painter {
        private static final int STEPS = 720;

        private final KeyDesign design;
        private final int paint;
        @Nullable
        private final Badge badge;
        /** How far out its edge is, all the way round: it's quicker to look up than to work out. */
        private final float[] edge = new float[STEPS];
        private final float[] bounds;

        Painter(KeyDesign design, int paint, @Nullable Badge badge) {
            this.design = design;
            this.paint = paint;
            this.badge = badge;
            bounds = design.bounds();
            float[][] line = design.outline();
            for (int i = 0; i < STEPS; i++) {
                double way = Math.PI * 2.0 * i / STEPS;
                float dx = (float) Math.sin(way);
                float dy = (float) -Math.cos(way);
                float best = 0.0F;
                for (int j = 0; j < line.length; j++) {
                    float ax = line[j][0] - KeyDesign.MID_X;
                    float ay = line[j][1] - KeyDesign.MID_Y;
                    float ex = line[(j + 1) % line.length][0] - KeyDesign.MID_X - ax;
                    float ey = line[(j + 1) % line.length][1] - KeyDesign.MID_Y - ay;
                    float cross = dx * ey - dy * ex;
                    if (Math.abs(cross) > 1.0E-6F) {
                        float t = (ax * ey - ay * ex) / cross;
                        float s = (ax * dy - ay * dx) / cross;
                        best = t > 0.0F && s >= -1.0E-3F && s <= 1.001F ? Math.max(best, t) : best;
                    }
                }
                edge[i] = best;
            }
        }

        void draw(NativeImage image) {
            for (int py = 0; py < TALL; py++) {
                for (int px = 0; px < WIDE; px++) {
                    float x = (px + 0.5F) / FINE;
                    float y = (py + 0.5F) / FINE;
                    float in = inside(x, y);
                    // (A bit past the edge too, so there's never a gap in it from close up.)
                    int front = in < -1.5F ? 0 : front(x, y, in);
                    int back = in < -1.5F ? 0 : back(x, y, in);
                    image.setPixelRGBA(px, py, FastColor.ABGR32.fromArgb32(front));
                    image.setPixelRGBA(WIDE + px, py, FastColor.ABGR32.fromArgb32(back));
                }
            }
        }

        /** How far inside the edge it is, in points: exactly near the edge, and near enough further in. */
        private float inside(float x, float y) {
            float dx = x - KeyDesign.MID_X;
            float dy = y - KeyDesign.MID_Y;
            float far = (float) Math.hypot(dx, dy);
            double way = Math.atan2(dx, -dy);
            float out = edge[Math.floorMod((int) Math.round(way / (Math.PI * 2.0) * STEPS), STEPS)];
            float off = out - far;
            return off < -4.0F ? off : off > 16.0F ? 8.0F : design.inside(x, y);
        }

        /** What it's made of, with the light on it from the top left. */
        private int shell(float x, float y, float in) {
            float down = (y - bounds[0]) / Math.max(1.0F, bounds[1] - bounds[0]);
            float light = 1.07F - 0.16F * down;
            if (design.join == KeyDesign.Join.BARE) {
                float brushed = 0.92F + 0.12F * hash((int) Math.floor(x * 3.0F), (int) Math.floor(y / 5.0F), 5) + 0.05F * hash((int) (x * 4), (int) (y * 4), 6);
                return shade(design.metal.at(1.0F - down), light * brushed * (in < 1.2F ? 1.14F : 1.0F));
            }
            if (in < design.rim * RIM) {
                return metal(design.rimColor.rgb, x, y, isMetal(design.rimColor) ? 1.0F : 0.35F);
            }
            if (design.rim > 0 && in < design.rim * RIM + 0.7F) {
                light *= 0.72F;
            }
            int color = design.finish == Finish.PAINTED ? shade(paint, light * (1.0F + 0.22F * Math.max(0.0F, 1.0F - Math.abs((x * 0.5F + y * 0.35F) % 34.0F - 9.0F) / 4.0F)))
                    : DashPaint.finish(design.finish, design.color, x + 7.0F, y + 11.0F, light);
            // A row of stitches, a little way in, on what's sewn.
            if (design.finish.isSewn()) {
                float from = in - design.rim * RIM - 2.4F;
                double round = Math.atan2(x - KeyDesign.MID_X, KeyDesign.MID_Y - y) * 22.0;
                if (Math.abs(from) < 0.45F && round - Math.floor(round) < 0.62) {
                    return shade(mix(design.color.rgb, 0xFFFFFF, 0.55F), light);
                }
                color = Math.abs(from) < 0.9F ? shade(color, 0.9F) : color;
            }
            return color;
        }

        /** Something polished, or with only so much of a {@code shine} on it. */
        private static int metal(int rgb, float x, float y, float shine) {
            float wave = (float) Math.sin((x * 0.6F + y) * 0.16F);
            return shade(rgb, 1.0F + shine * (0.2F * wave - 0.02F));
        }

        private int back(float x, float y, float in) {
            int color = shell(x, y, in);
            // The seam round the lid of its battery.
            float ring = (float) Math.hypot(x - KeyDesign.MID_X, y - KeyDesign.MID_Y);
            if (design.join != KeyDesign.Join.BARE && design.thick != KeyDesign.Thick.CARD) {
                color = Math.abs(ring - 7.0F) < 0.35F || Math.abs(y - KeyDesign.MID_Y) < 0.5F && ring < 4.0F ? shade(color, 0.55F) : color;
            }
            return color;
        }

        private int front(float x, float y, float in) {
            int color = shell(x, y, in);
            for (KeyThing thing : design.things) {
                float inside = thing.inside(x, y);
                // It throws a bit of shadow on what's round it.
                if (inside < 0.0F && inside > -1.3F && thing.rises() > 0.0F && (thing.kind() == KeyThing.Kind.BUTTON || thing.kind() == KeyThing.Kind.STONE)) {
                    color = shade(color, 0.7F + 0.23F * -inside);
                }
                if (inside >= 0.0F) {
                    color = switch (thing.kind()) {
                        case BUTTON -> button(thing, x, y, inside, color);
                        case EMBLEM -> stamped(thing, x, y, color, emblem(thing.what()));
                        case WORDS -> stamped(thing, x, y, color, null);
                        case BADGE -> badge(thing, x, y, color);
                        case STONE -> stone(thing, x, y, inside);
                    };
                }
            }
            return color;
        }

        private int button(KeyThing thing, float x, float y, float inside, int under) {
            boolean flat = thing.style() == KeyThing.BUTTON_FLAT;
            float down = (y - thing.y()) / thing.h();
            int color = under;
            if (flat) {
                color = Math.abs(inside - 0.7F) < 0.35F ? mix(under, thing.b().rgb, 0.55F) | 0xFF000000 : shade(under, 0.93F);
            } else {
                color = isMetal(thing.a()) ? metal(thing.a().rgb, x * 2.0F, y * 2.0F, 0.9F) : shade(thing.a().rgb, 1.14F - 0.26F * down);
                // Dished in the middle, with a bright edge along the top of it.
                color = inside < 0.8F ? shade(color, down < 0.45F ? 1.28F : 0.78F) : shade(color, 0.94F + 0.1F * down);
            }
            float size = Math.min(thing.w(), thing.h()) * (thing.job() == FobButton.AHEAD || thing.job() == FobButton.BACK ? 0.5F : 0.68F);
            float u = (x - thing.midX()) / size + 0.5F;
            float v = (y - thing.midY()) / size + 0.5F;
            if (u < 0.0F || v < 0.0F || u >= 1.0F || v >= 1.0F) {
                return color;
            }
            float mark = icon(icon(thing.job()), u, thing.job() == FobButton.BACK ? 1.0F - v : v);
            return 0xFF000000 | mix(color, thing.b().rgb, mark);
        }

        /** Whether some of {@code thing}, an emblem or letters, is at ({@code x}, {@code y}). */
        private static boolean on(KeyThing thing, float x, float y, @Nullable Stamp stamp) {
            if (stamp == null) {
                float scale = (float) WheelLetters.HEIGHT / thing.h();
                return WheelLetters.is(thing.words(), (int) Math.floor((x - thing.x()) * scale), (int) Math.floor((y - thing.y()) * scale));
            }
            float scale = Math.max(stamp.width(), stamp.height()) / (float) thing.w();
            int px = (int) Math.floor((x - thing.midX()) * scale + stamp.width() / 2.0F);
            int py = (int) Math.floor((y - thing.midY()) * scale + stamp.height() / 2.0F);
            return px >= 0 && py >= 0 && px < stamp.width() && py < stamp.height() && stamp.at(px, py) != 0;
        }

        private int stamped(KeyThing thing, float x, float y, int under, @Nullable Stamp stamp) {
            boolean on = on(thing, x, y, stamp);
            if (thing.style() == 0) {
                return on ? 0xFF000000 | mix(under, isMetal(thing.a()) ? metal(thing.a().rgb, x, y, 0.8F) : thing.a().rgb, 0.93F) : under;
            }
            // Raised: light along its top left, and a shadow below it to the right.
            float edge = 0.45F;
            if (!on) {
                return on(thing, x - edge * 1.5F, y - edge * 1.5F, stamp) ? shade(under, 0.62F) : under;
            }
            int color = metal(thing.a().rgb, x * 1.5F, y * 1.5F, isMetal(thing.a()) ? 1.0F : 0.3F);
            return !on(thing, x - edge, y - edge, stamp) ? shade(color, 1.3F) : !on(thing, x + edge, y + edge, stamp) ? shade(color, 0.72F) : color;
        }

        private int badge(KeyThing thing, float x, float y, int under) {
            if (badge == null) {
                // Where one's to go: a plate with nothing on it yet.
                float ring = (float) Math.hypot(x - thing.midX(), y - thing.midY()) / (thing.w() / 2.0F);
                return ring > 1.0F ? under : ring > 0.88F ? shade(0xC9CDD3, 1.0F) : metal(0x8C929B, x * 2.0F, y * 2.0F, 0.6F);
            }
            int[] in = badge.bounds();
            float scale = Math.max(in[2] - in[0], in[3] - in[1]) / (float) thing.w();
            float px = (x - thing.midX()) * scale + (in[0] + in[2]) / 2.0F;
            float py = (y - thing.midY()) * scale + (in[1] + in[3]) / 2.0F;
            char ink = badge.at((int) Math.floor(px), (int) Math.floor(py));
            if (ink == Badge.CLEAR) {
                return badge.at((int) Math.floor(px - 0.6F * scale), (int) Math.floor(py - 0.6F * scale)) == Badge.CLEAR ? under : shade(under, 0.62F);
            }
            int color = Ink.isMetal(ink) ? metal(Ink.rgb(ink), x * 1.6F, y * 1.6F, 1.0F) : shade(Ink.rgb(ink), 1.0F);
            float step = 0.3F * scale;
            return badge.at((int) Math.floor(px - step), (int) Math.floor(py - step)) != ink ? shade(color, 1.2F) : badge.at((int) Math.floor(px + step), (int) Math.floor(py + step)) != ink ? shade(color, 0.76F) : color;
        }

        /** Facets round a flat top, each catching the light its own way. */
        private int stone(KeyThing thing, float x, float y, float inside) {
            if (inside < 0.55F) {
                return metal(design.ring.rgb, x * 3.0F, y * 3.0F, 1.0F);
            }
            float dx = x - thing.midX();
            float dy = y - thing.midY();
            float far = (float) Math.hypot(dx, dy) / (thing.w() / 2.0F);
            int facet = (int) Math.floor((Math.atan2(dy, dx) / Math.PI + 1.0) * 4.0);
            float light = far < 0.42F ? dx + dy < 0.0F ? 1.35F : 1.1F : 0.72F + 0.6F * hash(facet, thing.x(), 3) + (dx + dy < 0.0F ? 0.18F : -0.08F);
            int color = shade(thing.gem().rgb, light);
            return dx < -0.1F * thing.w() && dy < -0.1F * thing.w() && far < 0.5F ? mix(color, 0xFFFFFF, 0.6F) | 0xFF000000 : color;
        }
    }
}
