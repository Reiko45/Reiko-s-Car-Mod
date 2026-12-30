package com.reiko.cars.glass;

import static com.reiko.cars.glass.ShapeMaker.BODY;
import static com.reiko.cars.glass.ShapeMaker.DETAIL;
import static com.reiko.cars.glass.ShapeMaker.LAMP;
import static com.reiko.cars.glass.ShapeMaker.LENS;
import static com.reiko.cars.glass.ShapeMaker.TRIM;
import static com.reiko.cars.glass.ShapeMaker.hash;
import static com.reiko.cars.glass.ShapeMaker.mix;
import static com.reiko.cars.glass.ShapeMaker.shade;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.reiko.cars.custom.CustomParts;
import com.reiko.cars.custom.PartMesh;
import com.reiko.cars.glass.ShapeMaker.Patch;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What lights of people's own look like, on each front and rear there is. They're made in the place {@code tools/models/custom_lamps.py}
 * says there is for them: a panel in the car's paint with a hole in it, what the lamps sit in behind that, the lamps, and the lens.
 */
public final class LampShapes {
    private static final int KEPT = 120;
    private static final Map<String, PartMesh> MADE = new LinkedHashMap<>(64, 0.75F, true);
    /** Four texels to each of the model's pixels. */
    private static final float FINE = 4.0F;
    private static final Map<String, Place> PLACES = new HashMap<>();
    /** One that's by itself: on a bench, or in somebody's hand. */
    public static final String ALONE = "one";

    /** The room there is for them, on the side where x is more than 0, in the model's pixels; {@code z} is how far back, and {@code way} is -1 for one that looks ahead. */
    private record Place(float x0, float x1, float y0, float y1, float z, int way) {
        float wide() {
            return x1 - x0;
        }

        float tall() {
            return y1 - y0;
        }
    }

    static {
        JsonObject json = CustomParts.json("lamps").getAsJsonObject();
        for (String end : List.of("front", "rear")) {
            json.getAsJsonObject(end).entrySet().forEach(one -> {
                JsonArray at = one.getValue().getAsJsonArray();
                PLACES.put(end + "/" + one.getKey(), new Place(at.get(0).getAsFloat(), at.get(1).getAsFloat(), at.get(2).getAsFloat(), at.get(3).getAsFloat(), at.get(4).getAsFloat(),
                        end.equals("front") ? -1 : 1));
            });
        }
    }

    private LampShapes() {
    }

    /** The shape {@link com.reiko.cars.custom.CustomPart#shape} is the name of, for the front or the rear called {@code model}. */
    public static PartMesh of(String shape, String model) {
        synchronized (MADE) {
            PartMesh mesh = MADE.get(shape + "/" + model);
            if (mesh == null) {
                LampDesign design = LampDesign.of(shape.substring(shape.indexOf('#') + 1));
                boolean rear = shape.startsWith(LampDesign.TAILLIGHTS);
                mesh = make(design == null ? LampDesign.plain(rear) : design, shape, model);
                MADE.put(shape + "/" + model, mesh);
                if (MADE.size() > KEPT) {
                    MADE.remove(MADE.keySet().iterator().next());
                }
            }
            return mesh;
        }
    }

    private static Place place(LampDesign design, String model) {
        if (model.equals(ALONE)) {
            float wide = design.fit.wide == 0.0F ? 5.0F : Math.clamp(3.4F * design.fit.wide * design.count, 3.4F, 9.0F);
            return new Place(-wide / 2.0F, wide / 2.0F, -1.9F, 1.9F, 0.0F, design.rear ? 1 : -1);
        }
        return PLACES.getOrDefault((design.rear ? "rear/" : "front/") + model, new Place(5.0F, 9.0F, 6.0F, 9.5F, design.rear ? 16.0F : -16.0F, design.rear ? 1 : -1));
    }

    /** Where one lens is in the place there is for them: from its left edge (the one nearest the middle of the car) and down from its top, in the model's pixels. */
    public record Box(float x, float y, float wide, float tall) {
    }

