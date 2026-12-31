package com.reiko.cars.bikeparts;

import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.interior.Fabric;
import com.reiko.cars.interior.Stitch;
import com.reiko.cars.interior.Upholstery;
import com.reiko.cars.seats.Foam;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * A motorcycle's saddle as somebody's drawn it up at a Motorcycle Bench: how thick and how wide it is at five places from the tank back, what's behind whoever's riding, what it
 * stands on, what's in it, and what it's covered in. It can be covered again in anything off a Sewing Machine.
 */
public final class SaddleDesign extends ShapedDesign {
    /** The part that's a saddle of somebody's own. */
    public static final String PART = "saddle_handmade";
    /** What its {@link #code} starts with. */
    public static final String LETTER = "k";

    /** How far along it each row of dots is. */
    static final float[] AT = {0.0F, 0.26F, 0.5F, 0.74F, 1.0F};
    /** Where whatever's behind a rider starts. */
    static final float STEP = 0.6F;

    public enum Behind {
        /** More of the same; a pad of its own for a passenger, a step up; a painted hump to sit back against; or something to lean on. */
        NOTHING, STEP, HUMP, BACKREST
    }

    /** What it stands on: straight on the frame, or on springs. */
    public enum Under {
        FRAME, COILS, HAIRPINS
    }

    /** What goes along its edge. */
    public enum Edge {
        PLAIN, PIPING, STUDS, FRINGE
    }

    private static final Dial.All ALL = new Dial.All();
    public static final Dial.Line THICK = ALL.line("thick", ONE, new int[] {3, 20, 7}, new int[] {4, 18, 9}, new int[] {5, 20, 10}, new int[] {5, 34, 14}, new int[] {3, 38, 12});
    public static final Dial.Line WIDE = ALL.line("side", TWO, new int[] {6, 18, 10}, new int[] {9, 28, 16}, new int[] {12, 34, 21}, new int[] {10, 34, 20}, new int[] {7, 32, 14});
    public static final Dial BEHIND = ALL.which("behind", Behind.values(), Behind.NOTHING);
    public static final Dial CREEP = ALL.amount("creep", 4, 1);
    public static final Dial LONG = ALL.amount("seat_long", 4, 4);
    public static final Dial ROUND = ALL.amount("roundness", 8, 5);
    public static final Dial UNDER = ALL.which("under", Under.values(), Under.FRAME);
    public static final Dial FOAM = ALL.which("foam", Foam.values(), Foam.MEDIUM);
    public static final Dial FABRIC = ALL.which("fabric", Fabric.values(), Fabric.LEATHER);
    public static final Dial STITCH = ALL.which("stitch", Stitch.values(), Stitch.PLEATS);
    public static final Dial MAIN = ALL.color("main", DashColor.BLACK);
    public static final Dial INSERT = ALL.color("insert", DashColor.CHARCOAL);
    public static final Dial THREAD = ALL.color("thread", DashColor.GRAY);
    public static final Dial EDGE = ALL.which("edge", Edge.values(), Edge.PIPING);
    public static final Dial EDGE_COLOR = ALL.color("edge_color", DashColor.SILVER);
    private static final List<Dial> DIALS = ALL.done();
    private static final List<Dial.Line> LINES = List.of(THICK, WIDE);
    private static final List<List<Dial>> PAGES = List.of(List.of(BEHIND, CREEP, LONG, ROUND, UNDER, FOAM), List.of(FABRIC, STITCH, MAIN, INSERT, THREAD), List.of(EDGE, EDGE_COLOR));
    private static final List<String> PAGE_NAMES = List.of("shape", "cover", "edge");

    private SaddleDesign(int[] set) {
        super(set);
    }

    public static SaddleDesign plain() {
        return Preset.STREET.design;
    }

    @Nullable
    public static SaddleDesign of(String code) {
        int[] set = read(LETTER, DIALS, code);
        return set == null ? null : checked(new SaddleDesign(set), code);
    }

