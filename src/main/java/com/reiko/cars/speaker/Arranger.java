package com.reiko.cars.speaker;

import com.reiko.cars.speaker.BoxThing.Kind;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/** Puts what's on the front of a speaker box where it fits best: tries every sensible way there is, and keeps the one with the most room round everything. */
final class Arranger {
    private enum Where {
        NONE, SIDES, RIGHT, MIDDLE, BOTTOM, TOP
    }

    /** More room than this between things is no better. */
    private static final float PLENTY = 5.0F;

    private final BoxDesign design;
    private final float wall;
    private final float half;
    private final float high;
    private final int cones;
    private final int ports;
    private final int tweeters;

    private Arranger(BoxDesign design) {
        this.design = design;
        this.wall = design.wall();
        this.half = design.across() / 2.0F;
        this.high = design.faceHigh();
        this.cones = design.cones();
        this.ports = design.ports();
        this.tweeters = design.tweeters();
    }

    static List<BoxThing> of(BoxDesign design) {
        return new Arranger(design).best();
    }

    private List<BoxThing> best() {
        List<BoxThing> best = List.of();
        float most = Float.NEGATIVE_INFINITY;
        for (Where port : ports == 0 ? new Where[] {Where.NONE} : new Where[] {Where.SIDES, Where.BOTTOM, Where.TOP, Where.RIGHT, Where.MIDDLE}) {
            for (Where tweeter : tweeters == 0 ? new Where[] {Where.NONE} : new Where[] {Where.TOP, Where.SIDES, Where.MIDDLE}) {
                for (int rows = 1; rows <= cones; rows++) {
                    List<BoxThing> tried = tried(port, tweeter, rows);
                    if (tried == null) {
                        continue;
                    }
                    // (One that's the same on both sides looks better, if there's nothing else in it.)
                    float room = Math.min(PLENTY, room(tried)) - (port == Where.RIGHT ? 0.8F : 0.0F) - 0.05F * rows;
                    if (room > most) {
                        most = room;
                        best = tried;
                    }
                }
            }
        }
        if (!design.letters().isEmpty()) {
            best = new ArrayList<>(best);
            best.add(letters(best));
        }
        return List.copyOf(best);
    }

    @Nullable
    private List<BoxThing> tried(Where port, Where tweeter, int rows) {
        if (port == Where.SIDES && ports % 2 != 0 || (port == Where.MIDDLE || tweeter == Where.MIDDLE) && (cones % 2 != 0 || cones / 2 < rows) || port == Where.MIDDLE && tweeter == Where.MIDDLE) {
            return null;
        }
        List<BoxThing> out = new ArrayList<>();
        float[] in = {-half + wall, wall, half - wall, high - wall}; // (what's left of it: left, bottom, right, top)
        float gap = room(port, Kind.PORT, ports, in, out);
        gap = Math.max(gap, room(tweeter, Kind.TWEETER, tweeters, in, out));
        if (gap > 0.0F) {
            cones(rows, cones / 2, in[0], -gap / 2.0F, in, out);
            cones(rows, cones / 2, gap / 2.0F, in[2], in, out);
        } else {
            cones(rows, cones, in[0], in[2], in, out);
        }
        return out;
    }

    /** Puts {@code count} of {@code kind} along one edge or another, and takes the room they need off {@code in}; what they leave open in the middle is what's given back. */
    private float room(Where where, Kind kind, int count, float[] in, List<BoxThing> out) {
        if (count == 0 || where == Where.NONE) {
            return 0.0F;
        }
        float[] size = BoxThing.half(design, kind);
        float edge = 1.0F;
        switch (where) {
            case SIDES -> {
                for (int side = -1; side <= 1; side += 2) {
                    column(kind, count / 2, side < 0 ? in[0] + edge + size[0] : in[2] - edge - size[0], in, out);
                }
                in[0] += edge + size[0] * 2.0F;
                in[2] -= edge + size[0] * 2.0F;
            }
            case RIGHT -> {
                column(kind, count, in[2] - edge - size[0], in, out);
                in[2] -= edge + size[0] * 2.0F;
            }
            case MIDDLE -> {
                column(kind, count, 0.0F, in, out);
                return size[0] * 2.0F;
            }
            case BOTTOM, TOP -> {
                float y = where == Where.BOTTOM ? in[1] + edge + size[1] : in[3] - edge - size[1];
                for (int i = 0; i < count; i++) {
                    out.add(thing(kind, in[0] + (in[2] - in[0]) * (i + 0.5F) / count, y));
                }
                in[where == Where.BOTTOM ? 1 : 3] += (where == Where.BOTTOM ? 1.0F : -1.0F) * (edge + size[1] * 2.0F);
            }
            default -> {
            }
        }
        return 0.0F;
    }

    private void column(Kind kind, int count, float x, float[] in, List<BoxThing> out) {
        for (int i = 0; i < count; i++) {
            out.add(thing(kind, x, in[1] + (in[3] - in[1]) * (i + 0.5F) / count));
        }
    }

    /** {@code count} speakers in {@code rows}, the odd ones at the bottom. */
    private void cones(int rows, int count, float left, float right, float[] in, List<BoxThing> out) {
        int done = 0;
        for (int row = 0; row < rows; row++) {
            int here = (count - done + rows - row - 1) / (rows - row);
            for (int i = 0; i < here; i++) {
                out.add(thing(Kind.CONE, left + (right - left) * (i + 0.5F) / here, in[1] + (in[3] - in[1]) * (row + 0.5F) / rows));
            }
            done += here;
        }
    }

    private static BoxThing thing(Kind kind, float x, float y) {
        return new BoxThing(kind, Math.clamp(Math.round(x), -BoxDesign.FAR, BoxDesign.FAR), Math.clamp(Math.round(y), 0, BoxDesign.HIGH));
    }

    /** How much room there is between whatever's closest together, or closest to the edge. */
    private float room(List<BoxThing> things) {
        float least = Float.MAX_VALUE;
        for (int i = 0; i < things.size(); i++) {
            BoxThing one = things.get(i);
            least = Math.min(least, BoxThing.inside(one.half(design), one.x(), one.y(), half - wall, high) - (one.y() * 2 < high ? wall : 0.0F));
            for (int k = 0; k < i; k++) {
                least = Math.min(least, one.apart(design, things.get(k)));
            }
        }
        return least;
    }

    /** Letters go wherever there's the most room for them once everything else is on: in the middle if they can. */
    private BoxThing letters(List<BoxThing> things) {
        float[] size = BoxThing.half(design, Kind.LETTERS);
        BoxThing best = new BoxThing(Kind.LETTERS, 0, Math.round(high / 2.0F));
        float most = Float.NEGATIVE_INFINITY;
        for (int x = 0; x <= (int) (half - size[0]); x += 2) {
            for (int y = (int) Math.ceil(size[1]); y <= high - size[1]; y++) {
                for (int side = x == 0 ? 1 : -1; side <= 1; side += 2) {
                    BoxThing here = new BoxThing(Kind.LETTERS, x * side, y);
                    float room = Math.min(2.0F, BoxThing.inside(size, x, y, half, high));
                    for (BoxThing other : things) {
                        room = Math.min(room, here.apart(design, other));
                    }
                    room -= x * 0.012F + (side < 0 ? 0.01F : 0.0F) + 0.002F * y;
                    if (room > most) {
                        most = room;
                        best = here;
                    }
                }
            }
        }
        return best;
    }
}
