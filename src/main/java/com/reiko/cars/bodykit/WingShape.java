package com.reiko.cars.bodykit;

import com.reiko.cars.bodykit.KitForge.Spot;
import com.reiko.cars.glass.ShapeMaker.Patch;
import java.util.ArrayList;
import java.util.List;

/**
 * Puts a spoiler together. Zero's the back edge of the trunk, or of the roof if there isn't one, on top of it. Either it comes up out of the sheet metal there, or it's
 * a wing: one, two or three blades on legs of some sort, with a plate at either end if it's wanted.
 */
final class WingShape {
    /** Where across the board it's bent. */
    private static final int APART = 8;
    private static final float[] ALONG = {0.0F, 0.28F, 0.62F, 1.0F};

    private final KitDesign design;
    private final KitForge forge;
    private final Dial.Mount mount;
    private final float half;
    private final float[] xs;
    private final float gauge;
    /** What anything that's put on it goes on: the back of one that's part of the trunk, or the back edge of a wing. */
    private final KitSheet back;

    WingShape(KitDesign design, KitShapes.Room room, KitForge forge) {
        this.design = design;
        this.forge = forge;
        this.mount = design.mount();
        this.half = room.flat() ? room.wide() : room.wide() * KitShapes.width(design);
        this.gauge = 0.07F + 0.035F * design.get(Dial.GAUGE);
        this.xs = new float[KitDesign.HALF * 2 / APART + 1];
        for (int i = 0; i < xs.length; i++) {
            xs[i] = i * APART - KitDesign.HALF;
        }
        this.back = new KitSheet(forge, half / KitDesign.HALF, KitShapes.HIGH, 1) {
            @Override
            float[] at(float x, float y, float out) {
                if (mount == Dial.Mount.DECK) {
                    float top = height(x);
                    float up = Math.clamp((KitDesign.DECK - y) * KitShapes.HIGH, 0.0F, top);
                    float in = top < 0.01F ? 0.0F : up / top;
                    return new float[] {x * across, up, KitForge.mix(-0.12F, sweep(x), in) + out};
                }
                float[] at = blade(0, x, 1.0F, false);
                return new float[] {at[0], at[1] - 0.05F + (KitDesign.TALL / 2.0F - y) * 0.11F, at[2] + out};
            }

            @Override
            float[] bends() {
                return xs;
            }
        };
    }

    private float height(float x) {
        return KitShapes.height(design, x);
    }

    private float sweep(float x) {
        return KitShapes.sweep(design, x);
    }

    private float chord(float x) {
        return KitShapes.chord(design, x);
    }

    void make() {
        if (mount == Dial.Mount.DECK) {
            deck();
        } else {
            for (int plane = 0; plane <= design.get(Dial.PLANES); plane++) {
                plane(plane);
            }
            legs();
        }
        if (design.get(Dial.PLATES) > 0 || mount == Dial.Mount.SIDES) {
            plates();
        }
        if (design.get(Dial.GURNEY) > 0) {
            gurney();
        }
        KitThings things = new KitThings(design, forge, back, 0.0F);
        for (KitThing thing : design.things) {
            switch (thing.kind()) {
                case STRAKE -> strake(thing);
                case EMBLEM -> emblem(thing);
                // (There's only one height for anything on the back edge of a wing.)
                default -> things.put(mount == Dial.Mount.DECK ? thing : thing.at(thing.x(), KitDesign.TALL / 2));
            }
        }
    }

    // ---- out of the trunk ----

