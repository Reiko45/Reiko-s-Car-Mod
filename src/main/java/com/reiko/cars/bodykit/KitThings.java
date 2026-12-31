package com.reiko.cars.bodykit;

import com.reiko.cars.bodykit.KitForge.Spot;
import com.reiko.cars.glass.Outline;
import com.reiko.cars.glass.ShapeMaker;
import com.reiko.cars.glass.ShapeMaker.Patch;
import com.reiko.cars.glass.Shears;
import java.util.ArrayList;
import java.util.List;

/** Makes whatever's put on a grille, a bumper or a spoiler, and bolts it to the face of that. */
final class KitThings {
    private static final float[][] SHIELD = {{0.0F, 0.06F}, {0.5F, 0.0F}, {1.0F, 0.06F}, {1.0F, 0.52F}, {0.82F, 0.8F}, {0.5F, 1.0F}, {0.18F, 0.8F}, {0.0F, 0.52F}};
    private static final float[][] WINGS = {{0.0F, 0.3F}, {0.3F, 0.34F}, {0.42F, 0.26F}, {0.58F, 0.26F}, {0.7F, 0.34F}, {1.0F, 0.3F}, {0.88F, 0.52F}, {0.68F, 0.62F}, {0.58F, 0.74F}, {0.42F, 0.74F},
            {0.32F, 0.62F}, {0.12F, 0.52F}};
    private static final float[][] BAR = {{0.0F, 0.38F}, {1.0F, 0.38F}, {1.0F, 0.62F}, {0.0F, 0.62F}};
    private static final float[][] SKULL = {{0.24F, 0.08F}, {0.5F, 0.0F}, {0.76F, 0.08F}, {0.92F, 0.32F}, {0.86F, 0.6F}, {0.72F, 0.7F}, {0.7F, 0.96F}, {0.3F, 0.96F}, {0.28F, 0.7F}, {0.14F, 0.6F}, {0.08F, 0.32F}};

    private final KitDesign design;
    private final KitForge forge;
    private final KitSheet face;
    /** How far out from the face what they're bolted to is. */
    private final float base;

    KitThings(KitDesign design, KitForge forge, KitSheet face, float base) {
        this.design = design;
        this.forge = forge;
        this.face = face;
        this.base = base;
    }

    void put(KitThing thing) {
        for (int q = 1; q >= (thing.both() ? -1 : 1); q -= 2) {
            float x = q * thing.x();
            float y = thing.y();
            Spot spot = face.spot(x, y, base);
            switch (thing.kind()) {
                case LAMP -> lamp(thing, spot, x);
                case BLOCK -> block(thing, spot, x, q);
                case STRIP -> strip(thing, x, y);
                case EMBLEM -> emblem(thing, spot);
                case RIVETS -> rivets(thing, x, y);
                case HOOK -> hook(thing, spot);
                case GUARD -> guard(thing, spot);
                case BULLET -> bullet(thing, spot);
                case CANARD -> canard(thing, x, y, q);
                case STEP -> step(thing, spot);
                default -> {
                }
            }
        }
    }

    // ---- lights ----

    /** What holds one, where there's no sheet behind it. */
    private void bracket(float x) {
        if (design.isTubes()) {
            forge.tube(Skin.BLACK, KitForge.DETAIL, 5, 0.12F, List.of(face.at(x, design.topAt(x), 0.0F), face.at(x, design.bottomAt(x), 0.0F)));
        }
    }

