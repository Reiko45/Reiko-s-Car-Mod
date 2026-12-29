package com.reiko.cars.weather;

/**
 * What the sky's throwing at one place, beyond the rain and snow the game has of its own: only another mod's weather has any of it (see
 * {@link Outside}). All of it's from 0, none, to 1 for about as bad as it gets, or a little over.
 *
 * @param thunder how much of a thunderstorm it is
 * @param fog     how thick the air is, with fog, snow or dust
 * @param wind    how hard it blows: 1 is a hurricane
 * @param from    the way it's blowing toward, in radians round from +X to +Z
 * @param hail    hailstones
 * @param sleet   freezing rain, which sets on whatever it lands on
 * @param grit    sand and dust in the wind
 * @param ash     a volcano's
 */
public record Sky(float thunder, float fog, float wind, float from, float hail, float sleet, float grit, float ash) {
    /** Whether it's a thunderstorm, as far as the road and the wipers go. */
    public boolean isStorm() {
        return thunder > 0.25F;
    }

    /** Whether it's too thick to see far through, and drivers want their lights on. */
    public boolean isMurky() {
        return fog > 0.45F || grit > 0.4F || ash > 0.3F;
    }
}
