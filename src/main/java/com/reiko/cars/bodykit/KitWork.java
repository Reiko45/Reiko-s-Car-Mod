package com.reiko.cars.bodykit;

import com.reiko.cars.glass.Tracing;
import java.util.ArrayList;
import java.util.List;

/** The hand work at a Body Kit Bench: first it's cut out of the sheet, all along its edge; then it's riveted together (see {@link Rivets}). */
public final class KitWork {
    /** How much nearer the line than glass wants it: most of it's a lot longer than it's high. */
    private static final float STRICT = 0.6F;
    private static final float CUT = 0.6F;
    private static final int STEP = 4;
    /** How wide the board is. */
    private static final float WIDE = KitDesign.HALF * 2.0F;

    private KitWork() {
    }

    /** The cutting of {@code design}, not begun on yet. */
    public static Tracing cutting(KitDesign design) {
        return new Tracing(line(design), STRICT);
    }

    /** All the way round what's to be cut out, in shares of the board's width about the middle of it: a grille's opening, a bumper laid out flat, or a wing from above. */
    public static float[][] line(KitDesign design) {
        List<float[]> round = round(design);
        float[] place = place(round, design);
        float[][] line = new float[round.size()][];
        for (int i = 0; i < line.length; i++) {
            line[i] = new float[] {(round.get(i)[0] - place[0]) * place[2] / WIDE, (round.get(i)[1] - place[1]) * place[2] / WIDE};
        }
        return line;
    }

    /** Where the middle of that is on the board, and how many times bigger than there it's worked on. (For a spoiler, see {@link #back}.) */
    public static float[] place(KitDesign design) {
        return place(round(design), design);
    }

    private static float[] place(List<float[]> round, KitDesign design) {
        float[] box = com.reiko.cars.glass.Shears.box(round);
        boolean one = design.what != KitDesign.What.GRILLE || design.get(Dial.COUNT) == 0;
        // (Of a grille that's in two or three there's just the one to do: the others are cut the same.)
        return new float[] {one ? 0.0F : (box[0] + box[2]) / 2.0F, (box[1] + box[3]) / 2.0F, one ? 1.0F : Math.min(WIDE / (box[2] - box[0]), 90.0F / (box[3] - box[1]))};
    }

    /** How far down the sheet a spoiler's cut from something is that's {@code z} of the model's pixels behind the edge of the trunk. */
    public static float back(float z) {
        return 24.0F + z * BACK;
    }

    /** How many points of the board that is for each of them. */
    public static final float BACK = 6.0F;

    private static List<float[]> round(KitDesign design) {
        List<float[]> out = new ArrayList<>();
        switch (design.what) {
            case GRILLE -> {
                for (float[] at : GrilleShape.lines(design).getLast()) {
                    out.add(new float[] {at[0], at[1]});
                }
            }
            case SPOILER -> along(out, x -> back(KitShapes.sweep(design, x) - KitShapes.chord(design, x)), x -> back(KitShapes.sweep(design, x)));
            default -> along(out, design::topAt, design::bottomAt);
        }
        return out;
    }

    /** From the left along one edge, and back along the other. */
    private static void along(List<float[]> out, java.util.function.Function<Float, Float> top, java.util.function.Function<Float, Float> bottom) {
        for (int x = -KitDesign.HALF; x <= KitDesign.HALF; x += STEP) {
            out.add(new float[] {x, top.apply((float) x)});
        }
        for (int x = KitDesign.HALF; x >= -KitDesign.HALF; x -= STEP) {
            out.add(new float[] {x, bottom.apply((float) x)});
        }
    }

    /** How it came out, 0 to 100. */
    public static int score(Tracing cut, Rivets rivets) {
        return Math.round(cut.score() * CUT + rivets.score() * (1.0F - CUT));
    }
}
