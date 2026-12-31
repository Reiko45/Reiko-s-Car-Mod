package com.reiko.cars.electric.hand;

import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/** The two benches electric things are made by hand at. */
public enum HandBench implements StringRepresentable {
    /** Coils, and the rotors that go round in them. */
    WINDING("winding_bench", HandDesign.COILS, "RKQ1-"),
    /** Batteries. */
    CELL("cell_bench", HandDesign.CELLS, "RKX1-");

    public final String id;
    /** What a design's code starts with, and what one to share does. */
    public final String letter;
    public final String mark;

    HandBench(String id, String letter, String mark) {
        this.id = id;
        this.letter = letter;
        this.mark = mark;
    }

    public Component displayName() {
        return Component.translatable("block.reikocars." + id);
    }

    /** What's on its screen till somebody's drawn something up. */
    public HandDesign first() {
        return this == WINDING ? CoilPreset.STREET.design : CellPreset.EVERYDAY.design;
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
