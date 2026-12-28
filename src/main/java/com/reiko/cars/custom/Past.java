package com.reiko.cars.custom;

import io.netty.buffer.ByteBuf;
import java.util.Locale;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/** What a custom car was before: built new on a bare frame, a wreck somebody left behind, or a wreck that's been brought back. */
public enum Past implements StringRepresentable {
    NEW, WRECK, RESTORED;

    public static final StringRepresentable.EnumCodec<Past> CODEC = StringRepresentable.fromEnum(Past::values);
    public static final StreamCodec<ByteBuf, Past> STREAM_CODEC = ByteBufCodecs.BYTE.map(Past::byIndex, past -> (byte) past.ordinal());

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Past byIndex(int index) {
        return values()[Math.floorMod(index, values().length)];
    }
}
