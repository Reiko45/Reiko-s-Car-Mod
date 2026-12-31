package com.reiko.cars.custom;

import com.reiko.cars.turbo.Turbos;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * Something that can be adjusted with a car on a dyno, in steps up or down from how the part came. Each is kept on the part it's
 * for ({@link Fitted#setting}), which goes on having it when it's off the car; and how far it goes depends on the part.
 */
public enum Dial {
    /** Longer gears for a higher top speed, or shorter ones to get away quicker. */
    GEARING(PartSlot.DIFFERENTIAL),
    /** How hard the turbo or the supercharger blows: a tenth more, or less, a step; or a psi more than its wastegate's spring, on a turbo that's been built by hand. */
    BOOST(PartSlot.BOOST),
    /** When the spark comes, in degrees: a little early makes more power, and too early knocks. */
    TIMING(PartSlot.IGNITION),
    /** How rich the fuel's mixed: lean goes further and runs hot, rich runs cool and drinks it. */
    MIXTURE(PartSlot.FUEL_PUMP),
    /** How high each end rides, half a pixel (3 cm) a step. */
    FRONT_HEIGHT(PartSlot.FRONT_SUSPENSION),
    REAR_HEIGHT(PartSlot.REAR_SUSPENSION),
    /** How much packing there is in the muffler: less, and it's louder and freer. */
    PACKING(PartSlot.MUFFLER),
    /** How much current an electric motor that's been built by hand is let have: a twentieth more, or less, a step. */
    CURRENT(PartSlot.ENGINE);

    public static final List<Dial> ALL = List.of(values());
    /** Pixels a car's end goes up for each step. */
    public static final float HEIGHT_STEP = 0.5F;

    public final PartSlot slot;

    Dial(PartSlot slot) {
        this.slot = slot;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("dial.reikocars." + id());
    }

    /** What turning it does, for its tooltip. */
    public Component about() {
        return Component.translatable("dial.reikocars." + id() + ".about");
    }

    @Nullable
    private Fitted on(Build build) {
        Fitted fitted = build.get(slot);
        return fitted == null || fitted.part().stat("up") <= 0.0F || isManaged(build) || fitted.part().isTurboCore() && Turbos.adds(fitted) <= 0 ? null : fitted;
    }

    /** Whether it's an engine computer that sees to it, which has a laptop to set it from: see {@link com.reiko.cars.tune.Managed}. */
    public boolean isManaged(Build build) {
        CustomPart computer = build.part(PartSlot.ENGINE_COMPUTER);
        return computer != null && (this == TIMING || this == MIXTURE && !com.reiko.cars.fuel.FuelSystems.isCarbureted(build) || this == BOOST && computer.stat("boosts") > 0.0F);
    }

    /** Whether {@code build} has something on it to adjust. */
    public boolean isOn(Build build) {
        return on(build) != null;
    }

    public int most(Build build) {
        Fitted fitted = on(build);
        return fitted == null ? 0 : fitted.part().isTurboCore() ? Turbos.adds(fitted) : (int) fitted.part().stat("up");
    }

    public int least(Build build) {
        Fitted fitted = on(build);
        return fitted == null ? 0 : -(int) fitted.part().stat("down");
    }

    /** Where it's set, 0 for as it came. */
    public int get(Build build) {
        Fitted fitted = on(build);
        return fitted == null ? 0 : fitted.part().isTurboCore() ? Math.min(fitted.setting(), Turbos.adds(fitted)) : fitted.setting();
    }

    /** {@code build} with it set to {@code setting}, or as near as it goes. */
    public Build set(Build build, int setting) {
        Fitted fitted = on(build);
        return fitted == null ? build : build.with(slot, fitted.withSetting(Mth.clamp(setting, least(build), most(build))));
    }

    /** Where it's set, in words: "14 psi", "+3 degrees". */
    public Component text(Build build) {
        int at = get(build);
        String signed = (at > 0 ? "+" : "") + at;
        return switch (this) {
            case BOOST -> Component.translatable("dial.reikocars.boost.at", String.format(Locale.ROOT, "%.1f", EnginePower.psi(build)));
            case GEARING -> at == 0 ? Component.translatable("dial.reikocars.stock")
                    : Component.translatable(at > 0 ? "dial.reikocars.gearing.long" : "dial.reikocars.gearing.short", Math.abs(at) * 5);
            case TIMING -> at == 0 ? Component.translatable("dial.reikocars.stock") : Component.translatable("dial.reikocars.timing.at", signed);
            case MIXTURE -> at == 0 ? Component.translatable("dial.reikocars.stock")
                    : Component.translatable(at > 0 ? "dial.reikocars.mixture.rich" : "dial.reikocars.mixture.lean", Math.abs(at) * 6);
            case PACKING -> at == 0 ? Component.translatable("dial.reikocars.stock") : Component.translatable(at > 0 ? "dial.reikocars.packing.less" : "dial.reikocars.packing.more", Math.abs(at) * 20);
            case CURRENT -> at == 0 ? Component.translatable("dial.reikocars.stock") : Component.translatable("dial.reikocars.current.at", (at > 0 ? "+" : "") + at * 5);
            case FRONT_HEIGHT, REAR_HEIGHT -> at == 0 ? Component.translatable("dial.reikocars.stock")
                    : Component.translatable("dial.reikocars.height.at", (at > 0 ? "+" : "-") + Math.round(Math.abs(at) * HEIGHT_STEP * 6.25F));
        };
    }
}
