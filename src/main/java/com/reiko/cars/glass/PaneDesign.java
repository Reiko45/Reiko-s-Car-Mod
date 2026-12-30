package com.reiko.cars.glass;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.PartDesign;
import io.netty.buffer.ByteBuf;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * A pane of glass somebody's drawn up: what shape it's cut to, how big it is, how it's tinted, what's etched and stained into it, and what
 * goes round it. Put against metal it makes a window there of its own shape; put against a window, that gets this glass, in the shape the window has.
 */
public final class PaneDesign implements GlassDesign {
    /** As long as a {@link #code} gets. */
    public static final int LONGEST = 3000;
    /** The designs there are about, so that the same one's only read once. */
    private static final Map<String, PaneDesign> KNOWN = new ConcurrentHashMap<>();

    public static final Codec<PaneDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        PaneDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not a pane of glass: " + code) : DataResult.success(design);
    }, PaneDesign::code);

    public static final StreamCodec<ByteBuf, PaneDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(LONGEST).map(code -> {
        PaneDesign design = of(code);
        return design == null ? plain() : design;
    }, PaneDesign::code);

    public static final String MARK = "RKG1-";

    /** What the glass itself is like. */
    public enum Finish {
        CLEAR, FROSTED, MIRROR, RAINBOW;

        public Component displayName() {
            return word("finish", this);
        }
    }

    /** What goes round it. */
    public enum Trim {
        FLUSH, RUBBER, CHROME, BODY, BRASS, RIVETS;

        public Component displayName() {
            return word("trim", this);
        }
    }

    private static Component word(String what, Enum<?> which) {
        return Component.translatable("glass.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT));
    }

    /** How wide or tall one can be, in a car's pixels: 16 to a block. */
    public static final int SMALLEST = 3;
    public static final int BIGGEST = 36;
    public static final int DARKEST = 5;
    public static final int STRONGEST = 4;
    public static final int DEEPEST = 3;
    public static final int ROUNDEST = 3;

    public final Outline outline;
    public final int wide;
    public final int tall;
    public final LampColor tint;
    /** How much of its color there is in it, and how dark it is besides. */
    public final int strength;
    public final int smoke;
    /** How far down from its top a dark strip against the sun goes. */
    public final int strip;
    public final Finish finish;
    /** How far it stands out from the metal round it: 0 is level with that. */
    public final int bulge;
    public final Trim trim;
    /** Whether it's hinged, to tip up: that's only for a roof. */
    public final boolean opens;
    public final PaneArt art;
    private final String code;

    /** One that's still being changed. */
    public static final class Draft {
        public Outline outline = Outline.Preset.ROUNDED.outline;
        public int wide = 12;
        public int tall = 8;
        public LampColor tint = LampColor.GREEN;
        public int strength;
        public int smoke = 1;
        public int strip;
        public Finish finish = Finish.CLEAR;
        public int bulge;
        public Trim trim = Trim.RUBBER;
        public boolean opens;
        @Nullable
        public PaneArt art;

        public PaneDesign done() {
            PaneDesign made = new PaneDesign(this);
            PaneDesign was = KNOWN.size() > 2000 ? null : KNOWN.putIfAbsent(made.code, made);
            return was == null ? made : was;
        }
    }

    private PaneDesign(Draft draft) {
        outline = draft.outline;
        wide = Math.clamp(draft.wide, SMALLEST, BIGGEST);
        tall = Math.clamp(draft.tall, SMALLEST, BIGGEST);
        tint = draft.tint;
        strength = Math.clamp(draft.strength, 0, STRONGEST);
        smoke = Math.clamp(draft.smoke, 0, DARKEST);
        strip = Math.clamp(draft.strip, 0, DEEPEST);
        finish = draft.finish;
        bulge = Math.clamp(draft.bulge, 0, ROUNDEST);
        trim = draft.trim;
        opens = draft.opens;
        art = draft.art == null ? PaneArt.empty(wide, tall) : draft.art.resized(wide, tall);
        code = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes());
    }

    public Draft draft() {
        Draft draft = new Draft();
        draft.outline = outline;
        draft.wide = wide;
        draft.tall = tall;
        draft.tint = tint;
        draft.strength = strength;
        draft.smoke = smoke;
        draft.strip = strip;
        draft.finish = finish;
        draft.bulge = bulge;
        draft.trim = trim;
        draft.opens = opens;
        draft.art = art;
        return draft;
    }

    /** What a pane is till somebody says otherwise. (It isn't there yet while this class is only being read.) */
    public static PaneDesign plain() {
        return PanePreset.PORTHOLE.design;
    }

    /** How many sizes smaller one can be ground down to when it's put in, a tenth at a time. */
    public static final int TRIMS = 5;
    private final PaneDesign[] trimmed = new PaneDesign[TRIMS];

    /** The same one, with {@code tenths} tenths of its size ground off all round. */
    public PaneDesign trimmed(int tenths) {
        if (tenths <= 0) {
            return this;
        }
        int i = Math.min(tenths, TRIMS) - 1;
        if (trimmed[i] == null) {
            Draft draft = draft();
            draft.wide = Math.round(wide * (0.9F - i * 0.1F));
            draft.tall = Math.round(tall * (0.9F - i * 0.1F));
            PaneDesign less = draft.done();
            trimmed[i] = less.isWhole() ? less : this;
        }
        return trimmed[i];
    }

    /** Whether {@code other} is this one, or what's left of it when some's been ground off. */
    public boolean makes(PaneDesign other) {
        for (int i = 0; i <= TRIMS; i++) {
            if (trimmed(i).equals(other)) {
                return true;
            }
        }
        return false;
    }

    // ---- as text ----

    private byte[] bytes() {
        Bits bits = new Bits().put(wide, 6).put(tall, 6).put(tint.ordinal(), 4).put(strength, 3).put(smoke, 3).put(strip, 2).put(finish.ordinal(), 3).put(bulge, 2)
                .put(trim.ordinal(), 3).put(opens);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.writeBytes(bits.bytes());
        outline.write(out);
        if (!art.isEmpty()) {
            out.writeBytes(ShareCode.pack(art.bytes()));
        }
        return out.toByteArray();
    }

    @Nullable
    private static PaneDesign read(byte[] bytes) {
        Bits bits = new Bits(bytes, 0);
        Draft draft = new Draft();
        draft.wide = Math.clamp(bits.get(6), SMALLEST, BIGGEST);
        draft.tall = Math.clamp(bits.get(6), SMALLEST, BIGGEST);
        draft.tint = bits.get(LampColor.values(), 4);
        draft.strength = bits.get(3);
        draft.smoke = bits.get(3);
        draft.strip = bits.get(2);
        draft.finish = bits.get(Finish.values(), 3);
        draft.bulge = bits.get(2);
        draft.trim = bits.get(Trim.values(), 3);
        draft.opens = bits.get();
        draft.outline = bits.isShort() ? null : Outline.read(bytes, bits.next());
        if (draft.outline == null) {
            return null;
        }
        int rest = bits.next() + draft.outline.length();
        if (rest < bytes.length) {
            PaneArt sheet = PaneArt.empty(draft.wide, draft.tall);
            byte[] cells = ShareCode.unpack(bytes, rest, sheet.cols * sheet.rows);
            draft.art = cells == null ? null : PaneArt.read(draft.wide, draft.tall, cells);
            if (draft.art == null) {
                return null;
            }
        }
        return draft.done();
    }

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    public static PaneDesign of(String code) {
        PaneDesign known = KNOWN.get(code);
        if (known != null) {
            return known;
        }
        if (code.length() > LONGEST) {
            return null;
        }
        try {
            return read(Base64.getUrlDecoder().decode(code));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** All there is to it, in letters and numbers. */
    @Override
    public String code() {
        return code;
    }

    /** A code to give somebody else. */
    @Override
    public String share() {
        return ShareCode.of(MARK, code);
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static PaneDesign shared(String text) {
        String middle = ShareCode.read(MARK, text);
        return middle == null ? null : of(middle);
    }

    // ---- what it comes to ----

    @Override
    public Outline outline() {
        return outline;
    }

    @Override
    public float aspect() {
        return (float) wide / tall;
    }

    /** How big it is, in square pixels of a car. */
    public float area() {
        return outline.area() * wide * tall;
    }

    /** Whether it can be made: it's of some shape, and what's drawn on it isn't more than can be kept. */
    @Override
    public boolean isWhole() {
        return outline.isValid() && area() >= 5.0F && code.length() <= LONGEST;
    }

    /** "Smoked Heart Window". */
    @Override
    public Component displayName() {
        Outline.Preset preset = Outline.Preset.of(outline);
        String look = finish != Finish.CLEAR ? "finish." + finish.name().toLowerCase(Locale.ROOT) : art.has(true) ? "look.stained" : art.has(false) ? "look.etched"
                : smoke >= 4 ? "look.dark" : strength > 0 ? "look.tinted" : smoke > 1 ? "look.smoked" : "look.clear";
        return Component.translatable(opens ? "glass.reikocars.pane.opens" : "glass.reikocars.pane", Component.translatable("glass.reikocars." + look),
                preset == null ? Component.translatable("glass.reikocars.outline.own") : preset.displayName());
    }

    /** What it takes to make one. */
    @Override
    public List<SizedIngredient> materials() {
        List<SizedIngredient> out = new ArrayList<>();
        out.add(PartDesign.some("c:glass_blocks", 1 + Math.min(5, Math.round(area() / 90.0F)) + (bulge > 1 ? 1 : 0)));
        if (strength > 0) {
            out.add(PartDesign.some("c:dyes/" + LampDesign.dye(tint), 1));
        }
        if (smoke > 1 || strip > 0) {
            out.add(PartDesign.some("c:dyes/black", 1));
        }
        int quartz = (finish == Finish.FROSTED ? 1 : 0) + (art.has(false) ? 1 : 0); // (what frosts it, etches it)
        if (quartz > 0) {
            out.add(PartDesign.some("c:gems/quartz", quartz));
        }
        if (finish == Finish.RAINBOW) {
            out.add(PartDesign.some("c:gems/amethyst", 2));
        }
        if (art.has(true)) {
            out.add(PartDesign.some("c:dyes", 1 + Math.round(art.share() * 3.0F)));
        }
        int iron = (finish == Finish.MIRROR ? 9 : 0) + (trim == Trim.CHROME || trim == Trim.BODY ? 6 : trim == Trim.RIVETS ? 9 : 0);
        if (iron > 0) {
            out.add(PartDesign.some("c:nuggets/iron", iron));
        }
        if (trim == Trim.RUBBER) {
            out.add(PartDesign.some("c:slime_balls", 1));
        } else if (trim == Trim.BRASS) {
            out.add(PartDesign.some("c:nuggets/gold", 4));
        }
        if (opens) {
            out.add(PartDesign.some("c:gears/iron", 1));
        }
        return out;
    }

    /** What one's worth, in dollars. */
    public float worth() {
        return 6.0F + area() * 0.06F + strength * 0.5F + smoke * 0.5F + (finish == Finish.CLEAR ? 0.0F : 5.0F) + (trim == Trim.FLUSH || trim == Trim.RUBBER ? 0.0F : 3.0F)
                + art.share() * 14.0F + (opens ? 8.0F : 0.0F) + bulge;
    }

    /** How much of the light gets through: 0 to 1. */
    public float lets() {
        float through = 0.92F * (1.0F - 0.05F * strength) * (float) Math.pow(0.68, smoke) * switch (finish) {
            case CLEAR -> 1.0F;
            case FROSTED -> 0.7F;
            case MIRROR -> 0.25F;
            case RAINBOW -> 0.8F;
        };
        return through * (1.0F - 0.5F * art.share());
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof PaneDesign design && code.equals(design.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }
}
