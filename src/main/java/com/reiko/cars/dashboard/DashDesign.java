package com.reiko.cars.dashboard;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.glass.Bits;
import com.reiko.cars.glass.ShareCode;
import com.reiko.cars.wheels.WheelLetters;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * A dashboard as somebody's drawn it up at a Dashboard Bench: how high and how low it goes from one door to the other, what it's covered in, and everything on it.
 * It's drawn on a board {@link #WIDE} points across and {@link #TALL} down, as whoever's in the front seats sees it: on every car, that's from door to door, so
 * there's more or less room between things, but what's round stays round (see {@link DashFace}). Never changed once it's made: for one that's nearly the same,
 * change a {@link #draft}.
 */
public final class DashDesign implements PartDesign {
    public static final Codec<DashDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        DashDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not a dashboard: " + code) : DataResult.success(design);
    }, DashDesign::code);

    public static final StreamCodec<ByteBuf, DashDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(LONGEST).map(code -> {
        DashDesign design = of(code);
        return design == null ? DashPreset.DAILY.design : design;
    }, DashDesign::code);

    /** The part it's a design for; what its {@link #code} starts with, and what one to share does. */
    public static final String PART = "dash_handmade";
    public static final String LETTER = "d";
    public static final String MARK = "RKI1-";

    /** The board, in points; and how far down it the top of an ordinary dashboard is. */
    public static final int WIDE = 192;
    public static final int TALL = 64;
    public static final int BASE = 18;
    /** Its edges go through this many places, this far apart; how near the two of them can come; and how low the top one goes, and how high the bottom. */
    public static final int HANDLES = 17;
    public static final int APART = WIDE / (HANDLES - 1);
    public static final int LEAST = 14;
    public static final int LOWEST_TOP = 40;
    public static final int HIGHEST_BOTTOM = 24;
    /** How many things there's room for on it. */
    public static final int MOST = 48;
    public static final int LONGEST_NAME = 20;
    /** How far things have to be from its edges. */
    private static final float MARGIN = 0.9F;

    /** How its edges go from one place to the next. */
    public enum Edge {
        SOFT, SHARP;

        public Component displayName() {
            return word("edge", this);
        }
    }

    /** How far back its face leans. */
    public enum Lean {
        FORWARD(-0.07F), UPRIGHT(0.0F), LEANED(0.13F), LAID_BACK(0.28F);

        /** How far back it goes for each pixel up. */
        final float back;

        Lean(float back) {
            this.back = back;
        }

        public Component displayName() {
            return word("lean", this);
        }
    }

    /** How it goes from door to door: straight, round everybody in the front, or with its middle turned to the driver. */
    public enum Wrap {
        STRAIGHT, CURVED, COCKPIT;

        public Component displayName() {
            return word("wrap", this);
        }
    }

    /** How far its top sticks out over its face. */
    public enum Brow {
        NONE(0.0F), SMALL(0.35F), DEEP(0.8F);

        final float out;

        Brow(float out) {
            this.out = out;
        }

        public Component displayName() {
            return word("brow", this);
        }
    }

    private static Component word(String what, Enum<?> which) {
        return Component.translatable("dashboard.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT));
    }

    private final int[] top;
    private final int[] bottom;
    public final Edge edge;
    public final Lean lean;
    public final Wrap wrap;
    public final Brow brow;
    /** What's over the top of it, and down its face; and the thread, if any of it's sewn. */
    public final Finish topFinish;
    public final DashColor topColor;
    public final Finish faceFinish;
    public final DashColor faceColor;
    public final DashColor thread;
    public final List<Thing> things;
    /** What whoever made it calls it. */
    public final String name;

    private final String code;
    private final float[] lifts;

    /** One that's still being changed. */
    public static final class Draft {
        public int[] top = new int[HANDLES];
        public int[] bottom = new int[HANDLES];
        public Edge edge = Edge.SOFT;
        public Lean lean = Lean.LEANED;
        public Wrap wrap = Wrap.STRAIGHT;
        public Brow brow = Brow.SMALL;
        public Finish topFinish = Finish.VINYL;
        public DashColor topColor = DashColor.BLACK;
        public Finish faceFinish = Finish.VINYL;
        public DashColor faceColor = DashColor.CHARCOAL;
        public DashColor thread = DashColor.SILVER;
        public List<Thing> things = new ArrayList<>();
        public String name = "";

        public Draft() {
            form(DashForm.STRAIGHT);
        }

        public Draft form(DashForm form) {
            top = form.top();
            bottom = form.bottom();
            return this;
        }

        public Draft bent(Edge edge, Lean lean, Wrap wrap, Brow brow) {
            this.edge = edge;
            this.lean = lean;
            this.wrap = wrap;
            this.brow = brow;
            return this;
        }

        public Draft clad(Finish top, DashColor topColor, Finish face, DashColor faceColor, DashColor thread) {
            this.topFinish = top;
            this.topColor = topColor;
            this.faceFinish = face;
            this.faceColor = faceColor;
            this.thread = thread;
            return this;
        }

        public Draft put(Thing thing) {
            things.add(thing);
            return this;
        }

        public Draft named(String name) {
            this.name = name;
            return this;
        }

        public DashDesign done() {
            return new DashDesign(this);
        }
    }

    private DashDesign(Draft draft) {
        top = new int[HANDLES];
        bottom = new int[HANDLES];
        for (int i = 0; i < HANDLES; i++) {
            top[i] = Math.clamp(draft.top[i], 0, LOWEST_TOP);
            bottom[i] = Math.clamp(draft.bottom[i], Math.max(HIGHEST_BOTTOM, top[i] + LEAST), TALL);
        }
        edge = draft.edge;
        lean = draft.lean;
        wrap = draft.wrap;
        brow = draft.brow;
        topFinish = draft.topFinish;
        topColor = draft.topColor;
        faceFinish = draft.faceFinish;
        faceColor = draft.faceColor;
        thread = draft.thread;
        things = allowed(draft.things);
        name = tidy(draft.name);
        code = LETTER + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes());
        lifts = new float[things.size()];
        for (int i = 0; i < lifts.length; i++) {
            Thing thing = things.get(i);
            for (int under = 0; under < i; under++) {
                if (things.get(under).kind().isUnder() && things.get(under).holds(thing.midX(), thing.midY())) {
                    lifts[i] = Math.max(lifts[i], lifts[under] + DashFace.PANEL);
                }
            }
        }
    }

    /** As many as there can be of each kind, and in all. */
    private static List<Thing> allowed(List<Thing> from) {
        int[] counts = new int[Thing.Kind.values().length];
        List<Thing> out = new ArrayList<>();
        for (Thing thing : from) {
            if (out.size() < MOST && counts[thing.kind().ordinal()]++ < thing.kind().most) {
                out.add(thing);
            }
        }
        return List.copyOf(out);
    }

    /** No longer than there's room for, and nothing in it that isn't for reading. */
    public static String tidy(String name) {
        StringBuilder out = new StringBuilder();
        name.strip().codePoints().filter(letter -> letter >= ' ' && letter != '§' && !Character.isISOControl(letter)).limit(LONGEST_NAME).forEach(out::appendCodePoint);
        return out.toString();
    }

    /** One like it, to change. */
    public Draft draft() {
        Draft draft = new Draft();
        draft.top = top.clone();
        draft.bottom = bottom.clone();
        draft.name = name;
        draft.things = new ArrayList<>(things);
        return draft.bent(edge, lean, wrap, brow).clad(topFinish, topColor, faceFinish, faceColor, thread);
    }

    /** The one on {@code build}'s dashboard, or null if that's not one of somebody's own. */
    @Nullable
    public static DashDesign on(Build build) {
        CustomPart part = build.part(PartSlot.DASHBOARD);
        return part != null && part.design() instanceof DashDesign design ? design : null;
    }

    // ---- as text ----

    private static final int VERSION = 0;

    private byte[] bytes() {
        Bits bits = new Bits().put(VERSION, 3).put(edge.ordinal(), 1).put(lean.ordinal(), 2).put(wrap.ordinal(), 2).put(brow.ordinal(), 2)
                .put(topFinish.ordinal(), 4).put(topColor.ordinal(), 5).put(faceFinish.ordinal(), 4).put(faceColor.ordinal(), 5).put(thread.ordinal(), 5);
        for (int i = 0; i < HANDLES; i++) {
            bits.put(top[i], 6).put(bottom[i], 7);
        }
        bits.put(things.size(), 6);
        for (Thing thing : things) {
            Thing.Kind kind = thing.kind();
            bits.put(kind.ordinal(), 4).put(thing.x(), 8).put(thing.y(), 6).put(thing.w(), 8).put(thing.h(), 7).put(thing.style(), 3);
            for (char which : kind.colors.toCharArray()) {
                bits.put(thing.color(which).ordinal(), 5);
            }
            if (kind.of != Thing.Of.NOTHING) {
                bits.put(thing.what(), 6);
            }
            if (kind == Thing.Kind.WORDS) {
                bits.put(thing.text().length(), 5);
                for (char letter : thing.text().toCharArray()) {
                    bits.put(letter - ' ', 6);
                }
            }
        }
        byte[] said = name.getBytes(StandardCharsets.UTF_8);
        bits.put(said.length, 7);
        for (byte each : said) {
            bits.put(each & 255, 8);
        }
        return bits.bytes();
    }

    @Nullable
    private static DashDesign read(byte[] bytes) {
        Bits bits = new Bits(bytes, 0);
        if (bits.get(3) != VERSION) {
            return null;
        }
        Draft draft = new Draft();
        draft.edge = bits.get(Edge.values(), 1);
        draft.lean = bits.get(Lean.values(), 2);
        draft.wrap = bits.get(Wrap.values(), 2);
        draft.brow = bits.get(Brow.values(), 2);
        draft.topFinish = bits.get(Finish.values(), 4);
        draft.topColor = bits.get(DashColor.values(), 5);
        draft.faceFinish = bits.get(Finish.values(), 4);
        draft.faceColor = bits.get(DashColor.values(), 5);
        draft.thread = bits.get(DashColor.values(), 5);
        for (int i = 0; i < HANDLES; i++) {
            draft.top[i] = bits.get(6);
            draft.bottom[i] = bits.get(7);
        }
        int count = bits.get(6);
        for (int i = 0; i < count; i++) {
            Thing.Kind kind = bits.get(Thing.Kind.values(), 4);
            int x = bits.get(8);
            int y = bits.get(6);
            int w = bits.get(8);
            int h = bits.get(7);
            int style = bits.get(3);
            DashColor[] colors = {DashColor.BLACK, DashColor.BLACK, DashColor.BLACK};
            for (char which : kind.colors.toCharArray()) {
                colors[which - 'a'] = bits.get(DashColor.values(), 5);
            }
            int what = kind.of == Thing.Of.NOTHING ? 0 : bits.get(6);
            StringBuilder text = new StringBuilder();
            if (kind == Thing.Kind.WORDS) {
                int letters = bits.get(5);
                for (int letter = 0; letter < letters; letter++) {
                    text.append((char) (' ' + bits.get(6)));
                }
            }
            if (bits.isShort()) {
                return null;
            }
            draft.things.add(new Thing(kind, x, y, w, h, style, colors[0], colors[1], colors[2], what, text.toString()));
        }
        byte[] said = new byte[bits.get(7)];
        for (int i = 0; i < said.length; i++) {
            said[i] = (byte) bits.get(8);
        }
        draft.name = new String(said, StandardCharsets.UTF_8);
        return bits.isShort() ? null : draft.done();
    }

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    public static DashDesign of(String code) {
        if (!code.startsWith(LETTER) || code.length() > LONGEST) {
            return null;
        }
        try {
            DashDesign design = read(Base64.getUrlDecoder().decode(code.substring(LETTER.length())));
            return design != null && design.code.length() == code.length() ? design : null; // (with more after it, it isn't one)
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public String code() {
        return code;
    }

    /** A code to give somebody else. */
    public String share() {
        return ShareCode.of(MARK, code.substring(LETTER.length()));
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static DashDesign shared(String text) {
        String middle = ShareCode.read(MARK, text);
        return middle == null ? null : of(LETTER + middle);
    }

    // ---- its shape ----

    public int top(int handle) {
        return top[handle];
    }

    public int bottom(int handle) {
        return bottom[handle];
    }

    /** How far down the board its top edge is {@code x} across it, and its bottom one. */
    public float topAt(float x) {
        return at(top, x);
    }

    public float bottomAt(float x) {
        return at(bottom, x);
    }

    /** Between the places it goes through: straight from one to the next, or round, but never past either. */
    private float at(int[] through, float x) {
        float along = Math.clamp(x / APART, 0.0F, HANDLES - 1.0F);
        int i = Math.min((int) along, HANDLES - 2);
        float t = along - i;
        float from = through[i];
        float to = through[i + 1];
        if (edge == Edge.SHARP || from == to) {
            return from + (to - from) * t;
        }
        float leaves = slope(through, i);
        float arrives = slope(through, i + 1);
        float t2 = t * t;
        float t3 = t2 * t;
        return (2 * t3 - 3 * t2 + 1) * from + (t3 - 2 * t2 + t) * leaves + (3 * t2 - 2 * t3) * to + (t3 - t2) * arrives;
    }

    private static float slope(int[] through, int i) {
        if (i == 0 || i == HANDLES - 1) {
            return 0.0F;
        }
        float before = through[i] - through[i - 1];
        float after = through[i + 1] - through[i];
        return before * after <= 0.0F ? 0.0F : 2.0F * before * after / (before + after);
    }

    /** Whether ({@code x}, {@code y}) is on it. */
    public boolean holds(float x, float y) {
        return x >= 0 && x <= WIDE && y >= topAt(x) && y <= bottomAt(x);
    }

    /** All the way round it, from the top left, as the crow flies between places {@code step} points apart: x and y of each. */
    public float[][] outline(int step) {
        List<float[]> out = new ArrayList<>();
        for (int x = 0; x <= WIDE; x += step) {
            out.add(new float[] {x, topAt(x)});
        }
        for (int x = WIDE; x >= 0; x -= step) {
            out.add(new float[] {x, bottomAt(x)});
        }
        return out.toArray(new float[0][]);
    }

    // ---- what's on it ----

    /** How far off the face thing {@code i} sits, for whatever panels it's on, in the model's pixels. */
    public float lift(int i) {
        return lifts[i];
    }

    /** Whether all of {@code thing}'s on the face; or its middle, for a screen on a stalk, which can stick out past the edge. */
    public boolean fits(Thing thing) {
        float middle = thing.midX();
        if (thing.kind() == Thing.Kind.SCREEN && thing.style() == Thing.SCREEN_FLOATING) {
            return thing.midY() > topAt(middle) + 2.0F && thing.midY() < bottomAt(middle) - 2.0F;
        }
        for (int i = 0; i <= 12; i++) {
            float x = thing.x() + thing.w() * i / 12.0F;
            float high = thing.isRound() ? (float) Math.sqrt(Math.max(0.0F, thing.w() * thing.w() / 4.0F - (x - middle) * (x - middle))) : thing.h() / 2.0F;
            if (thing.midY() - high < topAt(x) + MARGIN - 1.0F || thing.midY() + high > bottomAt(x) - MARGIN + 1.0F) {
                return false;
            }
        }
        return true;
    }

    /** Which things there's something wrong with: those that hang over an edge, and those that are in each other's way. */
    public BitSet misplaced() {
        BitSet out = new BitSet();
        for (int i = 0; i < things.size(); i++) {
            if (!fits(things.get(i))) {
                out.set(i);
            }
            for (int j = 0; j < i; j++) {
                if (things.get(i).hits(things.get(j))) {
                    out.set(i);
                    out.set(j);
                }
            }
        }
        return out;
    }

    /** Why nobody could make it, or null if they could. */
    @Nullable
    public Component trouble() {
        if (code.length() > LONGEST) {
            return Component.translatable("dashboard.reikocars.trouble.long");
        }
        for (Thing thing : things) {
            if (!fits(thing)) {
                return Component.translatable("dashboard.reikocars.trouble.edge", thing.kind().displayName());
            }
        }
        for (int i = 0; i < things.size(); i++) {
            for (int j = 0; j < i; j++) {
                if (things.get(i).hits(things.get(j))) {
                    return Component.translatable("dashboard.reikocars.trouble.overlap", things.get(j).kind().displayName(), things.get(i).kind().displayName());
                }
            }
        }
        return null;
    }

    public boolean isWhole() {
        return trouble() == null;
    }

    public int count(Thing.Kind kind) {
        int count = 0;
        for (Thing thing : things) {
            count += thing.kind() == kind ? 1 : 0;
        }
        return count;
    }

    /** The first of {@code kind} on it, or null. */
    @Nullable
    public Thing first(Thing.Kind kind) {
        for (Thing thing : things) {
            if (thing.kind() == kind) {
                return thing;
            }
        }
        return null;
    }

    /** Which of the vents thing {@code i} is, from 0. */
    public int ventNumber(int i) {
        int number = 0;
        for (int j = 0; j < i; j++) {
            number += things.get(j).kind() == Thing.Kind.VENT ? 1 : 0;
        }
        return number;
    }

    /** How many of the switches in the fuse box's list there have to be for all of those that are on it. */
    public int wires() {
        int most = 0;
        for (Thing thing : things) {
            most = thing.kind() == Thing.Kind.SWITCH ? Math.max(most, thing.job().wire() + 1) : most;
        }
        return most;
    }

    /** How many of the things on it have a wire to them. */
    public int wired() {
        int count = 0;
        for (Thing thing : things) {
            count += thing.kind().isWired() ? 1 : 0;
        }
        return count;
    }

    /**
     * How well its vents share out what a heater or an air conditioner blows, against a dashboard that comes ready made, with the ones in {@code shut} (a bit for each)
     * shut: the more of them there is the better, up to a point, and they do most good on both sides of the car.
     */
    public float air(int shut) {
        float left = 0.0F;
        float right = 0.0F;
        int number = 0;
        for (Thing thing : things) {
            if (thing.kind() != Thing.Kind.VENT) {
                continue;
            }
            if ((shut & 1 << number++) == 0) {
                float area = thing.w() * thing.h() * (thing.isRound() ? 0.785F : 1.0F) / 340.0F;
                float over = Math.clamp((thing.midX() - 64.0F) / 64.0F, 0.0F, 1.0F);
                left += area * (1.0F - over);
                right += area * over;
            }
        }
        return Math.min(1.25F, 0.45F + 0.32F * Math.min(1.25F, left) + 0.32F * Math.min(1.25F, right));
    }

    // ---- what it comes to ----

    @Override
    public String part() {
        return PART;
    }

    @Override
    public Component displayName() {
        if (!name.isEmpty()) {
            return Component.translatable("dashboard.reikocars.named", name);
        }
        DashPreset preset = DashPreset.of(this);
        return preset == null ? Component.translatable("dashboard.reikocars.own", faceFinish.displayName()) : Component.translatable("dashboard.reikocars.named", preset.displayName());
    }

    /** How much of an ordinary one there is of it. */
    private float area() {
        float area = 0.0F;
        for (int i = 0; i < HANDLES; i++) {
            area += (bottom[i] - top[i]) * (i == 0 || i == HANDLES - 1 ? 0.5F : 1.0F);
        }
        return area / (HANDLES - 1) / 42.0F;
    }

    @Override
    public List<SizedIngredient> materials() {
        int iron = 3 + Math.round(area() * 1.5F);
        int redstone = 1;
        int glass = 0;
        int dials = 0;
        int electrics = 0;
        int[] finishes = new int[Finish.values().length];
        finishes[topFinish.ordinal()] += 2;
        finishes[faceFinish.ordinal()] += 2;
        for (Thing thing : things) {
            switch (thing.kind()) {
                case DIAL, HALF, FIGURES, BAR -> dials++;
                case LAMP, SWITCH, STRIP -> electrics++;
                case PANEL -> finishes[thing.finish().ordinal()] = Math.max(finishes[thing.finish().ordinal()], 1 + thing.w() * thing.h() / 1600);
                case VENT, GLOVEBOX, GRAB, SPEAKER -> iron += thing.kind() == Thing.Kind.GLOVEBOX ? 2 : 0;
                default -> {
                }
            }
        }
        int nuggets = count(Thing.Kind.VENT) * 2 + count(Thing.Kind.SPEAKER) * 2 + count(Thing.Kind.GRAB) * 3;
        Thing screen = first(Thing.Kind.SCREEN);
        glass += (dials + 1) / 2 + (screen == null ? 0 : 2);
        redstone += (dials + electrics + 1) / 3 + (screen == null ? 0 : 3);
        List<SizedIngredient> out = new ArrayList<>();
        out.add(PartDesign.some("c:ingots/iron", iron + finishes[Finish.BRUSHED.ordinal()] + finishes[Finish.TURNED.ordinal()]));
        add(out, "c:leathers", finishes[Finish.LEATHER.ordinal()] + finishes[Finish.SUEDE.ordinal()]);
        add(out, "minecraft:planks", finishes[Finish.WOOD.ordinal()]);
        add(out, "minecraft:coals", finishes[Finish.CARBON.ordinal()] * 2);
        add(out, "c:dyes", finishes[Finish.GLOSS.ordinal()] + finishes[Finish.PAINTED.ordinal()] > 0 ? 1 : 0);
        add(out, "c:glass_blocks", glass);
        add(out, "c:dusts/redstone", redstone);
        add(out, "c:gems/quartz", screen == null ? 0 : 2);
        add(out, "c:nuggets/iron", nuggets);
        return out;
    }

    private static void add(List<SizedIngredient> to, String tag, int count) {
        if (count > 0) {
            to.add(PartDesign.some(tag, count));
        }
    }

    /** Something to say about it in a list of what a part does: which line that is, and what goes in it. */
    public record Says(String key, Object... with) {
    }

    /** What there is on it, and what good that does. */
    public List<Says> says() {
        List<Says> out = new ArrayList<>();
        int gauges = count(Thing.Kind.DIAL) + count(Thing.Kind.HALF) + count(Thing.Kind.BAR) + count(Thing.Kind.FIGURES);
        if (gauges > 0) {
            out.add(new Says("dash_gauges", gauges));
        }
        if (count(Thing.Kind.SWITCH) > 0) {
            out.add(new Says("dash_switches", count(Thing.Kind.SWITCH)));
        }
        if (count(Thing.Kind.SCREEN) > 0) {
            out.add(new Says("dash_screen_in"));
        }
        out.add(new Says("dash_air", Math.round(air(0) * 100.0F)));
        if (count(Thing.Kind.GLOVEBOX) > 0) {
            out.add(new Says("dash_glovebox", CarDashboard.SLOTS));
        }
        return out;
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>(plain.stats());
        float worth = 6.0F + topFinish.worth + faceFinish.worth;
        float mass = 6.0F * area() * (topFinish.heavy + faceFinish.heavy) / 2.0F;
        for (Thing thing : things) {
            float size = thing.w() * thing.h();
            worth += switch (thing.kind()) {
                case DIAL, HALF -> 2.0F;
                case BAR, FIGURES -> 1.5F;
                case LAMP, WORDS, SPEAKER, GRAB -> 0.5F;
                case SWITCH, VENT, STRIP -> 1.0F;
                case SCREEN -> 24.0F;
                case PANEL -> 0.5F + thing.finish().worth * size / 6000.0F;
                case GLOVEBOX -> 3.0F;
            };
            mass += switch (thing.kind()) {
                case SCREEN -> 1.6F;
                case GLOVEBOX -> 1.4F;
                case PANEL -> thing.finish().heavy * size / 4000.0F;
                case DIAL, HALF -> 0.3F;
                default -> 0.15F;
            };
        }
        // (As the wiring and the dash screen have it: see com.reiko.cars.dash.CarDash#screen.)
        Thing screen = first(Thing.Kind.SCREEN);
        if (screen != null) {
            stats.put("screen", screen.style() == Thing.SCREEN_TALL ? 3.0F : 2.0F);
            stats.put("socket", 1.0F);
        }
        if (wires() > 0) {
            stats.put("switches", (float) wires());
        }
        if (count(Thing.Kind.VENT) > 0) {
            stats.put("vents", (float) count(Thing.Kind.VENT));
        }
        return new CustomPart(plain.index(), plain.id(), plain.kind(), Math.round(mass * 10.0F) / 10.0F, List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), null, this);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof DashDesign design && code.equals(design.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return "a dashboard with " + things.size() + " things on it, " + Arrays.toString(top) + " to " + Arrays.toString(bottom);
    }
}
