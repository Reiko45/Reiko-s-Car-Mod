package com.reiko.cars.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * How far gone a part (or a frame) that's been left out in the weather is, from 0, clean, to 3, rotten. New parts never rust: only
 * what's come off a wreck (see {@link Wrecks}) has any. A Wire Brush takes it off a level at a time.
 *
 * <p>Rust makes a part do its job worse, seizes its bolts and keeps paint from sticking to it; a rotten one can crumble when it's
 * taken off. What isn't metal gets grimy instead, which looks bad and does no harm.
 */
public final class Rust {
    public static final int CLEAN = 0;
    public static final int SPOTTED = 1;
    public static final int RUSTY = 2;
    public static final int ROTTEN = 3;

    /** Strokes of the brush to take a level off. */
    public static final int STROKES = 3;
    private static final String[] NAMES = {"clean", "spotted", "rusty", "rotten"};
    /** How well a part does its job at each level, against a clean one. */
    private static final float[] QUALITY = {1.0F, 0.96F, 0.9F, 0.8F};
    private static final double[] WORTH = {1.0, 0.8, 0.6, 0.35};

    private Rust() {
    }

    /** Somebody brushing something: which part of it the brush was last on, and how many strokes that's had since it last lost any rust. */
    static final class Brushing {
        private int at = -2;
        private int strokes;

        /** One stroke on what's in {@code slot} (null for what it's all built on): true if that took a level of rust off. */
        boolean stroke(@Nullable PartSlot slot) {
            int on = slot == null ? -1 : slot.ordinal();
            strokes = on == at ? strokes + 1 : 1;
            at = on;
            if (strokes < STROKES) {
                return false;
            }
            strokes = 0;
            return true;
        }
    }

    public static int clamp(int rust) {
        return Mth.clamp(rust, CLEAN, ROTTEN);
    }

    static float quality(int rust) {
        return QUALITY[clamp(rust)];
    }

    /** What a part's worth at each level, against a clean one. */
    static double worth(int rust) {
        return WORTH[clamp(rust)];
    }

    /** The chance that a bolt doesn't budge when it's turned. */
    static float seized(int rust) {
        return rust >= RUSTY ? 0.22F * (rust - 1) : 0.0F;
    }

    /** The chance that a metal part crumbles when it's taken off. */
    static float crumbles(int rust) {
        return rust >= ROTTEN ? 0.25F : 0.0F;
    }

    /** "Rusty", or "Stained" for a part that isn't metal ({@code part} is null for a frame). */
    public static Component describe(@Nullable PartKind part, int rust) {
        String how = part == null || part.isMetal() ? "rust" : "grime";
        return Component.translatable(how + ".reikocars." + NAMES[clamp(rust)]).withStyle(style(rust));
    }

    public static ChatFormatting style(int rust) {
        return switch (clamp(rust)) {
            case SPOTTED -> ChatFormatting.YELLOW;
            case RUSTY -> ChatFormatting.GOLD;
            case ROTTEN -> ChatFormatting.RED;
            default -> ChatFormatting.GREEN;
        };
    }

    /** What a rusty part's icon is tinted (RGB, to multiply by). */
    public static int tint(int rust) {
        return switch (clamp(rust)) {
            case SPOTTED -> 0xEBD9C6;
            case RUSTY -> 0xD3A681;
            case ROTTEN -> 0xB07A55;
            default -> 0xFFFFFF;
        };
    }
}
