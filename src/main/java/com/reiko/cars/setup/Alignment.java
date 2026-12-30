package com.reiko.cars.setup;

import com.mojang.serialization.Codec;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * Which way the two wheels at one end of a car point, as an Alignment Rack has them: how far each leans (camber: below 0, in at the top), how
 * far each is turned (toe: above 0, in at the front) and, for the front ones, how far back what they steer about leans (caster). They're set on
 * the suspension that holds them, and are lost when that comes off. It's all kept in whole steps, 0 for as it comes: camber in tenths of a
 * degree, toe in twentieths and caster in halves, from {@link #CASTER}.
 *
 * <p>What a pothole or a curb has knocked them out by since they were last set is kept beside that, for a rack to show, and undo.
 */
public record Alignment(int camberLeft, int camberRight, int toeLeft, int toeRight, int caster, int knockedCamberLeft, int knockedCamberRight, int knockedToeLeft, int knockedToeRight) {
    /** Steps to a degree. */
    public static final double CAMBER = 10.0;
    public static final double TOE = 20.0;
    /** The caster everything comes with, in degrees, and how far that goes. */
    public static final double CASTER = 4.0;
    public static final int LEAST_CASTER = -8;
    public static final int MOST_CASTER = 12;
    /** The most toe there can be, in steps; and on an axle that's all one piece. */
    private static final int MOST_TOE = 40;
    private static final int SOLID_TOE = 20;
    /** The furthest anything's knocked. */
    private static final int MOST_KNOCK = 40;

    /** As it comes: straight up and straight ahead. */
    public static final Alignment FACTORY = new Alignment(0, 0, 0, 0, 0, 0, 0, 0, 0);

    public static final Codec<Alignment> CODEC = Codec.INT.listOf().xmap(Alignment::of, Alignment::numbers);

    public static final StreamCodec<ByteBuf, Alignment> STREAM_CODEC = StreamCodec.of((buffer, align) -> align.numbers().forEach(buffer::writeByte), buffer -> {
        Integer[] all = new Integer[9];
        for (int i = 0; i < all.length; i++) {
            all[i] = (int) buffer.readByte();
        }
        return of(List.of(all));
    });

    /** What can be set about one end of a car. */
    public enum What {
        CAMBER_LEFT, CAMBER_RIGHT, TOE_LEFT, TOE_RIGHT, CASTER;

        public static final What[] ALL = values();

        public boolean isCamber() {
            return this == CAMBER_LEFT || this == CAMBER_RIGHT;
        }

        public boolean isToe() {
            return this == TOE_LEFT || this == TOE_RIGHT;
        }

        /** The same on the other side. */
        public What across() {
            return switch (this) {
                case CAMBER_LEFT -> CAMBER_RIGHT;
                case CAMBER_RIGHT -> CAMBER_LEFT;
                case TOE_LEFT -> TOE_RIGHT;
                case TOE_RIGHT -> TOE_LEFT;
                case CASTER -> CASTER;
            };
        }

        /** What {@code steps} of it come to, in degrees. */
        public double degrees(int steps) {
            return isCamber() ? steps / CAMBER : isToe() ? steps / TOE : Alignment.CASTER + steps / 2.0;
        }
    }

    private static Alignment of(List<Integer> all) {
        int[] n = new int[9];
        for (int i = 0; i < Math.min(9, all.size()); i++) {
            n[i] = all.get(i);
        }
        return new Alignment(n[0], n[1], n[2], n[3], n[4], n[5], n[6], n[7], n[8]);
    }

    private List<Integer> numbers() {
        return List.of(camberLeft, camberRight, toeLeft, toeRight, caster, knockedCamberLeft, knockedCamberRight, knockedToeLeft, knockedToeRight);
    }

    // ---- how far it goes ----

    /** Whether there's any of it to set on {@code part}. */
    public static boolean isSet(@Nullable CustomPart part) {
        return part != null && part.stat("camber") > 0.0F;
    }

    public static int least(CustomPart part, What what) {
        return what.isCamber() ? -Math.round(part.stat("camber") * (float) CAMBER) : what.isToe() ? -toe(part) : LEAST_CASTER;
    }

    /** (Wheels aren't made to lean out much.) */
    public static int most(CustomPart part, What what) {
        return what.isCamber() ? Math.round(part.stat("camber") * (float) CAMBER / 3.0F) : what.isToe() ? toe(part) : MOST_CASTER;
    }

    /** (One solid axle hasn't much give in it.) */
    private static int toe(CustomPart part) {
        return part.stat("camber") <= 1.0F ? SOLID_TOE : MOST_TOE;
    }

    /** As near this as {@code part} goes. */
    public Alignment within(CustomPart part) {
        if (equals(FACTORY)) {
            return this;
        }
        if (!isSet(part)) {
            return FACTORY;
        }
        return new Alignment(clamp(part, What.CAMBER_LEFT, camberLeft), clamp(part, What.CAMBER_RIGHT, camberRight), clamp(part, What.TOE_LEFT, toeLeft), clamp(part, What.TOE_RIGHT, toeRight),
                clamp(part, What.CASTER, caster), knock(knockedCamberLeft), knock(knockedCamberRight), knock(knockedToeLeft), knock(knockedToeRight));
    }

    private static int clamp(CustomPart part, What what, int to) {
        return Mth.clamp(to, least(part, what), most(part, what));
    }

    private static int knock(int by) {
        return Mth.clamp(by, -MOST_KNOCK, MOST_KNOCK);
    }

    // ---- what it is ----

    /** Where it's set, in steps. */
    public int get(What what) {
        return switch (what) {
            case CAMBER_LEFT -> camberLeft;
            case CAMBER_RIGHT -> camberRight;
            case TOE_LEFT -> toeLeft;
            case TOE_RIGHT -> toeRight;
            case CASTER -> caster;
        };
    }

    /** And how far from there it's been knocked. */
    public int knocked(What what) {
        return switch (what) {
            case CAMBER_LEFT -> knockedCamberLeft;
            case CAMBER_RIGHT -> knockedCamberRight;
            case TOE_LEFT -> knockedToeLeft;
            case TOE_RIGHT -> knockedToeRight;
            case CASTER -> 0;
        };
    }

    /** Where it really is, in degrees. */
    public double degrees(What what) {
        return what.degrees(get(what) + knocked(what));
    }

    public double camber(boolean left) {
        return degrees(left ? What.CAMBER_LEFT : What.CAMBER_RIGHT);
    }

    public double toe(boolean left) {
        return degrees(left ? What.TOE_LEFT : What.TOE_RIGHT);
    }

    public double casterDegrees() {
        return degrees(What.CASTER);
    }

    public boolean isKnocked() {
        return knockedCamberLeft != 0 || knockedCamberRight != 0 || knockedToeLeft != 0 || knockedToeRight != 0;
    }

    // ---- setting it ----

    /** With {@code what} set to {@code steps}, on a rack: wherever that had been knocked to, it isn't any more. */
    public Alignment with(What what, int steps) {
        return switch (what) {
            case CAMBER_LEFT -> new Alignment(steps, camberRight, toeLeft, toeRight, caster, 0, knockedCamberRight, knockedToeLeft, knockedToeRight);
            case CAMBER_RIGHT -> new Alignment(camberLeft, steps, toeLeft, toeRight, caster, knockedCamberLeft, 0, knockedToeLeft, knockedToeRight);
            case TOE_LEFT -> new Alignment(camberLeft, camberRight, steps, toeRight, caster, knockedCamberLeft, knockedCamberRight, 0, knockedToeRight);
            case TOE_RIGHT -> new Alignment(camberLeft, camberRight, toeLeft, steps, caster, knockedCamberLeft, knockedCamberRight, knockedToeLeft, 0);
            case CASTER -> new Alignment(camberLeft, camberRight, toeLeft, toeRight, steps, knockedCamberLeft, knockedCamberRight, knockedToeLeft, knockedToeRight);
        };
    }

    /** Back to where it was set, if anything's knocked it out. */
    public Alignment straightened() {
        return isKnocked() ? new Alignment(camberLeft, camberRight, toeLeft, toeRight, caster, 0, 0, 0, 0) : this;
    }

    /** With one of its wheels knocked out by so many steps more. */
    public Alignment knocked(boolean left, int camber, int toe) {
        return new Alignment(camberLeft, camberRight, toeLeft, toeRight, caster, knock(knockedCamberLeft + (left ? camber : 0)), knock(knockedCamberRight + (left ? 0 : camber)),
                knock(knockedToeLeft + (left ? toe : 0)), knock(knockedToeRight + (left ? 0 : toe)));
    }

    /** What's in {@code suspension}, or as it comes if there isn't any. */
    public static Alignment of(@Nullable Fitted suspension) {
        return suspension == null ? FACTORY : suspension.align();
    }

    /** "-2.5°", "+0.15°", "4.0°". */
    public static String text(What what, double degrees) {
        double shown = Math.abs(degrees) < 0.004 ? 0.0 : degrees;
        return String.format(java.util.Locale.ROOT, what == What.CASTER || shown == 0.0 ? what.isToe() ? "%.2f°" : "%.1f°" : what.isToe() ? "%+.2f°" : "%+.1f°", shown);
    }
}
