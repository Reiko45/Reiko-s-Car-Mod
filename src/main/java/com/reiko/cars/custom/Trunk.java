package com.reiko.cars.custom;

import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.speaker.BoxChoice;
import com.reiko.cars.speaker.BoxDesign;
import com.reiko.cars.speaker.BoxShapes;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.Nullable;

/**
 * How much room there really is in the back of a car: what's between the seats, the wheel arches, the lid and the tail, measured off the shape of the body that's on it,
 * a couple of centimeters at a time. It's for speaker boxes of people's own, which can be any size, and for finding somewhere else for an amplifier that's in the way of one.
 * Lengths are the layout's pixels.
 */
public final class Trunk {
    /** How big each of the little blocks it's measured in is: two centimeters. */
    public static final float CELL = 0.32F;
    /** How far out from the middle, how far up from a little under its floor, and how far from front to back it's looked at, in those. */
    private static final int OUT = 44;
    private static final int UP = 84;
    private static final int LONG = 96;
    /** How far under the floor that starts; and how far up off it a box can stand, on whatever bump there is. */
    private static final int UNDER = 2;
    private static final int RAISED = 12;
    /** How many layers a box that isn't as deep at the top is looked at in. */
    private static final int LAYERS = 4;

    private static final Map<FrameKind, Map<String, Trunk>> ALL = new WeakHashMap<>();

    /** Where something stands: how high its foot is, and how far back its front. */
    public record Spot(float y, float z) {
    }

    /** Where an amplifier goes: which of its shapes that is, and where. */
    public record Mount(String model, float x, float y, float z) {
    }

    /** What stands somewhere, as how far out, up and back it goes, from and to: for finding out what's in the way of what. */
    public record Block(float x0, float y0, float z0, float x1, float y1, float z1) {
        boolean meets(Block other) {
            float near = 0.08F; // (touching's fine)
            return x0 < other.x1 - near && x1 > other.x0 + near && y0 < other.y1 - near && y1 > other.y0 + near && z0 < other.z1 - near && z1 > other.z0 + near;
        }
    }

    /** Where the first block of all is: how high up, and how far back. */
    private final float bottom;
    private final float front;
    /** How far along there's any trunk at all, in blocks. */
    private final int length;
    private final int height;
    private final int width;
    /** How many blocks there's something in, of all those further in, lower and further forward than each. */
    private final int[] full;
    /** The same, but for what doesn't move when the trunk's opened. */
    private final int[] fixed;
    private final Map<Long, Spot> found = new ConcurrentHashMap<>();
    private static final Spot NOWHERE = new Spot(Float.NaN, Float.NaN);

    private Trunk(FrameKind frame, CustomPart rear, Place home) {
        this.bottom = home.y() - UNDER * CELL;
        // (Whatever's in front of the bulkhead's for people.)
        this.front = Math.max(frame.bulkhead + 0.2F, home.z() - 34 * CELL);
        this.length = Math.clamp((int) ((frame.tail - 0.4F - front) / CELL), 1, LONG);
        this.height = Math.clamp((int) ((Math.max(frame.eave(), frame.roof) - 0.6F - bottom) / CELL), 1, UP);
        this.width = Math.clamp((int) ((frame.width - 0.7F) / CELL), 1, OUT);
        boolean[] in = new boolean[OUT * UP * LONG];
        boolean[] still = new boolean[OUT * UP * LONG];
        for (Place place : frame.places(PartSlot.REAR_BODY.id())) {
            fill(place.mesh(rear.id()), place, in, still);
        }
        this.full = sums(in);
        this.fixed = sums(still);
    }

    /** What there is behind {@code build}'s seats; null if there's nowhere there for a speaker box at all. */
    @Nullable
    public static Trunk of(FrameKind frame, Build build) {
        CustomPart rear = build.part(PartSlot.REAR_BODY);
        return rear == null ? null : of(frame, rear);
    }

    @Nullable
    public static Trunk of(FrameKind frame, CustomPart rear) {
        FrameKind back = frame.bodywork == null ? frame : frame.bodywork.rear; // (one that's been cut about still has the trunk that half came with)
        List<Place> places = back.places("subwoofer_" + rear.id());
        if (places.isEmpty() || back.places(PartSlot.REAR_BODY.id()).isEmpty()) {
            return null;
        }
        synchronized (ALL) {
            return ALL.computeIfAbsent(back, key -> new ConcurrentHashMap<>()).computeIfAbsent(rear.id(), key -> new Trunk(back, rear, places.getFirst()));
        }
    }

