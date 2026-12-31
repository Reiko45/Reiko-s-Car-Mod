package com.reiko.cars.client.springs;

import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.springs.Pick;
import com.reiko.cars.springs.SpringDesign;
import com.reiko.cars.springs.SpringShapes;
import com.reiko.cars.springs.SpringWork;
import com.reiko.cars.springs.SpringWork.Stage;
import com.reiko.cars.springs.What;
import java.util.List;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/** What {@link SpringWork} looks like: wire going round a mandrel, a tub of oil, a spring changing color; and two tubes with oil in them, a rod to work up and down, and a gauge. */
final class SpringWorkView {
    private static final int PALE = 0xFFE8EBEF;
    private static final int MUTED = 0xFF98A1AD;
    private static final int GREEN = 0xFF7BD88F;
    private static final int AMBER = 0xFFFFC83D;
    private static final int RED = 0xFFFF7A6B;
    private static final int RIGHT = 0xFF4FBF6B;
    private static final int STEEL = 0xFFC4C9D0;
    private static final int OIL = 0xFFC98A1E;
    /** How far in from the sides a spring that's being wound starts and ends. */
    private static final int EDGE = 62;

    private SpringWorkView() {
    }

    /** Where a hand is, 0 to 1, for the mouse being there. */
    static float aim(SpringWork work, double mouseX, double mouseY, int x0, int y0, int x1, int y1) {
        if (work.stage() == Stage.BLEED) {
            return Mth.clamp((float) (y1 - 58 - mouseY) / (y1 - y0 - 96), 0.0F, 1.0F);
        }
        return Mth.clamp((float) (mouseX - x0 - EDGE) / (x1 - x0 - 2 * EDGE), 0.0F, 1.0F);
    }

