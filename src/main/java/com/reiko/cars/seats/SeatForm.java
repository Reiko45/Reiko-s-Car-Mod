package com.reiko.cars.seats;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * How big everything on a seat of somebody's own is, in the model's pixels. Its zero is the hips of whoever's in it, who faces -z. Its back is measured along itself, from
 * down behind them to its top, and how far a thing stands out from it, towards them.
 */
public final class SeatForm {
    /** What a pixel is, about. */
    static final float CENTIMETERS = 6.25F;
    /** Where the back tips: how high, and how far behind the hips. */
    static final float FOOT_Y = -1.2F;
    static final float FOOT_Z = 2.2F;
    /** How far back what's sat on goes, and how far down. */
    static final float BEHIND = 2.4F;
    static final float UNDER = -1.9F;
    /** How high the top of that is, about; and how thick the pan under it is. */
    static final float SEAT_Y = 0.1F;
    static final float PAN = 0.35F;
    /** How thick the frame's tubes are, from the middle out. */
    static final float PIPE = 0.28F;

    private SeatForm() {
    }

    /** (The tallest there is has to stay under the lining of the lowest roof there is, a roadster's.) */
    static float tall(int value) {
        return 9.2F + 0.48F * value;
    }

    public static float tall(SeatDesign design) {
        return tall(design.get(Pick.TALL));
    }

    static float rake(int value) {
        return 8.0F + 2.0F * value;
    }

    /** How far its back leans, in degrees. */
    public static float rake(SeatDesign design) {
        return rake(design.get(Pick.RAKE));
    }

    static float thick(int value) {
        return 1.1F + 0.28F * value;
    }

    static float thick(SeatDesign design) {
        return thick(design.get(Pick.THICK));
    }

    static float ahead(int value) {
        return 4.2F + 0.4F * value;
    }

    /** How far in front of the hips what's sat on goes. */
    static float ahead(SeatDesign design) {
        return ahead(design.get(Pick.LONG));
    }

    private static float half(int value) {
        return 2.9F + 0.115F * value;
    }

    /** What's {@code share} of the way from {@code b} to {@code c}, on a smooth line that comes from {@code a} and goes on to {@code d}. */
    private static float smooth(float a, float b, float c, float d, float share) {
        float t2 = share * share;
        float t3 = t2 * share;
        return 0.5F * (2.0F * b + (c - a) * share + (2.0F * a - 5.0F * b + 4.0F * c - d) * t2 + (3.0F * b - a - 3.0F * c + d) * t3);
    }

    /** How far out the side of the back is, {@code up} the way to its top (0 to 1). */
    public static float half(SeatDesign design, float up) {
        float at = Mth.clamp(up, 0.0F, 1.0F) * (Pick.WIDES - 1);
        int i = Math.min((int) at, Pick.WIDES - 2);
        float[] on = new float[4];
        for (int k = 0; k < 4; k++) {
            on[k] = half(design.get(Pick.wide(Mth.clamp(i - 1 + k, 0, Pick.WIDES - 1))));
        }
        return smooth(on[0], on[1], on[2], on[3], at - i);
    }

    /** How far its sides come forward there. */
    public static float side(SeatDesign design, float up) {
        float low = 0.3F * design.get(Pick.SIDE_LOW);
        float mid = 0.3F * design.get(Pick.SIDE_MID);
        float high = 0.3F * design.get(Pick.SIDE_HIGH);
        float share = up < 0.5F ? Mth.clamp((up - 0.16F) / 0.34F, 0.0F, 1.0F) : Mth.clamp((up - 0.5F) / 0.34F, 0.0F, 1.0F);
        share = share * share * (3.0F - 2.0F * share);
        return (up < 0.5F ? Mth.lerp(share, low, mid) : Mth.lerp(share, mid, high)) * Mth.clamp((1.03F - up) / 0.12F, 0.25F, 1.0F);
    }

    /** How wide its sides are, there and on what's sat on. */
    static float sideWide(SeatDesign design) {
        return 0.75F + 0.22F * design.get(Pick.SIDE_WIDE);
    }

    /** How far the small of the back's filled out. */
    static float lumbar(SeatDesign design, float up) {
        float far = (up - 0.3F) / 0.22F;
        return 0.2F * design.get(Pick.LUMBAR) * (float) Math.exp(-far * far);
    }

    /** How far out what's sat on is, {@code ahead} of the hips. */
    static float lapHalf(SeatDesign design, float ahead) {
        float front = 2.95F + 0.21F * design.get(Pick.LAP_WIDE);
        return Mth.lerp(Mth.clamp((ahead + BEHIND) / (BEHIND + 2.5F), 0.0F, 1.0F), half(design, 0.0F) + 0.1F, front);
    }

