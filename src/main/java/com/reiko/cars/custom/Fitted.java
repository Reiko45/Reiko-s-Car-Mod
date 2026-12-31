package com.reiko.cars.custom;

import com.mojang.datafixers.util.Function8;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.composite.Composite;
import com.reiko.cars.composite.Moldable;
import com.reiko.cars.fuel.TankShape;
import com.reiko.cars.glass.Glazing;
import com.reiko.cars.interior.Upholstery;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.plating.Plating;
import com.reiko.cars.setup.Alignment;
import com.reiko.cars.sheet.Panel;
import com.reiko.cars.sheet.PanelShape;
import com.reiko.cars.sheet.SheetMetal;
import com.reiko.cars.springs.Clicks;
import com.reiko.cars.tune.EngineTune;
import com.reiko.cars.wheels.Balance;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.VarInt;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * A part on a car: how well it's made, how many of its bolts are tight, its paint (a {@link Paint}, for the parts that take any), and how rusty
 * it is (see {@link Rust}). An engine built by hand has parts of its own {@code inside} its block; and what can be adjusted on a
 * dyno has a {@code setting}, in steps up or down from how it came (see {@link Dial}); for a gear, that's how many teeth it's been cut with, and for a
 * clutch, how worn it is (see the gears package); a rim's is how it was mounted (see {@link Balance}). One made by hand in a machine shop has its
 * maker's {@code craft} in it. What's upholstered has a {@code cover}, or null for what it came in; an
 * engine computer has a {@code tune} in it; and a panel made at a Sheet Metal Bench has the {@code shape} it was worked into, and its part's
 * numbers are that shape's own. Suspension has the way its wheels were set on an Alignment Rack ({@link Alignment}), for as long as it's on the car. One that's been buffed or plated has its {@code plating}, which is what its color comes from then, or null; and what somebody's cut windows in, or
 * put other glass in, has the {@code glazing} for that, or null. A body part that was laid up out of cloth and resin instead of being made of metal has the
 * {@code composite} it's made of.
 */
