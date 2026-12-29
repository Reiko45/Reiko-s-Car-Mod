package com.reiko.cars.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.reiko.cars.custom.CustomPart;
import com.reiko.cars.custom.CustomParts;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Where everything that's serviced is on an engine, in its own pixels (the middle of its crank at x 0, its front to -z): measured off its
 * shape by tools/service/spots.py. Six numbers are a place and the way it faces, three only a place.
 *
 * @param belt the middle of its front, and how far that is from its edge; null on a motorcycle, which has none
 */
public record EngineSpots(List<float[]> plugs, List<float[]> coils, @Nullable float[] belt, float[] filter, float[] filler, float[] dipstick, float[] drain) {
    private static final Map<String, EngineSpots> ALL = new HashMap<>();

    static {
        for (Map.Entry<String, JsonElement> entry : CustomParts.json("service").getAsJsonObject().entrySet()) {
            JsonObject in = entry.getValue().getAsJsonObject();
            ALL.put(entry.getKey(), new EngineSpots(places(in.getAsJsonArray("plugs")), places(in.getAsJsonArray("coils")), in.has("belt") ? place(in.get("belt")) : null,
                    place(in.get("filter")), place(in.get("filler")), place(in.get("dipstick")), place(in.get("drain"))));
        }
    }

    private static List<float[]> places(JsonArray in) {
        return in.asList().stream().map(EngineSpots::place).toList();
    }

    private static float[] place(JsonElement in) {
        JsonArray array = in.getAsJsonArray();
        float[] out = new float[array.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = array.get(i).getAsFloat();
        }
        return out;
    }

    /** {@code engine}'s, or null if it's one that burns nothing. */
    @Nullable
    public static EngineSpots of(@Nullable CustomPart engine) {
        return engine == null ? null : ALL.get(engine.id());
    }

    public int cylinders() {
        return plugs.size();
    }
}
