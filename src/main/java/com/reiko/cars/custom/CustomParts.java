package com.reiko.cars.custom;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Every part a custom car can be built from, read once from {@code data/reikocars/custom/parts.json} in the mod's jar. (It isn't
 * for data packs to change: each part is an item with a model of its own.)
 */
public final class CustomParts {
    public static final List<CustomPart> ALL;
    private static final Map<String, CustomPart> BY_ID = new LinkedHashMap<>();
    private static final Map<String, Float> FRAME_MASS = new HashMap<>();
    private static final Map<String, Float> FRAME_VALUE = new HashMap<>();

    static {
        List<CustomPart> all = new ArrayList<>();
        JsonObject json = json("parts").getAsJsonObject();
        for (JsonElement element : json.getAsJsonArray("parts")) {
            JsonObject object = element.getAsJsonObject();
            Map<String, Float> stats = new HashMap<>();
            object.getAsJsonObject("stats").entrySet().forEach(stat -> stats.put(stat.getKey(), stat.getValue().getAsFloat()));
            List<Float> values = new ArrayList<>();
            object.getAsJsonArray("value").forEach(value -> values.add(value.getAsFloat()));
            CustomPart part = new CustomPart(all.size(), object.get("id").getAsString(), PartKind.byId(object.get("kind").getAsString()),
                    object.get("mass").getAsFloat(), List.copyOf(values), Map.copyOf(stats), object.has("cover") ? cover(object.getAsJsonArray("cover")) : null);
            if (part.isHandmade()) { // (one's always some design or other)
                part = (part.is(com.reiko.cars.wheels.WheelDesign.RIM) ? com.reiko.cars.wheels.RimDesign.PLAIN : com.reiko.cars.wheels.TireDesign.PLAIN).on(part);
            }
            all.add(part);
            BY_ID.put(part.id(), part);
        }
        ALL = List.copyOf(all);
        json.getAsJsonObject("frames").entrySet().forEach(frame -> {
            JsonObject object = frame.getValue().getAsJsonObject();
            FRAME_MASS.put(frame.getKey(), object.get("mass").getAsFloat());
            FRAME_VALUE.put(frame.getKey(), object.get("value").getAsFloat());
        });
    }

    private CustomParts() {
    }

    private static com.reiko.cars.interior.Upholstery cover(com.google.gson.JsonArray json) {
        return new com.reiko.cars.interior.Upholstery(com.reiko.cars.interior.Fabric.byId(json.get(0).getAsString()), com.reiko.cars.interior.Stitch.byId(json.get(1).getAsString()),
                json.get(2).getAsInt(), json.get(3).getAsInt(), json.get(4).getAsInt());
    }

    /** The part called {@code id}, or null if there's none. */
    @Nullable
    public static CustomPart byId(String id) {
        return BY_ID.get(id);
    }

    /** The part called {@code id}, which there must be. */
    public static CustomPart get(String id) {
        CustomPart part = BY_ID.get(id);
        if (part == null) {
            throw new IllegalArgumentException("No custom car part called " + id);
        }
        return part;
    }

    /** What the frame called {@code id} weighs, in kilograms. */
    static float frameMass(String id) {
        return FRAME_MASS.get(id);
    }

    /** What the frame called {@code id} is worth new, in dollars. */
    static float frameValue(String id) {
        return FRAME_VALUE.get(id);
    }

    public static List<CustomPart> of(PartKind kind) {
        return ALL.stream().filter(part -> part.kind() == kind).toList();
    }

    /** One of the mod's own lists, {@code data/reikocars/custom/<name>.json}. */
    public static JsonElement json(String name) {
        try (InputStream in = open("/data/reikocars/custom/" + name + ".json")) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** A file in the mod's jar, on a client or a server alike. */
    static InputStream open(String path) throws IOException {
        InputStream in = CustomParts.class.getResourceAsStream(path);
        if (in == null) {
            throw new IOException("Missing from the mod: " + path);
        }
        return in;
    }
}