    private void lamp(KitThing thing, Spot spot, float x) {
        bracket(x);
        float r = thing.w() / 2.0F * face.fine();
        int sides = r > 0.9F ? 12 : 10;
        boolean can = thing.style() == 1;
        float out = can ? 0.55F + r * 0.35F : 0.2F;
        Skin skin = thing.skin();
        if (can) {
            forge.turned(spot, skin, 0, sides, new float[][] {{r * 0.55F, -0.15F}, {r * 0.86F, out * 0.45F}, {r, out * 0.8F}, {r, out}, {r * 0.86F, out + 0.06F}, {r * 0.82F, out - 0.06F}});
        } else {
            forge.turned(spot, skin, 0, sides, new float[][] {{r, -0.15F}, {r, out * 0.7F}, {r * 0.9F, out}, {r * 0.82F, out - 0.08F}});
        }
        int color = KitThing.lens(thing.shape(), forge.accent);
        int size = Math.clamp(Math.round(r * 2.0F * KitForge.FINE), 6, 20);
        boolean halo = thing.style() == 3;
        Patch lens = forge.maker.patch("lamp " + color + " " + size + " " + halo, size, size, (px, py) -> {
            float dx = (px + 0.5F) / size * 2.0F - 1.0F;
            float dy = (py + 0.5F) / size * 2.0F - 1.0F;
            float d = (float) Math.hypot(dx, dy);
            if (halo) {
                return d > 0.62F && d < 0.95F ? ShapeMaker.shade(ShapeMaker.mix(color, 0xFFFFFF, 0.35F), 1.05F) : ShapeMaker.shade(ShapeMaker.mix(color, 0x20242A, 0.62F), d < 0.3F ? 1.7F : 0.95F);
            }
            float light = d < 0.32F ? 1.12F : 0.82F + 0.16F * (px % 3 == 0 ? 0.0F : 1.0F);
            return ShapeMaker.shade(d < 0.32F ? ShapeMaker.mix(color, 0xFFFFFF, 0.55F) : color, dy < -0.35F && dx < 0.1F && d < 0.85F ? light * 1.12F : light);
        });
        forge.disc(spot, KitForge.LIGHTS, 0, lens, sides, r * 0.84F, out - 0.07F);
        if (thing.style() == 2) { // a stone guard
            for (int i = -1; i <= 1; i++) {
                float half = r * (float) Math.sqrt(1.0F - 0.25F * i * i) * 0.95F;
                forge.box(spot.moved(0.0F, i * r * 0.5F, 0.0F), skin, KitForge.DETAIL, -half, half, -0.05F, 0.05F, out - 0.04F, out + 0.03F);
            }
        }
    }

    private void block(KitThing thing, Spot spot, float x, int q) {
        bracket(x);
        float w = thing.w() * face.across;
        float h = thing.h() * face.down;
        float lean = -q * thing.slant() / 8.0F * h;
        float edge = Math.min(0.18F, h * 0.2F);
        float[][] outer = leaning(w, h, lean);
        float[][] inner = leaning(w - edge * 2.0F, h - edge * 2.0F, lean * (h - edge * 2.0F) / h);
        forge.plate(spot, thing.skin(), 0, outer, -0.2F, 0.2F, false);
        int color = KitThing.lens(thing.shape(), forge.accent);
        int tw = Math.clamp(Math.round((w - edge * 2.0F) * KitForge.FINE), 4, 40);
        int th = Math.clamp(Math.round((h - edge * 2.0F) * KitForge.FINE), 2, 16);
        int cell = Math.max(3, Math.min(tw, th));
        int style = thing.style();
        Patch lens = forge.maker.patch("block " + color + " " + tw + " " + th + " " + style, tw, th, (px, py) -> {
            float light = 0.9F + 0.14F * (px & 1);
            int to = color;
            if (style == 1) { // one little lamp by another
                int in = px % cell;
                boolean gap = in == 0 && px > 0;
                float d = (float) Math.hypot(in - cell / 2.0F, py - th / 2.0F) / cell * 2.0F;
                to = gap ? 0x1A1C20 : ShapeMaker.mix(color, 0xFFFFFF, d < 0.5F ? 0.55F : 0.0F);
                light = gap ? 1.0F : 1.05F - 0.25F * d;
            } else if (style == 2) { // with louvers across
                to = py % 3 == 2 ? 0x1A1C20 : color;
                light = py % 3 == 0 ? 1.1F : 0.94F;
            } else if (py < th * 0.3F) {
                light *= 1.12F;
            }
            return ShapeMaker.shade(to, light);
        });
        float[] box = Shears.box(List.of(inner));
        forge.face(KitForge.LIGHTS, 0, lens, java.util.Arrays.stream(inner).map(at -> KitForge.corner(spot.at(at[0], at[1], 0.23F), (at[0] - box[0]) / (box[2] - box[0]) * tw, (box[3] - at[1]) / (box[3] - box[1]) * th))
                .toList(), spot.way(0, 0, 1));
    }

