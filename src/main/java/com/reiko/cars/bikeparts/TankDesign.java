package com.reiko.cars.bikeparts;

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
 * A motorcycle's gas tank as somebody's drawn it up at a Motorcycle Bench: how high, how wide and how low it is at five places along the backbone ({@link Form}),
 * and what's on it. What color it's painted isn't in here.
 */
public record TankDesign(Form form, Cap cap, Top top, Sides sides, Metal metal, Finish finish) implements BikePartDesign {
    /** The part that's a tank of somebody's own. */
    public static final String PART = "tank_handmade";
    /** What its {@link #code} starts with, and what one to share does. */
    public static final String LETTER = "m";
    public static final String MARK = "RKM1-";
    private static final int BYTES = Form.STATIONS * 3 + 3;
    /** How many of the model's pixels, each way, there are to a bucket. */
    private static final float BUCKET = 70.0F;
    /** The least anybody'd bother to make one for, in buckets. */
    public static final float LEAST = 0.75F;

    /** An ordinary one. (Asked for when it's needed: whichever of this and {@link Preset} is loaded first needs the other.) */
    public static TankDesign plain() {
        return Preset.TEARDROP.design;
    }

    // ---- its shape ----

    /** What can be pulled about at each place along it: the top of it, how far out its sides are, and how far down they go. */
    public enum Line {
        TOP(new int[] {18, 20, 20, 16, 10}, new int[] {48, 60, 58, 46, 30}), WIDE(new int[] {6, 10, 10, 8, 5}, new int[] {21, 36, 38, 30, 20}), LOW(new int[] {-2, -13, -15, -10, -4}, new int[] {10, 10, 10, 8, 8});

        final int[] least;
        final int[] most;

        Line(int[] least, int[] most) {
            this.least = least;
            this.most = most;
        }
    }

    /**
     * How it's shaped. Lengths are in eighths of the model's pixels, for a tank as long as an ordinary one, {@link #LONG}: up from the middle of the backbone, and out from it.
     *
     * @param round how round it is, 0 (a box with its corners off) to {@link #ROUNDEST}
     * @param dents how deep the dents for a rider's knees are, 0 to {@link #DEEPEST}
     */
    public record Form(List<Integer> tops, List<Integer> wides, List<Integer> lows, int round, int dents) {
        public static final int STATIONS = 5;
        public static final float EIGHTH = 0.125F;
        /** How far along it each of those is; and how long it is. */
        public static final float[] AT = {0.0F, 0.18F, 0.45F, 0.74F, 1.0F};
        public static final float LONG = 9.0F;
        public static final int ROUNDEST = 8;
        public static final int DEEPEST = 6;
        /** The least there has to be from its bottom to its top. */
        private static final int THIN = 9;
        /** How far up it's widest; and how far round, in degrees, its side ends and its flat underside begins. */
        private static final float BELLY = 0.42F;
        private static final float UNDER = -58.0F;
        /** Where knees go. */
        private static final float KNEES = 0.72F;

        public Form {
            tops = List.copyOf(tops);
            wides = List.copyOf(wides);
            lows = List.copyOf(lows);
        }

        static Form of(int[] tops, int[] wides, int[] lows, int round, int dents) {
            return new Form(list(tops), list(wides), list(lows), round, dents);
        }

        private static List<Integer> list(int[] of) {
            return java.util.Arrays.stream(of).boxed().toList();
        }

        public List<Integer> line(Line line) {
            return switch (line) {
                case TOP -> tops;
                case WIDE -> wides;
                case LOW -> lows;
            };
        }

        /** The same with {@code line} at {@code to} there, or as near as it can be. */
        public Form with(Line line, int station, int to) {
            List<Integer> now = new ArrayList<>(line(line));
            int least = line.least[station];
            int most = line.most[station];
            if (line == Line.TOP) {
                least = Math.max(least, lows.get(station) + THIN);
            } else if (line == Line.LOW) {
                most = Math.min(most, tops.get(station) - THIN);
            }
            now.set(station, Math.clamp(to, least, most));
            return new Form(line == Line.TOP ? now : tops, line == Line.WIDE ? now : wides, line == Line.LOW ? now : lows, round, dents);
        }

        /** All of {@code line} moved over by {@code by}. */
        public Form moved(Line line, int by) {
            Form out = this;
            for (int i = 0; i < STATIONS; i++) {
                out = out.with(line, i, line(line).get(i) + by);
            }
            return out;
        }

