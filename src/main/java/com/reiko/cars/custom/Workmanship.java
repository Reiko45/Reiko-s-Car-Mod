package com.reiko.cars.custom;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;

/**
 * How well a part was machined by hand, on top of its {@link Grade}: from worse than the Parts Bench makes them ({@link #ROUGH})
 * to better than any bench could. What comes from the bench is {@link #SOUND}.
 */
public enum Workmanship implements StringRepresentable {
    ROUGH(0, 0.95F, 1.15F, 0.8, ChatFormatting.GOLD),
    SOUND(35, 1.0F, 1.0F, 1.0, ChatFormatting.WHITE),
    GOOD(55, 1.04F, 0.95F, 1.25, ChatFormatting.GREEN),
    FINE(72, 1.07F, 0.9F, 1.6, ChatFormatting.AQUA),
    PRECISION(85, 1.11F, 0.85F, 2.0, ChatFormatting.LIGHT_PURPLE),
    MASTERPIECE(94, 1.15F, 0.75F, 3.0, ChatFormatting.YELLOW);

    public static final Codec<Workmanship> CODEC = StringRepresentable.fromEnum(Workmanship::values);
    public static final StreamCodec<ByteBuf, Workmanship> STREAM_CODEC =
            ByteBufCodecs.BYTE.map(index -> values()[Mth.clamp(index, 0, values().length - 1)], level -> (byte) level.ordinal());

    /** How close to size every cut has to be for it, on average, out of 100. */
    public final int needs;
    /** How well a part does its job, against one off the bench. */
    public final float quality;
    /** How fast it wears, against one off the bench. */
    public final float wear;
    /** What it's worth, against one off the bench. */
    public final double worth;
    public final ChatFormatting style;

    Workmanship(int needs, float quality, float wear, double worth, ChatFormatting style) {
        this.needs = needs;
        this.quality = quality;
        this.wear = wear;
        this.worth = worth;
        this.style = style;
    }

    /** What cuts that came out {@code score} on average, out of 100, make. */
    public static Workmanship of(int score) {
        Workmanship made = ROUGH;
        for (Workmanship level : values()) {
            if (score >= level.needs) {
                made = level;
            }
        }
        return made;
    }

    public Component displayName() {
        return Component.translatable("workmanship.reikocars." + getSerializedName());
    }

    /** "+7%", against one off the bench. */
    public String percent() {
        int percent = Math.round((quality - 1.0F) * 100.0F);
        return (percent < 0 ? "" : "+") + percent + "%";
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
