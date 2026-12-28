package com.reiko.cars.custom;

import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.paint.Paint;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.VarInt;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

/**
 * A part on a car: how well it's made, how many of its bolts are tight, its paint (a {@link Paint}, for the parts that take any), and how rusty
 * it is (see {@link Rust}). An engine built by hand has parts of its own {@code inside} its block; and what can be adjusted on a
 * dyno has a {@code setting}, in steps up or down from how it came (see {@link Dial}).
 */
public record Fitted(CustomPart part, Grade grade, int bolts, int color, int rust, Build inside, int setting) {
    /** The primer new parts come in. */
    public static final int PRIMER = 0xA7ABB0;

    private static final Codec<CustomPart> PART = Codec.STRING.comapFlatMap(id -> {
        CustomPart part = CustomParts.byId(id);
        return part == null ? DataResult.error(() -> "No custom car part called " + id) : DataResult.success(part);
    }, CustomPart::id);

    /** One with nothing inside it: what goes in an engine has no parts of its own. */
    static final Codec<Fitted> INNER_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            PART.fieldOf("part").forGetter(Fitted::part),
            Grade.CODEC.optionalFieldOf("grade", Grade.STOCK).forGetter(Fitted::grade),
            Codec.INT.optionalFieldOf("bolts", 0).forGetter(Fitted::bolts),
            Codec.INT.optionalFieldOf("color", PRIMER).forGetter(Fitted::color),
            Codec.INT.optionalFieldOf("rust", Rust.CLEAN).forGetter(Fitted::rust)
    ).apply(instance, (Function5<CustomPart, Grade, Integer, Integer, Integer, Fitted>) Fitted::new));

    // (A build is made of these, so its own codec isn't there yet when this one's made.)
    static final Codec<Fitted> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            PART.fieldOf("part").forGetter(Fitted::part),
            Grade.CODEC.optionalFieldOf("grade", Grade.STOCK).forGetter(Fitted::grade),
            Codec.INT.optionalFieldOf("bolts", 0).forGetter(Fitted::bolts),
            Codec.INT.optionalFieldOf("color", PRIMER).forGetter(Fitted::color),
            Codec.INT.optionalFieldOf("rust", Rust.CLEAN).forGetter(Fitted::rust),
            Codec.lazyInitialized(() -> Build.INNER_CODEC).optionalFieldOf("inside").forGetter(fitted -> fitted.inside.isEmpty() ? java.util.Optional.empty()
                    : java.util.Optional.of(fitted.inside)),
            Codec.INT.optionalFieldOf("setting", 0).forGetter(Fitted::setting)
    ).apply(instance, (part, grade, bolts, color, rust, inside, setting) -> new Fitted(part, grade, bolts, color, rust, inside.orElse(Build.EMPTY), setting)));

    static final StreamCodec<ByteBuf, Fitted> INNER_STREAM_CODEC = StreamCodec.of(Fitted::write, buffer -> read(buffer, Build.EMPTY, 0));

    static final StreamCodec<ByteBuf, Fitted> STREAM_CODEC = StreamCodec.of((buffer, fitted) -> {
        buffer.writeByte(fitted.setting);
        Build.INNER_STREAM_CODEC.encode(buffer, fitted.inside);
        write(buffer, fitted);
    }, buffer -> {
        int setting = buffer.readByte();
        return read(buffer, Build.INNER_STREAM_CODEC.decode(buffer), setting);
    });

    private static void write(ByteBuf buffer, Fitted fitted) {
        VarInt.write(buffer, fitted.part.index());
        Grade.STREAM_CODEC.encode(buffer, fitted.grade);
        VarInt.write(buffer, fitted.bolts);
        ByteBufCodecs.INT.encode(buffer, fitted.color);
        buffer.writeByte(fitted.rust);
    }

    private static Fitted read(ByteBuf buffer, Build inside, int setting) {
        return new Fitted(CustomParts.ALL.get(Mth.clamp(VarInt.read(buffer), 0, CustomParts.ALL.size() - 1)), Grade.STREAM_CODEC.decode(buffer),
                VarInt.read(buffer), ByteBufCodecs.INT.decode(buffer), buffer.readByte(), inside, setting);
    }

    public Fitted {
        bolts = Mth.clamp(bolts, 0, part.kind().bolts);
        color = part.kind() == PartKind.UNDERGLOW ? Paint.rgb(color) : Paint.tidy(color); // (a light has no finish)
        if (!part.kind().graded) {
            grade = Grade.STOCK;
        }
        // (Tires don't: what's left of them is in the car's condition.)
        rust = part.kind() == PartKind.TIRE ? Rust.CLEAN : Rust.clamp(rust);
        if (!part.isBlock()) {
            inside = Build.EMPTY;
        }
        setting = Mth.clamp(setting, -(int) part.stat("down"), (int) part.stat("up"));
    }

    /** A clean one, with nothing in it. */
    public Fitted(CustomPart part, Grade grade, int bolts, int color) {
        this(part, grade, bolts, color, Rust.CLEAN);
    }

    public Fitted(CustomPart part, Grade grade, int bolts, int color, int rust) {
        this(part, grade, bolts, color, rust, Build.EMPTY, 0);
    }

    /** The part, stock and as it comes from the factory, with every bolt tight. */
    public static Fitted tight(CustomPart part) {
        return new Fitted(part, Grade.STOCK, part.kind().bolts, part.factoryColor());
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
        return new Fitted(part, grade, bolts, color, rust, inside, setting);
    }

    public Fitted withColor(int color) {
        return new Fitted(part, grade, bolts, color, rust, inside, setting);
    }

    public Fitted withRust(int rust) {
        return new Fitted(part, grade, bolts, color, rust, inside, setting);
    }

    /** With no more rust than {@code most} on it, or on anything in it. */
    public Fitted scrubbed(int most) {
        return withInside(inside.scrubbed(most)).withRust(Math.min(rust, most));
    }

    /** How rusty the rustiest of it is: it, or what's in it. */
    public int worstRust() {
        return Math.max(rust, inside.worstRust());
    }

    public Fitted withInside(Build inside) {
        return new Fitted(part, grade, bolts, color, rust, inside, setting);
    }

    public Fitted withSetting(int setting) {
        return new Fitted(part, grade, bolts, color, rust, inside, setting);
    }

    /** It, and everything in it. */
    public List<Fitted> parts() {
        if (inside.isEmpty()) {
            return List.of(this);
        }
        List<Fitted> all = new ArrayList<>(inside.size() + 1);
        all.add(this);
        all.addAll(inside.fitted());
        return all;
    }

    /** How well it does its job, against a clean stock one: for how well it's made, and how rusty it is. */
    float quality() {
        return grade.quality * Rust.quality(rust);
    }

    /** Its number called {@code name}, better or worse for how well it's made and how rusty it is. */
    float good(String name) {
        return part.stat(name) * quality();
    }

    /** What it weighs, in kilograms, with everything in it. (What's in a big engine is bigger than what's in a small one.) */
    float mass() {
        float mass = part.mass() * grade.mass;
        for (Fitted in : inside.fitted()) {
            mass += in.part.mass() * in.grade.mass * part.stat("scale", 1.0F);
        }
        return mass;
    }
}
