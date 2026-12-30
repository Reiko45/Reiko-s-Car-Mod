package com.reiko.cars.paint;

import com.reiko.cars.registry.ModDataComponents;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import org.jetbrains.annotations.Nullable;

/**
 * A paint: its color, its {@link PaintFinish} and, for the finishes that turn to another, its second color, all in one number. The
 * color is the lowest 24 bits, as red, green and blue; the finish is the four over those, and the second color, as a dye, the top
 * four. So a plain color is a paint too, in the standard finish, and a paint can be kept and sent wherever a color always was.
 */
public final class Paint {
    private static final int RGB = 0xFFFFFF;

    private Paint() {
    }

    /** {@code second} is the finish's usual one if it's null, and is left out if the finish has none. */
    public static int of(int rgb, PaintFinish finish, @Nullable DyeColor second) {
        int other = !finish.hasSecond() ? 0 : (second == null ? finish.second : second).getId();
        return other << 28 | finish.ordinal() << 24 | rgb & RGB;
    }

    /** Metal that a part's plated in: {@code quality}, 0 to 1, goes where a paint's second color would. */
    public static int metal(int rgb, PaintFinish finish, float quality) {
        return Math.round(Math.clamp(quality, 0.0F, 1.0F) * 15.0F) << 28 | finish.ordinal() << 24 | rgb & RGB;
    }

    /** How good the plating is, 0 to 1. */
    public static float quality(int paint) {
        return (paint >>> 28) / 15.0F;
    }

    /** Its color on its own. */
    public static int rgb(int paint) {
        return paint & RGB;
    }

    public static PaintFinish finish(int paint) {
        int finish = paint >> 24 & 15;
        return finish < PaintFinish.ALL.size() ? PaintFinish.ALL.get(finish) : PaintFinish.STANDARD;
    }

    /** The color it turns to, or null if it only has the one. */
    @Nullable
    public static DyeColor second(int paint) {
        return finish(paint).hasSecond() ? DyeColor.byId(paint >>> 28) : null;
    }

    /** {@code paint} with nothing in it that means nothing: whatever comes from a save or another player goes through this. (Plating isn't paint, nor is what a part's woven of.) */
    public static int tidy(int paint) {
        PaintFinish finish = finish(paint);
        return finish.isPaint() ? of(paint, finish, second(paint)) : rgb(paint);
    }

    /** The same finish in another color: what a dye does to it. */
    public static int recolored(int paint, int rgb) {
        return paint & ~RGB | rgb & RGB;
    }

    /** Its finish and second color, without the color: 0 for a standard one. */
    public static int coat(int paint) {
        return tidy(paint) & ~RGB;
    }

    /** What a dye's color is as paint. */
    public static int rgb(DyeColor dye) {
        return dye.getTextureDiffuseColor() & RGB;
    }

    /** The dye that comes nearest to {@code rgb}: the one it's mixed from. */
    public static DyeColor nearest(int rgb) {
        DyeColor best = DyeColor.WHITE;
        double near = Double.MAX_VALUE;
        for (DyeColor dye : DyeColor.values()) {
            double away = apart(rgb, dye.getTextureDiffuseColor());
            if (away < near) {
                near = away;
                best = dye;
            }
        }
        return best;
    }

    /** How different two colors look: a weighted distance between them, which is near enough to how the eye has it. */
    private static double apart(int a, int b) {
        double red = ((a >> 16 & 255) + (b >> 16 & 255)) / 2.0;
        double r = (a >> 16 & 255) - (b >> 16 & 255);
        double g = (a >> 8 & 255) - (b >> 8 & 255);
        double blue = (a & 255) - (b & 255);
        return (2.0 + red / 256.0) * r * r + 4.0 * g * g + (2.0 + (255.0 - red) / 256.0) * blue * blue;
    }

    // ---- on items ----

    /** The paint on {@code stack}, a car or a part of one; {@code plain} if it has none of its own. */
    public static int on(ItemStack stack, int plain) {
        DyedItemColor dyed = stack.get(DataComponents.DYED_COLOR);
        return tidy(stack.getOrDefault(ModDataComponents.PAINT_COAT.get(), 0) | rgb(dyed == null ? plain : dyed.rgb()));
    }

    /** Paints {@code stack}. Its color goes where the game keeps a dyed item's, so that dyes still work on it, and its finish beside that. */
    public static void put(ItemStack stack, int paint) {
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb(paint), false));
        if (coat(paint) == 0) {
            stack.remove(ModDataComponents.PAINT_COAT.get());
        } else {
            stack.set(ModDataComponents.PAINT_COAT.get(), coat(paint));
        }
    }

    /** What to call its finish: "Chrome", or "Pearl (Pink)" for one with a second color. */
    public static Component describe(int paint) {
        MutableComponent name = finish(paint).displayName().copy();
        DyeColor second = second(paint);
        return second == null ? name : name.append(CommonComponents.SPACE).append(Component.translatable("paint.reikocars.second",
                Component.translatable("color.minecraft." + second.getName())));
    }

    /** A paint in a line of text: a dab of its color, and its finish. */
    public static Component swatch(int paint) {
        return Component.literal("\u2588\u2588 ").withColor(rgb(paint)).append(describe(paint).copy().withStyle(ChatFormatting.GRAY))
                .append(Component.literal(" " + hex(paint)).withStyle(ChatFormatting.DARK_GRAY));
    }

    public static String hex(int paint) {
        return String.format(Locale.ROOT, "#%06X", rgb(paint));
    }

    /** Adds {@code stack}'s finish to its tooltip, if it has one that's worth telling. */
    public static void addTo(List<Component> tooltip, ItemStack stack) {
        if (stack.has(ModDataComponents.PAINT_COAT.get())) {
            tooltip.add(swatch(on(stack, 0)));
        }
    }
}
