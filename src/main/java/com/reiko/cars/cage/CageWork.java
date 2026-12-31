package com.reiko.cars.cage;

import com.reiko.cars.cage.CageDesign.Bar;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;

/**
 * Making a roll cage out of what it's drawn up as, twenty steps to a second. First the bends: a tube's slid along till its mark's at the die, and then it's pumped round, a stroke
 * at a time, a little past where it should be, as it springs back once it's let go. Then the notches, so one tube sits on another: the saw's set to the right slant, and fed in no
 * harder than it can bite. Then it's all tacked together and welded, whichever joint they like next: each pulls the whole cage toward itself as it cools, the first ones most, so it
 * only stays square if they go from corner to corner.
 * What they do is sent on, a byte for every step, and the server does the same over again, so both have it come out the same.
 */
public final class CageWork {
    /** More steps than anybody needs: two minutes. */
    public static final int LONGEST = 2400;
    /** What there's no doing worse than. */
    public static final int WORST = 5;
    /** What a step's input is: whether the button's down, and in the rest of it where the hand is, 0 to {@link #HIGH}. */
    public static final int DOWN = 128;
    public static final int HIGH = 100;
    /** The most there are of each thing to do: a big cage has more, but they've somebody to help. */
    public static final int BENDS = 3;
    public static final int NOTCHES = 3;
    public static final int WELDS = 8;
    /** The furthest a tube can be bent, and how much further one stroke goes, in degrees. */
    public static final float FURTHEST = 125.0F;
    private static final float STROKE = 16.0F;
    /** How long it's left alone before it comes out of the bender. */
    public static final int LET_GO = 24;
    /** The steepest slant the saw goes to. */
    public static final float SLANT = 60.0F;
    /** How hard the saw bites best, of all it could; and where it grabs. */
    public static final float BITES = 0.55F;
    public static final float GRABS = 0.92F;
    /** How long a weld takes to go all the way round, and how much longer before it's burnt through. */
    public static final int ROUND = 26;
    public static final float BURNT = 1.4F;
    /** How far out of square nobody would notice, of the furthest it could be. */
    private static final float SQUARE = 0.12F;
    /** There's a moment between one thing and the next, to look at what's coming. */
    private static final int PAUSE = 12;

    /** What's being done. */
    public enum Stage {
        SLIDE, PUMP, SLANT, SAW, WELD, OVER
    }

    /** One of the joints there are to weld: where it is, and which way it pulls the cage. */
    public record Seam(float[] at, float x, float z) {
    }

    private final CageDesign design;
    private int steps;
    private Stage stage;
    private int pause;
    private boolean wasDown;
    private boolean used;

    // The bender.
    private final float[] bends;
    private final float[] places;
    private int bent;
    private float slid = 0.5F;
    private float pumped;
    private float stroke;
    private int left;
    private final float[] slips;
    private final float[] missed;

    // The saw.
    private final float[] slants;
    private int notched;
    private float slant;
    private float set;
    private float press;
    private float cut;
    private int grabs;
    private float dull;
    private final float[] tilts;

    // The welds.
    public final List<Seam> seams;
    private final float[] welded;
    private final boolean[] done;
    private int at = -1;
    private int welds;
    private int burnt;
    private float thin;
    private float warpX;
    private float warpZ;

    public CageWork(CageDesign design) {
        this.design = design;
        int seed = design.code().hashCode() * 31 + 7;
        this.bends = bends(design);
        this.places = new float[bends.length];
        for (int i = 0; i < places.length; i++) {
            places[i] = 0.2F + 0.6F * ((seed >>> i * 6 & 63) / 63.0F);
        }
        this.slips = new float[bends.length];
        this.missed = new float[bends.length];
        this.slants = slants(design);
        this.tilts = new float[slants.length];
        this.seams = seams(design);
        this.welded = new float[seams.size()];
        this.done = new boolean[seams.size()];
        this.stage = bends.length > 0 ? Stage.SLIDE : slants.length > 0 ? Stage.SLANT : Stage.WELD;
    }

