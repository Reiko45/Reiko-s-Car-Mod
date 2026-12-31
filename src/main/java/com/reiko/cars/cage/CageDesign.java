package com.reiko.cars.cage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.chassis.FrameDesign.Metal;
import com.reiko.cars.chassis.FrameTableBlockEntity;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.glass.Bits;
import com.reiko.cars.glass.ShareCode;
import com.reiko.cars.interior.Fabric;
import com.reiko.cars.interior.Stitch;
import com.reiko.cars.interior.Upholstery;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * A roll cage, as somebody's drawn it up at a Cage Bench: where its joints are, which bars go between them, and what it's all made of. Bars are drawn on the car's right, and
 * there's one like each on its left, but for those that are the same the other way round (a hoop goes over from one side to the other), and those somebody only wants the one of.
 */
public final class CageDesign implements PartDesign {
    /** The part that's of somebody's own. */
    public static final String PART = "cage_handmade";
    /** What its {@link #code} starts with; and what one to share does. */
    public static final String LETTER = "c";
    public static final String MARK = "RCC1-";
    public static final int LONGEST = 560;
    public static final int LONGEST_NAME = 24;
    public static final int MOST_JOINTS = 28;
    public static final int MOST_BARS = 28;
    /** How many joints one bar can go through. */
    public static final int MOST_SPOTS = 8;

    /** How thick a main bar can be, in millimeters, and its walls. A brace is a size thinner than thinnest is to {@code SIZES[size]}. */
    public static final int[] SIZES = {35, 40, 45, 50, 57};
    public static final float[] WALLS = {1.6F, 2.4F, 3.2F, 4.0F};
    private static final float BRACE = 0.8F;

