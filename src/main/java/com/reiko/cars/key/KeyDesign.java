package com.reiko.cars.key;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.dashboard.Finish;
import com.reiko.cars.glass.Bits;
import com.reiko.cars.glass.ShareCode;
import com.reiko.cars.registry.ModItems;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.BitSet;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * A key as somebody's drawn it up at a Key Bench: the shape of its fob, what that's made of and what's on it, how the blade goes on and what it's plated with, and
 * what hangs on its ring. (What's cut into the blade isn't part of it: that goes by the car, see {@link Teeth}.) It's drawn on a board {@link #WIDE} points across and
 * {@link #TALL} down, with the blade at the top. Never changed once it's made: for one that's nearly the same, change a {@link #draft}.
 */
public final class KeyDesign {
    public static final int LONGEST = 600;
    public static final Codec<KeyDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        KeyDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not a key: " + code) : DataResult.success(design);
    }, KeyDesign::code);

    public static final StreamCodec<ByteBuf, KeyDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(LONGEST).map(code -> {
        KeyDesign design = of(code);
        return design == null ? KeyPreset.DAILY.design : design;
    }, KeyDesign::code);

    /** What one to share starts with. */
    public static final String MARK = "RKK1-";

    /** The board, in points, and its middle. */
    public static final int WIDE = 64;
    public static final int TALL = 96;
    public static final float MID_X = WIDE / 2.0F;
    public static final float MID_Y = TALL / 2.0F;
    /** Its edge goes through this many places, evenly round its middle, and none of them nearer to that than this. */
    public static final int HANDLES = 24;
    public static final int LEAST = 9;
    /** How many things there's room for on it. */
    public static final int MOST = 14;
    public static final int LONGEST_NAME = 20;
    /** How many points of its edge there are for each handle. */
    private static final int FINE = 5;

    /** How its edge goes from one place to the next. */
    public enum Edge {
        SOFT, SHARP;

        public Component displayName() {
            return word("edge", this);
        }
    }

    /** How thick the fob is. */
    public enum Thick {
        CARD(2.4F), SLIM(5.0F), MEDIUM(8.0F), CHUNKY(12.0F);

        /** In points of the board. */
        public final float points;

        Thick(float points) {
            this.points = points;
        }

        public Component displayName() {
            return word("thick", this);
        }
    }

    /** What the blade and the fob have to do with each other. */
    public enum Join {
        /** No fob at all: the shape's the head of the key itself, all of one metal. */
        BARE,
        /** The blade's fixed in the end of the fob. */
        FIXED,
        /** The blade folds out of the side of it. */
        FLIP,
        /** A key and a fob, side by side on a ring. */
        RING,
        /** Only the stub of a blade shows: the rest's hidden inside. */
        HIDDEN;

        public Component displayName() {
            return word("join", this);
        }
    }

    /** Where the notches are in the blade. */
    public enum Cut {
        EDGE, DOUBLE, GROOVE;

        public Component displayName() {
            return word("cut", this);
        }
    }

    private static Component word(String what, Enum<?> which) {
        return Component.translatable("key.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT));
    }

    private final int[] radii;
    public final Edge edge;
    public final Thick thick;
    public final Join join;
    public final Cut cut;
    public final Metal metal;
    public final Metal ring;
    public final Finish finish;
    public final DashColor color;
    /** How wide the band round its edge is, 0 for none, and its color. */
    public final int rim;
    public final DashColor rimColor;
    public final Keychain charm;
    public final DashColor charmColor;
    public final List<KeyThing> things;
    /** What whoever made it calls it. */
    public final String name;

    private final String code;
    private float[][] outline;

    /** One that's still being changed. */
    public static final class Draft {
        public int[] radii = new int[HANDLES];
        public Edge edge = Edge.SOFT;
        public Thick thick = Thick.MEDIUM;
        public Join join = Join.FIXED;
        public Cut cut = Cut.EDGE;
        public Metal metal = Metal.STEEL;
        public Metal ring = Metal.STEEL;
        public Finish finish = Finish.VINYL;
        public DashColor color = DashColor.BLACK;
        public int rim;
        public DashColor rimColor = DashColor.SILVER;
        public Keychain charm = Keychain.NONE;
        public DashColor charmColor = DashColor.RED;
        public List<KeyThing> things = new ArrayList<>();
        public String name = "";

        public Draft() {
            form(KeyForm.REMOTE);
        }

        public Draft form(KeyForm form) {
            radii = form.radii();
            return this;
        }

        public Draft built(Edge edge, Thick thick, Join join, Cut cut, Metal metal) {
            this.edge = edge;
            this.thick = thick;
            this.join = join;
            this.cut = cut;
            this.metal = metal;
            return this;
        }

        public Draft clad(Finish finish, DashColor color, int rim, DashColor rimColor) {
            this.finish = finish;
            this.color = color;
            this.rim = rim;
            this.rimColor = rimColor;
            return this;
        }

        public Draft hung(Metal ring, Keychain charm, DashColor charmColor) {
            this.ring = ring;
            this.charm = charm;
            this.charmColor = charmColor;
            return this;
        }

        public Draft put(KeyThing thing) {
            things.add(thing);
            return this;
        }

        public Draft named(String name) {
            this.name = name;
            return this;
        }

        public KeyDesign done() {
            return new KeyDesign(this);
        }
    }

    private KeyDesign(Draft draft) {
        radii = new int[HANDLES];
        for (int i = 0; i < HANDLES; i++) {
            radii[i] = Math.clamp(draft.radii[i], LEAST, most(i));
        }
        edge = draft.edge;
        thick = draft.thick;
        join = draft.join;
        cut = draft.cut;
        metal = draft.metal;
        ring = draft.ring;
        finish = draft.finish;
        color = draft.color;
        rim = Math.clamp(draft.rim, 0, 3);
        rimColor = draft.rimColor;
        charm = draft.charm;
        charmColor = draft.charmColor;
        things = allowed(draft.things);
        name = tidy(draft.name);
        code = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes());
    }

    /** As many as there can be of each kind, and in all. */
    private static List<KeyThing> allowed(List<KeyThing> from) {
        int[] counts = new int[KeyThing.Kind.values().length];
        List<KeyThing> out = new ArrayList<>();
        for (KeyThing thing : from) {
            if (out.size() < MOST && counts[thing.kind().ordinal()]++ < thing.kind().most) {
                out.add(thing);
            }
        }
        return List.copyOf(out);
    }

    /** How far out handle {@code i} can go: to the edge of the board, all but two points. */
    public static int most(int i) {
        double way = Math.PI * 2.0 * i / HANDLES;
        double across = Math.abs(Math.sin(way));
        double up = Math.abs(Math.cos(way));
        return (int) Math.min(across < 1.0E-6 ? 99.0 : (MID_X - 2.0) / across, up < 1.0E-6 ? 99.0 : (MID_Y - 6.0) / up);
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
        draft.radii = radii.clone();
        draft.name = name;
        draft.things = new ArrayList<>(things);
        return draft.built(edge, thick, join, cut, metal).clad(finish, color, rim, rimColor).hung(ring, charm, charmColor);
    }

    // ---- as text ----

    private static final int VERSION = 0;

    private byte[] bytes() {
        Bits bits = new Bits().put(VERSION, 3).put(edge.ordinal(), 1).put(thick.ordinal(), 2).put(join.ordinal(), 3).put(cut.ordinal(), 2).put(metal.ordinal(), 3).put(ring.ordinal(), 3)
                .put(finish.ordinal(), 4).put(color.ordinal(), 5).put(rim, 2).put(rimColor.ordinal(), 5).put(charm.ordinal(), 4).put(charmColor.ordinal(), 5);
        for (int radius : radii) {
            bits.put(radius, 6);
        }
        bits.put(things.size(), 4);
        for (KeyThing thing : things) {
            bits.put(thing.kind().ordinal(), 3).put(thing.x(), 6).put(thing.y(), 7).put(thing.w(), 7).put(thing.h(), 6).put(thing.style(), 2).put(thing.a().ordinal(), 5).put(thing.b().ordinal(), 5)
                    .put(thing.what(), 5);
            if (thing.kind() == KeyThing.Kind.WORDS) {
                bits.put(thing.text().length(), 4);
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
    private static KeyDesign read(byte[] bytes) {
        Bits bits = new Bits(bytes, 0);
        if (bits.get(3) != VERSION) {
            return null;
        }
        Draft draft = new Draft();
        draft.edge = bits.get(Edge.values(), 1);
        draft.thick = bits.get(Thick.values(), 2);
        draft.join = bits.get(Join.values(), 3);
        draft.cut = bits.get(Cut.values(), 2);
        draft.metal = bits.get(Metal.values(), 3);
        draft.ring = bits.get(Metal.values(), 3);
        draft.finish = bits.get(Finish.values(), 4);
        draft.color = bits.get(DashColor.values(), 5);
        draft.rim = bits.get(2);
        draft.rimColor = bits.get(DashColor.values(), 5);
        draft.charm = bits.get(Keychain.values(), 4);
        draft.charmColor = bits.get(DashColor.values(), 5);
        for (int i = 0; i < HANDLES; i++) {
            draft.radii[i] = bits.get(6);
        }
        int count = bits.get(4);
        for (int i = 0; i < count; i++) {
            KeyThing.Kind kind = bits.get(KeyThing.Kind.values(), 3);
            int x = bits.get(6);
            int y = bits.get(7);
            int w = bits.get(7);
            int h = bits.get(6);
            int style = bits.get(2);
            DashColor a = bits.get(DashColor.values(), 5);
            DashColor b = bits.get(DashColor.values(), 5);
            int what = bits.get(5);
            StringBuilder text = new StringBuilder();
            if (kind == KeyThing.Kind.WORDS) {
                int letters = bits.get(4);
                for (int letter = 0; letter < letters; letter++) {
                    text.append((char) (' ' + bits.get(6)));
                }
            }
            if (bits.isShort()) {
                return null;
            }
            draft.things.add(new KeyThing(kind, x, y, w, h, style, a, b, what, text.toString()));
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
    public static KeyDesign of(String code) {
        if (code.isEmpty() || code.length() > LONGEST) {
            return null;
        }
        try {
            KeyDesign design = read(Base64.getUrlDecoder().decode(code));
            return design != null && design.code.length() == code.length() ? design : null; // (with more after it, it isn't one)
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public String code() {
        return code;
    }

    /** A code to give somebody else. */
    public String share() {
        return ShareCode.of(MARK, code);
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static KeyDesign shared(String text) {
        String middle = ShareCode.read(MARK, text);
        return middle == null ? null : of(middle);
    }

    // ---- its shape ----

    /** How far from the middle its edge is at handle {@code i}: 0 is straight up, and they go round to the right. */
    public int radius(int i) {
        return radii[i];
    }

    /** Where handle {@code i} is on the board. */
    public float[] handle(int i) {
        return handle(i, radii[i]);
    }

    public static float[] handle(int i, float radius) {
        double way = Math.PI * 2.0 * i / HANDLES;
        return new float[] {MID_X + radius * (float) Math.sin(way), MID_Y - radius * (float) Math.cos(way)};
    }

    /** All the way round it from the top, to the right: x and y of each place. They're all in sight of its middle. */
    public float[][] outline() {
        if (outline == null) {
            float[][] out = new float[edge == Edge.SHARP ? HANDLES : HANDLES * FINE][];
            for (int i = 0; i < out.length; i++) {
                if (edge == Edge.SHARP) {
                    out[i] = handle(i);
                    continue;
                }
                int at = i / FINE;
                float t = i % FINE / (float) FINE;
                float p = radii[Math.floorMod(at - 1, HANDLES)];
                float q = radii[at];
                float r = radii[(at + 1) % HANDLES];
                float s = radii[(at + 2) % HANDLES];
                // (Round by round, how far out it is goes smoothly from one handle to the next: that way it can't cross itself.)
                float out1 = 0.5F * (2.0F * q + (r - p) * t + (2.0F * p - 5.0F * q + 4.0F * r - s) * t * t + (3.0F * q - p - 3.0F * r + s) * t * t * t);
                double way = Math.PI * 2.0 * (at + t) / HANDLES;
                out1 = Math.clamp(out1, LEAST - 1.0F, 60.0F);
                out[i] = new float[] {Math.clamp(MID_X + out1 * (float) Math.sin(way), 0.5F, WIDE - 0.5F), Math.clamp(MID_Y - out1 * (float) Math.cos(way), 0.5F, TALL - 0.5F)};
            }
            outline = out;
        }
        return outline;
    }

    /** How far ({@code x}, {@code y}) is inside its edge, in points: less than nothing for outside. */
    public float inside(float x, float y) {
        float[][] line = outline();
        float best = Float.MAX_VALUE;
        boolean in = false;
        for (int i = 0, j = line.length - 1; i < line.length; j = i++) {
            float ax = line[j][0];
            float ay = line[j][1];
            float bx = line[i][0];
            float by = line[i][1];
            if (ay > y != by > y && x < (bx - ax) * (y - ay) / (by - ay) + ax) {
                in = !in;
            }
            float ex = bx - ax;
            float ey = by - ay;
            float t = Math.clamp(((x - ax) * ex + (y - ay) * ey) / Math.max(1.0E-6F, ex * ex + ey * ey), 0.0F, 1.0F);
            float dx = x - ax - ex * t;
            float dy = y - ay - ey * t;
            best = Math.min(best, dx * dx + dy * dy);
        }
        float far = (float) Math.sqrt(best);
        return in ? far : -far;
    }

    /** Its top, bottom, left and right, in points. */
    public float[] bounds() {
        float[] out = {TALL, 0.0F, WIDE, 0.0F};
        for (float[] at : outline()) {
            out[0] = Math.min(out[0], at[1]);
            out[1] = Math.max(out[1], at[1]);
            out[2] = Math.min(out[2], at[0]);
            out[3] = Math.max(out[3], at[0]);
        }
        return out;
    }

    // ---- what's on it ----

    /** Whether all of {@code thing}'s on it. */
    public boolean fits(KeyThing thing) {
        int steps = 16;
        for (int i = 0; i < steps; i++) {
            double way = Math.PI * 2.0 * i / steps;
            float dx = (float) Math.sin(way);
            float dy = (float) Math.cos(way);
            if (!thing.isRound() && thing.kind() != KeyThing.Kind.EMBLEM && thing.kind() != KeyThing.Kind.BADGE) {
                float most = Math.max(Math.abs(dx), Math.abs(dy));
                dx /= most;
                dy /= most;
            }
            float shy = 0.92F;
            if (inside(thing.midX() + dx * thing.w() / 2.0F * shy, thing.midY() + dy * thing.h() / 2.0F * shy) < 0.6F) {
                return false;
            }
        }
        return true;
    }

    /** Which things there's something wrong with: those that hang over the edge, and buttons that are in each other's way. */
    public BitSet misplaced() {
        BitSet out = new BitSet();
        for (int i = 0; i < things.size(); i++) {
            if (!fits(things.get(i)) || join == Join.BARE && things.get(i).kind() == KeyThing.Kind.BUTTON) {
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
            return Component.translatable("key.reikocars.trouble.long");
        }
        for (KeyThing thing : things) {
            if (join == Join.BARE && thing.kind() == KeyThing.Kind.BUTTON) {
                return Component.translatable("key.reikocars.trouble.bare");
            }
            if (!fits(thing)) {
                return Component.translatable("key.reikocars.trouble.edge", thing.kind().displayName());
            }
        }
        for (int i = 0; i < things.size(); i++) {
            for (int j = 0; j < i; j++) {
                if (things.get(i).hits(things.get(j))) {
                    return Component.translatable("key.reikocars.trouble.overlap", things.get(j).job().displayName(), things.get(i).job().displayName());
                }
            }
        }
        return null;
    }

    public boolean isWhole() {
        return trouble() == null;
    }

    public int count(KeyThing.Kind kind) {
        int count = 0;
        for (KeyThing thing : things) {
            count += thing.kind() == kind ? 1 : 0;
        }
        return count;
    }

    public boolean has(KeyThing.Kind kind) {
        return count(kind) > 0;
    }

    /** Whether there's a button on it that does {@code job}. */
    public boolean does(FobButton job) {
        for (KeyThing thing : things) {
            if (thing.kind() == KeyThing.Kind.BUTTON && thing.job() == job) {
                return true;
            }
        }
        return false;
    }

    // ---- what it comes to ----

    public Component displayName() {
        if (!name.isEmpty()) {
            return Component.literal(name);
        }
        KeyPreset preset = KeyPreset.of(this);
        return preset == null ? Component.translatable("key.reikocars.own") : preset.displayName();
    }

    /** What it takes to make one, besides the badge that goes on it. */
    public List<SizedIngredient> materials() {
        List<SizedIngredient> out = new ArrayList<>();
        out.add(SizedIngredient.of(ModItems.BLANK_KEY.get(), 1));
        int[] gems = new int[KeyThing.Gem.values().length];
        for (KeyThing thing : things) {
            if (thing.kind() == KeyThing.Kind.STONE) {
                gems[thing.gem().ordinal()]++;
            }
        }
        List<String> takes = new ArrayList<>();
        if (metal.takes != null) {
            takes.add(metal.takes);
        }
        if (join != Join.BARE) {
            String shell = switch (finish) {
                case LEATHER, SUEDE -> "c:leathers";
                case WOOD -> "minecraft:planks";
                case CARBON -> "minecraft:coals";
                case GLOSS, PAINTED -> "c:dyes";
                default -> null;
            };
            if (shell != null) {
                takes.add(shell);
            }
            add(out, "c:nuggets/iron", finish == Finish.BRUSHED || finish == Finish.TURNED ? 6 : 3);
            int buttons = count(KeyThing.Kind.BUTTON);
            add(out, "c:dusts/redstone", (buttons + 3) / 4 + gems[KeyThing.Gem.RUBY.ordinal()] / 5);
        }
        if (charm.takes != null) {
            takes.add(charm.takes);
        }
        for (KeyThing.Gem gem : KeyThing.Gem.values()) {
            if (gems[gem.ordinal()] > 0 && (gem != KeyThing.Gem.RUBY || join == Join.BARE || !has(KeyThing.Kind.BUTTON))) {
                takes.add(gem.takes);
            }
        }
        takes.stream().distinct().forEach(tag -> add(out, tag, (int) takes.stream().filter(tag::equals).count()));
        return out;
    }

    private static void add(List<SizedIngredient> to, String tag, int count) {
        if (count > 0) {
            to.add(PartDesign.some(tag, count));
        }
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof KeyDesign design && design.code.equals(code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return "KeyDesign[" + code + ", " + Arrays.toString(radii) + "]";
    }
}