    /** One that's been done as {@code trace} says. */
    public static CageWork of(CageDesign design, byte[] trace) {
        CageWork out = new CageWork(design);
        for (byte input : trace) {
            out.step(input);
        }
        return out;
    }

    public static int input(boolean down, float hand) {
        return (down ? DOWN : 0) | Mth.clamp(Math.round(hand * HIGH), 0, HIGH);
    }

    // ---- what there is to do ----

    /** How sharp its bends are, in degrees: the sharpest of them, each once. */
    private static float[] bends(CageDesign design) {
        List<Integer> all = new ArrayList<>();
        for (Bar bar : design.bars) {
            for (int k = 1; k < bar.spots().size() - 1; k++) {
                float[] a = at(design, bar, k - 1);
                float[] b = at(design, bar, k);
                float[] c = at(design, bar, k + 1);
                float cos = CageShapes.dot(CageShapes.unit(CageShapes.less(b, a)), CageShapes.unit(CageShapes.less(c, b)));
                int degrees = Mth.clamp(Math.round((float) Math.toDegrees(Math.acos(Mth.clamp(cos, -1.0F, 1.0F)))), 12, 110);
                if (!all.contains(degrees)) {
                    all.add(degrees);
                }
            }
        }
        all.sort(java.util.Comparator.reverseOrder());
        return floats(all, BENDS);
    }

    private static float[] at(CageDesign design, Bar bar, int k) {
        return design.room().at(design.joints.get(bar.spots().get(k).joint()), bar.spots().get(k).left());
    }

    /** How far off square one bar comes to another, in degrees, for a few of those there are, each once. */
    private static float[] slants(CageDesign design) {
        List<Integer> all = new ArrayList<>();
        for (Bar bar : design.bars) {
            for (int end = 0; end < 2; end++) {
                int k = end == 0 ? 0 : bar.spots().size() - 1;
                float[] at = at(design, bar, k);
                float[] way = CageShapes.unit(CageShapes.less(at(design, bar, end == 0 ? 1 : k - 1), at));
                for (Bar other : design.bars) {
                    for (int i = 1; other != bar && i < other.spots().size(); i++) {
                        float[] a = at(design, other, i - 1);
                        float[] b = at(design, other, i);
                        if (CageTest.far(a, b, at) < 0.8F) {
                            float cos = Math.abs(CageShapes.dot(way, CageShapes.unit(CageShapes.less(b, a))));
                            int degrees = Mth.clamp(Math.round((float) Math.toDegrees(Math.asin(Mth.clamp(cos, 0.0F, 1.0F)))), 0, 55);
                            if (all.stream().noneMatch(one -> Math.abs(one - degrees) < 4)) {
                                all.add(degrees);
                            }
                        }
                    }
                }
            }
        }
        all.sort(java.util.Comparator.reverseOrder());
        return floats(all, NOTCHES);
    }

    private static float[] floats(List<Integer> all, int most) {
        float[] out = new float[Math.min(most, all.size())];
        for (int i = 0; i < out.length; i++) {
            out[i] = all.get(i);
        }
        return out;
    }

    /** Up to {@link #WELDS} of its joints and feet, as far from each other as can be, those on the left as many as on the right. */
    private static List<Seam> seams(CageDesign design) {
        CageRoom room = design.room();
        CageTest test = design.test();
        List<float[]> all = new ArrayList<>();
        test.welds.stream().filter(weld -> weld.bar() >= 0).forEach(weld -> add(all, weld.at()));
        for (int i = 0; i < design.joints.size(); i++) {
            for (int side = 0; side < 2; side++) {
                if (test.isFoot(i, side == 1)) {
                    add(all, room.at(design.joints.get(i), side == 1));
                }
            }
        }
        List<float[]> picked = new ArrayList<>();
        while (picked.size() < Math.min(WELDS, all.size())) {
            float[] best = null;
            float far = -1.0F;
            for (float[] one : all) {
                float near = 1000.0F + one[1] - one[2] * 0.01F;
                for (float[] other : picked) {
                    near = Math.min(near, CageShapes.length(CageShapes.less(one, other)));
                }
                if (near > far + 0.01F && !picked.contains(one)) {
                    far = near;
                    best = one;
                }
            }
            picked.add(best);
            for (float[] one : all) { // (and the one across from it)
                if (Math.abs(best[0]) > 0.5F && picked.size() < WELDS && !picked.contains(one) && CageShapes.length(CageShapes.less(one, new float[] {-best[0], best[1], best[2]})) < 0.6F) {
                    picked.add(one);
                    break;
                }
            }
        }
        float middle = 0.0F;
        float wide = 0.1F;
        float long_ = 0.1F;
        for (float[] one : picked) {
            middle += one[2] / picked.size();
        }
        for (float[] one : picked) {
            wide = Math.max(wide, Math.abs(one[0]));
            long_ = Math.max(long_, Math.abs(one[2] - middle));
        }
        List<Seam> out = new ArrayList<>();
        for (float[] one : picked) {
            out.add(new Seam(one, one[0] / wide, (one[2] - middle) / long_));
        }
        return List.copyOf(out);
    }

