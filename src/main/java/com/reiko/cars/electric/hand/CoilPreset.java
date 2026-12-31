package com.reiko.cars.electric.hand;

import com.reiko.cars.electric.hand.RotorDesign.Magnets;
import com.reiko.cars.electric.hand.RotorDesign.Sleeve;
import com.reiko.cars.electric.hand.StatorDesign.Metal;
import com.reiko.cars.electric.hand.StatorDesign.Wire;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Coils and rotors to start from. */
public enum CoilPreset {
    /** What there is in most motors. */
    STREET(StatorDesign.PLAIN),
    /** Bars, with no room wasted. */
    SQUARE_DEAL(new StatorDesign(2, 8, 31, Wire.FLAT, Metal.COPPER, false)),
    /** Teeth all the way round, and a lot of thin wire. */
    STUMP_PULLER(new StatorDesign(4, 11, 14, Wire.ROUND, Metal.COPPER, false)),
    SCREAMER(new StatorDesign(0, 10, 38, Wire.ROUND, Metal.COPPER, true)),
    FEATHERWEIGHT(new StatorDesign(1, 13, 28, Wire.FLAT, Metal.ALUMINUM, false)),
    GILDED(new StatorDesign(2, 9, 29, Wire.FLAT, Metal.GOLD, false)),
    EVERY_OTHER(RotorDesign.PLAIN),
    /** No magnets at all. */
    BIRD_CAGE(new RotorDesign(Magnets.CAGE, 0, 8, 5, Sleeve.NONE)),
    FRIDGE_DOOR(new RotorDesign(Magnets.PLAIN, 2, 7, 7, Sleeve.NONE)),
    WHIRLWIND(new RotorDesign(Magnets.STRONG, 0, 6, 8, Sleeve.CARBON)),
    HOLD_TIGHT(new RotorDesign(Magnets.STRONG, 3, 10, 6, Sleeve.CARBON)),
    BEAR_HUG(new RotorDesign(Magnets.LODESTONE, 4, 12, 6, Sleeve.STEEL));

    public final HandDesign design;

    CoilPreset(HandDesign design) {
        this.design = design;
    }

    public Component displayName() {
        return Component.translatable("electric.reikocars.preset." + name().toLowerCase(Locale.ROOT));
    }

    /** The ones for the same part as {@code design}. */
    public static List<CoilPreset> like(HandDesign design) {
        return Arrays.stream(values()).filter(preset -> preset.design.part().equals(design.part())).toList();
    }

    /** Which one {@code design} is, or null. */
    @Nullable
    public static CoilPreset of(HandDesign design) {
        return Arrays.stream(values()).filter(preset -> preset.design.equals(design)).findFirst().orElse(null);
    }
}