    static float lapSide(SeatDesign design) {
        return 0.22F * design.get(Pick.LAP_SIDE);
    }

    /** How high the top of it is there: it's at its front edge that that's up to somebody. */
    static float lapHigh(SeatDesign design, float ahead) {
        float share = Mth.clamp((ahead - 1.0F) / Math.max(1.0F, ahead(design) - 1.0F), 0.0F, 1.0F);
        return SEAT_Y + share * share * (0.3F * design.get(Pick.FRONT) - 0.6F);
    }

    /** Whether there's a pillow of any sort up there. */
    static boolean hasPillow(SeatDesign design) {
        int head = design.get(Pick.HEAD);
        return head != Pick.NO_HEAD && head != Pick.HOOP;
    }

    static float headTall(SeatDesign design) {
        return 1.9F + 0.35F * design.get(Pick.HEAD_TALL);
    }

    static float headHalf(SeatDesign design) {
        return 1.35F + 0.28F * design.get(Pick.HEAD_WIDE);
    }

    /** How thick one that's a roll is, from the middle out. */
    static float rollRound(SeatDesign design) {
        return 0.55F + 0.12F * design.get(Pick.HEAD_TALL);
    }

    /** How far up the back the headrest starts. */
    static float headFoot(SeatDesign design) {
        return switch (design.get(Pick.HEAD)) {
            case Pick.POSTS, Pick.WINGED -> tall(design) + 0.75F;
            case Pick.BUILT_IN -> tall(design) - 0.45F;
            case Pick.ROLL -> tall(design) - 1.6F;
            default -> tall(design) - 0.2F;
        };
    }

    /** How far up the back the holes for a harness are; and how far those are from its middle. */
    static float slotsUp(SeatDesign design) {
        return tall(design) * 0.87F;
    }

    static final float SLOT = 1.35F;

    /** Where a point on the back is: {@code x} to the right, {@code up} it, and {@code out} from it. */
    public static float[] onBack(SeatDesign design, float x, float up, float out) {
        float lean = rake(design) * Mth.DEG_TO_RAD;
        float sin = (float) Math.sin(lean);
        float cos = (float) Math.cos(lean);
        return new float[] {x, FOOT_Y + up * cos + out * sin, FOOT_Z + up * sin - out * cos};
    }

    // ---- what there is to take hold of ----

    /** How far from the middle of a bench the middle of either half of it is, when it's shown by itself. */
    public static final float APART = 5.2F;

    /** What can be pulled about by a dot on it, instead of picked. */
    public static final List<Pick> HANDLES = List.of(Pick.WIDE_0, Pick.WIDE_1, Pick.WIDE_2, Pick.WIDE_3, Pick.WIDE_4, Pick.WIDE_5, Pick.TALL, Pick.RAKE, Pick.THICK, Pick.SIDE_LOW, Pick.SIDE_MID,
            Pick.SIDE_HIGH, Pick.SIDE_WIDE, Pick.LUMBAR, Pick.LONG, Pick.LAP_WIDE, Pick.LAP_SIDE, Pick.FRONT, Pick.HEAD_TALL, Pick.HEAD_WIDE);

