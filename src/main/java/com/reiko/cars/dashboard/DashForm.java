package com.reiko.cars.dashboard;

import java.util.Arrays;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Outlines to start a dashboard from: how far down the board its top and its bottom are, at each of the {@link DashDesign#HANDLES} places they go through. */
public enum DashForm {
    STRAIGHT("18 18 18 18 18 18 18 18 18 18 18 18 18 18 18 18 18", "58 58 58 58 58 58 58 58 58 58 58 58 58 58 58 58 58"),
    /** With a hood over what's in front of the driver. */
    HOODED("18 18 9 5 5 9 18 18 18 18 18 18 18 18 18 18 18", "56 56 56 56 56 56 56 58 58 58 56 56 56 56 56 56 56"),
    /** With one for everybody. */
    TWIN("18 18 8 4 4 8 18 20 20 20 18 8 4 4 8 18 18", "56 56 56 56 56 56 56 58 58 58 56 56 56 56 56 56 56"),
    /** With a middle that goes all the way down. */
    STACK("18 18 12 9 9 12 16 14 14 14 16 18 18 18 18 18 18", "50 50 50 50 50 52 62 64 64 64 62 52 50 50 50 50 50"),
    /** Up over the gauges, and lower and lower from there to the other door. */
    SWOOP("20 14 8 5 4 5 7 10 13 15 17 18 19 20 21 22 23", "58 58 58 57 56 55 55 55 55 54 54 53 53 52 52 52 52"),
    WAVE("18 13 9 8 10 14 18 21 22 21 18 14 10 8 9 13 18", "56 55 54 54 55 57 59 60 60 60 59 57 55 54 54 55 56"),
    /** Hardly there at all. */
    SLIM("18 18 18 18 18 18 18 18 18 18 18 18 18 18 18 18 18", "40 40 42 44 44 42 40 40 40 40 40 40 40 40 40 40 40"),
    /** All of it before the driver, and next to nothing for anybody else. */
    COCKPIT("14 9 5 3 3 5 9 13 18 24 28 30 30 30 30 30 30", "60 60 60 60 60 60 62 62 60 56 54 54 54 54 54 54 54"),
    /** Straight up on both sides of the middle, like an old truck's. */
    BLOCKY("18 18 10 10 10 10 18 18 18 18 18 18 18 18 18 18 18", "60 60 60 60 60 60 60 60 60 60 60 60 60 60 60 60 60");

    private final int[] top;
    private final int[] bottom;

    DashForm(String top, String bottom) {
        this.top = read(top);
        this.bottom = read(bottom);
    }

    private static int[] read(String numbers) {
        return Arrays.stream(numbers.split(" ")).mapToInt(Integer::parseInt).toArray();
    }

    public int[] top() {
        return top.clone();
    }

    public int[] bottom() {
        return bottom.clone();
    }

    /** The one {@code design} still is, or null if it's been drawn over. */
    @Nullable
    public static DashForm of(DashDesign design) {
        for (DashForm form : values()) {
            boolean same = true;
            for (int i = 0; i < DashDesign.HANDLES; i++) {
                same &= form.top[i] == design.top(i) && form.bottom[i] == design.bottom(i);
            }
            if (same) {
                return form;
            }
        }
        return null;
    }

    public Component displayName() {
        return Component.translatable("dashboard.reikocars.form." + name().toLowerCase(Locale.ROOT));
    }
}
