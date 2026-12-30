package com.reiko.cars.glass;

import com.reiko.cars.glass.LampCells.Kind;
import com.reiko.cars.glass.LampDesign.Bezel;
import com.reiko.cars.glass.LampDesign.Braking;
import com.reiko.cars.glass.LampDesign.Cut;
import com.reiko.cars.glass.LampDesign.Draft;
import com.reiko.cars.glass.LampDesign.Fit;
import com.reiko.cars.glass.LampDesign.Housing;
import com.reiko.cars.glass.LampDesign.Lamp;
import com.reiko.cars.glass.LampDesign.Lit;
import com.reiko.cars.glass.LampDesign.Startup;
import com.reiko.cars.glass.LampDesign.Turn;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;

/** Lights to start from at a Lamp Bench: some as they've always been, and some to show what can be done. */
public enum LampPreset {
    CLASSIC(false, Fit.SQUARE, Outline.Preset.CIRCLE, (u, v, edge, x, y) -> edge < 1.8F ? v > 0.7F ? Kind.SIGNAL : Kind.NONE : Kind.BEAM, d -> {
        d.cut = Cut.RIBBED;
        d.bulge = 2;
        d.color(Lit.BEAM, LampColor.WARM);
    }),
    HALOS(false, Fit.SQUARE, Outline.Preset.CIRCLE, (u, v, edge, x, y) -> edge < 1.6F ? Kind.SWITCHBACK : edge > 3.6F ? Kind.BEAM : Kind.NONE, d -> {
        d.count = 2;
        d.lamp = Lamp.XENON;
        d.housing = Housing.BLACK;
        d.bezel = Bezel.BLACK;
        d.startup = Startup.CLOCK;
        d.speed = 1;
        d.color(Lit.BEAM, LampColor.ICE);
    }),
    EVIL_EYES(false, Fit.DOUBLE, Outline.Preset.EYE, (u, v, edge, x, y) -> edge < 1.5F ? Kind.SWITCHBACK : Math.hypot((u - 0.52F) * 2.0F, v - 0.45F) < 0.27F ? Kind.BEAM : Kind.NONE, d -> {
        d.lamp = Lamp.LED;
        d.housing = Housing.BLACK;
        d.bezel = Bezel.BLACK;
        d.startup = Startup.EYELIDS;
        d.goodbye = true;
        d.turn = Turn.SWEEP;
        d.color(Lit.RUNNING, LampColor.RED);
    }),
    SLASHES(false, Fit.TRIPLE, Outline.Preset.SLANT, (u, v, edge, x, y) -> edge < 1.3F && v < 0.55F ? Kind.SWITCHBACK : edge > 1.7F && x % 6 < 4 ? Kind.BEAM : Kind.NONE, d -> {
        d.lamp = Lamp.LED;
        d.housing = Housing.CARBON;
        d.bezel = Bezel.NONE;
        d.bulge = 0;
        d.startup = Startup.SWEEP_OUT;
        d.turn = Turn.SWEEP;
    }),
    PIXELS(false, Fit.FITTED, Outline.Preset.ROUNDED, (u, v, edge, x, y) -> (x / 3 + y / 3) % 2 == 0 ? Kind.BEAM : v > 0.75F ? Kind.SIGNAL : Kind.RUNNING, d -> {
        d.lamp = Lamp.LED;
        d.housing = Housing.BLACK;
        d.bezel = Bezel.PAINTED;
        d.startup = Startup.SPARKLE;
        d.goodbye = true;
        d.color(Lit.BEAM, LampColor.ICE).color(Lit.RUNNING, LampColor.SKY);
    }),
    LASERS(false, Fit.STRIP, Outline.Preset.SLIM, (u, v, edge, x, y) -> x % 9 < 3 && edge > 0.8F ? Kind.BEAM : edge < 1.2F ? Kind.SWITCHBACK : Kind.NONE, d -> {
        d.lamp = Lamp.LASER;
        d.housing = Housing.BLACK;
        d.bezel = Bezel.BLACK;
        d.bulge = 0;
        d.startup = Startup.SCANNER;
        d.turn = Turn.CHASE;
        d.color(Lit.BEAM, LampColor.ICE).color(Lit.RUNNING, LampColor.CYAN);
    }),
    FRENCH(false, Fit.WIDE, Outline.Preset.TEARDROP, (u, v, edge, x, y) -> u > 0.75F ? Kind.SIGNAL : edge > 1.4F ? Kind.BEAM : Kind.NONE, d -> {
        d.cut = Cut.FLUTED;
        d.bulge = 2;
        d.strength = 3;
        d.tint = LampColor.YELLOW;
    }),
    NIGHT_BATS(false, Fit.DOUBLE, Outline.Preset.BAT, (u, v, edge, x, y) -> edge < 0.9F ? Kind.SWITCHBACK : Kind.BEAM, d -> {
        d.lamp = Lamp.LED;
        d.housing = Housing.BLACK;
        d.bezel = Bezel.NONE;
        d.bulge = 0;
        d.startup = Startup.FROM_MIDDLE;
        d.color(Lit.BEAM, LampColor.YELLOW).color(Lit.RUNNING, LampColor.PURPLE);
    }),

