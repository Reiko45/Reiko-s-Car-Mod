package com.reiko.cars.custom;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.reiko.cars.custom.FrameKind.Place;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A bus's body with a few more rows of seats in it than it came with, or a few less: one window's worth of its sides, its roof and all the rest
 * is there that many more times, just ahead of its last one, or that many are gone from there. So however long a bus is, its windows are as
 * wide as they were.
 */
final class BusRows {
    /** The most that can go, and that can be let in. */
    static final int LEAST = -3;
    static final int MOST = 5;
    /** Nothing this short along the car is cut: it's in one window's worth or in the next. */
    private static final float WHOLE = 1.7F;
    /** What's in the body of a bus somebody lives in, or sells things from: it's only there with nothing taken out, and stays where it is. */
    static final Set<String> LIVING = Set.of("kitchen", "bed", "cupboards", "counter", "menu_board", "awning", "nook", "home_front", "bed_spots", "counter_spots", "menu_face", "camp_chairs", "vent",
            "customer", "food_sign", "nook_seats");

    /** How many more rows. */
    final int rows;
    /** The one window that's there again, back from the cowl; where they're let in, or where what's taken out ends and starts; and how long that one is. */
    final float from;
    final float at;
    final float gone;
    final float pitch;
    /** The end of the last window: a bed's behind it. */
    private final float back;
    /** How much longer it is for it. */
    final float more;
    private final float cowl;
    private final Map<PartMesh, PartMesh> made = new ConcurrentHashMap<>();

    private BusRows(JsonObject json, int rows) {
        float[] posts = FrameKind.floats(json.get("posts"));
        // (The last is at the very back; the one before is where the last window that's as wide as the others ends.)
        this.cowl = json.get("cowl").getAsFloat();
        this.rows = rows;
        this.back = posts[posts.length - 2] - cowl;
        this.at = posts[posts.length - 3] - cowl;
        this.from = posts[posts.length - 4] - cowl;
        this.pitch = at - from;
        this.gone = rows >= 0 ? at : posts[posts.length - 3 + rows] - cowl;
        this.more = rows >= 0 ? rows * pitch : gone - at;
    }

    /** Where what's {@code z} behind the cowl is now. */
    private float shifted(float z) {
        return z > at - 0.01F ? z + more : Math.min(z, gone);
    }

    /** {@code json}, which is what there is in the file about a bus's frame, for one that has {@code rows} more. */
    static FrameKind made(JsonObject json, int rows, java.util.function.Function<JsonObject, FrameKind> maker) {
        BusRows by = new BusRows(json, rows);
        JsonObject out = json.deepCopy();
        for (String name : new String[] {"tail", "bulkhead"}) {
            out.addProperty(name, by.shifted(json.get(name).getAsFloat() - by.cowl) + by.cowl);
        }
        JsonArray axles = out.getAsJsonArray("axles");
        axles.set(1, new com.google.gson.JsonPrimitive(axles.get(1).getAsFloat() + by.more));
        JsonArray doorway = out.getAsJsonArray("doorway");
        doorway.set(1, new com.google.gson.JsonPrimitive(doorway.get(1).getAsFloat() + by.more));
        by.posts(out);
        by.seats(out);
        JsonObject places = out.getAsJsonObject("places");
        for (String name : List.copyOf(places.keySet())) {
            if (LIVING.contains(name) && rows < 0) {
                places.remove(name);
                continue;
            }
            JsonArray all = places.getAsJsonArray(name);
            for (JsonElement each : all) {
                JsonArray place = each.getAsJsonArray();
                float z = place.get(3).getAsFloat() - by.cowl;
                // (All that's in there with a kitchen stays with it, but for the bed, which is behind the window that's let in.)
                place.set(3, new com.google.gson.JsonPrimitive((LIVING.contains(name) && z < by.back ? z : by.shifted(z)) + by.cowl));
            }
        }
        by.passengers(json, out);
        return maker.apply(out);
    }

    private void posts(JsonObject out) {
        List<Float> posts = new ArrayList<>();
        for (float post : FrameKind.floats(out.get("posts"))) {
            float z = post - cowl;
            if (rows > 0 && Math.abs(z - at) < 0.01F) {
                for (int i = 0; i < rows; i++) {
                    posts.add(post + i * pitch);
                }
            }
            if (z < gone - 0.01F || z > at - 0.01F || rows >= 0) {
                posts.add(shifted(z) + cowl);
            }
        }
        JsonArray now = new JsonArray();
        posts.forEach(now::add);
        out.add("posts", now);
    }

    /** Where each row of passengers is, front to back, spread out evenly from the first to the last: the driver's isn't one of them. */
    private float[] rows(JsonObject json) {
        List<Float> was = new ArrayList<>();
        for (JsonElement seat : json.getAsJsonArray("seats")) {
            float z = seat.getAsJsonArray().get(2).getAsFloat();
            if (!was.contains(z)) {
                was.add(z);
            }
        }
        float first = was.get(1);
        float last = was.getLast() + more;
        float[] out = new float[was.size() - 1 + rows];
        for (int i = 0; i < out.length; i++) {
            out[i] = first + (last - first) * i / Math.max(1, out.length - 1);
        }
        return out;
    }

    private void seats(JsonObject out) {
        JsonArray was = out.getAsJsonArray("seats");
        float[] rows = rows(out);
        JsonArray now = new JsonArray();
        now.add(was.get(0));
        now.add(was.get(1));
        for (float z : rows) {
            for (int side = 2; side < 4; side++) {
                JsonArray seat = was.get(side).getAsJsonArray().deepCopy();
                seat.set(2, new com.google.gson.JsonPrimitive(z));
                now.add(seat);
            }
        }
        out.add("seats", now);
    }