    private static void add(List<float[]> all, float[] at) {
        if (all.stream().noneMatch(other -> CageShapes.length(CageShapes.less(other, at)) < 1.4F)) {
            all.add(at);
        }
    }

    // ---- doing it ----

    /** Goes on a twentieth of a second, with whoever's at it doing {@code input}. */
    public void step(int input) {
        if (isOver()) {
            return;
        }
        steps++;
        boolean down = (input & DOWN) != 0;
        float hand = Math.min(1.0F, (input & 127) / (float) HIGH);
        boolean pressed = down && !wasDown;
        wasDown = down;
        if (pause > 0) {
            pause--;
            slid += (hand - slid) * 0.3F;
            slant += (hand * SLANT - slant) * 0.3F;
            return;
        }
        switch (stage) {
            case SLIDE -> {
                slid += (hand - slid) * 0.3F;
                if (pressed) {
                    slips[bent] = slid - places[bent];
                    used = true;
                    stage = Stage.PUMP;
                    pumped = 0.0F;
                    stroke = 0.0F;
                    left = 0;
                    pause = 6;
                }
            }
            case PUMP -> pump(down, pressed);
            case SLANT -> {
                slant += (hand * SLANT - slant) * 0.3F;
                if (pressed) {
                    set = slant;
                    tilts[notched] = set - slants[notched];
                    used = true;
                    stage = Stage.SAW;
                    press = 0.0F;
                    cut = 0.0F;
                    pause = 6;
                }
            }
            case SAW -> saw(down);
            case WELD -> weld(down, hand);
            case OVER -> {
            }
        }
    }

    private void pump(boolean down, boolean pressed) {
        if (pressed) {
            stroke = 0.0F;
        }
        if (down) {
            left = 0;
            // (A stroke's slow to start with, and then there's no more of it.)
            float more = Math.min(STROKE - stroke, 0.35F + 0.16F * stroke);
            stroke += more;
            pumped = Math.min(FURTHEST, pumped + more);
            return;
        }
        if (pumped > 0.0F && ++left >= LET_GO) {
            missed[bent] = springs(pumped) - bends[bent];
            pause = PAUSE;
            if (++bent >= bends.length) {
                stage = slants.length > 0 ? Stage.SLANT : Stage.WELD;
            } else {
                stage = Stage.SLIDE;
            }
        }
    }

    /** What's left of a bend that's been pumped that far, once it's let go. */
    public float springs(float degrees) {
        return degrees * (1.0F - spring());
    }

    /** How much of a bend it loses. */
    public float spring() {
        return switch (design.metal()) {
            case STEEL -> 0.04F;
            case CHROMOLY -> 0.08F;
            case ALLOY -> 0.025F;
        };
    }

    private void saw(boolean down) {
        press = Mth.clamp(press + (down ? 0.055F : -0.075F), 0.0F, 1.0F);
        if (press >= GRABS) {
            grabs++;
            press = 0.0F;
            cut = Math.max(0.0F, cut - 0.08F);
            pause = 8;
            return;
        }
        // It bites best about the middle; hardly touching, it only gets blunt.
        float bite = Math.max(0.0F, 1.0F - Math.abs(press - BITES) / 0.4F);
        cut += 0.024F * bite;
        dull += cut > 0.0F && bite < 0.35F ? 1.0F : 0.0F;
        if (cut >= 1.0F) {
            pause = PAUSE;
            if (++notched >= slants.length) {
                stage = Stage.WELD;
            } else {
                stage = Stage.SLANT;
            }
        }
    }

