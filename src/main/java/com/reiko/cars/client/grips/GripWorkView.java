package com.reiko.cars.client.grips;

import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.glass.ShapeMaker;
import com.reiko.cars.grips.Choice;
import com.reiko.cars.grips.Covering;
import com.reiko.cars.grips.GripDesign;
import com.reiko.cars.grips.GripForm;
import com.reiko.cars.grips.GripWork;
import com.reiko.cars.grips.GripWork.Stage;
import com.reiko.cars.grips.Stuff;
import java.util.List;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/** What {@link GripWork} looks like: a blank with a chisel to it, a rag, a rim that's being wound round, and a seam. */
final class GripWorkView {
    private static final int PALE = 0xFFE8EBEF;
    private static final int MUTED = 0xFF98A1AD;
    private static final int GREEN = 0xFF7BD88F;
    private static final int AMBER = 0xFFFFC83D;
    private static final int RED = 0xFFFF7A6B;
    private static final int RIGHT = 0xFF4FBF6B;
    private static final int STEEL = 0xFFC4C9D0;
    /** How far in from the sides there's work; and for what goes round, or is sewn, how high that is. */
    private static final int EDGE = 18;
    private static final int TALL = 128;

    private GripWorkView() {
    }

    // ---- where everything is ----

    /** Where on the screen the line to carve to is, {@code along} the way. */
    private static float line(GripDesign design, float along, int y0, int y1) {
        if (design.isWheel()) {
            float degrees = GripWork.degrees(design, along);
            float share = GripForm.radius(design, degrees) / GripForm.radius(design);
            return y1 - 62.0F - (share - 0.85F) * 52.0F - shaped(design, along, degrees);
        }
        return axis(y0) - 7.0F - GripForm.round(design, along) * 23.0F;
    }

    /** What thumbs and fingers have cut in the rim for them. */
    private static float shaped(GripDesign design, float along, float degrees) {
        return switch (design.get(Choice.GRIP)) {
            case Choice.THUMBS -> 8.0F * Math.max(0.0F, 1.0F - Math.abs(degrees - 58.0F) / 15.0F);
            case Choice.FINGERS -> degrees > 34.0F && degrees < 146.0F ? 3.5F * Mth.cos(degrees * 0.42F) : 0.0F;
            case Choice.TWISTED -> 2.0F * Mth.sin(along * 70.0F);
            case Choice.BEADED -> 5.0F * Mth.abs(Mth.sin(along * 48.0F)) - 2.0F;
            default -> 0.0F;
        };
    }

    /** What a knob's turned about. */
    private static float axis(int y0) {
        return y0 + 94.0F;
    }

    /** How much of the screen what there's to come off is deep. */
    private static float deep(GripDesign design) {
        return design.isWheel() ? 40.0F : 27.0F;
    }

    private static int[] area(int x0, int y0, int x1) {
        int wide = Math.round(TALL * GripWork.ASPECT);
        int left = (x0 + x1 - wide) / 2 - 8;
        return new int[] {left, y0 + 20, left + wide, y0 + 20 + TALL};
    }

    /** Where a hand is, across and up, 0 to 1, for the mouse being there. */
    static float[] aim(GripWork work, GripDesign design, double mouseX, double mouseY, int x0, int y0, int x1, int y1) {
        if (work.stage() == Stage.CARVE || work.stage() == Stage.OIL) {
            float x = Mth.clamp((float) (mouseX - x0 - EDGE) / (x1 - x0 - 2 * EDGE), 0.0F, 1.0F);
            float up = (line(design, x, y0, y1) - (float) mouseY) / deep(design);
            return new float[] {x, (up - GripWork.DEEPEST) / (GripWork.SHALLOWEST - GripWork.DEEPEST)};
        }
        int[] area = area(x0, y0, x1);
        return new float[] {(float) (mouseX - area[0]) / (area[2] - area[0]), (float) (area[3] - mouseY) / (area[3] - area[1])};
    }

    // ---- and what it looks like ----

