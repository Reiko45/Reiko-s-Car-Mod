package com.reiko.cars.interior;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.reiko.cars.paint.Paint;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What part of an interior is covered in: the fabric, the pattern sewn in the middle of it, and its three colors (red, green and
 * blue): most of it, what's let into the middle, and the thread. Every part that can be covered comes in something from the factory
 * ({@link com.reiko.cars.custom.CustomPart#cover}), and a roll of this, off a Sewing Machine, goes on over that.
 */
public record Upholstery(Fabric fabric, Stitch stitch, int main, int insert, int thread) {
    private static final Codec<Fabric> FABRIC = Codec.STRING.xmap(Fabric::byId, Fabric::id);
    private static final Codec<Stitch> STITCH = Codec.STRING.xmap(Stitch::byId, Stitch::id);

    public static final Codec<Upholstery> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            FABRIC.fieldOf("fabric").forGetter(Upholstery::fabric),
            STITCH.optionalFieldOf("stitch", Stitch.PLAIN).forGetter(Upholstery::stitch),
            Codec.INT.fieldOf("main").forGetter(Upholstery::main),
            Codec.INT.fieldOf("insert").forGetter(Upholstery::insert),
            Codec.INT.fieldOf("thread").forGetter(Upholstery::thread)
    ).apply(instance, Upholstery::new));

    public static final StreamCodec<ByteBuf, Upholstery> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BYTE, cover -> (byte) (cover.fabric.ordinal() | cover.stitch.ordinal() << 4),
            ByteBufCodecs.INT, Upholstery::main,
            ByteBufCodecs.INT, Upholstery::insert,
            ByteBufCodecs.INT, Upholstery::thread,
            (kind, main, insert, thread) -> new Upholstery(Fabric.ALL.get((kind & 15) % Fabric.ALL.size()), Stitch.ALL.get((kind >> 4 & 15) % Stitch.ALL.size()), main, insert, thread));

    /** What a sewing machine's set up to make before anyone's touched it, and what a roll with nothing said about it is. */
    public static final Upholstery PLAIN = new Upholstery(Fabric.LEATHER, Stitch.DIAMONDS, 0x2A2B2F, 0x2A2B2F, 0xD8322E);

    /** One of each fabric, and of each pattern, in colors that suit them: in the creative tab, and to start from at the machine. */
    public static final List<Upholstery> SAMPLES = List.of(
            new Upholstery(Fabric.CLOTH, Stitch.RIBS, 0x4A4E57, 0x6C7380, 0x24262C),
            PLAIN,
            new Upholstery(Fabric.SUEDE, Stitch.HEXES, 0x24262B, 0x3A3D45, 0x35C4D8),
            new Upholstery(Fabric.VELVET, Stitch.BUTTONS, 0x7A1430, 0x7A1430, 0xD8AE4E),
            new Upholstery(Fabric.FLAKE, Stitch.PLEATS, 0x1D5FA8, 0xDCE4EC, 0xF2F4F6),
            new Upholstery(Fabric.PLAID, Stitch.PLAIN, 0xB3262A, 0x1E2A22, 0xF0E2B0),
            new Upholstery(Fabric.FUR, Stitch.PLAIN, 0xF08AC0, 0xF6C2DE, 0xB84C86),
            new Upholstery(Fabric.SCALES, Stitch.STRIPES, 0x2C6B46, 0xD8C46A, 0x18301F),
            new Upholstery(Fabric.LEATHER, Stitch.BISCUITS, 0x8A4E26, 0xA8683A, 0xF2E2BE));

    public Upholstery {
        main &= 0xFFFFFF;
        insert &= 0xFFFFFF;
        thread &= 0xFFFFFF;
    }

    /** The same, dyed: most of it's {@code rgb} now, and so's the middle if that was the same color. */
    public Upholstery dyed(int rgb) {
        return new Upholstery(fabric, stitch, rgb, insert == main ? rgb : insert, thread);
    }

    /** "Diamond-Stitched Suede". */
    public Component displayName() {
        return stitch.of(fabric);
    }

    /** The colors, a line for each that's different. */
    public void addTo(List<Component> tooltip) {
        tooltip.add(line("main", main));
        if (insert != main) {
            tooltip.add(line("insert", insert));
        }
        tooltip.add(line("thread", thread));
    }

    private static Component line(String which, int rgb) {
        return Component.translatable("upholstery.reikocars." + which, Component.literal("■ " + Paint.hex(rgb)).withColor(rgb)).withStyle(ChatFormatting.GRAY);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s_%s_%06x_%06x_%06x", fabric.id(), stitch.id(), main, insert, thread);
    }
}
