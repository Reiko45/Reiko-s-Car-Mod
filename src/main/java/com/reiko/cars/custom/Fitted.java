package com.reiko.cars.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

/**
 * A part on a car: how well it's made, how many of its bolts are tight, its paint (RGB, for the parts that take any), and how rusty
 * it is (see {@link Rust}).
 */
public record Fitted(CustomPart part, Grade grade, int bolts, int color, int rust) {
    /** The primer new parts come in. */
    public static final int PRIMER = 0xA7ABB0;

    private static final Codec<CustomPart> PART = Codec.STRING.comapFlatMap(id -> {
        CustomPart part = CustomParts.byId(id);
        return part == null ? DataResult.error(() -> "No custom car part called " + id) : DataResult.success(part);
    }, CustomPart::id);

    static final Codec<Fitted> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            PART.fieldOf("part").forGetter(Fitted::part),
            Grade.CODEC.optionalFieldOf("grade", Grade.STOCK).forGetter(Fitted::grade),
            Codec.INT.optionalFieldOf("bolts", 0).forGetter(Fitted::bolts),
            Codec.INT.optionalFieldOf("color", PRIMER).forGetter(Fitted::color),
            Codec.INT.optionalFieldOf("rust", Rust.CLEAN).forGetter(Fitted::rust)
    ).apply(instance, Fitted::new));

    static final StreamCodec<ByteBuf, Fitted> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT.map(index -> CustomParts.ALL.get(Mth.clamp(index, 0, CustomParts.ALL.size() - 1)), CustomPart::index), Fitted::part,
            Grade.STREAM_CODEC, Fitted::grade,
            ByteBufCodecs.VAR_INT, Fitted::bolts,
            ByteBufCodecs.INT, Fitted::color,
            ByteBufCodecs.VAR_INT, Fitted::rust,
            Fitted::new);

    public Fitted {
        bolts = Mth.clamp(bolts, 0, part.kind().bolts);
        color &= 0xFFFFFF;
        if (!part.kind().graded) {
            grade = Grade.STOCK;
        }
        // (Tires don't: what's left of them is in the car's condition.)
        rust = part.kind() == PartKind.TIRE ? Rust.CLEAN : Rust.clamp(rust);
    }

    /** A clean one. */
    public Fitted(CustomPart part, Grade grade, int bolts, int color) {
        this(part, grade, bolts, color, Rust.CLEAN);
    }

    /** The part, stock and in primer, with every bolt tight. */
    public static Fitted tight(CustomPart part) {
        return new Fitted(part, Grade.STOCK, part.kind().bolts, PRIMER);
    }

    /**
     * The light a lamp dyed {@code color} gives: the dye's color as bright and clear as it goes. Undyed, it's white, and dyed black
     * it's a blacklight.
     */
    public static int glow(int color) {
        int most = Math.max(color >> 16 & 255, Math.max(color >> 8 & 255, color & 255));
        if (color == PRIMER) {
            return 0xFFFFFF;
        } else if (most < 60) {
            return 0x6A1CFF;
        }
        float grey = 0.6F * Math.min(color >> 16 & 255, Math.min(color >> 8 & 255, color & 255));
        float scale = 255.0F / (most - grey);
        int out = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            out |= Math.round(Math.max(0.0F, (color >> shift & 255) - grey) * scale) << shift;
        }
        return out;
    }

    public boolean isTight() {
        return bolts >= part.kind().bolts;
    }

    /** How loose it is: 0 with every bolt tight, 1 with none. */
    public float looseness() {
        return part.kind().bolts == 0 ? 0.0F : 1.0F - (float) bolts / part.kind().bolts;
    }

    public Fitted withBolts(int bolts) {
        return new Fitted(part, grade, bolts, color, rust);
    }

    public Fitted withColor(int color) {
        return new Fitted(part, grade, bolts, color, rust);
    }

    public Fitted withRust(int rust) {
        return new Fitted(part, grade, bolts, color, rust);
    }

    /** Its number called {@code name}, better or worse for how well it's made and how rusty it is. */
    float good(String name) {
        return part.stat(name) * grade.quality * Rust.quality(rust);
    }

    float mass() {
        return part.mass() * grade.mass;
    }
}
