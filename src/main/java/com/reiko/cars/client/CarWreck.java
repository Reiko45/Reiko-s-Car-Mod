package com.reiko.cars.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.bodyshop.BodyShop;
import com.reiko.cars.bodyshop.Cracks;
import com.reiko.cars.bodyshop.PanelWork;
import com.reiko.cars.bodyshop.Panels;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarDamage.Zone;
import com.reiko.cars.car.CarEntity;
import com.reiko.cars.car.CarType;
import com.reiko.cars.client.model.CarModel;
import com.reiko.cars.crash.Crack;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * A crashed car's damage, as it shows (see {@link CarDamage}).
 *
 * <ul>
 *   <li><b>Dents:</b> the model is bent where it was hit, every vertex moved by a smooth, lumpy field (the same for
 *       every face, so the boxes stay joined): a crumpled front or back is pushed in and buckled, a side caved in along
 *       its length. Wheels are left round. Scrapes, chipped paint and creases are drawn over the dented faces, more the
 *       worse the dent. A roof that's been driven over is folded down toward the wheels, everything in the car with it.</li>
 *   <li><b>Bodywork:</b> where someone's mending a dent by hand (see {@link com.reiko.cars.bodyshop.PanelWork}), each spot's
 *       bent as far as it still is, with bare metal round it where the paint's gone, and filler on that.</li>
 *   <li><b>Cracks:</b> panels made of cloth and resin (see {@link com.reiko.cars.bodyshop.Cracks}) hardly bend: they split, with torn cloth along the edges.</li>
 *   <li><b>Glass:</b> a cracked window has cracks drawn over it; a shattered one isn't drawn, only the shards left round
 *       its frame.</li>
 *   <li><b>Lamps:</b> a smashed lamp cluster (a corner's headlight or taillight, and its turn signal) is dark: it doesn't
 *       light up with the engine, or blink.</li>
 * </ul>
 *
 * The model's faces come in four vertices at a time, already placed by the pose; this works in the model's own frame,
 * the pose undone, where y runs down from the ground at 1.501 blocks.
 */
public final class CarWreck {
    static final int STAGES = 4;
    /** Whether what's being drawn just now stands on the car, or beside it, and wasn't there when it was hit: a tent and its ladder. Only a flattened roof takes those with it. */
    public static boolean standsClear;
    /** How far up it a car driven over is flattened to, of its height: about the tops of its wheels. */
    private static final float FOOT = 0.34F;
    // What a pass through {@link #bend} does besides bending.
    /** Nothing else. */
    static final int PLAIN = 0;
    /** Leaves out shattered windows' glass. */
    static final int SOLID = 1;
    /** Lamps lit: smashed ones are kept back, to be drawn dark (see {@link #replayLamps}). */
    static final int LAMPS_LIT = 2;
    /** Lamps off: smashed ones drawn darker. */
    static final int LAMPS_OFF = 3;
    /** A turn signal blinking: smashed corners left out. */
    static final int SIGNAL = 4;

    /** The color to draw the paintwork in for {@link #drawOverlays}, white near enough: bare metal and filler only go where there was paint. */
    static final int PAINTWORK = 0xFFFEFEFE;

    /** Takes whatever it's given and draws nothing: for the wheels, in the passes that draw over the bodywork. */
    public static final VertexConsumer SINK = new Sink();

    private final ResourceLocation source;
    private final CarGlass glass;
    private final CarModel model;
    private final CarType type;
    private ResourceLocation[] scrapes;
    /** The scrapes, for faces drawn with the glass. */
    private CarGlass[] lateScrapes;
    /** Shards are drawn across each pane, whatever its texture's size, so they're fine-lined even up close. */
    private static final int PANE_SIZE = 256;
    private CarGlass shards;
    /** Where its panes of glass are: measured once something's cracked. */
    private WindowPanes panes;
    /** The car's texture with its glass taken out, for a shattered window's frame. */
    private CarGlass paneless;
    private ResourceLocation frameTexture;
    /** What there is of the things below: bare metal, filler, and cracks in cloth and resin. */
    private static final int SHOP = 3;
    private static final int CRACKS = 2;
    /** Bare metal, body filler and cracks, all over the car's texture: drawn as far as any of them goes. Only made once somebody needs them. */
    private ResourceLocation[] shop;
    private CarGlass[] lateShop;
    private boolean failed;

    // The car being drawn.
    private CarDamage damage = CarDamage.NONE;
    private final Matrix4f toModel = new Matrix4f();
    private final Matrix4f modelPose = new Matrix4f();
    private float frontSign = -1.0F;
    private float leftSign = 1.0F;
    private float halfLength;
    private float halfWidth;
    /** How far the model reaches from its middle: to its front, back, left and right (blocks); measured once. */
    private float[] ends;
    /** How tall it is. */
    private float top;
    private long seed;
    /** Where on it its dents are worked on, and for each of those spots: how far in it is, how scraped, how bare, how filled, and how smooth that is. */
    private Panels panels;
    private final float[] deep = new float[PanelWork.SPOTS];
    private final float[] scrapedAt = new float[PanelWork.SPOTS];
    private final float[] bare = new float[PanelWork.SPOTS];
    private final float[] filled = new float[PanelWork.SPOTS];
    private final float[] dust = new float[PanelWork.SPOTS];
    /** How badly each spot's cracked, if it's cloth and resin; and the color of what's under the paint there, and of what's mending it. */
    private final float[] torn = new float[PanelWork.SPOTS];
    private final int[] under = new int[PanelWork.SPOTS];
    private final boolean[] cloth = new boolean[PanelWork.SPOTS];
    /** Which sides are dented at all, and which have been worked on. */
    private final boolean[] dented = new boolean[Zone.values().length];
    private final boolean[] worked = new boolean[Zone.values().length];
    private final boolean[] split = new boolean[Zone.values().length];
    /** Whether any of it's folded up enough to be bent in small pieces. */
    private boolean fine;
    /** How far in from its ends a crash folds it, and how far it pushes them in at most; and the same of its sides. */
    private float reach;
    private float depth;
    private static final float SIDE_REACH = 0.45F;
    private float sideDepth;
    /** Where each corner of this car's bodywork has gone. */
    private Folded folded;

    /** What {@link #displacement} has already worked out for one car, as it's the same every time it's drawn until something else happens to it. */
    private static final class Folded {
        private CarWreck wreck;
        private CarDamage damage;
        private Panels panels;
        private final Long2IntOpenHashMap at = new Long2IntOpenHashMap();
        private float[] moves = new float[3 * 1024];
        private int count;
    }

    /** As many cars as that's kept for: the ones drawn last. */
    private static final int KEPT = 24;
    private static final int MOST_KEPT = 60_000;
    private static final Map<Integer, Folded> FOLDED = new LinkedHashMap<>(32, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, Folded> eldest) {
            return size() > KEPT;
        }
    };

    private final Bend bend = new Bend();
    private final Sorter sorter = new Sorter();

    CarWreck(ResourceLocation source, CarGlass glass, CarModel model, CarType type, float length) {
        this.source = source;
        this.glass = glass;
        this.model = model;
        this.type = type;
        this.halfLength = length / 2.0F;
        this.halfWidth = type.width / 2.0F;
    }

    /** Sets up for {@code car}; false if it has no damage to show. {@code near} is whether it's near enough for every crease to be seen. */
    boolean setup(CarEntity car, boolean near) {
        damage = car.condition().damage();
        if (damage.isNone()) {
            return false;
        }
        frontSign = model.frontSign();
        leftSign = model.leftSign();
        if (ends == null) {
            measure();
        }
        seed = BodyShop.seed(car);
        panels = Panels.of(car);
        if (panels == null) {
            panels = Panels.box(ends[0] * 16.0F, ends[1] * 16.0F, ends[2] * 16.0F, ends[3] * 16.0F, top * 16.0F);
        }
        for (Zone zone : Zone.values()) {
            boolean open = damage.work().isOpen(zone);
            dented[zone.ordinal()] = damage.dent(zone) > 0.0F || open;
            worked[zone.ordinal()] = false;
            split[zone.ordinal()] = false;
            for (int i = PanelWork.first(zone); dented[zone.ordinal()] && i < PanelWork.first(zone) + PanelWork.count(zone); i++) {
                PanelWork.Spot spot = PanelWork.at(damage, i, seed);
                boolean down = spot.coat() == PanelWork.Coat.BARE && panels.has(i);
                deep[i] = spot.shown();
                scrapedAt[i] = spot.coat() == PanelWork.Coat.SCRAPED ? Math.max(0.0F, spot.metal()) : 0.0F;
                bare[i] = down ? 1.0F : 0.0F;
                filled[i] = down ? Mth.clamp(spot.fill() / 0.02F, 0.0F, 1.0F) : 0.0F;
                dust[i] = down ? spot.smooth() : 0.0F;
                com.reiko.cars.composite.Composite made = Cracks.at(car, i);
                cloth[i] = made != null;
                under[i] = made == null ? 0xFFFFFF : made.sanded();
                torn[i] = 0.0F;
                if (made != null && spot.metal() > 0.004F && spot.coat() != PanelWork.Coat.PAINTED) {
                    deep[i] *= GIVES;
                    scrapedAt[i] = 0.0F;
                    torn[i] = panels.has(i) ? Mth.clamp(0.55F + spot.metal() * 1.6F, 0.0F, 1.0F) : 0.0F;
                    split[zone.ordinal()] |= torn[i] > 0.0F;
                }
                worked[zone.ordinal()] |= spot.coat() != PanelWork.Coat.SCRAPED;
            }
        }
        fine = near && (any(worked) || any(split) || Math.max(Math.max(damage.front(), damage.rear()), Math.max(damage.left(), damage.right())) > CREASES);
        float length = halfLength * 2.0F;
        reach = Mth.clamp(length * 0.27F, 0.4F, 1.35F);
        depth = Math.min(0.56F, length * 0.14F);
        sideDepth = Math.min(0.38F, halfWidth * 0.4F);
        folded = FOLDED.computeIfAbsent(car.getId(), id -> new Folded());
        if (folded.wreck != this || folded.panels != panels || !damage.equals(folded.damage) || folded.count > MOST_KEPT) {
            folded.at.clear();
            folded.at.defaultReturnValue(-1);
            folded.count = 0;
            folded.wreck = this;
            folded.panels = panels;
        }
        folded.damage = damage;
        return true;
    }

    /** How much of a dent a panel made of cloth and resin takes on: the rest goes into cracking. */
    private static final float GIVES = 0.35F;

    private static boolean any(boolean[] sides) {
        return sides[0] || sides[1] || sides[2] || sides[3];
    }

    /** What {@code values} come to on {@code zone}'s side at a place on the car: {@code a} along it, {@code b} across, {@code h} up. */
    private float at(Zone zone, float[] values, float a, float b, float h) {
        return dented[zone.ordinal()] ? panels.blend(zone, values, -b * 16.0F, h * 16.0F, -a * 16.0F) : 0.0F;
    }

    /** How deep {@code zone}'s dent is there: a bowl round each of its spots, and creased up between them, not one smooth hollow. */
    private float dentAt(Zone zone, float a, float b, float h, float creased) {
        float deep = at(zone, this.deep, a, b, h);
        if (deep == 0.0F) {
            return 0.0F;
        }
        float off = 3.0F * (noise(h * 1.9F, (a + b) * 1.9F, seed + 67) - 0.5F);
        return deep * (1.0F + creased * (0.4F - panels.between(zone, -b * 16.0F + off, h * 16.0F, -a * 16.0F + off)));
    }

    /** Whether a dent could move the metal at {@code m}, in the model's frame. */
    private boolean isInDent(Vector3f m) {
        float a = m.z * frontSign;
        float b = m.x * leftSign;
        return dented[0] && a > ends[0] - reach || dented[1] && -a > ends[1] - reach || dented[2] && b > ends[2] - SIDE_REACH || dented[3] && -b > ends[3] - SIDE_REACH;
    }

    /** Measures how far the model's paintwork reaches each way, in its own frame. */
    private void measure() {
        float[] box = {Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE}; // x min, max; z min, max
        VertexConsumer bounds = new Sink() {
            @Override
            public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float normalX,
                                  float normalY, float normalZ) {
                box[0] = Math.min(box[0], x);
                box[1] = Math.max(box[1], x);
                box[2] = Math.min(box[2], z);
                box[3] = Math.max(box[3], z);
                top = Math.max(top, 1.501F - y);
            }
        };
        com.mojang.blaze3d.vertex.PoseStack pose = new com.mojang.blaze3d.vertex.PoseStack();
        model.renderBody(pose, bounds, 0, 0, -1); // the paintwork: not the mirrors, which stick out

        if (box[0] > box[1]) {
            ends = new float[] {halfLength, halfLength, halfWidth, halfWidth};
            top = type.height;
            return;
        }
        float front = frontSign > 0 ? box[3] : -box[2];
        float rear = frontSign > 0 ? -box[2] : box[3];
        float left = leftSign > 0 ? box[1] : -box[0];
        float right = leftSign > 0 ? -box[0] : box[1];
        ends = new float[] {front, rear, left, right};
        halfLength = (front + rear) / 2.0F;
        halfWidth = (left + right) / 2.0F;
    }

    /** The model's pose, once the renderer has set it up. */
    void pose(Matrix4f pose) {
        modelPose.set(pose);
        toModel.set(pose).invert();
    }

    CarDamage damage() {
        return damage;
    }

    // ---- the dents ----

    /**
     * How far the dents move the point {@code m} (in the model's frame, blocks): added to it. The front and back crumple in toward the
     * middle, deepest where they were hit, and what's behind folds up like a bellows: a hood buckles in the middle and stands up, the
     * fenders beside it bulge. The sides cave in, unevenly along their length.
     */
    Vector3f displacement(float mx, float my, float mz, Vector3f out) {
        long key = (long) (Mth.floor(mx * 512.0F + 0.5F) & 0x3FFF) | (long) (Mth.floor(my * 512.0F + 0.5F) & 0x3FFF) << 14 | (long) (Mth.floor(mz * 512.0F + 0.5F) & 0x3FFF) << 28;
        int known = folded.at.get(key);
        if (known >= 0) {
            return out.set(folded.moves[known], folded.moves[known + 1], folded.moves[known + 2]);
        }
        moved(mx, my, mz, out);
        int at = folded.count * 3;
        if (at + 3 > folded.moves.length) {
            folded.moves = Arrays.copyOf(folded.moves, folded.moves.length * 2);
        }
        folded.moves[at] = out.x;
        folded.moves[at + 1] = out.y;
        folded.moves[at + 2] = out.z;
        folded.at.put(key, at);
        folded.count++;
        return out;
    }

    /** From this deep, metal folds as well as bending. */
    private static final float CREASES = 0.14F;

    /** Up and down again once for each 1 of {@code x}, in straight lines: -1 to 1. */
    private static float zigzag(float x) {
        return Math.abs(x - Mth.floor(x) - 0.5F) * 4.0F - 1.0F;
    }

    private static float step(float from, float to, float at) {
        float t = Mth.clamp((at - from) / (to - from), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private void moved(float mx, float my, float mz, Vector3f out) {
        float a = mz * frontSign; // along the car, + toward the front
        float b = mx * leftSign; // across it, + to its left
        float h = 1.501F - my; // up from the ground
        float da = 0.0F;
        float db = 0.0F;
        float dh = 0.0F;
        for (int end = 0; end < 2; end++) {
            float along = end == 0 ? a : -a;
            float edge = ends[end];
            if (!dented[end] || along <= edge - reach) {
                continue;
            }
            float dent = dentAt(end == 0 ? Zone.FRONT : Zone.REAR, a, b, h, 0.5F);
            // (A light knock only bends what's at the very end; a hard one goes back as far as the doors.)
            float goes = reach * (0.5F + 0.5F * Mth.clamp(dent * 1.3F, 0.0F, 1.0F));
            float t = Mth.clamp((along - (edge - goes)) / goes, 0.0F, 1.0F);
            if (t <= 0.0F || dent == 0.0F) {
                continue;
            }
            float tall = 1.0F - 0.6F * step(0.6F, 0.95F, h / top); // (the top of a truck's cab leans back less than its bumper goes in)
            float w = (float) Math.pow(t, 1.25) * dent * tall;
            long s = seed + end * 101;
            float pushed = w * depth * (0.78F + 0.44F * noise(b * 2.5F, h * 2.5F, s));
            da += end == 0 ? -pushed : pushed;
            dh += w * 0.10F * (noise(b * 1.7F, 5.3F, s + 11) - 0.45F);
            db += w * 0.08F * (noise(h * 2.0F, 9.1F, s + 5) - 0.5F);
            if (dent > CREASES) {
                float folds = Math.min(1.0F, (dent - CREASES) * 1.35F) * tall;
                float bell = 4.0F * t * (1.0F - t);
                float side = Mth.clamp(Math.abs(b) / halfWidth, 0.0F, 1.0F);
                float up = step(0.28F, 0.46F, h / top);
                float wobble = noise(b * 1.3F, 3.1F, s + 17) * 0.9F;
                float wave = zigzag((along - edge) / goes * 2.4F + wobble + h * 0.35F);
                // The hood: one big buckle across the middle of it, higher at its middle than its sides, and smaller ones all over.
                float buckle = Math.max(0.0F, 1.0F - Math.abs(t - 0.46F - 0.12F * (noise(b * 0.9F, 7.7F, s + 23) - 0.5F)) / 0.34F);
                dh += folds * up * (buckle * 0.17F * (1.0F - 0.55F * side * side) + bell * wave * 0.045F);
                // The fenders and whatever else is at the sides: out, in folds.
                float outward = side * side * side * (1.0F - 0.5F * up);
                db += Math.signum(b) * folds * outward * bell * (0.045F + 0.055F * wave);
                da += folds * 0.02F * (noise(b * 6.0F, h * 6.0F + along * 3.0F, s + 29) - 0.5F);
            }
        }
        float foot = top * FOOT;
        if (damage.roof() > 0.0F && h > foot) {
            // Folded down on itself: more here, less there, and leaning over a little as it goes.
            float left = (1.0F - CarDamage.FLAT - FOOT) / (1.0F - FOOT);
            float fold = damage.roof() * Math.min(1.0F, 0.86F + 0.28F * noise(a * 1.4F, b * 1.7F, seed + 701));
            dh -= (h - foot) * (1.0F - left) * fold;
            db += (h - foot) * damage.roof() * (0.16F * (noise(a * 0.5F, 2.9F, seed + 709) - 0.5F) + 0.14F * (noise(a * 2.3F, h * 2.0F, seed + 719) - 0.5F));
            da += (h - foot) * damage.roof() * 0.14F * (noise(b * 1.1F, h * 1.3F, seed + 727) - 0.5F);
        }
        for (int side = 0; side < 2; side++) {
            float across = side == 0 ? b : -b;
            float edge = ends[2 + side];
            if (!dented[2 + side] || across <= edge - SIDE_REACH) {
                continue;
            }
            float dent = dentAt(side == 0 ? Zone.LEFT : Zone.RIGHT, a, b, h, 1.1F);
            float t = Math.min(1.0F, (across - (edge - SIDE_REACH)) / SIDE_REACH);
            float w = t * dent * (1.0F - 0.5F * step(0.62F, 0.98F, h / top));
            long s = seed + 307 + side * 53;
            float caved = w * sideDepth * (0.66F + 0.6F * noise(a * 1.6F, h * 1.5F, s));
            if (dent > CREASES) {
                // Creases running up and down it, leaning in toward where it was hit.
                caved += t * Math.min(1.0F, (dent - CREASES) * 1.3F) * 0.03F * zigzag(a * 2.1F + h * 0.5F + noise(h * 1.7F, 4.4F, s + 7));
            }
            db += side == 0 ? -caved : caved;
            dh += w * 0.03F * (noise(a * 2.1F, 3.7F, s + 3) - 0.5F);
        }
        out.set(db * leftSign, -dh, da * frontSign);
    }

    /** Smooth value noise, 0 to 1, in two dimensions. */
    private static float noise(float x, float y, long seed) {
        int x0 = Mth.floor(x);
        int y0 = Mth.floor(y);
        float tx = x - x0;
        float ty = y - y0;
        tx = tx * tx * (3 - 2 * tx);
        ty = ty * ty * (3 - 2 * ty);
        float a = hash(x0, y0, seed);
        float b = hash(x0 + 1, y0, seed);
        float c = hash(x0, y0 + 1, seed);
        float d = hash(x0 + 1, y0 + 1, seed);
        return a + (b - a) * tx + (c - a) * ty + (a - b - c + d) * tx * ty;
    }

    private static float hash(int x, int y, long seed) {
        long h = seed * 0x9E3779B97F4A7C15L + x * 0xC2B2AE3D27D4EB4FL + y * 0x165667B19E3779F9L;
        h ^= h >>> 29;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 32;
        return (h & 0xFFFFFF) / (float) 0x1000000;
    }

    /** {@code target}, with the model bent on the way through, and whatever else {@code mode} does. */
    VertexConsumer bend(VertexConsumer target, int mode) {
        return bend.to(target, mode);
    }

    /** Draws the lamps that {@link #LAMPS_LIT} kept back, dark, into {@code consumer}, lit by the world's {@code light}. */
    void replayLamps(VertexConsumer consumer, int light) {
        Quads held = bend.held;
        for (int q = 0; q < held.count; q++) {
            for (int i = 0; i < 4; i++) {
                int f = (q * 4 + i) * 8;
                int n = (q * 4 + i) * 3;
                consumer.addVertex(held.floats[f], held.floats[f + 1], held.floats[f + 2], darker(held.ints[n]), held.floats[f + 3],
                        held.floats[f + 4], held.ints[n + 1], light, held.floats[f + 5], held.floats[f + 6], held.floats[f + 7]);
            }
        }
    }

    boolean heldLamps() {
        return bend.held.count > 0;
    }

    /** A smashed lamp's colour: a dark, empty housing. */
    private static int darker(int argb) {
        int r = (argb >> 16) & 255;
        int g = (argb >> 8) & 255;
        int b = argb & 255;
        return (argb & 0xFF000000) | (r * 30 / 100) << 16 | (g * 30 / 100) << 8 | (b * 30 / 100);
    }

    /** Which lamp cluster a point (in the model's frame) belongs to. */
    private int lampAt(float mx, float mz) {
        boolean front = mz * frontSign > 0.0F;
        boolean left = mx * leftSign > 0.0F;
        return front ? (left ? CarDamage.FRONT_LEFT : CarDamage.FRONT_RIGHT) : (left ? CarDamage.REAR_LEFT : CarDamage.REAR_RIGHT);
    }

    /** Which window a pane facing {@code n} (in the model's frame) is, or -1 for one facing up (a sunroof). */
    private int windowFacing(Vector3f n) {
        float a = n.z * frontSign;
        float b = n.x * leftSign;
        if (Math.abs(n.y) > 0.85F) {
            return -1;
        }
        if (Math.abs(a) >= Math.abs(b)) {
            return a > 0.0F ? CarDamage.WINDSHIELD : CarDamage.BACK_WINDOW;
        }
        return b > 0.0F ? CarDamage.LEFT_WINDOW : CarDamage.RIGHT_WINDOW;
    }

    // ---- drawing over it ----

    /**
     * Draws the scrapes over the dented faces and the cracks and shards on the broken windows: over whatever {@code draw}
     * draws (the body and trim, the wheels into {@link #SINK}) into the consumer it's given.
     */
    void drawOverlays(MultiBufferSource buffers, Consumer<VertexConsumer> draw) {
        if (!load()) {
            return;
        }
        sorter.start();
        draw.accept(bend.to(sorter, PLAIN));
        for (int stage = 1; stage <= STAGES; stage++) {
            Quads quads = sorter.scraped[stage];
            if (quads.count == 0) {
                continue;
            }
            VertexConsumer consumer = buffers.getBuffer(RenderType.entityTranslucent(scrapes[stage - 1]));
            for (int q = 0; q < quads.count; q++) {
                for (int i = 0; i < 4; i++) {
                    int f = (q * 4 + i) * 8;
                    int n = (q * 4 + i) * 3;
                    consumer.addVertex(quads.floats[f], quads.floats[f + 1], quads.floats[f + 2], 0xFFFFFFFF, quads.floats[f + 3],
                            quads.floats[f + 4], quads.ints[n + 1], quads.ints[n + 2], quads.floats[f + 5], quads.floats[f + 6],
                            quads.floats[f + 7]);
                }
            }
        }
        for (int stage = 1; stage <= STAGES; stage++) {
            Quads late = sorter.scrapedLate[stage];
            for (int q = 0; q < late.count; q++) {
                lateScrapes[stage - 1].drawGlassQuad(buffers, late.floats, q * 32, late.ints, q * 12);
            }
        }
        drawShop(buffers);
        if (sorter.cracked.count + sorter.shattered.count == 0) {
            return;
        }
        panes(draw);
        for (int q = 0; q < sorter.cracked.count; q++) {
            Crack crack = damage.crack(sorter.cracked.window[q], seed);
            float[] start = panes.start(sorter.cracked.window[q], crack);
            WindowPanes.Pane pane = onPane(sorter.cracked, q);
            boolean own = pane == null || pane == panes.at(sorter.cracked.window[q], start[0], start[1]);
            int stage = own ? crack.stage() : crack.stage() - 2;
            if (stage < 0) {
                continue; // (another pane of the same window: whole, till it's bad)
            }
            if (!own) {
                start[0] = (pane.s0 + pane.s1) / 2.0F;
            }
            for (int i = 0; i < 4 && pane != null; i++) {
                float all = 2.0F * Math.max(pane.wide(), pane.tall());
                sorter.paneUv[i * 8 + 3] = Mth.clamp(0.5F + (sorter.cracked.across[q * 8 + i * 2] - start[0]) / all, 0.001F, 0.999F);
                sorter.paneUv[i * 8 + 4] = Mth.clamp(0.5F - (sorter.cracked.across[q * 8 + i * 2 + 1] - start[1]) * pane.slope() / all, 0.001F, 0.999F);
            }
            CrackArt.of(own ? crack.pattern() : crack.pattern() + 1 & Crack.PATTERNS - 1, stage).drawGlassQuad(buffers, sorter.paneUv, 0, sorter.cracked.ints, q * 12);
            if (own && crack.head()) {
                CrackArt.head().drawGlassQuad(buffers, sorter.paneUv, 0, sorter.cracked.ints, q * 12);
            }
        }
        for (int q = 0; q < sorter.shattered.count; q++) {
            // Its frame, without the glass; then the shards left in it, round the edges of the whole pane.
            paneless.drawGlassQuad(buffers, sorter.shattered.floats, q * 32, sorter.shattered.ints, q * 12);
            WindowPanes.Pane pane = onPane(sorter.shattered, q);
            for (int i = 0; i < 4 && pane != null; i++) {
                sorter.paneUv[i * 8 + 3] = Mth.clamp((sorter.shattered.across[q * 8 + i * 2] - pane.s0) / pane.wide(), 0.0F, 1.0F);
                sorter.paneUv[i * 8 + 4] = Mth.clamp((pane.h1 - sorter.shattered.across[q * 8 + i * 2 + 1]) / (pane.h1 - pane.h0), 0.0F, 1.0F);
            }
            shards.drawGlassQuad(buffers, sorter.paneUv, 0, sorter.shattered.ints, q * 12);
        }
    }

    /** Where its panes of glass are: {@code draw} draws the body and trim, and the wheels into {@link #SINK}. */
    WindowPanes panes(Consumer<VertexConsumer> draw) {
        if (panes == null) {
            WindowPanes found = new WindowPanes();
            draw.accept(new PaneFinder(found));
            found.join();
            panes = found;
        }
        return panes;
    }

    /** Copies face {@code q} of {@code from}, to be drawn with something across its whole pane; and which pane that is. */
    private WindowPanes.Pane onPane(PaneQuads from, int q) {
        System.arraycopy(from.floats, q * 32, sorter.paneUv, 0, 32);
        float s = 0.0F;
        float h = 0.0F;
        for (int i = 0; i < 4; i++) {
            s += from.across[q * 8 + i * 2] / 4.0F;
            h += from.across[q * 8 + i * 2 + 1] / 4.0F;
        }
        return panes.at(from.window[q], s, h);
    }

    /** How far along window {@code window} a place in the model's frame is: see {@link WindowPanes}. */
    private float along(int window, Vector3f m) {
        return window == CarDamage.WINDSHIELD || window == CarDamage.BACK_WINDOW ? -m.x * leftSign : -m.z * frontSign;
    }

    /** Draws the cracks in what's cloth and resin; and the bare metal where dents are being mended, and the filler on it. */
    private void drawShop(MultiBufferSource buffers) {
        for (int what = 0; what < SHOP; what++) {
            Quads quads = sorter.shop[what];
            if (quads.count + sorter.shopLate[what].count == 0 || !loadShop()) {
                continue;
            }
            VertexConsumer consumer = quads.count == 0 ? null : buffers.getBuffer(RenderType.entityTranslucent(shop[what]));
            for (int i = 0; i < quads.count * 4; i++) {
                int f = i * 8;
                int n = i * 3;
                consumer.addVertex(quads.floats[f], quads.floats[f + 1], quads.floats[f + 2], quads.ints[n], quads.floats[f + 3], quads.floats[f + 4], quads.ints[n + 1], quads.ints[n + 2],
                        quads.floats[f + 5], quads.floats[f + 6], quads.floats[f + 7]);
            }
            for (int q = 0; q < sorter.shopLate[what].count; q++) {
                lateShop[what].drawGlassQuad(buffers, sorter.shopLate[what].floats, q * 32, sorter.shopLate[what].ints, q * 12);
            }
        }
    }

    /**
     * How much there is of one of the things on worked spots at the place {@code m} on the paintwork (in the model's frame), on a face looking
     * {@code n}: a patch round each spot that has {@code values} of it, {@code wide} across for the size of that spot, with a ragged edge.
     */
    private float patch(boolean[] sides, float[] values, Vector3f m, Vector3f n, float wide) {
        float x = -m.x * leftSign * 16.0F;
        float y = (1.501F - m.y) * 16.0F;
        float z = -m.z * frontSign * 16.0F;
        float ragged = 0.82F + 0.36F * noise((x + z) * 0.42F, y * 0.42F + (x - z) * 0.13F, seed + 41);
        float most = 0.0F;
        for (Zone zone : Zone.values()) {
            int side = zone.ordinal();
            float toward = side == 0 ? n.z * frontSign : side == 1 ? -n.z * frontSign : side == 2 ? n.x * leftSign : -n.x * leftSign;
            float on = sides[side] ? Mth.clamp((Math.max(toward, side < 2 ? -n.y : 0.0F) - 0.2F) * 3.0F, 0.0F, 1.0F) : 0.0F;
            for (int i = PanelWork.first(zone); on > 0.0F && i < PanelWork.first(zone) + PanelWork.count(zone); i++) {
                if (values[i] > 0.0F) {
                    float[] at = panels.at(i);
                    float away = Mth.sqrt(Mth.square(at[0] - x) + Mth.square(at[1] - y) + Mth.square(at[2] - z)) / (panels.size(i) * wide * ragged);
                    most = Math.max(most, on * values[i] * Mth.clamp((1.0F - away) * 3.2F, 0.0F, 1.0F));
                }
            }
        }
        return most;
    }

    /** Which spot that has {@code values} is nearest to {@code m}, for its size; or -1. */
    private int nearest(boolean[] sides, float[] values, Vector3f m) {
        float x = -m.x * leftSign * 16.0F;
        float y = (1.501F - m.y) * 16.0F;
        float z = -m.z * frontSign * 16.0F;
        float least = Float.MAX_VALUE;
        int found = -1;
        for (int i = 0; i < PanelWork.SPOTS; i++) {
            if (values[i] > 0.0F && sides[PanelWork.zone(i).ordinal()]) {
                float[] at = panels.at(i);
                float away = (Mth.square(at[0] - x) + Mth.square(at[1] - y) + Mth.square(at[2] - z)) / Mth.square(panels.size(i));
                if (away < least) {
                    least = away;
                    found = i;
                }
            }
        }
        return found;
    }

    /**
     * How scraped a face is, 0 to 1: its side's dent, by how near it is to that end or side (in the model's frame:
     * {@code a} along, {@code b} across) and how much it faces that way.
     */
    private float scraped(float a, float b, float h, Vector3f n) {
        float most = 0.0F;
        float length = halfLength * 2.0F;
        float reach = Mth.clamp(length * 0.3F, 0.45F, 1.4F);
        float na = n.z * frontSign;
        float nb = n.x * leftSign;
        most = Math.max(most, at(Zone.FRONT, scrapedAt, a, b, h) * near(a, ends[0], reach) * facing(na));
        most = Math.max(most, at(Zone.REAR, scrapedAt, a, b, h) * near(-a, ends[1], reach) * facing(-na));
        most = Math.max(most, at(Zone.LEFT, scrapedAt, a, b, h) * near(b, ends[2], 0.5F) * facing(nb));
        most = Math.max(most, at(Zone.RIGHT, scrapedAt, a, b, h) * near(-b, ends[3], 0.5F) * facing(-nb));
        most = Math.max(most, damage.roof() * facing(-n.y));
        return most;
    }

    /** 1 at the {@code edge} (or past it), falling to 0 {@code reach} in from it. */
    private static float near(float at, float edge, float reach) {
        return Mth.clamp((at - (edge - reach)) / reach, 0.0F, 1.0F);
    }

    /** Faces turned toward a side get its scrapes; tops and edges a little, faces turned away none. */
    private static float facing(float toward) {
        return Mth.clamp(0.45F + toward, 0.0F, 1.0F);
    }

    // ---- the textures ----

    /** Lets its textures go: nothing's drawn with it again. */
    void close() {
        CarTextures.release(scrapes);
        if (shop != null) {
            CarTextures.release(shop);
        }
        shop = null;
        if (frameTexture != null) {
            CarTextures.release(new ResourceLocation[] {frameTexture});
        }
        scrapes = null;
        frameTexture = null;
        failed = true;
    }

    private boolean load() {
        if (scrapes != null) {
            return true;
        }
        if (failed) {
            return false;
        }
        try (NativeImage image = CarTextures.readForLayer(source)) {
            int w = image.getWidth();
            int h = image.getHeight();
            long noiseSeed = source.hashCode() * 31L + 7;
            boolean[] glassTexel = new boolean[w * h];
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int alpha = image.getPixelRGBA(x, y) >>> 24;
                    glassTexel[y * w + x] = alpha > 0 && alpha < 255;
                }
            }
            String name = source.getPath().replace('/', '_').replace(".png", "");
            scrapes = new ResourceLocation[STAGES];
            lateScrapes = new CarGlass[STAGES];
            for (int stage = 1; stage <= STAGES; stage++) {
                float f = stage / (float) STAGES;
                NativeImage over = new NativeImage(w, h, true);
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        int alpha = image.getPixelRGBA(x, y) >>> 24;
                        if (alpha < 255) {
                            over.setPixelRGBA(x, y, 0);
                            continue;
                        }
                        // Chipped paint showing bare metal, scratches along the panels, and dark creases.
                        float chip = 0.6F * smooth(x, y, 3, noiseSeed) + 0.4F * hash(x, y, noiseSeed + 1);
                        boolean scratchRow = hash(0, y, noiseSeed + 2) > 0.62F;
                        float scratch = smooth(x, y * 7, 4, noiseSeed + 3);
                        float crease = 0.7F * smooth(x, y, 5, noiseSeed + 4) + 0.3F * hash(x, y, noiseSeed + 5);
                        int color;
                        if (chip < f * 0.2F) {
                            // bare steel where the paint's chipped off
                            int grey = 112 + (int) (36 * hash(x, y, noiseSeed + 6));
                            color = 240 << 24 | (grey + 4) << 16 | grey << 8 | (grey - 2);
                        } else if (scratchRow && scratch > 1.0F - f * 0.45F) {
                            // a scratch along the panel, showing bright metal
                            int grey = 168 + (int) (34 * hash(x, y, noiseSeed + 7));
                            color = 200 << 24 | grey << 16 | grey << 8 | grey;
                        } else if (crease < f * 0.32F) {
                            // a crease's shadow
                            int a = (int) (30 + 50 * f);
                            color = a << 24 | 18 << 16 | 18 << 8 | 20;
                        } else {
                            color = 0;
                        }
                        over.setPixelRGBA(x, y, color); // ABGR: greys read the same either way
                    }
                }
                ResourceLocation id = ReikoCars.id("dynamic/scrapes/" + name + "_" + stage);
                Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(over));
                scrapes[stage - 1] = id;
                lateScrapes[stage - 1] = new CarGlass(source, id);
            }
            // The frame of a shattered window: the car's texture with the glass taken out.
            NativeImage frame = new NativeImage(w, h, true);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    frame.setPixelRGBA(x, y, glassTexel[y * w + x] ? 0 : image.getPixelRGBA(x, y));
                }
            }
            ResourceLocation frameId = ReikoCars.id("dynamic/paneless/" + name);
            Minecraft.getInstance().getTextureManager().register(frameId, new DynamicTexture(frame));
            frameTexture = frameId;
            paneless = new CarGlass(source, frameId);
            loadPanes();
            return true;
        } catch (IOException | RuntimeException e) {
            ReikoCars.LOGGER.warn("Couldn't make the crash damage for {}", source, e);
            failed = true;
            scrapes = null;
            return false;
        }
    }

    /** Makes the bare metal and the filler, wherever the car's texture has metal. */
    private boolean loadShop() {
        if (shop != null || failed) {
            return shop != null;
        }
        try (NativeImage image = CarTextures.readForLayer(source)) {
            int w = image.getWidth();
            int h = image.getHeight();
            long noiseSeed = source.hashCode() * 17L + 3;
            NativeImage metal = new NativeImage(w, h, true);
            NativeImage filler = new NativeImage(w, h, true);
            NativeImage cracks = new NativeImage(w, h, true);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    boolean on = image.getPixelRGBA(x, y) >>> 24 == 255;
                    // Steel that's been sanded bright, in strokes, a little blotchy; and filler, chalky, with pinholes in it.
                    float stroke = hash((x + y * 3) / 5, x - y, noiseSeed);
                    int gray = 146 + (int) (34.0F * smooth(x, y, 6, noiseSeed + 1) + 30.0F * stroke);
                    metal.setPixelRGBA(x, y, on ? 0xFF000000 | Math.min(255, gray + 5) << 16 | gray << 8 | gray - 3 : 0);
                    int chalk = 226 + (int) (18.0F * smooth(x, y, 5, noiseSeed + 2) + 11.0F * hash(x, y, noiseSeed + 3));
                    chalk = hash(x, y, noiseSeed + 4) > 0.985F ? chalk * 3 / 4 : chalk;
                    filler.setPixelRGBA(x, y, on ? 0xFF000000 | chalk << 16 | chalk << 8 | chalk : 0);
                    cracks.setPixelRGBA(x, y, on ? crack(x, y, noiseSeed + 9) : 0);
                }
            }
            String name = source.getPath().replace('/', '_').replace(".png", "");
            shop = new ResourceLocation[] {ReikoCars.id("dynamic/bodyshop/" + name + "_metal"), ReikoCars.id("dynamic/bodyshop/" + name + "_filler"),
                    ReikoCars.id("dynamic/bodyshop/" + name + "_cracks")};
            Minecraft.getInstance().getTextureManager().register(shop[0], new DynamicTexture(metal));
            Minecraft.getInstance().getTextureManager().register(shop[1], new DynamicTexture(filler));
            Minecraft.getInstance().getTextureManager().register(shop[2], new DynamicTexture(cracks));
            lateShop = new CarGlass[] {new CarGlass(source, shop[0]), new CarGlass(source, shop[1]), new CarGlass(source, shop[2])};
            return true;
        } catch (IOException | RuntimeException e) {
            ReikoCars.LOGGER.warn("Couldn't make the bare metal for {}", source, e);
            failed = true;
            return false;
        }
    }

    /** Resin that's split: long jagged cracks with others branching off, a chip gone here and there, the cloth frayed and gone white along the edges. */
    private static int crack(int x, int y, long seed) {
        // (Bent out of line a little, or the cracks would be as straight as cracks in glass.)
        float wx = x + 7.0F * (smooth(x, y, 9, seed) - 0.5F) + 3.0F * (smooth(x, y, 3, seed + 1) - 0.5F);
        float wy = y + 7.0F * (smooth(x, y, 9, seed + 2) - 0.5F) + 3.0F * (smooth(x, y, 3, seed + 3) - 0.5F);
        float[] big = cells(wx, wy, 34.0F, seed + 4);
        float[] small = cells(wx, wy, 13.0F, seed + 5);
        float thread = hash(x, y, seed + 6);
        float gap = big[1] - big[0];
        float branch = big[2] > 0.42F ? 9.0F : small[1] - small[0];
        // (Where two big ones meet, a bit's gone altogether.)
        boolean chip = small[2] > 0.8F && gap < 7.0F && small[1] - small[0] > 1.2F + thread * 1.4F;
        if (gap < 0.95F || chip) {
            int dark = 14 + (int) (14 * thread);
            return 0xFA000000 | dark << 16 | dark << 8 | dark;
        }
        if (branch < 0.65F) {
            return 0xD0202020;
        }
        float white = Math.max(1.0F - (gap - 0.95F) / 4.2F, 0.7F * (1.0F - branch / 1.8F));
        if (white <= 0.0F) {
            return 0;
        }
        boolean lies = ((x + y) / 3 & 1) == 0; // (threads, one way and the other)
        boolean frayed = hash(lies ? x : x / 4, lies ? y / 4 : y, seed + 7) < white * 0.8F;
        int pale = 165 + (int) (80 * thread);
        return (int) (frayed ? 70 + 150 * white : 55 * white) << 24 | pale << 16 | pale << 8 | pale;
    }

    /** The shards, shared by every car: drawn across a pane. */
    private static CarGlass sharedShards;

    private void loadPanes() {
        if (sharedShards == null) {
            ResourceLocation id = ReikoCars.id("dynamic/cracks/shards");
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(shardPattern()));
            sharedShards = new CarGlass(source, id);
        }
        shards = sharedShards;
    }

    /** What's left of a shattered window: jagged shards round the frame, cracked across, the middle gone. */
    private static NativeImage shardPattern() {
        int size = PANE_SIZE;
        NativeImage image = new NativeImage(size, size, true);
        long seed = 90210L;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float[] cell = cells(x + 0.5F, y + 0.5F, 26.0F, seed);
                int edgeDistance = Math.min(Math.min(x, y), Math.min(size - 1 - x, size - 1 - y));
                // A shard is kept if its cell reaches near the frame (how near, varying by cell), and a few odd ones.
                float reach = 7.0F + cell[2] * 34.0F;
                boolean kept = edgeDistance < reach - cell[0] * 0.9F;
                if (!kept) {
                    image.setPixelRGBA(x, y, 0);
                } else if (cell[1] - cell[0] < 1.1F) {
                    image.setPixelRGBA(x, y, 225 << 24 | 246 << 16 | 242 << 8 | 238); // its broken edge
                } else {
                    int tint = 175 + (int) (25 * cell[2]);
                    image.setPixelRGBA(x, y, 110 << 24 | (tint + 30) << 16 | (tint + 20) << 8 | tint);
                }
            }
        }
        return image;
    }

    /** Value noise: smooth blotches about {@code size} texels across, 0 to 1. */
    private static float smooth(int x, int y, int size, long seed) {
        return noise(x / (float) size, y / (float) size, seed);
    }

    /**
     * Cells round scattered points {@code size} texels apart: the distances to the nearest point and the next, and a
     * number for the nearest point's cell, 0 to 1.
     */
    private static float[] cells(float x, float y, float size, long seed) {
        int cx = Mth.floor(x / size);
        int cy = Mth.floor(y / size);
        float first = Float.MAX_VALUE;
        float second = Float.MAX_VALUE;
        float id = 0.0F;
        for (int j = cy - 1; j <= cy + 1; j++) {
            for (int i = cx - 1; i <= cx + 1; i++) {
                float px = (i + hash(i, j, seed)) * size;
                float py = (j + hash(i, j, seed + 1)) * size;
                float d = Mth.sqrt((px - x) * (px - x) + (py - y) * (py - y));
                if (d < first) {
                    second = first;
                    first = d;
                    id = hash(i, j, seed + 2);
                } else if (d < second) {
                    second = d;
                }
            }
        }
        return new float[] {first, second, id};
    }

    // ---- passing faces through ----

    /** Faces: x, y, z, u, v and the normal (eight floats a vertex), colour, overlay and light (three ints). */
    private static class Quads {
        float[] floats = new float[32 * 16];
        int[] ints = new int[12 * 16];
        int count;

        void add(float[] f, int[] n) {
            if ((count + 1) * 32 > floats.length) {
                floats = Arrays.copyOf(floats, floats.length * 2);
                ints = Arrays.copyOf(ints, ints.length * 2);
            }
            System.arraycopy(f, 0, floats, count * 32, 32);
            System.arraycopy(n, 0, ints, count * 12, 12);
            count++;
        }
    }

    /** Panes: with which window each is of, and where its corners are on that (see {@link WindowPanes}). */
    private static final class PaneQuads extends Quads {
        int[] window = new int[16];
        float[] across = new float[8 * 16];
    }

    /** Collects whole faces, four vertices at a time, from a model drawing itself. */
    private abstract static class QuadCollector implements VertexConsumer {
        final float[] floats = new float[32];
        final int[] ints = new int[12];
        private int count;

        @Override
        public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float normalX, float normalY,
                              float normalZ) {
            int f = count * 8;
            floats[f] = x;
            floats[f + 1] = y;
            floats[f + 2] = z;
            floats[f + 3] = u;
            floats[f + 4] = v;
            floats[f + 5] = normalX;
            floats[f + 6] = normalY;
            floats[f + 7] = normalZ;
            ints[count * 3] = color;
            ints[count * 3 + 1] = overlay;
            ints[count * 3 + 2] = light;
            if (++count < 4) {
                return;
            }
            count = 0;
            quad();
        }

        /** A whole face is in {@link #floats} and {@link #ints}. */
        abstract void quad();

        void reset() {
            count = 0;
        }

        /** Whether any of the face is glass (so it's drawn with the glass, after the weather). */
        boolean isGlassFace(CarGlass glass) {
            return glassShare(glass) > 0.0F;
        }

        /** Whether the face is a pane: mostly glass, not a panel with a pane's seal on it. */
        boolean isPane(CarGlass glass) {
            return glassShare(glass) > 0.5F;
        }

        float glassShare(CarGlass glass) {
            float u0 = floats[3];
            float u1 = floats[3];
            float v0 = floats[4];
            float v1 = floats[4];
            for (int i = 1; i < 4; i++) {
                u0 = Math.min(u0, floats[i * 8 + 3]);
                u1 = Math.max(u1, floats[i * 8 + 3]);
                v0 = Math.min(v0, floats[i * 8 + 4]);
                v1 = Math.max(v1, floats[i * 8 + 4]);
            }
            return glass.glassShare(u0, v0, u1, v1);
        }

        // Models only send whole vertices; anything else is ignored.
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
            return this;
        }
    }

    /** The size of the pieces a dented panel is bent in, in blocks; and on a car that's being worked on. */
    private static final float PIECE = 3.0F / 16.0F;
    private static final float FINE_PIECE = 1.6F / 16.0F;
    private static final float LEANS = 2.2F;

    /** Bends each face by the dents on its way to the target, and leaves out (or holds back, or darkens) what its mode says. */
    private final class Bend extends QuadCollector {
        private VertexConsumer target;
        private int mode;
        final Quads held = new Quads();
        private final Vector3f scratch = new Vector3f();
        private final Vector3f shift = new Vector3f();
        /** The face's middle in the model's frame, before it's bent. */
        final Vector3f centre = new Vector3f();
        private final Vector3f normal = new Vector3f();
        private final Vector3f[] corners = {new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};
        private final float[] piece = new float[32];
        /** The corners of what's just been handed on, in the model's frame, before they were bent. */
        final Vector3f[] before = {new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};
        private final Vector3f bent = new Vector3f();

        Bend to(VertexConsumer target, int mode) {
            this.target = target;
            this.mode = mode;
            if (mode == LAMPS_LIT) {
                held.count = 0;
            }
            reset();
            return this;
        }

        @Override
        void quad() {
            if (standsClear && damage.roof() == 0.0F) {
                if (target != sorter) { // (nor is it scraped)
                    emit();
                }
                return;
            }
            centre.set(0.0F);
            float moved = 0.0F;
            boolean inDent = false;
            for (int i = 0; i < 4; i++) {
                int f = i * 8;
                Vector3f corner = toModel.transformPosition(floats[f], floats[f + 1], floats[f + 2], corners[i]);
                centre.add(corner);
                displacement(corner.x, corner.y, corner.z, shift);
                moved = Math.max(moved, shift.lengthSquared());
                inDent |= isInDent(corner); // (a dent can be in the middle of a panel, with its corners straight)
                before[i].set(corner);
                scratch.set(corner).add(shift);
                modelPose.transformPosition(scratch);
                floats[f] = scratch.x;
                floats[f + 1] = scratch.y;
                floats[f + 2] = scratch.z;
            }
            centre.div(4.0F);
            switch (mode) {
                case SOLID -> {
                    if (damage.windows() != 0 && isPane(glass)) {
                        toModel.transformDirection(floats[5], floats[6], floats[7], normal);
                        int window = windowFacing(normal.normalize());
                        if (window >= 0 && damage.window(window) == CarDamage.SHATTERED) {
                            return; // gone: only its shards are drawn (see drawOverlays)
                        }
                    }
                }
                case LAMPS_LIT -> {
                    if (damage.lightBroken(lampAt(centre.x, centre.z))) {
                        held.add(floats, ints);
                        return;
                    }
                }
                case LAMPS_OFF -> {
                    if (damage.lightBroken(lampAt(centre.x, centre.z))) {
                        for (int i = 0; i < 4; i++) {
                            ints[i * 3] = darker(ints[i * 3]);
                        }
                    }
                }
                case SIGNAL -> {
                    if (damage.lightBroken(lampAt(centre.x, centre.z))) {
                        return;
                    }
                }
                default -> {
                }
            }
            int across = moved == 0.0F && !inDent ? 1 : pieces(0, 1, 3, 2);
            int down = moved == 0.0F && !inDent ? 1 : pieces(1, 2, 0, 3);
            if (across * down > 1 && !isGlassFace(glass)) {
                inPieces(across, down);
                return;
            }
            emit();
        }

        private void emit() {
            for (int i = 0; i < 4; i++) {
                int f = i * 8;
                int n = i * 3;
                target.addVertex(floats[f], floats[f + 1], floats[f + 2], ints[n], floats[f + 3], floats[f + 4], ints[n + 1], ints[n + 2],
                        floats[f + 5], floats[f + 6], floats[f + 7]);
            }
        }

        /** How many pieces to bend a face in along its sides a-b and c-d. */
        private int pieces(int a, int b, int c, int d) {
            return Math.max(1, Mth.ceil(Math.max(corners[a].distance(corners[b]), corners[c].distance(corners[d])) / (fine ? FINE_PIECE : PIECE) - 0.01F));
        }

        /**
         * A big dented panel, bent piece by piece: moved only at its corners it would stay flat, and the lettering and
         * stripes lying on it, which have corners of their own, would sink into it.
         */
        private void inPieces(int across, int down) {
            Vector3f whole = new Vector3f(centre);
            for (int i = 0; i < across; i++) {
                for (int j = 0; j < down; j++) {
                    centre.set(0.0F);
                    for (int k = 0; k < 4; k++) {
                        float s = (float) (i + (k == 1 || k == 2 ? 1 : 0)) / across;
                        float t = (float) (j + (k >= 2 ? 1 : 0)) / down;
                        float w0 = (1.0F - s) * (1.0F - t);
                        float w1 = s * (1.0F - t);
                        float w2 = s * t;
                        float w3 = (1.0F - s) * t;
                        scratch.set(corners[0]).mul(w0);
                        scratch.add(corners[1].x * w1, corners[1].y * w1, corners[1].z * w1);
                        scratch.add(corners[2].x * w2, corners[2].y * w2, corners[2].z * w2);
                        scratch.add(corners[3].x * w3, corners[3].y * w3, corners[3].z * w3);
                        int f = k * 8;
                        before[k].set(scratch);
                        displacement(scratch.x, scratch.y, scratch.z, shift);
                        scratch.add(shift);
                        modelPose.transformPosition(scratch);
                        piece[f] = scratch.x;
                        piece[f + 1] = scratch.y;
                        piece[f + 2] = scratch.z;
                        piece[f + 3] = floats[3] * w0 + floats[11] * w1 + floats[19] * w2 + floats[27] * w3;
                        piece[f + 4] = floats[4] * w0 + floats[12] * w1 + floats[20] * w2 + floats[28] * w3;
                        centre.add(corners[0].x * w0 + corners[1].x * w1 + corners[2].x * w2 + corners[3].x * w3,
                                corners[0].y * w0 + corners[1].y * w1 + corners[2].y * w2 + corners[3].y * w3,
                                corners[0].z * w0 + corners[1].z * w1 + corners[2].z * w2 + corners[3].z * w3);
                    }
                    centre.div(4.0F); // scraped by where this piece is
                    lean();
                    for (int k = 0; k < 4; k++) {
                        int f = k * 8;
                        target.addVertex(piece[f], piece[f + 1], piece[f + 2], ints[0], piece[f + 3], piece[f + 4], ints[1], ints[2], bent.x, bent.y, bent.z);
                    }
                }
            }
            centre.set(whole);
        }

        /** Works out which way the piece looks now that it's bent, so the light falls on it that way: that's what shows up a panel that isn't quite straight. */
        private void lean() {
            float ax = piece[16] - piece[0];
            float ay = piece[17] - piece[1];
            float az = piece[18] - piece[2];
            float bx = piece[24] - piece[8];
            float by = piece[25] - piece[9];
            float bz = piece[26] - piece[10];
            bent.set(ay * bz - az * by, az * bx - ax * bz, ax * by - ay * bx);
            float size = bent.length();
            if (size < 1.0E-9F) {
                bent.set(floats[5], floats[6], floats[7]);
                return;
            }
            bent.div(bent.dot(floats[5], floats[6], floats[7]) < 0.0F ? -size : size);
            // (More than it really does: on a car this small, a hand's depth of dent would hardly show.)
            bent.mul(LEANS).sub(floats[5] * (LEANS - 1.0F), floats[6] * (LEANS - 1.0F), floats[7] * (LEANS - 1.0F)).normalize();
        }
    }

    /** Files the (bent) faces of the body under their scrape stage, and the broken windows' glass under cracked or shattered. */
    private final class Sorter extends QuadCollector {
        final Quads[] scraped = new Quads[STAGES + 1];
        final Quads[] scrapedLate = new Quads[STAGES + 1];
        /** Bare metal, filler, and cracks, each corner as see-through as there's little of it there; and the same for faces drawn with the glass. */
        final Quads[] shop = {new Quads(), new Quads(), new Quads()};
        final Quads[] shopLate = {new Quads(), new Quads(), new Quads()};
        final PaneQuads cracked = new PaneQuads();
        final PaneQuads shattered = new PaneQuads();
        /** A face being drawn with a pane texture across it. */
        final float[] paneUv = new float[32];
        private final Vector3f centre = new Vector3f();
        private final Vector3f normal = new Vector3f();

        Sorter() {
            for (int i = 0; i <= STAGES; i++) {
                scraped[i] = new Quads();
                scrapedLate[i] = new Quads();
            }
        }

        void start() {
            reset();
            for (int i = 0; i <= STAGES; i++) {
                scraped[i].count = 0;
                scrapedLate[i].count = 0;
            }
            for (int i = 0; i < SHOP; i++) {
                shop[i].count = 0;
                shopLate[i].count = 0;
            }
            cracked.count = 0;
            shattered.count = 0;
        }

        @Override
        void quad() {
            // Where the face was before it was bent (the bend hands each face on as it works it out).
            centre.set(bend.centre);
            toModel.transformDirection(bend.floats[5], bend.floats[6], bend.floats[7], normal);
            normal.normalize();
            boolean paintwork = ints[0] == PAINTWORK;
            for (int i = 0; i < 4; i++) {
                ints[i * 3] = 0xFFFFFFFF;
            }
            if (isPane(glass)) {
                int window = windowFacing(normal);
                int state = window < 0 ? CarDamage.WHOLE : damage.window(window);
                if (state != CarDamage.WHOLE) {
                    PaneQuads to = state == CarDamage.CRACKED ? cracked : shattered;
                    if (to.count >= to.window.length) {
                        to.window = Arrays.copyOf(to.window, to.window.length * 2);
                        to.across = Arrays.copyOf(to.across, to.across.length * 2);
                    }
                    to.window[to.count] = window;
                    for (int i = 0; i < 4; i++) {
                        to.across[to.count * 8 + i * 2] = along(window, bend.before[i]);
                        to.across[to.count * 8 + i * 2 + 1] = 1.501F - bend.before[i].y;
                    }
                    to.add(floats, ints);
                }
                return;
            }
            float how = scraped(centre.z * frontSign, centre.x * leftSign, 1.501F - centre.y, normal);
            int stage = Math.min(STAGES, (int) Math.ceil(how * STAGES - 0.25F));
            if (stage > 0) {
                // A panel with a pane's seal on it is drawn with the glass, so its scrapes wait with it.
                (isGlassFace(glass) ? scrapedLate : scraped)[stage].add(floats, ints);
            }
            if (paintwork) {
                shop();
            }
        }

        private void shop() {
            for (int what = 0; what < SHOP; what++) {
                boolean[] sides = what == CRACKS ? split : worked;
                float[] values = what == CRACKS ? torn : what == 0 ? bare : filled;
                if (!CarWreck.any(sides)) {
                    continue;
                }
                boolean any = false;
                int spot = -2;
                for (int i = 0; i < 4; i++) {
                    // (Filler stops short of where the paint does: there's a ring of metal round it.)
                    int alpha = (int) (255.0F * patch(sides, values, bend.before[i], normal, what == 0 ? 1.2F : what == 1 ? 0.85F : 1.35F));
                    any |= alpha > 0;
                    spot = alpha > 0 && spot == -2 ? nearest(sides, values, centre) : spot;
                    float dusty = what != 1 || alpha == 0 ? 0.0F : Math.min(1.0F, patch(sides, dust, bend.before[i], normal, 1.4F));
                    int color = what == 1 ? spot >= 0 && cloth[spot] ? net.minecraft.util.FastColor.ARGB32.lerp(dusty, 0xFFC79A3E, 0xFFE2CFA0) & 0xFFFFFF
                            : (int) Mth.lerp(dusty, 214.0F, 233.0F) << 16 | (int) Mth.lerp(dusty, 138.0F, 188.0F) << 8 | (int) Mth.lerp(dusty, 128.0F, 176.0F)
                            : spot >= 0 ? under[spot] : 0xFFFFFF;
                    ints[i * 3] = alpha << 24 | color;
                }
                if (any) {
                    (isGlassFace(glass) ? shopLate : shop)[what].add(floats, ints);
                }
            }
        }
    }

    /** Finds the panes of glass in whatever's drawn into it. */
    private final class PaneFinder extends QuadCollector {
        private final WindowPanes found;
        private final Vector3f corner = new Vector3f();
        private final Vector3f normal = new Vector3f();

        PaneFinder(WindowPanes found) {
            this.found = found;
        }

        @Override
        void quad() {
            int window = isPane(glass) ? windowFacing(toModel.transformDirection(floats[5], floats[6], floats[7], normal).normalize()) : -1;
            if (window < 0) {
                return;
            }
            float s0 = Float.MAX_VALUE;
            float s1 = -Float.MAX_VALUE;
            float h0 = Float.MAX_VALUE;
            float h1 = -Float.MAX_VALUE;
            float foot = 0.0F;
            float head = 0.0F;
            for (int i = 0; i < 4; i++) {
                toModel.transformPosition(floats[i * 8], floats[i * 8 + 1], floats[i * 8 + 2], corner);
                foot = 1.501F - corner.y < h0 ? Math.abs(corner.x) : foot;
                head = 1.501F - corner.y > h1 ? Math.abs(corner.x) : head;
                float s = along(window, corner);
                s0 = Math.min(s0, s);
                s1 = Math.max(s1, s);
                h0 = Math.min(h0, 1.501F - corner.y);
                h1 = Math.max(h1, 1.501F - corner.y);
            }
            found.add(window, s0, s1, h0, h1, foot, head, Math.abs(normal.y));
        }
    }

    private static class Sink implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            return this;
        }

        @Override
        public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float normalX, float normalY,
                              float normalZ) {
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
            return this;
        }
    }
}
