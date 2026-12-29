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
import org.jetbrains.annotations.Nullable;

/**
 * One of the frames a custom car is built on: how big it is, and where on it everything goes. Measured in model pixels (16 to a
 * block): x to the car's right, y up from the ground, z to its back. Read from {@code data/reikocars/custom/frames.json}, which
 * {@code tools/models/custom.py --sizes} writes with the models.
 *
 * <p>Or what's under the skin of a ready-made car, and can be swapped: its engine, its suspension and its wheels. Those are in
 * {@code restomods.json}, which {@code tools/models/restomods.py} writes; see {@link Restomod}.
 */
public final class FrameKind {
    /**
     * One copy of a part: which of the part's models it takes, where it goes, and whether it's mirrored or turned about. On a
     * motorcycle's fork it also leans back, by {@code tilt} degrees.
     */
    public record Place(String model, float x, float y, float z, boolean mirrored, boolean turned, float tilt) {
        Place(String model, float x, float y, float z, boolean mirrored, boolean turned) {
            this(model, x, y, z, mirrored, turned, 0.0F);
        }
    }

    /** An engine's size, for what bolts to it: how high its top is, how far out its sides and ends are, and how high its ports. */
    public record EngineSize(float top, float side, float half, float port) {
    }

    private static final Map<CarType, FrameKind> ALL = new EnumMap<>(CarType.class);
    private static final Map<String, EngineSize> ENGINES = new HashMap<>();
    /** What can be changed on each ready-made car: as it's worked on, then for drawing it with its hood up, and with it shut. */
    private static final Map<CarType, FrameKind[]> RESTOMODS = new EnumMap<>(CarType.class);
    /** What an engine hangs from on an Engine Hoist: nowhere for anything but the engine, and what's bolted to it. */
    public static final FrameKind HOIST;

    public final CarType type;
    /** Tells it from every other one: a type's own frame has its type's number. */
    public final int number;
    /** Whether it only has places for what's in its file: there's no frame there to build a whole car on. */
    public final boolean bare;
    /** Whether it's a motorcycle's. Those take no parts made for cars, and the other way round. */
    public final boolean bike;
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
    /** Where a ready-made car's hood starts: the nose in front of that stays put. */
    public final float lip;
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
    /** On a motorcycle: how far its fork leans back, in degrees; what it turns about, low on the steering head; and what the swingarm does. */
    public final float rake;
    final float[] neck;
    final float[] pivot;
    /** What a ready-made car had in its places when it was new, all tight; nothing for a frame. */
    public final Build stock;
    /** Whether it's only for drawing what's been changed on a ready-made car: the rest's in the car's own model. */
    final boolean drawn;
    /** Every place it has for a part, each after what it needs. */
    public final List<PartSlot> slots;
    private final Map<PartSlot, List<PartSlot>> needs = new EnumMap<>(PartSlot.class);
    private final Map<String, List<Place>> places = new HashMap<>();
    /** Where each exhaust's pipes end, for what goes on the ends of them. */
    private final Map<String, List<Place>> tips = new HashMap<>();

    static {
        JsonObject json = CustomParts.json("frames").getAsJsonObject();
        for (CarType type : CarType.values()) {
            if (type.isCustom()) {
                ALL.put(type, new FrameKind(type, type.ordinal(), false, json.getAsJsonObject("frames").getAsJsonObject(type.id())));
            }
        }
        json.getAsJsonObject("engines").entrySet().forEach(entry -> {
            float[] n = floats(entry.getValue());
            ENGINES.put(entry.getKey(), new EngineSize(n[0], n[1], n[2], n[3]));
        });
        HOIST = new FrameKind(CarType.MIDSIZE_FRAME, 1000, true, com.google.gson.JsonParser.parseString("""
                {"bay": 9, "wheels": [5, 5], "nose": -10, "tail": 10, "axles": [-10, 10], "width": 10, "belt": 20, "roof": 20, "floor": 0, "hood": [20, 20, 1],
                 "seats": [], "tips": {}, "places": {"engine": [["", 0, 0, 0, 0, 0]], "transmission": [["", 0, 0, 0, 0, 0]]}}""").getAsJsonObject());
        CustomParts.json("restomods").getAsJsonObject().entrySet().forEach(entry -> {
            CarType type = CarType.valueOf(entry.getKey().toUpperCase(java.util.Locale.ROOT));
            JsonObject open = entry.getValue().getAsJsonObject();
            open.addProperty("drawn", true);
            JsonObject shut = open.deepCopy();
            shut.getAsJsonObject("places").remove("frame");
            JsonObject whole = shut.deepCopy();
            whole.remove("drawn");
            shut.getAsJsonObject("places").remove("engine");
            RESTOMODS.put(type, new FrameKind[] {new FrameKind(type, 2000 + type.ordinal(), true, whole), new FrameKind(type, 3000 + type.ordinal(), true, open),
                    new FrameKind(type, 4000 + type.ordinal(), true, shut)});
        });
    }

