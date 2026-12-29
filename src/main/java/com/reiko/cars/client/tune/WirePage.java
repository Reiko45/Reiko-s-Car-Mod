package com.reiko.cars.client.tune;

import com.reiko.cars.network.TunePayload;
import com.reiko.cars.registry.ModSounds;
import com.reiko.cars.tune.Harness;
import com.reiko.cars.tune.Lead;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * The wires: those that come out of the engine down the left, by their colors; the computer's plug in the middle, with its pins; and the diagram, which says what
 * each color's for and which pin that goes on. A wire's dragged onto its pin, or clicked and then the pin is; and pulled off again the same way.
 */
final class WirePage extends TuningScreen.Page {
    private static final int STRAND_X = 58;
    private static final int STRAND_STEP = 15;
    private static final int PLUG_X = 118;
    private static final int PLUG_Y = 4;
    private static final int PIN = 16;
    private static final int PIN_STEP = 23;
    /** Where in a pin its contact is. */
    private static final int HOLE = 11;
    private static final int PAPER_X = 188;
    private static final int PAPER_WIDTH = TuningScreen.PAGE_WIDTH - PAPER_X;
    private static final int PAPER_ROW = 11;

    /** The lead that's in somebody's fingers, or null; whether it's been dragged off from where it was; and where that was. */
    private Lead held;
    private double pressedX;
    private double pressedY;
    private boolean pressed;

    private List<Integer> colors() {
        return Harness.colors(screen.engine().part());
    }

    private int pin(Lead lead) {
        return screen.inCar().wires().get(lead.ordinal());
    }

    private boolean plugsIn() {
        return screen.part().stat("plugs") > 0.0F;
    }

    private static int strandY(int color) {
        return 7 + color * STRAND_STEP;
    }

    private static int pinX(int pin) {
        return PLUG_X + 7 + pin % 2 * PIN_STEP;
    }

    private static int pinY(int pin) {
        return PLUG_Y + 7 + pin / 2 * PIN_STEP;
    }

    @Override
    void draw(GuiGraphics graphics, int x, int y, double mouseX, double mouseY, float partialTick) {
        Font font = screen.font();
        if (plugsIn()) {
            screen.wrap(graphics, Component.translatable("tune.reikocars.wires.plugs"), x + 40, y + 60, TuningScreen.PAGE_WIDTH - 80, TuningScreen.MUTED);
            return;
        }
        List<Integer> colors = colors();
        // The plug, and its pins.
        graphics.fill(x + PLUG_X, y + PLUG_Y, x + PLUG_X + 14 + PIN_STEP + PIN, y + PLUG_Y + 14 + 4 * PIN_STEP + PIN, 0xFF050608);
        graphics.fill(x + PLUG_X + 1, y + PLUG_Y + 1, x + PLUG_X + 13 + PIN_STEP + PIN, y + PLUG_Y + 13 + 4 * PIN_STEP + PIN, 0xFF31363E);
        for (int pin = 0; pin < Harness.PINS; pin++) {
            int left = x + pinX(pin);
            int top = y + pinY(pin);
            boolean over = held != null && pinAt(mouseX, mouseY) == pin;
            graphics.fill(left, top, left + PIN, top + PIN, over ? 0xFF6D7887 : 0xFF14171B);
            graphics.fill(left + HOLE - 3, top + HOLE - 3, left + HOLE + 3, top + HOLE + 3, 0xFFC9A24A);
        }
        // The diagram, on paper.
        graphics.fill(x + PAPER_X, y, x + PAPER_X + PAPER_WIDTH, y + 14 + PAPER_ROW * Harness.PINS, 0xFFEDE8DA);
        graphics.fill(x + PAPER_X, y + 11, x + PAPER_X + PAPER_WIDTH, y + 12, 0xFFB9B09A);
        graphics.drawString(font, Component.translatable("tune.reikocars.wires.diagram"), x + PAPER_X + 4, y + 2, 0xFF3A3630, false);
        Component pins = Component.translatable("tune.reikocars.wires.pin");
        graphics.drawString(font, pins, x + PAPER_X + PAPER_WIDTH - 4 - font.width(pins), y + 2, 0xFF3A3630, false);
        List<Integer> diagram = Harness.diagram(screen.part(), screen.engine().part());
        Lead pointed = held != null ? held : leadAt(mouseX, mouseY);
        for (Lead lead : Lead.ALL) {
            int at = y + 14 + lead.ordinal() * PAPER_ROW;
            if (lead == pointed) {
                graphics.fill(x + PAPER_X, at - 1, x + PAPER_X + PAPER_WIDTH, at + PAPER_ROW - 1, 0xFFF6D98A);
            }
            graphics.fill(x + PAPER_X + 4, at + 1, x + PAPER_X + 13, at + 8, 0xFF3A3630);
            graphics.fill(x + PAPER_X + 5, at + 2, x + PAPER_X + 12, at + 7, 0xFF000000 | Harness.COLORS[colors.get(lead.ordinal())]);
            graphics.drawString(font, lead.displayName(), x + PAPER_X + 17, at + 1, 0xFF3A3630, false);
            String number = Integer.toString(diagram.get(lead.ordinal()) + 1);
            graphics.drawString(font, number, x + PAPER_X + PAPER_WIDTH - 4 - font.width(number), at + 1, 0xFF3A3630, false);
        }
        // The wires, from where they come out of the loom to where they go.
        for (Lead lead : Lead.ALL) {
            int color = colors.get(lead.ordinal());
            int from = y + strandY(color);
            graphics.drawString(font, Component.translatable("wire.reikocars." + color), x, from - 4, pin(lead) == Harness.LOOSE ? TuningScreen.INK : TuningScreen.MUTED, false);
            if (lead == held) {
                continue;
            }
            int pin = pin(lead);
            if (pin == Harness.LOOSE) {
                wire(graphics, x + STRAND_X - 18, from, x + STRAND_X, from, color);
                graphics.fill(x + STRAND_X, from - 1, x + STRAND_X + 5, from + 1, 0xFFD98A4A);
            } else {
                wire(graphics, x + STRAND_X - 18, from, x + pinX(pin) + HOLE, y + pinY(pin) + HOLE, color);
            }
        }
        for (int pin = 0; pin < Harness.PINS; pin++) { // (over whatever wires go by)
            String number = Integer.toString(pin + 1);
            graphics.fill(x + pinX(pin) - 1, y + pinY(pin) - 3, x + pinX(pin) + font.width(number) + 1, y + pinY(pin) + 6, 0xFF14171B);
            graphics.drawString(font, number, x + pinX(pin), y + pinY(pin) - 2, 0xFFB6C0CC, false);
        }
        if (held != null) {
            int color = colors.get(held.ordinal());
            wire(graphics, x + STRAND_X - 18, y + strandY(color), x + (int) mouseX, y + (int) mouseY, color);
        }
        verdict(graphics, x + PLUG_X - 24, y + 14 + PAPER_ROW * Harness.PINS + 6);
    }

