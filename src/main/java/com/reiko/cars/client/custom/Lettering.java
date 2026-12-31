package com.reiko.cars.client.custom;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.Layout;
import com.reiko.cars.custom.PartSlot;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What's painted on the sides of a police car, a fire engine, an ambulance, a tow truck or a mobile mechanic's: its words, and what goes with them. It's asked
 * for the color of one point at a time, as the rest of a livery is (see {@link LiveryPaint}).
 */
final class Lettering {
    /** What the parts' "letters" number means. */
    private static final int POLICE = 1;
    private static final int FIRE = 2;
    private static final int AMBULANCE = 3;
    private static final int TOWING = 4;
    private static final int MECHANIC = 5;

    private static final int WHITE = 0xF1F2EE;
    private static final int INK = 0x15181E;
    private static final int GOLD = 0xE8B431;
    private static final int BLUE = 0x1E55C8;
    private static final int YELLOW = 0xF4D01E;
    private static final int ORANGE = 0xF07A1A;
    /** A mechanic's words are in two lines, with a spanner after the shorter: how far apart the middles of its ends are, how big those are, and how thick what's between them is, in dots. */
    private static final String[] LINES = {"MOBILE", "MECHANIC"};
    private static final float SPANNER = 6.4F;
    private static final float JAW = 2.7F;
    private static final float SHANK = 1.0F;

    private static final String LETTERS = "POLICEFRSUAMBNTWGH24";
    /** Each of those, seven rows of five, from the top. */
    private static final int[][] FONT = {
            {30, 17, 17, 30, 16, 16, 16}, {14, 17, 17, 17, 17, 17, 14}, {16, 16, 16, 16, 16, 16, 31}, {14, 4, 4, 4, 4, 4, 14}, {14, 17, 16, 16, 16, 17, 14},
            {31, 16, 16, 30, 16, 16, 31}, {31, 16, 16, 30, 16, 16, 16}, {30, 17, 17, 30, 20, 18, 17}, {15, 16, 16, 14, 1, 1, 30}, {17, 17, 17, 17, 17, 17, 14},
            {14, 17, 17, 31, 17, 17, 17}, {17, 27, 21, 21, 17, 17, 17}, {30, 17, 17, 30, 17, 17, 30}, {17, 25, 21, 19, 17, 17, 17}, {31, 4, 4, 4, 4, 4, 4},
            {17, 17, 17, 21, 21, 27, 17}, {14, 17, 16, 23, 17, 17, 14}, {17, 17, 17, 31, 17, 17, 17}, {14, 17, 1, 6, 8, 16, 31}, {2, 6, 10, 18, 31, 2, 2},
    };

    private final FrameKind frame;
    private final int kind;
    private final String says;
    private final float floor;
    private final float belt;
    private final float side;
    /** Where the words are on each side: their middle, and how big one dot of a letter is (0 if there's no room for them). */
    private float wordsY;
    private float wordsZ;
    private float dot;
    /** Whether they're behind the doors, and so not on anything white. */
    private boolean behind;
    /** The middle of the hood, and how big a dot is there. */
    private float hoodZ;
    private float hoodDot;

    private Lettering(FrameKind frame, int kind) {
        this.frame = frame;
        this.kind = kind;
        this.says = switch (kind) {
            case POLICE -> "POLICE";
            case FIRE -> "FIRE RESCUE";
            case AMBULANCE -> "AMBULANCE";
            case MECHANIC -> LINES[1];
            default -> "24 HR TOWING";
        };
        this.floor = frame.floor;
        this.belt = frame.belt;
        this.side = belt - floor;
    }

    /** What's on {@code layout}'s car, or null if nothing is. */
    @Nullable
    static Lettering of(Layout layout) {
        CustomPart part = layout.frame == null || layout.frame.bike ? null : layout.build.part(PartSlot.GRAPHICS);
        return part == null || part.stat("letters") <= 0.0F ? null : new Lettering(layout.frame, (int) part.stat("letters"));
    }

