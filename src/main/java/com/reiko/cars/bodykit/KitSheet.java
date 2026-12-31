package com.reiko.cars.bodykit;

import com.reiko.cars.bodykit.KitForge.Spot;
import com.reiko.cars.glass.LampShapes;
import com.reiko.cars.glass.Shears;
import com.reiko.cars.glass.ShapeMaker;
import com.reiko.cars.glass.ShapeMaker.Patch;
import java.util.ArrayList;
import java.util.List;

/**
 * The face of a grille or a bumper: what's drawn on the board is on it somewhere. It's flat, or bent any way that's wanted, and whatever's to go on it or in it is made
 * to follow that.
 */
abstract class KitSheet {
    final KitForge forge;
    /** How far apart two points on the board are on it, across and down, in the model's pixels. */
    final float across;
    final float down;

    /** Which way across the car the board goes: the front's drawn as somebody in front of it sees it, so its right's the car's left. */
    final int side;

    KitSheet(KitForge forge, float across, float down, int side) {
        this.forge = forge;
        this.across = across;
        this.down = down;
        this.side = side;
    }

    /** Where ({@code x}, {@code y}) on the board is on the car, {@code out} from the face, in the part's own pixels. */
    abstract float[] at(float x, float y, float out);

    /** Where across the board it's bent, from the left. */
    abstract float[] bends();

    /** Which way it looks there. */
    float[] way(float x, float y) {
        float[] a = at(x, y, 0.0F);
        float[] b = at(x, y, 1.0F);
        return KitForge.unit(KitForge.minus(b, a));
    }

    /** There, with the board's ways for its own: to its right, up and out. */
    Spot spot(float x, float y, float out) {
        Spot spot = Spot.of(at(x, y, out), way(x, y));
        float[] a = spot.a();
        return side > 0 ? spot : new Spot(spot.o(), new float[] {-a[0], -a[1], -a[2]}, spot.b(), spot.c());
    }

    /** The smaller of the two: how big a point is, for what has to stay round. */
    float fine() {
        return Math.min(across, down);
    }

    /** A piece cut up wherever the face is bent, from left to right. */
    List<List<float[]>> bent(List<float[]> piece) {
        List<List<float[]>> out = new ArrayList<>();
        List<float[]> rest = piece;
        for (float x : bends()) {
            float[] box = Shears.box(rest);
            if (x <= box[0] + 0.05F) {
                continue;
            }
            if (x >= box[2] - 0.05F) {
                break;
            }
            List<float[]> left = Shears.side(rest, -1.0F, 0.0F, x);
            if (left.size() >= 3) {
                out.add(left);
            }
            rest = Shears.side(rest, 1.0F, 0.0F, -x);
            if (rest.size() < 3) {
                return out;
            }
        }
        out.add(rest);
        return out;
    }

    /** {@code line}, {@code by} pixels further out all the way round. */
    float[][] grown(float[][] line, float by) {
        float[][] own = new float[line.length][];
        for (int i = 0; i < own.length; i++) {
            own[i] = new float[] {line[i][0] * across, line[i][1] * down};
        }
        float[][] out = LampShapes.grown(own, by);
        for (float[] at : out) {
            at[0] /= across;
            at[1] /= down;
        }
        return out;
    }

    /** With a point wherever the face is bent, so that what goes along it is as well. */
    float[][] pointed(float[][] line) {
        List<float[]> out = new ArrayList<>();
        for (int i = 0; i < line.length; i++) {
            float[] a = line[i];
            float[] b = line[(i + 1) % line.length];
            out.add(a);
            List<Float> at = new ArrayList<>();
            for (float x : bends()) {
                if (Math.min(a[0], b[0]) + 0.2F < x && Math.max(a[0], b[0]) - 0.2F > x) {
                    at.add((x - a[0]) / (b[0] - a[0]));
                }
            }
            at.sort(null);
            for (float t : at) {
                out.add(new float[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t});
            }
        }
        return out.toArray(float[][]::new);
    }

    /** What's to go across an opening, and how far out the front of that is and the back of it. */
    record Across(Fill fill, List<KitDesign.Bar> own, Skin skin, float pitch, float thick, float front, float back) {
    }

