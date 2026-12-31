package com.reiko.cars.client.dyno;

import com.reiko.cars.dyno.DynoRun;
import com.reiko.cars.fuel.Plug;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/**
 * A dyno's graph on a screen: horsepower and torque up the side, on one scale of numbers, over the revs along the bottom. The run
 * before is drawn behind in the same two colors, dimmed. With something blowing into it, there's how hard as well: along the bottom, on a scale of its own;
 * and with a carburetor that somebody's built, what color its plugs are, along the top; and with nitrous that somebody's built, a third line for how much there'd be with that on.
 */
final class DynoGraph {
    static final int SURFACE = 0xFF14171C;
    static final int GRID = 0xFF272C34;
    static final int AXIS = 0xFF4A515C;
    static final int INK = 0xFFE8EBEF;
    static final int MUTED = 0xFF98A1AD;
    static final int POWER = 0xFF3987E5;
    static final int TORQUE = 0xFFD95926;
    static final int POWER_BEFORE = 0xFF2A4A74;
    static final int TORQUE_BEFORE = 0xFF6E3A25;
    static final int CRITICAL = 0xFFFF5A4A;
    static final int BOOST = 0xFF2FA08C;
    static final int SPRAYED = 0xFFB07CF0;
    /** How much of the graph the most boost there was comes up to. */
    private static final float BOOST_SHARE = 0.26F;

    private final int x0;
    private final int y0;
    private final int x1;
    private final int y1;

    DynoGraph(int x0, int y0, int x1, int y1) {
        this.x0 = x0;
        this.y0 = y0;
        this.x1 = x1;
        this.y1 = y1;
    }

    /** The top of the scale both runs fit under: a round number. */
    static float top(DynoRun run, @Nullable DynoRun before) {
        float most = Math.max(50.0F, Math.max(run.highest(), before == null ? 0.0F : before.highest()) * 1.06F);
        float step = step(most);
        return (float) Math.ceil(most / step) * step;
    }

    /** A round number that goes into {@code most} four to eight times. */
    private static float step(float most) {
        float step = 10.0F;
        for (float next : new float[] {20.0F, 25.0F, 50.0F, 100.0F, 200.0F, 250.0F, 500.0F}) {
            if (most / step > 6.0F) {
                step = next;
            }
        }
        return step;
    }

    void draw(GuiGraphics graphics, Font font, DynoRun run, @Nullable DynoRun before, double progress, int mouseX, int mouseY) {
        float most = top(run, before);
        float revs = Math.max(run.redline(), before == null ? 0.0F : before.redline());
        float step = step(most);
        for (float value = 0.0F; value <= most + 0.5F; value += step) {
            int y = y(value, most);
            graphics.fill(x0, y, x1, y + 1, value == 0.0F ? AXIS : GRID);
            String label = Integer.toString(Math.round(value));
            graphics.drawString(font, label, x0 - 3 - font.width(label), y - 4, MUTED, false);
        }
        int thousands = revs > 6500.0F ? 2000 : 1000;
        for (int rpm = 0; rpm <= revs; rpm += thousands) {
            int x = x(rpm, revs);
            graphics.fill(x, y1, x + 1, y1 + 3, AXIS);
            if (rpm == 0) {
                continue; // (where it says they're thousands)
            }
            String label = Integer.toString(rpm / 1000);
            graphics.drawString(font, label, x - font.width(label) / 2, y1 + 5, MUTED, false);
        }
        if (before != null) {
            curve(graphics, before, false, 1.0, most, revs, TORQUE_BEFORE, 1);
            curve(graphics, before, true, 1.0, most, revs, POWER_BEFORE, 1);
        }
        boost(graphics, run, progress, revs);
        mixture(graphics, run, progress, revs);
        curve(graphics, run, false, progress, most, revs, TORQUE, 2);
        sprayed(graphics, run, progress, most, revs);
        curve(graphics, run, true, progress, most, revs, POWER, 2);
        knock(graphics, run, progress, revs);
        if (mouseX >= x0 && mouseX <= x1 && mouseY >= y0 && mouseY <= y1) {
            hover(graphics, font, run, progress, most, revs, mouseX, mouseY);
        }
    }