    /** Whether it runs like this, and what the first thing wrong with it does. */
    private void verdict(GuiGraphics graphics, int x, int y) {
        List<Lead> missing = Harness.missing(screen.inCar(), screen.part(), screen.engine().part());
        Lead wrong = !missing.isEmpty() ? missing.getFirst() : Lead.ALL.stream().filter(lead -> !Harness.isRight(screen.inCar(), screen.part(), screen.engine().part(), lead)).findFirst().orElse(null);
        screen.wrap(graphics, wrong == null ? Component.translatable("tune.reikocars.wires.right") : Component.translatable("tune.reikocars.wires.wrong", wrong.displayName(), wrong.without()), x, y,
                TuningScreen.PAGE_WIDTH - PLUG_X + 24, wrong == null ? TuningScreen.GREEN : wrong.needed ? TuningScreen.RED : TuningScreen.AMBER);
    }

    /** One wire, hanging a little between two points. */
    private static void wire(GuiGraphics graphics, int x0, int y0, int x1, int y1, int color) {
        int paint = 0xFF000000 | Harness.COLORS[color];
        int dark = 0xFF000000 | net.minecraft.util.FastColor.ARGB32.lerp(0.45F, paint, 0xFF000000) & 0xFFFFFF;
        int steps = Math.max(8, (int) (Math.hypot(x1 - x0, y1 - y0) * 1.3));
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= steps; i++) {
                double t = i / (double) steps;
                double ease = t * t * (3.0 - 2.0 * t);
                int px = (int) Math.round(Mth.lerp(t, x0, x1));
                int py = (int) Math.round(Mth.lerp(ease, y0, y1) + 5.0 * Math.sin(Math.PI * t) * Math.min(1.0, Math.abs(x1 - x0) / 40.0));
                if (pass == 0) {
                    graphics.fill(px - 1, py - 1, px + 2, py + 3, dark);
                } else {
                    graphics.fill(px - 1, py - 1, px + 2, py + 1, paint);
                }
            }
        }
    }

    // ---- by hand ----

    private static int pinAt(double x, double y) {
        for (int pin = 0; pin < Harness.PINS; pin++) {
            if (x >= pinX(pin) - 3 && x < pinX(pin) + PIN + 3 && y >= pinY(pin) - 3 && y < pinY(pin) + PIN + 3) {
                return pin;
            }
        }
        return -1;
    }

    /** The wire under the mouse, by its name or its end; or null. */
    private Lead leadAt(double x, double y) {
        int pin = pinAt(x, y);
        for (Lead lead : Lead.ALL) {
            if (pin >= 0 ? pin(lead) == pin : x >= 0 && x < STRAND_X + 10 && Math.abs(y - strandY(colors().get(lead.ordinal()))) < STRAND_STEP / 2.0) {
                return lead;
            }
        }
        int row = (int) Math.floor((y - 13) / PAPER_ROW);
        return x >= PAPER_X && row >= 0 && row < Harness.PINS ? Lead.ALL.get(row) : null;
    }

    private void put(int pin) {
        if (pin(held) != pin) {
            screen.send(TunePayload.WIRE, held.ordinal(), pin, "");
        }
        held = null;
    }

    @Override
    boolean click(double x, double y) {
        if (plugsIn()) {
            return false;
        }
        int pin = pinAt(x, y);
        if (held != null) {
            if (pin >= 0) {
                put(pin);
            } else {
                held = null;
            }
            return true;
        }
        held = x < PAPER_X ? leadAt(x, y) : null;
        if (held != null) {
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.SWITCH_CLICK.get(), 1.3F, 0.3F));
        }
        pressedX = x;
        pressedY = y;
        pressed = held != null;
        return held != null;
    }

    @Override
    void release(double x, double y) {
        if (held == null || !pressed) {
            return;
        }
        pressed = false;
        if (Math.hypot(x - pressedX, y - pressedY) < 5.0) {
            return; // (only clicked: the pin's clicked next)
        }
        int pin = pinAt(x, y);
        put(pin >= 0 ? pin : Harness.LOOSE);
    }

    @Override
    List<Component> tip(double x, double y) {
        Lead lead = plugsIn() || held != null ? null : leadAt(x, y);
        return lead == null || x < PAPER_X ? List.of() : TuningScreen.about(lead.displayName(), Component.translatable("tune.reikocars.wires.without", lead.without()));
    }
}
