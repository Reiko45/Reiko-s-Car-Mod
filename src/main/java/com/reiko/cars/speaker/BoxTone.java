package com.reiko.cars.speaker;

/**
 * What a box does to the bass that's played through it, for {@link com.reiko.cars.sound.Amplified} to do the same: how it's tuned, how much wind there is in its port, and how
 * much it rattles, those two 0 to 1. (No Minecraft in here.)
 */
public record BoxTone(BoxTuning tuning, float chuffs, float buzzes) {
}
