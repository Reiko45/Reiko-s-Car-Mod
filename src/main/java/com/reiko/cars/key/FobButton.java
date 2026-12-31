package com.reiko.cars.key;

import com.reiko.cars.network.SecurityPayload;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/** What a button on a fob of somebody's own does. (Whether the car's got what it takes is another matter.) */
public enum FobButton {
    LOCK(SecurityPayload.LOCK), PANIC(SecurityPayload.PANIC), START(SecurityPayload.START), FIND(SecurityPayload.FIND), COME(SecurityPayload.COME), AHEAD(SecurityPayload.AHEAD),
    BACK(SecurityPayload.BACK), PARK(SecurityPayload.GO_PARK), DOOR(SecurityPayload.DOOR), TRUNK(SecurityPayload.TRUNK), TOP(SecurityPayload.TOP), LIGHTS(SecurityPayload.LIGHTS);

    /** What the server's told when it's pressed. */
    public final int action;

    FobButton(int action) {
        this.action = action;
    }

    /** Which one does {@code action}, or null for none. */
    @org.jetbrains.annotations.Nullable
    public static FobButton of(int action) {
        for (FobButton each : values()) {
            if (each.action == action) {
                return each;
            }
        }
        return null;
    }

    /** Whether it's only on keys that have been made with it: any other's got none of these. */
    public boolean isSpecial() {
        return ordinal() >= DOOR.ordinal();
    }

    /** Whether it's one that works on a valet key. */
    public boolean isForValets() {
        return this == LOCK || this == PANIC || this == FIND || this == DOOR || this == TRUNK || this == LIGHTS;
    }

    public Component displayName() {
        return Component.translatable("key.reikocars.button." + name().toLowerCase(Locale.ROOT));
    }
}
