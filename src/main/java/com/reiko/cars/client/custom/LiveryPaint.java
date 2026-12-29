package com.reiko.cars.client.custom;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.tuning.Livery;
import net.minecraft.util.Mth;

/**
 * What color a livery is at any point of a custom car's bodywork. It goes by where the point is on the car, not by which part
 * it's on, so stripes and flames run on from one panel to the next whatever panels those are.
 *
 * <p>Points are in the frame's own pixels: x to the car's right, y up, z to its back, the body where it'd be on an ordinary
 * suspension. The second color's under the stripes, those are under the flames, and the race number's on top.
 */
final class LiveryPaint {
    /** No paint here: the car's own shows. */
    static final int NONE = -1;
    private static final int INK = 0x141414;
    private static final int ROUNDEL = 0xF4F4F0;

    /** The licks of flame up one side and in to the middle of the hood, from the bottom: half their widths, and their lengths. */
    private static final float[] LICK_WIDTH = {1.25F, 1.9F, 1.3F, 1.75F, 1.2F, 1.85F, 1.3F, 1.7F, 1.25F, 1.8F, 1.3F, 1.6F};
    private static final float[] LICK_LENGTH = {0.62F, 1.0F, 0.55F, 0.86F, 0.5F, 0.94F, 0.58F, 0.8F, 0.52F, 0.9F, 0.6F, 0.84F};

    private final FrameKind frame;
    /** Where it's painted: from the sills up to under the windows, from end to end, and half as wide as it is. */
    private final float floor;
    private final float belt;
    private final float nose;
    private final float tail;
    private final float width;
    private final Livery livery;
    private final float side;
    private final int stripes;
    private final int second;
    private final boolean covered;
    /** What it says on its sides, if that's a police car's or the like. */
    @org.jetbrains.annotations.Nullable
    private final Lettering lettering;
    /** Where the race number is on each side, and its radius: set by {@link #findNumber}. */
    private float numberY;
    private float numberZ;
    private float numberSize;
    /** The flame a point's deepest in, of those tried so far: how far from its edge, and how far along it. */
    private float flameIn;
    private float flameAlong;

    LiveryPaint(Layout layout, Livery livery) {
        this.frame = layout.frame;
        this.covered = layout.covered;
        this.lettering = Lettering.of(layout);
        this.livery = livery;
        if (frame.toy != null) { // all the bodywork it has, but for a roof, or what's on a rack
            float[] body = {frame.belt - 5.0F, frame.belt, frame.nose, frame.tail};
            boolean any = false;
            float[] at = new float[3];
            for (Layout.Piece piece : layout.pieces) {
                boolean panel = piece.slot == PartSlot.FRONT_END || piece.slot == PartSlot.SKIRTS || piece.slot == PartSlot.REAR_BODY || piece.slot == PartSlot.FENDERS;
                for (int corner = 0; panel && corner < piece.mesh.faces * 4; corner++) {
                    if (piece.mesh.bone(corner / 4) == com.reiko.cars.custom.PartMesh.BODY) {
                        layout.corner(piece, corner / 4, corner % 4, at);
                        body = any ? new float[] {Math.min(body[0], at[1]), Math.max(body[1], at[1]), Math.min(body[2], at[2]), Math.max(body[3], at[2])}
                                : new float[] {at[1], at[1], at[2], at[2]};
                        any = true;
                    }
                }
            }
            this.floor = body[0];
            this.belt = body[1] - 0.6F;
            this.nose = body[2];
            this.tail = body[3];
            this.width = frame.width;
        } else if (frame.bike) { // its tank and a fairing round its engine, and what's behind them
            float[] body = {frame.belt - 1.5F, frame.belt + 4.5F, frame.cowl + 1.0F};
            boolean any = false;
            for (Layout.Piece piece : layout.pieces) {
                if (piece.slot == PartSlot.FUEL_TANK || piece.slot == PartSlot.FRONT_END && piece.fitted.part().stat("fixed") > 0.0F) {
                    if (!any) {
                        body = new float[] {Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE};
                        any = true;
                    }
                    float[] at = new float[3];
                    for (int corner = 0; corner < piece.mesh.faces * 4; corner++) {
                        layout.corner(piece, corner / 4, corner % 4, at);
                        body = new float[] {Math.min(body[0], at[1]), Math.max(body[1], at[1]), Math.min(body[2], at[2])};
                    }
                }
            }
            this.floor = body[0];
            this.belt = body[1] - 0.6F;
            this.nose = body[2] - 1.5F;
            this.tail = frame.tail - 3.0F;
            this.width = 3.4F;
        } else {
            this.floor = frame.floor;
            this.belt = frame.belt;
            this.nose = frame.nose;
            this.tail = frame.tail;
            this.width = frame.width;
        }
        this.side = belt - floor;
        this.stripes = dye(livery.stripes());
        this.second = dye(livery.second());
    }