    @Override
    public List<Dial> dials() {
        return DIALS;
    }

    @Override
    public List<Dial.Line> lines() {
        return LINES;
    }

    @Override
    public List<List<Dial>> pages() {
        return PAGES;
    }

    @Override
    public List<String> pageNames() {
        return PAGE_NAMES;
    }

    @Override
    protected String letter() {
        return LETTER;
    }

    @Override
    protected SaddleDesign make(int[] set) {
        return new SaddleDesign(set);
    }

    @Override
    protected void settle(int[] set) {
    }

    public Behind behind() {
        return get(BEHIND, Behind.values());
    }

    public Under under() {
        return get(UNDER, Under.values());
    }

    public Foam foam() {
        return get(FOAM, Foam.values());
    }

    public Edge edge() {
        return get(EDGE, Edge.values());
    }

    /** What it's covered in. */
    public Upholstery cover() {
        return new Upholstery(get(FABRIC, Fabric.values()), get(STITCH, Stitch.values()), color(MAIN), color(INSERT), color(THREAD));
    }

    public SaddleDesign set(Dial dial, int to) {
        return (SaddleDesign) with(dial, to);
    }

    public SaddleDesign set(Dial dial, Enum<?> to) {
        return (SaddleDesign) with(dial, to.ordinal());
    }

    // ---- its shape ----

    /** How far up the back of the tank it goes; and how much of what the frame's got room for it leaves, out of all of it. */
    public float creeps() {
        return get(CREEP) * 0.65F;
    }

    public float shorter() {
        return (4 - get(LONG)) * 0.085F;
    }

    public float thick(float t) {
        return Curve.at(AT, line(THICK), t);
    }

    public float wide(float t) {
        return Curve.at(AT, line(WIDE), t);
    }

    /** How square its corners are. */
    float corners() {
        return 2.2F + (8 - get(ROUND)) * 0.4F;
    }

    /** Whether there's only room for whoever's riding. */
    public boolean isSolo() {
        return behind() == Behind.HUMP || get(LONG) < 2;
    }

    // ---- what it comes to ----

    /** How much foam there is in it, in cubic pixels, on a motorcycle with an ordinary seat. */
    private float volume() {
        float all = 0.0F;
        float long_ = 11.0F * (1.0F - shorter()) + creeps();
        for (int i = 0; i < 12; i++) {
            float t = (i + 0.5F) / 12.0F;
            all += t > STEP && behind() == Behind.HUMP ? 0.0F : thick(t) * wide(t) * 1.7F * long_ / 12.0F;
        }
        return all;
    }

    @Override
    public float mass() {
        float rest = 1.6F + switch (under()) {
            case FRAME -> 0.0F;
            case COILS -> 1.4F;
            case HAIRPINS -> 1.1F;
        } + switch (behind()) {
            case NOTHING -> 0.0F;
            case STEP -> 0.4F;
            case HUMP -> 0.8F;
            case BACKREST -> 1.5F;
        };
        return Math.round((volume() * 0.048F * foam().weighs + rest) * 10.0F) / 10.0F;
    }

    /** How comfortable it is, 0 to 1: soft, thick, and wide where whoever's riding sits. */
    public float comfort() {
        float thick = Math.clamp((thick(0.5F) - 0.6F) / 1.7F, 0.0F, 1.0F);
        float wide = Math.clamp((wide(0.5F) - 1.6F) / 2.4F, 0.0F, 1.0F);
        float springs = under() == Under.COILS ? 0.2F : under() == Under.HAIRPINS ? 0.15F : 0.0F;
        return Math.clamp((0.1F + 0.3F * foam().soft + 0.12F * foam().soft * thick + 0.2F * thick + 0.18F * wide) + springs + (behind() == Behind.BACKREST ? 0.08F : 0.0F), 0.0F, 1.0F);
    }

