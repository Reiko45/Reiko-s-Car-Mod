package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.nitrous.NitrousKit;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server: somebody puts other jets in the stages of the car that's entity {@code car}, and sets its controller ({@link NitrousKit#now}). */
public record NitrousKitPayload(int car, List<Integer> numbers) implements CustomPacketPayload {
    public static final Type<NitrousKitPayload> TYPE = new Type<>(ReikoCars.id("nitrous_kit"));
    public static final StreamCodec<ByteBuf, NitrousKitPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, NitrousKitPayload::car,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(NitrousKit.NUMBERS)), NitrousKitPayload::numbers,
            NitrousKitPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
