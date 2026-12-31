package com.reiko.cars.client.seats;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.reiko.cars.ReikoCars;
import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.glass.ShapeMaker;
import com.reiko.cars.interior.Sewn;
import com.reiko.cars.interior.Stitch;
import com.reiko.cars.interior.Upholstery;
import com.reiko.cars.seats.SeatDesign;
import com.reiko.cars.seats.SeatForm;
import com.reiko.cars.seats.SeatWork;
import com.reiko.cars.seats.SeatWork.Stage;
import com.reiko.cars.seats.Tube;
import java.util.List;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/** What {@link SeatWork} looks like: a joint with a torch to it, a block of foam with a knife in it, and a cover that's being pulled over that. */
final class SeatWorkView {
    private static final int PALE = 0xFFE8EBEF;
    private static final int MUTED = 0xFF98A1AD;
    private static final int GREEN = 0xFF7BD88F;
    private static final int AMBER = 0xFFFFC83D;
    private static final int RED = 0xFFFF7A6B;
    private static final int RIGHT = 0xFF4FBF6B;
    private static final int GLUE = 0xFFE8D9A8;
    /** How high the bench is on the screen, and how far down that starts. */
    private static final int TALL = 140;
    private static final int UNDER = 18;
    /** How big a piece of the cover's worked out, to go over all of it again and again. */
    private static final int CLOTH = 128;

    @Nullable
    private static ResourceLocation plain;
    @Nullable
    private static ResourceLocation sewn;
    @Nullable
    private static Upholstery clothOf;

    private SeatWorkView() {
    }

    // ---- where everything is ----

    /** Where the bench is on the screen, and how big it is to one side of it. */
    private record Bench(float left, float top) {
        static Bench of(int x0, int y0, int x1) {
            return new Bench((x0 + x1 - TALL * SeatWork.ASPECT) / 2.0F, y0 + UNDER);
        }

        float x(float across) {
            return left + across * TALL;
        }

        float y(float up) {
            return top + (1.0F - up) * TALL;
        }
    }

    /** Where a hand is, across and up, 0 to 1, for the mouse being there. */
    static float[] aim(double mouseX, double mouseY, int x0, int y0, int x1) {
        Bench bench = Bench.of(x0, y0, x1);
        return new float[] {(float) (mouseX - bench.left) / (TALL * SeatWork.ASPECT), 1.0F - (float) (mouseY - bench.top) / TALL};
    }

    // ---- and what it looks like ----

