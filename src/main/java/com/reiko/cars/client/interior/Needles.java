package com.reiko.cars.client.interior;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.Layout;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

/**
 * What moves on a custom car's gauges: needles, bars that fill, warning lamps and lit figures, drawn over their painted faces. Where each
 * one is comes with its part's shape ({@code .dials.json}); how it's drawn is the same as {@code strokes} in {@code tools/models/custom_gauges.py}.
 */
public final class Needles {
    private static final ResourceLocation WHITE = ReikoCars.id("textures/entity/white.png");
    /** Where a needle points at nothing, in degrees round from the right; and how far it goes round, the way a clock does. */
    private static final double START = 225.0;
    private static final double SWEEP = 270.0;
    /** Which strokes each figure's made of. */
    private static final String[] FIGURES = {"abcdef", "bc", "abged", "abgcd", "fgbc", "afgcd", "afgedc", "abc", "abcdefg", "abcdfg"};

    /** What there is to read: a share from 0 to 1 of what a gauge goes up to, or for figures, the number itself. */
    public interface Reading {
        /** Some way up, for a picture of it. */
        Reading STILL = what -> switch (what) {
            case "speed" -> 0.42;
            case "rpm" -> 0.38;
            case "temp" -> 0.45;
            case "fuel" -> 0.7;
            case "oil", "volts" -> 0.55;
            case "nitrous" -> 0.85;
            case "boost" -> 0.3;
            case "time" -> 10.15 / 12.0;
            case "compass" -> 0.09;
            case "speed0" -> 5.0;
            case "speed1" -> 6.0;
            default -> 0.0;
        };

        double of(String what);

        /** What figures say, for a gauge that writes its speed out. */
        default int figures() {
            return 65;
        }

        /** Whether it's switched on: only then do figures and bars light up. */
        default boolean isOn() {
            return true;
        }
    }

    private enum Kind { NEEDLE, BAR, LAMP, DIGITS }

    /** One of them, on the car: its middle and the ways across and up it, in the layout's pixels. */
    private record Dial(String what, Kind kind, float r, float high, Vector3f at, Vector3f x, Vector3f y, int color) {
    }

    private final List<Dial> dials = new ArrayList<>();

    /** Adds what's on {@code piece}, if there's anything. */
    public void add(Layout layout, Layout.Piece piece) {
        if (piece.mesh.isMade()) { // (one of somebody's own has its own way of moving them: client/dashboard/InCar)
            return;
        }
        String picture = piece.mesh.picture();
        ResourceLocation id = ReikoCars.id(picture.substring(0, picture.length() - 4) + ".dials.json");
        var resource = Minecraft.getInstance().getResourceManager().getResource(id);
        if (resource.isEmpty()) {
            return;
        }
        try (Reader in = resource.get().openAsReader()) {
            for (JsonElement each : JsonParser.parseReader(in).getAsJsonArray()) {
                JsonObject dial = each.getAsJsonObject();
                String kind = dial.get("kind").getAsString();
                Vector3f at = vector(dial.getAsJsonArray("at"));
                Vector3f zero = point(layout, piece, at);
                dials.add(new Dial(dial.get("what").getAsString(), kind.startsWith("bar") ? Kind.BAR : Kind.valueOf(kind.toUpperCase(java.util.Locale.ROOT)),
                        dial.get("r").getAsFloat(), kind.startsWith("bar") ? Float.parseFloat(kind.substring(3)) : 0.0F, zero,
                        point(layout, piece, vector(dial.getAsJsonArray("x")).add(at)).sub(zero), point(layout, piece, vector(dial.getAsJsonArray("y")).add(at)).sub(zero),
                        dial.get("color").getAsInt()));
            }
        } catch (IOException | RuntimeException e) {
            ReikoCars.LOGGER.warn("Couldn't read the gauges of {}", id, e);
        }
    }

    private static Vector3f vector(JsonArray json) {
        return new Vector3f(json.get(0).getAsFloat(), json.get(1).getAsFloat(), json.get(2).getAsFloat());
    }

    private static Vector3f point(Layout layout, Layout.Piece piece, Vector3f at) {
        float[] out = layout.point(piece, at.x, at.y, at.z);
        return new Vector3f(out[0], out[1], out[2]);
    }

    public boolean isEmpty() {
        return dials.isEmpty();
    }