    /** Which joint a hand that's at {@code hand} is on. */
    private int joint(float hand) {
        return Mth.clamp((int) (hand * HIGH / (HIGH + 1.0F) * seams.size()), 0, seams.size() - 1);
    }

    /** Where the hand has to be to be on joint {@code joint}. */
    public float hand(int joint) {
        return (joint + 0.5F) / seams.size();
    }

    private void weld(boolean down, float hand) {
        if (at < 0) {
            int joint = joint(hand);
            if (down && !done[joint]) {
                at = joint;
                used = true;
            } else {
                return;
            }
        }
        if (down) {
            welded[at] += 1.0F / ROUND;
            if (welded[at] >= BURNT) {
                burnt++;
                finish();
            }
        } else if (welded[at] >= 0.8F) {
            thin += Math.max(0.0F, 0.96F - welded[at]) * 2.0F + Math.max(0.0F, welded[at] - 1.12F) * 1.6F;
            finish();
        } else {
            at = -1; // (not nearly round yet: it can be gone on with)
        }
    }

    /** How hard the next weld pulls. The first few do most: later on there's a good deal holding it where it is. */
    private float pull() {
        return 0.42F * (1.0F - 0.7F * welds / Math.max(1, seams.size() - 1));
    }

    private void finish() {
        Seam seam = seams.get(at);
        float pulls = pull();
        warpX += seam.x * pulls;
        warpZ += seam.z * pulls;
        done[at] = true;
        at = -1;
        if (++welds >= seams.size()) {
            stage = Stage.OVER;
        }
    }

    // ---- how it's going ----

    public Stage stage() {
        return stage;
    }

    public boolean isPaused() {
        return pause > 0;
    }

    public boolean isOver() {
        return stage == Stage.OVER || steps >= LONGEST;
    }

    /** Whether any tube's been bent or cut by now, and there's no getting it back. */
    public boolean isUsed() {
        return used;
    }

    public int steps() {
        return steps;
    }

    public int bends() {
        return bends.length;
    }

    /** How many bends have been made, how sharp the one numbered {@code bend} should be, and how far off it came out. */
    public int bent() {
        return bent;
    }

    public float bend(int bend) {
        return bends[bend];
    }

    public float missed(int bend) {
        return missed[bend];
    }

    /** Where the mark is on the tube that's to be bent now, and where the tube is: lined up when they're the same. */
    public float place() {
        return places[Math.min(bent, places.length - 1)];
    }

    public float slid() {
        return slid;
    }

    /** How far off the mark the one numbered {@code bend} was. */
    public float slip(int bend) {
        return slips[bend];
    }

    /** How far it's been pumped round, how much is left of this stroke (0 to 1), and how long it's been left alone. */
    public float pumped() {
        return pumped;
    }

    public float stroke() {
        return 1.0F - stroke / STROKE;
    }

    public int left() {
        return left;
    }

    public int notches() {
        return slants.length;
    }

    public int notched() {
        return notched;
    }

    /** How far over the saw should be for the one numbered {@code notch}, and how far off that it was. */
    public float slant(int notch) {
        return slants[notch];
    }

    public float tilt(int notch) {
        return tilts[notch];
    }

    /** How far over the saw is; how hard it's being pushed; and how far through it is. */
    public float slant() {
        return stage == Stage.SAW ? set : slant;
    }

    public float press() {
        return press;
    }

    public float cut() {
        return cut;
    }

    public int grabs() {
        return grabs;
    }

    /** Which joint's being welded, or -1; how far round that numbered {@code joint} is; and whether it's finished. */
    public int welding() {
        return at;
    }

    public float welded(int joint) {
        return welded[joint];
    }

    public boolean isDone(int joint) {
        return done[joint];
    }

    public int welds() {
        return welds;
    }