        public Form withRound(int round) {
            return new Form(tops, wides, lows, Math.clamp(round, 0, ROUNDEST), dents);
        }

        public Form withDents(int dents) {
            return new Form(tops, wides, lows, round, Math.clamp(dents, 0, DEEPEST));
        }

        boolean isPossible() {
            for (Line line : Line.values()) {
                for (int i = 0; i < STATIONS; i++) {
                    int is = line(line).get(i);
                    if (is < line.least[i] || is > line.most[i]) {
                        return false;
                    }
                }
            }
            for (int i = 0; i < STATIONS; i++) {
                if (tops.get(i) - lows.get(i) < THIN) {
                    return false;
                }
            }
            return round >= 0 && round <= ROUNDEST && dents >= 0 && dents <= DEEPEST;
        }

        /** {@code line}, in pixels, {@code t} of the way along: a curve through all five places, that never goes past any of them. */
        public float at(Line line, float t) {
            List<Integer> all = line(line);
            int i = 0;
            while (i < STATIONS - 2 && t > AT[i + 1]) {
                i++;
            }
            float h = AT[i + 1] - AT[i];
            float u = Math.clamp((t - AT[i]) / h, 0.0F, 1.0F);
            float a = all.get(i);
            float b = all.get(i + 1);
            float u2 = u * u;
            float u3 = u2 * u;
            return EIGHTH * (a * (2.0F * u3 - 3.0F * u2 + 1.0F) + b * (3.0F * u2 - 2.0F * u3) + h * (slope(all, i) * (u3 - 2.0F * u2 + u) + slope(all, i + 1) * (u3 - u2)));
        }

        private static float slope(List<Integer> all, int i) {
            float before = i == 0 ? 0.0F : (all.get(i) - all.get(i - 1)) / (AT[i] - AT[i - 1]);
            float after = i == STATIONS - 1 ? 0.0F : (all.get(i + 1) - all.get(i)) / (AT[i + 1] - AT[i]);
            if (i == 0 || i == STATIONS - 1) {
                return (before + after) * 0.9F;
            }
            return before * after <= 0.0F ? 0.0F : 2.0F * before * after / (before + after);
        }

        /** How square its corners are: 2 is as round as a pipe. */
        private float corners() {
            return 2.0F + (ROUNDEST - round) * 0.6F;
        }

        /** The middle of it there: where it's widest. */
        public float belly(float t) {
            float low = at(Line.LOW, t);
            return low + (at(Line.TOP, t) - low) * BELLY;
        }

        /** {x, y} of its skin on the right {@code t} of the way along, {@code turn} degrees round: 90 is the top, 0 the side, and {@link #UNDER} where the flat bottom starts. */
        public float[] skin(float t, float turn) {
            double a = Math.toRadians(turn);
            float cos = (float) Math.cos(a);
            float sin = (float) Math.sin(a);
            float power = 2.0F / corners();
            float middle = belly(t);
            float tall = sin >= 0.0F ? at(Line.TOP, t) - middle : middle - at(Line.LOW, t);
            float x = at(Line.WIDE, t) * (float) Math.pow(Math.max(0.0F, cos), power);
            float dent = dents * 0.2F * (float) Math.exp(-Math.pow((t - KNEES) / 0.15F, 2.0)) * (float) Math.exp(-Math.pow((turn - 4.0F) / 34.0F, 2.0));
            return new float[] {Math.max(x * 0.6F, x - dent), middle + tall * Math.signum(sin) * (float) Math.pow(Math.abs(sin), power)};
        }

        /** How high its top is there, {@code x} from the middle. */
        public float height(float t, float x) {
            float middle = belly(t);
            float wide = Math.max(0.01F, at(Line.WIDE, t));
            float n = corners();
            return middle + (at(Line.TOP, t) - middle) * (float) Math.pow(Math.max(0.0F, 1.0F - Math.pow(Math.min(1.0F, Math.abs(x) / wide), n)), 1.0F / n);
        }

        /** Which way round, in degrees, the skin goes from its top to its flat bottom, {@code share} of the way. */
        public static float round(float share) {
            return 90.0F + (UNDER - 90.0F) * share;
        }

