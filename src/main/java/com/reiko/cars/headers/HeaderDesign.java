package com.reiko.cars.headers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.glass.ShareCode;
import com.reiko.cars.headers.HeaderPlan.Point;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * A set of exhaust headers as somebody's drawn it up at a Header Bench: which way each pipe goes ({@link HeaderPlan}), what it's all made of, and what's over that.
 * What color it's painted isn't in here: only a coat of ceramic takes any.
 */
public record HeaderDesign(HeaderPlan plan, Metal metal, Finish finish) implements PartDesign {
    /** The part that's headers of somebody's own. */
    public static final String PART = "headers_handmade";
    /** What its {@link #code} starts with, and what one to share does. */
    public static final String LETTER = "h";
    public static final String MARK = "RKH1-";
    private static final int LONGEST = 96;
    /** Bytes before the bends. */
    private static final int HEAD = 2;

    public static final HeaderDesign PLAIN = Preset.EVERYDAY.of(HeaderLayout.I4);

    public static final Codec<HeaderDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        HeaderDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not headers: " + code) : DataResult.success(design);
    }, HeaderDesign::code);

    public static final StreamCodec<ByteBuf, HeaderDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(LONGEST).map(code -> {
        HeaderDesign design = of(code);
        return design == null ? PLAIN : design;
    }, HeaderDesign::code);

    /** What the pipes are made of. */
    public enum Metal {
        /** Cheap, heavy, and easy: it bends where it's put, and welds to anything. Rusts. */
        MILD(1.0F, 0.02F, 1.0F, 0.0F, 0.15F, 0x7E8288, 0.16F, 4.0F),
        /** Keeps its looks, goes straw and brown when it's hot, and springs back. */
        STAINLESS(1.02F, 0.045F, 0.9F, 0.06F, 0.0F, 0xC2C6CD, 0.135F, 14.0F),
        /** Half the weight, blue and purple, and springs back most of all. It's thin, and you hear that. */
        TITANIUM(0.56F, 0.085F, 0.84F, 0.18F, -0.1F, 0xB4ACA8, 0.115F, 34.0F),
        /** What jets are made of: thin, as it's so strong, and it wants the heat just so. */
        INCONEL(0.74F, 0.065F, 0.72F, 0.12F, -0.05F, 0x9A948C, 0.095F, 52.0F);

        /** What it weighs, against mild steel. */
        final float heavy;
        /** How much of a bend it takes back when it's let go. */
        public final float springs;
        /** How much of the heat gets out through it. */
        final float warm;
        /** How much harsher it sounds than mild steel, and how much deeper. */
        final float rasp;
        final float deep;
        /** What it looks like, brushed. */
        public final int color;
        /** How far off just right the heat can be when it's welded. */
        public final float easy;
        final float worth;

        Metal(float heavy, float springs, float warm, float rasp, float deep, int color, float easy, float worth) {
            this.heavy = heavy;
            this.springs = springs;
            this.warm = warm;
            this.rasp = rasp;
            this.deep = deep;
            this.color = color;
            this.easy = easy;
            this.worth = worth;
        }

        /** How slowly it heats up under a torch: there's more of some to heat. */
        float heavy() {
            return 0.75F + 0.35F * heavy;
        }

        public Component displayName() {
            return word("metal", this);
        }
    }

    /** What's over that. */
    public enum Finish {
        /** Nothing: it goes all colors from the heat. */
        BARE(1.0F, 0.0F, 0.0F),
        /** A coat baked on, in any color, that keeps the heat in. */
        CERAMIC(0.6F, 0.0F, 0.05F),
        /** Tape wound round every pipe. Keeps the most heat in, and quiets them. */
        WRAP(0.4F, -0.06F, 0.12F);

        final float warm;
        final float rasp;
        final float deep;

        Finish(float warm, float rasp, float deep) {
            this.warm = warm;
            this.rasp = rasp;
            this.deep = deep;
        }

        public Component displayName() {
            return word("finish", this);
        }
    }

    private static Component word(String what, Enum<?> which) {
        return Component.translatable("headers.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT));
    }

    @Override
    public String part() {
        return PART;
    }

    public HeaderLayout layout() {
        return plan.layout();
    }

    /** "Titanium V8 Headers". */
    @Override
    public Component displayName() {
        return Component.translatable(plan.turbo() ? "headers.reikocars.turbo_headers" : "headers.reikocars.headers", metal.displayName(), layoutName(plan.layout()));
    }

    public static Component layoutName(HeaderLayout layout) {
        return word("layout", layout);
    }

    // ---- as text ----

    @Override
    public String code() {
        int all = plan.layout().ordinal() | (plan.turbo() ? 8 : 0) | (plan.pairs() ? 16 : 0) | plan.collector() << 5 | plan.tube() << 7 | metal.ordinal() << 11 | finish.ordinal() << 13;
        byte[] out = new byte[HEAD + plan.points().size() * 3];
        out[0] = (byte) all;
        out[1] = (byte) (all >> 8);
        int at = HEAD;
        for (Point point : plan.points()) {
            out[at++] = (byte) point.x();
            out[at++] = (byte) point.y();
            out[at++] = (byte) point.z();
        }
        return LETTER + Base64.getUrlEncoder().withoutPadding().encodeToString(out);
    }

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    public static HeaderDesign of(String code) {
        if (!code.startsWith(LETTER) || code.length() > LONGEST) {
            return null;
        }
        byte[] bytes;
        try {
            bytes = Base64.getUrlDecoder().decode(code.substring(LETTER.length()));
        } catch (IllegalArgumentException e) {
            return null;
        }
        if (bytes.length < HEAD) {
            return null;
        }
        int all = bytes[0] & 255 | (bytes[1] & 255) << 8;
        HeaderLayout layout = HeaderLayout.values()[all & 7];
        int metal = all >> 11 & 3;
        int finish = all >> 13 & 3;
        int tube = all >> 7 & 15;
        int collector = all >> 5 & 3;
        boolean pairs = (all & 16) != 0;
        if (all >> 15 != 0 || finish >= Finish.values().length || tube > HeaderPlan.WIDEST || collector > HeaderPlan.LONGEST || pairs && !layout.canPair()
                || bytes.length != HEAD + layout.pipes * HeaderPlan.EACH * 3) {
            return null;
        }
        List<Point> points = new ArrayList<>();
        for (int at = HEAD; at < bytes.length; at += 3) {
            Point point = new Point(bytes[at], bytes[at + 1], bytes[at + 2]);
            if (point.x() != bytes[at] || point.y() != bytes[at + 1] || point.z() != bytes[at + 2]) {
                return null;
            }
            points.add(point);
        }
        return new HeaderDesign(new HeaderPlan(layout, (all & 8) != 0, tube, pairs, collector, points), Metal.values()[metal], Finish.values()[finish]);
    }

    /** A code to give somebody else. */
    public String share() {
        return ShareCode.of(MARK, code().substring(LETTER.length()));
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static HeaderDesign shared(String text) {
        String code = ShareCode.read(MARK, text);
        return code == null ? null : of(LETTER + code);
    }

    // ---- what it comes to ----

    private static final int KEPT = 256;
    private static final Map<HeaderPlan, HeaderRoute> ROUTES = new ConcurrentHashMap<>();

    /** Which way its pipes go on the engine it was drawn up on. */
    public HeaderRoute route() {
        return route(plan);
    }

    public static HeaderRoute route(HeaderPlan plan) {
        HeaderRoute route = ROUTES.get(plan);
        if (route == null) {
            if (ROUTES.size() > KEPT) {
                ROUTES.clear();
            }
            route = HeaderRoute.of(plan);
            ROUTES.put(plan, route);
        }
        return route;
    }

    /** Whether it can be made at all: nothing's in the way of anything. */
    public boolean isSound() {
        return route().isSound();
    }

    /** How much of its heat gets out into the engine bay, 0 to 1. */
    public float warm() {
        return metal.warm * finish.warm;
    }

    /** How much harsher than ordinary pipes it makes an exhaust sound, for what it's made of and how thin that is; and how much deeper. */
    public float rasp() {
        return metal.rasp + finish.rasp;
    }

    public float deep() {
        return metal.deep + finish.deep;
    }

    /** What it does for an engine of {@code litres} that's at its best at {@code peak} revs a minute. */
    public HeaderFlow flow(double litres, double peak) {
        HeaderRoute route = route();
        return new HeaderFlow(plan, route.length(), route.spread(), route.bend(), litres, plan.layout().pipes * plan.layout().banks, peak, plan.layout() == HeaderLayout.ROTARY, warm());
    }

    /** How evenly long the pipes are, 0 (all as they come) to 1 (every one the same). */
    public float even() {
        HeaderRoute route = route();
        return Mth.clamp(1.0F - route.spread() / Math.max(1.0F, route.length()) * 2.2F, 0.0F, 1.0F);
    }

    /** How far it is through them, in meters. */
    public float metres() {
        return (route().length() + plan.joint() * HeaderPlan.INCHES) * 0.0254F;
    }

    /** What it all weighs, both sides of it, in kilograms. */
    public float mass() {
        int banks = plan.layout().banks;
        float pipe = route().pipe() * plan.inches() * 0.0256F;
        float rest = banks * (0.35F * plan.layout().pipes + 0.4F * plan.joint());
        return Math.round((metal.heavy * (pipe + rest) + (finish == Finish.WRAP ? 0.35F * banks + pipe * 0.12F : finish == Finish.CERAMIC ? 0.1F * banks : 0.0F)) * 10.0F) / 10.0F;
    }

    @Override
    public List<SizedIngredient> materials() {
        List<SizedIngredient> out = new ArrayList<>();
        int much = Math.max(2, Math.round(route().pipe() * plan.inches() / 1.75F / 30.0F));
        int banks = plan.layout().banks;
        switch (metal) {
            case MILD -> out.add(PartDesign.some("c:ingots/iron", 2 + much));
            case STAINLESS -> {
                out.add(PartDesign.some("c:ingots/iron", 2 + much));
                out.add(PartDesign.some("c:gems/quartz", 1 + much / 3));
            }
            case TITANIUM -> {
                out.add(PartDesign.some("c:ingots/iron", 1 + much * 2 / 3));
                out.add(PartDesign.some("c:gems/amethyst", 1 + much / 2));
                out.add(PartDesign.some("c:ingots/gold", banks));
            }
            case INCONEL -> {
                out.add(PartDesign.some("c:ingots/iron", 1 + much * 2 / 3));
                out.add(PartDesign.some("c:ingots/gold", 1 + much / 4));
                out.add(PartDesign.some("c:rods/blaze", banks));
            }
        }
        out.add(PartDesign.some("c:nuggets/iron", 2 * plan.layout().pipes)); // (what it's welded with)
        switch (finish) {
            case CERAMIC -> out.add(PartDesign.some("c:bricks", 2 * banks));
            case WRAP -> out.add(PartDesign.some("c:strings", 3 * banks));
            case BARE -> {
            }
        }
        return out;
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        stats.put("paint", (float) (finish == Finish.CERAMIC ? 0xD8DADE : 0xFFFFFF));
        stats.put("cylinders", (float) plan.layout().pipes * plan.layout().banks);
        float worth = 8.0F + metal.worth + 0.05F * route().pipe() + (finish == Finish.BARE ? 0.0F : 6.0F) + (plan.pairs() ? 8.0F : 0.0F) + 14.0F * even();
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass(), List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), null, this);
    }

    // ---- one like it ----

    public HeaderDesign withPlan(HeaderPlan plan) {
        return new HeaderDesign(plan, metal, finish);
    }

    public HeaderDesign withMetal(Metal metal) {
        return new HeaderDesign(plan, metal, finish);
    }

    public HeaderDesign withFinish(Finish finish) {
        return new HeaderDesign(plan, metal, finish);
    }

    /** A few that are ready made, one for each sort of engine at least: for the creative menu. */
    public static List<HeaderDesign> samples() {
        return List.of(Preset.EVERYDAY.of(HeaderLayout.I4), Preset.TURBO.of(HeaderLayout.I4), Preset.RACE.of(HeaderLayout.I6), Preset.TURBO.of(HeaderLayout.I6), Preset.LONG_TUBE.of(HeaderLayout.V8),
                Preset.SNAKES.of(HeaderLayout.V8), Preset.TURBO.of(HeaderLayout.V8), Preset.RACE.of(HeaderLayout.V6), Preset.RUMBLER.of(HeaderLayout.FLAT4), Preset.SNAKES.of(HeaderLayout.V12),
                Preset.EVERYDAY.of(HeaderLayout.I3), Preset.LONG_TUBE.of(HeaderLayout.ROTARY));
    }

    /** Ones to start from, for each sort of engine: what bends they have is in {@link HeaderReady}. */
    public enum Preset {
        /** Short and simple; long, for pulling away; all of a length, for the top; a bundle of snakes; short ones up to a turbo; and two short and two long, to rumble. */
        EVERYDAY(Metal.MILD, Finish.BARE), LONG_TUBE(Metal.STAINLESS, Finish.BARE), RACE(Metal.TITANIUM, Finish.BARE), SNAKES(Metal.INCONEL, Finish.CERAMIC), TURBO(Metal.STAINLESS, Finish.WRAP),
        RUMBLER(Metal.MILD, Finish.WRAP);

        private final Metal metal;
        private final Finish finish;

        Preset(Metal metal, Finish finish) {
            this.metal = metal;
            this.finish = finish;
        }

        public HeaderDesign of(HeaderLayout layout) {
            return new HeaderDesign(HeaderReady.plan(this, layout), metal, finish);
        }

        public Component displayName() {
            return word("preset", this);
        }
    }
}