    /** How well it lets whoever's on it move about and hang on, 0 to 1: slim at the front, firm, with something to push back against, and not too slippery. */
    public float hold() {
        float slim = Math.clamp((3.0F - wide(0.2F)) / 1.6F, 0.0F, 1.0F);
        float firm = foam().holds;
        float stop = behind() == Behind.HUMP ? 1.0F : Math.clamp((thick(0.74F) - thick(0.5F)) / 1.6F, 0.0F, 1.0F) * 0.8F;
        float grips = switch (get(FABRIC, Fabric.values())) {
            case SUEDE -> 1.0F;
            case VELVET -> 0.8F;
            case CLOTH, PLAID -> 0.7F;
            case SCALES -> 0.45F;
            case FUR -> 0.4F;
            case LEATHER -> 0.35F;
            case FLAKE -> 0.15F;
        };
        return Math.clamp(0.34F * slim + 0.18F * firm + 0.26F * stop + 0.22F * grips, 0.0F, 1.0F) * (under() == Under.FRAME ? 1.0F : 0.7F);
    }

    @Override
    public float turn() {
        return thousandths(0.045F * (hold() - 0.38F) - 0.001F * Math.max(0.0F, mass() - 6.0F));
    }

    @Override
    public float rough() {
        return thousandths(Math.max(0.0F, comfort() - 0.25F) * 0.045F);
    }

    /** There's less of somebody in the wind down on a thin one. */
    @Override
    public float drag() {
        return thousandths((behind() == Behind.HUMP ? -0.012F : 0.0F) + (behind() == Behind.BACKREST ? 0.008F : 0.0F) + 0.008F * Math.clamp(thick(0.5F) - 1.4F, -0.8F, 1.2F));
    }

    @Override
    public boolean isSound() {
        return true;
    }

    @Override
    public String part() {
        return PART;
    }

    /** "Leather Saddle". */
    @Override
    public Component displayName() {
        return Component.translatable("bikeparts.reikocars.saddle", cover().fabric().displayName());
    }

    @Override
    public BikeWork work() {
        return new SaddleWork(this);
    }

    @Override
    public List<SizedIngredient> materials() {
        Map<String, Integer> all = new LinkedHashMap<>();
        all.merge("c:ingots/iron", 1 + (behind() == Behind.HUMP ? 1 : 0), Integer::sum);
        all.merge(foam().tag, foam() == Foam.SPRUNG ? 5 : 2, Integer::sum);
        int nuggets = (under() == Under.FRAME ? 0 : 4) + (behind() == Behind.BACKREST ? 3 : 0) + (edge() == Edge.STUDS ? 3 : 0);
        if (nuggets > 0) {
            all.merge("c:nuggets/iron", nuggets, Integer::sum);
        }
        if (edge() == Edge.PIPING) {
            all.merge("c:strings", 1, Integer::sum);
        } else if (edge() == Edge.FRINGE) {
            all.merge("c:leathers", 1, Integer::sum);
        }
        List<SizedIngredient> out = new ArrayList<>();
        all.forEach((tag, count) -> out.add(PartDesign.some(tag, count)));
        for (SizedIngredient more : cover().fabric().materials()) { // (what both of them want's only said once)
            int at = -1;
            for (int i = 0; i < out.size(); i++) {
                at = out.get(i).ingredient().equals(more.ingredient()) ? i : at;
            }
            if (at < 0) {
                out.add(more);
            } else {
                out.set(at, new SizedIngredient(more.ingredient(), out.get(at).count() + more.count()));
            }
        }
        return out;
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        put(stats, "solo", isSolo() ? 1.0F : 0.0F);
        float worth = 7.0F + foam().worth + (under() == Under.FRAME ? 0.0F : 3.0F) + (behind() == Behind.NOTHING ? 0.0F : 2.0F) + (edge() == Edge.PLAIN ? 0.0F : 1.0F) + switch (get(FABRIC, Fabric.values())) {
            case CLOTH, PLAID -> 1.0F;
            case LEATHER, FUR -> 3.0F;
            case SUEDE, VELVET, FLAKE -> 4.0F;
            case SCALES -> 5.0F;
        };
        return on(plain, worth, stats, cover());
    }

