package com.reiko.cars.client.mufflers;

import com.reiko.cars.client.machining.Ink;
import com.reiko.cars.mufflers.MufflerDesign;
import com.reiko.cars.mufflers.MufflerDesign.Packing;
import com.reiko.cars.mufflers.MufflerDesign.Room;
import com.reiko.cars.sound.Muffling.Kind;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

/**
 * A muffler sawn in half from end to end, on a Muffler Bench's screen: its walls, the pipes and holes through them, what's packed round those, and the gas finding its way
 * through from the engine's end on the left to the way out on the right. Always to the same scale, so a long one's longer.
 */
final class Cutaway {
    /** How much of the screen half an inch is. */
    static final float SCALE = 4.5F;
    private static final float NECK = 15.0F;
    private static final int PIPE = 0xFFB4BAC4;
    private static final int PIPE_DARK = 0xFF737A85;
    private static final int DARK = 0xFF14161A;

    private final MufflerDesign design;
    private final float x0;
    private final float cy;
    /** Half as tall as it is, and as the pipe through it is wide. */
    private final float h;
    private final float r;
    /** Where each wall is, with both ends. */
    private final float[] walls;
    /** How far from the middle the way through each of them is. */
    private final float[] holes;

    Cutaway(MufflerDesign design, float cx, float cy) {
        this.design = design;
        this.cy = cy;
        this.h = design.tall() * SCALE;
        this.r = Math.min(design.inches() * SCALE, h - 3.0F);
        this.x0 = cx - design.length() * SCALE / 2.0F;
        List<Room> rooms = design.rooms();
        walls = new float[rooms.size() + 1];
        holes = new float[rooms.size() + 1];
        walls[0] = x0;
        for (int i = 0; i < rooms.size(); i++) {
            walls[i + 1] = walls[i] + rooms.get(i).length() * SCALE;
        }
        for (int i = 1; i < rooms.size(); i++) {
            Room a = rooms.get(i - 1);
            Room b = rooms.get(i);
            float side = i % 2 == 0 ? -1.0F : 1.0F;
            if (isPipe(a) || isPipe(b)) {
                holes[i] = 0.0F;
            } else if (a.kind() == Kind.OPEN || b.kind() == Kind.OPEN) {
                float out = Math.max(a.kind() == Kind.OPEN ? a.tune() : 0, b.kind() == Kind.OPEN ? b.tune() : 0) / (float) MufflerDesign.TUNES;
                holes[i] = side * out * Math.max(0.0F, h - hole() - 3.0F);
            }
        }
    }

    private static boolean isPipe(Room room) {
        return room.kind() == Kind.PACKED || room.kind() == Kind.RESONATOR;
    }

    /** Half as wide as a hole in a wall is drawn. */
    private float hole() {
        return Math.min(r, h * 0.42F);
    }

    /** Which wall {@code x} is on, the last end counting as one, or -1. */
    int wallAt(double x, double y) {
        if (Math.abs(y - cy) > h + 5.0F) {
            return -1;
        }
        for (int i = 1; i < walls.length; i++) {
            if (Math.abs(x - walls[i]) <= 3.0F) {
                return i - 1;
            }
        }
        return -1;
    }

    /** Which room that's in, or -1. */
    int roomAt(double x, double y) {
        if (Math.abs(y - cy) > h + 1.0F) {
            return -1;
        }
        for (int i = 0; i + 1 < walls.length; i++) {
            if (x >= walls[i] && x < walls[i + 1]) {
                return i;
            }
        }
        return -1;
    }

    float wall(int which) {
        return walls[which + 1];
    }

    /** Where the middle of room {@code which} is. */
    float[] room(int which) {
        return new float[] {(walls[which] + walls[which + 1]) / 2.0F, cy + h * 0.6F};
    }

    private int shell(float by) {
        int color = switch (design.finish()) {
            case PAINTED -> 0xBA2022;
            case BLACK -> 0x3A3C42;
            default -> design.metal() == MufflerDesign.Metal.CARBON ? 0x44474E : design.metal().color;
        };
        return Ink.shade(0xFF000000 | color, by);
    }