public record Fitted(CustomPart part, Grade grade, int bolts, int color, int rust, Build inside, int setting, Craft craft, @Nullable Upholstery cover, EngineTune tune,
        @Nullable PanelShape shape, Alignment align, @Nullable Plating plating, @Nullable Glazing glazing, @Nullable Composite composite) {
    /** The primer new parts come in. */
    public static final int PRIMER = 0xA7ABB0;

    /** (One that's made to somebody's design has that after its name.) */
    public static final Codec<CustomPart> PART = Codec.STRING.comapFlatMap(id -> {
        int mark = id.indexOf('#');
        CustomPart part = CustomParts.byId(mark < 0 ? id : id.substring(0, mark));
        return part == null ? DataResult.error(() -> "No custom car part called " + id) : DataResult.success(mark < 0 ? part : part.with(PartDesign.of(id.substring(mark + 1))));
    }, CustomPart::key);

    public static final StreamCodec<ByteBuf, CustomPart> PART_STREAM = StreamCodec.of((buffer, part) -> {
        VarInt.write(buffer, part.index());
        if (part.isHandmade()) {
            PartDesign.STREAM_CODEC.encode(buffer, part.design());
        }
    }, buffer -> {
        CustomPart part = CustomParts.ALL.get(Mth.clamp(VarInt.read(buffer), 0, CustomParts.ALL.size() - 1));
        return part.isHandmade() ? part.with(PartDesign.STREAM_CODEC.decode(buffer)) : part;
    });

    /** One with nothing inside it: what goes in an engine has no parts of its own. */
    static final Codec<Fitted> INNER_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            PART.fieldOf("part").forGetter(Fitted::part),
            Grade.CODEC.optionalFieldOf("grade", Grade.STOCK).forGetter(Fitted::grade),
            Codec.INT.optionalFieldOf("bolts", 0).forGetter(Fitted::bolts),
            Codec.INT.optionalFieldOf("color", PRIMER).forGetter(Fitted::color),
            Codec.INT.optionalFieldOf("rust", Rust.CLEAN).forGetter(Fitted::rust),
            Codec.INT.optionalFieldOf("setting", 0).forGetter(Fitted::setting),
            Craft.CODEC.optionalFieldOf("craft", Craft.NONE).forGetter(Fitted::craft),
            Plating.CODEC.optionalFieldOf("plating").forGetter(fitted -> java.util.Optional.ofNullable(fitted.plating))
    ).apply(instance, (Function8<CustomPart, Grade, Integer, Integer, Integer, Integer, Craft, java.util.Optional<Plating>, Fitted>) (part, grade, bolts, color, rust, setting, craft,
            plating) -> new Fitted(part, grade, bolts, color, rust, Build.EMPTY, setting, craft, null, EngineTune.NEW, null, Alignment.FACTORY,
                    plating.orElse(null), null, null)));

    // (A build is made of these, so its own codec isn't there yet when this one's made.)
    public static final Codec<Fitted> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            PART.fieldOf("part").forGetter(Fitted::part),
            Grade.CODEC.optionalFieldOf("grade", Grade.STOCK).forGetter(Fitted::grade),
            Codec.INT.optionalFieldOf("bolts", 0).forGetter(Fitted::bolts),
            Codec.INT.optionalFieldOf("color", PRIMER).forGetter(Fitted::color),
            Codec.INT.optionalFieldOf("rust", Rust.CLEAN).forGetter(Fitted::rust),
            Codec.lazyInitialized(() -> Build.INNER_CODEC).optionalFieldOf("inside").forGetter(fitted -> fitted.inside.isEmpty() ? java.util.Optional.empty()
                    : java.util.Optional.of(fitted.inside)),
            Codec.INT.optionalFieldOf("setting", 0).forGetter(Fitted::setting),
            Craft.CODEC.optionalFieldOf("craft", Craft.NONE).forGetter(Fitted::craft),
            Upholstery.CODEC.optionalFieldOf("cover").forGetter(fitted -> java.util.Optional.ofNullable(fitted.cover)),
            EngineTune.CODEC.optionalFieldOf("tune", EngineTune.NEW).forGetter(Fitted::tune),
            PanelShape.CODEC.optionalFieldOf("shape").forGetter(fitted -> java.util.Optional.ofNullable(fitted.shape)),
            Alignment.CODEC.optionalFieldOf("align", Alignment.FACTORY).forGetter(Fitted::align),
            Plating.CODEC.optionalFieldOf("plating").forGetter(fitted -> java.util.Optional.ofNullable(fitted.plating)),
            Glazing.CODEC.optionalFieldOf("glazing").forGetter(fitted -> java.util.Optional.ofNullable(fitted.glazing)),
            Composite.CODEC.optionalFieldOf("composite").forGetter(fitted -> java.util.Optional.ofNullable(fitted.composite))
    ).apply(instance, (part, grade, bolts, color, rust, inside, setting, craft, cover, tune, shape, align, plating, glazing, composite) ->
            new Fitted(part, grade, bolts, color, rust, inside.orElse(Build.EMPTY), setting, craft, cover.orElse(null), tune, shape.orElse(null), align, plating.orElse(null), glazing.orElse(null),
                    composite.orElse(null))));

    static final StreamCodec<ByteBuf, Fitted> INNER_STREAM_CODEC = StreamCodec.of((buffer, fitted) -> {
        VarInt.write(buffer, fitted.setting << 1 ^ fitted.setting >> 31); // (small ones are one byte, up or down; a tank's three sizes in one are three)
        write(buffer, fitted);
    }, buffer -> {
        int setting = setting(buffer);
        return read(buffer, Build.EMPTY, setting);
    });

    public static final StreamCodec<ByteBuf, Fitted> STREAM_CODEC = StreamCodec.of((buffer, fitted) -> {
        VarInt.write(buffer, fitted.setting << 1 ^ fitted.setting >> 31);
        Build.INNER_STREAM_CODEC.encode(buffer, fitted.inside);
        write(buffer, fitted);
    }, buffer -> {
        int setting = setting(buffer);
        return read(buffer, Build.INNER_STREAM_CODEC.decode(buffer), setting);
    });

    private static int setting(ByteBuf buffer) {
        int zigzag = VarInt.read(buffer);
        return zigzag >>> 1 ^ -(zigzag & 1);
    }

    private static void write(ByteBuf buffer, Fitted fitted) {
        PART_STREAM.encode(buffer, fitted.part);
        Grade.STREAM_CODEC.encode(buffer, fitted.grade);
        VarInt.write(buffer, fitted.bolts);
        ByteBufCodecs.INT.encode(buffer, fitted.color);
        buffer.writeByte(fitted.rust);
        buffer.writeBoolean(!fitted.craft.equals(Craft.NONE)); // (most aren't made by hand)
        if (!fitted.craft.equals(Craft.NONE)) {
            Craft.STREAM_CODEC.encode(buffer, fitted.craft);
        }
        if (fitted.part.isCovered()) {
            buffer.writeBoolean(fitted.cover != null);
            if (fitted.cover != null) {
                Upholstery.STREAM_CODEC.encode(buffer, fitted.cover);
            }
        }
        if (fitted.part.isComputer()) {
            EngineTune.STREAM_CODEC.encode(buffer, fitted.tune);
        }
        if (fitted.shape != null) { // (whatever's made to a shape always has one)
            PanelShape.STREAM_CODEC.encode(buffer, fitted.shape);
        }
        if (Alignment.isSet(fitted.part)) {
            buffer.writeBoolean(!fitted.align.equals(Alignment.FACTORY));
            if (!fitted.align.equals(Alignment.FACTORY)) {
                Alignment.STREAM_CODEC.encode(buffer, fitted.align);
            }
        }
        buffer.writeBoolean(fitted.plating != null);
        if (fitted.plating != null) {
            Plating.STREAM_CODEC.encode(buffer, fitted.plating);
        }
        if (Glazing.takes(fitted.part)) {
            buffer.writeBoolean(fitted.glazing != null);
            if (fitted.glazing != null) {
                Glazing.STREAM_CODEC.encode(buffer, fitted.glazing);
            }
        }
        if (Moldable.takes(fitted.part)) {
            buffer.writeBoolean(fitted.composite != null);
            if (fitted.composite != null) {
                Composite.STREAM_CODEC.encode(buffer, fitted.composite);
            }
        }
    }

    private static Fitted read(ByteBuf buffer, Build inside, int setting) {
        CustomPart part = PART_STREAM.decode(buffer);
        return new Fitted(part, Grade.STREAM_CODEC.decode(buffer), VarInt.read(buffer), ByteBufCodecs.INT.decode(buffer), buffer.readByte(), inside, setting,
                buffer.readBoolean() ? Craft.STREAM_CODEC.decode(buffer) : Craft.NONE, part.isCovered() && buffer.readBoolean() ? Upholstery.STREAM_CODEC.decode(buffer) : null,
                part.isComputer() ? EngineTune.STREAM_CODEC.decode(buffer) : EngineTune.NEW,
                Panel.of(part) != null ? PanelShape.STREAM_CODEC.decode(buffer) : null,
                Alignment.isSet(part) && buffer.readBoolean() ? Alignment.STREAM_CODEC.decode(buffer) : Alignment.FACTORY,
                buffer.readBoolean() ? Plating.STREAM_CODEC.decode(buffer) : null,
                Glazing.takes(part) && buffer.readBoolean() ? Glazing.STREAM_CODEC.decode(buffer) : null,
                Moldable.takes(part) && buffer.readBoolean() ? Composite.STREAM_CODEC.decode(buffer) : null);
    }

    public Fitted {
        bolts = Mth.clamp(bolts, 0, part.kind().bolts);
        composite = composite == null || !Moldable.takes(part) ? null : composite;
        rust = composite != null ? Rust.CLEAN : rust; // (there's nothing in it to rust)
        plating = plating == null || composite != null || rust > Rust.CLEAN || !com.reiko.cars.plating.Platable.takes(part) ? null : plating; // (rust gets under it, and that's that)
        color = plating != null ? plating.paint() : composite != null && Paint.finish(color).isWoven() ? composite.paint() : part.isLight() ? Paint.rgb(color)
                : Paint.finish(color).isPaint() ? Paint.tidy(color) : PRIMER; // (a light has no finish)
        Panel panel = Panel.of(part);
        shape = panel == null ? null : shape == null || shape.panel != panel ? PanelShape.of(panel, SheetMetal.STEEL, List.of()) : shape;
        if (shape != null) {
            part = shape.tailored(part);
        }
        if (!part.kind().graded) {
            grade = Grade.STOCK;
            craft = shape != null || composite != null || part.isHandmade() ? craft : Craft.NONE;
        }
        // (Tires don't: what's left of them is in the car's condition.)
        rust = part.kind() == PartKind.TIRE ? Rust.CLEAN : Rust.clamp(rust);
        if (!part.takesParts()) {
            inside = Build.EMPTY;
        }
        setting = part.kind() == PartKind.RIM ? Balance.tidy(setting) : Clicks.takes(part) ? Clicks.tidy(part, setting) : Mth.clamp(setting, -(int) part.stat("down"), (int) part.stat("up"));
        if (cover != null && (!part.isCovered() || cover.equals(part.cover()))) {
            cover = null;
        }
        tune = part.isComputer() ? tune : EngineTune.NEW;
        align = align.within(part);
        glazing = glazing == null || glazing.isPlain() || !Glazing.takes(part) ? null : glazing;
    }

    /** One that's off a car: its wheels, if it has any, aren't lined up yet. */
    public Fitted(CustomPart part, Grade grade, int bolts, int color, int rust, Build inside, int setting, Craft craft, @Nullable Upholstery cover, EngineTune tune, @Nullable PanelShape shape) {
        this(part, grade, bolts, color, rust, inside, setting, craft, cover, tune, shape, Alignment.FACTORY, null, null, null);
    }

    public Fitted(CustomPart part, Grade grade, int bolts, int color, int rust, Build inside, int setting, Craft craft, @Nullable Upholstery cover) {
        this(part, grade, bolts, color, rust, inside, setting, craft, cover, EngineTune.NEW, null);
    }

    public Fitted(CustomPart part, Grade grade, int bolts, int color, int rust, Build inside, int setting, Craft craft) {
        this(part, grade, bolts, color, rust, inside, setting, craft, null);
    }

    /** A clean one, with nothing in it. */
    public Fitted(CustomPart part, Grade grade, int bolts, int color) {
        this(part, grade, bolts, color, Rust.CLEAN);
    }

    public Fitted(CustomPart part, Grade grade, int bolts, int color, int rust) {
        this(part, grade, bolts, color, rust, Build.EMPTY, 0);
    }

    public Fitted(CustomPart part, Grade grade, int bolts, int color, int rust, Build inside, int setting) {
        this(part, grade, bolts, color, rust, inside, setting, Craft.NONE);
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
        return new Fitted(part, grade, bolts, color, rust, inside, setting, craft, cover, tune, shape, align, plating, glazing, composite);
    }

    /** The same, made to another {@code grade}; or as it is, if it doesn't come in any. */
    public Fitted withGrade(Grade grade) {
        return grade == this.grade || !part.kind().graded ? this : new Fitted(part, grade, bolts, color, rust, inside, setting, craft, cover, tune, shape, align, plating, glazing, composite);
    }

    public Fitted withColor(int color) {
        return new Fitted(part, grade, bolts, color, rust, inside, setting, craft, cover, tune, shape, align, plating, glazing, composite);
    }

    public Fitted withRust(int rust) {
        return new Fitted(part, grade, bolts, color, rust, inside, setting, craft, cover, tune, shape, align, plating, glazing, composite);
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
        return new Fitted(part, grade, bolts, color, rust, inside, setting, craft, cover, tune, shape, align, plating, glazing, composite);
    }

    public Fitted withSetting(int setting) {
        return new Fitted(part, grade, bolts, color, rust, inside, setting, craft, cover, tune, shape, align, plating, glazing, composite);
    }

    public Fitted withCraft(Craft craft) {
        return new Fitted(part, grade, bolts, color, rust, inside, setting, craft, cover, tune, shape, align, plating, glazing, composite);
    }

    /** Covered in {@code cover}; null for what it came in. */
    public Fitted withCover(@Nullable Upholstery cover) {
        return new Fitted(part, grade, bolts, color, rust, inside, setting, craft, cover, tune, shape, align, plating, glazing, composite);
    }

    /** With {@code tune} in it, for an engine computer. */
    public Fitted withTune(EngineTune tune) {
        return new Fitted(part, grade, bolts, color, rust, inside, setting, craft, cover, tune, shape, align, plating, glazing, composite);
    }

    /** Worked into {@code shape}; only for what's made at a Sheet Metal Bench. */
    public Fitted withShape(@Nullable PanelShape shape) {
        return new Fitted(part, grade, bolts, color, rust, inside, setting, craft, cover, tune, shape, align, plating, glazing, composite);
    }

    /** With its wheels set as {@code align} has them, for suspension. */
    public Fitted withAlign(Alignment align) {
        return new Fitted(part, grade, bolts, color, rust, inside, setting, craft, cover, tune, shape, align, plating, glazing, composite);
    }

    /** Buffed or plated as {@code plating} says; null strips it of that, back to primer. */
    public Fitted withPlating(@Nullable Plating plating) {
        return new Fitted(part, grade, bolts, plating == null && this.plating != null ? part.factoryColor() : color, rust, inside, setting, craft, cover, tune, shape, align, plating, glazing, composite);
    }

    /** With {@code glazing} in it: other glass, and windows it didn't come with. */
    public Fitted withGlazing(@Nullable Glazing glazing) {
        return new Fitted(part, grade, bolts, color, rust, inside, setting, craft, cover, tune, shape, align, plating, glazing, composite);
    }

    /** Made of {@code composite}, with its weave showing; null for metal, in primer. */
    public Fitted withComposite(@Nullable Composite composite) {
        return new Fitted(part, grade, bolts, composite != null ? composite.paint() : this.composite != null ? part.factoryColor() : color, rust, inside, setting, craft, cover, tune, shape, align, plating, glazing, composite);
    }

    /** Whether it's made of cloth and resin, and that can be seen. */
    public boolean isWoven() {
        return composite != null && Paint.finish(color).isWoven();
    }

    /** Whether it has something other than paint on the outside of it: plating, or its own weave. What's done to a car's paint isn't done to that. */
    public boolean isBare() {
        return plating != null || isWoven();
    }

    /** What it's covered in: what somebody's sewn for it, or what it came in; or null if it isn't upholstered at all. */
    @Nullable
    public Upholstery covering() {
        return cover != null ? cover : part.cover();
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

    /** How well it's made, against a stock one off the bench: its grade, and the hand that made it. */
    public float made() {
        return grade.quality * craft.level().quality;
    }

    /** How fast it wears, against a stock one off the bench. */
    public float wear() {
        return grade.wear * craft.level().wear;
    }

    /** How well it does its job, against a clean stock one: for how well it's made, and how rusty it is. */
    public float quality() {
        return made() * Rust.quality(rust);
    }

    /** Its number called {@code name}, better or worse for how well it's made and how rusty it is. */
    public float good(String name) {
        return part.stat(name) * quality();
    }

    /** Its number called {@code name}; for a gearbox, a driveline or an axle that's built up by hand, with what's in it added on. */
    public float stat(String name) {
        float sum = part.stat(name);
        if (part.isCase()) {
            for (Fitted in : inside.fitted()) {
                sum += in.part.stat(name);
            }
        }
        return sum;
    }

    /** Its part, with what it really weighs for its weight: to tell what it's like. */
    public CustomPart weighed() {
        return composite == null ? part : new CustomPart(part.index(), part.id(), part.kind(), Math.round(mass() * 10.0F) / 10.0F, part.values(), part.stats(), part.cover(), part.design());
    }

    /** What it weighs, in kilograms, with everything in it. (What's in a big engine is bigger than what's in a small one.) */
    public float mass() {
        float mass = part.mass() * grade.mass;
        if (composite != null) { // (it goes by what one in steel weighs, whatever the one was hammered out of that its mold's from)
            mass = mass / (shape == null ? 1.0F : shape.metal.mass) * composite.weight(part);
        }
        if (part.isOwnTank()) { // (as heavy as there is of it)
            mass = (float) TankShape.of(part, setting).mass(part) * grade.mass;
        }
        if (part.isOwnBottle()) { // (empty: what's in them is the car's to weigh)
            mass = (float) com.reiko.cars.nitrous.BottleShape.of(setting).mass(part) * grade.mass;
        }
        if (part.isRadiatorCore()) {
            mass = (float) com.reiko.cars.cooling.CoolingSystem.mass(part, setting) * grade.mass;
        }
        for (Fitted in : inside.fitted()) {
            mass += in.part.mass() * in.grade.mass * part.stat("scale", 1.0F);
        }
        return mass;
    }
}
