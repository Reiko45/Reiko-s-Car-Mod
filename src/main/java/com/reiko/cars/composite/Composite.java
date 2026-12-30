package com.reiko.cars.composite;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.paint.Paint;
import com.reiko.cars.paint.PaintFinish;
import com.reiko.cars.registry.ModItems;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * What a body part's made of instead of metal: layers of cloth in resin, laid up by hand in a {@link Mold} that was taken off a real one. It's a
 * good deal lighter; and it doesn't rust or dent, but it breaks. Its weave can be left to be seen, under a clear coat, or painted over.
 *
 * @param fiber what the layer that shows is
 * @param weave how that's woven
 * @param turned whether that lies slantwise
 * @param backing what the layers behind it are
 * @param layers how many there are, that one and all
 * @param core whether there's a honeycomb core between them, which makes it a lot stiffer for next to no weight
 * @param dye the color of a hybrid's other threads, or of the clear coat over any other; null for as they come
 * @param satin whether its clear coat's dull
 * @param wet how well the resin was worked into it, 0 to 100
 * @param cure how well it hardened, 0 to 100
 * @param trim how neatly its edges were cut, 0 to 100
 * @param mold how good the mold was that it came out of, 0 to 100
 */
public record Composite(Fiber fiber, Weave weave, boolean turned, Fiber backing, int layers, boolean core, @Nullable DyeColor dye, boolean satin, int wet, int cure, int trim, int mold) {
    public static final int FEWEST = 2;
    public static final int MOST = 8;
    private static final int BYTES = 8;
    /** Four layers of carbon twill, done as well as can be. */
    public static final Composite CARBON = new Composite(Fiber.CARBON, Weave.TWILL, false, Fiber.CARBON, 4, false, null, false, 100, 100, 100, 100);
    /** What a boat's made of. */
    public static final Composite FIBERGLASS = new Composite(Fiber.GLASS, Weave.CHOPPED, false, Fiber.GLASS, 3, false, null, false, 100, 100, 100, 100);

    public Composite {
        backing = backing.isBacking() ? backing : Fiber.CARBON;
        layers = Mth.clamp(layers, FEWEST, MOST);
        wet = Mth.clamp(wet, 0, 100);
        cure = Mth.clamp(cure, 0, 100);
        trim = Mth.clamp(trim, 0, 100);
        mold = Mth.clamp(mold, 0, 100);
        turned &= weave != Weave.CHOPPED && weave != Weave.HONEYCOMB; // (they look the same whichever way they lie)
    }

    public Composite withCloth(Fiber fiber, Weave weave, boolean turned) {
        return new Composite(fiber, weave, turned, backing, layers, core, dye, satin, wet, cure, trim, mold);
    }

    public Composite withLayers(Fiber backing, int layers, boolean core) {
        return new Composite(fiber, weave, turned, backing, layers, core, dye, satin, wet, cure, trim, mold);
    }

    public Composite withCoat(@Nullable DyeColor dye, boolean satin) {
        return new Composite(fiber, weave, turned, backing, layers, core, dye, satin, wet, cure, trim, mold);
    }

    public Composite withWork(int wet, int cure, int trim, int mold) {
        return new Composite(fiber, weave, turned, backing, layers, core, dye, satin, wet, cure, trim, mold);
    }

    /** With nothing done to it yet but drawn up: what somebody asks for. */
    public Composite asPlan() {
        return withWork(100, 100, 100, 100);
    }

    // ---- what it's worth ----

    /** How good it's come out, 0 to 100. */
    public int quality() {
        return Math.round((wet * 0.45F + cure * 0.35F + trim * 0.2F) * (0.8F + 0.002F * mold));
    }

    /** What it weighs, as a share of the same panel in steel. (Resin nobody squeezed out weighs too.) */
    public float weight() {
        float sum = fiber.mass * weave.mass + backing.mass * (layers - 1) + (core ? 0.03F : 0.0F);
        return sum * (1.0F + 0.3F * (1.0F - wet / 100.0F));
    }

    /** How strong it is, against the same panel in steel, which is 1. */
    public float strength() {
        float sum = fiber.strength * weave.strength + backing.strength * (layers - 1) + (core ? 0.12F * Math.min(4, layers) : 0.0F);
        sum *= (0.5F + 0.005F * wet) * (0.55F + 0.0045F * cure);
        return 2.1F * (1.0F - (float) Math.exp(-sum / 1.75F)); // (every layer more does a little less)
    }

