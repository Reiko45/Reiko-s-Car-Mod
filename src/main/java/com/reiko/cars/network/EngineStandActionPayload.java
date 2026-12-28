package com.reiko.cars.network;

import com.reiko.cars.ReikoCars;
import com.reiko.cars.custom.PartSlot;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.Nullable;

/**
 * Client to server: working by hand on the engine on the stand at {@code pos}. The actions are {@link CustomCarActionPayload}'s;
 * {@code slot} is the part they're for, or -1 for the engine's block.
 */
public record EngineStandActionPayload(BlockPos pos, int action, int slot) implements CustomPacketPayload {
    public static final Type<EngineStandActionPayload> TYPE = new Type<>(ReikoCars.id("engine_stand_action"));
    public static final StreamCodec<ByteBuf, EngineStandActionPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, EngineStandActionPayload::pos,
            ByteBufCodecs.VAR_INT, EngineStandActionPayload::action,
            ByteBufCodecs.VAR_INT, EngineStandActionPayload::slot,
            EngineStandActionPayload::new);

    public EngineStandActionPayload(BlockPos pos, int action, @Nullable PartSlot slot) {
        this(pos, action, slot == null ? -1 : slot.ordinal());
    }

    @Nullable
    public PartSlot partSlot() {
        return slot < 0 || slot >= PartSlot.values().length ? null : PartSlot.values()[slot];
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
