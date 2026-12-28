package com.reiko.cars.custom;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/** How well a mechanical part's made: rusty and half worn out, off the shelf, or built for the track. */
public enum Grade implements StringRepresentable {
    JUNK(0.76F, 1.12F, 2.2F, ChatFormatting.GOLD, 0xFFB0703A),
    STOCK(1.0F, 1.0F, 1.0F, ChatFormatting.WHITE, 0xFFC8CCD2),
    SPORT(1.12F, 0.95F, 0.9F, ChatFormatting.AQUA, 0xFF3FA7F0),
    RACE(1.25F, 0.86F, 0.8F, ChatFormatting.LIGHT_PURPLE, 0xFFE0405A);

    public static final Codec<Grade> CODEC = StringRepresentable.fromEnum(Grade::values);
    public static final StreamCodec<ByteBuf, Grade> STREAM_CODEC = ByteBufCodecs.BYTE.map(Grade::byIndex, grade -> (byte) grade.ordinal());

    /** How well it does its job, against a stock part. */
    public final float quality;
    /** What it weighs, against a stock part. */
    public final float mass;
    /** How fast it wears. */
    public final float wear;
    public final ChatFormatting style;
    /** Its color on the benches and the assembly panel (ARGB). */
    public final int color;

    Grade(float quality, float mass, float wear, ChatFormatting style, int color) {
        this.quality = quality;
        this.mass = mass;
        this.wear = wear;
        this.style = style;
        this.color = color;
    }

    public Component displayName() {
        return Component.translatable("grade.reikocars." + getSerializedName());
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Grade byIndex(int index) {
        return values()[Math.floorMod(index, values().length)];
    }
}