    private static float[][] leaning(float w, float h, float lean) {
        return new float[][] {{-w / 2.0F + lean / 2.0F, h / 2.0F}, {w / 2.0F + lean / 2.0F, h / 2.0F}, {w / 2.0F - lean / 2.0F, -h / 2.0F}, {-w / 2.0F - lean / 2.0F, -h / 2.0F}};
    }

    /** A line of light, that goes round whatever it's on. */
    private void strip(KitThing thing, float x, float y) {
        float half = thing.w() / 2.0F;
        float high = thing.h() / 2.0F;
        float x0 = Math.max(x - half, 1.0F - KitDesign.HALF);
        float x1 = Math.min(x + half, KitDesign.HALF - 1.0F);
        float ex = 0.09F / face.across;
        float ey = 0.09F / face.down;
        int color = KitThing.lens(thing.shape(), forge.accent);
        Patch lens = forge.maker.patch("strip " + color, 32, 2, (px, py) -> ShapeMaker.shade(ShapeMaker.mix(color, 0xFFFFFF, 0.18F), px % 4 == 3 ? 0.88F : 1.04F));
        float[][] outer = face.pointed(new float[][] {{x0 - ex, y - high - ey}, {x1 + ex, y - high - ey}, {x1 + ex, y + high + ey}, {x0 - ex, y + high + ey}});
        Shears cut = new Shears(outer);
        Patch back = forge.sheet(thing.skin(), 12.0F, thing.h() * face.down);
        face.sheet(cut, base + 0.12F, thing.skin().isPainted() ? ShapeMaker.BODY : ShapeMaker.TRIM, back, x0 - ex, y - high - ey, x1 - x0 + ex * 2, thing.h() + ey * 2);
        face.ring(thing.skin(), KitForge.DETAIL, outer, face, (px, py) -> base + 0.12F, outer, face, (px, py) -> base - 0.05F, -1.0F, 0.0F);
        face.sheet(new Shears(new float[][] {{x0, y - high}, {x1, y - high}, {x1, y + high}, {x0, y + high}}), base + 0.16F, KitForge.LIGHTS, lens, x0, y - high, x1 - x0, thing.h());
    }

    // ---- to look at ----

    private void emblem(KitThing thing, Spot spot) {
        float size = thing.w() * face.fine();
        KitThing.Emblem which = KitThing.Emblem.values()[thing.shape()];
        float[][] line = switch (which) {
            case DISC -> Outline.Preset.CIRCLE.outline.line();
            case SHIELD -> SHIELD;
            case WINGS -> WINGS;
            case STAR -> Outline.Preset.STAR.outline.line();
            case BAR -> BAR;
            case HEART -> Outline.Preset.HEART.outline.line();
            case BOLT -> Outline.Preset.BOLT.outline.line();
            case SKULL -> SKULL;
        };
        float[][] outer = about(line, size, 1.0F);
        forge.plate(spot, thing.skin(), 0, outer, -0.15F, 0.16F, false);
        if (which == KitThing.Emblem.SKULL) {
            for (int q = -1; q <= 1; q += 2) {
                forge.box(spot.moved(q * size * 0.17F, size * 0.08F, 0.0F), Skin.GLOSS, KitForge.DETAIL, -size * 0.1F, size * 0.1F, -size * 0.1F, size * 0.1F, 0.1F, 0.18F);
                forge.box(spot.moved(q * size * 0.1F, -size * 0.36F, 0.0F), Skin.GLOSS, KitForge.DETAIL, -size * 0.02F, size * 0.02F, -size * 0.09F, size * 0.09F, 0.1F, 0.18F);
            }
            forge.box(spot.moved(0.0F, -size * 0.1F, 0.0F), Skin.GLOSS, KitForge.DETAIL, -size * 0.035F, size * 0.035F, -size * 0.05F, size * 0.05F, 0.1F, 0.18F);
            return;
        }
        // The middle of it's in the kit's own color.
        float[][] inner = which == KitThing.Emblem.WINGS ? about(Outline.Preset.CIRCLE.outline.line(), size * 0.3F, 1.0F) : about(line, size, which == KitThing.Emblem.BAR ? 0.8F : 0.66F);
        forge.plate(spot, thing.skin() == Skin.ENAMEL ? Skin.CHROME : Skin.ENAMEL, KitForge.DETAIL, inner, 0.1F, 0.2F, false);
    }