    public int burnt() {
        return burnt;
    }

    /** How far out of square it's been pulled: to its right, and to its back. */
    public float warpX() {
        return warpX;
    }

    public float warpZ() {
        return warpZ;
    }

    private float warp() {
        return (float) Math.sqrt(warpX * warpX + warpZ * warpZ);
    }

    /** What's taken off for each thing: off the mark, bent too far, not far enough; the wrong slant, a saw that grabbed, and one that only rubbed; thin welds, burnt ones, and one pulled crooked; and for not getting done. */
    private float[] faults() {
        float slipped = 0.0F;
        float over = 0.0F;
        float under = 0.0F;
        for (int i = 0; i < bent; i++) {
            slipped += Math.min(8.0F, Math.max(0.0F, Math.abs(slips[i]) - 0.012F) * 110.0F);
            over += Math.min(12.0F, Math.max(0.0F, missed[i] - 1.0F) * 1.8F);
            under += Math.min(12.0F, Math.max(0.0F, -missed[i] - 1.0F) * 1.8F);
        }
        float tilted = 0.0F;
        for (int i = 0; i < notched; i++) {
            tilted += Math.min(8.0F, Math.max(0.0F, Math.abs(tilts[i]) - 1.2F) * 1.1F);
        }
        float jobs = bends.length + slants.length + seams.size();
        float unfinished = stage == Stage.OVER ? 0.0F : 95.0F * (1.0F - (bent + notched + welds) / jobs);
        return new float[] {slipped, over, under, tilted, Math.min(18.0F, grabs * 5.0F), Math.min(8.0F, dull * 0.05F), Math.min(26.0F, thin * 16.0F), Math.min(32.0F, burnt * 8.0F),
            Math.min(34.0F, Math.max(0.0F, warp() - SQUARE) * 60.0F), unfinished};
    }

    /** How it's come out, {@link #WORST} to 100. */
    public int score() {
        float score = 100.0F;
        for (float fault : faults()) {
            score -= fault;
        }
        return Mth.clamp(Math.round(score), WORST, 100);
    }

    /** What was the most wrong with it, as the end of a language key; "good" for nothing much. */
    public String verdict() {
        String[] names = {"slipped", "over", "under", "slant", "grabbed", "rubbed", "thin", "burnt", "crooked", "unfinished"};
        float[] much = faults();
        int most = 0;
        for (int i = 1; i < much.length; i++) {
            most = much[i] > much[most] ? i : most;
        }
        return much[most] < 4.0F ? "good" : names[most];
    }

    // ---- somebody who knows how ----

    /** What somebody good at it would do next: for game tests, and for showing how it's done. {@code shaky}'s how far off their hand is, 0 for not at all. */
    public int expert(float shaky) {
        float off = shaky * Mth.sin(steps * 0.7F);
        return switch (stage) {
            case SLIDE -> input(pause == 0 && !wasDown && Math.abs(slid - place() - off * 0.1F) < 0.006F + shaky * 0.02F, place() + off * 0.1F);
            case PUMP -> {
                float goal = bends[bent] / (1.0F - spring()) + shaky * 6.0F;
                yield input(pause == 0 && pumped < goal - 0.5F && (stroke < STROKE - 0.01F || !wasDown), 0.5F);
            }
            case SLANT -> input(pause == 0 && !wasDown && Math.abs(slant - slants[notched]) < 0.8F, slants[notched] / SLANT + off * 0.1F);
            case SAW -> input(press < BITES - 0.02F + shaky * 0.2F, 0.5F);
            case WELD -> {
                int next = at;
                if (next < 0) { // whichever pulls it back straightest
                    float best = Float.MAX_VALUE;
                    for (int i = 0; i < seams.size(); i++) {
                        float x = warpX + seams.get(i).x * pull();
                        float z = warpZ + seams.get(i).z * pull();
                        if (!done[i] && x * x + z * z < best) {
                            best = x * x + z * z;
                            next = i;
                        }
                    }
                }
                yield input(at < 0 || welded[at] < 1.0F + shaky * 0.4F, hand(Math.max(0, next)));
            }
            case OVER -> 0;
        };
    }
}