    /** Draws it, with room {@code chosen} standing out and the wall after room {@code held} lit up; what's packed in it as burnt as {@code burnt}. */
    void draw(GuiGraphics graphics, int chosen, int held, int burnt) {
        float end = walls[walls.length - 1];
        // The necks, and what's outside: the shell, with the light on top of it.
        for (int side = 0; side < 2; side++) {
            float a = side == 0 ? x0 - NECK : end;
            float b = side == 0 ? x0 : end + NECK;
            fill(graphics, a, cy - r - 1.5F, b, cy + r + 1.5F, PIPE_DARK);
            fill(graphics, a, cy - r - 1.5F, b, cy - r - 0.5F, PIPE);
            fill(graphics, a, cy - r, b, cy + r, DARK);
        }
        fill(graphics, x0 - 2.5F, cy - h - 2.5F, end + 2.5F, cy + h + 2.5F, shell(0.66F));
        fill(graphics, x0 - 2.5F, cy - h - 2.5F, end + 2.5F, cy - h - 1.0F, shell(1.2F));
        fill(graphics, x0, cy - h, end, cy + h, 0xFF262A31);
        List<Room> rooms = design.rooms();
        for (int i = 0; i < rooms.size(); i++) {
            float a = walls[i];
            float b = walls[i + 1];
            if (i == chosen) {
                fill(graphics, a, cy - h, b, cy + h, 0xFF38404C);
            }
            switch (rooms.get(i).kind()) {
                case OPEN -> {
                }
                case PACKED -> packed(graphics, rooms.get(i), i, a, b, burnt);
                case RESONATOR -> resonator(graphics, rooms.get(i), a, b);
                case TURN -> turn(graphics, rooms.get(i), i, a, b);
            }
        }
        // The walls, with holes in.
        for (int i = 1; i < walls.length - 1; i++) {
            boolean lit = held == i - 1;
            fill(graphics, walls[i] - 1.0F, cy - h, walls[i] + 1.0F, cy + h, lit ? 0xFFFFC83D : 0xFFC2C8D1);
            float wide = isPipe(rooms.get(i - 1)) || isPipe(rooms.get(i)) ? r : hole();
            fill(graphics, walls[i] - 1.0F, cy + holes[i] - wide, walls[i] + 1.0F, cy + holes[i] + wide, DARK);
        }
        fill(graphics, x0 - 2.5F, cy - r, x0, cy + r, DARK);
        fill(graphics, end, cy - r, end + 2.5F, cy + r, DARK);
        if (held == rooms.size() - 1) {
            fill(graphics, end, cy - h - 2.5F, end + 2.5F, cy + h + 2.5F, 0xFFFFC83D);
        }
        if (chosen >= 0) {
            float a = walls[chosen] + (chosen == 0 ? 0.0F : 1.0F);
            float b = walls[chosen + 1] - (chosen == rooms.size() - 1 ? 0.0F : 1.0F);
            for (float y : new float[] {cy - h, cy + h - 1.0F}) {
                fill(graphics, a, y, b, y + 1.0F, 0xFFFFC83D);
            }
        }
        gas(graphics);
    }

    private static void fill(GuiGraphics graphics, float x0, float y0, float x1, float y1, int color) {
        if (x1 > x0 && y1 > y0) {
            Ink.patch(graphics, x0, y0, x0, y1, x1, y1, x1, y0, color);
        }
    }

    /** A pipe straight across, with its two sides broken by {@code gaps} holes in each. */
    private void pipe(GuiGraphics graphics, float a, float b, float y, float half, int gaps, float wide) {
        fill(graphics, a, y - half, b, y + half, DARK);
        for (int side = -1; side <= 1; side += 2) {
            fill(graphics, a, y + side * half - 0.75F, b, y + side * half + 0.75F, side < 0 ? PIPE : PIPE_DARK);
            for (int i = 0; i < gaps; i++) {
                float at = a + (b - a) * (i + 0.5F) / gaps;
                fill(graphics, at - wide, y + side * half - 0.75F, at + wide, y + side * half + 0.75F, DARK);
            }
        }
    }

    private void packed(GuiGraphics graphics, Room room, int which, float a, float b, int burnt) {
        Packing packing = design.packing();
        int color = switch (packing) {
            case FIBERGLASS -> 0xFFE9C6CE;
            case STEEL_WOOL -> 0xFF9AA1AC;
            case BASALT -> 0xFF8C7B62;
            case WOOL -> 0xFFF0EBDD;
        };
        float left = 1.0F - 0.88F * burnt / MufflerDesign.STEPS;
        // Tufts of it: closer together the tighter it's packed. What's burnt is gone, or black.
        float step = 6.2F - 0.42F * room.tune();
        for (int side = -1; side <= 1; side += 2) {
            for (int row = 0; r + 2.5F + row * step < h; row++) {
                for (int i = 0; a + 2.0F + i * step < b - 1.0F; i++) {
                    int seed = which * 911 + row * 57 + i * 131 + side * 17;
                    float rough = (seed * 7919 >>> 5 & 63) / 63.0F;
                    if (rough > left + 0.12F) {
                        continue;
                    }
                    float x = a + 2.5F + i * step + (row & 1) * step * 0.4F;
                    float y = cy + side * (r + 3.0F + row * step + rough * 1.2F);
                    if (x < b - 1.5F && Math.abs(y - cy) < h - 1.0F) {
                        int hue = Ink.shade(color, (burnt > 0 && rough > left * 0.6F ? 0.3F : 0.62F) + 0.3F * rough);
                        Ink.line(graphics, x - step * 0.42F, y - 0.8F, x + step * 0.42F, y + 0.8F - rough * 1.6F, 1.7F, hue);
                    }
                }
            }
        }
        pipe(graphics, a, b, cy, r, Math.max(2, Math.round((b - a) / 5.0F)), 1.0F);
    }