    private static int dye(int color) {
        var dye = Livery.dye(color);
        return dye == null ? NONE : dye.getTextureDiffuseColor() & 0xFFFFFF;
    }

    /** The color at a point of the panel in {@code slot}, which looks along (nx, ny, nz) there; or {@link #NONE}. */
    int at(PartSlot slot, float x, float y, float z, float nx, float ny, float nz) {
        if (slot == PartSlot.ROOF_EXTRA || slot == PartSlot.ROLL_CAGE || slot == PartSlot.HEADLIGHTS) {
            return NONE;
        }
        int color = number(x, y, z, nx);
        if (color == NONE && lettering != null) {
            color = lettering.words(slot, x, y, z, nx, ny);
        }
        if (color == NONE) {
            color = flames(slot, x, y, z, nx, ny);
        }
        if (color == NONE && lettering != null) {
            color = lettering.round(slot, y, z, nx, ny);
        }
        if (color == NONE) {
            color = stripes(slot, x, y, z, nx);
        }
        return color == NONE ? second(slot, y, z, ny) : color;
    }

    // ---- the second color ----

    private int second(PartSlot slot, float y, float z, float ny) {
        if (second == NONE) {
            return NONE;
        }
        float share = (y - floor) / side;
        // How far past the line it is, in pixels.
        float past = switch (livery.secondStyle()) {
            case LOWER -> ny > 0.75F && share > 0.6F ? -9.0F : (0.47F - share) * side;
            case SWEEP -> ny > 0.75F && share > 0.6F ? -9.0F : (sweep((z - nose) / (tail - nose)) - share) * side;
            case ROOF -> switch (slot) {
                case ROOF, WINDSHIELD, DOOR_FL, DOOR_FR, DOOR_RL, DOOR_RR, MIRRORS -> y - belt - 0.6F;
                case FUEL_TANK -> 9.0F; // (on a motorcycle, that's what comes in another color)
                case REAR_BODY -> covered ? y - Math.max(belt, frame.deck) - 0.9F : -9.0F; // an open car's back has no roof to carry on
                default -> -9.0F;
            };
            case SLANT -> (z - Mth.lerp(0.56F, nose, tail) + (y - floor) * 0.8F) * 0.78F;
        };
        // A thin line of it runs along beside the edge.
        return past > 0.0F || past < -0.55F && past > -1.0F && livery.secondStyle() != Livery.TwoTone.ROOF ? second : NONE;
    }

    /** The line along a fifties two-tone: falling gently from the headlights to the back doors, then up over the back wheels. */
    private static float sweep(float along) {
        float fall = Mth.lerp(smooth((along - 0.05F) / 0.55F), 0.8F, 0.36F);
        return fall + 0.42F * smooth((along - 0.6F) / 0.12F) - 0.12F * smooth((along - 0.75F) / 0.25F);
    }

