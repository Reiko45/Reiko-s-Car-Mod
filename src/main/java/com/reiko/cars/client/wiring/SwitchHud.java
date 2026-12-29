package com.reiko.cars.client.wiring;

import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.wiring.Circuit;
import com.reiko.cars.wiring.Source;
import com.reiko.cars.wiring.Wiring;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** A car's switches, over the hotbar while their key's held, with the number that flips each; and beside the crosshair, what the one that's looked at does. */
public final class SwitchHud {
    private static final int TILE = 62;
    private static final int HIGH = 24;
    private static final int GAP = 2;

    private SwitchHud() {
    }

    public static void draw(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        CustomCar car = minecraft.options.hideGui || minecraft.screen != null ? null : WiringClient.inFront(minecraft);
        if (car == null) {
            return;
        }
        if (WiringClient.isHandy() && Wiring.switches(car) > 0) {
            panel(graphics, minecraft.font, car);
        }
        int at = WiringClient.aimed();
        if (at == PanelView.NOTHING) {
            return;
        }
        int x = graphics.guiWidth() / 2 + 12;
        int y = graphics.guiHeight() / 2 - 10;
        Component name;
        Component does;
        int color = 0xFF5BE37D;
        if (at == PanelView.FUSE_BOX) {
            name = car.build().part(com.reiko.cars.custom.PartSlot.FUSE_BOX).displayName();
            does = Component.translatable("custom.reikocars.panel.wiring");
        } else {
            boolean on = car.isOn(Source.ALL[at]);
            name = Component.literal((at + 1) + " ").append(car.wiring().label(car, at));
            Circuit bad = trouble(car, at);
            if (bad != null) {
                does = Component.translatable(bad.state() == Circuit.State.BURNT ? "gui.reikocars.wiring.burnt" : Wiring.hasBreakers(car) ? "gui.reikocars.wiring.tripped"
                        : bad.fuse() == 0 ? "hud.reikocars.switch.no_fuse" : "gui.reikocars.wiring.blown");
                color = 0xFFFF7A6A;
            } else {
                does = Component.translatable(car.wiring().springs(at) ? "hud.reikocars.switch.hold" : on ? "hud.reikocars.switch.off" : "hud.reikocars.switch.on",
                        minecraft.options.keyUse.getTranslatedKeyMessage());
            }
        }
        int wide = Math.max(minecraft.font.width(name), minecraft.font.width(does));
        graphics.fill(x - 3, y - 3, x + wide + 3, y + 20, 0xA0101216);
        graphics.drawString(minecraft.font, name, x, y, 0xFFFFFFFF, true);
        graphics.drawString(minecraft.font, does, x, y + 10, color, true);
    }

    /** A circuit that switch {@code index} would turn on if there were nothing wrong with it, or null if there isn't any. */
    @org.jetbrains.annotations.Nullable
    private static Circuit trouble(CustomCar car, int index) {
        for (int i = 0; i < Wiring.box(car); i++) {
            Circuit circuit = car.wiring().circuit(i);
            if (circuit.source() == Source.ALL[index] && circuit.devices() != 0 && !circuit.isLive()) {
                return circuit;
            }
        }
        return null;
    }

    private static void panel(GuiGraphics graphics, Font font, CustomCar car) {
        int count = Wiring.switches(car);
        int columns = Math.min(5, count);
        int rows = (count + columns - 1) / columns;
        int wide = columns * (TILE + GAP) + GAP;
        int left = (graphics.guiWidth() - wide) / 2;
        int top = graphics.guiHeight() - 68 - rows * (HIGH + GAP);
        graphics.fill(left - 2, top - 2, left + wide + 2, top + rows * (HIGH + GAP) + GAP + 2, 0xD0141619);
        graphics.renderOutline(left - 2, top - 2, wide + 4, rows * (HIGH + GAP) + GAP + 4, 0x60FFFFFF);
        for (int i = 0; i < count; i++) {
            int x = left + GAP + i % columns * (TILE + GAP);
            int y = top + GAP + i / columns * (HIGH + GAP);
            boolean on = car.isOn(Source.ALL[i]);
            boolean spare = car.wiring().first(car, Source.ALL[i]) == null;
            Circuit bad = trouble(car, i);
            graphics.fill(x, y, x + TILE, y + HIGH, on ? 0xFF56606C : 0xFF2B2F35);
            graphics.fill(x, y + HIGH - 2, x + TILE, y + HIGH, colors(car, i));
            graphics.drawString(font, Integer.toString((i + 1) % 10), x + 4, y + 3, 0xFFFFD54F, true);
            graphics.fill(x + TILE - 8, y + 4, x + TILE - 4, y + 8, bad != null ? 0xFFE0352F : on ? 0xFFFFC24A : 0xFF14161A);
            String label = car.wiring().label(car, i).getString();
            if (font.width(label) > TILE - 6) {
                label = font.plainSubstrByWidth(label, TILE - 10) + "..";
            }
            graphics.drawString(font, label, x + 4, y + 13, spare ? 0xFF7C858F : on ? 0xFFFFFFFF : 0xFFD0D5DA, false);
        }
    }

    private static int colors(CustomCar car, int index) {
        List<Integer> found = new ArrayList<>();
        for (int i = 0; i < Wiring.box(car); i++) {
            if (car.wiring().circuit(i).source() == Source.ALL[index]) {
                found.add(0xFF000000 | PanelView.wire(car.wiring().circuit(i)));
            }
        }
        return found.isEmpty() ? 0xFF1B1E22 : found.getFirst();
    }
}
