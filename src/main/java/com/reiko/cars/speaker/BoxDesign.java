package com.reiko.cars.speaker;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.dashboard.DashColor;
import com.reiko.cars.glass.Bits;
import com.reiko.cars.glass.ShareCode;
import com.reiko.cars.grips.GripDesign;
import com.reiko.cars.speaker.BoxThing.Kind;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * A box of speakers for the back of a car, as somebody's drawn it up at a Speaker Bench: what's been picked for each {@link BoxChoice}, where everything is on the front of it
 * (or null, for wherever it fits best), and what they call it. Lengths are in centimeters, unless they say otherwise.
 */
public final class BoxDesign implements PartDesign {
    public static final String PART = "sub_handmade";
    /** What its {@link #code} starts with; and what one to share starts with. */
    public static final String LETTER = "o";
    public static final String MARK = "RKO1-";
    public static final int LONGEST = 260;
    public static final int LONGEST_NAME = 24;

    /** How small it can be, and how many steps of two centimeters bigger than that; and the least there can be of it at the top. */
    public static final int LEAST_WIDE = 24;
    public static final int LEAST_TALL = 20;
    public static final int LEAST_DEEP = 16;
    public static final int WIDEST = 68;
    public static final int TALLEST = 45;
    public static final int DEEPEST = 42;
    public static final int THINNEST = 12;
    /** How many of the model's pixels there are to a centimeter. */
    public static final float PIXELS = 0.16F;
    /** How thick what it's built of is. */
    static final float[] WALLS = {1.2F, 1.8F, 2.5F, 3.8F};
    static final int SHORTEST_PORT = 4;
    /** How far from the middle and how far up something can be. */
    static final int FAR = 80;
    static final int HIGH = 127;
    /** How much room there has to be round everything, and behind a speaker's magnet. */
    private static final float APART = 0.4F;
    private static final float BREATHES = 1.0F;

