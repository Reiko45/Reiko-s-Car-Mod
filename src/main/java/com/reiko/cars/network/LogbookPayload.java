package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.logbook.CarRegister;
import com.reiko.cars.logbook.Logbook;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server to client: opens car {@code car}'s logbook, with how it is now on the front page, and whether the reader's one who can write in it. */
public record LogbookPayload(int car, CarRegister.Entry front, boolean mine, Logbook book) implements CustomPacketPayload {
    public static final Type<LogbookPayload> TYPE = new Type<>(ReikoCars.id("logbook"));
    public static final StreamCodec<RegistryFriendlyByteBuf, LogbookPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, LogbookPayload::car,
            CarRegister.Entry.STREAM_CODEC, LogbookPayload::front,
            ByteBufCodecs.BOOL, LogbookPayload::mine,
            Logbook.STREAM_CODEC, LogbookPayload::book,
            LogbookPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
