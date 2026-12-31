package com.reiko.cars.custom;

import com.reiko.cars.speaker.BoxDesign;
import com.reiko.cars.speaker.BoxTone;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What a car's radio is played through: speakers, a subwoofer in the trunk and an amplifier to drive them. A car with none of those
 * has what it came with, a couple of little speakers in the dashboard. A subwoofer does little without an amplifier; and an amplifier's
 * only as good as what's wired to it.
 */
public final class SoundSystem {
    /** What a radio puts out by itself: into the speakers, and into a subwoofer. */
    private static final double RADIO = 40.0;
    private static final double RADIO_BASS = 20.0;
    /** How loud a radio's own little speakers are, turned right up, in decibels; and how far off they're heard, in blocks. */
    private static final double FACTORY = 90.0;
    private static final double REACH = 24.0;

    /** What goes into the speakers and into the subwoofer, turned right up, in watts. */
    public final double highWatts;
    public final double bassWatts;
    private final double highs;
    private final double bass;
    /** What the amplifier takes out of the battery (see {@code CustomCar.draw}), turned right up. */
    public final double current;
    /** Whether any of it lights up with the music. */
    public final boolean lit;
    private final boolean fitted;
    /** What a speaker box of somebody's own does to the bass, or null if there's none in there; and which that is, and how badly it's put together, 0 to 1. */
    @Nullable
    private final BoxDesign box;
    private final float rough;

    SoundSystem(Build build) {
        CustomPart speakers = build.part(PartSlot.SPEAKERS);
        CustomPart sub = build.part(PartSlot.SUBWOOFER);
        CustomPart amp = build.part(PartSlot.AMPLIFIER);
        this.fitted = speakers != null || sub != null || amp != null;
        // A trunk with speakers of its own does for both.
        CustomPart main = sub != null && sub.stat("main") > 0.0F && (speakers == null || speakers.stat("eff") < 5.0F) ? sub : speakers;
        this.box = BoxDesign.on(build);
        double made = box == null ? 1.0 : build.get(PartSlot.SUBWOOFER).craft().level().quality;
        this.rough = (float) Mth.clamp((1.0 - made) * 14.0, 0.0, 1.0);
        double makes = amp == null ? 0.0 : amp.stat("watts");
        double warm = amp == null ? 0.0 : amp.stat("eff");
        double takes = main == null ? 20.0 : main == sub ? 400.0 : main.stat("watts");
        this.bassWatts = sub == null ? 0.0 : Math.min(sub.stat("watts"), Math.max(RADIO_BASS, makes * 0.78));
        this.highWatts = Math.min(takes, Math.max(RADIO, makes - (sub == null ? 0.0 : bassWatts)));
        this.highs = FACTORY + 12.0 * Math.log10(highWatts / 20.0) + (main == null ? 0.0 : main == sub ? 4.0 : main.stat("eff")) + warm;
        this.bass = sub == null ? 0.0 : 99.0 + 16.0 * Math.log10(bassWatts / 20.0) + sub.stat("eff") + warm + 14.0 * (made - 1.0); // (it's as good as it's glued)
        this.current = amp == null ? 0.0 : amp.stat("current");
        this.lit = speakers != null && speakers.stat("lit") > 0.0F || sub != null && sub.stat("lit") > 0.0F || amp != null && amp.stat("lit") > 0.0F;
    }

    /** Whether there's more to it than what came in the dashboard. */
    public boolean isFitted() {
        return fitted;
    }

    /** Whether nobody could tell it from {@code other} with their eyes shut. */
    public boolean soundsLike(SoundSystem other) {
        return fitted == other.fitted && highs == other.highs && bass == other.bass && java.util.Objects.equals(box, other.box) && rough == other.rough;
    }

    /** What to play its bass through, for that to sound like the box it's in; null for one that's just a subwoofer. */
    @Nullable
    public BoxTone tone() {
        return box == null ? null : box.tone(rough);
    }

    public boolean hasBass() {
        return bassWatts > 0.0;
    }

    public double watts() {
        return highWatts + bassWatts;
    }

    /** What a meter on the driver's seat would say, turned right up. */
    public int decibels() {
        return (int) Math.round(both());
    }

    /** With it turned to {@code volume} and {@code boom}, each 0 to 10. */
    public int decibels(int volume, int boom) {
        if (volume <= 0) {
            return 0;
        }
        double turned = 20.0 * Math.log10(volume / 10.0);
        double low = hasBass() && boom > 0 ? bass + 16.0 * Math.log10(boom / 10.0) : 0.0;
        return (int) Math.round(sum(highs, low) + turned);
    }

    private double both() {
        return sum(highs, bass);
    }

    private static double sum(double a, double b) {
        return 10.0 * Math.log10(Math.pow(10.0, a / 10.0) + Math.pow(10.0, b / 10.0));
    }

    /** How many times as loud its speakers are as the ones in a dashboard. */
    public double high() {
        return Math.pow(10.0, (highs - FACTORY) / 45.0);
    }

    /** How loud its bass is, 0 with no subwoofer and 1 with the most there can be. */
    public double low() {
        return hasBass() ? Mth.clamp((bass - 90.0) / 52.0, 0.12, 1.0) : 0.0;
    }

    /** How far off its music's heard, in blocks, and its bass: that goes further. */
    public double highReach() {
        return REACH + Math.max(0.0, highs - 93.0) * 1.3;
    }

    public double bassReach() {
        return REACH + Math.max(0.0, bass - 98.0) * 0.95;
    }
}
