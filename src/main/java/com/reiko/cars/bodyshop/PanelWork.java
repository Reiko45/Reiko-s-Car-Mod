package com.reiko.cars.bodyshop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.car.CarDamage;
import com.reiko.cars.car.CarDamage.Zone;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.LongStream;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * How far someone's got with a crashed car's dents by hand, spot by spot.
 *
 * <p>Each of its four sides is a grid of spots: four across and two up on its front and back, six along and two up on its left and right
 * ({@link Panels} says where on the car they are). Until someone starts on a side, its dent's one number in {@link CarDamage}, and
 * {@link #spread} says how deep that is at each spot. From then on the side is <i>open</i>, and each spot has a {@link Spot} of its own.
 *
 * <p>Depths are shares of the deepest a dent gets; {@link #millimeters} makes something of them to show.
 */
public final class PanelWork {
    public static final int ROWS = 2;
    /** How many spots there are: 4 x 2 on the front and on the back, 6 x 2 on each side. */
    public static final int SPOTS = 40;
    private static final int[] FIRST = {0, 8, 16, 28, SPOTS};
    public static final PanelWork NONE = new PanelWork(0, new long[SPOTS], 0L);

    /** A spot that's dented less than this is straight as it is: nobody'd see it. */
    public static final float STRAIGHT = 0.02F;
    /** More filler than this never holds. */
    public static final float THICK = 0.16F;
    /** How many blows a spot takes before its metal's stretched, and won't lie quite flat any more; and by how much for each one after that. */
    private static final int TOUGH = 6;
    private static final float STRETCHES = 0.01F;
    /** What a spot counts for until it's been painted, however flat it is. */
    private static final float UNFINISHED = 0.03F;
    /** How rough one is that hasn't been sanded at all. */
    private static final float UNSANDED = 0.05F;

    /** How good a finished spot is, worst first. */
    public enum Finish {
        ROUGH(ChatFormatting.RED), FAIR(ChatFormatting.YELLOW), GOOD(ChatFormatting.GREEN), FLAWLESS(ChatFormatting.AQUA);

        private static final float[] AT_MOST = {Float.MAX_VALUE, 0.08F, 0.035F, 0.012F};
        public final ChatFormatting color;

        Finish(ChatFormatting color) {
            this.color = color;
        }

        static Finish of(float rough) {
            Finish out = ROUGH;
            for (Finish finish : values()) {
                out = rough <= AT_MOST[finish.ordinal()] ? finish : out;
            }
            return out;
        }

        public Component displayName() {
            return Component.translatable("bodyshop.reikocars.finish." + name().toLowerCase(Locale.ROOT)).withStyle(color);
        }
    }

    /** How many times as deep as it is a dent looks under new paint. */
    private static final float SHOWN_UP = 2.4F;

    /** What's on a spot: the paint the crash left, metal (or filler) that's been worked on, or new paint. */
    public enum Coat {
        SCRAPED, BARE, PAINTED;

        private static final Coat[] ALL = values();
    }

    /**
     * One spot: how far in its metal is (below 0, it stands out), how thick the filler on it is, how far it's been sanded smooth (0 to 1),
     * what's on it, and how many times it's been hit with a hammer.
     */
    public record Spot(float metal, float fill, float smooth, Coat coat, int blows) {
        static final Spot NEW = new Spot(0.0F, 0.0F, 0.0F, Coat.SCRAPED, 0);

        public Spot {
            metal = Mth.clamp(metal, -0.5F, 1.2F);
            fill = Mth.clamp(fill, 0.0F, 1.0F);
            smooth = Mth.clamp(smooth, 0.0F, 1.0F);
            blows = Math.min(blows, 60);
        }

        static Spot dented(float by) {
            return new Spot(by, 0.0F, 0.0F, Coat.SCRAPED, 0);
        }

        /** How far out it stands from where it should be, or in, below 0. */
        public float level() {
            return fill - metal;
        }

        /** Whether there was never anything there to mend. */
        public boolean isStraight() {
            return coat == Coat.SCRAPED && blows == 0 && fill == 0.0F && Math.abs(metal) < STRAIGHT;
        }

        public boolean isDone() {
            return coat == Coat.PAINTED || isStraight();
        }

        /** How far out of flat its metal stays, however it's hit, once it's been hit too often. */
        float stretched() {
            return Math.min(0.06F, Math.max(0, blows - TOUGH) * STRETCHES);
        }

        public boolean isStretched() {
            return blows > TOUGH;
        }

        /** How far off perfect it is, all in all. */
        float rough() {
            return Math.abs(level()) + (1.0F - smooth) * UNSANDED + (fill > THICK ? 0.04F + (fill - THICK) : 0.0F);
        }

        /** How good it is, or would be if it were painted now. */
        public Finish finish() {
            return Finish.of(rough());
        }

        /** What it still takes off the car's body. */
        float harm() {
            return isStraight() ? Math.abs(metal) : coat != Coat.PAINTED ? Math.max(Math.abs(level()), UNFINISHED) : finish().ordinal() >= Finish.GOOD.ordinal() ? 0.0F : rough();
        }

        /** How far out it still counts as being, deeper in if it's more than 0: nothing once it's painted and good. */
        float left() {
            return coat == Coat.PAINTED && finish().ordinal() >= Finish.GOOD.ordinal() ? 0.0F : metal - fill;
        }

        /** How deep it looks: that, but if it was painted over before it was flat, there's more to see than there is, as shiny paint shows it up. */
        public float shown() {
            return coat == Coat.PAINTED ? left() * SHOWN_UP : left();
        }

        Spot with(float metal, float fill, float smooth, Coat coat) {
            return new Spot(metal, fill, smooth, coat, blows);
        }

        private long pack() {
            return (Math.round(metal * 10000.0F) & 0xFFFFL) | (long) Math.round(fill * 10000.0F) << 16 | (long) Math.round(smooth * 250.0F) << 32
                    | (long) coat.ordinal() << 40 | (long) blows << 48;
        }

        private static Spot unpack(long from) {
            return new Spot((short) from / 10000.0F, (from >>> 16 & 0xFFFF) / 10000.0F, (from >>> 32 & 0xFF) / 250.0F, Coat.ALL[(int) (from >>> 40 & 0xF) % Coat.ALL.length],
                    (int) (from >>> 48 & 0x3F));
        }
    }

    public static final Codec<PanelWork> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("sides", 0).forGetter(work -> work.open),
            Codec.LONG_STREAM.optionalFieldOf("spots", LongStream.empty()).forGetter(work -> Arrays.stream(work.spots)),
            Codec.LONG.optionalFieldOf("sets", 0L).forGetter(work -> work.sets)
    ).apply(instance, (open, spots, sets) -> of(open, Arrays.copyOf(spots.toArray(), SPOTS), sets)));

    public static final StreamCodec<ByteBuf, PanelWork> STREAM_CODEC = StreamCodec.of((buffer, work) -> {
        buffer.writeByte(work.open);
        for (Zone zone : Zone.values()) {
            for (int i = first(zone); work.isOpen(zone) && i < first(zone) + count(zone); i++) {
                buffer.writeLong(work.spots[i]);
            }
        }
        if (work.open != 0) {
            buffer.writeLong(work.sets);
        }
    }, buffer -> {
        int open = buffer.readByte();
        long[] spots = new long[SPOTS];
        for (Zone zone : Zone.values()) {
            for (int i = first(zone); (open & 1 << zone.ordinal()) != 0 && i < first(zone) + count(zone); i++) {
                spots[i] = buffer.readLong();
            }
        }
        return of(open, spots, open == 0 ? 0L : buffer.readLong());
    });

    /** Which sides are open, a bit each. */
    private final int open;
    private final long[] spots;
    /** The game time by which the last filler to go on has set. */
    private final long sets;

    private PanelWork(int open, long[] spots, long sets) {
        this.open = open;
        this.spots = spots;
        this.sets = sets;
    }

    private static PanelWork of(int open, long[] spots, long sets) {
        return (open & 0xF) == 0 ? NONE : new PanelWork(open & 0xF, spots, sets);
    }

    // ---------------------------------------------------------------- the grid

    /** The number of a side's first spot; the rest follow, along its bottom row and then its top one, from the car's front to its back or its left to its right. */
    public static int first(Zone zone) {
        return FIRST[zone.ordinal()];
    }

    public static int count(Zone zone) {
        return FIRST[zone.ordinal() + 1] - FIRST[zone.ordinal()];
    }

    public static int columns(Zone zone) {
        return count(zone) / ROWS;
    }

    public static Zone zone(int spot) {
        return spot < FIRST[1] ? Zone.FRONT : spot < FIRST[2] ? Zone.REAR : spot < FIRST[3] ? Zone.LEFT : Zone.RIGHT;
    }

    public static int column(int spot) {
        Zone zone = zone(spot);
        return (spot - first(zone)) % columns(zone);
    }

    public static int row(int spot) {
        Zone zone = zone(spot);
        return (spot - first(zone)) / columns(zone);
    }

    /** A depth in millimeters, near enough: what a body man would say. */
    public static int millimeters(float depth) {
        return Math.round(depth * 250.0F);
    }

    /**
     * How much of a dent that's {@code dent} deep there is at {@code spot}, 0 to 1: a light one's only in one place on that side, and a bad
     * one all over it. {@code seed} says where the middle of it is.
     */
    public static float spread(int spot, float dent, long seed) {
        Zone zone = zone(spot);
        int columns = columns(zone);
        long mixed = (seed + zone.ordinal() * 7919L) * 0x9E3779B97F4A7C15L;
        mixed ^= mixed >>> 31;
        int middle = 1 + (int) ((mixed >>> 8 & 0xFFFF) * (columns - 2) >>> 16);
        float other = 0.45F + (mixed >>> 24 & 0xFF) / 255.0F * 0.4F; // (how much less the other row's hit)
        float off = (column(spot) - middle) / (float) columns;
        float wide = (zone == Zone.FRONT || zone == Zone.REAR ? 0.3F : 0.14F) + 0.9F * dent;
        boolean most = row(spot) == (mixed >>> 40 & 1L);
        return (float) Math.exp(-(off / wide) * (off / wide)) * (most ? 1.0F : Math.min(1.0F, other + 0.6F * dent));
    }

    // ---------------------------------------------------------------- what there is

    public boolean isNone() {
        return open == 0;
    }

    public boolean isOpen(Zone zone) {
        return (open & 1 << zone.ordinal()) != 0;
    }

    /** What's at {@code spot}, on a side that's open. */
    public Spot get(int spot) {
        return Spot.unpack(spots[spot]);
    }

    /** What's at {@code spot} of a car with {@code damage}, whether anybody's started on that side or not. */
    public static Spot at(CarDamage damage, int spot, long seed) {
        Zone zone = zone(spot);
        float dent = damage.dent(zone);
        return damage.work().isOpen(zone) ? damage.work().get(spot) : Spot.dented(dent <= 0.0F ? 0.0F : dent * spread(spot, dent, seed));
    }

    /** How long it'll be at {@code now} until the last filler to go on has set, in ticks. */
    public int wetFor(long now) {
        return isNone() ? 0 : (int) Mth.clamp(sets - now, 0L, 72000L);
    }

    /** The deepest any of {@code zone} is out, as {@link CarDamage} has it. */
    public float worst(Zone zone) {
        float out = 0.0F;
        for (int i = first(zone); i < first(zone) + count(zone); i++) {
            out = Math.max(out, Math.abs(get(i).left()));
        }
        return out;
    }

    /** What all the dents on a car with {@code damage} take off its body, for its body to be mended in step with them. */
    static float harm(CarDamage damage, long seed) {
        float out = 0.0F;
        for (Zone zone : Zone.values()) {
            float side = 0.0F;
            for (int i = first(zone); i < first(zone) + count(zone); i++) {
                side += at(damage, i, seed).harm();
            }
            out += side / count(zone);
        }
        return out;
    }

    // ---------------------------------------------------------------- what's done to it

    /** With {@code zone} open, each of its spots as deep as {@code dent} was there. */
    public PanelWork opened(Zone zone, float dent, long seed) {
        if (isOpen(zone)) {
            return this;
        }
        long[] out = spots.clone();
        for (int i = first(zone); i < first(zone) + count(zone); i++) {
            out[i] = Spot.dented(dent * spread(i, dent, seed)).pack();
        }
        return of(open | 1 << zone.ordinal(), out, sets);
    }

    /** With {@code zone} as if nobody'd ever touched it. */
    public PanelWork closed(Zone zone) {
        if (!isOpen(zone)) {
            return this;
        }
        long[] out = spots.clone();
        Arrays.fill(out, first(zone), first(zone) + count(zone), 0L);
        return of(open & ~(1 << zone.ordinal()), out, sets);
    }

    public PanelWork with(int spot, Spot is) {
        long[] out = spots.clone();
        out[spot] = is.pack();
        return of(open, out, sets);
    }

    public PanelWork wetUntil(long time) {
        return of(open, spots, Math.max(sets, time));
    }

    /** With the spots of {@code zone} where there's no metal like the nearest one where there is, so the metal round those isn't pulled about by them. */
    PanelWork filledIn(Zone zone, Panels panels) {
        long[] out = spots.clone();
        for (int i = first(zone); i < first(zone) + count(zone); i++) {
            int near = panels.has(i) ? i : panels.nearest(i);
            out[i] = near < 0 ? Spot.NEW.pack() : spots[near];
        }
        return of(open, out, sets);
    }

    /** After a hit that dents {@code zone} by {@code dent} more: it's in again there, and filler where it landed cracks and comes off, as it does anywhere there's too much. */
    public PanelWork afterHit(Zone zone, float dent, long seed) {
        if (!isOpen(zone) || dent <= 0.0F) {
            return this;
        }
        long[] out = spots.clone();
        for (int i = first(zone); i < first(zone) + count(zone); i++) {
            Spot spot = get(i);
            float in = dent * spread(i, dent, seed);
            boolean cracks = in >= STRAIGHT || spot.fill > THICK;
            out[i] = (cracks ? Spot.dented(Math.min(1.0F, spot.metal + in)) : spot.with(spot.metal + in, spot.fill, spot.smooth, spot.coat)).pack();
        }
        return of(open, out, sets);
    }

    /** How much deeper something that touches next to nothing of a side goes in than something flat all across it. */
    private static final float POINTED = 0.6F;

    /**
     * After a hit in one place on {@code zone}, which is open, that dents it by {@code dent}: as deep as that where it touched, and less and
     * less away from there, but further off the harder it was. A post goes in deeper than a wall does.
     */
    public PanelWork hit(Zone zone, float dent, com.reiko.cars.crash.Hit where, long seed) {
        long[] out = spots.clone();
        int columns = columns(zone);
        float place = where.place(zone);
        float half = where.width(zone) / 2.0F;
        float deep = dent * (1.0F + POINTED * (1.0F - where.width(zone)));
        float falls = (zone == Zone.FRONT || zone == Zone.REAR ? 0.18F : 0.10F) + 0.3F * dent;
        for (int i = first(zone); i < first(zone) + count(zone); i++) {
            float away = Math.max(0.0F, Math.abs((column(i) + 0.5F) / columns - place) - Math.max(half, 0.5F / columns)) / falls;
            float touched = row(i) == 0 ? where.low() : where.high();
            float in = deep * (float) Math.exp(-away * away) * Math.min(1.0F, 0.4F + 0.4F * dent + 0.6F * touched);
            // (No two panels fold up quite alike.)
            long mixed = (seed + i * 7919L) * 0x9E3779B97F4A7C15L;
            in *= 0.9F + (mixed >>> 40 & 0xFF) / 255.0F * 0.1F;
            Spot spot = get(i);
            boolean cracks = in >= STRAIGHT || spot.fill > THICK;
            out[i] = (cracks ? Spot.dented(Math.min(1.0F, Math.max(0.0F, spot.metal) + in)) : spot.with(spot.metal + in, spot.fill, spot.smooth, spot.coat)).pack();
        }
        return of(open, out, sets);
    }

    /** With every dent {@code scale} as deep, as new body panels make them; none left, and it's as if there never were any. */
    public PanelWork scaled(float scale) {
        if (scale <= 0.0F || isNone()) {
            return NONE;
        }
        long[] out = spots.clone();
        for (int i = 0; i < SPOTS; i++) {
            Spot spot = get(i);
            out[i] = isOpen(zone(i)) ? spot.with(spot.metal * scale, spot.fill * scale, spot.smooth, spot.coat).pack() : 0L;
        }
        return of(open, out, sets);
    }

    /** The worst finish there is on {@code zone}, where there's metal; null while any of it's still to be done. */
    @Nullable
    Finish finished(Zone zone, Panels panels) {
        Finish out = Finish.FLAWLESS;
        for (int i = first(zone); i < first(zone) + count(zone); i++) {
            Spot spot = get(i);
            if (!panels.has(i) || spot.isStraight()) {
                continue;
            }
            if (spot.coat != Coat.PAINTED) {
                return null;
            }
            out = spot.finish().ordinal() < out.ordinal() ? spot.finish() : out;
        }
        return out;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof PanelWork work && work.open == open && work.sets == sets && Arrays.equals(work.spots, spots);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(spots) * 31 + open;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("PanelWork[");
        for (Zone zone : Zone.values()) {
            for (int i = first(zone); isOpen(zone) && i < first(zone) + count(zone); i++) {
                out.append(i == first(zone) ? " " + zone + ":" : " ").append(millimeters(get(i).level())).append(get(i).coat.name().charAt(0));
            }
        }
        return out.append("]").toString();
    }
}
