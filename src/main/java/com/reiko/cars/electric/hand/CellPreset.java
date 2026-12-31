package com.reiko.cars.electric.hand;

import com.reiko.cars.electric.hand.CellDesign.Form;
import com.reiko.cars.electric.hand.CellDesign.Minus;
import com.reiko.cars.electric.hand.CellDesign.Plus;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Battery modules to start from. */
public enum CellPreset {
    /** Little round ones, a lot of them: what's in most electric cars. */
    EVERYDAY(CellDesign.PLAIN),
    /** It'll see the car out. */
    OLD_FAITHFUL(new CellDesign(Plus.IRON, Minus.GRAPHITE, Form.BRICKS, 30, 9, 8, 4)),
    /** As far as it goes, at whatever speed that takes. */
    LONG_WAY_ROUND(new CellDesign(Plus.LAPIS, Minus.CRYSTAL, Form.POUCHES, 18, 17, 6, 3)),
    SHORT_FUSE(new CellDesign(Plus.BLAZE, Minus.SILICON, Form.POUCHES, 14, 4, 18, 9)),
    COFFEE_BREAK(new CellDesign(Plus.IRON, Minus.SILICON, Form.CYLINDERS, 18, 5, 18, 5)),
    PACK_MULE(new CellDesign(Plus.NICKEL, Minus.SILICON, Form.BRICKS, 26, 12, 10, 6));

    public final CellDesign design;

    CellPreset(CellDesign design) {
        this.design = design;
    }

    public Component displayName() {
        return Component.translatable("electric.reikocars.preset." + name().toLowerCase(Locale.ROOT));
    }

    /** Which one {@code design} is, or null. */
    @Nullable
    public static CellPreset of(HandDesign design) {
        return Arrays.stream(values()).filter(preset -> preset.design.equals(design)).findFirst().orElse(null);
    }
}
