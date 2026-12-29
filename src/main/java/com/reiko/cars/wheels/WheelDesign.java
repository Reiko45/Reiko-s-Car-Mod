package com.reiko.cars.wheels;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.CustomPart;
import io.netty.buffer.ByteBuf;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.zip.CRC32;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * What somebody's drawn up for a rim they've cast or a tire they've pressed. It's part of the {@link CustomPart} it's of, so
 * whatever asks a part what it weighs or how it grips gets what this one does, and wherever a part's kept, its design is too.
 */
public sealed interface WheelDesign permits RimDesign, TireDesign {
    /** The part that's a rim of somebody's own, and the one that's a tire. */
    String RIM = "rim_handmade";
    String TIRE = "tire_handmade";

    /** What a code to share starts with. (A wrap's starts with RKW1, and pinstripes' with RKP1.) */
    String RIM_MARK = "RKR1-";
    String TIRE_MARK = "RKT1-";

    Codec<WheelDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        WheelDesign design = of(code);
        return design == null ? DataResult.error(() -> "Not a rim or a tire: " + code) : DataResult.success(design);
    }, WheelDesign::code);

    StreamCodec<ByteBuf, WheelDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(128).map(code -> {
        WheelDesign design = of(code);
        return design == null ? RimDesign.PLAIN : design;
    }, WheelDesign::code);

    /** Which part it's a design for. */
    String part();

    /** All there is to it, in a few letters: "r" or "t", and what's in {@link #bytes()}. */
    default String code() {
        return Codes.OF.computeIfAbsent(this, key -> {
            if (Codes.OF.size() > 2000) {
                Codes.OF.clear();
            }
            return (key instanceof RimDesign ? "r" : "t") + Base64.getUrlEncoder().withoutPadding().encodeToString(key.bytes());
        });
    }

    byte[] bytes();

    /** What it takes to make one. */
    List<SizedIngredient> materials();

    /** {@code count} of what's in the tag {@code tag}. */
    static SizedIngredient some(String tag, int count) {
        return SizedIngredient.of(TagKey.create(Registries.ITEM, ResourceLocation.parse(tag)), count);
    }

    /** "Aluminum Twin-Spoke Rim", or "GRIPPY Tire", for one with that on its side. */
    Component displayName();

    /** {@code plain}, one of the two parts there are for this, made to this design. */
    CustomPart on(CustomPart plain);

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    static WheelDesign of(String code) {
        if (code.length() < 2 || code.length() > 128) {
            return null;
        }
        try {
            byte[] bytes = Base64.getUrlDecoder().decode(code.substring(1));
            return switch (code.charAt(0)) {
                case 'r' -> RimDesign.of(bytes);
                case 't' -> TireDesign.of(bytes);
                default -> null;
            };
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** A code to give somebody else, which says if a letter of it's gone missing on the way. */
    default String share() {
        String code = code().substring(1);
        return (this instanceof RimDesign ? RIM_MARK : TIRE_MARK) + code + "-" + check(code);
    }

    /** What a code somebody's been given is of, or null if it isn't right. */
    @Nullable
    static WheelDesign shared(String text) {
        String code = text.strip();
        boolean rim = code.startsWith(RIM_MARK);
        if (!rim && !code.startsWith(TIRE_MARK) || code.length() < RIM_MARK.length() + 6) {
            return null;
        }
        String check = code.substring(code.length() - 5);
        String middle = code.substring(RIM_MARK.length(), code.length() - 5);
        return check.equals("-" + check(middle)) ? of((rim ? "r" : "t") + middle) : null;
    }

    private static String check(String code) {
        CRC32 sum = new CRC32();
        sum.update(code.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return String.format(java.util.Locale.ROOT, "%04X", sum.getValue() & 0xFFFF);
    }

    /** Codes that have been worked out already. */
    final class Codes {
        private static final Map<WheelDesign, String> OF = new ConcurrentHashMap<>();

        private Codes() {
        }
    }
}
