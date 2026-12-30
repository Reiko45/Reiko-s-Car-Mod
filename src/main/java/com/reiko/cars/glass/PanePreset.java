package com.reiko.cars.glass;

import com.reiko.cars.glass.PaneArt.Ink;
import com.reiko.cars.glass.PaneDesign.Draft;
import com.reiko.cars.glass.PaneDesign.Finish;
import com.reiko.cars.glass.PaneDesign.Trim;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;

/** Panes to start from at a Glass Bench. */
public enum PanePreset {
    PORTHOLE(Outline.Preset.CIRCLE, 8, 8, d -> {
        d.trim = Trim.RIVETS;
        d.bulge = 1;
    }, null),
    SUNROOF(Outline.Preset.ROUNDED, 14, 9, d -> {
        d.smoke = 3;
        d.opens = true;
    }, null),
    GLASS_ROOF(Outline.Preset.ROUNDED, 20, 20, d -> {
        d.outline = Outline.Preset.ROUNDED.outline.withRound(2);
        d.smoke = 2;
        d.strength = 1;
        d.tint = LampColor.SKY;
        d.trim = Trim.FLUSH;
    }, null),
    LIMO(Outline.Preset.RECTANGLE, 14, 7, d -> d.smoke = 5, null),
    FIN(Outline.Preset.FIN, 11, 7, d -> {
        d.smoke = 3;
        d.trim = Trim.CHROME;
    }, null),
    BUBBLE(Outline.Preset.CIRCLE, 11, 11, d -> {
        d.bulge = 3;
        d.trim = Trim.CHROME;
        d.smoke = 0;
    }, null),
    SWEETHEART(Outline.Preset.HEART, 8, 8, d -> {
        d.tint = LampColor.PINK;
        d.strength = 3;
        d.trim = Trim.CHROME;
    }, null),
    ROSE(Outline.Preset.CIRCLE, 12, 12, d -> d.trim = Trim.BRASS, (u, v) -> {
        double x = u - 0.5;
        double y = v - 0.5;
        double out = Math.hypot(x, y) * 2.0;
        double round = (Math.atan2(y, x) / Math.PI + 1.0) * 6.0;
        double between = Math.abs(round - Math.rint(round));
        if (Math.abs(out - 0.3) < 0.045 || Math.abs(out - 0.68) < 0.035 || out > 0.3 && between * out < 0.05) {
            return Ink.BLACK;
        }
        int petal = (int) Math.floor(round) % 3;
        return out < 0.3 ? Ink.YELLOW : out < 0.68 ? new Ink[] {Ink.RED, Ink.BLUE, Ink.GREEN}[petal] : new Ink[] {Ink.SKY, Ink.PURPLE, Ink.ORANGE}[petal];
    }),
    SNOWED_IN(Outline.Preset.ROUNDED, 14, 8, d -> d.smoke = 0, (u, v) -> {
        double x = (u - 0.5) * 14.0 / 8.0;
        double y = v - 0.5;
        double out = Math.hypot(x, y);
        double turn = Math.atan2(y, x) / Math.PI * 3.0;
        double off = Math.abs(turn - Math.rint(turn)) / 3.0 * Math.PI * out;
        double twig = Math.abs(off - Math.abs(out - 0.18)) < 0.022 && out < 0.32 ? 1.0 : Math.abs(off - Math.abs(out - 0.3)) < 0.022 && out > 0.29 && out < 0.4 ? 1.0 : 0.0;
        if (out < 0.42 && (off < 0.022 || twig > 0.0)) {
            return Ink.DEEP;
        }
        double edge = Math.min(Math.min(u, 1.0 - u) * 1.75, Math.min(v, 1.0 - v));
        return edge < 0.05 + 0.05 * Math.sin(u * 37.0) * Math.cos(v * 23.0) ? Ink.FROST : edge < 0.13 ? Ink.MIST : Ink.CLEAR;
    }),
    STARLIGHT(Outline.Preset.ROUNDED, 20, 16, d -> {
        d.smoke = 4;
        d.tint = LampColor.BLUE;
        d.strength = 3;
        d.trim = Trim.FLUSH;
    }, (u, v) -> {
        int x = (int) (u * 48.0F);
        int y = (int) (v * 38.0F);
        float star = ShapeMaker.hash(x, y, 71);
        return star > 0.985F ? Ink.DEEP : star > 0.955F ? Ink.FROST : star > 0.94F ? Ink.SKY : Ink.CLEAR;
    }),
    LOOKING_GLASS(Outline.Preset.ROUNDED, 14, 7, d -> {
        d.finish = Finish.MIRROR;
        d.smoke = 0;
    }, null),
    OIL_SLICK(Outline.Preset.SLANT, 13, 7, d -> {
        d.finish = Finish.RAINBOW;
        d.trim = Trim.FLUSH;
    }, null),
    BATHROOM(Outline.Preset.ARCH, 8, 10, d -> {
        d.finish = Finish.FROSTED;
        d.trim = Trim.BODY;
    }, null),
    NIGHT_BAT(Outline.Preset.BAT, 16, 9, d -> {
        d.smoke = 4;
        d.tint = LampColor.RED;
        d.strength = 2;
        d.trim = Trim.FLUSH;
    }, null);

    /** What there is at a place 0 to 1 across and down. */
    private interface Picture {
        Ink at(float u, float v);
    }

    public final PaneDesign design;

    PanePreset(Outline.Preset shape, int wide, int tall, Consumer<Draft> rest, Picture picture) {
        Draft draft = new Draft();
        draft.outline = shape.outline;
        draft.wide = wide;
        draft.tall = tall;
        rest.accept(draft);
        if (picture != null) {
            PaneArt art = PaneArt.empty(wide, tall);
            byte[] cells = art.copy();
            for (int i = 0; i < cells.length; i++) {
                cells[i] = (byte) picture.at((i % art.cols + 0.5F) / art.cols, (i / art.cols + 0.5F) / art.rows).ordinal();
            }
            draft.art = art.with(cells);
        }
        design = draft.done();
    }

    public Component displayName() {
        return Component.translatable("glass.reikocars.preset." + name().toLowerCase(Locale.ROOT));
    }
}
