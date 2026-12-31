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
 * The back of a motorcycle as somebody's drawn it up at a Motorcycle Bench: a tail that goes on behind the seat, high over the wheel, or a fender that goes round it. Whichever it
 * is, there are four places along it to say how high it is, how wide, and how far down its sides go; and it holds up the taillight and the license plate.
 */
public final class TailDesign extends ShapedDesign {
    /** The part that's a tail of somebody's own. */
    public static final String PART = "tail_handmade";
    /** What its {@link #code} starts with. */
    public static final String LETTER = "g";

    /** How far along it each row of dots is. */
    static final float[] AT = {0.0F, 0.34F, 0.68F, 1.0F};
    /** How far in front of the end of the seat a tail starts. */
    static final float AHEAD = 3.4F;

    public enum Kind {
        /** Behind the seat, and in one with it; or round the wheel. */
        COWL, FENDER
    }

    /** Where the license plate goes: on a bracket under the taillight, close up against what that's on, or nowhere at all. */
    public enum Tag {
        HUNG, TUCKED, NONE
    }

    /** What holds a fender up: nothing you can see, one bar on each side, two, or two that go on up behind a rider. */
    public enum Stays {
        HIDDEN, ONE, TWO, HOOP
    }

    private static final Dial.All ALL = new Dial.All();
    public static final Dial KIND = ALL.which("tail", Kind.values(), Kind.COWL);
    public static final Dial.Line TOP = ALL.line("top_edge", ONE, new int[] {-2, 18, 4}, new int[] {-2, 42, 14}, new int[] {-4, 44, 16}, new int[] {-8, 48, 14});
    public static final Dial.Line WIDE = ALL.line("side", TWO, new int[] {14, 30, 21}, new int[] {10, 32, 19}, new int[] {7, 28, 14}, new int[] {5, 26, 9});
    public static final Dial.Line LOW = ALL.line("low_edge", THREE, new int[] {-26, -8, -13}, new int[] {-24, 20, -4}, new int[] {-22, 26, 2}, new int[] {-20, 34, 4});
    public static final Dial.Line HIGH = ALL.line("lift", ONE, new int[] {0, 10, 0}, new int[] {0, 14, 1}, new int[] {0, 18, 1}, new int[] {0, 30, 1});
    public static final Dial.Line BROAD = ALL.line("side", TWO, new int[] {0, 14, 3}, new int[] {0, 18, 4}, new int[] {0, 20, 4}, new int[] {0, 22, 4});
    public static final Dial.Line SKIRT = ALL.line("skirt", THREE, new int[] {3, 24, 10}, new int[] {3, 30, 14}, new int[] {3, 32, 14}, new int[] {3, 30, 10});
    public static final Dial LONG = ALL.amount("long", 8, 4);
    public static final Dial ROUND = ALL.amount("roundness", 8, 5);
    public static final Dial VENTS = ALL.which("vents", Vents.values(), Vents.NONE);
    public static final Dial STAYS = ALL.which("stays", Stays.values(), Stays.ONE);
    public static final Dial TAG = ALL.which("tag", Tag.values(), Tag.HUNG);
    public static final Dial METAL = ALL.which("metal", Metal.values(), Metal.ALUMINUM);
    public static final Dial FINISH = ALL.which("finish", Finish.values(), Finish.PAINT);
    public static final Dial STRIPE = ALL.which("stripe", Stripe.values(), Stripe.NONE);
    public static final Dial STRIPE_COLOR = ALL.color("stripe_color", DashColor.WHITE);
    public static final Dial NUMBER = ALL.amount("number", 100, 0);
    private static final List<Dial> DIALS = ALL.done();
    private static final List<Dial.Line> COWLS = List.of(TOP, WIDE, LOW);
    private static final List<Dial.Line> FENDERS = List.of(HIGH, BROAD, SKIRT);
    private static final List<Dial> COLORS = List.of(METAL, FINISH, STRIPE, STRIPE_COLOR, NUMBER);
    private static final List<List<Dial>> COWL_PAGES = List.of(List.of(KIND, LONG, ROUND, VENTS, TAG), COLORS);
    private static final List<List<Dial>> FENDER_PAGES = List.of(List.of(KIND, LONG, ROUND, VENTS, STAYS, TAG), COLORS);
    private static final List<String> PAGE_NAMES = List.of("shape", "colors");
    private static final int THIN = 6;