    private void resonator(GuiGraphics graphics, Room room, float a, float b) {
        // (Shut in all round but for the holes: the more there are, the higher what it swallows.)
        float push = 0.5F + 0.5F * Mth.sin(Util.getMillis() / 90.0F);
        int glow = 0xFF000000 | Mth.lerpInt(push, 0x26, 0x30) << 16 | Mth.lerpInt(push, 0x34, 0x4A) << 8 | Mth.lerpInt(push, 0x44, 0x66);
        fill(graphics, a + 1.0F, cy - h + 1.0F, b - 1.0F, cy - r, glow);
        fill(graphics, a + 1.0F, cy + r, b - 1.0F, cy + h - 1.0F, glow);
        pipe(graphics, a, b, cy, r, 1 + room.tune() / 2, 1.3F);
    }

    /** How wide the pipes are where the gas turns round, and how far apart. */
    private float[] turns() {
        float d = Math.min(h - 2.0F, h * 0.62F);
        return new float[] {Math.min(r * 0.8F, d * 0.4F), d};
    }

    private void turn(GuiGraphics graphics, Room room, int which, float a, float b) {
        float[] is = turns();
        float gap = gap(room, a, b);
        Ink.line(graphics, a, cy + holes[which], a + 5.0F, cy - is[1], is[0] * 2.0F, DARK);
        pipe(graphics, a + 4.0F, b - gap, cy - is[1], is[0], 0, 0.0F);
        pipe(graphics, a + gap, b - gap, cy, is[0], 0, 0.0F);
        pipe(graphics, a + gap, b - 4.0F, cy + is[1], is[0], 0, 0.0F);
        Ink.line(graphics, b - 5.0F, cy + is[1], b, cy + holes[which + 1], is[0] * 2.0F, DARK);
    }

    /** How much room there's left for it to turn round in: less, the further the pipes reach. */
    private static float gap(Room room, float a, float b) {
        return Math.max(4.0F, (b - a) * (0.42F - 0.036F * room.tune()));
    }

    // ---- the gas ----

    /** The way it goes, from one end to the other. */
    private List<float[]> way() {
        List<float[]> out = new ArrayList<>();
        out.add(new float[] {x0 - NECK, cy});
        out.add(new float[] {x0, cy});
        float[] is = turns();
        for (int i = 0; i < design.rooms().size(); i++) {
            Room room = design.rooms().get(i);
            float a = walls[i];
            float b = walls[i + 1];
            if (room.kind() == Kind.TURN) {
                float gap = gap(room, a, b);
                float in = gap * 0.45F;
                out.add(new float[] {a + 5.0F, cy - is[1]});
                out.add(new float[] {b - gap, cy - is[1]});
                out.add(new float[] {b - in, cy - is[1] * 0.5F});
                out.add(new float[] {b - gap, cy});
                out.add(new float[] {a + gap, cy});
                out.add(new float[] {a + in, cy + is[1] * 0.5F});
                out.add(new float[] {a + gap, cy + is[1]});
                out.add(new float[] {b - 5.0F, cy + is[1]});
            }
            out.add(new float[] {b, cy + holes[i + 1]});
        }
        float end = walls[walls.length - 1];
        out.add(new float[] {end + NECK, cy});
        return out;
    }

    private void gas(GuiGraphics graphics) {
        List<float[]> way = way();
        float[] far = new float[way.size()];
        for (int i = 1; i < far.length; i++) {
            far[i] = far[i - 1] + (float) Math.hypot(way.get(i)[0] - way.get(i - 1)[0], way.get(i)[1] - way.get(i - 1)[1]);
        }
        float whole = far[far.length - 1];
        // (The harder it is to get through, the slower.)
        float speed = 34.0F + 60.0F * design.free();
        float apart = 11.0F;
        float first = Util.getMillis() % 100_000L / 1000.0F * speed % apart;
        int at = 1;
        for (float s = first; s < whole; s += apart) {
            while (at < far.length - 1 && far[at] < s) {
                at++;
            }
            float t = (s - far[at - 1]) / Math.max(0.01F, far[at] - far[at - 1]);
            float x = Mth.lerp(t, way.get(at - 1)[0], way.get(at)[0]);
            float y = Mth.lerp(t, way.get(at - 1)[1], way.get(at)[1]);
            float cool = s / whole;
            int color = 0xFF000000 | Mth.lerpInt(cool, 255, 120) << 16 | Mth.lerpInt(cool, 150, 150) << 8 | Mth.lerpInt(cool, 60, 190);
            Ink.disc(graphics, x, y, 1.5F, color);
        }
    }
}
