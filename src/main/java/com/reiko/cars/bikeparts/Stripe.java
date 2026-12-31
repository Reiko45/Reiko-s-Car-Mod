package com.reiko.cars.bikeparts;

/** What a second color's put on a fairing or a tail as. */
public enum Stripe {
    /** Nothing; one wide one down the middle; two; one along each side; all that's low down; the front of it; and a band of checkers along each side. */
    NONE, MIDDLE, PAIR, FLASH, BELOW, NOSE, CHECKERS;

    /**
     * Whether it's there.
     *
     * @param x how far out from the middle, in pixels
     * @param up how far up it is from its low edge to its top one, 0 to 1
     * @param along how far back it is, 0 to 1, and {@code far} the same in pixels
     */
    boolean is(float x, float up, float along, float far) {
        return switch (this) {
            case NONE -> false;
            case MIDDLE -> x < 0.95F;
            case PAIR -> x > 0.45F && x < 1.3F;
            case FLASH -> up > 0.52F - 0.2F * along && up < 0.78F - 0.36F * along + 0.05F;
            case BELOW -> up < 0.42F + 0.1F * (float) Math.sin(along * 5.0F);
            case NOSE -> along < 0.16F + 0.1F * up;
            case CHECKERS -> up > 0.36F && up < 0.64F && Math.floorMod((int) Math.floor(far / 0.8F) + (int) Math.floor(up / 0.14F), 2) == 0;
        };
    }
}
