package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: something pressed on the Paint Booth's screen that's open, with {@code paint} mixed (see
 * {@link com.reiko.cars.paint.Paint}) and {@code scope} picked ({@link com.reiko.cars.paint.PaintScope}).
 */
public record PaintBoothPayload(int action, int paint, int scope) implements CustomPacketPayload {
    /** Paints the car in the booth. */
    public static final int SPRAY = 0;
    /** Fills a Spray Gun the player has on them. */
    public static final int FILL = 1;

    public static final Type<PaintBoothPayload> TYPE = new Type<>(ReikoCars.id("paint_booth"));
    public static final StreamCodec<ByteBuf, PaintBoothPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PaintBoothPayload::action,
            ByteBufCodecs.INT, PaintBoothPayload::paint,
            ByteBufCodecs.VAR_INT, PaintBoothPayload::scope,
            PaintBoothPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
