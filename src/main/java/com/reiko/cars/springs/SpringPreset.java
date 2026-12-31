package com.reiko.cars.springs;

import com.reiko.cars.dashboard.DashColor;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** Springs, shocks and forks to start from. */
public enum SpringPreset {
    /** What an ordinary car comes on. */
    EVERYDAY(What.SPRINGS, on -> on.with(Pick.COLOR, DashColor.CHARCOAL)),
    /** Shorter, thicker and red. */
    CORNER_CARVER(What.SPRINGS, on -> on.with(Pick.WIRE, 9).with(Pick.WIDTH, 5).with(Pick.TURNS, 5).with(Pick.LENGTH, 6).with(Pick.STEEL, Steel.SILICON).with(Pick.COLOR, DashColor.RED)),
    /** Wound close at one end. */
    MAGIC_CARPET(What.SPRINGS, on -> on.with(Pick.WIRE, 8).with(Pick.WIDTH, 7).with(Pick.TURNS, 9).with(Pick.LENGTH, 18).with(Pick.STEEL, Steel.VANADIUM).with(Pick.WOUND, Pick.PROGRESSIVE)
            .with(Pick.FORM, Pick.BARREL).with(Pick.COLOR, DashColor.ICE)),
    /** For whatever's in the back. */
    ELEPHANT(What.SPRINGS, on -> on.with(Pick.WIRE, 15).with(Pick.WIDTH, 8).with(Pick.TURNS, 9).with(Pick.LENGTH, 13).with(Pick.STEEL, Steel.VANADIUM).with(Pick.COLOR, DashColor.GRAY)),
    /** As tall as they go before they start to lean. */
    TIPTOE(What.SPRINGS, on -> on.with(Pick.WIRE, 8).with(Pick.WIDTH, 7).with(Pick.TURNS, 8).with(Pick.LENGTH, 27).with(Pick.STEEL, Steel.SILICON).with(Pick.WOUND, Pick.DUAL).with(Pick.COLOR, DashColor.GREEN)),
    /** Titanium, and next to nothing of it. */
    HUMMINGBIRD(What.SPRINGS, on -> on.with(Pick.WIRE, 13).with(Pick.WIDTH, 4).with(Pick.TURNS, 4).with(Pick.LENGTH, 6).with(Pick.STEEL, Steel.TITANIUM).with(Pick.COLOR, DashColor.PURPLE)),

    PLAIN_OIL(What.SHOCKS, on -> on.with(Pick.COLOR, DashColor.CHARCOAL)),
    /** A bottle each, and every knob there is. */
    HOT_LAP(What.SHOCKS, on -> on.with(Pick.MAKE, Pick.BOTTLE).with(Pick.BODY, 3).with(Pick.OIL, 1).with(Pick.SQUASH, 6).with(Pick.REBOUND, 6).with(Pick.GAS, 9).with(Pick.STROKE, 1).with(Pick.KNOBS, Pick.ALL_KNOBS)
            .with(Pick.FINISH, Pick.CHROME).with(Pick.COLOR, DashColor.BLUE).with(Pick.COVER_COLOR, DashColor.BLUE)),
    /** Easy one way and hard the other: up in front, and it stays there. */
    NOSEBLEED(What.SHOCKS, on -> on.with(Pick.BODY, 2).with(Pick.SQUASH, 9).with(Pick.REBOUND, 0).with(Pick.GAS, 3).with(Pick.COLOR, DashColor.ORANGE).with(Pick.FINISH, Pick.BLACK)),
    /** Pipes down the side, for hitting things. */
    DUNE_TUNE(What.SHOCKS, on -> on.with(Pick.MAKE, Pick.BYPASS).with(Pick.BODY, 4).with(Pick.OIL, 1).with(Pick.SQUASH, 2).with(Pick.REBOUND, 2).with(Pick.GAS, 6).with(Pick.STROKE, 6).with(Pick.KNOBS, Pick.ONE_KNOB)
            .with(Pick.COLOR, DashColor.LIME)),
    SUNDAY_BEST(What.SHOCKS, on -> on.with(Pick.MAKE, Pick.MONO_TUBE).with(Pick.OIL, 2).with(Pick.GAS, 8).with(Pick.KNOBS, Pick.ONE_KNOB).with(Pick.COVER, Pick.SHROUD).with(Pick.FINISH, Pick.CHROME)
            .with(Pick.COLOR, DashColor.CREAM).with(Pick.COVER_COLOR, DashColor.SILVER)),