    /** Draws them as {@code reading} has them, in a car's model's space (upside down, the ground at 1.5 blocks). */
    public void draw(PoseStack.Pose pose, MultiBufferSource buffers, Reading reading, int light, int overlay) {
        boolean on = reading.isOn();
        // One sort at a time: what's lit goes on top of whatever it's on.
        Pen dull = new Pen(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE)), on ? LightTexture.FULL_BRIGHT : light, overlay);
        for (Dial dial : dials) {
            if (dial.kind == Kind.NEEDLE) {
                needle(dull, dial, reading);
            } else if (dial.kind == Kind.DIGITS && on) {
                // Solid first, or a glass tube's own glass, which is drawn after all this, would go over them.
                figures(dull, dial, text(dial, reading));
            }
        }
        if (!on) {
            return;
        }
        Pen bright = new Pen(pose, buffers.getBuffer(RenderType.entityTranslucentEmissive(WHITE)), LightTexture.FULL_BRIGHT, overlay);
        for (Dial dial : dials) {
            switch (dial.kind) {
                case BAR -> {
                    float share = (float) Math.clamp(reading.of(dial.what), 0.0, 1.0);
                    bright.quad(dial, dial.color, -dial.r / 2.0F, -dial.high / 2.0F, -dial.r / 2.0F + dial.r * share, dial.high / 2.0F);
                }
                case LAMP -> {
                    if (reading.of(dial.what) > 0.5) {
                        bright.quad(dial, dial.color, -dial.r, -dial.r, dial.r, dial.r);
                    }
                }
                case DIGITS -> figures(bright, dial, text(dial, reading));
                default -> {
                }
            }
        }
    }

    private static String text(Dial dial, Reading reading) {
        return dial.what.equals("speed") ? Integer.toString(reading.figures()) : figure(dial.what, reading.figures());
    }

    /** One figure of {@code number}: "speed0" is its units, "speed1" its tens; nothing for a nought at the front. */
    private static String figure(String what, int number) {
        int place = what.charAt(what.length() - 1) - '0';
        int left = number / (place == 0 ? 1 : place == 1 ? 10 : 100);
        return left == 0 && place > 0 ? "" : Integer.toString(left % 10);
    }

    private static void needle(Pen pen, Dial dial, Reading reading) {
        double value = reading.of(dial.what);
        if (dial.what.equals("time") || dial.what.equals("compass")) {
            // Round and round, from the top.
            if (dial.what.equals("time")) {
                hand(pen, dial, dial.color, 90.0 - 360.0 * value, 0.62F, 1.25F);
                hand(pen, dial, dial.color, 90.0 - 360.0 * (value * 12.0 % 1.0), 1.0F, 0.75F);
            } else {
                hand(pen, dial, dial.color, 90.0 + 360.0 * value, 0.95F, 1.4F);
            }
            return;
        }
        hand(pen, dial, dial.color, START - SWEEP * Math.clamp(value, -0.03, 1.04), 1.0F, 1.0F);
    }

    private static void hand(Pen pen, Dial dial, int color, double degrees, float reach, float thick) {
        float c = (float) Math.cos(Math.toRadians(degrees));
        float s = (float) Math.sin(Math.toRadians(degrees));
        float w = (0.05F + dial.r * 0.07F) * thick;
        float back = -0.2F * dial.r;
        float out = dial.r * reach;
        pen.quad(dial, color, i -> switch (i) {
            case 0 -> turned(back, -w, c, s);
            case 1 -> turned(out, -w * 0.5F, c, s);
            case 2 -> turned(out, w * 0.5F, c, s);
            default -> turned(back, w, c, s);
        });
    }

    private static float[] turned(float u, float v, float c, float s) {
        return new float[] {c * u - s * v, s * u + c * v};
    }

    private static void figures(Pen pen, Dial dial, String text) {
        float r = dial.r;
        float w = 0.27F * r;
        float t = 0.075F * r;
        for (int i = 0; i < text.length(); i++) {
            float x = (i - (text.length() - 1) / 2.0F) * 0.76F * r;
            for (char stroke : FIGURES[text.charAt(i) - '0'].toCharArray()) {
                switch (stroke) {
                    case 'a' -> pen.quad(dial, dial.color, x - w, r / 2 - 2 * t, x + w, r / 2);
                    case 'g' -> pen.quad(dial, dial.color, x - w, -t, x + w, t);
                    case 'd' -> pen.quad(dial, dial.color, x - w, -r / 2, x + w, -r / 2 + 2 * t);
                    case 'f' -> pen.quad(dial, dial.color, x - w, 0, x - w + 2 * t, r / 2);
                    case 'b' -> pen.quad(dial, dial.color, x + w - 2 * t, 0, x + w, r / 2);
                    case 'e' -> pen.quad(dial, dial.color, x - w, -r / 2, x - w + 2 * t, 0);
                    default -> pen.quad(dial, dial.color, x + w - 2 * t, -r / 2, x + w, 0);
                }
            }
        }
    }

    /** Draws flat four-cornered bits, each corner given as how far it is across a gauge and up it. */
    private record Pen(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay) {
        void quad(Dial dial, int color, float u0, float v0, float u1, float v1) {
            quad(dial, color, i -> new float[] {i == 0 || i == 3 ? u0 : u1, i < 2 ? v0 : v1});
        }

        void quad(Dial dial, int color, IntFunction<float[]> corners) {
            Vector3f out = new Vector3f(dial.x).cross(dial.y).normalize();
            Vector3f point = new Vector3f();
            for (int i = 0; i < 4; i++) {
                float[] at = corners.apply(i);
                point.set(dial.at).add(dial.x.x * at[0] + dial.y.x * at[1], dial.x.y * at[0] + dial.y.y * at[1], dial.x.z * at[0] + dial.y.z * at[1]);
                consumer.addVertex(pose, -point.x / 16.0F, 1.5F - point.y / 16.0F, point.z / 16.0F).setColor(0xFF000000 | color).setUv(0.5F, 0.5F).setOverlay(overlay)
                        .setLight(light).setNormal(pose, -out.x, -out.y, out.z);
            }
        }
    }
}