    /** Up out of the lid in a curve, and straight down again behind. */
    private void deck() {
        Skin skin = design.skin(Dial.WING);
        Patch over = forge.sheet(skin, half, 5.0F);
        Patch behind = forge.sheet(skin, half, 3.0F);
        for (int i = 0; i + 1 < xs.length; i++) {
            float x0 = xs[i];
            float x1 = xs[i + 1];
            float u0 = Math.abs(x0) / KitDesign.HALF * over.width;
            float u1 = Math.abs(x1) / KitDesign.HALF * over.width;
            for (int k = 0; k + 1 < ALONG.length; k++) {
                float[] a = lid(x0, ALONG[k]);
                float[] b = lid(x1, ALONG[k]);
                float[] c = lid(x1, ALONG[k + 1]);
                float[] d = lid(x0, ALONG[k + 1]);
                float v0 = ALONG[k] * over.height;
                float v1 = ALONG[k + 1] * over.height;
                forge.face(skin, 0, over, List.of(KitForge.corner(a, u0, v0), KitForge.corner(b, u1, v0), KitForge.corner(c, u1, v1), KitForge.corner(d, u0, v1)), 0, 1, -0.4F);
            }
            // The lip along the top of it, and down.
            float[] a = lid(x0, 1.0F);
            float[] b = lid(x1, 1.0F);
            float t = 0.12F + gauge;
            float[] c = new float[] {b[0], Math.max(-0.4F, b[1] - t), b[2] + 0.02F};
            float[] d = new float[] {a[0], Math.max(-0.4F, a[1] - t), a[2] + 0.02F};
            forge.quad(skin, 0, a, b, c, d, 0, 0, 1);
            forge.face(skin, 0, behind, List.of(KitForge.corner(d, u0, 0), KitForge.corner(c, u1, 0), KitForge.corner(new float[] {b[0], -0.6F, -0.12F}, u1, behind.height),
                    KitForge.corner(new float[] {a[0], -0.6F, -0.12F}, u0, behind.height)), 0, 0, 1);
        }
        for (int q = -1; q <= 1; q += 2) {
            float x = q * KitDesign.HALF;
            Patch end = forge.sheet(skin, chord(x), Math.max(0.6F, height(x)));
            for (int k = 0; k + 1 < ALONG.length; k++) {
                float[] a = lid(x, ALONG[k]);
                float[] b = lid(x, ALONG[k + 1]);
                float z0 = Math.min(a[2], -0.12F);
                float z1 = k + 2 == ALONG.length ? -0.12F : Math.min(b[2], -0.12F);
                forge.face(skin, 0, end, List.of(KitForge.corner(a, ALONG[k] * end.width, 0), KitForge.corner(b, ALONG[k + 1] * end.width, 0), KitForge.corner(new float[] {b[0], -0.6F, z1}, ALONG[k + 1] * end.width, end.height),
                        KitForge.corner(new float[] {a[0], -0.6F, z0}, ALONG[k] * end.width, end.height)), q, 0, 0);
            }
        }
    }

    /** The top of one that's part of the lid, {@code s} of the way back. */
    private float[] lid(float x, float s) {
        float to = sweep(x);
        // (It starts a little under the lid, which isn't as flat on every car.)
        return new float[] {x / KitDesign.HALF * half, -0.15F + (height(x) + 0.15F) * (float) Math.pow(s, 1.7F), to - chord(x) * (1.0F - s)};
    }

    // ---- a wing ----

    /** A place on the skin of blade number {@code plane}: {@code s} of the way from its front edge to its back one, on top or underneath. */
    private float[] blade(int plane, float x, float s, boolean under) {
        float chord = chord(x);
        float angle = design.get(Dial.ANGLE) * KitDesign.DEGREES;
        float ox = sweep(x);
        float oy = height(x);
        // One after the other, each shorter and steeper, and starting over the back edge of the one before.
        for (int i = 0; i < plane; i++) {
            float gap = 0.28F + 0.16F * design.get(Dial.GAP);
            float next = chord * 0.58F;
            float steep = (float) Math.toRadians(angle + 8.0F);
            ox += next * (float) Math.cos(steep) - next * 0.22F;
            oy += gap + next * (float) Math.sin(steep);
            chord = next;
            angle += 8.0F;
        }
        float way = (float) Math.toRadians(angle);
        float thick = Math.max(0.2F, chord * (0.05F + gauge * 0.35F));
        // Its back edge is where it's drawn; the front hangs lower, the steeper it is.
        float bow = -chord * 0.035F * design.get(Dial.CAMBER) * 4.0F * s * (1.0F - s);
        float half = thick * (s < 0.01F ? 0.18F : s > 0.99F ? 0.14F : s < 0.4F ? 0.5F : 0.36F);
        float up = bow + (under ? -half : half);
        float along = -chord * (1.0F - s);
        return new float[] {x / KitDesign.HALF * this.half, oy + along * (float) Math.sin(way) + up * (float) Math.cos(way), ox + along * (float) Math.cos(way) - up * (float) Math.sin(way)};
    }

