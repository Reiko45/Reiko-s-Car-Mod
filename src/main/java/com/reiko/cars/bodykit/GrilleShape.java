package com.reiko.cars.bodykit;

import com.reiko.cars.glass.ShapeMaker;
import com.reiko.cars.glass.ShapeMaker.Patch;
import com.reiko.cars.glass.Shears;
import java.util.ArrayList;
import java.util.List;

/** Puts a grille together: a panel round the outside of what somebody's drawn, a frame round the edge of that, and whatever's across it. */
final class GrilleShape {
    /** How far behind the face of the nose the dark is. */
    private static final float BACK = -0.33F;
    /** How far the panel's in front of that, and goes past the hole in it. */
    private static final float PANEL = 0.1F;
    private static final float OVER = 0.16F;

    private final KitDesign design;
    private final KitShapes.Room room;
    private final KitForge forge;
    private final Dial.Nose nose;
    private final float bow;
    private final float lean;

    GrilleShape(KitDesign design, KitShapes.Room room, KitForge forge) {
        this.design = design;
        this.room = room;
        this.forge = forge;
        this.nose = Dial.Nose.values()[design.get(Dial.NOSE)];
        this.bow = nose == Dial.Nose.FLAT ? 0.0F : 0.22F * (design.get(Dial.BOW) + 1);
        this.lean = 0.3F * (design.get(Dial.LEAN) - Dial.LEAN.first);
    }

    /** The outline of each opening on the board, from left to right. */
    static List<float[][]> lines(KitDesign design) {
        List<float[][]> out = new ArrayList<>();
        int count = design.get(Dial.COUNT) + 1;
        float wide = KitDesign.HALF * 2.0F / count;
        float[][] line = design.own.line();
        float edge = count == 1 ? 0.0F : 2.0F;
        for (int i = 0; i < count; i++) {
            boolean mirrored = i * 2 + 1 < count;
            float left = -KitDesign.HALF + wide * i + (i == 0 ? 0.0F : edge);
            float room = wide - (i == 0 ? 0.0F : edge) - (i == count - 1 ? 0.0F : edge);
            float[][] own = new float[line.length][];
            for (int k = 0; k < own.length; k++) {
                float[] at = line[k];
                own[mirrored ? own.length - 1 - k : k] = new float[] {left + room * (mirrored ? 1.0F - at[0] : at[0]), at[1] * KitDesign.TALL};
            }
            out.add(own);
        }
        return out;
    }

    void make() {
        float across = room.grille() / KitDesign.HALF;
        float down = (room.high() - room.low()) / KitDesign.TALL;
        // What the panel's on, which stays flat; and what the rest follows.
        KitSheet flat = new KitSheet(forge, across, down, -1) {
            @Override
            float[] at(float x, float y, float out) {
                return new float[] {-x * across, room.high() - y * down, -room.length() - out};
            }

            @Override
            float[] bends() {
                return new float[0];
            }
        };
        float[] bends = switch (nose) {
            case FLAT -> new float[0];
            case POINTED -> new float[] {0.0F};
            default -> new float[] {-80, -64, -48, -32, -16, 0, 16, 32, 48, 64, 80};
        };
        KitSheet face = new KitSheet(forge, across, down, -1) {
            @Override
            float[] at(float x, float y, float out) {
                return new float[] {-x * across, room.high() - y * down, -room.length() - out - bowed(x, y)};
            }

            @Override
            float[] bends() {
                return bends;
            }
        };
        float front = 0.3F + 0.17F * design.get(Dial.PROUD);
        float wide = 0.2F + 0.13F * design.get(Dial.RIM);
        Skin frame = design.skin(Dial.FRAME);
        float bars = front - 0.1F - 0.15F * design.get(Dial.DEEP);
        List<float[][]> lines = lines(design);
        List<Shears> holes = new ArrayList<>();
        KitSheet.Across with = new KitSheet.Across(design.fill(), design.bars, design.skin(Dial.BARS), KitShapes.pitch(design), KitShapes.thick(design), bars, bars - 0.4F);
        for (float[][] raw : lines) {
            float[][] line = face.pointed(raw);
            Shears shears = new Shears(line);
            holes.add(shears);
            float[][] outer = face.grown(line, wide);
            float[][] middle = face.grown(line, wide * 0.35F);
            KitSheet.Out foot = (x, y) -> PANEL - 0.03F;
            face.ring(frame, 0, outer, flat, foot, outer, face, (x, y) -> front - 0.12F, -1.0F, 0.0F);
            face.ring(frame, 0, outer, face, (x, y) -> front - 0.12F, middle, face, (x, y) -> front, -0.4F, 1.0F);
            face.ring(frame, 0, middle, face, (x, y) -> front, line, face, (x, y) -> front - 0.05F, 0.3F, 1.0F);
            face.ring(frame, 0, line, face, (x, y) -> front - 0.05F, line, face, (x, y) -> Math.min(bars, front) - 0.45F, 1.0F, 0.0F);
            behind(face, flat, shears, bars);
            face.fill(line, shears, with);
        }
        panel(flat, holes);
        for (KitThing thing : design.things) {
            new KitThings(design, forge, face, front).put(thing);
        }
    }