    TRICOLOR(true, Fit.FITTED, Outline.Preset.ROUNDED, (u, v, edge, x, y) -> u < 0.24F ? Kind.REVERSE : u < 0.5F ? Kind.SIGNAL : Kind.TAIL_BRAKE, d -> {
        d.cut = Cut.RIBBED;
    }),
    AFTERBURNERS(true, Fit.SQUARE, Outline.Preset.CIRCLE, (u, v, edge, x, y) -> edge < 2.6F ? Kind.TAIL_BRAKE : edge < 3.6F ? Kind.NONE : edge < 5.4F ? Kind.SIGNAL : Kind.REVERSE, d -> {
        d.count = 2;
        d.lamp = Lamp.LED;
        d.housing = Housing.BLACK;
        d.startup = Startup.CLOCK;
        d.color(Lit.SIGNAL, LampColor.ORANGE);
    }),
    LIGHT_BLADE(true, Fit.STRIP, Outline.Preset.SLIM, (u, v, edge, x, y) -> v < 0.3F ? Kind.RUNNING : v < 0.6F ? Kind.TAIL_BRAKE : u < 0.25F ? Kind.REVERSE : Kind.SIGNAL, d -> {
        d.lamp = Lamp.LED;
        d.housing = Housing.BLACK;
        d.bezel = Bezel.BLACK;
        d.bulge = 0;
        d.smoke = 1;
        d.startup = Startup.TWICE;
        d.goodbye = true;
        d.turn = Turn.SWEEP;
        d.braking = Braking.WIPE;
    }),
    THREE_BARS(true, Fit.FITTED, Outline.Preset.RECTANGLE, (u, v, edge, x, y) -> x % 8 == 7 || x % 8 == 0 ? Kind.NONE : v < 0.6F ? Kind.TAIL_BRAKE : x < 8 ? Kind.REVERSE : Kind.SIGNAL, d -> {
        d.startup = Startup.SWEEP_OUT;
        d.turn = Turn.SWEEP;
        d.strength = 1;
        d.tint = LampColor.RED;
        d.color(Lit.SIGNAL, LampColor.RED);
    }),
    SCANNER(true, Fit.TRIPLE, Outline.Preset.ROUNDED, (u, v, edge, x, y) -> v > 0.35F && v < 0.65F ? Kind.TAIL_BRAKE : v > 0.7F ? Kind.SIGNAL : Kind.BRAKE, d -> {
        d.lamp = Lamp.LED;
        d.housing = Housing.BLACK;
        d.bezel = Bezel.BLACK;
        d.smoke = 3;
        d.startup = Startup.SCANNER;
        d.speed = 1;
        d.turn = Turn.CHASE;
        d.braking = Braking.FLASH;
    }),
    SWEETHEARTS(true, Fit.SQUARE, Outline.Preset.HEART, (u, v, edge, x, y) -> edge < 1.5F ? Kind.SWITCHBACK : Kind.TAIL_BRAKE, d -> {
        d.count = 2;
        d.lamp = Lamp.LED;
        d.housing = Housing.WHITE;
        d.startup = Startup.BREATHE;
        d.braking = Braking.BLOOM;
        d.color(Lit.RUNNING, LampColor.PINK).color(Lit.SIGNAL, LampColor.MAGENTA).color(Lit.BRAKE, LampColor.CRIMSON);
    }),
    BOLTS(true, Fit.SQUARE, Outline.Preset.BOLT, (u, v, edge, x, y) -> v > 0.75F ? Kind.SIGNAL : Kind.TAIL_BRAKE, d -> {
        d.lamp = Lamp.LED;
        d.housing = Housing.BLACK;
        d.bezel = Bezel.CHROME;
        d.startup = Startup.FLICKER;
        d.braking = Braking.FLASH;
    });

    public final LampDesign design;

    LampPreset(boolean rear, Fit fit, Outline.Preset outline, LampCells.Plan plan, Consumer<Draft> more) {
        Draft draft = new Draft(rear);
        draft.fit = fit;
        draft.outline = outline.outline;
        draft.cells = LampCells.of(fit.cols, fit.rows, outline.outline, plan);
        more.accept(draft);
        this.design = draft.done();
    }

    public static List<LampPreset> of(boolean rear) {
        return Arrays.stream(values()).filter(preset -> preset.design.rear == rear).toList();
    }

    public Component displayName() {
        return Component.translatable("lamps.reikocars.preset." + name().toLowerCase(Locale.ROOT));
    }
}
