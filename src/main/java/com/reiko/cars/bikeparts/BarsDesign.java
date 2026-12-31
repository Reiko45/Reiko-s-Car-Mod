package com.reiko.cars.bikeparts;

import com.reiko.cars.custom.BikeStance;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.glass.ShareCode;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * A motorcycle's handlebars as somebody's drawn them up at a Motorcycle Bench: which way the tube goes on the right ({@link Bend}; the left's the same turned over),
 * how thick it is, and what's on it. What color it's painted isn't in here.
 */
public record BarsDesign(Bend bend, int gauge, Brace brace, Grips grips, Ends ends, Metal metal, Finish finish) implements BikePartDesign {
    /** The part that's handlebars of somebody's own. */
    public static final String PART = "bars_handmade";
    /** What its {@link #code} starts with, and what one to share does. */
    public static final String LETTER = "z";
    public static final String MARK = "RKZ1-";
    private static final int BYTES = 14;
    /** How many inches one of the model's pixels is on handlebars, which are as wide as they'd be on a real one. */
    public static final float INCHES = 1.6F;
    /** Half as thick as the tube is, by its gauge; and the thickest gauge there is. */
    private static final float[] HALF = {0.34F, 0.4F, 0.46F, 0.54F};
    public static final int THICKEST = HALF.length - 1;

    /** An ordinary one. (Asked for when it's needed: whichever of this and {@link Preset} is loaded first needs the other.) */
    public static BarsDesign plain() {
        return Preset.STREET.design;
    }

    // ---- which way it goes ----

    /** What can be pulled about on it: the two bends there are on each side, and the middle of the grip. */
    public enum Spot {
        INNER(new int[] {5, -6, -18}, new int[] {26, 58, 24}), OUTER(new int[] {8, -18, -18}, new int[] {33, 66, 34}), GRIP(new int[] {22, -20, -10}, new int[] {42, 66, 38});

        final int[] least;
        final int[] most;

        Spot(int[] least, int[] most) {
            this.least = least;
            this.most = most;
        }
    }

    /** What nobody could make, or ride with. */
    public enum Trouble {
        /** It'd kink instead of bending; it goes through the fork's legs or their clamp; and hands would hit the tank when it's turned, or have nowhere to go. */
        KINK, FORK, TANK, SHORT
    }

    /**
     * Which way the tube goes. Lengths are in quarters of the model's pixels from the middle of the top clamp, as the fork leans: x to the right, y up along the
     * fork, and z back from it.
     *
     * @param inner the first bend after the risers
     * @param outer the next one
     * @param grip the middle of the grip
     * @param sweep how far back the grip's end points, in {@link #STEP}s
     * @param droop how far down it does
     * @param lift how high the risers are
     */
    public record Bend(List<Integer> inner, List<Integer> outer, List<Integer> grip, int sweep, int droop, int lift) {
        public static final float QUARTER = 0.25F;
        public static final int STEP = 5;
        private static final int SWEPT = 14;
        private static final int RAISED = -6;
        private static final int DROOPED = 8;
        private static final int LOWEST = 3;
        private static final int HIGHEST = 26;
        /** How far a grip goes in from its middle, and out; and how far on from there the tube is straight. */
        public static final float IN = 1.6F;
        public static final float OUT = 1.4F;
        /** Where the risers are, across and back. */
        static final float APART = 1.2F;
        static final float BACK = BikeStance.OFF - 0.5F;

        public Bend {
            inner = List.copyOf(inner);
            outer = List.copyOf(outer);
            grip = List.copyOf(grip);
        }

        static Bend of(float[] inner, float[] outer, float[] grip, int sweep, int droop, float lift) {
            return new Bend(quarters(inner), quarters(outer), quarters(grip), sweep / STEP, droop / STEP, Math.round(lift / QUARTER));
        }

        private static List<Integer> quarters(float[] at) {
            return List.of(Math.round(at[0] / QUARTER), Math.round(at[1] / QUARTER), Math.round(at[2] / QUARTER));
        }

        private List<Integer> spot(Spot spot) {
            return switch (spot) {
                case INNER -> inner;
                case OUTER -> outer;
                case GRIP -> grip;
            };
        }

        /** Where {@code spot} is, on the right. */
        public float[] at(Spot spot) {
            List<Integer> is = spot(spot);
            return new float[] {is.get(0) * QUARTER, is.get(1) * QUARTER, is.get(2) * QUARTER};
        }

        /** The same with {@code spot} as near {@code to} as it can be. */
        public Bend with(Spot spot, float[] to) {
            List<Integer> now = quarters(to);
            List<Integer> out = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                out.add(Math.clamp(now.get(i), spot.least[i], spot.most[i]));
            }
            return new Bend(spot == Spot.INNER ? out : inner, spot == Spot.OUTER ? out : outer, spot == Spot.GRIP ? out : grip, sweep, droop, lift);
        }

        public Bend withSweep(int sweep) {
            return new Bend(inner, outer, grip, Math.clamp(sweep, 0, SWEPT), droop, lift);
        }

        public Bend withDroop(int droop) {
            return new Bend(inner, outer, grip, sweep, Math.clamp(droop, RAISED, DROOPED), lift);
        }

        public Bend withLift(int lift) {
            return new Bend(inner, outer, grip, sweep, droop, Math.clamp(lift, LOWEST, HIGHEST));
        }

        boolean isPossible() {
            for (Spot spot : Spot.values()) {
                for (int i = 0; i < 3; i++) {
                    int is = spot(spot).get(i);
                    if (is < spot.least[i] || is > spot.most[i]) {
                        return false;
                    }
                }
            }
            return sweep >= 0 && sweep <= SWEPT && droop >= RAISED && droop <= DROOPED && lift >= LOWEST && lift <= HIGHEST;
        }

        /** Which way the grip points, out to the right. */
        public float[] points() {
            double back = Math.toRadians(sweep * STEP);
            double down = Math.toRadians(droop * STEP);
            return new float[] {(float) (Math.cos(back) * Math.cos(down)), (float) -Math.sin(down), (float) (Math.sin(back) * Math.cos(down))};
        }

        /** How high the tube is where it's clamped. */
        public float high() {
            return lift * QUARTER + 0.1F;
        }

        /** Every corner there is on the right, from the middle of it to the grip's end. */
        public float[][] corners() {
            float[] on = points();
            float[] middle = at(Spot.GRIP);
            return new float[][] {{0.0F, high(), BACK}, {APART + 0.3F, high(), BACK}, at(Spot.INNER), at(Spot.OUTER), Way.along(middle, on, -IN - 0.3F), Way.along(middle, on, OUT)};
        }

        /** How sharply it turns at each bend that somebody has to make, in degrees: at the first, and at the second. */
        public float[] turns() {
            float[][] at = corners();
            return new float[] {Way.turn(at[1], at[2], at[3]), Way.turn(at[2], at[3], at[4])};
        }

        /** How long a tube it takes, both sides of it. */
        public float length() {
            float[][] at = corners();
            float out = 0.0F;
            for (int i = 1; i < at.length; i++) {
                out += Way.size(Way.minus(at[i], at[i - 1]));
            }
            return out * 2.0F;
        }
    }

    /** Half as thick as its tube is. */
    public float half() {
        return HALF[gauge];
    }

    /** What's wrong with it, or null. */
    @Nullable
    public Trouble trouble() {
        float[][] at = bend.corners();
        // A bend uses up some of the straight on either side of it: more, the sharper it is.
        float[] uses = new float[at.length];
        for (int i = 1; i < at.length - 1; i++) {
            float turn = Way.turn(at[i - 1], at[i], at[i + 1]);
            if (turn > 122.0F) {
                return Trouble.KINK;
            }
            uses[i] = half() * 1.5F * (float) Math.tan(Math.toRadians(turn / 2.0F));
        }
        for (int i = 1; i < at.length; i++) {
            if (Way.size(Way.minus(at[i], at[i - 1])) < uses[i] + uses[i - 1] - 0.02F) {
                return i == at.length - 1 ? Trouble.SHORT : Trouble.KINK;
            }
        }
        for (int i = 1; i < at.length; i++) {
            for (int k = 0; k <= 8; k++) {
                float[] p = Way.mix(at[i - 1], at[i], k / 8.0F);
                boolean leg = p[1] < 0.5F && Math.hypot(p[0] - BikeStance.LEGS, p[2]) < 0.8F + half();
                boolean clamp = p[1] < 0.35F + half() * 0.5F && p[1] > -BikeStance.CLAMP - 0.4F && p[0] < 3.0F && p[2] > -1.0F && p[2] < 2.2F;
                if (leg || clamp) {
                    return Trouble.FORK;
                }
            }
        }
        // (With the bars all the way over, whoever's hand is nearer the tank needs room for it.)
        float[] near = at[at.length - 2];
        if (near[0] < 2.6F) {
            return Trouble.SHORT;
        }
        return near[1] < 1.4F && near[2] > 2.6F && near[0] < 5.2F ? Trouble.TANK : null;
    }

    @Override
    public boolean isSound() {
        return trouble() == null;
    }

    // ---- what's on it ----

    /** What goes across between its two sides. */
    public enum Brace {
        NONE(0.0F, 0.0F), BAR(0.4F, 5.0F), PADDED(0.6F, 8.0F);

        final float heavy;
        final float worth;

        Brace(float heavy, float worth) {
            this.heavy = heavy;
            this.worth = worth;
        }

        public Component displayName() {
            return BikePartDesign.word("brace", this);
        }
    }

    public enum Grips {
        /** Ribbed rubber; wound leather; the old sort with squares on it; and soft fat foam. */
        RUBBER(1.0F), LEATHER(6.0F), WAFFLE(3.0F), FOAM(2.0F);

        final float worth;

        Grips(float worth) {
            this.worth = worth;
        }

        public Component displayName() {
            return BikePartDesign.word("grips", this);
        }
    }

    /** What's on the ends of it: a cap, a weight to keep it from buzzing, or streamers. */
    public enum Ends {
        PLAIN(0.0F, 0.0F), WEIGHTS(0.5F, 4.0F), STREAMERS(0.0F, 2.0F);

        final float heavy;
        final float worth;

        Ends(float heavy, float worth) {
            this.heavy = heavy;
            this.worth = worth;
        }

        public Component displayName() {
            return BikePartDesign.word("ends", this);
        }
    }

    /** What it's bent out of. */
    public enum Metal {
        /** Stays where it's put, and weighs what it weighs. */
        STEEL(1.0F, 0.025F, 0xA4A9B1, 0.0F),
        /** Thinner for being stronger, so it weighs less; it springs back more. */
        CHROMOLY(0.76F, 0.05F, 0x8E949D, 7.0F),
        ALUMINUM(0.48F, 0.075F, 0xC8CCD2, 12.0F),
        /** Next to nothing, and it fights back. */
        TITANIUM(0.5F, 0.1F, 0xB9B2AD, 34.0F);

        final float heavy;
        /** How much of a bend it takes back when it's let go. */
        public final float springs;
        public final int color;
        final float worth;

        Metal(float heavy, float springs, int color, float worth) {
            this.heavy = heavy;
            this.springs = springs;
            this.color = color;
            this.worth = worth;
        }

        public Component displayName() {
            return BikePartDesign.word("tube", this);
        }
    }

    /** What's over that. */
    public enum Finish {
        CHROME(8.0F), BLACK(2.0F), PAINT(4.0F), BRUSHED(1.0F);

        final float worth;

        Finish(float worth) {
            this.worth = worth;
        }

        public Component displayName() {
            return BikePartDesign.word("bars_finish", this);
        }
    }

    @Override
    public String part() {
        return PART;
    }

    /** "Titanium Handlebars". */
    @Override
    public Component displayName() {
        return Component.translatable("bikeparts.reikocars.bars", metal.displayName());
    }

    @Override
    public BikeWork work() {
        return new BarsWork(this);
    }

    // ---- as text ----

    @Override
    public String code() {
        byte[] out = new byte[BYTES];
        int at = 0;
        for (Spot spot : Spot.values()) {
            for (int each : bend.spot(spot)) {
                out[at++] = (byte) each;
            }
        }
        out[at++] = (byte) bend.sweep;
        out[at++] = (byte) bend.droop;
        out[at++] = (byte) bend.lift;
        out[at++] = (byte) (gauge | brace.ordinal() << 2 | grips.ordinal() << 4 | ends.ordinal() << 6);
        out[at] = (byte) (metal.ordinal() | finish.ordinal() << 2);
        return LETTER + Base64.getUrlEncoder().withoutPadding().encodeToString(out);
    }

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    public static BarsDesign of(String code) {
        if (!code.startsWith(LETTER) || code.length() > 40) {
            return null;
        }
        byte[] bytes;
        try {
            bytes = Base64.getUrlDecoder().decode(code.substring(LETTER.length()));
        } catch (IllegalArgumentException e) {
            return null;
        }
        if (bytes.length != BYTES) {
            return null;
        }
        List<List<Integer>> spots = new ArrayList<>();
        for (int i = 0; i < 9; i += 3) {
            spots.add(List.of((int) bytes[i], (int) bytes[i + 1], (int) bytes[i + 2]));
        }
        Bend bend = new Bend(spots.get(0), spots.get(1), spots.get(2), bytes[9], bytes[10], bytes[11]);
        int on = bytes[12] & 255;
        int is = bytes[13] & 255;
        if (!bend.isPossible() || (on >> 2 & 3) >= Brace.values().length || on >> 6 >= Ends.values().length || is >> 4 != 0) {
            return null;
        }
        return new BarsDesign(bend, on & 3, Brace.values()[on >> 2 & 3], Grips.values()[on >> 4 & 3], Ends.values()[on >> 6], Metal.values()[is & 3], Finish.values()[is >> 2]);
    }

    @Override
    public String share() {
        return ShareCode.of(MARK, code().substring(LETTER.length()));
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static BarsDesign shared(String text) {
        String code = ShareCode.read(MARK, text);
        return code == null ? null : of(LETTER + code);
    }

    // ---- what it comes to ----

    /** How wide it is from end to end, and how far the grips are above the clamp, in inches. */
    public int wide() {
        return Math.round((bend.at(Spot.GRIP)[0] + Bend.OUT * bend.points()[0]) * 2.0F * INCHES);
    }

    public int high() {
        return Math.round(bend.at(Spot.GRIP)[1] * INCHES);
    }

    /** What it weighs, in kilograms. */
    public float mass() {
        float tube = bend.length() * half() * 0.17F;
        return Math.round((tube * metal.heavy + 0.4F + bend.lift * 0.03F + brace.heavy + ends.heavy) * 10.0F) / 10.0F;
    }

    /** How much quicker it turns with them: wide ones have the leverage, low ones the feel, and ones up in the air have neither. */
    public float turn() {
        float[] grip = bend.at(Spot.GRIP);
        float out = 0.012F + 0.045F * (grip[0] - 8.2F) + 0.045F * Math.max(0.0F, 0.6F - grip[1]) - 0.011F * Math.max(0.0F, grip[1] - 4.0F) - 0.008F * Math.max(0.0F, grip[2] - 2.6F);
        out += (brace == Brace.NONE ? 0.0F : 0.01F) + (gauge - 1) * 0.004F + (1.0F - metal.heavy) * 0.008F;
        return Math.round(Math.clamp(out, -0.09F, 0.07F) * 1000.0F) / 1000.0F;
    }

    /** What it does to how it goes through the air: the higher somebody's hands are, the more of them there is in the wind. */
    public float drag() {
        float[] grip = bend.at(Spot.GRIP);
        float out = 0.0125F * grip[1] - 0.045F + 0.006F * Math.max(0.0F, grip[2] - 2.0F) + 0.008F * (grip[0] - 8.2F);
        return Math.round(Math.clamp(out, -0.09F, 0.16F) * 1000.0F) / 1000.0F;
    }

    /** How somebody sits with them, as the end of a language key. */
    public String sits() {
        float high = bend.at(Spot.GRIP)[1];
        return high > 13.0F ? "sky" : high > 9.5F ? "ears" : high > 6.0F ? "shoulders" : high > 3.4F ? "chest" : high > 1.0F ? "forward" : "tucked";
    }

    @Override
    public List<SizedIngredient> materials() {
        List<SizedIngredient> out = new ArrayList<>();
        int much = Math.clamp(Math.round(bend.length() / 11.0F), 2, 6);
        switch (metal) {
            case STEEL -> out.add(PartDesign.some("c:ingots/iron", much));
            case CHROMOLY -> {
                out.add(PartDesign.some("c:ingots/iron", much));
                out.add(PartDesign.some("minecraft:coals", 2));
            }
            case ALUMINUM -> {
                out.add(PartDesign.some("c:ingots/iron", Math.max(2, much - 1)));
                out.add(PartDesign.some("c:gems/lapis", 2));
            }
            case TITANIUM -> {
                out.add(PartDesign.some("c:ingots/iron", Math.max(2, much - 1)));
                out.add(PartDesign.some("c:gems/amethyst", 3));
            }
        }
        out.add(PartDesign.some("c:dusts/redstone", 2)); // (the wires inside)
        if (finish == Finish.CHROME) {
            out.add(PartDesign.some("c:gems/quartz", 1));
        }
        out.add(grips == Grips.LEATHER ? PartDesign.some("c:leathers", 1) : PartDesign.some("c:slime_balls", 1));
        if (brace == Brace.PADDED || ends == Ends.STREAMERS) {
            out.add(PartDesign.some("minecraft:wool", brace == Brace.PADDED && ends == Ends.STREAMERS ? 2 : 1));
        }
        return out;
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        stats.put("bike", 1.0F);
        stats.put("turn", turn());
        stats.put("drag", drag());
        float worth = 5.0F + metal.worth + finish.worth + brace.worth + grips.worth + ends.worth + 0.12F * bend.length();
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass(), List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), null, this);
    }

    // ---- one like it ----

    public BarsDesign withBend(Bend bend) {
        return new BarsDesign(bend, gauge, brace, grips, ends, metal, finish);
    }

    public BarsDesign withGauge(int gauge) {
        return new BarsDesign(bend, Math.clamp(gauge, 0, THICKEST), brace, grips, ends, metal, finish);
    }

    public BarsDesign withBrace(Brace brace) {
        return new BarsDesign(bend, gauge, brace, grips, ends, metal, finish);
    }

    public BarsDesign withGrips(Grips grips) {
        return new BarsDesign(bend, gauge, brace, grips, ends, metal, finish);
    }

    public BarsDesign withEnds(Ends ends) {
        return new BarsDesign(bend, gauge, brace, grips, ends, metal, finish);
    }

    public BarsDesign withMetal(Metal metal) {
        return new BarsDesign(bend, gauge, brace, grips, ends, metal, finish);
    }

    public BarsDesign withFinish(Finish finish) {
        return new BarsDesign(bend, gauge, brace, grips, ends, metal, finish);
    }

    /** All that are ready made: for the creative menu. */
    public static List<BarsDesign> samples() {
        return java.util.Arrays.stream(Preset.values()).map(preset -> preset.design).toList();
    }

    /** Ones to start from. */
    public enum Preset {
        /** Ordinary ones; flat across; wide with a brace; and turned over and dropped. */
        STREET(new float[] {3.0F, 1.75F, 0.5F}, new float[] {5.0F, 3.25F, 1.0F}, new float[] {8.25F, 3.25F, 2.5F}, 15, 5, 1.25F, 1, Brace.NONE, Grips.RUBBER, Ends.PLAIN, Metal.STEEL, Finish.BLACK),
        DRAG(new float[] {3.0F, 2.0F, 0.5F}, new float[] {5.25F, 2.25F, 0.5F}, new float[] {8.25F, 2.25F, 1.0F}, 5, 0, 2.0F, 2, Brace.NONE, Grips.RUBBER, Ends.PLAIN, Metal.STEEL, Finish.CHROME),
        TRACKER(new float[] {3.0F, 2.0F, 0.5F}, new float[] {5.0F, 4.5F, 0.75F}, new float[] {8.75F, 4.5F, 2.25F}, 15, 5, 1.5F, 1, Brace.PADDED, Grips.WAFFLE, Ends.PLAIN, Metal.ALUMINUM, Finish.PAINT),
        CLUBMAN(new float[] {3.0F, 1.25F, -1.5F}, new float[] {4.5F, 0.25F, -2.0F}, new float[] {7.25F, -1.75F, 1.5F}, 25, 10, 1.0F, 1, Brace.NONE, Grips.LEATHER, Ends.WEIGHTS, Metal.CHROMOLY, Finish.BRUSHED),
        /** Hands up by the ears; up and then out, all corners; all the way back to whoever's on it; and a boy's first bicycle's. */
        APE(new float[] {3.5F, 2.25F, 0.25F}, new float[] {5.75F, 10.75F, 1.0F}, new float[] {8.75F, 11.0F, 4.0F}, 25, 5, 1.5F, 1, Brace.NONE, Grips.RUBBER, Ends.PLAIN, Metal.STEEL, Finish.CHROME),
        ZED(new float[] {2.75F, 1.5F, 0.75F}, new float[] {3.0F, 7.75F, 1.0F}, new float[] {8.0F, 7.75F, 2.0F}, 5, 0, 1.25F, 2, Brace.NONE, Grips.RUBBER, Ends.PLAIN, Metal.STEEL, Finish.BLACK),
        BUCKHORN(new float[] {3.25F, 2.5F, -0.5F}, new float[] {6.25F, 5.5F, 0.5F}, new float[] {7.75F, 4.25F, 5.5F}, 60, 10, 1.5F, 1, Brace.NONE, Grips.WAFFLE, Ends.PLAIN, Metal.STEEL, Finish.CHROME),
        BANANA(new float[] {2.5F, 2.25F, 0.0F}, new float[] {4.25F, 9.0F, -0.25F}, new float[] {6.75F, 9.0F, 3.5F}, 50, 0, 1.5F, 0, Brace.BAR, Grips.FOAM, Ends.STREAMERS, Metal.STEEL, Finish.CHROME);

        public final BarsDesign design;

        Preset(float[] inner, float[] outer, float[] grip, int sweep, int droop, float lift, int gauge, Brace brace, Grips grips, Ends ends, Metal metal, Finish finish) {
            this.design = new BarsDesign(Bend.of(inner, outer, grip, sweep, droop, lift), gauge, brace, grips, ends, metal, finish);
        }

        public Component displayName() {
            return BikePartDesign.word("bars_preset", this);
        }
    }
}