    private static float smooth(float t) {
        t = Math.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    // ---- stripes ----

    private int stripes(PartSlot slot, float x, float y, float z, float nx) {
        if (stripes == NONE) {
            return NONE;
        }
        boolean on;
        if (livery.stripeStyle() == Livery.Stripes.SIDE) {
            float up = y - floor - side * 0.26F;
            on = Math.abs(nx) > 0.5F && (Math.abs(up) < side * 0.11F || up > side * 0.17F && up < side * 0.215F);
        } else {
            if (Math.abs(nx) > 0.75F || slot == PartSlot.MIRRORS || slot == PartSlot.SKIRTS) {
                return NONE;
            }
            float off = Math.abs(x) * (frame.bike ? 1.7F : 1.0F);
            on = switch (livery.stripeStyle()) {
                case SINGLE -> off < 2.6F || off > 3.3F && off < 3.8F;
                case OFFSET -> frame.bike ? x > -2.2F && x < -0.7F || x > -0.3F && x < 0.1F : x > -6.8F && x < -3.0F || x > -2.4F && x < -1.7F;
                default -> off > 1.2F && off < 3.7F;
            };
        }
        return on ? stripes : NONE;
    }

    // ---- flames ----

    private int flames(PartSlot slot, float x, float y, float z, float nx, float ny) {
        if (livery.flames() == 0 || slot == PartSlot.MIRRORS || frame.isMotorcycle() && slot == PartSlot.FENDERS && livery.flameStyle() != Livery.Flames.WHEELS) {
            return NONE;
        }
        boolean top = ny > 0.5F && ny > Math.abs(nx);
        if (top ? slot != PartSlot.HOOD && y > belt + 2.5F : y > belt + (slot == PartSlot.HOOD ? 6.0F : 0.9F)) {
            return NONE;
        }
        flameIn = 0.0F;
        if (livery.flameStyle() == Livery.Flames.WHEELS) {
            if (Math.abs(nx) > 0.5F && y > floor - 1.5F && slot != PartSlot.HOOD) {
                flamesOff(frame.frontAxle, frame.frontWheel, y, z);
                flamesOff(frame.rearAxle, frame.rearWheel, y, z);
            }
            return flame();
        }
        boolean far = livery.flameStyle() == Livery.Flames.LONG;
        float length = (tail - nose) * (far ? 0.72F : 0.42F);
        float base = far ? 2.0F : 3.2F;
        float back = z - nose;
        // How far up it is, and then in over the hood, as if the body were unrolled flat.
        float round = top ? belt + width - Math.abs(x) : Math.min(y, belt + width);
        float at = floor - 1.0F;
        lick(0.0F, base - back);
        for (int i = 0; i < LICK_WIDTH.length && at < belt + width + 2.0F; i++) {
            float half = LICK_WIDTH[i] * (far ? 1.3F : 1.12F);
            lick(back - base, length * LICK_LENGTH[i], round - at - half, half, i, far ? 1.25F : 0.85F);
            at += half * 2.0F;
        }
        return flame();
    }

    /** The flames off one wheel's arch: round it, and back from it along the side. */
    private void flamesOff(float axle, float wheel, float y, float z) {
        float reach = wheel + 3.6F;
        float up = y - wheel;
        float back = z - axle;
        lick(0.0F, Math.min(reach - (float) Math.sqrt(back * back + up * up), back + reach * 0.55F));
        float at = -4.2F;
        for (int i = 0; i < 6 && at + wheel < belt + 1.0F; i++) {
            float half = LICK_WIDTH[i] * 1.3F;
            float middle = at + half;
            float from = (float) Math.sqrt(Math.max(1.0F, reach * reach - middle * middle)) - 0.6F;
            if (back > 0.0F) {
                lick(back - from, 22.0F * LICK_LENGTH[i], up - middle, half, i, 1.1F);
            }
            at += half * 2.0F;
        }
    }

    /** One lick {@code length} long, {@code back} from where it starts and {@code off} its middle: round at the bottom between it and the
     * next, then drawn out to a point that wanders: the higher {@code full}, the further along it stays wide. */
    private void lick(float back, float length, float off, float half, int index, float full) {
        float along = back / length;
        if (along > 1.0F) {
            return;
        }
        if (along < 0.0F) {
            lick(0.0F, half + Math.min(3.0F, -back) - Math.abs(off)); // where they all run together
            return;
        }
        float sway = Mth.sin(along * 4.6F + index * 1.9F) - Mth.sin(index * 1.9F);
        float wide = half * (1.0F - 0.38F * (float) Math.sqrt(Math.min(1.0F, along / 0.1F)) - 0.62F * (float) Math.pow(along, full));
        lick(along, wide - Math.abs(off - half * 0.55F * sway * smooth(along * 2.0F)));
    }

    private void lick(float along, float in) {
        if (in > flameIn) {
            flameIn = in;
            flameAlong = along;
        }
    }

    /** The color of the flame that's been found, if one has: paler along its edge. */
    private int flame() {
        if (flameIn <= 0.0F) {
            return NONE;
        }
        boolean edge = flameIn < 0.32F;
        if (livery.flames() == Livery.FIRE) {
            return edge ? 0xFFF3C4 : flameAlong < 0.45F ? mix(0xFFD028, 0xFF8A14, flameAlong / 0.45F)
                    : mix(0xFF8A14, 0xD62414, (flameAlong - 0.45F) / 0.4F);
        }
        int color = dye(livery.flames());
        int light = ((color >> 16 & 255) * 3 + (color >> 8 & 255) * 6 + (color & 255)) / 10;
        return edge ? mix(color, light > 150 ? 0x303038 : 0xFFFFFF, 0.6F) : mix(mix(color, 0xFFFFFF, 0.28F), color, flameAlong * 1.6F);
    }

    private static int mix(int from, int to, float share) {
        share = Math.clamp(share, 0.0F, 1.0F);
        int out = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            out |= Math.round(Mth.lerp(share, from >> shift & 255, to >> shift & 255)) << shift;
        }
        return out;
    }

