package com.reiko.cars.plating;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.wheels.WheelDesign;
import io.netty.buffer.ByteBuf;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.zip.CRC32;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * What a part's finished in instead of paint: buffed till it shines, dipped in a Plating Tank, picked out in another metal along its edges,
 * and engraved. Paint won't hold on any of it, so a part has one or the other: this is where its color comes from then.
 *
 * @param sheen how it takes the light
 * @param polish how well it was buffed first, 0 to 100: every scratch that was left shows through whatever's put over it
 * @param plate how well it was plated, 0 to 100
 * @param edges the metal its edges are picked out in, or null
 * @param engraving what's been cut into it, or null
 */
public record Plating(Metal metal, Sheen sheen, int polish, int plate, @Nullable Metal edges, @Nullable Engraving engraving) {
    /** What a code to share starts with. */
    private static final String MARK = "RKE1-";
    private static final int MOST_BYTES = 6 + 5 + Engraving.LONGEST + EngravingPattern.BYTES;
    /** Buffed as well as can be, and nothing more. */
    public static final Plating POLISHED = new Plating(Metal.POLISHED, Sheen.MIRROR, 100, 0, null, null);

    /** What's on the outside of it, and what goes into the tank for that. */
    public enum Metal {
        /** Its own metal, buffed. */
        POLISHED(0xD3D6DB, 2.0),
        CHROME(0xE9EDF3, 5.0, Bath.COPPER, Bath.NICKEL, Bath.CHROME),
        /** (Which is as good as black, but as bright as any other where it catches the light.) */
        BLACK_CHROME(0x5A5F69, 6.0, Bath.COPPER, Bath.NICKEL, Bath.CHROME),
        NICKEL(0xE6D9C0, 4.0, Bath.COPPER, Bath.NICKEL),
        COPPER(0xEE8A5E, 3.0, Bath.COPPER),
        BRASS(0xE6BC55, 4.0, Bath.COPPER, Bath.BRASS),
        GOLD(0xFFC53A, 14.0, Bath.COPPER, Bath.NICKEL, Bath.GOLD),
        ROSE_GOLD(0xF5A893, 10.0, Bath.COPPER, Bath.NICKEL, Bath.GOLD);

        public final int rgb;
        /** What it adds to a part's worth, in dollars, done as well as can be. */
        final double value;
        /** What it's dipped in, one after another. */
        public final List<Bath> baths;

        Metal(int rgb, double value, Bath... baths) {
            this.rgb = rgb;
            this.value = value;
            this.baths = List.of(baths);
        }

        public Component displayName() {
            return word("metal", this);
        }

        /** What it takes to do one part. */
        public List<SizedIngredient> materials() {
            return switch (this) {
                case POLISHED -> List.of();
                case CHROME -> List.of(copper(1), iron(1), com.reiko.cars.custom.PartDesign.some("c:gems/quartz", 1));
                case BLACK_CHROME -> List.of(copper(1), iron(1), com.reiko.cars.custom.PartDesign.some("minecraft:coals", 2));
                case NICKEL -> List.of(copper(1), iron(1));
                case COPPER -> List.of(copper(2));
                case BRASS -> List.of(copper(2), com.reiko.cars.custom.PartDesign.some("c:dusts/glowstone", 1));
                case GOLD -> List.of(copper(1), com.reiko.cars.custom.PartDesign.some("c:ingots/gold", 1));
                case ROSE_GOLD -> List.of(copper(2), com.reiko.cars.custom.PartDesign.some("c:nuggets/gold", 4));
            };
        }

        /** What it takes to pick out a part's edges in it. */
        public SizedIngredient trim() {
            return switch (this) {
                case GOLD, ROSE_GOLD -> com.reiko.cars.custom.PartDesign.some("c:nuggets/gold", 3);
                case COPPER, BRASS -> copper(1);
                default -> iron(1);
            };
        }

        private static SizedIngredient copper(int count) {
            return com.reiko.cars.custom.PartDesign.some("c:ingots/copper", count);
        }

        private static SizedIngredient iron(int count) {
            return com.reiko.cars.custom.PartDesign.some("c:ingots/iron", count);
        }
    }