    /** Where each lens of {@code design} goes in a place {@code wide} by {@code tall}. */
    public static List<Box> boxes(LampDesign design, float wide, float tall) {
        float edge = edge(design);
        float room = wide / design.count;
        float w = room - edge * 2.0F;
        float h = tall - edge * 2.0F;
        if (design.fit.wide > 0.0F) {
            h = Math.min(h, w / design.fit.wide);
            w = h * design.fit.wide;
        }
        float scale = design.size / 10.0F;
        w = design.count > 1 ? Math.min(w * scale, room - edge) : w * scale;
        h = design.fit.wide > 0.0F ? w / design.fit.wide : h * scale;
        List<Box> out = new ArrayList<>();
        float over = Math.max(0.0F, room - edge * 2.0F - w) / 2.0F * design.aside / LampDesign.FURTHEST;
        float up = Math.max(0.0F, tall - edge * 2.0F - h) / 2.0F * design.lift / LampDesign.FURTHEST;
        for (int i = 0; i < design.count; i++) {
            out.add(new Box(room * (i + 0.5F) - w / 2.0F + over, tall / 2.0F - h / 2.0F - up, w, h));
        }
        return out;
    }

    /** How wide what's round its lens is. */
    private static float edge(LampDesign design) {
        return design.bezel == LampDesign.Bezel.NONE ? 0.1F : 0.34F;
    }

    /** A lens in its place, on the car or off it: the middle of its light, x, y and z, how big that is, and which side of the car it's on. */
    public record Spot(float x, float y, float z, float size, boolean right) {
    }

    /** Where the light of each of the lenses comes from. */
    public static List<Spot> spots(LampDesign design, String model) {
        Place place = place(design, model);
        List<Spot> out = new ArrayList<>();
        float x = 0.0F;
        float y = 0.0F;
        int count = 0;
        LampCells.Kind main = design.rear ? LampCells.Kind.NONE : design.beam() > 0.0F ? LampCells.Kind.BEAM : LampCells.Kind.NONE;
        for (int row = 0; row < design.fit.rows; row++) {
            for (int col = 0; col < design.fit.cols; col++) {
                LampCells.Kind kind = design.cells.kind(col, row);
                float u = (col + 0.5F) / design.fit.cols;
                float v = (row + 0.5F) / design.fit.rows;
                if ((main == LampCells.Kind.NONE ? kind != LampCells.Kind.NONE : kind == main) && design.outline.holds(u, v)) {
                    x += u;
                    y += v;
                    count++;
                }
            }
        }
        if (count > 0) {
            for (Box box : boxes(design, place.wide(), place.tall())) {
                float size = Math.min(box.wide, box.tall) * (float) Math.sqrt(Math.min(1.0F, 3.0F * count / (design.fit.cols * design.fit.rows)));
                for (int side = -1; side <= (model.equals(ALONE) ? -1 : 1); side += 2) {
                    int q = model.equals(ALONE) ? 1 : side;
                    out.add(new Spot(q * (place.x0 + box.x + box.wide * x / count), place.y1 - box.y - box.tall * y / count, place.z + place.way * 0.5F, size, q > 0));
                }
            }
        }
        return out;
    }

    // ---------------------------------------------------------------- the shape

    /** Everything on one side of a car. */
    private static final class Side {
        final ShapeMaker maker;
        final Place place;
        /** Which side of the car it's on: 1 for the one where x is more than 0. */
        final int q;
        /** How far everything's been moved out, for lenses too big to be let into the car. */
        final float proud;

        Side(ShapeMaker maker, Place place, int q, float proud) {
            this.maker = maker;
            this.place = place;
            this.q = q;
            this.proud = proud;
        }

        /** A point in the place there is for them, {@code out} from it, with {@code u} and {@code v} its place in some picture. */
        float[] at(float x, float y, float out, float u, float v) {
            return new float[] {q * (place.x0 + x), place.y1 - y, place.z + place.way * (out + proud), u, v};
        }

        float[] way(float x, float y, float out) {
            return new float[] {q * x, -y, place.way * out};
        }
    }

    private static final float BOWL = -0.34F;
    private static final float LAMPS = -0.24F;
    private static final float GLASS = 0.08F;
    private static final float RIM = 0.2F;

