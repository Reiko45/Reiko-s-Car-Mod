package com.reiko.cars.wild;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.FrameKind;
import com.reiko.cars.custom.PartSlot;
import org.jetbrains.annotations.Nullable;

/**
 * What a custom car's wilder parts let it do: drive over cars, turn on the spot, float, and be pushed along by a jet. Part of its
 * {@link com.reiko.cars.custom.BuildStats}. Speeds are in blocks a tick.
 */
public final class WildStats {
    /** The smallest tire that goes over a car instead of into it, in pixels. */
    private static final float BIG = 10.0F;
    /** What a monster truck's wheels come down with, whatever's on them. */
    private static final double BIG_CRUSH = 0.5;
    /** How far down a hull's pushed with as much on it as it takes, and with nothing, in blocks. */
    private static final double DEEP = 0.75;
    private static final double LIGHT = 0.30;

    /** Whether it runs on tracks alone. */
    public final boolean tracked;
    /** How much of its speed's left with tracks to drag round. */
    public final double pace;
    /** How hard it comes down on a car it drives over, 0 to 1; 0 if it can't get up on one. */
    public final double crush;
    /** Whether it stands on monstrous wheels, or on tracks: it climbs higher than most, wades deeper, and leans with the ground. */
    public final boolean rides;
    /** The kilograms it keeps up in the water, and whether that's enough. */
    public final double floats;
    public final boolean afloat;
    /** How deep it sits in the water, in blocks. */
    public final double draft;
    /** How fast it goes there, and how well it steers. */
    public final double swims;
    public final double helm;
    /** Whether anything's fitted to push it, or only its wheels do. */
    public final boolean propelled;
    @Nullable
    public final Jet jet;

    /**
     * A jet: what it adds to its speed each tick, and up to what; how long it takes to wind up, in ticks; how much it burns; how far
     * behind it's felt, in blocks; and whether it has an afterburner.
     */
    public record Jet(double thrust, double fastest, int spool, double thirst, double blast, boolean after) {
    }

    public WildStats(FrameKind frame, Build build, double mass, double topSpeed) {
        this.tracked = Tracks.isFull(build);
        double slow = 0.0;
        double crush = 0.0;
        double paddles = 0.0;
        boolean big = false;
        int corners = 0;
        for (int corner = 0; corner < 4; corner++) {
            if (frame.isMotorcycle() || corner == 3 && frame.single) {
                continue;
            }
            corners++;
            CustomPart under = Tracks.underneath(build, corner);
            if (under == null) {
                continue;
            }
            boolean track = Tracks.covers(build, corner);
            slow += under.stat("slow");
            paddles += under.stat("paddles");
            if (track) {
                crush = Math.max(crush, under.stat("crush"));
            } else if ((corner < 2 ? frame.frontWheel : frame.rearWheel) >= BIG) {
                crush = Math.max(crush, Math.min(1.0, BIG_CRUSH + under.stat("crush")));
                big = true;
            }
        }
        this.pace = 1.0 - slow / Math.max(1, corners);
        this.crush = crush;
        this.rides = big || Tracks.any(build);
        CustomPart hull = build.part(PartSlot.HULL);
        this.floats = hull == null ? 0.0 : hull.stat("float") * (frame.width / 13.0) * Math.sqrt((frame.tail - frame.nose) / 60.0);
        this.afloat = floats >= mass;
        this.draft = LIGHT + (DEEP - LIGHT) * Math.min(1.0, mass / Math.max(1.0, floats));
        CustomPart drive = build.part(PartSlot.WATER_DRIVE);
        this.propelled = drive != null;
        // (Enough of an engine for an ordinary car's enough to push it along; four times that doesn't make it twice as fast.)
        double work = Math.clamp(Math.pow(Math.max(0.05, topSpeed / 0.9), 0.5), 0.5, 1.4);
        double paddle = 0.09 + 0.5 * paddles / Math.max(1, corners);
        this.swims = drive == null ? paddle : Math.max(paddle, drive.stat("swim") * work * Math.pow(1300.0 / mass, 0.12));
        this.helm = drive == null ? 0.7 : drive.stat("helm");
        Fitted jet = build.get(PartSlot.JET);
        if (jet == null) {
            this.jet = null;
        } else {
            CustomPart part = jet.part();
            this.jet = new Jet(jet.good("thrust") * Math.pow(1300.0 / mass, 0.7), part.stat("fastest"), (int) part.stat("spool"), part.stat("thirst"),
                    part.stat("blast"), part.stat("after") > 0.0F);
        }
    }
}
