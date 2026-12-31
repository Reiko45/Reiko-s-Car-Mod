package com.reiko.cars.key;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What a cut key fits: the vehicle's lock (a random number the vehicle keeps, changed when its owner changes the
 * locks), and, to show, what kind of vehicle it is (its name's translation key), its colour when the key was cut and
 * its owner's name. A valet key's code is a number of its own, that the vehicle knows it by (see {@link Valets}), and {@code valet} says
 * what it's called; for a key that opens everything, that's empty.
 */
public record CarKey(long code, String vehicle, int color, String owner, java.util.Optional<String> valet) {
    public static final Codec<CarKey> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.fieldOf("code").forGetter(CarKey::code),
            Codec.STRING.fieldOf("vehicle").forGetter(CarKey::vehicle),
            Codec.INT.optionalFieldOf("color", 0x808080).forGetter(CarKey::color),
            Codec.STRING.optionalFieldOf("owner", "").forGetter(CarKey::owner),
            Codec.STRING.optionalFieldOf("valet").forGetter(CarKey::valet)
    ).apply(instance, CarKey::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CarKey> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, CarKey::code,
            ByteBufCodecs.STRING_UTF8, CarKey::vehicle,
            ByteBufCodecs.INT, CarKey::color,
            ByteBufCodecs.STRING_UTF8, CarKey::owner,
            ByteBufCodecs.optional(ByteBufCodecs.STRING_UTF8), CarKey::valet,
            CarKey::new);

    public CarKey(long code, String vehicle, int color, String owner) {
        this(code, vehicle, color, owner, java.util.Optional.empty());
    }

    public CarKey withCode(long newCode) {
        return new CarKey(newCode, vehicle, color, owner, valet);
    }

    /** The same car's, but only a valet key. */
    public CarKey asValet(Valet valet) {
        return new CarKey(valet.code(), vehicle, color, owner, java.util.Optional.of(valet.label()));
    }

    public boolean isValet() {
        return valet.isPresent();
    }
}