    /** {@code line} (0 to 1, y down) about a middle, y up, {@code size} across and drawn in to {@code part} of that. */
    private static float[][] about(float[][] line, float size, float part) {
        float mx = 0.0F;
        float my = 0.0F;
        for (float[] at : line) {
            mx += at[0] / line.length;
            my += at[1] / line.length;
        }
        float[][] out = new float[line.length][];
        for (int i = 0; i < out.length; i++) {
            out[i] = new float[] {(mx - 0.5F + (line[i][0] - mx) * part) * size, -(my - 0.5F + (line[i][1] - my) * part) * size};
        }
        return out;
    }

    private void rivets(KitThing thing, float x, float y) {
        float apart = new float[] {4.0F, 6.0F, 9.0F, 14.0F}[thing.style()];
        int count = Math.max(2, Math.round(thing.w() / apart) + 1);
        float r = thing.h() * 0.5F * face.fine();
        for (int i = 0; i < count; i++) {
            float at = x - thing.w() / 2.0F + (float) thing.w() * i / (count - 1);
            if (Math.abs(at) < KitDesign.HALF - 0.5F && (design.what == KitDesign.What.GRILLE || design.holds(at, y))) {
                forge.turned(face.spot(at, y, base), thing.skin(), KitForge.DETAIL, 6, new float[][] {{r, -0.02F}, {r * 0.72F, r * 0.45F}, {0.0F, r * 0.62F}});
            }
        }
    }

    // ---- that take a knock ----

    private void hook(KitThing thing, Spot spot) {
        float r = thing.w() / 2.0F * face.fine();
        Skin skin = thing.skin();
        forge.box(spot, Skin.BLACK, KitForge.DETAIL, -r * 0.55F, r * 0.55F, -r * 0.8F, r * 0.8F, -0.1F, 0.08F);
        switch (thing.style()) {
            case 0 -> { // a ring that's screwed in
                List<float[]> path = new ArrayList<>();
                for (int i = 0; i <= 8; i++) {
                    double way = Math.PI * 2.0 * i / 8.0 + Math.PI;
                    path.add(spot.at(0.0F, (float) Math.sin(way) * r * 0.75F, 0.15F + r * 0.8F + (float) Math.cos(way) * r * 0.75F));
                }
                forge.tube(skin, 0, 5, r * 0.22F, path);
            }
            case 1 -> { // a hook
                forge.tube(skin, 0, 6, r * 0.27F, List.of(spot.at(0, r * 0.45F, -0.1F), spot.at(0, r * 0.45F, r * 0.7F), spot.at(0, r * 0.1F, r * 1.25F), spot.at(0, -r * 0.45F, r * 1.2F), spot.at(0, -r * 0.7F, r * 0.75F)));
            }
            default -> { // a strap
                float t = 0.07F;
                float[][] loop = {{0.0F, r * 0.4F}, {r * 1.3F, r * 0.3F}, {r * 1.75F, -r * 0.2F}, {r * 1.4F, -r * 0.75F}, {0.0F, -r * 0.4F}, {0.0F, -r * 0.2F}, {r * 1.2F, -r * 0.5F}, {r * 1.45F, -r * 0.15F}, {r * 1.1F, r * 0.1F},
                        {0.0F, r * 0.2F}};
                forge.plate(new Spot(spot.o(), spot.c(), spot.b(), spot.a()), skin, 0, loop, -r * 0.4F - t, r * 0.4F + t, true);
            }
        }
    }