    private void plane(int plane) {
        Skin skin = design.skin(Dial.WING);
        Patch patch = forge.sheet(skin, half, 4.0F);
        float[] along = plane == 0 ? ALONG : new float[] {0.0F, 0.45F, 1.0F};
        for (int i = 0; i + 1 < xs.length; i++) {
            float x0 = xs[i];
            float x1 = xs[i + 1];
            float u0 = Math.abs(x0) / KitDesign.HALF * patch.width;
            float u1 = Math.abs(x1) / KitDesign.HALF * patch.width;
            for (int side = 0; side < 2; side++) {
                boolean under = side == 1;
                for (int k = 0; k + 1 < along.length; k++) {
                    float v0 = along[k] * patch.height;
                    float v1 = along[k + 1] * patch.height;
                    forge.face(skin, 0, patch, List.of(KitForge.corner(blade(plane, x0, along[k], under), u0, v0), KitForge.corner(blade(plane, x1, along[k], under), u1, v0),
                            KitForge.corner(blade(plane, x1, along[k + 1], under), u1, v1), KitForge.corner(blade(plane, x0, along[k + 1], under), u0, v1)), 0, under ? -1 : 1, 0);
                }
            }
            forge.quad(skin, 0, blade(plane, x0, 0.0F, false), blade(plane, x1, 0.0F, false), blade(plane, x1, 0.0F, true), blade(plane, x0, 0.0F, true), 0, 0, -1);
            forge.quad(skin, 0, blade(plane, x0, 1.0F, false), blade(plane, x1, 1.0F, false), blade(plane, x1, 1.0F, true), blade(plane, x0, 1.0F, true), 0, 0, 1);
        }
        for (int q = -1; q <= 1; q += 2) {
            float x = q * KitDesign.HALF;
            for (int k = 0; k + 1 < along.length; k++) {
                forge.quad(skin, 0, blade(plane, x, along[k], false), blade(plane, x, along[k + 1], false), blade(plane, x, along[k + 1], true), blade(plane, x, along[k], true), q, 0, 0);
            }
        }
    }

    private void legs() {
        Skin skin = design.skin(Dial.LEGS);
        float thick = 0.12F + gauge * 0.8F;
        switch (mount) {
            case POSTS -> {
                for (float x : pairs()) {
                    float[] front = blade(0, x, 0.25F, true);
                    float[] rear = blade(0, x, 0.72F, true);
                    float lean = Math.min(0.0F, -0.35F - Math.max(0.0F, rear[2]) * 0.55F);
                    float[][] line = {{front[2], front[1] + 0.12F}, {rear[2], rear[1] + 0.12F}, {Math.min(-0.15F, rear[2] + lean), -0.45F}, {Math.min(-0.15F, rear[2] + lean) - Math.max(0.9F, (rear[2] - front[2]) * 1.15F), -0.45F}};
                    side(x, skin, line, thick);
                    foot(x, skin, line[3][0], line[2][0]);
                }
            }
            case SWAN -> {
                for (float x : pairs()) {
                    // Up in front of it, and down onto the top.
                    float[] nose = blade(0, x, 0.0F, false);
                    float[] tail = blade(0, x, 0.66F, false);
                    float top = Math.max(nose[1], tail[1]) + 0.85F;
                    float ahead = nose[2] - 0.55F;
                    float foot = Math.min(-0.2F, ahead - Math.max(0.0F, ahead + 1.6F));
                    float[][] line = {{foot - 1.5F, -0.45F}, {ahead - 0.55F, top * 0.62F}, {ahead - 0.2F, top}, {tail[2] - 0.3F, top - 0.02F}, {tail[2], tail[1] - 0.05F}, {tail[2] - 0.75F, blade(0, x, 0.42F, false)[1] - 0.05F},
                            {tail[2] - 0.95F, top - 0.45F}, {ahead + 0.25F, top - 0.45F}, {ahead + 0.02F, top * 0.6F}, {foot, -0.45F}};
                    side(x, skin, line, thick);
                    foot(x, skin, foot - 1.5F, foot);
                }
            }
            case FIN -> {
                float[] front = blade(0, 0.0F, 0.12F, true);
                float[] rear = blade(0, 0.0F, 0.86F, true);
                float to = Math.min(-0.1F, rear[2] - 0.2F);
                side(0.0F, skin, new float[][] {{front[2], front[1] + 0.14F}, {rear[2], rear[1] + 0.14F}, {to, -0.45F}, {Math.min(to - 2.5F, front[2] - height(0.0F) * 0.7F), -0.45F}}, thick * 1.7F);
            }
            default -> {
            }
        }
    }

    /** Where across the board the legs are. */
    private float[] pairs() {
        int count = design.get(Dial.LEG_PAIRS) + 1;
        float wide = 0.26F + 0.085F * design.get(Dial.SPREAD);
        float[] out = new float[count * 2];
        for (int i = 0; i < count; i++) {
            float at = wide * (i + 1) / count * KitDesign.HALF;
            // (Never further out than the trunk they stand on goes.)
            at = Math.min(at, KitDesign.HALF * 0.78F / Math.max(0.78F, KitShapes.width(design)));
            out[i * 2] = at;
            out[i * 2 + 1] = -at;
        }
        return out;
    }

