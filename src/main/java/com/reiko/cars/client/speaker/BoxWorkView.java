package com.reiko.cars.client.speaker;

import static com.reiko.cars.client.machining.Ink.shade;

import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.glass.ShapeMaker;
import com.reiko.cars.speaker.BoxChoice;
import com.reiko.cars.speaker.BoxDesign;
import com.reiko.cars.speaker.BoxPaint;
import com.reiko.cars.speaker.BoxWood;
import com.reiko.cars.speaker.BoxWork;
import com.reiko.cars.speaker.BoxWork.Stage;
import java.util.List;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/** What building a speaker box looks like, on a Speaker Bench's screen: see {@link BoxWork}. */
final class BoxWorkView {
    private static final int PALE = 0xFFE8EBEF;
    private static final int MUTED = 0xFFB3A89A;
    private static final int GREEN = 0xFF7BD88F;
    private static final int RIGHT = 0xFF4FA864;
    private static final int AMBER = 0xFFFFC83D;
    private static final int RED = 0xFFFF6B5E;
    private static final int GLUE = 0xFFF0E3B4;

    /** Where it's done on the screen: how far left, how far down its bottom is, and how big it is, in pixels to its height. */
    private record Area(float left, float low, float size) {
        float x(float x) {
            return left + x * size;
        }

        float y(float y) {
            return low - y * size;
        }
    }

    private BoxWorkView() {
    }

    private static Area area(int x0, int y0, int x1, int y1) {
        float size = Math.min(y1 - y0 - 46.0F, (x1 - x0 - 8.0F) / BoxWork.ASPECT);
        return new Area((x0 + x1 - size * BoxWork.ASPECT) / 2.0F, y1 - 27.0F, size);
    }

    /** Where the hand is with the mouse there. */
    static float[] aim(BoxWork work, double mouseX, double mouseY, int x0, int y0, int x1, int y1) {
        Area area = area(x0, y0, x1, y1);
        return new float[] {(float) (mouseX - area.left) / area.size, (float) (area.low - mouseY) / area.size};
    }