    /** The same for whatever there's one of in every seat: the seats themselves, and their belts. */
    private void passengers(JsonObject was, JsonObject out) {
        int seats = was.getAsJsonArray("seats").size();
        float[] rows = rows(was);
        JsonObject places = out.getAsJsonObject("places");
        for (Map.Entry<String, JsonElement> entry : was.getAsJsonObject("places").entrySet()) {
            JsonArray all = entry.getValue().getAsJsonArray();
            if (all.size() != seats || !entry.getKey().startsWith("seat")) {
                continue;
            }
            JsonArray now = new JsonArray();
            now.add(all.get(0));
            now.add(all.get(1));
            for (float z : rows) {
                for (int side = 2; side < 4; side++) {
                    JsonArray place = all.get(side).getAsJsonArray().deepCopy();
                    // (As far from whoever sits there as it was.)
                    float off = place.get(3).getAsFloat() - was.getAsJsonArray("seats").get(side).getAsJsonArray().get(2).getAsFloat();
                    place.set(3, new com.google.gson.JsonPrimitive(z + off));
                    now.add(place);
                }
            }
            places.add(entry.getKey(), now);
        }
    }

    static BusRows of(JsonObject json, int rows) {
        return new BusRows(json, rows);
    }

    /** What makes a panel that goes at {@code place} of a bus longer with it; null for one that only has to be where it is now. */
    FrameKind.Bend bend(String name, Place place) {
        boolean stays = LIVING.contains(name);
        if (place.model().equals("one") || place.x() != 0.0F || place.y() != 0.0F || !stays && Math.abs(place.z() - cowl) > 0.01F || name.equals("dashboard")) {
            return null;
        }
        float ahead = place.z() - cowl;
        return new FrameKind.Bend() {
            @Override
            public PartMesh of(PartMesh mesh) {
                return made.computeIfAbsent(mesh, key -> stays ? moved(mesh, ahead) : longer(mesh));
            }

            @Override
            public float[] point(float x, float y, float z) {
                return new float[] {x, y, (stays && z + ahead < back ? z + ahead : shifted(z + ahead)) - ahead};
            }
        };
    }

    /** All of it further back, if that's where it was. */
    private PartMesh moved(PartMesh mesh, float ahead) {
        if (mesh.middle(2) + ahead < back) {
            return mesh;
        }
        PartMesh.Maker out = new PartMesh.Maker(mesh);
        for (int face = 0; face < mesh.faces; face++) {
            for (int i = 0; i < 4; i++) {
                int c = face * 12 + i * 3;
                out.corner(new float[] {mesh.corners[c], mesh.corners[c + 1], mesh.corners[c + 2] + more}, mesh.uvs[face * 8 + i * 2], mesh.uvs[face * 8 + i * 2 + 1]);
            }
            out.face(mesh, face, mesh.normals[face * 3], mesh.normals[face * 3 + 1], mesh.normals[face * 3 + 2]);
        }
        return out.make(mesh.plate, mesh.toString()).like(mesh);
    }

    private PartMesh longer(PartMesh mesh) {
        if (mesh.max[2] < gone + 0.2F) {
            return mesh;
        }
        PartMesh.Maker out = new PartMesh.Maker(mesh);
        Layout.Piece piece = Layout.piece(mesh, new Place("one", 0.0F, 0.0F, 0.0F, false, false));
        for (int face = 0; face < mesh.faces; face++) {
            List<Bodywork.Corner> whole = Bodywork.corners(piece, face);
            float least = Float.MAX_VALUE;
            float most = -Float.MAX_VALUE;
            for (Bodywork.Corner corner : whole) {
                least = Math.min(least, corner.z());
                most = Math.max(most, corner.z());
            }
            if (rows > 0) {
                put(out, piece, face, part(whole, least, most, -1000.0F, at), 0.0F, false);
                put(out, piece, face, part(whole, least, most, at, 1000.0F), more, false);
                List<Bodywork.Corner> again = part(whole, least, most, from, at);
                for (int i = 0; i < rows; i++) {
                    put(out, piece, face, again, at - from + i * pitch, true);
                }
            } else {
                put(out, piece, face, part(whole, least, most, -1000.0F, gone), 0.0F, false);
                put(out, piece, face, part(whole, least, most, at, 1000.0F), more, false);
            }
        }
        return out.make(mesh.plate, mesh.toString()).like(mesh);
    }

    /** What there is of a face from {@code from} to {@code to}: all or none of a short one. */
    private static List<Bodywork.Corner> part(List<Bodywork.Corner> face, float least, float most, float from, float to) {
        if (most - least < WHOLE) {
            float middle = (least + most) / 2.0F;
            return middle > from + 0.02F && middle <= to + 0.02F ? face : List.of();
        }
        List<Bodywork.Corner> over = Bodywork.side(face, 2, from, false);
        return over.size() < 3 ? List.of() : Bodywork.side(over, 2, to, true);
    }

    private static void put(PartMesh.Maker out, Layout.Piece piece, int face, List<Bodywork.Corner> part, float by, boolean again) {
        if (part.size() < 3) {
            return;
        }
        float[][] at = new float[part.size()][];
        for (int i = 0; i < at.length; i++) {
            at[i] = new float[] {part.get(i).x(), part.get(i).y(), part.get(i).z() + by};
        }
        out.plain = again;
        Bodywork.put(out, piece, face, part, at);
        out.plain = false;
    }
}