    /** All that are ready made: for the creative menu. */
    public static List<SaddleDesign> samples() {
        return java.util.Arrays.stream(Preset.values()).map(preset -> preset.design).toList();
    }

    @Override
    public List<Preset> ready() {
        return List.of(Preset.values());
    }

    /** Ones to start from. */
    public enum Preset implements Ready {
        /** A long plain one; a thin one with a hump behind it; a race one, that's hardly there; and one for standing up on more than sitting down. */
        STREET(new int[] {7, 9, 10, 14, 12}, new int[] {10, 16, 22, 21, 15}, "behind=NOTHING fabric=LEATHER stitch=PLEATS main=BLACK insert=CHARCOAL thread=GRAY edge=PIPING edge_color=SILVER"),
        CAFE(new int[] {6, 8, 9, 16, 14}, new int[] {10, 15, 19, 21, 16}, "behind=HUMP creep=1 foam=FIRM fabric=LEATHER stitch=PLEATS main=SADDLE insert=SADDLE thread=CREAM edge=PLAIN"),
        RACE(new int[] {4, 5, 6, 20, 20}, new int[] {10, 16, 22, 17, 12}, "behind=STEP creep=0 roundness=2 foam=FIRM fabric=SUEDE stitch=HEXES main=BLACK insert=CHARCOAL thread=RED edge=PIPING edge_color=RED"),
        ENDURO(new int[] {15, 13, 11, 12, 11}, new int[] {8, 11, 14, 15, 12}, "creep=4 roundness=4 foam=FIRM fabric=CLOTH stitch=RIBS main=CHARCOAL insert=BLUE thread=BLACK edge=PLAIN"),
        /** One on springs, like a tractor's; two armchairs; one that's stitched all over, with studs; and one off a banana bike. */
        SPRUNG(new int[] {4, 6, 7, 14, 17}, new int[] {7, 12, 26, 30, 25}, "seat_long=1 creep=0 roundness=8 under=COILS foam=HORSEHAIR fabric=LEATHER stitch=PLAIN main=TAN insert=TAN thread=CREAM edge=STUDS edge_color=BRASS"),
        ARMCHAIR(new int[] {9, 12, 14, 27, 30}, new int[] {11, 21, 31, 30, 26}, "behind=BACKREST creep=1 roundness=7 foam=GEL fabric=LEATHER stitch=BISCUITS main=OXBLOOD insert=OXBLOOD thread=CREAM edge=PIPING edge_color=CREAM"),
        OUTLAW(new int[] {6, 9, 11, 22, 16}, new int[] {9, 17, 27, 26, 15}, "seat_long=2 creep=1 roundness=7 foam=MEDIUM fabric=LEATHER stitch=DIAMONDS main=BLACK insert=BLACK thread=RED edge=FRINGE edge_color=BLACK"),
        BANANA(new int[] {8, 10, 10, 13, 24}, new int[] {10, 13, 15, 16, 14}, "creep=0 roundness=6 under=HAIRPINS foam=SOFT fabric=FLAKE stitch=RIBS main=PURPLE insert=WHITE thread=WHITE edge=PIPING edge_color=WHITE");

        public final SaddleDesign design;

        Preset(int[] thick, int[] wides, String rest) {
            this.design = (SaddleDesign) Said.all(new SaddleDesign(usual(DIALS)), new int[][] {thick, wides}, LINES, rest);
        }

        @Override
        public ShapedDesign design() {
            return design;
        }

        @Override
        public Component displayName() {
            return BikePartDesign.word("saddle_preset", this);
        }
    }
}
