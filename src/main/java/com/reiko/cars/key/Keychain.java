package com.reiko.cars.key;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** What there is to hang on a key's ring. */
public enum Keychain {
    NONE(null), TAG("c:leathers"), DICE("minecraft:wool"), POMPOM("minecraft:wool"), STAR("c:nuggets/gold"), HEART("c:dyes"), DUCK("c:dyes"), CAR("c:nuggets/iron"), CREEPER("c:gunpowders"),
    EIGHT_BALL("c:gems/quartz"), BELL("c:nuggets/gold"), SLIME("c:slime_balls"), SKULL("c:bones");

    /** What it takes to make one; null for nothing. */
    @Nullable
    final String takes;

    Keychain(@Nullable String takes) {
        this.takes = takes;
    }

    /** Whether it comes in any color. */
    public boolean isDyed() {
        return this != NONE && this != CREEPER && this != EIGHT_BALL && this != SKULL;
    }

    public Component displayName() {
        return Component.translatable("key.reikocars.keychain." + name().toLowerCase(Locale.ROOT));
    }
}
