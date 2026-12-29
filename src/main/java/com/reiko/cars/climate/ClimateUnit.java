package com.reiko.cars.climate;

import com.reiko.cars.climate.Glass.Climate;
import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.PartSlot;

/**
 * What a car has under its dash to warm and cool it.
 *
 * @param warms how well it blows warm air on the windshield, against an ordinary heater, once the engine's warm
 * @param cools the same for cold air
 * @param fan it only moves the air there is: no heat in it, and none needed
 * @param dry it cools by wetting the air, which only works where that's dry
 * @param auto it sees to itself
 */
public record ClimateUnit(float warms, float cools, boolean fan, boolean dry, boolean auto) {
    public static final ClimateUnit NONE = new ClimateUnit(0.0F, 0.0F, false, false, false);
    /** What a finished car comes with. */
    public static final ClimateUnit READY_MADE = new ClimateUnit(1.0F, 1.0F, false, false, false);

    public static ClimateUnit of(Build build) {
        CustomPart part = build.part(PartSlot.CLIMATE);
        boolean box = build.has(PartSlot.ROOF_EXTRA, "roofext_ac"); // (a box on the roof does for cold air too)
        if (part == null) {
            return box ? new ClimateUnit(0.0F, 1.2F, false, false, false) : NONE;
        }
        float cools = part.stat("cold");
        return new ClimateUnit(part.stat("warm"), box ? Math.max(cools, 1.2F) : cools, part.stat("fan") > 0.0F, part.stat("dry") > 0.0F && !box, part.stat("auto") > 0.0F);
    }

    public boolean isNone() {
        return warms <= 0.0F && cools <= 0.0F;
    }

    public boolean has(Climate setting) {
        return switch (setting) {
            case OFF -> true;
            case WARM -> warms > 0.0F;
            case COOL -> cools > 0.0F;
            case AUTO -> auto;
        };
    }

    /** What the switch goes to after {@code setting}. */
    public Climate next(Climate setting) {
        Climate[] order = auto ? new Climate[] {Climate.OFF, Climate.AUTO, Climate.WARM, Climate.COOL} : new Climate[] {Climate.OFF, Climate.WARM, Climate.COOL};
        int at = java.util.Arrays.asList(order).indexOf(setting);
        for (int i = 1; i <= order.length; i++) {
            Climate next = order[(at + i) % order.length];
            if (has(next)) {
                return next;
            }
        }
        return Climate.OFF;
    }
}