    private FrameKind(CarType type, int number, boolean bare, JsonObject json) {
        this.type = type;
        this.number = number;
        this.bare = bare;
        this.bike = type.isBike();
        this.bay = json.get("bay").getAsInt();
        this.lift = number(json, "lift", 0.0F);
        float[] wheels = floats(json.get("wheels"));
        this.frontWheel = wheels[0];
        this.rearWheel = wheels[1];
        this.radius = number(json, "radius", frontWheel);
        this.rearEngine = json.has("rear_engine") && json.get("rear_engine").getAsBoolean();
        this.nose = json.get("nose").getAsFloat();
        this.tail = json.get("tail").getAsFloat();
        // (A motorcycle's paint goes by where its steering head is, and the back of its tank.)
        this.cowl = number(json, bike ? "head" : "cowl", 0.0F);
        this.lip = number(json, "lip", nose);
        this.bulkhead = number(json, "bulkhead", 2.0F);
        float[] axles = floats(json.get("axles"));
        this.frontAxle = axles[0];
        this.rearAxle = axles[1];
        this.width = json.get("width").getAsFloat();
        this.belt = json.get("belt").getAsFloat();
        this.roof = json.get("roof").getAsFloat();
        this.floor = json.get("floor").getAsFloat();
        this.track = number(json, "track", 0.0F);
        this.deck = number(json, "deck", belt);
        this.hood = bike ? new float[] {belt, belt, 1.0F} : floats(json.get("hood"));
        this.rake = number(json, "rake", 0.0F);
        this.neck = bike ? floats(json.get("neck")) : new float[2];
        this.pivot = bike ? floats(json.get("pivot")) : new float[2];
        List<float[]> seats = new ArrayList<>();
        json.getAsJsonArray("seats").forEach(seat -> seats.add(floats(seat)));
        this.seats = List.copyOf(seats);
        this.doors = (int) number(json, "doors", 0.0F);
        json.getAsJsonObject("places").entrySet().forEach(entry -> places.put(entry.getKey(), list(entry.getValue())));
        json.getAsJsonObject("tips").entrySet().forEach(entry -> tips.put(entry.getKey(), list(entry.getValue())));
        this.single = places("rim_rr").isEmpty();
        this.drawn = json.has("drawn");
        Build stock = Build.EMPTY;
        if (json.has("stock")) {
            for (Map.Entry<String, JsonElement> part : json.getAsJsonObject("stock").entrySet()) {
                stock = stock.with(PartSlot.valueOf(part.getKey().toUpperCase(java.util.Locale.ROOT)), Fitted.tight(CustomParts.get(part.getValue().getAsString())));
            }
        }
        this.stock = stock;
        List<PartSlot> slots = new ArrayList<>();
        for (PartSlot slot : PartSlot.values()) {
            if (has(slot)) {
                needs.put(slot, (bike ? slot.bikeNeeds() : slot.needs()).stream().filter(this::has).toList());
            }
        }
        while (slots.size() < needs.size()) {
            needs.forEach((slot, first) -> {
                if (!slots.contains(slot) && slots.containsAll(first)) {
                    slots.add(slot);
                }
            });
        }
        this.slots = List.copyOf(slots);
    }

    private static float number(JsonObject json, String name, float otherwise) {
        return json.has(name) ? json.get(name).getAsFloat() : otherwise;
    }

