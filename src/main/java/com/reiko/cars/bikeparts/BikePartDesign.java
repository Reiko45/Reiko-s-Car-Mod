package com.reiko.cars.bikeparts;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.PartDesign;
import io.netty.buffer.ByteBuf;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.Nullable;

/** Something for a motorcycle that's drawn up and made at a Motorcycle Bench: a gas tank ({@link TankDesign}) or a set of handlebars ({@link BarsDesign}); or a fairing, a tail or a saddle ({@link ShapedDesign}). */
public interface BikePartDesign extends PartDesign {
    Codec<BikePartDesign> CODEC = Codec.STRING.comapFlatMap(code -> PartDesign.of(code) instanceof BikePartDesign design ? DataResult.success(design) : DataResult.error(() -> "Not for a motorcycle: " + code),
            BikePartDesign::code);

    StreamCodec<ByteBuf, BikePartDesign> STREAM_CODEC = PartDesign.STREAM_CODEC.map(design -> design instanceof BikePartDesign part ? part : TankDesign.plain(), design -> design);

    /** Making one by hand. */
    BikeWork work();

    /** Whether it can be made at all. */
    boolean isSound();

    /** A code to give somebody else. */
    String share();

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    static BikePartDesign shared(String text) {
        TankDesign tank = TankDesign.shared(text);
        BarsDesign bars = tank != null ? null : BarsDesign.shared(text);
        return tank != null ? tank : bars != null ? bars : ShapedDesign.shared(text);
    }

    /** What {@code which} is called: {@code what} says what sort of thing it is. */
    static Component word(String what, Enum<?> which) {
        return Component.translatable("bikeparts.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT));
    }

    /** What there is to say about it. */
    static Component about(String what, Enum<?> which) {
        return Component.translatable("bikeparts.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT) + ".hint");
    }
}