    /** Where the dot for {@code pick} is on what {@code design} looks like by itself, or null if there's none on it. */
    @Nullable
    public static float[] handle(SeatDesign design, Pick pick) {
        float thick = thick(design);
        float tall = tall(design);
        // (All of these are on its left, and some go over to the other side after that: on a bench, that's the other half.)
        boolean over = false;
        float[] at;
        switch (pick) {
            case WIDE_0, WIDE_1, WIDE_2, WIDE_3, WIDE_4, WIDE_5 -> {
                float up = (pick.ordinal() - Pick.WIDE_0.ordinal()) / (Pick.WIDES - 1.0F);
                at = onBack(design, -half(design, up), Mth.clamp(up, 0.04F, 0.97F) * tall, Math.min(-thick * 0.5F, side(design, up) * 0.2F - 0.4F));
                over = true;
            }
            case TALL -> at = onBack(design, 0.0F, tall, -thick * 0.5F);
            case RAKE -> at = onBack(design, -half(design, 1.0F) * 0.55F, tall, -thick * 0.5F);
            case THICK -> at = onBack(design, -half(design, 0.66F), tall * 0.66F, -thick);
            case SIDE_LOW, SIDE_MID, SIDE_HIGH -> {
                float up = pick == Pick.SIDE_LOW ? 0.16F : pick == Pick.SIDE_MID ? 0.5F : 0.84F;
                at = onBack(design, -half(design, up) + sideWide(design) * 0.32F, up * tall, side(design, up));
            }
            case SIDE_WIDE -> at = onBack(design, -half(design, 0.33F) + sideWide(design), 0.33F * tall, 0.0F);
            case LUMBAR -> at = onBack(design, 0.0F, 0.3F * tall, lumbar(design, 0.3F));
            case LONG -> at = new float[] {0.0F, lapHigh(design, ahead(design)) - 0.8F, -ahead(design)};
            case FRONT -> at = new float[] {-lapHalf(design, 2.5F) * 0.5F, lapHigh(design, ahead(design)), -ahead(design) + 0.4F};
            case LAP_WIDE -> {
                at = new float[] {-lapHalf(design, ahead(design) * 0.7F), SEAT_Y - 0.6F, -ahead(design) * 0.7F};
                over = true;
            }
            case LAP_SIDE -> at = new float[] {-lapHalf(design, 1.6F) + sideWide(design) * 0.4F, SEAT_Y + lapSide(design), -1.6F};
            case HEAD_TALL, HEAD_WIDE -> {
                if (!design.is(Pick.HEAD)) {
                    return null;
                }
                boolean wide = pick == Pick.HEAD_WIDE;
                float r = rollRound(design);
                at = switch (design.get(Pick.HEAD)) {
                    case Pick.ROLL -> onBack(design, wide ? -headHalf(design) - 0.5F : 0.0F, headFoot(design) + 0.4F + (wide ? 0.0F : r), r * 0.75F);
                    case Pick.HOOP -> onBack(design, wide ? -headHalf(design) : 0.0F, headFoot(design) + (headTall(design) + 0.6F) * (wide ? 0.5F : 1.0F), -thick * 0.45F);
                    default -> onBack(design, wide ? -headHalf(design) : 0.0F, headFoot(design) + headTall(design) * (wide ? 0.5F : 1.0F), -thick * 0.3F);
                };
                over = wide;
            }
            default -> {
                return null;
            }
        }
        at[0] = design.isBench() ? over ? APART - at[0] : at[0] - APART : over ? -at[0] : at[0];
        return at;
    }

    // ---- its outline, for working on it ----

    /** How many places the outline's looked at in: from the middle of its foot, up its right side, over the top and down the other. */
    public static final int ROUND = 64;

    /** The outline of the back, from in front: x and how far up, and which way's out from there, {@link #ROUND} times. */
    public static float[][] outline(SeatDesign design) {
        List<float[]> right = new ArrayList<>();
        float tall = tall(design);
        float corner = 0.7F;
        right.add(new float[] {0.0F, 0.0F});
        right.add(new float[] {half(design, 0.0F) - corner, 0.0F});
        right.add(new float[] {half(design, 0.0F) - corner * 0.3F, corner * 0.3F});
        for (int i = 0; i <= 20; i++) {
            float up = Mth.lerp(i / 20.0F, corner / tall, 1.0F - corner / tall);
            right.add(new float[] {half(design, up), up * tall});
        }
        right.add(new float[] {half(design, 1.0F) - corner * 0.3F, tall - corner * 0.3F});
        right.add(new float[] {half(design, 1.0F) - corner, tall});
        right.add(new float[] {0.0F, tall});
        List<float[]> all = new ArrayList<>(right);
        for (int i = right.size() - 2; i > 0; i--) {
            all.add(new float[] {-right.get(i)[0], right.get(i)[1]});
        }
        // The same all the way round, that far apart.
        float length = 0.0F;
        for (int i = 0; i < all.size(); i++) {
            length += far(all.get(i), all.get((i + 1) % all.size()));
        }
        float[][] out = new float[ROUND][];
        int on = 0;
        float gone = 0.0F;
        for (int i = 0; i < ROUND; i++) {
            float want = length * i / ROUND;
            while (on < all.size() - 1 && gone + far(all.get(on), all.get(on + 1)) < want) {
                gone += far(all.get(on), all.get(on + 1));
                on++;
            }
            float[] a = all.get(on);
            float[] b = all.get((on + 1) % all.size());
            float each = Math.max(1.0E-4F, far(a, b));
            float share = Mth.clamp((want - gone) / each, 0.0F, 1.0F);
            out[i] = new float[] {Mth.lerp(share, a[0], b[0]), Mth.lerp(share, a[1], b[1]), 0.0F, 0.0F};
        }
        for (int i = 0; i < ROUND; i++) {
            float[] a = out[(i + ROUND - 1) % ROUND];
            float[] b = out[(i + 1) % ROUND];
            float each = Math.max(1.0E-4F, far(a, b));
            out[i][2] = (b[1] - a[1]) / each;
            out[i][3] = (a[0] - b[0]) / each;
        }
        return out;
    }

