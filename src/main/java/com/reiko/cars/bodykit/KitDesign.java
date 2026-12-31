package com.reiko.cars.bodykit;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.dashboard.DashDesign;
import com.reiko.cars.glass.Bits;
import com.reiko.cars.glass.Outline;
import com.reiko.cars.glass.ShareCode;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * A grille, a bumper or a spoiler as somebody's drawn it up at a Body Kit Bench. All four are drawn on a board that goes {@link #HALF} points to either side of the
 * middle of the car and is {@link #TALL} high, and what's on it is stretched over whatever car it's for (see {@link KitShapes}), except for what's round, which stays
 * round. What it's made of and what it's like is in {@link Dial}s; its edges go through a few places on each side of the car, that are the same on both; and then
 * there's an {@link Outline} of somebody's own, whatever's been put on it or cut out of it, and the bars they've laid across it themselves.
 * Never changed once it's made: for one that's nearly the same, change a {@link #draft}.
 */
public final class KitDesign implements PartDesign {
    public static final Codec<KitDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        KitDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not part of a body kit: " + code) : DataResult.success(design);
    }, KitDesign::code);

    public static final StreamCodec<ByteBuf, KitDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(LONGEST).map(code -> {
        KitDesign design = of(code);
        return design == null ? KitPreset.BRIGHTWORK.design : design;
    }, KitDesign::code);

    /** What a {@link #code} starts with, and what one to share does. */
    public static final String LETTER = "y";
    public static final String MARK = "RKY1-";

    /** The board: how many points it goes to either side of the middle, and how tall it is. */
    public static final int HALF = 96;
    public static final int TALL = 64;
    /** Edges go through this many places on each side, the first of them in the middle, this far apart. */
    public static final int HANDLES = 7;
    public static final int APART = HALF / (HANDLES - 1);
    /** How far across the board a bumper starts going round the corner, and where it's got to the side. */
    public static final int CORNER = 64;
    public static final int SIDE = 80;
    /** Where on the board an ordinary bumper's top edge is, and its bottom one; and how low the first can go, and how high the second. */
    public static final int TOP = 16;
    public static final int BOTTOM = 48;
    public static final int LOWEST_TOP = 44;
    public static final int HIGHEST_BOTTOM = 20;
    /** How near the two can come. */
    public static final int LEAST = 8;
    /** How low on the board the trunk is that a spoiler's on. */
    public static final int DECK = 60;
    /** How far out something can stick, and how long a spoiler's wing is from front to back, in steps. */
    public static final int FURTHEST = 15;
    public static final int SHORTEST = 8;
    /** How many degrees one step of {@link Dial#ANGLE} is. */
    public static final int DEGREES = 2;
    /** How many things there's room for, and how many bars of somebody's own. */
    public static final int MOST = 24;
    public static final int MOST_BARS = 32;
    public static final int LONGEST_NAME = 20;

    /** What it's for. */
    public enum What {
        GRILLE('g', "grille_handmade", PartSlot.GRILLE), FRONT_BUMPER('f', "bumper_front_handmade", PartSlot.FRONT_BUMPER),
        REAR_BUMPER('r', "bumper_rear_handmade", PartSlot.REAR_BUMPER), SPOILER('s', "spoiler_handmade", PartSlot.SPOILER);

        final char letter;
        public final String part;
        public final PartSlot slot;

        What(char letter, String part, PartSlot slot) {
            this.letter = letter;
            this.part = part;
            this.slot = slot;
        }

        public boolean isBumper() {
            return this == FRONT_BUMPER || this == REAR_BUMPER;
        }

        /** Whether it has edges to drag: a grille has an outline. */
        public boolean hasEdges() {
            return this != GRILLE;
        }

        public Component displayName() {
            return Component.translatable("bodykit.reikocars.what." + name().toLowerCase(java.util.Locale.ROOT));
        }

        @Nullable
        public static What of(String part) {
            for (What what : values()) {
                if (what.part.equals(part)) {
                    return what;
                }
            }
            return null;
        }
    }

    /** One of somebody's own bars: from one place on the board to another, how wide it is (1 to 8), and whether there's another on the other side. */
    public record Bar(int x0, int y0, int x1, int y1, int wide, boolean both) {
        public Bar {
            x0 = Math.clamp(x0, -HALF, HALF);
            x1 = Math.clamp(x1, -HALF, HALF);
            y0 = Math.clamp(y0, 0, TALL - 1);
            y1 = Math.clamp(y1, 0, TALL - 1);
            wide = Math.clamp(wide, 1, 8);
        }

        /** How far ({@code x}, {@code y}) is from it, or from the one on the other side. */
        public float away(float x, float y) {
            float one = away(x, y, x0, y0, x1, y1);
            return both ? Math.min(one, away(-x, y, x0, y0, x1, y1)) : one;
        }

        private static float away(float x, float y, float ax, float ay, float bx, float by) {
            float dx = bx - ax;
            float dy = by - ay;
            float t = Math.clamp(((x - ax) * dx + (y - ay) * dy) / Math.max(1.0E-4F, dx * dx + dy * dy), 0.0F, 1.0F);
            return (float) Math.hypot(x - ax - dx * t, y - ay - dy * t);
        }
    }

    public final What what;
    private final int[] dials;
    private final int[] top;
    private final int[] bottom;
    private final int[] out;
    /** The one somebody's drawn: a grille's, that of a hole in a bumper, or of the plates at the ends of a spoiler. */
    public final Outline own;
    public final List<KitThing> things;
    public final List<Bar> bars;
    /** What whoever made it calls it. */
    public final String name;

    private final String code;
    @Nullable
    private KitSums sums;

    /** One that's still being changed. */
    public static final class Draft {
        public What what;
        public int[] dials = new int[Dial.values().length];
        /**
         * A bumper's two edges, and how far out it goes at each place; or for a spoiler, how high the back of it is, how long it is from front to back, and how far
         * back.
         */
        public int[] top = new int[HANDLES];
        public int[] bottom = new int[HANDLES];
        public int[] out = new int[HANDLES];
        public Outline own = Outline.Preset.ROUNDED.outline;
        public List<KitThing> things = new ArrayList<>();
        public List<Bar> bars = new ArrayList<>();
        public String name = "";

        public Draft(What what) {
            this.what = what;
            for (Dial dial : Dial.values()) {
                dials[dial.ordinal()] = dial.first;
            }
            Arrays.fill(top, what == What.SPOILER ? 38 : TOP);
            Arrays.fill(bottom, what == What.SPOILER ? 34 : BOTTOM);
            Arrays.fill(out, what == What.SPOILER ? 3 : 2);
        }

        public Draft set(Dial dial, int which) {
            dials[dial.ordinal()] = which;
            return this;
        }

        public Draft set(Dial dial, Enum<?> which) {
            return set(dial, which.ordinal());
        }

        public int get(Dial dial) {
            return dials[dial.ordinal()];
        }

        public Draft top(int... at) {
            top = at;
            return this;
        }

        public Draft bottom(int... at) {
            bottom = at;
            return this;
        }

        public Draft out(int... at) {
            out = at;
            return this;
        }

        public Draft own(Outline own) {
            this.own = own;
            return this;
        }

        public Draft put(KitThing thing) {
            things.add(thing);
            return this;
        }

        public Draft bar(int x0, int y0, int x1, int y1, int wide, boolean both) {
            bars.add(new Bar(x0, y0, x1, y1, wide, both));
            return this;
        }

        public Draft named(String name) {
            this.name = name;
            return this;
        }

        public KitDesign done() {
            return new KitDesign(this);
        }
    }

    private KitDesign(Draft draft) {
        what = draft.what;
        dials = new int[Dial.values().length];
        for (Dial dial : Dial.values()) {
            dials[dial.ordinal()] = dial.isFor(what) ? Math.clamp(draft.get(dial), 0, dial.count - 1) : dial.first;
        }
        Draft plain = new Draft(what);
        top = (what.hasEdges() ? draft : plain).top.clone();
        bottom = (what.hasEdges() ? draft : plain).bottom.clone();
        out = (what.hasEdges() ? draft : plain).out.clone();
        for (int i = 0; i < HANDLES; i++) {
            out[i] = Math.clamp(out[i], 0, FURTHEST);
            if (what == What.SPOILER) {
                top[i] = Math.clamp(top[i], 0, DECK - 3);
                bottom[i] = Math.clamp(bottom[i], SHORTEST, TALL - 1);
            } else {
                top[i] = Math.clamp(top[i], 0, LOWEST_TOP);
                bottom[i] = Math.clamp(bottom[i], Math.max(HIGHEST_BOTTOM, top[i] + LEAST), TALL - 1);
            }
        }
        own = draft.own.isValid() ? draft.own : Outline.Preset.ROUNDED.outline;
        things = allowed(draft.things);
        bars = what != What.GRILLE ? List.of() : draft.bars.stream().filter(bar -> Math.abs(bar.x0 - bar.x1) + Math.abs(bar.y0 - bar.y1) >= 3).limit(MOST_BARS).toList();
        name = DashDesign.tidy(draft.name);
        code = LETTER + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes());
    }

    /** As many as there can be of each kind, and in all, and none that go on something else. */
    private List<KitThing> allowed(List<KitThing> from) {
        int[] counts = new int[KitThing.Kind.values().length];
        List<KitThing> out = new ArrayList<>();
        for (KitThing thing : from) {
            if (out.size() < MOST && thing.kind().isFor(what) && counts[thing.kind().ordinal()]++ < thing.kind().most) {
                out.add(thing);
            }
        }
        return List.copyOf(out);
    }

    /** One like it, to change. */
    public Draft draft() {
        Draft draft = new Draft(what);
        draft.dials = dials.clone();
        draft.top = top.clone();
        draft.bottom = bottom.clone();
        draft.out = out.clone();
        draft.own = own;
        draft.things = new ArrayList<>(things);
        draft.bars = new ArrayList<>(bars);
        draft.name = name;
        return draft;
    }

    /** The one that's in {@code slot} of {@code build}, or null if what's there isn't one of somebody's own. */
    @Nullable
    public static KitDesign on(com.reiko.cars.custom.Build build, PartSlot slot) {
        CustomPart part = build.part(slot);
        return part != null && part.design() instanceof KitDesign design ? design : null;
    }

    // ---- as text ----

    private static final int VERSION = 0;

    private byte[] bytes() {
        Bits bits = new Bits().put(VERSION, 2).put(what.ordinal(), 2);
        for (Dial dial : Dial.values()) {
            if (dial.isFor(what)) {
                bits.put(get(dial), dial.bits());
            }
        }
        if (what.hasEdges()) {
            for (int i = 0; i < HANDLES; i++) {
                bits.put(top[i], 6).put(bottom[i], 6).put(out[i], 4);
            }
        }
        bits.put(own.points() - 1, 4).put(own.round, 3);
        for (int i = 0; i < own.points(); i++) {
            bits.put(own.x(i), 6).put(own.y(i), 6);
        }
        bits.put(things.size(), 5);
        for (KitThing thing : things) {
            KitThing.Kind kind = thing.kind();
            bits.put(kind.ordinal(), 5).put(thing.x() + HALF, 8).put(thing.y(), 6).put(thing.w(), 7);
            if (!kind.isRound()) {
                bits.put(thing.h(), 6);
            }
            bits.put(thing.shape(), 5).put(thing.style(), 4).put(thing.skin().ordinal(), 4).put(thing.both()).put(thing.slant() + KitThing.STEEPEST, 4);
        }
        if (what == What.GRILLE) {
            bits.put(bars.size(), 6);
            for (Bar bar : bars) {
                bits.put(bar.x0 + HALF, 8).put(bar.y0, 6).put(bar.x1 + HALF, 8).put(bar.y1, 6).put(bar.wide - 1, 3).put(bar.both);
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
    private static KitDesign read(byte[] bytes) {
        Bits bits = new Bits(bytes, 0);
        if (bits.get(2) != VERSION) {
            return null;
        }
        Draft draft = new Draft(What.values()[bits.get(2)]);
        for (Dial dial : Dial.values()) {
            if (dial.isFor(draft.what)) {
                draft.set(dial, bits.get(dial.bits()));
            }
        }
        if (draft.what.hasEdges()) {
            for (int i = 0; i < HANDLES; i++) {
                draft.top[i] = bits.get(6);
                draft.bottom[i] = bits.get(6);
                draft.out[i] = bits.get(4);
            }
        }
        int points = bits.get(4) + 1;
        int round = bits.get(3);
        int[] at = new int[points * 2];
        for (int i = 0; i < at.length; i++) {
            at[i] = bits.get(6);
        }
        draft.own = new Outline(at, round);
        int count = bits.get(5);
        for (int i = 0; i < count && !bits.isShort(); i++) {
            KitThing.Kind kind = bits.get(KitThing.Kind.values(), 5);
            int x = bits.get(8) - HALF;
            int y = bits.get(6);
            int w = bits.get(7);
            int h = kind.isRound() ? w : bits.get(6);
            draft.put(new KitThing(kind, x, y, w, h, bits.get(5), bits.get(4), bits.get(Skin.values(), 4), bits.get(), bits.get(4) - KitThing.STEEPEST));
        }
        if (draft.what == What.GRILLE) {
            int own = bits.get(6);
            for (int i = 0; i < own && !bits.isShort(); i++) {
                draft.bar(bits.get(8) - HALF, bits.get(6), bits.get(8) - HALF, bits.get(6), bits.get(3) + 1, bits.get());
            }
        }
        byte[] said = new byte[bits.get(7)];
        for (int i = 0; i < said.length; i++) {
            said[i] = (byte) bits.get(8);
        }
        draft.name = new String(said, StandardCharsets.UTF_8);
        return bits.isShort() || !draft.own.isValid() ? null : draft.done();
    }

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    public static KitDesign of(String code) {
        if (!code.startsWith(LETTER) || code.length() > LONGEST) {
            return null;
        }
        try {
            KitDesign design = read(Base64.getUrlDecoder().decode(code.substring(LETTER.length())));
            return design != null && design.code.length() == code.length() ? design : null; // (with more after it, it isn't one)
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** What there is of a grille, a bumper or a spoiler till somebody says otherwise. */
    public static KitDesign plain(What what) {
        return switch (what) {
            case GRILLE -> KitPreset.BRIGHTWORK.design;
            case FRONT_BUMPER -> KitPreset.STREET.design;
            case REAR_BUMPER -> KitPreset.TIDY.design;
            case SPOILER -> KitPreset.DUCKTAIL.design;
        };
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
    public static KitDesign shared(String text) {
        String middle = ShareCode.read(MARK, text);
        return middle == null ? null : of(LETTER + middle);
    }

    // ---- its shape ----

    public int get(Dial dial) {
        return dials[dial.ordinal()];
    }

    public Skin skin(Dial dial) {
        return Skin.values()[get(dial)];
    }

    /** The color that's been picked for it. */
    public int accent() {
        return DashColor.values()[get(Dial.ACCENT)].rgb;
    }

    public Fill fill() {
        return Fill.values()[get(Dial.FILL)];
    }

    public Dial.Mount mount() {
        return Dial.Mount.values()[get(Dial.MOUNT)];
    }

    public Dial.Section section() {
        return Dial.Section.values()[get(Dial.SECTION)];
    }

    /** Whether a spoiler has anything at its ends. */
    public boolean hasPlates() {
        return what == What.SPOILER && (get(Dial.PLATES) > 0 || mount() == Dial.Mount.SIDES);
    }

    public boolean isTubes() {
        return what.isBumper() && get(Dial.MAKE) == Dial.Make.TUBES.ordinal();
    }

    public int top(int handle) {
        return top[handle];
    }

    public int bottom(int handle) {
        return bottom[handle];
    }

    public int out(int handle) {
        return out[handle];
    }

    /** How far down the board its top edge is {@code x} from the middle, and its bottom one; and how far out it goes there. For what those are on a spoiler, see {@link Draft#top}. */
    public float topAt(float x) {
        return along(top, x);
    }

    public float bottomAt(float x) {
        return along(bottom, x);
    }

    public float outAt(float x) {
        return along(out, x);
    }

    /** Between the places it goes through: straight from one to the next, or round, but never past either. */
    private float along(int[] through, float x) {
        float at = Math.clamp(Math.abs(x) / APART, 0.0F, HANDLES - 1.0F);
        int i = Math.min((int) at, HANDLES - 2);
        float t = at - i;
        float from = through[i];
        float to = through[i + 1];
        if (get(Dial.EDGE) == DashDesign.Edge.SHARP.ordinal() || from == to) {
            return from + (to - from) * t;
        }
        float leaves = slope(through, i);
        float arrives = slope(through, i + 1);
        float t2 = t * t;
        float t3 = t2 * t;
        return (2 * t3 - 3 * t2 + 1) * from + (t3 - 2 * t2 + t) * leaves + (3 * t2 - 2 * t3) * to + (t3 - t2) * arrives;
    }

    private static float slope(int[] through, int i) {
        if (i == 0) {
            return 0.0F; // (it goes on the same on the other side)
        }
        if (i == HANDLES - 1) {
            return through[i] - through[i - 1];
        }
        float before = through[i] - through[i - 1];
        float after = through[i + 1] - through[i];
        return before * after <= 0.0F ? 0.0F : 2.0F * before * after / (before + after);
    }

    /** Whether ({@code x}, {@code y}) on the board is on it, more or less: a spoiler's is anywhere along it. */
    public boolean holds(float x, float y) {
        return switch (what) {
            case GRILLE -> own.holds(x / HALF / 2.0F + 0.5F, y / TALL) || get(Dial.COUNT) > 0;
            case SPOILER -> true;
            default -> y >= topAt(x) - 1.0F && y <= bottomAt(x) + 1.0F;
        };
    }

    public int count(KitThing.Kind kind) {
        int count = 0;
        for (KitThing thing : things) {
            count += thing.kind() == kind ? thing.both() ? 2 : 1 : 0;
        }
        return count;
    }

    /** The first of {@code kind} on it, or null. */
    @Nullable
    public KitThing first(KitThing.Kind kind) {
        for (KitThing thing : things) {
            if (thing.kind() == kind) {
                return thing;
            }
        }
        return null;
    }

    /** Which things there's something wrong with: those that would be bolted to thin air. */
    public java.util.BitSet misplaced() {
        java.util.BitSet wrong = new java.util.BitSet();
        for (int i = 0; i < things.size(); i++) {
            KitThing thing = things.get(i);
            if (what.isBumper() && !thing.kind().isLevel() && thing.kind() != KitThing.Kind.HOOP && !holds(thing.x(), thing.y())) {
                wrong.set(i);
            }
        }
        return wrong;
    }

    /** Why nobody could make it, or null if they could. */
    @Nullable
    public Component trouble() {
        if (code.length() > LONGEST) {
            return Component.translatable("bodykit.reikocars.trouble.long");
        }
        int wrong = misplaced().nextSetBit(0);
        return wrong < 0 ? null : Component.translatable("bodykit.reikocars.trouble.edge", things.get(wrong).kind().displayName());
    }

    public boolean isWhole() {
        return trouble() == null;
    }

    // ---- what it comes to ----

    /** What it weighs, what it's worth and what it does. */
    public KitSums sums() {
        if (sums == null) {
            sums = new KitSums(this);
        }
        return sums;
    }

    @Override
    public String part() {
        return what.part;
    }

    @Override
    public Component displayName() {
        if (!name.isEmpty()) {
            return Component.translatable("bodykit.reikocars.named." + what.letter, name);
        }
        KitPreset preset = KitPreset.of(this);
        return preset == null ? Component.translatable("item.reikocars." + what.part) : Component.translatable("bodykit.reikocars.named." + what.letter, preset.displayName());
    }

    @Override
    public List<SizedIngredient> materials() {
        return sums().materials();
    }

    /** Whether {@code build}'s grille, both its bumpers and its spoiler are all somebody's own. */
    public static boolean isWholeKit(com.reiko.cars.custom.Build build) {
        return Arrays.stream(What.values()).allMatch(what -> build.has(what.slot) && build.part(what.slot).design() instanceof KitDesign);
    }

    @Override
    public CustomPart on(CustomPart plain) {
        KitSums sums = sums();
        java.util.Map<String, Float> stats = new java.util.HashMap<>(plain.stats());
        sums.stats().forEach(stats::put);
        float worth = sums.worth;
        return new CustomPart(plain.index(), plain.id(), plain.kind(), Math.round(sums.mass * 10.0F) / 10.0F, List.of(worth / 2.0F, worth, worth + 25.0F, worth + 90.0F), java.util.Map.copyOf(stats), null, this);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof KitDesign design && code.equals(design.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return what + " with " + things.size() + " things on it, " + Arrays.toString(top) + " to " + Arrays.toString(bottom);
    }
}
