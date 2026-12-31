package com.reiko.cars.service;

import com.mojang.serialization.Codec;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/** What a plug that's been in an engine looks like: the oldest way there is to see how that's running. */
public enum PlugLook implements StringRepresentable {
    /** Light brown: all's well. */
    TAN,
    /** Blistered white: too much air, or too hot. */
    WHITE,
    /** Black with dry soot: too much fuel. */
    SOOTY,
    /** Wet with oil: that's getting past the pistons. */
    OILY,
    /** Its end's burned away: only old. */
    WORN,
    /** As good as new, but wet with fuel: it hasn't been sparking, and there's nothing the matter with it. So it's its coil. */
    WET;

    public static final Codec<PlugLook> CODEC = StringRepresentable.fromEnum(PlugLook::values);
    public static final PlugLook[] ALL = values();

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component says() {
        return Component.translatable("service.reikocars.look." + getSerializedName());
    }

    /** What the one in {@code cylinder} looks like, on a car that's running as {@code symptoms} has it and has {@code engine} left of its engine. Carburetors that somebody's built up may be jetted so many steps too rich, or too lean, for {@code mixture}. */
    static PlugLook of(Service is, int cylinder, Symptoms symptoms, float engine, double mixture) {
        Plug plug = is.plug(cylinder);
        return plug.life() < Plug.WEAK ? WORN : is.isCoilDead(cylinder) ? WET : symptoms.rich || mixture > 1.8 ? SOOTY : symptoms.lean || mixture < -1.5 ? WHITE : engine < 0.3F ? OILY : TAN;
    }
}
