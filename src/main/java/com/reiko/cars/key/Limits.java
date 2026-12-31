package com.reiko.cars.key;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.custom.Craft;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;

/**
 * What whoever has a valet key can do with the car, and what they can't.
 *
 * @param pace    how fast it goes for them, in blocks a second, or 0 for as fast as it can
 * @param far     how far from where it was they can take it, in blocks, or 0 for anywhere
 * @param minutes how long they have, from when they first start it, or 0 for as long as they like
 * @param power   how much of its power they get, in percent
 * @param trunk   whether they can get at what's in the trunk and the glovebox
 * @param riders  whether they can take anybody along
 * @param only    whose name has to be on it, or "" for whoever has it
 */
public record Limits(int pace, int far, int minutes, int power, boolean trunk, boolean riders, String only) {
    /** The steps there are for each. */
    public static final int[] PACES = {0, 5, 8, 10, 13, 16, 20, 25, 30, 40};
    public static final int[] FARS = {0, 25, 50, 100, 200, 300, 500, 1000, 2000, 5000};
    public static final int[] TIMES = {0, 2, 5, 10, 15, 20, 30, 45, 60, 120, 240};
    public static final int[] POWERS = {100, 75, 50, 35};
    public static final int LONGEST_NAME = 16;

    /** Once round the parking lot. */
    public static final Limits PARKING = new Limits(8, 100, 10, 50, false, false, "");
    /** Off to the store and back. */
    public static final Limits ERRAND = new Limits(20, 1000, 60, 100, true, true, "");
    /** For whoever's still learning. */
    public static final Limits LEARNER = new Limits(13, 500, 0, 50, false, true, "");
    /** The run of it, but for the trunk. */
    public static final Limits FRIEND = new Limits(0, 0, 0, 100, false, true, "");
    public static final List<Limits> READY = List.of(PARKING, ERRAND, LEARNER, FRIEND);

    public static final Codec<Limits> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("pace", 0).forGetter(Limits::pace),
            Codec.INT.optionalFieldOf("far", 0).forGetter(Limits::far),
            Codec.INT.optionalFieldOf("minutes", 0).forGetter(Limits::minutes),
            Codec.INT.optionalFieldOf("power", 100).forGetter(Limits::power),
            Codec.BOOL.optionalFieldOf("trunk", false).forGetter(Limits::trunk),
            Codec.BOOL.optionalFieldOf("riders", true).forGetter(Limits::riders),
            Codec.STRING.optionalFieldOf("only", "").forGetter(Limits::only)
    ).apply(instance, Limits::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Limits> STREAM_CODEC = StreamCodec.of((buf, limits) -> {
        buf.writeVarInt(limits.pace).writeVarInt(limits.far).writeVarInt(limits.minutes).writeVarInt(limits.power).writeBoolean(limits.trunk).writeBoolean(limits.riders);
        buf.writeUtf(limits.only, LONGEST_NAME);
    }, buf -> new Limits(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean(), buf.readUtf(LONGEST_NAME)));

    public Limits {
        pace = nearest(PACES, pace);
        far = nearest(FARS, far);
        minutes = nearest(TIMES, minutes);
        power = nearest(POWERS, power);
        only = Craft.tidy(only);
        only = only.length() > LONGEST_NAME ? only.substring(0, LONGEST_NAME) : only;
    }

    private static int nearest(int[] steps, int value) {
        int best = steps[0];
        for (int step : steps) {
            best = Math.abs(step - value) < Math.abs(best - value) ? step : best;
        }
        return best;
    }

    /** The step after {@code value}, or before it, round and round. */
    public static int next(int[] steps, int value, int by) {
        for (int i = 0; i < steps.length; i++) {
            if (steps[i] == value) {
                return steps[Math.floorMod(i + by, steps.length)];
            }
        }
        return steps[0];
    }

    public Limits withPace(int pace) {
        return new Limits(pace, far, minutes, power, trunk, riders, only);
    }

    public Limits withFar(int far) {
        return new Limits(pace, far, minutes, power, trunk, riders, only);
    }

    public Limits withMinutes(int minutes) {
        return new Limits(pace, far, minutes, power, trunk, riders, only);
    }

    public Limits withPower(int power) {
        return new Limits(pace, far, minutes, power, trunk, riders, only);
    }

    public Limits withTrunk(boolean trunk) {
        return new Limits(pace, far, minutes, power, trunk, riders, only);
    }

    public Limits withRiders(boolean riders) {
        return new Limits(pace, far, minutes, power, trunk, riders, only);
    }

    public Limits withOnly(String only) {
        return new Limits(pace, far, minutes, power, trunk, riders, only);
    }

    /** Whether it's any good to {@code player}. */
    public boolean lets(Player player) {
        return only.isEmpty() || only.equalsIgnoreCase(player.getGameProfile().getName());
    }

    /** Whether there's nothing they can't do. */
    public boolean isNone() {
        return pace == 0 && far == 0 && minutes == 0 && power == 100 && trunk && riders && only.isEmpty();
    }
}
