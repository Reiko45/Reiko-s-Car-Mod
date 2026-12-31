package com.reiko.cars.client.key;

import com.reiko.cars.client.CarsClientConfig;
import com.reiko.cars.key.Limits;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** How what a valet key's held to is said: the same on every screen, and in whichever units somebody has their speedometer in. */
public final class KeyWords {
    private KeyWords() {
    }

    private static Component say(String key, Object... with) {
        return Component.translatable("gui.reikocars.key." + key, with);
    }

    /** {@code pace} is in blocks a second. */
    public static Component speed(int pace) {
        CarsClientConfig.SpeedUnit unit = CarsClientConfig.speedUnit();
        return Component.literal(Math.round(pace / 20.0 * unit.perBlockPerTick) + " ").append(Component.translatable(unit.translationKey));
    }

    public static Component pace(Limits limits) {
        return limits.pace() == 0 ? say("any_pace") : say("up_to", speed(limits.pace()));
    }

    public static Component far(Limits limits) {
        return limits.far() == 0 ? say("anywhere") : say("blocks", limits.far());
    }

    public static Component time(Limits limits) {
        return limits.minutes() == 0 ? say("for_ever") : limits.minutes() >= 60 ? say(limits.minutes() == 60 ? "hour" : "hours", limits.minutes() / 60) : say("minutes", limits.minutes());
    }

    public static Component power(Limits limits) {
        return limits.power() == 100 ? say("all_power") : say("percent", limits.power());
    }

    public static Component whether(boolean is) {
        return is ? CommonComponents.GUI_YES : CommonComponents.GUI_NO;
    }

    /** The name of a set of limits there is ready, but for whose key it is; or that they're somebody's own. */
    public static Component ready(Limits limits) {
        int which = Limits.READY.indexOf(limits.withOnly(""));
        return which < 0 ? say("ready.own") : say("ready." + which);
    }

    /** The set of them after it, or before. */
    public static Limits next(Limits limits, int by) {
        int which = Limits.READY.indexOf(limits.withOnly(""));
        return Limits.READY.get(Math.floorMod(which < 0 ? by > 0 ? 0 : -1 : which + by, Limits.READY.size())).withOnly(limits.only());
    }
}