    static void draw(GuiGraphics graphics, Font font, BoxWork work, BoxDesign design, boolean holding, float aimX, float aimY, int x0, int y0, int x1, int y1) {
        Stage stage = work.stage();
        if (stage == Stage.OVER) {
            return;
        }
        Component heading = BoxScreen.say("stage." + (stage == Stage.SAW && work.holes() > 1 ? work.hole() == 0 ? "saw_first" : "saw_second" : stage.name().toLowerCase(Locale.ROOT)));
        float done = switch (stage) {
            case SAW -> (work.hole() + work.sawn()) / work.holes();
            case GLUE -> glued(work);
            case SCREWS -> driven(work);
            case TUNE -> Mth.clamp(1.0F - (1.0F - work.note()) / 0.25F, 0.0F, 1.0F);
            default -> stopped(work);
        };
        // What there is to do altogether, and how far along that they are.
        List<Stage> all = work.stages();
        for (int i = 0; i < all.size(); i++) {
            int x = (x0 + x1) / 2 - all.size() * 8 + i * 16;
            graphics.fill(x, y0 + 5, x + 13, y0 + 10, 0xFF0D0E10);
            graphics.fill(x + 1, y0 + 6, x + 1 + Math.round(11 * (i < work.stagesDone() ? 1.0F : i == work.stagesDone() ? done : 0.0F)), y0 + 9, i < work.stagesDone() ? RIGHT : AMBER);
        }
        Area area = area(x0, y0, x1, y1);
        graphics.fillGradient(x0, y0 + 16, x1, y1, 0xFF5E4430, 0xFF38271A); // (the bench)
        for (int i = 1; i < 6; i++) {
            int y = y0 + 16 + i * (y1 - y0 - 16) / 6;
            graphics.fill(x0, y, x1, y + 1, 0x28000000);
        }
        String[] says = new String[1];
        graphics.drawManaged(() -> says[0] = switch (stage) {
            case SAW -> saw(graphics, work, design, holding, aimX, aimY, area);
            case GLUE -> glue(graphics, work, design, holding, aimX, aimY, area);
            case SCREWS -> screws(graphics, work, design, holding, aimX, aimY, area);
            case TUNE -> tune(graphics, work, design, holding, aimY, area);
            default -> leaks(graphics, work, design, aimX, aimY, area);
        });
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F);
        graphics.fill(x0, y0, x0 + 14 + font.width(heading), y0 + 15, 0xB0101418);
        graphics.drawString(font, heading, x0 + 7, y0 + 4, PALE, false);
        Component much = stage == Stage.TUNE ? BoxScreen.say("tune.hertz", work.quiet() > 6 ? Component.literal(String.format(Locale.ROOT, "%.1f", work.wanted() * work.note())) : BoxScreen.say("tune.listening"),
                String.format(Locale.ROOT, "%.1f", work.wanted())) : BoxScreen.say("percent", Math.min(100, Math.round(done * 100.0F)));
        graphics.fill(x1 - 14 - font.width(much), y0, x1, y0 + 15, 0xB0101418);
        graphics.drawString(font, much, x1 - 7 - font.width(much), y0 + 4, MUTED, false);
        int color = says[0].endsWith("good") ? GREEN : says[0].endsWith("bad") ? RED : says[0].endsWith("more") ? AMBER : PALE;
        List<FormattedCharSequence> lines = font.split(BoxScreen.say("say." + says[0]), x1 - x0 - 12);
        int top = y1 - lines.size() * 10 - 4;
        graphics.fill(x0, top, x1, y1, 0xD0101418);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), x0 + (x1 - x0 - font.width(lines.get(i))) / 2, top + 3 + i * 10, color, false);
        }
        graphics.pose().popPose();
    }

    private static float glued(BoxWork work) {
        float out = 0.0F;
        for (int i = 0; i < BoxWork.BEADS; i++) {
            out += work.bead(i) >= BoxWork.THIN ? 1.0F : 0.0F;
        }
        return out / BoxWork.BEADS;
    }

    private static float driven(BoxWork work) {
        float out = 0.0F;
        for (int i = 0; i < work.screws(); i++) {
            out += Math.min(1.0F, work.down(i) / BoxWork.PROUD);
        }
        return out / work.screws();
    }

    private static float stopped(BoxWork work) {
        float out = 0.0F;
        for (int i = 0; i < work.leaks(); i++) {
            out += work.isStopped(i) ? 1.0F : 0.0F;
        }
        return out / work.leaks();
    }

    private static void box(GuiGraphics graphics, float x0, float y0, float x1, float y1, int color) {
        Ink.patch(graphics, x0, y0, x1, y0, x1, y1, x0, y1, color);
    }

    // ---- what it's made of ----

    /** A board's worth of what it's built of, in bits big enough to see. */
    private static void board(GuiGraphics graphics, BoxDesign design, float x0, float y0, float x1, float y1, float light) {
        BoxWood wood = design.wood();
        box(graphics, x0 + 3.0F, y0 + 3.0F, x1 + 3.0F, y1 + 3.0F, 0x60000000);
        if (wood.isClear()) {
            box(graphics, x0, y0, x1, y1, 0x70CFE6EE);
            for (int i = 0; i < 5; i++) {
                float x = Mth.lerp((i + 0.4F) / 5.0F, x0, x1);
                float leans = Math.min(10.0F, (x1 - x0) * 0.05F);
                Ink.line(graphics, x - leans, y1, x + leans, y0, Math.min(leans, i % 2 == 0 ? 5.0F : 2.0F), 0x20FFFFFF);
            }
            return;
        }
        float big = 3.0F;
        for (float y = y0; y < y1; y += big) {
            float from = x0;
            int was = 0;
            for (float x = x0; x < x1; x += big * 2.0F) {
                int texel = BoxPaint.wood(wood, (x - x0) * 0.6F, (y - y0) * 0.6F, light);
                int now = 0xFF000000 | texel & 0xF8F8F8; // (not every shade's worth a patch of its own)
                if (x > x0 && now != was) {
                    box(graphics, from, y, x, Math.min(y1, y + big), was);
                    from = x;
                }
                was = now;
            }
            box(graphics, from, y, x1, Math.min(y1, y + big), was);
        }
    }

    /** The box from behind, with its back off: its boards' edges, and in there the backs of its speakers. */
    private static void open(GuiGraphics graphics, BoxDesign design, Area area) {
        float edge = BoxWork.ON_SEAM * 1.1F;
        float x0 = BoxWork.MIDDLE - BoxWork.SEAM_X;
        float x1 = BoxWork.MIDDLE + BoxWork.SEAM_X;
        float y0 = 0.5F - BoxWork.SEAM_Y;
        float y1 = 0.5F + BoxWork.SEAM_Y;
        board(graphics, design, area.x(x0 - edge), area.y(y1 + edge), area.x(x1 + edge), area.y(y0 - edge), 1.08F);
        box(graphics, area.x(x0 + edge), area.y(y1 - edge), area.x(x1 - edge), area.y(y0 + edge), design.wood().isClear() ? 0xFF54483E : 0xFF1D1815);
        float in = area.x(x0 + edge);
        box(graphics, in, area.y(y1 - edge), area.x(x1 - edge), area.y(y1 - edge) + 5.0F, 0x50000000);
        int cones = Math.min(4, design.cones());
        for (int i = 0; i < cones; i++) {
            float x = area.x(BoxWork.MIDDLE + (i - (cones - 1) / 2.0F) * (cones > 3 ? 0.36F : cones > 2 ? 0.48F : 0.62F));
            float y = area.y(0.5F);
            float r = area.size * (cones > 3 ? 0.16F : cones > 2 ? 0.2F : 0.24F);
            Ink.disc(graphics, x, y, r, 0xFF3A4048);
            for (int k = 0; k < 6; k++) {
                float turn = k / 6.0F * Mth.TWO_PI;
                Ink.line(graphics, x, y, x + Mth.sin(turn) * r, y - Mth.cos(turn) * r, 4.0F, 0xFF59616B);
            }
            Ink.arc(graphics, x, y, r * 0.93F, r, 0.0F, 1.0F, 0xFF6B747F);
            Ink.disc(graphics, x, y, r * 0.55F, 0xFF22262B);
            Ink.disc(graphics, x, y, r * 0.5F, 0xFF343A42);
            Ink.disc(graphics, x, y, r * 0.16F, 0xFF16181B);
        }
    }

    // ---- sawing ----

    private static String saw(GuiGraphics graphics, BoxWork work, BoxDesign design, boolean holding, float aimX, float aimY, Area area) {
        board(graphics, design, area.x(0.04F), area.y(0.99F), area.x(BoxWork.ASPECT - 0.04F), area.y(0.01F), 1.0F);
        float cx = area.x(BoxWork.MIDDLE);
        float cy = area.y(0.5F);
        // The line, and where it's been sawn.
        int cells = BoxWork.CUTS;
        Ink.line(graphics, cx - 5.0F, cy, cx + 5.0F, cy, 1.0F, 0x90303030);
        Ink.line(graphics, cx, cy - 5.0F, cx, cy + 5.0F, 1.0F, 0x90303030);
        for (int i = 0; i < cells * 2; i++) {
            float a = i / (cells * 2.0F);
            float b = (i + 1.0F) / (cells * 2.0F);
            if (i % 2 == 0 || work.isCut(i / 2)) {
                float ra = BoxWork.line(work.isSlot(), a);
                float rb = BoxWork.line(work.isSlot(), b);
                line(graphics, area, a, ra, b, rb, 1.4F, design.wood().isClear() ? 0xFF1D2A33 : 0xFF26201A);
            }
        }
        float worst = 0.0F;
        for (int i = 0; i < cells; i++) {
            if (!work.isCut(i)) {
                continue;
            }
            float a = i / (float) cells;
            float b = (i + 1.0F) / cells;
            float off = work.off(i);
            float next = work.isCut((i + 1) % cells) ? work.off((i + 1) % cells) : off;
            float ra = BoxWork.line(work.isSlot(), a) + off;
            float rb = BoxWork.line(work.isSlot(), b) + next;
            boolean good = Math.abs(off) <= BoxWork.NEAR * 1.6F;
            line(graphics, area, a, ra, b, rb, 4.4F, good ? 0xFF14100C : 0xFF7A1F16);
            line(graphics, area, a, ra, b, rb, 2.0F, good ? RIGHT : RED);
            worst = Math.max(worst, Math.abs(off));
        }
        // The saw, over its blade, and where the hand's pulling it.
        float bx = area.x(work.bladeX());
        float by = area.y(work.bladeY());
        float hx = area.x(aimX);
        float hy = area.y(aimY);
        long now = Util.getMillis();
        if (work.isSawing()) {
            for (int i = 0; i < 10; i++) { // dust
                float t = ((now + i * 41L) % 380L) / 380.0F;
                float way = ShapeMaker.hash(i, (int) (now / 380L), 3) * Mth.TWO_PI;
                box(graphics, bx + Mth.sin(way) * 22.0F * t, by - Mth.cos(way) * 22.0F * t, bx + Mth.sin(way) * 22.0F * t + 1.6F, by - Mth.cos(way) * 22.0F * t + 1.6F,
                        design.wood().rgb & 0xFFFFFF | Math.round(230.0F * (1.0F - t)) << 24);
            }
        }
        if (Math.hypot(hx - bx, hy - by) > 3.0) {
            Ink.line(graphics, bx, by, hx, hy, 1.2F, work.isForcing() ? 0xE0FF6B5E : 0x90FFFFFF);
            Ink.disc(graphics, hx, hy, 2.4F, work.isForcing() ? RED : 0xD0FFFFFF);
        }
        float shake = holding ? 0.5F * Mth.sin(now * 0.4F) : 0.0F;
        jigsaw(graphics, bx, by + shake);
        if (work.isPaused()) {
            return work.isSlot() ? "saw_slot" : "saw";
        }
        if (work.isForcing()) {
            return "force_bad";
        }
        float turn = Mth.positiveModulo((float) (Math.atan2(work.bladeY() - 0.5F, work.bladeX() - BoxWork.MIDDLE) / (2.0 * Math.PI)), 1.0F);
        float past = (float) Math.hypot(work.bladeX() - BoxWork.MIDDLE, work.bladeY() - 0.5F) - BoxWork.line(work.isSlot(), turn);
        return work.isSawing() && Math.abs(past) > BoxWork.NEAR * 1.8F ? past > 0.0F ? "saw_out_bad" : "saw_in_bad" : work.sawn() == 0.0F ? work.isSlot() ? "saw_slot" : "saw" : work.isSawing() ? "sawing_good" : "sawing";
    }

    private static void line(GuiGraphics graphics, Area area, float a, float ra, float b, float rb, float wide, int color) {
        Ink.line(graphics, area.x(BoxWork.MIDDLE + ra * Mth.cos(a * Mth.TWO_PI)), area.y(0.5F + ra * Mth.sin(a * Mth.TWO_PI)), area.x(BoxWork.MIDDLE + rb * Mth.cos(b * Mth.TWO_PI)),
                area.y(0.5F + rb * Mth.sin(b * Mth.TWO_PI)), wide, color);
    }

    /** A jigsaw from above, with its blade at (x, y): the rest of it's out of the way, down to the right. */
    private static void jigsaw(GuiGraphics graphics, float x, float y) {
        Ink.line(graphics, x + 5.0F, y + 5.0F, x + 29.0F, y + 29.0F, 19.0F, 0xE09AA2AB);
        Ink.line(graphics, x + 8.0F, y + 8.0F, x + 46.0F, y + 46.0F, 13.0F, 0xFF1F6F78);
        Ink.line(graphics, x + 9.0F, y + 9.0F, x + 45.0F, y + 45.0F, 7.0F, 0xFF2C97A3);
        Ink.line(graphics, x + 21.0F, y + 21.0F, x + 42.0F, y + 42.0F, 4.0F, 0xFF15181C);
        Ink.line(graphics, x + 45.0F, y + 45.0F, x + 90.0F, y + 74.0F, 2.6F, 0xFF15181C);
        Ink.disc(graphics, x + 8.0F, y + 8.0F, 4.0F, 0xFFD5DAE0);
        Ink.line(graphics, x - 0.8F, y - 0.8F, x + 6.0F, y + 6.0F, 2.6F, 0xFFF4F6F8);
        Ink.disc(graphics, x, y, 1.8F, 0xFFFF4B3A);
    }

    // ---- glue ----

    private static String glue(GuiGraphics graphics, BoxWork work, BoxDesign design, boolean holding, float aimX, float aimY, Area area) {
        open(graphics, design, area);
        int thick = 0;
        int thin = 0;
        for (int i = 0; i < BoxWork.BEADS; i++) {
            float some = work.bead(i);
            float[] a = BoxWork.seam((float) i / BoxWork.BEADS);
            float[] b = BoxWork.seam((i + 1.0F) / BoxWork.BEADS);
            float[] c = BoxWork.seam((i + 0.5F) / BoxWork.BEADS);
            if (some > 0.0F) {
                float wide = 1.4F + 4.4F * Math.min(2.4F, some);
                int color = some < BoxWork.THIN ? 0xFFCBBF92 : some > BoxWork.THICK ? 0xFFE0B870 : GLUE;
                Ink.line(graphics, area.x(a[0]), area.y(a[1]), area.x(c[0]), area.y(c[1]), wide, color);
                Ink.line(graphics, area.x(c[0]), area.y(c[1]), area.x(b[0]), area.y(b[1]), wide, color);
                Ink.line(graphics, area.x(a[0]) - 0.6F, area.y(a[1]) - 0.6F, area.x(c[0]) - 0.6F, area.y(c[1]) - 0.6F, wide * 0.25F, 0x90FFFFFF);
            }
            if (some > BoxWork.THICK) { // it runs
                thick++;
                float drop = Math.min(16.0F, (some - BoxWork.THICK) * 9.0F);
                Ink.line(graphics, area.x(c[0]), area.y(c[1]), area.x(c[0]), area.y(c[1]) + drop, 3.4F, 0xFFE0B870);
                Ink.disc(graphics, area.x(c[0]), area.y(c[1]) + drop, 2.4F, 0xFFE0B870);
            } else if (some > 0.0F && some < BoxWork.THIN) {
                thin++;
            }
        }
        // Little arrows where there's none yet.
        for (int i = 0; i < BoxWork.BEADS; i += 4) {
            if (work.bead(i) == 0.0F) {
                float[] at = BoxWork.seam((i + 0.5F) / BoxWork.BEADS);
                Ink.disc(graphics, area.x(at[0]), area.y(at[1]), 1.4F, 0x9015181C);
            }
        }
        float hx = area.x(aimX);
        float hy = area.y(aimY);
        // A bottle with a long nozzle.
        float squeeze = holding ? 1.0F : 0.0F;
        Ink.line(graphics, hx, hy, hx + 11.0F, hy - 16.0F, 3.4F, 0xFFE0443A);
        Ink.line(graphics, hx + 9.0F, hy - 13.0F, hx + 13.0F, hy - 19.0F, 7.0F, 0xFFE0443A);
        Ink.line(graphics, hx + 13.0F, hy - 19.0F, hx + 36.0F, hy - 53.0F, 17.0F - 3.0F * squeeze, 0xFFF3E9C6);
        Ink.line(graphics, hx + 18.0F, hy - 26.0F, hx + 30.0F, hy - 44.0F, 17.0F - 3.0F * squeeze, 0xFF2C6FB3);
        Ink.line(graphics, hx + 36.0F, hy - 53.0F, hx + 38.0F, hy - 56.0F, 14.0F, 0xFFD9CFA8);
        if (work.isSqueezing()) {
            Ink.disc(graphics, hx, hy + 0.5F, 2.8F, GLUE);
        }
        float near = nearest(aimX, aimY);
        return work.isPaused() || glued(work) == 0.0F && !holding ? "glue" : work.isSqueezing() && near > BoxWork.ON_SEAM ? "drip_bad" : thick > 0 && holding ? "thick_bad" : thin > 2 ? "thin_more" : holding ? "gluing_good" : "gluing";
    }

    private static float nearest(float x, float y) {
        float out = 9.0F;
        for (int i = 0; i < BoxWork.BEADS; i++) {
            float[] at = BoxWork.seam((i + 0.5F) / BoxWork.BEADS);
            out = Math.min(out, (float) Math.hypot(at[0] - x, at[1] - y));
        }
        return out;
    }

    // ---- screws ----

    private static String screws(GuiGraphics graphics, BoxWork work, BoxDesign design, boolean holding, float aimX, float aimY, Area area) {
        float edge = BoxWork.ON_SEAM * 1.1F;
        board(graphics, design, area.x(BoxWork.MIDDLE - BoxWork.SEAM_X - edge), area.y(0.5F + BoxWork.SEAM_Y + edge), area.x(BoxWork.MIDDLE + BoxWork.SEAM_X + edge), area.y(0.5F - BoxWork.SEAM_Y - edge), 0.96F);
        for (int i = 0; i < work.screws(); i++) {
            float[] at = work.screwAt(i);
            float x = area.x(at[0]);
            float y = area.y(at[1]);
            float down = work.down(i);
            if (down == 0.0F) {
                Ink.disc(graphics, x, y, 3.0F, 0x70000000);
                Ink.disc(graphics, x, y, 2.0F, 0xFF120E0B);
                continue;
            }
            boolean stripped = down >= BoxWork.STRIPS * 0.98F;
            boolean sunk = down > BoxWork.SUNK;
            float up = Math.max(0.0F, 1.0F - down) * 6.0F;
            Ink.disc(graphics, x + up * 0.6F, y + up * 0.8F, 5.4F, 0x60000000);
            if (sunk) {
                Ink.disc(graphics, x, y, 7.0F, stripped ? 0xFF4A1510 : 0xFF2A1C12);
            }
            Ink.disc(graphics, x, y - up, 5.2F, 0xFF7C838C);
            Ink.disc(graphics, x, y - up, 4.4F, sunk ? 0xFF8D949E : 0xFFC9CFD6);
            float turn = down * 40.0F;
            Ink.line(graphics, x - 3.0F * Mth.cos(turn), y - up - 3.0F * Mth.sin(turn), x + 3.0F * Mth.cos(turn), y - up + 3.0F * Mth.sin(turn), 1.4F, 0xFF23262B);
            Ink.line(graphics, x + 3.0F * Mth.sin(turn), y - up - 3.0F * Mth.cos(turn), x - 3.0F * Mth.sin(turn), y - up + 3.0F * Mth.cos(turn), 1.4F, 0xFF23262B);
        }
        // From the side, big: the one that's going in, or went in last.
        int driving = work.driving();
        int shown = driving;
        for (int i = 0; i < work.screws() && shown < 0; i++) {
            shown = work.down(i) > 0.0F && Math.hypot(work.screwAt(i)[0] - aimX, work.screwAt(i)[1] - aimY) < 0.12 ? i : -1;
        }
        float mx = area.x(BoxWork.MIDDLE);
        float my = area.y(0.5F);
        float gw = area.size * 0.4F;
        float gh = area.size * 0.21F;
        box(graphics, mx - gw - 2.0F, my - gh - 2.0F, mx + gw + 2.0F, my + gh + 2.0F, 0xFF15181C);
        box(graphics, mx - gw, my - gh, mx + gw, my + gh, 0xFF2A2F36);
        int wood = 0xFF000000 | design.wood().rgb;
        float face = my - gh * 0.1F;
        box(graphics, mx - gw, face, mx + gw, my + gh * 0.45F, shade(wood, 0.92F));
        box(graphics, mx - gw, my + gh * 0.45F, mx + gw, my + gh * 0.5F, GLUE);
        box(graphics, mx - gw, my + gh * 0.5F, mx + gw, my + gh, shade(wood, 0.7F));
        for (float x = mx - gw + 4.0F; x < mx + gw - 4.0F; x += 9.0F) {
            box(graphics, x, face, x + 5.0F, face + 1.0F, 0xFF7BD88F);
        }
        if (shown >= 0) {
            float down = work.down(shown);
            float head = face - (1.0F - down) * gh * 0.8F;
            float sink = Math.max(0.0F, head - face);
            if (sink > 0.5F) {
                Ink.patch(graphics, mx - 9.0F - sink, face, mx + 9.0F + sink, face, mx + 7.0F, head + 3.0F, mx - 7.0F, head + 3.0F, 0xFF1D1511);
            }
            Ink.patch(graphics, mx - 8.0F, head, mx + 8.0F, head, mx + 3.0F, head + 6.0F, mx - 3.0F, head + 6.0F, 0xFFD5DAE0);
            float tip = Math.min(my + gh - 2.0F, head + gh * 1.05F);
            Ink.line(graphics, mx, head + 5.0F, mx, tip, 5.0F, 0xFFAAB1BA);
            for (float y = head + 7.0F; y < tip - 2.0F; y += 4.0F) {
                float slip = driving >= 0 ? (Util.getMillis() / 12L % 4L) : 0.0F;
                Ink.line(graphics, mx - 4.4F, y + slip * 0.5F, mx + 4.4F, y - 1.6F + slip * 0.5F, 1.2F, 0xFF59616B);
            }
        }
        float hx = area.x(aimX);
        float hy = area.y(aimY);
        // A drill from above.
        float shake = driving >= 0 ? 0.6F * Mth.sin(Util.getMillis() * 0.3F) : 0.0F;
        Ink.disc(graphics, hx, hy, 2.0F, 0xFFF4F6F8);
        Ink.line(graphics, hx + 1.0F, hy + 1.0F, hx + 9.0F, hy + 9.0F + shake, 3.0F, 0xFFC9CFD6);
        Ink.line(graphics, hx + 8.0F, hy + 8.0F + shake, hx + 16.0F, hy + 16.0F + shake, 10.0F, 0xFF343A42);
        Ink.line(graphics, hx + 15.0F, hy + 15.0F + shake, hx + 40.0F, hy + 40.0F + shake, 15.0F, 0xFFC98A1B);
        Ink.line(graphics, hx + 18.0F, hy + 15.0F + shake, hx + 38.0F, hy + 35.0F + shake, 5.0F, 0xFFF0B13C);
        Ink.line(graphics, hx + 33.0F, hy + 36.0F + shake, hx + 26.0F, hy + 62.0F + shake, 9.0F, 0xFF23262B);
        if (work.isPaused() || driven(work) == 0.0F) {
            return "screws";
        }
        if (shown >= 0) {
            float down = work.down(shown);
            return down >= BoxWork.STRIPS * 0.98F ? "strip_bad" : down > BoxWork.SUNK ? "sunk_bad" : down >= BoxWork.PROUD ? "flush_good" : driving >= 0 ? "driving" : "proud_more";
        }
        return "screws";
    }

    // ---- the note ----

    private static String tune(GuiGraphics graphics, BoxWork work, BoxDesign design, boolean holding, float aimY, Area area) {
        boolean listens = work.quiet() > 6;
        float note = work.note();
        long now = Util.getMillis();
        // The port, sticking out of the box it goes in, with a saw at the end of it.
        float wall = area.x(0.16F);
        float cy = area.y(0.27F);
        float half = design.is(BoxChoice.SLOT) ? area.size * 0.09F : area.size * 0.13F;
        board(graphics, design, area.x(-0.1F), area.y(0.56F), wall, area.y(0.0F), 0.95F);
        float end = wall + area.size * 0.86F * work.port();
        int rgb = 0xFF000000 | design.color(BoxChoice.PORT_COLOR).rgb;
        int bands = 9;
        for (int i = 0; i < bands; i++) {
            float light = 0.45F + 0.75F * Mth.sin((i + 0.8F) / bands * Mth.PI);
            box(graphics, wall, cy - half + 2.0F * half * i / bands, end, cy - half + 2.0F * half * (i + 1) / bands + 0.3F, design.is(BoxChoice.SLOT) ? shade(rgb, i == 0 ? 1.2F : 0.9F) : shade(mixed(rgb), light));
        }
        box(graphics, wall, cy - half - 2.0F, wall + 5.0F, cy + half + 2.0F, shade(mixed(rgb), 1.1F));
        box(graphics, end - 2.0F, cy - half, end, cy + half, shade(mixed(rgb), 1.35F));
        boolean cutting = work.trimming() > 0.0F;
        float saw = cutting ? Mth.sin(now * 0.016F) * 9.0F : 0.0F;
        float sx = end + (cutting ? 0.0F : 7.0F);
        Ink.line(graphics, sx, cy - half - 16.0F + saw, sx, cy + half + 13.0F + saw, 2.4F, 0xFFDDE2E8);
        for (float y = cy - half - 14.0F; y < cy + half + 12.0F; y += 3.0F) {
            Ink.line(graphics, sx - 2.4F, y + saw, sx, y + 1.4F + saw, 1.0F, 0xFF9AA2AB);
        }
        Ink.line(graphics, sx, cy - half - 16.0F + saw, sx + 9.0F, cy - half - 16.0F + saw, 3.0F, 0xFF59616B);
        Ink.line(graphics, sx + 9.0F, cy - half - 16.0F + saw, sx + 9.0F, cy + half + 13.0F + saw, 3.0F, 0xFF59616B);
        Ink.line(graphics, sx, cy + half + 13.0F + saw, sx + 9.0F, cy + half + 13.0F + saw, 3.0F, 0xFF59616B);
        Ink.line(graphics, sx + 4.5F, cy - half - 17.0F + saw, sx + 4.5F, cy - half - 34.0F + saw, 8.0F, 0xFFB33A2C);
        if (cutting) {
            for (int i = 0; i < 9; i++) {
                float t = ((now + i * 43L) % 400L) / 400.0F;
                float way = ShapeMaker.hash(i, 4, 7) - 0.5F;
                box(graphics, end + way * 26.0F * t, cy + half + 30.0F * t * t, end + way * 26.0F * t + 1.6F, cy + half + 30.0F * t * t + 1.6F, shade(mixed(rgb), 1.2F) & 0xFFFFFF | Math.round(230.0F * (1.0F - t)) << 24);
            }
        }
        // Breath over the end of it, while it's listened to.
        if (listens) {
            for (int i = 0; i < 4; i++) {
                float t = ((now / 900.0F) + i / 4.0F) % 1.0F;
                Ink.arc(graphics, end + 4.0F, cy, 10.0F + 26.0F * t, 11.4F + 26.0F * t, 0.12F, 0.38F, 0x6FD3FF | Math.round(150.0F * (1.0F - t)) << 24);
            }
        }
        // How hard it's being cut: as hard as the hand's far up.
        float gx = area.x(1.94F);
        float gLow = area.y(0.02F);
        float gTop = area.y(0.98F);
        for (int i = 0; i < 20; i++) {
            float t = (i + 0.5F) / 20.0F;
            int color = t < 0.3F ? 0xFF4FA864 : t < 0.7F ? 0xFFD9A52C : 0xFFB3382E;
            box(graphics, gx - 5.0F, Mth.lerp((i + 0.9F) / 20.0F, gLow, gTop), gx + 5.0F, Mth.lerp(i / 20.0F, gLow, gTop), holding && t <= aimY ? color : shade(color, 0.4F));
        }
        float hy = area.y(aimY);
        Ink.patch(graphics, gx - 14.0F, hy - 4.0F, gx - 7.0F, hy, gx - 7.0F, hy, gx - 14.0F, hy + 4.0F, 0xFFF4F6F8);
        // The tuner.
        float tx = area.x(BoxWork.MIDDLE - 0.05F);
        float ty = area.y(0.5F);
        float r = area.size * 0.4F;
        Ink.arc(graphics, tx, ty, 0.0F, r + 7.0F, -0.25F, 0.25F, 0xFF15181C);
        box(graphics, tx - r - 7.0F, ty, tx + r + 7.0F, ty + 9.0F, 0xFF15181C);
        Ink.arc(graphics, tx, ty, 0.0F, r + 4.0F, -0.235F, 0.235F, 0xFFEDE7D6);
        float near = BoxWork.TRUE;
        Ink.arc(graphics, tx, ty, r * 0.72F, r + 1.0F, dial(1.0F - 0.05F), dial(1.0F + 0.05F), 0xFFF2D58A);
        Ink.arc(graphics, tx, ty, r * 0.72F, r + 1.0F, dial(1.0F - near), dial(1.0F + near), 0xFF58B870);
        for (int i = -5; i <= 5; i++) {
            float at = dial(1.0F + i * 0.05F) * Mth.TWO_PI;
            float in = i == 0 ? 0.66F : 0.86F;
            Ink.line(graphics, tx + Mth.sin(at) * r * in, ty - Mth.cos(at) * r * in, tx + Mth.sin(at) * r, ty - Mth.cos(at) * r, i == 0 ? 1.6F : 1.0F, 0xFF33373D);
        }
        float shown = listens ? dial(note) + 0.002F * Mth.sin(now * 0.02F) : -0.215F + 0.004F * Mth.sin(now * 0.05F);
        float at = shown * Mth.TWO_PI;
        Ink.line(graphics, tx, ty, tx + Mth.sin(at) * r * 0.96F, ty - Mth.cos(at) * r * 0.96F, 1.8F, 0xFFC4281C);
        Ink.disc(graphics, tx, ty, 5.0F, 0xFF23262B);
        if (work.isPaused() || work.steps() == 0) {
            return "tune";
        }
        if (!listens) {
            return holding ? "tuning" : "listen";
        }
        float off = note - 1.0F;
        return Math.abs(off) <= near ? "right_good" : off > 0.0F ? "sharp_bad" : off > -0.05F ? "close_more" : "tune";
    }

    /** Where a note that's so much of what it should be is on the dial, in turns from the top. */
    private static float dial(float note) {
        return Mth.clamp((note - 1.0F) * 0.8F, -0.22F, 0.22F);
    }

    /** Black pipe still has a shine to it. */
    private static int mixed(int rgb) {
        int light = (rgb >> 16 & 255) + (rgb >> 8 & 255) + (rgb & 255);
        return light < 150 ? 0xFF3A3F46 : rgb;
    }

    // ---- leaks ----

    private static String leaks(GuiGraphics graphics, BoxWork work, BoxDesign design, float aimX, float aimY, Area area) {
        float edge = BoxWork.ON_SEAM * 1.1F;
        float beat = Mth.sin(Util.getMillis() * 0.012F);
        board(graphics, design, area.x(BoxWork.MIDDLE - BoxWork.SEAM_X - edge), area.y(0.5F + BoxWork.SEAM_Y + edge), area.x(BoxWork.MIDDLE + BoxWork.SEAM_X + edge), area.y(0.5F - BoxWork.SEAM_Y - edge), 1.0F);
        for (int i = 0; i < 44; i++) { // the joint all round it
            float[] a = BoxWork.seam(i / 44.0F);
            float[] b = BoxWork.seam((i + 1.0F) / 44.0F);
            Ink.line(graphics, area.x(a[0]), area.y(a[1]), area.x(b[0]), area.y(b[1]), 1.4F, 0xA0201812);
        }
        int cones = Math.min(4, design.cones());
        int cone = 0xFF000000 | design.color(BoxChoice.CONE_COLOR).rgb;
        for (int i = 0; i < cones; i++) {
            float x = area.x(BoxWork.MIDDLE + (i - (cones - 1) / 2.0F) * (cones > 3 ? 0.36F : cones > 2 ? 0.48F : 0.62F));
            float y = area.y(0.5F);
            float r = area.size * (cones > 3 ? 0.16F : cones > 2 ? 0.2F : 0.27F);
            Ink.disc(graphics, x, y, r, 0xFF000000 | design.color(BoxChoice.RING).rgb);
            Ink.disc(graphics, x, y, r * 0.92F, 0xFF1B1D21);
            Ink.disc(graphics, x, y, r * (0.76F + 0.02F * beat), shade(cone, 1.05F + 0.1F * beat));
            Ink.disc(graphics, x, y, r * (0.5F + 0.02F * beat), shade(cone, 0.82F + 0.1F * beat));
            Ink.disc(graphics, x, y, r * (0.3F + 0.02F * beat), shade(0xFF000000 | design.color(BoxChoice.CAP_COLOR).rgb, 1.1F));
        }
        for (int i = 0; i < work.leaks(); i++) {
            if (work.isStopped(i)) {
                float[] at = work.leakAt(i);
                Ink.disc(graphics, area.x(at[0]), area.y(at[1]), 6.0F, 0xFF8F9AA6);
                Ink.disc(graphics, area.x(at[0]) - 1.0F, area.y(at[1]) - 1.0F, 4.4F, 0xFFC9D2DB);
            }
        }
        // A stick with smoke coming off it. Where air gets out, it doesn't go straight up.
        float hx = area.x(aimX);
        float hy = area.y(aimY);
        float blows = work.blows(aimX, aimY);
        Ink.line(graphics, hx, hy, hx + 30.0F, hy + 34.0F, 2.2F, 0xFF9A6A3C);
        Ink.disc(graphics, hx, hy, 2.6F, 0xFFFF8A2C);
        Ink.disc(graphics, hx, hy, 1.4F, 0xFFFFE27A);
        long now = Util.getMillis();
        // (Out of the box is away from its middle.)
        float outX = aimX > BoxWork.MIDDLE ? 1.0F : -1.0F;
        for (int i = 0; i < 26; i++) {
            float t = ((now / 1500.0F) + i / 26.0F) % 1.0F;
            float wave = Mth.sin(t * 9.0F - now * 0.003F) * 3.0F * t;
            float gust = blows * (0.75F + 0.25F * Mth.sin(now * 0.03F + t * 14.0F));
            float x = hx + wave + outX * gust * 74.0F * (float) Math.sqrt(t) + ShapeMaker.hash(i, 2, 9) * 3.0F;
            float y = hy - 62.0F * t * (1.0F - 0.8F * blows) + gust * 7.0F * Mth.sin(now * 0.05F + i);
            Ink.disc(graphics, x, y, 1.6F + 5.0F * t, 0xE8EBEF | Math.round(130.0F * (1.0F - t)) << 24);
        }
        if (work.isPaused() || work.steps() == 0) {
            return "leaks";
        }
        boolean here = false;
        for (int i = 0; i < work.leaks(); i++) {
            here |= work.isStopped(i) && Math.hypot(work.leakAt(i)[0] - aimX, work.leakAt(i)[1] - aimY) < BoxWork.STOPS * 1.4F;
        }
        return here ? "stopped_good" : blows > 0.5F ? "leak_more" : blows > 0.05F ? "breeze_more" : "leaks";
    }
}
