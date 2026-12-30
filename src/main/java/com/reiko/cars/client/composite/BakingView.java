package com.reiko.cars.client.composite;

import com.reiko.cars.client.custom.PartPreview;
import com.reiko.cars.composite.Baking;
import com.reiko.cars.custom.Fitted;
import com.reiko.cars.registry.ModSounds;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

/** An autoclave's chart: how hot it's to be and how hot it is, and when the pressure has to come on; and its window, with the part in it. */
final class BakingView extends WorkView {
    private final Baking baking;
    @Nullable
    private final Fitted part;
    /** How hot it's been, step by step. */
    private final float[] was = new float[Baking.TAKES + 1];
    private int steps;

    BakingView(CompositeScreen screen, Baking baking, @Nullable Fitted part) {
        super(screen);
        this.baking = baking;
        this.part = part;
        was[0] = baking.heat();
    }

    @Override
    void started() {
        screen.hum(ModSounds.AUTOCLAVE_HUM.get(), () -> 0.25 + 0.5 * Math.min(1.0F, baking.heat()), () -> 0.8 + 0.25 * baking.heat() + 0.1 * baking.pressure());
    }

    @Override
    int input() {
        int input = screen.holding ? Baking.HEAT : 0;
        if (screen.pressing && canPress()) {
            input |= Baking.PRESSURE;
            net.minecraft.client.Minecraft.getInstance().player.playSound(ModSounds.AUTOCLAVE_VENT.get(), 0.6F, 1.0F);
        }
        return input;
    }

    @Override
    void stepped() {
        steps = Math.min(steps + 1, Baking.TAKES);
        was[steps] = baking.heat();
    }

    @Override
    Component button() {
        return text(baking.opened() < 0.0F ? "pressure_on" : "pressure_is_on");
    }

    @Override
    boolean canPress() {
        return baking.opened() < 0.0F;
    }

    private static int degrees(float heat) {
        return 20 + Math.round(heat * 115.0F);
    }