    private static PartMesh make(LampDesign design, String shape, String model) {
        Place place = place(design, model);
        ShapeMaker maker = new ShapeMaker();
        List<Box> boxes = boxes(design, place.wide(), place.tall());
        float edge = edge(design);
        // (There's bodywork behind the ones at the back, and nothing but a hole in the nose for the ones in front.)
        boolean solid = design.rear;
        boolean over = solid;
        for (Box box : boxes) {
            over |= box.x < edge * 0.5F || box.y < edge * 0.5F || box.x + box.wide > place.wide() - edge * 0.5F || box.y + box.tall > place.tall() - edge * 0.5F;
        }
        for (int q = -1; q <= 1; q += 2) {
            if (q < 0 && model.equals(ALONE)) {
                continue;
            }
            Side side = new Side(maker, place, q, over ? 0.4F : 0.0F);
            List<Shears> lenses = new ArrayList<>();
            for (Box box : boxes) {
                float[][] line = design.outline.line();
                float[][] own = new float[line.length][];
                for (int i = 0; i < own.length; i++) {
                    own[i] = new float[] {box.x + line[i][0] * box.wide, box.y + line[i][1] * box.tall};
                }
                Shears shears = new Shears(own);
                lenses.add(shears);
                bezel(design, side, own, over);
                bowl(design, side, box, shears);
                lens(design, side, box, shears);
            }
            for (int i = 0; i < boxes.size(); i++) {
                lamps(design, side, boxes.get(i), lenses.get(i), i);
            }
            if (!solid && !model.equals(ALONE)) {
                panel(side, over ? List.of() : lenses);
            }
        }
        return maker.make(shape, model);
    }

    /** What's round the lenses, in the car's paint. */
    private static void panel(Side side, List<Shears> holes) {
        float w = side.place.wide();
        float h = side.place.tall();
        float back = -side.proud;
        Patch patch = side.maker.patch("panel", w * FINE, h * FINE, (x, y) -> shade(0xECECEE, 0.985F + 0.03F * hash(x, y, 3)));
        List<List<float[]>> pieces = new ArrayList<>();
        pieces.add(List.of(new float[] {0.0F, 0.0F}, new float[] {w, 0.0F}, new float[] {w, h}, new float[] {0.0F, h}));
        for (Shears hole : holes) {
            List<List<float[]>> left = new ArrayList<>();
            for (List<float[]> piece : pieces) {
                hole.cut(piece, null, left);
            }
            pieces = left;
        }
        for (List<float[]> piece : pieces) {
            side.maker.face(BODY, 0, 0, patch, piece.stream().map(at -> side.at(at[0], at[1], back, at[0] * FINE, at[1] * FINE)).toList(), side.way(0.0F, 0.0F, 1.0F));
        }
        float[][] round = {{0.0F, 0.0F}, {w, 0.0F}, {w, h}, {0.0F, h}};
        for (int i = 0; i < 4; i++) {
            float[] a = round[i];
            float[] b = round[(i + 1) % 4];
            side.maker.face(BODY, DETAIL, 0, patch, List.of(side.at(a[0], a[1], back, 0.0F, 0.0F), side.at(b[0], b[1], back, patch.width, 0.0F),
                    side.at(b[0], b[1], back - 0.5F, patch.width, 2.0F), side.at(a[0], a[1], back - 0.5F, 0.0F, 2.0F)), side.way(b[1] - a[1], a[0] - b[0], 0.0F));
        }
    }