    private void guard(KitThing thing, Spot spot) {
        float half = thing.w() / 2.0F * face.across;
        float high = thing.h() / 2.0F * face.down;
        Skin skin = thing.skin();
        if (thing.style() == 2) { // a bent tube
            forge.tube(skin, 0, 7, half * 0.8F, List.of(spot.at(0, high, -0.3F), spot.at(0, high * 0.96F, 0.3F), spot.at(0, high * 0.7F, 0.7F), spot.at(0, -high * 0.7F, 0.7F), spot.at(0, -high * 0.96F, 0.3F), spot.at(0, -high, -0.3F)));
            return;
        }
        float out = 0.62F;
        float[][] side = {{-0.4F, high}, {out * 0.45F, high}, {out * 0.85F, high * 0.8F}, {out, high * 0.45F}, {out, -high * 0.55F}, {out * 0.8F, -high * 0.85F}, {out * 0.4F, -high}, {-0.4F, -high}};
        Spot turned = new Spot(spot.o(), spot.c(), spot.b(), spot.a());
        forge.plate(turned, skin, 0, side, -half, half, true);
        if (thing.style() == 1) { // with a strip of rubber down the front of it
            forge.box(spot, Skin.RUBBER, KitForge.DETAIL, -half * 0.45F, half * 0.45F, -high * 0.62F, high * 0.6F, out - 0.1F, out + 0.1F);
        }
    }

    private void bullet(KitThing thing, Spot spot) {
        float r = thing.w() / 2.0F * face.fine();
        Skin skin = thing.skin();
        switch (thing.shape()) {
            case 1 -> forge.turned(spot, skin, 0, 12, new float[][] {{r * 1.05F, -0.2F}, {r * 1.05F, 0.12F}, {r * 0.95F, r * 0.45F}, {r * 0.7F, r * 0.8F}, {r * 0.38F, r}, {0.0F, r * 1.06F}});
            case 2 -> {
                forge.turned(spot, skin, 0, 12, new float[][] {{r * 1.05F, -0.2F}, {r * 1.05F, 0.12F}, {r * 0.92F, r * 0.55F}, {r * 0.66F, r * 1.05F}, {r * 0.5F, r * 1.22F}});
                forge.turned(spot, Skin.RUBBER, 0, 10, new float[][] {{r * 0.55F, r * 1.1F}, {r * 0.53F, r * 1.4F}, {r * 0.33F, r * 1.68F}, {0.0F, r * 1.76F}});
            }
            default -> forge.turned(spot, skin, 0, 12, new float[][] {{r * 1.05F, -0.2F}, {r * 1.05F, 0.12F}, {r * 0.92F, r * 0.55F}, {r * 0.66F, r * 1.1F}, {r * 0.32F, r * 1.6F}, {0.0F, r * 1.85F}});
        }
    }

