package com.reiko.cars.key;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;

/**
 * One valet key that's out for a car, as the car knows it: so what it lets anybody do can be changed, or all of it taken back, without the key.
 *
 * @param code    the number that's in the key, which isn't the car's own lock
 * @param label   what its owner calls it
 * @param home    where the car was when it was cut: how far it can be taken is from there
 * @param started the world's time when it was first started with it, or -1 if it hasn't been
 */
public record Valet(long code, String label, Limits limits, GlobalPos home, long started) {
    public static final int LONGEST_LABEL = 16;

    public static final Codec<Valet> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.fieldOf("code").forGetter(Valet::code),
            Codec.STRING.optionalFieldOf("label", "").forGetter(Valet::label),
            Limits.CODEC.fieldOf("limits").forGetter(Valet::limits),
            GlobalPos.CODEC.fieldOf("home").forGetter(Valet::home),
            Codec.LONG.optionalFieldOf("started", -1L).forGetter(Valet::started)
    ).apply(instance, Valet::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, Valet> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, Valet::code,
            ByteBufCodecs.stringUtf8(LONGEST_LABEL), Valet::label,
            Limits.STREAM_CODEC, Valet::limits,
            GlobalPos.STREAM_CODEC, Valet::home,
            ByteBufCodecs.VAR_LONG, Valet::started,
            Valet::new);

    public Valet {
        label = com.reiko.cars.custom.Craft.tidy(label);
        label = label.length() > LONGEST_LABEL ? label.substring(0, LONGEST_LABEL).strip() : label;
    }

    public Valet with(Limits limits) {
        return new Valet(code, label, limits, home, started);
    }

    public Valet called(String label) {
        return new Valet(code, label, limits, home, started);
    }

    public Valet from(GlobalPos home) {
        return new Valet(code, label, limits, home, started);
    }

    public Valet startedAt(long time) {
        return new Valet(code, label, limits, home, time);
    }

    /** What it's called, or what it is if it isn't called anything. */
    public Component title() {
        return label.isEmpty() ? Component.translatable("key.reikocars.valet") : Component.literal(label);
    }

    /** Whether the car's ever been started with it. */
    public boolean isUsed() {
        return started != -1L;
    }

    /** How much time there is left on it at {@code now}, in ticks: as good as for ever, if there's no end to it. */
    public long left(long now) {
        return limits.minutes() == 0 ? Long.MAX_VALUE : limits.minutes() * 1200L - (isUsed() ? Math.max(0L, now - started) : 0L);
    }

    public boolean isOver(long now) {
        return left(now) <= 0L;
    }
}