    static void draw(GuiGraphics graphics, Font font, GripWork work, GripDesign design, boolean holding, float aimX, float aimY, int x0, int y0, int x1, int y1) {
        Stage stage = work.stage();
        if (stage == Stage.OVER) {
            return;
        }
        Component heading = GripScreen.say("stage." + stage.name().toLowerCase(Locale.ROOT));
        graphics.drawString(font, heading, x0 + 8, y0 + 6, PALE, false);
        float done = switch (stage) {
            case CARVE -> work.carved();
            case OIL -> work.oiled();
            case WRAP -> work.turned() / work.turns();
            default -> (float) work.sewn() / Math.max(1, work.stitches());
        };
        Component much = GripScreen.say("percent", Math.min(100, Math.round(done * 100.0F)));
        graphics.drawString(font, much, x1 - 8 - font.width(much), y0 + 6, MUTED, false);
        // What there is to do altogether, and how far along that they are.
        List<Stage> all = work.stages();
        for (int i = 0; i < all.size(); i++) {
            int x = (x0 + x1) / 2 - all.size() * 8 + i * 16;
            graphics.fill(x, y0 + 7, x + 13, y0 + 12, 0xFF0D0E10);
            graphics.fill(x + 1, y0 + 8, x + 1 + Math.round(11 * (i < work.stagesDone() ? 1.0F : i == work.stagesDone() ? done : 0.0F)), y0 + 11, i < work.stagesDone() ? RIGHT : AMBER);
        }
        String says = switch (stage) {
            case CARVE -> carve(graphics, work, design, holding, aimX, aimY, x0, y0, x1, y1);
            case OIL -> oil(graphics, work, design, holding, aimX, x0, y0, x1, y1);
            case WRAP -> wrap(graphics, work, design, aimX, aimY, x0, y0, x1);
            default -> sew(graphics, work, design, holding, aimX, aimY, x0, y0, x1);
        };
        int color = says.endsWith("good") ? GREEN : says.endsWith("bad") ? RED : says.endsWith("more") ? AMBER : PALE;
        List<FormattedCharSequence> lines = font.split(GripScreen.say("say." + says), x1 - x0 - 12);
        int top = y1 - lines.size() * 10 - 4;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F);
        graphics.fill(x0, top, x1, y1, 0xD0101418);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), x0 + (x1 - x0 - font.width(lines.get(i))) / 2, top + 3 + i * 10, color, false);
        }
        graphics.pose().popPose();
    }

    private static int stuff(GripDesign design) {
        return 0xFF000000 | (design.stuff().isColored() ? design.stuffColor().rgb : design.stuff().rgb);
    }

    private static int cover(GripDesign design, int which) {
        return 0xFF000000 | design.coverColor(which).rgb;
    }

    /** The first of the coverings that's on it anywhere. */
    private static int covering(GripDesign design) {
        for (int i = 0; i < design.zones(); i++) {
            if (design.isThere(i) && design.zone(i) != Choice.BARE) {
                return design.zone(i);
            }
        }
        return Choice.FIRST;
    }

    private static String carve(GuiGraphics graphics, GripWork work, GripDesign design, boolean holding, float aimX, float aimY, int x0, int y0, int x1, int y1) {
        int left = x0 + EDGE;
        int wide = x1 - x0 - 2 * EDGE;
        float deep = deep(design);
        int color = stuff(design);
        boolean lathe = !design.isWheel();
        float axis = axis(y0);
        long now = Util.getMillis();
        int spin = lathe ? (int) (now / 40L) : 0;
        int bench = y1 - 30;
        if (lathe) { // what holds it at both ends
            graphics.fillGradient(x0, (int) axis - 15, left, (int) axis + 15, 0xFF7C838C, 0xFF3A3F46);
            graphics.fillGradient(left + wide, (int) axis - 6, x1, (int) axis + 6, 0xFF8D949E, 0xFF454B53);
            graphics.fill(left - 3, (int) axis - 18, left, (int) axis + 18, 0xFF23262B);
        } else {
            graphics.fillGradient(x0, bench, x1, y1, 0xFF6B4A30, 0xFF3E2A1B);
            for (int i = 0; i < 2; i++) { // clamps
                int x = left + 30 + i * (wide - 76);
                graphics.fill(x, bench - 14, x + 16, bench + 4, 0xFF8E2A22);
                graphics.fill(x + 2, bench - 12, x + 14, bench + 2, 0xFFB3382E);
            }
        }
        for (int i = 0; i < wide; i += 2) {
            float along = (i + 1.0F) / wide;
            float at = along * GripWork.CELLS - 0.5F;
            int cell = Mth.clamp((int) Math.floor(at), 0, GripWork.CELLS - 1);
            float has = Mth.lerp(Mth.clamp(at - cell, 0.0F, 1.0F), work.left(cell), work.left(Math.min(GripWork.CELLS - 1, cell + 1)));
            float line = line(design, along, y0, y1);
            int top = Math.round(line - has * deep);
            int to = lathe ? Math.round(axis * 2.0F) - top : bench - 12;
            float grain = 0.92F + 0.12F * ShapeMaker.hash(lathe ? i / 5 + 100 : i / 3, spin % 7, 3);
            if (lathe) {
                int middle = (int) axis - Math.round((axis - top) * 0.3F);
                graphics.fillGradient(left + i, top, left + i + 2, middle, shade(color, 0.72F * grain), shade(color, 1.18F * grain));
                graphics.fillGradient(left + i, middle, left + i + 2, to, shade(color, 1.18F * grain), shade(color, 0.42F * grain));
            } else {
                graphics.fillGradient(left + i, top, left + i + 2, to, shade(color, 1.1F * grain), shade(color, 0.7F * grain));
                graphics.fill(left + i, top, left + i + 2, top + 2, shade(color, 1.35F));
            }
            int want = Math.round(line);
            if (has > GripWork.NEAR) { // what's to come off yet is a bit rougher, and paler
                graphics.fill(left + i, top, left + i + 2, want, i / 2 % 2 == 0 ? 0x38FFFFFF : 0x24FFFFFF);
            }
            boolean gone = has < -GripWork.NEAR;
            if (gone) {
                graphics.fill(left + i, want, left + i + 2, top, 0x90B3261E);
            }
            if (i % 8 < 6) {
                graphics.fill(left + i, want, left + i + 2, want + 1, gone ? RED : GREEN);
            }
        }
        if (!lathe && design.stuff().sort == Stuff.Sort.WOOD) { // its grain
            for (int k = 0; k < 5; k++) {
                for (int i = 0; i < wide; i += 6) {
                    int y = bench - 20 - k * 6 + Math.round(2.5F * Mth.sin(i * 0.03F + k * 1.7F));
                    if (ShapeMaker.hash(i / 24, k, 8) > 0.3F && y > line(design, (float) i / wide, y0, y1) + 4.0F) {
                        graphics.fill(left + i, y, left + i + 6, y + 1, shade(color, 0.6F) & 0x80FFFFFF);
                    }
                }
            }
        }
        // The chisel, and what comes off it.
        float tx = left + aimX * wide;
        float ty = line(design, aimX, y0, y1) - Mth.lerp(aimY, GripWork.DEEPEST, GripWork.SHALLOWEST) * deep;
        boolean cutting = holding && work.isCutting();
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 100.0F);
        graphics.drawManaged(() -> {
            if (cutting) {
                for (int i = 0; i < 9; i++) {
                    float t = ((now + i * 53L) % 420L) / 420.0F;
                    float way = ShapeMaker.hash(i, 4, 2) - 0.7F;
                    float sx = tx + way * 60.0F * t;
                    float sy = ty - 26.0F * t * (0.6F + ShapeMaker.hash(i, 9, 2)) + 46.0F * t * t;
                    float big = work.isChipping() ? 3.4F : 1.8F;
                    Ink.line(graphics, sx, sy, sx + big * Mth.cos(t * 9.0F + i), sy + big * Mth.sin(t * 9.0F + i), work.isChipping() ? 2.6F : 1.4F, shade(color, 1.25F) & 0xFFFFFF | Math.round(255 * (1.0F - t)) << 24);
                }
            }
            float jump = work.isChipping() ? 1.2F * Mth.sin(now * 0.09F) : 0.0F;
            tool(graphics, tx, ty + jump);
        });
        graphics.pose().popPose();
        if (work.isPaused()) {
            return "carve";
        }
        float most = 0.0F;
        float least = 0.0F;
        for (int i = 0; i < GripWork.CELLS; i++) {
            most = Math.max(most, work.left(i));
            least = Math.min(least, work.left(i));
        }
        float under = work.left(Mth.clamp((int) (aimX * GripWork.CELLS), 0, GripWork.CELLS - 1));
        return work.isChipping() ? "chip_bad" : holding && under < -GripWork.NEAR * 1.5F ? "gouge_bad" : !work.isUsed() ? "carve" : most < 0.3F ? "carve_last_good" : "carving";
    }

    /** A chisel with its edge at (x, y). */
    private static void tool(GuiGraphics graphics, float x, float y) {
        Ink.line(graphics, x + 2.0F, y - 4.0F, x + 16.0F, y - 32.0F, 6.5F, 0xFF8E959F);
        Ink.line(graphics, x + 0.6F, y - 3.6F, x + 14.4F, y - 31.4F, 2.4F, 0xFFE4E8ED);
        Ink.patch(graphics, x, y, x + 5.0F, y - 3.0F, x + 1.0F, y - 6.0F, x - 1.4F, y - 3.0F, 0xFFF4F6F8);
        Ink.line(graphics, x + 15.4F, y - 31.0F, x + 17.0F, y - 34.0F, 8.0F, 0xFFB08C46);
        Ink.line(graphics, x + 17.0F, y - 34.0F, x + 32.0F, y - 64.0F, 9.0F, 0xFF7A4A26);
        Ink.line(graphics, x + 15.6F, y - 34.6F, x + 30.4F, y - 64.4F, 3.0F, 0xFFA5693A);
    }

    private static String oil(GuiGraphics graphics, GripWork work, GripDesign design, boolean holding, float aimX, int x0, int y0, int x1, int y1) {
        int left = x0 + EDGE;
        int wide = x1 - x0 - 2 * EDGE;
        int middle = y0 + 84;
        int color = stuff(design);
        graphics.fillGradient(x0, middle + 44, x1, y1, 0xFF6B4A30, 0xFF3E2A1B);
        for (int i = 0; i < wide; i += 2) {
            float along = (i + 1.0F) / wide;
            float at = along * GripWork.RUBS - 0.5F;
            int cell = Mth.clamp((int) Math.floor(at), 0, GripWork.RUBS - 1);
            int own = Mth.clamp((int) (along * GripWork.RUBS), 0, GripWork.RUBS - 1);
            float oil = Mth.lerp(Mth.clamp(at - cell, 0.0F, 1.0F), work.oil(cell), work.oil(Math.min(GripWork.RUBS - 1, cell + 1)));
            float half = design.isWheel() ? 30.0F : 10.0F + 26.0F * GripForm.round(design, along);
            int top = Math.round(middle - half);
            int low = Math.round(middle + half);
            if (!work.isBare(own)) { // covered up: something else goes over that
                int tape = (i / 2 + i / 14) % 7 == 0 ? 0xFFC7BB92 : 0xFFD9CFA8;
                graphics.fillGradient(left + i, top, left + i + 2, middle, shade(tape, 0.8F), tape);
                graphics.fillGradient(left + i, middle, left + i + 2, low, tape, shade(tape, 0.55F));
                continue;
            }
            float wet = Math.min(1.0F, oil / GripWork.ENOUGH);
            float grain = 0.94F + 0.1F * ShapeMaker.hash(i / 3, 0, 3);
            float deep = 1.0F - 0.22F * wet;
            int bright = shade(color, (1.0F + 0.25F * wet) * grain);
            graphics.fillGradient(left + i, top, left + i + 2, middle - 6, shade(color, 0.8F * deep * grain), bright);
            graphics.fillGradient(left + i, middle - 6, left + i + 2, low, bright, shade(color, 0.42F * deep * grain));
            if (wet > 0.1F) { // it shines
                graphics.fill(left + i, middle - Math.round(half * 0.55F), left + i + 2, middle - Math.round(half * 0.55F) + 3, Math.round(170.0F * wet) << 24 | 0xFFFFFF);
            }
            if (oil > GripWork.PLENTY && ShapeMaker.hash(i / 4, 3, 5) > 0.45F) { // and runs
                graphics.fill(left + i, low, left + i + 2, low + Math.round(8.0F * Math.min(1.0F, oil - GripWork.PLENTY) * ShapeMaker.hash(i / 4, 7, 5)), shade(color, 0.6F));
            }
            // How much there is on it.
            int gauge = middle + 60;
            graphics.fill(left + i, gauge - 14, left + i + 2, gauge, 0xFF121315);
            float up = Math.min(14.0F, oil / GripWork.PLENTY * 11.0F);
            graphics.fill(left + i, gauge - Math.round(up), left + i + 2, gauge, oil < GripWork.ENOUGH ? AMBER : oil <= GripWork.PLENTY ? RIGHT : RED);
            graphics.fill(left + i, gauge - Math.round(GripWork.ENOUGH / GripWork.PLENTY * 11.0F) - 1, left + i + 2, gauge - Math.round(GripWork.ENOUGH / GripWork.PLENTY * 11.0F), GREEN);
        }
        float rx = left + aimX * wide;
        float ry = middle + (holding ? 0.0F : -20.0F);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 100.0F);
        graphics.drawManaged(() -> { // a rag
            for (int i = 0; i < 7; i++) {
                float turn = i / 7.0F * Mth.TWO_PI;
                Ink.disc(graphics, rx + 12.0F * Mth.cos(turn), ry + 15.0F * Mth.sin(turn), 7.0F, i % 2 == 0 ? 0xFFD8D2C4 : 0xFFC9C2B2);
            }
            Ink.disc(graphics, rx, ry, 14.0F, 0xFFE6E1D5);
            Ink.line(graphics, rx - 8.0F, ry - 7.0F, rx + 6.0F, ry + 2.0F, 1.0F, 0xFFB7AF9D);
            Ink.line(graphics, rx - 2.0F, ry + 9.0F, rx + 9.0F, ry - 5.0F, 1.0F, 0xFFB7AF9D);
            Ink.disc(graphics, rx + 2.0F, ry + 1.0F, 5.0F, 0xFFC9A66A);
        });
        graphics.pose().popPose();
        int under = Mth.clamp((int) (aimX * GripWork.RUBS), 0, GripWork.RUBS - 1);
        return holding && !work.isBare(under) ? "oil_tape_more" : holding && work.oil(under) > GripWork.PLENTY ? "oil_bad" : work.oiled() < 0.02F ? "oil" : work.oiled() > 0.7F ? "oil_last" : "oiling";
    }

    /** What pulls between {@code least} and {@code most} are right on, on a dial that goes up to {@code top}. */
    private static void gauge(GuiGraphics graphics, float value, float least, float most, float worst, float top, int x, int y0, int y1) {
        int tall = y1 - y0;
        graphics.fill(x - 1, y0 - 1, x + 11, y1 + 1, 0xFF0B0C0E);
        graphics.fillGradient(x, y0, x + 10, y1, 0xFF8A5A3A, 0xFF2A2622);
        graphics.fill(x, y1 - Math.round(most / top * tall), x + 10, y1 - Math.round(least / top * tall), RIGHT);
        graphics.fill(x, y0, x + 10, y1 - Math.round(worst / top * tall), 0xFFB3261E);
        int needle = y1 - Math.round(Math.min(1.0F, value / top) * tall);
        graphics.fill(x - 5, needle - 1, x + 13, needle + 2, 0xFF101317);
        graphics.fill(x - 4, needle, x + 12, needle + 1, 0xFFFFFFFF);
    }

    private static String wrap(GuiGraphics graphics, GripWork work, GripDesign design, float aimX, float aimY, int x0, int y0, int x1) {
        int[] area = area(x0, y0, x1);
        float cx = (area[0] + area[2]) / 2.0F;
        float cy = (area[1] + area[3]) / 2.0F;
        int which = covering(design);
        int hide = cover(design, which);
        float hx = area[0] + aimX * (area[2] - area[0]);
        float hy = area[3] - aimY * (area[3] - area[1]);
        float turned = work.turned();
        graphics.drawManaged(() -> {
            // Round here's about where a hand should go, and which way.
            Ink.arc(graphics, cx, cy, 43.0F, 44.0F, 0.0F, 1.0F, 0x50FFFFFF);
            for (int i = 0; i < 4; i++) {
                float at = (i / 4.0F + (Util.getMillis() % 3200L) / 3200.0F) * Mth.TWO_PI;
                float px = cx + Mth.sin(at) * 43.5F;
                float py = cy - Mth.cos(at) * 43.5F;
                Ink.line(graphics, px, py, px - Mth.cos(at) * 5.0F + Mth.sin(at) * 3.5F, py - Mth.sin(at) * 5.0F - Mth.cos(at) * 3.5F, 1.4F, 0xA0FFFFFF);
                Ink.line(graphics, px, py, px - Mth.cos(at) * 5.0F - Mth.sin(at) * 3.5F, py - Mth.sin(at) * 5.0F + Mth.cos(at) * 3.5F, 1.4F, 0xA0FFFFFF);
            }
            // The end of what's being wrapped, with every turn there's been round it.
            float core = 15.0F;
            float each = 9.0F / work.turns();
            float out = core + each * turned;
            Ink.disc(graphics, cx, cy, out + 1.2F, 0xFF101114);
            for (int k = (int) Math.ceil(turned); k >= 1; k--) {
                boolean last = k > turned;
                Ink.arc(graphics, cx, cy, core, core + each * Math.min(k, turned) + 0.4F, 0.0F, 1.0F, shade(hide, last || k % 2 == 0 ? 1.15F : 0.88F));
            }
            Ink.disc(graphics, cx, cy, core, stuff(design));
            Ink.arc(graphics, cx, cy, core * 0.55F, core * 0.62F, 0.0F, 1.0F, shade(stuff(design), 0.78F));
            Ink.arc(graphics, cx, cy, core * 0.24F, core * 0.31F, 0.0F, 1.0F, shade(stuff(design), 0.78F));
            // The strip from there to the hand: straight when it's tight, and hanging when it's not.
            float far = (float) Math.hypot(hx - cx, hy - cy);
            if (far > out + 2.0F) {
                double to = Math.atan2(hx - cx, -(hy - cy));
                double off = Math.acos(Mth.clamp(out / far, -1.0F, 1.0F));
                float ax = cx + (float) Math.sin(to - off) * out;
                float ay = cy - (float) Math.cos(to - off) * out;
                float sag = 16.0F * Math.max(0.0F, 0.6F - work.pull());
                float bx = ax;
                float by = ay;
                for (int i = 1; i <= 8; i++) {
                    float t = i / 8.0F;
                    float nx = Mth.lerp(t, ax, hx);
                    float ny = Mth.lerp(t, ay, hy) + sag * 4.0F * t * (1.0F - t);
                    Ink.line(graphics, bx, by, nx, ny, 5.0F, shade(hide, 0.8F));
                    Ink.line(graphics, bx, by, nx, ny, 3.0F, shade(hide, 1.1F));
                    bx = nx;
                    by = ny;
                }
            }
            Ink.disc(graphics, hx, hy, 6.0F, 0xFF101114);
            Ink.disc(graphics, hx, hy, 5.0F, 0xFFE0B08C);
            Ink.line(graphics, hx - 3.0F, hy - 1.5F, hx + 3.0F, hy - 1.5F, 0.8F, 0xFFB98560);
            Ink.line(graphics, hx - 3.0F, hy + 1.0F, hx + 3.0F, hy + 1.0F, 0.8F, 0xFFB98560);
        });
        // How much of it's covered, along its side.
        int from = area[0] + 4;
        int wide = 96;
        int low = area[3] - 4;
        graphics.fillGradient(from, low - 14, from + wide, low, shade(stuff(design), 1.1F), shade(stuff(design), 0.55F));
        int covered = Math.round(wide * turned / work.turns());
        int pitch = Math.max(4, wide / work.turns());
        for (int i = 0; i < covered; i++) {
            int slant = i % pitch;
            graphics.fillGradient(from + i, low - 16, from + i + 1, low + 2, shade(hide, slant == 0 ? 0.6F : 1.2F), shade(hide, slant == 0 ? 0.35F : 0.65F));
        }
        gauge(graphics, work.pull(), GripWork.SLACK, GripWork.TAUT, GripWork.CREASES, 1.4F, x1 - 28, area[1], area[3]);
        float pull = work.pull();
        return work.isPaused() || turned < 0.2F ? "wrap" : pull > GripWork.TAUT + 0.06F ? "wrap_hard_bad" : pull < GripWork.SLACK - 0.04F ? "wrap_slack_more" : "wrap_good";
    }

    private static String sew(GuiGraphics graphics, GripWork work, GripDesign design, boolean holding, float aimX, float aimY, int x0, int y0, int x1) {
        int[] area = area(x0, y0, x1);
        int which = covering(design);
        int hide = cover(design, which);
        int thread = 0xFF000000 | design.thread().rgb;
        Covering covering = design.covering(which);
        int seam = Math.round(Mth.lerp(0.52F, area[3], area[1]));
        // Two edges, turned under, and laid side by side.
        for (int half = 0; half < 2; half++) {
            int top = half == 0 ? seam - 42 : seam + 1;
            int low = half == 0 ? seam - 1 : seam + 42;
            graphics.fillGradient(area[0], top, area[2], low, shade(hide, half == 0 ? 0.62F : 1.18F), shade(hide, half == 0 ? 1.18F : 0.62F));
        }
        graphics.fill(area[0], seam - 1, area[2], seam + 1, shade(hide, 0.35F));
        for (int i = 0; i < area[2] - area[0]; i += 5) {
            for (int k = 0; k < 9; k++) {
                float hash = ShapeMaker.hash(i, k, 21);
                if (covering == Covering.PERFORATED ? k % 2 == i / 5 % 2 : hash > 0.6F) {
                    int y = seam - 38 + k * 9 + (covering == Covering.PERFORATED ? 0 : Math.round(hash * 5.0F));
                    graphics.fill(area[0] + i, y, area[0] + i + 2, y + 1, shade(hide, covering == Covering.PERFORATED ? 0.4F : 0.8F));
                }
            }
        }
        int next = work.sewn();
        long now = Util.getMillis();
        float hx = area[0] + aimX * (area[2] - area[0]);
        float hy = area[3] - aimY * (area[3] - area[1]);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 60.0F);
        graphics.drawManaged(() -> {
            for (int i = 0; i < work.stitches(); i++) {
                float[] at = hole(work, area, i);
                Ink.disc(graphics, at[0], at[1], i == next ? 2.6F : 1.8F, 0xFF0C0D0F);
            }
            // The stitches so far: straight across if they're tight, and in a loop if they aren't.
            for (int i = 1; i < next + (work.isPulling() ? 1 : 0); i++) {
                float[] a = hole(work, area, i - 1);
                float[] b = hole(work, area, i);
                float tight = i < next ? work.tight(i) : work.thread();
                float sag = 9.0F * Math.max(0.0F, GripWork.LOOSE - tight);
                stitch(graphics, design, a, b, sag, thread);
            }
            if (next < work.stitches()) {
                float[] at = hole(work, area, next);
                float beat = 5.0F + 1.5F * Mth.sin(now * 0.008F);
                if (!work.isPulling()) {
                    Ink.arc(graphics, at[0], at[1], beat, beat + 1.4F, 0.0F, 1.0F, GREEN);
                }
                float[] from = next > 0 ? hole(work, area, next - 1) : new float[] {area[0], at[1] + 20.0F};
                float px = work.isPulling() ? at[0] + 26.0F + 22.0F * Math.min(1.0F, work.thread()) : hx + 20.0F;
                float py = work.isPulling() ? at[1] - 30.0F - 22.0F * Math.min(1.0F, work.thread()) : hy - 20.0F;
                if (!work.isPulling()) {
                    Ink.line(graphics, from[0], from[1], px, py, 1.4F, thread);
                    // The needle: its point's where the hand is.
                    Ink.line(graphics, hx, hy, px, py, 2.0F, STEEL);
                    Ink.line(graphics, hx, hy, Mth.lerp(0.5F, hx, px), Mth.lerp(0.5F, hy, py), 1.0F, 0xFFFFFFFF);
                } else {
                    Ink.line(graphics, at[0], at[1], px, py, 1.4F, thread);
                    Ink.line(graphics, px, py, px + 16.0F, py - 16.0F, 2.0F, STEEL);
                }
            }
        });
        graphics.pose().popPose();
        gauge(graphics, work.isPulling() ? work.thread() : 0.0F, GripWork.LOOSE, GripWork.TIGHT, GripWork.SNAPS * 0.94F, GripWork.SNAPS, x1 - 28, area[1], area[3]);
        if (work.isPulling()) {
            float tight = work.thread();
            return tight > GripWork.TIGHT ? "sew_tight_bad" : tight >= GripWork.LOOSE ? "sew_now_good" : "sew_pull_more";
        }
        if (next > 0 && !work.isPaused()) {
            float tight = work.tight(next - 1);
            if (work.beside(next - 1) > GripWork.BESIDE * 2.0F) {
                return "sew_beside_more";
            }
            if (tight < GripWork.LOOSE) {
                return "sew_loose_more";
            }
            return tight > GripWork.TIGHT ? "sew_over_more" : "sewing_good";
        }
        return "sew";
    }

    private static float[] hole(GripWork work, int[] area, int which) {
        float[] at = work.hole(which);
        return new float[] {Mth.lerp(at[0], area[0], area[2]), Mth.lerp(at[1], area[3], area[1])};
    }

    private static void stitch(GuiGraphics graphics, GripDesign design, float[] a, float[] b, float sag, int thread) {
        int dark = shade(thread, 0.6F);
        float mx = (a[0] + b[0]) / 2.0F;
        float my = (a[1] + b[1]) / 2.0F + sag;
        switch (design.stitch()) {
            case Choice.CROSS -> { // there, and back over it
                float wide = Math.abs(b[0] - a[0]) * 0.5F;
                Ink.line(graphics, a[0], a[1], mx, my, 2.4F, dark);
                Ink.line(graphics, mx, my, b[0], b[1], 2.4F, dark);
                Ink.line(graphics, a[0] + wide * 0.2F, b[1], mx, my, 2.2F, thread);
                Ink.line(graphics, mx, my, b[0] - wide * 0.2F, a[1], 2.2F, thread);
            }
            case Choice.HERRINGBONE -> {
                Ink.line(graphics, a[0], a[1], mx + 4.0F, my, 2.2F, thread);
                Ink.line(graphics, mx + 4.0F, my, b[0], b[1], 2.2F, thread);
                Ink.line(graphics, a[0] + 5.0F, a[1], mx + 9.0F, my, 1.6F, dark);
            }
            case Choice.LACE -> {
                Ink.line(graphics, a[0], a[1], mx, my, 4.0F, dark);
                Ink.line(graphics, mx, my, b[0], b[1], 4.0F, dark);
                Ink.line(graphics, a[0], a[1], mx, my, 2.6F, thread);
                Ink.line(graphics, mx, my, b[0], b[1], 2.6F, thread);
            }
            default -> {
                Ink.line(graphics, a[0], a[1], mx, my, 2.2F, thread);
                Ink.line(graphics, mx, my, b[0], b[1], 2.2F, thread);
            }
        }
    }

    private static int shade(int color, float by) {
        return Ink.shade(color, by) | 0xFF000000;
    }
}
