package com.reiko.cars.client.custom;

import com.reiko.cars.custom.BuildStats;
import com.reiko.cars.custom.Craft;
import com.reiko.cars.custom.CustomCar;
import com.reiko.cars.custom.PartKind;
import com.reiko.cars.custom.Worth;
import com.reiko.economy.api.EconomyApi;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

/**
 * What a custom car is, beside a screen it's bought or sold on: its picture, turning, what it can do, and what it's worth, part by
 * part. (An ordinary car needs none: they're all the same.)
 */
public final class CustomCarCard {
    public static final int WIDTH = 116;
    private static final int GAP = 3;
    private static final int LABEL = 0xFF404040;
    private static final int MUTED = 0xFF6B6B6B;
    private static final int GREEN = 0xFF2E7D32;
    private static final int RED = 0xFFB3261E;
    private static final int SIGNED = 0xFF8A5A00;

    private record Line(FormattedCharSequence label, @Nullable Component value, int color) {
        Line(Component label, @Nullable Component value, int color) {
            this(label.getVisualOrderText(), value, color);
        }
    }

    private CustomCarCard() {
    }

    /** The custom car whose entity has {@code id}, or null if it's another sort of car (or out of sight). */
    @Nullable
    public static CustomCar find(int id) {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level != null && minecraft.level.getEntity(id) instanceof CustomCar car ? car : null;
    }

    /** Where a screen {@code imageWidth} wide goes so there's room for this at its right: in the middle, or as far left as it takes. */
    public static int makeRoom(int width, int imageWidth, int leftPos) {
        return Math.max(2, Math.min(leftPos, width - imageWidth - GAP - WIDTH - 2));
    }

    public static Rect2i area(CustomCar car, int leftPos, int topPos, int imageWidth) {
        return new Rect2i(leftPos + imageWidth + GAP, topPos, WIDTH, height(lines(car)));
    }

    private static int height(List<Line> lines) {
        return 66 + lines.size() * 10;
    }

    /** Draws it to the right of a screen at (leftPos, topPos). */
    public static void draw(GuiGraphics graphics, CustomCar car, int leftPos, int topPos, int imageWidth) {
        Font font = Minecraft.getInstance().font;
        int x = leftPos + imageWidth + GAP;
        List<Line> lines = lines(car);
        panel(graphics, x, topPos, WIDTH, height(lines));
        graphics.fill(x + 5, topPos + 5, x + WIDTH - 5, topPos + 58, 0xFF2B2F36);
        graphics.enableScissor(x + 5, topPos + 5, x + WIDTH - 5, topPos + 58);
        PartPreview.draw(graphics, car.carType(), car.build(), car.color(), car.livery(), car.wrap(), car.stripes(), x + WIDTH / 2.0F, topPos + 33.0F, 84.0F, Util.getMillis() / 40.0F % 360.0F);
        graphics.disableScissor();
        int y = topPos + 62;
        for (Line line : lines) {
            graphics.drawString(font, line.label, x + 6, y, line.value == null ? line.color : LABEL, false);
            if (line.value != null) {
                graphics.drawString(font, line.value, x + WIDTH - 6 - font.width(line.value), y, line.color, false);
            }
            y += 10;
        }
    }

    public static void panel(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, 0xFF000000);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xFFFFFFFF);
        graphics.fill(x + 3, y + 3, x + width - 1, y + height - 1, 0xFF555555);
        graphics.fill(x + 3, y + 3, x + width - 3, y + height - 3, 0xFFC6C6C6);
    }

    private static List<Line> lines(CustomCar car) {
        List<Line> out = new ArrayList<>();
        BuildStats stats = car.stats();
        for (Component line : stats.lines().stream().limit(3).toList()) {
            Minecraft.getInstance().font.split(line, WIDTH - 12).forEach(part -> out.add(new Line(part, null, MUTED)));
        }
        if (!stats.canRun()) {
            out.add(new Line(Component.translatable("gui.reikocars.worth.wont_run"), null, RED));
        }
        for (Component line : Craft.lines(car.build())) {
            Minecraft.getInstance().font.split(line.copy().withStyle(net.minecraft.ChatFormatting.RESET), WIDTH - 12).forEach(part -> out.add(new Line(part, null, SIGNED)));
        }
        Worth worth = Worth.of(car);
        for (PartKind.Group group : PartKind.Group.values()) {
            long value = worth.parts().getOrDefault(group, 0L);
            if (value > 0) {
                out.add(new Line(group == PartKind.Group.FRAMES ? Component.translatable("gui.reikocars.worth.frame") : group.displayName(), money(value), MUTED));
            }
        }
        add(out, "gui.reikocars.worth.wear", worth.wear());
        add(out, stats.canRun() ? "gui.reikocars.worth.class" : "gui.reikocars.worth.unfinished", worth.build());
        add(out, "gui.reikocars.worth.dirt", worth.dirt());
        add(out, "gui.reikocars.worth.care", worth.care());
        out.add(new Line(Component.translatable("gui.reikocars.worth.total"), money(worth.total()), LABEL));
        return out;
    }

    private static void add(List<Line> out, String key, long cents) {
        if (cents != 0) {
            out.add(new Line(Component.translatable(key), Component.literal(cents > 0 ? "+" : "-").append(money(Math.abs(cents))), cents > 0 ? GREEN : RED));
        }
    }

    private static Component money(long cents) {
        return Component.literal(EconomyApi.get().format(cents));
    }
}
