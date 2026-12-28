package com.reiko.cars.custom;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.reiko.cars.car.CarType;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;

/**
 * One of the frames a custom car is built on: how big it is, and where on it everything goes. Measured in model pixels (16 to a
 * block): x to the car's right, y up from the ground, z to its back. Read from {@code data/reikocars/custom/frames.json}, which
 * {@code tools/models/custom.py --sizes} writes with the models.
 */
public final class FrameKind {
    /** One copy of a part: which of the part's models it takes, where it goes, and whether it's mirrored or turned about. */
    public record Place(String model, float x, float y, float z, boolean mirrored, boolean turned) {
    }

    /** An engine's size, for what bolts to it: how high its top is, how far out its sides and ends are, and how high its ports. */
    public record EngineSize(float top, float side, float half, float port) {
    }

    private static final Map<CarType, FrameKind> ALL = new EnumMap<>(CarType.class);
    private static final Map<String, EngineSize> ENGINES = new HashMap<>();

    public final CarType type;
    /** How big an engine it has room for: 1 to 4. */
    public final int bay;
    /** How far its frame rides above its axles' ordinary height. */
    public final float lift;
    /** The front and back wheels' radius, and the radius its models were drawn at. */
    public final float frontWheel;
    public final float rearWheel;
    public final float radius;
    public final boolean rearEngine;
    public final float nose;
    public final float tail;
    public final float cowl;
    public final float bulkhead;
    public final float frontAxle;
    public final float rearAxle;
    /** Half its width. */
    public final float width;
    public final float belt;
    public final float roof;
    public final float floor;
    public final float track;
    public final float deck;
    /** The hood's height at the nose, its height at the cowl, and its length. */
    private final float[] hood;
    /** Each seat's hips. */
    public final List<float[]> seats;
    public final int doors;
    /** Whether it has one back wheel, in the middle. That one's fitted in the rear left slots, and there are no rear right ones. */
    public final boolean single;
    private final Map<String, List<Place>> places = new HashMap<>();
    /** Where each exhaust's pipes end, for what goes on the ends of them. */
    private final Map<String, List<Place>> tips = new HashMap<>();

    static {
        JsonObject json = CustomParts.json("frames").getAsJsonObject();
        for (CarType type : CarType.values()) {
            if (type.isCustom()) {
                ALL.put(type, new FrameKind(type, json.getAsJsonObject("frames").getAsJsonObject(type.id())));
            }
        }
        json.getAsJsonObject("engines").entrySet().forEach(entry -> {
            float[] n = floats(entry.getValue());
            ENGINES.put(entry.getKey(), new EngineSize(n[0], n[1], n[2], n[3]));
        });
    }

    private FrameKind(CarType type, JsonObject json) {
        this.type = type;
        this.bay = json.get("bay").getAsInt();
        this.lift = json.get("lift").getAsFloat();
        float[] wheels = floats(json.get("wheels"));
        this.frontWheel = wheels[0];
        this.rearWheel = wheels[1];
        this.radius = json.get("radius").getAsFloat();
        this.rearEngine = json.get("rear_engine").getAsBoolean();
        this.nose = json.get("nose").getAsFloat();
        this.tail = json.get("tail").getAsFloat();
        this.cowl = json.get("cowl").getAsFloat();
        this.bulkhead = json.get("bulkhead").getAsFloat();
        float[] axles = floats(json.get("axles"));
        this.frontAxle = axles[0];
        this.rearAxle = axles[1];
        this.width = json.get("width").getAsFloat();
        this.belt = json.get("belt").getAsFloat();
        this.roof = json.get("roof").getAsFloat();
        this.floor = json.get("floor").getAsFloat();
        this.track = json.get("track").getAsFloat();
        this.deck = json.get("deck").getAsFloat();
        this.hood = floats(json.get("hood"));
        List<float[]> seats = new ArrayList<>();
        json.getAsJsonArray("seats").forEach(seat -> seats.add(floats(seat)));
        this.seats = List.copyOf(seats);
        this.doors = json.get("doors").getAsInt();
        json.getAsJsonObject("places").entrySet().forEach(entry -> places.put(entry.getKey(), list(entry.getValue())));
        json.getAsJsonObject("tips").entrySet().forEach(entry -> tips.put(entry.getKey(), list(entry.getValue())));
        this.single = places("rim_rr").isEmpty();
    }

    static List<Place> list(JsonElement json) {
        List<Place> list = new ArrayList<>();
        for (JsonElement element : json.getAsJsonArray()) {
            JsonArray at = element.getAsJsonArray();
            String model = at.get(0).getAsString();
            list.add(new Place(model.isEmpty() ? "one" : model, at.get(1).getAsFloat(), at.get(2).getAsFloat(), at.get(3).getAsFloat(),
                    at.get(4).getAsInt() != 0, at.get(5).getAsInt() != 0));
        }
        return List.copyOf(list);
    }

    static float[] floats(JsonElement json) {
        JsonArray array = json.getAsJsonArray();
        float[] out = new float[array.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = array.get(i).getAsFloat();
        }
        return out;
    }

    public static FrameKind of(CarType type) {
        FrameKind kind = ALL.get(type);
        if (kind == null) {
            throw new IllegalArgumentException(type + " isn't a frame");
        }
        return kind;
    }

    static EngineSize engine(CustomPart engine) {
        return ENGINES.get(engine.id());
    }

    /** Where the parts of the place called {@code name} go: a slot's id, or one of the few others in the file. */
    List<Place> places(String name) {
        return places.getOrDefault(name, List.of());
    }

    /** The ends of {@code exhaust}'s pipes: their places' models say which way they point, "back" or "up". */
    List<Place> pipes(CustomPart exhaust) {
        return tips.getOrDefault(exhaust.id(), List.of());
    }

    /**
     * Whether it has {@code slot} at all: a two-door frame has no back doors, and a three-wheeler has one back wheel; only a
     * truck's has anywhere for what a truck works with; and what goes in an engine or on a trailer doesn't go on a frame.
     */
    public boolean has(PartSlot slot) {
        return switch (slot.kind.group) {
            case ENGINE, TRAILER -> false;
            case ADDONS -> !places(slot.id()).isEmpty();
            default -> slot.kind != PartKind.DOOR && slot.corner() < 0 || !places(slot.id()).isEmpty();
        };
    }

    /** What {@code slot} is called on this frame: "Rear Left Tire", or just "Rear Tire" if there's only one. */
    public Component slotName(PartSlot slot) {
        return single && slot.corner() == 2 ? Component.translatable("part_slot.reikocars." + slot.kind.id() + "_rear") : slot.displayName();
    }

    /** How high the hood is over the middle of the engine, {@code z} from the car's middle. */
    float hoodAt(float z) {
        return belt + (hood[0] - belt) * Math.min(1.0F, Math.max(0.0F, (cowl - z) / hood[2]));
    }
}
