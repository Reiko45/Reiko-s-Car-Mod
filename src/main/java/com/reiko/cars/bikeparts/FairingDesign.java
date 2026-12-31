package com.reiko.cars.bikeparts;

import com.reiko.cars.bikeparts.TankDesign.Finish;
import com.reiko.cars.bikeparts.TankDesign.Metal;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.dashboard.DashColor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * A motorcycle's fairing as somebody's drawn it up at a Motorcycle Bench: how high its top edge is, how wide it is and how far down it hangs at five places from its nose back, how
 * far back it goes, and its screen. Heights are from the middle of the headlight; and whatever motorcycle it goes on, {@link #BELLY} is right under the engine.
 */
public final class FairingDesign extends ShapedDesign {
    /** The part that's a fairing of somebody's own. */
    public static final String PART = "fairing_handmade";
    /** What its {@link #code} starts with. */
    public static final String LETTER = "f";

    /** How far back from its nose each row of dots is, in pixels: the nose, where the screen starts, where a rider's hands are and the front of the engine. The last's at the end of it. */
    static final float BROW = 3.0F;
    static final float HANDS = 7.2F;
    static final float ENGINE = 11.0F;
    /** As far back as one goes: the back of the engine. */
    static final float LONGEST = 20.5F;
    static final int ROWS = 5;
    /** Behind that its top edge comes right down, out of the way of the handlebars, by here. */
    static final float DROP = 8.4F;
    /** How low the bottom of the frame is; and where what's lower down starts to be measured to that, and not by the pixel. */
    static final float BELLY = -16.0F;
    static final float SQUEEZED = -4.0F;

    /** What it's bolted to: the frame, or the fork, so it goes round with the handlebars. */
    public enum Mount {
        FRAME, BARS
    }

    /** What there is at the front of it, besides a headlight: nothing, a beak over the wheel, or a hole on each side for air. */
    public enum Nose {
        PLAIN, BEAK, DUCTS
    }

    private static final Dial.All ALL = new Dial.All();
    public static final Dial.Line TOP = ALL.line("top_edge", ONE, new int[] {4, 28, 14}, new int[] {10, 48, 26}, new int[] {-4, 40, 18}, new int[] {-92, -20, -36}, new int[] {-104, -28, -44});
    public static final Dial.Line WIDE = ALL.line("side", TWO, new int[] {8, 34, 18}, new int[] {18, 54, 32}, new int[] {26, 68, 39}, new int[] {35, 56, 42}, new int[] {35, 56, 44});
    public static final Dial.Line LOW = ALL.line("low_edge", THREE, new int[] {-32, -6, -12}, new int[] {-112, -10, -20}, new int[] {-128, -12, -26}, new int[] {-128, -36, -96}, new int[] {-128, -44, -112});
    public static final Dial MOUNT = ALL.which("mount", Mount.values(), Mount.FRAME);
    public static final Dial REACH = ALL.amount("reach", 8, 4);
    public static final Dial BACK = ALL.amount("back", 8, 0);
    public static final Dial ROUND = ALL.amount("roundness", 8, 6);
    public static final Dial NOSE = ALL.which("nose", Nose.values(), Nose.PLAIN);
    public static final Dial VENTS = ALL.which("vents", Vents.values(), Vents.NONE);
    public static final Dial SCREEN = ALL.which("screen", Screen.values(), Screen.SMOKE);
    public static final Dial TALL = ALL.amount("tall", 8, 3);
    public static final Dial LEAN = ALL.amount("lean", 6, 3);
    public static final Dial METAL = ALL.which("metal", Metal.values(), Metal.ALUMINUM);
    public static final Dial FINISH = ALL.which("finish", Finish.values(), Finish.PAINT);
    public static final Dial STRIPE = ALL.which("stripe", Stripe.values(), Stripe.NONE);
    public static final Dial STRIPE_COLOR = ALL.color("stripe_color", DashColor.WHITE);
    /** 0 for none, and then one more than what it says. */
    public static final Dial NUMBER = ALL.amount("number", 100, 0);
    private static final List<Dial> DIALS = ALL.done();
    private static final List<Dial.Line> LINES = List.of(TOP, WIDE, LOW);
    private static final List<List<Dial>> PAGES = List.of(List.of(MOUNT, REACH, BACK, ROUND, NOSE, VENTS), List.of(SCREEN, TALL, LEAN, METAL, FINISH), List.of(STRIPE, STRIPE_COLOR, NUMBER));
    private static final List<String> PAGE_NAMES = List.of("shape", "screen", "colors");
    /** The least there has to be between its low edge and its top one, in eighths. */
    private static final int THIN = 12;
    /** The furthest out and the furthest down one that goes round with the handlebars can go, and how wide one that doesn't can be there. */
    private static final int BARS_LOW = -34;
    private static final int FRAME_WIDE = 50;

    private FairingDesign(int[] set) {
        super(set);
    }

    public static FairingDesign plain() {
        return Preset.HALF.design;
    }

    @Nullable
    public static FairingDesign of(String code) {
        int[] set = read(LETTER, DIALS, code);
        return set == null ? null : checked(new FairingDesign(set), code);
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
    protected FairingDesign make(int[] set) {
        return new FairingDesign(set);
    }

    @Override
    protected void settle(int[] set) {
        boolean turns = set[MOUNT.index] == Mount.BARS.ordinal();
        if (turns) {
            set[BACK.index] = 0;
        }
        for (int i = 0; i < ROWS; i++) {
            Dial top = TOP.at(i);
            Dial low = LOW.at(i);
            if (turns && i < 3) {
                set[low.index] = Math.max(set[low.index], BARS_LOW);
            }
            if (!turns && i == 2) {
                set[WIDE.at(i).index] = Math.min(set[WIDE.at(i).index], FRAME_WIDE);
            }
            if (set[top.index] - set[low.index] < THIN) {
                // (Whichever of them has somewhere to go gives way.)
                set[low.index] = Math.max(low.least, set[top.index] - THIN);
                set[top.index] = Math.min(top.most, Math.max(set[top.index], set[low.index] + THIN));
            }
        }
    }

    public Mount mount() {
        return get(MOUNT, Mount.values());
    }

    public Nose nose() {
        return get(NOSE, Nose.values());
    }

    public Vents vents() {
        return get(VENTS, Vents.values());
    }

    public Screen screen() {
        return get(SCREEN, Screen.values());
    }

    public Metal metal() {
        return get(METAL, Metal.values());
    }

    public Finish finish() {
        return get(FINISH, Finish.values());
    }

    public Stripe stripe() {
        return get(STRIPE, Stripe.values());
    }

    /** The number on its sides, or nothing. */
    public String number() {
        return get(NUMBER) == 0 ? "" : Integer.toString(get(NUMBER) - 1);
    }

    public FairingDesign set(Dial dial, int to) {
        return (FairingDesign) with(dial, to);
    }

    public FairingDesign set(Dial dial, Enum<?> to) {
        return (FairingDesign) with(dial, to.ordinal());
    }

    // ---- its shape ----

    /** Whether it goes round with the handlebars. */
    public boolean turns() {
        return mount() == Mount.BARS;
    }

    /** How far back it goes: just past a rider's hands, or on down beside the engine as well. */
    public float end() {
        int back = get(BACK);
        return back == 0 ? HANDS : 12.8F + (back - 1) * 1.1F;
    }

    /** How far back each row of dots is: only the first three, on one that isn't {@link #isLong}. */
    public float[] rows() {
        return isLong() ? new float[] {0.0F, BROW, HANDS, ENGINE, end()} : new float[] {0.0F, BROW, HANDS};
    }

    @Override
    public int stations() {
        return rows().length;
    }

    private float[] dots(Dial.Line line) {
        float[] all = line(line);
        return isLong() ? all : java.util.Arrays.copyOf(all, 3);
    }

    /** Whether there's any of it down beside the engine. */
    public boolean isLong() {
        return get(BACK) > 0;
    }

    public float top(float v) {
        float[] all = line(TOP);
        if (v <= HANDS) {
            return Curve.at(new float[] {0.0F, BROW, HANDS}, new float[] {all[0], all[1], all[2]}, v);
        }
        return v < DROP ? Curve.mix(all[2], all[3], Curve.smooth(HANDS, DROP, v)) : Curve.at(new float[] {ENGINE, end()}, new float[] {all[3], all[4]}, v);
    }

    public float wide(float v) {
        return Curve.at(rows(), dots(WIDE), v);
    }

    public float low(float v) {
        return Curve.at(rows(), dots(LOW), v);
    }

    /** How far round from its side its top edge is: right on top of it in front of the screen, and from there on it opens. */
    private static float opens(float v) {
        return v <= BROW ? 90.0F : v <= HANDS ? Curve.mix(90.0F, 34.0F, (float) Math.pow((v - BROW) / (HANDS - BROW), 0.8)) : Curve.mix(34.0F, 14.0F, Curve.smooth(HANDS, DROP, v));
    }

    /** {x, u} of its skin on the right, {@code v} back from its nose and {@code s} of the way down. */
    public float[] skin(float v, float s) {
        float low = low(v);
        float under = Curve.mix(-38.0F, -68.0F, Curve.smooth(-7.0F, -13.0F, low));
        if (v < BROW) {
            under = Curve.mix(-62.0F, under, v / BROW); // (tucked in under its nose)
        }
        return Curve.slice(top(v), wide(v), low, opens(v), under, 2.0F + (8 - get(ROUND)) * 0.45F, s);
    }

    /** Whether it's closed underneath there. */
    boolean isClosed(float v) {
        return v <= 1.8F || v > HANDS + 1.0F && low(v) < BELLY + 2.4F;
    }

    /** How high its screen is, straight up; and how far back it leans, in degrees. */
    public float screenTall() {
        return 1.4F + get(TALL) * 1.05F;
    }

    public float screenLean() {
        return 18.0F + get(LEAN) * 8.0F;
    }

    /** The middle of where it's vented: how far back and how high; and how long and how tall that is. */
    public float[] vented() {
        if (isLong()) {
            float back = Math.min(end() - 1.2F, 18.0F);
            float front = 9.4F;
            float middle = (front + back) / 2.0F;
            float top = top(middle);
            float low = low(middle);
            return new float[] {middle, low + (top - low) * 0.56F, back - front, Math.min(4.6F, (top - low) * 0.5F)};
        }
        float top = top(5.4F);
        float low = low(5.4F);
        return new float[] {5.4F, low + (top - low) * 0.42F, 3.0F, Math.min(3.2F, (top - low) * 0.42F)};
    }

    // ---- what it comes to ----

    /** About how much metal there is in it, in square pixels. */
    public float area() {
        float all = 0.0F;
        int steps = 24;
        float end = end();
        for (int i = 0; i < steps; i++) {
            float v = (i + 0.5F) / steps * end;
            float round = 0.0F;
            float[] last = skin(v, 0.0F);
            for (int j = 1; j <= 8; j++) {
                float[] next = skin(v, j / 8.0F);
                round += (float) Math.hypot(next[0] - last[0], next[1] - last[1]);
                last = next;
            }
            all += 2.0F * (round + (isClosed(v) ? last[0] : 0.0F)) * end / steps;
        }
        return all;
    }

    @Override
    public float mass() {
        float screen = screen().isThere() ? 0.5F + 0.2F * get(TALL) : 0.0F;
        return Math.round((area() * 0.0185F * metal().heavy + screen + 0.8F + (nose() == Nose.BEAK ? 0.4F * metal().heavy : 0.0F)) * 10.0F) / 10.0F;
    }

    /** How much of a rider there is to hide behind it, 0 to 1: that's its screen, mostly, and how wide it is under that. */
    public float shelter() {
        float up = top(HANDS) + (screen().isThere() ? screenTall() * 0.8F : 0.0F);
        return Math.clamp(up / 9.5F, 0.0F, 1.0F) * Math.clamp((wide(HANDS) - 1.6F) / 4.0F, 0.3F, 1.1F);
    }

    /** How much of the engine it covers, 0 to 1. */
    public float covers() {
        if (!isLong()) {
            return 0.0F;
        }
        float all = 0.0F;
        int steps = 10;
        for (int i = 0; i < steps; i++) {
            float v = 9.0F + (i + 0.5F) / steps * 11.0F;
            all += v > end() ? 0.0F : Math.clamp((-2.5F - low(v)) / 13.5F, 0.0F, 1.0F) * Math.clamp(1.0F - (-4.0F - top(v)) / 12.0F, 0.0F, 1.0F) / steps;
        }
        return all;
    }

    /** A pointed nose, a rider who's hidden and an engine that's covered all let the wind by; and a wide flat one stops it. */
    @Override
    public float drag() {
        float sharp = Math.clamp((wide(HANDS) - wide(0.0F)) / 3.0F, 0.0F, 1.0F) * (0.5F + 0.5F * get(REACH) / 8.0F);
        float flat = Math.max(0.0F, wide(HANDS) - 5.2F) * 0.022F + Math.max(0.0F, screenTall() - 6.5F) * (screen().isThere() ? 0.012F : 0.0F);
        float upright = screen().isThere() ? 0.03F * (1.0F - get(LEAN) / 6.0F) : 0.0F;
        float smooth = 0.085F * shelter() + 0.075F * sharp + 0.17F * covers() - (isLong() ? 0.03F : 0.018F) * vents().drags;
        return thousandths(Math.clamp(flat + upright - smooth * (turns() ? 0.7F : 1.0F), -0.31F, 0.04F));
    }

    /** What's on the bars has to be turned with them, and what's up high has to be leaned over. */
    @Override
    public float turn() {
        return thousandths(-(turns() ? 0.0022F : 0.0011F) * Math.max(0.0F, mass() - (turns() ? 1.5F : 5.0F)));
    }

    /** With all that round it an engine's hot, unless there's somewhere for the heat to get out. */
    @Override
    public float cool() {
        return thousandths(-0.075F * covers() * (1.0F - vents().cools) + (nose() == Nose.DUCTS ? 0.015F : 0.0F));
    }

    /** What it does for whoever's off the road with it: a beak keeps the mud down. */
    @Override
    public float rough() {
        return nose() == Nose.BEAK ? 0.02F : 0.0F;
    }

    /** A little of the wind pushes one that covers everything down on the road. */
    private float press() {
        return covers() > 0.6F ? 0.02F : 0.0F;
    }

    @Override
    public boolean isSound() {
        return true;
    }

    @Override
    public String part() {
        return PART;
    }

    /** "Aluminum Half Fairing". */
    @Override
    public Component displayName() {
        return Component.translatable("bikeparts.reikocars.fairing." + sort(), metal().displayName());
    }

    /** What sort of fairing it is, as the end of a language key. */
    public String sort() {
        return turns() ? "bars" : covers() > 0.55F ? "full" : isLong() ? "long" : "half";
    }

    @Override
    public BikeWork work() {
        return new SkinWork(this);
    }

    @Override
    public List<SizedIngredient> materials() {
        List<SizedIngredient> out = new ArrayList<>(sheet(metal(), Math.clamp(Math.round(area() / 75.0F), 2, 8)));
        if (screen().isThere()) {
            out.add(PartDesign.some("c:glass_panes", 1 + get(TALL) / 3));
        }
        if (vents() == Vents.MESH) {
            out.add(PartDesign.some("c:nuggets/iron", 4));
        }
        if (stripe() != Stripe.NONE || !number().isEmpty()) {
            out.add(PartDesign.some("c:dyes", 1));
        }
        return out;
    }

    /** {@code much} of a sheet of {@code metal}, as it is for a gas tank. */
    static List<SizedIngredient> sheet(Metal metal, int much) {
        return switch (metal) {
            case STEEL -> List.of(PartDesign.some("c:ingots/iron", much));
            case ALUMINUM -> List.of(PartDesign.some("c:ingots/iron", Math.max(2, much - 1)), PartDesign.some("c:gems/lapis", 3));
            case STAINLESS -> List.of(PartDesign.some("c:ingots/iron", much), PartDesign.some("c:gems/quartz", 2));
            case COPPER -> List.of(PartDesign.some("c:ingots/copper", much * 2));
        };
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        put(stats, "fixed", turns() ? 0.0F : 1.0F);
        put(stats, "press", press());
        float worth = 10.0F + metal().worth * 1.4F + finish().worth + area() / 30.0F + (screen().isThere() ? 4.0F + get(TALL) * 0.5F : 0.0F) + (vents() == Vents.NONE ? 0.0F : 2.0F) + (nose() == Nose.PLAIN ? 0.0F : 3.0F);
        return on(plain, Math.round(worth), stats, null);
    }

    /** All that are ready made: for the creative menu. */
    public static List<FairingDesign> samples() {
        return java.util.Arrays.stream(Preset.values()).map(preset -> preset.design).toList();
    }

    @Override
    public List<Preset> ready() {
        return List.of(Preset.values());
    }

    /** Ones to start from. */
    public enum Preset implements Ready {
        /** The top half of one; all of one, off a racing bike; and one like they had when the wheel was covered in as well. */
        HALF(new int[] {14, 27, 18, -36, -44}, new int[] {17, 32, 39, 42, 44}, new int[] {-12, -22, -42, -96, -112}, "nose=PLAIN screen=SMOKE tall=3 lean=4"),
        RACE(new int[] {13, 25, 17, -28, -40}, new int[] {15, 31, 38, 42, 45}, new int[] {-12, -22, -56, -126, -128}, "reach=6 back=7 vents=SLOTS screen=SMOKE tall=3 lean=5 nose=DUCTS"),
        DUSTBIN(new int[] {16, 30, 20, -26, -34}, new int[] {22, 40, 47, 46, 42}, new int[] {-24, -96, -122, -128, -118}, "reach=8 back=8 roundness=8 vents=HOLES screen=CLEAR tall=3 lean=5 finish=POLISHED"),
        /** An egg off the front of an old racer; and a big flat one, for a long way. */
        BUBBLE(new int[] {18, 32, 22, -36, -44}, new int[] {21, 36, 41, 42, 42}, new int[] {-16, -26, -34, -96, -112}, "roundness=8 screen=CLEAR tall=4 lean=4 stripe=MIDDLE stripe_color=WHITE"),
        TOURER(new int[] {16, 34, 28, -30, -40}, new int[] {24, 44, 50, 52, 50}, new int[] {-14, -26, -60, -124, -112}, "reach=2 back=5 roundness=5 vents=GILLS screen=CLEAR tall=8 lean=3"),
        /** On the bars: a little one round the lamp, one that's as wide as a barn, and one that's nothing but edges. */
        BIKINI(new int[] {15, 22, 26, -36, -44}, new int[] {19, 26, 30, 42, 44}, new int[] {-13, -14, -12, -96, -112}, "mount=BARS reach=3 roundness=8 screen=SMOKE tall=2 lean=4"),
        BATWING(new int[] {20, 30, 16, -36, -44}, new int[] {30, 48, 66, 42, 44}, new int[] {-14, -18, -14, -96, -112}, "mount=BARS reach=0 roundness=4 screen=DARK tall=3 lean=5"),
        RALLY(new int[] {24, 40, 14, -36, -44}, new int[] {20, 27, 36, 42, 44}, new int[] {-18, -28, -44, -96, -112}, "reach=0 roundness=1 nose=BEAK screen=CLEAR tall=7 lean=1 stripe=PAIR stripe_color=RED"),
        /** As sharp as a folded piece of paper. */
        STEALTH(new int[] {8, 22, 20, -30, -40}, new int[] {12, 32, 42, 46, 44}, new int[] {-10, -26, -64, -124, -106}, "reach=8 back=6 roundness=0 vents=MESH screen=DARK tall=2 lean=6");

        public final FairingDesign design;

        Preset(int[] tops, int[] wides, int[] lows, String rest) {
            this.design = (FairingDesign) Said.all(new FairingDesign(usual(DIALS)), new int[][] {tops, wides, lows}, LINES, rest);
        }

        @Override
        public ShapedDesign design() {
            return design;
        }

        @Override
        public Component displayName() {
            return BikePartDesign.word("fairing_preset", this);
        }
    }
}