    static void draw(GuiGraphics graphics, Font font, SpringWork work, SpringDesign design, boolean holding, float aim, float partialTick, int x0, int y0, int x1, int y1) {
        Stage stage = work.stage();
        if (stage == Stage.OVER) {
            return;
        }
        graphics.drawString(font, SpringScreen.say("stage." + stage.name().toLowerCase(Locale.ROOT)), x0 + 8, y0 + 6, PALE, false);
        List<Stage> all = design.what.isDry() ? List.of(Stage.WIND, Stage.QUENCH, Stage.TEMPER) : work.hasGas() ? List.of(Stage.FILL, Stage.BLEED, Stage.GAS) : List.of(Stage.FILL, Stage.BLEED);
        for (int i = 0; i < all.size(); i++) {
            int x = x1 - 8 - (all.size() - i) * 18;
            int color = all.get(i) == stage ? AMBER : all.indexOf(stage) > i ? RIGHT : 0xFF343A42;
            graphics.fill(x, y0 + 7, x + 15, y0 + 12, 0xFF0D0E10);
            graphics.fill(x + 1, y0 + 8, x + 14, y0 + 11, color);
        }
        String says = switch (stage) {
            case WIND -> wind(graphics, font, work, design, holding, x0, y0, x1, y1);
            case QUENCH -> quench(graphics, font, work, design, x0, y0, x1, y1);
            case TEMPER -> temper(graphics, font, work, design, x0, y0, x1, y1);
            case FILL -> fill(graphics, font, work, design, holding, x0, y0, x1, y1);
            case BLEED -> bleed(graphics, font, work, holding, aim, x0, y0, x1, y1);
            default -> gas(graphics, font, work, holding, x0, y0, x1, y1);
        };
        int color = says.endsWith("good") ? GREEN : says.endsWith("bad") ? RED : says.endsWith("more") ? AMBER : PALE;
        List<FormattedCharSequence> lines = font.split(SpringScreen.say("say." + says), x1 - x0 - 12);
        int top = y1 - lines.size() * 10 - 4;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F);
        graphics.fill(x0, top, x1, y1, 0xD0101418);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), x0 + (x1 - x0 - font.width(lines.get(i))) / 2, top + 3 + i * 10, color, false);
        }
        graphics.pose().popPose();
    }

    /** A tall gauge: how far up it is, a band to be in (from and to, 0 to 1), and what it's of. */
    private static void gauge(GuiGraphics graphics, Font font, String of, float at, float from, float to, int color, int x, int y0, int y1) {
        graphics.fill(x - 1, y0 - 1, x + 13, y1 + 1, 0xFF0A0B0D);
        graphics.fill(x, y0, x + 12, y1, 0xFF262B32);
        int a = Math.round(Mth.lerp(Mth.clamp(from, 0.0F, 1.0F), y1, y0));
        int b = Math.round(Mth.lerp(Mth.clamp(to, 0.0F, 1.0F), y1, y0));
        graphics.fill(x, b, x + 12, a, 0xFF2F6B41);
        int now = Math.round(Mth.lerp(Mth.clamp(at, 0.0F, 1.0F), y1, y0));
        graphics.fill(x + 3, now, x + 9, y1, color);
        graphics.fill(x - 3, now - 1, x + 15, now + 1, PALE);
        Component name = SpringScreen.say("gauge." + of);
        graphics.drawString(font, name, x + 6 - font.width(name) / 2, y1 + 4, MUTED, false);
    }

    private static float shakes(float by) {
        return Mth.sin(Util.getMillis() / 23.0F) * by;
    }

    // ---- springs ----

    private static String wind(GuiGraphics graphics, Font font, SpringWork work, SpringDesign design, boolean holding, int x0, int y0, int x1, int y1) {
        float from = x0 + EDGE;
        float to = x1 - EDGE;
        float cy = y0 + 92.0F;
        float tall = SpringLook.mesh(design, SpringShapes.SHOWN).max[1];
        float scale = (to - from) / tall;
        // The mandrel, between its two ends.
        float r = 0.62F * scale * wide(design);
        graphics.fill((int) from - 26, (int) (cy - r), (int) to + 20, (int) (cy + r), 0xFF4A4F57);
        graphics.fill((int) from - 26, (int) (cy - r), (int) to + 20, (int) (cy - r * 0.45F), 0xFF7A818B);
        graphics.fill((int) from - 26, (int) (cy + r * 0.5F), (int) to + 20, (int) (cy + r), 0xFF2F333A);
        graphics.fill((int) from - 44, (int) cy - 34, (int) from - 24, (int) cy + 40, 0xFF5B1F1A);
        graphics.fill((int) from - 44, (int) cy - 34, (int) from - 40, (int) cy + 40, 0xFF8A3029);
        graphics.fill((int) to + 18, (int) cy - 24, (int) to + 32, (int) cy + 40, 0xFF5B1F1A);
        int turned = Math.round(work.wound() * SpringShapes.WHOLE);
        int steel = FastColor.ARGB32.lerp(work.heat() * 0.45F, 0xFF6B6F78, SpringLook.glow(work.heat()));
        if (turned > 0) {
            SpringLook.draw(graphics, design, SpringShapes.WOUND + turned, from, cy, scale, 90.0F, 0.0F, 0.0F, steel);
        }
        float line = work.line(work.wound());
        float ought = Mth.lerp(line, from, to);
        float hand = Mth.lerp(work.guide(), from, to);
        float off = work.guide() - line;
        boolean near = Math.abs(off) < 0.035F;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 260.0F);
        graphics.drawManaged(() -> {
            // The wire comes down from the forge, through what the hand's got hold of.
            int hot = SpringLook.glow(work.heat());
            float reach = r + scale * 0.12F;
            Ink.line(graphics, hand + 34.0F, y0 + 18.0F, hand, y0 + 40.0F, 3.4F, hot);
            Ink.line(graphics, hand, y0 + 40.0F, Mth.lerp(0.5F, hand, ought), cy - reach, 3.4F, hot);
            Ink.patch(graphics, hand - 6.0F, y0 + 34.0F, hand + 6.0F, y0 + 34.0F, hand + 4.0F, y0 + 46.0F, hand - 4.0F, y0 + 46.0F, near ? GREEN : AMBER);
            // And that's where it ought to be.
            Ink.patch(graphics, ought - 5.0F, cy + 46.0F, ought + 5.0F, cy + 46.0F, ought + 0.5F, cy + 37.0F, ought - 0.5F, cy + 37.0F, near ? RIGHT : RED);
            Ink.line(graphics, ought, y0 + 30.0F, ought, cy + 37.0F, 1.0F, near ? 0x907BD88F : 0x90FFFFFF);
        });
        graphics.pose().popPose();
        gauge(graphics, font, "heat", work.heat(), SpringWork.COLD, 1.0F, SpringLook.glow(work.heat()), x0 + 8, y0 + 30, y1 - 44);
        return !holding ? work.heat() < 0.97F ? "heating" : "wind" : work.heat() < SpringWork.COLD ? "cold_bad" : near ? "winding_good" : off > 0.0F ? "ahead_more" : "behind_more";
    }

    /** How wide its spring is, in the model's pixels. */
    private static float wide(SpringDesign design) {
        return 2.0F * (80.0F + 5.0F * design.get(Pick.WIDTH)) / 110.0F * 0.5F;
    }

    private static String quench(GuiGraphics graphics, Font font, SpringWork work, SpringDesign design, int x0, int y0, int x1, int y1) {
        int cx = (x0 + x1) / 2;
        int bottom = y1 - 24;
        float scale = 62.0F / SpringLook.mesh(design, SpringShapes.SHOWN).max[1];
        float down = work.isDunked() ? Math.min(1.0F, work.soaked() * 5.0F) : 0.0F;
        float foot = Mth.lerp(down, y0 + 92.0F, bottom - 8.0F);
        SpringLook.draw(graphics, design, SpringShapes.SHOWN, cx, foot, scale, 0.0F, 20.0F, 12.0F, SpringLook.glow(work.glow()));
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 260.0F);
        // Tongs, and the tub in front of it.
        graphics.fill(cx - 2, y0 + 16, cx + 2, (int) (foot - 60.0F), STEEL);
        int top = bottom - 62;
        graphics.fill(cx - 62, top + 8, cx + 62, bottom, 0xC01A1510);
        graphics.fill(cx - 62, top + 6, cx + 62, top + 10, 0xFF5C4522);
        graphics.fill(cx - 66, top, cx - 60, bottom + 2, 0xFF3C424B);
        graphics.fill(cx + 60, top, cx + 66, bottom + 2, 0xFF3C424B);
        graphics.fill(cx - 66, bottom, cx + 66, bottom + 4, 0xFF2A2F36);
        if (work.isDunked() && work.soaked() < SpringWork.STEAMS) {
            graphics.drawManaged(() -> {
                for (int i = 0; i < 9; i++) {
                    float t = (Util.getMillis() / 900.0F + i * 0.37F) % 1.0F;
                    Ink.disc(graphics, cx - 34 + i * 8.5F + shakes(2.0F), top + 6 - t * 44.0F, 3.0F + 5.0F * t, (int) (110.0F * (1.0F - t)) << 24 | 0xD8DDE4);
                    Ink.disc(graphics, cx - 30 + i * 7.5F, bottom - 6 - t * 44.0F, 1.6F, 0xB0E8D9A8);
                }
            });
        }
        graphics.pose().popPose();
        if (!work.isDunked()) {
            gauge(graphics, font, "glow", work.glow(), work.dips() - 0.03F, work.dips() + 0.03F, SpringLook.glow(work.glow()), x0 + 14, y0 + 30, y1 - 44);
            float off = work.glow() - work.dips();
            return off > 0.06F ? "too_hot" : off < -0.03F ? "too_cool_bad" : "dunk_good";
        }
        gauge(graphics, font, "soaked", work.soaked(), SpringWork.STEAMS, 1.0F, 0xFF6FA6D8, x0 + 14, y0 + 30, y1 - 44);
        return work.soaked() < SpringWork.STEAMS ? "steaming" : "soaked_good";
    }

    private static String temper(GuiGraphics graphics, Font font, SpringWork work, SpringDesign design, int x0, int y0, int x1, int y1) {
        int cx = (x0 + x1) / 2;
        float scale = 92.0F / SpringLook.mesh(design, SpringShapes.SHOWN).max[1];
        SpringLook.draw(graphics, design, SpringShapes.SHOWN, cx, y0 + 124.0F, scale, 0.0F, 20.0F, 12.0F, SpringLook.temper(work.warm()));
        // Every color it goes, and the one to stop at.
        int left = x0 + 50;
        int right = x1 - 50;
        int y = y0 + 138;
        graphics.fill(left - 1, y - 1, right + 1, y + 11, 0xFF0A0B0D);
        for (int x = left; x < right; x++) {
            graphics.fill(x, y, x + 1, y + 10, SpringLook.temper((float) (x - left) / (right - left)));
        }
        int wants = left + Math.round(work.wantsWarm() * (right - left));
        int near = Math.round(0.024F * (right - left));
        graphics.fill(wants - near - 1, y - 4, wants - near, y + 14, PALE);
        graphics.fill(wants + near, y - 4, wants + near + 1, y + 14, PALE);
        graphics.fill(wants - near, y - 4, wants + near, y - 2, PALE);
        graphics.fill(wants - near, y + 12, wants + near, y + 14, PALE);
        float now = left + work.warm() * (right - left);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 260.0F);
        graphics.drawManaged(() -> Ink.patch(graphics, now - 5.0F, y - 12.0F, now + 5.0F, y - 12.0F, now + 0.5F, y - 3.0F, now - 0.5F, y - 3.0F, AMBER));
        graphics.pose().popPose();
        float off = work.warm() - work.wantsWarm();
        return Math.abs(off) <= 0.024F ? "pull_good" : off < 0.0F ? "warming" : "too_blue_bad";
    }

    // ---- and what has oil in it ----

    private static String fill(GuiGraphics graphics, Font font, SpringWork work, SpringDesign design, boolean holding, int x0, int y0, int x1, int y1) {
        int top = y0 + 44;
        int bottom = y1 - 28;
        for (int side = 0; side < SpringWork.SIDES; side++) {
            int cx = (x0 + x1) / 2 + (side == 0 ? -56 : 56);
            int half = design.what == What.FORK ? 13 : 19;
            boolean now = side == work.side();
            graphics.fill(cx - half - 4, top - 6, cx + half + 4, bottom + 4, 0xFF6B727C);
            graphics.fill(cx - half - 4, top - 6, cx - half - 1, bottom + 4, 0xFF9AA1AB);
            graphics.fill(cx - half, top - 6, cx + half, bottom, 0xFF1A1E23);
            float level = side < work.side() ? work.wants(side) : now ? work.level() : 0.0F;
            int y = Math.round(Mth.lerp(level, bottom, top));
            graphics.fillGradient(cx - half, y, cx + half, bottom, OIL, 0xFF7A4E0C);
            if (level > 0.0F) {
                graphics.fill(cx - half, y, cx + half, y + 1, 0xFFFFD27A);
            }
            int wants = Math.round(Mth.lerp(work.wants(side), bottom, top));
            int color = !now ? 0xFF5B6674 : Math.abs(work.level() - work.wants(side)) < 0.02F ? GREEN : PALE;
            graphics.fill(cx - half - 12, wants, cx + half + 12, wants + 1, color);
            graphics.fill(cx + half + 12, wants - 2, cx + half + 15, wants + 3, color);
            Component name = SpringScreen.say(side == 0 ? "side.left" : "side.right");
            graphics.drawString(font, name, cx - font.width(name) / 2, bottom + 8, now ? PALE : MUTED, false);
            if (now && holding && !work.isPaused()) {
                graphics.pose().pushPose();
                graphics.pose().translate(0.0F, 0.0F, 200.0F);
                float wide = 1.2F + 2.6F * work.level();
                graphics.drawManaged(() -> {
                    Ink.line(graphics, cx + 2.0F, y0 + 26.0F, cx + shakes(0.4F), y, wide, OIL);
                    Ink.patch(graphics, cx + 2.0F, y0 + 22.0F, cx + 30.0F, y0 + 8.0F, cx + 42.0F, y0 + 24.0F, cx + 14.0F, y0 + 34.0F, 0xFFB3261E);
                    Ink.patch(graphics, cx, y0 + 25.0F, cx + 4.0F, y0 + 21.0F, cx + 15.0F, y0 + 26.0F, cx + 13.0F, y0 + 31.0F, 0xFFD9DDE3);
                });
                graphics.pose().popPose();
            }
        }
        float off = work.level() - work.wants(Math.min(work.side(), SpringWork.SIDES - 1));
        return work.isPaused() ? "fill" : !holding ? work.side() == 0 ? "fill" : "fill_other" : off > 0.02F ? "spill_bad" : off > -0.05F ? "full_good" : "filling";
    }

    private static String bleed(GuiGraphics graphics, Font font, SpringWork work, boolean holding, float aim, int x0, int y0, int x1, int y1) {
        int cx = (x0 + x1) / 2;
        int bottom = y1 - 24;
        int travel = y1 - y0 - 96;
        int seal = bottom - travel - 12;
        float up = work.rod();
        int piston = Math.round(bottom - 10 - up * (travel - 8));
        graphics.fill(cx - 25, seal, cx + 25, bottom + 4, 0xFF6B727C);
        graphics.fill(cx - 25, seal, cx - 21, bottom + 4, 0xFF9AA1AB);
        graphics.fillGradient(cx - 20, seal + 6, cx + 20, bottom, OIL, 0xFF8A5A10);
        graphics.fill(cx - 3, y0 + 26 + Math.round((1.0F - up) * (seal - y0 - 40)), cx + 3, piston, 0xFFD9DDE3);
        graphics.fill(cx - 1, y0 + 26 + Math.round((1.0F - up) * (seal - y0 - 40)), cx, piston, 0xFFFFFFFF);
        graphics.fill(cx - 20, piston, cx + 20, piston + 8, 0xFF3C424B);
        graphics.fill(cx - 20, piston, cx + 20, piston + 2, 0xFF7A818B);
        int grip = y0 + 22 + Math.round((1.0F - up) * (seal - y0 - 40));
        graphics.fill(cx - 22, grip, cx + 22, grip + 7, holding ? 0xFFD8322C : 0xFF8A3029);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 200.0F);
        // What air there's left in it, and what's been whipped in again.
        int bubbles = Math.round(22.0F * (1.0F - work.bled())) + Math.round(26.0F * work.froth());
        graphics.drawManaged(() -> {
            for (int i = 0; i < bubbles; i++) {
                float t = (Util.getMillis() / (1500.0F + 90.0F * (i % 7)) + i * 0.618F) % 1.0F;
                float x = cx - 16 + (i * 13.7F % 32.0F) + Mth.sin(t * 9.0F + i) * 1.5F;
                float y = Mth.lerp(t, bottom - 3, seal + 9);
                Ink.disc(graphics, x, y, 1.0F + i % 3 * 0.6F, 0xC0FFF1CE);
            }
            // Which way it's to go next.
            float way = work.isUp() ? -1.0F : 1.0F;
            for (int i = 0; i < 3; i++) {
                float y = Mth.lerp(0.5F, seal, bottom) + way * (i * 9.0F - 9.0F + Util.getMillis() / 60.0F % 9.0F);
                Ink.patch(graphics, cx + 40.0F, y, cx + 47.0F, y + way * 6.0F, cx + 54.0F, y, cx + 47.0F, y + way * 3.0F, 0xFFAEB7C2);
            }
        });
        graphics.pose().popPose();
        float speed = Math.abs(work.speed()) / (SpringWork.FROTHS * 2.0F);
        gauge(graphics, font, "speed", speed, 0.08F, 0.5F, speed > 0.5F ? RED : GREEN, x0 + 14, y0 + 30, y1 - 44);
        gauge(graphics, font, "air", 1.0F - work.bled(), 0.0F, 0.02F, 0xFFFFF1CE, x1 - 30, y0 + 30, y1 - 44);
        return speed > 0.5F ? "froth_bad" : !holding ? "bleed" : work.isUp() ? "bleed_up" : "bleed_down";
    }

    private static String gas(GuiGraphics graphics, Font font, SpringWork work, boolean holding, int x0, int y0, int x1, int y1) {
        int cx = (x0 + x1) / 2 + 26;
        int cy = y0 + 88;
        float radius = 50.0F;
        int bottle = x0 + 60;
        graphics.fill(bottle - 18, y0 + 56, bottle + 18, y1 - 26, 0xFF2F6B8A);
        graphics.fill(bottle - 18, y0 + 56, bottle - 12, y1 - 26, 0xFF5C9DBD);
        graphics.fill(bottle - 6, y0 + 42, bottle + 6, y0 + 56, 0xFFB59A4A);
        graphics.fill(bottle - 14, y0 + 38, bottle + 14, y0 + 43, holding ? 0xFFD8322C : 0xFF8A3029);
        float at = work.gas();
        float wants = work.wantsGas();
        graphics.drawManaged(() -> {
            Ink.line(graphics, bottle + 6, y0 + 49, cx - radius, cy + 20, 3.0F, 0xFF3A3D42);
            Ink.disc(graphics, cx, cy, radius + 4.0F, 0xFF8D949E);
            Ink.disc(graphics, cx, cy, radius, 0xFFF1EFE6);
            Ink.arc(graphics, cx, cy, radius - 12.0F, radius - 3.0F, turn(wants - 0.022F), turn(wants + 0.022F), RIGHT);
            for (int i = 0; i <= 20; i++) {
                float a = turn(i / 20.0F) * Mth.TWO_PI;
                float in = i % 5 == 0 ? radius - 11.0F : radius - 7.0F;
                Ink.line(graphics, cx + Mth.sin(a) * in, cy - Mth.cos(a) * in, cx + Mth.sin(a) * (radius - 3.0F), cy - Mth.cos(a) * (radius - 3.0F), i % 5 == 0 ? 1.6F : 0.9F, 0xFF2B2E33);
            }
        });
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 5.0F);
        graphics.drawManaged(() -> {
            float a = turn(at) * Mth.TWO_PI + (holding ? shakes(0.012F) : 0.0F);
            Ink.line(graphics, cx - Mth.sin(a) * 9.0F, cy + Mth.cos(a) * 9.0F, cx + Mth.sin(a) * (radius - 6.0F), cy - Mth.cos(a) * (radius - 6.0F), 2.2F, 0xFFB3261E);
            Ink.disc(graphics, cx, cy, 4.0F, 0xFF2B2E33);
        });
        graphics.pose().popPose();
        Component side = SpringScreen.say(work.side() == 0 ? "side.left" : "side.right");
        graphics.drawString(font, side, cx - font.width(side) / 2, cy + 22, 0xFF2B2E33, false);
        float off = at - wants;
        return !holding && at <= 0.0F ? work.side() == 0 ? "gas" : "gas_other" : off > 0.02F ? "gas_bad" : off > -0.1F ? "gas_good" : "charging";
    }

    /** Where on the dial that much is, in turns clockwise from the top. */
    private static float turn(float share) {
        return Mth.lerp(share, -0.36F, 0.36F);
    }
}