    private static float far(float[] a, float[] b) {
        return (float) Math.hypot(a[0] - b[0], a[1] - b[1]);
    }

    // ---- its frame ----

    /** The hoop round the frame of the back: x and how far up, from its left foot over the top to its right one, that goes as far as {@code inner} on the right if it's a bench's. */
    public static List<float[]> hoop(SeatDesign design, float inner) {
        List<float[]> out = new ArrayList<>();
        float tall = tall(design);
        float in = 0.45F;
        for (int side = -1; side <= 1; side += 2) {
            List<float[]> leg = new ArrayList<>();
            for (int i = 0; i <= 8; i++) {
                float up = i / 8.0F * 0.9F;
                float x = side > 0 && inner > 0.0F ? inner - PIPE : half(design, up) - in;
                leg.add(new float[] {side * x, up * tall});
            }
            float top = side > 0 && inner > 0.0F ? inner - PIPE : half(design, 1.0F) - in;
            leg.add(new float[] {side * (top - 0.2F), tall * 0.965F});
            leg.add(new float[] {side * (top - 0.9F), tall - 0.05F});
            if (side > 0) {
                java.util.Collections.reverse(leg);
            }
            out.addAll(leg);
        }
        return out;
    }

    /** The bars inside that: x and how far up at each end. */
    public static List<float[]> braces(SeatDesign design, float inner) {
        List<float[]> out = new ArrayList<>();
        float tall = tall(design);
        switch (design.get(Pick.BRACE)) {
            case Pick.BAR -> across(out, design, inner, 0.5F);
            case Pick.LADDER -> {
                for (float up : new float[] {0.2F, 0.4F, 0.6F, 0.8F}) {
                    across(out, design, inner, up);
                }
            }
            case Pick.CROSS -> {
                across(out, design, inner, 0.12F);
                float[] low = ends(design, inner, 0.12F);
                float[] high = ends(design, inner, 0.88F);
                out.add(new float[] {low[0], 0.12F * tall, high[1], 0.88F * tall});
                out.add(new float[] {low[1], 0.12F * tall, high[0], 0.88F * tall});
            }
            case Pick.VEE -> {
                across(out, design, inner, 0.7F);
                float[] ends = ends(design, inner, 0.7F);
                float middle = (ends[0] + ends[1]) / 2.0F;
                out.add(new float[] {ends[0], 0.7F * tall, middle, 0.04F * tall});
                out.add(new float[] {ends[1], 0.7F * tall, middle, 0.04F * tall});
            }
            case Pick.DIAMOND -> {
                float[] middle = ends(design, inner, 0.5F);
                float x = (middle[0] + middle[1]) / 2.0F;
                for (int side = 0; side < 2; side++) {
                    out.add(new float[] {middle[side], 0.5F * tall, x, 0.97F * tall});
                    out.add(new float[] {middle[side], 0.5F * tall, x, 0.05F * tall});
                }
                across(out, design, inner, 0.5F);
            }
            default -> {
                across(out, design, inner, 0.08F);
                across(out, design, inner, 0.5F);
            }
        }
        return out;
    }

    private static float[] ends(SeatDesign design, float inner, float up) {
        float x = half(design, up) - 0.45F;
        return new float[] {-x, inner > 0.0F ? inner - PIPE : x};
    }

    private static void across(List<float[]> out, SeatDesign design, float inner, float up) {
        float[] ends = ends(design, inner, up);
        out.add(new float[] {ends[0], up * tall(design), ends[1], up * tall(design)});
    }

    /** Where there's something to be joined on the frame of the back: x and how far up. The first two are where it meets what's sat on. */
    public static List<float[]> joints(SeatDesign design) {
        List<float[]> out = new ArrayList<>();
        float x = half(design, 0.0F) - 0.45F;
        out.add(new float[] {-x, 0.0F});
        out.add(new float[] {x, 0.0F});
        for (float[] brace : braces(design, 0.0F)) {
            for (int end = 0; end < 2; end++) {
                float[] at = {brace[end * 2], brace[end * 2 + 1]};
                if (out.stream().noneMatch(other -> far(other, at) < 0.8F)) {
                    out.add(at);
                }
            }
        }
        return out;
    }
}
