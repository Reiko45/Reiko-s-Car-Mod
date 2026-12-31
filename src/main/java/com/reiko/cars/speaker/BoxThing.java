package com.reiko.cars.speaker;

import com.reiko.cars.wheels.WheelLetters;
import net.minecraft.util.Mth;

/**
 * Something that's on the front of a speaker box (or on top, if that's where its speakers look). {@code x} and {@code y} are its middle, in centimeters: how far right of
 * the front's middle, to whoever's looking at it, and how far up from the bottom of it.
 */
public record BoxThing(Kind kind, int x, int y) {
    public enum Kind {
        CONE, PORT, TWEETER, LETTERS;

        public boolean isRound(BoxDesign design) {
            return this == CONE || this == TWEETER || this == PORT && !design.is(BoxChoice.SLOT);
        }
    }

    /** How far out and up from its middle it goes on {@code design}, frame and all. */
    public float[] half(BoxDesign design) {
        return half(design, kind);
    }

    public static float[] half(BoxDesign design, Kind kind) {
        return switch (kind) {
            case CONE -> new float[] {Woofer.across(design.get(BoxChoice.SIZE)) / 2.0F, Woofer.across(design.get(BoxChoice.SIZE)) / 2.0F};
            case TWEETER -> new float[] {TWEETER, TWEETER};
            case PORT -> new float[] {design.portWide() / 2.0F + LIP, design.portTall() / 2.0F + LIP};
            case LETTERS -> new float[] {(lettersWide(design) + 0.48F) * plate(design) / 2.0F, 1.4F * plate(design) / 2.0F};
        };
    }

    /** How tall letters are on {@code design}, in centimeters: an eighth of its front, but never more than half as wide as that. */
    static float plate(BoxDesign design) {
        return Mth.clamp(Math.min(design.faceHigh() / 8.0F, design.across() * 0.5F / lettersWide(design)), 4.0F, 11.0F);
    }

    /** How many times as wide as they're tall. */
    private static float lettersWide(BoxDesign design) {
        return (float) Math.max(1, WheelLetters.width(design.letters())) / WheelLetters.HEIGHT;
    }

    /** How big a little speaker is, from its middle out; and how much a port's edge is rolled over. */
    private static final float TWEETER = 4.6F;
    static final float LIP = 1.0F;

    /** How much room there is between this and {@code other}, in centimeters: less than none if they're over each other. */
    float apart(BoxDesign design, BoxThing other) {
        return apart(half(design), kind.isRound(design), other.x - x, other.y - y, other.half(design), other.kind.isRound(design));
    }

    static float apart(float[] a, boolean roundA, float dx, float dy, float[] b, boolean roundB) {
        dx = Math.abs(dx);
        dy = Math.abs(dy);
        if (roundA && roundB) {
            return (float) Math.hypot(dx, dy) - a[0] - b[0];
        }
        // (What's square is as far out as its sides; what's round, as its middle, less how big it is.)
        float outX = dx - (roundA ? 0.0F : a[0]) - (roundB ? 0.0F : b[0]);
        float outY = dy - (roundA ? 0.0F : a[1]) - (roundB ? 0.0F : b[1]);
        float round = (roundA ? a[0] : 0.0F) + (roundB ? b[0] : 0.0F);
        return (outX > 0.0F && outY > 0.0F ? (float) Math.hypot(outX, outY) : Math.max(outX, outY)) - round;
    }

    /** How far it is inside the edge of a front that's {@code half} as wide as this either side, and {@code high}. */
    static float inside(float[] a, float x, float y, float half, float high) {
        return Math.min(Math.min(half - Math.abs(x) - a[0], y - a[1]), high - y - a[1]);
    }

    BoxThing at(int x, int y) {
        return new BoxThing(kind, x, y);
    }
}