    private int x(float rpm, float revs) {
        return x0 + Math.round((x1 - x0) * rpm / revs);
    }

    private int y(float value, float most) {
        return y1 - Math.round((y1 - y0) * value / most);
    }

    /** What {@code run} made at {@code rpm}, between the points it was measured at. */
    private static float at(DynoRun run, float rpm, boolean power) {
        float point = rpm / run.redline() * (DynoRun.POINTS - 1);
        int i = Mth.clamp((int) point, run.first(), DynoRun.POINTS - 2);
        float a = power ? run.power()[i] : run.torque(i);
        float b = power ? run.power()[i + 1] : run.torque(i + 1);
        return Mth.lerp(Mth.clamp(point - i, 0.0F, 1.0F), a, b);
    }

    /** How far along the revs there's anything to draw. */
    private static float last(DynoRun run, double progress) {
        return (float) Math.min(run.rpm(run.reached() - 1), run.redline() * progress);
    }

    /** One column of dots at a time, each from where the line was to where it is. */
    private void curve(GuiGraphics graphics, DynoRun run, boolean power, double progress, float most, float revs, int color, int thick) {
        int from = x(run.rpm(run.first()), revs);
        int to = x(last(run, progress), revs);
        int last = -1;
        for (int x = from; x <= to; x++) {
            int y = y(at(run, (x - x0) * revs / (x1 - x0), power), most);
            int high = last < 0 ? y : Math.min(y, last + (last < y ? 1 : 0));
            int low = last < 0 ? y : Math.max(y, last - (last > y ? 1 : 0));
            graphics.fill(x, high, x + 1, low + thick, color);
            last = y;
        }
    }

    /** What there'd be with the nitrous on, wherever that's more than without it: with a shade from the one line to the other. */
    private void sprayed(GuiGraphics graphics, DynoRun run, double progress, float most, float revs) {
        if (run.mostSprayed() <= 0.0F) {
            return;
        }
        int last = -1;
        for (int x = x(run.rpm(run.first()), revs); x <= x(last(run, progress), revs); x++) {
            float rpm = (x - x0) * revs / (x1 - x0);
            int without = y(at(run, rpm, true), most);
            int y = Math.min(without, y(sprayed(run, rpm), most));
            int from = last < 0 ? y : Math.min(y, last + (last < y ? 1 : 0));
            int to = last < 0 ? y : Math.max(y, last - (last > y ? 1 : 0));
            graphics.fill(x, y, x + 1, without, 0x28B07CF0);
            if (y < without || last >= 0 && last < without) {
                graphics.fill(x, from, x + 1, to + 2, SPRAYED);
            }
            last = y;
        }
    }

    private static float sprayed(DynoRun run, float rpm) {
        float point = rpm / run.redline() * (DynoRun.POINTS - 1);
        int i = Mth.clamp((int) point, run.first(), DynoRun.POINTS - 2);
        return Mth.lerp(Mth.clamp(point - i, 0.0F, 1.0F), run.sprayed()[i], run.sprayed()[i + 1]);
    }

    /** What boost there was, as a line of its own with a shade under it. */
    private void boost(GuiGraphics graphics, DynoRun run, double progress, float revs) {
        float most = run.mostBoost();
        if (most < 0.5F) {
            return;
        }
        for (int x = x(run.rpm(run.first()), revs); x <= x(last(run, progress), revs); x++) {
            int up = Math.round((y1 - y0) * BOOST_SHARE * boost(run, (x - x0) * revs / (x1 - x0)) / most);
            graphics.fill(x, y1 - up, x + 1, y1, 0x302FA08C);
            graphics.fill(x, y1 - up, x + 1, y1 - up + 1, BOOST);
        }
    }