    /** Whether there's anywhere for a speaker box in the back of a {@code frame} with {@code rear} on it. (That's quicker to say than how big it is.) */
    public static boolean isThere(FrameKind frame, CustomPart rear) {
        FrameKind back = frame.bodywork == null ? frame : frame.bodywork.rear;
        return !back.places("subwoofer_" + rear.id()).isEmpty() && !back.places(PartSlot.REAR_BODY.id()).isEmpty();
    }

    /** Where {@code design} is in the drawing of {@code build}'s trunk, or null if it won't go in. */
    @Nullable
    public static Spot spot(FrameKind frame, Build build, BoxDesign design) {
        Trunk trunk = of(frame, build);
        return trunk == null ? null : trunk.fit(design, lowered(frame));
    }

    /** Whether there's still room in there for the amplifier {@code build} has, or for a little one if it has none. */
    public static boolean leavesRoom(FrameKind frame, Build build, BoxDesign design) {
        CustomPart amp = build.part(PartSlot.AMPLIFIER);
        return amplifier(frame, build, design, amp == null ? CustomParts.get("amp_small") : amp) != null;
    }

    /** Marks every block there's any of {@code mesh} in. */
    private void fill(PartMesh mesh, Place place, boolean[] in, boolean[] still) {
        float flip = place.mirrored() != place.turned() ? -1.0F : 1.0F;
        float turn = place.turned() ? -1.0F : 1.0F;
        float[] at = new float[12];
        for (int face = 0; face < mesh.faces; face++) {
            float low = Float.MAX_VALUE;
            float high = -Float.MAX_VALUE;
            float back = -Float.MAX_VALUE;
            for (int i = 0; i < 4; i++) {
                at[i * 3] = place.x() + mesh.corners[face * 12 + i * 3] * flip;
                at[i * 3 + 1] = place.y() + mesh.corners[face * 12 + i * 3 + 1];
                at[i * 3 + 2] = place.z() + mesh.corners[face * 12 + i * 3 + 2] * turn;
                low = Math.min(low, at[i * 3 + 1]);
                high = Math.max(high, at[i * 3 + 1]);
                back = Math.max(back, at[i * 3 + 2]);
            }
            if (high < bottom || low > bottom + UP * CELL || back < front) {
                continue;
            }
            boolean opens = mesh.leaf(face) != 0;
            // (Its two triangles, each as a lot of points close enough together to miss nothing.)
            for (int half = 0; half < 2; half++) {
                int b = half == 0 ? 3 : 6;
                int c = half == 0 ? 6 : 9;
                float longest = Math.max(Math.max(apart(at, 0, b), apart(at, 0, c)), apart(at, b, c));
                int n = Math.max(1, (int) Math.ceil(longest / (CELL * 0.8F)));
                for (int i = 0; i <= n; i++) {
                    for (int k = 0; k + i <= n; k++) {
                        float u = (float) i / n;
                        float v = (float) k / n;
                        int x = (int) (Math.abs(at[0] + (at[b] - at[0]) * u + (at[c] - at[0]) * v) / CELL);
                        int y = (int) Math.floor((at[1] + (at[b + 1] - at[1]) * u + (at[c + 1] - at[1]) * v - bottom) / CELL);
                        int z = (int) Math.floor((at[2] + (at[b + 2] - at[2]) * u + (at[c + 2] - at[2]) * v - front) / CELL);
                        if (x < OUT && y >= 0 && y < UP && z >= 0 && z < LONG) {
                            int cell = (x * UP + y) * LONG + z;
                            in[cell] = true;
                            still[cell] |= !opens;
                        }
                    }
                }
            }
        }
    }