    /** Lays whatever goes across the opening {@code line} in it. */
    void fill(float[][] line, Shears shears, Across with) {
        Skin skin = with.skin;
        float w = shears.right - shears.left;
        float h = shears.bottom - shears.top;
        if (with.fill.isSheet) {
            int tw = Math.clamp(Math.round(w * across * 8.0F / 4.0F) * 4, 4, 192);
            int th = Math.clamp(Math.round(h * down * 8.0F / 4.0F) * 4, 4, 128);
            float fine = tw / (w * across);
            Patch patch = forge.maker.patch(with.fill + " " + skin + " " + tw + " " + th + " " + with.pitch + " " + with.thick, tw, th,
                    (x, y) -> with.fill.at(skin, x, y, tw, th, forge.accent, with.pitch, with.thick, fine));
            sheet(shears, with.front, with.fill == Fill.SOLID && skin.isPainted() ? ShapeMaker.BODY : ShapeMaker.TRIM, patch, shears.left, shears.top, w, h);
        }
        List<float[][]> strips = new ArrayList<>();
        for (Fill.Bar bar : with.fill.bars(shears.left * across, shears.top * down, shears.right * across, shears.bottom * down, with.pitch, with.thick)) {
            strips.add(strip(bar.x0(), bar.y0(), bar.x1(), bar.y1(), bar.wide(), bar.tip()));
        }
        for (KitDesign.Bar bar : with.own) {
            for (int q = 1; q >= (bar.both() ? -1 : 1); q -= 2) {
                strips.add(strip(q * bar.x0() * across, bar.y0() * down, q * bar.x1() * across, bar.y1() * down, 0.14F + 0.13F * bar.wide(), 0.0F));
            }
        }
        for (int i = 0; i < strips.size(); i++) {
            // (A hair further out than the last, where they cross.)
            bar(strips.get(i), shears, skin, with.front + (i % 2) * 0.012F + (i >= strips.size() - with.own.size() * 2 ? 0.05F : 0.0F), with.back);
        }
    }

    /** The four corners of a bar on the board, and how far along it and across it each is, in pixels: and at the end of the first, how far its lower edge leans in. */
    private float[][] strip(float x0, float y0, float x1, float y1, float wide, float tip) {
        float length = Math.max(1.0E-3F, (float) Math.hypot(x1 - x0, y1 - y0));
        float nx = -(y1 - y0) / length * wide / 2.0F;
        float ny = (x1 - x0) / length * wide / 2.0F;
        return new float[][] {{(x0 - nx) / across, (y0 - ny) / down, 0.0F, 0.0F}, {(x1 - nx) / across, (y1 - ny) / down, length, 0.0F},
                {(x1 + nx) / across, (y1 + ny) / down, length, wide}, {(x0 + nx) / across, (y0 + ny) / down, 0.0F, wide}, {tip}};
    }

    /** What of {@code bar} is inside {@code shears}, in as few pieces as it can be: it's only in more than one if there's something in its way. */
    private static List<List<float[]>> inside(Shears shears, List<float[]> bar) {
        List<List<float[]>> out = new ArrayList<>();
        float from = Float.NaN;
        float to = 0.0F;
        for (List<Shears.Run> band : shears.bands()) {
            List<float[]> here = band.isEmpty() ? List.of() : between(bar, band.getFirst().y0(), band.getFirst().y1());
            if (here.size() >= 3 && band.stream().anyMatch(run -> here.stream().allMatch(at -> holds(run, at)))) {
                from = Float.isNaN(from) ? band.getFirst().y0() : from;
                to = band.getFirst().y1();
                continue;
            }
            if (!Float.isNaN(from)) {
                out.add(between(bar, from, to));
                from = Float.NaN;
            }
            if (here.size() >= 3) {
                shears.cut(here, out, null);
            }
        }
        if (!Float.isNaN(from)) {
            out.add(between(bar, from, to));
        }
        return out;
    }

    private static List<float[]> between(List<float[]> piece, float y0, float y1) {
        List<float[]> top = Shears.side(piece, 0.0F, 1.0F, -y0);
        return top.size() < 3 ? top : Shears.side(top, 0.0F, -1.0F, y1);
    }

    private static boolean holds(Shears.Run run, float[] at) {
        float down = Math.clamp((at[1] - run.y0()) / (run.y1() - run.y0()), 0.0F, 1.0F);
        return at[0] >= KitForge.mix(run.left0(), run.left1(), down) - 0.01F && at[0] <= KitForge.mix(run.right0(), run.right1(), down) + 0.01F;
    }