    public static final Codec<CageDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        CageDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not a roll cage: " + code) : DataResult.success(design);
    }, CageDesign::code);

    public static final StreamCodec<ByteBuf, CageDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(LONGEST).map(code -> {
        CageDesign design = of(code);
        return design == null ? plain() : design;
    }, CageDesign::code);

    /** Where one is, on the car's right: how far out from the middle, up from the floor and back from the cowl, as {@link CageRoom} has it. */
    public record Joint(int across, int up, int along) {
        public Joint {
            across = Mth.clamp(across, 0, CageRoom.ACROSS);
            up = Mth.clamp(up, 0, CageRoom.UP);
            along = Mth.clamp(along, 0, CageRoom.ALONG);
        }

        /** Whether there's only one of it, and not one on each side. */
        public boolean isMiddle() {
            return across == 0;
        }
    }

    /** One of a joint's two: the one on the right, or on the left. */
    public record Spot(int joint, boolean left) {
        public Spot other() {
            return new Spot(joint, !left);
        }
    }

    /** One tube: every joint it goes through, from one end to the other (it's bent at those between); whether it's one of the thinner ones; and whether there's only this one. */
    public record Bar(List<Spot> spots, boolean brace, boolean alone) {
        public Bar {
            spots = List.copyOf(spots);
        }

        /** The one like it on the car's other side. */
        public Bar other() {
            return new Bar(spots.stream().map(Spot::other).toList(), brace, alone);
        }

        public Bar with(List<Spot> spots) {
            return new Bar(spots, brace, alone);
        }

        public Spot first() {
            return spots.getFirst();
        }

        public Spot last() {
            return spots.getLast();
        }

        public boolean isEnd(int at) {
            return at == 0 || at == spots.size() - 1;
        }

        /** Whether it goes through that joint, on either side. */
        public boolean has(int joint) {
            return spots.stream().anyMatch(spot -> spot.joint == joint);
        }
    }

    public final List<Joint> joints;
    public final List<Bar> bars;
    private final int[] picks;
    public final String name;
    private final String code;

    private CageDesign(List<Joint> joints, List<Bar> bars, int[] picks, String name) {
        this.joints = List.copyOf(joints);
        this.bars = List.copyOf(bars);
        this.picks = picks;
        this.name = tidy(name);
        this.code = write();
    }

    /** One with those joints and bars: whatever there is to pick is what's usual. */
    public static CageDesign of(List<Joint> joints, List<Bar> bars) {
        return EMPTY.with(joints, bars);
    }

    /** Nothing at all, yet. */
    public static final CageDesign EMPTY = new CageDesign(List.of(), List.of(), Pick.ALL.stream().mapToInt(pick -> pick.usual).toArray(), "");

    /** One that's nothing special. */
    public static CageDesign plain() {
        return CagePreset.FULL.design();
    }

    // ---- what's been picked ----

    public int get(Pick pick) {
        return picks[pick.ordinal()];
    }

    public boolean is(Pick pick) {
        return get(pick) != 0;
    }

    /** The cabin it was measured for. */
    public CageRoom room() {
        return CageRoom.LIST.get(Math.min(get(Pick.CABIN), CageRoom.LIST.size() - 1));
    }

    public Metal metal() {
        return Metal.values()[get(Pick.METAL)];
    }

    public boolean isPainted() {
        return get(Pick.FINISH) == Pick.PAINTED;
    }

    public int color() {
        return get(Pick.COLOR);
    }

    /** What its padding's covered in. */
    public Upholstery cover() {
        return new Upholstery(Fabric.ALL.get(get(Pick.FABRIC)), Stitch.PLAIN, get(Pick.PAD_COLOR), get(Pick.PAD_COLOR), get(Pick.THREAD));
    }

    /** How thick a bar is, in millimeters. */
    public double wide(boolean brace) {
        return SIZES[get(Pick.SIZE)] * (brace ? BRACE : 1.0);
    }

    /** And its wall: a brace's is a little thinner too. */
    public double wall(boolean brace) {
        return Math.max(1.5, WALLS[get(Pick.WALL)] * (brace ? 0.9 : 1.0));
    }

    /** Half as thick as it's drawn, in pixels: a little more than it'd be, or there'd be nothing to see. */
    public float half(boolean brace) {
        return (float) wide(brace) * 0.01F;
    }

    // ---- which there's one of ----

    /** {@code spot}, said the one way there is to: a joint in the middle hasn't a left and a right. */
    private Spot plainly(Spot spot) {
        return spot.left && joints.get(spot.joint).isMiddle() ? spot.other() : spot;
    }

    private List<Spot> plainly(List<Spot> spots) {
        return spots.stream().map(this::plainly).toList();
    }

    /** Whether {@code bar}'s the same on the car's other side, and so there's only the one of it anyway. */
    public boolean isOwnOther(Bar bar) {
        List<Spot> own = plainly(bar.spots);
        List<Spot> other = plainly(bar.other().spots);
        return own.equals(other) || own.equals(other.reversed());
    }

    /** Whether there's one like {@code bar} on the other side as well. */
    public boolean isPair(Bar bar) {
        return !bar.alone && !isOwnOther(bar);
    }

    /** Whether two bars go through the same joints, whichever way round. */
    public boolean isSame(Bar a, Bar b) {
        List<Spot> one = plainly(a.spots);
        List<Spot> two = plainly(b.spots);
        List<Spot> three = plainly(b.other().spots);
        return one.equals(two) || one.equals(two.reversed()) || !(a.alone && b.alone) && (one.equals(three) || one.equals(three.reversed()));
    }

    // ---- one like it ----

    public CageDesign with(Pick pick, int value) {
        int to = Mth.clamp(value, 0, pick == Pick.CABIN ? CageRoom.LIST.size() - 1 : pick.most);
        if (get(pick) == to) {
            return this;
        }
        int[] out = picks.clone();
        out[pick.ordinal()] = to;
        return new CageDesign(joints, bars, out, name);
    }

    public CageDesign with(Pick pick, Enum<?> value) {
        return with(pick, value.ordinal());
    }

    /** The same, for that cabin. */
    public CageDesign in(CageRoom room) {
        return with(Pick.CABIN, room.number);
    }

    public CageDesign padded(int where, Fabric fabric, int color, int thread) {
        return with(Pick.PADS, where).with(Pick.FABRIC, fabric).with(Pick.PAD_COLOR, color).with(Pick.THREAD, thread);
    }

    public CageDesign painted(int color) {
        return with(Pick.FINISH, Pick.PAINTED).with(Pick.COLOR, color);
    }

    public CageDesign named(String name) {
        return new CageDesign(joints, bars, picks, name);
    }

    /**
     * The same, with a bend in the bar numbered {@code bar}, {@code there} on that side of the car, between the joints numbered {@code piece} - 1 and {@code piece} of it. One that's the same on both sides, like a
     * hoop, is bent on both. @return null if there's no room for any more
     */
    @Nullable
    public CageDesign bent(int bar, int piece, Joint there, boolean left) {
        Bar was = bars.get(bar);
        List<Spot> spots = new ArrayList<>(was.spots);
        int joint = joints.size();
        if (isOwnOther(was) && !there.isMiddle()) {
            int most = spots.size();
            int other = most - piece;
            if (piece == other) { // (right in the middle of it: whichever side comes first has the first of them)
                left = spots.get(piece - 1).left;
                spots.add(piece, new Spot(joint, !left));
                spots.add(piece, new Spot(joint, left));
            } else {
                spots.add(Math.max(piece, other), new Spot(joint, piece > other ? left : !left));
                spots.add(Math.min(piece, other), new Spot(joint, piece > other ? !left : left));
            }
        } else {
            spots.add(piece, new Spot(joint, left && !there.isMiddle()));
        }
        if (spots.size() > MOST_SPOTS || joint >= MOST_JOINTS) {
            return null;
        }
        List<Joint> all = new ArrayList<>(joints);
        all.add(there);
        List<Bar> out = new ArrayList<>(bars);
        out.set(bar, was.with(spots));
        return with(all, out);
    }

    /** Whether joint {@code joint} is in the middle, and has to stay there for some bar to be the same on both sides. */
    public boolean isKeptInTheMiddle(int joint) {
        return joints.get(joint).isMiddle() && bars.stream().anyMatch(bar -> bar.has(joint) && isOwnOther(bar));
    }

    /** The same, with joint {@code joint} at {@code to}: and whatever's welded to a bar that goes through it, part of the way along, still is. */
    public CageDesign moved(int joint, Joint to) {
        CageRoom room = room();
        float near = CageTest.near(room);
        List<Joint> now = new ArrayList<>(joints);
        now.set(joint, to);
        boolean[] is = new boolean[now.size()];
        is[joint] = true;
        for (boolean more = true; more;) { // (and what's welded to that, and so on)
            more = false;
            for (Bar bar : bars) {
                for (Bar one : isPair(bar) ? List.of(bar, bar.other()) : List.of(bar)) {
                    for (int k = 1; k < one.spots.size(); k++) {
                        Spot from = one.spots.get(k - 1);
                        Spot next = one.spots.get(k);
                        if (!is[from.joint] && !is[next.joint]) {
                            continue;
                        }
                        float[] a = room.at(joints.get(from.joint), from.left);
                        float[] b = room.at(joints.get(next.joint), next.left);
                        for (int i = 0; i < is.length; i++) {
                            float[] at = room.at(joints.get(i), false);
                            float t = CageTest.nearest(a, b, at);
                            if (is[i] || t < 0.01F || t > 0.99F || CageTest.far(a, b, at) >= near) {
                                continue;
                            }
                            float[] c = room.at(now.get(from.joint), from.left);
                            float[] d = room.at(now.get(next.joint), next.left);
                            // (As far off the middle of it as it was.)
                            float[] on = new float[3];
                            for (int v = 0; v < 3; v++) {
                                on[v] = at[v] + Mth.lerp(t, c[v] - a[v], d[v] - b[v]);
                            }
                            on[0] = Math.max(0.0F, on[0]);
                            Joint there = room.nearest(on);
                            now.set(i, joints.get(i).isMiddle() ? new Joint(0, there.up, there.along) : there);
                            is[i] = more = true;
                        }
                    }
                }
            }
        }
        return with(now, bars);
    }

    /** With those joints and bars: tidied up, so none's there for nothing or twice. */
    public CageDesign with(List<Joint> joints, List<Bar> bars) {
        // Joints that have been put in the same place are one.
        int[] to = new int[joints.size()];
        List<Joint> kept = new ArrayList<>();
        for (int i = 0; i < to.length; i++) {
            int same = kept.indexOf(joints.get(i));
            to[i] = same >= 0 ? same : kept.size();
            if (same < 0) {
                kept.add(joints.get(i));
            }
        }
        CageDesign all = new CageDesign(kept, List.of(), picks, name);
        List<Bar> out = new ArrayList<>();
        for (Bar bar : bars) {
            List<Spot> spots = new ArrayList<>();
            for (Spot spot : bar.spots) {
                Spot next = all.plainly(new Spot(to[spot.joint], spot.left));
                if (spots.isEmpty() || !spots.getLast().equals(next)) {
                    spots.add(next);
                }
            }
            Bar tidy = bar.with(spots.size() > MOST_SPOTS ? spots.subList(0, MOST_SPOTS) : spots);
            if (spots.size() > 1 && out.stream().noneMatch(other -> all.isSame(other, tidy))) {
                out.add(tidy);
            }
        }
        // And one that nothing goes through isn't there.
        int[] number = new int[kept.size()];
        List<Joint> used = new ArrayList<>();
        for (int i = 0; i < number.length; i++) {
            int joint = i;
            number[i] = out.stream().anyMatch(bar -> bar.has(joint)) ? used.size() : -1;
            if (number[i] >= 0) {
                used.add(kept.get(i));
            }
        }
        out.replaceAll(bar -> bar.with(bar.spots.stream().map(spot -> new Spot(number[spot.joint], spot.left)).toList()));
        return used.size() > MOST_JOINTS || out.size() > MOST_BARS ? this : new CageDesign(used, out, picks, name);
    }

    /** No longer than there's room for, and nothing in it that isn't for reading. */
    public static String tidy(String name) {
        StringBuilder out = new StringBuilder();
        name.strip().codePoints().filter(letter -> letter >= ' ' && letter != '§' && !Character.isISOControl(letter)).limit(LONGEST_NAME).forEach(out::appendCodePoint);
        return out.toString().strip(); // (It can be cut off just after a space.)
    }

    // ---- as text ----

    private String write() {
        Bits bits = new Bits();
        for (Pick pick : Pick.ALL) {
            bits.put(get(pick), pick.bits());
        }
        bits.put(joints.size(), 5);
        for (Joint joint : joints) {
            bits.put(joint.across, 6).put(joint.up, 7).put(joint.along, 7);
        }
        bits.put(bars.size(), 5);
        for (Bar bar : bars) {
            bits.put(bar.spots.size() - 1, 3).put(bar.brace).put(bar.alone);
            for (Spot spot : bar.spots) {
                bits.put(spot.joint, 5).put(spot.left);
            }
        }
        byte[] said = name.getBytes(StandardCharsets.UTF_8);
        bits.put(said.length, 7);
        for (byte each : said) {
            bits.put(each & 255, 8);
        }
        return LETTER + Base64.getUrlEncoder().withoutPadding().encodeToString(bits.bytes());
    }

    @Override
    public String code() {
        return code;
    }

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    public static CageDesign of(String code) {
        if (!code.startsWith(LETTER) || code.length() > LONGEST) {
            return null;
        }
        byte[] bytes;
        try {
            bytes = Base64.getUrlDecoder().decode(code.substring(LETTER.length()));
        } catch (IllegalArgumentException e) {
            return null;
        }
        int[] picks = new int[Pick.ALL.size()];
        Bits bits = new Bits(bytes, 0);
        for (Pick pick : Pick.ALL) {
            int value = bits.get(pick.bits());
            if (value > pick.most) {
                return null;
            }
            picks[pick.ordinal()] = value;
        }
        List<Joint> joints = new ArrayList<>();
        for (int i = bits.get(5); i > 0 && !bits.isShort(); i--) {
            joints.add(new Joint(bits.get(6), bits.get(7), bits.get(7)));
        }
        List<Bar> bars = new ArrayList<>();
        for (int i = bits.get(5); i > 0 && !bits.isShort(); i--) {
            int spots = bits.get(3) + 1;
            boolean brace = bits.get();
            boolean alone = bits.get();
            List<Spot> through = new ArrayList<>();
            for (int k = 0; k < spots; k++) {
                Spot spot = new Spot(bits.get(5), bits.get());
                if (spot.joint >= joints.size()) {
                    return null;
                }
                through.add(spot);
            }
            bars.add(new Bar(through, brace, alone));
        }
        byte[] said = new byte[bits.get(7)];
        for (int i = 0; i < said.length; i++) {
            said[i] = (byte) bits.get(8);
        }
        if (bits.isShort() || joints.size() > MOST_JOINTS || bars.size() > MOST_BARS) {
            return null;
        }
        // (It has to be as it'd be written: tidied up, there's nothing in it to change.)
        CageDesign out = new CageDesign(List.of(), List.of(), picks, new String(said, StandardCharsets.UTF_8)).with(joints, bars);
        return out.code.equals(code) ? out : null;
    }

    /** A code to give somebody else. */
    public String share() {
        return ShareCode.of(MARK, code.substring(LETTER.length()));
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static CageDesign shared(String text) {
        String code = ShareCode.read(MARK, text);
        return code == null ? null : of(LETTER + code);
    }

    // ---- what it comes to ----

    /** How it stands up to being hit, in the cabin it was measured for. */
    public CageTest test() {
        return CageTest.of(this, room());
    }

    @Override
    public String part() {
        return PART;
    }

    /** "Rally Cage", or what it's called. */
    @Override
    public Component displayName() {
        if (!name.isEmpty()) {
            return Component.translatable("cage.reikocars.named", name);
        }
        CagePreset preset = CagePreset.of(this);
        return preset != null ? preset.displayName() : Component.translatable("item.reikocars." + PART);
    }

    /** What its padding weighs, in kilograms, and so on for the rest that isn't tube. */
    private float extras() {
        return (get(Pick.PADS) == Pick.ALL_OVER ? 5.0F : is(Pick.PADS) ? 2.0F : 0.0F) + (is(Pick.NETS) ? 1.0F : 0.0F)
                + (get(Pick.GUSSETS) == Pick.PLATES ? 2.4F : is(Pick.GUSSETS) ? 1.6F : 0.0F) * (metal() == Metal.ALLOY ? 0.35F : 1.0F);
    }

    @Override
    public CustomPart on(CustomPart plain) {
        CageTest test = test();
        Map<String, Float> stats = new HashMap<>();
        stats.put("armor", test.armor());
        if (test.turn() > 0.0F) {
            stats.put("turn", test.turn());
        }
        if (isPainted()) {
            stats.put("paint", (float) color());
        }
        float worth = 10.0F + test.tubing * switch (metal()) {
            case STEEL -> 3.4F;
            case CHROMOLY -> 6.0F;
            case ALLOY -> 5.0F;
        } + bars.size() * 1.5F + (get(Pick.FINISH) == Pick.CHROMED ? 14.0F : isPainted() ? 2.0F : 0.0F) + (is(Pick.PADS) ? 6.0F : 0.0F) + (is(Pick.NETS) ? 4.0F : 0.0F) + (is(Pick.GUSSETS) ? 5.0F : 0.0F);
        float mass = Math.round(test.mass + extras());
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass, List.of(worth / 2.0F, worth, worth + 40.0F, worth + 130.0F), Map.copyOf(stats), is(Pick.PADS) ? cover() : null, this);
    }

    @Override
    public List<SizedIngredient> materials() {
        List<SizedIngredient> out = new ArrayList<>();
        out.add(new SizedIngredient(Ingredient.of(FrameTableBlockEntity.tube(metal())), Math.max(1, test().tubing)));
        // The feet, and any plates in the corners.
        out.add(PartDesign.some("c:ingots/iron", 1 + get(Pick.GUSSETS)));
        if (get(Pick.FINISH) == Pick.CHROMED) {
            out.add(PartDesign.some("c:gems/quartz", 2));
        } else if (isPainted()) {
            out.add(PartDesign.some("c:dyes", 1));
        }
        int thread = 0;
        if (is(Pick.PADS)) {
            for (SizedIngredient each : cover().fabric().materials()) {
                if (each.ingredient().equals(PartDesign.some("c:strings", 1).ingredient())) {
                    thread++;
                } else {
                    out.add(new SizedIngredient(each.ingredient(), Math.max(1, get(Pick.PADS) == Pick.ALL_OVER ? each.count() + 1 : each.count() - 1)));
                }
            }
        }
        thread += is(Pick.NETS) ? 3 : 0;
        if (thread > 0) {
            out.add(PartDesign.some("c:strings", thread));
        }
        return out;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof CageDesign design && code.equals(design.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return code;
    }

    /** Whether it's the same bars in the same places, whatever they're made of. */
    public boolean isBentLike(CageDesign other) {
        return joints.equals(other.joints) && bars.equals(other.bars);
    }

    int[] picks() {
        return Arrays.copyOf(picks, picks.length);
    }
}