    private static float apart(float[] at, int a, int b) {
        float x = at[a] - at[b];
        float y = at[a + 1] - at[b + 1];
        float z = at[a + 2] - at[b + 2];
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    private static int at(int x, int y, int z) {
        return (x * (UP + 1) + y) * (LONG + 1) + z;
    }

    private static int[] sums(boolean[] in) {
        int[] out = new int[(OUT + 1) * (UP + 1) * (LONG + 1)];
        for (int x = 0; x < OUT; x++) {
            for (int y = 0; y < UP; y++) {
                int row = 0;
                for (int z = 0; z < LONG; z++) {
                    row += in[(x * UP + y) * LONG + z] ? 1 : 0;
                    out[at(x + 1, y + 1, z + 1)] = row + out[at(x, y + 1, z + 1)] + out[at(x + 1, y, z + 1)] - out[at(x, y, z + 1)];
                }
            }
        }
        return out;
    }

    /** Whether there's nothing in any of the blocks from one corner up to the other, on both sides of the middle alike. */
    private static boolean isClear(int[] sums, int x0, int y0, int z0, int x1, int y1, int z1) {
        return sums[at(x1, y1, z1)] - sums[at(x0, y1, z1)] - sums[at(x1, y0, z1)] - sums[at(x1, y1, z0)] + sums[at(x0, y0, z1)] + sums[at(x0, y1, z0)] + sums[at(x1, y0, z0)]
                - sums[at(x0, y0, z0)] == 0;
    }

    /** How many blocks {@code pixels} is, near enough. */
    private static int cells(float pixels) {
        return Math.max(1, (int) Math.ceil(pixels / CELL - 0.3F));
    }

    /**
     * Where a box that's {@code wide}, {@code tall} and {@code deep} goes, or null if it won't fit: standing as low as it can, and then as far back.
     * It may be {@code slant} less deep at the top than at its foot, by leaning in from the back.
     */
    @Nullable
    public Spot fit(float wide, float tall, float deep, float slant) {
        int x = cells(wide / 2.0F);
        int y = cells(tall);
        int z = cells(deep);
        int less = Math.max(0, (int) (slant / CELL));
        if (x > width || z > length || y > height) {
            return null;
        }
        Spot out = found.computeIfAbsent(((long) x << 40) + ((long) y << 26) + ((long) z << 12) + less, key -> {
            for (int up = UNDER; up <= UNDER + RAISED && up + y <= height; up++) {
                for (int back = length; back >= z; back--) {
                    if (isFree(x, up, y, back, z, less)) {
                        return new Spot(bottom + up * CELL, front + back * CELL - deep);
                    }
                }
            }
            return NOWHERE;
        });
        if (found.size() > 4000) {
            found.clear();
        }
        return out == NOWHERE ? null : out;
    }

    private boolean isFree(int x, int up, int tall, int back, int deep, int less) {
        if (less == 0) {
            return isClear(full, 0, up, back - deep, x, up + tall, back);
        }
        for (int i = 0; i < LAYERS; i++) {
            if (!isClear(full, 0, up + tall * i / LAYERS, back - deep, x, up + tall * (i + 1) / LAYERS, Math.max(back - deep + 1, back - less * i / LAYERS))) {
                return false;
            }
        }
        return true;
    }

    /** The same for {@code design}, on a car whose roof's been brought down {@code lowered}. */
    @Nullable
    public Spot fit(BoxDesign design, int lowered) {
        Spot spot = fit(design.wide(), design.tall(), design.deep(), design.slant());
        return spot != null && lowered > 0 && spot.y + design.tall() > bottom + height * CELL - lowered - 0.4F ? null : spot;
    }

    /** What {@code design} takes up at {@code spot}. */
    private static Block block(BoxDesign design, Spot spot) {
        return new Block(-design.wide() / 2.0F, spot.y, spot.z, design.wide() / 2.0F, spot.y + design.tall(), spot.z + design.deep());
    }

    private static Block block(PartMesh mesh, float x, float y, float z) {
        return new Block(x + mesh.min[0], y + mesh.min[1], z + mesh.min[2], x + mesh.max[0], y + mesh.max[1], z + mesh.max[2]);
    }

    /** How far the roof of the car {@code frame}'s for has come down over its trunk, in pixels. */
    static int lowered(FrameKind frame) {
        return frame.bodywork == null ? 0 : frame.form.rearChop();
    }

    /** How far the trunk of a car that's been cut about is from where it was on the one that half came off. */
    private static float shift(FrameKind frame) {
        return frame.bodywork == null ? 0.0F : frame.bodywork.rearShift;
    }

    @Nullable
    private static Place usual(FrameKind frame, Build build, String slot) {
        FrameKind back = frame.bodywork == null ? frame : frame.bodywork.rear;
        List<Place> places = back.places(slot + "_" + build.part(PartSlot.REAR_BODY).id());
        return places.isEmpty() ? null : places.getFirst();
    }

    /** Where {@code design} stands in the back of {@code build}; or, if there's no room there for it after all, wherever one always does; null if there's no such place. */
    @Nullable
    static Place place(FrameKind frame, Build build, BoxDesign design) {
        Trunk trunk = of(frame, build);
        Spot spot = trunk == null ? null : trunk.fit(design, lowered(frame));
        Place usual = trunk == null ? null : usual(frame, build, PartSlot.SUBWOOFER.id());
        return usual == null ? null : spot == null ? new Place(BoxShapes.MODEL, 0.0F, usual.y(), usual.z() + shift(frame), false, false) : new Place(BoxShapes.MODEL, 0.0F, spot.y, spot.z + shift(frame), false, false);
    }

    /** Where {@code amp} goes beside that, or null if there's no room left for one. */
    @Nullable
    static Place amplifier(FrameKind frame, Build build, BoxDesign design, CustomPart amp) {
        Trunk trunk = of(frame, build);
        Mount mount = trunk == null ? null : trunk.beside(design, lowered(frame), amp, usual(frame, build, PartSlot.AMPLIFIER.id()));
        return mount == null ? null : new Place(mount.model, mount.x, mount.y, mount.z + shift(frame), false, false);
    }

    /** Whether there's still room for {@code pumps} with {@code design} in there. */
    static boolean pumpsFit(FrameKind frame, Build build, BoxDesign design, CustomPart pumps) {
        Trunk trunk = of(frame, build);
        FrameKind back = frame.bodywork == null ? frame : frame.bodywork.rear;
        List<Place> places = trunk == null ? List.of() : back.places("pumps_" + build.part(PartSlot.REAR_BODY).id());
        return !places.isEmpty() && trunk.isApart(design, lowered(frame), places, pumps);
    }

    /** The biggest box like {@code like} that goes in the back of {@code build}, with whatever amplifier's in there; null if there's no room for any. */
    @Nullable
    public static BoxDesign biggest(FrameKind frame, Build build, BoxDesign like) {
        Trunk trunk = of(frame, build);
        return trunk == null ? null : trunk.biggest(like, lowered(frame), build.part(PartSlot.AMPLIFIER), usual(frame, build, PartSlot.AMPLIFIER.id()));
    }

    /** The same, but with smaller speakers in it if that's what it takes. */
    @Nullable
    public static BoxDesign fitted(FrameKind frame, Build build, BoxDesign like) {
        BoxDesign out = biggest(frame, build, like);
        for (int size = like.get(BoxChoice.SIZE) - 1; size >= 0 && out != null && !out.isSound(); size--) {
            out = biggest(frame, build, like.with(BoxChoice.SIZE, size));
        }
        return out;
    }

    /** Whether the speaker box somebody built for {@code build} takes up nine tenths of the room there was for one. */
    public static boolean isSnug(FrameKind frame, Build build) {
        BoxDesign box = BoxDesign.on(build);
        BoxDesign most = box == null ? null : biggest(frame, build, box);
        return most != null && size(box) >= size(most) * 0.9;
    }

    private static double size(BoxDesign box) {
        return (double) box.across() * box.high() * box.back();
    }

    /** How far up it can come once the trunk's open, in pixels. */
    static float headroom(FrameKind frame, Build build, BoxDesign design) {
        Trunk trunk = of(frame, build);
        Spot spot = trunk == null ? null : trunk.fit(design, lowered(frame));
        return spot == null ? 99.0F : trunk.headroom(design, spot) - lowered(frame);
    }

    /** Whether {@code design} would go in the back of {@code build}, as that is. */
    public static boolean takes(FrameKind frame, Build build, BoxDesign design) {
        Trunk trunk = of(frame, build);
        return trunk != null && trunk.fit(design, lowered(frame)) != null;
    }

    /** Where {@code amp} goes beside {@code design}: where it always does, if it's not in the way there; or else in front of it, behind it, on top or at its side; null if there's nowhere. */
    @Nullable
    public Mount beside(BoxDesign design, int lowered, CustomPart amp, @Nullable Place usual) {
        Spot spot = fit(design, lowered);
        if (spot == null || usual == null) {
            return usual == null ? null : new Mount(usual.model(), usual.x(), usual.y(), usual.z());
        }
        Block box = block(design, spot);
        if (!block(usual.mesh(amp.id()), usual.x(), usual.y(), usual.z()).meets(box)) {
            return new Mount(usual.model(), usual.x(), usual.y(), usual.z());
        }
        PartMesh mesh = PartMesh.of(amp.id(), "floor");
        float deep = mesh.max[2] - mesh.min[2];
        float half = (mesh.max[0] - mesh.min[0]) / 2.0F;
        float[][] tries = {{0.0F, 0.0F, spot.z - deep - 0.15F}, {0.0F, 0.0F, box.z1 + 0.15F}, {0.0F, design.tall() + 0.02F, spot.z + 0.2F}, {0.0F, design.tall() + 0.02F, spot.z + (design.deep() - design.slant() - deep) / 2.0F},
                {box.x1 + half + 0.15F, 0.0F, spot.z + 0.2F}, {box.x1 + half + 0.15F, 0.0F, box.z1 - deep - 0.2F}};
        for (float[] each : tries) {
            if (each[1] > 0.0F && deep > design.deep() - design.slant()) {
                continue;
            }
            for (int up = 0; up <= (each[1] > 0.0F ? 0 : 6); up++) {
                float y = spot.y + each[1] + up * CELL;
                if (isFree(block(mesh, each[0], y, each[2] - mesh.min[2]))) {
                    return new Mount("floor", each[0], y - mesh.min[1], each[2] - mesh.min[2]);
                }
            }
        }
        return null;
    }

    private boolean isFree(Block block) {
        float near = 0.06F;
        float in = block.x0 < 0.0F ? 0.0F : block.x0;
        int x0 = (int) ((in + near) / CELL);
        int x1 = (int) Math.ceil((block.x1 - near) / CELL);
        int y0 = (int) Math.floor((block.y0 + near - bottom) / CELL);
        int y1 = (int) Math.ceil((block.y1 - near - bottom) / CELL);
        int z0 = (int) Math.floor((block.z0 + near - front) / CELL);
        int z1 = (int) Math.ceil((block.z1 - near - front) / CELL);
        return x1 <= width && y0 >= 0 && y1 <= height && z0 >= 0 && z1 <= length && isClear(full, x0, y0, z0, x1, y1, z1);
    }

    /** Whether {@code other}, wherever it goes, is out of {@code design}'s way. */
    boolean isApart(BoxDesign design, int lowered, List<Place> places, CustomPart other) {
        Spot spot = fit(design, lowered);
        return spot != null && places.stream().noneMatch(place -> block(place.mesh(other.id()), place.x(), place.y(), place.z()).meets(block(design, spot)));
    }

    /** How far up {@code design} can come before it's against something that isn't out of its way with the trunk open, in pixels; plenty, if there's nothing. */
    float headroom(BoxDesign design, Spot spot) {
        int x = Math.min(OUT, cells(design.wide() / 2.0F));
        int z0 = Math.clamp((int) Math.floor((spot.z + 0.1F - front) / CELL), 0, LONG);
        int z1 = Math.clamp((int) Math.ceil((spot.z + design.deep() - 0.1F - front) / CELL), z0, LONG);
        int from = Math.clamp((int) Math.floor((spot.y + design.tall() - bottom) / CELL), 0, UP);
        for (int y = from; y < UP; y++) {
            if (!isClear(fixed, 0, y, z0, x, y + 1, z1)) {
                return Math.max(0.0F, bottom + y * CELL - spot.y - design.tall());
            }
        }
        return 99.0F;
    }

    /**
     * The biggest {@code like} can be made and still go in with {@code amp} beside it: as wide, as tall and as deep as holds the most air. It keeps everything else about it,
     * but its speakers are put wherever they fit best. If there's no room for one that size with those speakers on it, it's the biggest without a thought for them; null if there's no room for any.
     */
    @Nullable
    public BoxDesign biggest(BoxDesign like, int lowered, @Nullable CustomPart amp, @Nullable Place usual) {
        BoxDesign out = biggest(like, lowered, amp, usual, true);
        return out != null ? out : biggest(like, lowered, amp, usual, false);
    }

    @Nullable
    private BoxDesign biggest(BoxDesign like, int lowered, @Nullable CustomPart amp, @Nullable Place usual, boolean sound) {
        float px = BoxDesign.PIXELS * 2.0F; // (to each step of its size, which are two centimeters)
        BoxDesign best = null;
        float most = 0.0F;
        for (int step : new int[] {4, 1}) {
            int[] near = best == null ? null : best.size();
            for (int t = near == null ? 0 : Math.max(0, near[1] - 4); t <= (near == null ? BoxDesign.TALLEST : Math.min(BoxDesign.TALLEST, near[1] + 4)); t += step) {
                for (int d = near == null ? 0 : Math.max(0, near[2] - 4); d <= (near == null ? BoxDesign.DEEPEST : Math.min(BoxDesign.DEEPEST, near[2] + 4)); d += step) {
                    float tall = (BoxDesign.LEAST_TALL + t * 2) * BoxDesign.PIXELS;
                    float deep = (BoxDesign.LEAST_DEEP + d * 2) * BoxDesign.PIXELS;
                    float slant = Math.min(like.slant(), deep - BoxDesign.THINNEST * BoxDesign.PIXELS);
                    if (tall > height * CELL + px || deep > length * CELL + px) {
                        break;
                    }
                    int low = -1;
                    int high = BoxDesign.WIDEST + 1;
                    while (high - low > 1) { // (what's too wide stays too wide)
                        int w = (low + high) / 2;
                        if (fit((BoxDesign.LEAST_WIDE + w * 2) * BoxDesign.PIXELS, tall, deep, slant) != null) {
                            low = w;
                        } else {
                            high = w;
                        }
                    }
                    float air = low < 0 ? 0.0F : (BoxDesign.LEAST_WIDE + low * 2) * tall * (deep - slant / 2.0F);
                    if (air > most) {
                        BoxDesign now = like.sized(low, t, d);
                        if (fit(now, lowered) != null && (amp == null || beside(now, lowered, amp, usual) != null) && (!sound || now.isSound())) {
                            best = now;
                            most = air;
                        }
                    }
                }
            }
            if (best == null) {
                return null;
            }
        }
        return best;
    }

    // ---- for a drawing of it ----

    /** How far the drawing of it goes: how high up it starts and ends, and how far back. */
    public float[] outline() {
        return new float[] {bottom, bottom + height * CELL, front, front + length * CELL};
    }

    public int rows() {
        return height;
    }

    public int columns() {
        return length;
    }

    /** How far out from the middle there's any trunk at all, in blocks. */
    public int reach() {
        return width;
    }

    /** Whether there's anything in the way {@code x} blocks out from the middle, in row {@code y} from the bottom, anywhere from {@code from} back to {@code to} (in pixels). */
    public boolean isSolid(int x, int y, float from, float to) {
        int z0 = Math.clamp((int) Math.floor((from + 0.06F - front) / CELL), 0, length - 1);
        int z1 = Math.clamp((int) Math.ceil((to - 0.06F - front) / CELL), z0 + 1, length);
        return !isClear(full, x, y, z0, x + 1, y + 1, z1);
    }

    /** What an amplifier takes up next to {@code design} in the back of {@code build}: the one it has, or a small one; null if there's no room for it, or for {@code design}. */
    @Nullable
    public static Block amplifier(FrameKind frame, Build build, BoxDesign design) {
        Trunk trunk = of(frame, build);
        CustomPart amp = build.part(PartSlot.AMPLIFIER) == null ? CustomParts.get("amp_small") : build.part(PartSlot.AMPLIFIER);
        Mount mount = trunk == null || trunk.fit(design, lowered(frame)) == null ? null : trunk.beside(design, lowered(frame), amp, usual(frame, build, PartSlot.AMPLIFIER.id()));
        return mount == null ? null : block(PartMesh.of(amp.id(), mount.model), mount.x, mount.y, mount.z);
    }

    /** Whether there's anything in the way in row {@code y} from the bottom, {@code z} from the front, within {@code half} a box's width of the middle. */
    public boolean isSolid(int y, int z, float half) {
        return !isClear(full, 0, y, z, Math.min(OUT, cells(half)), y + 1, z + 1);
    }
}
