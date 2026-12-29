package com.reiko.cars.custom;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.reiko.cars.custom.FrameKind.Place;
import com.reiko.cars.trailer.TrailerType;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;

/**
 * One of the frames a custom trailer is built on: how big it is, and where on it everything goes. In model pixels, as
 * {@link FrameKind} has a car's; zero is the middle of the bed, on the ground. Read from
 * {@code data/reikocars/custom/trailers.json}, which {@code tools/models/custom.py --sizes} writes with the models.
 */
public final class TrailerFrame {
    private static final Map<TrailerType, TrailerFrame> ALL = new EnumMap<>(TrailerType.class);
    /** How long the tandem's bed is: what parts say they hold is for one that long. */
    private static final float ORDINARY = 76.0F;
    /** Of what a tractor's tools do (their stat {@code tool}): the first that needs a chassis to itself, and what's too tall for anything but a tractor's arms. */
    static final float FIRST_ON_CHASSIS = 10.0F;
    private static final float POSTS = 9.0F;

    public final TrailerType type;
    /** Whether it goes on a tow ball, rather than a fifth wheel. */
    public final boolean ball;
    /** Half its width. */
    public final float width;
    /** How high what's on its deck stands, and where the bed starts and ends. */
    public final float floor;
    public final float front;
    public final float back;
    /** Its ends, and how high its back edge is, where a ramp's hinged. */
    public final float nose;
    public final float tail;
    public final float sill;
    /** Where its coupler or kingpin is. */
    public final float coupler;
    /** Its axles, in the order they're needed: it can't do without the first {@link #needed}. */
    public final float[] axles;
    public final int needed;
    public final float wheel;
    public final float track;
    /** How high a closed body's roof is above the deck. */
    public final float tall;
    /** How long its ramp is, and how far its jack's leg goes up. */
    public final float ramp;
    public final float legs;
    /** How much higher a tarp goes over sides that are taller than it. */
    public final float heap;
    private final Map<String, List<Place>> places = new HashMap<>();

    static {
        JsonObject json = CustomParts.json("trailers").getAsJsonObject();
        for (TrailerType type : TrailerType.values()) {
            if (type.isCustom()) {
                ALL.put(type, new TrailerFrame(type, json.getAsJsonObject(type.id())));
            }
        }
    }

    private TrailerFrame(TrailerType type, JsonObject json) {
        this.type = type;
        this.ball = json.get("ball").getAsBoolean();
        this.width = json.get("width").getAsFloat();
        this.floor = json.get("floor").getAsFloat();
        JsonArray bed = json.getAsJsonArray("bed");
        this.front = bed.get(0).getAsFloat();
        this.back = bed.get(1).getAsFloat();
        this.nose = json.get("nose").getAsFloat();
        this.tail = json.get("tail").getAsFloat();
        this.sill = json.get("back").getAsFloat();
        this.coupler = json.get("coupler").getAsFloat();
        this.axles = FrameKind.floats(json.get("axles"));
        this.needed = json.get("need").getAsInt();
        this.wheel = json.get("wheel").getAsFloat();
        this.track = json.get("track").getAsFloat();
        this.tall = json.get("tall").getAsFloat();
        this.ramp = json.get("ramp").getAsFloat();
        this.legs = json.get("legs").getAsFloat();
        this.heap = json.get("heap").getAsFloat();
        json.getAsJsonObject("places").entrySet().forEach(entry -> places.put(entry.getKey(), FrameKind.list(entry.getValue())));
    }

    public static TrailerFrame of(TrailerType type) {
        TrailerFrame frame = ALL.get(type);
        if (frame == null) {
            throw new IllegalArgumentException(type + " isn't a frame");
        }
        return frame;
    }

    /** Where the parts of the place called {@code name} go. */
    List<Place> places(String name) {
        return places.getOrDefault(name, List.of());
    }

    /** Whether it has {@code slot} at all: a small one has room for only one axle. */
    public boolean has(PartSlot slot) {
        return (slot.kind.group == PartKind.Group.TRAILER || slot.kind.group == PartKind.Group.IMPLEMENT || slot.kind == PartKind.RIM || slot.kind == PartKind.TIRE) && !places(slot.id()).isEmpty();
    }

    /** Whether {@code part} is the right sort: a tongue jack's no use on a semi trailer, and a motorcycle's wheels on none. */
    public boolean goesOn(CustomPart part) {
        if (type.isImplement()) {
            return part.isFarm() && switch (part.kind()) {
                case COUPLER -> type.isCarried() == (part.stat("pins") == 1.0F);
                case TOOL -> part.stat("tool") >= FIRST_ON_CHASSIS == (type == TrailerType.FIELD_CHASSIS_FRAME) && (part.stat("tool") != POSTS || type.isCarried());
                default -> true;
            };
        }
        if (part.isFarm()) {
            return false;
        }
        return !part.isBike() && (part.kind() != PartKind.COUPLER && part.kind() != PartKind.JACK || part.stat("hitch") > 0.0F != ball);
    }

