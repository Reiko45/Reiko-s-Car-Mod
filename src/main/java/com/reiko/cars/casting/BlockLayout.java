package com.reiko.cars.casting;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * How the cylinders of an engine that somebody casts can be set out: how many, and whether they're in a row, in a V or lying flat. The first fifteen are for cars, and
 * the rest for motorcycles, which have theirs across the frame.
 *
 * <p>Each is drawn at one size, whose bore and stroke these are; anything else is a {@link Stretch} of that. How fast its pistons go when it's at its best (in meters a
 * second), and what it makes for each liter and each thousand revs, are out of the engines of the same sort that come in one piece.
 */
public enum BlockLayout {
    I2(Sort.INLINE, 2, 86, 86, 17.0F, 12.0F, false),
    I3(Sort.INLINE, 3, 72, 82, 15.3F, 13.4F, false, 84, 92, 11.6F, 16.0F),
    I4(Sort.INLINE, 4, 86, 86, 17.8F, 11.7F, false, 92, 94, 11.9F, 16.3F),
    I5(Sort.INLINE, 5, 86, 88, 17.8F, 12.8F, false, 84, 92, 12.0F, 16.5F),
    I6(Sort.INLINE, 6, 87, 90, 18.0F, 14.3F, false, 107, 124, 12.4F, 16.7F),
    /** (With a crank that long, it doesn't do to hurry.) */
    I8(Sort.INLINE, 8, 84, 92, 15.5F, 12.8F, false),
    V4(Sort.VEE, 4, 90, 80, 17.5F, 12.6F, false),
    V6(Sort.VEE, 6, 86, 86, 17.8F, 13.2F, false, 84, 90, 12.6F, 16.8F),
    V8(Sort.VEE, 8, 100, 80, 14.9F, 12.7F, false, 95, 90, 12.6F, 17.2F),
    V10(Sort.VEE, 10, 92, 84, 20.0F, 13.5F, false, 90, 92, 12.6F, 17.0F),
    V12(Sort.VEE, 12, 89, 80, 20.3F, 13.4F, false, 84, 90, 13.0F, 17.0F),
    V16(Sort.VEE, 16, 84, 76, 17.5F, 13.0F, false),
    FLAT2(Sort.FLAT, 2, 88, 74, 13.5F, 11.4F, true),
    FLAT4(Sort.FLAT, 4, 85, 70, 11.7F, 11.6F, true),
    FLAT6(Sort.FLAT, 6, 90, 74, 18.5F, 13.8F, false),
    THUMPER(Sort.BIKE, 1, 100, 83, 18.3F, 11.2F, true),
    PARALLEL_TWIN(Sort.BIKE, 2, 82, 71, 16.6F, 12.2F, true),
    VTWIN(Sort.BIKE, 2, 89, 96, 16.6F, 11.2F, true),
    TRIPLE(Sort.BIKE, 3, 78, 56, 17.5F, 14.9F, false),
    INLINE_FOUR(Sort.BIKE, 4, 76, 55, 22.4F, 14.1F, false);

    /** How they're set out. */
    public enum Sort {
        INLINE, VEE, FLAT, BIKE;

        public Component displayName() {
            return Component.translatable("casting.reikocars.sort." + name().toLowerCase(Locale.ROOT));
        }

        public List<BlockLayout> layouts() {
            return Arrays.stream(BlockLayout.values()).filter(layout -> layout.sort == this).toList();
        }
    }

    public final Sort sort;
    public final int cylinders;
    /** Whether there's only air to cool it. */
    public final boolean air;
    private final int bore;
    private final int stroke;
    private final float speed;
    private final float makes;
    /** The same for a diesel; 0 for one that isn't made as one. */
    private final int dieselBore;
    private final int dieselStroke;
    private final float dieselSpeed;
    private final float dieselMakes;

    BlockLayout(Sort sort, int cylinders, int bore, int stroke, float speed, float makes, boolean air) {
        this(sort, cylinders, bore, stroke, speed, makes, air, 0, 0, 0.0F, 0.0F);
    }

    BlockLayout(Sort sort, int cylinders, int bore, int stroke, float speed, float makes, boolean air, int dieselBore, int dieselStroke, float dieselSpeed, float dieselMakes) {
        this.sort = sort;
        this.cylinders = cylinders;
        this.bore = bore;
        this.stroke = stroke;
        this.speed = speed;
        this.makes = makes;
        this.air = air;
        this.dieselBore = dieselBore;
        this.dieselStroke = dieselStroke;
        this.dieselSpeed = dieselSpeed;
        this.dieselMakes = dieselMakes;
    }

    /** Whether there's a mold for a diesel like it: thicker, and taller. */
    public boolean hasDiesel() {
        return dieselBore > 0;
    }

    public boolean isBike() {
        return sort == Sort.BIKE;
    }

    /** What engines like it are called among the parts: "v8", "diesel_i4", "thumper". */
    public String family(boolean diesel) {
        return (diesel ? "diesel_" : "") + name().toLowerCase(Locale.ROOT);
    }

    /** Which one engines called {@code family} are like, or null for a sort that nobody casts. */
    @Nullable
    public static BlockLayout of(String family) {
        boolean diesel = family.startsWith("diesel_");
        return Arrays.stream(values()).filter(layout -> (!diesel || layout.hasDiesel()) && layout.family(diesel).equals(family)).findFirst().orElse(null);
    }

    /** "Straight-Six", "Diesel V8". */
    public static Component familyName(String family) {
        BlockLayout layout = of(family);
        return layout == null ? Component.literal(family) : layout.displayName(family.startsWith("diesel_"));
    }

    public Component displayName(boolean diesel) {
        Component name = Component.translatable("casting.reikocars.layout." + name().toLowerCase(Locale.ROOT));
        return diesel ? Component.translatable("casting.reikocars.diesel_of", name) : name;
    }

    /** The bore and the stroke it's drawn with, in millimeters. */
    public int bore(boolean diesel) {
        return diesel ? dieselBore : bore;
    }

    public int stroke(boolean diesel) {
        return diesel ? dieselStroke : stroke;
    }

    /** The narrowest and the widest its cylinders can be, and how far its pistons can go: a mold only stretches so far. */
    public int narrowest(boolean diesel) {
        return Math.round(bore(diesel) * (isBike() ? 0.8F : 0.72F));
    }

    public int widest(boolean diesel) {
        return Math.round(bore(diesel) * (isBike() ? 1.2F : 1.3F));
    }

    public int shortest(boolean diesel) {
        return Math.round(stroke(diesel) * (isBike() ? 0.75F : 0.7F));
    }

    public int longest(boolean diesel) {
        return Math.round(stroke(diesel) * (isBike() ? 1.3F : 1.4F));
    }

    float speed(boolean diesel) {
        return diesel ? dieselSpeed : speed;
    }

    float makes(boolean diesel) {
        return diesel ? dieselMakes : makes;
    }
}