    @Override
    void draw(GuiGraphics graphics, float partialTick, int x0, int y0, int x1, int y1) {
        var font = screen.font();
        int cx0 = x0 + 92;
        int cx1 = x1 - 8;
        int cy0 = y0 + 12;
        int cy1 = y1 - 20;
        float most = 1.2F;

        // The paper it's drawn on.
        graphics.fill(cx0 - 2, cy0 - 2, cx1 + 2, cy1 + 2, 0xFF0B0C0E);
        graphics.fill(cx0, cy0, cx1, cy1, 0xFFE9E6D6);
        int thin0 = cx0 + Math.round((cx1 - cx0) * Baking.THINS);
        int thin1 = cx0 + Math.round((cx1 - cx0) * Baking.SETS);
        graphics.fill(thin0, cy0, thin1, cy1, 0x503E8BD6);
        for (int i = 1; i < 6; i++) {
            int y = cy1 - Math.round((cy1 - cy0) * i / 6.0F);
            graphics.fill(cx0, y, cx1, y + 1, 0x283A5A50);
        }
        for (int i = 1; i < 10; i++) {
            int x = cx0 + (cx1 - cx0) * i / 10;
            graphics.fill(x, cy0, x + 1, cy1, 0x283A5A50);
        }
        for (int x = cx0; x < cx1; x++) {
            float wants = Baking.wants((x - cx0 + 0.5F) / (cx1 - cx0));
            int y = Math.round(Mth.lerp((wants + baking.slack) / most, cy1, cy0));
            int low = Math.round(Mth.lerp(Math.max(0.0F, wants - baking.slack) / most, cy1, cy0));
            graphics.fill(x, y, x + 1, low, 0x7051B56A);
            int middle = Math.round(Mth.lerp(wants / most, cy1, cy0));
            if (x % 5 < 3) {
                graphics.fill(x, middle, x + 1, middle + 1, 0xFF2B7A41);
            }
        }
        Component when = text("pressure_here");
        if (font.width(when) < thin1 - thin0 + 30) {
            graphics.drawString(font, when, Math.max(cx0 + 2, (thin0 + thin1 - font.width(when)) / 2), cy1 - 10, 0xFF235E9C, false);
        }
        int before = 0;
        for (int i = 0; i <= steps; i++) {
            int x = cx0 + Math.round((cx1 - cx0 - 1.0F) * i / Baking.TAKES);
            int y = Mth.clamp(Math.round(Mth.lerp(was[i] / most, cy1, cy0)), cy0, cy1 - 2);
            int from = i == 0 ? y : Math.min(before, y);
            int to = i == 0 ? y : Math.max(before, y);
            graphics.fill(x, from, x + 2, to + 2, 0xFFC8321E);
            before = y;
        }
        int nowX = cx0 + Math.round((cx1 - cx0 - 1.0F) * steps / Baking.TAKES);
        graphics.fill(nowX, cy0, nowX + 1, cy1, 0x60000000);
        if (baking.opened() >= 0.0F) {
            int x = cx0 + Math.round((cx1 - cx0) * baking.opened());
            graphics.fill(x, cy0, x + 2, cy1, 0xFF1F64AE);
        }

        // The window, and what's behind it.
        int wx = x0 + 44;
        int wy = y0 + 46;
        var consumer = graphics.bufferSource().getBuffer(net.minecraft.client.renderer.RenderType.gui());
        var pose = graphics.pose().last().pose();
        RollingView.spot(consumer, pose, wx, wy, 40.0F, 0xFF9BA2AB, 0xFF5D646E);
        RollingView.spot(consumer, pose, wx, wy, 34.0F, 0xFF23262B, 0xFF16181B);
        graphics.flush();
        float heat = Math.min(1.0F, baking.heat());
        RollingView.spot(graphics.bufferSource().getBuffer(net.minecraft.client.renderer.RenderType.gui()), pose, wx, wy, 33.0F, mix(heat, 0x00FF7A20, 0xB0FF7A20), 0x10FF5A10);
        graphics.flush();
        if (part != null) {
            PartPreview.draw(graphics, part, wx, wy, 54.0F, 40.0F, -40.0F);
        }
        for (int i = 0; i < 8; i++) {
            float angle = (i + 0.5F) * Mth.TWO_PI / 8.0F;
            int bx = wx + Math.round(Mth.cos(angle) * 35.5F);
            int by = wy + Math.round(Mth.sin(angle) * 35.5F);
            graphics.fill(bx - 1, by - 1, bx + 2, by + 2, 0xFF30343A);
            graphics.fill(bx - 1, by - 1, bx + 1, by + 1, 0xFFD5DAE0);
        }

        // Two dials' worth of numbers.
        int y = y0 + 94;
        graphics.drawString(font, text("heat", degrees(baking.heat())), x0 + 6, y, CompositeScreen.PALE, false);
        float off = baking.heat() - Baking.wants(baking.done());
        bar(graphics, x0 + 7, y + 11, x0 + 80, y + 16, baking.heat() / most, Math.abs(off) <= baking.slack ? CompositeScreen.GREEN : off > 0.0F ? CompositeScreen.RED : 0xFF6FB4F0);
        graphics.drawString(font, text("pressure", Math.round(baking.pressure() * 6.0F)), x0 + 6, y + 23, CompositeScreen.PALE, false);
        bar(graphics, x0 + 7, y + 34, x0 + 80, y + 39, baking.pressure(), 0xFF4F9BE0);

        if (screen.phase == CompositeScreen.Phase.WORKING) {
            float done = baking.done();
            boolean now = baking.opened() < 0.0F && done >= Baking.THINS && done <= Baking.SETS;
            String hint = now ? "hint.pressure" : baking.opened() < 0.0F && done > Baking.SETS ? "hint.late" : off < -baking.slack ? "hint.colder" : off > baking.slack ? "hint.hotter" : done < 0.12F ? "hint.bake" : "hint.steady";
            screen.say(graphics, text(hint), (x0 + x1) / 2, y1 - 13, now ? CompositeScreen.AMBER : CompositeScreen.PALE);
        }
    }
}