    static void draw(GuiGraphics graphics, Font font, SeatWork work, SeatDesign design, boolean holding, float aimX, float aimY, int x0, int y0, int x1, int y1) {
        Stage stage = work.stage();
        if (stage == Stage.OVER) {
            return;
        }
        boolean metal = design.tube().isMetal();
        Component heading = SeatScreen.say("stage." + (stage == Stage.WELD && !metal ? "glue" : stage.name().toLowerCase(Locale.ROOT)));
        float done = work.share();
        // What there is to do altogether, and how far along that they are.
        int all = Stage.OVER.ordinal();
        for (int i = 0; i < all; i++) {
            int x = (x0 + x1) / 2 - all * 8 + i * 16;
            graphics.fill(x, y0 + 5, x + 13, y0 + 10, 0xFF0D0E10);
            graphics.fill(x + 1, y0 + 6, x + 1 + Math.round(11 * (i < work.stagesDone() ? 1.0F : i == work.stagesDone() ? done : 0.0F)), y0 + 9, i < work.stagesDone() ? RIGHT : AMBER);
        }
        Bench bench = Bench.of(x0, y0, x1);
        float hx = bench.x(aimX * SeatWork.ASPECT);
        float hy = bench.y(aimY);
        String says = switch (stage) {
            case WELD -> weld(graphics, work, design, bench, holding, hx, hy, x0, y0, x1, y1);
            case CARVE -> carve(graphics, work, design, bench, holding, hx, hy, x0, y0, x1, y1);
            default -> cover(graphics, work, design, bench, holding, hx, hy, x0, y0, x1, y1);
        };
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 300.0F);
        graphics.drawString(font, heading, x0 + 8, y0 + 4, PALE, true);
        Component much = stage == Stage.WELD ? SeatScreen.say("joint", work.joint() + 1, work.joints()) : SeatScreen.say("percent", Math.min(100, Math.round(done * 100.0F)));
        graphics.drawString(font, much, x1 - 8 - font.width(much), y0 + 4, MUTED, true);
        int color = says.endsWith("good") ? GREEN : says.endsWith("bad") ? RED : says.endsWith("more") ? AMBER : PALE;
        List<FormattedCharSequence> lines = font.split(SeatScreen.say("say." + says), x1 - x0 - 12);
        int top = y1 - lines.size() * 10 - 4;
        graphics.fill(x0, top, x1, y1, 0xD0101418);
        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), x0 + (x1 - x0 - font.width(lines.get(i))) / 2, top + 3 + i * 10, color, false);
        }
        graphics.pose().popPose();
    }

    private static int shade(int color, float by) {
        return Ink.shade(color, by) | 0xFF000000;
    }

    private static int faded(int color, float by) {
        return color & 0xFFFFFF | Math.round(255.0F * Mth.clamp(by, 0.0F, 1.0F)) << 24;
    }

    /** A wooden bench top, all the way across. */
    private static void boards(GuiGraphics graphics, int x0, int y0, int x1, int y1) {
        for (int y = y0; y < y1; y += 24) {
            float light = 0.9F + 0.18F * ShapeMaker.hash(y - y0, 5, 7);
            graphics.fillGradient(x0, y, x1, Math.min(y1, y + 23), shade(0xFF5E4630, light), shade(0xFF513B28, light));
            graphics.fill(x0, y + 23, x1, y + 24, 0xFF2C1F14);
            for (int i = 0; i < 5; i++) {
                int from = x0 + Math.round(ShapeMaker.hash(i, y - y0, 3) * (x1 - x0 - 60));
                graphics.fill(from, y + 4 + i * 4, from + 30 + Math.round(60 * ShapeMaker.hash(i, y - y0, 9)), y + 5 + i * 4, 0x28000000);
            }
        }
    }

    // ---- its frame ----

    private static String weld(GuiGraphics graphics, SeatWork work, SeatDesign design, Bench bench, boolean holding, float hx, float hy, int x0, int y0, int x1, int y1) {
        Tube tube = design.tube();
        boolean metal = tube.isMetal();
        int color = 0xFF000000 | design.tubeColor();
        int which = work.joint();
        long now = Util.getMillis();
        graphics.fillGradient(x0, y0, x1, y1, 0xFF2B2F35, 0xFF15171A);
        drawFrame(graphics, work, design, x0 + 10, y0 + UNDER + 4, x0 + 88, y0 + UNDER + TALL - 6);
        // Close up: the end of one tube, on the side of another.
        int left = Math.round(bench.x(SeatWork.SEAM_X)) - 16;
        int right = Math.round(bench.x(SeatWork.SEAM_X + SeatWork.SEAM)) + 16;
        int from = Math.round(bench.top) + 6;
        int to = Math.round(bench.top) + TALL - 30;
        SeatScreen.sunken(graphics, left, from, right, to, 0xFF0F1113);
        for (int i = left; i < right; i += 2) {
            float along = (i - left - 16.0F) / (right - left - 32.0F);
            int seam = Math.round(bench.y(work.seam(which, Mth.clamp(along, 0.0F, 1.0F))));
            float grain = metal ? 1.0F : 0.9F + 0.16F * ShapeMaker.hash(i / 5, which, 3);
            // (The upper one's lit from above; the lower one goes away from you, both ways.)
            graphics.fillGradient(i, from, i + 2, seam, shade(color, 1.25F * grain), shade(color, 0.72F * grain));
            graphics.fillGradient(i, seam, i + 2, Math.min(to, seam + 16), shade(color, 0.6F * grain), shade(color, 1.05F * grain));
            graphics.fillGradient(i, Math.min(to, seam + 16), i + 2, to, shade(color, 1.05F * grain), shade(color, 0.35F * grain));
            graphics.fill(i, seam - 1, i + 2, seam + 1, 0xFF0A0B0C);
        }
        float each = SeatWork.SEAM * TALL / SeatWork.BEADS;
        float first = bench.x(SeatWork.SEAM_X) + each / 2.0F;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 40.0F);
        graphics.drawManaged(() -> {
            for (int k = 0; k < SeatWork.BEADS * 4; k++) {
                float on = k / 4.0F;
                int cell = Math.min((int) on, SeatWork.BEADS - 1);
                float much = Mth.lerp(on - cell, work.bead(which, cell), work.bead(which, Math.min(cell + 1, SeatWork.BEADS - 1)));
                if (much < 0.06F || on > SeatWork.BEADS - 1) {
                    continue;
                }
                float x = first + on * each;
                float y = bench.y(work.seam(which, (on + 0.5F) / SeatWork.BEADS));
                float share = Math.min(1.0F, much / SeatWork.ENOUGH);
                float round = 1.6F + 3.6F * share + (much > SeatWork.ENOUGH ? 1.4F * Math.min(1.0F, much - SeatWork.ENOUGH) : 0.0F);
                boolean burnt = much > SeatWork.BURNT;
                if (metal && burnt) { // through it
                    Ink.disc(graphics, x, y, round + 1.6F, 0xFFB5401C);
                    Ink.disc(graphics, x, y, round, 0xFF090A0B);
                } else if (metal) {
                    int bead = shade(0xFFAEB5BD, (0.62F + 0.4F * share) * (k % 4 < 2 ? 1.12F : 0.88F));
                    Ink.disc(graphics, x, y, round + 0.8F, much > SeatWork.BURNT - 0.35F ? 0xFF8A4B2A : 0xFF33373C);
                    Ink.disc(graphics, x, y, round, bead);
                } else {
                    if (burnt && k % 4 == 1) { // it runs
                        Ink.line(graphics, x, y, x, y + 12.0F + 8.0F * ShapeMaker.hash(k, which, 4), 3.4F, shade(GLUE, 0.9F));
                    }
                    Ink.disc(graphics, x, y, round + 0.6F, shade(GLUE, 0.62F));
                    Ink.disc(graphics, x, y, round, shade(GLUE, 0.92F + 0.1F * (k % 2)));
                }
            }
        });
        graphics.pose().popPose();
        // How much there is all along it, and how much there should be.
        int gauge = to + 20;
        float most = 2.2F;
        for (int i = 0; i < SeatWork.BEADS; i++) {
            int x = Math.round(first + (i - 0.5F) * each);
            int next = Math.round(first + (i + 0.5F) * each) - 1;
            float much = Math.min(most, work.bead(which, i));
            graphics.fill(x, gauge - 15, next, gauge, 0xFF0B0C0E);
            graphics.fill(x, gauge - Math.round(SeatWork.BURNT / most * 15.0F), next, gauge - Math.round(SeatWork.ENOUGH / most * 15.0F), 0x504FBF6B);
            graphics.fill(x, gauge - Math.round(much / most * 15.0F), next, gauge, much > SeatWork.BURNT ? RED : much >= SeatWork.ENOUGH ? RIGHT : AMBER);
        }
        boolean lit = holding && !work.isPaused();
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 100.0F);
        graphics.drawManaged(() -> {
            if (metal) {
                torch(graphics, hx, hy);
                if (lit) {
                    float flicker = 0.8F + 0.4F * ShapeMaker.hash((int) (now / 35L), 1, 2);
                    Ink.disc(graphics, hx, hy, 26.0F * flicker, 0x18A8CCFF);
                    Ink.disc(graphics, hx, hy, 15.0F * flicker, 0x40BBD9FF);
                    Ink.disc(graphics, hx, hy, 7.0F * flicker, 0xA0E6F2FF);
                    Ink.disc(graphics, hx, hy, 3.6F, 0xFFFFFFFF);
                    for (int i = 0; i < (work.isSparking() ? 16 : 7); i++) {
                        float t = ((now + i * 61L) % 380L) / 380.0F;
                        float way = ShapeMaker.hash(i, (int) ((now + i * 61L) / 380L), 2) * Mth.TWO_PI;
                        float sx = hx + Mth.sin(way) * 44.0F * t;
                        float sy = hy - Mth.cos(way) * 32.0F * t + 40.0F * t * t;
                        Ink.line(graphics, sx, sy, sx + Mth.sin(way) * 4.0F, sy - Mth.cos(way) * 3.0F + 4.0F * t, 1.1F, faded(i % 3 == 0 ? 0xFFFFF3C4 : 0xFFFFB347, 1.0F - t));
                    }
                }
            } else {
                bottle(graphics, hx, hy, lit);
            }
        });
        graphics.pose().popPose();
        String key = metal ? "weld" : "glue";
        if (work.isPaused() || !work.isUsed()) {
            return key;
        }
        float least = Float.MAX_VALUE;
        float worst = 0.0F;
        boolean begun = false;
        for (int i = 0; i < SeatWork.BEADS; i++) {
            least = Math.min(least, work.bead(which, i));
            worst = Math.max(worst, work.bead(which, i));
            begun |= work.bead(which, i) > 0.0F;
        }
        float along = Mth.clamp((hx - bench.x(SeatWork.SEAM_X)) / (SeatWork.SEAM * TALL), 0.0F, 1.0F);
        int under = Mth.clamp((int) (along * SeatWork.BEADS), 0, SeatWork.BEADS - 1);
        if (lit && Math.abs(hy - bench.y(work.seam(which, along))) > SeatWork.BESIDE * TALL * 0.55F) {
            return key + "_off_more";
        }
        if (lit && work.bead(which, under) > SeatWork.BURNT - 0.35F) {
            return key + "_slow_bad";
        }
        return least >= SeatWork.ENOUGH ? key + "_let_good" : lit ? key + "ing_good" : begun ? key + "_gaps_more" : key + "_next";
    }

    /** All of the frame, small, with a light on every joint: green for those that are done. */
    private static void drawFrame(GuiGraphics graphics, SeatWork work, SeatDesign design, int x0, int y0, int x1, int y1) {
        List<float[]> hoop = SeatForm.hoop(design, 0.0F);
        float wide = 1.0F;
        for (float[] at : hoop) {
            wide = Math.max(wide, Math.abs(at[0]) * 2.0F);
        }
        float scale = Math.min((x1 - x0 - 8) / wide, (y1 - y0 - 8) / SeatForm.tall(design));
        float cx = (x0 + x1) / 2.0F;
        float low = (y0 + y1) / 2.0F + SeatForm.tall(design) * scale / 2.0F;
        int color = 0xFF000000 | design.tubeColor();
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 20.0F);
        graphics.drawManaged(() -> {
            for (int pass = 0; pass < 2; pass++) {
                float thick = pass == 0 ? 5.6F : 3.6F;
                int with = pass == 0 ? 0xFF08090A : shade(color, 1.15F);
                for (float[] brace : SeatForm.braces(design, 0.0F)) {
                    Ink.line(graphics, cx + brace[0] * scale, low - brace[1] * scale, cx + brace[2] * scale, low - brace[3] * scale, thick - 0.8F, pass == 0 ? with : shade(color, 0.92F));
                }
                for (int i = 0; i < hoop.size(); i++) {
                    float[] a = hoop.get(i);
                    float[] b = hoop.get((i + 1) % hoop.size());
                    Ink.line(graphics, cx + a[0] * scale, low - a[1] * scale, cx + b[0] * scale, low - b[1] * scale, thick, with);
                    Ink.disc(graphics, cx + a[0] * scale, low - a[1] * scale, thick / 2.0F, with);
                }
            }
            for (int i = 0; i < work.joints(); i++) {
                float[] at = work.jointAt(i);
                boolean here = i == work.joint();
                float x = cx + at[0] * scale;
                float y = low - at[1] * scale;
                Ink.disc(graphics, x, y, here ? 4.6F + 0.8F * Mth.sin(Util.getMillis() * 0.008F) : 3.4F, 0xFF0D0E10);
                Ink.disc(graphics, x, y, here ? 3.4F : 2.4F, here ? AMBER : work.isWelded(i) ? RIGHT : 0xFF8D949E);
            }
        });
        graphics.pose().popPose();
    }

    private static void torch(GuiGraphics graphics, float x, float y) {
        Ink.line(graphics, x + 1.5F, y - 2.0F, x + 7.0F, y - 12.0F, 3.0F, 0xFFC98B4A);
        Ink.line(graphics, x + 7.0F, y - 12.0F, x + 13.0F, y - 24.0F, 7.0F, 0xFF2A2C30);
        Ink.line(graphics, x + 6.2F, y - 13.0F, x + 11.6F, y - 24.0F, 2.0F, 0xFF6A7078);
        Ink.line(graphics, x + 13.0F, y - 23.0F, x + 34.0F, y - 44.0F, 8.5F, 0xFFB3382E);
        Ink.line(graphics, x + 12.0F, y - 25.0F, x + 32.0F, y - 45.0F, 2.6F, 0xFFE0695E);
        Ink.line(graphics, x + 34.0F, y - 44.0F, x + 60.0F, y - 58.0F, 5.0F, 0xFF17191C);
    }

    private static void bottle(GuiGraphics graphics, float x, float y, boolean squeezed) {
        Ink.patch(graphics, x, y, x + 6.0F, y - 11.0F, x + 11.0F, y - 8.5F, x + 1.0F, y + 0.5F, 0xFFE0695E);
        Ink.line(graphics, x + 7.0F, y - 9.0F, x + 13.0F, y - 19.0F, 9.0F, 0xFFB3382E);
        Ink.line(graphics, x + 13.0F, y - 19.0F, x + 32.0F, y - 51.0F, squeezed ? 14.0F : 17.0F, 0xFFD8C27A);
        Ink.line(graphics, x + 10.0F, y - 21.0F, x + 28.0F, y - 51.0F, 4.0F, 0xFFF4E7B4);
        if (squeezed) {
            Ink.disc(graphics, x, y, 2.6F, GLUE);
        }
    }

    // ---- its foam ----

    /** The outline's place {@code i} on the screen, {@code out} further out than the line's drawn. */
    private static float[] edge(SeatWork work, Bench bench, int i, float out) {
        float[] at = work.line(i);
        return new float[] {bench.x(at[0] + at[2] * out), bench.y(at[1] + at[3] * out)};
    }

    private static String carve(GuiGraphics graphics, SeatWork work, SeatDesign design, Bench bench, boolean holding, float hx, float hy, int x0, int y0, int x1, int y1) {
        int foam = 0xFF000000 | design.foam().rgb;
        int all = SeatForm.ROUND;
        long now = Util.getMillis();
        boards(graphics, x0, y0, x1, y1);
        float[][] has = new float[all][];
        float[][] line = new float[all][];
        float least = 0.0F;
        for (int i = 0; i < all; i++) {
            has[i] = edge(work, bench, i, work.left(i));
            line[i] = edge(work, bench, i, 0.0F);
            least = Math.min(least, work.left(i));
        }
        float kx = bench.x(work.knifeX());
        float ky = bench.y(work.knifeY());
        boolean cutting = holding && work.isCutting();
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 40.0F);
        graphics.drawManaged(() -> {
            // What's to come off is paler, and what's to stay has holes in it.
            strips(graphics, has, 5.0F, 0x70000000);
            strips(graphics, has, 3.0F, shade(foam, 0.6F));
            strips(graphics, has, 0.0F, shade(foam, 1.16F));
            strips(graphics, line, 0.0F, foam);
            for (int i = 0; i < 170; i++) {
                int at = 1 + (int) (ShapeMaker.hash(i, 1, 6) * (all / 2 - 2));
                float share = 0.04F + 0.92F * ShapeMaker.hash(i, 2, 6);
                float x = Mth.lerp(share, line[at][0], line[all - at][0]);
                float y = Mth.lerp(share, line[at][1], line[all - at][1]);
                Ink.disc(graphics, x, y, 0.7F + ShapeMaker.hash(i, 3, 6), shade(foam, 0.84F));
            }
            for (int i = 0; i < all; i++) {
                int next = (i + 1) % all;
                boolean gone = work.left(i) < -SeatWork.NEAR;
                if (gone) {
                    Ink.patch(graphics, line[i][0], line[i][1], line[next][0], line[next][1], has[next][0], has[next][1], has[i][0], has[i][1], 0xC0B3261E);
                }
                float mx = Mth.lerp(0.66F, line[i][0], line[next][0]);
                float my = Mth.lerp(0.66F, line[i][1], line[next][1]);
                Ink.line(graphics, line[i][0], line[i][1], mx, my, 1.4F, gone ? RED : work.left(i) <= SeatWork.NEAR * 1.9F ? GREEN : 0xFF2F7F48);
            }
            if (cutting) { // crumbs
                for (int i = 0; i < 8; i++) {
                    float t = ((now + i * 57L) % 400L) / 400.0F;
                    float way = ShapeMaker.hash(i, 4, 2) * Mth.TWO_PI;
                    Ink.disc(graphics, kx + Mth.sin(way) * 22.0F * t, ky - Mth.cos(way) * 16.0F * t + 24.0F * t * t, 1.9F, faded(shade(foam, 1.1F), 1.0F - t));
                }
            }
            knife(graphics, kx, ky + (cutting ? 1.6F * Mth.sin(now * 0.05F) : 0.0F));
            if (Math.hypot(hx - kx, hy - ky) > 4.0) { // where it's being pushed to
                Ink.line(graphics, kx, ky, hx, hy, 0.8F, 0x80FFFFFF);
                Ink.arc(graphics, hx, hy, 2.0F, 3.0F, 0.0F, 1.0F, 0xC0FFFFFF);
            }
        });
        graphics.pose().popPose();
        return work.isPaused() || !work.isUsed() ? "carve" : holding && least < -SeatWork.NEAR * 1.5F && inside(work) ? "carve_deep_bad" : work.share() > 0.82F ? "carve_last_good" : design.foam().wanders > 0.004F ? "carving_soft" : "carving";
    }

    /** Whether the knife's in too deep just now. */
    private static boolean inside(SeatWork work) {
        float best = Float.MAX_VALUE;
        float out = 0.0F;
        for (int i = 0; i < SeatForm.ROUND; i++) {
            float[] at = work.line(i);
            float far = (float) Math.hypot(work.knifeX() - at[0], work.knifeY() - at[1]);
            if (far < best) {
                best = far;
                out = (work.knifeX() - at[0]) * at[2] + (work.knifeY() - at[1]) * at[3];
            }
        }
        return out < -SeatWork.NEAR;
    }

    /** All there is inside an outline, {@code down} the screen from there: from one side of it to the other, a bit at a time. */
    private static void strips(GuiGraphics graphics, float[][] of, float down, int color) {
        int all = of.length;
        for (int i = 0; i < all / 2; i++) {
            float[] a = of[i];
            float[] b = of[i + 1];
            float[] c = of[(all - i - 1) % all];
            float[] d = of[(all - i) % all];
            Ink.patch(graphics, a[0], a[1] + down, b[0], b[1] + down, c[0], c[1] + down, d[0], d[1] + down, color);
        }
    }

    /** A long one, with teeth, and its tip at (x, y). */
    private static void knife(GuiGraphics graphics, float x, float y) {
        Ink.line(graphics, x + 1.0F, y - 1.0F, x + 30.0F, y - 38.0F, 6.0F, 0xFF23262B);
        Ink.line(graphics, x, y, x + 29.0F, y - 37.0F, 4.6F, 0xFFC9CED5);
        Ink.line(graphics, x + 1.4F, y + 0.4F, x + 30.0F, y - 36.0F, 1.4F, 0xFFF4F6F8);
        for (int i = 0; i < 9; i++) {
            float t = i / 9.0F;
            Ink.disc(graphics, x - 1.6F + 29.0F * t, y - 2.6F - 37.0F * t, 1.1F, 0xFF7E858E);
        }
        Ink.line(graphics, x + 29.0F, y - 37.0F, x + 31.0F, y - 39.6F, 9.0F, 0xFFB08C46);
        Ink.line(graphics, x + 31.0F, y - 39.6F, x + 48.0F, y - 61.0F, 8.0F, 0xFF3B2A20);
        Ink.line(graphics, x + 30.0F, y - 41.0F, x + 46.0F, y - 61.0F, 2.4F, 0xFF6E503C);
    }

    // ---- and its cover ----

    private static String cover(GuiGraphics graphics, SeatWork work, SeatDesign design, Bench bench, boolean holding, float hx, float hy, int x0, int y0, int x1, int y1) {
        int all = SeatForm.ROUND;
        long now = Util.getMillis();
        boards(graphics, x0, y0, x1, y1);
        cloth(design.cover());
        // How far out the edge of it is: loose where there's no clip yet, and out to somebody's hand where that has hold of it.
        float[] outs = new float[SeatWork.CLIPS];
        for (int i = 0; i < SeatWork.CLIPS; i++) {
            float tight = work.tight(i);
            outs[i] = i == work.holding() ? 0.03F + Math.min(1.3F, work.pull()) * SeatWork.PULL : tight < 0.0F ? 0.062F : 0.012F + 0.06F * Math.max(0.0F, SeatWork.SLACK - tight);
        }
        float[][] edge = new float[all][];
        for (int i = 0; i < all; i++) {
            int a = SeatWork.CLIPS - 1;
            for (int k = 0; k < SeatWork.CLIPS; k++) {
                a = SeatWork.place(k) <= i ? k : a;
            }
            int b = (a + 1) % SeatWork.CLIPS;
            float gap = Math.floorMod(SeatWork.place(b) - SeatWork.place(a), all);
            float share = Math.floorMod(i - SeatWork.place(a), all) / gap;
            float loose = Mth.lerp(share, work.tight(a) < 0.0F && a != work.holding() ? 1.0F : 0.0F, work.tight(b) < 0.0F && b != work.holding() ? 1.0F : 0.0F);
            float eased = share * share * (3.0F - 2.0F * share);
            edge[i] = edge(work, bench, i, Mth.lerp(eased, outs[a], outs[b]) + loose * (0.016F * Mth.sin(i * 1.9F) + 0.004F * Mth.sin(now * 0.003F + i)));
        }
        graphics.drawManaged(() -> strips(graphics, edge, 4.0F, 0x80000000));
        graphics.flush();
        // The main color round the outside, and what's sewn down the middle.
        float side = 0.21F;
        band(graphics, edge, plain, 0.0F, side, 0.62F, 1.0F, 0);
        band(graphics, edge, plain, 1.0F - side, 1.0F, 1.0F, 0.62F, 0);
        band(graphics, edge, sewn, side, 0.5F, 0.9F, 1.06F, 3);
        band(graphics, edge, sewn, 0.5F, 1.0F - side, 1.06F, 0.9F, 3);
        band(graphics, edge, plain, side, 1.0F - side, 0.96F, 0.96F, -3);
        int thread = 0xFF000000 | design.cover().thread();
        boolean lopsided = work.isLopsided();
        int best = lopsided ? work.next() : -1;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 60.0F);
        graphics.drawManaged(() -> {
            for (int i = 3; i < all / 2 - 3; i++) { // the seam between the two
                for (float at : new float[] {side, 1.0F - side}) {
                    float[] a = across(edge, i, at);
                    float[] b = across(edge, i + 1, at);
                    Ink.line(graphics, a[0], a[1], Mth.lerp(0.62F, a[0], b[0]), Mth.lerp(0.62F, a[1], b[1]), 1.3F, thread);
                }
            }
            for (int i = 0; i < SeatWork.CLIPS; i++) {
                float[] at = work.clip(i);
                float x = bench.x(at[0]);
                float y = bench.y(at[1]);
                float ox = at[2];
                float oy = -at[3];
                float tight = work.tight(i);
                if (tight >= 0.0F) { // a ring, pinched shut over its edge
                    boolean good = tight >= SeatWork.SLACK && tight <= SeatWork.TIGHT;
                    Ink.line(graphics, x - oy * 6.0F, y + ox * 6.0F, x + oy * 6.0F, y - ox * 6.0F, 4.6F, 0xFF15181C);
                    Ink.line(graphics, x - oy * 5.4F, y + ox * 5.4F, x + oy * 5.4F, y - ox * 5.4F, 3.0F, 0xFFD5DAE0);
                    Ink.disc(graphics, x - ox * 7.0F, y - oy * 7.0F, 2.2F, good ? RIGHT : tight > SeatWork.TIGHT ? RED : AMBER);
                } else if (i != work.holding()) {
                    float beat = 0.6F + 0.4F * Mth.sin(now * 0.006F);
                    boolean wanted = i == best;
                    Ink.disc(graphics, x, y, wanted ? 5.4F : 4.4F, 0xFF15181C);
                    Ink.disc(graphics, x, y, wanted ? 4.2F : 3.2F, wanted ? AMBER : faded(0xFFFFFFFF, work.holding() >= 0 ? 0.4F : 0.55F + 0.45F * beat));
                    if (work.holding() < 0) { // which way it goes
                        float far = 9.0F + 2.5F * beat;
                        int with = wanted ? AMBER : 0xD0FFFFFF;
                        Ink.line(graphics, x + ox * 6.5F, y + oy * 6.5F, x + ox * far, y + oy * far, 1.5F, with);
                        Ink.patch(graphics, x + ox * (far + 4.0F), y + oy * (far + 4.0F), x + ox * far - oy * 3.0F, y + oy * far + ox * 3.0F, x + ox * far, y + oy * far, x + ox * far + oy * 3.0F, y + oy * far - ox * 3.0F, with);
                    }
                }
            }
            // How far to one side it's been pulled by now.
            float cx = bench.left + 15.0F;
            float cy = bench.top + TALL - 20.0F;
            float[] leans = work.leans();
            Ink.disc(graphics, cx, cy, 15.0F, 0xFF0D0E10);
            Ink.disc(graphics, cx, cy, 13.6F, 0xFF2D3A30);
            Ink.arc(graphics, cx, cy, 6.4F, 7.2F, 0.0F, 1.0F, 0xFF6FA57B);
            float much = Math.min(1.0F, 10.0F / Math.max(0.01F, 7.0F * (float) Math.hypot(leans[0], leans[1]) / 1.42F));
            Ink.disc(graphics, cx + leans[0] * 7.0F / 1.42F * much, cy - leans[1] * 7.0F / 1.42F * much, 3.4F, lopsided ? AMBER : GREEN);
            hand(graphics, hx, hy, work.holding() >= 0);
        });
        graphics.pose().popPose();
        float pull = work.pull();
        if (work.holding() >= 0) {
            gauge(graphics, pull, Math.round(bench.x(SeatWork.ASPECT)) - 12, Math.round(bench.top) + 8, Math.round(bench.top) + TALL - 8);
            return pull > SeatWork.TIGHT + 0.03F ? "cover_hard_bad" : pull >= SeatWork.SLACK ? "cover_now_good" : "cover_pull_more";
        }
        if (work.isPaused() || work.clipped() == 0) {
            return "cover";
        }
        float was = work.tight(work.last());
        return lopsided ? "cover_side_more" : was < SeatWork.SLACK ? "cover_slack_more" : was > SeatWork.TIGHT ? "cover_over_more" : "covering_good";
    }

    private static float[] across(float[][] of, int i, float share) {
        float[] a = of[i];
        float[] b = of[(of.length - i) % of.length];
        return new float[] {Mth.lerp(share, a[0], b[0]), Mth.lerp(share, a[1], b[1])};
    }

    /** Part of the way across the outline in cloth, from {@code from} to {@code to}: all along it but for {@code ends} at either end, or only those if that's less than nothing. */
    private static void band(GuiGraphics graphics, float[][] of, ResourceLocation cloth, float from, float to, float lightFrom, float lightTo, int ends) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, cloth);
        RenderSystem.enableBlend();
        RenderSystem.disableCull();
        BufferBuilder to3 = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        Matrix4f pose = graphics.pose().last().pose();
        int half = of.length / 2;
        for (int i = 0; i < half; i++) {
            boolean end = i < Math.abs(ends) || i >= half - Math.abs(ends);
            if (ends > 0 && end || ends < 0 && !end) {
                continue;
            }
            float[][] corners = {across(of, i, from), across(of, i + 1, from), across(of, i + 1, to), across(of, i, to)};
            for (int k = 0; k < 4; k++) {
                int light = Math.round(255.0F * Math.min(1.0F, k < 2 ? lightFrom : lightTo));
                to3.addVertex(pose, corners[k][0], corners[k][1], 0.0F).setUv((corners[k][1] - of[0][1]) / CLOTH, (corners[k][0] - of[0][0]) / CLOTH).setColor(light, light, light, 255);
            }
        }
        MeshData mesh = to3.build();
        if (mesh != null) {
            BufferUploader.drawWithShader(mesh);
        }
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    /** Works out what the cover looks like close up. */
    private static void cloth(Upholstery cover) {
        if (cover.equals(clothOf)) {
            return;
        }
        forget();
        clothOf = cover;
        plain = register("plain", Sewn.swatch(new Upholstery(cover.fabric(), Stitch.PLAIN, cover.insert(), cover.main(), cover.thread()), CLOTH, 0));
        sewn = register("sewn", Sewn.swatch(cover, CLOTH, 0));
    }

    private static ResourceLocation register(String name, int[] texels) {
        NativeImage image = new NativeImage(CLOTH, CLOTH, false);
        for (int i = 0; i < texels.length; i++) {
            image.setPixelRGBA(i % CLOTH, i / CLOTH, texels[i]);
        }
        ResourceLocation id = ReikoCars.id("dynamic/seats/" + name);
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(image));
        return id;
    }

    /** Lets go of what the cover looks like, once nobody's making one. */
    static void forget() {
        for (ResourceLocation each : new ResourceLocation[] {plain, sewn}) {
            if (each != null) {
                Minecraft.getInstance().getTextureManager().release(each);
            }
        }
        plain = sewn = null;
        clothOf = null;
    }

    private static void hand(GuiGraphics graphics, float x, float y, boolean pinching) {
        float wide = pinching ? 4.4F : 6.0F;
        Ink.disc(graphics, x, y, wide + 1.2F, 0xFF101114);
        Ink.disc(graphics, x, y, wide, 0xFFE0B08C);
        Ink.line(graphics, x - 3.0F, y - 1.5F, x + 3.0F, y - 1.5F, 0.8F, 0xFFB98560);
        Ink.line(graphics, x - 3.0F, y + 1.0F, x + 3.0F, y + 1.0F, 0.8F, 0xFFB98560);
    }

    /** How tight it is, and how tight it should be. */
    private static void gauge(GuiGraphics graphics, float value, int x, int y0, int y1) {
        int tall = y1 - y0;
        float top = SeatWork.TEARS * 1.06F;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 80.0F);
        graphics.fill(x - 1, y0 - 1, x + 11, y1 + 1, 0xFF0B0C0E);
        graphics.fillGradient(x, y0, x + 10, y1, 0xFF8A5A3A, 0xFF2A2622);
        graphics.fill(x, y1 - Math.round(SeatWork.TIGHT / top * tall), x + 10, y1 - Math.round(SeatWork.SLACK / top * tall), RIGHT);
        graphics.fill(x, y0, x + 10, y1 - Math.round(SeatWork.TEARS / top * tall), 0xFFB3261E);
        int needle = y1 - Math.round(Math.min(1.0F, value / top) * tall);
        graphics.fill(x - 5, needle - 1, x + 13, needle + 2, 0xFF101317);
        graphics.fill(x - 4, needle, x + 12, needle + 1, 0xFFFFFFFF);
        graphics.pose().popPose();
    }
}