    /** A plate that stands along the car: {@code line} is how far back and how high. */
    private void side(float x, Skin skin, float[][] line, float thick) {
        forge.plate(new Spot(new float[] {x / KitDesign.HALF * half, 0, 0}, new float[] {0, 0, 1}, new float[] {0, 1, 0}, new float[] {1, 0, 0}), skin, 0, line, -thick, thick, true);
    }

    private void foot(float x, Skin skin, float z0, float z1) {
        float wide = 0.34F + gauge;
        Spot spot = new Spot(new float[] {x / KitDesign.HALF * half, 0, 0}, new float[] {1, 0, 0}, new float[] {0, 1, 0}, new float[] {0, 0, 1});
        forge.box(spot, skin, KitForge.DETAIL, -wide, wide, -0.4F, 0.14F, z0 - 0.15F, z1 + 0.15F);
        forge.quad(skin, KitForge.DETAIL, spot.at(-wide, 0.14F, z0 - 0.15F), spot.at(wide, 0.14F, z0 - 0.15F), spot.at(wide, -0.4F, z0 - 0.15F), spot.at(-wide, -0.4F, z0 - 0.15F), 0, 0, -1);
    }

    // ---- at the ends, and on it ----

    /** Where those are, from the side: how far back they start, how high they go, and how far back and how low they end. */
    float[] plateBox() {
        float grow = design.get(Dial.PLATES) / 7.0F;
        float x = KitDesign.HALF;
        float[] front = mount == Dial.Mount.DECK ? lid(x, 0.0F) : blade(0, x, 0.0F, true);
        float[] rear = mount == Dial.Mount.DECK ? lid(x, 1.0F) : blade(design.get(Dial.PLANES), x, 1.0F, false);
        float low = Math.min(front[1], rear[1]) - 0.2F - 1.3F * grow;
        float high = Math.max(front[1], rear[1]) + 0.2F + 1.5F * grow;
        float z0 = front[2] - 0.15F - 0.9F * grow;
        float z1 = rear[2] + 0.15F + 0.8F * grow;
        if (mount == Dial.Mount.SIDES || mount == Dial.Mount.DECK) {
            low = -0.45F; // (all the way down)
        }
        return new float[] {mount == Dial.Mount.SIDES ? Math.min(z0, -2.0F) : z0, high, z1, low};
    }

    private void plates() {
        Skin skin = design.skin(Dial.ENDS);
        float[] box = plateBox();
        float z0 = box[0];
        float high = box[1];
        float z1 = box[2];
        float low = box[3];
        float[][] own = design.own.line();
        float[][] line = new float[own.length][];
        for (int i = 0; i < line.length; i++) {
            line[i] = new float[] {z0 + (z1 - z0) * own[i][0], high + (low - high) * own[i][1]};
        }
        float thick = 0.09F + gauge * 0.7F;
        for (int q = -1; q <= 1; q += 2) {
            side(q * (KitDesign.HALF + thick * 0.6F / half * KitDesign.HALF), skin, line, thick);
            if (mount == Dial.Mount.SIDES && half > 0.0F) {
                // Its feet are on the trunk, however wide it is itself.
                float in = q * half;
                forge.box(new Spot(new float[] {in, 0, 0}, new float[] {-q, 0, 0}, new float[] {0, 1, 0}, new float[] {0, 0, 1}), skin, 0, 0.0F, half * 0.2F, -0.45F, 0.1F, z0 + 0.4F, Math.min(-0.2F, z1 - 0.4F));
            }
        }
    }

