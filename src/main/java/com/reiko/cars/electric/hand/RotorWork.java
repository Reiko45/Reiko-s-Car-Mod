package com.reiko.cars.electric.hand;

import net.minecraft.util.Mth;

/**
 * Setting the magnets in a rotor. Every other one goes in the other way up, and nobody's marked them; and the nearer one gets to the steel, the harder that pulls, so it's to be
 * held back all the way down, or it goes in with a bang and chips. Bars of copper don't jump, but they're a tight fit here and there, and bend. Then what holds it all on is heated.
 */
public final class RotorWork extends HandWork {
    /** How gently one has to land. */
    public static final float SOFT = 0.0125F;
    /** How high it has to be to be turned over. */
    public static final float ROOM = 0.42F;
    private static final int PAUSE = 9;
    /** How many are set at the most: with more than that, there are two hands at it, on either side. */
    private static final int MOST = 8;
    private static final int SLOW = 110;
    private static final String[] NAMES = {"chipped", "backwards", "slow", "scorched", "cooled", "unfinished"};

    private final RotorDesign design;
    private final int rounds;
    private int set;
    private float height = 1.0F;
    private float speed;
    private float hold = 1.0F;
    private boolean north;
    private int turned;
    private int pause = PAUSE;
    private int spent;
    private float chipped;
    private float wrong;
    private float slow;
    private final float[] landed;
    private final boolean[] right;
    private final Oven oven = new Oven();
    private boolean heating;

    RotorWork(RotorDesign design) {
        super(design);
        this.design = design;
        this.rounds = design.count() <= MOST ? design.count() : design.count() / 2;
        this.landed = new float[rounds];
        this.right = new boolean[rounds];
        pick();
    }

    /** Takes the next one off the bench, whichever way up that's lying. */
    private void pick() {
        height = 1.0F;
        speed = 0.0F;
        spent = 0;
        turned = 0;
        north = design.isCage() ? wantsNorth() : some(set + 40) < 0.5F;
    }

    /** Which way up the one that's next has to be. */
    public boolean wantsNorth() {
        return set % 2 == 0;
    }

    /** How hard it's drawn in, {@code high} above where it goes. */
    private float draws(float high) {
        if (design.isCage()) { // (a tight fit in some places, and a loose one in others)
            return 0.024F + 0.014F * Mth.cos(high * (6.0F + 4.0F * some(set + 60)));
        }
        float jumps = design.magnets().jumps;
        return 0.011F + 0.0068F * jumps * (1.0F / (Math.max(0.0F, high) + 0.24F) - 0.8F);
    }

    /** How hard the hand can hold it back, all told. */
    private float grip() {
        return draws(0.0F) * 1.12F;
    }

    /** How hard it should be held {@code at} of the way down, 0 to 1, for it to go quickly while it's high up, and gently for the last of it; and how far off that does no harm. */
    public float wants(float at) {
        float high = 1.0F - Mth.clamp(at, 0.0F, 1.0F);
        float to = 0.0085F + 0.0165F * smooth((high - 0.12F) / 0.5F);
        return Mth.clamp((draws(high) - to) / grip(), 0.0F, 1.0F);
    }

    public float easy() {
        return Math.min(0.12F, 0.0042F / grip());
    }

    @Override
    protected void go(boolean down, boolean next, float hand) {
        if (hand >= 0.0F) {
            hold = Mth.lerp(0.4F, hold, hand);
        }
        if (heating) {
            oven.step(down);
            over = oven.isDone();
            return;
        }
        if (pause > 0) {
            pause--;
            return;
        }
        if (next && height > ROOM && !design.isCage()) {
            north = !north;
            turned = 6;
            used = true;
        }
        turned = Math.max(0, turned - 1);
        spent++;
        float wants = draws(height) - hold * grip();
        speed = Mth.lerp(0.34F, speed, wants);
        height = Math.min(1.0F, height - speed);
        used |= height < 0.9F;
        if (design.isCage()) { // (it bends if it's forced, and sticks if it isn't pushed)
            chipped += Math.max(0.0F, Math.abs(hold - wants(1.0F - height)) - easy()) * 0.085F / rounds;
        }
        if (height > 0.0F) {
            return;
        }
        landed[set] = speed;
        right[set] = north == wantsNorth();
        chipped += Math.min(1.0F, Math.max(0.0F, speed - SOFT) / 0.02F) / rounds;
        wrong += right[set] ? 0.0F : 1.0F / rounds;
        slow += Mth.clamp((spent - SLOW) / 100.0F, 0.0F, 1.0F) / rounds;
        set++;
        pause = PAUSE;
        if (set >= rounds) {
            heating = true;
        } else {
            pick();
        }
    }

    @Override
    public String stage() {
        return heating ? design.sleeve() == RotorDesign.Sleeve.NONE ? "glue" : "sleeve" : design.isCage() ? "bars" : "magnets";
    }

    @Override
    public int rounds() {
        return heating ? 1 : rounds;
    }

    @Override
    public int round() {
        return heating ? 1 : Math.min(set + 1, rounds);
    }

    /** How many go in at a time. */
    public int together() {
        return design.count() / rounds;
    }

    public int done() {
        return set;
    }

    public float height() {
        return height;
    }

    /** How fast it's going down, and how hard it's held back. */
    public float speed() {
        return speed;
    }

    public float hold() {
        return hold;
    }

    public boolean isNorth() {
        return north;
    }

    /** Whether it's being turned over just now: 1 for only just begun, to 0. */
    public float turning() {
        return turned / 6.0F;
    }

    public boolean canTurn() {
        return !heating && !design.isCage() && height > ROOM && pause == 0;
    }

    /** How fast the one numbered {@code which} went in, and whether it's the right way up. */
    public float landed(int which) {
        return landed[which];
    }

    public boolean isRight(int which) {
        return right[which];
    }

    public boolean isPaused() {
        return pause > 0;
    }

    public Oven oven() {
        return oven;
    }

    @Override
    protected String[] names() {
        return NAMES;
    }

    @Override
    protected float[] faults() {
        float left = over ? 0.0F : heating ? 14.0F * (1.0F - oven.set()) : 20.0F + 50.0F * (rounds - set) / rounds;
        return new float[] {chipped * 46.0F, Math.min(60.0F, wrong * 90.0F), slow * 10.0F, oven.scorched(), oven.cooled(), left};
    }

    @Override
    public int practiced() {
        if (heating) {
            return input(oven.practiced(), 0.5F);
        }
        if (canTurn() && north != wantsNorth() && turned == 0) {
            return NEXT;
        }
        return input(false, wants(1.0F - height + 0.012F));
    }
}