    // ---- the race number ----

    /** Tells {@link #findNumber} where there's bodywork to paint on. */
    interface Panels {
        /** Whether there's any at this height and distance back, looking at the car from its left ({@code side} -1) or its right (1). */
        boolean at(int side, float y, float z);
    }

    /** Finds the best place for the race number: on the doors, or as near them as there's enough bodywork in one piece. */
    void findNumber(Layout layout, Panels panels) {
        if (lettering != null) {
            lettering.findPlace(layout, panels);
        }
        if (livery.number() == 0) {
            return;
        }
        CustomPart door = layout.build.part(PartSlot.DOOR_FL);
        float[] middle = door == null ? null : layout.middle(PartSlot.DOOR_FL, door);
        float wantedZ = middle == null ? (frame.cowl + frame.bulkhead) / 2.0F : middle[2];
        float size = Math.min(side * 0.47F, frame.bike ? 3.4F : 5.4F);
        float best = -9.0F;
        float there = 0.0F;
        for (int shrink = 0; shrink < 5 && best < 0.75F; shrink++, size *= 0.85F) {
            for (float z = nose + size; z <= tail - size; z += 0.5F) {
                for (float y = floor + size * 0.7F; y <= belt - size * 0.7F; y += 0.5F) {
                    // (Behind the doors rather than ahead of them, where the front wheel leaves little room.)
                    float away = z < wantedZ ? (wantedZ - z) * 0.022F : (z - wantedZ) * 0.012F;
                    float covered = covered(panels, y, z, size * 1.12F);
                    // A small one that's all there beats a big one with holes in it.
                    float score = covered - (covered < 0.85F ? 0.5F : 0.0F) - away - Math.abs(y - floor - side * 0.52F) * 0.01F - shrink * 0.05F;
                    if (score > best) {
                        best = score;
                        there = covered;
                        numberY = y;
                        numberZ = z;
                        numberSize = size;
                    }
                }
            }
        }
        if (there < 0.55F) {
            numberSize = 0.0F; // there's next to no bodywork on it
        }
    }

    private static float covered(Panels panels, float y, float z, float size) {
        int on = 0;
        int all = 0;
        for (float dy = -0.9F; dy <= 0.9F; dy += 0.3F) {
            for (float dz = -0.9F; dz <= 0.9F; dz += 0.3F) {
                if (dy * dy + dz * dz <= 0.85F) {
                    all += 2;
                    on += (panels.at(-1, y + dy * size, z + dz * size) ? 1 : 0) + (panels.at(1, y + dy * size, z + dz * size) ? 1 : 0);
                }
            }
        }
        return (float) on / all;
    }