    /** What the tank's filled with, for one coat: its color, and how long that takes, in seconds, with just the right current. */
    public enum Bath {
        COPPER(0x2F6FB8, 6.0F), NICKEL(0x2E8C57, 7.0F), CHROME(0x8A3B1E, 5.0F), BRASS(0x6E8F3C, 6.5F), GOLD(0xB08A2C, 6.0F);

        public final int rgb;
        public final float seconds;

        Bath(int rgb, float seconds) {
            this.rgb = rgb;
            this.seconds = seconds;
        }

        public Component displayName() {
            return word("bath", this);
        }
    }

    /** How it takes the light: like a mirror, softly, or with fine lines brushed along it. */
    public enum Sheen {
        MIRROR, SATIN, BRUSHED;

        public Component displayName() {
            return word("sheen", this);
        }
    }

    private static Component word(String what, Enum<?> which) {
        return Component.translatable("plating.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT));
    }

    public Plating {
        polish = Mth.clamp(polish, 0, 100);
        plate = metal == Metal.POLISHED ? 0 : Mth.clamp(plate, 0, 100);
        edges = edges == Metal.POLISHED || edges == metal ? null : edges;
        engraving = engraving == null || engraving.isEmpty() ? null : engraving;
    }

    /** How good it's come out, 0 to 100. */
    public int quality() {
        return metal == Metal.POLISHED ? polish : Math.round(plate * (0.35F + 0.65F * polish / 100.0F));
    }

    /** Its color and its shine, for whatever draws paint. */
    public int paint() {
        return Paint.metal(metal.rgb, sheen == Sheen.MIRROR ? PaintFinish.PLATED : PaintFinish.SATIN, quality() / 100.0F);
    }

    /** What it adds to a part's worth, in dollars. */
    public double value() {
        double out = metal.value * (0.25 + 0.75 * quality() / 100.0);
        out += edges == null ? 0.0 : 1.0 + 0.3 * edges.value;
        return out + (engraving == null ? 0.0 : 1.0 + 6.0 * engraving.cut() / 100.0 + (engraving.fill() == Engraving.Fill.BARE ? 0.0 : 2.0));
    }

    public Plating withMetal(Metal metal, Sheen sheen, int plate) {
        return new Plating(metal, sheen, polish, plate, edges, engraving);
    }

    public Plating withEdges(@Nullable Metal edges) {
        return new Plating(metal, sheen, polish, plate, edges, engraving);
    }

    public Plating withEngraving(@Nullable Engraving engraving) {
        return new Plating(metal, sheen, polish, plate, edges, engraving);
    }

    public Plating withPolish(int polish) {
        return new Plating(metal, sheen, polish, plate, edges, engraving);
    }

    /** How cloudy it is, by what can be seen of that: 0 not at all, 1 a bit here and there, 2 a poor job. */
    public int haze() {
        int quality = quality();
        return quality >= 78 ? 0 : quality >= 50 ? 1 : 2;
    }

    /** One that looks like it on a part's own picture, whatever its color: that goes on after. */
    public Plating look() {
        int seen = haze() == 0 ? 100 : haze() == 1 ? 60 : 30;
        return new Plating(edges == Metal.CHROME ? Metal.POLISHED : Metal.CHROME, sheen, 100, seen, edges,
                engraving == null ? null : engraving.withCut(engraving.cut() >= 75 ? 100 : engraving.cut() >= 45 ? 60 : 20));
    }

    /** What it's called: "Gold", "Satin Nickel", "Polished". */
    public Component displayName() {
        return sheen == Sheen.MIRROR ? metal.displayName() : Component.translatable("plating.reikocars.sheen_of", sheen.displayName(), metal.displayName());
    }

    /** What there is to say of it in a tooltip. */
    public void addTo(List<Component> tooltip) {
        MutableComponent first = Component.literal("\u2588\u2588 ").withColor(metal.rgb).append(displayName().copy().withStyle(ChatFormatting.WHITE));
        if (edges != null) {
            first.append(Component.translatable("plating.reikocars.with_edges", edges.displayName()).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(first.append(Component.literal("  " + quality() + "%").withStyle(quality() >= 78 ? ChatFormatting.GREEN : quality() >= 50 ? ChatFormatting.YELLOW : ChatFormatting.RED)));
        if (engraving != null) {
            Component fill = engraving.fill() == Engraving.Fill.BARE ? Component.empty() : Component.translatable("plating.reikocars.filled",
                    engraving.fill() == Engraving.Fill.ENAMEL ? Component.translatable("plating.reikocars.enamel", Component.translatable("color.minecraft." + engraving.enamel().getName())) : engraving.fill().displayName());
            tooltip.add(Component.translatable("plating.reikocars.engraved", engraving.displayName(), fill).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }

    // ---- as bytes, and as letters ----

    public byte[] bytes() {
        byte[] cut = engraving == null ? new byte[0] : engraving.bytes();
        byte[] out = new byte[5 + cut.length];
        out[0] = (byte) metal.ordinal();
        out[1] = (byte) sheen.ordinal();
        out[2] = (byte) polish;
        out[3] = (byte) plate;
        out[4] = (byte) (edges == null ? 0 : edges.ordinal() + 1);
        System.arraycopy(cut, 0, out, 5, cut.length);
        return out;
    }

    @Nullable
    public static Plating of(byte[] in) {
        if (in.length < 5 || in[0] < 0 || in[0] >= Metal.values().length || in[1] < 0 || in[1] >= Sheen.values().length || in[4] < 0 || in[4] > Metal.values().length) {
            return null;
        }
        Engraving engraving = in.length == 5 ? null : Engraving.of(in, 5);
        return in.length > 5 && engraving == null ? null
                : new Plating(Metal.values()[in[0]], Sheen.values()[in[1]], in[2], in[3], in[4] == 0 ? null : Metal.values()[in[4] - 1], engraving);
    }

    public static final Codec<Plating> CODEC = Codec.STRING.comapFlatMap(code -> {
        Plating plating = read(code);
        return plating == null ? DataResult.error(() -> "Not a plating: " + code) : DataResult.success(plating);
    }, plating -> Base64.getUrlEncoder().withoutPadding().encodeToString(plating.bytes()));

    public static final StreamCodec<ByteBuf, Plating> STREAM_CODEC = ByteBufCodecs.byteArray(MOST_BYTES).map(bytes -> {
        Plating plating = of(bytes);
        return plating == null ? POLISHED : plating;
    }, Plating::bytes);

    @Nullable
    private static Plating read(String code) {
        try {
            return code.length() > MOST_BYTES * 2 ? null : of(Base64.getUrlDecoder().decode(code));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** A code for {@code engraving}, to give somebody else: it says if a letter of it's gone missing on the way. */
    public static String share(Engraving engraving) {
        String code = Base64.getUrlEncoder().withoutPadding().encodeToString(POLISHED.withEngraving(engraving.withCut(100)).bytes());
        return MARK + code + "-" + check(code);
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    public static Engraving shared(String text) {
        String code = text.strip();
        if (!code.startsWith(MARK) || code.length() < MARK.length() + 6) {
            return null;
        }
        String middle = code.substring(MARK.length(), code.length() - 5);
        Plating plating = code.substring(code.length() - 5).equals("-" + check(middle)) ? read(middle) : null;
        return plating == null ? null : plating.engraving;
    }

    private static String check(String code) {
        CRC32 sum = new CRC32();
        sum.update(code.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return String.format(Locale.ROOT, "%04X", sum.getValue() & 0xFFFF);
    }

    /** What's in the cuts, as it looks: a metal's color, a dye's, or near enough black. */
    public static int fillColor(Engraving engraving) {
        return switch (engraving.fill()) {
            case GOLD -> Metal.GOLD.rgb;
            case SILVER -> Metal.CHROME.rgb;
            case ENAMEL -> Paint.rgb(engraving.enamel());
            default -> 0x1C1D21;
        };
    }

    /** What it takes to fill the cuts, or null for nothing. */
    @Nullable
    public static SizedIngredient fillCost(Engraving engraving) {
        return switch (engraving.fill()) {
            case BARE -> null;
            case INK -> com.reiko.cars.custom.PartDesign.some("c:dyes/black", 1);
            case GOLD -> com.reiko.cars.custom.PartDesign.some("c:nuggets/gold", 2);
            case SILVER -> com.reiko.cars.custom.PartDesign.some("c:nuggets/iron", 2);
            case ENAMEL -> SizedIngredient.of(net.minecraft.world.item.DyeItem.byColor(engraving.enamel()), 1);
        };
    }
}
