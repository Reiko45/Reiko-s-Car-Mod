package com.reiko.cars.glass;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

/** Something that's drawn up at one of the two benches: a pair of lights, or a pane of glass. */
public interface GlassDesign {
    Outline outline();

    /** How many times as wide as it's tall. */
    float aspect();

    /** All there is to it, in letters and numbers; and a code to give somebody else. */
    String code();

    String share();

    List<SizedIngredient> materials();

    /** Whether it can be made at all. */
    boolean isWhole();

    Component displayName();
}