    private TailDesign(int[] set) {
        super(set);
    }

    public static TailDesign plain() {
        return Preset.SPORT.design;
    }

    @Nullable
    public static TailDesign of(String code) {
        int[] set = read(LETTER, DIALS, code);
        return set == null ? null : checked(new TailDesign(set), code);
    }

    @Override
    public List<Dial> dials() {
        return DIALS;
    }

    @Override
    public List<Dial.Line> lines() {
        return isCowl() ? COWLS : FENDERS;
    }

    @Override
    public List<List<Dial>> pages() {
        return isCowl() ? COWL_PAGES : FENDER_PAGES;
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
    protected TailDesign make(int[] set) {
        return new TailDesign(set);
    }

    @Override
    protected void settle(int[] set) {
        for (int i = 0; i < AT.length; i++) {
            Dial top = TOP.at(i);
            Dial low = LOW.at(i);
            if (set[top.index] - set[low.index] < THIN) {
                set[low.index] = Math.max(low.least, set[top.index] - THIN);
                set[top.index] = Math.min(top.most, Math.max(set[top.index], set[low.index] + THIN));
            }
        }
    }

    public Kind kind() {
        return get(KIND, Kind.values());
    }

    public boolean isCowl() {
        return kind() == Kind.COWL;
    }

    public Vents vents() {
        return get(VENTS, Vents.values());
    }

    public Stays stays() {
        return get(STAYS, Stays.values());
    }

    public Tag tag() {
        return get(TAG, Tag.values());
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

    public String number() {
        return get(NUMBER) == 0 ? "" : Integer.toString(get(NUMBER) - 1);
    }

    public TailDesign set(Dial dial, int to) {
        return (TailDesign) with(dial, to);
    }

    public TailDesign set(Dial dial, Enum<?> to) {
        return (TailDesign) with(dial, to.ordinal());
    }

    // ---- its shape ----

    /** How far past the end of the seat a tail goes. */
    public float behind() {
        return 1.6F + get(LONG) * 0.85F;
    }

    /** How far round the wheel a fender goes, in degrees from right on top of it. */
    public float round() {
        return 28.0F + get(LONG) * 12.0F;
    }

    public float top(float t) {
        return Curve.at(AT, line(isCowl() ? TOP : HIGH), t);
    }

    /** How far out its sides are: for a fender, past what clears the tire. */
    public float wide(float t) {
        return Curve.at(AT, line(isCowl() ? WIDE : BROAD), t);
    }

    /** How far down its sides go: for a fender, below what's over the tire. */
    public float low(float t) {
        return isCowl() ? Curve.at(AT, line(LOW), t) : -Curve.at(AT, line(SKIRT), t);
    }

    /** {x, u} of its skin on the right, {@code t} of the way along it and {@code s} of the way down; {@code tire} is half as wide as a fender has to be, at least. */
    public float[] skin(float t, float s, float tire) {
        float corners = 2.0F + (8 - get(ROUND)) * 0.45F;
        return isCowl() ? Curve.slice(top(t), wide(t), low(t), 90.0F, -52.0F, corners, s)
                // (A fender's sides hang straight down, however round it is on top.)
                : fender(top(t), wide(t) + tire, low(t), corners, s);
    }

    private static float[] fender(float top, float wide, float low, float corners, float s) {
        float shoulder = Math.min(1.3F, (top - low) * 0.8F);
        float over = 0.72F;
        if (s <= over) {
            return Curve.slice(top, wide, top - shoulder, 90.0F, 0.0F, corners + 1.0F, s / over);
        }
        return new float[] {wide, Curve.mix(top - shoulder, low, (s - over) / (1.0F - over))};
    }

    /** The middle of where it's vented: how far along and how far down it; and how long and how tall that is. */
    float[] vented() {
        return isCowl() ? new float[] {0.42F, 0.62F, 0.44F, 0.34F} : new float[] {0.45F, 0.84F, 0.8F, 0.2F};
    }

    // ---- what it comes to ----

    /** About how much metal there is in it, in square pixels, on a motorcycle with an ordinary wheel. */
    public float area() {
        float all = 0.0F;
        int steps = 16;
        float along = isCowl() ? AHEAD + behind() : (float) Math.toRadians(30.0F + round()) * 7.2F;
        for (int i = 0; i < steps; i++) {
            float t = (i + 0.5F) / steps;
            float round = 0.0F;
            float[] last = skin(t, 0.0F, 1.95F);
            for (int j = 1; j <= 8; j++) {
                float[] next = skin(t, j / 8.0F, 1.95F);
                round += (float) Math.hypot(next[0] - last[0], next[1] - last[1]);
                last = next;
            }
            all += 2.0F * round * along / steps;
        }
        return all;
    }

    @Override
    public float mass() {
        float bars = isCowl() ? 0.6F : switch (stays()) {
            case HIDDEN -> 0.3F;
            case ONE -> 0.7F;
            case TWO -> 1.1F;
            case HOOP -> 1.8F;
        };
        return Math.round((area() * 0.021F * metal().heavy + bars + (tag() == Tag.HUNG ? 0.3F : 0.1F)) * 10.0F) / 10.0F;
    }

    /** The wind closes up again behind a long tail that comes to a point; and a fender's skirts keep it out of the wheel. */
    @Override
    public float drag() {
        if (isCowl()) {
            float point = Math.clamp((wide(0.0F) - wide(1.0F)) / 2.0F, 0.0F, 1.0F);
            return thousandths(Math.clamp(-0.03F * point - 0.002F * get(LONG) - 0.012F * Math.clamp(top(0.4F) / 4.0F, 0.0F, 1.0F) + 0.006F * vents().drags, -0.055F, 0.02F));
        }
        float skirts = (SKIRT.dots().stream().mapToInt(this::get).sum() * EIGHTH / 4.0F - 1.2F) / 2.6F;
        return thousandths(Math.clamp(-0.024F * Math.clamp(skirts, 0.0F, 1.0F) * (0.4F + 0.6F * get(LONG) / 8.0F) + 0.003F * wide(0.6F) + (stays() == Stays.HOOP ? 0.008F : 0.0F), -0.025F, 0.02F));
    }

    /** Light and high's best; there's no feeling a few kilograms, but there is what's a long way behind the wheel. */
    @Override
    public float turn() {
        return thousandths(-0.0016F * Math.max(0.0F, mass() - 2.5F) - (isCowl() ? 0.0008F * get(LONG) : 0.0F));
    }

    /** A fender that comes down far enough keeps the mud off everything else. */
    @Override
    public float rough() {
        return isCowl() ? 0.0F : thousandths(0.012F * Math.clamp((round() - 40.0F) / 60.0F, 0.0F, 1.0F));
    }

    @Override
    public boolean isSound() {
        return true;
    }

    @Override
    public String part() {
        return PART;
    }

    /** "Aluminum Tail", or "Steel Fender". */
    @Override
    public Component displayName() {
        return Component.translatable("bikeparts.reikocars.tail_" + (isCowl() ? "cowl" : "fender"), metal().displayName());
    }

    @Override
    public BikeWork work() {
        return new SkinWork(this);
    }

    @Override
    public List<SizedIngredient> materials() {
        List<SizedIngredient> out = new ArrayList<>(FairingDesign.sheet(metal(), Math.clamp(Math.round(area() / 60.0F), 1, 5)));
        int nuggets = (vents() == Vents.MESH ? 4 : 0) + (isCowl() ? 0 : stays().ordinal() * 2);
        if (nuggets > 0) {
            out.add(PartDesign.some("c:nuggets/iron", nuggets));
        }
        if (stripe() != Stripe.NONE || !number().isEmpty()) {
            out.add(PartDesign.some("c:dyes", 1));
        }
        return out;
    }

    @Override
    public CustomPart on(CustomPart plain) {
        float worth = 6.0F + metal().worth + finish().worth + area() / 30.0F + (vents() == Vents.NONE ? 0.0F : 2.0F) + (isCowl() ? 1.0F : stays().ordinal());
        return on(plain, Math.round(worth), new HashMap<>(), null);
    }

    /** All that are ready made: for the creative menu. */
    public static List<TailDesign> samples() {
        return java.util.Arrays.stream(Preset.values()).map(preset -> preset.design).toList();
    }

    @Override
    public List<Preset> ready() {
        return List.of(Preset.values());
    }

    /** Ones to start from. */
    public enum Preset implements Ready {
        /** Sharp, and up in the air; a round one, off an old racer; a long one that comes to nothing; and one with a hump to sit back against. */
        SPORT(new int[] {5, 15, 22, 24}, new int[] {21, 19, 13, 8}, new int[] {-13, -4, 6, 14}, "tail=COWL long=4 roundness=4"),
        BEE_STING(new int[] {6, 24, 24, 12}, new int[] {20, 21, 18, 11}, new int[] {-12, -10, -8, -4}, "tail=COWL long=3 roundness=8 finish=POLISHED"),
        WASP(new int[] {4, 10, 14, 17}, new int[] {21, 17, 11, 6}, new int[] {-12, -4, 2, 8}, "tail=COWL long=8 roundness=2 vents=GILLS"),
        BUM_STOP(new int[] {14, 34, 26, 12}, new int[] {23, 23, 19, 12}, new int[] {-12, -10, -6, -2}, "tail=COWL long=3 roundness=7 stripe=MIDDLE"),
        /** Round the wheel: cut short; right down behind it; one that kicks up at the end; and one with skirts to hide the wheel. */
        BOBBED(new int[] {0, 1, 1, 1}, new int[] {3, 4, 4, 3}, new int[] {7, 9, 9, 6}, "tail=FENDER long=3 roundness=6 metal=STEEL stays=ONE tag=TUCKED"),
        VALANCED(new int[] {0, 1, 1, 2}, new int[] {4, 6, 7, 7}, new int[] {12, 19, 21, 16}, "tail=FENDER long=7 roundness=8 metal=STEEL stays=TWO"),
        DUCKTAIL(new int[] {0, 1, 2, 22}, new int[] {3, 5, 6, 8}, new int[] {8, 12, 12, 9}, "tail=FENDER long=3 roundness=6 metal=STEEL stays=ONE"),
        SKIRTED(new int[] {1, 2, 3, 3}, new int[] {5, 9, 10, 9}, new int[] {16, 28, 32, 29}, "tail=FENDER long=6 roundness=8 metal=STEEL stays=HIDDEN stripe=FLASH stripe_color=CREAM");

        public final TailDesign design;

        Preset(int[] tops, int[] wides, int[] lows, String rest) {
            TailDesign plain = new TailDesign(usual(DIALS));
            plain = rest.contains("tail=FENDER") ? plain.set(KIND, Kind.FENDER) : plain;
            this.design = (TailDesign) Said.all(plain, new int[][] {tops, wides, lows}, plain.lines(), rest);
        }

        @Override
        public ShapedDesign design() {
            return design;
        }

        @Override
        public Component displayName() {
            return BikePartDesign.word("tail_preset", this);
        }
    }
}
