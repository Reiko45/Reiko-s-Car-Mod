package com.reiko.cars.brakes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.glass.ShareCode;
import com.reiko.cars.wheels.WheelLetters;
import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * A brake as somebody's drawn it up at a Brake Bench: the disc, the caliper that squeezes it, and the pads in that. The caliper's painted
 * like any other part, so what color it is isn't in here.
 *
 * @param size how big across the disc is, 0 to {@link #BIGGEST}
 * @param thick how thick, 0 to {@link #THICKEST}
 * @param hat the color of what's in the middle of the disc, which it's bolted on by
 * @param name what's written on the caliper, up to {@link #LONGEST_NAME} letters
 * @param letters the color of that
 */
public record BrakeDesign(Metal metal, int size, int thick, Vents vents, Face face, DyeColor hat, Caliper caliper, Pads pads, Backing backing, String name, DyeColor letters) implements PartDesign {
    /** The part that's a brake of somebody's own. */
    public static final String PART = "brake_handmade";
    /** What its {@link #code} starts with, and what one to share does. */
    public static final String LETTER = "b";
    public static final String MARK = "RKD1-";
    public static final int BIGGEST = 4;
    public static final int THICKEST = 2;
    public static final int LONGEST_NAME = 10;

    public static final BrakeDesign PLAIN = new BrakeDesign(Metal.IRON, 1, 1, Vents.STRAIGHT, Face.PLAIN, DyeColor.LIGHT_GRAY, Caliper.TWIN, Pads.STREET, Backing.NONE, "", DyeColor.WHITE);

    public static final Codec<BrakeDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        BrakeDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not a brake: " + code) : DataResult.success(design);
    }, BrakeDesign::code);

    public static final StreamCodec<ByteBuf, BrakeDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(64).map(code -> {
        BrakeDesign design = of(code);
        return design == null ? PLAIN : design;
    }, BrakeDesign::code);

    /** What the disc's made of. */
    public enum Metal {
        /** Bites best of the metals, and holds a lot of heat, but not for ever. */
        IRON(1.0F, 1.0F, 0.46F, 1.0F, 680.0F, 0x9A9DA4, 3.0F),
        /** Never quite as sharp, and there's hardly any warping it. */
        STEEL(0.96F, 1.04F, 0.48F, 0.95F, 860.0F, 0xC6CAD1, 5.0F),
        /** Gets rid of heat like nothing else. Soft, though. */
        COPPER(0.93F, 1.16F, 0.39F, 1.45F, 540.0F, 0xD98C5F, 6.0F),
        /** Weighs next to nothing, and glows long before it minds. Not much good till it's warm. */
        CARBON(1.07F, 0.42F, 0.95F, 1.2F, 1150.0F, 0x4A4C52, 26.0F);

        /** How well pads bite on it; what it weighs, against iron; the heat a kilogram holds, in kilojoules a degree; and how fast it's rid of that. */
        public final float bites;
        final float heavy;
        final float holds;
        final float sheds;
        /** How hot it can get before it warps, in degrees Celsius. */
        public final float limit;
        /** What it looks like, turned; and what there is in one is worth, in dollars. */
        public final int color;
        final float worth;

        Metal(float bites, float heavy, float holds, float sheds, float limit, int color, float worth) {
            this.bites = bites;
            this.heavy = heavy;
            this.holds = holds;
            this.sheds = sheds;
            this.limit = limit;
            this.color = color;
            this.worth = worth;
        }

        public Component displayName() {
            return word("metal", this);
        }
    }

    /** What's between the two faces of it: metal all through, or vanes that throw air out, straight ones or curved. */
    public enum Vents {
        SOLID(1.0F, 1.15F), STRAIGHT(1.35F, 1.0F), CURVED(1.6F, 1.0F);

        final float cools;
        final float heavy;

        Vents(float cools, float heavy) {
            this.cools = cools;
            this.heavy = heavy;
        }

        public Component displayName() {
            return word("vents", this);
        }
    }

    /** What's cut in the faces. */
    public enum Face {
        PLAIN(1.0F, 1.0F, 0.0F, 1.0F, 0.0F, 0.92F),
        /** Holes, for the water and the gas to get away through; it's weaker for them. */
        DRILLED(1.0F, 1.14F, 20.0F, 1.05F, 90.0F, 1.0F),
        /** Slots that keep the pads clean, and wear them. */
        SLOTTED(1.02F, 1.03F, 60.0F, 1.25F, 20.0F, 0.99F),
        BOTH(1.02F, 1.16F, 70.0F, 1.3F, 100.0F, 1.0F),
        /** An edge that goes in and out, like a petal's, with holes in it. */
        WAVE(0.98F, 1.22F, 25.0F, 1.1F, 60.0F, 1.0F);

        final float bites;
        final float cools;
        /** How many degrees later its pads fade, and how many sooner it warps. */
        final float keeps;
        final float wears;
        final float weaker;
        /** What it does soaking wet, against dry. */
        final float wet;

        Face(float bites, float cools, float keeps, float wears, float weaker, float wet) {
            this.bites = bites;
            this.cools = cools;
            this.keeps = keeps;
            this.wears = wears;
            this.weaker = weaker;
            this.wet = wet;
        }

        /** Whether there's anything to cut, once it's been turned. */
        public boolean isCut() {
            return this != PLAIN;
        }

        public Component displayName() {
            return word("face", this);
        }
    }

    /** What squeezes it: one or two pistons that pull the other pad after them, or up to four a side. */
    public enum Caliper {
        SINGLE(1, 0.84F, 3.2F, 0.0F), TWIN(2, 0.95F, 4.2F, 2.0F), FOUR(4, 1.08F, 3.9F, 5.0F), SIX(6, 1.18F, 4.8F, 9.0F), EIGHT(8, 1.27F, 5.9F, 14.0F);

        public final int pistons;
        final float force;
        final float mass;
        final float worth;

        Caliper(int pistons, float force, float mass, float worth) {
            this.pistons = pistons;
            this.force = force;
            this.mass = mass;
            this.worth = worth;
        }

        /** Whether it's bolted down, with pistons on both sides. */
        public boolean isFixed() {
            return pistons >= 4;
        }

        public Component displayName() {
            return word("caliper", this);
        }
    }

    /** What the pads are made of: how well they bite, warmed up and stone cold; from what heat to what they're at their best; and how fast they go. */
    public enum Pads {
        STREET(1.0F, 1.0F, 0.0F, 340.0F, 1.0F, 1.0F), LONG_LIFE(0.95F, 0.97F, 40.0F, 430.0F, 0.5F, 3.0F), SPORT(1.1F, 0.85F, 130.0F, 560.0F, 1.4F, 4.0F), RACE(1.22F, 0.58F, 270.0F, 780.0F, 2.2F, 9.0F);

        final float bites;
        final float cold;
        public final float from;
        public final float to;
        final float wears;
        final float worth;

        Pads(float bites, float cold, float from, float to, float wears, float worth) {
            this.bites = bites;
            this.cold = cold;
            this.from = from;
            this.to = to;
            this.wears = wears;
            this.worth = worth;
        }

        public Component displayName() {
            return word("pads", this);
        }
    }

    /** What's behind it: nothing, a plate that keeps the road off it, or a hose that brings it air from the front of the car. */
    public enum Backing {
        NONE(1.0F, 0.0F), SHIELD(0.82F, 0.9F), DUCT(1.0F, 1.1F);

        final float cools;
        final float mass;

        Backing(float cools, float mass) {
            this.cools = cools;
            this.mass = mass;
        }

        public Component displayName() {
            return word("backing", this);
        }
    }

    private static Component word(String what, Enum<?> which) {
        return Component.translatable("brakes.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT));
    }

    public BrakeDesign {
        size = Mth.clamp(size, 0, BIGGEST);
        thick = Mth.clamp(thick, 0, THICKEST);
        name = tidy(name);
    }

    /** Only letters there are shapes for, in capitals, and no more than fit. */
    public static String tidy(String name) {
        StringBuilder out = new StringBuilder();
        for (char letter : name.toUpperCase(Locale.ROOT).toCharArray()) {
            if (WheelLetters.has(letter) && out.length() < LONGEST_NAME) {
                out.append(letter);
            }
        }
        return out.toString().stripLeading();
    }

    @Override
    public String part() {
        return PART;
    }

    /** "Six-Piston Steel Brake". */
    @Override
    public Component displayName() {
        return Component.translatable("brakes.reikocars.brake", caliper.displayName(), metal.displayName());
    }

    // ---- as text ----

    @Override
    public String code() {
        int all = 0;
        int at = 0;
        int[][] fields = {{metal.ordinal(), 3}, {size, 3}, {thick, 2}, {vents.ordinal(), 2}, {face.ordinal(), 3}, {hat.getId(), 4}, {caliper.ordinal(), 3}, {pads.ordinal(), 3}, {backing.ordinal(), 2},
            {letters.getId(), 4}};
        for (int[] field : fields) {
            all |= field[0] << at;
            at += field[1];
        }
        byte[] text = name.getBytes(StandardCharsets.US_ASCII);
        byte[] out = new byte[4 + text.length];
        for (int i = 0; i < 4; i++) {
            out[i] = (byte) (all >> 8 * i);
        }
        System.arraycopy(text, 0, out, 4, text.length);
        return LETTER + Base64.getUrlEncoder().withoutPadding().encodeToString(out);
    }

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    public static BrakeDesign of(String code) {
        if (!code.startsWith(LETTER) || code.length() > 64) {
            return null;
        }
        byte[] bytes;
        try {
            bytes = Base64.getUrlDecoder().decode(code.substring(LETTER.length()));
        } catch (IllegalArgumentException e) {
            return null;
        }
        if (bytes.length < 4 || bytes.length > 4 + LONGEST_NAME) {
            return null;
        }
        int all = 0;
        for (int i = 0; i < 4; i++) {
            all |= (bytes[i] & 255) << 8 * i;
        }
        Metal metal = one(Metal.values(), all & 7);
        Vents vents = one(Vents.values(), all >> 8 & 3);
        Face face = one(Face.values(), all >> 10 & 7);
        Caliper caliper = one(Caliper.values(), all >> 17 & 7);
        Pads pads = one(Pads.values(), all >> 20 & 7);
        Backing backing = one(Backing.values(), all >> 23 & 3);
        int size = all >> 3 & 7;
        int thick = all >> 6 & 3;
        String name = new String(bytes, 4, bytes.length - 4, StandardCharsets.US_ASCII);
        if (metal == null || vents == null || face == null || caliper == null || pads == null || backing == null || size > BIGGEST || thick > THICKEST || all >>> 29 != 0 || !tidy(name).equals(name)) {
            return null;
        }
        return new BrakeDesign(metal, size, thick, vents, face, DyeColor.byId(all >> 13 & 15), caliper, pads, backing, name, DyeColor.byId(all >> 25 & 15));
    }

    @Nullable
    private static <T> T one(T[] all, int index) {
        return index < all.length ? all[index] : null;
    }

    /** A code to give somebody else. */
    public String share() {
        return ShareCode.of(MARK, code().substring(LETTER.length()));
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static BrakeDesign shared(String text) {
        String code = ShareCode.read(MARK, text);
        return code == null ? null : of(LETTER + code);
    }

    // ---- what it comes to ----

    @Override
    public List<SizedIngredient> materials() {
        List<SizedIngredient> out = new ArrayList<>();
        int much = 2 + (size + thick + 1) / 2;
        int iron = 1 + caliper.pistons / 3;
        switch (metal) {
            case IRON -> iron += much;
            case STEEL -> {
                iron += much;
                out.add(PartDesign.some("minecraft:coals", 2));
            }
            case COPPER -> out.add(PartDesign.some("c:ingots/copper", much + 1));
            case CARBON -> {
                out.add(PartDesign.some("minecraft:coals", much * 2));
                out.add(PartDesign.some("c:gems/quartz", much));
                out.add(PartDesign.some("c:rods/blaze", 1));
            }
        }
        out.addFirst(PartDesign.some("c:ingots/iron", iron));
        switch (pads) {
            case STREET -> out.add(PartDesign.some("c:leathers", 1));
            case LONG_LIFE -> out.add(PartDesign.some("c:bricks", 1));
            case SPORT -> out.add(PartDesign.some("c:nuggets/iron", 6));
            case RACE -> out.add(PartDesign.some("c:nuggets/gold", 6));
        }
        if (backing != Backing.NONE) {
            out.add(backing == Backing.DUCT ? PartDesign.some("c:slime_balls", 1) : PartDesign.some("c:nuggets/iron", 4));
        }
        return merged(out);
    }

    /** With anything that's in there twice put together. */
    private static List<SizedIngredient> merged(List<SizedIngredient> from) {
        List<SizedIngredient> out = new ArrayList<>();
        for (SizedIngredient one : from) {
            int at = -1;
            for (int i = 0; i < out.size(); i++) {
                at = out.get(i).ingredient().equals(one.ingredient()) ? i : at;
            }
            if (at < 0) {
                out.add(one);
            } else {
                out.set(at, new SizedIngredient(one.ingredient(), out.get(at).count() + one.count()));
            }
        }
        return out;
    }

    /** What the disc weighs, in kilograms. */
    public float disc() {
        return metal.heavy * (3.4F + 1.35F * size) * (0.74F + 0.27F * thick) * vents.heavy * (face == Face.WAVE ? 0.86F : face == Face.PLAIN ? 1.0F : 0.95F);
    }

    /** What it all weighs. */
    public float mass() {
        return Math.round((disc() + caliper.mass + backing.mass) * 10.0F) / 10.0F;
    }

    /** How hard it stops a car at its best, against an ordinary disc brake. Past what tires can hold, there's less and less to be had. */
    public float stops() {
        float all = caliper.force * (0.89F + 0.055F * size) * pads.bites * metal.bites * face.bites;
        return Math.round((all <= 1.2F ? all : 1.2F + (all - 1.2F) * 0.7F) * 100.0F) / 100.0F;
    }

    /** How big across the disc is, in millimeters. */
    public int across() {
        return 270 + 32 * size;
    }

    /** Whether there's room for it inside {@code rim}: the two biggest won't go in a small one. */
    public boolean fits(CustomPart rim) {
        return size < 3 || !(rim.design() instanceof com.reiko.cars.wheels.RimDesign design) || design.size() != com.reiko.cars.wheels.Size.SMALL;
    }

    /** From here on it warps, in degrees Celsius. */
    public float limit() {
        return metal.limit - face.weaker;
    }

    /** The heat it takes to make it a degree hotter, against that of an ordinary disc. */
    public float holds() {
        return disc() * metal.holds / (4.75F * 0.46F);
    }

    /** How quickly it cools, against a solid iron disc. */
    public float cools() {
        return vents.cools * face.cools * metal.sheds * backing.cools * (0.88F + 0.06F * size);
    }

    /** How fast its pads wear, against ordinary ones. */
    public float wears() {
        return pads.wears * face.wears;
    }

    /** What it does soaking wet, till it's warmed itself dry. */
    public float wet() {
        return backing == Backing.SHIELD ? Math.max(0.98F, face.wet) : face.wet;
    }

    /** Where its pads start to fade. */
    public float fadesFrom() {
        return pads.to + face.keeps;
    }

    /** How well it bites with its disc at {@code heat}, in degrees Celsius, against what it does at its best. */
    public float bite(float heat) {
        float cold = metal == Metal.CARBON ? Math.min(pads.cold, 0.72F) : pads.cold;
        float from = metal == Metal.CARBON ? Math.max(pads.from, 200.0F) : pads.from;
        if (heat < from) {
            float t = Mth.clamp((heat - 20.0F) / Math.max(1.0F, from - 20.0F), 0.0F, 1.0F);
            return Mth.lerp(t * (2.0F - t), cold, 1.0F);
        }
        float over = (heat - fadesFrom()) / 260.0F;
        return over <= 0.0F ? 1.0F : Mth.lerp(Math.min(1.0F, over) * Math.min(1.0F, over) * (3.0F - 2.0F * Math.min(1.0F, over)), 1.0F, 0.34F);
    }

    @Override
    public CustomPart on(CustomPart plain) {
        Map<String, Float> stats = new HashMap<>();
        stats.put("brake", stops());
        stats.put("paint", (float) (metal == Metal.CARBON ? 0xF0BE1E : caliper.isFixed() ? 0xCE2022 : 0x8E939B));
        stats.put("up", (float) Warp.WORST);
        float worth = 6.0F + metal.worth + caliper.worth + pads.worth + (face.isCut() ? 2.0F : 0.0F) + 1.5F * size + (vents == Vents.CURVED ? 2.0F : 0.0F);
        return new CustomPart(plain.index(), plain.id(), plain.kind(), mass(), List.of(worth / 2.0F, worth, worth + 30.0F, worth + 110.0F), Map.copyOf(stats), null, this);
    }

    // ---- one like it ----

    public BrakeDesign withMetal(Metal metal) {
        return new BrakeDesign(metal, size, thick, vents, face, hat, caliper, pads, backing, name, letters);
    }

    public BrakeDesign withSize(int size) {
        return new BrakeDesign(metal, size, thick, vents, face, hat, caliper, pads, backing, name, letters);
    }

    public BrakeDesign withThick(int thick) {
        return new BrakeDesign(metal, size, thick, vents, face, hat, caliper, pads, backing, name, letters);
    }

    public BrakeDesign withVents(Vents vents) {
        return new BrakeDesign(metal, size, thick, vents, face, hat, caliper, pads, backing, name, letters);
    }

    public BrakeDesign withFace(Face face) {
        return new BrakeDesign(metal, size, thick, vents, face, hat, caliper, pads, backing, name, letters);
    }

    public BrakeDesign withHat(DyeColor hat) {
        return new BrakeDesign(metal, size, thick, vents, face, hat, caliper, pads, backing, name, letters);
    }

    public BrakeDesign withCaliper(Caliper caliper) {
        return new BrakeDesign(metal, size, thick, vents, face, hat, caliper, pads, backing, name, letters);
    }

    public BrakeDesign withPads(Pads pads) {
        return new BrakeDesign(metal, size, thick, vents, face, hat, caliper, pads, backing, name, letters);
    }

    public BrakeDesign withBacking(Backing backing) {
        return new BrakeDesign(metal, size, thick, vents, face, hat, caliper, pads, backing, name, letters);
    }

    public BrakeDesign withName(String name) {
        return new BrakeDesign(metal, size, thick, vents, face, hat, caliper, pads, backing, name, letters);
    }

    public BrakeDesign withLetters(DyeColor letters) {
        return new BrakeDesign(metal, size, thick, vents, face, hat, caliper, pads, backing, name, letters);
    }

    /** Ones to start from. */
    public enum Preset {
        EVERYDAY(PLAIN),
        BIG_RED(new BrakeDesign(Metal.IRON, 3, 1, Vents.CURVED, Face.DRILLED, DyeColor.BLACK, Caliper.SIX, Pads.SPORT, Backing.NONE, "BIG RED", DyeColor.WHITE)),
        TRACK_DAY(new BrakeDesign(Metal.IRON, 3, 2, Vents.CURVED, Face.SLOTTED, DyeColor.RED, Caliper.SIX, Pads.RACE, Backing.DUCT, "HOT LAP", DyeColor.YELLOW)),
        CERAMICS(new BrakeDesign(Metal.CARBON, 4, 1, Vents.CURVED, Face.DRILLED, DyeColor.WHITE, Caliper.EIGHT, Pads.SPORT, Backing.DUCT, "CERAMIC", DyeColor.BLACK)),
        MOUNTAIN(new BrakeDesign(Metal.IRON, 2, 2, Vents.STRAIGHT, Face.SLOTTED, DyeColor.GRAY, Caliper.FOUR, Pads.SPORT, Backing.NONE, "", DyeColor.WHITE)),
        HOT_ROD(new BrakeDesign(Metal.COPPER, 2, 1, Vents.STRAIGHT, Face.WAVE, DyeColor.BLACK, Caliper.FOUR, Pads.STREET, Backing.NONE, "ROD", DyeColor.ORANGE)),
        MUDDY(new BrakeDesign(Metal.STEEL, 1, 2, Vents.SOLID, Face.DRILLED, DyeColor.BROWN, Caliper.TWIN, Pads.LONG_LIFE, Backing.SHIELD, "", DyeColor.WHITE)),
        LIGHTWEIGHT(new BrakeDesign(Metal.CARBON, 1, 0, Vents.STRAIGHT, Face.WAVE, DyeColor.LIGHT_BLUE, Caliper.FOUR, Pads.SPORT, Backing.NONE, "", DyeColor.WHITE));

        public final BrakeDesign design;

        Preset(BrakeDesign design) {
            this.design = design;
        }

        public Component displayName() {
            return word("preset", this);
        }
    }
}