    /** What's round the edge of one, and the wall that goes back from there. */
    private static void bezel(LampDesign design, Side side, float[][] line, boolean over) {
        int n = line.length;
        float wide = edge(design);
        boolean painted = design.bezel == LampDesign.Bezel.PAINTED;
        Patch patch = side.maker.patch("bezel", 24.0F, 6.0F, switch (design.bezel) {
            case NONE -> (x, y) -> shade(0x1A1B1E, 0.9F + 0.2F * hash(x, y, 5));
            case CHROME -> (x, y) -> shade(0xD9DEE6, (y < 2 ? 1.08F : y == 2 ? 0.62F : y == 3 ? 0.8F : 1.0F) * (0.95F + 0.1F * hash(x / 2, y, 6)));
            case BLACK -> (x, y) -> shade(0x26272B, (y < 2 ? 1.35F : 0.95F) * (0.94F + 0.12F * hash(x, y, 7)));
            case PAINTED -> (x, y) -> shade(0xECECEE, y < 2 ? 1.04F : y == 2 ? 0.88F : 0.96F);
            case BRASS -> (x, y) -> shade(0xE2B65A, (y < 2 ? 1.1F : y == 2 ? 0.66F : 0.9F) * (0.93F + 0.12F * hash(x / 2, y, 8)));
        });
        Patch wall = side.maker.patch("wall", 8.0F, 2.0F, (x, y) -> shade(0x2A2B30, 0.8F + 0.3F * hash(x, y, 9)));
        float[][] outer = grown(line, wide);
        float[][] middle = grown(line, wide * 0.45F);
        float foot = over ? -side.proud : -0.02F;
        float rim = design.bezel == LampDesign.Bezel.NONE ? 0.1F : RIM;
        float along = 0.0F;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            float dx = line[j][0] - line[i][0];
            float dy = line[j][1] - line[i][1];
            float length = (float) Math.hypot(dx, dy);
            float u = along % 12.0F;
            float w = Math.min(12.0F, length * FINE);
            along += w;
            int bone = painted ? BODY : TRIM;
            side.maker.face(bone, 0, 0, patch, List.of(side.at(outer[i][0], outer[i][1], foot, u, 0.0F), side.at(outer[j][0], outer[j][1], foot, u + w, 0.0F),
                    side.at(middle[j][0], middle[j][1], rim, u + w, 3.0F), side.at(middle[i][0], middle[i][1], rim, u, 3.0F)), side.way(dy, -dx, length));
            side.maker.face(bone, 0, 0, patch, List.of(side.at(middle[i][0], middle[i][1], rim, u, 3.0F), side.at(middle[j][0], middle[j][1], rim, u + w, 3.0F),
                    side.at(line[j][0], line[j][1], rim, u + w, 6.0F), side.at(line[i][0], line[i][1], rim, u, 6.0F)), side.way(0.0F, 0.0F, 1.0F));
            side.maker.face(TRIM, 0, 0, wall, List.of(side.at(line[i][0], line[i][1], rim, 0.0F, 0.0F), side.at(line[j][0], line[j][1], rim, 8.0F, 0.0F),
                    side.at(line[j][0], line[j][1], BOWL, 8.0F, 2.0F), side.at(line[i][0], line[i][1], BOWL, 0.0F, 2.0F)), side.way(-dy, dx, 0.0F));
        }
    }

    /** {@code line}, {@code by} further out all the way round. */
    public static float[][] grown(float[][] line, float by) {
        int n = line.length;
        float[][] out = new float[n][];
        for (int i = 0; i < n; i++) {
            float[] a = out(line[(i + n - 1) % n], line[i]);
            float[] b = out(line[i], line[(i + 1) % n]);
            float x = a[0] + b[0];
            float y = a[1] + b[1];
            float square = x * x + y * y;
            float far = square < 0.4F ? 1.5F * by / (float) Math.sqrt(Math.max(square, 1.0E-4F)) : 2.0F * by / square; // (a sharp corner only goes so far out)
            out[i] = new float[] {line[i][0] + x * far, line[i][1] + y * far};
        }
        return out;
    }

    private static float[] out(float[] a, float[] b) {
        float dx = b[0] - a[0];
        float dy = b[1] - a[1];
        float length = Math.max(1.0E-5F, (float) Math.hypot(dx, dy));
        return new float[] {dy / length, -dx / length};
    }

    /** What the lamps sit in. */
    private static void bowl(LampDesign design, Side side, Box box, Shears shears) {
        int w = Math.max(4, Math.round(box.wide * FINE));
        int h = Math.max(4, Math.round(box.tall * FINE));
        Patch patch = side.maker.patch("bowl", w, h, bowl(design.housing, w, h));
        for (List<Shears.Run> band : shears.bands()) {
            for (Shears.Run run : band) {
                List<float[]> corners = new ArrayList<>();
                for (float[] at : new float[][] {{run.left0(), run.y0()}, {run.right0(), run.y0()}, {run.right1(), run.y1()}, {run.left1(), run.y1()}}) {
                    corners.add(side.at(at[0], at[1], BOWL, (at[0] - box.x) / box.wide * w, (at[1] - box.y) / box.tall * h));
                }
                side.maker.face(design.housing == LampDesign.Housing.PAINTED ? BODY : TRIM, 0, 0, patch, corners, side.way(0.0F, 0.0F, 1.0F));
            }
        }
    }

    private static ShapeMaker.Painter bowl(LampDesign.Housing housing, int w, int h) {
        return (x, y) -> {
            float dx = (x + 0.5F) / w * 2.0F - 1.0F;
            float dy = (y + 0.5F) / h * 2.0F - 1.0F;
            float out = (float) Math.sqrt(dx * dx + dy * dy);
            float deep = 1.0F - 0.3F * Math.min(1.0F, out);
            // A reflector's facets, one after another round it.
            int facet = (int) Math.floor((Math.atan2(dy, dx) / Math.PI + 1.0) * 9.0) + (int) (out * 3.0F) * 31;
            return switch (housing) {
                case CHROME -> shade(0xC9CFD8, deep * (0.78F + 0.4F * hash(facet, 1, 11)));
                case COPPER -> shade(0xD98A5E, deep * (0.78F + 0.4F * hash(facet, 1, 12)));
                case BLACK -> shade(0x1C1D21, 0.85F + 0.3F * hash(x, y, 13));
                case WHITE -> shade(0xE6E7EA, deep * (0.97F + 0.05F * hash(x, y, 14)));
                case PAINTED -> shade(0xD8D8DC, deep * (0.97F + 0.05F * hash(x, y, 15)));
                case CARBON -> shade(0x2A2C31, (x / 2 + y / 2) % 2 == 0 ? 0.75F : 1.25F);
            };
        };
    }

    /** Every little lamp there is behind it: ones next to each other that never look any different are one. */
    private static void lamps(LampDesign design, Side side, Box box, Shears shears, int lens) {
        int cols = design.fit.cols;
        int rows = design.fit.rows;
        float wide = box.wide / cols;
        float tall = box.tall / rows;
        Patch patch = side.maker.patch("lamp", 2.0F, 2.0F, (x, y) -> 0xFFFFFFFF);
        boolean apart = design.lamp == LampDesign.Lamp.LED || design.lamp == LampDesign.Lamp.LASER;
        float gap = apart && Math.min(wide, tall) > 0.16F ? 0.09F : 0.0F;
        int[] tags = new int[cols * rows];
        boolean[] whole = new boolean[tags.length];
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                int i = y * cols + x;
                boolean there = design.cells.kind(x, y) != LampCells.Kind.NONE && design.outline.holds((x + 0.5F) / cols, (y + 0.5F) / rows);
                tags[i] = there ? design.tag(x, y, lens, side.q > 0) : -1;
                whole[i] = there && design.outline.toEdge((x + 0.5F) / cols, (y + 0.5F) / rows, cols, rows) > 0.72F;
            }
        }
        float[] way = side.way(0.0F, 0.0F, 1.0F);
        boolean[] done = new boolean[tags.length];
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                int i = y * cols + x;
                if (tags[i] == -1 || done[i]) {
                    continue;
                }
                int across = 1;
                int down = 1;
                if (whole[i] && gap == 0.0F) {
                    while (x + across < cols && joins(tags, whole, done, i, i + across)) {
                        across++;
                    }
                    grow:
                    while (y + down < rows) {
                        for (int k = 0; k < across; k++) {
                            if (!joins(tags, whole, done, i, i + down * cols + k)) {
                                break grow;
                            }
                        }
                        down++;
                    }
                    for (int k = 0; k < across * down; k++) {
                        done[i + k / across * cols + k % across] = true;
                    }
                }
                float x0 = box.x + (x + gap) * wide;
                float x1 = box.x + (x + across - gap) * wide;
                float y0 = box.y + (y + gap) * tall;
                float y1 = box.y + (y + down - gap) * tall;
                List<List<float[]>> pieces = new ArrayList<>();
                List<float[]> cell = List.of(new float[] {x0, y0}, new float[] {x1, y0}, new float[] {x1, y1}, new float[] {x0, y1});
                if (whole[i]) {
                    pieces.add(cell);
                } else {
                    shears.cut(cell, pieces, null);
                }
                for (List<float[]> piece : pieces) {
                    side.maker.face(LAMP, 0, tags[i], patch, piece.stream().map(at -> side.at(at[0], at[1], LAMPS, 1.0F, 1.0F)).toList(), way);
                }
            }
        }
    }

    private static boolean joins(int[] tags, boolean[] whole, boolean[] done, int one, int other) {
        return whole[other] && !done[other] && tags[other] == tags[one];
    }

    /** The glass in front. */
    private static void lens(LampDesign design, Side side, Box box, Shears shears) {
        int w = Math.max(4, Math.round(box.wide * FINE));
        int h = Math.max(4, Math.round(box.tall * FINE));
        Patch patch = side.maker.patch("lens", w, h, glass(design, w, h));
        float half = Math.min(box.wide, box.tall) * 0.45F;
        float high = design.bulge * 0.3F * Math.min(1.2F, half);
        int across = design.bulge == 0 ? 1 : Math.clamp(Math.round(box.wide / 0.8F), 4, 8);
        int down = design.bulge == 0 ? 1 : Math.clamp(Math.round(box.tall / 0.8F), 4, 8);
        for (int j = 0; j < down; j++) {
            for (int i = 0; i < across; i++) {
                float x0 = box.x + box.wide * i / across;
                float x1 = box.x + box.wide * (i + 1) / across;
                float y0 = box.y + box.tall * j / down;
                float y1 = box.y + box.tall * (j + 1) / down;
                List<List<float[]>> pieces = new ArrayList<>();
                shears.cut(List.of(new float[] {x0, y0}, new float[] {x1, y0}, new float[] {x1, y1}, new float[] {x0, y1}), pieces, null);
                for (List<float[]> piece : pieces) {
                    side.maker.face(LENS, 0, 0, patch, piece.stream().map(at -> {
                        float u = (at[0] - box.x) / box.wide;
                        float v = (at[1] - box.y) / box.tall;
                        float in = high <= 0.0F ? 0.0F : 1.0F - Math.min(1.0F, design.outline.toEdge(u, v, box.wide, box.tall) / half);
                        return side.at(at[0], at[1], GLASS + high * (float) Math.sqrt(Math.max(0.0F, 1.0F - in * in)), u * w, v * h);
                    }).toList(), side.way(0.0F, 0.0F, 1.0F));
                }
            }
        }
    }

    /** See-through, with whatever's pressed into it, and a sheen. */
    private static ShapeMaker.Painter glass(LampDesign design, int w, int h) {
        int color = mix(0xC6D2DC, design.tint.rgb, Math.min(1.0F, design.strength / (float) LampDesign.STRONGEST * 1.1F));
        color = mix(color, 0x101114, design.smoke / (float) LampDesign.DARKEST * 0.85F);
        int glass = color;
        float thick = 0.13F + 0.09F * design.strength + 0.13F * design.smoke;
        return (x, y) -> {
            float alpha = thick;
            float light = 1.0F;
            switch (design.cut) {
                case RIBBED -> {
                    alpha += x % 3 == 0 ? 0.16F : 0.0F;
                    light = x % 3 == 0 ? 1.25F : 0.95F;
                }
                case FLUTED -> {
                    alpha += y % 3 == 0 ? 0.16F : 0.0F;
                    light = y % 3 == 0 ? 1.25F : 0.95F;
                }
                case DIAMOND -> {
                    boolean on = (x + y) % 4 == 0 || (x - y & 3) == 0;
                    alpha += on ? 0.15F : 0.0F;
                    light = on ? 1.25F : 0.95F;
                }
                case PEBBLED -> {
                    float bump = hash(x, y, 21);
                    alpha += bump * 0.2F;
                    light = 0.85F + bump * 0.4F;
                }
                default -> {
                }
            }
            float slant = ((x + 0.5F) * 0.72F + y + 0.5F) / (h + w * 0.72F);
            if (Math.abs(slant - 0.3F) < 0.055F || Math.abs(slant - 0.41F) < 0.02F) {
                return shade(mix(glass, 0xFFFFFF, 0.6F), 1.0F, Math.clamp(Math.round((alpha + 0.14F) * 255.0F), 1, 250));
            }
            return shade(glass, light, Math.clamp(Math.round(alpha * 255.0F), 1, 250));
        };
    }
}
