package com.reiko.cars.electric.hand;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartDesign;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.glass.ShareCode;
import io.netty.buffer.ByteBuf;
import java.util.Base64;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.Nullable;

/**
 * What somebody's drawn up at a Winding Bench or a Cell Bench: the coils of an electric motor ({@link StatorDesign}), its rotor ({@link RotorDesign}), or a battery module
 * ({@link CellDesign}). Each is a handful of numbers, a byte apiece, and what they come to is worked out from those.
 */
public sealed interface HandDesign extends PartDesign permits StatorDesign, RotorDesign, CellDesign {
    Codec<HandDesign> CODEC = Codec.STRING.comapFlatMap(code -> {
        HandDesign design = of(code);
        return design == null ? DataResult.error(() -> "Nothing anybody's wound or rolled: " + code) : DataResult.success(design);
    }, HandDesign::code);

    StreamCodec<ByteBuf, HandDesign> STREAM_CODEC = ByteBufCodecs.stringUtf8(32).map(code -> {
        HandDesign design = of(code);
        return design == null ? CellDesign.PLAIN : design;
    }, HandDesign::code);

    /** What codes start with: the letter for a part, and the mark on one to share. */
    String COILS = "q";
    String CELLS = "x";

    /** Where it's made. */
    HandBench bench();

    /** Whether it can be made at all: there's only so much room for wire. */
    boolean isSound();

    /** Making one, from the start. */
    HandWork work();

    /** How many can be made in one go. */
    default int most() {
        return 1;
    }

    /** What its numbers are, a byte each. */
    int[] numbers();

    /** The letter after the first in its code, that says what it is of. */
    char sort();

    default CustomPart made() {
        return CustomParts.get(part()).with(this);
    }

    @Override
    default String code() {
        int[] numbers = numbers();
        byte[] bytes = new byte[numbers.length];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) numbers[i];
        }
        return bench().letter + sort() + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** A code to give somebody else. */
    default String share() {
        return ShareCode.of(bench().mark, code().substring(1));
    }

    /** The design {@code code} is of, or null if it isn't one. */
    @Nullable
    static HandDesign of(String code) {
        if (code.length() < 4 || code.length() > 24) {
            return null;
        }
        byte[] bytes;
        try {
            bytes = Base64.getUrlDecoder().decode(code.substring(2));
        } catch (IllegalArgumentException e) {
            return null;
        }
        int[] numbers = new int[bytes.length];
        for (int i = 0; i < bytes.length; i++) {
            numbers[i] = bytes[i] & 255;
        }
        HandDesign design = switch (code.substring(0, 2)) {
            case "qs" -> StatorDesign.read(numbers);
            case "qr" -> RotorDesign.read(numbers);
            case "xc" -> CellDesign.read(numbers);
            default -> null;
        };
        return design != null && design.code().equals(code) ? design : null; // (nothing that isn't written like that)
    }

    /** What a code somebody's been given is of, for something made at {@code bench}; or null if it isn't right. */
    @Nullable
    static HandDesign shared(HandBench bench, String text) {
        String code = ShareCode.read(bench.mark, text);
        return code == null ? null : of(bench.letter + code);
    }

    /** What {@code which} is called, out of all there are to pick. */
    static Component word(String what, Enum<?> which) {
        return Component.translatable("electric.reikocars." + what + "." + which.name().toLowerCase(Locale.ROOT));
    }

    /** Whether {@code numbers} says one of each of {@code of}, which are so many. */
    static boolean within(int[] numbers, int... of) {
        if (numbers.length != of.length) {
            return false;
        }
        for (int i = 0; i < of.length; i++) {
            if (numbers[i] >= of[i]) {
                return false;
            }
        }
        return true;
    }

    /** Whether everything in {@code build} that can be made at one of the benches was: its motor's coils and its rotor, and every module in its pack. */
    static boolean isAllOf(Build build) {
        Fitted motor = build.get(PartSlot.ENGINE);
        CustomPart pack = build.part(PartSlot.FUEL_TANK);
        return motor != null && pack != null && pack.stat("modules") > 0.0F && motor.inside().has(PartSlot.STATOR, StatorDesign.PART) && motor.inside().has(PartSlot.ROTOR, RotorDesign.PART)
                && PartSlot.MODULES.stream().anyMatch(build::has) && PartSlot.MODULES.stream().allMatch(slot -> !build.has(slot) || build.has(slot, CellDesign.PART));
    }

    static float round(float value, float to) {
        return Math.round(value / to) * to;
    }
}
