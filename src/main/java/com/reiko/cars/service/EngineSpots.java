package com.reiko.cars.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.reiko.cars.casting.BlockDesign;
import com.reiko.cars.casting.Stretch;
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
        if (engine != null && engine.design() instanceof BlockDesign cast) {
            return CAST.computeIfAbsent(cast.stretch().of("cast_" + cast.family()), name -> {
                EngineSpots drawn = ALL.get(Stretch.plain(name));
                Stretch by = Stretch.in(name);
                return new EngineSpots(drawn.plugs.stream().map(at -> moved(at, by)).toList(), drawn.coils.stream().map(at -> moved(at, by)).toList(),
                        drawn.belt == null ? null : moved(drawn.belt, by), moved(drawn.filter, by), moved(drawn.filler, by), moved(drawn.dipstick, by), moved(drawn.drain, by));
            });
        }
        return engine == null ? null : ALL.get(engine.id());
    }

    private static final Map<String, EngineSpots> CAST = new java.util.concurrent.ConcurrentHashMap<>();

    /** Where {@code at} is on one that's been cast to somebody's own size. (Which way it faces is as good as the same.) */
    private static float[] moved(float[] at, Stretch by) {
        float[] out = at.clone();
        out[0] = at[0] * by.x();
        out[1] = by.up(at[1]);
        out[2] = at[2] * by.z();
        return out;
    }

    public int cylinders() {
        return plugs.size();
    }
}