    private int number(float x, float y, float z, float nx) {
        if (numberSize <= 0.0F || Math.abs(nx) < 0.5F || nx * x < 0.0F) {
            return NONE;
        }
        // From where you'd read it: right's toward the back on the car's left, and toward the front on its right.
        float across = (z - numberZ) * (x < 0.0F ? 1.0F : -1.0F) / numberSize;
        float up = (y - numberY) / numberSize;
        float out = across * across + up * up;
        return out > 1.0F ? NONE : out > 0.85F || digits(across, up) ? INK : ROUNDEL;
    }

    private static final float[][][] DIGITS = {
            {{.30F, .92F, .44F, .85F, .52F, .65F, .52F, .35F, .44F, .15F, .30F, .08F, .16F, .15F, .08F, .35F, .08F, .65F, .16F, .85F, .30F, .92F}},
            {{.12F, .74F, .34F, .92F, .34F, .08F}},
            {{.08F, .70F, .13F, .85F, .30F, .92F, .47F, .85F, .52F, .70F, .45F, .50F, .08F, .08F, .54F, .08F}},
            {{.08F, .80F, .28F, .92F, .46F, .85F, .51F, .70F, .44F, .56F, .26F, .52F, .46F, .46F, .52F, .29F, .45F, .14F, .28F, .08F, .08F, .18F}},
            {{.42F, .08F, .42F, .92F, .07F, .30F, .55F, .30F}},
            {{.50F, .92F, .13F, .92F, .10F, .54F, .28F, .60F, .46F, .53F, .52F, .34F, .45F, .15F, .28F, .08F, .08F, .17F}},
            {{.46F, .87F, .30F, .92F, .15F, .80F, .08F, .55F, .08F, .30F, .16F, .13F, .30F, .08F, .45F, .14F, .52F, .31F, .45F, .48F, .30F, .54F, .15F, .47F,
                    .08F, .34F}},
            {{.08F, .92F, .52F, .92F, .22F, .08F}},
            {{.30F, .92F, .45F, .87F, .49F, .72F, .42F, .57F, .30F, .52F, .18F, .57F, .11F, .72F, .15F, .87F, .30F, .92F},
                    {.30F, .52F, .46F, .45F, .53F, .29F, .46F, .13F, .30F, .08F, .14F, .13F, .07F, .29F, .14F, .45F, .30F, .52F}},
            {{.14F, .13F, .30F, .08F, .45F, .20F, .52F, .45F, .52F, .70F, .44F, .87F, .30F, .92F, .15F, .86F, .08F, .69F, .15F, .52F, .30F, .46F, .45F, .53F,
                    .52F, .66F}},
    };

    /** Whether the race number's figures are at a point of the roundel, from -1 to 1 across and up it. */
    private boolean digits(float across, float up) {
        int number = livery.number();
        float tall = number > 9 ? 1.02F : 1.22F;
        float y = up / tall + 0.5F;
        float x = across / tall + (number > 9 ? 0.66F : 0.3F);
        if (number > 9) {
            return digit(number / 10, x, y) || digit(number % 10, x - 0.72F, y);
        }
        return digit(number, x, y);
    }

    private static boolean digit(int digit, float x, float y) {
        if (x < -0.05F || x > 0.65F || y < -0.05F || y > 1.05F) {
            return false;
        }
        for (float[] line : DIGITS[digit]) {
            for (int i = 0; i + 3 < line.length; i += 2) {
                float dx = line[i + 2] - line[i];
                float dy = line[i + 3] - line[i + 1];
                float t = Math.clamp(((x - line[i]) * dx + (y - line[i + 1]) * dy) / (dx * dx + dy * dy), 0.0F, 1.0F);
                float ox = x - line[i] - dx * t;
                float oy = y - line[i + 1] - dy * t;
                if (ox * ox + oy * oy < 0.0085F) {
                    return true;
                }
            }
        }
        return false;
    }
}