    public static final Codec<BoxDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        BoxDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not a speaker box: " + code) : DataResult.success(design);
    }, BoxDesign::code);

    public static final StreamCodec<ByteBuf, BoxDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(LONGEST).map(code -> {
        BoxDesign design = of(code);
        return design == null ? plain() : design;
    }, BoxDesign::code);

    private final byte[] picks;
    @Nullable
    private final List<BoxThing> put;
    public final String name;
    private final String code;
    // Worked out once somebody asks.
    @Nullable
    private volatile List<BoxThing> things;
    @Nullable
    private volatile BoxTuning tuning;

    private BoxDesign(byte[] picks, @Nullable List<BoxThing> put, String name) {
        this.picks = picks;
        this.put = put == null ? null : List.copyOf(put);
        this.name = GripDesign.tidy(name);
        this.code = write();
    }

    /** One twelve in a plain box, shut up tight. */
    public static BoxDesign plain() {
        byte[] picks = new byte[BoxChoice.ALL.size()];
        for (BoxChoice choice : BoxChoice.ALL) {
            picks[choice.ordinal()] = (byte) choice.usual;
        }
        return new BoxDesign(picks, null, "");
    }

    /** The one that's in {@code build}'s trunk; or null if there's none, or it's not one of somebody's own. */
    @Nullable
    public static BoxDesign on(Build build) {
        CustomPart part = build.part(PartSlot.SUBWOOFER);
        return part != null && part.design() instanceof BoxDesign design ? design : null;
    }

    // ---- what's been picked ----

    public int get(BoxChoice choice) {
        return picks[choice.ordinal()];
    }

    public boolean is(BoxChoice choice) {
        return get(choice) != 0;
    }

    public DashColor color(BoxChoice choice) {
        return DashColor.values()[get(choice)];
    }

    public BoxWood wood() {
        return BoxWood.values()[get(BoxChoice.WOOD)];
    }

    public Woofer model() {
        return Woofer.values()[get(BoxChoice.MODEL)];
    }

    public int kind() {
        return get(BoxChoice.KIND);
    }

    public int cones() {
        return get(BoxChoice.CONES) + 1;
    }

    public int ports() {
        return kind() == BoxTuning.SEALED ? 0 : get(BoxChoice.PORTS) + 1;
    }

    public int tweeters() {
        return get(BoxChoice.TWEETERS) * 2;
    }

    public String letters() {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < BoxChoice.LETTERS; i++) {
            out.append(BoxChoice.character(get(BoxChoice.letter(i))));
        }
        return out.toString().strip();
    }

    /** Where it's lit: if that's inside, and there's nowhere to see that from, it's round the speakers instead. */
    public int light() {
        int light = get(BoxChoice.LIGHT);
        return light == BoxChoice.INSIDE && !wood().isClear() && kind() == BoxTuning.SEALED ? BoxChoice.RINGS : light;
    }

    /** Whether the speakers look up. */
    public boolean isUp() {
        return is(BoxChoice.UP);
    }

    // ---- how big it is ----

    public int across() {
        return LEAST_WIDE + get(BoxChoice.WIDE) * 2;
    }

    public int high() {
        return LEAST_TALL + get(BoxChoice.TALL) * 2;
    }

    public int back() {
        return LEAST_DEEP + get(BoxChoice.DEEP) * 2;
    }

    /** How much less deep it is at the top. */
    public int leans() {
        return Math.min(get(BoxChoice.SLANT) * 2, back() - THINNEST);
    }

    /** Its size, as steps of each: across, up and back. */
    public int[] size() {
        return new int[] {get(BoxChoice.WIDE), get(BoxChoice.TALL), get(BoxChoice.DEEP)};
    }

    /** The same, in the model's pixels. */
    public float wide() {
        return across() * PIXELS;
    }

    public float tall() {
        return high() * PIXELS;
    }

    public float deep() {
        return back() * PIXELS;
    }

    public float slant() {
        return leans() * PIXELS;
    }

    public float wall() {
        return WALLS[get(BoxChoice.WALL)];
    }

    /** How high the board that everything's on is: leaning, it's a bit higher than the box is. */
    public float faceHigh() {
        return isUp() ? back() - leans() : (float) Math.hypot(high(), leans());
    }

    /** How big a port is, across and up. */
    public float portWide() {
        int size = get(BoxChoice.PORT_WIDE);
        return is(BoxChoice.SLOT) ? 12.0F + 2.4F * size : 5.0F + size;
    }

    public float portTall() {
        int size = get(BoxChoice.PORT_WIDE);
        return is(BoxChoice.SLOT) ? 2.0F + 0.4F * size : 5.0F + size;
    }

    public int portLong() {
        return SHORTEST_PORT + get(BoxChoice.PORT_LONG);
    }

    /** How big all the holes there are are together, in square centimeters. */
    public float mouth() {
        return Math.max(1, ports()) * (is(BoxChoice.SLOT) ? portWide() * portTall() : Mth.PI * portWide() * portWide() / 4.0F);
    }

    /** What it holds inside, before anything's in it, in liters. */
    private float hollow() {
        float t = wall() * 2.0F;
        return Math.max(0.0F, across() - t) * Math.max(0.0F, high() - t) * Math.max(0.0F, back() - leans() / 2.0F - t) / 1000.0F;
    }

    /** What it takes up, in liters. */
    public float bulk() {
        return across() * high() * (back() - leans() / 2.0F) / 1000.0F;
    }

    /** How much of a {@link BoxTuning#BANDPASS} is behind the speakers, for {@code split}. */
    static float behind(int split) {
        return 0.32F + 0.06F * split;
    }

    /** How much air there is behind the speakers, once everything's in there, in liters; and in front of them, if they're inside. */
    public float air() {
        float braces = hollow() * 0.025F * get(BoxChoice.BRACES);
        float magnets = cones() * model().fills(get(BoxChoice.SIZE));
        return Math.max(0.5F, kind() == BoxTuning.BANDPASS ? hollow() * behind(get(BoxChoice.SPLIT)) - braces - magnets : hollow() - braces - magnets - pipes());
    }

    public float front() {
        return kind() == BoxTuning.BANDPASS ? Math.max(0.5F, hollow() * (1.0F - behind(get(BoxChoice.SPLIT))) - pipes()) : 0.0F;
    }

    /** What its ports take up. */
    private float pipes() {
        float t = is(BoxChoice.SLOT) ? 1.2F : 0.4F;
        float each = is(BoxChoice.SLOT) ? (portWide() + t * 2.0F) * (portTall() + t) : Mth.PI * (portWide() + t * 2.0F) * (portWide() + t * 2.0F) / 4.0F;
        return ports() * each * portLong() / 1000.0F;
    }

    // ---- what it does ----

    public BoxTuning tuning() {
        BoxTuning out = tuning;
        if (out == null) {
            out = new BoxTuning(kind(), model(), get(BoxChoice.SIZE), cones(), air(), front(), ports(), mouth(), portLong(), get(BoxChoice.STUFFING) * 0.06, gives());
            tuning = out;
        }
        return out;
    }

    /** How many decibels go into shaking the box instead of the car: big thin sides give the most, and braces hold them. */
    public float gives() {
        float biggest = across() * Math.max(high(), back()) / (1.0F + get(BoxChoice.BRACES));
        float thin = 1.8F / wall();
        float hard = Mth.sqrt(cones() * model().watts(get(BoxChoice.SIZE)) / 1000.0F);
        return Mth.clamp(0.75F * biggest / 1500.0F * thin * thin / wood().stiff * hard, 0.0F, 5.0F);
    }

    /** How much of it can be heard rattling: 0 to 1. */
    public float buzzes() {
        return Mth.clamp((gives() - 1.2F) / 3.5F, 0.0F, 1.0F);
    }

    /** What's to play music through, for it to sound like this does. {@code rough}'s how badly it was put together, 0 to 1. */
    public BoxTone tone(float rough) {
        return new BoxTone(tuning(), (float) tuning().chuffs(), Math.min(1.0F, buzzes() + 0.5F * rough));
    }

    /** One that's the same but for its port, which is as long as it has to be to sing at {@code hertz}: or as near to that as they come. */
    public BoxDesign tuned(float hertz) {
        BoxDesign out = this;
        for (int i = 0; i < 6 && kind() != BoxTuning.SEALED; i++) { // (a longer one takes up more room, and so wants to be a bit longer yet)
            double air = kind() == BoxTuning.BANDPASS ? out.front() : out.air() * (1.0 + get(BoxChoice.STUFFING) * 0.06);
            out = out.with(BoxChoice.PORT_LONG, (int) Math.round(BoxTuning.length(air, ports(), mouth(), hertz)) - SHORTEST_PORT);
        }
        return out;
    }

    // ---- what's on it ----

    /** Everything on the front of it. */
    public List<BoxThing> things() {
        List<BoxThing> out = things;
        if (out == null) {
            out = put != null ? put : Arranger.of(this);
            things = out;
        }
        return out;
    }

    /** Whether somebody's put it all where it is themselves. */
    public boolean isArranged() {
        return put != null;
    }

    /** How far there is to go into it behind the front, {@code y} up that, in centimeters: as far as a speaker can go, or a port. */
    private float room(float y) {
        float deep = isUp() ? high() : back() - leans() * Mth.clamp(y / Math.max(1.0F, faceHigh()), 0.0F, 1.0F);
        return deep - wall() * 2.0F;
    }

    /** Where the board the speakers are on is, as a share of the way in from the front: 0, unless it's a {@link BoxTuning#BANDPASS}. */
    public float inset() {
        return kind() == BoxTuning.BANDPASS ? 1.0F - behind(get(BoxChoice.SPLIT)) : 0.0F;
    }

    /** Why it can't be made like that, as the end of a language key; or null if it can. {@link #culprit} is which of what's on it that's about. */
    @Nullable
    public String wrong() {
        return check()[0] instanceof String wrong ? wrong : null;
    }

    /** Which of {@link #things} what's {@link #wrong}'s about, or -1. */
    public int culprit() {
        return (int) check()[1];
    }

    private Object[] check() {
        List<BoxThing> all = things();
        float half = across() / 2.0F;
        for (int i = 0; i < all.size(); i++) {
            BoxThing one = all.get(i);
            float edge = one.kind() == Kind.LETTERS ? 0.0F : wall();
            if (BoxThing.inside(one.half(this), one.x(), one.y(), half, faceHigh()) < edge - 0.3F) {
                return new Object[] {one.kind() == Kind.CONE ? "cone_edge" : "edge", i};
            }
            for (int k = 0; k < i; k++) {
                if (one.apart(this, all.get(k)) < APART) {
                    return new Object[] {one.kind() == Kind.CONE || all.get(k).kind() == Kind.CONE ? "cone_close" : "close", i};
                }
            }
            if (one.kind() == Kind.CONE) {
                float into = room(one.y() - one.half(this)[1] * 0.5F) * (1.0F - inset());
                float deep = model().deep(get(BoxChoice.SIZE));
                if (deep + BREATHES > into || kind() == BoxTuning.BANDPASS && room(one.y()) * inset() < 5.0F) {
                    return new Object[] {"shallow", i};
                }
            }
        }
        if (kind() != BoxTuning.SEALED && portLong() > mostPort()) {
            return new Object[] {"port_long", first(Kind.PORT)};
        }
        if (air() < cones() * model().springs(get(BoxChoice.SIZE)) * 0.12F || kind() == BoxTuning.BANDPASS && front() < cones() * model().springs(get(BoxChoice.SIZE)) * 0.08F) {
            return new Object[] {"cramped", -1};
        }
        return new Object[] {null, -1};
    }

    private int first(Kind kind) {
        List<BoxThing> all = things();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).kind() == kind) {
                return i;
            }
        }
        return -1;
    }

    /** How long a port there's room for: straight in, and then round a corner and along the back. */
    public float mostPort() {
        float straight = straight();
        float along = Math.max(across(), isUp() ? back() : high()) - wall() * 2.0F - (is(BoxChoice.SLOT) ? portTall() : portWide()) * 2.0F;
        return straight + Math.max(0.0F, along);
    }

    private float straight() {
        int port = first(Kind.PORT);
        float in = room(port < 0 ? 0.0F : things().get(port).y());
        return Math.max(2.0F, (kind() == BoxTuning.BANDPASS ? in * inset() : in) - 0.6F * Math.min(portWide(), portTall()));
    }

    /** Whether its port has to go round a corner to fit. */
    public boolean isBent() {
        return kind() != BoxTuning.SEALED && portLong() > straight();
    }

    public boolean isSound() {
        return wrong() == null;
    }

    // ---- one like it ----

    /** The same with something else picked. What's on the front goes wherever there's room for it again if there's more or less of it, or of the front. */
    public BoxDesign with(BoxChoice choice, int value) {
        value = Mth.clamp(value, 0, choice.most);
        if (get(choice) == value) {
            return this;
        }
        byte[] out = picks.clone();
        out[choice.ordinal()] = (byte) value;
        boolean same = put == null || !choice.isSize();
        BoxDesign now = new BoxDesign(out, same ? put : null, name);
        if (!same && now.things().size() == put.size() && java.util.stream.IntStream.range(0, put.size()).allMatch(i -> now.things().get(i).kind() == put.get(i).kind())) {
            BoxDesign kept = new BoxDesign(out, put, name); // (where they'd put it themselves, if that still works)
            return kept.isSound() ? kept : now;
        }
        return now;
    }

    public BoxDesign with(BoxChoice choice, Enum<?> value) {
        return with(choice, value.ordinal());
    }

    public BoxDesign sized(int wide, int tall, int deep) {
        return with(BoxChoice.WIDE, wide).with(BoxChoice.TALL, tall).with(BoxChoice.DEEP, deep);
    }

    public BoxDesign lettered(String text) {
        BoxDesign out = this;
        for (int i = 0; i < BoxChoice.LETTERS; i++) {
            char c = i < text.length() ? Character.toUpperCase(text.charAt(i)) : ' ';
            out = out.with(BoxChoice.letter(i), c >= 'A' && c <= 'Z' ? c - 'A' + 1 : c >= '0' && c <= '9' ? c - '0' + 27 : 0);
        }
        return out;
    }

    /** The same with thing {@code which} moved, and everything else left where it is. */
    public BoxDesign moved(int which, float x, float y) {
        List<BoxThing> out = new ArrayList<>(things());
        out.set(which, out.get(which).at(Mth.clamp(Math.round(x), -FAR, FAR), Mth.clamp(Math.round(y), 0, HIGH)));
        return new BoxDesign(picks, out, name);
    }

    /** The same with everything put wherever it fits best. */
    public BoxDesign arranged() {
        return put == null ? this : new BoxDesign(picks, null, name);
    }

    public BoxDesign named(String name) {
        return new BoxDesign(picks, put, name);
    }

    // ---- as text ----

    private String write() {
        Bits bits = new Bits();
        for (BoxChoice choice : BoxChoice.ALL) {
            bits.put(get(choice), choice.bits());
        }
        bits.put(put != null);
        if (put != null) {
            bits.put(put.size(), 5);
            for (BoxThing thing : put) {
                bits.put(thing.kind().ordinal(), 2).put(thing.x() + FAR, 8).put(thing.y(), 7);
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
    public static BoxDesign of(String code) {
        if (!code.startsWith(LETTER) || code.length() < 3 || code.length() > LONGEST) {
            return null;
        }
        byte[] bytes;
        try {
            bytes = Base64.getUrlDecoder().decode(code.substring(LETTER.length()));
        } catch (IllegalArgumentException e) {
            return null;
        }
        byte[] picks = new byte[BoxChoice.ALL.size()];
        Bits bits = new Bits(bytes, 0);
        for (BoxChoice choice : BoxChoice.ALL) {
            int value = bits.get(choice.bits());
            if (value > choice.most) {
                return null;
            }
            picks[choice.ordinal()] = (byte) value;
        }
        List<BoxThing> put = null;
        if (bits.get()) {
            put = new ArrayList<>();
            int count = bits.get(5);
            for (int i = 0; i < count; i++) {
                Kind kind = Kind.values()[bits.get(2)];
                int x = bits.get(8) - FAR;
                if (x > FAR) {
                    return null;
                }
                put.add(new BoxThing(kind, x, bits.get(7)));
            }
        }
        byte[] said = new byte[bits.get(7)];
        for (int i = 0; i < said.length; i++) {
            said[i] = (byte) bits.get(8);
        }
        BoxDesign out = bits.isShort() ? null : new BoxDesign(picks, put, new String(said, StandardCharsets.UTF_8));
        return out != null && out.code.equals(code) && (put == null || out.isAll(put)) ? out : null;
    }

    /** Whether {@code put} has just as many of everything as there should be. */
    private boolean isAll(List<BoxThing> put) {
        int[] counts = new int[Kind.values().length];
        put.forEach(thing -> counts[thing.kind().ordinal()]++);
        return counts[Kind.CONE.ordinal()] == cones() && counts[Kind.PORT.ordinal()] == ports() && counts[Kind.TWEETER.ordinal()] == tweeters() && counts[Kind.LETTERS.ordinal()] == (letters().isEmpty() ? 0 : 1);
    }

    /** A code to give somebody else. */
    public String share() {
        return ShareCode.of(MARK, code.substring(LETTER.length()));
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static BoxDesign shared(String text) {
        String code = ShareCode.read(MARK, text);
        return code == null ? null : of(LETTER + code);
    }

    // ---- what it comes to ----

    @Override
    public String part() {
        return PART;
    }

    /** "Walnut Speaker Box", or what it's called. */
    @Override
    public Component displayName() {
        if (!name.isEmpty()) {
            return Component.translatable("speaker.reikocars.named", name);
        }
        BoxPreset preset = BoxPreset.of(this);
        return Component.translatable(preset != null ? "speaker.reikocars.named" : "speaker.reikocars.own", preset != null ? preset.displayName() : wood().displayName());
    }

    /** How many rows of the trunk it leaves nothing of. */
    public int rows() {
        return Mth.clamp(Mth.ceil((bulk() - 90.0F) / 110.0F), 0, 6);
    }

    /** What it all weighs, in kilograms. */
    public float mass() {
        float t = wall();
        float boards = (bulk() - hollow()) * wood().dense;
        float inside = across() * high() * t / 1000.0F * wood().dense * 0.5F * (get(BoxChoice.BRACES) + (kind() == BoxTuning.BANDPASS ? 2 : 0));
        float out = boards + inside + cones() * model().mass(get(BoxChoice.SIZE)) + tweeters() * 0.4F + 0.8F;
        return Math.round(out * 10.0F) / 10.0F;
    }

    /** How many sheets it takes to build. */
    private int sheets() {
        float side = 2.0F * (across() * high() + across() * back() + high() * back()) / 10_000.0F;
        return Mth.clamp(Mth.ceil(side * wall() / 1.8F * 1.6F), 1, 24);
    }

    private float worth() {
        return 6.0F + sheets() * (2.0F + wood().worth) + cones() * model().worth(get(BoxChoice.SIZE)) + tweeters() * 5.0F + (get(BoxChoice.LIGHT) == BoxChoice.NO_LIGHT ? 0.0F : 8.0F)
                + new float[] {0.0F, 2.0F, 5.0F, 9.0F, 8.0F, 6.0F}[get(BoxChoice.COVER)] + (is(BoxChoice.CORNERS) ? 4.0F : 0.0F);
    }

    /** How loud it is for what goes into it, as every subwoofer says it. */
    public float louder() {
        return Mth.clamp(Math.round(tuning().louder * 10.0F) / 10.0F, -6.0F, 10.0F);
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        stats.put("watts", (float) tuning().watts);
        stats.put("eff", louder());
        if (rows() > 0) {
            stats.put("rows", (float) -rows());
        }
        if (tweeters() > 0) {
            stats.put("main", 1.0F);
        }
        if (is(BoxChoice.LIGHT)) {
            stats.put("lit", 2.0F); // (in a color of its own)
        }
        float worth = worth();
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass(), List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), null, this);
    }

    @Override
    public List<SizedIngredient> materials() {
        Map<String, Integer> all = new LinkedHashMap<>();
        int inches = Woofer.INCHES[get(BoxChoice.SIZE)];
        all.merge(wood().tag, wood() == BoxWood.PRESSED ? sheets() : Mth.ceil(sheets() / 2.0F), Integer::sum);
        all.merge("c:ingots/iron", Math.max(1, Math.round(cones() * inches * inches / 144.0F * (1 + get(BoxChoice.MODEL)))), Integer::sum);
        all.merge("c:ingots/copper", Math.max(1, Math.round(cones() * inches / 12.0F * (1 + get(BoxChoice.MODEL) / 2.0F))) + tweeters() / 2, Integer::sum);
        all.merge("c:dusts/redstone", 1 + cones() / 2, Integer::sum);
        String cover = switch (get(BoxChoice.COVER)) {
            case BoxChoice.CARPET -> "minecraft:wool";
            case BoxChoice.VINYL, BoxChoice.QUILTED -> "c:leathers";
            case BoxChoice.GLOSS -> "c:dyes";
            case BoxChoice.TREAD -> "c:ingots/iron";
            default -> null;
        };
        if (cover != null) {
            all.merge(cover, get(BoxChoice.COVER) == BoxChoice.GLOSS ? 2 : 1 + sheets() / 4, Integer::sum);
        }
        if (is(BoxChoice.LIGHT)) {
            all.merge("c:dusts/glowstone", 2, Integer::sum);
        }
        if (is(BoxChoice.STUFFING)) {
            all.merge("minecraft:wool", get(BoxChoice.STUFFING), Integer::sum);
        }
        List<SizedIngredient> out = new ArrayList<>();
        all.forEach((tag, count) -> out.add(PartDesign.some(tag, count)));
        return out;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof BoxDesign design && code.equals(design.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return code;
    }
}