        /** All there is inside it, in the model's pixels, for one that long. */
        public float volume() {
            float all = 0.0F;
            int steps = 24;
            for (int i = 0; i < steps; i++) {
                float t = (i + 0.5F) / steps;
                float area = 0.0F;
                float[] last = skin(t, 90.0F);
                for (int k = 1; k <= 12; k++) {
                    float[] next = skin(t, round(k / 12.0F));
                    area += (last[0] + next[0]) * (last[1] - next[1]);
                    last = next;
                }
                all += area * LONG / steps;
            }
            return all;
        }
    }

    // ---- what's on it ----

    /** What the gas goes in under. */
    public enum Cap {
        /** A chrome one that flips up; one that's level with the tank and bolted in; one each side of the middle; and a big one that snaps open. */
        FLIP(0.0F), FLUSH(4.0F), TWIN(5.0F), MONZA(9.0F);

        final float worth;

        Cap(float worth) {
            this.worth = worth;
        }

        public Component displayName() {
            return BikePartDesign.word("cap", this);
        }
    }

    /** What runs along the top of it. */
    public enum Top {
        NONE, STRIP, STRAP, CONSOLE;

        public Component displayName() {
            return BikePartDesign.word("top", this);
        }
    }

    /** What's on each side: rubber for knees, a panel of chrome further forward, or both. */
    public enum Sides {
        PLAIN, RUBBER, CHROME, BOTH;

        public boolean isRubber() {
            return this == RUBBER || this == BOTH;
        }

        public boolean isChrome() {
            return this == CHROME || this == BOTH;
        }

        public Component displayName() {
            return BikePartDesign.word("sides", this);
        }
    }

    /** What it's hammered out of. */
    public enum Metal {
        /** Heavy, cheap and forgiving. */
        STEEL(1.0F, 0.15F, 1.0F, 0xA4A9B1, 0.0F),
        /** Hardly weighs anything and gives way at every blow; it's quick to burn through as well. */
        ALUMINUM(0.42F, 0.2F, 1.3F, 0xC8CCD2, 12.0F),
        /** Hard work, and it never rusts. */
        STAINLESS(1.02F, 0.11F, 1.1F, 0xC6CACF, 14.0F),
        /** Soft as butter. Nobody paints one. */
        COPPER(1.14F, 0.19F, 0.86F, 0xC97B4A, 22.0F);

        /** What it weighs, against steel; how much deeper a blow makes it; and how quickly it melts. */
        final float heavy;
        public final float gives;
        final float melts;
        public final int color;
        final float worth;

        Metal(float heavy, float gives, float melts, int color, float worth) {
            this.heavy = heavy;
            this.gives = gives;
            this.melts = melts;
            this.color = color;
            this.worth = worth;
        }

        public Component displayName() {
            return BikePartDesign.word("metal", this);
        }
    }

    /** What's over that. */
    public enum Finish {
        PAINT(4.0F), POLISHED(8.0F), BRUSHED(3.0F);

        final float worth;

        Finish(float worth) {
            this.worth = worth;
        }

        public Component displayName() {
            return BikePartDesign.word("finish", this);
        }
    }

    @Override
    public String part() {
        return PART;
    }

    /** "Copper Gas Tank". */
    @Override
    public Component displayName() {
        return Component.translatable("bikeparts.reikocars.tank", metal.displayName());
    }

    @Override
    public BikeWork work() {
        return new TankWork(this);
    }

    // ---- as text ----

    @Override
    public String code() {
        byte[] out = new byte[BYTES];
        int at = 0;
        for (Line line : Line.values()) {
            for (int each : form.line(line)) {
                out[at++] = (byte) each;
            }
        }
        out[at++] = (byte) (form.round | form.dents << 4);
        out[at++] = (byte) (cap.ordinal() | top.ordinal() << 2 | sides.ordinal() << 4 | metal.ordinal() << 6);
        out[at] = (byte) finish.ordinal();
        return LETTER + Base64.getUrlEncoder().withoutPadding().encodeToString(out);
    }

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    public static TankDesign of(String code) {
        if (!code.startsWith(LETTER) || code.length() > 40) {
            return null;
        }
        byte[] bytes;
        try {
            bytes = Base64.getUrlDecoder().decode(code.substring(LETTER.length()));
        } catch (IllegalArgumentException e) {
            return null;
        }
        if (bytes.length != BYTES || bytes[BYTES - 1] < 0 || bytes[BYTES - 1] >= Finish.values().length) {
            return null;
        }
        int[][] lines = new int[3][Form.STATIONS];
        for (int i = 0; i < Form.STATIONS * 3; i++) {
            lines[i / Form.STATIONS][i % Form.STATIONS] = bytes[i];
        }
        Form form = Form.of(lines[0], lines[1], lines[2], bytes[BYTES - 3] & 15, bytes[BYTES - 3] >> 4 & 15);
        int all = bytes[BYTES - 2] & 255;
        return form.isPossible() ? new TankDesign(form, Cap.values()[all & 3], Top.values()[all >> 2 & 3], Sides.values()[all >> 4 & 3], Metal.values()[all >> 6], Finish.values()[bytes[BYTES - 1]]) : null;
    }