    PLAIN_LEGS(What.FORK, on -> on.with(Pick.COLOR, DashColor.SILVER)),
    /** Fat, gold and the wrong way up. */
    GOLD_RUSH(What.FORK, on -> on.with(Pick.TUBE, 5).with(Pick.FLIP, 1).with(Pick.RATE, 12).with(Pick.OIL, 1).with(Pick.SQUASH, 7).with(Pick.REBOUND, 7).with(Pick.LEVEL, 5).with(Pick.STROKE, 1).with(Pick.KNOBS, Pick.ALL_KNOBS)
            .with(Pick.FINISH, Pick.CHROME).with(Pick.COLOR, DashColor.GOLD)),
    /** The wheel's a town ahead of you. */
    LONG_SHOT(What.FORK, on -> on.with(Pick.LONG, 12).with(Pick.TUBE, 3).with(Pick.RATE, 14).with(Pick.SQUASH, 6).with(Pick.REBOUND, 6).with(Pick.FINISH, Pick.CHROME).with(Pick.COLOR, DashColor.SILVER)),
    /** Rubber bellows, as they had when everybody had them. */
    ACCORDION(What.FORK, on -> on.with(Pick.TUBE, 1).with(Pick.RATE, 7).with(Pick.OIL, 4).with(Pick.COVER, Pick.BOOTS).with(Pick.KNOBS, Pick.ONE_KNOB).with(Pick.FINISH, Pick.BLACK).with(Pick.COLOR, DashColor.BLACK)),
    HANG_TIME(What.FORK, on -> on.with(Pick.TUBE, 4).with(Pick.FLIP, 1).with(Pick.STROKE, 6).with(Pick.RATE, 12).with(Pick.OIL, 1).with(Pick.SQUASH, 7).with(Pick.REBOUND, 7).with(Pick.KNOBS, Pick.ALL_KNOBS)
            .with(Pick.COVER, Pick.GUARD).with(Pick.FINISH, Pick.BLACK).with(Pick.COLOR, DashColor.BLUE).with(Pick.COVER_COLOR, DashColor.WHITE)),

    PLAIN_PAIR(What.COILOVER, on -> on.with(Pick.COLOR, DashColor.SILVER).with(Pick.FINISH, Pick.BLACK)),
    /** Yellow, and there's no missing it. */
    BANANA(What.COILOVER, on -> on.with(Pick.MAKE, Pick.BOTTLE).with(Pick.BODY, 2).with(Pick.OIL, 2).with(Pick.RATE, 11).with(Pick.SQUASH, 6).with(Pick.REBOUND, 6).with(Pick.GAS, 8).with(Pick.KNOBS, Pick.ALL_KNOBS)
            .with(Pick.FINISH, Pick.GOLD).with(Pick.COLOR, DashColor.YELLOW)),
    /** Shorter, under chrome covers. */
    LIMBO(What.COILOVER, on -> on.with(Pick.HIGH, 0).with(Pick.RATE, 10).with(Pick.KNOBS, Pick.ONE_KNOB).with(Pick.COVER, Pick.SHROUD).with(Pick.FINISH, Pick.CHROME).with(Pick.COLOR, DashColor.BLACK)
            .with(Pick.COVER_COLOR, DashColor.SILVER)),
    /** Long, soft to start with, and hard to find the end of. */
    BIG_AIR(What.COILOVER, on -> on.with(Pick.HIGH, 6).with(Pick.MAKE, Pick.BOTTLE).with(Pick.BODY, 3).with(Pick.OIL, 1).with(Pick.RATE, 12).with(Pick.WOUND, Pick.PROGRESSIVE).with(Pick.GAS, 7).with(Pick.KNOBS, Pick.ALL_KNOBS)
            .with(Pick.COLOR, DashColor.WHITE).with(Pick.FINISH, Pick.BLACK));

    public final SpringDesign design;

    SpringPreset(What what, UnaryOperator<SpringDesign> picks) {
        this.design = picks.apply(SpringDesign.plain(what));
    }

    public static List<SpringPreset> all(What what) {
        return Arrays.stream(values()).filter(preset -> preset.design.what == what).toList();
    }

    /** The one {@code design} is just like, or null. */
    @Nullable
    public static SpringPreset of(SpringDesign design) {
        for (SpringPreset preset : values()) {
            if (preset.design.equals(design)) {
                return preset;
            }
        }
        return null;
    }

    public Component displayName() {
        return Component.translatable("springs.reikocars.preset." + name().toLowerCase(Locale.ROOT));
    }
}