    private void bar(float[][] strip, Shears shears, Skin skin, float front, float back) {
        float wide = strip[2][3];
        float tip = strip[4][0] * Math.min(0.55F, wide * 0.9F);
        List<List<float[]>> pieces = inside(shears, List.of(strip[0], strip[1], strip[2], strip[3]));
        Patch patch = forge.sheet(skin, 20.0F, wide);
        Patch side = forge.sheet(skin, 20.0F, 0.6F);
        for (List<float[]> cut : pieces) {
            for (List<float[]> piece : bent(cut)) {
                float from = Float.MAX_VALUE;
                float mx = 0.0F;
                float my = 0.0F;
                for (float[] at : piece) {
                    from = Math.min(from, at[2]);
                    mx += at[0] / piece.size();
                    my += at[1] / piece.size();
                }
                float start = (float) Math.floor(from / 4.0F) * 4.0F;
                float u0 = start > 60.0F ? start : start % 16.0F - start;
                float[] way = way(mx, my);
                forge.face(skin, 0, patch, piece.stream().map(at -> KitForge.corner(at(at[0], at[1], front - tip * at[3] / wide), Math.clamp((at[2] + u0) * KitForge.FINE, 0.0F, patch.width),
                        at[3] / wide * patch.height)).toList(), way);
                for (int i = 0; i < piece.size(); i++) {
                    float[] a = piece.get(i);
                    float[] b = piece.get((i + 1) % piece.size());
                    boolean top = a[3] < 0.01F && b[3] < 0.01F;
                    boolean bottom = a[3] > wide - 0.01F && b[3] > wide - 0.01F;
                    if (!top && !bottom) {
                        continue;
                    }
                    float lean = bottom ? tip : 0.0F;
                    float[] pa = at(a[0], a[1], front - lean);
                    float[] pb = at(b[0], b[1], front - lean);
                    float[] middle = at(mx, my, front - lean);
                    float[] out = {(pa[0] + pb[0]) / 2.0F - middle[0], (pa[1] + pb[1]) / 2.0F - middle[1], (pa[2] + pb[2]) / 2.0F - middle[2]};
                    float ua = Math.clamp((a[2] + u0) * KitForge.FINE, 0.0F, side.width);
                    float ub = Math.clamp((b[2] + u0) * KitForge.FINE, 0.0F, side.width);
                    float v = bottom ? side.height : 0.0F;
                    forge.face(skin, KitForge.DETAIL, side, List.of(KitForge.corner(pa, ua, v), KitForge.corner(pb, ub, v), KitForge.corner(at(b[0], b[1], Math.min(back, front - lean - 0.05F)), ub, side.height * 0.5F),
                            KitForge.corner(at(a[0], a[1], Math.min(back, front - lean - 0.05F)), ua, side.height * 0.5F)), out);
                }
            }
        }
    }

    /** Everything inside {@code shears}, {@code out} from the face, with {@code patch} over the {@code w} by {@code h} from ({@code x0}, {@code y0}) on. */
    void sheet(Shears shears, float out, int bone, Patch patch, float x0, float y0, float w, float h) {
        for (List<Shears.Run> band : shears.bands()) {
            for (Shears.Run run : band) {
                List<float[]> corners = List.of(new float[] {run.left0(), run.y0()}, new float[] {run.right0(), run.y0()}, new float[] {run.right1(), run.y1()}, new float[] {run.left1(), run.y1()});
                for (List<float[]> piece : bent(corners)) {
                    float mx = (float) piece.stream().mapToDouble(at -> at[0]).average().orElse(0.0);
                    float my = (float) piece.stream().mapToDouble(at -> at[1]).average().orElse(0.0);
                    forge.face(bone, 0, patch, piece.stream().map(at -> KitForge.corner(at(at[0], at[1], out), (at[0] - x0) / w * patch.width, (at[1] - y0) / h * patch.height)).toList(), way(mx, my));
                }
            }
        }
    }

    /** What's to be seen at the back of a hole: nothing much. */
    Patch dark() {
        return forge.maker.patch("dark", 24.0F, 12.0F, (x, y) -> ShapeMaker.shade(0x101114, 0.75F + 0.5F * ShapeMaker.hash(x, y, 41)));
    }

    /** How far out something is, at one place on the board or another. */
    interface Out {
        float at(float x, float y);
    }

    /** A strip along {@code line}, all the way round, from where {@code from} is to where {@code to} is: each a line with as many points, and how far out. */
    void ring(Skin skin, int flags, float[][] from, KitSheet on, Out fromOut, float[][] to, KitSheet onto, Out toOut, float inward, float ahead) {
        int n = from.length;
        Patch patch = null;
        float most = 0.0F;
        for (int i = 0; i < n; i++) {
            most = Math.max(most, KitForge.far(on.at(from[i][0], from[i][1], fromOut.at(from[i][0], from[i][1])), onto.at(to[i][0], to[i][1], toOut.at(to[i][0], to[i][1]))));
        }
        patch = forge.sheet(skin, 16.0F, Math.min(3.0F, Math.max(0.5F, most)));
        float along = 0.0F;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            float[] a = on.at(from[i][0], from[i][1], fromOut.at(from[i][0], from[i][1]));
            float[] b = on.at(from[j][0], from[j][1], fromOut.at(from[j][0], from[j][1]));
            float[] c = onto.at(to[j][0], to[j][1], toOut.at(to[j][0], to[j][1]));
            float[] d = onto.at(to[i][0], to[i][1], toOut.at(to[i][0], to[i][1]));
            float length = Math.min(patch.width, KitForge.far(a, b) * KitForge.FINE);
            float u = along + length > patch.width ? 0.0F : along;
            along = u + length;
            // Out from the line, or in toward the middle of it, and out from the face.
            float dx = (from[j][0] - from[i][0]) * across;
            float dy = (from[j][1] - from[i][1]) * down;
            Spot here = spot((from[i][0] + from[j][0]) / 2.0F, (from[i][1] + from[j][1]) / 2.0F, 0.0F);
            float size = Math.max(1.0E-4F, (float) Math.hypot(dx, dy));
            float[] way = here.way(-dy / size * inward, -dx / size * inward, ahead);
            forge.face(skin, flags, patch, List.of(KitForge.corner(a, u, 0.0F), KitForge.corner(b, u + length, 0.0F), KitForge.corner(c, u + length, patch.height), KitForge.corner(d, u, patch.height)), way);
        }
    }
}