    @Override
    public String share() {
        return ShareCode.of(MARK, code().substring(LETTER.length()));
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static TankDesign shared(String text) {
        String code = ShareCode.read(MARK, text);
        return code == null ? null : of(LETTER + code);
    }

    // ---- what it comes to ----

    /** How much gas it holds, in buckets, to the nearest quarter. */
    public float buckets() {
        return Math.max(0.25F, Math.round(form.volume() / BUCKET * 4.0F) / 4.0F);
    }

    @Override
    public boolean isSound() {
        return buckets() >= LEAST;
    }

    /** What it weighs empty, in kilograms. */
    public float mass() {
        float skin = (float) Math.pow(form.volume(), 2.0 / 3.0) * 0.17F;
        float rest = (top == Top.CONSOLE ? 0.8F : 0.0F) + (cap == Cap.TWIN || cap == Cap.MONZA ? 0.4F : 0.2F);
        return Math.round((skin * metal.heavy + rest) * 10.0F) / 10.0F;
    }

    /** How much better it turns for how a rider's knees hold on to it, and how much worse for the weight that's up high. */
    public float turn() {
        float wide = form.at(Line.WIDE, 0.74F);
        float grip = 0.008F * form.dents + (sides.isRubber() ? 0.01F : 0.0F) - 0.018F * Math.max(0.0F, wide - 2.9F);
        return Math.round((grip - 0.012F * Math.max(0.0F, buckets() - 3.5F)) * 1000.0F) / 1000.0F;
    }

    /** What it does to how it goes through the air: there's something to hide behind if it's high at the front, and a wide one's in the way. */
    public float drag() {
        float hide = Math.clamp((form.at(Line.TOP, 0.3F) - 4.9F) * 0.02F, 0.0F, 0.04F);
        return Math.round((Math.max(0.0F, form.at(Line.WIDE, 0.3F) - 3.7F) * 0.03F - hide) * 1000.0F) / 1000.0F;
    }

    @Override
    public List<SizedIngredient> materials() {
        List<SizedIngredient> out = new ArrayList<>();
        int much = Math.clamp(Math.round(form.volume() / 60.0F), 2, 8) + (cap == Cap.TWIN ? 1 : 0);
        switch (metal) {
            case STEEL -> out.add(PartDesign.some("c:ingots/iron", much));
            case ALUMINUM -> {
                out.add(PartDesign.some("c:ingots/iron", Math.max(2, much - 1)));
                out.add(PartDesign.some("c:gems/lapis", 3));
            }
            case STAINLESS -> {
                out.add(PartDesign.some("c:ingots/iron", much));
                out.add(PartDesign.some("c:gems/quartz", 2));
            }
            case COPPER -> out.add(PartDesign.some("c:ingots/copper", much * 2));
        }
        out.add(PartDesign.some("c:buckets/empty", 1));
        int quartz = (cap == Cap.MONZA ? 1 : 0) + (top == Top.CONSOLE ? 2 : top == Top.STRIP ? 1 : 0) + (sides.isChrome() ? 2 : 0);
        if (quartz > 0 && metal != Metal.STAINLESS) {
            out.add(PartDesign.some("c:gems/quartz", quartz));
        }
        if (top == Top.STRAP) {
            out.add(PartDesign.some("c:leathers", 1));
        }
        if (sides.isRubber()) {
            out.add(PartDesign.some("c:slime_balls", 1));
        }
        return out;
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        stats.put("tank", buckets());
        stats.put("bike", 1.0F);
        stats.put("turn", turn());
        stats.put("drag", drag());
        float worth = 12.0F + metal.worth + cap.worth + finish.worth + 2.0F * buckets() + (sides == Sides.PLAIN ? 0.0F : 4.0F) + (top == Top.NONE ? 0.0F : 4.0F);
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass(), List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), null, this);
    }

    // ---- one like it ----

    public TankDesign withForm(Form form) {
        return new TankDesign(form, cap, top, sides, metal, finish);
    }

    public TankDesign withCap(Cap cap) {
        return new TankDesign(form, cap, top, sides, metal, finish);
    }

    public TankDesign withTop(Top top) {
        return new TankDesign(form, cap, top, sides, metal, finish);
    }

    public TankDesign withSides(Sides sides) {
        return new TankDesign(form, cap, top, sides, metal, finish);
    }

    public TankDesign withMetal(Metal metal) {
        return new TankDesign(form, cap, top, sides, metal, finish);
    }

    public TankDesign withFinish(Finish finish) {
        return new TankDesign(form, cap, top, sides, metal, finish);
    }

    /** All that are ready made: for the creative menu. */
    public static List<TankDesign> samples() {
        return java.util.Arrays.stream(Preset.values()).map(preset -> preset.design).toList();
    }

    /** Ones to start from. */
    public enum Preset {
        /** The shape everyone thinks of; a long flat one with a dent for each knee; a small round one; and one as wide as the road. */
        TEARDROP(new int[] {29, 38, 38, 27, 13}, new int[] {15, 26, 28, 20, 8}, new int[] {5, -4, -6, -2, 3}, 7, 0, Cap.FLIP, Top.STRIP, Sides.PLAIN, Metal.STEEL, Finish.PAINT),
        CAFE(new int[] {32, 38, 39, 35, 25}, new int[] {17, 27, 28, 21, 15}, new int[] {1, -5, -5, -4, -2}, 4, 5, Cap.MONZA, Top.STRAP, Sides.RUBBER, Metal.ALUMINUM, Finish.BRUSHED),
        PEANUT(new int[] {28, 34, 34, 31, 22}, new int[] {11, 16, 17, 16, 9}, new int[] {7, 3, 3, 3, 6}, 8, 0, Cap.FLIP, Top.NONE, Sides.PLAIN, Metal.STEEL, Finish.PAINT),
        FAT(new int[] {30, 36, 35, 27, 17}, new int[] {19, 31, 34, 27, 15}, new int[] {0, -9, -11, -6, -1}, 6, 0, Cap.TWIN, Top.CONSOLE, Sides.CHROME, Metal.STEEL, Finish.PAINT),
        /** All edges; humped up to hide behind; slim, for standing up; and a very long flat one that's all copper. */
        COFFIN(new int[] {26, 32, 31, 26, 20}, new int[] {10, 25, 26, 18, 10}, new int[] {2, 1, 1, 1, 2}, 0, 0, Cap.FLUSH, Top.NONE, Sides.PLAIN, Metal.STEEL, Finish.PAINT),
        HUMP(new int[] {42, 54, 50, 36, 21}, new int[] {20, 32, 32, 19, 14}, new int[] {5, 0, 0, 0, 1}, 4, 6, Cap.FLUSH, Top.NONE, Sides.RUBBER, Metal.ALUMINUM, Finish.PAINT),
        SLIM(new int[] {29, 32, 29, 24, 17}, new int[] {11, 19, 19, 15, 12}, new int[] {3, -3, -4, -2, 0}, 5, 3, Cap.FLIP, Top.NONE, Sides.PLAIN, Metal.ALUMINUM, Finish.PAINT),
        BOARD_TRACK(new int[] {26, 28, 28, 27, 24}, new int[] {10, 17, 18, 17, 12}, new int[] {8, 6, 6, 6, 8}, 8, 0, Cap.TWIN, Top.NONE, Sides.PLAIN, Metal.COPPER, Finish.POLISHED);

        public final TankDesign design;

        Preset(int[] tops, int[] wides, int[] lows, int round, int dents, Cap cap, Top top, Sides sides, Metal metal, Finish finish) {
            this.design = new TankDesign(Form.of(tops, wides, lows, round, dents), cap, top, sides, metal, finish);
        }

        public Component displayName() {
            return BikePartDesign.word("tank_preset", this);
        }
    }
}
