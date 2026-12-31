package com.reiko.cars.client.tune;

import com.reiko.cars.custom.Build;
import com.reiko.cars.custom.EnginePower;
import com.reiko.cars.custom.PartSlot;
import com.reiko.cars.custom.PartText;
import com.reiko.cars.tune.EngineTune;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/** How much boost it asks for, where it cuts the revs, and what it holds them at for a launch: a slider each. */
final class LimitsPage extends TuningScreen.Page {
    private static final int ROW = 50;
    private static final int TRACK_X = 4;
    private static final int TRACK_WIDTH = TuningScreen.PAGE_WIDTH - 8;

    private enum Slider {
        BOOST, LIMIT, LAUNCH;

        String key() {
            return "tune.reikocars.limits." + name().toLowerCase(Locale.ROOT);
        }
    }

    @Nullable
    private Slider dragging;

    private boolean isOn(Slider slider) {
        return switch (slider) {
            case BOOST -> screen.part().stat("boosts") > 0.0F && screen.car.build().has(PartSlot.BOOST) && !com.reiko.cars.blower.Blowers.isBuilt(screen.car.build().get(PartSlot.BOOST)); // (only a pulley changes that)
            case LIMIT -> true;
            case LAUNCH -> screen.part().stat("launches") > 0.0F;
        };
    }

    private int least(Slider slider) {
        return switch (slider) {
            case BOOST -> com.reiko.cars.turbo.Turbos.isBuilt(screen.car.build().get(PartSlot.BOOST)) ? 0 : EngineTune.LEAST_BOOST; // (a wastegate's spring only holds it down so far)
            case LIMIT -> EngineTune.LEAST_LIMIT;
            case LAUNCH -> EngineTune.LEAST_LAUNCH - 5; // (as far down as it goes is off)
        };
    }

    private int most(Slider slider) {
        return switch (slider) {
            case BOOST -> (int) screen.part().stat("boosts");
            case LIMIT -> (int) screen.part().stat("overs");
            case LAUNCH -> EngineTune.MOST_LAUNCH;
        };
    }

    private int step(Slider slider) {
        return slider == Slider.LIMIT ? 1 : 5;
    }

    private int get(Slider slider) {
        EngineTune edit = screen.edit();
        return switch (slider) {
            case BOOST -> Math.max(least(slider), edit.boost());
            case LIMIT -> edit.limit();
            case LAUNCH -> edit.launch() == 0 ? least(slider) : edit.launch();
        };
    }

    private void set(Slider slider, int to) {
        EngineTune edit = screen.edit();
        int value = Mth.clamp(Math.round(to / (float) step(slider)) * step(slider), least(slider), most(slider));
        screen.change(switch (slider) {
            case BOOST -> edit.withLimits(value, edit.limit(), edit.launch());
            case LIMIT -> edit.withLimits(edit.boost(), value, edit.launch());
            case LAUNCH -> edit.withLimits(edit.boost(), edit.limit(), value <= least(slider) ? 0 : value);
        });
    }

    private Component value(Slider slider) {
        EnginePower would = screen.would();
        return switch (slider) {
            case BOOST -> {
                Build with = screen.car.build().with(PartSlot.ENGINE_COMPUTER, screen.computer().withTune(screen.edit()));
                yield Component.translatable("tune.reikocars.psi", String.format(Locale.ROOT, "%.1f", EnginePower.psi(with)));
            }
            case LIMIT -> Component.translatable("tune.reikocars.rpm", PartText.rpm(would.redline));
            case LAUNCH -> screen.edit().launch() == 0 ? Component.translatable("tune.reikocars.off")
                    : Component.translatable("tune.reikocars.rpm", PartText.rpm(would.redline * screen.edit().launch() / 100.0));
        };
    }

    private int at(Slider slider, int value) {
        return TRACK_X + 4 + Math.round((TRACK_WIDTH - 9.0F) * (value - least(slider)) / (most(slider) - least(slider)));
    }

    @Override
    void draw(GuiGraphics graphics, int x, int y, double mouseX, double mouseY, float partialTick) {
        for (Slider slider : Slider.values()) {
            int top = y + slider.ordinal() * ROW + 2;
            boolean on = isOn(slider);
            graphics.drawString(screen.font(), Component.translatable(slider.key()), x + TRACK_X, top, on ? TuningScreen.INK : 0xFF566274, false);
            Component value = on ? value(slider) : Component.literal("-");
            graphics.drawString(screen.font(), value, x + TRACK_X + TRACK_WIDTH - screen.font().width(value), top, on ? TuningScreen.INK : 0xFF566274, false);
            graphics.fill(x + TRACK_X, top + 15, x + TRACK_X + TRACK_WIDTH, top + 18, on ? 0xFF3A4657 : 0xFF222A35);
            Component about = Component.translatable(slider.key() + (on ? ".about" : ".needs"));
            if (on) {
                int as = at(slider, slider == Slider.LAUNCH ? least(slider) : 0); // where it came from the factory
                int now = at(slider, get(slider));
                boolean over = slider == Slider.LIMIT && get(slider) > 0;
                graphics.fill(x + Math.min(as, now), top + 15, x + Math.max(as, now), top + 18, slider != Slider.LAUNCH && now > as ? TuningScreen.ORANGE : TuningScreen.BLUE);
                graphics.fill(x + as, top + 13, x + as + 1, top + 20, TuningScreen.MUTED);
                graphics.fill(x + now - 3, top + 11, x + now + 4, top + 22, 0xFF08090B);
                graphics.fill(x + now - 2, top + 12, x + now + 3, top + 21, dragging == slider ? 0xFFFFFFFF : 0xFFC9D2DC);
                if (over) {
                    about = Component.translatable("tune.reikocars.limits.limit.over", PartText.rpm(screen.would().safeRevs));
                }
                screen.wrap(graphics, about, x + TRACK_X, top + 26, TRACK_WIDTH, over ? TuningScreen.AMBER : TuningScreen.MUTED);
            } else {
                screen.wrap(graphics, about, x + TRACK_X, top + 26, TRACK_WIDTH, 0xFF6B7889);
            }
        }
    }

    @Nullable
    private Slider over(double x, double y) {
        int row = (int) Math.floor((y - 10.0) / ROW);
        return x >= 0 && x < TuningScreen.PAGE_WIDTH && y >= 10 && y - 10.0 - row * ROW < 16.0 && row < Slider.values().length && isOn(Slider.values()[row]) ? Slider.values()[row] : null;
    }

    @Override
    boolean click(double x, double y) {
        dragging = over(x, y);
        drag(x, y);
        return dragging != null;
    }

    @Override
    void drag(double x, double y) {
        if (dragging != null) {
            set(dragging, (int) Math.round(least(dragging) + (x - TRACK_X - 4.0) / (TRACK_WIDTH - 9.0) * (most(dragging) - least(dragging))));
        }
    }

    @Override
    void release(double x, double y) {
        dragging = null;
    }

    @Override
    boolean scroll(double x, double y, int by) {
        int row = (int) Math.floor(y / ROW);
        if (by == 0 || row < 0 || row >= Slider.values().length || !isOn(Slider.values()[row])) {
            return false;
        }
        Slider slider = Slider.values()[row];
        set(slider, get(slider) + by * step(slider));
        return true;
    }

    @Override
    List<Component> tip(double x, double y) {
        return List.of();
    }
}