    /** How long its bed is, against an ordinary one's. */
    public float length() {
        return (back - front) / ORDINARY;
    }

    /** What must be on it before {@code slot} can be. */
    public List<PartSlot> needs(PartSlot slot) {
        return switch (slot) {
            case RIM_FL, RIM_FR, TRAILER_BRAKES, TRAILER_FENDERS -> List.of(PartSlot.AXLE_1);
            case RIM_RL, RIM_RR -> List.of(PartSlot.AXLE_2);
            case RIM_3L, RIM_3R -> List.of(PartSlot.AXLE_3);
            case TIRE_FL, TIRE_FR, TIRE_RL, TIRE_RR, TIRE_3L, TIRE_3R -> List.of(slot.wheelmate());
            case AXLE_3 -> List.of(PartSlot.AXLE_2);
            case AXLE_2 -> List.of(PartSlot.AXLE_1);
            case SIDES, GATE, TRAILER_TOP -> List.of(PartSlot.DECK);
            default -> List.of();
        };
    }

    /** What {@code slot} is called on it: "Axle 2 Left Tire". */
    public Component slotName(PartSlot slot) {
        return slot.corner() < 0 ? slot.displayName() : Component.translatable("trailer_slot.reikocars." + slot.kind.id() + (slot.corner() % 2 == 0 ? "_left" : "_right"), slot.corner() / 2 + 1);
    }

    /** How far ahead of its middle, in blocks, each of the boxes that cover the rest of its length is. */
    public double[] partOffsets() {
        double wide = type.width;
        List<Double> out = new java.util.ArrayList<>();
        for (double end : new double[] {-nose / 16.0, -tail / 16.0}) {
            double left = Math.abs(end) - wide / 2.0;
            int boxes = (int) Math.ceil(left / wide - 0.05);
            for (int i = 0; i < boxes; i++) {
                out.add(Math.signum(end) * (Math.abs(end) - wide / 2.0 - i * (left - wide) / Math.max(1, boxes - 1)));
            }
        }
        return out.stream().mapToDouble(Double::doubleValue).toArray();
    }

    /** The slot its {@code n}th axle goes in, from 0. */
    public static PartSlot axle(int n) {
        return PartSlot.values()[PartSlot.AXLE_1.ordinal() + n];
    }

    /** The rims' slots on its {@code n}th axle, left and right. */
    public static List<PartSlot> rims(int n) {
        return n == 2 ? List.of(PartSlot.RIM_3L, PartSlot.RIM_3R) : PartSlot.RIMS.subList(n * 2, n * 2 + 2);
    }

    /** How many axles its fenders have to reach over: those it has, or at least those it needs. */
    int axlesUnder(Build build) {
        int on = needed;
        for (int i = needed; i < axles.length; i++) {
            if (build.has(axle(i))) {
                on = i + 1;
            }
        }
        return on;
    }

    /** How far back the point it turns about is: the middle of the axles that are on it. */
    public float pivot(Build build) {
        float sum = 0.0F;
        int on = 0;
        for (int i = 0; i < axles.length; i++) {
            if (i < needed || build.has(axle(i))) {
                sum += axles[i];
                on++;
            }
        }
        return on == 0 ? 0.0F : sum / on; // (one that's carried has none)
    }

    /** Whether a stand's needed under corner {@code corner}: at the front till it has a jack to stand on, and at the back till it has its wheels. */
    boolean needsStand(Build build, int corner) {
        if (axles.length == 0) {
            return false;
        }
        if (corner < 2) {
            return !build.has(PartSlot.JACK);
        }
        for (int i = 0; i < needed; i++) {
            PartSlot rim = rims(i).get(corner % 2);
            if (!build.has(rim) || !build.has(rim.wheelmate())) {
                return true;
            }
        }
        return false;
    }

    /** Where the head of the stand under corner {@code corner} goes: x, y, z. */
    float[] stand(int corner) {
        float side = corner % 2 == 0 ? -1.0F : 1.0F;
        if (type == TrailerType.DRAWN_BAR_FRAME) {
            return new float[] {side * width * 0.5F, floor - 1.6F, corner < 2 ? -9.0F : 9.0F};
        } else if (type.isImplement()) {
            return new float[] {side * 9.0F, floor - 3.4F, corner < 2 ? front + 3.0F : back - 3.0F};
        }
        boolean low = type == TrailerType.LOWBOY_TRAILER_FRAME;
        float z = corner < 2 ? front + 6.0F : Math.min(back, axles[0] - wheel - 3.0F);
        float under = floor - (ball ? type == TrailerType.LONG_TRAILER_FRAME ? 4.8F : 3.9F : low ? 5.4F : type == TrailerType.SEMI_TRAILER_FRAME ? 4.2F : 5.6F);
        return new float[] {side * width * (low || width < 14.0F ? 0.94F : 0.46F), under, z};
    }
}
