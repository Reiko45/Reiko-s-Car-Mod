package com.reiko.cars.bikeparts;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.glass.Bits;
import com.reiko.cars.glass.ShareCode;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Something for a motorcycle that's all numbers, one for each {@link Dial} there is: a fairing ({@link FairingDesign}), a tail ({@link TailDesign}) or a saddle
 * ({@link SaddleDesign}). There are rows of dots on each to pull about, as there are on a gas tank.
 */
public abstract sealed class ShapedDesign implements BikePartDesign permits FairingDesign, TailDesign, SaddleDesign {
    /** What a code to share starts with, for all of them. */
    public static final String MARK = "RKA1-";
    /** What the dots of the first line, the second and the third are colored, to tell them apart. */
    static final int ONE = 0xFFFFC83D;
    static final int TWO = 0xFF6EC6FF;
    static final int THREE = 0xFF9BE07A;
    /** The dots are set in eighths of the model's pixels. */
    public static final float EIGHTH = 0.125F;

    private final int[] set;
    private final String code;

    protected ShapedDesign(int[] set) {
        this.set = set;
        Bits bits = new Bits();
        for (Dial dial : dials()) {
            bits.put(set[dial.index] - dial.least, dial.bits());
        }
        this.code = letter() + Base64.getUrlEncoder().withoutPadding().encodeToString(bits.bytes());
    }

    /** All there is to set about it. */
    public abstract List<Dial> dials();

    /** The rows of dots there are on it as it is now. */
    public abstract List<Dial.Line> lines();

    /** How many dots there are on each of those to take hold of. */
    public int stations() {
        return lines().getFirst().dots().size();
    }

    /** What there is to pick on the bench's screen, a page at a time. */
    public abstract List<List<Dial>> pages();

    /** What the pages are called: the ends of language keys. */
    public abstract List<String> pageNames();

    /** What its {@link #code} starts with. */
    protected abstract String letter();

    protected abstract ShapedDesign make(int[] set);

    /** Puts right whatever can't go with the rest of it. */
    protected abstract void settle(int[] set);

    /** Ones to start from. */
    public abstract List<? extends Ready> ready();

    /** One to start from, and what that's called. */
    public interface Ready {
        ShapedDesign design();

        Component displayName();
    }

    public final int get(Dial dial) {
        return set[dial.index];
    }

    protected final <E extends Enum<E>> E get(Dial dial, E[] all) {
        return all[get(dial)];
    }

    /** A color that's been picked, as red, green and blue. */
    public final int color(Dial dial) {
        return DashColor.values()[get(dial)].rgb;
    }

    /** The dots of {@code line}, in pixels. */
    final float[] line(Dial.Line line) {
        float[] out = new float[line.dots().size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = get(line.at(i)) * EIGHTH;
        }
        return out;
    }

    /** The same with {@code dial} at {@code to}, or as near as it can be. */
    public final ShapedDesign with(Dial dial, int to) {
        int value = Math.clamp(to, dial.least, dial.most);
        if (value == get(dial)) {
            return this;
        }
        int[] out = set.clone();
        out[dial.index] = value;
        settle(out);
        return java.util.Arrays.equals(out, set) ? this : make(out);
    }

    /** All of {@code line} moved over by {@code by}. */
    public final ShapedDesign moved(Dial.Line line, int by) {
        int[] out = set.clone();
        for (Dial dot : line.dots()) {
            out[dot.index] = Math.clamp(out[dot.index] + by, dot.least, dot.most);
        }
        settle(out);
        return java.util.Arrays.equals(out, set) ? this : make(out);
    }

    /** What {@code dials} are all at before anybody's touched them. */
    static int[] usual(List<Dial> dials) {
        return dials.stream().mapToInt(dial -> dial.usual).toArray();
    }

    /** Whether it's {@code other} but for its colors: the same shape. */
    public final boolean isLike(ShapedDesign other) {
        return other.getClass() == getClass() && dials().stream().allMatch(dial -> dial.kind != Dial.Kind.DOT || get(dial) == other.get(dial));
    }

    // ---- as text ----

    @Override
    public final String code() {
        return code;
    }

    /** What {@code code} sets {@code dials} to, or null if it isn't right. */
    @Nullable
    static int[] read(String letter, List<Dial> dials, String code) {
        if (!code.startsWith(letter) || code.length() > 120) {
            return null;
        }
        byte[] bytes;
        try {
            bytes = Base64.getUrlDecoder().decode(code.substring(letter.length()));
        } catch (IllegalArgumentException e) {
            return null;
        }
        Bits bits = new Bits(bytes, 0);
        int[] out = new int[dials.size()];
        for (Dial dial : dials) {
            out[dial.index] = dial.least + bits.get(dial.bits());
            if (out[dial.index] > dial.most) {
                return null;
            }
        }
        return bits.isShort() || bits.next() != bytes.length ? null : out;
    }

    /** {@code design}, if there's nothing about it that can't be, and {@code code} is how it'd be written. */
    @Nullable
    static <T extends ShapedDesign> T checked(@Nullable T design, String code) {
        if (design == null || !design.code().equals(code)) {
            return null;
        }
        int[] now = ((ShapedDesign) design).set.clone();
        design.settle(now);
        return java.util.Arrays.equals(now, ((ShapedDesign) design).set) ? design : null;
    }

    @Override
    public final String share() {
        return ShareCode.of(MARK, code);
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static ShapedDesign shared(String text) {
        String code = ShareCode.read(MARK, text);
        return code == null ? null : read(code);
    }

    /** The one {@code code} is of, whichever sort that is, or null if it isn't one. */
    @Nullable
    public static ShapedDesign read(String code) {
        return code.startsWith(FairingDesign.LETTER) ? FairingDesign.of(code) : code.startsWith(TailDesign.LETTER) ? TailDesign.of(code) : code.startsWith(SaddleDesign.LETTER) ? SaddleDesign.of(code) : null;
    }

    /** Whether {@code code}'s of one of these. */
    public static boolean isOne(String code) {
        return code.startsWith(FairingDesign.LETTER) || code.startsWith(TailDesign.LETTER) || code.startsWith(SaddleDesign.LETTER);
    }

    // ---- what it comes to ----

    /** What it weighs, in kilograms; and what it does to how a motorcycle turns, goes through the air, goes over rough ground and keeps cool, as shares. */
    public abstract float mass();

    public abstract float turn();

    public abstract float drag();

    public float rough() {
        return 0.0F;
    }

    public float cool() {
        return 0.0F;
    }

    protected static float thousandths(float of) {
        return Math.round(of * 1000.0F) / 1000.0F;
    }

    protected static void put(Map<String, Float> stats, String name, float much) {
        if (much != 0.0F) {
            stats.put(name, much);
        }
    }

    /** {@code plain}, with these for its numbers. */
    protected final CustomPart on(CustomPart plain, float worth, Map<String, Float> stats, @Nullable com.reiko.cars.interior.Upholstery cover) {
        put(stats, "bike", 1.0F);
        put(stats, "turn", turn());
        put(stats, "drag", drag());
        put(stats, "rough", rough());
        put(stats, "cool", cool());
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass(), List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), cover, this);
    }

    @Override
    public final boolean equals(Object other) {
        return this == other || other instanceof ShapedDesign design && code.equals(design.code);
    }

    @Override
    public final int hashCode() {
        return code.hashCode();
    }

    @Override
    public final String toString() {
        return code;
    }
}