    /** What it does to {@code part}'s weight: not all of a door's a panel, or of a tail. */
    public float weight(CustomPart part) {
        float metal = Moldable.metal(part.kind());
        return metal + (1.0F - metal) * weight();
    }

    /** What it adds to {@code part}'s worth, in dollars. */
    public double value(CustomPart part) {
        return Moldable.sheets(part) * (fiber.value + backing.value * (layers - 1) * 0.6 + (core ? 1.5 : 0.0)) * (0.3 + 0.9 * quality() / 100.0);
    }

    /** What it takes to lay up {@code part} like this. */
    public List<SizedIngredient> materials(CustomPart part) {
        int sheets = Moldable.sheets(part);
        List<SizedIngredient> out = new ArrayList<>();
        cloth(out, fiber, sheets);
        cloth(out, backing, sheets * (layers - 1));
        add(out, SizedIngredient.of(ModItems.EPOXY_RESIN.get(), Mth.ceil(sheets * layers * (weave == Weave.CHOPPED ? 0.5F : 0.4F))));
        if (core) {
            add(out, SizedIngredient.of(ModItems.HONEYCOMB_CORE.get(), sheets));
        }
        if (dye != null) {
            add(out, SizedIngredient.of(DyeItem.byColor(dye), 1));
        }
        return out;
    }

    private static void cloth(List<SizedIngredient> out, Fiber fiber, int sheets) {
        for (var cloth : fiber.cloth()) {
            add(out, SizedIngredient.of(cloth, Mth.positiveCeilDiv(sheets, fiber.cloth().size())));
        }
    }