    /** A blade that sticks out level, or tipped up toward the back of the car. */
    private void canard(KitThing thing, float x, float y, int q) {
        Skin skin = thing.skin();
        float half = thing.w() / 2.0F;
        float reach = 0.35F + thing.h() * face.down * 0.75F;
        float slope = thing.slant() / 8.0F * face.across / face.down;
        List<Float> xs = new ArrayList<>();
        float x0 = Math.max(x - half, 0.5F - KitDesign.HALF);
        float x1 = Math.min(x + half, KitDesign.HALF - 0.5F);
        xs.add(x0);
        for (float bend : face.bends()) {
            if (bend > x0 + 0.5F && bend < x1 - 0.5F) {
                xs.add(bend);
            }
        }
        xs.add(x1);
        Patch patch = forge.sheet(skin, (x1 - x0) * face.across * 1.4F, reach);
        float t = 0.09F / face.down;
        float[][][] at = new float[xs.size()][4][];
        for (int i = 0; i < at.length; i++) {
            float px = xs.get(i);
            float along = (px - x0) / Math.max(1.0F, x1 - x0);
            float back = q > 0 ? along : 1.0F - along; // (0 nearest the front of the car)
            float py = y - (back - 0.5F) * thing.w() * slope;
            float out = reach * Math.min(1.0F, 0.3F + 1.5F * back) * (back > 0.92F ? 0.94F : 1.0F);
            at[i] = new float[][] {face.at(px, py - t, base - 0.15F), face.at(px, py - t, base + out), face.at(px, py + t, base - 0.15F), face.at(px, py + t, base + out)};
        }
        for (int i = 0; i + 1 < at.length; i++) {
            float u0 = (xs.get(i) - x0) / (x1 - x0) * patch.width;
            float u1 = (xs.get(i + 1) - x0) / (x1 - x0) * patch.width;
            for (int side = 0; side < 2; side++) {
                forge.face(skin, 0, patch, List.of(KitForge.corner(at[i][side * 2], u0, patch.height), KitForge.corner(at[i + 1][side * 2], u1, patch.height), KitForge.corner(at[i + 1][side * 2 + 1], u1, 0),
                        KitForge.corner(at[i][side * 2 + 1], u0, 0)), 0, side == 0 ? 1 : -1, 0);
            }
            forge.quad(skin, KitForge.DETAIL, at[i][1], at[i + 1][1], at[i + 1][3], at[i][3], face.way((xs.get(i) + xs.get(i + 1)) / 2.0F, y));
        }
        // The back edge of it, turned up.
        int end = q > 0 ? at.length - 1 : 0;
        int next = q > 0 ? end - 1 : end + 1;
        forge.quad(skin, KitForge.DETAIL, at[end][0], at[end][1], at[end][3], at[end][2], KitForge.minus(at[end][1], at[next][1]));
        int first = q > 0 ? 0 : at.length - 1;
        int second = q > 0 ? 1 : at.length - 2;
        forge.quad(skin, KitForge.DETAIL, at[first][0], at[first][1], at[first][3], at[first][2], KitForge.minus(at[first][1], at[second][1]));
    }

    /** Something to stand on, with a tread. */
    private void step(KitThing thing, Spot spot) {
        float half = thing.w() / 2.0F * face.across;
        float high = thing.h() / 2.0F * face.down;
        float out = 1.25F;
        Skin skin = thing.skin();
        forge.box(spot, skin, 0, -half, half, -high, high, -0.4F, out);
        int w = Math.min(96, Math.round(half * 2.0F * KitForge.FINE));
        Patch tread = forge.maker.patch("tread " + skin + " " + w, w, 5, (x, y) -> {
            int color = skin.at(x, y, w, 5, forge.accent);
            boolean bar = ((x >> 1) + y) % 4 == 0;
            return ShapeMaker.shade(color, bar ? 1.28F : 0.88F);
        });
        forge.face(skin, 0, tread, List.of(KitForge.corner(spot.at(-half + 0.1F, high + 0.03F, 0.0F), 0, 0), KitForge.corner(spot.at(half - 0.1F, high + 0.03F, 0.0F), w, 0),
                KitForge.corner(spot.at(half - 0.1F, high + 0.03F, out - 0.1F), w, 5), KitForge.corner(spot.at(-half + 0.1F, high + 0.03F, out - 0.1F), 0, 5)), 0, 1, 0);
    }
}