    static List<Place> list(JsonElement json) {
        List<Place> list = new ArrayList<>();
        for (JsonElement element : json.getAsJsonArray()) {
            JsonArray at = element.getAsJsonArray();
            String model = at.get(0).getAsString();
            list.add(new Place(model.isEmpty() ? "one" : model, at.get(1).getAsFloat(), at.get(2).getAsFloat(), at.get(3).getAsFloat(),
                    at.get(4).getAsInt() != 0, at.get(5).getAsInt() != 0, at.size() > 6 ? at.get(6).getAsFloat() : 0.0F));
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

    /** What can be changed on a ready-made car of {@code type}, and where it goes; null if nothing can. */
    @Nullable
    public static FrameKind restomod(CarType type) {
        FrameKind[] kinds = RESTOMODS.get(type);
        return kinds == null ? null : kinds[0];
    }

    /** The same, for drawing what its own model hasn't got: with what's under its hood, or without. */
    public static FrameKind restomod(CarType type, boolean underHood) {
        return RESTOMODS.get(type)[underHood ? 1 : 2];
    }

    /**
     * Whether what's in {@code slot} of a ready-made car is still what it came with, and looks it: the car's own model has it, then. (A
     * wheel's its rim and its tire together.) What's under its hood its model hasn't got.
     */
    public boolean isFactory(Build build, PartSlot slot) {
        return switch (slot.kind) {
            case RIM, TIRE -> isAsNew(build, slot) && isAsNew(build, slot.wheelmate());
            case SUSPENSION -> isAsNew(build, slot);
            default -> false;
        };
    }

    private boolean isAsNew(Build build, PartSlot slot) {
        Fitted fitted = build.get(slot);
        Fitted was = stock.get(slot);
        return fitted != null && was != null && fitted.part() == was.part() && fitted.color() == was.color() && fitted.rust() == Rust.CLEAN && fitted.grade() != Grade.JUNK;
    }

    public static EngineSize engine(CustomPart engine) {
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
     * Whether it has {@code slot} at all: a two-door frame has no back doors, and a three-wheeler has one back wheel; a
     * motorcycle has no doors, no hood and only two wheels; only a truck's has anywhere for what a truck works with; and what goes in
     * an engine or on a trailer doesn't go on a frame.
     */
    public boolean has(PartSlot slot) {
        if (bare) {
            return !slot.isInside() && switch (slot) {
                case INTAKE, BOOST, IGNITION, ALTERNATOR -> !places("engine").isEmpty();
                default -> !places(slot.id()).isEmpty();
            };
        }
        if (bike) {
            return !slot.isInside() && switch (slot) {
                // (Where these go depends on what's there already.)
                case INTAKE, BOOST, IGNITION, ALTERNATOR, MIRRORS, TAILLIGHTS -> true;
                default -> !places(slot.id()).isEmpty();
            };
        }
        if (slot.kind == PartKind.PEGS || slot.kind == PartKind.KICKSTAND) {
            return false;
        }
        return switch (slot.kind.group) {
            case ENGINE, TRAILER -> false;
            case ADDONS -> !places(slot.id()).isEmpty();
            default -> slot.kind != PartKind.DOOR && slot.corner() < 0 || !places(slot.id()).isEmpty();
        };
    }

    /** What must be on it before anything can go in {@code slot}. */
    public List<PartSlot> needs(PartSlot slot) {
        return needs.getOrDefault(slot, List.of());
    }

    /** What rests on what's in {@code slot}: it all has to come off first. (A tire comes off with its rim.) */
    public List<PartSlot> holds(PartSlot slot) {
        return slots.stream().filter(other -> other.kind != PartKind.TIRE && needs(other).contains(slot)).toList();
    }

    /**
     * Whether {@code part} is made for {@code slot} here, whatever else is on it: a motorcycle's parts don't go on cars, or cars'
     * on motorcycles, and a fork doesn't go at the back.
     */
    public boolean takes(PartSlot slot, CustomPart part) {
        return has(slot) && slot.kind == part.kind() && bike == part.isBike()
                && !(bike && slot.kind == PartKind.SUSPENSION && part.isFork() != (slot == PartSlot.FRONT_SUSPENSION));
    }

    /** What {@code slot} is called on this frame: "Rear Left Tire", or just "Rear Tire" if there's only one. */
    public Component slotName(PartSlot slot) {
        if (bike) {
            return Component.translatable("part_slot.reikocars.bike_" + slot.id());
        }
        return single && slot.corner() == 2 ? Component.translatable("part_slot.reikocars." + slot.kind.id() + "_rear") : slot.displayName();
    }

    /** How high the hood is over the middle of the engine, {@code z} from the car's middle. */
    float hoodAt(float z) {
        return belt + (hood[0] - belt) * Math.min(1.0F, Math.max(0.0F, (cowl - z) / hood[2]));
    }
}