    /** Adds {@code more}, to what there is of the same if there's any. */
    static void add(List<SizedIngredient> all, SizedIngredient more) {
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).ingredient().equals(more.ingredient())) {
                all.set(i, new SizedIngredient(more.ingredient(), all.get(i).count() + more.count()));
                return;
            }
        }
        all.add(more);
    }

    // ---- how it looks ----

    /** Its color and its shine with its weave showing, for whatever draws paint. */
    public int paint() {
        int rgb = fiber.rgb;
        if (dye != null && fiber != Fiber.HYBRID) {
            // Dye in the clear coat: the cloth's seen through it.
            int over = Paint.rgb(dye);
            int out = 0;
            for (int shift = 0; shift < 24; shift += 8) {
                float light = fiber == Fiber.ARAMID ? 0.9F : (rgb >> shift & 255) / 255.0F;
                out |= Math.min(255, Math.round((over >> shift & 255) * (0.35F + 0.75F * light) + 10.0F)) << shift;
            }
            rgb = out;
        }
        return Paint.metal(rgb, satin ? PaintFinish.WOVEN_SATIN : PaintFinish.WOVEN, 0.25F + 0.75F * quality() / 100.0F);
    }

    /** About what color it is from further off, for its picture in an inventory. */
    public int tint() {
        int rgb = Paint.rgb(paint());
        float much = fiber == Fiber.CARBON || fiber == Fiber.HYBRID ? dye == null || fiber == Fiber.HYBRID ? 0.46F : 0.7F : 1.0F;
        return Math.round((rgb >> 16 & 255) * much) << 16 | Math.round((rgb >> 8 & 255) * much) << 8 | Math.round((rgb & 255) * much);
    }

    /** What color it is where it's been sanded bare: what bare steel's picture is tinted with. */
    public int sanded() {
        return switch (fiber) {
            case GLASS -> 0xE2F0D8;
            case CARBON -> 0x63666C;
            case ARAMID -> 0xF2D070;
            case HYBRID -> net.minecraft.util.FastColor.ARGB32.lerp(0.3F, 0xFF63666C, 0xFF000000 | thread()) & 0xFFFFFF;
        };
    }

    /** What color the other threads of a hybrid are. */
    public int thread() {
        return dye == null ? Fiber.ARAMID.rgb : Paint.rgb(dye);
    }

    /** What can be seen to be wrong with it: 0 nothing, 1 a few pinholes and a dry patch, 2 a poor job. */
    public int flaws() {
        int work = Math.min(wet, cure + 10);
        return work >= 78 ? 0 : work >= 50 ? 1 : 2;
    }

    /** Whether its weave slants one way, so that it's the other in a mirror. */
    public boolean isHanded() {
        return weave == Weave.TWILL && !turned;
    }

    /** One that looks like it, and has nothing in it that doesn't show. */
    public Composite look() {
        int seen = flaws() == 0 ? 100 : flaws() == 1 ? 60 : 30;
        return new Composite(fiber, weave, turned, Fiber.GLASS, FEWEST, false, dye, false, seen, 100, 100, 100);
    }

    /** "Carbon Fiber", or "Forged Carbon". */
    public Component material() {
        return weave == Weave.CHOPPED && fiber != Fiber.GLASS ? Component.translatable("composite.reikocars.forged", fiber.shortName()) : fiber.displayName();
    }

    /** What the cloth that shows is: "Diagonal Twill". */
    public Component cloth() {
        return weave == Weave.CHOPPED ? Component.translatable(fiber == Fiber.GLASS ? "composite.reikocars.mat" : "composite.reikocars.weave.chopped")
                : turned ? Component.translatable("composite.reikocars.turned", weave.displayName()) : weave.displayName();
    }

    /** What there is to say of it in a tooltip. */
    public void addTo(List<Component> tooltip, CustomPart part, boolean bare) {
        MutableComponent first = Component.literal("\u2588\u2588 ").withColor(fiber == Fiber.HYBRID ? thread() : fiber == Fiber.CARBON && dye == null ? 0x55595F : Paint.rgb(paint()))
                .append(material().copy().withStyle(ChatFormatting.WHITE)).append(Component.translatable("composite.reikocars.of_cloth", cloth()).withStyle(ChatFormatting.GRAY));
        tooltip.add(first.append(Component.literal("  " + quality() + "%").withStyle(quality() >= 78 ? ChatFormatting.GREEN : quality() >= 50 ? ChatFormatting.YELLOW : ChatFormatting.RED)));
        tooltip.add(Component.translatable(core ? "composite.reikocars.layers_core" : "composite.reikocars.layers", layers).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("composite.reikocars.numbers", Math.round((1.0F - weight(part)) * 100.0F), Math.round(strength() * 100.0F)).withStyle(ChatFormatting.AQUA));
        if (!bare) {
            tooltip.add(Component.translatable("composite.reikocars.painted_over").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    // ---- as bytes ----

    public byte[] bytes() {
        return new byte[] {(byte) (fiber.ordinal() | weave.ordinal() << 2 | (turned ? 32 : 0) | backing.ordinal() << 6), (byte) (layers | (core ? 16 : 0) | (satin ? 32 : 0)),
                (byte) (dye == null ? -1 : dye.getId()), (byte) wet, (byte) cure, (byte) trim, (byte) mold, 0};
    }

    @Nullable
    public static Composite of(byte[] in) {
        if (in.length != BYTES || (in[0] >> 2 & 7) >= Weave.values().length || in[2] < -1 || in[2] > 15) {
            return null;
        }
        return new Composite(Fiber.values()[in[0] & 3], Weave.values()[in[0] >> 2 & 7], (in[0] & 32) != 0, Fiber.values()[in[0] >> 6 & 3], in[1] & 15, (in[1] & 16) != 0,
                in[2] < 0 ? null : DyeColor.byId(in[2]), (in[1] & 32) != 0, in[3], in[4], in[5], in[6]);
    }

    public static final Codec<Composite> CODEC = Codec.STRING.comapFlatMap(code -> {
        try {
            Composite out = of(Base64.getDecoder().decode(code));
            return out == null ? DataResult.error(() -> "No composite: " + code) : DataResult.success(out);
        } catch (IllegalArgumentException e) {
            return DataResult.error(() -> "No composite: " + code);
        }
    }, composite -> Base64.getEncoder().encodeToString(composite.bytes()));

    public static final StreamCodec<ByteBuf, Composite> STREAM_CODEC = ByteBufCodecs.byteArray(BYTES).map(bytes -> {
        Composite out = of(bytes);
        if (out == null) {
            throw new io.netty.handler.codec.DecoderException("No composite");
        }
        return out;
    }, Composite::bytes);

    /** What somebody'd pay to have it as a mold's own cloth: only for {@link Mold}. */
    static List<SizedIngredient> tooling(CustomPart part) {
        int sheets = Moldable.sheets(part);
        List<SizedIngredient> out = new ArrayList<>();
        out.add(SizedIngredient.of(ModItems.FIBERGLASS_CLOTH.get(), sheets * 3));
        out.add(SizedIngredient.of(ModItems.EPOXY_RESIN.get(), sheets + 1));
        out.add(SizedIngredient.of(net.minecraft.world.item.Items.HONEYCOMB, 1)); // (so that it comes off again)
        return out;
    }
}