    /** How far out of the face of the nose the middle of it comes, and its top or its bottom. */
    private float bowed(float x, float y) {
        float side = Math.min(1.0F, Math.abs(x) / KitDesign.HALF);
        float out = switch (nose) {
            case FLAT -> 0.0F;
            case ROUND -> bow * (1.0F - side * side);
            case POINTED -> bow * (1.0F - side);
            case HOLLOW -> bow * side * side;
        };
        float up = 1.0F - 2.0F * y / KitDesign.TALL;
        return out + (lean == 0.0F ? 0.0F : lean * up + Math.abs(lean));
    }

    /** What's between the bars. */
    private void behind(KitSheet face, KitSheet flat, Shears shears, float bars) {
        float w = shears.right - shears.left;
        float h = shears.bottom - shears.top;
        switch (Dial.Behind.values()[design.get(Dial.BEHIND)]) {
            case DARK -> flat.sheet(shears, BACK, ShapeMaker.TRIM, flat.dark(), shears.left, shears.top, w, h);
            case PAINTED -> flat.sheet(shears, BACK * 0.5F, ShapeMaker.BODY, forge.sheet(Skin.PAINTED, w * flat.across, h * flat.down), shears.left, shears.top, w, h);
            case MESH -> {
                int tw = Math.clamp(Math.round(w * flat.across * 8.0F / 4.0F) * 4, 4, 192);
                int th = Math.clamp(Math.round(h * flat.down * 8.0F / 4.0F) * 4, 4, 128);
                float fine = tw / (w * flat.across);
                Patch patch = forge.maker.patch("behind " + tw + " " + th, tw, th, (x, y) -> Fill.HONEYCOMB.at(Skin.BLACK, x, y, tw, th, 0, 0.8F, 0.22F, fine));
                face.sheet(shears, bars - 0.42F, ShapeMaker.TRIM, patch, shears.left, shears.top, w, h);
            }
            case OPEN -> {
            }
        }
    }

    /** What's round the openings, over the rest of the hole there is in the nose. */
    private void panel(KitSheet flat, List<Shears> holes) {
        float ox = OVER / flat.across;
        float oy = OVER / flat.down;
        float x0 = -KitDesign.HALF - ox;
        float x1 = KitDesign.HALF + ox;
        float y0 = -oy;
        float y1 = KitDesign.TALL + oy;
        List<List<float[]>> pieces = new ArrayList<>();
        pieces.add(List.of(new float[] {x0, y0}, new float[] {x1, y0}, new float[] {x1, y1}, new float[] {x0, y1}));
        for (Shears hole : holes) {
            List<List<float[]>> left = new ArrayList<>();
            for (List<float[]> piece : pieces) {
                hole.cut(piece, null, left);
            }
            pieces = left;
        }
        Skin skin = design.skin(Dial.AROUND);
        Patch patch = forge.sheet(skin, (x1 - x0) * flat.across, (y1 - y0) * flat.down);
        for (List<float[]> piece : pieces) {
            // (What's nothing but the bit over the edge, all of it's hidden, or there's nothing to it.)
            float[] box = Shears.box(piece);
            if (box[2] <= -KitDesign.HALF + 0.01F || box[0] >= KitDesign.HALF - 0.01F || box[3] <= 0.01F || box[1] >= KitDesign.TALL - 0.01F) {
                continue;
            }
            forge.face(skin, 0, patch, piece.stream().map(at -> KitForge.corner(flat.at(at[0], at[1], PANEL), (at[0] - x0) / (x1 - x0) * patch.width, (at[1] - y0) / (y1 - y0) * patch.height)).toList(), 0, 0, -1);
        }
    }
}
