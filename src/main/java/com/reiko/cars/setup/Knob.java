package com.reiko.cars.setup;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.Dial;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.springs.Clicks;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * What else there is to turn on a car that's on an Alignment Rack, besides the way its wheels point: how high each end's springs hold it, how hard
 * its shocks are clicked, which end its sway bars do the most for and the gears in its steering. Each is kept as its part's setting, in steps up or
 * down from how that came, and how far it goes is for the part to say. (The heights are the same as the dyno's {@link Dial}s.)
 */
public enum Knob {
    FRONT_HEIGHT(PartSlot.FRONT_SUSPENSION), REAR_HEIGHT(PartSlot.REAR_SUSPENSION), FRONT_SHOCKS(PartSlot.FRONT_SHOCKS), REAR_SHOCKS(PartSlot.REAR_SHOCKS), SWAY_BARS(PartSlot.SWAY_BARS),
    STEERING(PartSlot.STEERING);

    public static final List<Knob> ALL = List.of(values());

    public final PartSlot slot;

    Knob(PartSlot slot) {
        this.slot = slot;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("setup.reikocars.knob." + id());
    }

    /** What turning it does, for its tooltip; and what it takes, for one there's nothing to turn on. */
    public Component about() {
        return Component.translatable("setup.reikocars.knob." + id() + ".about");
    }

    public Component needs() {
        return Component.translatable("setup.reikocars.knob." + id() + ".needs");
    }

    @Nullable
    private Fitted on(Build build) {
        Fitted fitted = build.get(slot);
        return fitted == null || fitted.part().stat("up") <= 0.0F && !isBoth(fitted) ? null : fitted;
    }

    /** Whether {@code fitted}'s a shock with a knob for each way it goes: here they're turned both at once. (One at a time's what a {@link com.reiko.cars.springs.SpannerItem} is for.) */
    private static boolean isBoth(Fitted fitted) {
        return Clicks.has(fitted.part(), Clicks.Which.REBOUND);
    }

    public boolean isOn(Build build) {
        return on(build) != null;
    }

    public int most(Build build) {
        Fitted fitted = on(build);
        return fitted == null ? 0 : isBoth(fitted) ? Clicks.most(fitted.part()) : (int) fitted.part().stat("up");
    }

    public int least(Build build) {
        Fitted fitted = on(build);
        return fitted == null ? 0 : isBoth(fitted) ? -Clicks.most(fitted.part()) : -(int) fitted.part().stat("down");
    }

    public int get(Build build) {
        Fitted fitted = on(build);
        return fitted == null ? 0 : isBoth(fitted) ? Clicks.of(fitted).rebound() : fitted.setting();
    }

    /** {@code build} with it turned to {@code to}, or as near as it goes. */
    public Build set(Build build, int to) {
        Fitted fitted = on(build);
        if (fitted == null) {
            return build;
        }
        int far = Mth.clamp(to, least(build), most(build));
        if (isBoth(fitted)) {
            Clicks is = Clicks.of(fitted);
            return build.with(slot, Clicks.turned(Clicks.turned(fitted, Clicks.Which.SQUASH, is.squash() + far - is.rebound()), Clicks.Which.REBOUND, far));
        }
        return build.with(slot, fitted.withSetting(far));
    }

    /** Where it's turned to, in words: "3 cm higher", "2 clicks harder". */
    public Component text(Build build) {
        int at = get(build);
        if (at == 0) {
            return Component.translatable("setup.reikocars.knob.middle");
        }
        int by = this == FRONT_HEIGHT || this == REAR_HEIGHT ? Math.round(Math.abs(at) * Dial.HEIGHT_STEP * 6.25F) : Math.abs(at);
        String way = switch (this) {
            case FRONT_HEIGHT, REAR_HEIGHT -> "height";
            case FRONT_SHOCKS, REAR_SHOCKS -> "shocks";
            case SWAY_BARS -> "bars";
            case STEERING -> "steering";
        };
        return Component.translatable("setup.reikocars.knob." + way + (at > 0 ? ".more" : ".less"), by);
    }
}