    private static float boost(DynoRun run, float rpm) {
        float point = rpm / run.redline() * (DynoRun.POINTS - 1);
        int i = Mth.clamp((int) point, 0, DynoRun.POINTS - 2);
        return Mth.lerp(Mth.clamp(point - i, 0.0F, 1.0F), run.boost()[i], run.boost()[i + 1]);
    }

    /** A strip along the top in the color the plugs came out at those revs, for what's been built by hand to feed it. */
    private void mixture(GuiGraphics graphics, DynoRun run, double progress, float revs) {
        for (int x = x(run.rpm(run.first()), revs); x <= x(last(run, progress), revs); x++) {
            Plug plug = run.plug((x - x0) * revs / (x1 - x0));
            if (plug == null) {
                return;
            }
            graphics.fill(x, y0 - 1, x + 1, y0 + 3, 0xFF000000 | plug.color);
            graphics.fill(x, y0 + 3, x + 1, y0 + 4, 0xFF000000 | plug.ink);
        }
    }

    /** A red bar along the bottom, wherever it knocked. */
    private void knock(GuiGraphics graphics, DynoRun run, double progress, float revs) {
        for (int x = x(run.rpm(run.first()), revs); x <= x(last(run, progress), revs); x++) {
            if (knock(run, (x - x0) * revs / (x1 - x0)) > 1.0F) {
                graphics.fill(x, y1 - 3, x + 1, y1, CRITICAL);
            }
        }
    }

    private static float knock(DynoRun run, float rpm) {
        return run.knock()[Mth.clamp(Math.round(rpm / run.redline() * (DynoRun.POINTS - 1)), 0, DynoRun.POINTS - 1)];
    }

    private void hover(GuiGraphics graphics, Font font, DynoRun run, double progress, float most, float revs, int mouseX, int mouseY) {
        float rpm = (mouseX - x0) * revs / (x1 - x0);
        if (rpm < run.rpm(run.first()) || rpm > last(run, progress)) {
            return;
        }
        float power = at(run, rpm, true);
        float torque = at(run, rpm, false);
        graphics.fill(mouseX, y0, mouseX + 1, y1, 0x60FFFFFF);
        dot(graphics, mouseX, y(torque, most), TORQUE);
        dot(graphics, mouseX, y(power, most), POWER);
        List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>(List.of(net.minecraft.network.chat.Component.literal(com.reiko.cars.custom.PartText.rpm(rpm) + " rpm"),
                net.minecraft.network.chat.Component.literal(Math.round(power) + " hp").withColor(0x7FB4F2),
                net.minecraft.network.chat.Component.literal(Math.round(torque) + " Nm").withColor(0xF08E63)));
        if (run.mostSprayed() > 0.0F && sprayed(run, rpm) > power + 1.0F) {
            dot(graphics, mouseX, y(sprayed(run, rpm), most), SPRAYED);
            lines.add(2, net.minecraft.network.chat.Component.translatable("gui.reikocars.dyno.sprayed_at", Math.round(sprayed(run, rpm))).withColor(0xCDA8FF));
        }
        if (run.mostBoost() >= 0.5F) {
            lines.add(net.minecraft.network.chat.Component.literal(String.format(java.util.Locale.ROOT, "%.1f psi", boost(run, rpm))).withColor(0x6FD3C2));
        }
        Plug plug = run.plug(rpm);
        if (plug != null) {
            lines.add(net.minecraft.network.chat.Component.translatable("gui.reikocars.dyno.mixture_at", plug.displayName()).withColor(plug.ink));
        }
        float knock = knock(run, rpm);
        if (knock > 0.0F) {
            lines.add(net.minecraft.network.chat.Component.translatable("gui.reikocars.dyno.knock_at", Math.round(knock * 100.0F)).withColor(knock > 1.0F ? 0xFF5A4A : 0x98A1AD));
        }
        graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
    }

    /** With a ring of the background round it, to stand clear of the line. */
    private static void dot(GuiGraphics graphics, int x, int y, int color) {
        graphics.fill(x - 3, y - 2, x + 4, y + 4, SURFACE);
        graphics.fill(x - 2, y - 1, x + 3, y + 3, color);
    }
}