    /** A little strip that stands up along the back edge. */
    private void gurney() {
        float high = 0.18F + 0.2F * design.get(Dial.GURNEY);
        Skin skin = design.skin(Dial.ENDS);
        int last = mount == Dial.Mount.DECK ? 0 : design.get(Dial.PLANES);
        Patch patch = forge.sheet(skin, half, high);
        for (int i = 0; i + 1 < xs.length; i++) {
            float[] a = mount == Dial.Mount.DECK ? lid(xs[i], 1.0F) : blade(last, xs[i], 1.0F, false);
            float[] b = mount == Dial.Mount.DECK ? lid(xs[i + 1], 1.0F) : blade(last, xs[i + 1], 1.0F, false);
            float u0 = Math.abs(xs[i]) / KitDesign.HALF * patch.width;
            float u1 = Math.abs(xs[i + 1]) / KitDesign.HALF * patch.width;
            for (int side = 0; side < 2; side++) {
                float z = side == 0 ? 0.04F : -0.09F;
                forge.face(skin, 0, patch, List.of(KitForge.corner(new float[] {a[0], a[1] + high, a[2] + z}, u0, 0), KitForge.corner(new float[] {b[0], b[1] + high, b[2] + z}, u1, 0),
                        KitForge.corner(new float[] {b[0], b[1] - 0.12F, b[2] + z}, u1, patch.height), KitForge.corner(new float[] {a[0], a[1] - 0.12F, a[2] + z}, u0, patch.height)), 0, 0, side == 0 ? 1 : -1);
            }
            forge.quad(skin, KitForge.DETAIL, new float[] {a[0], a[1] + high, a[2] - 0.09F}, new float[] {b[0], b[1] + high, b[2] - 0.09F}, new float[] {b[0], b[1] + high, b[2] + 0.04F}, new float[] {a[0], a[1] + high, a[2] + 0.04F}, 0, 1, 0);
        }
    }

    private float[] over(float x, float s) {
        return mount == Dial.Mount.DECK ? lid(x, s) : blade(0, x, s, false);
    }

    /** A little fin along the top of it. */
    private void strake(KitThing thing) {
        for (int q = 1; q >= (thing.both() ? -1 : 1); q -= 2) {
            float x = Math.clamp(q * thing.x(), 2 - KitDesign.HALF, KitDesign.HALF - 2);
            float long_ = Math.min(1.0F, thing.w() / 40.0F);
            float high = thing.h() * 0.1F;
            float from = 1.0F - long_;
            List<float[]> line = new ArrayList<>();
            float[] a = over(x, from);
            float[] b = over(x, 1.0F);
            line.add(new float[] {a[2], a[1] - 0.12F});
            line.add(new float[] {KitForge.mix(a[2], b[2], 0.45F), KitForge.mix(a[1], b[1], 0.45F) + high * 0.75F});
            line.add(new float[] {b[2] - 0.05F, b[1] + high});
            line.add(new float[] {b[2] + 0.1F, b[1] - 0.12F});
            side(x, thing.skin(), line.toArray(float[][]::new), 0.08F);
        }
    }

    /** On the back of one that has a back; on the outside of a wing's plates; or else lying on top of it. */
    private void emblem(KitThing thing) {
        if (mount == Dial.Mount.DECK) {
            new KitThings(design, forge, back, 0.0F).put(thing);
            return;
        }
        boolean plated = (design.get(Dial.PLATES) >= 3 || mount == Dial.Mount.SIDES) && Math.abs(thing.x()) > KitDesign.HALF * 0.8F;
        for (int q = 1; q >= (thing.both() ? -1 : 1); q -= 2) {
            float x = q * thing.x();
            Spot spot;
            if (plated) {
                float[] a = blade(0, x, 0.0F, false);
                float[] b = blade(design.get(Dial.PLANES), x, 1.0F, false);
                spot = new Spot(new float[] {Math.signum(x) * (half + 0.18F + gauge * 1.7F), (a[1] + b[1]) / 2.0F, (a[2] + b[2]) / 2.0F}, new float[] {0, 0, -Math.signum(x)}, new float[] {0, 1, 0}, new float[] {Math.signum(x), 0, 0});
            } else {
                float[] a = blade(0, x, 0.35F, false);
                float[] b = blade(0, x, 0.65F, false);
                float[] along = KitForge.unit(KitForge.minus(b, a));
                // Seen from behind, the right way up.
                spot = new Spot(blade(0, x, 0.5F, false), new float[] {1, 0, 0}, new float[] {-along[0], -along[1], -along[2]}, KitForge.unit(new float[] {0, along[2], -along[1]}));
            }
            new KitThings(design, forge, new KitSheet(forge, 0.13F, 0.13F, 1) {
                @Override
                float[] at(float px, float py, float out) {
                    return spot.at((px - x) * across, (thing.y() - py) * down, out);
                }

                @Override
                float[] bends() {
                    return new float[0];
                }

                @Override
                Spot spot(float px, float py, float out) {
                    return spot.moved((px - x) * across, (thing.y() - py) * down, out);
                }
            }, 0.0F).put(thing.twice(false).at(Math.round(x), thing.y()));
        }
    }
}
