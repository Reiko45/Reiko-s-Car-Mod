package com.reiko.cars.glass;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import io.netty.buffer.ByteBuf;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Base64;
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
 * A pair of lights as somebody's drawn them up at a Lamp Bench: the shape of the lens, every little lamp behind it, what colors those are,
 * and how they come on. Drawn as the one on the right looks to somebody facing it: its left edge is the one nearest the middle of the car.
 * Never changed once it's made: for one that's nearly the same, change a {@link #draft}.
 */
public final class LampDesign implements PartDesign, GlassDesign {
    public static final Codec<LampDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        LampDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not a pair of lights: " + code) : DataResult.success(design);
    }, LampDesign::code);

    public static final StreamCodec<ByteBuf, LampDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(LONGEST).map(code -> {
        LampDesign design = of(code);
        return design == null ? plain(false) : design;
    }, LampDesign::code);

    /** The two parts these are designs for. */
    public static final String HEADLIGHTS = "lights_handmade";
    public static final String TAILLIGHTS = "taillights_handmade";
    /** What its {@link #code} starts with, and what one to share does. */
    public static final String LETTER = "l";
    public static final String MARK = "RKL1-";

    /** How it sits in the room there is for it: stretched to fill it, or so many times as wide as it's tall; and how many lamps there are across and down it. */
    public enum Fit {
        FITTED(0.0F, 24, 12), SQUARE(1.0F, 16, 16), WIDE(1.5F, 21, 14), DOUBLE(2.0F, 24, 12), TRIPLE(3.0F, 30, 10), STRIP(4.5F, 36, 8);

        /** How many times as wide as it's tall; 0 if that's up to the car. */
        public final float wide;
        public final int cols;
        public final int rows;

        Fit(float wide, int cols, int rows) {
            this.wide = wide;
            this.cols = cols;
            this.rows = rows;
        }

        public Component displayName() {
            return word("fit", this);
        }
    }

    /** What makes the light: how much of it there is, and how it gets going. */
    public enum Lamp {
        HALOGEN(0.85F, 2.0F), XENON(1.15F, 9.0F), LED(1.0F, 5.0F), LASER(1.5F, 28.0F);

        final float power;
        final float worth;

        Lamp(float power, float worth) {
            this.power = power;
            this.worth = worth;
        }

        public Component displayName() {
            return word("lamp", this);
        }
    }

    /** What's pressed into the glass. */
    public enum Cut {
        CLEAR, RIBBED, FLUTED, DIAMOND, PEBBLED;

        public Component displayName() {
            return word("cut", this);
        }
    }

    /** What the lamps sit in. */
    public enum Housing {
        CHROME, BLACK, WHITE, PAINTED, CARBON, COPPER;

        public Component displayName() {
            return word("housing", this);
        }
    }

    /** What's round the edge of the lens. */
    public enum Bezel {
        NONE, CHROME, BLACK, PAINTED, BRASS;

        public Component displayName() {
            return word("bezel", this);
        }
    }

    /** The show they put on coming on. */
    public enum Startup {
        INSTANT,
        /** From the middle of the car out, and the other way; from the middle of the lens; up, and down. */
        SWEEP_OUT, SWEEP_IN, FROM_MIDDLE, WIPE_UP, WIPE_DOWN,
        /** Like an eye that opens; and round like a clock's hand. */
        EYELIDS, CLOCK,
        /** A light that runs along it three times; one that goes there and back; and out dimly, then back bright. */
        CHASE, SCANNER, TWICE,
        /** Two blinks; two long breaths; here and there; and a flicker, like a tube that won't start. */
        BLINK, BREATHE, SPARKLE, FLICKER,
        /** Whatever order somebody's put them in. */
        OWN_ORDER;

        public Component displayName() {
            return word("startup", this);
        }
    }

    /** How turn signals go. */
    public enum Turn {
        BLINK, SWEEP, CHASE, PULSE;

        public Component displayName() {
            return word("turn", this);
        }
    }

    /** How brake lights come on. */
    public enum Braking {
        SOLID, FLASH, WIPE, BLOOM;

        public Component displayName() {
            return word("braking", this);
        }
    }

    private static Component word(String what, Enum<?> which) {
        return Component.translatable("lamps.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT));
    }

    /** Which lamps have a color of their own to choose. */
    public enum Lit {
        BEAM, RUNNING, SIGNAL, BRAKE, REVERSE;

        static Lit of(LampCells.Kind kind) {
            return switch (kind) {
                case BEAM -> BEAM;
                case SIGNAL -> SIGNAL;
                case BRAKE -> BRAKE;
                case REVERSE -> REVERSE;
                default -> RUNNING;
            };
        }

        public Component displayName(boolean rear) {
            return Component.translatable("lamps.reikocars.lit." + (this == RUNNING && rear ? "tail" : name().toLowerCase(Locale.ROOT)));
        }

        /** Whether lights at that end of a car have any. */
        public boolean goes(boolean rear) {
            return this == RUNNING || this == SIGNAL || rear == (this != BEAM);
        }
    }

    /** How many lenses there can be on each side; how big they come; how far over they go; and how strong the glass is colored, darkened or domed. */
    public static final int MOST = 3;
    public static final int SMALLEST = 3;
    public static final int BIGGEST = 10;
    public static final int FURTHEST = 3;
    public static final int STRONGEST = 4;
    public static final int DARKEST = 4;
    public static final int ROUNDEST = 3;
    /** How many ticks the show takes, from the slowest to the quickest. */
    private static final int[] TAKES = {60, 40, 26, 16, 9};
    public static final int QUICKEST = TAKES.length - 1;

    public final boolean rear;
    public final Outline outline;
    public final Fit fit;
    /** How many of them there are on each side. */
    public final int count;
    /** In tenths of the most there's room for. */
    public final int size;
    /** Which way it's over, if there's room: less than 0 is toward the middle of the car, and down. */
    public final int aside;
    public final int lift;
    public final LampCells cells;
    private final LampColor[] colors;
    public final Lamp lamp;
    public final LampColor tint;
    /** How much of {@link #tint} is in the glass, 0 for none; and how dark it is. */
    public final int strength;
    public final int smoke;
    public final Cut cut;
    public final int bulge;
    public final Housing housing;
    public final Bezel bezel;
    public final Startup startup;
    public final int speed;
    /** Whether they go off as they came on. */
    public final boolean goodbye;
    public final Turn turn;
    public final Braking braking;

    private final String code;
    /** How much there is of each kind of lamp, as a share of a whole board. */
    private final float[] shares = new float[LampCells.Kind.values().length];

    /** One that's still being changed. */
    public static final class Draft {
        public boolean rear;
        public Outline outline = Outline.Preset.ROUNDED.outline;
        public Fit fit = Fit.FITTED;
        public int count = 1;
        public int size = BIGGEST;
        public int aside;
        public int lift;
        @Nullable
        public LampCells cells;
        public LampColor[] colors = {LampColor.WHITE, LampColor.WHITE, LampColor.AMBER, LampColor.RED, LampColor.WHITE};
        public Lamp lamp = Lamp.HALOGEN;
        public LampColor tint = LampColor.YELLOW;
        public int strength;
        public int smoke;
        public Cut cut = Cut.CLEAR;
        public int bulge = 1;
        public Housing housing = Housing.CHROME;
        public Bezel bezel = Bezel.CHROME;
        public Startup startup = Startup.INSTANT;
        public int speed = 2;
        public boolean goodbye;
        public Turn turn = Turn.BLINK;
        public Braking braking = Braking.SOLID;

        public Draft(boolean rear) {
            this.rear = rear;
            if (rear) {
                colors[Lit.RUNNING.ordinal()] = LampColor.RED;
            }
        }

        public Draft color(Lit lit, LampColor color) {
            colors[lit.ordinal()] = color;
            return this;
        }

        public LampDesign done() {
            return new LampDesign(this);
        }
    }

    private LampDesign(Draft draft) {
        rear = draft.rear;
        outline = draft.outline;
        fit = draft.fit;
        count = Math.clamp(draft.count, 1, MOST);
        size = Math.clamp(draft.size, SMALLEST, BIGGEST);
        aside = Math.clamp(draft.aside, -FURTHEST, FURTHEST);
        lift = Math.clamp(draft.lift, -FURTHEST, FURTHEST);
        cells = draft.cells == null ? LampCells.empty(fit.cols, fit.rows) : draft.cells.resized(fit.cols, fit.rows);
        colors = draft.colors.clone();
        lamp = draft.lamp;
        tint = draft.tint;
        strength = Math.clamp(draft.strength, 0, STRONGEST);
        smoke = Math.clamp(draft.smoke, 0, DARKEST);
        cut = draft.cut;
        bulge = Math.clamp(draft.bulge, 0, ROUNDEST);
        housing = draft.housing;
        bezel = draft.bezel;
        startup = draft.startup;
        speed = Math.clamp(draft.speed, 0, QUICKEST);
        goodbye = draft.goodbye;
        turn = draft.turn;
        braking = draft.braking;
        code = LETTER + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes());
        for (LampCells.Kind kind : LampCells.Kind.values()) {
            shares[kind.ordinal()] = (float) cells.count(outline, kind) / (fit.cols * fit.rows);
        }
    }

    /** One like it, to change. */
    public Draft draft() {
        Draft draft = new Draft(rear);
        draft.outline = outline;
        draft.fit = fit;
        draft.count = count;
        draft.size = size;
        draft.aside = aside;
        draft.lift = lift;
        draft.cells = cells;
        draft.colors = colors.clone();
        draft.lamp = lamp;
        draft.tint = tint;
        draft.strength = strength;
        draft.smoke = smoke;
        draft.cut = cut;
        draft.bulge = bulge;
        draft.housing = housing;
        draft.bezel = bezel;
        draft.startup = startup;
        draft.speed = speed;
        draft.goodbye = goodbye;
        draft.turn = turn;
        draft.braking = braking;
        return draft;
    }

    /** A pair to go with these at the other end of the car: the same shape, with lamps in the same places for what's wanted there. */
    public LampDesign forOtherEnd() {
        Draft draft = draft();
        draft.rear = !rear;
        draft.cells = cells.changed(kind -> switch (kind) {
            case BEAM -> LampCells.Kind.TAIL_BRAKE;
            case BRAKE, TAIL_BRAKE -> LampCells.Kind.BEAM;
            case REVERSE -> LampCells.Kind.RUNNING;
            default -> kind;
        });
        LampColor seen = color(Lit.RUNNING);
        if (draft.rear && (seen == LampColor.WHITE || seen == LampColor.WARM || seen == LampColor.ICE)) {
            draft.color(Lit.RUNNING, LampColor.RED);
        } else if (rear && seen == LampColor.RED) {
            draft.color(Lit.RUNNING, LampColor.WHITE);
        }
        return draft.done();
    }

    // ---- as text ----

    private byte[] bytes() {
        Bits bits = new Bits().put(rear).put(fit.ordinal(), 3).put(count, 2).put(size, 4).put(aside + FURTHEST, 3).put(lift + FURTHEST, 3);
        for (LampColor color : colors) {
            bits.put(color.ordinal(), 4);
        }
        bits.put(lamp.ordinal(), 2).put(tint.ordinal(), 4).put(strength, 3).put(smoke, 3).put(cut.ordinal(), 3).put(bulge, 2).put(housing.ordinal(), 3).put(bezel.ordinal(), 3)
                .put(startup.ordinal(), 5).put(speed, 3).put(goodbye).put(turn.ordinal(), 2).put(braking.ordinal(), 2);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.writeBytes(bits.bytes());
        outline.write(out);
        out.writeBytes(ShareCode.pack(cells.bytes()));
        return out.toByteArray();
    }

    @Nullable
    private static LampDesign read(byte[] bytes) {
        Bits bits = new Bits(bytes, 0);
        Draft draft = new Draft(bits.get());
        draft.fit = bits.get(Fit.values(), 3);
        draft.count = bits.get(2);
        draft.size = bits.get(4);
        draft.aside = bits.get(3) - FURTHEST;
        draft.lift = bits.get(3) - FURTHEST;
        for (int i = 0; i < draft.colors.length; i++) {
            draft.colors[i] = bits.get(LampColor.values(), 4);
        }
        draft.lamp = bits.get(Lamp.values(), 2);
        draft.tint = bits.get(LampColor.values(), 4);
        draft.strength = bits.get(3);
        draft.smoke = bits.get(3);
        draft.cut = bits.get(Cut.values(), 3);
        draft.bulge = bits.get(2);
        draft.housing = bits.get(Housing.values(), 3);
        draft.bezel = bits.get(Bezel.values(), 3);
        draft.startup = bits.get(Startup.values(), 5);
        draft.speed = bits.get(3);
        draft.goodbye = bits.get();
        draft.turn = bits.get(Turn.values(), 2);
        draft.braking = bits.get(Braking.values(), 2);
        Outline outline = bits.isShort() ? null : Outline.read(bytes, bits.next());
        byte[] cells = outline == null ? null : ShareCode.unpack(bytes, bits.next() + outline.length(), draft.fit.cols * draft.fit.rows);
        if (cells == null) {
            return null;
        }
        draft.outline = outline;
        draft.cells = LampCells.read(draft.fit.cols, draft.fit.rows, cells);
        return draft.cells == null ? null : draft.done();
    }

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    public static LampDesign of(String code) {
        if (!code.startsWith(LETTER) || code.length() > LONGEST) {
            return null;
        }
        try {
            return read(Base64.getUrlDecoder().decode(code.substring(1)));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public String code() {
        return code;
    }

    /** A code to give somebody else. */
    @Override
    public String share() {
        return ShareCode.of(MARK, code.substring(1));
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static LampDesign shared(String text) {
        String middle = ShareCode.read(MARK, text);
        return middle == null ? null : of(LETTER + middle);
    }

    // ---- what it comes to ----

    @Override
    public String part() {
        return rear ? TAILLIGHTS : HEADLIGHTS;
    }

    @Override
    public Component displayName() {
        Outline.Preset preset = Outline.Preset.of(outline);
        return Component.translatable(rear ? "lamps.reikocars.taillights" : "lamps.reikocars.headlights", lamp.displayName(),
                preset == null ? Component.translatable("glass.reikocars.outline.own") : preset.displayName());
    }

    public LampColor color(Lit lit) {
        return colors[lit.ordinal()];
    }

    /** How much of a whole board there is of {@code kind}, 0 to 1. */
    public float share(LampCells.Kind kind) {
        return shares[kind.ordinal()];
    }

    public boolean has(Lit lit) {
        return switch (lit) {
            case BEAM -> share(LampCells.Kind.BEAM) > 0.0F;
            case RUNNING -> share(LampCells.Kind.RUNNING) + share(LampCells.Kind.SWITCHBACK) + share(LampCells.Kind.TAIL_BRAKE) > 0.0F;
            case SIGNAL -> share(LampCells.Kind.SIGNAL) + share(LampCells.Kind.SWITCHBACK) > 0.0F;
            case BRAKE -> share(LampCells.Kind.BRAKE) + share(LampCells.Kind.TAIL_BRAKE) > 0.0F;
            case REVERSE -> share(LampCells.Kind.REVERSE) > 0.0F;
        };
    }

    /** How well they light the road, 1 for what a pair off the shelf does, and 0 if there's nothing in them that would. */
    public float beam() {
        float share = share(LampCells.Kind.BEAM);
        if (rear || share <= 0.0F) {
            return 0.0F;
        }
        return Math.clamp(lamp.power * (float) Math.sqrt(Math.min(1.6F, share * size / 10.0F / 0.12F)) * (1.0F - 0.14F * smoke) * (1.0F - 0.05F * strength), 0.15F, 1.8F);
    }

    /** How many of the little lamps there are, both sides together. */
    public int lamps() {
        float all = 0.0F;
        for (LampCells.Kind kind : LampCells.Kind.values()) {
            all += kind == LampCells.Kind.NONE || kind == LampCells.Kind.REFLECTOR ? 0.0F : share(kind);
        }
        return Math.round(all * fit.cols * fit.rows) * count * 2;
    }

    @Override
    public Outline outline() {
        return outline;
    }

    @Override
    public float aspect() {
        return fit.wide == 0.0F ? (float) fit.cols / fit.rows : fit.wide;
    }

    /** Whether anybody could make them: a lens that's a shape, and something behind it. */
    @Override
    public boolean isWhole() {
        return outline.isValid() && lamps() > 0;
    }

    @Override
    public List<SizedIngredient> materials() {
        List<SizedIngredient> out = new ArrayList<>();
        int lamps = lamps();
        out.add(PartDesign.some("c:glass_blocks", 2 + bulge / 2));
        out.add(PartDesign.some("c:ingots/iron", housing == Housing.CHROME || bezel == Bezel.CHROME ? 3 : 2));
        if (housing == Housing.COPPER) {
            out.add(PartDesign.some("c:ingots/copper", 2));
        }
        switch (lamp) {
            case HALOGEN -> out.add(PartDesign.some("c:dusts/glowstone", 2));
            case XENON -> {
                out.add(PartDesign.some("c:dusts/glowstone", 3));
                out.add(PartDesign.some("c:gems/amethyst", 2));
            }
            case LED -> out.add(PartDesign.some("c:dusts/glowstone", 1 + Math.min(3, lamps / 160)));
            case LASER -> {
                out.add(PartDesign.some("c:dusts/glowstone", 4));
                out.add(PartDesign.some("c:gems/diamond", 1));
            }
        }
        out.add(PartDesign.some("c:dusts/redstone", startup == Startup.INSTANT && turn == Turn.BLINK && braking == Braking.SOLID ? 1 : 3));
        if (bezel == Bezel.BRASS) {
            out.add(PartDesign.some("c:nuggets/gold", 4));
        }
        if (strength > 0) {
            out.add(PartDesign.some("c:dyes/" + dye(tint), 1));
        }
        if (smoke > 0) {
            out.add(PartDesign.some("c:dyes/black", 1));
        }
        return out;
    }

    static String dye(LampColor color) {
        return switch (color) {
            case WARM, YELLOW -> "yellow";
            case WHITE -> "white";
            case ICE, SKY -> "light_blue";
            case AMBER, ORANGE -> "orange";
            case RED, CRIMSON -> "red";
            case PINK -> "pink";
            case MAGENTA -> "magenta";
            case PURPLE -> "purple";
            case BLUE -> "blue";
            case CYAN -> "cyan";
            case GREEN -> "green";
            case LIME -> "lime";
        };
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>(plain.stats());
        stats.put("beam_power", beam());
        float worth = lamp.worth + 3.0F + lamps() * 0.01F + (startup == Startup.INSTANT ? 0.0F : 2.0F) + (bezel == Bezel.NONE ? 0.0F : 1.0F);
        return new CustomPart(plain.index(), plain.id(), plain.kind(), 3.0F + 0.6F * count + 0.4F * bulge, List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), null, this);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof LampDesign design && code.equals(design.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    // ---- how it lights up ----

    /** How long the show they put on coming on takes, in ticks. */
    public int takes() {
        return startup == Startup.INSTANT ? 0 : startup == Startup.CHASE || startup == Startup.BREATHE || startup == Startup.SCANNER ? TAKES[speed] * 3 / 2 : TAKES[speed];
    }

    /**
     * Everything about one lamp that {@link #lit} goes by: what it's for, which side of the car it's on, and when it gets its turn in whatever the
     * lamps do one after another.
     *
     * @param lens which of the lenses on that side it's in, the one nearest the middle of the car first
     */
    public int tag(int x, int y, int lens, boolean right) {
        float u = (x + 0.5F) / fit.cols;
        float v = (y + 0.5F) / fit.rows;
        float along = (lens + u) / count; // from the middle of the car out, over all of them
        int hash = (x * 374761393 + y * 668265263 + lens * 1274126177) * 1274126177;
        float start = switch (startup) {
            case SWEEP_OUT, CHASE, SCANNER, TWICE -> along;
            case SWEEP_IN -> 1.0F - along;
            case FROM_MIDDLE -> Math.min(1.0F, (float) Math.hypot(u - 0.5F, v - 0.5F) * 1.6F);
            case WIPE_UP -> 1.0F - v;
            case WIPE_DOWN -> v;
            case EYELIDS -> Math.abs(v - 0.5F) * 2.0F;
            case CLOCK -> (float) (Math.atan2(u - 0.5F, 0.5F - v) / (2.0 * Math.PI) + 1.0) % 1.0F;
            case SPARKLE -> (hash >>> 20 & 63) / 63.0F;
            case OWN_ORDER -> cells.step(x, y) / (LampCells.STEPS - 1.0F);
            case INSTANT, BLINK, BREATHE, FLICKER -> 0.0F;
        };
        float brakes = Math.abs(along * 2.0F - 1.0F);
        return cells.kind(x, y).ordinal() | (right ? 16 : 0) | Math.round(start * 63.0F) << 5 | Math.round(along * 63.0F) << 11 | Math.round(brakes * 63.0F) << 17;
    }

    private static final LampCells.Kind[] KINDS = LampCells.Kind.values();

    public static LampCells.Kind kind(int tag) {
        return KINDS[tag & 15];
    }

    public static boolean isRight(int tag) {
        return (tag & 16) != 0;
    }

    /** How bright a lamp is, 0 to 1, going by its {@link #tag}. */
    public float lit(int tag, LampState now) {
        return switch (kind(tag)) {
            case NONE, REFLECTOR -> 0.0F;
            case BEAM -> now.flash() ? 1.0F : running(tag, now, true);
            case RUNNING -> now.flash() ? 1.0F : running(tag, now, false) * (rear ? 0.75F : 0.9F);
            case SIGNAL -> turning(tag, now);
            case SWITCHBACK -> signals(tag, now) ? turning(tag, now) : now.flash() ? 1.0F : running(tag, now, false) * 0.9F;
            case BRAKE -> braking(tag, now);
            case TAIL_BRAKE -> Math.max(now.flash() ? 1.0F : running(tag, now, false) * 0.45F, braking(tag, now));
            case REVERSE -> now.reverse() ? 1.0F : 0.0F;
        };
    }

    private static boolean signals(int tag, LampState now) {
        return (isRight(tag) ? now.right() : now.left()) >= 0.0F;
    }

    /** What color it shines, by its {@link #tag}: what comes out through the glass. */
    public int shine(int tag, LampState now) {
        LampCells.Kind kind = kind(tag);
        return through(rgb(kind, kind == LampCells.Kind.SWITCHBACK && signals(tag, now)));
    }

    private int rgb(LampCells.Kind kind, boolean signalling) {
        return kind == LampCells.Kind.REFLECTOR ? rear ? 0xD01818 : 0xE08A10 : color(signalling ? Lit.SIGNAL : kind == LampCells.Kind.TAIL_BRAKE ? Lit.BRAKE : Lit.of(kind)).rgb;
    }

    /** What color it is when it's off. */
    public int dull(int tag) {
        int rgb = rgb(kind(tag), false);
        if (kind(tag) == LampCells.Kind.REFLECTOR) {
            return through(rgb);
        }
        int out = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            out |= Math.round((rgb >> shift & 255) * 0.42F + 26.0F) << shift;
        }
        return through(out);
    }

    /** {@code rgb}, seen through the glass. */
    private int through(int rgb) {
        int out = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            float glass = 1.0F - (1.0F - (tint.rgb >> shift & 255) / 255.0F) * strength / STRONGEST;
            out |= Math.round((rgb >> shift & 255) * glass * (1.0F - 0.1F * smoke)) << shift;
        }
        return out;
    }

    /** How much there is of a lamp's light when the lights are on, or going on or off. */
    private float running(int tag, LampState now, boolean beam) {
        float phase = (tag >> 5 & 63) / 63.0F;
        float takes = takes();
        if (!now.on()) {
            if (goodbye && takes > 0.0F && startup != Startup.FLICKER && startup != Startup.BLINK) {
                return now.since() >= takes ? 0.0F : show(phase, 1.0F - now.since() / takes, now.calm());
            }
            return lamp == Lamp.HALOGEN && now.since() < 12.0F ? (float) Math.exp(-now.since() / 2.5F) - 0.008F : 0.0F;
        }
        float show = takes <= 0.0F || now.since() >= takes ? 1.0F : show(phase, now.since() / takes, now.calm());
        return show * (beam ? warm(now.since() - phase * takes, now.calm()) : lamp == Lamp.HALOGEN ? 1.0F - (float) Math.exp(-Math.max(0.0F, now.since()) / 1.8F) : 1.0F);
    }

    /** How a main lamp gets going, {@code since} ticks after it's been given its current. */
    private float warm(float since, boolean calm) {
        if (since <= 0.0F) {
            return lamp == Lamp.LED || lamp == Lamp.LASER ? 1.0F : 0.0F;
        }
        return switch (lamp) {
            case HALOGEN -> 1.0F - (float) Math.exp(-since / 2.6F);
            // It strikes, twice, and then takes its time.
            case XENON -> calm ? Math.min(1.0F, since / 40.0F) : since < 2.0F ? 1.0F : since < 3.5F ? 0.08F : since < 5.0F ? 0.95F : Math.min(1.0F, 0.35F + (since - 5.0F) / 55.0F);
            case LED, LASER -> 1.0F;
        };
    }

    /** How bright a lamp whose turn comes at {@code phase} is when the show's got as far as {@code at}; both 0 to 1. */
    private float show(float phase, float at, boolean calm) {
        if (calm && (startup == Startup.BLINK || startup == Startup.FLICKER)) {
            return smooth(at);
        }
        return switch (startup) {
            case INSTANT -> 1.0F;
            case SWEEP_OUT, SWEEP_IN, FROM_MIDDLE, WIPE_UP, WIPE_DOWN, EYELIDS, CLOCK, SPARKLE, OWN_ORDER -> edge(phase, at);
            case CHASE -> {
                if (at >= 0.75F) {
                    yield edge(phase, (at - 0.75F) * 4.0F);
                }
                yield spot(phase, at * 4.0F % 1.0F * 1.3F - 0.15F, 0.16F);
            }
            case SCANNER -> {
                float there = at * 2.5F;
                float spot = there >= 2.0F ? 0.0F : spot(phase, there < 1.0F ? there : 2.0F - there, 0.13F);
                yield Math.max(spot, smooth((at - 0.7F) / 0.3F));
            }
            case TWICE -> at < 0.5F ? 0.3F * edge(phase, at * 2.0F) : 0.3F + 0.7F * edge(1.0F - phase, at * 2.0F - 1.0F);
            case BLINK -> at < 0.18F || at > 0.36F && at < 0.54F || at > 0.72F ? 1.0F : 0.0F;
            case BREATHE -> at > 5.0F / 6.0F ? 1.0F : (float) (0.5 - 0.5 * Math.cos(at * 6.0 * Math.PI));
            case FLICKER -> {
                int beat = (int) (at * 22.0F);
                yield at > 0.92F ? 1.0F : (beat * 0x9E3779B1 >>> 28) / 15.0F < 0.25F + at * 0.75F && beat % 3 != 1 ? 0.55F + 0.45F * at : 0.04F;
            }
        };
    }

    /** One after another: lit once {@code at} is past {@code phase}, with a bit of a fade. */
    private static float edge(float phase, float at) {
        return smooth((at * 1.14F - phase) / 0.14F);
    }

    private static float spot(float phase, float at, float wide) {
        return smooth(1.0F - Math.abs(phase - at) / wide);
    }

    private static float smooth(float t) {
        t = Math.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private float turning(int tag, LampState now) {
        float at = isRight(tag) ? now.right() : now.left();
        if (at < 0.0F) {
            return 0.0F;
        }
        float along = (tag >> 11 & 63) / 63.0F;
        float lit = at / 8.0F; // (lit for the first half of 16)
        return switch (turn) {
            case BLINK -> lit < 1.0F ? 1.0F : 0.0F;
            case SWEEP -> lit < 1.0F ? edge(along, lit * 1.35F) : 0.0F;
            case CHASE -> spot(along, lit / 2.0F * 1.4F - 0.2F, 0.28F);
            case PULSE -> smooth(1.0F - Math.abs(lit - 0.75F) / 0.8F);
        };
    }

    private float braking(int tag, LampState now) {
        float at = now.brake();
        if (at < 0.0F) {
            return 0.0F;
        }
        return switch (braking) {
            case SOLID -> 1.0F;
            case FLASH -> !now.calm() && at < 12.0F && (int) (at / 2.0F) % 2 == 1 ? 0.0F : 1.0F;
            case WIPE -> edge((tag >> 17 & 63) / 63.0F, at / 5.0F);
            case BLOOM -> smooth(0.3F + at / 6.0F);
        };
    }

    /** What they are when nobody's said: round ones in front, and three colors behind. */
    public static LampDesign plain(boolean rear) {
        return (rear ? LampPreset.TRICOLOR : LampPreset.CLASSIC).design;
    }
}