    /** How far up the side the band is that goes under the words, from the sills to the windows, 0 to 1: its bottom and its top. */
    private float bandLow() {
        return kind == FIRE ? 0.18F : kind == AMBULANCE ? 0.08F : kind == MECHANIC ? 0.06F : 0.0F;
    }

    private float bandHigh() {
        return kind == FIRE ? 0.4F : kind == AMBULANCE ? 0.52F : kind == TOWING ? 0.3F : kind == MECHANIC ? 0.2F : 0.0F;
    }

    /** Finds the best place for the words: where there's enough bodywork in one piece on both sides, as big as fits. */
    void findPlace(Layout layout, LiveryPaint.Panels panels) {
        int columns = columns();
        CustomPart door = layout.build.part(PartSlot.DOOR_FL);
        float[] middle = door == null ? null : layout.middle(PartSlot.DOOR_FL, door);
        float wantedZ = middle == null ? (frame.cowl + frame.bulkhead) / 2.0F : middle[2];
        if ((kind != POLICE || !frame.has(PartSlot.DOOR_RL)) && frame.tail - frame.bulkhead > 24.0F) {
            wantedZ = (frame.bulkhead + frame.tail) / 2.0F; // on the box, or the body, behind the cab
        }
        float low = floor + side * bandHigh();
        float best = -9.0F;
        // (Two texels to a dot, or it can't be read.)
        for (float size = 1.1F; size >= 0.3F; size *= 0.9F) {
            float tall = size * rows();
            float wide = size * columns;
            for (float z = frame.nose + wide / 2.0F + 1.0F; z <= frame.tail - wide / 2.0F - 1.0F; z += 1.0F) {
                for (float y = low + tall / 2.0F + 0.4F; y <= frame.highest + 4.0F - tall / 2.0F; y += 0.5F) {
                    boolean across = z - wide / 2.0F < frame.bulkhead - 1.0F && z + wide / 2.0F > frame.bulkhead + 1.0F; // (half on the cab, half on what's behind it)
                    float score = size * 1.4F - (across ? 0.3F : 0.0F) - Math.abs(z - wantedZ) * 0.012F - (y > belt ? 0.0F : Math.abs(y - floor - side * 0.68F) * 0.02F);
                    if (score > best && fits(panels, y, z, tall + size * 1.6F, wide + size * 2.0F)) {
                        best = score;
                        wordsY = y;
                        wordsZ = z;
                        dot = size;
                        behind = z > frame.bulkhead;
                    }
                }
            }
        }
        CustomPart hood = kind == AMBULANCE ? layout.build.part(PartSlot.HOOD) : null;
        float[] over = hood == null ? null : layout.middle(PartSlot.HOOD, hood);
        if (over != null) {
            hoodZ = over[2];
            hoodDot = Math.min(0.34F, (frame.width - 3.0F) * 2.0F / columns);
        }
    }

    private static boolean fits(LiveryPaint.Panels panels, float y, float z, float tall, float wide) {
        int missing = 0;
        int all = 0;
        for (float up = -0.5F; up <= 0.51F; up += 0.25F) {
            for (int i = 0; i <= 14; i++) {
                float back = i / 14.0F - 0.5F;
                all += 2;
                missing += (panels.at(-1, y + up * tall, z + back * wide) ? 0 : 1) + (panels.at(1, y + up * tall, z + back * wide) ? 0 : 1);
                if (missing > 6) {
                    return false;
                }
            }
        }
        return missing <= all * 0.03F;
    }

    private int columns() {
        return says.length() * 6 - 1;
    }

    private int rows() {
        return kind == MECHANIC ? 15 : 7;
    }

