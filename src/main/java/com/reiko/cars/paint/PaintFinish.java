package com.reiko.cars.paint;

import com.reiko.cars.ReikoCars;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;

/**
 * How paint looks once it's dry, besides its color. {@link #STANDARD} is what a dye rubbed on by hand gives, and what cars come in from
 * the factory; the rest are sprayed on at a Paint Booth, each with something of its own mixed in (see {@link #ingredient}).
 *
 * <p>Saved by its place in this list, in every paint there is (see {@link Paint}): new ones go at the end, and there's room for 16.
 */
public enum PaintFinish {
    STANDARD(0, 0.0, null),
    /** A thick clear coat, that mirrors the sky. */
    GLOSS(1, 0.5, null),
    /** Flat, with no shine at all. */
    MATTE(1, 0.5, null),
    /** Fine metal in it: bright where it faces you, dark where it turns away. */
    METALLIC(2, 1.0, null),
    /** Big flakes that glitter. */
    FLAKE(2, 1.0, null),
    /** See-through color over silver: deep, and darker at the edges. */
    CANDY(2, 1.25, null),
    /** A second color lies over it like a sheen, where it turns away. */
    PEARL(1, 1.25, DyeColor.WHITE),
    /** A mirror, in any color. */
    CHROME(2, 2.0, null),
    /** Turns from one color to another as you walk round it. */
    SHIFT(2, 2.5, DyeColor.PURPLE),
    // Not paint at all, but metal: what a part's been plated in (see {@link com.reiko.cars.plating.Plating}). A mirror, and one that's been
    // dulled on purpose. In place of a second color, how good it is.
    PLATED(0, 0.0, null),
    SATIN(0, 0.0, null),
    // Nor's this: clear resin over the weave of what a part's made of (see {@link com.reiko.cars.composite.Composite}), shiny or dull. How good that is goes in
    // the same place.
    WOVEN(0, 0.0, null),
    WOVEN_SATIN(0, 0.0, null);

    public static final List<PaintFinish> ALL = List.of(values());
    /** Those that can be sprayed on. */
    public static final List<PaintFinish> SPRAYED = ALL.stream().filter(PaintFinish::isPaint).toList();

    /** How many of its {@link #ingredient} go in a pot. */
    public final int amount;
    /** What it adds to the worth of a part that has it, in dollars. */
    public final double value;
    /** The second color it has if nobody picks one, or null if it has only the one. */
    @org.jetbrains.annotations.Nullable
    public final DyeColor second;
    /** What's mixed into the paint for it: anything with this tag. ({@link #STANDARD} takes nothing.) */
    public final TagKey<Item> ingredient;

    PaintFinish(int amount, double value, @org.jetbrains.annotations.Nullable DyeColor second) {
        this.amount = amount;
        this.value = value;
        this.second = second;
        this.ingredient = TagKey.create(Registries.ITEM, ReikoCars.id("paint/" + id()));
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Whether it's plating, which comes out of a tank and not out of a spray gun. */
    public boolean isMetal() {
        return this == PLATED || this == SATIN;
    }

    /** Whether it's the weave of a part's own cloth, under clear resin. */
    public boolean isWoven() {
        return this == WOVEN || this == WOVEN_SATIN;
    }

    /** Whether it's what comes out of a spray gun, or a pot of dye. */
    public boolean isPaint() {
        return !isMetal() && !isWoven();
    }

    /** Whether it's dull on purpose, so that there's nothing to polish. */
    public boolean isDull() {
        return this == MATTE || this == WOVEN_SATIN;
    }

    /** Whether it has a second color to turn to. */
    public boolean hasSecond() {
        return second != null;
    }

    public Component displayName() {
        return Component.translatable("paint.reikocars." + id());
    }

    /** A line on what it looks like. */
    public Component about() {
        return Component.translatable("paint.reikocars." + id() + ".about");
    }
}