    /** The words' color at a point; or {@link LiveryPaint#NONE}. */
    int words(PartSlot slot, float x, float y, float z, float nx, float ny) {
        float across;
        float up;
        if (hoodDot > 0.0F && slot == PartSlot.HOOD && ny > 0.5F) {
            // The wrong way round, to be read in a mirror by whoever's in front.
            across = x / hoodDot;
            up = (z - hoodZ) / hoodDot;
        } else if (dot > 0.0F && Math.abs(nx) > 0.5F && nx * x > 0.0F) {
            // From where you'd read it: right's toward the back on the car's left, and toward the front on its right.
            across = (z - wordsZ) * (x < 0.0F ? 1.0F : -1.0F) / dot;
            up = (y - wordsY) / dot;
        } else {
            return LiveryPaint.NONE;
        }
        across += columns() / 2.0F;
        up = rows() / 2.0F - up;
        if (across < -1.0F || across > columns() + 1.0F || up < -1.0F || up > rows() + 1.0F) {
            return LiveryPaint.NONE;
        }
        int spanner = kind == MECHANIC ? spanner(across - columns() + 5.4F, up - 3.5F) : LiveryPaint.NONE;
        if (spanner != LiveryPaint.NONE) {
            return spanner;
        }
        if (inked(across, up)) {
            return kind == MECHANIC ? INK : kind == POLICE ? behind ? WHITE : INK : kind == FIRE ? GOLD : kind == AMBULANCE ? BLUE : YELLOW;
        }
        // An edge round them, so that they show up on any color.
        for (int i = 0; i < 8; i++) {
            float round = i * Mth.HALF_PI / 2.0F;
            if (inked(across + Mth.cos(round) * 0.7F, up + Mth.sin(round) * 0.7F)) {
                return kind == POLICE && !behind || kind == AMBULANCE || kind == MECHANIC ? WHITE : INK;
            }
        }
        return LiveryPaint.NONE;
    }

    /** A spanner that's lying down, with its jaws open at both ends: orange, with an edge round it. */
    private static int spanner(float along, float off) {
        float past = Math.abs(along) - SPANNER / 2.0F;
        float inside = Math.max(JAW - Mth.sqrt(past * past + off * off), past < 0.0F ? SHANK - Math.abs(off) : -9.0F);
        if (past > 0.0F) {
            inside = Math.min(inside, Math.abs(off) - 0.9F); // (its jaws)
        }
        return inside > 0.0F ? ORANGE : inside > -0.7F ? INK : LiveryPaint.NONE;
    }

    /** Whether there's a dot of a letter at this column and row. */
    private boolean inked(float across, float up) {
        int column = Mth.floor(across);
        int row = Mth.floor(up);
        String line = kind == MECHANIC ? LINES[row < 8 ? 0 : 1] : says;
        row -= kind == MECHANIC && row >= 8 ? 8 : 0;
        if (column < 0 || column >= line.length() * 6 - 1 || row < 0 || row > 6 || column % 6 == 5) {
            return false;
        }
        int letter = LETTERS.indexOf(line.charAt(column / 6));
        return letter >= 0 && (FONT[letter][row] >> 4 - column % 6 & 1) != 0;
    }

    /** What's round the words: white doors, a belt, checks or stripes; or {@link LiveryPaint#NONE}. */
    int round(PartSlot slot, float y, float z, float nx, float ny) {
        if (kind == POLICE) {
            return switch (slot) {
                case DOOR_FL, DOOR_FR, DOOR_RL, DOOR_RR, ROOF -> WHITE;
                default -> LiveryPaint.NONE;
            };
        }
        if (ny > 0.6F || slot == PartSlot.HOOD || slot == PartSlot.ROOF || slot == PartSlot.MIRRORS || kind != FIRE && Math.abs(nx) < 0.5F) {
            return LiveryPaint.NONE;
        }
        float low = floor + side * bandLow();
        float high = floor + side * bandHigh();
        if (y < low || y > high) {
            float past = y < low ? low - y : y - high;
            return kind == FIRE && past < 0.5F ? GOLD : kind == MECHANIC && past < 0.5F ? INK : LiveryPaint.NONE;
        }
        return switch (kind) {
            case FIRE -> WHITE;
            case MECHANIC -> ORANGE;
            case AMBULANCE -> {
                float check = side * (bandHigh() - bandLow()) * 0.9F;
                yield (Mth.floor(z / check) + (y > (low + high) / 2.0F ? 1 : 0) & 1) == 0 ? BLUE : YELLOW;
            }
            default -> Mth.positiveModulo(z + y, 5.0F) < 2.5F ? YELLOW : INK;
        };
    }
}
